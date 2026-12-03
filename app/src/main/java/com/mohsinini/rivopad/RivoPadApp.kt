package com.mohsinini.rivopad

import android.app.Application
import com.mohsinini.rivopad.data.local.RivoDatabase
import com.mohsinini.rivopad.data.repository.NoteRepository
import com.mohsinini.rivopad.data.repository.PreferencesRepository

class AppContainer(application: Application) {
    private val database: RivoDatabase by lazy {
        RivoDatabase.getInstance(application)
    }

    val noteRepository: NoteRepository by lazy {
        NoteRepository(database.noteDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(application)
    }
}

class RivoPadApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
