package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy

@Composable
fun Oops(
    modifier: Modifier = Modifier,
    navToRegister: () -> Unit,
    clickOnClose: () -> Unit,
    navToLogin: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(.95f)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Кажется, вы не авторизовались...",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
            Image(
                modifier = Modifier
                    .clickable {
                        clickOnClose()
                    },
                painter = painterResource(R.drawable.close_oops),
                contentDescription = "Close"
            )
        }

        Text(
            modifier = Modifier.fillMaxWidth().padding(end = 40.dp, bottom = 16.dp),
            text = "Чтобы продолжить, нужно войти или создать аккаунт",
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Normal
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            GradientButton(
                modifier = Modifier.weight(0.6f).padding(end = 12.dp),
                fill = true,
                text = "Создать аккаунт",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15,
                height = 32.dp,
                onClick = {
                    navToRegister()
                }
            )
            GradientButton(
                modifier = Modifier.weight(0.4f),
                fill = false,
                border = true,
                text = "Войти",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15,
                height = 32.dp,
                onClick = {
                    navToLogin()
                }
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun Preview() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Oops(
            navToRegister = {},
            navToLogin = {},
            clickOnClose = {}
        )
    }
}