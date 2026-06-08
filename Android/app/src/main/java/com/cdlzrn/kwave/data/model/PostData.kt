package com.cdlzrn.kwave.data.model

import java.time.LocalDateTime

data class PostData (
    val id: Long,
    val description: String,
    val images: List<String>,
    val time: LocalDateTime,
    val countLike: Int = 0,
    val countComment: Int = 0,
    val countRepost: Int = 0,
    val authorName: String,
    val authorAvatarUri: String?,
    val authorId: Long = 0,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false
)
