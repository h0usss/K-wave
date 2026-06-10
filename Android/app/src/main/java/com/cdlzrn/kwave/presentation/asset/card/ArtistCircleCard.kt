package com.cdlzrn.kwave.presentation.asset.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.presentation.asset.getGradientBrush
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray25

@Composable
fun ArtistCircleCard(
    modifier: Modifier = Modifier,
    data: ArtistCardItem = ArtistCardItem(),
    onPlusClick: () -> Unit = {},
    onArtistClick: (Long) -> Unit = {}
) {
    val isHavePlus = data.name == "plus"
    val hasAvatar = data.avatarUri != null
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = modifier
                .size(80.dp)
                .then(
                    if (!hasAvatar) {
                        Modifier
                            .border(
                                brush = getGradientBrush(),
                                width = 1.dp,
                                shape = CircleShape
                            )
                    }
                    else {
                        Modifier
                            .border(
                                color = Gray25,
                                width = 1.dp,
                                shape = CircleShape
                            )
                    }
                )
                .clip(CircleShape)
                .background(Color.White)
                .clickable {
                    if (isHavePlus) {
                        onPlusClick()
                    } else if (data.id != 0L) {
                        onArtistClick(data.id)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (hasAvatar){
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = data.avatarUri,
                    contentDescription = data.name,
                    contentScale = ContentScale.Crop
                )
            }
            else if (isHavePlus) {
                Image(
                    painter = painterResource(R.drawable.plus_main_black),
                    contentDescription = "addNewArtist"
                )
            }
        }
        if (hasAvatar){
            Text(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .width(80.dp),
                text = data.name,
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    Row {
        ArtistCircleCard(
            data = ArtistCardItem(
                name = "plus"
            )
        )

        ArtistCircleCard()

        ArtistCircleCard(
            data = ArtistCardItem(
                name = "PSY"
            ),
        )
    }
}