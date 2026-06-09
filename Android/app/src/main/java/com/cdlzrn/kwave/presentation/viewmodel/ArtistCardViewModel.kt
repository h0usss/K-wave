package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.data.model.ArtistMemberData
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ProductForShopData
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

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
            artists.filter { it.id != excludeUserId }.take(5)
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
}
