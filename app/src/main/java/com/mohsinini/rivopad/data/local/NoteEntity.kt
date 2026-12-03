package com.mohsinini.rivopad.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mohsinini.rivopad.data.model.ChecklistItem

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["isTrashed", "isPinned", "updatedAt"]),
        Index(value = ["trashedAt"])
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val checklistItems: List<ChecklistItem>,
    val category: String,
    val tint: String,
    val isPinned: Boolean,
    val isChecklistNote: Boolean,
    val isTrashed: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val trashedAt: Long?
)
