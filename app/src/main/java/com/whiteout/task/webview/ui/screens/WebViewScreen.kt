package com.whiteout.task.webview.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.net.Uri
import android.webkit.ValueCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.whiteout.task.webview.ui.WebViewHost
import com.whiteout.task.webview.ui.WebViewViewModel

@Composable
fun WebViewScreen(
    viewModel: WebViewViewModel = hiltViewModel()
) {
    val pendingFileActionCallback = remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    val pendingCaptureResource = remember { mutableStateOf<Uri?>(null) }

    val externalFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = pendingFileActionCallback.value
        val captureUri = pendingCaptureResource.value
        val data = result.data
        val resultSuccessful = result.resultCode == Activity.RESULT_OK
        val batchFileSelection = data?.clipData
        val singleFileSelection = data?.data

        val uris: Array<Uri>? = when {
            !resultSuccessful -> null
            batchFileSelection != null -> {
                (0 until batchFileSelection.itemCount).mapNotNull { index ->
                    batchFileSelection.getItemAt(index).uri
                }.toTypedArray()
            }
            singleFileSelection != null -> arrayOf(singleFileSelection)
            captureUri != null -> arrayOf(captureUri)
            else -> null
        }

        callback?.onReceiveValue(uris)
        pendingFileActionCallback.value = null
        pendingCaptureResource.value = null
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
        ) {
            WebViewHost(
                initialReference = viewModel.decodedUrl,
                onExternalFileActionRequest = { intent, fileCallback, captureUri ->
                    pendingFileActionCallback.value = fileCallback
                    pendingCaptureResource.value = captureUri
                    externalFileLauncher.launch(intent)
                }
            )
        }
    }
}
