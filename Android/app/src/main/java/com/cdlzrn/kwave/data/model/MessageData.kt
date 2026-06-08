package com.cdlzrn.kwave.data.model

import java.time.LocalDateTime

data class MessageData (
    val id: Long = 0,
    val text: String,
    val date: LocalDateTime,
    val avatarUri: String? = null,
    val userId: Long = -1L,
    val images: List<String> = emptyList(),
    val videos: List<String> = emptyList(),
    val files: List<String> = emptyList(),
    val voiceUri: String? = null,
    val voiceAmplitudes: List<Float> = emptyList(),
    val voiceDuration: Int = 0,
    val repostedUser: UserData? = null,
    val repostedPost: PostData? = null
)
