package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.Flashcard
import com.example.data.model.LessonProgress
import com.example.data.model.QuizAttempt
import com.example.data.model.StudyNote
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EducationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = userDoc(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Learner" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "dailyGoalLessons" to 2L,
                    "totalXp" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(userId: String, goalLessons: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val clampedGoal = goalLessons.coerceIn(1L, 10L)
            userDoc(uid).update(
                mapOf(
                    "dailyGoalLessons" to clampedGoal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/lessonProgress"
        emitAll(
            userDoc(uid).collection("lessonProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LessonProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun setLessonCompleted(
        userId: String,
        lessonId: String,
        trackId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(lessonId.isNotBlank() && lessonId.length <= 128) { "Invalid lessonId" }
            require(trackId.isNotBlank() && trackId.length <= 128) { "Invalid trackId" }

            val docRef = userDoc(uid).collection("lessonProgress").document(lessonId)
            val snapshot = docRef.get().await()
            val wasAlreadyCompleted = snapshot.exists() && (snapshot.getBoolean("completed") == true)

            if (!snapshot.exists()) {
                val payload = mapOf(
                    "lessonId" to lessonId,
                    "trackId" to trackId,
                    "completed" to completed,
                    "completedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (completed && !wasAlreadyCompleted) {
                awardXp(uid, LESSON_XP)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/quizAttempts"
        emitAll(
            userDoc(uid).collection("quizAttempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun recordQuizAttempt(
        userId: String,
        trackId: String,
        trackTitle: String,
        score: Int,
        totalQuestions: Int
    ): Result<Int> {
        val path = "users/$userId/quizAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(trackId.isNotBlank() && trackId.length <= 128) { "Invalid trackId" }
            val safeTitle = trackTitle.trim().ifBlank { "Mastery Quiz" }.take(120)
            val safeTotal = totalQuestions.coerceIn(1, 20)
            val safeScore = score.coerceIn(0, safeTotal)
            val xpEarned = (safeScore * 15 + if (safeScore == safeTotal) 25 else 5).coerceIn(0, 500)

            val docRef = userDoc(uid).collection("quizAttempts").document()
            val payload = mapOf(
                "trackId" to trackId,
                "trackTitle" to safeTitle,
                "score" to safeScore.toLong(),
                "totalQuestions" to safeTotal.toLong(),
                "xpEarned" to xpEarned.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            awardXp(uid, xpEarned.toLong())
            Result.success(xpEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/flashcards"
        emitAll(
            userDoc(uid).collection("flashcards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Flashcard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addFlashcard(
        userId: String,
        front: String,
        back: String,
        topic: String
    ): Result<Unit> {
        val path = "users/$userId/flashcards"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeFront = front.trim()
            val safeBack = back.trim()
            val safeTopic = topic.trim().ifBlank { "General" }.take(60)
            require(safeFront.isNotEmpty() && safeFront.length <= 300) {
                "Question must be between 1 and 300 characters."
            }
            require(safeBack.isNotEmpty() && safeBack.length <= 600) {
                "Answer must be between 1 and 600 characters."
            }

            val docRef = userDoc(uid).collection("flashcards").document()
            val payload = mapOf(
                "front" to safeFront,
                "back" to safeBack,
                "topic" to safeTopic,
                "mastered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFlashcardMastered(
        userId: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(cardId.isNotBlank()) { "Flashcard ID must not be blank." }
            userDoc(uid).collection("flashcards").document(cardId)
                .update(
                    mapOf(
                        "mastered" to mastered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFlashcard(
        userId: String,
        cardId: String,
        front: String,
        back: String,
        topic: String,
        mastered: Boolean
    ): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(cardId.isNotBlank()) { "Flashcard ID must not be blank." }
            val safeFront = front.trim()
            val safeBack = back.trim()
            val safeTopic = topic.trim().ifBlank { "General" }.take(60)
            require(safeFront.isNotEmpty() && safeFront.length <= 300) {
                "Question must be between 1 and 300 characters."
            }
            require(safeBack.isNotEmpty() && safeBack.length <= 600) {
                "Answer must be between 1 and 600 characters."
            }
            userDoc(uid).collection("flashcards").document(cardId)
                .update(
                    mapOf(
                        "front" to safeFront,
                        "back" to safeBack,
                        "topic" to safeTopic,
                        "mastered" to mastered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(cardId.isNotBlank()) { "Flashcard ID must not be blank." }
            userDoc(uid).collection("flashcards").document(cardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/notes"
        emitAll(
            userDoc(uid).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addNote(
        userId: String,
        title: String,
        content: String,
        topic: String
    ): Result<Unit> {
        val path = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeTitle = title.trim()
            val safeContent = content.trim()
            val safeTopic = topic.trim().ifBlank { "General" }.take(60)
            require(safeTitle.isNotEmpty() && safeTitle.length <= 120) {
                "Title must be between 1 and 120 characters."
            }
            require(safeContent.isNotEmpty() && safeContent.length <= 2000) {
                "Note content must be between 1 and 2000 characters."
            }

            val docRef = userDoc(uid).collection("notes").document()
            val payload = mapOf(
                "title" to safeTitle,
                "content" to safeContent,
                "topic" to safeTopic,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        content: String,
        topic: String
    ): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            val safeTitle = title.trim()
            val safeContent = content.trim()
            val safeTopic = topic.trim().ifBlank { "General" }.take(60)
            require(safeTitle.isNotEmpty() && safeTitle.length <= 120) {
                "Title must be between 1 and 120 characters."
            }
            require(safeContent.isNotEmpty() && safeContent.length <= 2000) {
                "Note content must be between 1 and 2000 characters."
            }
            userDoc(uid).collection("notes").document(noteId)
                .update(
                    mapOf(
                        "title" to safeTitle,
                        "content" to safeContent,
                        "topic" to safeTopic,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            userDoc(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun awardXp(uid: String, deltaXp: Long) {
        if (deltaXp <= 0L) return
        val docRef = userDoc(uid)
        val snapshot = docRef.get().await()
        if (!snapshot.exists()) {
            val name = auth.currentUser?.displayName?.trim()?.ifBlank { "Learner" }?.take(80) ?: "Learner"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to name,
                    "dailyGoalLessons" to 2L,
                    "totalXp" to deltaXp.coerceIn(0L, 1_000_000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            val currentXp = (snapshot.getLong("totalXp") ?: 0L).coerceAtLeast(0L)
            val nextXp = (currentXp + deltaXp).coerceAtMost(1_000_000L)
            docRef.update(
                mapOf(
                    "totalXp" to nextXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    companion object {
        const val LESSON_XP = 30L
    }
}
