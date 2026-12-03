package com.mohsinini.rivopad.ui.editor

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohsinini.rivopad.data.model.ChecklistItem
import com.mohsinini.rivopad.data.model.NoteCategory
import com.mohsinini.rivopad.data.model.NoteTint
import com.mohsinini.rivopad.ui.components.GlassSurface
import com.mohsinini.rivopad.ui.components.RivoMotion
import com.mohsinini.rivopad.ui.theme.RivoColors
import com.mohsinini.rivopad.util.NoteFormatter
import kotlinx.coroutines.launch

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val animatedBg by animateColorAsState(
        targetValue = Color(uiState.tint.colorHex),
        animationSpec = RivoMotion.colorBouncySpring,
        label = "editor_tint_bg"
    )

    BackHandler {
        viewModel.saveNow()
        onNavigateBack()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.saveNow()
    }

    Scaffold(
        containerColor = animatedBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .imePadding()
                .navigationBarsPadding()
        ) {
            EditorTopBar(
                isPinned = uiState.isPinned,
                canDelete = uiState.noteId > 0L || uiState.hasContent,
                onBackClick = {
                    viewModel.saveNow()
                    onNavigateBack()
                },
                onTogglePin = viewModel::onTogglePin,
                onShareClick = {
                    val shareText = NoteFormatter.formatShareText(
                        title = uiState.title,
                        content = uiState.content,
                        checklistItems = uiState.checklistItems
                    )
                    if (shareText.isBlank()) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Add some text before sharing")
                        }
                    } else {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, uiState.title.ifBlank { "RivoPad Note" })
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share via"))
                    }
                },
                onDeleteClick = {
                    viewModel.moveToTrashAndClose(onDone = onNavigateBack)
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                // Title Input
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (uiState.title.isEmpty()) {
                        Text(
                            text = "Title",
                            style = MaterialTheme.typography.headlineMedium,
                            color = RivoColors.Muted.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        textStyle = MaterialTheme.typography.headlineMedium.copy(color = RivoColors.Navy),
                        cursorBrush = SolidColor(RivoColors.Blue),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Last edited ${NoteFormatter.formatTimestamp(uiState.updatedAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RivoColors.Muted
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category Tag Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(NoteCategory.entries, key = { it.name }) { category ->
                        val selected = category == uiState.category
                        val bg by animateColorAsState(
                            targetValue = if (selected) RivoColors.Blue else Color.White.copy(alpha = 0.72f),
                            animationSpec = RivoMotion.colorBouncySpring,
                            label = "cat_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) Color.White else RivoColors.Slate,
                            animationSpec = RivoMotion.colorBouncySpring,
                            label = "cat_fg"
                        )
                        Surface(
                            onClick = { viewModel.onCategoryChange(category) },
                            shape = RoundedCornerShape(50),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) RivoColors.Blue else RivoColors.Outline
                            )
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Body Note Field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    if (uiState.content.isEmpty()) {
                        Text(
                            text = if (uiState.isChecklistNote) {
                                "Optional notes..."
                            } else {
                                "Start writing your note..."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = RivoColors.Muted.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = uiState.content,
                        onValueChange = viewModel::onContentChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = RivoColors.Navy),
                        cursorBrush = SolidColor(RivoColors.Blue),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Interactive Checklist Section
                if (uiState.isChecklistNote || uiState.checklistItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CHECKLIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = RivoColors.Muted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.checklistItems.forEach { item ->
                            ChecklistRow(
                                item = item,
                                requestFocus = uiState.focusChecklistItemId == item.id,
                                onFocusHandled = viewModel::clearFocusRequest,
                                onToggle = { viewModel.onToggleChecklistItem(item.id) },
                                onTextChange = { text ->
                                    viewModel.onChecklistItemTextChange(item.id, text)
                                },
                                onAddNext = { viewModel.onAddChecklistItem(afterItemId = item.id) },
                                onDelete = { viewModel.onRemoveChecklistItem(item.id) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        onClick = { viewModel.onAddChecklistItem() },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, RivoColors.Outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = RivoColors.Blue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add item",
                                style = MaterialTheme.typography.labelLarge,
                                color = RivoColors.Blue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Bottom Glassmorphic Tint Selector & Checklist Trigger
            EditorBottomToolbar(
                selectedTint = uiState.tint,
                onSelectTint = viewModel::onTintChange,
                onAddChecklistItem = {
                    if (uiState.checklistItems.isEmpty()) {
                        viewModel.onEnableChecklist()
                    } else {
                        viewModel.onAddChecklistItem()
                    }
                }
            )
        }
    }
}

@Composable
private fun EditorTopBar(
    isPinned: Boolean,
    canDelete: Boolean,
    onBackClick: () -> Unit,
    onTogglePin: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val pinScale by animateFloatAsState(
        targetValue = if (isPinned) 1.15f else 1f,
        animationSpec = RivoMotion.floatBouncySpring,
        label = "pin_scale"
    )

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Save and go back",
                    tint = RivoColors.Navy
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (isPinned) "Unpin note" else "Pin note",
                    tint = if (isPinned) RivoColors.Blue else RivoColors.Navy,
                    modifier = Modifier.graphicsLayer {
                        scaleX = pinScale
                        scaleY = pinScale
                    }
                )
            }

            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share note",
                    tint = RivoColors.Navy
                )
            }

            if (canDelete) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Move to Trash",
                        tint = RivoColors.Danger
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    item: ChecklistItem,
    requestFocus: Boolean,
    onFocusHandled: () -> Unit,
    onToggle: () -> Unit,
    onTextChange: (String) -> Unit,
    onAddNext: () -> Unit,
    onDelete: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            focusRequester.requestFocus()
            onFocusHandled()
        }
    }

    val checkScale by animateFloatAsState(
        targetValue = if (item.isChecked) 1.08f else 1f,
        animationSpec = RivoMotion.floatBouncySpring,
        label = "check_bounce"
    )
    val boxFill by animateColorAsState(
        targetValue = if (item.isChecked) RivoColors.Blue else Color.White,
        animationSpec = RivoMotion.colorBouncySpring,
        label = "check_fill"
    )
    val textColor by animateColorAsState(
        targetValue = if (item.isChecked) RivoColors.Muted else RivoColors.Navy,
        animationSpec = RivoMotion.colorBouncySpring,
        label = "check_text_color"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.65f))
            .border(1.dp, RivoColors.Outline.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = checkScale
                    scaleY = checkScale
                }
                .clip(RoundedCornerShape(7.dp))
                .background(boxFill)
                .border(
                    width = 1.5.dp,
                    color = if (item.isChecked) RivoColors.Blue else RivoColors.Muted,
                    shape = RoundedCornerShape(7.dp)
                )
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            if (item.isChecked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Checked",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (item.text.isEmpty()) {
                Text(
                    text = "Checklist item...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = RivoColors.Muted.copy(alpha = 0.65f)
                )
            }
            BasicTextField(
                value = item.text,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = textColor,
                    textDecoration = if (item.isChecked) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                ),
                cursorBrush = SolidColor(RivoColors.Blue),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { onAddNext() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Delete item",
                tint = RivoColors.Muted,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun EditorBottomToolbar(
    selectedTint: NoteTint,
    onSelectTint: (NoteTint) -> Unit,
    onAddChecklistItem: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NoteTint.entries.forEach { tint ->
                    val isSelected = tint == selectedTint
                    val swatchScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.16f else 1f,
                        animationSpec = RivoMotion.floatBouncySpring,
                        label = "swatch_scale"
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = swatchScale
                                scaleY = swatchScale
                            }
                            .clip(CircleShape)
                            .background(Color(tint.colorHex))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) RivoColors.Blue else Color(tint.borderHex),
                                shape = CircleShape
                            )
                            .clickable { onSelectTint(tint) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = tint.label,
                                tint = RivoColors.Blue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onAddChecklistItem,
                shape = RoundedCornerShape(50),
                color = RivoColors.BlueSoft,
                border = BorderStroke(1.dp, RivoColors.Blue.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckBox,
                        contentDescription = null,
                        tint = RivoColors.Blue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Checklist",
                        style = MaterialTheme.typography.labelLarge,
                        color = RivoColors.Blue
                    )
                }
            }
        }
    }
}
