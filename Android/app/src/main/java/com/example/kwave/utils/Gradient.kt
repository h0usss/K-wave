package com.example.kwave.utils

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt

public fun Modifier.gradientBackground(
    colors: List<Color> = listOf(Color(0xFF972FE9), Color(0xFF2FE9DE)),
    angle: Float = 13f,
    distance: Float = 1.5f
) = this.then(
    Modifier.drawBehind {

        val angleRad = angle / 180f * PI

        val x = kotlin.math.cos(angleRad).toFloat()
        val y = kotlin.math.sin(angleRad).toFloat()

        val radius = sqrt(size.width.pow(2) + size.height.pow(2)) / 2f
        val offset = center + Offset(x * radius, y * radius)
        val exactOffset = Offset(
            x = kotlin.math.min(offset.x.coerceAtLeast(0f), size.width),
            y = size.height - kotlin.math.min(offset.y.coerceAtLeast(0f), size.height)
        )

        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset(size.width * distance, size.height * distance) - exactOffset * distance,
                end = exactOffset * distance
            ),
            size = size
        )
    }
)

public fun Modifier.gradientBackgroundv2(
    colors: List<Color> = listOf(Color(0xFF972FE9), Color(0xFF2FE9DE)),
) = this.then(
    Modifier.background(
        brush = Brush.linearGradient(
            colors = colors,
            start = Offset(Offset.Zero.x, Offset.Infinite.y),
            end = Offset(Offset.Infinite.x, Offset.Zero.y)
        )
    )
)