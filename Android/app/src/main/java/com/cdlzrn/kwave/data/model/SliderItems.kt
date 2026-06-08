package com.cdlzrn.kwave.data.model

import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.Currency

sealed interface SliderItem

data class ShopCardItem(
    val id: Long = 0L,
    val price: Int = 9999,
    val name: String = "Aboba",
    val currency: Currency = Currency.RUB,
    val imageResId: Int = R.drawable.ic_launcher_background,
    val sellerId: Long = 0L,
): SliderItem

data class CartItem(
    val id: Long = 0L,
    val price: Int = 9999,
    val name: String = "Aboba",
    val sellerName: String,
    val currency: Currency = Currency.RUB,
    val imageResId: Int = R.drawable.ic_launcher_background,
    val countInCart: Int,
    val deliveryPrice: Int,
    val isSelected: Boolean,
): SliderItem

data class ArtistCardItem(
    val id: Long = 0,
    val name: String = "",
    val avatarUri: String? = null,
): SliderItem

data class PurchaseItemData(
    val purchaseId: Long,
    val productId: Long,
    val name: String,
    val price: Int,
    val currency: Currency,
    val image: Int,
    val rating: Int? = null
): SliderItem