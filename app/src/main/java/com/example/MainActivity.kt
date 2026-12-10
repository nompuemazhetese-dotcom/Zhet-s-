package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.EducationRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.EducationEmpowersTheme
import com.example.ui.viewmodel.EducationViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EducationEmpowersTheme {
                AppContent()
            }
        }
    }
}

private enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LEARN(R.string.nav_learn, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_learn"),
    QUIZZES(R.string.nav_quizzes, Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_quizzes"),
    VAULT(R.string.nav_vault, Icons.Rounded.Style, Icons.Outlined.Style, "nav_vault"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Learner"
        val email = user.email
        key(uid) {
            AuthenticatedAppShell(
                currentUserId = uid,
                displayName = displayName,
                email = email
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    displayName: String,
    email: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: EducationViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                EducationViewModel(
                    repository = EducationRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val progressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var selectedDestination by rememberSaveable { mutableIntStateOf(0) }
    var selectedTrackId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQuizTrackId by rememberSaveable { mutableStateOf<String?>(null) }

    val destinations = AppDestination.entries

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = selectedDestination == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    selectedDestination = index
                                    if (index != 0) {
                                        selectedTrackId = null
                                        selectedLessonId = null
                                        activeQuizTrackId = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = selectedDestination == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    selectedDestination = index
                                    if (index != 0) {
                                        selectedTrackId = null
                                        selectedLessonId = null
                                        activeQuizTrackId = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                when (destinations[selectedDestination]) {
                    AppDestination.LEARN -> LearnScreen(
                        displayName = displayName,
                        profileState = profileState,
                        progressState = progressState,
                        attemptsState = attemptsState,
                        selectedTrackId = selectedTrackId,
                        selectedLessonId = selectedLessonId,
                        activeQuizTrackId = activeQuizTrackId,
                        onSelectTrack = { selectedTrackId = it },
                        onSelectLesson = { selectedLessonId = it },
                        onStartQuiz = { activeQuizTrackId = it },
                        onToggleLessonComplete = { lessonId, trackId, completed ->
                            viewModel.setLessonCompleted(lessonId, trackId, completed)
                        },
                        onSaveFlashcard = { front, back, topic ->
                            viewModel.addFlashcard(front, back, topic)
                        },
                        onRecordQuizAttempt = { trackId, title, score, total, onDone ->
                            viewModel.recordQuizAttempt(trackId, title, score, total, onDone)
                        }
                    )
                    AppDestination.QUIZZES -> QuizzesScreen(
                        attemptsState = attemptsState,
                        onStartQuiz = { trackId ->
                            selectedDestination = 0
                            selectedTrackId = trackId
                            selectedLessonId = null
                            activeQuizTrackId = trackId
                        }
                    )
                    AppDestination.VAULT -> VaultScreen(
                        flashcardsState = flashcardsState,
                        notesState = notesState,
                        onAddFlashcard = { f, b, t -> viewModel.addFlashcard(f, b, t) },
                        onToggleFlashcardMastered = { id, m -> viewModel.toggleFlashcardMastered(id, m) },
                        onUpdateFlashcard = { id, f, b, t, m -> viewModel.updateFlashcard(id, f, b, t, m) },
                        onDeleteFlashcard = { id -> viewModel.deleteFlashcard(id) },
                        onAddNote = { t, c, top -> viewModel.addNote(t, c, top) },
                        onUpdateNote = { id, t, c, top -> viewModel.updateNote(id, t, c, top) },
                        onDeleteNote = { id -> viewModel.deleteNote(id) }
                    )
                    AppDestination.PROFILE -> ProfileScreen(
                        displayName = displayName,
                        email = email,
                        profileState = profileState,
                        progressState = progressState,
                        attemptsState = attemptsState,
                        flashcardsState = flashcardsState,
                        onUpdateDailyGoal = { viewModel.updateDailyGoal(it) },
                        onSignOut = {
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            }
        }
    }
}
