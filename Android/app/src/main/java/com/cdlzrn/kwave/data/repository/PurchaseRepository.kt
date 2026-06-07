package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.PurchaseDao
import com.cdlzrn.kwave.data.entity.PurchaseEntity
import com.cdlzrn.kwave.data.model.PurchaseItemData
import kotlinx.coroutines.flow.Flow

class PurchaseRepository(
    private val purchaseDao: PurchaseDao
) {
    suspend fun insertPurchase(purchase: PurchaseEntity) {
        purchaseDao.insertPurchase(purchase)
    }

    fun getPurchasesByUser(userId: Long): Flow<List<PurchaseEntity>> {
        return purchaseDao.getPurchasesByUser(userId)
    }

    fun getPurchaseItemsByUser(userId: Long): Flow<List<PurchaseItemData>> {
        return purchaseDao.getPurchaseItemsByUser(userId)
    }

    fun getPurchasesByProduct(productId: Long): Flow<List<PurchaseEntity>> {
        return purchaseDao.getPurchasesByProduct(productId)
    }

    fun getDealCountForSeller(sellerId: Long): Flow<Int> {
        return purchaseDao.getDealCountForSeller(sellerId)
    }
}
