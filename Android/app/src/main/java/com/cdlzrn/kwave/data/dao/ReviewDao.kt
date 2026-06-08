package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.ReviewEntity
import com.cdlzrn.kwave.data.model.ReviewWithAuthor
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Query("""
        SELECT 
            r.id, 
            r.author_id AS authorId, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri, 
            r.product_id AS productId, 
            r.rating, 
            r.text, 
            r.photos, 
            r.date_of_publication AS dateOfPublication
        FROM review r
        INNER JOIN user u ON r.author_id = u.id
        WHERE r.product_id = :productId 
        ORDER BY r.date_of_publication DESC
    """)
    fun getReviewsWithAuthorByProduct(productId: Long): Flow<List<ReviewWithAuthor>>

    @Query("SELECT * FROM review WHERE author_id = :authorId ORDER BY date_of_publication DESC")
    fun getReviewsByAuthor(authorId: Long): Flow<List<ReviewEntity>>

    @Query("SELECT AVG(rating) FROM review WHERE product_id = :productId")
    fun getAverageRatingForProduct(productId: Long): Flow<Float?>

    @Query("SELECT COUNT(*) FROM review WHERE product_id = :productId")
    fun getReviewCountForProduct(productId: Long): Flow<Int>

    @Query("""
        SELECT AVG(r.rating) FROM review r
        INNER JOIN product p ON r.product_id = p.id
        WHERE p.seller_id = :sellerId
    """)
    fun getAverageRatingForSeller(sellerId: Long): Flow<Float?>

    @Query("""
        SELECT COUNT(*) FROM review r
        INNER JOIN product p ON r.product_id = p.id
        WHERE p.seller_id = :sellerId
    """)
    fun getReviewCountForSeller(sellerId: Long): Flow<Int>
}
