package com.cdlzrn.kwave.data.model

import java.time.LocalDateTime

data class ReviewWithAuthor(
    val id: Long,
    val authorId: Long,
    val authorName: String,
    val authorAvatar: Int,
    val productId: Long,
    val rating: Int,
    val text: String,
    val photos: List<Int>,
    val dateOfPublication: LocalDateTime
)
