package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cdlzrn.kwave.data.model.Screen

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
                    navToProduct = { productId ->
                        navController.navigate(route = Screen.ShopProduct.route + "/$productId")
                    }
                )
            }
            composable (route = Screen.ShopCart.route) {
                ShopCart(
                    navToShopHome = { navController.navigate(route = Screen.ShopHome.route) { popUpTo( route = Screen.ShopHome.route){ inclusive = true } } },
                    setBottomNavBarShow = setBottomNavBarShow
                )
            }

            composable (
                route = Screen.ShopProduct.route + "/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.LongType })
            ) { backStackEntry ->
                val productID = backStackEntry.arguments?.getLong("productId") ?: -1L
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