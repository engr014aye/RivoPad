package com.mohsinini.rivopad.data.local

import androidx.room.TypeConverter
import com.mohsinini.rivopad.data.model.ChecklistItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ChecklistConverter {

    @TypeConverter
    fun fromChecklist(items: List<ChecklistItem>?): String {
        if (items.isNullOrEmpty()) return "[]"
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("isChecked", item.isChecked)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toChecklist(raw: String?): List<ChecklistItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        ChecklistItem(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            text = obj.optString("text", ""),
                            isChecked = obj.optBoolean("isChecked", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
