package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.model.CartItem
import com.cdlzrn.kwave.presentation.asset.CheckBox
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.ErrorText
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.GochiHandCyrillic
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.theme.ui.RobotoMono
import com.cdlzrn.kwave.presentation.viewmodel.FillCartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FillCart(
    modifier: Modifier = Modifier,
    navToPayment: () -> Unit,
    navToProduct: (Long) -> Unit,
    navToShopHome: () -> Unit,
    navToEmptyCart: () -> Unit,
    viewModel: FillCartViewModel = viewModel<FillCartViewModel>()
) {

    val productInCartState: List<CartItem>? by viewModel.productInCartState.collectAsStateWithLifecycle()
    val products = productInCartState

    val productsCheckbox = rememberSaveable(products) {
        mutableStateListOf<Boolean>().apply {
            products?.forEach { product ->
                add(product.isSelected)
            }
        }
    }

    val productsCount = rememberSaveable(products) {
        mutableStateListOf<Int>().apply {
            products?.forEach { product ->
                add(product.countInCart)
            }
        }
    }

    val allCheckbox by remember(productsCheckbox) {
        derivedStateOf {
            productsCheckbox.all { it }
        }
    }

    val totalItemCount by remember(productsCheckbox, productsCount) {
        derivedStateOf {
            productsCheckbox.indices.sumOf { index ->
                if (productsCheckbox[index]) productsCount[index] else 0
            }
        }
    }

    val totalPrice by remember(productsCheckbox, productsCount) {
        derivedStateOf {
            productsCheckbox.indices.sumOf { index ->
                if (productsCheckbox[index] && products != null) {
                    products[index].price * productsCount[index]
                } else 0
            }
        }
    }


    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 18.dp)
            .background(Color.White),
        horizontalAlignment = Alignment.Start
    ) {
        item {
            Header(
                onBackClick = { navToShopHome() }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 17.dp, bottom = 12.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    CheckBox(
                        checked = allCheckbox,
                        onCheckedChange = {
                            val newValue = !allCheckbox
                            productsCheckbox.replaceAll { newValue }
                            products?.forEach {
                                viewModel.updateCartData(
                                    it.id,
                                    it.countInCart,
                                    newValue
                                )
                            }
                        }
                    )
                    Text(
                        modifier = Modifier.padding(start = 8.dp),
                        text = "Выбрать все",
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = RobotoMono,
                        fontWeight = FontWeight.Normal
                    )
                }
                Text(
                    modifier = Modifier
                        .clickable {
                            viewModel.deleteAllProductFromCart()
                            navToEmptyCart()
                        },
                    text = "очистить",
                    color = ErrorText,
                    fontSize = 14.sp,
                    fontFamily = RobotoMono,
                    fontWeight = FontWeight.Normal
                )

            }
        }

        itemsIndexed(
            items = products ?: emptyList(),
            key = { _, product -> product.id }
        ) { index, product ->
            @Suppress("DEPRECATION")
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { dismissValue ->
                    if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                        viewModel.deleteProductFromCart(product.id)
                        true
                    } else false
                }
            )

            SwipeToDismissBox(
                modifier = Modifier.animateItem(),
                state = dismissState,
                backgroundContent = {
                    val color = when (dismissState.dismissDirection) {
                        SwipeToDismissBoxValue.EndToStart -> ErrorText
                        else -> Color.Transparent
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(color)
                    )
                },
                enableDismissFromStartToEnd = false
            ) {
                ProductCard(
                    modifier = Modifier.padding(start = 16.dp, bottom = 6.dp, end = 16.dp),
                    product = product,
                    checked = product.isSelected,
                    onClickCheckbox = {
                        viewModel.updateCartData(
                            product.id,
                            productsCount[index],
                            !product.isSelected
                        )
                    },
                    onClickToProduct = {
                        navToProduct(product.id)
                    }
                )
            }
        }

        item {
            Total(
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, end = 16.dp),
                navToPayment = navToPayment,
                countProductToBuy = totalItemCount,
                totalPrice = totalPrice
            )
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable {
                onBackClick()
            },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            text = "Корзина",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "",
            color = Black80,
            fontSize = 36.sp,
            fontFamily = GochiHandCyrillic,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun ProductCard(
    modifier: Modifier = Modifier,
    product: CartItem,
    checked: Boolean,
    onClickToProduct: () -> Unit,
    onClickCheckbox: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .background(Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CheckBox(
                modifier = Modifier.padding(top = 0.dp),
                checked = checked,
                onCheckedChange = { onClickCheckbox() }
            )
            AsyncImage(
                model = product.imageUri,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(80.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable {
                        onClickToProduct()
                    },
                contentDescription = product.name,
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
            ) {
                Text(
                    text = product.name,
                    color = Black80,
                    fontSize = 16.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = product.sellerName,
                    color = Black80,
                    fontSize = 14.sp,
                    fontFamily = RobotoMono,
                    fontWeight = FontWeight.Light
                )
            }
        }
        Text(
            modifier = Modifier.padding(start = 8.dp),
            text = product.price.toString() + product.currency.symbol,
            color = PurpleText,
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun Total(
    modifier: Modifier = Modifier,
    navToPayment: () -> Unit,
    countProductToBuy: Int,
    currency: Currency = Currency.RUB,
    totalPrice: Int
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Итого",
                color = Black80,
                fontSize = 18.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier,
                text = "Товары ($countProductToBuy)",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Light
            )
            Text(
                modifier = Modifier,
                text = totalPrice.toString() + currency.symbol,
                color = PurpleText,
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
        }

        GradientButton(
            fill = true,
            text = "Перейти к оформлению",
            roundSize = 10.dp,
            onClick = {
                navToPayment()
            }
        )
    }
}

@Preview
@Composable
private fun Preview() {
    ProductCard(
        product = CartItem(countInCart = 1, deliveryPrice = 0, isSelected = true, id = 0, price = 0, name = "", currency = Currency.RUB, imageUri = "", sellerName = ""),
        checked = true,
        onClickToProduct = {},
        onClickCheckbox = {}
    )
}
