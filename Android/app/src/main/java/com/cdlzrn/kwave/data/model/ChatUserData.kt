package com.cdlzrn.kwave.data.model

data class ChatUserData(
    val userId: Long,
    val userName: String,
    val avatarRes: Int? = null
)
