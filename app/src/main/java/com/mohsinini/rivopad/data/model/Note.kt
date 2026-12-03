package com.mohsinini.rivopad.data.model

data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val checklistItems: List<ChecklistItem> = emptyList(),
    val category: NoteCategory = NoteCategory.PERSONAL,
    val tint: NoteTint = NoteTint.WHITE,
    val isPinned: Boolean = false,
    val isChecklistNote: Boolean = false,
    val isTrashed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val trashedAt: Long? = null
) {
    val hasContent: Boolean
        get() = title.isNotBlank() ||
            content.isNotBlank() ||
            checklistItems.any { it.text.isNotBlank() }

    val hasChecklist: Boolean
        get() = isChecklistNote || checklistItems.isNotEmpty()
}
