package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.entity.UserWithAllData
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert
    suspend fun create(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(users: List<UserEntity>)

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("""
        SELECT *
        FROM user
    """)
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.id = :id
    """)
    suspend fun getUserById(id: Long): UserEntity?

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.mail = :mail
    """)
    suspend fun getUserByEmail(mail: String): UserEntity?

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.phone = :phone
    """)
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("""
        SELECT * 
        FROM user 
        WHERE user.mail = :nickName
    """)
    suspend fun getUserByNickName(nickName: String): UserEntity?

    @Query("""
        SELECT *
        FROM user
        WHERE is_artist
    """)
    fun getArtists(): Flow<List<UserEntity>>

    @Transaction
    @Query("""
        SELECT *
        FROM user
        WHERE id = :userId
    """)
    suspend fun getUserWithAllData(userId: Long): UserWithAllData?
}