package com.whiteout.task.game.domain.model

data class GameState(
    val score: Int = 0,
    val highScore: Int = 0,
    val items: List<BlockItem> = emptyList(),
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false
)
