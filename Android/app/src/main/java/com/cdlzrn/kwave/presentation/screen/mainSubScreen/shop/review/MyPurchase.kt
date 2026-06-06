package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.asset.card.PurchaseCard
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.viewmodel.MyPurchaseViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MyPurchase(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit,
    navToReview: (Long) -> Unit,
    viewModel: MyPurchaseViewModel = viewModel()
) {
    val purchases by viewModel.purchasesState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        PurchaseHeader(onBackClick = navToBack)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(purchases) { item ->
                PurchaseCard(
                    data = item,
                    onCardClick = {
                        if (item.rating == null) {
                            navToReview(item.productId)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PurchaseHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp, start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable { onBackClick() },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            text = "Мои покупки",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.size(24.dp))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showSystemUi = true)
@Composable
private fun MyPurchasePreview() {
    MyPurchase(
        navToBack = {},
        navToReview = {}
    )
}
