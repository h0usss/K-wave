package com.cdlzrn.kwave.domain.model

import com.cdlzrn.kwave.R
import java.time.LocalDateTime

data class PostCartItem (
    val author: Author = Author(avatar = R.drawable.bts, name = "BTS | 방탕소년단"),
    val time: LocalDateTime,
    val text: String,
    val image: Int,
    val countLike: Int = 0,
    val countComment: Int = 0,
    val countRepost: Int = 0,
)