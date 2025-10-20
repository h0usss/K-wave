package com.cdlzrn.kwave.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cdlzrn.kwave.data.converter.CommentTargetConverter
import com.cdlzrn.kwave.data.converter.CurrencyConverter
import com.cdlzrn.kwave.data.converter.LocalDateConverter
import com.cdlzrn.kwave.data.converter.LocalDateTimeConverter
import com.cdlzrn.kwave.data.dao.UserDao
import com.cdlzrn.kwave.data.entity.CommentEntity
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.entity.ProductEntity
import com.cdlzrn.kwave.data.entity.UserEntity

@TypeConverters( value = [LocalDateTimeConverter::class, LocalDateConverter::class, CommentTargetConverter::class, CurrencyConverter::class] )
@Database(
    entities = [UserEntity::class, PostEntity::class, ProductEntity::class, CommentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDataBase: RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object{
        @Volatile
        var INSTANCE: AppDataBase? = null
        fun getDataBase(context: Context): AppDataBase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context = context,
                    klass = AppDataBase::class.java,
                    name = "kwave_db"
                )
                .fallbackToDestructiveMigration(true)
                .build()

                INSTANCE = instance
                return instance
            }
        }
    }
}