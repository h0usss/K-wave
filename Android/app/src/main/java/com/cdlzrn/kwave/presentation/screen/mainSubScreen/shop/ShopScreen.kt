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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.R

@Composable
fun ShopScreen(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .background(Color.White)
            .verticalScroll(scrollState)
    ){
        Header(
            navToCart = { navController.navigate(route = "cart") }
        )

        NavHost(
            navController = navController,
            startDestination = "cart"
        ){
            composable (route = "home") {
                ShopHome()
            }
            composable (route = "cart") {
                ShopCart(
                    navToShopHome = { navController.navigate(route = "home") }
                )
            }
            composable (route = "payment") {
                ShopPayment()
            }
            composable (route = "product/{productID}") {
                val productID = 0L
                ShopProduct(
                    productID = productID
                )
            }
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
            .padding(top = 20.dp, bottom = 36.dp),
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
                painter = painterResource(R.drawable.empty_cart),
                contentDescription = "Cart"
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    ShopScreen()
}