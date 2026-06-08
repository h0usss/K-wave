package com.cdlzrn.kwave.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.cdlzrn.kwave.data.dao.MessageDao
import com.cdlzrn.kwave.data.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val messageDao: MessageDao) {
    fun getMessagesBetweenUsers(userId: Long, otherId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesBetweenUsers(userId, otherId)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun sendMessage(
        senderId: Long, 
        receiverId: Long, 
        text: String,
        images: List<String> = emptyList(),
        videos: List<String> = emptyList(),
        files: List<String> = emptyList(),
        voiceUri: String? = null,
        voiceAmplitudes: List<Float> = emptyList(),
        voiceDuration: Int = 0,
        repostedUserId: Long? = null,
        repostedPostId: Long? = null
    ) {
        val message = MessageEntity(
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            images = images,
            videos = videos,
            files = files,
            voiceUri = voiceUri,
            voiceAmplitudes = voiceAmplitudes,
            voiceDuration = voiceDuration,
            repostedUserId = repostedUserId,
            repostedPostId = repostedPostId
        )
        messageDao.insert(message)
    }

    fun getChatPartnerIds(currentUserId: Long): Flow<List<Long>> {
        return messageDao.getChatPartnerIds(currentUserId)
    }

    fun getAllMessagesForUser(userId: Long): Flow<List<MessageEntity>> {
        return messageDao.getAllMessagesForUser(userId)
    }

    fun getMessagesByReceiver(receiverId: Long): Flow<List<MessageEntity>> {
        return messageDao.getMessagesByReceiver(receiverId)
    }

    fun getGroupParticipantIds(groupId: Long): Flow<List<Long>> {
        return messageDao.getGroupParticipantIds(groupId)
    }
}
