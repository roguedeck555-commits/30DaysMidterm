package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sudoku_prefs_v2", Context.MODE_PRIVATE)

    fun getUnlockedDay(): Int = prefs.getInt("unlocked_day", 1)
    fun getLastCompletionTime(): Long = prefs.getLong("last_completion_time", 0L)

    fun getCompletedDays(): Set<Int> {
        val list = prefs.getString("completed_days_list", "") ?: ""
        if (list.isEmpty()) return emptySet()
        return list.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun toggleDayCompletion(day: Int) {
        val current = getCompletedDays().toMutableSet()
        if (current.contains(day)) {
            current.remove(day)
        } else {
            current.add(day)
        }
        prefs.edit().putString("completed_days_list", current.joinToString(",")).apply()
    }

    fun unlockNextDay(currentDay: Int) {
        // Automatically mark as completed when unlocked via victory
        val completed = getCompletedDays().toMutableSet()
        completed.add(currentDay)
        
        val currentMax = getUnlockedDay()
        val nextDay = if (currentDay >= currentMax && currentDay < 30) currentDay + 1 else currentMax
        
        prefs.edit()
            .putInt("unlocked_day", nextDay)
            .putLong("last_completion_time", System.currentTimeMillis())
            .putString("completed_days_list", completed.joinToString(","))
            .apply()
    }

    fun skipCooldown() {
        prefs.edit().putLong("last_completion_time", 0L).apply()
    }
}
