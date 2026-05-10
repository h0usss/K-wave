package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph
import com.cdlzrn.kwave.data.model.ChatPreviewItem
import com.cdlzrn.kwave.data.model.ChatType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class AllChatsViewModel : ViewModel() {
    private val messageDao = Graph.db.messageDao()
    private val userDao = Graph.db.userDao()
    private val currentUserId = Graph.authUserIdLong

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatPreviews: StateFlow<List<ChatPreviewItem>> = messageDao.getAllMessagesForUser(currentUserId)
        .flatMapLatest { allMessages ->
            val latestMessagesPerUser = allMessages.groupBy { 
                if (it.senderId == currentUserId) it.receiverId else it.senderId 
            }.mapValues { it.value.first() }

            if (latestMessagesPerUser.isEmpty()) {
                return@flatMapLatest flowOf(emptyList<ChatPreviewItem>())
            }

            val flows = latestMessagesPerUser.map { (otherUserId, lastMsg) ->
                userDao.getUserDataById(otherUserId).map { userData ->
                    ChatPreviewItem(
                        id = otherUserId,
                        image = userData?.avatar ?: com.cdlzrn.kwave.R.drawable.new_user,
                        title = userData?.name ?: "Unknown",
                        lastMessage = if (lastMsg.senderId == currentUserId) "Вы: ${lastMsg.text}" else lastMsg.text,
                        time = lastMsg.timestamp.format(timeFormatter),
                        unreadCount = 0,
                        type = if (userData?.isGroup == true) ChatType.GROUP else ChatType.DIALOG
                    )
                }
            }

            combine(flows) { it.toList() }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
