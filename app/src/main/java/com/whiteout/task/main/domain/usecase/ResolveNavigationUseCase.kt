package com.whiteout.task.main.domain.usecase

import com.whiteout.task.main.domain.model.DecisionResult
import com.whiteout.task.webview.domain.repository.RedirectResolver
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlin.random.Random

class ResolveNavigationUseCase @Inject constructor(
    private val redirectResolver: RedirectResolver
) {

    suspend operator fun invoke(): DecisionResult {
        val showWeb = Random.nextBoolean()

        return if (showWeb) {
            redirectResolver.resolveRedirect()
        } else {
            delay(1000L)
            DecisionResult(
                isLocalAccessGranted = true,
                redirectUrl = null,
                reason = "Random choice selected game"
            )
        }
    }
}
