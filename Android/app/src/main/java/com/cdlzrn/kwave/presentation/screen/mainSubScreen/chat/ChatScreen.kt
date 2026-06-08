package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.MessageData
import com.cdlzrn.kwave.presentation.asset.chat.MyMessage
import com.cdlzrn.kwave.presentation.asset.chat.OtherMessage
import com.cdlzrn.kwave.presentation.asset.chat.SendMessageField
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.viewmodel.ChatViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Image as ComposeImage

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    otherUserId: Long,
    onBackClick: () -> Unit,
    onUserClick: (Long) -> Unit,
    viewModel: ChatViewModel = viewModel<ChatViewModel>()
) {
    val context = LocalContext.current
    val otherUser by viewModel.otherUser.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isGroupChat by viewModel.isGroupChat.collectAsStateWithLifecycle()
    val participantCount by viewModel.participantCount.collectAsStateWithLifecycle()
    var isAttachmentMenuVisible by remember { mutableStateOf(false) }
    
    var fullScreenImageUri by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val playingVoiceUri = viewModel.playingVoiceUri.value
    val playbackProgress = viewModel.playbackProgress.value
    val isActuallyPlaying = viewModel.isActuallyPlaying.value

    fun createTempFile(extension: String): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return File.createTempFile("${extension.uppercase()}_${timeStamp}_", ".$extension", context.cacheDir)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        uris.take(5 - viewModel.selectedAttachments.size).forEach { viewModel.addAttachment(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempCameraUri?.let { viewModel.addAttachment(it) }
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addAttachment(it) }
    }

    val openSystemLauncher = { uriString: String, type: String ->
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uriString.toUri(), type)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(otherUserId) {
        viewModel.initChat(otherUserId)
    }

    Box(modifier = modifier.fillMaxSize()) {
        ChatScreenContent(
            userData = otherUser,
            messages = messages,
            isGroupChat = isGroupChat,
            participantCount = participantCount,
            attachments = viewModel.selectedAttachments,
            isRecording = viewModel.isRecording.value,
            amplitude = viewModel.amplitude.value,
            playingVoiceUri = playingVoiceUri,
            playbackProgress = playbackProgress,
            isActuallyPlaying = isActuallyPlaying,
            onBackClick = onBackClick,
            onUserClick = onUserClick,
            onSendMessage = { text -> viewModel.sendMessage(text) },
            onAttachmentClick = { isAttachmentMenuVisible = true },
            onRemoveAttachment = { uri -> viewModel.removeAttachment(uri) },
            onStartRecording = { 
                val audioFile = createTempFile("m4a")
                viewModel.startRecording(audioFile) 
            },
            onStopRecording = { viewModel.stopRecording() },
            onImageClick = { fullScreenImageUri = it },
            onVideoClick = { openSystemLauncher(it, "video/*") },
            onFileClick = { openSystemLauncher(it, "*/*") },
            onVoicePlayClick = { viewModel.playVoice(it) }
        )

        if (isAttachmentMenuVisible) {
            AttachmentMenu(
                onDismiss = { isAttachmentMenuVisible = false },
                onMakePhoto = { 
                    if (viewModel.selectedAttachments.size < 5) {
                        val file = createTempFile("jpg")
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        tempCameraUri = uri
                        cameraLauncher.launch(uri)
                    }
                },
                onPickPhotoVideo = { 
                    if (viewModel.selectedAttachments.size < 5) {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }
                },
                onPickFile = { 
                    if (viewModel.selectedAttachments.size < 5) {
                        fileLauncher.launch("*/*")
                    }
                }
            )
        }

        fullScreenImageUri?.let { uri ->
            FullScreenImage(uri = uri, onDismiss = { fullScreenImageUri = null })
        }
    }
}

@Composable
private fun FullScreenImage(uri: String, onDismiss: () -> Unit) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = uri,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreenContent(
    userData: ChatUserData?,
    messages: List<MessageData>,
    isGroupChat: Boolean = false,
    participantCount: Int = 0,
    attachments: List<Uri> = emptyList(),
    isRecording: Boolean = false,
    amplitude: Float = 0f,
    playingVoiceUri: String? = null,
    playbackProgress: Float = 0f,
    isActuallyPlaying: Boolean = false,
    onBackClick: () -> Unit = {},
    onUserClick: (Long) -> Unit = {},
    onSendMessage: (String) -> Unit = {},
    onAttachmentClick: () -> Unit = {},
    onRemoveAttachment: (Uri) -> Unit = {},
    onStartRecording: () -> Unit = {},
    onStopRecording: () -> Unit = {},
    onImageClick: (String) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    onFileClick: (String) -> Unit = {},
    onVoicePlayClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComposeImage(
                modifier = Modifier.clickable { onBackClick() },
                painter = painterResource(R.drawable.arrow_left_black),
                contentDescription = "Back"
            )

            Row(
                modifier = Modifier.padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                userData?.avatarRes?.let {
                    ComposeImage(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onUserClick(userData.userId) },
                        painter = painterResource(it),
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = userData?.userName ?: "",
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Black80
                    )
                    Text(
                        text = if (isGroupChat) "$participantCount участников" else "Был(а) недавно",
                        fontFamily = Inter,
                        fontSize = 16.sp,
                        color = Black50
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Bottom),
            reverseLayout = true
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            items(messages) { message ->
                val isActive = message.voiceUri != null && message.voiceUri == playingVoiceUri
                val isPlaying = isActive && isActuallyPlaying
                if (message.userId == authUserIdLong) {
                    MyMessage(
                        messageData = message,
                        isPlaying = isPlaying,
                        progress = if (isActive) playbackProgress else 0f,
                        onUserClick = onUserClick,
                        onImageClick = onImageClick,
                        onVideoClick = onVideoClick,
                        onFileClick = onFileClick,
                        onVoicePlayClick = onVoicePlayClick
                    )
                } else {
                    OtherMessage(
                        messageData = message,
                        isPlaying = isPlaying,
                        progress = if (isActive) playbackProgress else 0f,
                        onUserClick = onUserClick,
                        onImageClick = onImageClick,
                        onVideoClick = onVideoClick,
                        onFileClick = onFileClick,
                        onVoicePlayClick = onVoicePlayClick
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        SendMessageField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            attachments = attachments,
            isRecording = isRecording,
            amplitude = amplitude,
            onRemoveAttachment = onRemoveAttachment,
            onAttachmentClick = onAttachmentClick,
            onClickEnter = onSendMessage,
            onStartRecording = onStartRecording,
            onStopRecording = onStopRecording
        )
    }
}
