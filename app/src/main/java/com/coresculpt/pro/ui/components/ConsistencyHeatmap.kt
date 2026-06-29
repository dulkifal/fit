package com.coresculpt.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun ConsistencyHeatmap(
    completedDates: List<String>,
    modifier: Modifier = Modifier,
    columns: Int = 7,
    rows: Int = 5,
    activeColor: Color = Color(0xFF00F0FF),
    inactiveColor: Color = Color(0xFF333536)
) {
    val totalCells = rows * columns
    val today = LocalDate.now()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until columns) {
                    val cellIndex = r * columns + c
                    
                    // Calculate target date for this cell:
                    // The last cell (cellIndex = totalCells - 1) is today.
                    // The first cell (cellIndex = 0) is (totalCells - 1) days ago.
                    val daysAgo = (totalCells - 1) - cellIndex
                    val cellDate = today.minusDays(daysAgo.toLong())
                    val cellDateStr = cellDate.toString()

                    val isWorkoutCompleted = completedDates.contains(cellDateStr)
                    val cellColor = if (isWorkoutCompleted) activeColor else inactiveColor

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(2.dp))
                            .background(cellColor)
                    )
                }
            }
        }
    }
}

