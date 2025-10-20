package com.cdlzrn.kwave.data.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "user_follow_staging",
    primaryKeys = ["followerId", "followedId"],
    indices = [Index(value = ["followedId"])]
)
data class UserFollowStaging(
    val followerId: Long,
    val followedId: Long
)