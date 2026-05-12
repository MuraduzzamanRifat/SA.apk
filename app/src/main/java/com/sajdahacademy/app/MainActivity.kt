package com.sajdahacademy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sajdahacademy.app.ui.SajdahApp as SajdahAppUi
import com.sajdahacademy.app.ui.theme.SajdahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Keep the system splash up until the Supabase Auth plugin has
        // finished restoring (or failing to restore) the persisted
        // session — the root composable observes that and routes to the
        // login screen or the dashboard with no intermediate flash.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var keepSplash = true
        splash.setKeepOnScreenCondition { keepSplash }

        setContent {
            SajdahTheme {
                SajdahAppUi(onReady = { keepSplash = false })
            }
        }
    }
}
