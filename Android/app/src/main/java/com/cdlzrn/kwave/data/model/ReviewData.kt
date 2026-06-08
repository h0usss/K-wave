package com.cdlzrn.kwave.data.model

import java.time.LocalDateTime

data class ReviewData(
    val id: Long,
    val authorName: String,
    val authorAvatarUri: String?,
    val rating: Int,
    val text: String,
    val photos: List<Int>,
    val date: LocalDateTime
)
