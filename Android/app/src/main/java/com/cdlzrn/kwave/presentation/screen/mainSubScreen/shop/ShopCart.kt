package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.Gray70

@Composable
fun ShopCart(
    modifier: Modifier = Modifier,
    navToShopHome: () -> Unit
){
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Корзина",
            color = Gray100,
            fontSize = 20.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Start
        )
        Image(
            modifier = Modifier
                .width(186.dp)
                .height(160.dp)
                .padding(top = 54.dp),
            painter = painterResource(R.drawable.empty_cart),
            contentDescription = "Empty cart"
        )
        Text(
            modifier = Modifier.padding(top = 54.dp),
            text = "В вашей корзине\nпока ничего нет",
            color = Gray70,
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        GradientButton(
            modifier = Modifier.padding(top = 18.dp),
            fill = true,
            text = "За покупками",
            roundSize = 10.dp,
            onClick = {
                navToShopHome()
            }
        )
    }
}

@Preview
@Composable
private fun Preview() {
    ShopCart(
        navToShopHome = {}
    )
}