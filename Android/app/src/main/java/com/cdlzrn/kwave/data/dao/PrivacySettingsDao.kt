package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.PrivacySettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrivacySettingsDao {

    @Query("SELECT * FROM privacy_settings WHERE user_id = :userId")
    fun getByUserId(userId: Long): Flow<PrivacySettingsEntity?>

    @Query("SELECT * FROM privacy_settings WHERE user_id = :userId")
    suspend fun getByUserIdOnce(userId: Long): PrivacySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: PrivacySettingsEntity)
}
