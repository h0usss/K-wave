package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.domain.model.ArtistCardItem
import com.cdlzrn.kwave.domain.model.Currency
import com.cdlzrn.kwave.domain.model.ShopCardItem
import com.cdlzrn.kwave.domain.model.SliderConfig
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistRoundedCard
import com.cdlzrn.kwave.presentation.asset.card.ShopCard

@Composable
fun  ShopHome(
    modifier: Modifier = Modifier,
    navToProduct: () -> Unit,
    navToCart: () -> Unit
) {
    val myArtistItems: List<ArtistCardItem> = listOf(
        ArtistCardItem(id = 0, name = "BTS", imageResId = R.drawable.bts),
        ArtistCardItem(id = 1, name = "The Rose", imageResId = R.drawable.the_rose),
        ArtistCardItem(id = 2, name = "Ateez", imageResId = R.drawable.ateez),
        ArtistCardItem(id = 3, name = "TOMMOROW X TOGETHER", imageResId = R.drawable.txt),
        ArtistCardItem(id = 4, name = "XG", imageResId = R.drawable.xg),
    )

    val shopItemsBts: List<ShopCardItem> = listOf(
        ShopCardItem(id = 0, price = 1000, name = "Портрет Тэхёна BTS", currency = Currency.RUB, imageResId = R.drawable.merch_0),
        ShopCardItem(id = 1, price = 800,  name = "Карты BTS Fake love", currency = Currency.RUB, imageResId = R.drawable.merch_5),
        ShopCardItem(id = 2, price = 1250, name = "Брелок Тэхёе BTS", currency = Currency.RUB, imageResId = R.drawable.merch_4),
        ShopCardItem(id = 3, price = 1000, name = "BTS PTD карты", currency = Currency.RUB, imageResId = R.drawable.merch_6),
        ShopCardItem(id = 4, price = 1000, name = "Орешки биг боб", currency = Currency.RUB, imageResId = R.drawable.merch_7),
    )

    val shopItemsRose: List<ShopCardItem> = listOf(
        ShopCardItem(id = 0, price = 800,  name = "The Rose медиатор", currency = Currency.RUB, imageResId = R.drawable.merch_8),
        ShopCardItem(id = 1, price = 1000, name = "The Rose футболка", currency = Currency.RUB, imageResId = R.drawable.merch_9),
        ShopCardItem(id = 2, price = 6000, name = "The Rose лайтстик", currency = Currency.RUB, imageResId = R.drawable.merch_10),
        ShopCardItem(id = 3, price = 1900, name = "The Rose Heal альбом", currency = Currency.RUB, imageResId = R.drawable.merch_11),
        ShopCardItem(id = 4, price = 1000, name = "Портрет The Rose", currency = Currency.RUB, imageResId = R.drawable.merch_12),
    )

    val shopItemsAteez: List<ShopCardItem> = listOf(
        ShopCardItem(id = 0, price = 1000, name = "Ateez брелок", currency = Currency.RUB, imageResId = R.drawable.merch_13),
        ShopCardItem(id = 1, price = 700,  name = "Ateez открытка", currency = Currency.RUB, imageResId = R.drawable.merch_17),
        ShopCardItem(id = 2, price = 1550, name = "Ateez шоппер", currency = Currency.RUB, imageResId = R.drawable.merch_15),
        ShopCardItem(id = 3, price = 1000, name = "Ateez брелок", currency = Currency.RUB, imageResId = R.drawable.merch_16),
        ShopCardItem(id = 4, price = 1000, name = "Ateez карта Ёсан", currency = Currency.RUB, imageResId = R.drawable.merch_17),
    )

    val myArtistConfig: SliderConfig<ArtistCardItem> = SliderConfig(
        label = "Мои артисты",
        isHaveArrow = true,
        items = myArtistItems,
    )

    val shopConfigs: List<SliderConfig<ShopCardItem>> = listOf(
        SliderConfig(label = "BTS", isHaveArrow = false, items = shopItemsBts),
        SliderConfig(label = "The Rose", isHaveArrow = false, items = shopItemsRose),
        SliderConfig(label = "Ateez", isHaveArrow = false, items = shopItemsAteez),
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .background(Color.White)
            .verticalScroll(scrollState)
    ){
        Header(
            navToCart = navToCart
        )

        RowSlider(
            modifier = Modifier
                .padding(vertical = 24.dp),
            config = myArtistConfig
        ) { item ->
            ArtistRoundedCard(
                data = item
            )
        }

        shopConfigs.forEach { config ->
            RowSlider(
                config = config
            ) { item ->
                ShopCard(
                    data = item,
                    onCardClick = { navToProduct() }
                )
            }
            GradientButton(
                modifier = Modifier
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp),
                fill = false,
                text = "Посмотреть все",
                roundSize = 10.dp,
                isHaveArrow = true,
                onClick = {}
            )
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    navToCart: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Image(
            modifier = Modifier.padding(start = 16.dp),
            painter = painterResource(R.drawable.menu),
            contentDescription = "Menu"
        )
        Image(
            modifier = Modifier,
            painter = painterResource(R.drawable.shop),
            contentDescription = "Shop"
        )
        Box(
            modifier = Modifier.padding(end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ){
            Image(
                modifier = Modifier
                    .clickable{
                        navToCart()
                    },
                painter = painterResource(R.drawable.cart),
                contentDescription = "Cart"
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    ShopHome(
        navToProduct = {},
        navToCart = {},
    )
}