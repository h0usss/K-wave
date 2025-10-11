package com.cdlzrn.kwave.presentation.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.domain.model.BottomNavBarItem
import com.cdlzrn.kwave.presentation.asset.BottomNavBar
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat.ChatScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.home.HomeScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.ProfileScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.search.SearchScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.ShopScreen

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object Search : Screen("search")
    data object Chat : Screen("chat")
    data object Shop : Screen("shop")
    data object Profile : Screen("profile")
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Main(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    val items: List<BottomNavBarItem> = listOf(
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.logo_mini),
            imageUnselected = painterResource(R.drawable.logo_mini_uncolored),
            label = "Главная",
            route = Screen.Main.route
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.search),
            imageUnselected = painterResource(R.drawable.search_uncolored),
            label = "Поиск",
            route = Screen.Search.route
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.chat),
            imageUnselected = painterResource(R.drawable.chat_uncolored),
            label = "Чат",
            route = Screen.Chat.route
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.shop),
            imageUnselected = painterResource(R.drawable.shop_uncolored),
            label = "Магазин",
            route = Screen.Shop.route
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.profile),
            imageUnselected = painterResource(R.drawable.profile_uncolored),
            label = "Профиль",
            route = Screen.Profile.route
        ),
    )

    Column(
        modifier = modifier.fillMaxSize()
    ){

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ){
            NavHost(
                navController = navController,
                startDestination = Screen.Main.route
            ){
                composable(Screen.Main.route)   { HomeScreen() }
                composable(Screen.Search.route) { SearchScreen() }
                composable(Screen.Chat.route)   { ChatScreen()}
                composable(Screen.Shop.route)   { ShopScreen()}
                composable(Screen.Profile.route){ ProfileScreen()}
            }
        }

        BottomNavBar(
            navController = navController,
            items = items
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showSystemUi = true)
@Composable
fun PreviewMain() {
    Main()
}