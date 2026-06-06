package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.MessageData
import com.cdlzrn.kwave.presentation.asset.chat.MyMessage
import com.cdlzrn.kwave.presentation.asset.chat.OtherMessage
import com.cdlzrn.kwave.presentation.asset.chat.SendMessageField
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.viewmodel.ChatViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.util.Date
import java.util.Locale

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
    var isAttachmentMenuVisible by remember { mutableStateOf(false) }
    
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun createTempFile(extension: String): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("${extension.uppercase()}_${timeStamp}_", ".$extension", storageDir)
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

    // Permission launcher for audio
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, can record
        }
    }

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
            attachments = viewModel.selectedAttachments,
            isRecording = viewModel.isRecording.value,
            amplitude = viewModel.amplitude.value,
            onBackClick = onBackClick,
            onUserClick = onUserClick,
            onSendMessage = { text -> viewModel.sendMessage(text) },
            onAttachmentClick = { isAttachmentMenuVisible = true },
            onRemoveAttachment = { uri -> viewModel.removeAttachment(uri) },
            onStartRecording = { 
                val audioFile = createTempFile("m4a")
                viewModel.startRecording(audioFile) 
            },
            onStopRecording = { viewModel.stopRecording() }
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
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreenContent(
    userData: ChatUserData?,
    messages: List<MessageData>,
    attachments: List<Uri> = emptyList(),
    isRecording: Boolean = false,
    amplitude: Float = 0f,
    onBackClick: () -> Unit = {},
    onUserClick: (Long) -> Unit = {},
    onSendMessage: (String) -> Unit = {},
    onAttachmentClick: () -> Unit = {},
    onRemoveAttachment: (Uri) -> Unit = {},
    onStartRecording: () -> Unit = {},
    onStopRecording: () -> Unit = {}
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
            Image(
                modifier = Modifier.clickable { onBackClick() },
                painter = painterResource(R.drawable.arrow_left_black),
                contentDescription = "Back"
            )

            Row(
                modifier = Modifier.padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                userData?.avatarRes?.let {
                    Image(
                        modifier = Modifier
                            .size(40.dp)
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
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Black80
                    )
                    Text(
                        text = "Был(а) недавно",
                        fontFamily = Gilroy,
                        fontSize = 12.sp,
                        color = Black50
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                space = 14.dp,
                alignment = Alignment.Bottom
            ),
            reverseLayout = true
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            items(messages) { message ->
                if (message.userId == authUserIdLong) {
                    MyMessage(messageData = message)
                } else {
                    OtherMessage(messageData = message, onUserClick = onUserClick)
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

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun Preview_Full() {
    ChatScreenContent(
        userData = ChatUserData(
            userId = 2L,
            userName = "Тася",
            avatarRes = R.drawable.avatar_0
        ),
        messages = listOf(
            MessageData(
                text = "Привет! Как дела?",
                date = LocalDateTime.now(),
                userId = 2L,
            ),
            MessageData(
                text = "Все отлично, спасибо!",
                date = LocalDateTime.now(),
                userId = -1L,
            ),
        ),
        onBackClick = {},
        onUserClick = {},
        onSendMessage = {}
    )
}
