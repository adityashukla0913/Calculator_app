package com.calcpro.calculator.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ─────────────────────────────────────────────
// DataStore Extension
// ─────────────────────────────────────────────

/** DataStore instance - one per app */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calc_settings")

// ─────────────────────────────────────────────
// PREFERENCES MANAGER
// ─────────────────────────────────────────────

/**
 * Manages user preferences using Jetpack DataStore.
 * Preferences survive app restarts.
 */
class PreferencesManager(private val context: Context) {

    companion object {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    }

    /** Observe sound setting as a Flow */
    val isSoundEnabled: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[SOUND_ENABLED] ?: true }

    /** Observe vibration setting as a Flow */
    val isVibrationEnabled: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[VIBRATION_ENABLED] ?: true }

    /** Toggle sound on/off */
    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[SOUND_ENABLED] = enabled }
    }

    /** Toggle vibration on/off */
    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[VIBRATION_ENABLED] = enabled }
    }
}

// ─────────────────────────────────────────────
// HAPTIC FEEDBACK MANAGER
// ─────────────────────────────────────────────

/**
 * Provides haptic (vibration) feedback for button presses.
 * Uses the modern VibrationEffect API with fallback for older devices.
 */
class HapticFeedbackManager(context: Context) {

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    /**
     * Light tap feedback for number buttons (~20ms)
     */
    fun lightTap() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(20)
        }
    }

    /**
     * Medium tap feedback for operator buttons (~35ms)
     */
    fun mediumTap() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(35, 180)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(35)
        }
    }

    /**
     * Strong tap feedback for equals button (~50ms)
     */
    fun heavyTap() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    /**
     * Error feedback - double buzz
     */
    fun errorBuzz() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0, 100, 100, 100)
            val amplitudes = intArrayOf(0, 255, 0, 255)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 100, 100, 100), -1)
        }
    }
}

// ─────────────────────────────────────────────
// CLIPBOARD HELPER
// ─────────────────────────────────────────────

/**
 * Helper to copy text to system clipboard.
 */
object ClipboardHelper {
    fun copyToClipboard(context: Context, text: String, label: String = "Result") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
    }
}
