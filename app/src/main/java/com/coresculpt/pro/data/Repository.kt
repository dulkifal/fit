package com.coresculpt.pro.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Repository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val workoutDao = db.workoutDao()

    // ----- Workouts -----
    suspend fun getAllWorkouts(): List<WorkoutEntity> = withContext(Dispatchers.IO) {
        workoutDao.getAllWorkouts()
    }

    suspend fun getWorkoutById(id: String): WorkoutEntity? = withContext(Dispatchers.IO) {
        workoutDao.getWorkoutById(id)
    }

    suspend fun insertWorkouts(workouts: List<WorkoutEntity>) = withContext(Dispatchers.IO) {
        workoutDao.insertWorkouts(workouts)
    }

    suspend fun insertWorkout(workout: WorkoutEntity) = withContext(Dispatchers.IO) {
        workoutDao.insertWorkout(workout)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        workoutDao.clearAll()
    }
}
