package com.cdlzrn.kwave.data.model

data class UserForProductData(
    val id: Long,
    val name: String,
    val rate: Float,
    val avatarUri: String? = null,
)