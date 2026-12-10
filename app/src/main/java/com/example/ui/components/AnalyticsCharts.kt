package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CategorySlice
import com.example.ui.DayBarStat
import kotlin.math.max

@Composable
fun InteractiveWeeklyBarChartCard(
    weeklyBars: List<DayBarStat>,
    selectedDayIndex: Int?,
    onDaySelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedColor = MaterialTheme.colorScheme.primary
    val pendingColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
    val selectedCompletedColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val highlightBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant

    val maxTotal = max(
        1,
        weeklyBars.maxOfOrNull { it.completedCount + it.pendingCount } ?: 1
    )

    // Smooth bar animations per weekday
    val animatedCompletedRatios = weeklyBars.mapIndexed { idx, stat ->
        val target = stat.completedCount.toFloat() / maxTotal.toFloat()
        val anim by animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            label = "bar_completed_$idx"
        )
        anim
    }
    val animatedPendingRatios = weeklyBars.mapIndexed { idx, stat ->
        val target = stat.pendingCount.toFloat() / maxTotal.toFloat()
        val anim by animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            label = "bar_pending_$idx"
        )
        anim
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_bar_chart_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Completion",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap any day bar for completed vs. pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = completedColor, label = "Done")
                    LegendDot(color = pendingColor, label = "Pending")
                }
            }

            // Interactive tooltip summary when a day is tapped
            val selectedDay = selectedDayIndex?.let { idx -> weeklyBars.getOrNull(idx) }
            AnimatedVisibility(
                visible = selectedDay != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (selectedDay != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bar_chart_tooltip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedDay.fullLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "${selectedDay.completedCount} completed · ${selectedDay.pendingCount} pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Custom Compose Canvas Bar Chart (Mon - Sun)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .pointerInput(weeklyBars) {
                        detectTapGestures { offset ->
                            if (size.width > 0 && weeklyBars.isNotEmpty()) {
                                val slotWidth = size.width.toFloat() / weeklyBars.size
                                val tappedIdx = (offset.x / slotWidth)
                                    .toInt()
                                    .coerceIn(0, weeklyBars.size - 1)
                                onDaySelect(tappedIdx)
                            }
                        }
                    }
                    .testTag("weekly_bar_canvas")
            ) {
                val count = weeklyBars.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val chartHeight = size.height - 12.dp.toPx()
                val topPad = 8.dp.toPx()
                val usableHeight = chartHeight - topPad
                val barWidth = (slotWidth * 0.44f).coerceAtMost(28.dp.toPx())

                // Subtle horizontal baseline & mid grid lines
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, chartHeight),
                    end = Offset(size.width, chartHeight),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = gridLineColor.copy(alpha = 0.5f),
                    start = Offset(0f, topPad + usableHeight * 0.5f),
                    end = Offset(size.width, topPad + usableHeight * 0.5f),
                    strokeWidth = 0.8.dp.toPx()
                )

                weeklyBars.forEachIndexed { index, _ ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val isSelected = selectedDayIndex == index

                    if (isSelected) {
                        drawRoundRect(
                            color = highlightBgColor,
                            topLeft = Offset(slotWidth * index + 4.dp.toPx(), 0f),
                            size = Size(slotWidth - 8.dp.toPx(), chartHeight),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        )
                    }

                    // Background track pill
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(centerX - barWidth / 2f, topPad),
                        size = Size(barWidth, usableHeight),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )

                    val completedH = (animatedCompletedRatios[index] * usableHeight).coerceAtLeast(0f)
                    val pendingH = (animatedPendingRatios[index] * usableHeight).coerceAtLeast(0f)

                    // Pending bar segment stacked above completed
                    if (pendingH > 1f) {
                        val pendingTop = (chartHeight - completedH - pendingH).coerceAtLeast(topPad)
                        drawRoundRect(
                            color = pendingColor,
                            topLeft = Offset(centerX - barWidth / 2f, pendingTop),
                            size = Size(barWidth, pendingH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }

                    // Completed bar segment anchored at baseline
                    if (completedH > 1f) {
                        drawRoundRect(
                            color = if (isSelected) selectedCompletedColor else completedColor,
                            topLeft = Offset(centerX - barWidth / 2f, chartHeight - completedH),
                            size = Size(barWidth, completedH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }

            // Weekday labels aligned with the 7 Canvas columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weeklyBars.forEach { day ->
                    val isSelected = selectedDayIndex == day.dayIndex
                    Surface(
                        onClick = { onDaySelect(day.dayIndex) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier.testTag("day_label_${day.shortLabel}")
                    ) {
                        Text(
                            text = day.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDonutChartCard(
    slices: List<CategorySlice>,
    totalTasks: Int,
    modifier: Modifier = Modifier
) {
    val emptyRingColor = MaterialTheme.colorScheme.surfaceVariant
    val animatedTotal by animateFloatAsState(
        targetValue = totalTasks.toFloat(),
        animationSpec = tween(durationMillis = 450),
        label = "donut_total"
    )

    // Animate each slice's sweep angle smoothly when timeframe or tasks change
    val animatedSweeps = slices.mapIndexed { index, slice ->
        val targetSweep = (slice.percentage / 100f) * 360f
        val sweep by animateFloatAsState(
            targetValue = targetSweep,
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            label = "donut_slice_$index"
        )
        sweep
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_donut_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Category Distribution",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (slices.isEmpty()) {
                Text(
                    text = "No tasks in this timeframe yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier.size(136.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(136.dp)) {
                            val strokeWidth = 22.dp.toPx()
                            val diameter = size.minDimension - strokeWidth
                            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                            val arcSize = Size(diameter, diameter)

                            drawArc(
                                color = emptyRingColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth)
                            )

                            var startAngle = -90f
                            val gapAngle = if (slices.size > 1) 3f else 0f
                            slices.forEachIndexed { idx, slice ->
                                val rawSweep = animatedSweeps[idx]
                                val drawSweep = (rawSweep - gapAngle).coerceAtLeast(1f)
                                drawArc(
                                    color = Color(slice.colorHex),
                                    startAngle = startAngle,
                                    sweepAngle = drawSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                startAngle += rawSweep
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = animatedTotal.toInt().toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tasks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Category Color Legend
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        slices.forEach { slice ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(slice.colorHex))
                                    )
                                    Text(
                                        text = slice.categoryName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${slice.count} (${slice.percentage.toInt()}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
