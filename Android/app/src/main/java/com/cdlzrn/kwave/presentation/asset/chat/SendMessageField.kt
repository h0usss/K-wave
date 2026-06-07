package com.cdlzrn.kwave.presentation.asset.chat

import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Black10
import com.cdlzrn.kwave.presentation.theme.ui.Black50
import com.cdlzrn.kwave.presentation.theme.ui.Black80
import com.cdlzrn.kwave.presentation.theme.ui.Inter
import com.cdlzrn.kwave.presentation.theme.ui.Purple
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun SendMessageField(
    modifier: Modifier = Modifier,
    placeHolder: String = "Send a message…",
    state: TextFieldState = remember { TextFieldState("") },
    attachments: List<Uri> = emptyList(),
    isRecording: Boolean = false,
    amplitude: Float = 0f,
    onRemoveAttachment: (Uri) -> Unit = {},
    onAttachmentClick: () -> Unit = {},
    onClickEnter: (String) -> Unit = {},
    onStartRecording: () -> Unit = {},
    onStopRecording: () -> Unit = {}
) {
    val hasContent = state.text.isNotEmpty() || attachments.isNotEmpty()

    Column(modifier = modifier) {
        if (attachments.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(attachments) { uri ->
                    Box(modifier = Modifier.size(44.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Black10, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.file)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .background(White, CircleShape)
                                .border(1.dp, Black10, CircleShape)
                                .clickable { onRemoveAttachment(uri) }
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.close_gray),
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, if (isRecording) Purple else Black10, RoundedCornerShape(12.dp))
                .background(White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (isRecording) {
                        VoiceRecordingUI(amplitude = amplitude)
                    } else {
                        if (state.text.isEmpty()) {
                            Text(
                                text = placeHolder,
                                fontSize = 15.sp,
                                fontFamily = Inter,
                                color = Black50,
                            )
                        }
                        BasicTextField(
                            state = state,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Default),
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                fontFamily = Inter,
                                color = Black80
                            ),
                            cursorBrush = SolidColor(Purple)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Image(
                        painter = painterResource(id = R.drawable.papperclip),
                        contentDescription = null,
                        modifier = Modifier.clickable { onAttachmentClick() }
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .then(
                                if (!hasContent || isRecording) {
                                    Modifier.pointerInput(Unit) {
                                        forEachGesture {
                                            awaitPointerEventScope {
                                                awaitFirstDown()
                                                onStartRecording()
                                                waitForUpOrCancellation()
                                                onStopRecording()
                                            }
                                        }
                                    }
                                } else {
                                    Modifier.clickable {
                                        onClickEnter(state.text.toString())
                                        state.clearText()
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (!hasContent || isRecording) R.drawable.mic else R.drawable.send_32_black
                            ),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceRecordingUI(amplitude: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(20) { index ->
            key(index) {
                val weight = remember { 0.2f + (1.0f - abs(index - 10) / 10f) * 0.8f }
                val multiplier = remember { Random.nextFloat() * 0.4f + 0.8f }
                val ampFactor = kotlin.math.sqrt(amplitude.toDouble()).toFloat()
                val targetHeight = 4f + (ampFactor * 80f * weight * multiplier)
                
                val animatedHeight by animateFloatAsState(
                    targetValue = targetHeight.coerceIn(4f, 32f),
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = ""
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .width(3.dp)
                        .height(animatedHeight.dp)
                        .clip(CircleShape)
                        .background(Purple)
                )
            }
        }
    }
}
