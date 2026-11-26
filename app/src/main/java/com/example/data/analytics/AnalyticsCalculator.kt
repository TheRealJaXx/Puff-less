package com.example.data.analytics

import com.example.data.model.Achievement
import com.example.data.model.CigaretteLog
import com.example.data.model.CravingVictory
import com.example.data.model.DayStat
import com.example.data.model.GoalType
import com.example.data.model.HealthMilestone
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.SmokingTrigger
import com.example.data.model.TimeWindowStat
import com.example.data.model.TriggerStat
import com.example.data.model.UserProfile
import com.example.util.DateUtils
import kotlin.math.roundToInt

data class DashboardSnapshot(
    val profile: UserProfile,
    val isDay1Active: Boolean,
    val todayLogs: List<CigaretteLog>,
    val todayCount: Int,
    val todaySpent: Double,
    val avgIntervalMinutes: Long?,
    val dailyTarget: Int?,
    val todaySaved: Double,
    val totalSaved: Double,
    val projectedYearlySaved: Double,
    val minutesSinceLastCig: Long,
    val secondsSinceLastCig: Long,
    val goalStreakDays: Int,
    val cravingsDefeated: Int,
    val level: Int,
    val rankTitle: String,
    val xpInLevel: Int,
    val xpForNextLevel: Int,
    val last7Days: List<DayStat>,
    val triggerStats: List<TriggerStat>,
    val topTrigger: SmokingTrigger?,
    val timeWindowStats: List<TimeWindowStat>,
    val peakTimeWindow: String?,
    val healthMilestones: List<HealthMilestone>,
    val achievements: List<Achievement>,
    val availableCredits: Int,
    val houseRooms: List<HouseRoomEntity>,
    val houseFurniture: List<HouseFurnitureEntity>,
    val activeHouseIssues: List<HouseIssueEntity>,
    val repairedRoomCount: Int,
    val ownedFurnitureCount: Int
)

object AnalyticsCalculator {

    fun compute(
        profile: UserProfile,
        logs: List<CigaretteLog>,
        victories: List<CravingVictory>,
        houseRooms: List<HouseRoomEntity> = emptyList(),
        houseFurniture: List<HouseFurnitureEntity> = emptyList(),
        activeHouseIssues: List<HouseIssueEntity> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): DashboardSnapshot {
        val todayEpoch = DateUtils.currentEpochDay(nowMillis)
        val isDay1Active = !profile.day1Completed && todayEpoch == profile.startDateEpochDay

        val todayLogs = logs.filter { it.epochDay == todayEpoch }
            .sortedByDescending { it.timestampMillis }
        val todayCount = todayLogs.size
        val todaySpent = todayLogs.sumOf { it.costAtTime }

        val avgIntervalMinutes = if (todayLogs.size >= 2) {
            val newest = todayLogs.first().timestampMillis
            val oldest = todayLogs.last().timestampMillis
            ((newest - oldest) / (todayLogs.size - 1)) / 60_000L
        } else null

        val effectiveBaseline = if (isDay1Active) todayCount else profile.day1BaselineCount
        val dailyTarget = computeDailyTarget(profile, todayEpoch, effectiveBaseline)

        val logsByDay = logs.groupBy { it.epochDay }
        val firstReductionDay = profile.startDateEpochDay + 1

        var totalSaved = 0.0
        if (!isDay1Active && effectiveBaseline > 0 && todayEpoch >= firstReductionDay) {
            for (day in firstReductionDay..todayEpoch) {
                val count = logsByDay[day]?.size ?: 0
                val savedForDay = ((effectiveBaseline - count) * profile.costPerCigarette).coerceAtLeast(0.0)
                totalSaved += savedForDay
            }
        }

        val todaySaved = if (!isDay1Active && effectiveBaseline > 0 && todayEpoch >= firstReductionDay) {
            ((effectiveBaseline - todayCount) * profile.costPerCigarette).coerceAtLeast(0.0)
        } else {
            0.0
        }

        val reductionDaysElapsed = if (!isDay1Active && todayEpoch >= firstReductionDay) {
            (todayEpoch - firstReductionDay + 1).coerceAtLeast(1L)
        } else 0L

        val avgDailySaved = if (reductionDaysElapsed > 0 && totalSaved > 0.0) {
            totalSaved / reductionDaysElapsed.toDouble()
        } else if (dailyTarget != null && effectiveBaseline > dailyTarget) {
            (effectiveBaseline - dailyTarget) * profile.costPerCigarette
        } else {
            0.0
        }
        val projectedYearlySaved = avgDailySaved * 365.0

        val latestLogMillis = logs.maxOfOrNull { it.timestampMillis } ?: profile.createdAtMillis
        val secondsSinceLastCig = ((nowMillis - latestLogMillis) / 1000L).coerceAtLeast(0L)
        val minutesSinceLastCig = secondsSinceLastCig / 60L

        val last7Days = (6 downTo 0).map { offset ->
            val day = todayEpoch - offset
            val dayLogs = logsByDay[day].orEmpty()
            val count = dayLogs.size
            val spent = dayLogs.sumOf { it.costAtTime }
            val saved = if (day >= firstReductionDay && effectiveBaseline > 0) {
                ((effectiveBaseline - count) * profile.costPerCigarette).coerceAtLeast(0.0)
            } else 0.0
            DayStat(
                epochDay = day,
                dayLabel = if (day == todayEpoch) "Today" else DateUtils.formatShortDayLabel(day),
                count = count,
                spent = spent,
                baselineCount = effectiveBaseline,
                saved = saved
            )
        }

        val benchmark = dailyTarget ?: effectiveBaseline.takeIf { it > 0 }
        var streak = 0
        if (!isDay1Active && benchmark != null && todayEpoch >= firstReductionDay) {
            for (day in todayEpoch downTo firstReductionDay) {
                val count = logsByDay[day]?.size ?: 0
                if (count <= benchmark) {
                    streak++
                } else {
                    break
                }
            }
        }

        val totalLogs = logs.size
        val triggerStats = SmokingTrigger.entries.map { trigger ->
            val count = logs.count { it.trigger == trigger }
            val pct = if (totalLogs > 0) (count.toFloat() / totalLogs.toFloat()) * 100f else 0f
            TriggerStat(trigger = trigger, count = count, percentage = pct)
        }.sortedByDescending { it.count }

        val topTrigger = triggerStats.firstOrNull { it.count > 0 }?.trigger

        val windows = listOf(
            "Morning (5–11)" to { h: Int -> h in 5..11 },
            "Afternoon (12–16)" to { h: Int -> h in 12..16 },
            "Evening (17–21)" to { h: Int -> h in 17..21 },
            "Night (22–4)" to { h: Int -> h >= 22 || h <= 4 }
        )
        val timeWindowStats = windows.map { (label, predicate) ->
            val count = logs.count { predicate(DateUtils.hourOfDay(it.timestampMillis)) }
            val pct = if (totalLogs > 0) (count.toFloat() / totalLogs.toFloat()) * 100f else 0f
            TimeWindowStat(label = label, count = count, percentage = pct)
        }
        val peakTimeWindow = timeWindowStats.maxByOrNull { it.count }
            ?.takeIf { it.count > 0 }?.label

        val level = (profile.xp / 100) + 1
        val xpInLevel = profile.xp % 100
        val rankTitle = when (level) {
            1 -> "Baseline Explorer"
            2 -> "Fresh Spark"
            3 -> "Wave Rider"
            4 -> "Clear Breather"
            5 -> "Habit Hacker"
            6 -> "Breeze Keeper"
            else -> "Air Guardian"
        }

        val healthMilestones = buildHealthMilestones(minutesSinceLastCig)
        val achievements = buildAchievements(
            profile = profile,
            isDay1Active = isDay1Active,
            totalLogs = totalLogs,
            victoriesCount = victories.size,
            totalSaved = totalSaved,
            streak = streak,
            minutesSinceLastCig = minutesSinceLastCig,
            todayCount = todayCount
        )

        val earnedFromSavings = (totalSaved * 10.0).roundToInt()
        val availableCredits = (earnedFromSavings + profile.bonusCredits - profile.spentCredits).coerceAtLeast(0)

        return DashboardSnapshot(
            profile = profile,
            isDay1Active = isDay1Active,
            todayLogs = todayLogs,
            todayCount = todayCount,
            todaySpent = todaySpent,
            avgIntervalMinutes = avgIntervalMinutes,
            dailyTarget = dailyTarget,
            todaySaved = todaySaved,
            totalSaved = totalSaved,
            projectedYearlySaved = projectedYearlySaved,
            minutesSinceLastCig = minutesSinceLastCig,
            secondsSinceLastCig = secondsSinceLastCig,
            goalStreakDays = streak,
            cravingsDefeated = victories.size,
            level = level,
            rankTitle = rankTitle,
            xpInLevel = xpInLevel,
            xpForNextLevel = 100,
            last7Days = last7Days,
            triggerStats = triggerStats,
            topTrigger = topTrigger,
            timeWindowStats = timeWindowStats,
            peakTimeWindow = peakTimeWindow,
            healthMilestones = healthMilestones,
            achievements = achievements,
            availableCredits = availableCredits,
            houseRooms = houseRooms,
            houseFurniture = houseFurniture,
            activeHouseIssues = activeHouseIssues,
            repairedRoomCount = houseRooms.count { it.isRepaired },
            ownedFurnitureCount = houseFurniture.count { it.isOwned }
        )
    }

    private fun computeDailyTarget(
        profile: UserProfile,
        todayEpoch: Long,
        effectiveBaseline: Int
    ): Int? {
        if (effectiveBaseline <= 0 && profile.goalType == GoalType.NONE) return null
        return when (profile.goalType) {
            GoalType.NONE -> (effectiveBaseline - 1).coerceAtLeast(0)
            GoalType.QUIT_BY_DATE, GoalType.REDUCE_TO_TARGET -> {
                val goalEnd = if (profile.goalType == GoalType.QUIT_BY_DATE) 0 else profile.targetCigsPerDay
                val startBaseline = effectiveBaseline.coerceAtLeast(goalEnd)
                val targetDate = profile.targetDateEpochDay
                if (targetDate != null && targetDate > profile.startDateEpochDay) {
                    val totalDays = (targetDate - profile.startDateEpochDay).coerceAtLeast(1L)
                    val elapsed = (todayEpoch - profile.startDateEpochDay).coerceIn(0L, totalDays)
                    val ratio = elapsed.toDouble() / totalDays.toDouble()
                    (startBaseline - (startBaseline - goalEnd) * ratio).roundToInt().coerceAtLeast(0)
                } else {
                    goalEnd
                }
            }
        }
    }

    private fun buildHealthMilestones(minutesSmokeFree: Long): List<HealthMilestone> {
        data class Spec(
            val id: String,
            val title: String,
            val system: String,
            val durationLabel: String,
            val targetMins: Long,
            val desc: String
        )

        val specs = listOf(
            Spec("m20", "Pulse & Pressure Drop", "Cardiovascular", "20 mins", 20L,
                "Heart rate and blood pressure start returning toward normal levels."),
            Spec("h8", "Oxygen Rebounds", "Blood Oxygen", "8 hours", 8 * 60L,
                "Carbon monoxide drops by half; oxygen delivery to muscles improves."),
            Spec("h24", "CO Cleared", "Circulation", "24 hours", 24 * 60L,
                "Carbon monoxide is eliminated and lungs begin clearing mucus."),
            Spec("h48", "Taste & Smell Wake Up", "Nerves & Senses", "48 hours", 48 * 60L,
                "Nicotine clears from the body and sensory nerve endings regenerate."),
            Spec("h72", "Airways Relax", "Respiratory", "72 hours", 72 * 60L,
                "Bronchial tubes relax, making each deep breath feel noticeably easier."),
            Spec("d14", "Circulation Surge", "Stamina", "2 weeks", 14 * 24 * 60L,
                "Blood flow improves and walking or climbing stairs feels lighter."),
            Spec("d30", "Lung Cilia Regrow", "Lung Defense", "1 month", 30 * 24 * 60L,
                "Tiny airway cilia repair themselves, reducing coughing and fatigue.")
        )

        return specs.map { spec ->
            val progress = (minutesSmokeFree.toFloat() / spec.targetMins.toFloat()).coerceIn(0f, 1f)
            val unlocked = minutesSmokeFree >= spec.targetMins
            val remaining = (spec.targetMins - minutesSmokeFree).coerceAtLeast(0L)
            HealthMilestone(
                id = spec.id,
                title = spec.title,
                bodySystem = spec.system,
                durationLabel = spec.durationLabel,
                targetMinutes = spec.targetMins,
                benefitDescription = spec.desc,
                progress = progress,
                isUnlocked = unlocked,
                remainingLabel = if (unlocked) "Unlocked" else "${DateUtils.formatDurationMinutes(remaining)} left"
            )
        }
    }

    private fun buildAchievements(
        profile: UserProfile,
        isDay1Active: Boolean,
        totalLogs: Int,
        victoriesCount: Int,
        totalSaved: Double,
        streak: Int,
        minutesSinceLastCig: Long,
        todayCount: Int
    ): List<Achievement> {
        val sym = profile.currencySymbol
        return listOf(
            Achievement(
                id = "baseline",
                title = "Baseline Detective",
                description = "Complete your Day 1 baseline tracking mission",
                xpReward = 75,
                progress = if (!isDay1Active && profile.day1BaselineCount > 0) 1f else if (totalLogs > 0) 0.5f else 0f,
                progressText = if (!isDay1Active && profile.day1BaselineCount > 0) "Done" else "Day 1",
                isUnlocked = !isDay1Active && profile.day1BaselineCount > 0,
                iconKey = "radar"
            ),
            Achievement(
                id = "first_victory",
                title = "Wave Rider",
                description = "Defeat your first craving using Craving SOS",
                xpReward = 25,
                progress = (victoriesCount / 1f).coerceIn(0f, 1f),
                progressText = "${victoriesCount.coerceAtMost(1)}/1",
                isUnlocked = victoriesCount >= 1,
                iconKey = "bolt"
            ),
            Achievement(
                id = "five_victories",
                title = "Craving Crusher",
                description = "Resist 5 cravings with personalized prompts",
                xpReward = 50,
                progress = (victoriesCount / 5f).coerceIn(0f, 1f),
                progressText = "${victoriesCount.coerceAtMost(5)}/5",
                isUnlocked = victoriesCount >= 5,
                iconKey = "shield"
            ),
            Achievement(
                id = "pattern_spotter",
                title = "Pattern Spotter",
                description = "Log 5 triggers to map your behavioral habits",
                xpReward = 40,
                progress = (totalLogs / 5f).coerceIn(0f, 1f),
                progressText = "${totalLogs.coerceAtMost(5)}/5",
                isUnlocked = totalLogs >= 5,
                iconKey = "insights"
            ),
            Achievement(
                id = "pulse_reset",
                title = "20-Minute Pulse Reset",
                description = "Stay smoke-free for 20 minutes straight",
                xpReward = 25,
                progress = (minutesSinceLastCig / 20f).coerceIn(0f, 1f),
                progressText = "${minutesSinceLastCig.coerceAtMost(20)}/20m",
                isUnlocked = minutesSinceLastCig >= 20,
                iconKey = "heart"
            ),
            Achievement(
                id = "oxygen_boost",
                title = "8-Hour Oxygen Boost",
                description = "Reach 8 hours smoke-free so oxygen levels rebound",
                xpReward = 60,
                progress = (minutesSinceLastCig / 480f).coerceIn(0f, 1f),
                progressText = "${(minutesSinceLastCig / 60).coerceAtMost(8)}/8h",
                isUnlocked = minutesSinceLastCig >= 480,
                iconKey = "air"
            ),
            Achievement(
                id = "first_savings",
                title = "Piggy Bank Starter",
                description = "Save ${DateUtils.formatCurrency(sym, 10.0)} compared to your Day 1 baseline",
                xpReward = 50,
                progress = (totalSaved / 10.0).toFloat().coerceIn(0f, 1f),
                progressText = DateUtils.formatCurrency(sym, totalSaved.coerceAtMost(10.0)),
                isUnlocked = totalSaved >= 10.0,
                iconKey = "savings"
            ),
            Achievement(
                id = "streak_3",
                title = "Three-Day Momentum",
                description = "Beat or meet your daily target 3 days in a row",
                xpReward = 100,
                progress = (streak / 3f).coerceIn(0f, 1f),
                progressText = "${streak.coerceAtMost(3)}/3d",
                isUnlocked = streak >= 3 || (!isDay1Active && profile.day1BaselineCount > 0 && todayCount < profile.day1BaselineCount && streak >= 3),
                iconKey = "trophy"
            )
        )
    }
}
