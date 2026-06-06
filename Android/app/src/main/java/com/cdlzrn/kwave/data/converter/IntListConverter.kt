package com.cdlzrn.kwave.data.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

class IntListConverter {
    @TypeConverter
    fun fromList(value: List<Int>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toList(value: String): List<Int> {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
