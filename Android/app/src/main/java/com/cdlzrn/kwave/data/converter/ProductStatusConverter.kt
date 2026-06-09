package com.cdlzrn.kwave.data.converter

import androidx.room.TypeConverter
import com.cdlzrn.kwave.data.enums.ProductStatus

open class ProductStatusConverter {
    @TypeConverter
    fun fromProductStatus(status: ProductStatus?): String? = status?.name

    @TypeConverter
    fun toProductStatus(value: String?): ProductStatus? {
        return value?.let { ProductStatus.valueOf(it) }
    }
}
