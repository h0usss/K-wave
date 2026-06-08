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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.cdlzrn.kwave.data.model.PaymentMethod
import com.cdlzrn.kwave.data.model.ProductInCartData
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.getGradientBrush
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.Gray25
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleBorder
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.utils.getDeliveryDate
import com.cdlzrn.kwave.presentation.viewmodel.PaymentViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Payment(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit,
    navToThanks: () -> Unit,
    viewModel: PaymentViewModel = viewModel<PaymentViewModel>()
) {
    val productsState: List<ProductInCartData>? by viewModel.selectedProductState.collectAsStateWithLifecycle()
    val products = productsState
    
    val methods: List<PaymentMethod> = listOf(
        PaymentMethod(id = 0, imageResID = R.drawable.sber, name = ""),
        PaymentMethod(id = 1, imageResID = R.drawable.sbp, name = ""),
        PaymentMethod(id = 2, imageResID = R.drawable.new_card, name = "")
    )
    
    val totalProductCount: Int? by remember(productsState?.size) {
        mutableStateOf(
            products?.sumOf { it.countInCart }
        )
    }
    val totalDeliveryPrice: Int? by remember(productsState?.size) {
        mutableStateOf(
            products?.sumOf { it.deliveryPrice }
        )
    }
    val totalPrice: Int? by remember(productsState?.size) {
        mutableStateOf(
            products?.sumOf { it.price * it.countInCart }
        )
    }

    var selectedMethodId by remember { mutableLongStateOf(-1L) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        verticalArrangement = Arrangement.SpaceBetween
    ){
        Header(
            modifier = Modifier
                .padding(bottom = 16.dp)
            ,
            navToCart = navToBack
        )

        LazyColumn(
            modifier = modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ){
            item{
                ReceiveProducts(
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                PaymentMethod(
                    modifier = Modifier.padding(bottom = 12.dp),
                    methods = methods,
                    setSelectedMethod = { id -> selectedMethodId = id},
                    selectedMethodId = selectedMethodId
                )
            }

            if (products != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = Black10,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(Color.White)
                            .padding(16.dp)
                    ){
                        Text(
                            text = "Доставка",
                            color = Gray100,
                            fontSize = 20.sp,
                            fontFamily = Gilroy,
                            fontWeight = FontWeight.SemiBold
                        )
                        products.forEach { product ->
                            ProductDeliveryInfo(
                                modifier = Modifier.padding(top = 16.dp),
                                product = product,
                            )
                        }
                    }
                }
            }

            item{
                Total(
                    modifier = Modifier.padding(vertical = 16.dp),
                    totalPrice = totalPrice ?: 0,
                    toPay = {
                        viewModel.deleteAllSelectedProduct()
                        navToThanks()
                    },
                    totalProductCount = totalProductCount ?: 0,
                    totalDeliveryPrice = totalDeliveryPrice ?: 0,
                    selectedMethodId = selectedMethodId
                )
            }
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    navToCart: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(top = 67.dp, bottom = 27.dp)
        ,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Spacer(
            modifier = Modifier
                .padding(start = 16.dp)
                .size(24.dp)
        )
        Text(
            text = "Оформление заказа",
            color = Gray100,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Image(
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable {
                    navToCart()
                },
            painter = painterResource(R.drawable.close_gray),
            contentDescription = "Close"
        )

    }
}

@Composable
fun ReceiveProducts(
    modifier: Modifier = Modifier,
) {
   Column(
       modifier = modifier
           .fillMaxWidth()
           .clip(RoundedCornerShape(16.dp))
           .border(
               width = 1.dp,
               color = Black10,
               shape = RoundedCornerShape(16.dp)
           )
           .background(Color.White)
           .padding(16.dp)
       ,
   ){
       Row(
            verticalAlignment = Alignment.CenterVertically
       ){
           Image(
               modifier = Modifier.padding(end = 12.dp),
               painter = painterResource(R.drawable.deliver_icon),
               contentDescription = "Location"
           )

           Column{
               Text(
                   modifier = Modifier.padding(bottom = 4.dp),
                   text = "Пункт выдачи",
                   color = Gray100,
                   fontSize = 16.sp,
                   fontFamily = Gilroy,
                   fontWeight = FontWeight.SemiBold
               )
               Text(
                   text = "Москва, наб Овчинниковская, дом 22/24 стр.1",
                   color = Gray100,
                   fontSize = 12.sp,
                   fontFamily = Gilroy,
                   fontWeight = FontWeight.Light
               )
           }
       }

       GradientButton(
           modifier = Modifier.padding(top = 16.dp),
           fill = false,
           border = true,
           borderColor = PurpleBorder,
           text = "Изменить адрес",
           roundSize = 15.dp,
           height = 38.dp,
           onClick = { },
       )
   }
}

@Composable
fun PaymentMethod(
    modifier: Modifier = Modifier,
    methods: List<PaymentMethod>,
    setSelectedMethod: (Long) -> Unit,
    selectedMethodId: Long
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .background(Color.White)
            .padding(16.dp)
        ,
    ){
        Text(
            modifier = Modifier.padding(bottom = 16.dp),
            text = "Способ оплаты",
            color = Gray100,
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ){
            itemsIndexed(methods) {index, method ->
                Box(
                    modifier = Modifier
                        .size(height = 75.dp, width = 135.dp)
                        .background(Color.White)
                        .padding(2.dp)
                        .clickable {
                            setSelectedMethod(method.id)
                        }
                        .then(
                            if (selectedMethodId == method.id) {
                                Modifier
                                    .border(
                                        width = 2.dp,
                                        brush = getGradientBrush(),
                                        shape = RoundedCornerShape(5.dp)
                                    )
                            } else {
                                Modifier
                                    .border(
                                        width = 1.dp,
                                        color = Gray25,
                                        shape = RoundedCornerShape(5.dp)
                                    )
                            }
                        )
                ){
                    Image(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(5.dp)),
                        painter = painterResource(method.imageResID),
                        contentDescription = method.name,
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProductDeliveryInfo(
    modifier: Modifier = Modifier,
    product: ProductInCartData,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        Row(
            modifier = modifier.background(Color.White),
        ) {
            AsyncImage(
                model = product.image,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentDescription = product.name,
                contentScale = ContentScale.Crop
            )
            Text(
                modifier = Modifier.padding(start = 12.dp),
                text = getDeliveryDate(product.dayBeforeDelivery),
                color = Gray100,
                fontSize = 14.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            modifier = Modifier.padding(top = 32.dp),
            text = "${product.deliveryPrice}${product.currency.symbol}",
            color = PurpleText,
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun Total(
    modifier: Modifier = Modifier,
    toPay: () -> Unit,
    totalProductCount: Int,
    totalPrice: Int,
    totalDeliveryPrice: Int,
    currency: Currency = Currency.RUB,
    selectedMethodId: Long
) {
    Column (
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .background(Color.White)
            .padding(16.dp)
    ){
        Text(
            modifier = Modifier.padding(bottom = 16.dp),
            text = "Ваш заказ",
            color = Black80,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                modifier = Modifier,
                text = "Товары ($totalProductCount)",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Normal
            )
            Text(
                modifier = Modifier,
                text = totalPrice.toString() + currency.symbol,
                color = Black80,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                modifier = Modifier,
                text = "Доставка",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Normal
            )
            Text(
                modifier = Modifier,
                text = totalDeliveryPrice.toString() + currency.symbol,
                color = Black80,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 9.dp),
            thickness = 1.dp,
            color = Black10
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                modifier = Modifier,
                text = "Итого",
                color = Black80,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                modifier = Modifier,
                text = ( totalPrice + totalDeliveryPrice ).toString() + currency.symbol,
                color = PurpleText,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
        GradientButton(
            modifier = Modifier.padding(top = 16.dp),
            fill = true,
            text = "Оплатить",
            onClick = {
                if (selectedMethodId != -1L)
                    toPay()
            },
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
private fun Preview() {
    Total(

        toPay ={},
        totalProductCount = 2,
        totalPrice = 12,
        totalDeliveryPrice = 12,
        selectedMethodId = 1
    )
}