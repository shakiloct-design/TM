package com.taskmanager.app.domain.model

data class SiteTaskItem(
    val taskId: Long,
    val taskName: String,
    val displayOrder: Int,
    val isDefault: Boolean,
    val isCompleted: Boolean,
    val completedAt: Long?
)

data class TaskSiteStatusItem(
    val siteId: Long,
    val siteName: String,
    val siteCode: String,
    val location: String,
    val isCompleted: Boolean,
    val completedAt: Long?
)
