package com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile

import android.annotation.SuppressLint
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.enums.ProfileType
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.presentation.asset.GradientButton
import com.cdlzrn.kwave.presentation.asset.ProfileMenuPopupOther
import com.cdlzrn.kwave.presentation.asset.RepostPopup
import com.cdlzrn.kwave.presentation.asset.ShareProfilePopup
import com.cdlzrn.kwave.presentation.asset.card.PostCard
import com.cdlzrn.kwave.presentation.asset.card.ShopCardSeller
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black45
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.utils.GetDeclensionOfAWord
import com.cdlzrn.kwave.presentation.viewmodel.ProfileSellerForOtherViewModel
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileSellerForOther(
    userId: Long,
    modifier: Modifier = Modifier,
    navToProduct: (Long) -> Unit = {},
    navToChat: (Long) -> Unit = {},
    navToUserProfile: (Long) -> Unit = {},
    setShowOops: (Boolean) -> Unit = {},
    viewModel: ProfileSellerForOtherViewModel = viewModel()
) {
    val userState by viewModel.getUserData(userId).collectAsStateWithLifecycle(null)
    val user = userState ?: return

    val postsItems by viewModel.getPostItems(userId).collectAsStateWithLifecycle(initialValue = emptyList())
    val repostedPosts by viewModel.getRepostedPosts(userId).collectAsStateWithLifecycle(initialValue = emptyList())
    val productItems by viewModel.getProductItems(userId).collectAsStateWithLifecycle(initialValue = emptyList())
    val shopCardItems = productItems.map { item ->
        ShopCardItem(
            id = item.id,
            name = item.name,
                imageUri = item.image,
            price = item.price,
            currency = item.currency,
        )
    }
    val followersCountFlow = remember(userId) { viewModel.getFollowersCount(userId) }
    val followersCount by followersCountFlow.collectAsStateWithLifecycle(initialValue = 0)
    val followingCountFlow = remember(userId) { viewModel.getFollowingCount(userId) }
    val followingCount by followingCountFlow.collectAsStateWithLifecycle(initialValue = 0)
    val averageRating by viewModel.getAverageRating(userId).collectAsStateWithLifecycle(null)
    val reviewCount by viewModel.getReviewCount(userId).collectAsStateWithLifecycle(initialValue = 0)
    val dealCount by viewModel.getDealCount(userId).collectAsStateWithLifecycle(initialValue = 0)

    val artistsConfig by viewModel.getSliderConfigArtists(userId).collectAsStateWithLifecycle(null)

    val isFollowing by viewModel.isFollowing(userId).collectAsStateWithLifecycle(initialValue = false)

    var selectedTab by remember { mutableStateOf(ProfileType.POSTS) }

    val countPost = postsItems.size
    val countProducts = productItems.size

    var showMenu by remember { mutableStateOf(false) }
    var repostingPostId by remember { mutableStateOf<Long?>(null) }
    var sharingUserId by remember { mutableStateOf<Long?>(null) }
    val availableChats by viewModel.availableChats.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Color.White)
        ) {
            item {
                Header(
                    username = user.nickName,
                    onMenuClick = { showMenu = true }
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
                    if (user.avatarUri != null && File(user.avatarUri!!).exists()) {
                        AsyncImage(
                            model = File(user.avatarUri!!),
                            contentDescription = "Avatar",
                            modifier = avatarMod,
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.new_user)
                        )
                    } else {
                        Image(
                            modifier = avatarMod,
                            painter = painterResource(R.drawable.new_user),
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
                                text = counterText(
                                    "$countPost",
                                    GetDeclensionOfAWord(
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
                                    "$followingCount",
                                    GetDeclensionOfAWord(
                                        num = followingCount,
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
                                modifier = Modifier.padding(end = 16.dp),
                                text = counterText(
                                    "$countProducts",
                                    GetDeclensionOfAWord(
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
                            Text(
                                text =                                 counterText(
                                    "$followersCount",
                                    GetDeclensionOfAWord(
                                        num = followersCount,
                                        one = "подписчик",
                                        two = "подписчика",
                                        five = "подписчиков"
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

                SellerStatsRow(
                    modifier = Modifier.padding(top = 16.dp),
                    rating = averageRating,
                    reviewCount = reviewCount,
                    dealCount = dealCount
                )

                ActionButtons(
                    modifier = Modifier.padding(top = 16.dp),
                    isFollowing = isFollowing,
                    onFollowClick = { viewModel.follow(userId) },
                    onUnfollowClick = { viewModel.unfollow(userId) },
                    onMessageClick = { navToChat(userId) }
                )

                SwitchButtons(
                    modifier = Modifier.padding(top = 24.dp),
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }
        }

        when (selectedTab) {
            ProfileType.POSTS -> {
                if (postsItems.isEmpty()) {
                    item {
                        Text(
                            text = "Посты отсутствуют",
                            modifier = Modifier.padding(16.dp),
                            color = Black45,
                            fontFamily = Inter
                        )
                    }
                } else {
                    items(postsItems) { post ->
                        PostCard(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            data = post,
                            onLikeClick = { viewModel.toggleLike(post.id) },
                            onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                            onRepostClick = { repostingPostId = post.id },
                            onUserClick = { navToUserProfile(post.authorId) }
                        )
                    }
                }
            }
            ProfileType.PRODUCTS -> {
                if (productItems.isEmpty()) {
                    item {
                        Text(
                            text = "Товары отсутствуют",
                            modifier = Modifier.padding(16.dp),
                            color = Black45,
                            fontFamily = Inter
                        )
                    }
                } else {
                    item {
                        ProductGrid(
                            products = shopCardItems,
                            onProductClick = navToProduct,
                            onAddToCartClick = { viewModel.addProductToCart(it) }
                        )
                    }
                }
            }
            ProfileType.REPOST -> {
                if (repostedPosts.isEmpty()) {
                    item {
                        Text(
                            text = "Репосты отсутствуют",
                            modifier = Modifier.padding(16.dp),
                            color = Black45,
                            fontFamily = Inter
                        )
                    }
                } else {
                    items(repostedPosts) { post ->
                        PostCard(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            data = post,
                            onLikeClick = { viewModel.toggleLike(post.id) },
                            onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                            onRepostClick = { repostingPostId = post.id },
                            onUserClick = { navToUserProfile(post.authorId) }
                        )
                    }
                }
            }
            else -> {}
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
                    showRepostToPage = true,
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

        ProfileMenuPopupOther(
            showMenu = showMenu,
            onDismiss = { showMenu = false },
            onShare = {
                showMenu = false
                sharingUserId = user.id
            }
        )
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    username: String,
    onMenuClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.size(24.dp))
        Text(
            text = username,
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

@SuppressLint("DefaultLocale")
@Composable
private fun SellerStatsRow(
    modifier: Modifier = Modifier,
    rating: Float?,
    reviewCount: Int,
    dealCount: Int
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatBadge(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.star_fill,
            iconTint = Color(0xFFFBBF24),
            value = String.format("%.1f", rating ?: 0f)
        )
        StatBadge(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.comments_blue,
            value = "$reviewCount"
        )
        StatBadge(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.handshake,
            value = "$dealCount"
        )
    }
}

@Composable
private fun StatBadge(
    modifier: Modifier = Modifier,
    iconRes: Int,
    iconTint: Color = Color.Unspecified,
    value: String
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Black10, RoundedCornerShape(24.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(20.dp),
            painter = painterResource(iconRes),
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            color = Black80,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ActionButtons(
    modifier: Modifier = Modifier,
    isFollowing: Boolean = false,
    onFollowClick: () -> Unit = {},
    onUnfollowClick: () -> Unit = {},
    onMessageClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GradientButton(
            modifier = Modifier.weight(1f),
            text = if (isFollowing) "Отписаться" else "Подписаться",
            fill = false,
            onClick = if (isFollowing) onUnfollowClick else onFollowClick
        )
        GradientButton(
            modifier = Modifier.weight(1f),
            text = "Написать",
            fill = true,
            onClick = onMessageClick
        )
    }
}

@Composable
private fun ProductGrid(
    products: List<ShopCardItem>,
    onProductClick: (Long) -> Unit,
    onAddToCartClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Black10, RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        products.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { product ->
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        ShopCardSeller(
                            data = product,
                            onCardClick = { onProductClick(product.id) },
                            onAddToCartClick = onAddToCartClick
                        )
                    }
                }
                if (rowItems.size < 2) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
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
                modifier = Modifier.padding(end = 16.dp),
                iconRes = R.drawable.repost_profile,
                isSelected = selectedTab == ProfileType.REPOST,
                onClick = { onTabSelected(ProfileType.REPOST) }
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
    withStyle(
        style = SpanStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal
        )
    ) {
        append(label)
    }
}
