package com.example.kwave

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
//        enableEdgeToEdge()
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
            Register()
        }

        composable (route = "login"){
            Login()
        }

        composable (route = "interests"){
            Interests()
        }

        composable (route = "main"){
            Main()
        }

    }
}
