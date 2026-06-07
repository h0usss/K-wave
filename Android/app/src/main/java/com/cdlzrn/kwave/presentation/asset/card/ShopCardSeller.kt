package com.cdlzrn.kwave.presentation.asset.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText

@Composable
fun ShopCardSeller(
    modifier: Modifier = Modifier,
    data: ShopCardItem,
    onCardClick: () -> Unit = {},
    onAddToCartClick: (Long) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCardClick() },
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(8.dp)),
                painter = painterResource(data.imageResId),
                contentDescription = data.name,
                contentScale = ContentScale.Crop
            )
            Image(
                modifier = Modifier
                    .padding(8.dp)
                    .size(24.dp),
                painter = painterResource(R.drawable.red_like),
                contentDescription = "Favorite"
            )
        }
        Text(
            modifier = Modifier.padding(top = 8.dp),
            text = data.name,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            maxLines = 2
        )
        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = data.price.toString() + data.currency.symbol,
            color = PurpleText,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        GradientButton(
            modifier = Modifier
                .padding(top = 8.dp)
                .height(32.dp),
            fill = true,
            text = "В корзину",
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 12,
            roundSize = 8.dp,
            onClick = { onAddToCartClick(data.id) }
        )
    }
}
