package com.coresculpt.pro.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coresculpt.pro.data.Workout
import com.coresculpt.pro.data.WorkoutEntity
import com.coresculpt.pro.data.Repository
import org.json.JSONArray
import kotlinx.coroutines.launch
import com.coresculpt.pro.data.toWorkout
import com.coresculpt.pro.data.exercisesJson
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class SharedViewModel(context: Context) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("fit_prefs", Context.MODE_PRIVATE)
    private val repository = Repository(context)

    // Persisted State
    var username = mutableStateOf(prefs.getString("username", "Athlete #142") ?: "Athlete #142")
    var activeProgram = mutableStateOf(prefs.getString("active_program", "Six-Pack Mission") ?: "Six-Pack Mission")

    var caloriesBurned = mutableStateOf(prefs.getInt("calories_burned", 420))
    var activeMinutes = mutableStateOf(prefs.getInt("active_minutes", 38))
    var dayStreak = mutableStateOf(prefs.getInt("day_streak", 12))
    var dailyCalorieTarget = mutableStateOf(prefs.getInt("daily_calorie_target", 600))
    var completedWorkoutsCount = mutableStateOf(prefs.getInt("completed_workouts_count", 3))

    var notificationsEnabled = mutableStateOf(prefs.getBoolean("notifications_enabled", true))
    var audioBeepsEnabled = mutableStateOf(prefs.getBoolean("audio_beeps_enabled", true))

    // Body Fat Trend list of values
    val bodyFatPoints = mutableStateListOf<Float>()

    // Selected Workout for previews and launches
    var selectedWorkout = mutableStateOf<Workout?>(null)

    // Loaded workouts from repository
    val workouts = mutableStateListOf<Workout>()

    // Persisted list of completed workout dates
    val completedWorkoutDates = mutableStateListOf<String>()

    init {
        // Daily reset and streak validation check
        checkAndResetDailyStats()

        // Load body fat points
        val savedPoints = prefs.getString("body_fat_points", null)
        if (savedPoints != null) {
            try {
                val jsonArray = JSONArray(savedPoints)
                for (i in 0 until jsonArray.length()) {
                    bodyFatPoints.add(jsonArray.getDouble(i).toFloat())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (bodyFatPoints.isEmpty()) {
            bodyFatPoints.addAll(listOf(13.2f, 13.0f, 12.8f, 12.5f, 12.4f))
        }

        // Load completed dates
        val savedDates = prefs.getStringSet("completed_workout_dates", null)
        if (savedDates != null) {
            completedWorkoutDates.addAll(savedDates)
        } else {
            // First time: populate based on current dayStreak and completedWorkoutsCount
            val dates = mutableSetOf<String>()
            val today = LocalDate.now()
            
            // 1. Populate streak days
            val streakVal = dayStreak.value
            for (i in 0 until streakVal) {
                dates.add(today.minusDays(i.toLong()).toString())
            }
            
            // 2. Populate some scattered older days to match completedWorkoutsCount
            var remaining = completedWorkoutsCount.value - streakVal
            if (remaining > 0) {
                var daysAgo = streakVal + 1
                while (remaining > 0 && daysAgo < 30) {
                    if (daysAgo % 2 == 0 || daysAgo % 3 == 0) {
                        dates.add(today.minusDays(daysAgo.toLong()).toString())
                        remaining--
                    }
                    daysAgo++
                }
            }
            
            prefs.edit().putStringSet("completed_workout_dates", dates).apply()
            completedWorkoutDates.addAll(dates)
        }

        // Load workouts from Room
        viewModelScope.launch {
            val entities = repository.getAllWorkouts()
            workouts.clear()
            workouts.addAll(entities.map { it.toWorkout() })
        }
    }

    private fun checkAndResetDailyStats() {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val lastActiveDateStr = prefs.getString("last_active_date", null)
        val lastWorkoutDateStr = prefs.getString("last_workout_date", null)

        val editor = prefs.edit()

        // 1. Reset daily stats if it is a new day
        if (lastActiveDateStr != todayStr) {
            if (lastActiveDateStr != null) {
                caloriesBurned.value = 0
                activeMinutes.value = 0
                editor.putInt("calories_burned", 0)
                editor.putInt("active_minutes", 0)
            }
            editor.putString("last_active_date", todayStr)
        }

        // 2. Validate workout streak decay
        if (lastWorkoutDateStr != null) {
            try {
                val lastWorkoutDate = LocalDate.parse(lastWorkoutDateStr)
                val daysBetween = ChronoUnit.DAYS.between(lastWorkoutDate, today)
                if (daysBetween > 1) {
                    dayStreak.value = 0
                    editor.putInt("day_streak", 0)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            // First run migration: if streak already exists, assume they worked out yesterday so they retain it
            if (dayStreak.value > 0) {
                val yesterdayStr = today.minusDays(1).toString()
                editor.putString("last_workout_date", yesterdayStr)
            }
        }

        editor.apply()
    }

    fun updateUsername(newName: String) {
        username.value = newName
        prefs.edit().putString("username", newName).apply()
    }

    fun updateActiveProgram(newProgram: String) {
        activeProgram.value = newProgram
        prefs.edit().putString("active_program", newProgram).apply()
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        notificationsEnabled.value = enabled
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun updateAudioBeepsEnabled(enabled: Boolean) {
        audioBeepsEnabled.value = enabled
        prefs.edit().putBoolean("audio_beeps_enabled", enabled).apply()
    }

    fun updateDailyCalorieTarget(target: Int) {
        dailyCalorieTarget.value = target
        prefs.edit().putInt("daily_calorie_target", target).apply()
    }

    // Log a body fat entry
    fun logBodyFat(value: Float) {
        if (value in 3.0f..40.0f) {
            bodyFatPoints.add(value)
            saveBodyFatPoints()
        }
    }

    private fun saveBodyFatPoints() {
        val jsonArray = JSONArray()
        bodyFatPoints.forEach { jsonArray.put(it.toDouble()) }
        prefs.edit().putString("body_fat_points", jsonArray.toString()).apply()
    }

    // Complete a workout session
    fun completeWorkout(workout: Workout) {
        caloriesBurned.value += workout.calories
        activeMinutes.value += workout.durationMin
        completedWorkoutsCount.value += 1

        val today = LocalDate.now()
        val todayStr = today.toString()
        val lastWorkoutDateStr = prefs.getString("last_workout_date", null)

        if (lastWorkoutDateStr != null) {
            try {
                val lastWorkoutDate = LocalDate.parse(lastWorkoutDateStr)
                val daysBetween = ChronoUnit.DAYS.between(lastWorkoutDate, today)
                if (daysBetween == 1L) {
                    dayStreak.value += 1
                } else if (daysBetween > 1L) {
                    dayStreak.value = 1
                }
                // If daysBetween == 0L, they already worked out today. Streak does not increase or reset.
            } catch (e: Exception) {
                dayStreak.value = 1
            }
        } else {
            dayStreak.value = 1
        }

        // Add today's date to completion dates list and preferences
        val completedDatesSet = prefs.getStringSet("completed_workout_dates", null)?.toMutableSet() ?: mutableSetOf()
        completedDatesSet.add(todayStr)
        if (!completedWorkoutDates.contains(todayStr)) {
            completedWorkoutDates.add(todayStr)
        }

        // Persist aggregated stats
        prefs.edit()
            .putInt("calories_burned", caloriesBurned.value)
            .putInt("active_minutes", activeMinutes.value)
            .putInt("completed_workouts_count", completedWorkoutsCount.value)
            .putInt("day_streak", dayStreak.value)
            .putString("last_workout_date", todayStr)
            .putString("last_active_date", todayStr)
            .putStringSet("completed_workout_dates", completedDatesSet)
            .apply()

        // Store workout log in DB (simple insert)
        viewModelScope.launch {
            val entity = WorkoutEntity(
                id = workout.id,
                title = workout.title,
                description = workout.description,
                durationMin = workout.durationMin,
                level = workout.level,
                calories = workout.calories,
                exercisesJson = workout.exercisesJson(),
                emoji = workout.emoji
            )
            repository.insertWorkout(entity)
        }
    }
}
