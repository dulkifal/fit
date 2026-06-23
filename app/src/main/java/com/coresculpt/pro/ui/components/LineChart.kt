package com.coresculpt.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun LineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF00F0FF), // Electric Blue
    fillGradientColor: Color = Color(0xFF00F0FF)
) {
    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas

        val width = size.width
        val height = size.height

        val stepX = width / (points.size - 1)
        val maxVal = points.maxOrNull() ?: 100f
        val minVal = points.minOrNull() ?: 0f
        val valueRange = if (maxVal == minVal) 1f else (maxVal - minVal)

        // Generate smooth curve coordinates
        val coordinates = points.mapIndexed { index, valY ->
            val x = index * stepX
            val normalizedY = (valY - minVal) / valueRange
            // Reserve space at top and bottom to prevent clipping
            val y = height - (normalizedY * (height - 60f) + 30f)
            Offset(x, y)
        }

        // Draw line path using cubic bezier curves
        val strokePath = Path().apply {
            val first = coordinates.first()
            moveTo(first.x, first.y)

            for (i in 0 until coordinates.size - 1) {
                val from = coordinates[i]
                val to = coordinates[i + 1]
                val controlX = (from.x + to.x) / 2f
                cubicTo(
                    controlX, from.y,
                    controlX, to.y,
                    to.x, to.y
                )
            }
        }

        // Draw line stroke
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw fill gradient path
        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillGradientColor.copy(alpha = 0.3f), Color.Transparent),
                startY = coordinates.minOf { it.y },
                endY = height
            )
        )

        // Draw points
        coordinates.forEach { coord ->
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = coord
            )
            // Outer ring
            drawCircle(
                color = Color.Black.copy(alpha = 0.5f),
                radius = 6.dp.toPx(),
                center = coord,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}
