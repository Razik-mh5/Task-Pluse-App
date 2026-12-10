package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TaskPriority
import com.example.ui.AnalyticsTimeframe
import com.example.ui.AnalyticsUiState
import com.example.ui.PriorityBreakdownItem
import com.example.ui.SmartInsight
import com.example.ui.components.CategoryDonutChartCard
import com.example.ui.components.InteractiveWeeklyBarChartCard
import com.example.ui.theme.PriorityHighColor
import com.example.ui.theme.PriorityLowColor
import com.example.ui.theme.PriorityMediumColor
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    analytics: AnalyticsUiState,
    onTimeframeSelect: (AnalyticsTimeframe) -> Unit,
    onDaySelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Smooth KPI numeric transitions when switching timeframes or updating tasks
    val animatedCompleted by animateIntAsState(
        targetValue = analytics.completedTasks,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "kpi_completed"
    )
    val animatedRate by animateFloatAsState(
        targetValue = analytics.completionRatePercent,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "kpi_rate"
    )
    val animatedStreak by animateIntAsState(
        targetValue = analytics.currentStreakDays,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "kpi_streak"
    )
    val animatedPending by animateIntAsState(
        targetValue = analytics.pendingCount,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "kpi_pending"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("analytics_scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.analytics_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Live metrics reactive to every completed task",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Smart Insight Card at top of dashboard
        item {
            SmartInsightCard(insight = analytics.smartInsight)
        }

        // Timeframe Selector (7 Days, 30 Days, All Time)
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("timeframe_selector")
            ) {
                AnalyticsTimeframe.entries.forEachIndexed { index, timeframe ->
                    SegmentedButton(
                        selected = analytics.timeframe == timeframe,
                        onClick = { onTimeframeSelect(timeframe) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = AnalyticsTimeframe.entries.size
                        ),
                        modifier = Modifier.testTag("timeframe_${timeframe.name}")
                    ) {
                        Text(
                            text = timeframe.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 2x2 KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "Completed",
                        value = animatedCompleted.toString(),
                        subtitle = "of ${analytics.totalTasksInWindow} tasks",
                        icon = Icons.Outlined.CheckCircle,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_completed")
                    )
                    KpiCard(
                        title = "Completion Rate",
                        value = "${animatedRate.roundToInt()}%",
                        subtitle = analytics.timeframe.label,
                        icon = Icons.Outlined.Speed,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_rate")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "Current Streak",
                        value = "${animatedStreak}d",
                        subtitle = if (animatedStreak > 0) "consecutive days" else "complete 1 today",
                        icon = Icons.Outlined.LocalFireDepartment,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_streak")
                    )
                    KpiCard(
                        title = "Pending / Overdue",
                        value = "$animatedPending / ${analytics.overdueCount}",
                        subtitle = if (analytics.overdueCount > 0) "needs attention" else "all on track",
                        icon = Icons.Outlined.PendingActions,
                        accentColor = if (analytics.overdueCount > 0) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_pending_overdue")
                    )
                }
            }
        }

        // Interactive Weekly Completion Bar Chart (Mon - Sun)
        item {
            InteractiveWeeklyBarChartCard(
                weeklyBars = analytics.weeklyBars,
                selectedDayIndex = analytics.selectedDayIndex,
                onDaySelect = onDaySelect
            )
        }

        // Category Distribution Donut Chart
        item {
            CategoryDonutChartCard(
                slices = analytics.categorySlices,
                totalTasks = analytics.totalTasksInWindow
            )
        }

        // Priority Breakdown Progress Bars (High, Medium, Low)
        item {
            PriorityBreakdownCard(items = analytics.priorityBreakdown)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SmartInsightCard(insight: SmartInsight) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smart_insight_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "Smart productivity insight",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "SMART INSIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (insight.isPositiveTrend) {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (insight.isPositiveTrend) {
                                Icons.AutoMirrored.Rounded.TrendingUp
                            } else {
                                Icons.AutoMirrored.Rounded.TrendingDown
                            },
                            contentDescription = null,
                            tint = if (insight.isPositiveTrend) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = insight.trendHeadline,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (insight.isPositiveTrend) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (insight.mostProductiveDay != "—") {
                            "Peak focus: ${insight.mostProductiveDay}"
                        } else {
                            "Awaiting peak day"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = insight.trendDetail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PriorityBreakdownCard(
    items: List<PriorityBreakdownItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("priority_breakdown_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Priority Breakdown",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            items.forEach { item ->
                val barColor = when (item.priority) {
                    TaskPriority.HIGH -> PriorityHighColor
                    TaskPriority.MEDIUM -> PriorityMediumColor
                    TaskPriority.LOW -> PriorityLowColor
                }
                val animatedRatio by animateFloatAsState(
                    targetValue = item.ratio,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                    label = "priority_ratio_${item.priority.name}"
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(barColor)
                            )
                            Text(
                                text = "${item.priority.label} Priority",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${item.completedCount}/${item.totalCount} (${(animatedRatio * 100).roundToInt()}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}
