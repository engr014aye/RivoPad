package com.mohsinini.rivopad.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mohsinini.rivopad.data.model.Note
import com.mohsinini.rivopad.data.model.NoteCategory
import com.mohsinini.rivopad.data.repository.NoteRepository
import com.mohsinini.rivopad.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HomeFilter(val label: String) {
    ALL("All"),
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas"),
    CHECKLISTS("Checklists")
}

data class HomeUiState(
    val searchQuery: String = "",
    val selectedFilter: HomeFilter = HomeFilter.ALL,
    val isGridView: Boolean = true,
    val pinnedNotes: List<Note> = emptyList(),
    val otherNotes: List<Note> = emptyList(),
    val totalActiveCount: Int = 0,
    val trashCount: Int = 0,
    val isLoading: Boolean = true
) {
    val isEmptyDatabase: Boolean get() = !isLoading && totalActiveCount == 0
    val hasNoResults: Boolean get() = !isLoading && totalActiveCount > 0 && pinnedNotes.isEmpty() && otherNotes.isEmpty()
}

class HomeViewModel(
    private val noteRepository: NoteRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(HomeFilter.ALL)

    val uiState: StateFlow<HomeUiState> = combine(
        noteRepository.observeActiveNotes(),
        searchQuery,
        selectedFilter,
        preferencesRepository.isGridView,
        noteRepository.observeTrashCount()
    ) { notes, query, filter, isGrid, trashCount ->
        val filtered = notes.filter { note ->
            matchesFilter(note, filter) && matchesQuery(note, query)
        }
        val (pinned, others) = filtered.partition { it.isPinned }
        HomeUiState(
            searchQuery = query,
            selectedFilter = filter,
            isGridView = isGrid,
            pinnedNotes = pinned,
            otherNotes = others,
            totalActiveCount = notes.size,
            trashCount = trashCount,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(isGridView = preferencesRepository.isGridView.value)
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(filter: HomeFilter) {
        selectedFilter.value = filter
    }

    fun onToggleViewMode() {
        preferencesRepository.toggleGridView()
    }

    fun onMoveToTrash(noteId: Long) {
        viewModelScope.launch {
            noteRepository.moveToTrash(noteId)
        }
    }

    fun onRestoreFromTrash(noteId: Long) {
        viewModelScope.launch {
            noteRepository.restoreFromTrash(noteId)
        }
    }

    private fun matchesFilter(note: Note, filter: HomeFilter): Boolean {
        return when (filter) {
            HomeFilter.ALL -> true
            HomeFilter.PERSONAL -> note.category == NoteCategory.PERSONAL
            HomeFilter.WORK -> note.category == NoteCategory.WORK
            HomeFilter.IDEAS -> note.category == NoteCategory.IDEAS
            HomeFilter.CHECKLISTS ->
                note.category == NoteCategory.CHECKLISTS ||
                    note.isChecklistNote ||
                    note.checklistItems.isNotEmpty()
        }
    }

    private fun matchesQuery(note: Note, rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        if (note.title.contains(q, ignoreCase = true)) return true
        if (note.content.contains(q, ignoreCase = true)) return true
        return note.checklistItems.any { it.text.contains(q, ignoreCase = true) }
    }

    class Factory(
        private val noteRepository: NoteRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(noteRepository, preferencesRepository) as T
        }
    }
}
