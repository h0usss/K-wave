package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.GochiHandCyrillic
import com.cdlzrn.kwave.presentation.theme.ui.Gray70
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleBorder

@Composable
fun PaymentSuccess(
    modifier: Modifier = Modifier,
    navToShopHome: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(start = 16.dp, end = 16.dp, top = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ){
        Header()
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Image(
                modifier = Modifier
                    .size(width = 223.dp, height = 192.dp)
                    .padding(top = 54.dp),
                painter = painterResource(R.drawable.fill_cart),
                contentDescription = "Full cart"
            )
            Text(
                modifier = Modifier.padding(top = 16.dp),
                text = "Оплата прошла успешно!\nСпасибо за покупку!",
                color = Gray70,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            GradientButton(
                modifier = Modifier.padding(top = 18.dp),
                fill = false,
                border = true,
                borderColor = PurpleBorder,
                text = "Готово",
                roundSize = 10.dp,
                onClick = {
                    navToShopHome()
                }
            )
        }

        Text(
            modifier = Modifier.padding(top = 16.dp),
            text = "",
            color = Gray70,
            fontSize = 14.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            text = "Корзина",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "",
            color = Black80,
            fontSize = 36.sp,
            fontFamily = GochiHandCyrillic,
            fontWeight = FontWeight.Light
        )
    }
}

@Preview
@Composable
private fun Preview() {
    PaymentSuccess(
        modifier = Modifier.fillMaxSize(),
        navToShopHome = {}
    )
}