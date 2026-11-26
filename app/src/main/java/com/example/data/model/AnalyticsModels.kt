package com.example.data.model

data class HealthMilestone(
    val id: String,
    val title: String,
    val bodySystem: String,
    val durationLabel: String,
    val targetMinutes: Long,
    val benefitDescription: String,
    val progress: Float,
    val isUnlocked: Boolean,
    val remainingLabel: String
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val progress: Float,
    val progressText: String,
    val isUnlocked: Boolean,
    val iconKey: String
)

data class DayStat(
    val epochDay: Long,
    val dayLabel: String,
    val count: Int,
    val spent: Double,
    val baselineCount: Int,
    val saved: Double
)

data class TriggerStat(
    val trigger: SmokingTrigger,
    val count: Int,
    val percentage: Float
)

data class TimeWindowStat(
    val label: String,
    val count: Int,
    val percentage: Float
)
