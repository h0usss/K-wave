package com.example.kwave.presentation.screen.mainSubScreen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.domain.model.ShopCardItem
import com.example.kwave.domain.model.SliderConfig
import com.example.kwave.presentation.asset.getGradientTextStyle
import com.example.kwave.presentation.asset.RowSlider
import com.example.kwave.presentation.screen.mainSubScreen.shop.ShopCard
import com.example.kwave.presentation.theme.ui.GochiHand

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val items = remember {
        listOf(
            ShopCardItem(id = 0, imageResId = R.drawable.merch_0, price = 1000, currency = '₽', name = "Портрет Тэхёна BTS"),
            ShopCardItem(id = 1, imageResId = R.drawable.merch_1, price = 1200, currency = '₽', name = "TXT Портрет Ёнджуна"),
            ShopCardItem(id = 2, imageResId = R.drawable.merch_2, price = 1000, currency = '₽', name = "Ateez брелок"),
            ShopCardItem(id = 3, imageResId = R.drawable.merch_3, price = 1500, currency = '₽', name = "XG шоппер"),
            ShopCardItem(id = 4, imageResId = R.drawable.merch_4, price = 1250, currency = '₽', name = "Брелок Тэхён BTS"),
        )
    }

    val sliderConfig = SliderConfig(
        label = "Мерч",
        isHaveArrow = true,
        onClickToArrow = {},
        items = items
    )

    Column(
        modifier = modifier
    ){
        Header()

        Column {
            // Artists
            MyArtists(
                modifier = Modifier
                    .padding(bottom = 44.dp, start = 16.dp, end = 16.dp)
            )

            //Merch
            RowSlider(
                modifier = Modifier
                    .padding(),
                label = sliderConfig.label,
                isHaveArrow = sliderConfig.isHaveArrow,
                onClickToArrow = sliderConfig.onClickToArrow,
                items = sliderConfig.items
            ) { item ->
                ShopCard(data = item as ShopCardItem)
            }

            //Posts
            LazyColumn (){ }
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Image(
            modifier = Modifier.padding(start = 22.dp),
            painter = painterResource(R.drawable.logo),
            contentDescription = "Logo"
        )
        Text(
            text = "K-wave",
            style = getGradientTextStyle(),
            fontSize = 36.sp,
            fontFamily = GochiHand,
            fontWeight = FontWeight.Light
        )
        Image(

            modifier = Modifier.padding(end = 22.dp),
            painter = painterResource(R.drawable.notification),
            contentDescription = "Notification"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMainScreen() {
    HomeScreen()
}