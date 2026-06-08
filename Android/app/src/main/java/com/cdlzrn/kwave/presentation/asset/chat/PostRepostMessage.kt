package com.cdlzrn.kwave.presentation.asset.chat

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.RobotoMono
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PostRepostMessage(
    post: PostData,
    isMine: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val textColor = if (isMine) Color.White else Color.Black
    val subTextColor = if (isMine) Color.White.copy(alpha = 0.7f) else Color.Gray

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(start = 8.dp)
    ) {
        Text(
            text = "Переслано от",
            fontSize = 12.sp,
            fontFamily = RobotoMono,
            color = subTextColor,
            modifier = modifier.padding(bottom = 10.dp)
        )

        Row(
//            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = post.authorAvatarUri,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = post.authorName,
                    fontSize = 14.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val formatter = DateTimeFormatter.ofPattern("d MMMM, HH:mm")
                Text(
                    text = post.time.format(formatter),
                    fontSize = 12.sp,
                    fontFamily = RobotoMono,
                    color = subTextColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = post.description,
            fontSize = 14.sp,
            fontFamily = Inter,
            color = textColor,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentPadding = PaddingValues(start = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(post.images, key = { it }) { imageRes ->
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier
                .fillParentMaxWidth(fraction = if (post.images.size == 1) 1f else 0.90f)
                .fillParentMaxHeight()
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
                )
            }
        }
    }
}
