package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "privacy_settings",
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["user_id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class PrivacySettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id") val userId: Long,

    @ColumnInfo(name = "phone_visibility", defaultValue = "Все")
    val phoneVisibility: String = "Все",

    @ColumnInfo(name = "photo_visibility", defaultValue = "Все")
    val photoVisibility: String = "Все",

    @ColumnInfo(name = "description_visibility", defaultValue = "Все")
    val descriptionVisibility: String = "Все",

    @ColumnInfo(name = "birthday_visibility", defaultValue = "Все")
    val birthdayVisibility: String = "Все",

    @ColumnInfo(name = "messages_visibility", defaultValue = "Все")
    val messagesVisibility: String = "Все",

    @ColumnInfo(name = "chat_invites_visibility", defaultValue = "Все")
    val chatInvitesVisibility: String = "Все",

    @ColumnInfo(name = "message_forwarding_visibility", defaultValue = "Все")
    val messageForwardingVisibility: String = "Все",

    @ColumnInfo(name = "saved_visibility", defaultValue = "Все")
    val savedVisibility: String = "Все",

    @ColumnInfo(name = "posts_visibility", defaultValue = "Все")
    val postsVisibility: String = "Все",

    @ColumnInfo(name = "repost_visibility", defaultValue = "Все")
    val repostVisibility: String = "Все"
)
