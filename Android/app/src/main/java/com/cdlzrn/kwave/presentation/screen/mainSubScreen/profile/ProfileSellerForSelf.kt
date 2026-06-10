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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.ProfileType
import com.cdlzrn.kwave.presentation.asset.ProfileMenuPopup
import com.cdlzrn.kwave.presentation.asset.RepostPopup
import com.cdlzrn.kwave.presentation.asset.RowSlider
import com.cdlzrn.kwave.presentation.asset.ShareProfilePopup
import com.cdlzrn.kwave.presentation.asset.ShopProfileCard
import com.cdlzrn.kwave.presentation.asset.card.ArtistCircleCard
import com.cdlzrn.kwave.presentation.asset.card.PostCard
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.utils.GetDeclensionOfAWord
import com.cdlzrn.kwave.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileSellerForSelf(
    modifier: Modifier = Modifier,
    navToSearch: () -> Unit,
    navToProduct: (Long) -> Unit,
    navToArtist: (Long) -> Unit = {},
    navToUserProfile: (Long) -> Unit = {},
    setShowOops: (Boolean) -> Unit,
    navToCreateOrLogin: () -> Unit = {},
    navToEditProfile: () -> Unit = {},
    navToPrivacy: () -> Unit = {},
    navToNotifications: () -> Unit = {},
    onPlusClick: () -> Unit = {},
    navToSellerProductDetail: (Long) -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val user = userState ?: return

    val artistsConfig by viewModel.artistsConfigState.collectAsStateWithLifecycle()
    val postsItems by viewModel.allPostState.collectAsStateWithLifecycle()
    val productItems by viewModel.allProductState.collectAsStateWithLifecycle()
    val bookmarkedPosts by viewModel.bookmarkedPostState.collectAsStateWithLifecycle()
    val repostedPosts by viewModel.repostedPostState.collectAsStateWithLifecycle()
    val followersCount by viewModel.followersCountState.collectAsStateWithLifecycle()
    val followingCount by viewModel.followingCountState.collectAsStateWithLifecycle()

    val availableChats by viewModel.availableChats.collectAsStateWithLifecycle()
    var repostingPostId by remember { mutableStateOf<Long?>(null) }
    var repostPopupShowPageButton by remember { mutableStateOf(true) }
    var sharingUserId by remember { mutableStateOf<Long?>(null) }

    var selectedTab by remember { mutableStateOf(ProfileType.POSTS) }

    val countPost = postsItems.size
    val countProducts = productItems.size

    var showMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            item {
                Header(
                    username = user.nickName,
                    onMenuClick = { showMenu = true },
                    onPlusClick = onPlusClick
                )
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.padding(top = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatarMod = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                        if (user.avatarUri != null && File(user.avatarUri).exists()) {
                            AsyncImage(
                                model = File(user.avatarUri),
                                contentDescription = "Avatar",
                                modifier = avatarMod,
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.new_profile)
                            )
                        } else {
                            Image(
                                modifier = avatarMod,
                                painter = painterResource(R.drawable.new_profile),
                                contentDescription = "Avatar"
                            )
                        }
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = user.name,
                                color = Black80,
                                fontSize = 14.sp,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(modifier = Modifier.padding(top = 8.dp)) {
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
                                    modifier = Modifier.padding(end = 16.dp),
                                    text = counterText("$followingCount", GetDeclensionOfAWord(
                                        num = followingCount,
                                        one = "фандом",
                                        two = "фандома",
                                        five = "фандомов"
                                    )),
                                    color = Black80,
                                    fontSize = 14.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    modifier = Modifier.padding(end = 16.dp),
                                    text = counterText("$countProducts", GetDeclensionOfAWord(
                                        num = countProducts,
                                        one = "товар",
                                        two = "товара",
                                        five = "товаров"
                                    )),
                                    color = Black80,
                                    fontSize = 14.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = counterText("$followersCount", GetDeclensionOfAWord(
                                        num = followersCount,
                                        one = "подписчик",
                                        two = "подписчика",
                                        five = "подписчиков"
                                    )),
                                    color = Black80,
                                    fontSize = 14.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (user.description.isNotBlank()) {
                        Text(
                            text = user.description,
                            color = Black80,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(top = 16.dp)
                        )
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
                                    if (authUserIdLong == -1L) setShowOops(true)
                                    else navToSearch()
                                },
                                onArtistClick = navToArtist
                            )
                        }
                    }

                    SwitchButtons(
                        modifier = Modifier.padding(top = 24.dp),
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
            }

            when (selectedTab) {
                ProfileType.POSTS -> {
                    items(postsItems) { post ->
                        PostCard(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            data = post,
                            onLikeClick = { viewModel.toggleLike(post.id) },
                            onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                            onRepostClick = {
                                repostingPostId = post.id
                                repostPopupShowPageButton = true
                            },
                            onUserClick = { navToUserProfile(post.authorId) }
                        )
                    }
                }
                ProfileType.PRODUCTS -> {
                    item {
                        if (productItems.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Black10, RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Товары",
                                    color = Black80,
                                    fontSize = 18.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold
                                )
                                productItems.forEach { item ->
                                    Box(modifier = Modifier.padding(top = 16.dp)) {
                                        ShopProfileCard(
                                            data = item,
                                            onProductClick = { navToProduct(item.id) },
                                            onEditClick = { navToSellerProductDetail(item.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                ProfileType.REPOST -> {
                    if (repostedPosts.isEmpty()) {
                        item {
                            Text(text = "Репосты отсутствуют", modifier = Modifier.padding(16.dp))
                        }
                    } else {
                        items(repostedPosts) { post ->
                            PostCard(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                data = post,
                                onLikeClick = { viewModel.toggleLike(post.id) },
                                onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                                onRepostClick = {
                                repostingPostId = post.id
                                repostPopupShowPageButton = true
                            },
                                onUserClick = { navToUserProfile(post.authorId) }
                            )
                        }
                    }
                }
                ProfileType.BOOKMARK -> {
                    if (bookmarkedPosts.isEmpty()) {
                        item {
                            Text(text = "Закладки отсутствуют", modifier = Modifier.padding(16.dp))
                        }
                    } else {
                        items(bookmarkedPosts) { post ->
                            PostCard(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                data = post,
                                onLikeClick = { viewModel.toggleLike(post.id) },
                                onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                                onRepostClick = {
                                repostingPostId = post.id
                                repostPopupShowPageButton = true
                            },
                                onUserClick = { navToUserProfile(post.authorId) }
                            )
                        }
                    }
                }
            }
        }

        repostingPostId?.let { postId ->
            val post = postsItems.find { it.id == postId } ?: repostedPosts.find { it.id == postId }
            var isAlreadyReposted by remember { mutableStateOf(false) }

            LaunchedEffect(postId) {
                isAlreadyReposted = viewModel.isPostRepostedByUser(postId)
            }

            if (post != null) {
                RepostPopup(
                    post = post,
                    chats = availableChats,
                    isAlreadyReposted = isAlreadyReposted,
                    showRepostToPage = repostPopupShowPageButton,
                    onDismiss = { repostingPostId = null },
                    onSendClick = { selectedUsers ->
                        viewModel.repostPost(postId, selectedUsers)
                        repostingPostId = null
                    },
                    onRepostToPageClick = {
                        viewModel.repostToPage(postId)
                        repostingPostId = null
                    }
                )
            }
        }

        sharingUserId?.let { sharedId ->
            val userData by viewModel.getUserData(sharedId).collectAsStateWithLifecycle(null)
            userData?.let { data ->
                ShareProfilePopup(
                    user = data,
                    chats = availableChats,
                    onDismiss = { sharingUserId = null },
                    onSendClick = { selectedUsers ->
                        viewModel.shareProfile(sharedId, selectedUsers)
                        sharingUserId = null
                    }
                )
            }
        }

        ProfileMenuPopup(
            showMenu = showMenu,
            onDismiss = { showMenu = false },
            onExit = {
                scope.launch {
                    Graph.deleteUserId()
                    navToCreateOrLogin()
                }
            },
            onShare = {
                showMenu = false
                sharingUserId = user.id
            },
            onEditProfile = {
                showMenu = false
                navToEditProfile()
            },
            onPrivacyClick = {
                showMenu = false
                navToPrivacy()
            },
            onNotificationsClick = {
                showMenu = false
                navToNotifications()
            }
        )
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    username: String,
    onMenuClick: () -> Unit = {},
    onPlusClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.plus_main_black),
            contentDescription = "Add",
            modifier = Modifier.clickable { onPlusClick() }
        )
        Text(
            text = "@$username",
            fontSize = 18.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
        )
        Image(
            painter = painterResource(R.drawable.menu_black_lines),
            contentDescription = "Menu",
            modifier = Modifier.clickable { onMenuClick() }
        )
    }
}

@Composable
private fun SwitchButtons(
    modifier: Modifier = Modifier,
    selectedTab: ProfileType,
    onTabSelected: (ProfileType) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TabIcon(
                modifier = Modifier.padding(start = 16.dp),
                iconRes = R.drawable.posts_prodile,
                isSelected = selectedTab == ProfileType.POSTS,
                onClick = { onTabSelected(ProfileType.POSTS) }
            )
            TabIcon(
                iconRes = R.drawable.shop_profile,
                isSelected = selectedTab == ProfileType.PRODUCTS,
                onClick = { onTabSelected(ProfileType.PRODUCTS) }
            )
            TabIcon(
                iconRes = R.drawable.repost_profile,
                isSelected = selectedTab == ProfileType.REPOST,
                onClick = { onTabSelected(ProfileType.REPOST) }
            )
            TabIcon(
                modifier = Modifier.padding(end = 16.dp),
                iconRes = R.drawable.bookmark_prodile,
                isSelected = selectedTab == ProfileType.BOOKMARK,
                onClick = { onTabSelected(ProfileType.BOOKMARK) }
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
