package com.example.kwave.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.GochiHand
import com.example.kwave.presentation.theme.ui.Gradient
import kotlinx.coroutines.delay


@Composable
fun Splash(
    modifier: Modifier = Modifier,
    navigateToNext: () -> Unit
) {
    LaunchedEffect(key1 = true)
    {
        delay(2000)
        navigateToNext()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Gradient)
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
        ){
            Text(
                text = "K-wave",
                color = Color.White,
                fontFamily = GochiHand,
                fontWeight = FontWeight.Normal,
                fontSize = 64.sp
            )
            Text(
                text = "k-pop next to you",
                color = Color.White,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp
            )
        }
    }
}

