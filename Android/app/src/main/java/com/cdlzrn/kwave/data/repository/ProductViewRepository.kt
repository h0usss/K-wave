package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.ProductViewDao
import com.cdlzrn.kwave.data.entity.ProductViewEntity
import com.cdlzrn.kwave.data.model.ProductViewStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar

class ProductViewRepository(
    private val productViewDao: ProductViewDao
) {
    suspend fun recordView(productId: Long, userId: Long) {
        if (userId == -1L) return
        productViewDao.insertView(
            ProductViewEntity(
                productId = productId,
                userId = userId,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun getViewStats(productId: Long): Flow<ProductViewStats> {
        return combine(
            productViewDao.getUniqueViewCount(productId),
            productViewDao.getUniqueViewCountSince(productId, todayStartMillis())
        ) { total, today ->
            ProductViewStats(totalViews = total, todayViews = today)
        }
    }

    private fun todayStartMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
