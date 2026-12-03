package com.mohsinini.rivopad.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mohsinini.rivopad.data.repository.NoteRepository
import com.mohsinini.rivopad.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val totalNotesCount: Int = 0,
    val pinnedNotesCount: Int = 0,
    val trashCount: Int = 0,
    val isGridView: Boolean = true
)

class SettingsViewModel(
    noteRepository: NoteRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        noteRepository.observeActiveCount(),
        noteRepository.observePinnedCount(),
        noteRepository.observeTrashCount(),
        preferencesRepository.isGridView
    ) { active, pinned, trash, isGrid ->
        SettingsUiState(
            totalNotesCount = active,
            pinnedNotesCount = pinned,
            trashCount = trash,
            isGridView = isGrid
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState(isGridView = preferencesRepository.isGridView.value)
    )

    fun setGridView(enabled: Boolean) {
        preferencesRepository.setGridView(enabled)
    }

    class Factory(
        private val noteRepository: NoteRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(noteRepository, preferencesRepository) as T
        }
    }
}
