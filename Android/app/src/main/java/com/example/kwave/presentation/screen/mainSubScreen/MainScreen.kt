package com.example.kwave.presentation.screen.mainSubScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.asset.getGradientTextStyle
import com.example.kwave.presentation.theme.ui.GochiHand

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
    ){
        Header()

        Column {
            // Artists
            MyArtists(
                modifier = Modifier
                    .padding(bottom = 44.dp, start = 16.dp, end = 16.dp)
            )

            //Merch
            RowSlider(
                label = "Мерч",
                isHaveArrow = true,
                onClickToArrow = {},
                modifier = Modifier
                    .padding()
            ){
                ShopCard()
            }

            //Posts
            LazyColumn (){ }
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ){
        Image(
            modifier = Modifier.padding(start = 22.dp),
            painter = painterResource(R.drawable.logo),
            contentDescription = "Logo"
        )
        Text(
            text = "K-wave",
            style = getGradientTextStyle(),
            fontSize = 36.sp,
            fontFamily = GochiHand,
            fontWeight = FontWeight.Light
        )
        Image(

            modifier = Modifier.padding(end = 22.dp),
            painter = painterResource(R.drawable.notification),
            contentDescription = "Notification"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMainScreen() {
    MainScreen()
}