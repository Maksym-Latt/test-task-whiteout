package com.whiteout.task.webview.ui

import android.content.Intent
import android.net.Uri
import android.webkit.ValueCallback
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.whiteout.task.webview.ui.helper.createConfiguredWebView

@Composable
internal fun WebViewHost(
    initialReference: String,
    onExternalFileActionRequest: (Intent, ValueCallback<Array<Uri>>, Uri?) -> Unit
) {
    val systemContext = LocalContext.current
    val clientReference = remember { WebSettings.getDefaultUserAgent(systemContext).replace("; wv", "") }

    val lifecycleOwner = LocalLifecycleOwner.current
    val primaryWebViewState = remember { mutableStateOf<WebView?>(null) }
    val popupWebViewState = remember { mutableStateOf<WebView?>(null) }

    val isFullscreenActive = remember { mutableStateOf(false) }
    var onHideCustomViewAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    BackHandler(enabled = true) {
        when {
            isFullscreenActive.value -> {
                onHideCustomViewAction?.invoke()
            }
            popupWebViewState.value != null -> {
                val popupHub = popupWebViewState.value
                val popupContainerParent = popupHub?.parent as? FrameLayout
                popupContainerParent?.removeView(popupHub)
                popupHub?.destroy()
                popupWebViewState.value = null
            }
            primaryWebViewState.value?.canGoBack() == true -> {
                primaryWebViewState.value?.goBack()
            }
            else -> {}
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            val popupContainer = FrameLayout(systemContext)
            val fullscreenContainer = FrameLayout(systemContext).apply {
                visibility = android.view.View.GONE
            }
            val root = FrameLayout(systemContext)

            val mainWebView = createConfiguredWebView(
                systemContext = systemContext,
                clientReference = clientReference,
                popupContainer = popupContainer,
                fullscreenContainer = fullscreenContainer,
                onFullscreenStateChanged = { active, hideAction ->
                    isFullscreenActive.value = active
                    onHideCustomViewAction = hideAction
                },
                onPopupActivated = { popup -> popupWebViewState.value = popup },
                onPopupCleared = { popup ->
                    popupContainer.removeView(popup)
                    popupWebViewState.value = null
                },
                onExternalFileAction = onExternalFileActionRequest
            )

            primaryWebViewState.value = mainWebView

            root.addView(
                mainWebView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            root.addView(
                popupContainer,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            root.addView(
                fullscreenContainer,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )

            mainWebView.loadUrl(initialReference)

            root
        },
        update = {}
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    primaryWebViewState.value?.onResume()
                    primaryWebViewState.value?.resumeTimers()
                    popupWebViewState.value?.onResume()
                    popupWebViewState.value?.resumeTimers()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    primaryWebViewState.value?.onPause()
                    primaryWebViewState.value?.pauseTimers()
                    popupWebViewState.value?.onPause()
                    popupWebViewState.value?.pauseTimers()
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
