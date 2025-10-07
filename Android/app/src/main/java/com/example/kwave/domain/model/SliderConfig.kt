package com.example.kwave.domain.model

data class SliderConfig(
    val label: String,
    val isHaveArrow: Boolean = false,
    val items: List<SliderItem>,
    val onClickToArrow: () -> Unit = {},
)