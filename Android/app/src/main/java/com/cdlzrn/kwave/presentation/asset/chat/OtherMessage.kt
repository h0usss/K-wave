package com.cdlzrn.kwave.presentation.asset.chat

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.MessageData
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black5
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OtherMessage(
    modifier: Modifier = Modifier,
    messageData: MessageData,
    isPlaying: Boolean = false,
    progress: Float = 0f,
    onUserClick: (Long) -> Unit = {},
    onImageClick: (String) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    onFileClick: (String) -> Unit = {},
    onVoicePlayClick: (String) -> Unit = {}
) {
    val time = messageData.date.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            if (messageData.avatarRes != null) {
                Image(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onUserClick(messageData.userId) }
                        .background(Black5)
                        .border(1.dp, Black10, CircleShape),
                    painter = painterResource(messageData.avatarRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }

            Column(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                    .background(Black5)
                    .padding(8.dp)
            ) {
                messageData.repostedPost?.let { post ->
                    PostRepostMessage(
                        post = post,
                        isMine = false,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        onClick = { /* Navigate to post logic if any */ }
                    )
                }

                messageData.repostedUser?.let { user ->
                    UserRepostMessage(
                        user = user,
                        isMine = false,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        onClick = { onUserClick(user.id) }
                    )
                }

                if (messageData.images.isNotEmpty()) {
                    val images = messageData.images
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        images.chunked(2).forEach { rowImages ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                rowImages.forEach { imageUrl ->
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onImageClick(imageUrl) },
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                if (rowImages.size == 1 && images.size > 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                if (messageData.videos.isNotEmpty()) {
                    messageData.videos.forEach { videoUrl ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .padding(top = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black)
                                .clickable { onVideoClick(videoUrl) },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.play),
                                contentDescription = null
                            )
                        }
                    }
                }

                if (messageData.voiceUri != null) {
                    VoiceMessage(
                        modifier = Modifier.fillMaxWidth(),
                        amplitudes = messageData.voiceAmplitudes,
                        durationSeconds = messageData.voiceDuration,
                        isPlaying = isPlaying,
                        progress = progress,
                        isMine = false,
                        onPlayClick = { onVoicePlayClick(messageData.voiceUri) }
                    )
                }

                if (messageData.files.isNotEmpty()) {
                    messageData.files.forEach { fileUrl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(White.copy(alpha = 0.5f))
                                .clickable { onFileClick(fileUrl) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.paperclip_white),
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = fileUrl.substringAfterLast("/"),
                                color = Black80,
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (messageData.text.isNotEmpty()) {
                    Text(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        text = messageData.text,
                        fontFamily = Inter,
                        fontSize = 14.sp,
                        color = Black80
                    )
                }
            }
        }

        Text(
            modifier = Modifier.padding(start = 40.dp, top = 2.dp),
            text = time,
            fontFamily = Inter,
            fontSize = 12.sp,
            color = Black50
        )
    }
}
