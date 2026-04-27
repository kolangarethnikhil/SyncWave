package com.syncwave.app.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.syncwave.app.ui.navigation.SyncWaveApp
import com.syncwave.app.ui.theme.SyncColors
import com.syncwave.app.ui.theme.SyncWaveTheme

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val MODE_PARTY = "party"
        const val MODE_SILENT_DISCO = "silent_disco"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyncWaveTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SyncColors.Background
                ) {
                    SyncWaveApp()
                }
            }
        }
    }
    // ✅ ADD THIS — fixes the Compose hover event crash
    override fun dispatchGenericMotionEvent(ev: android.view.MotionEvent): Boolean {
        return try {
            super.dispatchGenericMotionEvent(ev)
        } catch (e: IllegalStateException) {
            true // suppress Compose hover bug
        }
    }
}