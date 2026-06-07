package com.cdlzrn.kwave.data.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

class FloatListConverter {
    @TypeConverter
    fun fromList(value: List<Float>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toList(value: String): List<Float> {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
