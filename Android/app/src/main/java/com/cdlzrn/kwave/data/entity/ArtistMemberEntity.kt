package com.cdlzrn.kwave.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "artist_member",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["artist_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["artist_id"])]
)
data class ArtistMemberEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")            val id: Long = 0L,
    @ColumnInfo(name = "artist_id")     val artistId: Long,
    @ColumnInfo(name = "name")          val name: String,
    @ColumnInfo(name = "real_name")     val realName: String = "",
    @ColumnInfo(name = "role")          val role: String = "",
    @ColumnInfo(name = "birthday")      val birthday: LocalDate,
    @ColumnInfo(name = "avatar_uri")    val avatarUri: String? = null,
)
