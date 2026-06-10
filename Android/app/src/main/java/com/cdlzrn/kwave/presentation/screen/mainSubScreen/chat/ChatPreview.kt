package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatPreviewItem
import com.cdlzrn.kwave.data.model.ChatType
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray100


@Composable
fun ChatPreview(
    modifier: Modifier = Modifier,
    data: ChatPreviewItem,
    onClick: (Long) -> Unit = {}
) {
    Column (
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(data.id) }
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        ){
            AsyncImage(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp)),
                model = data.avatarUri,
                contentDescription = data.title,
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.new_profile)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
            ){
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ){
                    Text(
                        modifier = Modifier.padding(bottom = 4.dp),
                        text = data.title,
                        color = Gray100,
                        fontSize = 16.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = data.lastMessage,
                        color = Gray100,
                        fontSize = 12.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column (
                    modifier = Modifier,
                    horizontalAlignment = Alignment.End
                ){
                    Text(
                        text = data.time,
                        color = Gray100,
                        fontSize = 12.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )

                    if (data.unreadCount > 0) {
                        NotificationsCount(
                            modifier = Modifier.padding(top = 11.dp),
                            count = data.unreadCount
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    Column {
        ChatPreview(
            modifier = Modifier.padding(bottom = 8.dp),
            data = ChatPreviewItem(
                id = 0,
                avatarUri = null,
                title = "Тася",
                lastMessage = "Жду твоего ответа!",
                time = "19:48",
                unreadCount = 1,
                type = ChatType.DIALOG,
            )
        )
        ChatPreview(
            data = ChatPreviewItem(
                id = 0,
                avatarUri = null,
                title = "Тася",
                lastMessage = "Привет как дела это очень очень очень большая строка для проверки сокращения аээ орешки бих бох",
                time = "19:48",
                unreadCount = 0,
                type = ChatType.DIALOG,
            )
        )

    }
}