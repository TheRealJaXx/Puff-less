package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DayStat
import com.example.data.model.SmokingTrigger
import com.example.data.model.TriggerStat
import com.example.ui.theme.LocalPuffLessColors
import com.example.util.DateUtils

@Composable
fun SmokingTrigger.accentColor(): Color {
    val ext = LocalPuffLessColors.current
    return when (this) {
        SmokingTrigger.CRAVING -> ext.craving
        SmokingTrigger.CONVENIENCE -> ext.convenience
        SmokingTrigger.SOCIAL_PRESSURE -> ext.social
        SmokingTrigger.STRESS -> ext.stress
    }
}

fun SmokingTrigger.icon(): ImageVector = when (this) {
    SmokingTrigger.CRAVING -> Icons.Rounded.Bolt
    SmokingTrigger.CONVENIENCE -> Icons.Rounded.Coffee
    SmokingTrigger.SOCIAL_PRESSURE -> Icons.Rounded.Groups
    SmokingTrigger.STRESS -> Icons.Rounded.Psychology
}

@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, LocalPuffLessColors.current.hairline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
    )
}

@Composable
fun ThinTrackBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 5.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50.dp))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .clip(RoundedCornerShape(50.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun ConcentricHeroGauge(
    progress: Float,
    isWithinLimit: Boolean,
    centerPrimary: String,
    centerSecondary: String,
    modifier: Modifier = Modifier
) {
    val arcColor = if (isWithinLimit) Color(0xFF45D1A1) else Color(0xFFE87A5D)
    val trackColor = Color.White.copy(alpha = 0.12f)

    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(152.dp)) {
            val stroke = 9.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            val activeSweep = (progress.coerceIn(0f, 1f) * 260f).coerceAtLeast(6f)
            drawArc(
                color = arcColor,
                startAngle = 140f,
                sweepAngle = activeSweep,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerPrimary,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = centerSecondary.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA7C4B8)
            )
        }
    }
}

@Composable
fun SmoothSevenDayChart(
    days: List<DayStat>,
    baselineCount: Int,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline

    val maxCount = maxOf(
        baselineCount,
        days.maxOfOrNull { it.count } ?: 0,
        4
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            if (days.isEmpty()) return@Canvas

            val stepX = if (days.size > 1) size.width / (days.size - 1) else size.width

            // Baseline reference dashed line
            if (baselineCount > 0) {
                val baselineY = size.height - (baselineCount.toFloat() / maxCount) * size.height
                drawLine(
                    color = tertiaryColor.copy(alpha = 0.7f),
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            // Subtle floor rule
            drawLine(
                color = outlineColor.copy(alpha = 0.2f),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )

            val points = days.mapIndexed { idx, stat ->
                val x = idx * stepX
                val y = size.height - (stat.count.toFloat() / maxCount.toFloat()) * size.height
                Offset(x, y)
            }

            if (points.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.lastIndex) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            primaryColor.copy(alpha = 0.22f),
                            primaryColor.copy(alpha = 0.0f)
                        )
                    )
                )

                drawPath(
                    path = strokePath,
                    color = primaryColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEachIndexed { idx, pt ->
                val stat = days[idx]
                val dotColor = if (baselineCount > 0 && stat.count > baselineCount) {
                    tertiaryColor
                } else {
                    primaryColor
                }
                drawCircle(
                    color = Color.White,
                    radius = 4.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = dotColor,
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { stat ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stat.count.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stat.dayLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedTriggerBar(
    stats: List<TriggerStat>,
    totalLogs: Int,
    modifier: Modifier = Modifier
) {
    val active = stats.filter { it.count > 0 }
    if (totalLogs == 0 || active.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        active.forEach { stat ->
            Box(
                modifier = Modifier
                    .weight(stat.count.toFloat())
                    .height(8.dp)
                    .background(stat.trigger.accentColor())
            )
        }
    }
}

@Composable
fun TriggerDonutChart(
    stats: List<TriggerStat>,
    totalLogs: Int,
    modifier: Modifier = Modifier
) {
    val activeStats = stats.filter { it.count > 0 }
    val colors = activeStats.map { it.trigger.accentColor() }
    val emptyTrack = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(144.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(134.dp)) {
            val stroke = 11.dp.toPx()
            if (totalLogs == 0 || activeStats.isEmpty()) {
                drawArc(
                    color = emptyTrack,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            } else {
                var startAngle = -90f
                val gap = if (activeStats.size > 1) 6f else 0f
                activeStats.forEachIndexed { index, stat ->
                    val sweep = ((stat.count.toFloat() / totalLogs.toFloat()) * 360f - gap)
                        .coerceAtLeast(4f)
                    drawArc(
                        color = colors[index],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    startAngle += sweep + gap
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalLogs.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            SectionEyebrow(text = if (totalLogs == 1) "LOG" else "LOGS")
        }
    }
}

@Composable
fun TriggerLegendDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDatePickerDialog(
    initialEpochDay: Long?,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val todayEpoch = DateUtils.currentEpochDay()
    val defaultDay = initialEpochDay ?: (todayEpoch + 30L)
    val state = rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.localEpochDayToUtcPickerMillis(defaultDay),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return DateUtils.utcMillisToLocalEpochDay(utcTimeMillis) >= todayEpoch
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = state.selectedDateMillis
                    if (selected != null) {
                        onDateSelected(DateUtils.utcMillisToLocalEpochDay(selected))
                    }
                    onDismiss()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = state)
    }
}
