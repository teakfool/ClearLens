package com.clearlens.app.model

/**
 * Live runtime status of ClearLens v2.0 full-screen overlay and scroll-Rx sync.
 */
data class OverlayRuntimeState(
    val isServiceRunning: Boolean = false,
    val isDrawerExpanded: Boolean = false,
    val isScrollTuneModeActive: Boolean = false,
    val isAccessibilityScrollConnected: Boolean = false,
    val dynamicScrollBoost: Float = 0f,
    val lastHudMessage: String = "",
    val lastHudTimestampMs: Long = 0L
)
