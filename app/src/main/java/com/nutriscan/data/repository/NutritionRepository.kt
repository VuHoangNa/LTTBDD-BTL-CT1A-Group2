package com.nutriscan.data.repository

import com.nutriscan.data.local.FoodEntryDao
import com.nutriscan.data.local.FoodEntryEntity
import com.nutriscan.data.remote.OpenFoodFactsApi
import kotlinx.coroutines.flow.Flow

class NutritionRepository(
    private val foodEntryDao: FoodEntryDao,
    private val openFoodFactsApi: OpenFoodFactsApi
) {
    fun getAllEntries(): Flow<List<FoodEntryEntity>> = foodEntryDao.getAllEntries()

    suspend fun insertEntry(entry: FoodEntryEntity) = foodEntryDao.insertEntry(entry)

    suspend fun updateEntry(entry: FoodEntryEntity) = foodEntryDao.updateEntry(entry)

    suspend fun deleteEntry(entry: FoodEntryEntity) = foodEntryDao.deleteEntry(entry)
    
    suspend fun deleteAll() = foodEntryDao.deleteAllEntries()

    suspend fun searchFood(query: String) = openFoodFactsApi.searchProducts(searchTerms = query)

    fun getTotalCount(): Flow<Int> = foodEntryDao.getTotalCount()
    
    fun getAverageCalories(): Flow<Double?> = foodEntryDao.getAverageCalories()
    
    fun getMaxCalories(): Flow<Double?> = foodEntryDao.getMaxCalories()
    
    fun getMinCalories(): Flow<Double?> = foodEntryDao.getMinCalories()
}
