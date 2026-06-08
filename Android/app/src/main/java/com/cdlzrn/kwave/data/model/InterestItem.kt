package com.cdlzrn.kwave.data.model

data class InterestItem(
    val id: Long,
    val name: String,
    val avatarUri: String?,
    var isSelected: Boolean = false
)