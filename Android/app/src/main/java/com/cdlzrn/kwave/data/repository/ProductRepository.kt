package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.ProductDao
import com.cdlzrn.kwave.data.entity.ProductEntity
import com.cdlzrn.kwave.data.enums.ProductStatus
import com.cdlzrn.kwave.data.mapper.toProductData
import com.cdlzrn.kwave.data.model.ProductData
import com.cdlzrn.kwave.data.model.ProductForShopData
import com.cdlzrn.kwave.data.model.ProductInCartData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val productDao: ProductDao
) {

    suspend fun insert(product: ProductEntity): Long {
        val ids = productDao.insertAll(listOf(product))
        return ids.firstOrNull() ?: -1L
    }

    suspend fun update(product: ProductEntity) {
        productDao.update(product)
    }

    suspend fun updateStatus(productId: Long, status: ProductStatus) {
        productDao.updateStatus(productId, status)
    }

    suspend fun delete(productId: Long) {
        productDao.deleteProduct(productId)
    }

    fun getAllProductsForShop(): Flow<List<ProductForShopData>>{
        return productDao.getAllProductsForShop()
    }

    fun getProductsForShopByUser(userId: Long): Flow<List<ProductForShopData>>{
        return productDao.getProductsForShopByUser(userId)
    }

    fun getActiveProductsForShopByUser(userId: Long): Flow<List<ProductForShopData>>{
        return productDao.getActiveProductsForShopByUser(userId)
    }

    fun getAllProductDataInCartByUser(userId: Long): Flow<List<ProductInCartData>> {
        return productDao.getAllProductDataInCartByUser(userId)
    }

    fun getRandomProduct(count: Int): Flow<List<ProductData>> {
        return productDao.getRandomProducts(count).map { flowList ->
            flowList.map{ entity -> toProductData(entity) }
        }
    }

    fun getProductById(productId: Long): Flow<ProductData> {
        return productDao.getProductById(productId)
    }

    fun getAllSelectedProductByUserId(userId: Long): Flow<List<ProductInCartData>>{
        return productDao.getAllSelectedProductByUserId(userId)
    }

}