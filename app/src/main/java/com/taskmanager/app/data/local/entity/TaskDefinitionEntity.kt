package com.taskmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.taskmanager.app.domain.model.TaskType

@Entity(
    tableName = "task_definitions",
    indices = [
        Index(value = ["display_order"]),
        Index(value = ["is_enabled"])
    ]
)
data class TaskDefinitionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val type: TaskType,
    @ColumnInfo(name = "display_order")
    val displayOrder: Int,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false
)
