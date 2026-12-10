package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Flashcard
import com.example.data.model.LessonProgress
import com.example.data.model.QuizAttempt
import com.example.data.model.StudyNote
import com.example.data.model.UserProfile
import com.example.data.remote.EducationRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class EducationViewModel(
    private val repository: EducationRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("Failed to load learner profile")

    val lessonProgressState: StateFlow<UiState<List<LessonProgress>>> =
        repository.observeLessonProgress(currentUserId)
            .toUiState("Failed to load lesson progress")

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        repository.observeQuizAttempts(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Failed to load quiz history")

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> =
        repository.observeFlashcards(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Failed to load flashcards")

    val notesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeNotes(currentUserId)
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Failed to load study notes")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { error ->
                    Log.w(TAG, "Profile initialization warning", error)
                }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun updateDailyGoal(goalLessons: Long) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, goalLessons)
                .onSuccess { _feedbackMessage.value = "Daily goal updated to $goalLessons lessons" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't update daily goal" }
        }
    }

    fun setLessonCompleted(lessonId: String, trackId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.setLessonCompleted(currentUserId, lessonId, trackId, completed)
                .onSuccess {
                    _feedbackMessage.value = if (completed) {
                        "Lesson completed! +${EducationRepository.LESSON_XP} XP"
                    } else {
                        "Lesson marked as in progress"
                    }
                }
                .onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Failed to save lesson progress"
                }
        }
    }

    fun recordQuizAttempt(
        trackId: String,
        trackTitle: String,
        score: Int,
        totalQuestions: Int,
        onRecorded: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.recordQuizAttempt(currentUserId, trackId, trackTitle, score, totalQuestions)
                .onSuccess { xpEarned ->
                    onRecorded(xpEarned)
                    _feedbackMessage.value = "Quiz saved! +$xpEarned XP earned"
                }
                .onFailure { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Failed to record quiz score"
                }
        }
    }

    fun addFlashcard(front: String, back: String, topic: String) {
        viewModelScope.launch {
            repository.addFlashcard(currentUserId, front, back, topic)
                .onSuccess { _feedbackMessage.value = "Flashcard saved to Study Vault" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't save flashcard" }
        }
    }

    fun toggleFlashcardMastered(cardId: String, mastered: Boolean) {
        viewModelScope.launch {
            repository.toggleFlashcardMastered(currentUserId, cardId, mastered)
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't update card" }
        }
    }

    fun updateFlashcard(
        cardId: String,
        front: String,
        back: String,
        topic: String,
        mastered: Boolean
    ) {
        viewModelScope.launch {
            repository.updateFlashcard(currentUserId, cardId, front, back, topic, mastered)
                .onSuccess { _feedbackMessage.value = "Flashcard updated" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't update flashcard" }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(currentUserId, cardId)
                .onSuccess { _feedbackMessage.value = "Flashcard deleted" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't delete flashcard" }
        }
    }

    fun addNote(title: String, content: String, topic: String) {
        viewModelScope.launch {
            repository.addNote(currentUserId, title, content, topic)
                .onSuccess { _feedbackMessage.value = "Study note saved" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't save study note" }
        }
    }

    fun updateNote(noteId: String, title: String, content: String, topic: String) {
        viewModelScope.launch {
            repository.updateNote(currentUserId, noteId, title, content, topic)
                .onSuccess { _feedbackMessage.value = "Study note updated" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't update study note" }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, noteId)
                .onSuccess { _feedbackMessage.value = "Study note removed" }
                .onFailure { e -> _feedbackMessage.value = e.localizedMessage ?: "Couldn't delete study note" }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackMessage: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    private companion object {
        const val TAG = "EducationVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
