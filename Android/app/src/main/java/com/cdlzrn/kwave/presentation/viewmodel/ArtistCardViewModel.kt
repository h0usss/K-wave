package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.data.model.ArtistMemberData
import com.cdlzrn.kwave.data.model.ChatUserData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ProductForShopData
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

@OptIn(ExperimentalCoroutinesApi::class)
@RequiresApi(Build.VERSION_CODES.O)
class ArtistCardViewModel : ViewModel() {

    fun getUserFlow(userId: Long): Flow<UserData?> {
        return Graph.userRepository.getUserDataById(userId)
    }

    fun isFollowing(userId: Long): Flow<Boolean> {
        return Graph.userRepository.isFollowing(authUserIdLong, userId)
    }

    fun toggleFollow(userId: Long, currentlyFollowing: Boolean) {
        viewModelScope.launch {
            if (currentlyFollowing) {
                Graph.userRepository.unfollow(authUserIdLong, userId)
            } else {
                Graph.userRepository.follow(authUserIdLong, userId)
            }
        }
    }

    fun getOtherArtists(excludeUserId: Long): Flow<List<UserData>> {
        return Graph.userRepository.getAllArtists().map { artists ->
            val priorityNames = setOf("Jacksong Wang", "BTS", "Le Sserafim", "TOMORROW X TOGETHER")
            val filtered = artists.filter { it.id != excludeUserId }
            val (priority, rest) = filtered.partition { it.name in priorityNames }
            val sorted = priority.sortedBy { it.name } + rest.shuffled()
            sorted.take(6)
        }
    }

    fun getMembers(artistId: Long): Flow<List<ArtistMemberData>> {
        return Graph.artistMemberRepository.getMembersByArtistId(artistId)
    }

    fun getUserPosts(userId: Long): Flow<List<PostData>> {
        return Graph.postRepository.getPostsByUser(userId, authUserIdLong)
    }

    fun getUserProducts(userId: Long): Flow<List<ProductForShopData>> {
        return Graph.productRepository.getActiveProductsForShopByUser(userId)
    }

    fun toggleLike(postId: Long) {
        viewModelScope.launch {
            Graph.postRepository.toggleLike(authUserIdLong, postId)
        }
    }

    fun toggleBookmark(postId: Long) {
        viewModelScope.launch {
            Graph.postRepository.toggleBookmark(authUserIdLong, postId)
        }
    }

    fun addProductToCart(productId: Long) {
        viewModelScope.launch {
            Graph.cartRepository.addProductToCart(productId, authUserIdLong)
        }
    }

    fun deleteProductFromCart(productId: Long) {
        viewModelScope.launch {
            Graph.cartRepository.deleteProductFromCart(productId, authUserIdLong)
        }
    }

    val productIdInCartState: StateFlow<List<Long>> =
        Graph.cartRepository.getAllCartDataByUser(authUserIdLong)
            .map { cartList -> cartList.map { it.productId } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val availableChats: StateFlow<List<ChatUserData>> =
        Graph.chatRepository.getChatPartnerIds(authUserIdLong)
            .flatMapLatest { partnerIds ->
                if (partnerIds.isEmpty()) flowOf(emptyList())
                else Graph.userRepository.getUserDataByIds(partnerIds).map { users ->
                    users.map { user ->
                        ChatUserData(
                            userId = user.id,
                            userName = user.nickName,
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
                Graph.chatRepository.sendMessage(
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
            Graph.postRepository.toggleRepost(authUserIdLong, postId)
        }
    }

    suspend fun isPostRepostedByUser(postId: Long) = Graph.postRepository.isPostRepostedByUser(authUserIdLong, postId)
}
