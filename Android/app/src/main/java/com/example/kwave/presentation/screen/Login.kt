package com.example.kwave.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.asset.GradientButton
import com.example.kwave.presentation.asset.ServiceRegisterButton
import com.example.kwave.presentation.asset.TextField
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gradient
import com.example.kwave.presentation.theme.ui.Gray100

@Composable
fun Login(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            Text(text = "K-wave")
            Text(text = "Вход")
        }
        Box(
            contentAlignment = Alignment.Center
        ) {
            Column (
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                TextField(placeHolder = "E-mail/Номер телефона/никнейм")

                TextField(placeHolder = "Пароль")

                Text(text = "Забыли пароль?")

                GradientButton(fill = false, text = "Войти", onClick = {})

                Text(text = "или войти с помощью")

                Row(
                    horizontalArrangement = Arrangement.Center
                ) {
                    ServiceRegisterButton(
                        painter = painterResource(R.drawable.google_logo),
                        contentDescription = "Auth by Google",
                        onClick = {}
                    )
                    Spacer(modifier = Modifier.width(36.dp))
                    ServiceRegisterButton(
                        painter = painterResource(R.drawable.apple),
                        contentDescription = "Auth by Apple",
                        imageModifier = Modifier.offset(y = (-2).dp),
                        onClick = {}
                    )
                }

                Text(buildAnnotatedString { createAccount(onClick = {}) })
            }
        }
    }
}

private fun AnnotatedString.Builder.createAccount(
    onClick: () -> Unit
) {
    withStyle(
        style = SpanStyle(
            color = Gray100,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Light,
            fontSize = 14.sp
        )
    ) {
        append("Нет аккаунта? ")

        withLink(
            link = LinkAnnotation.Clickable(
                tag = "Register",
                linkInteractionListener = {
                    onClick()
                },
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Gradient
                    )
                )
            )
        ) {
            append("Создать")
        }
    }

}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewLogin() {
    Login()
}