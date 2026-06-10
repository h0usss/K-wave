package com.cdlzrn.kwave.data.converter

import androidx.room.TypeConverter
import com.cdlzrn.kwave.data.enums.Gender

open class GenderConverter {
    @TypeConverter
    fun fromGender(gender: Gender?): String? = gender?.name

    @TypeConverter
    fun toGender(value: String?): Gender? {
        return value?.let { Gender.valueOf(it) }
    }
}
