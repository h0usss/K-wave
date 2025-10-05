package com.example.kwave.presentation.asset

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.theme.ui.Gilroy

@Composable
fun GradientButton(
    modifier: Modifier = Modifier,
    fill: Boolean,
    text: String,
    fontFamily: FontFamily = Gilroy,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontSize: Int = 16,
    roundSize: Dp = 30.dp,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(roundSize))
            .clickable(onClick = onClick)
            .paint(
                painter = painterResource(id = R.drawable.gradient),
                contentScale = ContentScale.FillBounds
            )
            .then(
                if (!fill) {
                    Modifier
                        .paint(
                            painter = painterResource(id = R.drawable.gradient),
                            contentScale = ContentScale.FillBounds
                        )
                        .padding(1.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White)
                } else {
                    Modifier
                }
            )
    ) {
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize.sp,
            style =
                if (fill)
                    TextStyle(color = Color.White)
                else
                    TextStyle(
                        brush = getGradientBrush()
                    )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewButtonTrue() {
    GradientButton(
        fill = true,
        text = "Создать аккаунт",
        onClick = {}
    )
}

@Preview(showBackground = false)
@Composable
private fun PreviewButtonFalse() {
    GradientButton(
        fill = false,
        text = "Вход",
        onClick = {}
    )
}
