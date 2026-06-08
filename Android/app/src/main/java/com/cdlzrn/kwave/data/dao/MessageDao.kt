package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Query("""
        SELECT * FROM messages 
        WHERE (sender_id = :userId AND receiver_id = :otherId) 
           OR (sender_id = :otherId AND receiver_id = :userId)
        ORDER BY timestamp DESC
    """)
    fun getMessagesBetweenUsers(userId: Long, otherId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE receiver_id = :groupId ORDER BY timestamp DESC")
    fun getMessagesByReceiver(groupId: Long): Flow<List<MessageEntity>>

    @Query("SELECT DISTINCT sender_id FROM messages WHERE receiver_id = :groupId")
    fun getGroupParticipantIds(groupId: Long): Flow<List<Long>>

    @Query("SELECT * FROM messages WHERE sender_id = :userId OR receiver_id = :userId ORDER BY timestamp DESC")
    fun getAllMessagesForUser(userId: Long): Flow<List<MessageEntity>>

    @Query("""
        SELECT DISTINCT 
            CASE 
                WHEN sender_id = :currentUserId THEN receiver_id 
                ELSE sender_id 
            END as partner_id
        FROM messages 
        WHERE sender_id = :currentUserId OR receiver_id = :currentUserId
    """)
    fun getChatPartnerIds(currentUserId: Long): Flow<List<Long>>
}
