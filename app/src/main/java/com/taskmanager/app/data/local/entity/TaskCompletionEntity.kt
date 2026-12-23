package com.taskmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "task_completions",
    foreignKeys = [
        ForeignKey(
            entity = MonthlyCycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["monthly_cycle_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_definition_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["site_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["monthly_cycle_id"]),
        Index(value = ["task_definition_id"]),
        Index(value = ["site_id"]),
        Index(value = ["monthly_cycle_id", "task_definition_id", "site_id"], unique = true)
    ]
)
data class TaskCompletionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "monthly_cycle_id")
    val monthlyCycleId: Long,
    @ColumnInfo(name = "task_definition_id")
    val taskDefinitionId: Long,
    @ColumnInfo(name = "site_id")
    val siteId: Long?, // Null for GLOBAL tasks (e.g., Task 8: Site Details Prepared)
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null
)
