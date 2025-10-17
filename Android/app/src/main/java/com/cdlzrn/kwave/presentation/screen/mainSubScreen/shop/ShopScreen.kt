package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.domain.model.Screen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShopScreen(
    modifier: Modifier = Modifier,
    setBottomNavBarShow: (Boolean) -> Unit
) {
    val navController = rememberNavController()

    Column(
        modifier = modifier
            .background(Color.White)
    ){
        NavHost(
            navController = navController,
            startDestination = Screen.ShopHome.route
        ){
            composable (route = Screen.ShopHome.route) {
                ShopHome(
                    navToCart = { navController.navigate(route = Screen.ShopCart.route) },
                    navToProduct = { navController.navigate(route = Screen.ShopProduct.route) }
                )
            }
            composable (route = Screen.ShopCart.route) {
                ShopCart(
                    navToShopHome = { navController.navigate(route = Screen.ShopHome.route) { popUpTo( route = Screen.ShopHome.route){ inclusive = true } } },
                    setBottomNavBarShow = setBottomNavBarShow
                )
            }

            composable (route = "product") {
                val productID = 0L
                ShopProduct(
                    productID = productID,
                    navToHome = { navController.navigate(route = Screen.ShopHome.route) { popUpTo( route = Screen.ShopHome.route){ inclusive = true } } },
                    navToCart = { navController.navigate(route = Screen.ShopCart.route) },
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
private fun Preview() {
    ShopScreen(
        setBottomNavBarShow = {}
    )
}