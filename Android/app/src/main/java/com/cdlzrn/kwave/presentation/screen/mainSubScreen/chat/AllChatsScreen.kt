package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.model.ChatType
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black5
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.GochiHandCyrillic
import com.cdlzrn.kwave.presentation.viewmodel.AllChatsViewModel
import kotlinx.coroutines.launch

private val tabItems = listOf(
    ChatType.ALL,
    ChatType.DIALOG,
    ChatType.GROUP,
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AllChatsScreen(
    modifier: Modifier = Modifier,
    onChatClick: (Long) -> Unit = {},
    viewModel: AllChatsViewModel = viewModel<AllChatsViewModel>()
) {
    val chatPreviews by viewModel.chatPreviews.collectAsStateWithLifecycle()

    val dialogItems = chatPreviews.filter { it.type == ChatType.DIALOG }
    val groupItems = chatPreviews.filter { it.type == ChatType.GROUP }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabItems.size }
    )
    val coroutineScope = rememberCoroutineScope()

    val currentContent = tabItems[pagerState.currentPage]
    
    val countUnreadAll = chatPreviews.count { it.unreadCount > 0 }
    val countUnreadDialog = dialogItems.count { it.unreadCount > 0 }
    val countUnreadGroup = groupItems.count { it.unreadCount > 0 }

    Column(
        modifier = modifier
    ) {
        Header()

        SwitchButtons(
            modifier = Modifier.padding(bottom = 16.dp),
            selectedChat = currentContent,
            changeToAll = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(tabItems.indexOf(ChatType.ALL))
                }
            },
            changeToDialog = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(tabItems.indexOf(ChatType.DIALOG))
                }
            },
            changeToGroup = {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(tabItems.indexOf(ChatType.GROUP))
                }
            },
            countAll = countUnreadAll,
            countDialog = countUnreadDialog,
            countGroup = countUnreadGroup
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->

            val chatType = tabItems[pageIndex]
            val items = when (chatType) {
                ChatType.DIALOG -> dialogItems
                ChatType.GROUP -> groupItems
                else -> chatPreviews
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                    ChatPreview(
                        modifier = Modifier.padding(bottom = 8.dp),
                        data = item,
                        onClick = { id -> onChatClick(id) }
                    )
                    if (index != items.lastIndex)
                        HorizontalDivider(
                            modifier = Modifier.padding(bottom = 16.dp, end = 18.dp),
                            thickness = 1.dp,
                            color = Black10
                        )
                }
            }
        }
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 20.dp, bottom = 30.dp, start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.size(36.dp))

        Text(
            text = "Чаты",
            color = Black80,
            fontSize = 36.sp,
            fontFamily = GochiHandCyrillic,
            fontWeight = FontWeight.Light
        )

        Image(
            modifier = Modifier,
            painter = painterResource(R.drawable.notificate_black),
            contentDescription = "Notificate black"
        )
    }
}

@Composable
fun SwitchButtons(
    modifier: Modifier = Modifier,
    selectedChat: ChatType,
    countAll: Int = 1,
    countDialog: Int = 1,
    countGroup: Int = 1,
    changeToAll: () -> Unit,
    changeToDialog: () -> Unit,
    changeToGroup: () -> Unit
) {
    val textStyle = TextStyle(
        color = Black80,
        fontSize = 14.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.Medium
    )

    Row(
        modifier = modifier.padding(start = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable { changeToAll() }
                .then(
                    if (selectedChat == ChatType.ALL)
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Black5)
                    else
                        Modifier
                )
                .padding(8.dp)
            ,
        ) {
            Text(
                modifier = Modifier.padding(end = 8.dp),
                text = "Все",
                style = textStyle
            )
            if (countAll != 0)
                NotificationsCount(
                    count = countAll,
                    isActive = selectedChat == ChatType.ALL
                )
        }

        Row(
            modifier = Modifier
                .padding(start = 8.dp)
                .clickable { changeToDialog() }
                .then(
                    if (selectedChat == ChatType.DIALOG)
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Black5)
                    else
                        Modifier
                )
                .padding(8.dp)
            ,
        ) {
            Text(
                modifier = Modifier.padding(end = 8.dp),
                text = "Личные",
                style = textStyle
            )
            if (countDialog != 0)
                NotificationsCount(
                    count = countDialog,
                    isActive = selectedChat == ChatType.DIALOG
                )

        }

        Row(
            modifier = Modifier
                .padding(start = 8.dp)
                .clickable { changeToGroup() }
                .then(
                    if (selectedChat == ChatType.GROUP)
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Black5)
                    else
                        Modifier
                )
                .padding(8.dp)
            ,
        ) {
            Text(
                modifier = Modifier.padding(end = 8.dp),
                text = "Обсуждения",
                style = textStyle
            )
            if (countGroup != 0)
                NotificationsCount(
                    count = countGroup,
                    isActive = selectedChat == ChatType.GROUP
                )

        }

    }
}
