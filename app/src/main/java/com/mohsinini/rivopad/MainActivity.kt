package com.mohsinini.rivopad

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mohsinini.rivopad.ui.navigation.RivoNavHost
import com.mohsinini.rivopad.ui.theme.RivoPadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)
        val appContainer = (application as RivoPadApp).container
        setContent {
            RivoPadTheme {
                RivoNavHost(appContainer = appContainer)
            }
        }
    }
}
