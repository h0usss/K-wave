package com.cdlzrn.kwave.presentation.screen.mainSubScreen.home

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistCircleCard
import com.cdlzrn.kwave.presentation.asset.card.ShopCard
import com.cdlzrn.kwave.presentation.asset.getGradientTextStyle
import com.cdlzrn.kwave.presentation.theme.ui.GochiHand
import com.cdlzrn.kwave.presentation.viewmodel.HomeViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel<HomeViewModel>()
) {

    val allFollowArtistFlow = remember(viewModel, authUserIdLong) {
        viewModel.finalArtistItemsFlow
    }

    val artistsItems: List<ArtistCardItem> by allFollowArtistFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val merchItems: List<ShopCardItem> = remember {
        listOf(
            ShopCardItem(id = 0, imageResId = R.drawable.merch_0, price = 1000, currency = Currency.RUB, name = "Портрет Тэхёна BTS"),
            ShopCardItem(id = 1, imageResId = R.drawable.merch_1, price = 1200, currency = Currency.RUB, name = "TXT Портрет Ёнджуна"),
            ShopCardItem(id = 2, imageResId = R.drawable.merch_2, price = 1000, currency = Currency.RUB, name = "Ateez брелок"),
            ShopCardItem(id = 3, imageResId = R.drawable.merch_3, price = 1500, currency = Currency.RUB, name = "XG шоппер"),
            ShopCardItem(id = 4, imageResId = R.drawable.merch_4, price = 1250, currency = Currency.RUB, name = "Брелок Тэхён BTS"),
        )
    }

    val merchConfig = SliderConfig(
        label = "Мерч",
        isHaveArrow = true,
        items = merchItems
    )

    val artistsConfig = remember(artistsItems){
        SliderConfig(
            label = "Мои Артисты",
            isHaveArrow = false,
            items = artistsItems
        )
    }

    Column(
        modifier = modifier
    ){
        Header()

        Column {

            RowSlider(
                modifier = Modifier.padding(bottom = 36.dp),
                contentPadding = 32.dp,
                config = artistsConfig
            ) { index, data ->
                ArtistCircleCard(
                    data = data,
                    isHavePlus = data.name == "plus"
                )
            }

            //Merch
            RowSlider(
                modifier = Modifier
                    .padding(),
                config = merchConfig
            ) { item ->
                ShopCard(data = item)
            }

            //Posts
            LazyColumn (

            ){

            }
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

//@Preview(showBackground = true)
//@Composable
//fun PreviewMainScreen() {
//    HomeScreen()
//}