package com.example.kwave.presentation.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kwave.R
import com.example.kwave.presentation.theme.ui.Gilroy
import com.example.kwave.presentation.theme.ui.Gray55
import kotlinx.coroutines.launch

// TODO: починить исчезания в стеке и подумать как правильнее реализовать это при условии получения данных от сервера
@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun Interests(
    modifier: Modifier = Modifier,
    navigateToMain: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(R.drawable.gradient),
                contentScale = ContentScale.FillBounds
            )
    ){
        Text(
            modifier = Modifier
                .padding(
                    top = 135.dp,
                    bottom = 28.dp,
                    start = 16.dp
                ),
            textAlign = TextAlign.Start,
            text = "Ваши интересы",
            color = Color.White,
            fontSize = 32.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )

        val offsetActor = 55.dp
        val paddingBetween = 10.dp

        val offsetActorPx = LocalDensity.current.run { offsetActor.toPx() }
        val rowCount = 5

        val listState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        coroutineScope.launch {
            listState.scrollBy(offsetActorPx)
        }

        LazyRow(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(-offsetActor + paddingBetween),
            state = listState,
        ) {
            items(count = 10) { columnIndex ->
                Column (
                    modifier = Modifier
                        .padding(end = offsetActor)
                ) {
                    for (i in 0..rowCount - 1){
                        Artist(
                            modifier = Modifier
                                .offset(if (i % 2 == 0) offsetActor else 0.dp),
                            painter = painterResource(id = R.drawable.logo),
                            description = "logo"
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 66.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                modifier = Modifier
                    .padding( start = 30.dp )
                    .clickable{
                        navigateToMain()
                    },
                textAlign = TextAlign.Start,
                text = "Пропустить",
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Light
            )
            Row(
                modifier = Modifier
                    .padding( end = 30.dp )
                    .clickable{
                        navigateToMain()
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    textAlign = TextAlign.Start,
                    text = "Далее",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = Gilroy,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    modifier = Modifier.size(13.dp),
                    imageVector = ImageVector.vectorResource(R.drawable.ico_arrow_right),
                    contentDescription = "Next",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun Artist(
    modifier: Modifier = Modifier,
    painter: Painter,
    description: String
) {
    var isActive by remember { mutableStateOf(false) }
    Image(
        modifier = modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(Gray55)
            .then(
                if (isActive)
                    Modifier
                        .border(
                        color = Color.White,
                        width = 2.dp,
                        shape = CircleShape
                    )
                else Modifier
            )
            .clickable{
                isActive = !isActive
            },
        painter = painter,
        contentDescription = description,
        contentScale = ContentScale.FillBounds
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewInterests() {
    Interests(
        navigateToMain = {}
    )
}