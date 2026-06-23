package com.coresculpt.pro.data

// Convert a Room entity to the app's Workout model
fun WorkoutEntity.toWorkout(): Workout {
    val converter = WorkoutConverters()
    return Workout(
        id = this.id,
        title = this.title,
        description = this.description,
        durationMin = this.durationMin,
        level = this.level,
        calories = this.calories,
        exercises = converter.toExercises(this.exercisesJson),
        emoji = this.emoji
    )
}

// Convert a Workout model to JSON string for persistence
fun Workout.exercisesJson(): String {
    val converter = WorkoutConverters()
    return converter.fromExercises(this.exercises)
}
