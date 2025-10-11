package com.cdlzrn.kwave.presentation.screen.mainSubScreen.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.domain.model.ChatPreviewItem
import com.cdlzrn.kwave.domain.model.ChatType
import com.cdlzrn.kwave.presentation.asset.getGradientBrush
import com.cdlzrn.kwave.presentation.asset.getGradientTextStyle
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.GochiHandCyrillic
import com.cdlzrn.kwave.presentation.theme.ui.Gray55

@Composable
fun ChatScreen(modifier: Modifier = Modifier) {

    val dialogItems: List<ChatPreviewItem> = listOf(
        ChatPreviewItem(id = 0, image = R.drawable.avatar_0, title = "Тася",
            lastMessage = "Жду твоего ответа!", time = "19:48", unreadCount = 1, type = ChatType.DIALOG),
        ChatPreviewItem(id = 1, image = R.drawable.avatar_1, title = "Продавец",
            lastMessage = "Спасибо за отзыв!", time = "17:34", unreadCount = 0, type = ChatType.DIALOG),
        ChatPreviewItem(id = 2, image = R.drawable.avatar_2, title = "Женя",
            lastMessage = "Я: напиши, когда освободишься...", time = "17:07", unreadCount = 0, type = ChatType.DIALOG),
        ChatPreviewItem(id = 3, image = R.drawable.avatar_3, title = "Yuna",
            lastMessage = "Спокойной ночи~", time = "Вчера", unreadCount = 0, type = ChatType.DIALOG)
    )
    val groupItems: List<ChatPreviewItem> = listOf(
        ChatPreviewItem(id = 4, image = R.drawable.group_0, title = "BTS forever",
            lastMessage = "Tim: как дела у вас, ребят?", time = "14:33", unreadCount = 15, type = ChatType.GROUP),
        ChatPreviewItem(id = 5, image = R.drawable.group_1, title = "Stray Kids: new album",
            lastMessage = "Я: вы уже видели dance практику? Хочу выучить партию Чанбина", time = "19:48", unreadCount = 0, type = ChatType.GROUP)
    )

    var currentContent by rememberSaveable { mutableStateOf(ChatType.DIALOG) }
    val items = remember(key1 = currentContent){
        if (currentContent == ChatType.DIALOG) dialogItems
        else groupItems
    }

    Column(
        modifier = modifier
    ){
        Header()

        SwitchButtons(
            modifier = Modifier.padding(bottom = 31.dp),
            selectedChat = currentContent,
            changeToChat =  { currentContent = ChatType.DIALOG },
            changeToGroup = { currentContent = ChatType.GROUP },
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp)
        ){
            items(items){ item ->
                ChatPreview(
                    modifier = Modifier.padding(bottom = 8.dp),
                    data = item
                )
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
    ){
        Spacer(modifier = Modifier.size(36.dp))

        Text(
            text = "Чаты",
            style = getGradientTextStyle(),
            fontSize = 36.sp,
            fontFamily = GochiHandCyrillic,
            fontWeight = FontWeight.Light
        )

        Image(
            modifier = Modifier,
            painter = painterResource(R.drawable.add_person),
            contentDescription = "Add person"
        )
    }
}

@Composable
fun SwitchButtons(
    modifier: Modifier = Modifier,
    selectedChat: ChatType,
    changeToChat: () -> Unit,
    changeToGroup: () -> Unit
) {
    val selected = TextStyle(
        brush = getGradientBrush(),
        fontSize = 20.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.SemiBold
    )

    val unselected = TextStyle(
        color = Gray55,
        fontSize = 20.sp,
        fontFamily = Gilroy,
        fontWeight = FontWeight.Medium
    )

    Row(
        modifier = modifier.padding(start = 16.dp)
    ){
        Column(
            modifier = Modifier.clickable{ changeToChat() }
        ){
            Text(
                text = "Чаты",
                style = if (selectedChat == ChatType.DIALOG) selected else unselected,
            )
            HorizontalLine(
                modifier = Modifier.width(64.dp),
                isGradient = selectedChat == ChatType.DIALOG
            )
        }
        Column(
            modifier = Modifier.clickable{ changeToGroup() }
        ){
            Text(
                modifier = Modifier.padding(start = 33.dp),
                text = "Обсуждения",
                style = if (selectedChat == ChatType.GROUP) selected else unselected,
            )
            HorizontalLine(
                modifier = Modifier.width(164.dp),
                isGradient = selectedChat == ChatType.GROUP
            )
        }
    }
}

@Composable
private fun HorizontalLine(
    modifier: Modifier = Modifier,
    isGradient: Boolean
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .then(
                if (isGradient) Modifier.background(brush = getGradientBrush())
                else Modifier.background(color = Gray55)
            )
    )
}


@Preview(showBackground = true)
@Composable
private fun Preview() {
    ChatScreen()
}