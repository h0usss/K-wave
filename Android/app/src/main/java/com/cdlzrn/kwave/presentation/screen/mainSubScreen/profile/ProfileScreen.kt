package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.domain.model.ArtistCardItem
import com.cdlzrn.kwave.domain.model.Author
import com.cdlzrn.kwave.domain.model.Currency
import com.cdlzrn.kwave.domain.model.PostCartItem
import com.cdlzrn.kwave.domain.model.ShopCardItem
import com.cdlzrn.kwave.domain.model.SliderConfig
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistCircleCard
import com.cdlzrn.kwave.presentation.asset.card.PostCart
import com.cdlzrn.kwave.presentation.asset.card.ShopCard
import com.cdlzrn.kwave.presentation.asset.getGradientTextStyle
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.GochiHandCyrillic
import com.cdlzrn.kwave.presentation.theme.ui.Gray42
import java.time.LocalDateTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier
) {

    val artistsItems: List<ArtistCardItem> = listOf(
        ArtistCardItem(id = 0, name = "THEBOYZ", imageResId = R.drawable.interests_0),
        ArtistCardItem(id = 1, name = "aespa", imageResId = R.drawable.interests_1),
        ArtistCardItem(id = 2, name = "DAY6", imageResId = R.drawable.interests_2),
        ArtistCardItem(id = 3, name = "TREASURE", imageResId = R.drawable.interests_3),
        ArtistCardItem(id = 4, name = "kep1er", imageResId = R.drawable.interests_4),
    )

    val shopItems: List<ShopCardItem> = listOf(
        ShopCardItem(id = 0, price = 1000, name = "Портрет Тэхёна BTS", currency = Currency.RUB, imageResId = R.drawable.merch_0),
        ShopCardItem(id = 1, price = 1200, name = "TXT Портрет Ёнджуна", currency = Currency.RUB, imageResId = R.drawable.merch_1,),
    )

    val artistsConfig: SliderConfig<ArtistCardItem> = SliderConfig(
        label = "Мои фандомы",
        isHaveArrow = true,
        items = artistsItems
    )

    val shopConfig: SliderConfig<ShopCardItem> = SliderConfig(
        label = "Мои товары",
        isHaveArrow = true,
        items = shopItems
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState),
    ) {
        Header()

        RowSlider(
            modifier = Modifier
                .padding(top = 22.dp, bottom = 43.dp),
            config = artistsConfig
        ){ item ->
            ArtistCircleCard(data = item)
        }

        RowSlider(
            modifier = Modifier
                .padding(bottom = 24.dp),
            config = shopConfig
        ){ item ->
            ShopCard(data = item)
        }

        Text(
            modifier = Modifier.padding(start = 16.dp, bottom = 12.dp),
            text = "Мои публикации",
            style = getGradientTextStyle(),
            fontSize = 16.sp,
            fontFamily = Gilroy,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
            thickness = 1.dp, color = Gray42
        )

        PostCart(
            modifier = Modifier.padding(bottom = 20.dp),
            data = PostCartItem(
                Author(avatar = R.drawable.bts, name = "BTS | 방탕소년단"),
                time = LocalDateTime.now(),
                image = R.drawable.post_1,
                countLike = 10, countComment = 20, countRepost = 100,
                text = "Обновление Instagram Bazaar Korea:\n\nДжин в интервью -\n\nОн рисует букву \"V\" своими длинными пальцами и улыбается, как мальчик, но когда съемки начинаются всерьез, он возвращается к лицу красивого взрослого мужчины, как будто этого никогда раньше не случалось. Между игривостью и серьезностью. Когда-то я думал, что истинное сердце Джина находится где-то между этими двумя. Эта мысль была ошибочной. Оба были Джинами.\n\nГлавный герой сентябрьского номера Bazaar, наполненное душой интервью и фото Джина находятся в сентябрьском номере.",
            )
        )

    }
}

@Composable
fun Header(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(495.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(R.drawable.profile_avatar),
            contentDescription = "Avatar",
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.qr),
                    contentDescription = "QR"
                )
                Text(
                    text = "Профиль",
                    style = getGradientTextStyle(),
                    fontSize = 36.sp,
                    fontFamily = GochiHandCyrillic,
                    fontWeight = FontWeight.Normal
                )
                Image(
                    painter = painterResource(R.drawable.menu_dot),
                    contentDescription = "Menu dot"
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 19.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text(
                        modifier = Modifier.padding(bottom = 3.dp),
                        text = "Мария",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "@maria_05",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = Gilroy,
                        fontWeight = FontWeight.Light
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.width(79.dp),
                        text = counterText("3", "поста"),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        modifier = Modifier.width(79.dp),
                        text = counterText("20", "друзей"),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        modifier = Modifier.width(79.dp),
                        text = counterText("20", "товаров"),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        modifier = Modifier.width(79.dp),
                        text = counterText("5", "фандомов"),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun counterText(count: String, description: String) : AnnotatedString{
    return buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.SemiBold,
            )
        ) {
            append(count)
            append("\n")
        }
        withStyle(
            style = SpanStyle(
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = Gilroy,
                fontWeight = FontWeight.Light
            )
        ) {
            append(description)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun Preview() {
    ProfileScreen()
}