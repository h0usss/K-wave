package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText

@Composable
fun ShopProfileCard(
    modifier: Modifier = Modifier,
    data: ShopCardItem,
    onProductClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
) {
    Row(
       modifier = modifier
           .fillMaxWidth()
           .clip(RoundedCornerShape(16.dp))
           .border(
               width = 1.dp,
               color = Black10,
               shape = RoundedCornerShape(16.dp)
           )
           .background(Color.White)
           .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = modifier
                .weight(.5f)
                .clickable {
                onProductClick(data.id)
            },
        ){
            AsyncImage(
                model = data.imageUri,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                ,
                contentDescription = "Image",
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = modifier.padding(start = 12.dp)
            ) {
                Text(
                    modifier = modifier.padding(top = 2.dp),
                    text = data.name,
                    color = Black80,
                    fontSize = 14.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    modifier = modifier.padding(top = 2.dp),
                    text = data.price.toString() + data.currency.symbol,
                    color = PurpleText,
                    fontSize = 16.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Image(
            modifier = Modifier.clickable { onEditClick(data.id) },
            painter = painterResource(R.drawable.edit),
            contentDescription = "Edit",
        )
    }
}

@Preview
@Composable
private fun Preview() {
    ShopProfileCard(
        modifier = Modifier.width(300.dp),
        data = ShopCardItem(name = "asdas das das as da sdas das das as da sdas das das as da sdas das das as da sdas das das as da sdas das das as da")
    )
}