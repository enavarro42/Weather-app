package com.bold.weather_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.bold.weather_app.ui.navigation.WeatherNavHost
import com.bold.weather_app.ui.theme.ToolbarBlue
import com.bold.weather_app.ui.theme.WeatherappTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ToolbarBlue.toArgb()),
        )
        setContent {
            WeatherappTheme {
                WeatherNavHost()
            }
        }
    }
}
