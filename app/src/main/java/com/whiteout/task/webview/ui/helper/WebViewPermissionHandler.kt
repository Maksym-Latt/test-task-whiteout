package com.whiteout.task.webview.ui.helper

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.webkit.PermissionRequest
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

internal const val WEB_PERMISSION_REQUEST_CODE = 1001

internal object WebViewPermissionHandler {

    private var pendingRequest: PermissionRequest? = null

    fun handlePermissionRequest(activity: Activity?, request: PermissionRequest?) {
        if (activity == null || request == null) {
            request?.deny()
            return
        }

        val needsCamera = request.resources?.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) == true

        if (!needsCamera) {
            request.grant(request.resources)
            return
        }

        val hasCameraPermission =
            ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED

        if (hasCameraPermission) {
            request.grant(request.resources)
        } else {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.CAMERA),
                WEB_PERMISSION_REQUEST_CODE
            )
            pendingRequest = request
        }
    }

    fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray) {
        if (requestCode != WEB_PERMISSION_REQUEST_CODE) return

        pendingRequest?.let { req ->
            val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
            if (granted) req.grant(req.resources) else req.deny()
        }

        pendingRequest = null
    }
}
