package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.createPost

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.draft.DraftManager
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.presentation.asset.DraftDeletePopup
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.TextField
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Error
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PostCreateScreen(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val draftManager = remember { DraftManager(context) }
    val photos = remember { mutableStateListOf<Uri>() }
    var descriptionText by remember { mutableStateOf("") }
    val groupState = remember { TextFieldState("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isNavigating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val canShare = photos.isNotEmpty() && descriptionText.isNotBlank()

    LaunchedEffect(Unit) {
        val draft = draftManager.loadDraft()
        if (draft.photos.isNotEmpty() || draft.description.isNotBlank()) {
            draft.photos.forEach { uriString ->
                uriString.toUri().let { photos.add(it) }
            }
            descriptionText = draft.description
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && photos.size < 10) {
            photos.add(0, uri)
        }
    }

    fun onClose() {
        if (isNavigating) return
        if (photos.isNotEmpty() || descriptionText.isNotBlank()) {
            showDeleteDialog = true
        } else {
            isNavigating = true
            navToBack()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Header(onCloseClick = ::onClose)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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

                FieldLabel("Группа")
                TextField(state = groupState, placeHolder = "Начните вводить")
                Spacer(modifier = Modifier.height(18.dp))

                FieldLabel("Описание *")
                MultilineTextField(
                    placeholder = "Расскажите больше про товар",
                    value = descriptionText,
                    onValueChange = { descriptionText = it }
                )

                Spacer(modifier = Modifier.height(18.dp))

                GradientButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    fill = canShare,
                    text = "Поделиться",
                    onClick = {
                        if (canShare && !isNavigating) {
                            isNavigating = true
                            scope.launch {
                                Graph.postRepository.createPost(
                                    PostEntity(
                                        image = photos.map { it.toString() },
                                        likesCount = 0,
                                        repostsCount = 0,
                                        description = descriptionText,
                                        dateOfPublication = LocalDateTime.now(),
                                        authorId = Graph.authUserIdLong
                                    )
                                )
                                draftManager.clearDraft()
                                navToBack()
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        DraftDeletePopup(
            show = showDeleteDialog,
            onDismiss = { showDeleteDialog = false },
            onDraftClick = {
                draftManager.saveDraft(
                    photos = photos.map { it.toString() },
                    description = descriptionText,
                    group = groupState.text.toString()
                )
                isNavigating = true
                navToBack()
            },
            onDeleteClick = {
                draftManager.clearDraft()
                isNavigating = true
                navToBack()
            }
        )
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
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
            modifier = Modifier
                .clickable { onCloseClick() },
            painter = painterResource(R.drawable.close_repost),
            contentDescription = "Close"
        )
        Text(
            text = "Пост",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun AddPhotoButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(168.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Black10)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.photo),
                contentDescription = "Add photo"
            )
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
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = Black50,
                fontSize = 14.sp,
                fontFamily = Inter,
            )
        },
        shape = RoundedCornerShape(6.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Black10,
            focusedBorderColor = Purple
        )
    )
}
