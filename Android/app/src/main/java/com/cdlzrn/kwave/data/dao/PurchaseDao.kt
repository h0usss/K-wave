package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.PurchaseEntity
import com.cdlzrn.kwave.data.model.PurchaseItemData
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity)

    @Query("SELECT * FROM purchase WHERE user_id = :userId")
    fun getPurchasesByUser(userId: Long): Flow<List<PurchaseEntity>>

    @Query("""
        SELECT 
            p.id AS purchaseId,
            pr.id AS productId,
            pr.name AS name,
            pr.price AS price,
            pr.currency AS currency,
            pr.image AS image,
            r.rating AS rating
        FROM purchase p
        INNER JOIN product pr ON p.product_id = pr.id
        LEFT JOIN review r ON (r.product_id = pr.id AND r.author_id = p.user_id)
        WHERE p.user_id = :userId
    """)
    fun getPurchaseItemsByUser(userId: Long): Flow<List<PurchaseItemData>>

    @Query("SELECT * FROM purchase WHERE product_id = :productId")
    fun getPurchasesByProduct(productId: Long): Flow<List<PurchaseEntity>>

    @Query("""
        SELECT COUNT(*) FROM purchase p
        INNER JOIN product pr ON p.product_id = pr.id
        WHERE pr.seller_id = :sellerId
    """)
    fun getDealCountForSeller(sellerId: Long): Flow<Int>
}
