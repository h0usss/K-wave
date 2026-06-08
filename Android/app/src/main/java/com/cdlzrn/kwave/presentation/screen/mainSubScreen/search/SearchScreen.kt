 package com.cdlzrn.kwave.presentation.screen.mainSubScreen.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistCard
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText

 @Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()

    val items1 = listOf(
        ArtistCardItem(id = 0, name = "Le sserafim", imageResId = R.drawable.female_0),
        ArtistCardItem(id = 1, name = "Blackpink", imageResId = R.drawable.female_1),
        ArtistCardItem(id = 2, name = "(G)I-DLE", imageResId = R.drawable.female_2),
        ArtistCardItem(id = 3, name = "Jessi", imageResId = R.drawable.female_3),
    )

    val items2 = listOf(
        ArtistCardItem(id = 0, name = "TXT", imageResId = R.drawable.txt_group),
        ArtistCardItem(id = 1, name = "Stray Kids", imageResId = R.drawable.male_0),
        ArtistCardItem(id = 2, name = "ONE US", imageResId = R.drawable.male_1),
        ArtistCardItem(id = 3, name = "Seventeen", imageResId = R.drawable.male_2),
        ArtistCardItem(id = 4, name = "Eric Nam", imageResId = R.drawable.male_3),
    )

    val items3 = listOf(
        ArtistCardItem(id = 0, name = "Jacksong Wang", imageResId = R.drawable.jacksong_wang),
        ArtistCardItem(id = 1, name = "BIBI", imageResId = R.drawable.recommendation_1),
        ArtistCardItem(id = 2, name = "Enhypen", imageResId = R.drawable.recommendation_2),
        ArtistCardItem(id = 3, name = "ITZY", imageResId = R.drawable.recommendation_3),
    )

    val sliderConfigs = listOf(
        SliderConfig(label = "Рекомендации", items = items3, isHaveArrow = true),
        SliderConfig(label = "Женские группы", items = items1, isHaveArrow = true),
        SliderConfig(label = "Мужские группы", items = items2, isHaveArrow = true),
    )

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .background(Color.White)
        ,
    ){
        Header()

        Search(
            modifier = Modifier
                .padding(start = 32.dp, end = 32.dp, bottom = 12.dp)
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 1.dp,
            color = Black10
        )

        Text(
            modifier = Modifier
                .padding(top = 16.dp, start = 16.dp),
            text = "Узнай больше артистов",
            color = PurpleText,
            fontSize = 24.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )

        sliderConfigs.forEach{ config ->
            RowSlider(
                modifier = Modifier
                    .padding(16.dp),
                config = config
            ) { item ->
                ArtistCard(data = item)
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
            color = Black80,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    SearchScreen()
}