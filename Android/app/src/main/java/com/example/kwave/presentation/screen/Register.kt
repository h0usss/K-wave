package com.example.kwave.presentation.screen

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.kwave.R
import com.example.kwave.presentation.asset.CheckBox
import com.example.kwave.presentation.asset.GradientButton
import com.example.kwave.presentation.asset.ServiceRegisterButton
import com.example.kwave.presentation.asset.TextField
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gradient

@Composable
fun Register(
    modifier: Modifier = Modifier,
    navigateToInterests: () -> Unit,
    navigateToLogin: () -> Unit
) {

    var isAgreeUserAgreement by remember { mutableStateOf(value = false) }
    val context = LocalContext.current
    val google = remember {
        Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri())
    }
    val apple = remember {
        Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=dQw4w9WgXcQ".toUri())
    }
    // TODO: Проверка  на правильность заполняемвых данных -----------------------------------------
    // TODO: Пароль вводится точками, кнопка для просмотра -----------------------------------------
    // TODO: Для полей правильные клавиатуры -------------------------------------------------------
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Logo"
                )
            }
            Spacer(modifier = Modifier.height(56.dp))
            Text(
                text = "Регистрация",
                color = Gradient,
                fontSize = 32.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 25.dp)
            )

            TextField(
                modifier = Modifier.padding(bottom = 20.dp),
                placeHolder = "Имя",
                isNecessarily = true,
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words,
                )
            )

            TextField(
                modifier = Modifier.padding(bottom = 20.dp),
                placeHolder = "Дата рождения",
                isNecessarily = true,
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Number,
                    capitalization = KeyboardCapitalization.Sentences,
                )
            )

            TextField(
                modifier = Modifier.padding(bottom = 20.dp),
                placeHolder = "E-mail",
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email,
                    capitalization = KeyboardCapitalization.None,
                )
            )

            TextField(
                modifier = Modifier.padding(bottom = 20.dp),
                placeHolder = "Номер телефона",
                isNecessarily = true,
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Phone,
                    capitalization = KeyboardCapitalization.None,
                )
            )

            TextField(
                modifier = Modifier.padding(bottom = 20.dp),
                placeHolder = "Пароль",
                isNecessarily = true,
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Go,
                    keyboardType = KeyboardType.Password,
                    capitalization = KeyboardCapitalization.None,
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CheckBox(
                    checked = isAgreeUserAgreement,
                    onCheckedChange = {
                        isAgreeUserAgreement = !isAgreeUserAgreement
                    },
                    modifier = Modifier
                        .padding(end = 8.dp)
                )

                Text(
                    text = buildAnnotatedString { userAgreement() }
                )
            }
            GradientButton(
                modifier = Modifier
                    .padding(bottom = 16.dp),
                fill = true,
                text = "Создать аккаунт",
                onClick = { navigateToInterests() }
            )
            Text(
                modifier = Modifier.padding(bottom = 13.dp),
                text = "или создать аккаунт с помощью"
            )
            Row(
                modifier = Modifier.padding(bottom = 25.dp),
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

            Text(
                text = buildAnnotatedString {
                    loginAnnotatedString(
                        onClick = { navigateToLogin() }
                    )
                }
            )
        }
    }
}

private fun AnnotatedString.Builder.userAgreement() {
    val style = SpanStyle(
        fontSize = 12.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.Light,
        color = Color.Black
    )

    withStyle(
        style = style
    ) {
        append("Я принимаю условия ")

        withLink(
            LinkAnnotation.Url(
                url = "https://pornhub.com",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Gradient
                    )
                )
            )
        ) {
            append("Пользовательского соглашения")
        }

        append("\nи даю своё согласие на обработку персональных данных.")
    }
}

private fun AnnotatedString.Builder.loginAnnotatedString(
    onClick: () -> Unit
) {
    val style = SpanStyle(
        fontSize = 12.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.Light,
        color = Color.Black
    )

    withStyle(
        style = style
    ) {
        append("Уже есть аккаунт? ")

        withLink(
            LinkAnnotation.Clickable(
                tag = "login",
                linkInteractionListener = LinkInteractionListener {
                    onClick()
                },
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Gradient
                    )
                )
            )
        ) {
            append("Войти")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewRegister() {
    Register(
        navigateToInterests = {},
        navigateToLogin = {}
    )
}