package com.cdlzrn.kwave.presentation.asset

import android.os.Build
import androidx.annotation.RequiresApi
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
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import java.io.File

@Composable
fun ShareProfilePopup(
    user: UserData,
    chats: List<ChatUserData>,
    onDismiss: () -> Unit = {},
    onSendClick: (List<ChatUserData>) -> Unit = {}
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

                    UserPreview(user = user)

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(chats) { chat ->
                            val isSelected = selectedUsers.contains(chat)
                            Column(
                                modifier = Modifier
                                    .width(80.dp)
                                    .clickable {
                                        if (isSelected) selectedUsers.remove(chat)
                                        else selectedUsers.add(chat)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box {
                                    AsyncImage(
                                        model = chat.avatarUri,
                                        contentDescription = chat.userName,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .then(
                                                if (isSelected) Modifier.border(2.dp, Purple, RoundedCornerShape(8.dp))
                                                else Modifier
                                            ),
                                        contentScale = ContentScale.Crop,
                                        error = painterResource(R.drawable.new_user)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = chat.userName,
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
                }
            }
        }
    }
}

@Composable
private fun UserPreview(user: UserData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F5F5))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val avatarMod = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
        if (user.avatarUri != null && File(user.avatarUri!!).exists()) {
            AsyncImage(
                model = File(user.avatarUri!!),
                contentDescription = null,
                modifier = avatarMod,
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.new_user)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.new_user),
                contentDescription = null,
                modifier = avatarMod,
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "@${user.nickName ?: user.name}",
                fontSize = 15.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Bold,
                color = Black80
            )
            Text(
                text = user.name,
                fontSize = 13.sp,
                fontFamily = Inter,
                color = Black80.copy(alpha = 0.7f)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun Preview() {
    val now = java.time.LocalDate.now()
    ShareProfilePopup(
        user = UserData(
            id = 1L,
            name = "Продавец",
            nickName = "seller",
            mail = null,
            rate = 5.0f,
            dateOfBirth = now,
            description = ""
        ),
        chats = listOf(
            ChatUserData(userId = 2L, userName = "Тася"),
            ChatUserData(userId = 3L, userName = "Yuna"),
        )
    )
}
