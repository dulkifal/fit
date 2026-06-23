package com.coresculpt.pro.data

data class Exercise(
    val name: String,
    val durationSec: Int,
    val description: String,
    val emoji: String
)

data class Workout(
    val id: String,
    val title: String,
    val description: String,
    val durationMin: Int,
    val level: String, // EASY, MEDIUM, HARD, ADVANCED
    val calories: Int,
    val exercises: List<Exercise>,
    val emoji: String
)

object WorkoutData {
    val workouts = listOf(
        Workout(
            id = "abdominal_foundation",
            title = "Abdominal Foundation",
            description = "A standard core starter targeting deep stability and abdominal wall tone.",
            durationMin = 15,
            level = "MEDIUM",
            calories = 180,
            emoji = "🏋️",
            exercises = listOf(
                Exercise("Forearm Plank", 45, "Keep body straight and core tight, resting on elbows.", "🧘"),
                Exercise("Crunches", 30, "Lying down, curl chest towards knees using abdominal muscles.", "💪"),
                Exercise("Hanging Leg Raises", 30, "Hanging on bar, raise legs straight out to 90 degrees.", "🧗"),
                Exercise("Russian Twists", 30, "Sitting, twist torso side-to-side holding feet off floor.", "🔄"),
                Exercise("Forearm Plank", 45, "Hold static plank position to finish the set.", "🧘")
            )
        ),
        Workout(
            id = "dawn_activation",
            title = "Dawn Activation",
            description = "Start your day with low-intensity activation movements to mobilize the pelvis and core.",
            durationMin = 12,
            level = "EASY",
            calories = 100,
            emoji = "🌅",
            exercises = listOf(
                Exercise("Cat-Cow Stretch", 30, "Mobilize the spine by arching and rounding back slowly.", "🐈"),
                Exercise("Bird-Dog", 30, "Extend opposite arm and leg while maintaining straight spine.", "🐕"),
                Exercise("Glute Bridge", 30, "Lift hips up, squeezing glutes at the top.", "🌉"),
                Exercise("Plank Hold", 30, "Standard forearm plank to wake up core stabilizers.", "🧘")
            )
        ),
        Workout(
            id = "fasted_core_flow",
            title = "Fasted Core Flow",
            description = "An intense fasted cardio/core session focusing on endurance and rotational movement.",
            durationMin = 15,
            level = "MEDIUM",
            calories = 140,
            emoji = "☀️",
            exercises = listOf(
                Exercise("Mountain Climbers", 30, "In pushup position, drive knees to chest rapidly.", "🏃"),
                Exercise("Bicycle Crunches", 30, "Twist elbow to opposite knee in bicycle motion.", "🚲"),
                Exercise("Side Plank Left", 30, "Hold side plank resting on left arm.", "🧘"),
                Exercise("Side Plank Right", 30, "Hold side plank resting on right arm.", "🧘")
            )
        ),
        Workout(
            id = "hypertrophy_crush",
            title = "Hypertrophy Crush",
            description = "An advanced high-load core program designed to drive ab hypertrophy and muscle definition.",
            durationMin = 25,
            level = "ADVANCED",
            calories = 450,
            emoji = "🔥",
            exercises = listOf(
                Exercise("Weighted Leg Raises", 45, "Perform leg raises with resistance around ankles.", "🧗"),
                Exercise("Ab Wheel Rollouts", 45, "Roll out slowly, keeping core braced, then pull back.", "🛞"),
                Exercise("V-Ups", 30, "Simultaneously lift torso and legs to touch toes at peak.", "📐"),
                Exercise("Flutter Kicks", 30, "Keep legs low and kick rapidly in scissor motion.", "✂️")
            )
        ),
        Workout(
            id = "fast_burn",
            title = "Fast Burn",
            description = "Short, high-intensity intervals designed to burn fat and spike heart rate quickly.",
            durationMin = 8,
            level = "MEDIUM",
            calories = 120,
            emoji = "⚡",
            exercises = listOf(
                Exercise("High Knees", 30, "Run in place driving knees up high to chest.", "🏃"),
                Exercise("Mountain Climbers", 30, "High-tempo knee drives in pushup position.", "🧗"),
                Exercise("Plank Jacks", 30, "Jump feet out and in while holding forearm plank.", "🧘"),
                Exercise("Russian Twists", 30, "Torso twist side-to-side at rapid pace.", "🔄")
            )
        ),
        Workout(
            id = "push_up_sculpt",
            title = "Push-Up Sculpt",
            description = "An upper-body home chest and arms routine requiring zero equipment.",
            durationMin = 12,
            level = "MEDIUM",
            calories = 150,
            emoji = "💪",
            exercises = listOf(
                Exercise("Standard Push Ups", 30, "Lower chest to the floor keeping body straight.", "💪"),
                Exercise("Wide Push Ups", 30, "Place hands wider than shoulders to target chest.", "💪"),
                Exercise("Diamond Push Ups", 30, "Form diamond with hands to target triceps.", "💪"),
                Exercise("Decline Push Ups", 30, "Elevate feet on couch or chair to target upper chest.", "💪")
            )
        ),
        Workout(
            id = "leg_shredder",
            title = "Leg Shredder",
            description = "High-efficiency home leg workout targeting glutes, quads, and hamstrings.",
            durationMin = 15,
            level = "MEDIUM",
            calories = 180,
            emoji = "🦵",
            exercises = listOf(
                Exercise("Bodyweight Squats", 30, "Lower hips until thighs are parallel to ground.", "🦵"),
                Exercise("Reverse Lunges", 30, "Step back, lowering hips until knee is near floor.", "🦵"),
                Exercise("Glute Bridge", 30, "Lift hips up, squeezing glutes at the top.", "🌉"),
                Exercise("Jump Squats", 30, "Explode upwards from a squat position into a jump.", "🦵")
            )
        ),
        Workout(
            id = "full_body_burn",
            title = "Full Body Burn",
            description = "High-intensity full body intervals to burn fat and build cardiovascular endurance.",
            durationMin = 16,
            level = "HARD",
            calories = 220,
            emoji = "🔥",
            exercises = listOf(
                Exercise("Jumping Jacks", 30, "Jump legs wide and extend arms overhead.", "✨"),
                Exercise("Burpees", 30, "Squat, drop to pushup, tuck legs, and jump up.", "💥"),
                Exercise("High Knees", 30, "Run in place driving knees up high.", "🏃"),
                Exercise("Mountain Climbers", 30, "High-tempo knee drives in pushup position.", "🧗")
            )
        )
    )
}
