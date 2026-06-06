package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.productRepository
import com.cdlzrn.kwave.Graph.reviewRepository
import com.cdlzrn.kwave.data.entity.ReviewEntity
import com.cdlzrn.kwave.data.model.ProductData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@RequiresApi(Build.VERSION_CODES.O)
class ReviewPurchaseViewModel : ViewModel() {

    val selectedPhotos = mutableStateListOf<String>()

    fun getProduct(productId: Long): Flow<ProductData> {
        return productRepository.getProductById(productId)
    }

    fun addPhoto(uri: String) {
        if (selectedPhotos.size < 5) {
            selectedPhotos.add(uri)
        }
    }

    fun removePhoto(uri: String) {
        selectedPhotos.remove(uri)
    }

    fun sendReview(productId: Long, rating: Int, text: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val review = ReviewEntity(
                authorId = authUserIdLong,
                productId = productId,
                rating = rating,
                text = text,
                photos = selectedPhotos.toList(),
                dateOfPublication = LocalDateTime.now()
            )
            reviewRepository.insertReview(review)
            onDone()
        }
    }
}
