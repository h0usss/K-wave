package com.cdlzrn.kwave.presentation.asset.card

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black100
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter

@Composable
fun ShopCardSeller(
    modifier: Modifier = Modifier,
    data: ShopCardItem,
    inCart: Boolean = false,
    isDark: Boolean = false,
    onCardClick: () -> Unit = {},
    onAddToCartClick: (Long) -> Unit = {},
    onRemoveFromCartClick: (Long) -> Unit = {},
) {
    var buttonFill by remember(inCart) { mutableStateOf(!inCart) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCardClick() },
        horizontalAlignment = Alignment.Start
    ) {
        AsyncImage(
            model = data.imageUri,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentDescription = data.name,
            contentScale = ContentScale.Crop
        )
        Text(
            modifier = Modifier.padding(top = 8.dp),
            text = data.name,
            color = if (isDark) Color.White else Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            maxLines = 2
        )
        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = data.price.toString() + data.currency.symbol,
            color = if (isDark) Color.White else Black100,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        GradientButton(
            modifier = Modifier
                .padding(top = 8.dp)
                .height(32.dp),
            fill = buttonFill,
            text = if (buttonFill) "В корзину" else "В корзине",
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 12,
            roundSize = 8.dp,
            onClick = {
                if (buttonFill) onAddToCartClick(data.id)
                else onRemoveFromCartClick(data.id)
                buttonFill = !buttonFill
            }
        )
    }
}
