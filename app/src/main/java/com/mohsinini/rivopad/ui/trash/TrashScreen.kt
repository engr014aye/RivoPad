package com.mohsinini.rivopad.ui.trash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohsinini.rivopad.data.model.Note
import com.mohsinini.rivopad.ui.components.EmptyStateKind
import com.mohsinini.rivopad.ui.components.EmptyStateView
import com.mohsinini.rivopad.ui.components.GlassSurface
import com.mohsinini.rivopad.ui.components.RivoMotion
import com.mohsinini.rivopad.ui.theme.RivoColors
import com.mohsinini.rivopad.util.NoteFormatter

@Composable
fun TrashScreen(
    viewModel: TrashViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEmptyConfirm by remember { mutableStateOf(false) }

    if (showEmptyConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyConfirm = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Empty Trash?",
                    color = RivoColors.Navy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "All ${uiState.trashedNotes.size} notes in Trash will be permanently deleted. This cannot be undone.",
                    color = RivoColors.Slate
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.emptyTrash()
                        showEmptyConfirm = false
                    }
                ) {
                    Text("Empty Trash", color = RivoColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyConfirm = false }) {
                    Text("Cancel", color = RivoColors.Navy)
                }
            }
        )
    }

    Scaffold(
        containerColor = RivoColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = RivoColors.Navy
                        )
                    }
                    Text(
                        text = "Trash",
                        style = MaterialTheme.typography.titleLarge,
                        color = RivoColors.Navy,
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.trashedNotes.isNotEmpty()) {
                        TextButton(onClick = { showEmptyConfirm = true }) {
                            Text(
                                text = "Empty Trash",
                                style = MaterialTheme.typography.labelLarge,
                                color = RivoColors.Danger
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (!uiState.isLoading && uiState.trashedNotes.isEmpty()) {
                    EmptyStateView(
                        kind = EmptyStateKind.TRASH,
                        title = "Trash is empty",
                        subtitle = "Notes you swipe away or delete will wait here safely until you restore or remove them.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.trashedNotes, key = { it.id }) { note ->
                            TrashedNoteCard(
                                note = note,
                                onRestore = { viewModel.restoreNote(note.id) },
                                onDeletePermanently = { viewModel.deletePermanently(note.id) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = RivoMotion.floatBouncySpring,
                                    fadeOutSpec = RivoMotion.floatBouncySpring,
                                    placementSpec = RivoMotion.offsetBouncySpring
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrashedNoteCard(
    note: Note,
    onRestore: () -> Unit,
    onDeletePermanently: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(note.tint.colorHex),
        border = BorderStroke(1.dp, Color(note.tint.borderHex)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (note.title.isNotBlank()) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = RivoColors.Navy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            val previewBody = when {
                note.content.isNotBlank() -> note.content
                note.checklistItems.isNotEmpty() ->
                    note.checklistItems.filter { it.text.isNotBlank() }
                        .joinToString(" • ") { it.text }
                else -> "Empty note"
            }

            Text(
                text = previewBody,
                style = MaterialTheme.typography.bodyMedium,
                color = RivoColors.Slate,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Deleted ${NoteFormatter.formatTimestamp(note.trashedAt ?: note.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = RivoColors.Muted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRestore,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RivoColors.Blue.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RivoColors.Blue),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestoreFromTrash,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore")
                }

                OutlinedButton(
                    onClick = onDeletePermanently,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RivoColors.Danger.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RivoColors.Danger),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete")
                }
            }
        }
    }
}
