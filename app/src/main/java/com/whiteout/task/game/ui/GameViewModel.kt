package com.whiteout.task.game.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whiteout.task.game.domain.engine.BlockFactory
import com.whiteout.task.game.domain.engine.PhysicsEngine
import com.whiteout.task.game.domain.model.BlockType
import com.whiteout.task.game.domain.model.GameState
import com.whiteout.task.game.domain.usecase.GetHighScoreUseCase
import com.whiteout.task.game.domain.usecase.UpdateHighScoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class GameViewModel @Inject constructor(
    private val getHighScoreUseCase: GetHighScoreUseCase,
    private val updateHighScoreUseCase: UpdateHighScoreUseCase,
    private val blockFactory: BlockFactory,
    private val physicsEngine: PhysicsEngine
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState = _gameState.asStateFlow()

    private var gameLoopJob: Job? = null
    private val frameTime = 16L
    private val maxItems = 6

    init {
        observeHighScore()
    }

    private fun observeHighScore() {
        viewModelScope.launch {
            getHighScoreUseCase().collect { highScore ->
                _gameState.update { state -> state.copy(highScore = highScore) }
            }
        }
    }

    fun startGame() {
        _gameState.update { GameState(highScore = it.highScore) }
        startLoop()
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                if (!_gameState.value.isPaused && !_gameState.value.isGameOver) {
                    tick()
                }
                delay(frameTime)
            }
        }
    }

    private fun tick() {
        val currentItems = _gameState.value.items.toMutableList()

        if (currentItems.size < maxItems && kotlin.random.Random.nextFloat() < 0.03f) {
            currentItems.add(blockFactory.createBlock(currentItems))
        }

        val physicsResult = physicsEngine.update(currentItems)

        if (physicsResult.missedGoodBlock) {
            gameOver()
            return
        }

        _gameState.update { state ->
            state.copy(items = physicsResult.updatedItems)
        }
    }

    fun onItemClicked(itemId: Long) {
        if (_gameState.value.isPaused || _gameState.value.isGameOver) return

        val item = _gameState.value.items.find { it.id == itemId } ?: return
        if (item.isClicked) return

        when (item.type) {
            BlockType.GOOD -> addScore(itemId, points = 1)
            BlockType.RARE -> addScore(itemId, points = 3)
            BlockType.BAD -> gameOver()
        }
    }

    private fun addScore(itemId: Long, points: Int) {
        _gameState.update { state ->
            state.copy(
                score = state.score + points,
                items = state.items.map { if (it.id == itemId) it.copy(isClicked = true) else it })
        }
    }

    fun removeBlock(itemId: Long) {
        _gameState.update { state ->
            state.copy(items = state.items.filterNot { it.id == itemId })
        }
    }

    fun pauseGame() {
        _gameState.update { it.copy(isPaused = true) }
    }

    fun resumeGame() {
        _gameState.update { it.copy(isPaused = false) }
    }

    fun restartGame() {
        startGame()
    }

    private fun gameOver() {
        _gameState.update { it.copy(isGameOver = true) }
        val score = _gameState.value.score
        viewModelScope.launch {
            updateHighScoreUseCase(score)
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
    }
}
