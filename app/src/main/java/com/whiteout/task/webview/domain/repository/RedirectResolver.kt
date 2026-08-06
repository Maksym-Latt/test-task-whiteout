package com.whiteout.task.webview.domain.repository

import com.whiteout.task.main.domain.model.DecisionResult

interface RedirectResolver {
    suspend fun resolveRedirect(): DecisionResult
}
