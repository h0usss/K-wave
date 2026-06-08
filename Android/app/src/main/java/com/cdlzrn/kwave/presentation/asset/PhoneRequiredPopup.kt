package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter

@Composable
fun PhoneRequiredPopup(
    show: Boolean,
    onDismiss: () -> Unit,
    onCancelClick: () -> Unit = {},
    onSpecifyClick: () -> Unit = {},
) {
    if (!show) return

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(16.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .clickable { }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Чтобы добавить товар, вам нужно указать ваш номер телефона в профиле",
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { onDismiss(); onCancelClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Отмена",
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    GradientButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        fill = true,
                        text = "Указать",
                        onClick = { onDismiss(); onSpecifyClick() }
                    )
                }
            }
        }
    }
}
