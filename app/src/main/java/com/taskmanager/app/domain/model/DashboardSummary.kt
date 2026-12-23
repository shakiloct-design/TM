package com.taskmanager.app.domain.model

data class DashboardTaskCardState(
    val taskId: Long,
    val name: String,
    val type: TaskType,
    val displayOrder: Int,
    val pendingCount: Int,
    val completedCount: Int,
    val totalApplicableCount: Int,
    val isDefault: Boolean
) {
    val isFullyCompleted: Boolean
        get() = totalApplicableCount > 0 && pendingCount == 0

    val statusLabel: String
        get() = when {
            type == TaskType.GLOBAL && completedCount >= 1 -> "Completed"
            type == TaskType.GLOBAL -> "1 Pending"
            totalApplicableCount == 0 -> "No Active Sites"
            pendingCount == 0 -> "Completed"
            else -> "$pendingCount Pending"
        }
}

data class DashboardSummary(
    val workMonthLabel: String,
    val processingHint: String,
    val activeSiteCount: Int,
    val totalApplicableTasks: Int,
    val totalCompletedTasks: Int,
    val taskCards: List<DashboardTaskCardState>
) {
    val totalPendingTasks: Int
        get() = (totalApplicableTasks - totalCompletedTasks).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (totalApplicableTasks == 0) 0f
        else totalCompletedTasks.toFloat() / totalApplicableTasks.toFloat()
}
