package com.homecon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.navigation.compose.rememberNavController
import com.homecon.app.ui.navigation.AdaptiveNavigationScaffold
import com.homecon.app.ui.navigation.HomEconNavHost
import com.homecon.app.ui.theme.HomEconTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomEconTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                val navController = rememberNavController()
                AdaptiveNavigationScaffold(
                    navController = navController,
                    widthSizeClass = windowSizeClass.widthSizeClass,
                ) { isExpandedPane ->
                    HomEconNavHost(
                        navController = navController,
                        isExpandedScreen = isExpandedPane,
                    )
                }
            }
        }
    }
}
