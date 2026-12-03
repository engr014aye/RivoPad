package com.mohsinini.rivopad.util

import com.mohsinini.rivopad.data.model.ChecklistItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object NoteFormatter {

    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val sameYearFormatter = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.getDefault())
    private val fullFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

    fun formatTimestamp(epochMillis: Long): String {
        val zone = ZoneId.systemDefault()
        val dateTime = Instant.ofEpochMilli(epochMillis).atZone(zone)
        val today = LocalDate.now(zone)
        val date = dateTime.toLocalDate()

        return when {
            date == today -> "Today, ${dateTime.format(timeFormatter)}"
            date == today.minusDays(1) -> "Yesterday, ${dateTime.format(timeFormatter)}"
            date.year == today.year -> dateTime.format(sameYearFormatter)
            else -> dateTime.format(fullFormatter)
        }
    }

    fun formatShareText(
        title: String,
        content: String,
        checklistItems: List<ChecklistItem>
    ): String {
        return buildString {
            if (title.isNotBlank()) {
                appendLine(title.trim())
            }
            if (content.isNotBlank()) {
                if (isNotEmpty()) appendLine()
                appendLine(content.trimEnd())
            }
            val validItems = checklistItems.filter { it.text.isNotBlank() }
            if (validItems.isNotEmpty()) {
                if (isNotEmpty()) appendLine()
                validItems.forEach { item ->
                    val box = if (item.isChecked) "[x]" else "[ ]"
                    appendLine("$box ${item.text.trim()}")
                }
            }
        }.trim()
    }
}
