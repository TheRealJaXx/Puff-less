package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
import com.example.ui.state.InsightUiState
import com.example.ui.state.PromptUiState
import com.example.ui.theme.LocalPuffLessColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatternsCoachScreen(
    snapshot: DashboardSnapshot,
    promptState: PromptUiState,
    insightState: InsightUiState,
    onRequestPrompt: (SmokingTrigger) -> Unit,
    onRequestInsight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalLogs = snapshot.triggerStats.sumOf { it.count }
    val ext = LocalPuffLessColors.current
    var selectedPromptTrigger by remember {
        mutableStateOf(snapshot.topTrigger ?: SmokingTrigger.CRAVING)
    }

    LaunchedEffect(totalLogs) {
        if (insightState is InsightUiState.Idle) {
            onRequestInsight()
        }
    }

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

        // Live Gemini Coach & Pattern Analysis
        item {
            HairlineCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionEyebrow(
                            text = "GEMINI BEHAVIORAL COACH",
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = onRequestInsight,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ext.hairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("refresh_pattern_insight_button")
                        ) {
                            Text("Refresh", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Editorial left-rule callout for Insight
                    when (insightState) {
                        InsightUiState.Idle, InsightUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    "Synthesizing behavioral patterns...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        is InsightUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = insightState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        is InsightUiState.Loaded -> {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(88.dp)
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = insightState.result.headline,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = insightState.result.insightBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Strategy · ${insightState.result.strategyTip}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = ext.hairline)

                    SectionEyebrow(text = "ON-DEMAND CRAVING PROMPT")

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmokingTrigger.entries.forEach { trigger ->
                            val selected = selectedPromptTrigger == trigger
                            val accent = trigger.accentColor()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accent else ext.hairline
                                ),
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedPromptTrigger = trigger }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = trigger.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onRequestPrompt(selectedPromptTrigger) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("generate_craving_prompt_button")
                    ) {
                        Text("Generate Prompt · ${selectedPromptTrigger.displayName}")
                    }

                    when (promptState) {
                        PromptUiState.Idle -> Unit
                        PromptUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Preparing tailored coaching...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is PromptUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = promptState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        is PromptUiState.Loaded -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = promptState.result.headline,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = promptState.result.promptBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Try now · ${promptState.result.microAction}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
