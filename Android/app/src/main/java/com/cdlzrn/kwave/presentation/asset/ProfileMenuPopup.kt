package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.ErrorText
import com.cdlzrn.kwave.presentation.theme.ui.Inter

@Composable
fun ProfileMenuPopup(
    showMenu: Boolean,
    onDismiss: () -> Unit,
    onExit: () -> Unit = {},
    onShare: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
) {
    if (!showMenu) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.TopEnd
    ) {
        Column(
            modifier = Modifier
                .padding(top = 75.dp, end = 16.dp)
                .width(210.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(12.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            MenuItem(
                icon = R.drawable.edit_profile,
                text = "Профиль",
                color = Black80,
                onClick = { onDismiss(); onEditProfile() }
            )
            MenuItem(
                icon = R.drawable.privacy,
                text = "Приватность",
                color = Black80,
                onClick = { onDismiss(); onPrivacyClick() }
            )
            MenuItem(
                icon = R.drawable.notify_24,
                text = "Уведомления",
                color = Black80,
                onClick = { onDismiss(); onNotificationsClick() }
            )
            MenuItem(
                icon = R.drawable.share_24,
                text = "Поделиться",
                color = Black80,
                onClick = { onShare() }
            )
            MenuItem(
                icon = R.drawable.help_24,
                text = "Помощь",
                color = Black80,
                onClick = { onDismiss() }
            )
            MenuItem(
                icon = R.drawable.exit_24,
                text = "Выход",
                color = ErrorText,
                onClick = { onExit() }
            )
        }
    }
}

@Composable
private fun MenuItem(
    icon: Int,
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = color,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
        )
    }
}
