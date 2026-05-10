package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import android.os.Build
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.time.LocalDateTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    otherUserId: Long,
    onBackClick: () -> Unit,
    onUserClick: (Long) -> Unit,
    viewModel: ChatViewModel = viewModel<ChatViewModel>()
) {
    val otherUser by viewModel.otherUser.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()

    LaunchedEffect(otherUserId) {
        viewModel.initChat(otherUserId)
    }

    ChatScreenContent(
        modifier = modifier,
        userData = otherUser,
        messages = messages,
        onBackClick = onBackClick,
        onUserClick = onUserClick,
        onSendMessage = { text ->
            viewModel.sendMessage(text)
        }
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreenContent(
    modifier: Modifier = Modifier,
    userData: ChatUserData?,
    messages: List<MessageData>,
    onBackClick: () -> Unit,
    onUserClick: (Long) -> Unit,
    onSendMessage: (String) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
            .padding(top = 30.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .background(White),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier
                    .clickable {
                        onBackClick()
                    },
                painter = painterResource(R.drawable.arrow_left_black),
                contentDescription = "Back"
            )

            Row(
                modifier = Modifier
                    .padding(start = 20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (userData?.avatarRes != null) {
                    Image(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onUserClick(userData.userId)
                            },
                        painter = painterResource(userData.avatarRes),
                        contentDescription = "ToUser",
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.LightGray)
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .clickable {
                            userData?.let { onUserClick(it.userId) }
                        },
                ) {
                    Text(
                        modifier = Modifier
                            .padding(bottom = 2.dp),
                        text = userData?.userName ?: "",
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Black80
                    )
                    Text(
                        text = "Был(а) недавно",
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Black50
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    space = 14.dp,
                    alignment = Alignment.Bottom
                ),
                reverseLayout = true
            ) {
                item {
                    Spacer(modifier = Modifier.padding(top = 10.dp))
                }
                items(messages) { message ->
                    if (message.userId == authUserIdLong) {
                        MyMessage(
                            messageData = message
                        )
                    } else {
                        OtherMessage(
                            messageData = message,
                            onUserClick = { id ->
                                onUserClick(id)
                            }
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.padding(bottom = 10.dp))
                }
            }

            SendMessageField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                onClickEnter = { message ->
                    onSendMessage(message)
                }
            )
        }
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
