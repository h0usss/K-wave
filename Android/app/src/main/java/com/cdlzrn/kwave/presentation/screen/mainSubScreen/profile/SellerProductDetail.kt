package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.ProductStatus
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Error
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.viewmodel.SellerProductDetailViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SellerProductDetailScreen(
    modifier: Modifier = Modifier,
    productId: Long = 0L,
    navToBack: () -> Unit = {},
    navToEditProduct: (Long) -> Unit = {},
    viewModel: SellerProductDetailViewModel = viewModel<SellerProductDetailViewModel>(),
) {
    val productFlow = remember(viewModel, productId) {
        viewModel.productFlow(productId)
    }
    val product by productFlow.collectAsStateWithLifecycle(initialValue = null)

    val viewStatsFlow = remember(viewModel, productId) {
        viewModel.viewStatsFlow(productId)
    }
    val viewStats by viewStatsFlow.collectAsStateWithLifecycle(initialValue = null)

    val currentProduct = product

    val sellerFlow = remember(viewModel, currentProduct?.sellerId) {
        viewModel.sellerFlow(currentProduct?.sellerId)
    }
    val seller by sellerFlow.collectAsStateWithLifecycle(initialValue = null)

    var showDeletePopup by remember { mutableStateOf(false) }

    LaunchedEffect(productId, currentProduct) {
        if (currentProduct != null && currentProduct.sellerId != authUserIdLong) {
            Graph.productViewRepository.recordView(productId, authUserIdLong)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Header(
                status = currentProduct?.status ?: ProductStatus.ACTIVE,
                onBackClick = navToBack,
                onEditClick = { navToEditProduct(productId) }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                if (currentProduct != null) {
                    val displayImages = currentProduct.images.ifEmpty { listOf(currentProduct.image) }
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
                                contentDescription = currentProduct.name,
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.eye),
                            contentDescription = "Views"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val stats = viewStats
                        val total = stats?.totalViews ?: 0
                        val today = stats?.todayViews ?: 0
                        val beforeToday = total - today
                        val viewText = if (today > 0) "$beforeToday +$today" else beforeToday.toString()
                        Text(
                            text = viewText,
                            color = Black50,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                Text(
                    modifier = Modifier.padding(top = 16.dp),
                    text = currentProduct?.name ?: "",
                    color = Black80,
                    fontSize = 16.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = (currentProduct?.price?.toString() + currentProduct?.currency?.symbol),
                    color = PurpleText,
                    fontSize = 18.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    modifier = Modifier.padding(bottom = 16.dp),
                    text = "без учета доставки",
                    color = Black80,
                    fontSize = 14.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.Light
                )

                if (currentProduct?.categories?.isNotEmpty() == true) {
                    LazyRow(
                        modifier = Modifier.padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(currentProduct.categories) { category ->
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
                ) {
                    Text(
                        text = "Описание",
                        color = Black80,
                        fontSize = 16.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        modifier = Modifier.padding(top = 16.dp),
                        text = currentProduct?.description ?: "",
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
                ) {
                    Text(
                        text = "Доставка",
                        color = Black80,
                        fontSize = 16.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        modifier = Modifier.padding(top = 16.dp),
                        text = currentProduct?.deliveryDescription ?: "",
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .clickable{ navToBack() },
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
                            contentDescription = currentProduct?.name,
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.new_profile)
                        )
                        Text(
                            modifier = Modifier
                                .padding(start = 16.dp),
                            text = seller?.name ?: "Продавец",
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

                Spacer(modifier = Modifier.height(24.dp))
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GradientButton(
                    fill = currentProduct?.status == ProductStatus.HIDDEN,
                    text = if (currentProduct?.status == ProductStatus.ACTIVE) "Скрыть" else "Активировать",
                    onClick = {
                        currentProduct?.let { viewModel.toggleActive(productId, it.status) }
                    }
                )
                GradientButton(
                    fill = false,
                    border = true,
                    borderColor = Error,
                    textError = true,
                    text = "Удалить",
                    onClick = { showDeletePopup = true }
                )
            }
        }

        if (showDeletePopup) {
            DeleteConfirmationPopup(
                onConfirm = {
                    viewModel.deleteProduct(productId)
                    navToBack()
                },
                onDismiss = { showDeletePopup = false }
            )
        }
    }
}

@Composable
private fun Header(
    status: ProductStatus,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable { onBackClick() },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            text = if (status == ProductStatus.ACTIVE) "Активно" else "Не активно",
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Image(
            modifier = Modifier.clickable { onEditClick() },
            painter = painterResource(R.drawable.big_edit),
            contentDescription = "Edit"
        )
    }
}

@Composable
private fun DeleteConfirmationPopup(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Вы уверены, что хотите удалить товар?",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Error)
                        .clickable { onConfirm() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Удалить",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                GradientButton(
                    modifier = Modifier
                        .weight(1f),
                    fill = false,
                    border = true,
                    text = "Отмена",
                    onClick = { onDismiss() }
                )
            }
        }
    }
}
