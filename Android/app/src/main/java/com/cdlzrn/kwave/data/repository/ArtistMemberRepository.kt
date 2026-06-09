package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.ArtistMemberDao
import com.cdlzrn.kwave.data.model.ArtistMemberData
import kotlinx.coroutines.flow.Flow

class ArtistMemberRepository(
    private val artistMemberDao: ArtistMemberDao
) {
    fun getMembersByArtistId(artistId: Long): Flow<List<ArtistMemberData>> {
        return artistMemberDao.getMembersByArtistId(artistId)
    }
}
