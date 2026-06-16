package com.nutriscan

import android.app.Application
import com.nutriscan.data.local.FoodEntryDatabase
import com.nutriscan.data.remote.RetrofitClient
import com.nutriscan.data.repository.NutritionRepository

class NutriScanApp : Application() {
    
    val database by lazy { FoodEntryDatabase.getDatabase(this) }
    
    val repository by lazy {
        NutritionRepository(
            foodEntryDao = database.foodEntryDao(),
            openFoodFactsApi = RetrofitClient.api
        )
    }
}
