package com.nutriscan.data.local

import android.content.Context
import android.content.SharedPreferences

class UserProfileManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_profile", Context.MODE_PRIVATE)

    var name: String
        get() = prefs.getString("name", "Người dùng") ?: "Người dùng"
        set(value) = prefs.edit().putString("name", value).apply()

    var gender: String
        get() = prefs.getString("gender", "Nam") ?: "Nam"
        set(value) = prefs.edit().putString("gender", value).apply()

    var age: Int
        get() = prefs.getInt("age", 20)
        set(value) = prefs.edit().putInt("age", value).apply()

    var heightCm: Float
        get() = prefs.getFloat("heightCm", 170f)
        set(value) = prefs.edit().putFloat("heightCm", value).apply()

    var currentWeightKg: Float
        get() = prefs.getFloat("currentWeightKg", 70f)
        set(value) = prefs.edit().putFloat("currentWeightKg", value).apply()

    var targetWeightKg: Float
        get() = prefs.getFloat("targetWeightKg", 65f)
        set(value) = prefs.edit().putFloat("targetWeightKg", value).apply()

    var dailyStepGoal: Int
        get() = prefs.getInt("dailyStepGoal", 10000)
        set(value) = prefs.edit().putInt("dailyStepGoal", value).apply()

    var stepsToday: Int
        get() = prefs.getInt("stepsToday", 2000)
        set(value) = prefs.edit().putInt("stepsToday", value).apply()

    // Base calorie goal based on simple calculation, could be overridden manually
    var manualCalorieGoal: Float
        get() = prefs.getFloat("manualCalorieGoal", 0f)
        set(value) = prefs.edit().putFloat("manualCalorieGoal", value).apply()

    fun getDailyCalorieGoal(): Float {
        if (manualCalorieGoal > 0) return manualCalorieGoal
        // Simple BMR + Activity logic
        val bmr = if (gender == "Nam") {
            88.362f + (13.397f * currentWeightKg) + (4.799f * heightCm) - (5.677f * age)
        } else {
            447.593f + (9.247f * currentWeightKg) + (3.098f * heightCm) - (4.330f * age)
        }
        return bmr * 1.2f // Sedentary multiplier
    }

    fun getBmi(): Float {
        if (heightCm <= 0) return 0f
        val heightM = heightCm / 100f
        return currentWeightKg / (heightM * heightM)
    }

    var breakfastGoal: Int
        get() = prefs.getInt("breakfastGoal", 725)
        set(value) = prefs.edit().putInt("breakfastGoal", value).apply()

    var lunchGoal: Int
        get() = prefs.getInt("lunchGoal", 966)
        set(value) = prefs.edit().putInt("lunchGoal", value).apply()

    var dinnerGoal: Int
        get() = prefs.getInt("dinnerGoal", 604)
        set(value) = prefs.edit().putInt("dinnerGoal", value).apply()

    var snackGoal: Int
        get() = prefs.getInt("snackGoal", 121)
        set(value) = prefs.edit().putInt("snackGoal", value).apply()

    var waterIntakeLiters: Float
        get() = prefs.getFloat("waterIntakeLiters", 0f)
        set(value) = prefs.edit().putFloat("waterIntakeLiters", value).apply()

    var bodyFatPercentage: Float
        get() = prefs.getFloat("bodyFatPercentage", 15f)
        set(value) = prefs.edit().putFloat("bodyFatPercentage", value).apply()

    var bloodPressure: String
        get() = prefs.getString("bloodPressure", "120/80") ?: "120/80"
        set(value) = prefs.edit().putString("bloodPressure", value).apply()

    var muscleMassKg: Float
        get() = prefs.getFloat("muscleMassKg", 30f)
        set(value) = prefs.edit().putFloat("muscleMassKg", value).apply()

    var bloodSugar: Float
        get() = prefs.getFloat("bloodSugar", 5.5f)
        set(value) = prefs.edit().putFloat("bloodSugar", value).apply()

    var activeCaloriesBurned: Float
        get() = prefs.getFloat("activeCaloriesBurned", 0f)
        set(value) = prefs.edit().putFloat("activeCaloriesBurned", value).apply()
}
