package com.cdlzrn.kwave.data.model

import java.time.LocalDate

data class UserData(
    val id: Long,
    val name: String,
    val avatar: Int,
    val mail: String?,
    val nickName: String?,
    val rate: Float,
    val dateOfBirth: LocalDate,
    val isArtist: Boolean = false,
    val isGroup: Boolean = false,
    val description: String = "",
)
