package com.cdlzrn.kwave.presentation.viewmodel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.MessageData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
class ChatViewModel : ViewModel() {
    private val chatRepository = Graph.chatRepository
    private val userRepository = Graph.userRepository
    private val currentUserId = Graph.authUserIdLong
    private val audioRecorder = Graph.audioRecorder

    private val _otherUserId = MutableStateFlow(-1L)
    private var recordingJob: Job? = null

    // attachments state
    val selectedAttachments = mutableStateListOf<Uri>()
    val isRecording = mutableStateOf(false)
    val amplitude = mutableStateOf(0f)

    fun initChat(otherUserId: Long) {
        _otherUserId.value = otherUserId
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val otherUser: StateFlow<ChatUserData?> = _otherUserId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(null)
            else userRepository.getUserDataById(id).map { userData ->
                userData?.let {
                    ChatUserData(
                        userId = it.id,
                        userName = it.nickName ?: it.name,
                        avatarRes = it.avatar
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<MessageData>> = _otherUserId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(emptyList())
            else chatRepository.getMessagesBetweenUsers(currentUserId, id).map { messages ->
                messages.map { entity ->
                    MessageData(
                        text = entity.text,
                        date = entity.timestamp,
                        userId = entity.senderId
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun sendMessage(text: String) {
        val otherId = _otherUserId.value
        if ((text.isBlank() && selectedAttachments.isEmpty()) || otherId == -1L) return
        viewModelScope.launch {
            chatRepository.sendMessage(currentUserId, otherId, text)
            selectedAttachments.clear()
        }
    }

    fun addAttachment(uri: Uri) {
        if (selectedAttachments.size < 5) {
            selectedAttachments.add(uri)
        }
    }

    fun removeAttachment(uri: Uri) {
        selectedAttachments.remove(uri)
    }

    fun startRecording(file: File) {
        try {
            audioRecorder.start(file)
            isRecording.value = true
            recordingJob = viewModelScope.launch {
                while (isActive) {
                    amplitude.value = audioRecorder.getAmplitude()
                    delay(50) // More frequent updates for smooth animation
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isRecording.value = false
        }
    }

    fun stopRecording() {
        if (isRecording.value) {
            isRecording.value = false
            recordingJob?.cancel()
            amplitude.value = 0f
            try {
                audioRecorder.stop()
                // TODO: Logic for sending the recorded file
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
