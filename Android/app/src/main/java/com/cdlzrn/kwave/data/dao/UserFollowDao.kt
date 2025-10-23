package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.entity.UserFollowStaging
import kotlinx.coroutines.flow.Flow

@Dao
interface UserFollowDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllFollows(follow: List<UserFollowStaging>)

    @Query("""
        SELECT u.*
        FROM user_follow_staging AS uf 
        INNER JOIN user AS u ON uf.followedId = u.id
        WHERE uf.followerId = :userId
    """)
    fun getFollowed(userId: Long): Flow<List<UserEntity>>
}