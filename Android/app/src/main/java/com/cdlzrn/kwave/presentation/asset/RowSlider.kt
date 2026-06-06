package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.data.model.SliderItem
import com.cdlzrn.kwave.presentation.asset.card.ShopCard
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy

@Composable
fun <T : SliderItem> RowSlider(
    modifier: Modifier = Modifier,
    config: SliderConfig<T>,
    contentPadding: Dp = 12.dp,
    btnText: String = "Ешё",
    onButtonClick: () -> Unit = {},
    cardContent: @Composable (index: Int, data: T) -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = config.label,
                color = Black80,
                fontSize = 18.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
            if (config.isHaveArrow){
                Image(
                    painter = painterResource(R.drawable.arrow_black),
                    contentDescription = "Arrow black",
                    contentScale = ContentScale.FillBounds
                )
            }
        }

        LazyRow(
            modifier = Modifier.padding(bottom = 16.dp),
            contentPadding = PaddingValues(start = 16.dp)
        ){
            itemsIndexed(items = config.items){ index, item ->
                Box(
                    modifier = Modifier
                        .padding( end = contentPadding)
                ) {
                    cardContent(index, item)
                }
            }
        }

        if (config.isHaveButton){
            GradientButton(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                fill = false,
                text = btnText,
                roundSize = 10.dp,
                isHaveArrow = true,
                onClick = onButtonClick
            )
        }
    }
}

@Composable
fun <T : SliderItem> RowSlider(
    modifier: Modifier = Modifier,
    config: SliderConfig<T>,
    contentPadding: Dp = 12.dp,
    btnText: String = "Ешё",
    onButtonClick: () -> Unit = {},
    cardContent: @Composable (data: T) -> Unit,
) {
    RowSlider(
        modifier = modifier,
        config = config,
        contentPadding = contentPadding,
        btnText = btnText,
        onButtonClick = onButtonClick,
        cardContent = { _, data -> cardContent(data) }
    )
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    RowSlider(
        modifier = Modifier,
        config = SliderConfig(
            label = "ABOBA",
            isHaveArrow = true,
            isHaveButton = true,
            items = listOf(
                ShopCardItem(),
                ShopCardItem(name = "dfsafsd sd as sdf sa fds fdg"),
                ShopCardItem(),
            )
        )
    ){ item ->
        ShopCard(
            data = item,
            inCart = false,
            onBuyClick = {d, f -> true}
        )
    }
}
