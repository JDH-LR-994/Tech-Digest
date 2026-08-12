package com.likhodievskii.techdigest.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.likhodievskii.techdigest.presentation.screen.digest.DigestScreen
import com.likhodievskii.techdigest.presentation.ui.theme.TechDigestTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            TechDigestTheme {
                DigestScreen()
            }
        }
    }
}

