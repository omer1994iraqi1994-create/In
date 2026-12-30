package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ArabicStrings
import com.example.ui.components.EnglishStrings
import com.example.ui.components.LocalAppStrings
import com.example.ui.navigation.RecoveryAppRoot
import com.example.ui.theme.RecoveryAiTheme
import com.example.ui.viewmodel.RecoveryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        val container = (application as RecoveryApp).container

        setContent {
            val viewModel: RecoveryViewModel = viewModel(
                factory = RecoveryViewModel.Factory(
                    application = application,
                    repository = container.recoveryRepository,
                    aiRepository = container.aiRepository,
                    preferences = container.preferences
                )
            )
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val isArabic = prefs.languageCode == "ar"
            val strings = if (isArabic) ArabicStrings else EnglishStrings

            LaunchedEffect(prefs.isDarkTheme) {
                val style = if (prefs.isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.WHITE, Color.WHITE)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                RecoveryAiTheme(
                    darkTheme = prefs.isDarkTheme,
                    isArabic = isArabic
                ) {
                    RecoveryAppRoot(viewModel = viewModel)
                }
            }
        }
    }
}
