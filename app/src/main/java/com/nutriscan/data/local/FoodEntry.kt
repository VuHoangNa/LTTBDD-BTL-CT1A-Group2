package com.nutriscan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "FoodEntry")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val foodName: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val mealType: String,
    val date: Long
)
