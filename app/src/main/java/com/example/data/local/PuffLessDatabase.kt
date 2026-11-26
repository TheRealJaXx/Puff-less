package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CigaretteLog
import com.example.data.model.CravingVictory
import com.example.data.model.HouseFurnitureEntity
import com.example.data.model.HouseIssueEntity
import com.example.data.model.HouseRoomEntity
import com.example.data.model.UserProfile

@Database(
    entities = [
        UserProfile::class,
        CigaretteLog::class,
        CravingVictory::class,
        HouseRoomEntity::class,
        HouseFurnitureEntity::class,
        HouseIssueEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PuffLessDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: PuffLessDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN spentCredits INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN bonusCredits INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS house_rooms (
                        roomId TEXT NOT NULL PRIMARY KEY,
                        isRepaired INTEGER NOT NULL DEFAULT 0,
                        repairCostCredits INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS house_furniture (
                        id TEXT NOT NULL PRIMARY KEY,
                        roomId TEXT NOT NULL,
                        itemName TEXT NOT NULL,
                        slotKey TEXT NOT NULL,
                        isOwned INTEGER NOT NULL DEFAULT 0,
                        colorKey TEXT NOT NULL DEFAULT 'MATCHA',
                        costCredits INTEGER NOT NULL DEFAULT 20
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS house_issues (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        roomId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        fixCostCredits INTEGER NOT NULL DEFAULT 25,
                        createdAtMillis INTEGER NOT NULL,
                        isResolved INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE user_profile SET currencySymbol = 'Bucks'")
            }
        }

        fun getInstance(context: Context): PuffLessDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PuffLessDatabase::class.java,
                    "puffless_habit_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
