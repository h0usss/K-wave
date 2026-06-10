package com.cdlzrn.kwave.presentation.screen.mainSubScreen.search

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistCard
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.PurpleText
import com.cdlzrn.kwave.presentation.viewmodel.SearchViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    navToArtist: (Long) -> Unit = {},
    viewModel: SearchViewModel = viewModel(),
) {
    val scrollState = rememberScrollState()
    val sliderConfigs by viewModel.sliderConfigs.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .background(Color.White)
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

        sliderConfigs.forEach { config ->
            if (config.items.isNotEmpty()) {
                RowSlider(
                    modifier = Modifier
                        .padding(16.dp),
                    config = config
                ) { item ->
                    ArtistCard(data = item, onClick = { navToArtist(item.id) })
                }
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
