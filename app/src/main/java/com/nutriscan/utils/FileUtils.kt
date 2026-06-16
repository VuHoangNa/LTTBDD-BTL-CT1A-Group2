package com.nutriscan.utils

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nutriscan.data.local.FoodEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

object FileUtils {
    suspend fun exportDataToJson(context: Context, uri: Uri, data: List<FoodEntryEntity>): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val jsonString = Gson().toJson(data)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(jsonString.toByteArray())
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun importDataFromJson(context: Context, uri: Uri): List<FoodEntryEntity>? {
        return withContext(Dispatchers.IO) {
            try {
                val stringBuilder = java.lang.StringBuilder()
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream)).use { reader ->
                        var line: String? = reader.readLine()
                        while (line != null) {
                            stringBuilder.append(line)
                            line = reader.readLine()
                        }
                    }
                }
                val listType = object : TypeToken<List<FoodEntryEntity>>() {}.type
                Gson().fromJson<List<FoodEntryEntity>>(stringBuilder.toString(), listType)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
