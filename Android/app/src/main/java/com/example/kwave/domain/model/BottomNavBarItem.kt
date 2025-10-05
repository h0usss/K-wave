package com.example.kwave.domain.model

import androidx.compose.ui.graphics.painter.Painter

class BottomNavBarItem(
    val label: String,
    val route: String,
    val imageSelected: Painter,
    val imageUnselected: Painter,
)