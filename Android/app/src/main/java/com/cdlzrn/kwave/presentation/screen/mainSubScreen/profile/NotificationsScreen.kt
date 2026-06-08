package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.TextField
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.ErrorText
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import com.cdlzrn.kwave.presentation.utils.inputTransformation.passwordInputTransformation
import com.cdlzrn.kwave.presentation.utils.outputTransformation.passwordOutputTransformation
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit = {}
) {
    var personalNotifications by remember { mutableStateOf(true) }
    var personalText by remember { mutableStateOf(true) }
    var chatNotifications by remember { mutableStateOf(true) }
    var chatText by remember { mutableStateOf(true) }
    var chatMention by remember { mutableStateOf(true) }
    var contentLike by remember { mutableStateOf(true) }
    var contentRepost by remember { mutableStateOf(true) }
    var contentComment by remember { mutableStateOf(true) }

    val oldPassword = remember { TextFieldState("") }
    val newPassword = remember { TextFieldState("") }
    val repeatPassword = remember { TextFieldState("") }

    var showPasswordFormatError by remember { mutableStateOf(false) }
    var showOldPasswordError by remember { mutableStateOf(false) }
    var showMatchError by remember { mutableStateOf(false) }
    var passwordChangeSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Header(onBackClick = navToBack)
            }

            item {
                SectionCard(
                    modifier = Modifier.padding(16.dp),
                    title = "Личные сообщения"
                ) {
                    ToggleRow(
                        label = "Показывать уведомления",
                        checked = personalNotifications,
                        onCheckedChange = { personalNotifications = it }
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Black10,
                    )
                    ToggleRow(
                        label = "Показывать текст сообщения",
                        checked = personalText,
                        onCheckedChange = { personalText = it }
                    )
                }
            }

            item {
                SectionCard(
                    modifier = Modifier.padding(16.dp),
                    title = "Чаты"
                ) {
                    ToggleRow(
                        label = "Показывать уведомления",
                        checked = chatNotifications,
                        onCheckedChange = { chatNotifications = it }
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Black10,
                    )
                    ToggleRow(
                        label = "Показывать текст сообщения",
                        checked = chatText,
                        onCheckedChange = { chatText = it }
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Black10,
                    )
                    ToggleRow(
                        label = "Отметка в чате",
                        checked = chatMention,
                        onCheckedChange = { chatMention = it }
                    )
                }
            }

            item {
                SectionCard(
                    modifier = Modifier.padding(16.dp),
                    title = "Контент"
                ) {
                    ToggleRow(
                        label = "Лайк",
                        checked = contentLike,
                        onCheckedChange = { contentLike = it }
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Black10,
                    )
                    ToggleRow(
                        label = "Репост",
                        checked = contentRepost,
                        onCheckedChange = { contentRepost = it }
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Black10,
                    )
                    ToggleRow(
                        label = "Комментарий",
                        checked = contentComment,
                        onCheckedChange = { contentComment = it }
                    )
                }
            }

            item {
                SectionCard(
                    modifier = Modifier.padding(16.dp),
                    title = "Пароль"
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "Старый пароль",
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            state = oldPassword,
                            placeHolder = "Старый пароль",
                            isError = showOldPasswordError,
                            inputTransformation = passwordInputTransformation(),
                            outputTransformation = passwordOutputTransformation()
                        )
                        if (showOldPasswordError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Неверный старый пароль",
                                color = ErrorText,
                                fontSize = 12.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Новый пароль",
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            state = newPassword,
                            placeHolder = "Новый пароль",
                            isError = showPasswordFormatError,
                            inputTransformation = passwordInputTransformation(),
                            outputTransformation = passwordOutputTransformation()
                        )
                        if (showPasswordFormatError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\u26A0",
                                    color = ErrorText,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Пароль должен состоять из латинских букв и специальных символов (например ! ? %@)",
                                    color = ErrorText,
                                    fontSize = 12.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Повторите новый пароль",
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            state = repeatPassword,
                            placeHolder = "Повторите новый пароль",
                            isError = showMatchError,
                            inputTransformation = passwordInputTransformation(),
                            outputTransformation = passwordOutputTransformation()
                        )
                        if (showMatchError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Новый пароль и повтор не совпадают",
                                color = ErrorText,
                                fontSize = 12.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        if (passwordChangeSuccess) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Пароль успешно изменён",
                                color = Color(0xFF4CAF50),
                                fontSize = 12.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        GradientButton(
                            modifier = Modifier
                                .fillMaxWidth(),
                            fill = true,
                            text = "Сохранить",
                            onClick = {
                                val oldText = oldPassword.text.toString()
                                val newText = newPassword.text.toString()
                                val repeatText = repeatPassword.text.toString()

                                showOldPasswordError = false
                                showPasswordFormatError = false
                                showMatchError = false
                                passwordChangeSuccess = false

                                val isFormatValid = newText.isEmpty() || newText.matches(Regex("^(?=.*[A-Za-z])(?=.*[! ?%@]).+$"))

                                if (newText.isNotEmpty() && !isFormatValid) {
                                    showPasswordFormatError = true
                                    return@GradientButton
                                }

                                if (newText != repeatText) {
                                    showMatchError = true
                                    return@GradientButton
                                }

                                if (oldText.isEmpty() && newText.isEmpty()) {
                                    return@GradientButton
                                }

                                scope.launch {
                                    val userId = Graph.authUserIdLong
                                    val entity = Graph.userRepository.getUserEntityById(userId)

                                    if (entity != null && entity.passwordHash.isNotEmpty()) {
                                        if (!BCrypt.checkpw(oldText, entity.passwordHash)) {
                                            showOldPasswordError = true
                                            return@launch
                                        }
                                    }

                                    val newHash = if (newText.isNotEmpty()) {
                                        BCrypt.hashpw(newText, BCrypt.gensalt(12))
                                    } else {
                                        entity?.passwordHash ?: ""
                                    }

                                    val updated = if (entity != null) {
                                        entity.copy(passwordHash = newHash)
                                    } else {
                                        return@launch
                                    }
                                    Graph.userRepository.updateUserEntity(updated)
                                    passwordChangeSuccess = true
                                    oldPassword.edit { replace(0, length, "") }
                                    newPassword.edit { replace(0, length, "") }
                                    repeatPassword.edit { replace(0, length, "") }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            modifier = Modifier.clickable { onBackClick() },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
        Text(
            modifier = Modifier.weight(1f),
            text = "Уведомления",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    title: String,
    content: @Composable () -> Unit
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
    ) {
        Text(
            text = title,
            color = Black80,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(16.dp)
        )
        content()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal
        )
        CustomSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun CustomSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Purple else Color(0xFFE0E0E0),
        label = "trackColor"
    )
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(trackColor)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
