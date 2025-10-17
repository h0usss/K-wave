package com.cdlzrn.kwave.domain.model

import java.time.LocalDateTime

data class PostCartItem (
    val author: Author,
    val time: LocalDateTime,
    val text: String,
    val image: Int,
    val countLike: Int = 0,
    val countComment: Int = 0,
    val countRepost: Int = 0,
)