package com.cdlzrn.kwave.domain.model

import com.cdlzrn.kwave.R

sealed interface SliderItem

data class ShopCardItem(
    val id: Int = 0,
    val price: Int = 9999,
    val name: String = "Aboba",
    val currency: Char = '$',
    val imageResId: Int = R.drawable.ic_launcher_background,
): SliderItem

data class ArtistCardItem(
    val id: Int = 0,
    val name: String = "Aboba",
    val imageResId: Int = R.drawable.ic_launcher_background,
): SliderItem

data class ArtistCircleCardItem(
    val id: Int = 0,
    val name: String = "",
    val imageResId: Int = -1,
): SliderItem