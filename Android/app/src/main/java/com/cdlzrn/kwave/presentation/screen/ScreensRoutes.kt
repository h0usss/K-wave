package com.cdlzrn.kwave.presentation.screen

import kotlinx.serialization.Serializable


@Serializable
sealed interface ScreensRoutes

@Serializable
object AuthActivities:ScreensRoutes
@Serializable
object Splash:ScreensRoutes
@Serializable
object CreateOrLogin:ScreensRoutes
@Serializable
object Login:ScreensRoutes
@Serializable
object Register:ScreensRoutes
@Serializable
object Interests:ScreensRoutes


@Serializable
object MainActivities:ScreensRoutes
@Serializable
object Home:ScreensRoutes
@Serializable
object Search:ScreensRoutes
@Serializable
object Chat:ScreensRoutes
@Serializable
object Profile:ScreensRoutes

@Serializable
data class ChatDetail(
    val userId: Long
):ScreensRoutes

@Serializable
object ShopActivities:ScreensRoutes
@Serializable
object ShopHome:ScreensRoutes

@Serializable
data class ShopBySeller(
    val sellerId: Long,
    val sellerName: String
):ScreensRoutes

@Serializable
data class ShopProduct(
    val productId: Long
):ScreensRoutes

@Serializable
object CartActivities:ScreensRoutes
@Serializable
object ShopEmptyCart:ScreensRoutes
@Serializable
object ShopFillCart:ScreensRoutes
@Serializable
object ShopCartPayment:ScreensRoutes
@Serializable
object ShopCartThanks:ScreensRoutes

@Serializable
object ReviewActivities:ScreensRoutes
@Serializable
object MyPurchase:ScreensRoutes
@Serializable
data class ReviewPurchase(
    val productId: Long
):ScreensRoutes
@Serializable
object ReviewDone:ScreensRoutes

@Serializable
data class SellerProfile(
    val userId: Long
):ScreensRoutes

@Serializable
data class UserProfile(
    val userId: Long
):ScreensRoutes

@Serializable
object UserEdit:ScreensRoutes

@Serializable
object Privacy:ScreensRoutes

@Serializable
data class PrivacyDetail(
    val settingName: String
):ScreensRoutes

@Serializable
object Notifications:ScreensRoutes

@Serializable
object PostCreate:ScreensRoutes

@Serializable
data class ProductCreate(
    val productId: Long = 0L
):ScreensRoutes

@Serializable
data class SellerProductDetail(
    val productId: Long
):ScreensRoutes

@Serializable
data class ArtistCard(
    val userId: Long
):ScreensRoutes
