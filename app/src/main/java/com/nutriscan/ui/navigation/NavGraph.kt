package com.nutriscan.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nutriscan.viewmodel.MainViewModel
import com.nutriscan.ui.screens.*

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
    addFoodViewModel: com.nutriscan.viewmodel.AddFoodViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        
        composable("add?mealType={mealType}") { backStackEntry ->
            val mealType = backStackEntry.arguments?.getString("mealType") ?: "Bữa sáng"
            AddEditFoodScreen(navController = navController, viewModel = viewModel, addFoodViewModel = addFoodViewModel, foodId = null, defaultMealType = mealType)
        }
        
        composable("edit/{foodId}") { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString("foodId")?.toIntOrNull()
            AddEditFoodScreen(navController = navController, viewModel = viewModel, addFoodViewModel = addFoodViewModel, foodId = foodId, defaultMealType = "Bữa sáng")
        }
        
        composable("detail/{foodId}") { backStackEntry ->
            val foodId = backStackEntry.arguments?.getString("foodId")?.toIntOrNull()
            DetailScreen(navController = navController, viewModel = viewModel, foodId = foodId)
        }
        
        composable("statistics") {
            StatisticsScreen(navController = navController, viewModel = viewModel)
        }
        
        composable("profile") {
            ProfileScreen(navController = navController, viewModel = viewModel)
        }
        
        composable("settings") {
            SettingsScreen(navController = navController, viewModel = viewModel)
        }
    }
}
