package com.taskmanager.app.data.local

import androidx.room.TypeConverter
import com.taskmanager.app.domain.model.TaskType
import com.taskmanager.app.domain.model.ThemeMode

class Converters {
    @TypeConverter
    fun fromTaskType(value: TaskType): String = value.name

    @TypeConverter
    fun toTaskType(value: String): TaskType = TaskType.valueOf(value)

    @TypeConverter
    fun fromThemeMode(value: ThemeMode): String = value.name

    @TypeConverter
    fun toThemeMode(value: String): ThemeMode = ThemeMode.valueOf(value)
}
