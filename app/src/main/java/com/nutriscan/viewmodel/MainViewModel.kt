package com.nutriscan.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutriscan.data.local.FoodEntryDatabase
import com.nutriscan.data.local.FoodEntryEntity
import com.nutriscan.data.repository.NutritionRepository
import com.nutriscan.data.remote.RetrofitClient
import com.nutriscan.data.local.UserProfileManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NutritionRepository

    val userProfileManager = UserProfileManager(application)

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate

    val allEntries: StateFlow<List<FoodEntryEntity>>
    val totalCount: StateFlow<Int>
    val averageCalories: StateFlow<Double?>
    val maxCalories: StateFlow<Double?>
    val minCalories: StateFlow<Double?>

    private val _waterIntake = MutableStateFlow(userProfileManager.waterIntakeLiters)
    val waterIntake: StateFlow<Float> = _waterIntake

    private val _bodyFat = MutableStateFlow(userProfileManager.bodyFatPercentage)
    val bodyFat: StateFlow<Float> = _bodyFat
    
    private val _bloodPressure = MutableStateFlow(userProfileManager.bloodPressure)
    val bloodPressure: StateFlow<String> = _bloodPressure
    
    private val _muscleMass = MutableStateFlow(userProfileManager.muscleMassKg)
    val muscleMass: StateFlow<Float> = _muscleMass
    
    private val _bloodSugar = MutableStateFlow(userProfileManager.bloodSugar)
    val bloodSugar: StateFlow<Float> = _bloodSugar

    private val _activeCaloriesBurned = MutableStateFlow(userProfileManager.activeCaloriesBurned)
    val activeCaloriesBurned: StateFlow<Float> = _activeCaloriesBurned

    init {
        val dao = FoodEntryDatabase.getDatabase(application).foodEntryDao()
        repository = NutritionRepository(dao, RetrofitClient.api)

        allEntries = repository.getAllEntries()
            .combine(_selectedDate) { entries, dateMillis ->
                entries.filter { entry ->
                    isSameDay(entry.dateMillis, dateMillis)
                }
            }
            .stateIn(
                viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
            )
        totalCount = repository.getTotalCount().stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 0
        )
        averageCalories = repository.getAverageCalories().stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0
        )
        maxCalories = repository.getMaxCalories().stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0
        )
        minCalories = repository.getMinCalories().stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0
        )
    }

    fun addEntry(name: String, calories: Double, protein: Double, carbs: Double, fat: Double = 0.0, mealType: String = "Bữa sáng", imageUrl: String? = null) {
        viewModelScope.launch {
            repository.insertEntry(FoodEntryEntity(name = name, calories = calories, protein = protein, carbs = carbs, fat = fat, mealType = mealType, imageUrl = imageUrl))
        }
    }

    fun updateEntry(entry: FoodEntryEntity) {
        viewModelScope.launch {
            repository.updateEntry(entry)
        }
    }

    fun deleteEntry(entry: FoodEntryEntity) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }
    
    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
    
    fun setSelectedDate(millis: Long) {
        _selectedDate.value = millis
    }

    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun addWater(amount: Float) {
        val newAmount = _waterIntake.value + amount
        _waterIntake.value = newAmount
        userProfileManager.waterIntakeLiters = newAmount
    }

    fun updateBodyFat(value: Float) {
        _bodyFat.value = value
        userProfileManager.bodyFatPercentage = value
    }

    fun updateBloodPressure(value: String) {
        _bloodPressure.value = value
        userProfileManager.bloodPressure = value
    }

    fun updateMuscleMass(value: Float) {
        _muscleMass.value = value
        userProfileManager.muscleMassKg = value
    }

    fun updateBloodSugar(value: Float) {
        _bloodSugar.value = value
        userProfileManager.bloodSugar = value
    }

    fun addActiveCalories(calories: Float) {
        val newCal = _activeCaloriesBurned.value + calories
        _activeCaloriesBurned.value = newCal
        userProfileManager.activeCaloriesBurned = newCal
    }
}
