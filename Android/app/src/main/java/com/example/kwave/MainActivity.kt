package com.example.kwave

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kwave.presentation.screen.CreateOrLogin
import com.example.kwave.presentation.screen.Interests
import com.example.kwave.presentation.screen.Login
import com.example.kwave.presentation.screen.Main
import com.example.kwave.presentation.screen.Register
import com.example.kwave.presentation.screen.Splash


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            Navigation()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun Navigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "splash"
    ){
        composable (route = "splash"){
            Splash(
                navigateToNext = {
                    navController.navigate("create_or_login"){ popUpTo(0) }
                }
            )
        }

        composable (route = "create_or_login"){
            CreateOrLogin(
                navigateToLogin = { navController.navigate("login") },
                navigateToCreate = { navController.navigate("register") },
                navigateToIncognito = { navController.navigate("main") }
            )
        }

        composable (route = "register"){
            Register(
                navigateToInterests = { navController.navigate("interests") },
                navigateToLogin = { navController.navigate("login") }
            )
        }

        composable (route = "login"){
            Login(
                navigateToRegister = { navController.navigate("register") },
                navigateToMain = { navController.navigate("main") },
                onClickForgotPassword = {},
            )
        }

        composable (route = "interests"){
            Interests(
                navigateToMain = { navController.navigate("main") }
            )
        }

        composable (route = "main"){
            Main()
        }

    }
}
