package com.cdlzrn.kwave.presentation.asset.card

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.Gray70
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.theme.ui.RobotoMono

@Composable
fun PostCard(
    modifier: Modifier = Modifier,
    data: PostData,
    onLikeClick: () -> Unit = {},
    onBookmarkClick: () -> Unit = {},
    onRepostClick: () -> Unit = {},
    onUserClick: () -> Unit = {},
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showMoreButton by remember { mutableStateOf(false) }

    val contentSizeAnimate = tween<IntSize>(
        durationMillis = 200,
        easing = FastOutSlowInEasing
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .animateContentSize(animationSpec = contentSizeAnimate),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Header(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                data = data,
                onUserClick = onUserClick
            )
            Text(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                    .animateContentSize(animationSpec = contentSizeAnimate),
                text = data.description,
                color = Gray100,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Light,
                overflow = TextOverflow.Ellipsis,
                maxLines = if (isExpanded) Int.MAX_VALUE else 5,
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.lineCount > 5 || textLayoutResult.hasVisualOverflow) {
                        showMoreButton = true
                    }
                }
            )

            if (showMoreButton) {
                Text(
                    modifier = Modifier
                        .clickable { isExpanded = !isExpanded }
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    text = if (isExpanded) "Скрыть" else "Показать еще...",
                    color = PurpleText,
                    fontSize = 14.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.Light,
                )
            } else {
                Box(modifier = Modifier.height(14.dp).padding(horizontal = 16.dp, ))
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(444.dp)
                    .padding(bottom = 14.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(data.images, key = { it }) { imageRes ->
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = null,
                        modifier =                 Modifier
                            .fillParentMaxWidth(fraction = if (data.images.size == 1) 1f else 0.90f)
                            .fillParentMaxHeight()
                            .clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Footer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                countLike = data.countLike.toString(),
                countRepost = data.countRepost.toString(),
                countComment = data.countComment.toString(),
                isLiked = data.isLiked,
                isBookmarked = data.isBookmarked,
                onLikeClick = onLikeClick,
                onBookmarkClick = onBookmarkClick,
                onRepostClick = onRepostClick
            )
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    data: PostData,
    onUserClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Start
    ) {
        AsyncImage(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { onUserClick() },
            model = data.authorAvatarUri,
            contentDescription = data.authorName,
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .padding(start = 12.dp)
                .clickable { onUserClick() },
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = data.authorName,
                color = Gray100,
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "5 Мая, 16:00",
                color = Gray70,
                fontSize = 12.sp,
                fontFamily = RobotoMono,
                fontWeight = FontWeight.Light
            )
        }
    }
}

@Composable
private fun Footer(
    modifier: Modifier = Modifier,
    countLike: String,
    countComment: String,
    countRepost: String,
    isLiked: Boolean,
    isBookmarked: Boolean,
    onLikeClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onRepostClick: () -> Unit,
) {
    val textStyle = TextStyle(
        fontSize = 12.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.Light,
        color = Gray70
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Like
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onLikeClick() }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(if (isLiked) R.drawable.red_like else R.drawable.like_main),
                    contentDescription = "Like"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = countLike, style = textStyle)
            }

            // Comment
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { /* Handle comment click */ }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.comment_main),
                    contentDescription = "Comment"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = countComment, style = textStyle)
            }

            // Repost - Fixed clickable area
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRepostClick() }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.repost_main),
                    contentDescription = "Shared"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = countRepost, style = textStyle)
            }
        }

        // Bookmark
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onBookmarkClick() }
                .padding(8.dp)
        ) {
            Image(
                painter = painterResource(if (isBookmarked) R.drawable.bookmark_fill else R.drawable.bookmark_main),
                contentDescription = "Bookmark"
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Footer(
        countLike = "1",
        countComment = "2",
        countRepost = "2",
        isLiked = false,
        isBookmarked = false,
        onLikeClick = {},
        onBookmarkClick = {},
        onRepostClick = {}
    )
}
