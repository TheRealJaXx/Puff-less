package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val packPrice: Double,
    val cigsPerPack: Int,
    val currencySymbol: String = "Bucks",
    val goalType: GoalType = GoalType.NONE,
    val targetCigsPerDay: Int = 0,
    val targetDateEpochDay: Long? = null,
    val startDateEpochDay: Long,
    val day1Completed: Boolean = false,
    val day1BaselineCount: Int = 0,
    val xp: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val spentCredits: Int = 0,
    val bonusCredits: Int = 0
) {
    val costPerCigarette: Double
        get() = if (cigsPerPack > 0) packPrice / cigsPerPack else 0.0
}

@Entity(tableName = "cigarette_logs")
data class CigaretteLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val epochDay: Long,
    val trigger: SmokingTrigger,
    val note: String = "",
    val costAtTime: Double
)

@Entity(tableName = "craving_victories")
data class CravingVictory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val epochDay: Long,
    val trigger: SmokingTrigger,
    val promptUsed: String,
    val xpEarned: Int = 25
)

@Entity(tableName = "house_rooms")
data class HouseRoomEntity(
    @PrimaryKey val roomId: String,
    val isRepaired: Boolean = false,
    val repairCostCredits: Int
)

@Entity(tableName = "house_furniture")
data class HouseFurnitureEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val itemName: String,
    val slotKey: String,
    val isOwned: Boolean = false,
    val colorKey: String = FurnitureColor.MATCHA.name,
    val costCredits: Int = 20
)

@Entity(tableName = "house_issues")
data class HouseIssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomId: String,
    val title: String,
    val description: String,
    val fixCostCredits: Int = 25,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)
