package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.asset.GradientButton
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gray100

@Composable
fun ShopCard(
    modifier: Modifier = Modifier,
    image: Painter = painterResource(R.drawable.ic_launcher_background),
    label: String = "K-wave",
    price: Int = 99999,
    currency: Char = '$'
) {
    Column(
        modifier = modifier
            .width(130.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ){
        Box(
            contentAlignment = Alignment.TopEnd
        ){
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                painter = image,
                contentDescription = label,
                contentScale = ContentScale.FillWidth
            )
            Image(
                modifier = Modifier
                    .padding(10.dp),
                painter = painterResource(R.drawable.bookmark),
                contentDescription = "Bookmark"
            )
        }
        Text(
            modifier = Modifier
                .padding(top = 10.dp),
            text = label,
            color = Gray100,
            fontSize = 12.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Light
        )
        Text(
            modifier = Modifier
                .padding(top = 10.dp),
            text = price.toString() + currency,
            color = Gray100,
            fontSize = 12.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Medium
        )
        GradientButton(
            modifier = Modifier
                .padding(top = 10.dp)
                .height(24.dp),
            fill = true,
            text = "В корзину",
            fontWeight = FontWeight.Medium,
            fontSize = 12,
            roundSize = 8.dp,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    ShopCard()
}