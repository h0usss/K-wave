package com.example.kwave.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.GochiHand
import com.example.kwave.presentation.theme.ui.Splash
import kotlinx.coroutines.delay


@Composable
fun Splash(
    modifier: Modifier = Modifier,
    navigateToNext: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }
    val imageAlpha by animateFloatAsState(
        targetValue = if (currentStep >= 2) 1f else 0f,
        animationSpec = tween (durationMillis = 1000)
    )

    LaunchedEffect(key1 = currentStep) {
        when (currentStep) {
            1 -> { // Purple
                delay(500)
                currentStep = 2
            }
            2 -> { // Gradient
                delay(1000)
                currentStep = 3
            }
            3 -> { // Main name
                delay(1000)
                currentStep = 4
            }
            4 -> { // Sub text
                delay(2000)
                navigateToNext()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Splash)
    ) {

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .paint(
                    painter = painterResource(id = R.drawable.gradient),
                    contentScale = ContentScale.FillBounds,
                    alpha = imageAlpha
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
            ) {
                AnimatedVisibility(
                    visible = currentStep >= 3,
                    enter = fadeIn(animationSpec = tween(durationMillis = 1000))
                ) {
                    Text(
                        text = "K-wave",
                        color = Color.White,
                        fontFamily = GochiHand,
                        fontWeight = FontWeight.Normal,
                        fontSize = 64.sp
                    )
                }

                AnimatedVisibility(
                    visible = currentStep >= 4,
                    enter = fadeIn(animationSpec = tween(durationMillis = 1000)) + expandVertically()
                ) {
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
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewSplash() {
    Splash(
        navigateToNext = {}
    )
}