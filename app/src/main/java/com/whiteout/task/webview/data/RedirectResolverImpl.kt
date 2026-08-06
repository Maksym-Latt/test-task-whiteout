package com.whiteout.task.webview.data

import android.content.Context
import com.whiteout.task.R
import com.whiteout.task.core.util.XorDecryptor
import com.whiteout.task.main.domain.model.DecisionResult
import com.whiteout.task.webview.domain.repository.RedirectResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class RedirectResolverImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : RedirectResolver {

    override suspend fun resolveRedirect(): DecisionResult {
        val encryptedUrl = context.getString(R.string.cfg_v)
        val key = context.getString(R.string.cfg_k)
        val baseUrl = XorDecryptor.decrypt(encryptedUrl, key)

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
