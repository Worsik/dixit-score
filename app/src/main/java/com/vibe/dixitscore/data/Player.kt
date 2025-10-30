package com.vibe.dixitscore.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

data class Player(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val color: Color,
    val score: Int = 0,
    val isStoryteller: Boolean = false,
    val isNextStoryteller: Boolean = false,
    val turnOrder: Int = 0
)
