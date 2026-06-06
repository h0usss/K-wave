package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy

@Composable
fun AttachmentMenu(
    onDismiss: () -> Unit,
    onMakePhoto: () -> Unit,
    onPickPhotoVideo: () -> Unit,
    onPickFile: () -> Unit
) {
    Popup(
        alignment = Alignment.BottomEnd,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .padding(bottom = 72.dp, end = 16.dp)
                .width(220.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(vertical = 8.dp)
        ) {
            AttachmentItem(
                icon = R.drawable.make_pic,
                label = "Сделать фото",
                onClick = {
                    onMakePhoto()
                    onDismiss()
                }
            )
            AttachmentItem(
                icon = R.drawable.pic,
                label = "Фото/видео",
                onClick = {
                    onPickPhotoVideo()
                    onDismiss()
                }
            )
            AttachmentItem(
                icon = R.drawable.file,
                label = "Файл",
                onClick = {
                    onPickFile()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun AttachmentItem(
    icon: Int,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            color = Black80,
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.Normal
        )
    }
}
