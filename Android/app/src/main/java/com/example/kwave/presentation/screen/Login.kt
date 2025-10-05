package com.example.kwave.presentation.screen

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.kwave.R
import com.example.kwave.presentation.asset.GradientButton
import com.example.kwave.presentation.asset.ServiceRegisterButton
import com.example.kwave.presentation.asset.TextField
import com.example.kwave.presentation.asset.getGradientBrush
import com.example.kwave.presentation.theme.ui.Error
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.GochiHand
import com.example.kwave.presentation.theme.ui.Gray100

// TODO: Проверка  на правильность заполняемвых данных -----------------------------------------
// TODO: Пароль вводится точками, кнопка для просмотра -----------------------------------------
// TODO: Для полей правильные клавиатуры -------------------------------------------------------

@Composable
fun Login(
    modifier: Modifier = Modifier,
    navigateToMain: () -> Unit,
    navigateToRegister: () -> Unit,
    onClickForgotPassword: () -> Unit
) {
    val context = LocalContext.current
    val google = remember {
        Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri())
    }
    val apple = remember {
        Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri())
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .paint(
                    painter = painterResource(id = R.drawable.gradient_login),
                    contentScale = ContentScale.FillBounds
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(top = 98.dp),
                text = "K-wave",
                fontFamily = GochiHand,
                fontWeight = FontWeight.Light,
                fontSize = 64.sp,
                color = Color.White
            )
            Text(
                modifier = Modifier.padding(top = 120.dp),
                text = "Вход",
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                color = Color.White
            )
        }
        Box(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column (
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                TextField(placeHolder = "E-mail/Номер телефона/никнейм")

                TextField(
                    modifier = Modifier.padding(top = 22.dp),
                    placeHolder = "Пароль"
                )

                Row(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Row(
//                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Icon(
//                            modifier = Modifier.size(13.dp),
                            imageVector = ImageVector.vectorResource(R.drawable.warning),
                            contentDescription = "Warning",
                            tint = Error
                        )
                        Text(
                            modifier = Modifier
                                .padding(start = 2.dp, top = 1.dp)
                                .clickable{ onClickForgotPassword() },

                            text = "Неправильный логин или пароль",
                            style = TextStyle(
                                color = Error,
                                fontSize = 12.sp,
                                fontFamily = Gilroy,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Text(
                        modifier = Modifier
                            .clickable{ onClickForgotPassword() },

                        text = "Забыли пароль?",
                        style = TextStyle(
                            brush = getGradientBrush()
                        )
                    )
                }

                GradientButton(
                    modifier = Modifier
                        .padding(top = 106.dp),
                    fill = false,
                    text = "Войти",
                    onClick = {
                        navigateToMain()
                    }
                )

                Text(
                    modifier = Modifier
                        .padding(top = 16.dp),
                    style = TextStyle(
                        brush = getGradientBrush()
                    ),
                    text = "или войти с помощью",
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.Light,
                    fontSize = 14.sp
                )

                Row(
                    modifier = Modifier
                        .padding(top = 13.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ServiceRegisterButton(
                        painter = painterResource(R.drawable.google_logo),
                        contentDescription = "Auth by Google",
                        onClick = {
                            context.startActivity(google)
                        }
                    )
                    Spacer(modifier = Modifier.width(36.dp))
                    ServiceRegisterButton(
                        painter = painterResource(R.drawable.apple),
                        contentDescription = "Auth by Apple",
                        imageModifier = Modifier.offset(y = (-2).dp),
                        onClick = {
                            context.startActivity(apple)
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(top = 23.dp)
                ){
                    Text(
                        text = "Нет аккаунта? ",
                        color = Gray100,
                        fontSize = 14.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        modifier = Modifier
                            .clickable{
                                navigateToRegister()
                            },
                        style = TextStyle(
                            brush = getGradientBrush()
                        ),
                        text = "Создать",
                        fontSize = 14.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewLogin() {
    Login(
        navigateToMain = {},
        navigateToRegister = {},
        onClickForgotPassword = {}
    )
}