package com.cdlzrn.kwave.presentation.asset.chat

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.MessageData
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black5
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OtherMessage(
    modifier: Modifier = Modifier,
    messageData: MessageData,
    onUserClick: (Long) -> Unit = {},
) {
    val time = messageData.date.format(
        DateTimeFormatter.ofPattern("HH:mm")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White),
    ) {

        Row(
            modifier = Modifier.background(White),
            verticalAlignment = Alignment.Bottom
        ) {

            if (messageData.avatarRes != null) {
                Image(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable {
                            onUserClick(messageData.userId)
                        }
                        .background(Black5)
                        .border(
                            color = Black10,
                            width = 1.dp,
                            shape = CircleShape
                        ),
                    painter = painterResource(messageData.avatarRes),
                    contentDescription = "ToUser",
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

            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp,
                        )
                    )
                    .background(Black5)
                    .padding(vertical = 8.dp, horizontal = 16.dp),
            ) {
                Text(
                    modifier = Modifier
                        .padding(bottom = 2.dp),
                    text = messageData.text,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = Black80
                )
            }
        }

        Text(
            modifier = Modifier
                .padding(start = 40.dp, top = 2.dp)
                .fillMaxWidth(),
            text = time,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = Black50,
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
private fun Preview_v1() {
    OtherMessage(
        messageData = MessageData(
            text = "Hello! Copying to the cloud does not work for me, help",
            date = LocalDateTime.now(),
            avatarRes = R.drawable.avatar_0
        )
    )
}
