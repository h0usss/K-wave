package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_view",
    indices = [Index(value = ["product_id", "user_id"], unique = true)]
)
data class ProductViewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Long = 0L,
    @ColumnInfo(name = "product_id") val productId: Long,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
)
