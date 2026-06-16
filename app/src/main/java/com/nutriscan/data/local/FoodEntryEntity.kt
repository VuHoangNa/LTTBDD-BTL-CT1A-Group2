package com.nutriscan.data.local

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "food_entries")
@Parcelize
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double = 0.0,
    val mealType: String = "Bữa sáng", // "Bữa sáng", "Bữa trưa", "Bữa tối", "Bữa phụ"
    val imageUrl: String? = null,
    val dateMillis: Long = System.currentTimeMillis()
) : Parcelable
