package com.whiteout.task.game.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val highScore: Flow<Int>
    suspend fun setHighScore(score: Int)
}
