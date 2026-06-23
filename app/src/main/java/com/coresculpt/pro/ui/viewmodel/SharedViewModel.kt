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

    init {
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
        // Load workouts from Room
        viewModelScope.launch {
            val entities = repository.getAllWorkouts()
            workouts.clear()
            workouts.addAll(entities.map { it.toWorkout() })
        }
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
        if (completedWorkoutsCount.value % 2 == 0) {
            dayStreak.value += 1
        }
        // Persist aggregated stats
        prefs.edit()
            .putInt("calories_burned", caloriesBurned.value)
            .putInt("active_minutes", activeMinutes.value)
            .putInt("completed_workouts_count", completedWorkoutsCount.value)
            .putInt("day_streak", dayStreak.value)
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
