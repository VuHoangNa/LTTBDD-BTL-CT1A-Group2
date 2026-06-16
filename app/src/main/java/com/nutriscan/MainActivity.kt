package com.nutriscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.nutriscan.ui.navigation.NavGraph
import com.nutriscan.ui.theme.NutriScanTheme
import com.nutriscan.utils.LifecycleLogger
import com.nutriscan.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val addFoodViewModel: com.nutriscan.viewmodel.AddFoodViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LifecycleLogger.logOnCreate(localClassName)
        setContent {
            NutriScanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController, viewModel = mainViewModel, addFoodViewModel = addFoodViewModel)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        LifecycleLogger.logOnStart(localClassName)
    }

    override fun onResume() {
        super.onResume()
        LifecycleLogger.logOnResume(localClassName)
    }

    override fun onPause() {
        super.onPause()
        LifecycleLogger.logOnPause(localClassName)
    }

    override fun onStop() {
        super.onStop()
        LifecycleLogger.logOnStop(localClassName)
    }

    override fun onDestroy() {
        super.onDestroy()
        LifecycleLogger.logOnDestroy(localClassName)
    }
}