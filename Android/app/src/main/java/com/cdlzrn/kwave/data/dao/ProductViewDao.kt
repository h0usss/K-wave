package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.ProductViewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductViewDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertView(view: ProductViewEntity)

    @Query("SELECT COUNT(DISTINCT user_id) FROM product_view WHERE product_id = :productId")
    fun getUniqueViewCount(productId: Long): Flow<Int>

    @Query("SELECT COUNT(DISTINCT user_id) FROM product_view WHERE product_id = :productId AND timestamp >= :sinceTimestamp")
    fun getUniqueViewCountSince(productId: Long, sinceTimestamp: Long): Flow<Int>
}
