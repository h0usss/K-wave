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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.asset.CheckBoxCircle
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.viewmodel.PrivacyViewModel

private fun getSettingDescription(settingName: String): String {
    return when (settingName) {
        "Номер телефона" -> "Вы можете выбрать, кто будет видеть ваш номер телефона"
        "Фото профиля" -> "Вы можете выбрать, кто будет видеть ваше фото профиля"
        "Описание профиля" -> "Вы можете выбрать, кто будет видеть ваше описание профиля"
        "День рождения" -> "Вы можете выбрать, кто будет видеть ваш день рождения"
        "Личные сообщения" -> "Вы можете выбрать, кто будет видеть ваши личные сообщения"
        "Приглашения в чаты" -> "Вы можете выбрать, кто будет видеть ваши приглашения в чаты"
        "Пересылка сообщений" -> "Вы можете выбрать, кто будет видеть вашу пересылку сообщений"
        "Сохраненное" -> "Вы можете выбрать, кто будет видеть ваше сохраненное"
        "Мои посты" -> "Вы можете выбрать, кто будет видеть ваши посты"
        "Репост моих постов" -> "Вы можете выбрать, кто будет видеть репост ваших постов"
        else -> "Вы можете выбрать, кто будет видеть этот контент"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PrivacyDetailScreen(
    modifier: Modifier = Modifier,
    settingName: String = "",
    navToBack: () -> Unit = {}
) {
    val viewModel: PrivacyViewModel = viewModel()
    val settings by viewModel.settingsMap.collectAsStateWithLifecycle()
    val currentValue = settings[settingName] ?: "Все"
    val options = listOf("Все", "Мои друзья", "Никто")

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(onBackClick = navToBack)

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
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
                    text = settingName,
                    color = Black80,
                    fontSize = 14.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    text = getSettingDescription(settingName),
                    color = Black50,
                    fontSize = 12.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal
                )

                Column(modifier = Modifier.padding(top = 16.dp)) {
                    options.forEach { option ->
                        RadioOption(
                            label = option,
                            selected = currentValue == option,
                            onClick = {
                                viewModel.updateSetting(settingName, option)
                                navToBack()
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.clickable { onBackClick() },
            painter = painterResource(R.drawable.arrow_left_black),
            contentDescription = "Back"
        )
    }
}

@Composable
private fun RadioOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CheckBoxCircle(
            checked = selected,
            onClick = onClick
        )
        Text(
            text = label,
            color = Black80,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal
        )
    }
}
