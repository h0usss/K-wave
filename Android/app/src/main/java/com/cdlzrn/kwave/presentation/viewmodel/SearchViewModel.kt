package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.enums.Gender
import com.cdlzrn.kwave.data.model.ArtistCardItem
import com.cdlzrn.kwave.data.model.SliderConfig
import com.cdlzrn.kwave.data.model.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SearchViewModel : ViewModel() {

    companion object {
        private val PRIORITY_NAMES = setOf("Jacksong Wang", "BTS", "Le Sserafim", "TOMORROW X TOGETHER")
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    private val followedIdsFlow: Flow<Set<Long>> = Graph.authUserIdFlow.flatMapLatest { userId ->
        if (userId == -1L) {
            flowOf(emptySet())
        } else {
            Graph.userRepository.getFollowedUserIds(userId).map { it.toSet() }
        }
    }

    private fun List<UserData>.sortedByPriority(): List<UserData> {
        val (priority, rest) = this.partition { it.name in PRIORITY_NAMES }
        val prioritySorted = priority.sortedBy { it.name }
        val restShuffled = rest.shuffled()
        return prioritySorted + restShuffled
    }

    @RequiresApi(Build.VERSION_CODES.O)
    val sliderConfigs: StateFlow<List<SliderConfig<ArtistCardItem>>> =
        combine(
            Graph.userRepository.getAllArtists(),
            followedIdsFlow,
        ) { artists, followedIds ->
            val filtered = artists.filter { it.id !in followedIds }
            val maleArtists = filtered
                .filter { it.gender == Gender.MALE }
                .sortedByPriority()
                .take(6)
                .map { it.toArtistCardItem() }

            val femaleArtists = filtered
                .filter { it.gender == Gender.FEMALE }
                .sortedByPriority()
                .take(6)
                .map { it.toArtistCardItem() }

            val shownIds = (maleArtists + femaleArtists).map { it.id }.toSet()
            val recommendedArtists = filtered
                .filter { it.id !in shownIds }
                .shuffled()
                .take(6)
                .map { it.toArtistCardItem() }

            listOf(
                SliderConfig(label = "Мужские группы", items = maleArtists, isHaveArrow = true),
                SliderConfig(label = "Женские группы", items = femaleArtists, isHaveArrow = true),
                SliderConfig(label = "Рекомендации", items = recommendedArtists, isHaveArrow = true),
            )
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
}

private fun UserData.toArtistCardItem() = ArtistCardItem(
    id = id,
    name = name,
    avatarUri = avatarUri
)
