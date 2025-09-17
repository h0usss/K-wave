package com.example.kwave.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.presentation.asset.Button
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.GochiHand
import com.example.kwave.presentation.theme.ui.Gradient

@Composable
fun CreateOrLogin(
    modifier: Modifier = Modifier,
    navigateToCreate: () -> Unit,
    navigateToLogin: () -> Unit,
    navigateToIncognito: () -> Unit
) {
    Column (
        modifier = modifier
    ){
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction = .65f)
//                .gradientBackgroundv2()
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
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ){
            Column (
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Button(
                    fill = true,
                    text = "Создать аккаунт",
                    onClick = navigateToCreate
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    fill = false,
                    text = "Войти",
                    onClick = navigateToLogin
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Продолжить без входа",
                    color = Gradient,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier
                        .clickable(onClick = navigateToIncognito)
                )
            }
        }
    }

}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewScreen() {
    CreateOrLogin(
        navigateToCreate = {},
        navigateToLogin = {},
        navigateToIncognito = {}
    )
}


