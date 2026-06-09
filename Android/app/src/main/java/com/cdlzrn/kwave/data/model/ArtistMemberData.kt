package com.cdlzrn.kwave.data.model

import java.time.LocalDate

data class ArtistMemberData(
    val id: Long,
    val artistId: Long,
    val name: String,
    val realName: String = "",
    val role: String = "",
    val birthday: LocalDate,
    val avatarUri: String? = null,
)
