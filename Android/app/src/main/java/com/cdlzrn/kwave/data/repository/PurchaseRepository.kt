package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.PurchaseDao
import com.cdlzrn.kwave.data.model.PurchaseItemData
import kotlinx.coroutines.flow.Flow

class PurchaseRepository(
    private val purchaseDao: PurchaseDao
) {
    fun getPurchaseItemsByUser(userId: Long): Flow<List<PurchaseItemData>> {
        return purchaseDao.getPurchaseItemsByUser(userId)
    }

    fun getDealCountForSeller(sellerId: Long): Flow<Int> {
        return purchaseDao.getDealCountForSeller(sellerId)
    }
}
