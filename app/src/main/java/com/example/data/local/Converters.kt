package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.GoalType
import com.example.data.model.SmokingTrigger

class Converters {
    @TypeConverter
    fun fromTrigger(trigger: SmokingTrigger): String = trigger.name

    @TypeConverter
    fun toTrigger(value: String): SmokingTrigger =
        SmokingTrigger.entries.firstOrNull { it.name == value } ?: SmokingTrigger.CRAVING

    @TypeConverter
    fun fromGoalType(goalType: GoalType): String = goalType.name

    @TypeConverter
    fun toGoalType(value: String): GoalType =
        GoalType.entries.firstOrNull { it.name == value } ?: GoalType.NONE
}
