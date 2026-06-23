package com.coresculpt.pro.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.coresculpt.pro.data.Exercise
import com.coresculpt.pro.data.Workout
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "workout_table")
@TypeConverters(WorkoutConverters::class)
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val durationMin: Int,
    val level: String,
    val calories: Int,
    val exercisesJson: String,
    val emoji: String
)

class WorkoutConverters {
    @TypeConverter
    fun fromExercises(exercises: List<Exercise>): String {
        val jsonArray = JSONArray()
        exercises.forEach { ex ->
            val obj = JSONObject()
            obj.put("name", ex.name)
            obj.put("durationSec", ex.durationSec)
            obj.put("description", ex.description)
            obj.put("emoji", ex.emoji)
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    @TypeConverter
    fun toExercises(json: String): List<Exercise> {
        val jsonArray = JSONArray(json)
        val list = mutableListOf<Exercise>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                Exercise(
                    name = obj.getString("name"),
                    durationSec = obj.getInt("durationSec"),
                    description = obj.getString("description"),
                    emoji = obj.getString("emoji")
                )
            )
        }
        return list
    }
}
