package com.example.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.kwave.domain.model.ShopCardItem
import com.example.kwave.domain.model.SliderItem
import com.example.kwave.presentation.screen.mainSubScreen.shop.ShopCard
import com.example.kwave.presentation.theme.ui.Gilroy

@Composable
fun <T : SliderItem> RowSlider(
    modifier: Modifier = Modifier,
    label: String,
    isHaveArrow: Boolean,
    onClickToArrow: () -> Unit = {},
    items: List<T>,
    cardContent: @Composable (data: T) -> Unit,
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

        LazyRow(
            contentPadding = PaddingValues(start = 16.dp)
        ){
            items(items = items){ item ->
                Box(
                    modifier = Modifier
                        .padding( end = 12.dp )
                ) {
                    cardContent(item)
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
        items = listOf(ShopCardItem(),ShopCardItem(),ShopCardItem())
    ){ item ->
        ShopCard(data = item)
    }
}