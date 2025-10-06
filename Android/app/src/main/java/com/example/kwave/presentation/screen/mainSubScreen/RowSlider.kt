package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.asset.getGradientTextStyle
import com.example.kwave.presentation.theme.ui.Gilroy

@Composable
fun RowSlider(
    modifier: Modifier = Modifier,
    label: String,
    isHaveArrow: Boolean,
    onClickToArrow: () -> Unit = {},
    cardContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                text = label,
                style = getGradientTextStyle(),
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
            if (isHaveArrow){
                Image(
                    modifier = Modifier
                        .clickable{
                            onClickToArrow()
                                  },
                    painter = painterResource(R.drawable.arrow_gradient),
                    contentDescription = null,
                )
            }
        }

        LazyRow(){
            items(4){ index ->
                Box(
                    modifier = Modifier
                        .padding(
                            start = if (index == 0) 16.dp else 0.dp,
                            end = 12.dp
                        )
                ) {
                    cardContent()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    RowSlider(
        label = "Мерч",
        isHaveArrow = true,
        onClickToArrow = {},
    ){
        ShopCard()
    }
}