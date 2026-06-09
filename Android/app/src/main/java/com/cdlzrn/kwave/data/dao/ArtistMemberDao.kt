package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.ArtistMemberEntity
import com.cdlzrn.kwave.data.model.ArtistMemberData
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtistMemberDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(members: List<ArtistMemberEntity>): List<Long>

    @Query("""
        SELECT id AS id, artist_id AS artistId, name AS name,
               real_name AS realName, role AS role, birthday AS birthday,
               avatar_uri AS avatarUri
        FROM artist_member WHERE artist_id = :artistId
    """)
    fun getMembersByArtistId(artistId: Long): Flow<List<ArtistMemberData>>
}
