package com.whiteout.task.main.domain.model

data class DecisionResult(
    val isLocalAccessGranted: Boolean,
    val redirectUrl: String?,
    val reason: String? = null
)
