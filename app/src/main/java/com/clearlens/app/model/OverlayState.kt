package com.clearlens.app.model

/**
 * Live runtime status of the ClearLens overlay foreground service.
 */
data class OverlayRuntimeState(
    val isServiceRunning: Boolean = false,
    val isMenuExpanded: Boolean = false,
    val isLiveCaptureActive: Boolean = false
)
