package com.cdlzrn.kwave.presentation.asset.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.presentation.theme.ui.Gilroy
import com.cdlzrn.kwave.presentation.theme.ui.Purple

@Composable
fun VoiceMessage(
    modifier: Modifier = Modifier,
    amplitudes: List<Float> = emptyList(),
    durationSeconds: Int = 0,
    isPlaying: Boolean = false,
    progress: Float = 0f,
    isMine: Boolean = false,
    onPlayClick: () -> Unit = {}
) {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val timeText = String.format("%d:%02d", minutes, seconds)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Bottom
    ) {
        if (isMine) {
            PlayPauseButton(
                isPlaying = isPlaying,
                onPlayClick = onPlayClick,
                modifier = Modifier.align(Alignment.CenterVertically)
            )

            Spacer(modifier = Modifier.width(12.dp))

            WaveformDisplay(
                modifier = Modifier.padding(bottom = 2.dp).weight(1f),
                amplitudes = amplitudes,
                progress = progress,
                isMine = true
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = timeText,
                fontSize = 13.sp,
                fontFamily = Gilroy,
                color = Color.White.copy(alpha = 0.9f),
                
            )
        } else {
            Text(
                text = timeText,
                fontSize = 13.sp,
                fontFamily = Gilroy,
                color = Color.Gray,
            )

            Spacer(modifier = Modifier.width(12.dp))

            WaveformDisplay(
                modifier = Modifier.padding(bottom = 2.dp).weight(1f),
                amplitudes = amplitudes,
                progress = progress,
                isMine = false
            )

            Spacer(modifier = Modifier.width(12.dp))

            PlayPauseButton(
                isPlaying = isPlaying,
                onPlayClick = onPlayClick,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

@Composable
private fun PlayPauseButton(
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .clickable { onPlayClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = if (isPlaying) R.drawable.stop_audio else R.drawable.play),
            contentDescription = null
        )
    }
}

@Composable
private fun WaveformDisplay(
    modifier: Modifier = Modifier,
    amplitudes: List<Float>,
    progress: Float,
    isMine: Boolean
) {
    BoxWithConstraints(
        modifier = modifier.height(32.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        val barWidth = 4.dp
        val gapWidth = 2.dp
        val availableWidth = maxWidth
        val barCount = (availableWidth.value / (barWidth.value + gapWidth.value)).toInt().coerceAtLeast(1)

        val displayAmplitudes = remember(amplitudes, barCount) {
            if (amplitudes.isEmpty()) {
                List(barCount) { 0.2f }
            } else {
                val step = amplitudes.size.toFloat() / barCount
                List(barCount) { i -> amplitudes.getOrElse((i * step).toInt()) { 0.1f } }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gapWidth, Alignment.Start),
            verticalAlignment = Alignment.Bottom
        ) {
            displayAmplitudes.forEachIndexed { index, amp ->
                val barProgress = (index + 1).toFloat() / displayAmplitudes.size
                val isActive = barProgress <= progress
                
                Box(
                    modifier = Modifier
                        .width(barWidth)
                        .height((4f + amp * 28f).dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isMine && isActive -> Color.White
                                isMine -> Color.White.copy(alpha = 0.3f)
                                isActive -> Purple
                                else -> Color.LightGray
                            }
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewMine() {
    VoiceMessage(
        durationSeconds = 20,
        isMine = true,
        isPlaying = true,
        progress = 0.5f
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewOther() {
    VoiceMessage(
        durationSeconds = 45,
        isMine = false,
        isPlaying = false,
        progress = 0f
    )
}
