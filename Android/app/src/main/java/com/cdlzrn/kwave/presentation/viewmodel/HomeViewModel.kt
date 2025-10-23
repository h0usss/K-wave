package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.UserData
import com.cdlzrn.kwave.data.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@RequiresApi(Build.VERSION_CODES.O)
class HomeViewModel(
    private val userRepository: UserRepository = Graph.userRepository
): ViewModel() {

    @RequiresApi(Build.VERSION_CODES.O)
    fun getAllFollowed(userId: Long): Flow<List<UserData>> {
        return userRepository.getAllArtistsByUser(userId = userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val finalArtistItemsFlow: Flow<List<ArtistCardItem>> =
        getAllFollowed(authUserIdLong)
            .map { artistsList ->
                var mappedList = artistsList.map { artist ->
                    ArtistCardItem(
                        id = artist.id,
                        name = artist.name,
                        imageResId = artist.avatar
                    )
                }.toMutableList()
                val size = mappedList.size

                mappedList.add(ArtistCardItem(name = "plus"))

                repeat(2 - size) {
                    mappedList.add(ArtistCardItem())
                }
                mappedList.toList()
            }

}