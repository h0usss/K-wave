package com.cdlzrn.kwave.domain.model

data class InterestItem(
    val id: Int,
    val name: String,
    val imageResId: Int,
    var isSelected: Boolean = false
)