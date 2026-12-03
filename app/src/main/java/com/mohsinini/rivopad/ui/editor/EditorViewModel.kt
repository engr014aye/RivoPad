package com.mohsinini.rivopad.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mohsinini.rivopad.data.model.ChecklistItem
import com.mohsinini.rivopad.data.model.Note
import com.mohsinini.rivopad.data.model.NoteCategory
import com.mohsinini.rivopad.data.model.NoteTint
import com.mohsinini.rivopad.data.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class EditorUiState(
    val noteId: Long = 0L,
    val title: String = "",
    val content: String = "",
    val checklistItems: List<ChecklistItem> = emptyList(),
    val category: NoteCategory = NoteCategory.PERSONAL,
    val tint: NoteTint = NoteTint.WHITE,
    val isPinned: Boolean = false,
    val isChecklistNote: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isLoaded: Boolean = false,
    val isDeleted: Boolean = false,
    val focusChecklistItemId: String? = null
) {
    val hasContent: Boolean
        get() = title.isNotBlank() ||
            content.isNotBlank() ||
            checklistItems.any { it.text.isNotBlank() }
}

class EditorViewModel(
    initialNoteId: Long,
    startAsChecklist: Boolean,
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val saveMutex = Mutex()
    private val persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastSavedNote: Note? = null

    init {
        if (initialNoteId > 0L) {
            viewModelScope.launch {
                val existing = noteRepository.getNoteById(initialNoteId)
                if (existing != null) {
                    lastSavedNote = existing
                    _uiState.value = EditorUiState(
                        noteId = existing.id,
                        title = existing.title,
                        content = existing.content,
                        checklistItems = existing.checklistItems,
                        category = existing.category,
                        tint = existing.tint,
                        isPinned = existing.isPinned,
                        isChecklistNote = existing.isChecklistNote,
                        createdAt = existing.createdAt,
                        updatedAt = existing.updatedAt,
                        isLoaded = true
                    )
                } else {
                    val now = System.currentTimeMillis()
                    _uiState.value = EditorUiState(
                        createdAt = now,
                        updatedAt = now,
                        isLoaded = true
                    )
                }
            }
        } else {
            val now = System.currentTimeMillis()
            val starterItems = if (startAsChecklist) {
                listOf(ChecklistItem(text = "", isChecked = false))
            } else {
                emptyList()
            }
            _uiState.value = EditorUiState(
                checklistItems = starterItems,
                category = if (startAsChecklist) NoteCategory.CHECKLISTS else NoteCategory.PERSONAL,
                isChecklistNote = startAsChecklist,
                createdAt = now,
                updatedAt = now,
                isLoaded = true,
                focusChecklistItemId = starterItems.firstOrNull()?.id
            )
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, updatedAt = System.currentTimeMillis()) }
    }

    fun onContentChange(newContent: String) {
        _uiState.update { it.copy(content = newContent, updatedAt = System.currentTimeMillis()) }
    }

    fun onCategoryChange(category: NoteCategory) {
        _uiState.update { it.copy(category = category, updatedAt = System.currentTimeMillis()) }
    }

    fun onTintChange(tint: NoteTint) {
        _uiState.update { it.copy(tint = tint, updatedAt = System.currentTimeMillis()) }
    }

    fun onTogglePin() {
        _uiState.update { it.copy(isPinned = !it.isPinned, updatedAt = System.currentTimeMillis()) }
    }

    fun onEnableChecklist() {
        _uiState.update { state ->
            if (state.checklistItems.isEmpty()) {
                val item = ChecklistItem()
                state.copy(
                    isChecklistNote = true,
                    checklistItems = listOf(item),
                    focusChecklistItemId = item.id,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                state.copy(isChecklistNote = true, updatedAt = System.currentTimeMillis())
            }
        }
    }

    fun onAddChecklistItem(afterItemId: String? = null) {
        _uiState.update { state ->
            val newItem = ChecklistItem()
            val updated = state.checklistItems.toMutableList()
            val index = if (afterItemId != null) {
                updated.indexOfFirst { it.id == afterItemId }.let { if (it >= 0) it + 1 else updated.size }
            } else {
                updated.size
            }
            updated.add(index, newItem)
            state.copy(
                isChecklistNote = true,
                checklistItems = updated,
                focusChecklistItemId = newItem.id,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun onChecklistItemTextChange(itemId: String, newText: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.map { item ->
                if (item.id == itemId) item.copy(text = newText) else item
            }
            state.copy(checklistItems = updated, updatedAt = System.currentTimeMillis())
        }
    }

    fun onToggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.map { item ->
                if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
            }
            state.copy(checklistItems = updated, updatedAt = System.currentTimeMillis())
        }
    }

    fun onRemoveChecklistItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.checklistItems.filterNot { it.id == itemId }
            state.copy(
                checklistItems = updated,
                isChecklistNote = updated.isNotEmpty() || state.isChecklistNote,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun clearFocusRequest() {
        _uiState.update { it.copy(focusChecklistItemId = null) }
    }

    fun saveNow() {
        val snapshot = _uiState.value
        if (!snapshot.isLoaded || snapshot.isDeleted || !snapshot.hasContent) return

        persistenceScope.launch {
            saveMutex.withLock {
                val latest = _uiState.value
                if (latest.isDeleted || !latest.hasContent) return@withLock

                val candidate = latest.toNote()
                val sanitizedChecklist = candidate.checklistItems.filter { it.text.isNotBlank() }
                val normalized = candidate.copy(
                    title = candidate.title.trim(),
                    content = candidate.content.trimEnd(),
                    checklistItems = sanitizedChecklist
                )

                val prev = lastSavedNote
                if (prev != null &&
                    prev.id == normalized.id &&
                    prev.title == normalized.title &&
                    prev.content == normalized.content &&
                    prev.checklistItems == normalized.checklistItems &&
                    prev.category == normalized.category &&
                    prev.tint == normalized.tint &&
                    prev.isPinned == normalized.isPinned &&
                    prev.isChecklistNote == normalized.isChecklistNote
                ) {
                    return@withLock
                }

                val savedId = noteRepository.saveNote(normalized)
                val savedNote = normalized.copy(id = savedId)
                lastSavedNote = savedNote
                _uiState.update { it.copy(noteId = savedId) }
            }
        }
    }

    fun moveToTrashAndClose(onDone: () -> Unit) {
        val currentId = _uiState.value.noteId
        _uiState.update { it.copy(isDeleted = true) }
        if (currentId > 0L) {
            persistenceScope.launch {
                saveMutex.withLock {
                    noteRepository.moveToTrash(currentId)
                }
            }
        }
        onDone()
    }

    override fun onCleared() {
        saveNow()
        super.onCleared()
    }

    private fun EditorUiState.toNote(): Note = Note(
        id = noteId,
        title = title,
        content = content,
        checklistItems = checklistItems,
        category = category,
        tint = tint,
        isPinned = isPinned,
        isChecklistNote = isChecklistNote || checklistItems.any { it.text.isNotBlank() },
        isTrashed = false,
        createdAt = createdAt,
        updatedAt = updatedAt,
        trashedAt = null
    )

    class Factory(
        private val noteId: Long,
        private val startAsChecklist: Boolean,
        private val noteRepository: NoteRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(noteId, startAsChecklist, noteRepository) as T
        }
    }
}
