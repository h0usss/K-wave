package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.cdlzrn.kwave.data.enums.Gender
import java.time.LocalDate

@Entity(
    tableName = "user",
    indices = [
        Index(value = ["mail"], unique = true),
        Index(value = ["nick_name"], unique = true),
        Index(value = ["phone"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")                    val id: Long = 0L,

    @ColumnInfo(name = "name")                  val name: String,
    @ColumnInfo(name = "avatar_uri")            val avatarUri: String? = null,
    @ColumnInfo(name = "mail")                  val mail: String?,
    @ColumnInfo(name = "rate")                  val rate: Float = 0f,
    @ColumnInfo(name = "nick_name")             val nickName: String,
    @ColumnInfo(name = "password_hash")         val passwordHash: String,
    @ColumnInfo(name = "date_of_birth")         val dateOfBirth: LocalDate,
    @ColumnInfo(name = "is_artist")             val isArtist: Boolean = false,
    @ColumnInfo(name = "is_group")              val isGroup: Boolean = false,
    @ColumnInfo(name = "gender")                val gender: Gender? = null,
    @ColumnInfo(name = "description")           val description: String = "",
    @ColumnInfo(name = "phone")                 val phone: String? = null,
    @ColumnInfo(name = "last_nick_change_date") val lastNickChangeDate: Long? = null,
)
