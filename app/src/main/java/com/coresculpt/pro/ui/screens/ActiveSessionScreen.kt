package com.coresculpt.pro.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.TextButton
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coresculpt.pro.data.WorkoutData
import com.coresculpt.pro.ui.components.ProgressRing
import com.coresculpt.pro.ui.viewmodel.SharedViewModel
import kotlinx.coroutines.delay

@Composable
fun ActiveSessionScreen(
    viewModel: SharedViewModel,
    onFinishWorkout: () -> Unit
) {
    // Determine the active workout or default
    val activeWorkout = viewModel.selectedWorkout.value ?: WorkoutData.workouts.first()
    val exercises = activeWorkout.exercises

    // Stateful loop logic variables
    var currentExerciseIndex by remember { mutableStateOf(0) }
    var secondsRemaining by remember { mutableStateOf(if (exercises.isNotEmpty()) exercises[0].durationSec else 30) }
    var isRest by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    val currentExercise = if (exercises.isNotEmpty() && currentExerciseIndex < exercises.size) {
        exercises[currentExerciseIndex]
    } else {
        null
    }

    val totalDuration = if (isRest) 10f else (currentExercise?.durationSec?.toFloat() ?: 30f)
    val progressFraction = (secondsRemaining.toFloat() / totalDuration).coerceIn(0f, 1f)

    val onSkipToNext = {
        if (!isCompleted && exercises.isNotEmpty()) {
            if (isRest) {
                val nextIndex = currentExerciseIndex + 1
                if (nextIndex < exercises.size) {
                    isRest = false
                    currentExerciseIndex = nextIndex
                    secondsRemaining = exercises[nextIndex].durationSec
                }
            } else {
                if (currentExerciseIndex < exercises.size - 1) {
                    isRest = true
                    secondsRemaining = 10
                } else {
                    isCompleted = true
                }
            }
        }
    }

    val toneGenerator = remember {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            toneGenerator?.release()
        }
    }

    LaunchedEffect(secondsRemaining, isPaused, isRest, isCompleted) {
        if (!isPaused && !isCompleted && viewModel.audioBeepsEnabled.value && toneGenerator != null) {
            if (secondsRemaining in 1..3) {
                try {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } else if (secondsRemaining == 0) {
                try {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 300)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }



    // Pulse animation for status dot
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Sequence loop executor
    LaunchedEffect(isPaused, isRest, currentExerciseIndex, isCompleted, activeWorkout) {
        while (!isPaused && !isCompleted && secondsRemaining > 0) {
            delay(1000)
            secondsRemaining--
        }
        if (secondsRemaining == 0 && !isCompleted) {
            if (!isRest) {
                // Exercise complete -> Rest transition
                if (currentExerciseIndex < exercises.size - 1) {
                    isRest = true
                    secondsRemaining = 10 // 10s rest between exercises
                } else {
                    // All exercises complete
                    isCompleted = true
                }
            } else {
                // Rest complete -> Next exercise transition
                isRest = false
                currentExerciseIndex++
                secondsRemaining = exercises[currentExerciseIndex].durationSec
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCompleted) {
            // Workout Summary view
            Spacer(modifier = Modifier.height(64.dp))
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🏆", fontSize = 56.sp)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Workout Complete!",
                style = MaterialTheme.typography.displayLarge,
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Congratulations! You finished the\n${activeWorkout.title} routine.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Metrics summary card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔥", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activeWorkout.calories} kcal",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Burned",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "⏱️", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activeWorkout.durationMin} mins",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Duration",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save and return buttons
            Button(
                onClick = {
                    viewModel.completeWorkout(activeWorkout)
                    onFinishWorkout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(99.dp)
            ) {
                Text(
                    text = "SAVE & FINISH",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

        } else {
            // Exercise / Rest Runner view
            Spacer(modifier = Modifier.height(16.dp))

            // Active exercise chip status
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(99.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .alpha(if (isPaused) 0.5f else dotAlpha)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRest) "REST PERIOD" else "EXERCISE ${currentExerciseIndex + 1} OF ${exercises.size}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title Header (Current Exercise or Rest)
            Text(
                text = if (isRest) "Rest & Recover" else (currentExercise?.name ?: "Plank"),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Visual Graphic card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val context = LocalContext.current
                    val exerciseImageName = remember(currentExercise, isRest) {
                        if (isRest || currentExercise == null) null
                        else "ex_" + currentExercise.name.lowercase().replace(" ", "_").replace("-", "_")
                    }
                    val imageResId = remember(exerciseImageName) {
                        if (exerciseImageName == null) 0
                        else context.resources.getIdentifier(exerciseImageName, "drawable", context.packageName)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageResId != 0) {
                            Image(
                                painter = painterResource(id = imageResId),
                                contentDescription = currentExercise?.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = if (isRest) "☕" else (currentExercise?.emoji ?: "🧘"),
                                fontSize = 72.sp
                            )
                        }
                    }

                    // Bottom progress ring overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .size(48.dp)
                    ) {
                        ProgressRing(
                            progress = progressFraction,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 4.dp,
                            progressColor = MaterialTheme.colorScheme.primary,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Big Timer
            val timerText = String.format("%02d:%02d", secondsRemaining / 60, secondsRemaining % 60)
            Text(
                text = timerText,
                color = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-2).sp,
                lineHeight = 80.sp
            )
            Text(
                text = if (isRest) "NEXT EXERCISE UP" else "SECONDS REMAINING",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp
            )

            if (isRest) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { onSkipToNext() }
                ) {
                    Text(
                        text = "SKIP REST",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Next Up previews (if applicable)
            val nextIndex = currentExerciseIndex + 1
            val nextExercise = if (isRest && exercises.isNotEmpty() && nextIndex < exercises.size) {
                exercises[nextIndex]
            } else if (!isRest && exercises.isNotEmpty() && nextIndex < exercises.size) {
                exercises[nextIndex]
            } else {
                null
            }

            nextExercise?.let { exercise ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSkipToNext() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = exercise.emoji, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "NEXT UP",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer control actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { isPaused = !isPaused },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(99.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Warning,
                            contentDescription = if (isPaused) "Resume" else "Pause",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPaused) "Resume" else "Pause",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 16.sp
                        )
                    }
                }

                Button(
                    onClick = { isCompleted = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Finish",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Finish",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
