package com.cdlzrn.kwave.data.model

import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.enums.ProductStatus

data class ProductData (
    val id: Long,
    val image: String,
    val price: Int,
    val name: String,
    val sellerId: Long,
    val currency: Currency,
    val description: String,
    val deliveryDescription: String = "",
    val deliveryPrice: Int = 0,
    val dayBeforeDelivery: Int = 0,
    val categories: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val status: ProductStatus = ProductStatus.ACTIVE,
)