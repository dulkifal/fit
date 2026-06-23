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

@Composable
fun ConsistencyHeatmap(
    modifier: Modifier = Modifier,
    columns: Int = 7,
    rows: Int = 5,
    activeColor: Color = Color(0xFF00F0FF),
    inactiveColor: Color = Color(0xFF333536)
) {
    val intensities = listOf(
        inactiveColor,
        activeColor.copy(alpha = 0.2f),
        activeColor.copy(alpha = 0.4f),
        activeColor.copy(alpha = 0.7f),
        activeColor
    )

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
                    val index = r * columns + c
                    // Static deterministic indexing for visual consistency
                    val intensityIndex = (index * 17 + 3) % intensities.size
                    val cellColor = intensities[intensityIndex]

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
