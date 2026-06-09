package com.cdlzrn.kwave.presentation.screen

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.BottomNavBarItem
import com.cdlzrn.kwave.presentation.asset.BottomNavBar
import com.cdlzrn.kwave.presentation.asset.Oops
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.artistCard.ArtistCardScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat.AllChatsScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat.ChatScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.home.HomeScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.NotificationsScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.PrivacyDetailScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.PrivacyScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.ProfileScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.ProfileSellerForOther
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.ProfileUserForOther
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.SellerProductDetailScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.UserEditScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.createPost.PostCreateScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.profile.createPost.ProductCreateScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.search.SearchScreen
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.ShopBySeller
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.ShopHome
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.ShopProduct
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.EmptyCart
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.FillCart
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.Payment
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.cartSubScreen.PaymentSuccess
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review.MyPurchase
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review.ReviewDone
import com.cdlzrn.kwave.presentation.screen.mainSubScreen.shop.review.ReviewPurchase
import com.cdlzrn.kwave.presentation.theme.ui.Gray100
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@SuppressLint("AutoboxingStateCreation")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation( modifier: Modifier = Modifier ) {

    val items: List<BottomNavBarItem> = listOf(
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.main_select),
            imageUnselected = painterResource(R.drawable.main_unsellect),
            label = "Главная",
            route = Home,
            selectedRoutes = listOf(Home::class)
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.chat_selected),
            imageUnselected = painterResource(R.drawable.chat_unsellect),
            label = "Чат",
            route = Chat,
            selectedRoutes = listOf(Chat::class, ChatDetail::class)
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.shop_select),
            imageUnselected = painterResource(R.drawable.shop_unsellected),
            label = "Магазин",
            route = ShopHome,
            selectedRoutes = listOf(
                ShopHome::class, ShopBySeller::class, CartActivities::class, ShopEmptyCart::class, ShopFillCart::class,
                ShopCartPayment::class, ShopCartThanks::class, ShopProduct::class,
                ReviewActivities::class, MyPurchase::class, ReviewPurchase::class, ReviewDone::class
            )
        ),
        BottomNavBarItem(
            imageSelected = painterResource(R.drawable.profile_selected),
            imageUnselected = painterResource(R.drawable.profile_unselected),
            label = "Профиль",
            route = Profile,
            selectedRoutes = listOf(Profile::class, UserEdit::class, Privacy::class, PrivacyDetail::class, Notifications::class, PostCreate::class, ProductCreate::class, com.cdlzrn.kwave.presentation.screen.SellerProductDetail::class, com.cdlzrn.kwave.presentation.screen.ArtistCard::class)
        ),
    )

    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val navToUserProfile: (Long) -> Unit = { userId ->
        scope.launch {
            val products = Graph.productRepository.getProductsForShopByUser(userId).first()
            if (products.isNotEmpty()) {
                navController.navigate(SellerProfile(userId = userId))
            } else {
                navController.navigate(UserProfile(userId = userId))
            }
        }
    }
    val navToArtist: (Long) -> Unit = { userId ->
        navController.navigate(com.cdlzrn.kwave.presentation.screen.ArtistCard(userId = userId))
    }
    val navToArtistFromCard: (Long) -> Unit = { userId ->
        navController.navigate(com.cdlzrn.kwave.presentation.screen.ArtistCard(userId = userId)) {
            popUpTo<com.cdlzrn.kwave.presentation.screen.ArtistCard> { inclusive = true }
        }
    }
    var isBottomNavBarShow by remember { mutableStateOf( false ) }

    var isShowOops by remember { mutableStateOf(false) }
    val setShowOops: (Boolean) -> Unit = { show ->
        isShowOops = show
    }

    Box(
        modifier = modifier.fillMaxSize().background(Color.White)
    ) {
        Box(
            modifier = Modifier.zIndex(1f),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isShowOops,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Gray100.copy(alpha = 0.5f))
                        .pointerInput(Unit) {
                            detectTapGestures {
                                isShowOops = false
                            }
                        }
                )
            }

            AnimatedVisibility(
                visible = isShowOops,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300))
            ) {
                Oops(
                    navToRegister = {
                        isShowOops = false
                        navController.navigate(Register){
                            popUpTo(CreateOrLogin)
                        }
                    },
                    navToLogin = {
                        isShowOops = false
                        navController.navigate(Login){
                            popUpTo(CreateOrLogin)
                        }
                    },
                    clickOnClose = { isShowOops = false }
                )
            }
        }

        Column{
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AuthActivities
                ) {
                    navigation<AuthActivities>(
                        startDestination = Splash
                    ) {
                        composable<Splash> {
                            Splash(
                                navToNext = {
                                    navController.navigate(CreateOrLogin) {
                                        popUpTo(Splash) {
                                            inclusive = true
                                        }
                                    }
                                },
                                navToHome = {
                                    navController.navigate(Home) {
                                        popUpTo(AuthActivities) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }
                        composable<CreateOrLogin> {
                            isBottomNavBarShow = false
                            CreateOrLogin(
                                navigateToLogin = { navController.navigate(Login) },
                                navigateToCreate = { navController.navigate(Register) },
                                navigateToIncognito = { navController.navigate(Home) }
                            )
                        }
                        composable<Register> {
                            isBottomNavBarShow = false
                            Register(
                                navigateToInterests = {
                                    navController.navigate(Interests) {
                                        popUpTo(
                                            Register
                                        )
                                    }
                                },
                                navigateToLogin = {
                                    navController.navigate(Login) {
                                        popUpTo(
                                            CreateOrLogin
                                        )
                                    }
                                }
                            )
                        }
                        composable<Login> {
                            isBottomNavBarShow = false
                            Login(
                                navigateToRegister = {
                                    navController.navigate(Register) {
                                        popUpTo(
                                            CreateOrLogin
                                        )
                                    }
                                },
                                navigateToMain = {
                                    navController.navigate(Home) {
                                        popUpTo(
                                            AuthActivities
                                        ) { inclusive = true }
                                    }
                                },
                                onClickForgotPassword = {},
                            )
                        }
                        navigation<MainActivities>(
                            startDestination = Home
                        ) {

                            composable<Home> {
                                isBottomNavBarShow = true
                                HomeScreen(
                                    navToShop = {
                                        navController.navigate(ShopHome) {
                                            popUpTo(Home) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                    navToSearch = {
                                        navController.navigate(Search)
                                    },
                                    navToProduct = { productId ->
                                        navController.navigate(ShopProduct(productId = productId))
                                    },
                                    navToArtist = navToArtist,
                                    navToUserProfile = navToUserProfile,
                                    setShowOops = setShowOops
                                )
                            }
                            composable<Search> { SearchScreen(navToArtist = navToArtist) }
                            composable<Chat> {
                                isBottomNavBarShow = true
                                AllChatsScreen(
                                    onChatClick = { userId ->
                                        navController.navigate(ChatDetail(userId = userId))
                                    }
                                ) 
                            }
                            composable<ChatDetail> {
                                val userId = it.toRoute<ChatDetail>().userId
                                val scope = rememberCoroutineScope()

                                isBottomNavBarShow = false
                                
                                ChatScreen(
                                    otherUserId = userId,
                                    onBackClick = { navController.popBackStack() },
                                    onUserClick = { clickedUserId ->
                                        scope.launch {
                                            val products = Graph.productRepository.getProductsForShopByUser(clickedUserId).first()
                                            if (products.isNotEmpty()) {
                                                navController.navigate(SellerProfile(userId = clickedUserId))
                                            } else {
                                                navController.navigate(UserProfile(userId = clickedUserId))
                                            }
                                        }
                                    }
                                )
                            }
                            composable<Profile> {
                                isBottomNavBarShow = true
                                ProfileScreen(
                                    navToProduct = { productId ->
                                        navController.navigate(com.cdlzrn.kwave.presentation.screen.SellerProductDetail(productId = productId))
                                    },
                                    navToSearch = {
                                        navController.navigate(Search)
                                    },
                                    navToArtist = navToArtist,
                                    navToBack = {
                                        navController.popBackStack()
                                    },
                                    navToUserProfile = navToUserProfile,
                                    setShowOops = setShowOops,
                                    navToCreateOrLogin = {
                                        navController.navigate(CreateOrLogin) {
                                            popUpTo(
                                                AuthActivities
                                            ) { inclusive = true }
                                        }
                                    },
                                    navToEditProfile = {
                                        navController.navigate(UserEdit)
                                    },
                                    navToPrivacy = {
                                        navController.navigate(Privacy)
                                    },
                                    navToNotifications = {
                                        navController.navigate(Notifications)
                                    },
                                    navToPostCreate = {
                                        navController.navigate(PostCreate)
                                    },
                                    navToProductCreate = {
                                        navController.navigate(ProductCreate())
                                    },
                                    navToSellerProductDetail = { productId ->
                                        navController.navigate(SellerProductDetail(productId = productId))
                                    },
                                    setVisibleBottomBar = { isBottomNavBarShow = it }
                                )
                            }
                            composable<UserEdit> {
                                isBottomNavBarShow = false
                                UserEditScreen(
                                    navToBack = { navController.popBackStack() },
                                    navToCreateOrLogin = {
                                        navController.navigate(CreateOrLogin) {
                                            popUpTo(AuthActivities) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable<Privacy> {
                                isBottomNavBarShow = false
                                PrivacyScreen(
                                    navToBack = { navController.popBackStack() },
                                    navToDetail = { settingName ->
                                        navController.navigate(PrivacyDetail(settingName = settingName))
                                    }
                                )
                            }
                            composable<PrivacyDetail> {
                                val settingName = it.toRoute<PrivacyDetail>().settingName
                                isBottomNavBarShow = false
                                PrivacyDetailScreen(
                                    settingName = settingName,
                                    navToBack = { navController.popBackStack() }
                                )
                            }
                            composable<Notifications> {
                                isBottomNavBarShow = false
                                NotificationsScreen(
                                    navToBack = { navController.popBackStack() }
                                )
                            }
                            composable<PostCreate> {
                                isBottomNavBarShow = false
                                PostCreateScreen(
                                    navToBack = { navController.popBackStack() }
                                )
                            }
                            composable<com.cdlzrn.kwave.presentation.screen.SellerProductDetail> {
                                val productId = it.toRoute<com.cdlzrn.kwave.presentation.screen.SellerProductDetail>().productId
                                isBottomNavBarShow = false
                                SellerProductDetailScreen(
                                    productId = productId,
                                    navToBack = { navController.popBackStack() },
                                    navToEditProduct = { pid ->
                                        navController.navigate(ProductCreate(productId = pid))
                                    }
                                )
                            }
                            composable<ProductCreate> {
                                val productId = it.toRoute<ProductCreate>().productId
                                isBottomNavBarShow = false
                                ProductCreateScreen(
                                    productId = productId,
                                    navToBack = { navController.popBackStack() }
                                )
                            }
                            composable<com.cdlzrn.kwave.presentation.screen.ArtistCard> {
                                val userId = it.toRoute<com.cdlzrn.kwave.presentation.screen.ArtistCard>().userId
                                isBottomNavBarShow = false
                                ArtistCardScreen(
                                    userId = userId,
                                    navToBack = { navController.popBackStack() },
                                    navToArtist = navToArtistFromCard,
                                    navToProduct = { productId ->
                                        navController.navigate(ShopProduct(productId = productId))
                                    }
                                )
                            }
                            composable<SellerProfile> {
                                val userId = it.toRoute<SellerProfile>().userId

                                isBottomNavBarShow = true
                                ProfileSellerForOther(
                                    userId = userId,
                                    navToProduct = { productId ->
                                        navController.navigate(ShopProduct(productId = productId))
                                    },
                                    navToChat = { chatUserId ->
                                        navController.navigate(ChatDetail(userId = chatUserId))
                                    },
                                    navToUserProfile = navToUserProfile,
                                    setShowOops = setShowOops
                                )
                            }
                            composable<UserProfile> {
                                val userId = it.toRoute<UserProfile>().userId

                                isBottomNavBarShow = true
                                ProfileUserForOther(
                                    userId = userId,
                                    navToSearch = { navController.navigate(Search) },
                                    navToChat = { chatUserId ->
                                        navController.navigate(ChatDetail(userId = chatUserId))
                                    },
                                    navToUserProfile = navToUserProfile,
                                    setShowOops = setShowOops
                                )
                            }

                            navigation<ShopActivities>(
                                startDestination = ShopHome
                            ) {
                                composable<ShopHome> {
                                    isBottomNavBarShow = true
                                    ShopHome(
                                        navToEmptyCart = { navController.navigate(ShopEmptyCart) },
                                        navToFillCart = { navController.navigate(ShopFillCart) },
                                        navToProduct = { productId ->
                                            navController.navigate(ShopProduct(productId = productId))
                                        },
                                        navToSearch = {navController.navigate(Search)},
                                        navToArtist = navToArtist,
                                        navToMyPurchase = { navController.navigate(MyPurchase) },
                                        navToReview = { productId ->
                                            navController.navigate(ReviewPurchase(productId = productId))
                                        },
                                        navToShopBySeller = { sellerName, sellerId ->
                                            navController.navigate(ShopBySeller(sellerId = sellerId, sellerName = sellerName))
                                        },
                                        setShowOops = setShowOops
                                    )
                                }

                                composable<ShopBySeller> {
                                    val route = it.toRoute<ShopBySeller>()
                                    isBottomNavBarShow = true
                                    ShopBySeller(
                                        sellerId = route.sellerId,
                                        sellerName = route.sellerName,
                                        navToBack = { navController.popBackStack() },
                                        navToProduct = { productId ->
                                            navController.navigate(ShopProduct(productId = productId))
                                        },
                                        navToEmptyCart = { navController.navigate(ShopEmptyCart) },
                                        navToFillCart = { navController.navigate(ShopFillCart) },
                                        setShowOops = setShowOops
                                    )
                                }

                                composable<ShopProduct> {
                                    val productId = it.toRoute<ShopProduct>().productId
                                    ShopProduct(
                                        productID = productId,
                                        navToHome = { navController.popBackStack() },
                                        navToEmptyCart = { navController.navigate(ShopEmptyCart) },
                                        navToFillCart = { navController.navigate(ShopFillCart) },
                                        navToChatUser = { userId -> 
                                            navController.navigate(ChatDetail(userId = userId))
                                        },
                                        navToSeller = { userId ->
                                            navController.navigate(SellerProfile(userId = userId))
                                        },
                                        setShowOops = setShowOops
                                    )
                                }

                                navigation<CartActivities>(
                                    startDestination = ShopEmptyCart
                                ) {
                                    composable<ShopEmptyCart> {
                                        EmptyCart(
                                            navToShopHome = {
                                                navController.navigate(ShopHome) {
                                                    popUpTo(
                                                        ShopHome
                                                    ) { inclusive = true }
                                                }
                                            }
                                        )
                                    }

                                    composable<ShopFillCart> {
                                        FillCart(
                                            navToShopHome = {
                                                navController.navigate(ShopHome) {
                                                    popUpTo(
                                                        ShopHome
                                                    ) { inclusive = true }
                                                }
                                            },
                                            navToPayment = { navController.navigate(ShopCartPayment) },
                                            navToEmptyCart = {
                                                navController.navigate(ShopEmptyCart) {
                                                    popUpTo(
                                                        ShopHome
                                                    ) { inclusive = true }
                                                }
                                            },
                                            navToProduct = { productId ->
                                                navController.navigate(ShopProduct(productId))
                                            },
                                        )
                                    }

                                    composable<ShopCartPayment> {

                                        DisposableEffect(Unit) {
                                            isBottomNavBarShow = false

                                            onDispose {
                                                isBottomNavBarShow = true
                                            }
                                        }

                                        Payment(
                                            navToThanks = {
                                                navController.navigate(ShopCartThanks) {
                                                    popUpTo(
                                                        ShopCartThanks
                                                    ) { inclusive = true }
                                                }
                                            },
                                            navToBack = { navController.popBackStack() },
                                        )
                                    }

                                    composable<ShopCartThanks> {
                                        PaymentSuccess(
                                            navToShopHome = {
                                                navController.navigate(ShopHome) {
                                                    popUpTo(
                                                        ShopHome
                                                    ) { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                }

                                navigation<ReviewActivities>(
                                    startDestination = MyPurchase
                                ) {
                                    composable<MyPurchase> {

                                        DisposableEffect(Unit) {
                                            isBottomNavBarShow = false

                                            onDispose {
                                                isBottomNavBarShow = true
                                            }
                                        }

                                        MyPurchase(
                                            navToBack = { navController.popBackStack() },
                                            navToReview = { productId ->
                                                navController.navigate(ReviewPurchase(productId = productId))
                                            }
                                        )
                                    }
                                    composable<ReviewPurchase> {
                                        isBottomNavBarShow = false

                                        val productId = it.toRoute<ReviewPurchase>().productId
                                        ReviewPurchase(
                                            productId = productId,
                                            navToBack = { navController.popBackStack() },
                                            navToDone = {
                                                navController.navigate(ReviewDone) {
                                                    popUpTo(MyPurchase) { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                    composable<ReviewDone> {
                                        isBottomNavBarShow = true
                                        ReviewDone(
                                            navToShop = {
                                                navController.navigate(ShopHome) {
                                                    popUpTo(ShopHome) { inclusive = true }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        composable<Interests> {
                            Interests(
                                navigateToMain = {
                                    navController.navigate(Home) {
                                        popUpTo(
                                            AuthActivities
                                        ) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isBottomNavBarShow
            ) {
                BottomNavBar(
                    navController = navController,
                    items = items,
                    setShowOops = setShowOops
                )
            }
        }
    }
}
