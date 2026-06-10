package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop

import android.annotation.SuppressLint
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.data.model.UserForProductData
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.viewmodel.ShopProductViewModel

@SuppressLint("DefaultLocale")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShopProduct(
    modifier: Modifier = Modifier,
    navToHome: () -> Unit,
    navToEmptyCart: () -> Unit,
    navToFillCart: () -> Unit,
    navToChatUser: (Long) -> Unit,
    navToSeller: (Long) -> Unit,
    productID: Long = 0,
    setShowOops: (Boolean) -> Unit,
    viewModel: ShopProductViewModel = viewModel<ShopProductViewModel>()
) {

    val productFlow = remember(viewModel, productID) {
        viewModel.productFlow(productID)
    }
    val productState: ProductData? by productFlow.collectAsStateWithLifecycle( initialValue = null )
    val product = productState

    val sellerFlow = remember(viewModel, productState?.sellerId) {
        viewModel.sellerFlow(productState?.sellerId)
    }
    val sellerState: UserForProductData? by sellerFlow.collectAsStateWithLifecycle( initialValue = null )
    val seller = sellerState

    val productIdInCartState: List<Long>? by viewModel.productIdInCartState.collectAsStateWithLifecycle()
    val productIdInCart = productIdInCartState

    val productCountInCartState: Int? by viewModel.productCountInCartState.collectAsStateWithLifecycle()
    val productCountInCart = productCountInCartState

    val averageRatingFlow = remember(viewModel, productID) {
        viewModel.averageRatingFlow(productID)
    }
    val averageRating by averageRatingFlow.collectAsStateWithLifecycle(initialValue = null)
    val reviewCountFlow = remember(viewModel, productID) {
        viewModel.reviewCountFlow(productID)
    }
    val reviewCount by reviewCountFlow.collectAsStateWithLifecycle(initialValue = 0)

    val inCart = if (productIdInCart != null) productID in productIdInCart else false

    LaunchedEffect(productID) {
        Graph.productViewRepository.recordView(productID, authUserIdLong)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        Header(
            countProductInCart = productCountInCart ?: 0,
            navToHome = navToHome,
            navToEmptyCart = navToEmptyCart,
            navToFillCart = navToFillCart,
            setShowOops = setShowOops
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .background(Color.White),
            verticalArrangement = Arrangement.Top
        ) {
            item {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    if (product != null) {
                        val displayImages = product.images.ifEmpty { listOf(product.image) }
                        LazyRow(
                            modifier = Modifier.height(358.dp)
                        ) {
                            items(displayImages.filter { it.isNotEmpty() }) { img ->
                                AsyncImage(
                                    model = img,
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .fillParentMaxHeight()
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                    Text(
                        modifier = Modifier.padding(top = 16.dp),
                        text = product?.name ?: "",
                        color = Black80,
                        fontSize = 16.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        text = (product?.price?.toString() + product?.currency?.symbol),
                        color = PurpleText,
                        fontSize = 18.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                        ,
                        text = "без учета доставки",
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )

                    if (product?.categories?.isNotEmpty() == true) {
                        LazyRow(
                            modifier = Modifier.padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(product.categories) { category ->
                                Box(
                                    modifier = Modifier
                                        .border(
                                            width = 1.dp,
                                            color = Black10,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = category,
                                        color = Black80,
                                        fontSize = 14.sp,
                                        fontFamily = Gilroy,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = Black10,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ){
                        Text(
                            text = "Описание",
                            color = Black80,
                            fontSize = 16.sp,
                            fontFamily = Gilroy,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            modifier = Modifier.padding(top = 16.dp),
                            text = product?.description ?: "",
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Gilroy,
                            fontWeight = FontWeight.Light
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = Black10,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ){
                        Text(
                            text = "Доставка",
                            color = Black80,
                            fontSize = 16.sp,
                            fontFamily = Gilroy,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            modifier = Modifier.padding(top = 16.dp),
                            text = product?.deliveryDescription ?: "",
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Gilroy,
                            fontWeight = FontWeight.Light
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .clickable{
                                navToSeller(seller!!.id)
                            }
                        ,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ){
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            AsyncImage(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                model = seller?.avatarUri,
                                contentDescription = product?.name,
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.new_profile)
                            )
                            Text(
                                modifier = Modifier
                                    .padding(start = 16.dp),
                                text = "Продавец",
                                color = Black80,
                                fontSize = 16.sp,
                                fontFamily = Gilroy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Image(
                            painter = painterResource(R.drawable.arrow_right_black),
                            contentDescription = "Arrow right",
                            contentScale = ContentScale.Crop
                        )
                    }

                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .height(40.dp)
                                .border(
                                    width = 1.dp,
                                    color = Black10,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp)
                            ,
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                modifier = Modifier.padding(end = 8.dp),
                                painter = painterResource(R.drawable.star),
                                contentDescription = "Star"
                            )
                            Text(
                                modifier = Modifier.padding(top = 2.dp),
                                text = String.format("%.1f", averageRating ?: 0f),
                                color = Gray100,
                                fontSize = 16.sp,
                                fontFamily = Gilroy,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .height(40.dp)
                                .border(
                                    width = 1.dp,
                                    color = Black10,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp)
                            ,
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                modifier = Modifier.padding(end = 8.dp),
                                painter = painterResource(R.drawable.comments_blue),
                                contentDescription = "Comments"
                            )
                            Text(
                                modifier = Modifier.padding(top = 2.dp),
                                text = reviewCount.toString(),
                                color = Gray100,
                                fontSize = 16.sp,
                                fontFamily = Gilroy,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        GradientButton(
                            modifier = Modifier,
                            fill = false,
                            border = false,
                            text = "Написать",
                            isHaveChat = true,
                            onClick = {
                                if (authUserIdLong == -1L) setShowOops(true)
                                else {
                                    navToChatUser(seller!!.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        GradientButton(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fill = !inCart,
            text = if (inCart) "В корзине" else "В корзину",
            onClick = {
                if (authUserIdLong == -1L) setShowOops(true)
                else {
                    if (inCart) viewModel.deleteProductFromCart(productID)
                    else {
                        viewModel.addProductToCart(productID)
                        navToFillCart()
                    }
                }
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun Header(
    modifier: Modifier = Modifier,
    countProductInCart: Int,
    navToHome: () -> Unit,
    navToEmptyCart: () -> Unit,
    navToFillCart: () -> Unit,
    setShowOops: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Image(
            modifier = Modifier
                .padding(start = 16.dp)
                .clickable {
                    navToHome()
                }
            ,
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Box(
            modifier = Modifier.padding(end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ){
            Image(
                modifier = Modifier
                    .clickable{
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

@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
private fun Preview() {
    ShopProduct(
        navToHome = {},
        navToFillCart = {},
        navToEmptyCart = {},
        navToChatUser = {},
        navToSeller = {},
        setShowOops = {}
    )
}