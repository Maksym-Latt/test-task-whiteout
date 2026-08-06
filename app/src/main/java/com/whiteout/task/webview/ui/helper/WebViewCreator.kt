package com.whiteout.task.webview.ui.helper

import android.R
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Message
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout

fun createConfiguredWebView(
    systemContext: Context,
    clientReference: String,
    popupContainer: FrameLayout,
    fullscreenContainer: FrameLayout,
    onFullscreenStateChanged: (Boolean, (() -> Unit)?) -> Unit,
    onPopupActivated: (WebView) -> Unit,
    onPopupCleared: (WebView) -> Unit,
    onExternalFileAction: (Intent, ValueCallback<Array<Uri>>, Uri?) -> Unit,
): WebView {
    val hubNode = WebView(systemContext)

    configureCookies(hubNode)
    configureSettings(hubNode, clientReference)

    hubNode.webViewClient = buildWebViewClient()
    hubNode.webChromeClient = buildWebChromeClient(
        systemContext, clientReference, popupContainer,
        fullscreenContainer, onFullscreenStateChanged,
        onPopupActivated, onPopupCleared, onExternalFileAction
    )

    return hubNode
}

private fun configureCookies(webView: WebView) {
    android.webkit.CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webView, true)
        flush()
    }
}

private fun configureSettings(webView: WebView, clientReference: String) {
    with(webView.settings) {
        javaScriptEnabled = true
        javaScriptCanOpenWindowsAutomatically = true
        domStorageEnabled = true
        allowFileAccess = true
        allowContentAccess = true
        mediaPlaybackRequiresUserGesture = false
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        useWideViewPort = true
        loadWithOverviewMode = true
        userAgentString = clientReference
    }
}

private fun buildWebViewClient() = object : WebViewClient() {

    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?
    ): Boolean {
        val targetUri = request?.url ?: return false
        return handleUrlOverride(view, targetUri)
    }

    @Suppress("OverridingDeprecatedMember")
    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        val targetUri = url?.let { Uri.parse(it) } ?: return false
        return handleUrlOverride(view, targetUri)
    }

    private fun handleUrlOverride(view: WebView?, targetUri: Uri): Boolean {
        if (view?.tag == "popup") return false
        val url = targetUri.toString()
        val scheme = targetUri.scheme?.lowercase().orEmpty()

        if (scheme.isNotBlank() && scheme != "http" && scheme != "https") {
            val context = view?.context ?: return false
            return try {
                val intent = if (url.startsWith("intent://")) {
                    Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                } else {
                    Intent(Intent.ACTION_VIEW, targetUri)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                val fallback = try {
                    Intent.parseUri(url, Intent.URI_INTENT_SCHEME).getStringExtra("browser_fallback_url")
                } catch (_: Exception) { null }
                if (fallback != null) {
                    view?.loadUrl(fallback)
                    true
                } else false
            }
        }
        return false
    }
}

private fun buildWebChromeClient(
    systemContext: Context,
    clientReference: String,
    popupContainer: FrameLayout,
    fullscreenContainer: FrameLayout,
    onFullscreenStateChanged: (Boolean, (() -> Unit)?) -> Unit,
    onPopupActivated: (WebView) -> Unit,
    onPopupCleared: (WebView) -> Unit,
    onExternalFileAction: (Intent, ValueCallback<Array<Uri>>, Uri?) -> Unit,
) = object : WebChromeClient() {

    private var customView: android.view.View? = null
    private var customViewCallback: CustomViewCallback? = null

    override fun onShowCustomView(view: android.view.View?, callback: CustomViewCallback?) {
        if (customView != null) {
            onHideCustomView()
            return
        }
        customView = view
        customViewCallback = callback

        fullscreenContainer.addView(
            view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        fullscreenContainer.visibility = android.view.View.VISIBLE
        onFullscreenStateChanged(true) { onHideCustomView() }
    }

    override fun onHideCustomView() {
        val view = customView ?: return
        fullscreenContainer.removeView(view)
        fullscreenContainer.visibility = android.view.View.GONE
        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null
        onFullscreenStateChanged(false, null)
    }

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?
    ): Boolean {
        val popupWebView = createConfiguredWebView(
            systemContext, clientReference,
            popupContainer, fullscreenContainer, onFullscreenStateChanged,
            onPopupActivated, onPopupCleared, onExternalFileAction,
        ).apply { tag = "popup" }

        popupContainer.addView(
            popupWebView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        onPopupActivated(popupWebView)

        val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
        transport.webView = popupWebView
        resultMsg.sendToTarget()
        return true
    }

    override fun onCloseWindow(window: WebView?) {
        window?.let {
            popupContainer.removeView(it)
            onPopupCleared(it)
            it.destroy()
        }
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        WebViewPermissionHandler.handlePermissionRequest(systemContext as? Activity, request)
    }

    override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
        AlertDialog.Builder(systemContext)
            .setMessage(message)
            .setPositiveButton(R.string.ok) { _, _ -> result?.confirm() }
            .setOnCancelListener { result?.cancel() }
            .show()
        return true
    }

    override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
        AlertDialog.Builder(systemContext)
            .setMessage(message)
            .setPositiveButton(R.string.ok) { _, _ -> result?.confirm() }
            .setNegativeButton(R.string.cancel) { _, _ -> result?.cancel() }
            .setOnCancelListener { result?.cancel() }
            .show()
        return true
    }

    override fun onJsPrompt(
        view: WebView?, url: String?,
        message: String?, defaultValue: String?,
        result: JsPromptResult?
    ): Boolean {
        val input = EditText(systemContext).apply { setText(defaultValue.orEmpty()) }
        AlertDialog.Builder(systemContext)
            .setMessage(message)
            .setView(input)
            .setPositiveButton(R.string.ok) { _, _ -> result?.confirm(input.text.toString()) }
            .setNegativeButton(R.string.cancel) { _, _ -> result?.cancel() }
            .show()
        return true
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        val (captureIntent, captureUri) = WebViewIntentHelper.createCaptureIntent(systemContext)

        val chooser = Intent(Intent.ACTION_CHOOSER).apply {
            putExtra(Intent.EXTRA_INTENT, WebViewIntentHelper.createFilePickerIntent(fileChooserParams))
            putExtra(Intent.EXTRA_TITLE, "Select or capture file")
            captureIntent?.let { putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(it)) }
        }

        return if (filePathCallback != null) {
            onExternalFileAction(chooser, filePathCallback, captureUri)
            true
        } else false
    }
}
