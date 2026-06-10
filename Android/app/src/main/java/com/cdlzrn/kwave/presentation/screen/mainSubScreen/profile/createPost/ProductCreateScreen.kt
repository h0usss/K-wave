package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.createPost

import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.entity.ProductEntity
import com.cdlzrn.kwave.data.enums.Currency
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.presentation.asset.CustomSwitch
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.TextField
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Error
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProductCreateScreen(
    modifier: Modifier = Modifier,
    productId: Long = 0L,
    navToBack: () -> Unit = {}
) {
    val isEditing = productId > 0L
    var loadedProduct by remember { mutableStateOf<ProductData?>(null) }
    var loadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(productId) {
        if (productId > 0L) {
            Graph.productRepository.getProductById(productId).first { data ->
                loadedProduct = data
                loadKey++
                true
            }
        }
    }

    key(loadKey) {
        val initialDeliveryPrice = loadedProduct?.deliveryPrice ?: 0
        val photos = remember { mutableStateListOf<Uri>() }
        val nameState = remember { TextFieldState(loadedProduct?.name ?: "") }
        val priceState = remember { TextFieldState(loadedProduct?.price?.toString() ?: "") }
        var isDeliveryEnabled by remember { mutableStateOf(initialDeliveryPrice > 0) }
        var deliveryPriceKey by remember { mutableStateOf(0) }
        val deliveryPriceState = remember { mutableStateOf<TextFieldState?>(null) }
        var categoryInput by remember { mutableStateOf("") }
        val categories = remember { mutableStateListOf<String>().apply {
            if (loadedProduct != null) addAll(loadedProduct!!.categories)
        } }
        var description by remember { mutableStateOf(loadedProduct?.description ?: "") }
        var deliveryDescription by remember { mutableStateOf(loadedProduct?.deliveryDescription ?: "") }
        val scope = rememberCoroutineScope()

        LaunchedEffect(loadedProduct) {
            if (isEditing && loadedProduct != null && photos.isEmpty()) {
                val allImages = loadedProduct!!.images.ifEmpty {
                    if (loadedProduct!!.image.isNotEmpty()) listOf(loadedProduct!!.image) else emptyList()
                }
                allImages.forEach { photos.add(it.toUri()) }
            }
        }

        val isValid = photos.isNotEmpty() &&
            nameState.text.isNotEmpty() &&
            priceState.text.isNotEmpty() &&
            description.isNotEmpty() &&
            deliveryDescription.isNotEmpty() &&
            (!isDeliveryEnabled || (deliveryPriceState.value?.text?.isNotEmpty() == true))

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && photos.size < 10) {
            photos.add(0, uri)
        }
    }

    Box(modifier = modifier
        .fillMaxSize()
        .background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Header(
                title = if (isEditing) "Редактировать товар" else "Новый товар",
                onCloseClick = navToBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item {
                        if (photos.size < 10) {
                            AddPhotoButton(onClick = { launcher.launch("image/*") })
                        }
                    }
                    items(photos.size) { index ->
                        PhotoItem(
                            uri = photos[index],
                            onRemove = { photos.removeAt(index) }
                        )
                    }
                }

                Text(
                    modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
                    text = "Минимум - 1 Максимум - 10",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal
                )

                FieldLabel("Название *")
                TextField(
                    state = nameState,
                    placeHolder = "Введите название"
                )
                Spacer(modifier = Modifier.height(18.dp))

                FieldLabel("Цена, ₽ *")
                TextField(
                    state = priceState,
                    placeHolder = "₽",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    text = "Сервисный сбор составляет 5% от стоимости товара",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxWidth(0.2f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Доставка",
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        CustomSwitch(
                            checked = isDeliveryEnabled,
                            onCheckedChange = {
                                isDeliveryEnabled = it
                                if (!it) deliveryPriceKey++
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        key(deliveryPriceKey) {
                            val state = remember { TextFieldState("") }
                            LaunchedEffect(Unit) { deliveryPriceState.value = state }
                            TextField(
                                modifier = Modifier.weight(1f),
                                enabled = isDeliveryEnabled,
                                state = state,
                                placeHolder = "Цена доставки",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))

                FieldLabel("Категория")
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = {
                        if (it.length <= 25) categoryInput = it
                    },
                    placeholder = {
                        Text(
                            text = "Начните вводить",
                            color = Black50,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Black10,
                        focusedBorderColor = Purple
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val trimmed = categoryInput.trim()
                            if (trimmed.isNotEmpty() && categories.size < 5) {
                                categories.add(trimmed)
                                categoryInput = ""
                            }
                        }
                    )
                )

                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    text = "Максимум - 5",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal
                )

                if (categories.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            CategoryChip(
                                text = category,
                                onRemove = { categories.remove(category) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                FieldLabel("Описание *")
                MultilineTextField(
                    modifier = Modifier.height(100.dp),
                    value = description,
                    onValueChange = { description = it },
                    placeholder = "Расскажите больше про товар"
                )
                Spacer(modifier = Modifier.height(18.dp))

                FieldLabel("Доставка *")
                MultilineTextField(
                    modifier = Modifier.height(100.dp),
                    value = deliveryDescription,
                    onValueChange = { deliveryDescription = it },
                    placeholder = "Опишите способы доставки и ее стоимость"
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            GradientButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(48.dp),
                fill = isValid,
                text = "Сохранить",
                onClick = {
                    if (isValid) scope.launch {
                        val product = ProductEntity(
                            name = nameState.text.toString(),
                            image = photos.firstOrNull()?.toString() ?: "",
                            price = priceState.text.toString().filter { it.isDigit() }.toIntOrNull() ?: 0,
                            currency = Currency.RUB,
                            description = description,
                            deliveryPrice = if (isDeliveryEnabled)
                                (deliveryPriceState.value?.text?.toString()?.filter { it.isDigit() }?.toIntOrNull() ?: 0)
                            else 0,
                            dayBeforeDelivery = 0,
                            deliveryDescription = deliveryDescription,
                            categories = categories.toList(),
                            images = photos.map { it.toString() },
                            sellerId = Graph.authUserIdLong
                        )
                        if (isEditing) {
                            Graph.productRepository.update(product.copy(id = productId))
                        } else {
                            Graph.productRepository.insert(product)
                        }
                        navToBack()
                    }
                }
            )
        }
    }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    title: String = "Новый товар",
    onCloseClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable { onCloseClick() },
            painter = painterResource(R.drawable.close_repost),
            contentDescription = "Close"
        )
        Text(
            text = title,
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun CategoryChip(text: String, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable { onRemove() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AddPhotoButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(168.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF7F7F7))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.photo),
                contentDescription = "Add photo"
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Добавить фото",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PhotoItem(uri: Uri, onRemove: () -> Unit) {
    Box(modifier = Modifier.size(168.dp)) {
        AsyncImage(
            model = uri,
            contentDescription = "Photo",
            modifier = Modifier
                .size(168.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Image(
            painter = painterResource(R.drawable.close_repost),
            contentDescription = "Remove",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .clickable { onRemove() }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    val annotated = if (text.endsWith(" *")) {
        buildAnnotatedString {
            append(text.dropLast(2))
            withStyle(SpanStyle(color = Error)) {
                append(" *")
            }
        }
    } else {
        buildAnnotatedString { append(text) }
    }
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        text = annotated,
        color = Black80,
        fontSize = 14.sp,
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun MultilineTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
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
}
