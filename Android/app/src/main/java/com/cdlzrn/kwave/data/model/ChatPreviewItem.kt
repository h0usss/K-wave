package com.cdlzrn.kwave.data.model

//TODO: Со временем разобраться
data class ChatPreviewItem(
    val id: Long,
    val avatarUri: String? = null,
    val title: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val type: ChatType
)

enum class ChatType {
    DIALOG, GROUP, ALL
}