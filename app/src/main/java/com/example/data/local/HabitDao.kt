package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CigaretteLog
import com.example.data.model.CravingVictory
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)

    @Query("SELECT * FROM cigarette_logs ORDER BY timestampMillis DESC")
    fun observeAllCigaretteLogs(): Flow<List<CigaretteLog>>

    @Query("SELECT * FROM cigarette_logs WHERE epochDay = :epochDay")
    suspend fun getLogsForDay(epochDay: Long): List<CigaretteLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCigaretteLog(log: CigaretteLog): Long

    @Query("DELETE FROM cigarette_logs WHERE id = :id")
    suspend fun deleteCigaretteLog(id: Long)

    @Query("SELECT * FROM craving_victories ORDER BY timestampMillis DESC")
    fun observeAllCravingVictories(): Flow<List<CravingVictory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCravingVictory(victory: CravingVictory): Long

    // House Rooms, Furniture, and Relapse Issues
    @Query("SELECT * FROM house_rooms")
    fun observeHouseRooms(): Flow<List<HouseRoomEntity>>

    @Query("SELECT COUNT(*) FROM house_rooms")
    suspend fun getHouseRoomCount(): Int

    @Query("SELECT * FROM house_rooms WHERE roomId = :roomId")
    suspend fun getHouseRoom(roomId: String): HouseRoomEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHouseRooms(rooms: List<HouseRoomEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHouseRoom(room: HouseRoomEntity)

    @Query("SELECT * FROM house_furniture")
    fun observeHouseFurniture(): Flow<List<HouseFurnitureEntity>>

    @Query("SELECT * FROM house_furniture WHERE id = :id")
    suspend fun getFurnitureItem(id: String): HouseFurnitureEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHouseFurniture(items: List<HouseFurnitureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHouseFurniture(item: HouseFurnitureEntity)

    @Query("SELECT * FROM house_issues WHERE isResolved = 0 ORDER BY createdAtMillis DESC")
    fun observeActiveHouseIssues(): Flow<List<HouseIssueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHouseIssue(issue: HouseIssueEntity): Long

    @Query("UPDATE house_issues SET isResolved = 1 WHERE id = :issueId")
    suspend fun resolveHouseIssue(issueId: Long)

    @Query("SELECT * FROM house_issues WHERE id = :issueId")
    suspend fun getHouseIssue(issueId: Long): HouseIssueEntity?

    @Query("DELETE FROM cigarette_logs")
    suspend fun clearCigaretteLogs()

    @Query("DELETE FROM craving_victories")
    suspend fun clearCravingVictories()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM house_rooms")
    suspend fun clearHouseRooms()

    @Query("DELETE FROM house_furniture")
    suspend fun clearHouseFurniture()

    @Query("DELETE FROM house_issues")
    suspend fun clearHouseIssues()
}
