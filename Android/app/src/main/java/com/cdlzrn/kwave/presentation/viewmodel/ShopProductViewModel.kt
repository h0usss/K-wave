package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.userRepository
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.data.model.UserForProductData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

@RequiresApi(Build.VERSION_CODES.O)
class ShopProductViewModel: ViewModel() {

    fun productFlow(productID: Long): Flow<ProductData> {
        return productRepository.getProductById(productID)
    }

    fun sellerFlow(sellerID: Long?): Flow<UserForProductData?> {
        if (sellerID == null) return MutableStateFlow(null)

        return userRepository.getFlowUserByIdForProduct(sellerID)
            .map { it as UserForProductData? }
    }


}