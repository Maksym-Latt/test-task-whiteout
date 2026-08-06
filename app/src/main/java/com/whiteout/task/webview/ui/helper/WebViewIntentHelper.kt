package com.whiteout.task.webview.ui.helper

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient

internal object WebViewIntentHelper {

    fun createCaptureIntent(context: android.content.Context): Pair<Intent?, Uri?> {
        return try {
            val dir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
                ?: context.cacheDir
            val imageFile = java.io.File.createTempFile("capture_", ".jpg", dir)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(android.provider.MediaStore.EXTRA_OUTPUT, uri)
            }
            intent to uri
        } catch (_: Exception) {
            null to null
        }
    }

    fun createFilePickerIntent(fileChooserParams: WebChromeClient.FileChooserParams?): Intent {
        val mimeTypes = fileChooserParams
            ?.acceptTypes
            ?.filter { it.isNotBlank() }
            ?.toTypedArray()

        return Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeTypes?.firstOrNull() ?: "*/*"
            if (!mimeTypes.isNullOrEmpty()) {
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
    }
}
