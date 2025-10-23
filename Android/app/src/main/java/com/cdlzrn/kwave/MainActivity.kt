package com.cdlzrn.kwave

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cdlzrn.kwave.presentation.screen.CreateOrLogin
import com.cdlzrn.kwave.presentation.screen.Interests
import com.cdlzrn.kwave.presentation.screen.Login
import com.cdlzrn.kwave.presentation.screen.Main
import com.cdlzrn.kwave.presentation.screen.Register
import com.cdlzrn.kwave.presentation.screen.Splash


@RequiresApi(Build.VERSION_CODES.O)
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            Navigation()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun Navigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = "splash"
    ){
        composable (route = "splash"){
            Splash(
                navigateToNext = {
                    navController.navigate("create_or_login"){ popUpTo("splash") { inclusive = true } }
                }
            )
        }

        composable (route = "create_or_login"){
            CreateOrLogin(
                navigateToLogin = { navController.navigate("login") },
                navigateToCreate = { navController.navigate("register") },
                navigateToIncognito = { navController.navigate("main"){ popUpTo("create_or_login") { inclusive = true } } }
            )
        }

        composable (route = "register"){
            Register(
                navigateToInterests = { navController.navigate("interests"){ popUpTo("register") } },
                navigateToLogin = { navController.navigate("login"){ popUpTo("create_or_login") } }
            )
        }

        composable (route = "login"){
            Login(
                navigateToRegister = { navController.navigate("register") { popUpTo("create_or_login") }},
                navigateToMain = { navController.navigate("main") { popUpTo("create_or_login") { inclusive = true } }},
                onClickForgotPassword = {},
            )
        }

        composable (route = "interests"){
            Interests(
                navigateToMain = { navController.navigate("main") { popUpTo("create_or_login") { inclusive = true } }}
            )
        }

        composable (route = "main"){
            Main()
        }

    }
}
