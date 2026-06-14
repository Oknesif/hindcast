package com.oknesif.hindcast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.oknesif.hindcast.core.designsystem.theme.HindcastTheme
import com.oknesif.hindcast.navigation.HindcastNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HindcastTheme {
                HindcastNavHost()
            }
        }
    }
}
