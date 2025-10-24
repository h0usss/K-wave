package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.userRepository
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.ProductForShopData
import com.cdlzrn.kwave.data.model.ShopCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


@RequiresApi(Build.VERSION_CODES.O)
class ShopHomeViewModel: ViewModel() {

    fun getAllFollowed(userId: Long): Flow<List<UserData>> {
        return userRepository.getAllArtistsByUser(userId = userId)
    }

    fun getAllProducts(): Flow<List<ProductForShopData>> {
        return productRepository.getAllProductsForShop()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val artistItemsFlow: Flow<List<ArtistCardItem>> =
        getAllFollowed(authUserIdLong)
            .map { artistsList ->
                artistsList.map { artist ->
                    ArtistCardItem(
                        id = artist.id,
                        name = artist.name,
                        imageResId = artist.avatar
                    )
                }
            }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allMerchFlow: Flow<List<SliderConfig<ShopCardItem>>> =
        getAllProducts()
            .map { productList ->
                productList.groupBy { it.sellerName }.map { (productName, productsInGroup) ->
                    SliderConfig(
                        label = productName,
                        isHaveArrow = true,
                        items = productsInGroup.map { productData ->
                            ShopCardItem(
                                id = productData.id,
                                price = productData.price,
                                name = productData.name,
                                currency = productData.currency,
                                imageResId = productData.image,

                            )
                        },
                    )
                }
            }

}