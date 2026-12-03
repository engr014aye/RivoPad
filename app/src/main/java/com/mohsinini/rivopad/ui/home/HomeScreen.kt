package com.mohsinini.rivopad.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohsinini.rivopad.data.model.Note
import com.mohsinini.rivopad.ui.components.BouncyNoteCard
import com.mohsinini.rivopad.ui.components.EmptyStateKind
import com.mohsinini.rivopad.ui.components.EmptyStateView
import com.mohsinini.rivopad.ui.components.GlassSurface
import com.mohsinini.rivopad.ui.components.RivoMotion
import com.mohsinini.rivopad.ui.theme.RivoColors
import com.mohsinini.rivopad.util.NoteFormatter
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenNote: (Long) -> Unit,
    onCreateNote: (Boolean) -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isFabExpanded by rememberSaveable { mutableStateOf(false) }
    var isMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = RivoColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HomeTopHeader(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    isGridView = uiState.isGridView,
                    onToggleViewMode = viewModel::onToggleViewMode,
                    trashCount = uiState.trashCount,
                    isMenuExpanded = isMenuExpanded,
                    onMenuToggle = { isMenuExpanded = it },
                    onOpenTrash = {
                        isMenuExpanded = false
                        onOpenTrash()
                    },
                    onOpenSettings = {
                        isMenuExpanded = false
                        onOpenSettings()
                    }
                )

                CategoryFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = viewModel::onFilterSelected
                )

                Box(modifier = Modifier.weight(1f)) {
                    when {
                        uiState.isEmptyDatabase -> {
                            EmptyStateView(
                                kind = EmptyStateKind.HOME,
                                title = "Your notepad is ready",
                                subtitle = "Tap + below to create a fast, offline note or interactive checklist.",
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        uiState.hasNoResults -> {
                            val isSearching = uiState.searchQuery.isNotBlank()
                            EmptyStateView(
                                kind = if (isSearching) EmptyStateKind.SEARCH else EmptyStateKind.CATEGORY,
                                title = if (isSearching) "No matching notes" else "Nothing in ${uiState.selectedFilter.label}",
                                subtitle = if (isSearching) {
                                    "Try another keyword or clear your active filter."
                                } else {
                                    "Notes tagged ${uiState.selectedFilter.label} will appear here."
                                },
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        else -> {
                            NotesStaggeredFeed(
                                isGridView = uiState.isGridView,
                                pinnedNotes = uiState.pinnedNotes,
                                otherNotes = uiState.otherNotes,
                                onNoteClick = { note ->
                                    isFabExpanded = false
                                    onOpenNote(note.id)
                                },
                                onSwipeToTrash = { note ->
                                    viewModel.onMoveToTrash(note.id)
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Moved to Trash",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.onRestoreFromTrash(note.id)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Scrim when FAB is expanded
            AnimatedVisibility(
                visible = isFabExpanded,
                enter = fadeIn(animationSpec = RivoMotion.floatBouncySpring),
                exit = fadeOut(animationSpec = RivoMotion.floatBouncySpring),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(RivoColors.Navy.copy(alpha = 0.16f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { isFabExpanded = false }
                )
            }

            // Glassmorphic Expandable FAB
            ExpandableNoteFab(
                expanded = isFabExpanded,
                onToggleExpand = { isFabExpanded = !isFabExpanded },
                onNewNote = {
                    isFabExpanded = false
                    onCreateNote(false)
                },
                onNewChecklist = {
                    isFabExpanded = false
                    onCreateNote(true)
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun HomeTopHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isGridView: Boolean,
    onToggleViewMode: () -> Unit,
    trashCount: Int,
    isMenuExpanded: Boolean,
    onMenuToggle: (Boolean) -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RivoColors.Blue)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RivoPad",
                        style = MaterialTheme.typography.titleLarge,
                        color = RivoColors.Navy,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onToggleViewMode) {
                    Icon(
                        imageVector = if (isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                        contentDescription = if (isGridView) "Switch to list view" else "Switch to grid view",
                        tint = RivoColors.Navy
                    )
                }

                Box {
                    IconButton(onClick = { onMenuToggle(true) }) {
                        if (trashCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = RivoColors.Blue,
                                        contentColor = Color.White
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "More options",
                                    tint = RivoColors.Navy
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "More options",
                                tint = RivoColors.Navy
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { onMenuToggle(false) },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (trashCount > 0) "Trash ($trashCount)" else "Trash",
                                    color = RivoColors.Navy
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = RivoColors.Navy
                                )
                            },
                            onClick = onOpenTrash
                        )
                        DropdownMenuItem(
                            text = { Text("Settings", color = RivoColors.Navy) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = null,
                                    tint = RivoColors.Navy
                                )
                            },
                            onClick = onOpenSettings
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Instant Real-time Search Field
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RivoColors.Background,
                border = BorderStroke(1.dp, RivoColors.Outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = RivoColors.Muted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search notes & checklists...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RivoColors.Muted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = RivoColors.Navy),
                            cursorBrush = SolidColor(RivoColors.Blue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = RivoColors.Muted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchQueryChange("") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedFilter: HomeFilter,
    onFilterSelected: (HomeFilter) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(HomeFilter.entries, key = { it.name }) { filter ->
            val selected = filter == selectedFilter
            val bgColor by animateColorAsState(
                targetValue = if (selected) RivoColors.Blue else Color.White,
                animationSpec = RivoMotion.colorBouncySpring,
                label = "chip_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else RivoColors.Navy,
                animationSpec = RivoMotion.colorBouncySpring,
                label = "chip_text"
            )
            val borderColor = if (selected) RivoColors.Blue else RivoColors.Outline

            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(50),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = filter.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun NotesStaggeredFeed(
    isGridView: Boolean,
    pinnedNotes: List<Note>,
    otherNotes: List<Note>,
    onNoteClick: (Note) -> Unit,
    onSwipeToTrash: (Note) -> Unit
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(if (isGridView) 2 else 1),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 104.dp
        ),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (pinnedNotes.isNotEmpty()) {
            item(key = "header_pinned", span = StaggeredGridItemSpan.FullLine) {
                SectionHeader(title = "PINNED")
            }
            items(pinnedNotes, key = { it.id }) { note ->
                SwipeableNoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onDismissToTrash = { onSwipeToTrash(note) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = RivoMotion.floatBouncySpring,
                        fadeOutSpec = RivoMotion.floatBouncySpring,
                        placementSpec = RivoMotion.offsetBouncySpring
                    )
                )
            }
        }

        if (otherNotes.isNotEmpty()) {
            if (pinnedNotes.isNotEmpty()) {
                item(key = "header_others", span = StaggeredGridItemSpan.FullLine) {
                    SectionHeader(title = "NOTES")
                }
            }
            items(otherNotes, key = { it.id }) { note ->
                SwipeableNoteCard(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onDismissToTrash = { onSwipeToTrash(note) },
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

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = RivoColors.Muted,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableNoteCard(
    note: Note,
    onClick: () -> Unit,
    onDismissToTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart || value == SwipeToDismissBoxValue.StartToEnd) {
                onDismissToTrash()
                true
            } else {
                false
            }
        }
    )

    LaunchedEffect(note.id, note.isTrashed) {
        if (!note.isTrashed && dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val isSwiping = dismissState.targetValue != SwipeToDismissBoxValue.Settled
            val bgColor by animateColorAsState(
                targetValue = if (isSwiping) RivoColors.DangerSoft else RivoColors.SurfaceElevated,
                label = "swipe_bg"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .padding(horizontal = 18.dp),
                contentAlignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Move to Trash",
                    tint = RivoColors.Danger
                )
            }
        }
    ) {
        NoteGridCard(
            note = note,
            onClick = onClick
        )
    }
}

@Composable
private fun NoteGridCard(
    note: Note,
    onClick: () -> Unit
) {
    val cardColor = Color(note.tint.colorHex)
    val borderColor = Color(note.tint.borderHex)

    BouncyNoteCard(
        onClick = onClick,
        containerColor = cardColor,
        borderColor = borderColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            if (note.title.isNotBlank() || note.isPinned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    if (note.title.isNotBlank()) {
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = RivoColors.Navy,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (note.isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.PushPin,
                            contentDescription = "Pinned",
                            tint = RivoColors.Blue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (note.content.isNotBlank()) {
                if (note.title.isNotBlank() || note.isPinned) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RivoColors.Slate,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val previewItems = note.checklistItems.filter { it.text.isNotBlank() }
            if (previewItems.isNotEmpty()) {
                if (note.title.isNotBlank() || note.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    previewItems.take(4).forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (item.isChecked) {
                                    Icons.Outlined.CheckBox
                                } else {
                                    Icons.Outlined.CheckBoxOutlineBlank
                                },
                                contentDescription = null,
                                tint = if (item.isChecked) RivoColors.Blue else RivoColors.Muted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (item.isChecked) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                ),
                                color = if (item.isChecked) RivoColors.Muted else RivoColors.Navy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (previewItems.size > 4) {
                        Text(
                            text = "+${previewItems.size - 4} more items",
                            style = MaterialTheme.typography.labelSmall,
                            color = RivoColors.Muted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RivoColors.Background.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, RivoColors.Outline)
                ) {
                    Text(
                        text = note.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = RivoColors.Slate,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = NoteFormatter.formatTimestamp(note.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = RivoColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExpandableNoteFab(
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onNewNote: () -> Unit,
    onNewChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fabRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = RivoMotion.floatBouncySpring,
        label = "fab_rotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(RivoMotion.floatBouncySpring) +
                scaleIn(initialScale = 0.8f, animationSpec = RivoMotion.floatBouncySpring) +
                expandVertically(animationSpec = RivoMotion.bouncySpring()),
            exit = fadeOut(RivoMotion.floatBouncySpring) +
                scaleOut(targetScale = 0.8f, animationSpec = RivoMotion.floatBouncySpring) +
                shrinkVertically(animationSpec = RivoMotion.bouncySpring())
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FabActionPill(
                    label = "New Checklist",
                    icon = Icons.Outlined.CheckBox,
                    onClick = onNewChecklist
                )
                FabActionPill(
                    label = "New Note",
                    icon = Icons.Outlined.EditNote,
                    onClick = onNewNote
                )
            }
        }

        FloatingActionButton(
            onClick = onToggleExpand,
            shape = CircleShape,
            containerColor = RivoColors.Blue,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp,
                pressedElevation = 10.dp
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = if (expanded) "Close actions" else "Create note or checklist",
                modifier = Modifier
                    .size(26.dp)
                    .rotate(fabRotation)
            )
        }
    }
}

@Composable
private fun FabActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    GlassSurface(
        shape = RoundedCornerShape(50),
        shadowElevation = 6.dp,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RivoColors.Blue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = RivoColors.Navy
            )
        }
    }
}
