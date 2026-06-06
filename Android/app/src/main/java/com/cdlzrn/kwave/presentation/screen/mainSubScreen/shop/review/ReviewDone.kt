package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleBorder

@Composable
fun ReviewDone(
    modifier: Modifier = Modifier,
    navToShop: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(250.dp),
            painter = painterResource(R.drawable.success_review),
            contentDescription = "Success"
        )
        
        Text(
            modifier = Modifier.padding(top = 16.dp),
            text = "Отзыв успешно отправлен!\nСпасибо!",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )

        GradientButton(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            fill = false,
            border = true,
            borderColor = PurpleBorder,
            text = "Готово",
            onClick = navToShop
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ReviewDonePreview() {
    ReviewDone(
        navToShop = {}
    )
}
