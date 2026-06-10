package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.entity.UserFollowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserFollowDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllFollows(follow: List<UserFollowEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(follow: UserFollowEntity)

    @Delete
    suspend fun deleteFollow(follow: UserFollowEntity)

    @Query("""
        SELECT u.*
        FROM user_follow AS uf 
        INNER JOIN user AS u ON uf.followed_id = u.id
        WHERE uf.follower_id = :userId
    """)
    fun getFollowed(userId: Long): Flow<List<UserEntity>>

    @Query("""
        SELECT DISTINCT u.* FROM user u
        INNER JOIN user_follow uf ON (u.id = uf.followed_id AND uf.follower_id = :userId)
                                  OR (u.id = uf.follower_id AND uf.followed_id = :userId)
    """)
    fun getAllRelatedUsers(userId: Long): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM user_follow WHERE followed_id = :userId")
    fun getFollowersCount(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_follow WHERE follower_id = :userId")
    fun getFollowingCount(userId: Long): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM user_follow WHERE follower_id = :followerId AND followed_id = :followedId)")
    fun isFollowing(followerId: Long, followedId: Long): Flow<Boolean>

    @Query("SELECT followed_id FROM user_follow WHERE follower_id = :userId")
    fun getFollowedIds(userId: Long): Flow<List<Long>>
}
