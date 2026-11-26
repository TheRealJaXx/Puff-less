package com.example

import com.example.data.analytics.AnalyticsCalculator
import com.example.data.model.CigaretteLog
import com.example.data.model.CravingVictory
import com.example.data.model.FurnitureColor
import com.example.data.model.GoalType
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.HouseRoomType
import com.example.data.model.SmokingTrigger
import com.example.data.model.UserProfile
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsCalculatorTest {

    @Test
    fun day1Baseline_tracksSpendAndInterval_withZeroSavings() {
        val now = System.currentTimeMillis()
        val today = DateUtils.currentEpochDay(now)
        val profile = UserProfile(
            packPrice = 20.0,
            cigsPerPack = 20,
            startDateEpochDay = today,
            day1Completed = false,
            day1BaselineCount = 2,
            createdAtMillis = now - 3_600_000L
        )
        val logs = listOf(
            CigaretteLog(
                id = 1,
                timestampMillis = now - 3_600_000L,
                epochDay = today,
                trigger = SmokingTrigger.CRAVING,
                costAtTime = 1.0
            ),
            CigaretteLog(
                id = 2,
                timestampMillis = now,
                epochDay = today,
                trigger = SmokingTrigger.SOCIAL_PRESSURE,
                costAtTime = 1.0
            )
        )

        val snapshot = AnalyticsCalculator.compute(
            profile = profile,
            logs = logs,
            victories = emptyList(),
            nowMillis = now
        )

        assertTrue(snapshot.isDay1Active)
        assertEquals(2, snapshot.todayCount)
        assertEquals(2.0, snapshot.todaySpent, 0.01)
        assertEquals(60L, snapshot.avgIntervalMinutes)
        assertEquals(0.0, snapshot.totalSaved, 0.01)
    }

    @Test
    fun postDay1Reduction_calculatesMoneySavedStreakAndTriggers() {
        val now = System.currentTimeMillis()
        val today = DateUtils.currentEpochDay(now)
        val day1 = today - 2L
        val day2 = today - 1L

        val profile = UserProfile(
            packPrice = 10.0,
            cigsPerPack = 10, // $1.00 per cig
            goalType = GoalType.QUIT_BY_DATE,
            targetCigsPerDay = 0,
            targetDateEpochDay = today + 8L,
            startDateEpochDay = day1,
            day1Completed = true,
            day1BaselineCount = 10,
            xp = 150,
            createdAtMillis = now - 48 * 3_600_000L
        )

        val logs = listOf(
            // Day 2: 6 cigs (saved 4 * $1 = $4)
            CigaretteLog(id = 1, timestampMillis = now - 30 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.CONVENIENCE, costAtTime = 1.0),
            CigaretteLog(id = 2, timestampMillis = now - 29 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.CONVENIENCE, costAtTime = 1.0),
            CigaretteLog(id = 3, timestampMillis = now - 28 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.CRAVING, costAtTime = 1.0),
            CigaretteLog(id = 4, timestampMillis = now - 27 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.SOCIAL_PRESSURE, costAtTime = 1.0),
            CigaretteLog(id = 5, timestampMillis = now - 26 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.CONVENIENCE, costAtTime = 1.0),
            CigaretteLog(id = 6, timestampMillis = now - 25 * 3_600_000L, epochDay = day2, trigger = SmokingTrigger.STRESS, costAtTime = 1.0),
            // Today: 2 cigs (saved 8 * $1 = $8)
            CigaretteLog(id = 7, timestampMillis = now - 2 * 3_600_000L, epochDay = today, trigger = SmokingTrigger.CONVENIENCE, costAtTime = 1.0),
            CigaretteLog(id = 8, timestampMillis = now - 30 * 60_000L, epochDay = today, trigger = SmokingTrigger.CRAVING, costAtTime = 1.0)
        )

        val victories = listOf(
            CravingVictory(id = 1, timestampMillis = now - 10_000L, epochDay = today, trigger = SmokingTrigger.CRAVING, promptUsed = "Breathe")
        )

        val snapshot = AnalyticsCalculator.compute(
            profile = profile,
            logs = logs,
            victories = victories,
            nowMillis = now
        )

        assertFalse(snapshot.isDay1Active)
        assertEquals(8.0, snapshot.todaySaved, 0.01)
        assertEquals(12.0, snapshot.totalSaved, 0.01)
        assertEquals(SmokingTrigger.CONVENIENCE, snapshot.topTrigger)
        assertEquals(1, snapshot.cravingsDefeated)
        assertEquals(2, snapshot.level)
        assertEquals(30L, snapshot.minutesSinceLastCig)
        assertTrue(snapshot.healthMilestones.first { it.id == "m20" }.isUnlocked)
        assertTrue(snapshot.achievements.first { it.id == "first_savings" }.isUnlocked)
    }

    @Test
    fun houseEconomy_calculatesAvailableCreditsRoomsFurnitureAndIssues() {
        val now = System.currentTimeMillis()
        val today = DateUtils.currentEpochDay(now)
        val profile = UserProfile(
            packPrice = 10.0,
            cigsPerPack = 10,
            startDateEpochDay = today - 1L,
            day1Completed = true,
            day1BaselineCount = 10,
            bonusCredits = 90,
            spentCredits = 55,
            createdAtMillis = now - 24 * 3_600_000L
        )
        // Today: 0 cigs logged -> saved $10.00 -> 100 savings credits + 90 bonus - 55 spent = 135 CR
        val rooms = listOf(
            HouseRoomEntity(HouseRoomType.LOUNGE.name, isRepaired = true, repairCostCredits = 30),
            HouseRoomEntity(HouseRoomType.DINING.name, isRepaired = false, repairCostCredits = 30)
        )
        val furniture = listOf(
            HouseFurnitureEntity("lounge_sofa", HouseRoomType.LOUNGE.name, "Low Sofa", "PRIMARY", isOwned = true, colorKey = FurnitureColor.SAKURA.name, costCredits = 20),
            HouseFurnitureEntity("lounge_rug", HouseRoomType.LOUNGE.name, "Woven Rug", "SECONDARY", isOwned = false, colorKey = FurnitureColor.MATCHA.name, costCredits = 15)
        )
        val issues = listOf(
            HouseIssueEntity(id = 1L, roomId = HouseRoomType.LOUNGE.name, title = "Dusty Floorboards", description = "Clean up smoke residue.", fixCostCredits = 25, isResolved = false)
        )

        val snapshot = AnalyticsCalculator.compute(
            profile = profile,
            logs = emptyList(),
            victories = emptyList(),
            houseRooms = rooms,
            houseFurniture = furniture,
            activeHouseIssues = issues,
            nowMillis = now
        )

        assertEquals(10.0, snapshot.totalSaved, 0.01)
        assertEquals(135, snapshot.availableCredits)
        assertEquals(1, snapshot.repairedRoomCount)
        assertEquals(1, snapshot.ownedFurnitureCount)
        assertEquals(1, snapshot.activeHouseIssues.size)
        assertEquals("Bucks", profile.currencySymbol)
        assertEquals("12.50 Bucks", DateUtils.formatCurrency(profile.currencySymbol, 12.5))
        assertEquals(
            "Save 10.00 Bucks compared to your Day 1 baseline",
            snapshot.achievements.first { it.id == "first_savings" }.description
        )
    }
}
