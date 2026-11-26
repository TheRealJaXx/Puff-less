package com.example.data.repository

import com.example.data.local.HabitDao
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
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class HabitRepository(private val dao: HabitDao) {
    val profile: Flow<UserProfile?> = dao.observeProfile()
    val cigaretteLogs: Flow<List<CigaretteLog>> = dao.observeAllCigaretteLogs()
    val cravingVictories: Flow<List<CravingVictory>> = dao.observeAllCravingVictories()
    val houseRooms: Flow<List<HouseRoomEntity>> = dao.observeHouseRooms()
    val houseFurniture: Flow<List<HouseFurnitureEntity>> = dao.observeHouseFurniture()
    val activeHouseIssues: Flow<List<HouseIssueEntity>> = dao.observeActiveHouseIssues()

    suspend fun ensureHouseSeeded() {
        if (dao.getHouseRoomCount() > 0) return

        val rooms = HouseRoomType.entries.map { room ->
            HouseRoomEntity(
                roomId = room.name,
                isRepaired = false,
                repairCostCredits = room.repairCostCredits
            )
        }
        dao.insertHouseRooms(rooms)

        val defaultFurniture = listOf(
            // Lounge
            HouseFurnitureEntity("LOUNGE_PRIMARY", HouseRoomType.LOUNGE.name, "Low Sofa", "PRIMARY", false, FurnitureColor.MATCHA.name, 20),
            HouseFurnitureEntity("LOUNGE_SECONDARY", HouseRoomType.LOUNGE.name, "Woven Rug", "SECONDARY", false, FurnitureColor.HINOKI.name, 15),
            HouseFurnitureEntity("LOUNGE_ACCENT", HouseRoomType.LOUNGE.name, "Paper Floor Lamp", "ACCENT", false, FurnitureColor.SAKURA.name, 15),
            // Dining
            HouseFurnitureEntity("DINING_PRIMARY", HouseRoomType.DINING.name, "Timber Table", "PRIMARY", false, FurnitureColor.HINOKI.name, 20),
            HouseFurnitureEntity("DINING_SECONDARY", HouseRoomType.DINING.name, "Dining Chairs", "SECONDARY", false, FurnitureColor.MATCHA.name, 15),
            HouseFurnitureEntity("DINING_ACCENT", HouseRoomType.DINING.name, "Pendant Lantern", "ACCENT", false, FurnitureColor.SAKURA.name, 15),
            // Study
            HouseFurnitureEntity("STUDY_PRIMARY", HouseRoomType.STUDY.name, "Writing Desk", "PRIMARY", false, FurnitureColor.HINOKI.name, 20),
            HouseFurnitureEntity("STUDY_SECONDARY", HouseRoomType.STUDY.name, "Bookcase", "SECONDARY", false, FurnitureColor.INDIGO.name, 20),
            HouseFurnitureEntity("STUDY_ACCENT", HouseRoomType.STUDY.name, "Reading Lamp", "ACCENT", false, FurnitureColor.MATCHA.name, 15),
            // Bathroom
            HouseFurnitureEntity("BATHROOM_PRIMARY", HouseRoomType.BATHROOM.name, "Cedar Soaking Tub", "PRIMARY", false, FurnitureColor.HINOKI.name, 25),
            HouseFurnitureEntity("BATHROOM_SECONDARY", HouseRoomType.BATHROOM.name, "Stone Vanity", "SECONDARY", false, FurnitureColor.CHARCOAL.name, 20),
            HouseFurnitureEntity("BATHROOM_ACCENT", HouseRoomType.BATHROOM.name, "Linen Bath Mat", "ACCENT", false, FurnitureColor.MATCHA.name, 10),
            // Bedroom 1
            HouseFurnitureEntity("BEDROOM_1_PRIMARY", HouseRoomType.BEDROOM_1.name, "Platform Futon", "PRIMARY", false, FurnitureColor.INDIGO.name, 25),
            HouseFurnitureEntity("BEDROOM_1_SECONDARY", HouseRoomType.BEDROOM_1.name, "Tansu Dresser", "SECONDARY", false, FurnitureColor.HINOKI.name, 20),
            HouseFurnitureEntity("BEDROOM_1_ACCENT", HouseRoomType.BEDROOM_1.name, "Shoji Drapes", "ACCENT", false, FurnitureColor.SAKURA.name, 15),
            // Bedroom 2
            HouseFurnitureEntity("BEDROOM_2_PRIMARY", HouseRoomType.BEDROOM_2.name, "Guest Daybed", "PRIMARY", false, FurnitureColor.MATCHA.name, 25),
            HouseFurnitureEntity("BEDROOM_2_SECONDARY", HouseRoomType.BEDROOM_2.name, "Side Table", "SECONDARY", false, FurnitureColor.HINOKI.name, 15),
            HouseFurnitureEntity("BEDROOM_2_ACCENT", HouseRoomType.BEDROOM_2.name, "Accent Cushion", "ACCENT", false, FurnitureColor.SAKURA.name, 10)
        )
        dao.insertHouseFurniture(defaultFurniture)
    }

    suspend fun createInitialProfile(
        packPrice: Double,
        cigsPerPack: Int,
        currencySymbol: String,
        goalType: GoalType,
        targetCigsPerDay: Int,
        targetDateEpochDay: Long?
    ) {
        val today = DateUtils.currentEpochDay()
        val profile = UserProfile(
            id = 1,
            packPrice = packPrice,
            cigsPerPack = cigsPerPack,
            currencySymbol = currencySymbol,
            goalType = goalType,
            targetCigsPerDay = targetCigsPerDay,
            targetDateEpochDay = targetDateEpochDay,
            startDateEpochDay = today,
            day1Completed = false,
            day1BaselineCount = 0,
            xp = 50,
            spentCredits = 0,
            bonusCredits = 40 // Starter Sanctuary Credits so the user can explore immediately
        )
        dao.upsertProfile(profile)
        ensureHouseSeeded()
    }

    suspend fun updatePackAndGoal(
        packPrice: Double,
        cigsPerPack: Int,
        currencySymbol: String,
        goalType: GoalType,
        targetCigsPerDay: Int,
        targetDateEpochDay: Long?
    ) {
        val existing = dao.getProfile() ?: return
        dao.upsertProfile(
            existing.copy(
                packPrice = packPrice,
                cigsPerPack = cigsPerPack,
                currencySymbol = currencySymbol,
                goalType = goalType,
                targetCigsPerDay = targetCigsPerDay,
                targetDateEpochDay = targetDateEpochDay
            )
        )
    }

    /**
     * Logs a cigarette and returns an optional [HouseIssueEntity] title if the log triggered a relapse mishap.
     */
    suspend fun logCigarette(trigger: SmokingTrigger, note: String = ""): String? {
        val profile = dao.getProfile() ?: return null
        ensureHouseSeeded()
        val now = System.currentTimeMillis()
        val epochDay = DateUtils.currentEpochDay(now)
        dao.insertCigaretteLog(
            CigaretteLog(
                timestampMillis = now,
                epochDay = epochDay,
                trigger = trigger,
                note = note.trim(),
                costAtTime = profile.costPerCigarette
            )
        )

        val isDay1 = !profile.day1Completed && epochDay == profile.startDateEpochDay
        val xpBonus = if (isDay1) 10 else 5
        val updatedBaseline = if (isDay1) profile.day1BaselineCount + 1 else profile.day1BaselineCount
        dao.upsertProfile(
            profile.copy(
                day1BaselineCount = updatedBaseline,
                xp = profile.xp + xpBonus
            )
        )

        if (!isDay1 && profile.day1BaselineCount > 0) {
            val todayCount = dao.getLogsForDay(epochDay).size
            val dailyLimit = computeDailyTargetForRelapse(profile, epochDay)
            if (todayCount > dailyLimit) {
                val issue = createRelapseIssue(trigger)
                dao.insertHouseIssue(issue)
                return issue.title
            }
        }
        return null
    }

    private fun computeDailyTargetForRelapse(profile: UserProfile, todayEpoch: Long): Int {
        return when (profile.goalType) {
            GoalType.NONE -> (profile.day1BaselineCount - 1).coerceAtLeast(0)
            GoalType.QUIT_BY_DATE, GoalType.REDUCE_TO_TARGET -> {
                val goalEnd = if (profile.goalType == GoalType.QUIT_BY_DATE) 0 else profile.targetCigsPerDay
                val startBaseline = profile.day1BaselineCount.coerceAtLeast(goalEnd)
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

    private fun createRelapseIssue(trigger: SmokingTrigger): HouseIssueEntity {
        val rooms = HouseRoomType.entries
        val room = rooms.random()
        val catalog = when (room) {
            HouseRoomType.LOUNGE -> "Cracked Shoji Screen" to "Smoke haze rattled the ${room.displayName} shoji lattice."
            HouseRoomType.DINING -> "Flickering Paper Lantern" to "A wiring dip dimmed the ${room.displayName} lantern."
            HouseRoomType.STUDY -> "Drafty Window Latch" to "A loose sash let cold wind into the ${room.displayName}."
            HouseRoomType.BATHROOM -> "Leaky Cedar Pipe" to "A pipe joint started dripping inside the ${room.displayName}."
            HouseRoomType.BEDROOM_1 -> "Loose Roof Tile" to "A wind gust shifted a tile above ${room.displayName}."
            HouseRoomType.BEDROOM_2 -> "Scuffed Tatami Edge" to "Wear & tear frayed the woven mat in ${room.displayName}."
        }
        return HouseIssueEntity(
            roomId = room.name,
            title = catalog.first,
            description = "${catalog.second} (${trigger.displayName} relapse)",
            fixCostCredits = 25
        )
    }

    suspend fun deleteCigaretteLog(log: CigaretteLog) {
        dao.deleteCigaretteLog(log.id)
        val profile = dao.getProfile() ?: return
        if (!profile.day1Completed && log.epochDay == profile.startDateEpochDay) {
            dao.upsertProfile(
                profile.copy(day1BaselineCount = (profile.day1BaselineCount - 1).coerceAtLeast(0))
            )
        }
    }

    suspend fun completeDay1Baseline(explicitCount: Int) {
        val profile = dao.getProfile() ?: return
        if (profile.day1Completed) return
        ensureHouseSeeded()
        val safeBaseline = explicitCount.coerceAtLeast(1)
        dao.upsertProfile(
            profile.copy(
                day1Completed = true,
                day1BaselineCount = safeBaseline,
                xp = profile.xp + 75,
                bonusCredits = profile.bonusCredits + 50
            )
        )
    }

    suspend fun logCravingVictory(trigger: SmokingTrigger, promptUsed: String) {
        val profile = dao.getProfile() ?: return
        ensureHouseSeeded()
        val now = System.currentTimeMillis()
        val epochDay = DateUtils.currentEpochDay(now)
        val xpEarned = 25
        val creditBonus = 15
        dao.insertCravingVictory(
            CravingVictory(
                timestampMillis = now,
                epochDay = epochDay,
                trigger = trigger,
                promptUsed = promptUsed,
                xpEarned = xpEarned
            )
        )
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + xpEarned,
                bonusCredits = profile.bonusCredits + creditBonus
            )
        )
    }

    suspend fun repairRoom(roomType: HouseRoomType, availableCredits: Int): Boolean {
        val profile = dao.getProfile() ?: return false
        val room = dao.getHouseRoom(roomType.name) ?: return false
        if (room.isRepaired || availableCredits < room.repairCostCredits) return false

        dao.upsertHouseRoom(room.copy(isRepaired = true))
        dao.upsertProfile(
            profile.copy(
                spentCredits = profile.spentCredits + room.repairCostCredits,
                xp = profile.xp + 40
            )
        )
        return true
    }

    suspend fun buyOrRecolorFurniture(
        itemId: String,
        color: FurnitureColor,
        availableCredits: Int
    ): Boolean {
        val profile = dao.getProfile() ?: return false
        val item = dao.getFurnitureItem(itemId) ?: return false
        val cost = if (!item.isOwned) item.costCredits else 0
        if (availableCredits < cost) return false

        dao.upsertHouseFurniture(
            item.copy(
                isOwned = true,
                colorKey = color.name
            )
        )
        if (cost > 0) {
            dao.upsertProfile(
                profile.copy(
                    spentCredits = profile.spentCredits + cost,
                    xp = profile.xp + 20
                )
            )
        }
        return true
    }

    suspend fun fixIssueWithCredits(issueId: Long, availableCredits: Int): Boolean {
        val profile = dao.getProfile() ?: return false
        val issue = dao.getHouseIssue(issueId) ?: return false
        if (issue.isResolved || availableCredits < issue.fixCostCredits) return false

        dao.resolveHouseIssue(issueId)
        dao.upsertProfile(
            profile.copy(
                spentCredits = profile.spentCredits + issue.fixCostCredits,
                xp = profile.xp + 15
            )
        )
        return true
    }

    suspend fun fixIssueWithAd(issueId: Long): Boolean {
        val issue = dao.getHouseIssue(issueId) ?: return false
        if (issue.isResolved) return false
        dao.resolveHouseIssue(issueId)
        return true
    }

    suspend fun resetAllData() {
        dao.clearCigaretteLogs()
        dao.clearCravingVictories()
        dao.clearHouseIssues()
        dao.clearHouseFurniture()
        dao.clearHouseRooms()
        dao.clearProfile()
    }
}
