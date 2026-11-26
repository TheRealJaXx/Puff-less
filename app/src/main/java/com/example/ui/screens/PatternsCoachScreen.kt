package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.analytics.DashboardSnapshot
import com.example.data.model.SmokingTrigger
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SegmentedTriggerBar
import com.example.ui.components.ThinTrackBar
import com.example.ui.components.TriggerDonutChart
import com.example.ui.components.TriggerLegendDot
import com.example.ui.components.accentColor
import com.example.ui.theme.LocalPuffLessColors

@Composable
fun PatternsCoachScreen(
    snapshot: DashboardSnapshot,
    modifier: Modifier = Modifier
) {
    val totalLogs = snapshot.triggerStats.sumOf { it.count }
    val ext = LocalPuffLessColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SectionEyebrow(
                    text = "BEHAVIORAL TELEMETRY",
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Trigger Patterns",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        // Trigger Breakdown Card
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionEyebrow(text = "TRIGGER DISTRIBUTION")

                    SegmentedTriggerBar(
                        stats = snapshot.triggerStats,
                        totalLogs = totalLogs
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        TriggerDonutChart(
                            stats = snapshot.triggerStats,
                            totalLogs = totalLogs
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            snapshot.triggerStats.forEach { stat ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TriggerLegendDot(color = stat.trigger.accentColor())
                                        Text(
                                            text = stat.trigger.displayName,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = "${stat.percentage.toInt()}%",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    if (totalLogs == 0) {
                        Text(
                            text = "Log cigarettes with triggers on the Today screen to unlock your behavioral profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Time Windows Card
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionEyebrow(text = "CIRCADIAN RISK WINDOWS")

                    snapshot.timeWindowStats.forEach { win ->
                        val isPeak = win.label == snapshot.peakTimeWindow
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = win.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isPeak) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${win.count} (${win.percentage.toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            ThinTrackBar(
                                progress = win.percentage / 100f,
                                color = if (isPeak) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Behavioral Action Playbook (deterministic, data-driven)
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionEyebrow(
                        text = if (snapshot.topTrigger != null) "TOP TRIGGER PLAYBOOK" else "TRIGGER PLAYBOOK",
                        color = MaterialTheme.colorScheme.primary
                    )

                    val focusTriggers = if (snapshot.topTrigger != null) {
                        listOf(snapshot.topTrigger) + SmokingTrigger.entries.filter { it != snapshot.topTrigger }
                    } else {
                        SmokingTrigger.entries
                    }

                    focusTriggers.forEachIndexed { idx, trigger ->
                        if (idx > 0) HorizontalDivider(color = ext.hairline)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TriggerLegendDot(color = trigger.accentColor())
                                Text(
                                    text = trigger.displayName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = trigger.quickTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
