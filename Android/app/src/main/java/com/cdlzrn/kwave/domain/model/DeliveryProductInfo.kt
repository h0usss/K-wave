package com.cdlzrn.kwave.domain.model

data class DeliveryProductInfo(
    val id: Long,
    val name: String,
    val imageResID: Int,
    val productPrice: Int,
    val deliveryPrice: Int,
    val currency: Currency,
    val dayForDelivery: Int
)