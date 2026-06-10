package com.cdlzrn.kwave.presentation.screen.mainSubScreen.artistCard

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ArtistMemberData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ProductForShopData
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.presentation.asset.RepostPopup
import com.cdlzrn.kwave.presentation.asset.card.PostCard
import com.cdlzrn.kwave.presentation.asset.card.ShopCardSeller
import com.cdlzrn.kwave.presentation.theme.ui.BlackBlue
import com.cdlzrn.kwave.presentation.theme.ui.DarkBlue
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import com.cdlzrn.kwave.presentation.viewmodel.ArtistCardViewModel
import java.time.LocalDate
import java.time.Period
import kotlin.math.abs

@RequiresApi(26)
@Composable
fun ArtistCardScreen(
    userId: Long,
    navToBack: () -> Unit,
    navToArtist: (Long) -> Unit,
    navToProduct: (Long) -> Unit,
    viewModel: ArtistCardViewModel = viewModel(),
) {
    val userFlow = remember(viewModel, userId) { viewModel.getUserFlow(userId) }
    val user by userFlow.collectAsStateWithLifecycle(initialValue = null)
    val currentUser = user

    val isFollowingFlow = remember(viewModel, userId) { viewModel.isFollowing(userId) }
    val isFollowing by isFollowingFlow.collectAsStateWithLifecycle(initialValue = false)

    val otherArtistsFlow = remember(viewModel, userId) { viewModel.getOtherArtists(userId) }
    val otherArtists by otherArtistsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val membersFlow = remember(viewModel, userId) { viewModel.getMembers(userId) }
    val members by membersFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val postsFlow = remember(viewModel, userId) { viewModel.getUserPosts(userId) }
    val posts by postsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val productsFlow = remember(viewModel, userId) { viewModel.getUserProducts(userId) }
    val products by productsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val productIdInCart by viewModel.productIdInCartState.collectAsStateWithLifecycle()
    val availableChats by viewModel.availableChats.collectAsStateWithLifecycle()

    var showDescriptionPopup by remember { mutableStateOf(false) }
    var selectedMemberPopup by remember { mutableStateOf<ArtistMemberData?>(null) }
    var repostingPostId by remember { mutableStateOf<Long?>(null) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackBlue)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            HeroBanner(
                avatarUri = currentUser?.avatarUri,
                name = currentUser?.name ?: "",
                isFollowing = isFollowing,
                onFollowClick = { viewModel.toggleFollow(userId, isFollowing) },
                onBackClick = navToBack
            )

            TabBar(
                modifier = Modifier.padding(horizontal = 16.dp),
                selectedIndex = selectedTabIndex,
                onTabSelected = { selectedTabIndex = it }
            )

            when (selectedTabIndex) {
                0 -> AboutArtistTab(
                    description = currentUser?.description ?: "",
                    isGroup = currentUser?.isGroup ?: false,
                    members = members,
                    otherArtists = otherArtists,
                    onShowAllDescription = { showDescriptionPopup = true },
                    onMemberClick = { selectedMemberPopup = it },
                    onArtistClick = navToArtist
                )
                1 -> PostsTab(
                    posts = posts,
                    onLikeClick = { viewModel.toggleLike(it) },
                    onBookmarkClick = { viewModel.toggleBookmark(it) },
                    onRepostClick = { repostingPostId = it }
                )
                2 -> ShopTab(
                    products = products,
                    productIdInCart = productIdInCart,
                    onAddToCartClick = { viewModel.addProductToCart(it) },
                    onRemoveFromCartClick = { viewModel.deleteProductFromCart(it) },
                    onProductClick = navToProduct
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDescriptionPopup) {
        DescriptionPopup(
            description = currentUser?.description ?: "",
            onClose = { showDescriptionPopup = false }
        )
    }

    selectedMemberPopup?.let { member ->
        ArtistInfoPopup(
            members = members,
            selectedMember = member,
            onClose = { selectedMemberPopup = null }
        )
    }

    repostingPostId?.let { postId ->
        val post = posts.find { it.id == postId }
        var isAlreadyReposted by remember { mutableStateOf(false) }

        LaunchedEffect(postId) {
            isAlreadyReposted = viewModel.isPostRepostedByUser(postId)
        }

        if (post != null) {
            RepostPopup(
                post = post,
                chats = availableChats,
                isAlreadyReposted = isAlreadyReposted,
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
}

@Composable
private fun HeroBanner(
    avatarUri: String?,
    name: String,
    isFollowing: Boolean,
    onFollowClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(390.dp)
    ) {
        AsyncImage(
            model = avatarUri,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.new_profile)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = name,
                color = Color.White,
                fontSize = 36.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            FollowButton(
                isFollowing = isFollowing,
                onClick = onFollowClick
            )
        }

        Box(
            modifier = Modifier
                .padding(start = 6.dp, top = 6.dp)
                .size(40.dp)
                .align(Alignment.TopStart)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.arrow_back_white),
                contentDescription = "Back"
            )
        }
    }
}

@Composable
private fun FollowButton(
    isFollowing: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (isFollowing) Color.White else Purple
    val textColor = if (isFollowing) Purple else Color.White
    val iconRes = if (isFollowing) R.drawable.check_mark else R.drawable.white_plus

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isFollowing) "Вы подписаны" else "Подписаться",
                color = textColor,
                fontSize = 14.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TabBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
) {
    val tabs = listOf("Об артисте", "Посты", "Магазин")

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier.fillMaxWidth(),
        containerColor = BlackBlue,
        contentColor = Color.White,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                Box(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedIndex])
                        .height(1.dp)
                        .background(Color.White)
                )
            }
        },
        divider = {}
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        color = if (selectedIndex == index) Color.White else Color.White.copy(alpha = 0.15f),
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        }
    }
}

@Composable
private fun AboutArtistTab(
    description: String,
    isGroup: Boolean,
    members: List<ArtistMemberData>,
    otherArtists: List<UserData>,
    onShowAllDescription: () -> Unit,
    onMemberClick: (ArtistMemberData) -> Unit,
    onArtistClick: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ){
        DescriptionSection(
            description = description,
            onShowAll = onShowAllDescription
        )

        if (isGroup && members.size > 1) {
            Spacer(modifier = Modifier.height(16.dp))
            MembersSection(members = members, onMemberClick = onMemberClick)
        }

        Spacer(modifier = Modifier.height(16.dp))
        FansAlsoLikeSection(artists = otherArtists, onArtistClick = onArtistClick)
    }
}

@Composable
private fun DescriptionSection(
    description: String,
    onShowAll: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(16.dp))
            .background(DarkBlue)
            .padding(16.dp)
    ) {
        Text(
            text = "Описание",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = description,
            color = Color.White,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.Normal,
            maxLines = 8,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Подробнее",
            color = Color.White,
            fontSize = 14.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { onShowAll() }
        )
    }
}

@Composable
private fun MembersSection(members: List<ArtistMemberData>, onMemberClick: (ArtistMemberData) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(16.dp))
            .background(DarkBlue)
            .padding(16.dp)
    ) {
        Text(
            text = "Участники",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(members) { member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(100.dp)
                        .clickable { onMemberClick(member) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BlackBlue)
                    ) {
                        if (member.avatarUri != null) {
                            AsyncImage(
                                model = member.avatarUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.new_profile)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = member.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FansAlsoLikeSection(artists: List<UserData>, onArtistClick: (Long) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(16.dp))
            .background(DarkBlue)
            .padding(16.dp)
    ) {
        Text(
            text = "Фанатам также нравится",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(artists) { artist ->
                Column(
                    modifier = Modifier
                        .width(100.dp)
                        .clickable { onArtistClick(artist.id) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BlackBlue)
                    ) {
                        if (artist.avatarUri != null) {
                            AsyncImage(
                                model = artist.avatarUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.new_profile)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = artist.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PostsTab(
    posts: List<PostData>,
    onLikeClick: (Long) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    onRepostClick: (Long) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        posts.forEach { post ->
            PostCard(
                modifier = Modifier.fillMaxWidth(),
                data = post,
                isDark = true,
                onLikeClick = { onLikeClick(post.id) },
                onBookmarkClick = { onBookmarkClick(post.id) },
                onRepostClick = { onRepostClick(post.id) }
            )
        }
    }
}

@Composable
private fun ShopTab(
    products: List<ProductForShopData>,
    productIdInCart: List<Long>,
    onAddToCartClick: (Long) -> Unit,
    onRemoveFromCartClick: (Long) -> Unit,
    onProductClick: (Long) -> Unit,
) {
    if (products.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DarkBlue)
                .padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 4.dp)
        ) {
            products.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { product ->
                        ShopCardSeller(
                            modifier = Modifier.weight(1f),
                            data = ShopCardItem(
                                id = product.id,
                                price = product.price,
                                name = product.name,
                                currency = product.currency,
                                imageUri = product.image,
                            ),
                            isDark = true,
                            inCart = productIdInCart.contains(product.id),
                            onCardClick = { onProductClick(product.id) },
                            onAddToCartClick = { onAddToCartClick(product.id) },
                            onRemoveFromCartClick = { onRemoveFromCartClick(product.id) }
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun DescriptionPopup(
    description: String,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = false) {}
            ) {
                val config = LocalConfiguration.current
                val maxWidth = (config.screenWidthDp * 0.9f).dp
                val maxHeight = (config.screenHeightDp * 0.7f).dp

                Column(
                    modifier = Modifier
                        .widthIn(max = maxWidth)
                        .heightIn(max = maxHeight)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlackBlue)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Описание",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = description,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Purple)
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.close_white_popup),
                        contentDescription = "Close"
                    )
                }
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight", "FrequentlyChangingValue")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ArtistInfoPopup(
    members: List<ArtistMemberData>,
    selectedMember: ArtistMemberData,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = false) {}
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                val listState = rememberLazyListState()
                val snapBehavior = rememberSnapFlingBehavior(listState)
                val density = LocalDensity.current
                val config = LocalConfiguration.current
                val screenWidthPx = with(density) { config.screenWidthDp.dp.toPx() }
                val itemWidthPx = with(density) { 300.dp.toPx() }
                val gapPx = with(density) { 0.dp.toPx() }
                val startPaddingPx = with(density) { ((config.screenWidthDp / 2) - 150).dp.toPx() }
                val selectedIndex = members.indexOf(selectedMember).coerceAtLeast(0)

                LaunchedEffect(selectedMember) {
                    listState.scrollToItem(selectedIndex)
                }

                LazyRow(
                    state = listState,
                    flingBehavior = snapBehavior,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    contentPadding = PaddingValues(horizontal = (config.screenWidthDp / 2 - 150).dp)
                ) {
                    items(members, key = { it.id }) { member ->
                        val index = members.indexOf(member)
                        val totalScroll = listState.firstVisibleItemIndex * (itemWidthPx + gapPx) + listState.firstVisibleItemScrollOffset
                        val itemStart = startPaddingPx + index * (itemWidthPx + gapPx) - totalScroll
                        val itemCenter = itemStart + itemWidthPx / 2f
                        val distance = abs(itemCenter - screenWidthPx / 2f)
                        val maxDist = screenWidthPx * 0.6f
                        val scale = (1f - 0.17f * (distance / maxDist).coerceIn(0f, 1f))

                        Column(
                            modifier = Modifier
                                .width(300.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(300.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    .background(BlackBlue)
                            ) {
                                if (member.avatarUri != null) {
                                    AsyncImage(
                                        model = member.avatarUri,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        error = painterResource(R.drawable.new_profile)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            bottomStart = 16.dp,
                                            bottomEnd = 16.dp
                                        )
                                    )
                                    .background(BlackBlue)
                                    .padding(16.dp)
                            ) {
                                val displayName = if (member.realName.isNotBlank()) {
                                    "${member.name} (${member.realName})"
                                } else {
                                    member.name
                                }
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = displayName,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                if (member.role.isNotBlank()) {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = member.role,
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                val birthText = formatBirthday(member.birthday)
                                val label = "День рождения:"
                                val datePart = birthText.removePrefix(label)
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                            append(label)
                                        }
                                        withStyle(SpanStyle(fontWeight = FontWeight.Normal)) {
                                            append(datePart)
                                        }
                                    },
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 14.sp,
                                    fontFamily = Inter,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Purple)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.close_white_popup),
                    contentDescription = "Close"
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatBirthday(date: LocalDate): String {
    val months = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )
    val monthWord = months[date.monthValue - 1]
    val age = Period.between(date, LocalDate.now()).years
    val ageSuffix = when {
        age % 10 == 1 && age % 100 != 11 -> "год"
        age % 10 in 2..4 && age % 100 !in 12..14 -> "года"
        else -> "лет"
    }
    return "День рождения: ${date.dayOfMonth} $monthWord ${date.year}\n($age $ageSuffix)"
}
