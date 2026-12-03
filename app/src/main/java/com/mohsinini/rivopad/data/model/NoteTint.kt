package com.mohsinini.rivopad.data.model

enum class NoteTint(
    val label: String,
    val colorHex: Long,
    val borderHex: Long
) {
    WHITE("White", 0xFFFFFFFF, 0xFFE2E8F0),
    SOFT_BLUE("Soft Blue", 0xFFEFF6FF, 0xFFBFDBFE),
    SOFT_MINT("Soft Mint", 0xFFECFDF5, 0xFFA7F3D0),
    SOFT_SAND("Soft Sand", 0xFFFEF9E7, 0xFFFDE68A),
    SOFT_LAVENDER("Soft Lavender", 0xFFF5F3FF, 0xFFDDD6FE);

    companion object {
        fun fromStorage(raw: String?): NoteTint {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WHITE
        }
    }
}
