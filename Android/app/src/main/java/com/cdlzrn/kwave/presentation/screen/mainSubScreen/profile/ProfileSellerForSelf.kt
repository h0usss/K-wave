package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.ProfileType
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.ShopProfileCard
import com.cdlzrn.kwave.presentation.asset.card.ArtistCircleCard
import com.cdlzrn.kwave.presentation.asset.card.PostCard
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.utils.GetDeclensionOfAWord
import com.cdlzrn.kwave.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

private val tabItemsSeller = listOf(
    ProfileType.POSTS,
    ProfileType.PRODUCTS,
    ProfileType.REPOST,
    ProfileType.BOOKMARK,
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileSellerForSelf(
    modifier: Modifier = Modifier,
    navToSearch: () -> Unit,
    navToProduct: (Long) -> Unit,
    setShowOops: (Boolean) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val user = userState ?: return

    val artistsConfig by viewModel.artistsConfigState.collectAsStateWithLifecycle()
    val postsItems by viewModel.allPostState.collectAsStateWithLifecycle()
    val productItems by viewModel.allProductState.collectAsStateWithLifecycle()

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabItemsSeller.size }
    )
    val coroutineScope = rememberCoroutineScope()

    val currentContent = tabItemsSeller[pagerState.currentPage]

    val countPost = postsItems.size
    val countFollowed = viewModel.followSize
    val countProducts = productItems.size

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ){
        item{
            Header(
                username = user.nickName ?: user.name
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(top = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape),
                        painter = painterResource(user.avatar),
                        contentDescription = "Avatar"
                    )
                    Column(
                        modifier = Modifier.padding(start = 12.dp)
                    ) {
                        Text(
                            text = user.nickName ?: user.name,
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
                                text = counterText(
                                    "$countPost", GetDeclensionOfAWord(
                                        num = countPost,
                                        one = "пост",
                                        two = "поста",
                                        five = "постов"
                                    )
                                ),
                                color = Black80,
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                modifier = Modifier.padding(end = 16.dp),
                                text = counterText(
                                    "$countFollowed", GetDeclensionOfAWord(
                                        num = countFollowed,
                                        one = "фандом",
                                        two = "фандома",
                                        five = "фандомов"
                                    )
                                ),
                                color = Black80,
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = counterText(
                                    "$countProducts", GetDeclensionOfAWord(
                                        num = countProducts,
                                        one = "товар",
                                        two = "товара",
                                        five = "товаров"
                                    )
                                ),
                                color = Black80,
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                artistsConfig?.let { config ->
                    RowSlider(
                        modifier = Modifier.padding(top = 16.dp),
                        contentPadding = 12.dp,
                        config = config
                    ) { _, data ->
                        ArtistCircleCard(
                            data = data,
                            onPlusClick = {
                                if (authUserIdLong == -1L) {
                                    setShowOops(true)
                                } else {
                                    navToSearch()
                                }
                            }
                        )
                    }
                }

                SwitchButtons(
                    modifier = Modifier.padding(top = 24.dp),
                    selectedTab = currentContent,
                    changeToPosts = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(tabItemsSeller.indexOf(ProfileType.POSTS))
                        }
                    },
                    changeToProducts = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(tabItemsSeller.indexOf(ProfileType.PRODUCTS))
                        }
                    },
                    changeToRepost = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(tabItemsSeller.indexOf(ProfileType.REPOST))
                        }
                    },
                    changeToBookmark = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(tabItemsSeller.indexOf(ProfileType.BOOKMARK))
                        }
                    },
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalAlignment = Alignment.Top
                ) { pageIndex ->
                    val profileTab = tabItemsSeller[pageIndex]
                    ProfileContentPage(
                        profileTab = profileTab,
                        postsItems = postsItems,
                        productItems = productItems,
                        onProductClick = navToProduct,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileContentPage(
    profileTab: ProfileType,
    postsItems: List<PostData>,
    productItems: List<ShopCardItem>,
    onProductClick: (Long) -> Unit,
) {
    when (profileTab) {
        ProfileType.POSTS -> {
            postsItems.forEach { post ->
                PostCard(
                    modifier = Modifier.padding(bottom = 16.dp),
                    data = post
                )
            }
        }
        ProfileType.PRODUCTS -> {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.dp,
                        color = Black10,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(Color.White)
                    .padding(16.dp)
            ){
                Text(
                    text = "BTS",
                    color = Black80,
                    fontSize = 18.sp,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold
                )
                productItems.forEach { item ->
                    Box(
                        modifier = Modifier.padding(top = 16.dp),
                    ){
                        ShopProfileCard(
                            data = item,
                            onProductClick = { onProductClick(item.id) },
                        )
                    }
                }
            }
        }
        ProfileType.REPOST -> {
            Text(text = "", modifier = Modifier.padding(16.dp))
        }
        ProfileType.BOOKMARK -> {
            Text(text = "", modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    username: String,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.plus_main_black),
            contentDescription = "Add"
        )
        Text(
            text = username,
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
        )
        Image(
            painter = painterResource(R.drawable.menu_black_lines),
            contentDescription = "Menu"
        )
    }
}

@Composable
private fun SwitchButtons(
    modifier: Modifier = Modifier,
    selectedTab: ProfileType,
    changeToPosts: () -> Unit,
    changeToProducts: () -> Unit,
    changeToRepost: () -> Unit,
    changeToBookmark: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TabIcon(
                modifier = Modifier.padding(start = 16.dp),
                iconRes = R.drawable.posts_prodile,
                isSelected = selectedTab == ProfileType.POSTS,
                onClick = changeToPosts
            )
            TabIcon(
                iconRes = R.drawable.shop_profile,
                isSelected = selectedTab == ProfileType.PRODUCTS,
                onClick = changeToProducts
            )
            TabIcon(
                iconRes = R.drawable.repost_profile,
                isSelected = selectedTab == ProfileType.REPOST,
                onClick = changeToRepost
            )
            TabIcon(
                modifier = Modifier.padding(end = 16.dp),
                iconRes = R.drawable.bookmark_prodile,
                isSelected = selectedTab == ProfileType.BOOKMARK,
                onClick = changeToBookmark
            )
        }
        HorizontalDivider(
            modifier = Modifier.offset(y = (-19).dp),
            thickness = 1.dp,
            color = Black10
        )
    }
}

@Composable
private fun TabIcon(
    modifier: Modifier = Modifier,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        if (isSelected) {
            HorizontalDivider(
                modifier = Modifier
                    .size(24.dp)
                    .padding(top = 4.dp),
                thickness = 2.dp,
                color = Black80
            )
        }
    }
}

private fun counterText(count: String, label: String) = buildAnnotatedString {
    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
        append(count)
    }
    append("\n")
    withStyle(style = SpanStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal
    )) {
        append(label)
    }
}
