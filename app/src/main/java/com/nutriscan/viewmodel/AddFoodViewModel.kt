package com.nutriscan.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutriscan.data.local.FoodEntryDatabase
import com.nutriscan.data.remote.OffProduct
import com.nutriscan.data.remote.RetrofitClient
import com.nutriscan.data.repository.NutritionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddFoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NutritionRepository
    
    private val _searchResults = MutableStateFlow<List<OffProduct>>(emptyList())
    val searchResults: StateFlow<List<OffProduct>> = _searchResults
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        val dao = FoodEntryDatabase.getDatabase(application).foodEntryDao()
        repository = NutritionRepository(dao, RetrofitClient.api)
    }

    fun searchFood(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.searchFood(query)
                _searchResults.value = response.products
            } catch (e: Exception) {
                e.printStackTrace()
                _searchResults.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
