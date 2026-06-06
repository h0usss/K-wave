package com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.getGradientBrush
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import com.cdlzrn.kwave.presentation.viewmodel.ReviewPurchaseViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReviewPurchase(
    modifier: Modifier = Modifier,
    productId: Long,
    navToBack: () -> Unit,
    navToDone: () -> Unit,
    viewModel: ReviewPurchaseViewModel = viewModel()
) {
    val product by viewModel.getProduct(productId).collectAsStateWithLifecycle(initialValue = null)
    var rating by remember { mutableIntStateOf(0) }
    var reviewText by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            if (viewModel.selectedPhotos.size < 5) {
                viewModel.addPhoto(it.toString())
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    modifier = Modifier.clickable { navToBack() },
                    painter = painterResource(R.drawable.arrow_left_black),
                    contentDescription = "Back"
                )
                product?.let {
                    Image(
                        modifier = Modifier
                            .padding(start = 5.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        painter = painterResource(it.image),
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        modifier = Modifier.padding(start = 12.dp),
                        text = it.name,
                        color = Gray100,
                        fontSize = 16.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Image(
                modifier = Modifier.clickable { navToBack() },
                painter = painterResource(R.drawable.close_gray),
                contentDescription = "Close"
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.padding(top = 24.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(5) { index ->
                    val starIndex = index + 1
                    Image(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { rating = starIndex },
                        painter = painterResource(if (starIndex <= rating) R.drawable.star_fill else R.drawable.star_no_fill),
                        contentDescription = null
                    )
                }
            }

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                text = "Как вам товар?",
                color = Gray100,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                value = reviewText,
                onValueChange = { reviewText = it },
                placeholder = {
                    Text(
                        text = "Общее впечатление",
                        color = Black50,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal
                    )
                },
                shape = RoundedCornerShape(6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Black10,
                    focusedBorderColor = Purple
                )
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, getGradientBrush(), RoundedCornerShape(8.dp))
                            .clickable { 
                                if (viewModel.selectedPhotos.size < 5) {
                                    launcher.launch("image/*")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.photo),
                            contentDescription = "Add photo"
                        )
                    }
                }
                items(viewModel.selectedPhotos) { photoUri ->
                    Box(modifier = Modifier.size(80.dp)) {
                        AsyncImage(
                            model = photoUri,
                            modifier = Modifier
                                .fillMaxSize()
                                .border(1.dp, getGradientBrush(), RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(16.dp)
                                .background(Color.White, CircleShape)
                                .clickable { viewModel.removePhoto(photoUri) },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                modifier = Modifier.size(10.dp),
                                painter = painterResource(R.drawable.close_gray),
                                contentDescription = "Remove"
                            )
                        }
                    }
                }
            }
        }

        GradientButton(
            modifier = Modifier.padding(16.dp),
            fill = rating > 0,
            text = "Отправить отзыв",
            onClick = {
                if (rating > 0) {
                    viewModel.sendReview(productId, rating, reviewText, navToDone)
                }
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showSystemUi = true)
@Composable
private fun ReviewPurchasePreview() {
    ReviewPurchase(
        productId = 1L,
        navToBack = {},
        navToDone = {}
    )
}
