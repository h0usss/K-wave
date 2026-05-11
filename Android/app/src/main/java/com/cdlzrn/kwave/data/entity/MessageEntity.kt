package com.cdlzrn.kwave.data.entity

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["sender_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["receiver_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("sender_id"),
        Index("receiver_id")
    ]
)
@RequiresApi(Build.VERSION_CODES.O)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sender_id") val senderId: Long,
    @ColumnInfo(name = "receiver_id") val receiverId: Long,
    val text: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
