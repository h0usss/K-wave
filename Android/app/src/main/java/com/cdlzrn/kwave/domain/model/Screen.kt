package com.cdlzrn.kwave.domain.model


sealed class Screen(val route: String) {

    data object Main : Screen("main")
    data object Search : Screen("search")
    data object Chat : Screen("chat")

    data object Shop : Screen("shop")
    data object ShopHome : Screen("home")
    data object ShopCart : Screen("cart")
    data object ShopCartCheckCart : Screen("check_cart")
    data object ShopCartPayment : Screen("payment")
    data object ShopCartThanks : Screen("thanks_screen")
    data object ShopProduct : Screen("product")

    data object Profile : Screen("profile")

}