package com.calcpro.calculator

import android.app.Application

/**
 * Custom Application class.
 *
 * Registered in AndroidManifest.xml via android:name=".CalcProApplication".
 * Used for any app-wide initialization that must run before any Activity starts.
 *
 * Note: AdMob is initialized inside MainActivity.onCreate() using
 * MobileAds.initialize() to avoid blocking the main thread at startup.
 * Room database uses a lazy singleton via CalculatorDatabase.getDatabase(context).
 */
class CalcProApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // App-wide init goes here if needed in the future.
        // e.g., crash reporting (Firebase Crashlytics), analytics, etc.
    }
}
