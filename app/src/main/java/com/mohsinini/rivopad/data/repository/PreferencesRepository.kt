package com.mohsinini.rivopad.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isGridView = MutableStateFlow(prefs.getBoolean(KEY_IS_GRID_VIEW, true))
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
        if (key == KEY_IS_GRID_VIEW) {
            _isGridView.value = shared.getBoolean(KEY_IS_GRID_VIEW, true)
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun setGridView(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_GRID_VIEW, enabled).apply()
        _isGridView.value = enabled
    }

    fun toggleGridView() {
        setGridView(!_isGridView.value)
    }

    private companion object {
        const val PREFS_NAME = "rivopad_preferences"
        const val KEY_IS_GRID_VIEW = "is_grid_view"
    }
}
