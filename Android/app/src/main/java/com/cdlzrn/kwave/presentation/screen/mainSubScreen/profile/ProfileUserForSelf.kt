package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.ProfileType
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.card.ArtistCircleCard
import com.cdlzrn.kwave.presentation.asset.card.PostCard
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat.ChatPreview
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.utils.GetDeclensionOfAWord
import kotlinx.coroutines.launch

private val tabItemsSeller = listOf(
    ProfileType.POSTS,
    ProfileType.PRODUCTS,
    ProfileType.REPOST,
    ProfileType.BOOKMARK,
)
private val tabItemsUser = listOf(
    ProfileType.POSTS,
    ProfileType.REPOST,
    ProfileType.BOOKMARK,
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileUserForSelf(
    modifier: Modifier = Modifier,
    navToBack: () -> Unit,
    navToSearch: () -> Unit,
    navToProduct: (Long) -> Unit,
    setShowOops: (Boolean) -> Unit,
) {
    val userState: UserData?    by viewModel.userState.collectAsStateWithLifecycle()
    val countFriendState: Int?   by viewModel.countFriendState.collectAsStateWithLifecycle()
    val user = userState
    val isSeller = false

    val artistsConfigState: SliderConfig<ArtistCardItem>? by viewModel.artistsConfigState.collectAsStateWithLifecycle()
    val artistsConfig = artistsConfigState

    val currTabItems = if (isSeller) tabItemsSeller else tabItemsUser

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { currTabItems.size }
    )
    val coroutineScope = rememberCoroutineScope()

    val currentContent = currTabItems[pagerState.currentPage]

    val countPost = 3
    val countFollowed = 3

    Column(
        modifier = modifier
    ){
        Header(
            username = "as"
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Image(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                    ,
                    painter = painterResource(user.avatar),
                    contentDescription = "Back"
                )
                Column(
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    Text(
                        text = user.username,
                        color = Black80,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            modifier = Modifier.padding(end = 16.dp),
                            text = counterText("$countPost", GetDeclensionOfAWord(
                                num = countPost,
                                one = "пост",
                                two = "поста",
                                five = "постов"
                            )),
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = counterText("$countFollowed", GetDeclensionOfAWord(
                                num = countFollowed,
                                one = "фандом",
                                two = "фандома",
                                five = "фандомов"
                            )),
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (artistsConfig != null) {
                RowSlider(
                    modifier = Modifier.padding(top = 16.dp),
                    contentPadding = 12.dp,
                    config = artistsConfig
                ) { index, data ->
                    ArtistCircleCard(
                        data = data,
                        onPlusClick = {
                            if (authUserIdLong == -1L){
                                setShowOops(true)
                            }
                            else {
                                navToSearch()
                            }
                        }
                    )
                }
            }

            SwitchButtons(
                modifier = Modifier.padding(bottom = 16.dp),
                selectedTab = currentContent,
                isSeller = isSeller,
                changeToPosts = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(currTabItems.indexOf(ProfileType.POSTS))
                    }
                },
                changeToShop = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(currTabItems.indexOf(ProfileType.PRODUCTS))
                    }
                },
                changeToRepost = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(currTabItems.indexOf(ProfileType.REPOST))
                    }
                },
                changeToBookmark = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(currTabItems.indexOf(ProfileType.BOOKMARK))
                    }
                },
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
            ) { pageIndex ->

                val profileTab = if (isSeller) tabItemsSeller[pageIndex] else tabItemsUser[pageIndex]
                when (profileTab) {
                    ProfileType.POSTS -> {
                        LazyColumn {
                            item{
                                if (postsItems != null) {
                                    items(postsItems) { post ->
                                        PostCard(
                                            modifier = Modifier.padding(bottom = 16.dp),
                                            data = post
                                        )
                                    }
                                }
                            }
                        }
                    }
                    ProfileType.PRODUCTS -> {
                        LazyColumn {
                            item{

                                if (postsItems != null) {
                                    items(postsItems) { post ->
                                        PostCard(
                                            modifier = Modifier.padding(bottom = 16.dp),
                                            data = post
                                        )
                                    }
                                }
                            }
                        }

                    }
                    ProfileType.REPOST -> {

                    }
                    ProfileType.BOOKMARK -> {

                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                        ChatPreview(
                            modifier = Modifier.padding(bottom = 8.dp),
                            data = item,
                            onClick = { id -> onChatClick(id) }
                        )
                        if (index != items.lastIndex)
                            HorizontalDivider(
                                modifier = Modifier.padding(bottom = 16.dp, end = 18.dp),
                                thickness = 1.dp,
                                color = Black10
                            )
                    }
                }
            }
        }
    }
}

@Composable
fun Header(
    modifier: Modifier = Modifier,
    username: String,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.plus_main_black), contentDescription = "Plus"
        )
        Text(
            text = username,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
        )
        Image(
            painter = painterResource(R.drawable.menu_black_lines),
            contentDescription = "Menu lines"
        )
    }
}
@Composable
fun SwitchButtons(
    modifier: Modifier = Modifier,
    isSeller: Boolean,
    selectedTab: ProfileType,
    changeToPosts: () -> Unit,
    changeToShop: () -> Unit,
    changeToRepost: () -> Unit,
    changeToBookmark: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ){
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column() {
                Image(
                    modifier = Modifier
                        .clickable { changeToPosts() },
                    painter = painterResource(R.drawable.posts_prodile),
                    contentDescription = "Posts"
                )
                if (selectedTab == ProfileType.POSTS)
                    HorizontalDivider(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 7.dp),
                        thickness = 1.dp,
                        color = Black80
                    )
            }
            if (isSeller) {
                Column() {
                    Image(
                        modifier = Modifier
                            .clickable { changeToShop() },
                        painter = painterResource(R.drawable.shop_profile),
                        contentDescription = "Shop"
                    )
                    if (selectedTab == ProfileType.PRODUCTS)
                        HorizontalDivider(
                            modifier = Modifier
                                .size(24.dp)
                                .padding(top = 7.dp),
                            thickness = 1.dp,
                            color = Black80
                        )
                }
            }
            Column() {
                Image(
                    modifier = Modifier
                        .clickable { changeToRepost() },
                    painter = painterResource(R.drawable.repost_profile),
                    contentDescription = "Repost"
                )
                if (selectedTab == ProfileType.REPOST)
                    HorizontalDivider(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 7.dp),
                        thickness = 1.dp,
                        color = Black80
                    )
            }
            Column() {
                Image(
                    modifier = Modifier
                        .clickable { changeToBookmark() },
                    painter = painterResource(R.drawable.bookmark_prodile),
                    contentDescription = "Bookmark"
                )
                if (selectedTab == ProfileType.BOOKMARK)
                    HorizontalDivider(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 7.dp),
                        thickness = 1.dp,
                        color = Black80
                    )
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Black10
        )
    }
}
private fun counterText(count: String, description: String) : AnnotatedString{
    return buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                color = Black80,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
            )
        ) {
            append(count)
            append("\n")
        }
        withStyle(
            style = SpanStyle(
                color = Black80,
                fontSize = 12.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Normal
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
    ProfileUserForSelf(
        navToBack = {},
        navToSearch = {},
        navToProduct = {},
    )
}