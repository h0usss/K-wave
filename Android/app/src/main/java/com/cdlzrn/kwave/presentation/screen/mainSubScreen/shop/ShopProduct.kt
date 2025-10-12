package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ShopProduct(
    modifier: Modifier = Modifier,
    productID: Long = 0
) {
    Box(
        modifier = modifier
    ){
        Text(text = productID.toString())
    }
}

@Preview
@Composable
private fun Preview() {
    ShopProduct()
}