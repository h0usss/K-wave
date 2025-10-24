package com.cdlzrn.kwave.presentation.screen

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.BottomNavBarItem
import com.cdlzrn.kwave.data.model.Screen
import com.cdlzrn.kwave.presentation.asset.BottomNavBar
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat.ChatScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.home.HomeScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.ProfileScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.search.SearchScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.ShopScreen

@SuppressLint("AutoboxingStateCreation")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Main(modifier: Modifier = Modifier) {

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

    val navController = rememberNavController()
    var isBottomNavBarShow by remember { mutableStateOf( true ) }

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
                composable(Screen.Main.route)   {
                    HomeScreen(
                        navToShop = { navController.navigate(route = Screen.Shop.route){ popUpTo(route = Screen.Main.route) {inclusive = true} } }
                    )
                }
                composable(Screen.Search.route) { SearchScreen() }
                composable(Screen.Chat.route)   { ChatScreen()}
                composable(Screen.Shop.route)   {
                    ShopScreen(
                        setBottomNavBarShow = {bool -> isBottomNavBarShow = bool }
                    )
                }
                composable(Screen.Profile.route){ ProfileScreen()}
            }
        }

        AnimatedVisibility(
            visible = isBottomNavBarShow
        ) {
            BottomNavBar(
                navController = navController,
                items = items
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showSystemUi = true)
@Composable
fun PreviewMain() {
    Main()
}