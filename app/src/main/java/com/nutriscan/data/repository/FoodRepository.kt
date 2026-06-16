package com.nutriscan.data.repository

import com.nutriscan.data.local.FoodEntryDao
import com.nutriscan.data.local.FoodEntryEntity
import kotlinx.coroutines.flow.Flow

class FoodRepository(private val foodEntryDao: FoodEntryDao) {

    val allEntries: Flow<List<FoodEntryEntity>> = foodEntryDao.getAllEntries()
    val totalCount: Flow<Int> = foodEntryDao.getTotalCount()
    val averageCalories: Flow<Double?> = foodEntryDao.getAverageCalories()
    val maxCalories: Flow<Double?> = foodEntryDao.getMaxCalories()
    val minCalories: Flow<Double?> = foodEntryDao.getMinCalories()

    suspend fun insert(entry: FoodEntryEntity) {
        foodEntryDao.insertEntry(entry)
    }

    suspend fun update(entry: FoodEntryEntity) {
        foodEntryDao.updateEntry(entry)
    }

    suspend fun delete(entry: FoodEntryEntity) {
        foodEntryDao.deleteEntry(entry)
    }
    
    suspend fun deleteAll() {
        foodEntryDao.deleteAllEntries()
    }
}
