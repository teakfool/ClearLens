package com.clearlens.app.engine

import android.content.Context
import android.provider.Settings
import kotlin.math.abs

/**
 * Applies and safely restores real Android system-wide font scaling (`Settings.System.FONT_SCALE`)
 * so browsers (Chrome, Firefox, Samsung Internet), Messages, Gmail, and all apps actually resize
 * text to match the user's ClearLens reading prescription.
 *
 * Requires standard `WRITE_SETTINGS` permission (`Settings.System.canWrite(context)`).
 * Always snapshots the user's pre-ClearLens system font scale before modifying it and restores
 * it automatically when ClearLens is paused or stopped.
 */
object SystemFontScaleManager {

    private const val PREFS_NAME = "clearlens_system_font_backup"
    private const val KEY_HAS_BACKUP = "has_original_font_scale"
    private const val KEY_ORIGINAL_SCALE = "original_font_scale"

    fun canModifySystemFont(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }

    fun getCurrentSystemFontScale(context: Context): Float {
        return runCatching {
            Settings.System.getFloat(context.contentResolver, Settings.System.FONT_SCALE, 1.0f)
        }.getOrDefault(1.0f)
    }

    /**
     * Applies [targetScale] (`1.00f` to `2.00f`) across Android if `WRITE_SETTINGS` is granted.
     * Returns the resulting active system font scale.
     */
    fun applyFontScale(context: Context, targetScale: Float): Float {
        if (!canModifySystemFont(context)) return getCurrentSystemFontScale(context)

        val clamped = targetScale.coerceIn(0.85f, 2.00f)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Snapshot the user's original system font scale once before ClearLens alters it
        if (!prefs.getBoolean(KEY_HAS_BACKUP, false)) {
            val currentOriginal = getCurrentSystemFontScale(context)
            prefs.edit()
                .putBoolean(KEY_HAS_BACKUP, true)
                .putFloat(KEY_ORIGINAL_SCALE, currentOriginal)
                .apply()
        }

        val current = getCurrentSystemFontScale(context)
        if (abs(current - clamped) >= 0.03f) {
            runCatching {
                Settings.System.putFloat(context.contentResolver, Settings.System.FONT_SCALE, clamped)
            }
        }
        return getCurrentSystemFontScale(context)
    }

    /**
     * Restores the user's original system font scale that was active before ClearLens started.
     */
    fun restoreOriginalFontScale(context: Context): Float {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_HAS_BACKUP, false)) {
            return getCurrentSystemFontScale(context)
        }
        val original = prefs.getFloat(KEY_ORIGINAL_SCALE, 1.0f)
        if (canModifySystemFont(context)) {
            val current = getCurrentSystemFontScale(context)
            if (abs(current - original) >= 0.02f) {
                runCatching {
                    Settings.System.putFloat(context.contentResolver, Settings.System.FONT_SCALE, original)
                }
            }
            prefs.edit().putBoolean(KEY_HAS_BACKUP, false).apply()
        }
        return original
    }
}
