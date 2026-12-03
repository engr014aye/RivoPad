package com.mohsinini.rivopad.data.model

enum class NoteCategory(val label: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas"),
    CHECKLISTS("Checklists");

    companion object {
        fun fromStorage(raw: String?): NoteCategory {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERSONAL
        }
    }
}
