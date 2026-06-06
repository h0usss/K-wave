package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "review",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["author_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("author_id"), Index("product_id")]
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")                val id: Long = 0L,
    @ColumnInfo(name = "author_id")         val authorId: Long,
    @ColumnInfo(name = "product_id")        val productId: Long,
    @ColumnInfo(name = "rating")            val rating: Int,
    @ColumnInfo(name = "text")              val text: String,
    @ColumnInfo(name = "photos")            val photos: List<String>,
    @ColumnInfo(name = "date_of_publication") val dateOfPublication: LocalDateTime = LocalDateTime.now()
)
