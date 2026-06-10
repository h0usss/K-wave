package com.cdlzrn.kwave.presentation.viewmodel

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.MessageData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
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
    val audioPlayer = Graph.audioPlayer

    private val _otherUserId = MutableStateFlow(-1L)
    private var recordingJob: Job? = null
    private var lastRecordedFile: File? = null
    
    private val recordingAmplitudes = mutableListOf<Float>()
    private var recordingStartTime = 0L

    val selectedAttachments = mutableStateListOf<Uri>()
    val isRecording = mutableStateOf(false)
    val amplitude = mutableFloatStateOf(0f)

    val playingVoiceUri = mutableStateOf<String?>(null)
    val playbackProgress = mutableFloatStateOf(0f)
    val isActuallyPlaying = mutableStateOf(false)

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
                        userName = it.nickName,
                        avatarUri = it.avatarUri
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val postRepository = Graph.postRepository

    @OptIn(ExperimentalCoroutinesApi::class)
    val isGroupChat: StateFlow<Boolean> = _otherUserId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(false)
            else userRepository.getUserDataById(id).map { it?.isGroup == true && !it.isArtist }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val participantCount: StateFlow<Int> = _otherUserId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(0)
            else userRepository.getUserDataById(id).flatMapLatest { userData ->
                if (userData?.isGroup == true) {
                    chatRepository.getGroupParticipantIds(id).map { it.size }
                } else flowOf(0)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<MessageData>> = _otherUserId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(emptyList())
            else userRepository.getUserDataById(id).flatMapLatest { userData ->
                val isGroup = userData?.isGroup == true
                val messageFlow = if (isGroup) {
                    chatRepository.getMessagesByReceiver(id)
                } else {
                    chatRepository.getMessagesBetweenUsers(currentUserId, id)
                }
                messageFlow.flatMapLatest { messages ->
                    val flows = messages.map { entity ->
                        val repostedPostFlow = if (entity.repostedPostId != null) {
                            flow<PostData?> { emit(postRepository.getPostById(entity.repostedPostId, currentUserId)) }
                        } else flowOf(null)

                        val repostedUserFlow = if (entity.repostedUserId != null) {
                            flow<UserData?> { emit(userRepository.getUserById(entity.repostedUserId)) }
                        } else flowOf(null)

                        val senderAvatarFlow = if (entity.senderId == currentUserId) {
                            if (isGroup) {
                                userRepository.getUserDataById(entity.senderId).map { it?.avatarUri }
                            } else {
                                flowOf<String?>(null)
                            }
                        } else {
                            userRepository.getUserDataById(entity.senderId).map { it?.avatarUri }
                        }

                        combine(repostedPostFlow, repostedUserFlow, senderAvatarFlow) { post, user, avatar ->
                            MessageData(
                                id = entity.id,
                                text = entity.text,
                                date = entity.timestamp,
                                userId = entity.senderId,
                                avatarUri = avatar,
                                images = entity.images,
                                videos = entity.videos,
                                files = entity.files,
                                voiceUri = entity.voiceUri,
                                voiceAmplitudes = entity.voiceAmplitudes,
                                voiceDuration = entity.voiceDuration,
                                repostedPost = post,
                                repostedUser = user
                            )
                        }
                    }
                    if (flows.isEmpty()) flowOf(emptyList())
                    else combine(flows) { it.toList() }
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
        if (otherId == -1L) return
        
        val images = selectedAttachments.filter { it.toString().contains("image") || it.toString().contains("JPEG") }.map { it.toString() }
        val videos = selectedAttachments.filter { it.toString().contains("video") }.map { it.toString() }
        val files = selectedAttachments.filter { !it.toString().contains("image") && !it.toString().contains("video") && !it.toString().contains("JPEG") }.map { it.toString() }

        if (text.isBlank() && images.isEmpty() && videos.isEmpty() && files.isEmpty()) return

        viewModelScope.launch {
            chatRepository.sendMessage(
                senderId = currentUserId,
                receiverId = otherId,
                text = text,
                images = images,
                videos = videos,
                files = files
            )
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
        lastRecordedFile = file
        recordingAmplitudes.clear()
        recordingStartTime = System.currentTimeMillis()
        try {
            audioRecorder.start(file)
            isRecording.value = true
            recordingJob = viewModelScope.launch {
                while (isActive) {
                    val amp = audioRecorder.getAmplitude()
                    amplitude.floatValue = amp
                    recordingAmplitudes.add(amp)
                    delay(100)
                }
            }
        } catch (e: Exception) {
            isRecording.value = false
        }
    }

    fun stopRecording() {
        if (isRecording.value) {
            isRecording.value = false
            recordingJob?.cancel()
            val duration = ((System.currentTimeMillis() - recordingStartTime) / 1000).toInt()
            amplitude.floatValue = 0f
            try {
                audioRecorder.stop()
                val otherId = _otherUserId.value
                if (otherId != -1L && lastRecordedFile != null) {
                    viewModelScope.launch {
                        chatRepository.sendMessage(
                            senderId = currentUserId,
                            receiverId = otherId,
                            text = "",
                            voiceUri = Uri.fromFile(lastRecordedFile).toString(),
                            voiceAmplitudes = recordingAmplitudes.toList(),
                            voiceDuration = duration
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private var playbackJob: Job? = null

    fun playVoice(uriString: String) {
        if (playingVoiceUri.value == uriString) {
            if (isActuallyPlaying.value) {
                pauseVoicePlayback()
            } else {
                resumeVoicePlayback(uriString)
            }
        } else {
            startVoicePlayback(uriString)
        }
    }

    private fun startVoicePlayback(uriString: String) {
        stopVoicePlayback()
        playingVoiceUri.value = uriString
        isActuallyPlaying.value = true
        audioPlayer.playFile(uriString.toUri())
        startProgressJob()
    }

    private fun pauseVoicePlayback() {
        playbackJob?.cancel()
        audioPlayer.pause()
        isActuallyPlaying.value = false
    }

    private fun resumeVoicePlayback(uriString: String) {
        isActuallyPlaying.value = true
        audioPlayer.playFile(uriString.toUri())
        startProgressJob()
    }

    private fun startProgressJob() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (isActive && (audioPlayer.isPlaying || isActuallyPlaying.value)) {
                val duration = audioPlayer.duration.toFloat()
                if (duration > 0) {
                    val pos = audioPlayer.currentPosition.toFloat()
                    playbackProgress.floatValue = (pos / duration).coerceIn(0f, 1f)
                    
                    if (pos >= duration - 50 && !audioPlayer.isPlaying) {
                        break
                    }
                }
                delay(50)
            }
            if (isActive && playbackProgress.floatValue >= 0.99f) {
                stopVoicePlayback()
            }
        }
    }

    private fun stopVoicePlayback() {
        playbackJob?.cancel()
        audioPlayer.stop()
        playingVoiceUri.value = null
        playbackProgress.floatValue = 0f
        isActuallyPlaying.value = false
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}
