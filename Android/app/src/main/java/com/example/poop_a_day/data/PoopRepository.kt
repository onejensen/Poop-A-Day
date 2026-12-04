package com.example.poop_a_day.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

data class PoopLog(
    val timestamp: Long = System.currentTimeMillis()
)

class PoopRepository(private val context: Context) {
    private val gson = Gson()
    private val fileName = "poop_logs.json"

    private fun getFile(): File {
        return File(context.filesDir, fileName)
    }

    suspend fun addLog() {
        withContext(Dispatchers.IO) {
            val logs = getLogs().toMutableList()
            logs.add(PoopLog())
            val json = gson.toJson(logs)
            getFile().writeText(json)
        }
    }

    suspend fun getLogs(): List<PoopLog> {
        return withContext(Dispatchers.IO) {
            val file = getFile()
            if (!file.exists()) return@withContext emptyList()
            
            try {
                val json = file.readText()
                val type = object : TypeToken<List<PoopLog>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
