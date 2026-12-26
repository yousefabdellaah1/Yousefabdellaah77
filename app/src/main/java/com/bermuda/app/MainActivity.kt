package com.bermuda.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.OrientationPreference
import com.bermuda.app.core.theme.BermudaTheme
import com.bermuda.app.ui.navigation.BermudaRoot
import com.bermuda.app.ui.viewmodel.MainViewModel
import com.bermuda.app.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as BermudaApp

        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModelFactory(app.container)
            )
            val settings by viewModel.settings.collectAsState()

            val effectiveAccent = settings.customAccentHex ?: settings.accentPreset.hex
            val layoutDirection = if (settings.language == AppLanguage.ARABIC) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            // Apply Keep Screen On dynamically
            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Apply Immersive Full Screen dynamically
            LaunchedEffect(settings.immersiveFullScreen, settings.minimalClockOnlyMode) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                if (settings.immersiveFullScreen || settings.minimalClockOnlyMode) {
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }

            // Apply Orientation Preference dynamically
            LaunchedEffect(settings.orientationPreference) {
                requestedOrientation = when (settings.orientationPreference) {
                    OrientationPreference.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    OrientationPreference.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    OrientationPreference.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                BermudaTheme(
                    themeMode = settings.themeMode,
                    accentColorHex = effectiveAccent,
                    fontChoice = settings.fontChoice
                ) {
                    BermudaRoot(viewModel = viewModel)
                }
            }
        }
    }
}
