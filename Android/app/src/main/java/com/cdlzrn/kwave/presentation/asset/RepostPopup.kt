package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import java.time.LocalDateTime

@Composable
fun RepostPopup(
    post: PostData,
    chats: List<ChatUserData>,
    isAlreadyReposted: Boolean = false,
    showRepostToPage: Boolean = true,
    onDismiss: () -> Unit = {},
    onSendClick: (List<ChatUserData>) -> Unit = {},
    onRepostToPageClick: () -> Unit = {}
) {
    val selectedUsers = remember { mutableStateListOf<ChatUserData>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Отправить",
                            fontSize = 18.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            color = Black80
                        )
                        Image(
                            painter = painterResource(id = R.drawable.close_repost),
                            contentDescription = "Close",
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .clickable { onDismiss() }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PostRepostPreview(post = post)

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(chats) { user ->
                            val isSelected = selectedUsers.contains(user)
                            Column(
                                modifier = Modifier
                                    .width(80.dp)
                                    .clickable {
                                        if (isSelected) selectedUsers.remove(user)
                                        else selectedUsers.add(user)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box {
                                    Image(
                                        painter = painterResource(id = user.avatarRes ?: R.drawable.new_user),
                                        contentDescription = user.userName,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .then(
                                                if (isSelected) Modifier.border(2.dp, Purple, RoundedCornerShape(8.dp))
                                                else Modifier
                                            ),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = user.userName,
                                    fontSize = 14.sp,
                                    fontFamily = Inter,
                                    color = Black80,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                        }
                    }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onSendClick(selectedUsers.toList()) },
                        enabled = selectedUsers.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple,
                            disabledContainerColor = Purple.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.send_white),
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Отправить",
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    if (showRepostToPage) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                        onClick = { onRepostToPageClick() },
                        enabled = !isAlreadyReposted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF3F4F6),
                            disabledContainerColor = Color(0xFFF3F4F6)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.repost_profile),
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAlreadyReposted) "Уже репостнуто" else "Репост на страницу",
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isAlreadyReposted) Black80.copy(alpha = 0.4f) else Black80
                            )
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostRepostPreview(post: PostData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F5F5))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = post.images.first()),
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = post.authorImage),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = post.authorName,
                    fontSize = 12.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.Medium,
                    color = Black80,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (post.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.description,
                    fontSize = 12.sp,
                    fontFamily = Gilroy,
                    color = Black80.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    RepostPopup(
        post = PostData(
            id = 1L,
            description = "Тестовый пост",
            images = listOf(R.drawable.avatar_0),
            time = LocalDateTime.now(),
            authorName = "Тася",
            authorImage = R.drawable.avatar_0
        ),
        chats = listOf(
            ChatUserData(userId = 1L, userName = "Тася", avatarRes = R.drawable.avatar_0),
            ChatUserData(userId = 1L, userName = "Тася", avatarRes = R.drawable.avatar_0),
            ChatUserData(userId = 1L, userName = "Тася", avatarRes = R.drawable.avatar_0),
            ChatUserData(userId = 1L, userName = "Тася", avatarRes = R.drawable.avatar_0)
        )
    )
}
