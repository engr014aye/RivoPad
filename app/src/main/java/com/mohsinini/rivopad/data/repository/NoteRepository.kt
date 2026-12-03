package com.mohsinini.rivopad.data.repository

import com.mohsinini.rivopad.data.local.NoteDao
import com.mohsinini.rivopad.data.local.NoteEntity
import com.mohsinini.rivopad.data.model.Note
import com.mohsinini.rivopad.data.model.NoteCategory
import com.mohsinini.rivopad.data.model.NoteTint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepository(private val noteDao: NoteDao) {

    fun observeActiveNotes(): Flow<List<Note>> =
        noteDao.observeActiveNotes().map { list -> list.map { it.toDomain() } }

    fun observeTrashedNotes(): Flow<List<Note>> =
        noteDao.observeTrashedNotes().map { list -> list.map { it.toDomain() } }

    fun observeActiveCount(): Flow<Int> = noteDao.observeActiveCount()

    fun observePinnedCount(): Flow<Int> = noteDao.observePinnedCount()

    fun observeTrashCount(): Flow<Int> = noteDao.observeTrashCount()

    suspend fun getNoteById(noteId: Long): Note? =
        noteDao.getNoteById(noteId)?.toDomain()

    suspend fun saveNote(note: Note): Long {
        val now = System.currentTimeMillis()
        val sanitizedChecklist = note.checklistItems.filter { it.text.isNotBlank() }
        val sanitized = note.copy(
            title = note.title.trim(),
            content = note.content.trimEnd(),
            checklistItems = sanitizedChecklist,
            updatedAt = now
        )
        return if (sanitized.id == 0L) {
            noteDao.insertNote(sanitized.copy(createdAt = now).toEntity())
        } else {
            noteDao.updateNote(sanitized.toEntity())
            sanitized.id
        }
    }

    suspend fun togglePin(noteId: Long, isPinned: Boolean) {
        noteDao.updatePinned(noteId = noteId, isPinned = isPinned, updatedAt = System.currentTimeMillis())
    }

    suspend fun moveToTrash(noteId: Long) {
        noteDao.moveToTrash(noteId = noteId, trashedAt = System.currentTimeMillis())
    }

    suspend fun restoreFromTrash(noteId: Long) {
        noteDao.restoreFromTrash(noteId = noteId)
    }

    suspend fun deletePermanently(noteId: Long) {
        noteDao.deletePermanently(noteId = noteId)
    }

    suspend fun emptyTrash() {
        noteDao.emptyTrash()
    }

    private fun NoteEntity.toDomain(): Note = Note(
        id = id,
        title = title,
        content = content,
        checklistItems = checklistItems,
        category = NoteCategory.fromStorage(category),
        tint = NoteTint.fromStorage(tint),
        isPinned = isPinned,
        isChecklistNote = isChecklistNote,
        isTrashed = isTrashed,
        createdAt = createdAt,
        updatedAt = updatedAt,
        trashedAt = trashedAt
    )

    private fun Note.toEntity(): NoteEntity = NoteEntity(
        id = id,
        title = title,
        content = content,
        checklistItems = checklistItems,
        category = category.name,
        tint = tint.name,
        isPinned = isPinned,
        isChecklistNote = isChecklistNote,
        isTrashed = isTrashed,
        createdAt = createdAt,
        updatedAt = updatedAt,
        trashedAt = trashedAt
    )
}
