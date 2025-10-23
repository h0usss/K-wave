package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.data.model.Screen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.EmptyCart
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.Payment
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.PaymentSuccess
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.ProductsScreen

@Composable
fun ShopCart(
    modifier: Modifier = Modifier,
    navToShopHome: () -> Unit,
    setBottomNavBarShow: (Boolean) -> Unit
){
    val navController = rememberNavController()

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = Screen.ShopCartCheckCart.route
    ){
        composable(route = Screen.ShopCartCheckCart.route) {
            if (false){ // cart.isEmpty
                EmptyCart(
                    navToShopHome = navToShopHome
                )
            }
            else{
                ProductsScreen(
                    navToShopHome = navToShopHome,
                    navToPayment = { navController.navigate(route = Screen.ShopCartPayment.route) }
                )
            }
        }

        composable(route = Screen.ShopCartPayment.route) {

            DisposableEffect(Unit) {
                setBottomNavBarShow(false)

                onDispose {
                    setBottomNavBarShow(true)
                }
            }

            Payment(
                navToThanks = { navController.navigate(route = Screen.ShopCartThanks.route) { popUpTo(route = Screen.ShopCartThanks.route) {inclusive = true} } },
                navToCart = { navController.navigate(route = Screen.ShopCartCheckCart.route) { popUpTo(route = Screen.ShopCartCheckCart.route) {inclusive = true} } }
            )
        }

        composable(route = Screen.ShopCartThanks.route) {
            PaymentSuccess(
                navToShopHome = navToShopHome
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    ShopCart(
        navToShopHome = {},
        setBottomNavBarShow = {}
    )
}