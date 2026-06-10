package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.enums.Gender
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.data.model.UserForProductData
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert
    suspend fun create(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(users: List<UserEntity>): List<Long>

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("""
        DELETE FROM user WHERE id = :userId
    """)
    suspend fun deleteUserById(userId: Long)

    @Query("""
        SELECT *
        FROM user
    """)
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("""
        SELECT
            u.id AS id,
            u.name AS name,
            u.rate AS rate,
            u.avatar_uri AS avatarUri
        FROM user AS u
        WHERE id = :userId
    """)
    fun getFlowUserByIdForProduct(userId: Long): Flow<UserForProductData>

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.id = :id
    """)
    suspend fun getUserById(id: Long): UserEntity?

    @Query("""
        SELECT *
        FROM user
        WHERE nick_name = :login OR mail = :login
    """)
    suspend fun getUserByLogin(login: String): UserEntity?

    @Query("""
        SELECT
            u.id AS id,
            u.name AS name,
            u.mail AS mail,
            u.nick_name AS nickName,
            u.rate AS rate,
            u.date_of_birth AS dateOfBirth,
            u.is_group AS isGroup,
            u.is_artist AS isArtist,
            u.gender AS gender,
            u.description AS description,
            u.phone AS phone,
            u.last_nick_change_date AS lastNickChangeDate,
            u.avatar_uri AS avatarUri
        FROM user AS u
        WHERE u.id = :id
    """)
    fun getUserDataById(id: Long): Flow<UserData?>

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.mail = :mail
    """)
    suspend fun getUserByEmail(mail: String): UserEntity?

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.nick_name = :nickName
    """)
    suspend fun getUserByNickName(nickName: String): UserEntity?

    @Query("""
        SELECT *
        FROM user
        WHERE is_artist
    """)
    fun getArtists(): Flow<List<UserEntity>>

    @Query("""
        SELECT *
        FROM user
        WHERE id IN (:ids)
    """)
    fun getUserByIds(ids: List<Long>): List<UserEntity>

    @Query("""
        SELECT
            u.id AS id,
            u.name AS name,
            u.mail AS mail,
            u.nick_name AS nickName,
            u.rate AS rate,
            u.date_of_birth AS dateOfBirth,
            u.is_group AS isGroup,
            u.is_artist AS isArtist,
            u.gender AS gender,
            u.description AS description,
            u.phone AS phone,
            u.last_nick_change_date AS lastNickChangeDate,
            u.avatar_uri AS avatarUri
            
        FROM user_follow AS f1
        INNER JOIN user_follow AS f2 ON f1.followed_id = f2.follower_id
        INNER JOIN user AS u ON u.id = f1.followed_id
        
        WHERE f1.follower_id = :userId 
            AND f2.followed_id = :userId
    """)
    fun getFriendUserById(userId: Long): Flow<List<UserData>>

    @Query("""
        SELECT
            u.id AS id,
            u.name AS name,
            u.mail AS mail,
            u.nick_name AS nickName,
            u.rate AS rate,
            u.date_of_birth AS dateOfBirth,
            u.is_group AS isGroup,
            u.is_artist AS isArtist,
            u.gender AS gender,
            u.description AS description,
            u.phone AS phone,
            u.last_nick_change_date AS lastNickChangeDate,
            u.avatar_uri AS avatarUri
        FROM user AS u
        WHERE u.id IN (:ids)
    """)
    fun getUserDataByIds(ids: List<Long>): Flow<List<UserData>>

    @Query("""
        SELECT * FROM user WHERE phone = :phone
    """)
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("""
        UPDATE user SET is_artist = :isArtist, is_group = :isGroup, gender = :gender, description = :description WHERE id = :userId
    """)
    suspend fun updateArtistData(userId: Long, isArtist: Boolean, isGroup: Boolean, gender: Gender?, description: String)

    @Query("""
        UPDATE user SET gender = :gender WHERE id = :userId
    """)
    suspend fun updateGender(userId: Long, gender: Gender?)
}
