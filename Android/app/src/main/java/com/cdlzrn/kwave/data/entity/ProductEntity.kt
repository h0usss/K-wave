package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.enums.ProductStatus

@Entity(tableName = "product")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")            val id: Long = 0L,

    @ColumnInfo(name = "name")          val name: String,
    @ColumnInfo(name = "image")         val image: String,
    @ColumnInfo(name = "price")         val price: Int,
    @ColumnInfo(name = "currency")      val currency: Currency,
    @ColumnInfo(name = "description")   val description: String,
    @ColumnInfo(name = "delivery_price") val deliveryPrice: Int,
    @ColumnInfo(name = "day_before_delivery") val dayBeforeDelivery: Int,
    @ColumnInfo(name = "delivery_description") val deliveryDescription: String = "",

    @ColumnInfo(name = "categories")    val categories: List<String> = emptyList(),
    @ColumnInfo(name = "images")        val images: List<String> = emptyList(),
    @ColumnInfo(name = "status")        val status: ProductStatus = ProductStatus.ACTIVE,

    @ColumnInfo(name = "seller_id")      val sellerId: Long,
)
