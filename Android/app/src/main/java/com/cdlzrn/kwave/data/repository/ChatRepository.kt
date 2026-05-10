package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.MessageDao
import com.cdlzrn.kwave.data.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val messageDao: MessageDao) {
    fun getMessagesBetweenUsers(userId: Long, otherId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesBetweenUsers(userId, otherId)
    }

    suspend fun sendMessage(senderId: Long, receiverId: Long, text: String) {
        val message = MessageEntity(
            senderId = senderId,
            receiverId = receiverId,
            text = text
        )
        messageDao.insert(message)
    }
}
