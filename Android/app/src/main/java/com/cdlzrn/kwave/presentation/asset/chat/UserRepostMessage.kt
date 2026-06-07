package com.cdlzrn.kwave.presentation.asset.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter

@Composable
fun UserRepostMessage(
    user: UserData,
    isMine: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val backgroundColor = if (isMine) Color.White.copy(alpha = 0.2f) else Color.White
    val textColor = if (isMine) Color.White else Black80
    val subTextColor = if (isMine) Color.White.copy(alpha = 0.7f) else Color.Gray

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = user.avatar),
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "@${user.nickName ?: user.name}",
                fontSize = 15.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = user.name,
                fontSize = 13.sp,
                fontFamily = Inter,
                color = subTextColor
            )
        }

        Image(
            painter = painterResource(id = R.drawable.ico_arrow_right),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            alpha = if (isMine) 0.7f else 1f
        )
    }
}
