package com.whiteout.task.main.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whiteout.task.main.domain.usecase.ResolveNavigationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SplashNavigationTarget {
    object Initializing : SplashNavigationTarget()
    object ProceedToGame : SplashNavigationTarget()
    data class RedirectToWeb(val url: String) : SplashNavigationTarget()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val resolveNavigationUseCase: ResolveNavigationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashNavigationTarget>(SplashNavigationTarget.Initializing)
    val uiState: StateFlow<SplashNavigationTarget> = _uiState

    init {
        resolveNavigation()
    }

    private fun resolveNavigation() {
        viewModelScope.launch {
            val result = resolveNavigationUseCase()

            _uiState.value = when {
                result.isLocalAccessGranted -> SplashNavigationTarget.ProceedToGame
                !result.redirectUrl.isNullOrBlank() -> SplashNavigationTarget.RedirectToWeb(result.redirectUrl)
                else -> SplashNavigationTarget.ProceedToGame
            }
        }
    }
}
