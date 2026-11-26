package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.analytics.DashboardSnapshot
import com.example.data.model.Achievement
import com.example.data.model.HealthMilestone
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.ThinTrackBar
import com.example.ui.theme.LocalPuffLessColors
import com.example.util.DateUtils

@Composable
fun RewardsScreen(
    snapshot: DashboardSnapshot,
    modifier: Modifier = Modifier
) {
    val ext = LocalPuffLessColors.current
    val unlockedBadges = snapshot.achievements.count { it.isUnlocked }
    val achievementPairs = snapshot.achievements.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SectionEyebrow(
                    text = "MILESTONES & PHYSIOLOGY",
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Rewards & Health",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        // Architectural Obsidian Rank Passport
        item {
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
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SectionEyebrow(
                                text = "RANK · LEVEL ${snapshot.level}",
                                color = Color(0xFFE5A93B)
                            )
                            Text(
                                text = snapshot.rankTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "${snapshot.profile.xp} XP",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF45D1A1)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThinTrackBar(
                            progress = snapshot.xpInLevel / 100f,
                            color = Color(0xFFE5A93B),
                            trackColor = Color.White.copy(alpha = 0.14f),
                            height = 6.dp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SectionEyebrow(
                                text = "${snapshot.xpInLevel} / 100 XP TO NEXT",
                                color = Color(0xFF93ADA3)
                            )
                            SectionEyebrow(
                                text = "$unlockedBadges / ${snapshot.achievements.size} BADGES",
                                color = Color(0xFF93ADA3)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "STREAK", color = Color(0xFF93ADA3))
                            Text(
                                text = "${snapshot.goalStreakDays} days",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        VerticalDivider(
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "CRAVINGS WON", color = Color(0xFF93ADA3))
                            Text(
                                text = "${snapshot.cravingsDefeated}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF45D1A1)
                            )
                        }
                        VerticalDivider(
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            SectionEyebrow(text = "SMOKE-FREE", color = Color(0xFF93ADA3))
                            Text(
                                text = DateUtils.formatDurationMinutes(snapshot.minutesSinceLastCig),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2-Column Bento Achievement Grid
        item {
            SectionEyebrow(
                text = "TROPHY CASE ($unlockedBadges/${snapshot.achievements.size})",
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        achievementPairs.forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { achievement ->
                        AchievementTile(
                            achievement = achievement,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Connected Body Recovery Timeline
        item {
            SectionEyebrow(
                text = "PHYSIOLOGICAL RECOVERY TIMELINE",
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            HairlineCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    snapshot.healthMilestones.forEachIndexed { idx, milestone ->
                        TimelineMilestoneRow(
                            milestone = milestone,
                            isLast = idx == snapshot.healthMilestones.lastIndex
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AchievementTile(
    achievement: Achievement,
    modifier: Modifier = Modifier
) {
    val ext = LocalPuffLessColors.current
    val accent = if (achievement.isUnlocked) ext.gold else MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (achievement.isUnlocked) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (achievement.isUnlocked) ext.gold.copy(alpha = 0.5f) else ext.hairline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val stroke = 3.dp.toPx()
                        drawArc(
                            color = track,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = achievement.progress.coerceIn(0f, 1f) * 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        imageVector = if (achievement.isUnlocked) achievementIcon(achievement.iconKey) else Icons.Rounded.Lock,
                        contentDescription = achievement.title,
                        tint = if (achievement.isUnlocked) ext.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                SectionEyebrow(
                    text = if (achievement.isUnlocked) "+${achievement.xpReward} XP" else achievement.progressText,
                    color = if (achievement.isUnlocked) ext.gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TimelineMilestoneRow(
    milestone: HealthMilestone,
    isLast: Boolean
) {
    val ext = LocalPuffLessColors.current
    val activeColor = if (milestone.isUnlocked) ext.vitality else MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Timeline Spine
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(22.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (milestone.isUnlocked) ext.vitality else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (milestone.isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Unlocked",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .background(
                            if (milestone.isUnlocked) ext.vitality.copy(alpha = 0.5f) else ext.hairline
                        )
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 4.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleSmall
                )
                SectionEyebrow(
                    text = milestone.remainingLabel,
                    color = activeColor
                )
            }

            SectionEyebrow(text = "${milestone.bodySystem} · ${milestone.durationLabel}")

            if (!milestone.isUnlocked) {
                ThinTrackBar(
                    progress = milestone.progress,
                    color = activeColor,
                    height = 4.dp
                )
            }

            Text(
                text = milestone.benefitDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun achievementIcon(key: String): ImageVector = when (key) {
    "radar" -> Icons.Rounded.Radar
    "bolt" -> Icons.Rounded.Bolt
    "shield" -> Icons.Rounded.Shield
    "insights" -> Icons.Rounded.Insights
    "heart" -> Icons.Rounded.Favorite
    "air" -> Icons.Rounded.Air
    "savings" -> Icons.Rounded.Savings
    else -> Icons.Rounded.EmojiEvents
}
