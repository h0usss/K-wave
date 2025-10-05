package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.presentation.asset.getGradientBrush
import com.example.kwave.presentation.theme.ui.Gilroy

@Composable
fun Merch(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp, start = 16.dp, end = 16.dp)
        ){
            Text(
                text = "Мерч",
                style = TextStyle(
                    brush = getGradientBrush()
                ),
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
        }
        LazyRow(){
            items(4){ index ->
                Card(
                    modifier = Modifier
                        .padding(
                            start = if (index == 0) 16.dp else 0.dp,
                            end = 12.dp
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    Merch()
}