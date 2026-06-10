package com.cdlzrn.kwave.data.model

import com.cdlzrn.kwave.data.enums.Gender
import java.time.LocalDate

data class UserData(
    val id: Long,
    val name: String,
    val mail: String?,
    val nickName: String,
    val rate: Float,
    val dateOfBirth: LocalDate,
    val isArtist: Boolean = false,
    val isGroup: Boolean = false,
    val gender: Gender? = null,
    val description: String = "",
    val phone: String? = null,
    val lastNickChangeDate: Long? = null,
    val avatarUri: String? = null,
)
