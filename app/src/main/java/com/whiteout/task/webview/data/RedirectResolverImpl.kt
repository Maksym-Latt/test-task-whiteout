package com.whiteout.task.webview.data

import android.content.Context
import com.whiteout.task.R
import com.whiteout.task.main.domain.model.DecisionResult
import com.whiteout.task.webview.domain.repository.RedirectResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class RedirectResolverImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : RedirectResolver {

    override suspend fun resolveRedirect(): DecisionResult {
        val baseUrl = "https://lk.nsq.market/en/tools/testing"

        val finalUrl = baseUrl.takeIf { isValidHttpUrl(it) } ?: run {
            return DecisionResult(
                isLocalAccessGranted = true,
                redirectUrl = null,
                reason = "Remote value is not a valid URL"
            )
        }

        return DecisionResult(
            isLocalAccessGranted = false,
            redirectUrl = finalUrl,
            reason = "Direct Redirect template matches"
        )
    }

    private fun isValidHttpUrl(value: String?): Boolean {
        if (value.isNullOrBlank()) return false
        return value.startsWith("http://") || value.startsWith("https://")
    }
}
