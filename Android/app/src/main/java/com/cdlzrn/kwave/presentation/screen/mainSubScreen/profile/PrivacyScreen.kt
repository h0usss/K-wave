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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.viewmodel.PrivacyViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PrivacyScreen(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit = {},
    navToDetail: (String) -> Unit = {}
) {
    val viewModel: PrivacyViewModel = viewModel()
    val settings by viewModel.settingsMap.collectAsStateWithLifecycle()

    val profileItems = listOf(
        "Номер телефона", "Фото профиля", "Описание профиля",
        "День рождения", "Личные сообщения", "Приглашения в чаты", "Пересылка сообщений"
    )
    val contentItems = listOf("Сохраненное", "Мои посты", "Репост моих постов")

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Header(onBackClick = navToBack)
            }
            item {
                SectionCard(
                    title = "Мой профиль",
                    items = profileItems,
                    settings = settings,
                    onItemClick = { label -> navToDetail(label) }
                )
            }
            item {
                SectionCard(
                    title = "Контент",
                    items = contentItems,
                    settings = settings,
                    onItemClick = { label -> navToDetail(label) }
                )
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
            text = "Приватность",
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    title: String,
    items: List<String>,
    settings: Map<String, String>,
    onItemClick: (String) -> Unit
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Black10,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = Black80,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        items.forEachIndexed { index, label ->
            PrivacySettingRow(
                label = label,
                value = settings[label] ?: "",
                onClick = { onItemClick(label) }
            )
            if (index < items.lastIndex) {
                HorizontalLine()
            }
        }
    }
}

@Composable
private fun PrivacySettingRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                color = Black50,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Normal
            )
            Image(
                modifier = Modifier.padding(start = 4.dp),
                painter = painterResource(R.drawable.ico_arrow_right),
                contentDescription = null
            )
        }
    }
}

@Composable
private fun HorizontalLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Black80.copy(alpha = 0.08f))
            .padding(vertical = 0.5.dp)
    )
}
