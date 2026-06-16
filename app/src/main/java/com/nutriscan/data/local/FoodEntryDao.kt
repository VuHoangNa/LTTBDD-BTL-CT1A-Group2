package com.nutriscan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {
    @Query("SELECT * FROM food_entries ORDER BY dateMillis DESC")
    fun getAllEntries(): Flow<List<FoodEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: FoodEntryEntity)

    @Update
    suspend fun updateEntry(entry: FoodEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: FoodEntryEntity)
    
    @Query("DELETE FROM food_entries")
    suspend fun deleteAllEntries()

    @Query("SELECT COUNT(*) FROM food_entries")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT AVG(calories) FROM food_entries")
    fun getAverageCalories(): Flow<Double?>

    @Query("SELECT MAX(calories) FROM food_entries")
    fun getMaxCalories(): Flow<Double?>

    @Query("SELECT MIN(calories) FROM food_entries")
    fun getMinCalories(): Flow<Double?>
}
