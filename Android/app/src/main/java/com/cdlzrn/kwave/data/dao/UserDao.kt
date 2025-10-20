package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.cdlzrn.kwave.data.entity.UserEntity

@Dao
interface UserDao {

    @Insert
    suspend fun create(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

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

}