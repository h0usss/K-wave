package com.example.kwave.presentation.asset

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gradient

@Composable
public fun Button(
    modifier: Modifier = Modifier,
    fill: Boolean,
    text: String,
    onClick: () -> Unit
){
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            if (fill) modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30))
                .border(
                    width = 1.dp,
                    color = Gradient
                )
                .background(Gradient)
                .padding(vertical = 13.dp)
                .clickable(onClick = onClick)
            else modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30))
                .border(
                    width = 1.dp,
                    color = Gradient,
                    shape = RoundedCornerShape(30)
                )
                .background(Color.White)
                .padding(vertical = 13.dp)
                .clickable(onClick = onClick)
    ){
        Text(
            text = text,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = if (fill) Color.White else Gradient,

            )
    }
}


@Preview(showBackground = true)
@Composable
private fun PreviewButtonTrue(){
    Button(
        fill = true,
        text = "Создать аккаунт",
        onClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewButtonFalse(){
    Button(
        fill = false,
        text = "Вход",
        onClick = {}
    )
}