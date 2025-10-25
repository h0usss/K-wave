package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistRoundedCard
import com.cdlzrn.kwave.presentation.asset.card.ShopCard
import com.cdlzrn.kwave.presentation.viewmodel.ShopHomeViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShopHome(
    modifier: Modifier = Modifier,
    navToProduct: (Long) -> Unit,
    navToCart: () -> Unit,
    viewModel: ShopHomeViewModel = viewModel<ShopHomeViewModel>(),
) {

    val myArtistItemsFlow = remember(viewModel, authUserIdLong) {
        viewModel.artistItemsFlow
    }

    val myArtistItems: List<ArtistCardItem> by myArtistItemsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val allMerchFlow = remember(viewModel, authUserIdLong) {
        viewModel.allMerchFlow
    }

    val shopConfigs: List<SliderConfig<ShopCardItem>> by allMerchFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val myArtistConfig: SliderConfig<ArtistCardItem> = SliderConfig(
        label = "Мои артисты",
        isHaveArrow = true,
        items = myArtistItems,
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
                    onCardClick = { navToProduct(item.id) }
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

//@Preview
//@Composable
//private fun Preview() {
//    ShopHome(
//        navToProduct = {},
//        navToCart = {},
//    )
//}