package com.cdlzrn.kwave.data.model

import java.time.LocalDateTime

data class MessageData (
    val text: String,
    val date: LocalDateTime,
    val avatarRes: Int? = null,
    val userId: Long = -1L,
)
