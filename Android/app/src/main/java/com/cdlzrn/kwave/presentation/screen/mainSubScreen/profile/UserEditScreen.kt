package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.TextField
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black100
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.ErrorBorder
import com.cdlzrn.kwave.presentation.theme.ui.ErrorText
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.utils.inputTransformation.phoneInputTransformation
import com.cdlzrn.kwave.presentation.utils.validator.DateValidator
import com.cdlzrn.kwave.presentation.viewmodel.PhoneVerificationState
import com.cdlzrn.kwave.presentation.viewmodel.UserEditViewModel
import java.io.File
import java.time.LocalDate
import java.util.Calendar

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UserEditScreen(
    navToBack: () -> Unit,
    navToCreateOrLogin: () -> Unit,
    viewModel: UserEditViewModel = viewModel<UserEditViewModel>(),
) {
    val dateOfBirth by viewModel.dateOfBirth.collectAsStateWithLifecycle()
    val avatarUri by viewModel.avatarUri.collectAsStateWithLifecycle()
    val nickChangeAllowed by viewModel.nickChangeAllowed.collectAsStateWithLifecycle()
    val phoneVerificationState by viewModel.phoneVerificationState.collectAsStateWithLifecycle()
    val phoneError by viewModel.phoneError.collectAsStateWithLifecycle()
    val isArtist by viewModel.isArtist.collectAsStateWithLifecycle()

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.handleImageUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadUser(Graph.authUserIdLong)
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.White)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Header(
                navToBack = navToBack,
                save = {
                    viewModel.save()
                    navToBack()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .clickable { launcher.launch("image/*") }
                ) {
                    val showAvatar = avatarUri != null && (
                        avatarUri!!.startsWith("content://") ||
                        File(avatarUri!!).exists()
                    )
                    if (showAvatar) {
                        val model = if (avatarUri!!.startsWith("content://")) {
                            avatarUri
                        } else {
                            File(avatarUri!!)
                        }
                        AsyncImage(
                            model = model,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.gradient)
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.gradient),
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Text(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clickable { launcher.launch("image/*") },
                    text = "Редактировать фото",
                    color = PurpleText,
                    fontSize = 14.sp,
                    fontFamily = Inter,
                )

                Spacer(modifier = Modifier.height(16.dp))

                FieldLabel("Имя")
                TextField(state = viewModel.name, placeHolder = "Имя")
                Spacer(modifier = Modifier.height(10.dp))

                FieldLabel("Описание")
                TextField(state = viewModel.description, placeHolder = "Описание")
                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    text = "Расскажите немного о себе. В настройках приватности можете выбрать, кто видит ваше описание",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(10.dp))

                DateField(
                    label = "Дата рождения",
                    date = dateOfBirth,
                    onDateSelected = viewModel::updateDateOfBirth
                )
                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    text = "Вы можете выбрать тех, кто видит эту информацию в настройках приватности",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(10.dp))

                FieldLabel("Ник")
                if (nickChangeAllowed) {
                    TextField(state = viewModel.nickName, placeHolder = "Ник")
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, Black10, RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = viewModel.nickName.text.toString().ifBlank { "Ник" },
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "Вы можете изменить свой ник только один раз в течение 60 дней",
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                FieldLabel("Email")
                TextField(
                    state = viewModel.email,
                    placeHolder = "Email",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (isArtist) {
                    PhoneField(viewModel = viewModel, phoneVerificationState = phoneVerificationState, phoneError = phoneError)
                    val hintText = when (phoneVerificationState) {
                        PhoneVerificationState.VERIFIED -> ""
                        else -> "Если вы хотите стать продавцом, вам нужно добавить номер телефона"
                    }
                    Text(
                        modifier = Modifier.padding(top = 4.dp),
                        text = hintText,
                        color = Black50,
                        fontSize = 12.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start
                    )
                }
                Spacer(modifier = Modifier.height(80.dp))

                GradientButton(
                    fill = false,
                    border = true,
                    textError = true,
                    borderColor = ErrorBorder,
                    text = "Удалить аккаунт",
                    onClick = { showDeleteConfirm = true }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        if (showDeleteConfirm) {
            DeleteConfirmDialog(
                onConfirm = {
                    showDeleteConfirm = false
                    viewModel.deleteAccount()
                    navToCreateOrLogin()
                },
                onDismiss = { showDeleteConfirm = false }
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        text = text,
        color = Black80,
        fontSize = 14.sp,
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun Header(
    navToBack: () -> Unit,
    save: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable { navToBack() },
            painter = painterResource(R.drawable.close_repost),
            contentDescription = "Back"
        )
        GradientButton(
            modifier = Modifier.width(103.dp),
            fill = true,
            text = "Сохранить",
            onClick = { save() }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun PhoneField(
    viewModel: UserEditViewModel,
    phoneVerificationState: PhoneVerificationState,
    phoneError: String?,
) {
    val currentValue by rememberUpdatedState(viewModel.phone.text.toString())

    val state = remember { TextFieldState() }

    val codeInputTransformation = remember {
        InputTransformation {
            val digits = this.toString().filter { it.isDigit() }
            if (digits.length > 4) {
                delete(4, digits.length)
            }
        }
    }

    LaunchedEffect(currentValue) {
        if (state.text.toString() != currentValue) {
            state.edit { replace(0, length, currentValue) }
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { text ->
                if (text != currentValue) {
                    when (phoneVerificationState) {
                        PhoneVerificationState.PHONE_INPUT -> viewModel.updatePhone(text)
                        PhoneVerificationState.CODE_INPUT -> {
                            viewModel.clearPhoneError()
                            val digits = text.filter { it.isDigit() }.take(4)
                            if (text != digits) {
                                state.edit { replace(0, length, digits) }
                            }
                            viewModel.phone.edit { replace(0, length, digits) }
                        }
                        else -> {}
                    }
                }
            }
    }

    val label = when (phoneVerificationState) {
        PhoneVerificationState.PHONE_INPUT -> "Номер телефона"
        PhoneVerificationState.CODE_INPUT -> "Введите код"
        PhoneVerificationState.VERIFIED -> "Номер телефона"
    }
    val placeholder = when (phoneVerificationState) {
        PhoneVerificationState.PHONE_INPUT -> "Телефон"
        PhoneVerificationState.CODE_INPUT -> "Код"
        PhoneVerificationState.VERIFIED -> "Телефон"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            text = label,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        if (phoneVerificationState == PhoneVerificationState.VERIFIED) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFF4CAF50), RoundedCornerShape(6.dp))
                    .background(Color(0xFFF1F8E9), RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = viewModel.phone.text.toString().ifBlank { "Телефон" },
                    color = Black80,
                    fontSize = 14.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                val isError = phoneError != null && phoneVerificationState == PhoneVerificationState.CODE_INPUT
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    state = state,
                    placeHolder = placeholder,
                    isError = isError,
                    inputTransformation = when (phoneVerificationState) {
                        PhoneVerificationState.PHONE_INPUT -> phoneInputTransformation()
                        PhoneVerificationState.CODE_INPUT -> codeInputTransformation
                        else -> InputTransformation{}
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = when (phoneVerificationState) {
                            PhoneVerificationState.CODE_INPUT -> KeyboardType.Number
                            else -> KeyboardType.Phone
                        }
                    ),
                )
                GradientButton(
                    modifier = Modifier.width(122.dp).padding(end = 4.dp),
                    text = "Подтвердить",
                    height = 32.dp,
                    fill = true,
                    onClick = {
                        when (phoneVerificationState) {
                            PhoneVerificationState.PHONE_INPUT -> viewModel.verifyPhoneFormat()
                            PhoneVerificationState.CODE_INPUT -> viewModel.verifyCode(state.text.toString())
                            else -> {}
                        }
                    },
                )
            }
        }
        if (phoneError != null) {
            Text(
                text = phoneError,
                color = ErrorText,
                fontSize = 12.sp,
                fontFamily = Inter,
                modifier = Modifier.padding(top = 4.dp)
            )
        } else if (phoneVerificationState == PhoneVerificationState.VERIFIED) {
            Text(
                text = "Телефон успешно подтверждён",
                color = Color(0xFF4CAF50),
                fontSize = 12.sp,
                fontFamily = Inter,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun DateField(
    label: String,
    date: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val formatter = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, Black10, RoundedCornerShape(6.dp))
                .background(Color.White)
                .clickable { showDatePicker = true }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = date.format(formatter),
                color = Black100,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant().toEpochMilli(),
            selectableDates = DateValidator
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance().apply { timeInMillis = millis }
                        onDateSelected(
                            LocalDate.of(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                        )
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(16.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Вы уверены, что хотите\nудалить аккаунт?",
                color = Black100,
                fontSize = 16.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    fill = false,
                    text = "Отмена",
                    roundSize = 10.dp,
                    onClick = onDismiss
                )
                GradientButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    fill = true,
                    text = "Подтвердить",
                    roundSize = 10.dp,
                    onClick = onConfirm
                )
            }
        }
    }
}
