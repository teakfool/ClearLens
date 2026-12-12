package com.clearlens.app.model

/**
 * Live runtime status of ClearLens v3.0 overlay, system font scaling, and hardware GPU magnification.
 */
data class OverlayRuntimeState(
    val isServiceRunning: Boolean = false,
    val isDrawerExpanded: Boolean = false,
    val isScrollTuneModeActive: Boolean = false,
    val isAccessibilityScrollConnected: Boolean = false,
    val isHardwareZoomActive: Boolean = false,
    val appliedSystemFontScale: Float = 1.0f,
    val dynamicScrollBoost: Float = 0f,
    val lastHudMessage: String = "",
    val lastHudTimestampMs: Long = 0L
)
