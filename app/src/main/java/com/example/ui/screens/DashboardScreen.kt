package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.analytics.DashboardSnapshot
import com.example.data.model.CigaretteLog
import com.example.data.model.GoalType
import com.example.ui.components.ConcentricHeroGauge
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SmoothSevenDayChart
import com.example.ui.components.ThinTrackBar
import com.example.ui.components.accentColor
import com.example.ui.theme.LocalPuffLessColors
import com.example.util.DateUtils

@Composable
fun DashboardScreen(
    snapshot: DashboardSnapshot,
    onOpenLogSheet: () -> Unit,
    onOpenCravingSos: () -> Unit,
    onOpenFinishDay1: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onDeleteLog: (CigaretteLog) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = snapshot.profile
    val ext = LocalPuffLessColors.current
    val currency = profile.currencySymbol

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Masthead
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionEyebrow(
                        text = buildString {
                            append("LVL ${snapshot.level} · ${snapshot.rankTitle}")
                            if (snapshot.goalStreakDays > 0) {
                                append(" · ${snapshot.goalStreakDays}D STREAK")
                            }
                        },
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (snapshot.isDay1Active) "Day 1 Baseline" else "Daily Pulse",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .testTag("open_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Edit pack pricing and goal",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Architectural Obsidian Telemetry Hero
        item {
            if (snapshot.isDay1Active) {
                Day1TelemetryHero(
                    snapshot = snapshot,
                    onOpenFinishDay1 = onOpenFinishDay1
                )
            } else {
                ReductionTelemetryHero(snapshot = snapshot)
            }
        }

        // Primary Action Dock
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenLogSheet,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("log_cigarette_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.log_cigarette),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onOpenCravingSos,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("beat_craving_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Air,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.beat_craving),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Financial Savings & 7-Day Spline Card
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SectionEyebrow(text = "CUMULATIVE SAVINGS")
                            Text(
                                text = DateUtils.formatCurrency(currency, snapshot.totalSaved),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            SectionEyebrow(text = "1-YEAR PACE")
                            Text(
                                text = DateUtils.formatCurrency(currency, snapshot.projectedYearlySaved),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = ext.hairline)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "TODAY SAVED")
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = DateUtils.formatCurrency(currency, snapshot.todaySaved),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        VerticalDivider(
                            color = ext.hairline,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 14.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "BASELINE BENCHMARK")
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (snapshot.isDay1Active) {
                                    "Calibrating today"
                                } else {
                                    "${profile.day1BaselineCount} cigs / day"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    if (snapshot.totalSaved >= 4.0) {
                        val coffees = (snapshot.totalSaved / 4.5).toInt().coerceAtLeast(1)
                        Surface(
                            color = ext.goldSoft.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Equivalent to ~$coffees specialty coffees kept in your pocket.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectionEyebrow(text = "7-DAY INTAKE VS BASELINE (DASHED)")
                        SmoothSevenDayChart(
                            days = snapshot.last7Days,
                            baselineCount = if (snapshot.isDay1Active) snapshot.todayCount else profile.day1BaselineCount
                        )
                    }
                }
            }
        }

        // Body Recovery Spotlight
        item {
            val nextMilestone = snapshot.healthMilestones.firstOrNull { !it.isUnlocked }
                ?: snapshot.healthMilestones.last()

            HairlineCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onNavigateToRewards)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionEyebrow(
                            text = "RECOVERY · ${nextMilestone.bodySystem}",
                            color = ext.vitality
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = nextMilestone.remainingLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View all health milestones",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "${nextMilestone.title} (${nextMilestone.durationLabel})",
                        style = MaterialTheme.typography.titleMedium
                    )

                    ThinTrackBar(
                        progress = nextMilestone.progress,
                        color = if (nextMilestone.isUnlocked) ext.vitality else MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = nextMilestone.benefitDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Today's Intake Log
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionEyebrow(text = "TODAY'S TIMELINE")
                SectionEyebrow(text = "${snapshot.todayCount} LOGGED")
            }
        }

        if (snapshot.todayLogs.isEmpty()) {
            item {
                HairlineCard {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Clean slate today",
                            tint = ext.vitality,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (snapshot.isDay1Active) {
                                "Log each cigarette naturally today to establish your true baseline spend and trigger profile."
                            } else {
                                "Zero logged today. If an urge arrives, tap Beat Craving to ride the wave and earn +25 XP."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                HairlineCard {
                    Column {
                        snapshot.todayLogs.forEachIndexed { idx, log ->
                            if (idx > 0) {
                                HorizontalDivider(color = ext.hairline)
                            }
                            TimelineLogRow(
                                log = log,
                                currency = currency,
                                onDelete = { onDeleteLog(log) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun Day1TelemetryHero(
    snapshot: DashboardSnapshot,
    onOpenFinishDay1: () -> Unit
) {
    val ext = LocalPuffLessColors.current
    val currency = snapshot.profile.currencySymbol
    val intervalText = snapshot.avgIntervalMinutes?.let {
        DateUtils.formatDurationMinutes(it)
    } ?: "—"

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.deepBanner,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionEyebrow(
                    text = "DAY 01 · BASELINE MISSION",
                    color = Color(0xFF45D1A1)
                )
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = Color.White.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "NO REDUCTION PRESSURE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD5E5DF),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionEyebrow(
                        text = "SPENT TODAY",
                        color = Color(0xFF93ADA3)
                    )
                    Text(
                        text = DateUtils.formatCurrency(currency, snapshot.todaySpent),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    SectionEyebrow(
                        text = "COUNT",
                        color = Color(0xFF93ADA3)
                    )
                    Text(
                        text = "${snapshot.todayCount}",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color(0xFF45D1A1)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    SectionEyebrow(text = "AVG INTERVAL", color = Color(0xFF93ADA3))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = intervalText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    SectionEyebrow(text = "COST / CIG", color = Color(0xFF93ADA3))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = DateUtils.formatCurrency(currency, snapshot.profile.costPerCigarette),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenFinishDay1,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF45D1A1).copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF45D1A1)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("lock_day1_button")
            ) {
                Text("Lock Day 1 Baseline & Begin Reduction (+75 XP)")
            }
        }
    }
}

@Composable
private fun ReductionTelemetryHero(snapshot: DashboardSnapshot) {
    val profile = snapshot.profile
    val ext = LocalPuffLessColors.current
    val target = snapshot.dailyTarget ?: profile.day1BaselineCount
    val isWithinLimit = snapshot.todayCount <= target
    val progress = if (target > 0) {
        (snapshot.todayCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    } else if (snapshot.todayCount == 0) {
        1f
    } else {
        1f
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.deepBanner,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionEyebrow(
                        text = "SMOKE-FREE STREAK",
                        color = Color(0xFF45D1A1)
                    )
                    Text(
                        text = DateUtils.formatDurationSeconds(snapshot.secondsSinceLastCig),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    if (profile.goalType != GoalType.NONE && profile.targetDateEpochDay != null) {
                        val daysLeft = (profile.targetDateEpochDay - DateUtils.currentEpochDay()).coerceAtLeast(0L)
                        val goalText = if (profile.goalType == GoalType.QUIT_BY_DATE) {
                            "Quit by ${DateUtils.formatShortDate(profile.targetDateEpochDay)} · ${daysLeft}d left"
                        } else {
                            "${profile.targetCigsPerDay}/day by ${DateUtils.formatShortDate(profile.targetDateEpochDay)} · ${daysLeft}d"
                        }
                        Text(
                            text = goalText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA7C4B8)
                        )
                    }
                }

                ConcentricHeroGauge(
                    progress = progress,
                    isWithinLimit = isWithinLimit,
                    centerPrimary = "${snapshot.todayCount}/$target",
                    centerSecondary = "TODAY",
                    modifier = Modifier.size(124.dp)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    SectionEyebrow(text = "BASELINE", color = Color(0xFF93ADA3))
                    Text(
                        text = "${profile.day1BaselineCount}/day",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SectionEyebrow(text = "CRAVINGS WON", color = Color(0xFF93ADA3))
                    Text(
                        text = "${snapshot.cravingsDefeated}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF45D1A1)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    SectionEyebrow(text = "XP", color = Color(0xFF93ADA3))
                    Text(
                        text = "${profile.xp}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFE5A93B)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineLogRow(
    log: CigaretteLog,
    currency: String,
    onDelete: () -> Unit
) {
    val accent = log.trigger.accentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.trigger.displayName,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = buildString {
                    append(DateUtils.formatTime(log.timestampMillis))
                    if (log.note.isNotBlank()) {
                        append(" · ")
                        append(log.note)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = DateUtils.formatCurrency(currency, log.costAtTime),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete log",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
