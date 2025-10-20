package com.cdlzrn.kwave.data.model

import com.cdlzrn.kwave.data.enums.Currency

data class ProductItem (
    val id: Long,
    val image: Int,
    val price: Int,
    val name: String,
    val seller: Seller,
    val tags: List<String>,
    val currency: Currency,
    val description: String,
    val comments: List<Comment>,
)