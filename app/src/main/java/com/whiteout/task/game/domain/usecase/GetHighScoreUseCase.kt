package com.whiteout.task.game.domain.usecase

import com.whiteout.task.game.domain.repository.SettingsRepository
import javax.inject.Inject

class GetHighScoreUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke() = settingsRepository.highScore
}
