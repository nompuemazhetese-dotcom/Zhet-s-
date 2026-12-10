package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.Flashcard
import com.example.data.model.StudyNote
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoadingStateView
import com.example.ui.theme.EmeraldMastery
import com.example.ui.viewmodel.UiState

@Composable
fun VaultScreen(
    flashcardsState: UiState<List<Flashcard>>,
    notesState: UiState<List<StudyNote>>,
    onAddFlashcard: (front: String, back: String, topic: String) -> Unit,
    onToggleFlashcardMastered: (cardId: String, mastered: Boolean) -> Unit,
    onUpdateFlashcard: (cardId: String, front: String, back: String, topic: String, mastered: Boolean) -> Unit,
    onDeleteFlashcard: (cardId: String) -> Unit,
    onAddNote: (title: String, content: String, topic: String) -> Unit,
    onUpdateNote: (noteId: String, title: String, content: String, topic: String) -> Unit,
    onDeleteNote: (noteId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Flashcards, 1 = Notes
    var selectedTopicFilter by remember { mutableStateOf("All") }

    var showFlashcardDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<Flashcard?>(null) }

    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }

    val cards = (flashcardsState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()

    val topics = remember(cards, notes) {
        val dynamic = (cards.map { it.topic } + notes.map { it.topic })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        listOf("All") + (CurriculumCatalog.tracks.map { it.categoryLabel } + dynamic).distinct()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingCard = null
                        showFlashcardDialog = true
                    } else {
                        editingNote = null
                        showNoteDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("vault_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (selectedTab == 0) "Create flashcard" else "Create study note"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Study Vault",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Practice active recall with flip cards and save personal notes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("vault_tab_flashcards")
                        ) {
                            Text("${stringResource(R.string.vault_tab_flashcards)} (${cards.size})")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("vault_tab_notes")
                        ) {
                            Text("${stringResource(R.string.vault_tab_notes)} (${notes.size})")
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        topics.forEach { topic ->
                            FilterChip(
                                selected = selectedTopicFilter == topic,
                                onClick = { selectedTopicFilter = topic },
                                label = { Text(topic) }
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    when (flashcardsState) {
                        is UiState.Loading -> item { LoadingStateView("Loading your flashcards…") }
                        is UiState.Error -> item { ErrorBanner(flashcardsState.message) }
                        is UiState.Success -> {
                            val filtered = if (selectedTopicFilter == "All") {
                                cards
                            } else {
                                cards.filter { it.topic.equals(selectedTopicFilter, ignoreCase = true) }
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    VaultEmptyState(
                                        title = stringResource(R.string.empty_flashcards_title),
                                        body = stringResource(R.string.empty_flashcards_body),
                                        ctaLabel = "Create First Flashcard",
                                        onCtaClick = {
                                            editingCard = null
                                            showFlashcardDialog = true
                                        }
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { card ->
                                    FlipFlashcardItem(
                                        card = card,
                                        onToggleMastered = {
                                            onToggleFlashcardMastered(card.id, !card.mastered)
                                        },
                                        onEdit = {
                                            editingCard = card
                                            showFlashcardDialog = true
                                        },
                                        onDelete = { onDeleteFlashcard(card.id) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    when (notesState) {
                        is UiState.Loading -> item { LoadingStateView("Loading your study notes…") }
                        is UiState.Error -> item { ErrorBanner(notesState.message) }
                        is UiState.Success -> {
                            val filtered = if (selectedTopicFilter == "All") {
                                notes
                            } else {
                                notes.filter { it.topic.equals(selectedTopicFilter, ignoreCase = true) }
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    VaultEmptyState(
                                        title = stringResource(R.string.empty_notes_title),
                                        body = stringResource(R.string.empty_notes_body),
                                        ctaLabel = "Write First Note",
                                        onCtaClick = {
                                            editingNote = null
                                            showNoteDialog = true
                                        }
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { note ->
                                    StudyNoteItem(
                                        note = note,
                                        onEdit = {
                                            editingNote = note
                                            showNoteDialog = true
                                        },
                                        onDelete = { onDeleteNote(note.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFlashcardDialog) {
        FlashcardEditorDialog(
            initialCard = editingCard,
            onDismiss = { showFlashcardDialog = false },
            onConfirm = { front, back, topic ->
                val current = editingCard
                if (current == null) {
                    onAddFlashcard(front, back, topic)
                } else {
                    onUpdateFlashcard(current.id, front, back, topic, current.mastered)
                }
                showFlashcardDialog = false
            }
        )
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            initialNote = editingNote,
            onDismiss = { showNoteDialog = false },
            onConfirm = { title, content, topic ->
                val current = editingNote
                if (current == null) {
                    onAddNote(title, content, topic)
                } else {
                    onUpdateNote(current.id, title, content, topic)
                }
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun FlipFlashcardItem(
    card: Flashcard,
    onToggleMastered: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var flipped by remember(card.id) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "flashcard_flip"
    )
    val showBack = rotation > 90f

    Card(
        onClick = { flipped = !flipped },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (showBack) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .testTag("flashcard_${card.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (showBack) rotationY = 180f
                }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = card.topic,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = "Tap to flip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (showBack) "ANSWER" else "PROMPT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = if (showBack) card.back else card.front,
                style = MaterialTheme.typography.titleMedium,
                color = if (showBack) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onToggleMastered) {
                    Icon(
                        imageVector = if (card.mastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (card.mastered) EmeraldMastery else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (card.mastered) "Mastered" else "Mark Mastered",
                        color = if (card.mastered) EmeraldMastery else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit flashcard"
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete flashcard",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyNoteItem(
    note: StudyNote,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("study_note_${note.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = note.topic,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit note"
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VaultEmptyState(
    title: String,
    body: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_study_vault),
                contentDescription = "Study desk with flashcards and brass lamp illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(MaterialTheme.shapes.large)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onCtaClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(ctaLabel)
            }
        }
    }
}

@Composable
private fun FlashcardEditorDialog(
    initialCard: Flashcard?,
    onDismiss: () -> Unit,
    onConfirm: (front: String, back: String, topic: String) -> Unit
) {
    var topic by remember { mutableStateOf(initialCard?.topic ?: "Digital Skills") }
    var front by remember { mutableStateOf(initialCard?.front ?: "") }
    var back by remember { mutableStateOf(initialCard?.back ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialCard == null) "New Flashcard" else "Edit Flashcard")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 60) topic = it },
                    label = { Text("Topic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = front,
                    onValueChange = { if (it.length <= 300) front = it },
                    label = { Text("Front (Question or Prompt)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_front_input")
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = { if (it.length <= 600) back = it },
                    label = { Text("Back (Answer or Insight)") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_back_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(front, back, topic) },
                enabled = front.trim().isNotEmpty() && back.trim().isNotEmpty(),
                modifier = Modifier.testTag("flashcard_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NoteEditorDialog(
    initialNote: StudyNote?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, content: String, topic: String) -> Unit
) {
    var topic by remember { mutableStateOf(initialNote?.topic ?: "Money Mastery") }
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialNote == null) "New Study Note" else "Edit Study Note")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 60) topic = it },
                    label = { Text("Topic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 2000) content = it },
                    label = { Text("Reflection or Takeaway") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, content, topic) },
                enabled = title.trim().isNotEmpty() && content.trim().isNotEmpty(),
                modifier = Modifier.testTag("note_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
