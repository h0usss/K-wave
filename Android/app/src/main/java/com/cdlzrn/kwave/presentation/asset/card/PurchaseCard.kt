package com.cdlzrn.kwave.presentation.asset.card

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.model.PurchaseItemData
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.Inter

@Composable
fun PurchaseCard(
    modifier: Modifier = Modifier,
    data: PurchaseItemData,
    onCardClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .width(140.dp)
            .background(Color.White)
            .clickable { onCardClick() },
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        AsyncImage(
            model = data.image,
            modifier = Modifier
                .fillMaxWidth()
                .size(140.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentDescription = data.name,
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(5) { index ->
                val isFilled = data.rating != null && index < data.rating
                Image(
                    painter = painterResource(if (isFilled) R.drawable.star_fill else R.drawable.star_no_fill),
                    contentDescription = null,
                )
            }
        }

        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = data.name,
            color = Gray100,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
        )

        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = "${data.price}${data.currency.symbol}",
            color = Gray100,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Preview()
@Composable
private fun PreviewFull() {
    PurchaseCard(
        data = PurchaseItemData(
            purchaseId =1,
            productId = 1,
            name = "Портрет Тэхёна",
            price = 123,
            currency = Currency.RUB,
            image = "",
            rating = 4,
        )
    )
}