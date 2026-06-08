package com.cdlzrn.kwave.presentation.asset

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black5
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.ErrorText
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Purple

@Composable
fun GradientButton(
    modifier: Modifier = Modifier,
    fill: Boolean,
    border: Boolean = false,
    borderColor: Color = Black10,
    text: String,
    textError: Boolean = false,
    fontFamily: FontFamily = Gilroy,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontSize: Int = 14,
    roundSize: Dp = 6.dp,
    height: Dp = 40.dp,
    onClick: () -> Unit,
    isHaveArrow: Boolean = false,
    isHaveChat: Boolean = false
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(roundSize))
            .clickable(onClick = onClick)
            .background(if (fill && !border) Purple
            else if (!fill && border) Color.White
            else Black5)
            .then(
                if (border) Modifier.border(
                    width = 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(roundSize)
                ) else Modifier
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            if (isHaveChat){
                Image(
                    modifier = Modifier.padding(end = 8.dp),
                    painter = painterResource(R.drawable.chat_unsellect),
                    contentDescription = "Chat"
                )
            }
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = fontSize.sp,
                style =
                    if (textError)
                        TextStyle(color = ErrorText)
                    else if (fill)
                        TextStyle(color = Color.White)
                    else
                        TextStyle(color = Black80)
            )
            if (isHaveArrow){
                Image(
                    modifier = Modifier.padding(start = 8.dp),
                    painter = painterResource(R.drawable.arrow_right_black),
                    contentDescription = "Arrow"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    Column{
        GradientButton(
            modifier = Modifier.padding(bottom = 10.dp),
            fill = true,
            text = "Создать аккаунт",
            onClick = {},
        )
        GradientButton(
            modifier = Modifier.padding(bottom = 10.dp),
            fill = false,
            border = true,
            text = "Вход",
            onClick = {}
        )
        GradientButton(
            modifier = Modifier.padding(bottom = 10.dp),
            fill = false,
            text = "Вход",
            isHaveArrow = true,
            onClick = {}
        )

    }
}
