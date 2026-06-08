package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.asset.card.ShopCardSeller
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.viewmodel.ShopBySellerViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShopBySeller(
    sellerId: Long,
    sellerName: String,
    navToBack: () -> Unit,
    navToProduct: (Long) -> Unit,
    navToEmptyCart: () -> Unit,
    navToFillCart: () -> Unit,
    setShowOops: (Boolean) -> Unit,
    viewModel: ShopBySellerViewModel = viewModel<ShopBySellerViewModel>(),
) {
    val productsFlow = remember(sellerId) { viewModel.getProductsBySeller(sellerId) }
    val products by productsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val productIdInCart by viewModel.productIdInCartState.collectAsStateWithLifecycle()
    val productCountInCart by viewModel.productCountInCartState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Header(
            sellerName = sellerName,
            countProductInCart = productCountInCart ?: 0,
            navToBack = navToBack,
            navToEmptyCart = navToEmptyCart,
            navToFillCart = navToFillCart,
            setShowOops = setShowOops
        )

        val productChunks = products.chunked(2)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(productChunks) { chunk ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunk.forEach { product ->
                        val inCart = productIdInCart?.contains(product.id) ?: false
                        ShopCardSeller(
                            modifier = Modifier.weight(1f),
                            data = ShopCardItem(
                                id = product.id,
                                price = product.price,
                                name = product.name,
                                currency = product.currency,
                                imageResId = product.image,
                            ),
                            inCart = inCart,
                            onCardClick = { navToProduct(product.id) },
                            onAddToCartClick = { productId ->
                                if (authUserIdLong == -1L) {
                                    setShowOops(true)
                                } else {
                                    viewModel.addProductToCart(productId)
                                }
                            },
                            onRemoveFromCartClick = { productId ->
                                if (authUserIdLong != -1L) {
                                    viewModel.deleteProductFromCart(productId)
                                }
                            }
                        )
                    }
                    if (chunk.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun Header(
    sellerName: String,
    countProductInCart: Int,
    navToBack: () -> Unit,
    navToEmptyCart: () -> Unit,
    navToFillCart: () -> Unit,
    setShowOops: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier
                .padding(start = 16.dp)
                .clickable { navToBack() },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            modifier = Modifier.weight(1f),
            text = sellerName,
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier.padding(end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Image(
                modifier = Modifier.clickable {
                    if (authUserIdLong == -1L) setShowOops(true)
                    else {
                        if (countProductInCart == 0) navToEmptyCart()
                        else navToFillCart()
                    }
                },
                painter = painterResource(R.drawable.cart_black),
                contentDescription = "Cart"
            )
            if (countProductInCart != 0)
                ProductInCartCounter(
                    modifier = Modifier.padding(top = 8.dp, end = 5.dp),
                    count = countProductInCart
                )
        }
    }
}
