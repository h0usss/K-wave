package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.asset.getGradientBrush
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gray55
import com.example.kwave.presentation.theme.ui.Gray8

@Composable
fun MyArtists(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ){
        Row(
            modifier = Modifier.padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                text = "Мои артисты",
                style = TextStyle(
                    brush = getGradientBrush()
                ),
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            items(3){ index ->
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .drawBehind {
                            val stroke = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(
                                    intervals = floatArrayOf(17f, 20f),
                                    phase = 0f
                                )
                            )

                            inset(
                                horizontal = 3f / 2f,
                                vertical = 3f / 2f
                            ) {
                                drawRoundRect(
                                    color = Gray55,
                                    size = this.size,
                                    cornerRadius = CornerRadius(150f),
                                    style = stroke
                                )
                            }
                        }
                        .clip(CircleShape)
                        .background(Gray8)
                        .clickable {
                            if (index == 0) {
                                println("Click")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (index == 0) {
                        Image(
                            painter = painterResource(R.drawable.plus),
                            contentDescription = "addNewArtist"
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    MyArtists()
}