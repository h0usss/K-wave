package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.presentation.asset.getGradientTextStyle
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.GochiHand

@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .verticalScroll(scrollState),
    ){
        Header()

        Text(
            modifier = Modifier
                .padding(start = 16.dp, bottom = 18.dp),
            text = "Узнай больше \nартистов",
            style = getGradientTextStyle(),
            fontSize = 32.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )

        Search(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        )

        repeat(3){
            RowSlider(
                modifier = Modifier
                    .padding(bottom = 18.dp),
                label = "Чикибамбони",
                isHaveArrow = true,
            ) {
                ArtistCard()
            }
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ){
        Text(
            text = "Поиск",
            style = getGradientTextStyle(),
            fontSize = 36.sp,
            fontFamily = GochiHand,
            fontWeight = FontWeight.Light
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    SearchScreen()
}