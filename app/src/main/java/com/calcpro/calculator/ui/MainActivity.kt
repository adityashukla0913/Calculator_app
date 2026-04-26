package com.calcpro.calculator.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.calcpro.calculator.ui.components.BannerAd
import com.calcpro.calculator.ui.screens.CalculatorScreen
import com.calcpro.calculator.ui.theme.CalcProTheme
import com.google.android.gms.ads.MobileAds

/**
 * MainActivity — single-activity architecture.
 *
 * Responsibilities:
 * 1. Install the Splash Screen (Android 12+ native splash)
 * 2. Enable edge-to-edge rendering
 * 3. Initialize AdMob SDK
 * 4. Set the Compose content
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called BEFORE super.onCreate() for proper splash animation
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Draw behind system bars (status bar + navigation bar)
        enableEdgeToEdge()

        // Initialize AdMob — do this once at app startup
        // This is non-blocking; ads load lazily when BannerAd composable enters composition
        MobileAds.initialize(this) { initStatus ->
            // Optional: log adapter statuses for debugging
            // initStatus.adapterStatusMap.forEach { (adapter, status) ->
            //     Log.d("AdMob", "Adapter: $adapter, Status: ${status.initializationState}")
            // }
        }

        setContent {
            CalcProTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Main layout: calculator fills screen, banner ad at the very bottom
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Calculator UI takes all available space
                        CalculatorScreen(
                            modifier = Modifier.weight(1f)
                        )

                        // AdMob banner at the bottom — remove this if you don't want ads
                        BannerAd(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        }
    }
}
