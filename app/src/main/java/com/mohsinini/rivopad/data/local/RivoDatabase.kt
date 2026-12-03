package com.mohsinini.rivopad.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(ChecklistConverter::class)
abstract class RivoDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: RivoDatabase? = null

        fun getInstance(context: Context): RivoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RivoDatabase::class.java,
                    "rivopad_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
