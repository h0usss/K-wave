package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.cartRepository
import com.cdlzrn.kwave.Graph.chatRepository
import com.cdlzrn.kwave.Graph.postRepository
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.userRepository
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.CartData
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
class ProfileViewModel: ViewModel() {

    val userRepo = userRepository
    val postRepo = postRepository

    var followSize by mutableIntStateOf(0)
        private set

    fun getAllFollowed(userId: Long): Flow<List<UserData>> {
        return userRepository.getAllArtistsByUser(userId = userId)
    }

    fun getProductItems(userId: Long): Flow<List<ProductForShopData>> {
        return productRepository.getProductsForShopByUser(userId = userId)
    }

    fun getPostItems(userId: Long): Flow<List<PostData>> {
        return postRepository.getPostsByUser(userId = userId, currentUserId = authUserIdLong)
    }

    fun getBookmarkedPosts(userId: Long): Flow<List<PostData>> {
        return postRepository.getBookmarkedPostsByUser(userId)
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

    fun follow(followedId: Long) {
        viewModelScope.launch {
            userRepository.follow(authUserIdLong, followedId)
        }
    }

    fun unfollow(followedId: Long) {
        viewModelScope.launch {
            userRepository.unfollow(authUserIdLong, followedId)
        }
    }

    fun isFollowing(followedId: Long): Flow<Boolean> {
        return userRepository.isFollowing(authUserIdLong, followedId)
    }

    fun getUserData(userId: Long): Flow<UserData?> {
        return userRepository.getUserDataById(userId)
    }

    fun getCountFriends(userId: Long): Flow<Int> {
        return userRepository.getFriendUserById(userId).map { list -> list.size }
    }

    fun getAllProductInCartByUser(userId: Long): Flow<List<CartData>> {
        return cartRepository.getAllCartDataByUser(userId)
    }

    fun addProductToCart(productId: Long){
        viewModelScope.launch {
            cartRepository.addProductToCart(productId, authUserIdLong)
        }
    }

    fun deleteProductFromCart(productId: Long){
        viewModelScope.launch {
            cartRepository.deleteProductFromCart(productId, authUserIdLong)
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

    fun repostToPage(postId: Long) {
        viewModelScope.launch {
            postRepository.toggleRepost(authUserIdLong, postId)
        }
    }

    suspend fun isPostRepostedByUser(postId: Long) = postRepository.isPostRepostedByUser(authUserIdLong, postId)

    val sliderConfigArtistItemsFlow: Flow<SliderConfig<ArtistCardItem>> =
        getAllFollowed(authUserIdLong)
            .map { artistsList ->
                val resultList = mutableListOf<ArtistCardItem>()
                resultList.add(ArtistCardItem(name = "plus"))

                val artMList = artistsList.map { artist ->
                    ArtistCardItem(
                        id = artist.id,
                        name = artist.name,
                        avatarUri = artist.avatarUri
                    )
                }.toMutableList()
                resultList.addAll(artMList)
                resultList.toList()

                SliderConfig(
                    label = "Мои артисты",
                    items = resultList
                )
            }

    val sliderConfigProductItemsFlow: Flow<SliderConfig<ShopCardItem>> =
        getProductItems(authUserIdLong)
            .map { artistsList ->
                SliderConfig(
                    label = "Мои товары",
                    isHaveArrow = true,
                    items = artistsList.map { artist ->
                        ShopCardItem(
                            id = artist.id,
                            name = artist.name,
                            imageResId = artist.image,
                            price = artist.price,
                            currency = artist.currency,
                        )
                    }
                )
            }

    val productIdInCartFlow: Flow<List<Long>> =
        getAllProductInCartByUser(authUserIdLong)
            .map { productList -> productList.map { product -> product.productId } }

    val artistsConfigState: StateFlow<SliderConfig<ArtistCardItem>?> = sliderConfigArtistItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val shopConfigState: StateFlow<SliderConfig<ShopCardItem>?> = sliderConfigProductItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allPostState: StateFlow<List<PostData>> = getPostItems(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bookmarkedPostState: StateFlow<List<PostData>> = getBookmarkedPosts(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val repostedPostState: StateFlow<List<PostData>> = postRepository.getRepostedPostsByUser(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allProductState: StateFlow<List<ShopCardItem>> = getProductItems(authUserIdLong)
        .map { list ->
            list.map { item ->
                ShopCardItem(
                    id = item.id,
                    name = item.name,
                    imageResId = item.image,
                    price = item.price,
                    currency = item.currency,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val userState: StateFlow<UserData?> = getUserData(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    val countFriendState: StateFlow<Int?> = getCountFriends(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    val productIdInCartState: StateFlow<List<Long>> =
        productIdInCartFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val followersCountState: StateFlow<Int> = userRepository.getFollowersCount(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val followingCountState: StateFlow<Int> = userRepository.getFollowingCount(authUserIdLong)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
}
