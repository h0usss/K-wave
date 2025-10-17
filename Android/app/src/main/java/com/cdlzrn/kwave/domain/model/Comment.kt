package com.cdlzrn.kwave.domain.model

data class Comment(
    val id: Long,
    val user: User,
    val rate: Int,
    val text: String,
    val images: List<Int>
)