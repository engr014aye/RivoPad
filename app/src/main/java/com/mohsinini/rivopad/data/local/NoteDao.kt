package com.mohsinini.rivopad.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE isTrashed = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isTrashed = 1 ORDER BY trashedAt DESC, updatedAt DESC")
    fun observeTrashedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT COUNT(*) FROM notes WHERE isTrashed = 0")
    fun observeActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notes WHERE isTrashed = 0 AND isPinned = 1")
    fun observePinnedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notes WHERE isTrashed = 1")
    fun observeTrashCount(): Flow<Int>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("UPDATE notes SET isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :noteId")
    suspend fun updatePinned(noteId: Long, isPinned: Boolean, updatedAt: Long)

    @Query("UPDATE notes SET isTrashed = 1, trashedAt = :trashedAt WHERE id = :noteId")
    suspend fun moveToTrash(noteId: Long, trashedAt: Long)

    @Query("UPDATE notes SET isTrashed = 0, trashedAt = NULL WHERE id = :noteId")
    suspend fun restoreFromTrash(noteId: Long)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deletePermanently(noteId: Long)

    @Query("DELETE FROM notes WHERE isTrashed = 1")
    suspend fun emptyTrash()
}
