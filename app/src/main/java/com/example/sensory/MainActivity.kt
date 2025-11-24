package com.example.sensory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.sensory.ui.theme.SensoryTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sensory.ui.SensorScreens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            SensoryTheme {
                val navController = rememberNavController()
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                ) {
                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") { SensorScreens.MainScreen(navController) }
                        composable("accelerometer") { SensorScreens.AccelerometerScreen(navController) }
                        composable("compass") { SensorScreens.CompassScreen(navController) }
                        composable("light") { SensorScreens.LightSensorScreen(navController) }
                    }
                }
            }
        }
    }
}
