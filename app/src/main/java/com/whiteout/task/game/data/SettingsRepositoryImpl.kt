package com.whiteout.task.game.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.whiteout.task.game.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "game_settings")

class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private val highScoreKey = intPreferencesKey("high_score")

    override val highScore: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[highScoreKey] ?: 0
    }

    override suspend fun setHighScore(score: Int) {
        context.dataStore.edit { preferences ->
            val currentHigh = preferences[highScoreKey] ?: 0
            if (score > currentHigh) {
                preferences[highScoreKey] = score
            }
        }
    }
}
