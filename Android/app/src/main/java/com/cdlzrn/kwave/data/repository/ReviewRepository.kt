package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.ReviewDao
import com.cdlzrn.kwave.data.entity.ReviewEntity
import com.cdlzrn.kwave.data.model.ReviewWithAuthor
import kotlinx.coroutines.flow.Flow

class ReviewRepository(
    private val reviewDao: ReviewDao
) {
    suspend fun insertReview(review: ReviewEntity) {
        reviewDao.insertReview(review)
    }

    fun getReviewsWithAuthorByProduct(productId: Long): Flow<List<ReviewWithAuthor>> {
        return reviewDao.getReviewsWithAuthorByProduct(productId)
    }

    fun getReviewsByAuthor(authorId: Long): Flow<List<ReviewEntity>> {
        return reviewDao.getReviewsByAuthor(authorId)
    }

    fun getAverageRatingForProduct(productId: Long): Flow<Float?> {
        return reviewDao.getAverageRatingForProduct(productId)
    }

    fun getReviewCountForProduct(productId: Long): Flow<Int> {
        return reviewDao.getReviewCountForProduct(productId)
    }

    fun getAverageRatingForSeller(sellerId: Long): Flow<Float?> {
        return reviewDao.getAverageRatingForSeller(sellerId)
    }

    fun getReviewCountForSeller(sellerId: Long): Flow<Int> {
        return reviewDao.getReviewCountForSeller(sellerId)
    }
}
