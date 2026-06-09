package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.enums.ProductStatus
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.data.model.ProductViewStats
import com.cdlzrn.kwave.data.model.UserForProductData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class SellerProductDetailViewModel : ViewModel() {

    fun productFlow(productId: Long): Flow<ProductData> {
        return Graph.productRepository.getProductById(productId)
    }

    fun sellerFlow(sellerId: Long?): Flow<UserForProductData?> {
        if (sellerId == null) return MutableStateFlow(null)
        return Graph.userRepository.getFlowUserByIdForProduct(sellerId)
            .map { it as UserForProductData? }
    }

    fun viewStatsFlow(productId: Long): Flow<ProductViewStats> {
        return Graph.productViewRepository.getViewStats(productId)
    }

    fun toggleActive(productId: Long, currentStatus: ProductStatus) {
        viewModelScope.launch {
            val newStatus = if (currentStatus == ProductStatus.ACTIVE) ProductStatus.HIDDEN else ProductStatus.ACTIVE
            Graph.productRepository.updateStatus(productId, newStatus)
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            Graph.productRepository.delete(productId)
        }
    }
}
