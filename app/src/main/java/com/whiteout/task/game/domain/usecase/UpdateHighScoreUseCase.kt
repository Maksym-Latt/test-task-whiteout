package com.whiteout.task.game.domain.usecase

import com.whiteout.task.game.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateHighScoreUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(score: Int) {
        settingsRepository.setHighScore(score)
    }
}
