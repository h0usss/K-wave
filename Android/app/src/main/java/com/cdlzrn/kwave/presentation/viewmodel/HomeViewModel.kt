package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.postRepository
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.userRepository
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.PostData
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@RequiresApi(Build.VERSION_CODES.O)
class HomeViewModel: ViewModel() {

    fun getAllFollowed(userId: Long): Flow<List<UserData>> {
        return userRepository.getAllArtistsByUser(userId = userId)
    }

    fun getRandProduct(count: Int): Flow<List<ProductData>> {
        return productRepository.getRandomProduct(count)
    }

    fun postItemsFlow(userId: Long): Flow<List<PostData>> {
        return postRepository.getAllPostsForFollowedUser(userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val artistItemsFlow: Flow<List<ArtistCardItem>> =
        getAllFollowed(authUserIdLong)
            .map { artistsList ->
                var mappedList = artistsList.map { artist ->
                    ArtistCardItem(
                        id = artist.id,
                        name = artist.name,
                        imageResId = artist.avatar
                    )
                }.toMutableList()
                val size = mappedList.size

                mappedList.add(ArtistCardItem(name = "plus"))

                repeat(2 - size) {
                    mappedList.add(ArtistCardItem())
                }
                mappedList.toList()
            }

    @OptIn(ExperimentalCoroutinesApi::class)
    val merchItemsFlow: Flow<List<ShopCardItem>> =
        getRandProduct(5)
            .map { productList ->
                productList.map { product ->
                    ShopCardItem(
                        id = product.id,
                        price = product.price,
                        name = product.name,
                        currency = product.currency,
                        imageResId = product.image
                    )
                }
            }

}