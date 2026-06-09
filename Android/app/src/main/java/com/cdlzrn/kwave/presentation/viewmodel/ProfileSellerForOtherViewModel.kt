package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.cartRepository
import com.cdlzrn.kwave.Graph.chatRepository
import com.cdlzrn.kwave.Graph.postRepository
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.purchaseRepository
import com.cdlzrn.kwave.Graph.reviewRepository
import com.cdlzrn.kwave.Graph.userRepository
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ProductForShopData
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSellerForOtherViewModel : ViewModel() {

    fun getUserData(userId: Long): Flow<UserData?> {
        return userRepository.getUserDataById(userId)
    }

    fun getPostItems(userId: Long): Flow<List<PostData>> {
        return postRepository.getPostsByUser(userId = userId, currentUserId = authUserIdLong)
    }

    fun getRepostedPosts(userId: Long): Flow<List<PostData>> {
        return postRepository.getRepostedPostsByUser(userId)
    }

    fun getProductItems(userId: Long): Flow<List<ProductForShopData>> {
        return productRepository.getActiveProductsForShopByUser(userId = userId)
    }

    fun getFollowersCount(userId: Long): Flow<Int> {
        return userRepository.getFollowersCount(userId)
    }

    fun getFollowingCount(userId: Long): Flow<Int> {
        return userRepository.getFollowingCount(userId)
    }

    fun getFriendsCount(userId: Long): Flow<Int> {
        return userRepository.getFriendUserById(userId).map { list -> list.size }
    }

    fun getAverageRating(sellerId: Long): Flow<Float?> {
        return reviewRepository.getAverageRatingForSeller(sellerId)
    }

    fun getReviewCount(sellerId: Long): Flow<Int> {
        return reviewRepository.getReviewCountForSeller(sellerId)
    }

    fun getDealCount(sellerId: Long): Flow<Int> {
        return purchaseRepository.getDealCountForSeller(sellerId)
    }

    fun toggleLike(postId: Long) {
        viewModelScope.launch {
            postRepository.toggleLike(authUserIdLong, postId)
        }
    }

    fun toggleBookmark(postId: Long) {
        viewModelScope.launch {
            postRepository.toggleBookmark(authUserIdLong, postId)
        }
    }

    fun addProductToCart(productId: Long) {
        viewModelScope.launch {
            cartRepository.addProductToCart(productId, authUserIdLong)
        }
    }

    fun getAllFollowed(userId: Long): Flow<List<UserData>> {
        return userRepository.getAllArtistsByUser(userId = userId)
    }

    fun getSliderConfigArtists(userId: Long): Flow<SliderConfig<ArtistCardItem>> {
        return getAllFollowed(userId)
            .map { artistsList ->
                SliderConfig(
                    label = "Артисты",
                    items = artistsList.map { artist ->
                        ArtistCardItem(
                            id = artist.id,
                            name = artist.name,
                            avatarUri = artist.avatarUri
                        )
                    }
                )
            }
    }

    fun getSliderConfigProducts(userId: Long): Flow<SliderConfig<ShopCardItem>> {
        return getProductItems(userId)
            .map { productsList ->
                SliderConfig(
                    label = "Товары",
                    isHaveArrow = true,
                    items = productsList.map { product ->
                        ShopCardItem(
                            id = product.id,
                            name = product.name,
                            imageUri = product.image,
                            price = product.price,
                            currency = product.currency,
                        )
                    }
                )
            }
    }

    fun isFollowing(sellerId: Long): Flow<Boolean> {
        return userRepository.isFollowing(authUserIdLong, sellerId)
    }

    fun follow(sellerId: Long) {
        viewModelScope.launch {
            userRepository.follow(authUserIdLong, sellerId)
        }
    }

    fun unfollow(sellerId: Long) {
        viewModelScope.launch {
            userRepository.unfollow(authUserIdLong, sellerId)
        }
    }

    val availableChats: StateFlow<List<ChatUserData>> =
        chatRepository.getChatPartnerIds(authUserIdLong)
            .flatMapLatest { partnerIds ->
                if (partnerIds.isEmpty()) flowOf(emptyList())
                else userRepository.getUserDataByIds(partnerIds).map { users ->
                    users.map { user ->
                        ChatUserData(
                            userId = user.id,
                            userName = user.nickName ?: user.name,
                            avatarUri = user.avatarUri
                        )
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun repostPost(postId: Long, selectedUsers: List<ChatUserData>) {
        viewModelScope.launch {
            selectedUsers.forEach { user ->
                chatRepository.sendMessage(
                    senderId = authUserIdLong,
                    receiverId = user.userId,
                    text = "",
                    repostedPostId = postId
                )
            }
        }
    }

    fun repostToPage(postId: Long) {
        viewModelScope.launch {
            postRepository.toggleRepost(authUserIdLong, postId)
        }
    }

    suspend fun isPostRepostedByUser(postId: Long) = postRepository.isPostRepostedByUser(authUserIdLong, postId)

    fun shareProfile(sharedUserId: Long, selectedUsers: List<ChatUserData>) {
        viewModelScope.launch {
            selectedUsers.forEach { user ->
                chatRepository.sendMessage(
                    senderId = authUserIdLong,
                    receiverId = user.userId,
                    text = "",
                    repostedUserId = sharedUserId
                )
            }
        }
    }
}
