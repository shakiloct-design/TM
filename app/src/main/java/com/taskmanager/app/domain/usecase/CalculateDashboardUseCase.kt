package com.taskmanager.app.domain.usecase

import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.data.local.entity.TaskCompletionEntity
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.domain.model.DashboardSummary
import com.taskmanager.app.domain.model.DashboardTaskCardState
import com.taskmanager.app.domain.model.TaskType
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class CalculateDashboardUseCase {

    operator fun invoke(
        workMonthIso: String,
        sites: List<SiteEntity>,
        tasks: List<TaskDefinitionEntity>,
        completions: List<TaskCompletionEntity>
    ): DashboardSummary {
        val activeSites = sites.filter { it.isActive }
        val activeSiteIds = activeSites.map { it.id }.toSet()
        val enabledTasks = tasks.filter { it.isEnabled }.sortedBy { it.displayOrder }

        val completedSiteKeys = completions
            .asSequence()
            .filter { it.isCompleted && it.siteId != null && it.siteId in activeSiteIds }
            .map { it.taskDefinitionId to it.siteId!! }
            .toSet()

        val completedGlobalTaskIds = completions
            .asSequence()
            .filter { it.isCompleted && it.siteId == null }
            .map { it.taskDefinitionId }
            .toSet()

        var totalApplicable = 0
        var totalCompleted = 0

        val cards = enabledTasks.map { task ->
            when (task.type) {
                TaskType.SITE_WISE -> {
                    val applicable = activeSites.size
                    val completed = activeSiteIds.count { siteId ->
                        (task.id to siteId) in completedSiteKeys
                    }
                    val pending = (applicable - completed).coerceAtLeast(0)
                    totalApplicable += applicable
                    totalCompleted += completed
                    DashboardTaskCardState(
                        taskId = task.id,
                        name = task.name,
                        type = TaskType.SITE_WISE,
                        displayOrder = task.displayOrder,
                        pendingCount = pending,
                        completedCount = completed,
                        totalApplicableCount = applicable,
                        isDefault = task.isDefault
                    )
                }

                TaskType.GLOBAL -> {
                    val applicable = 1
                    val completed = if (task.id in completedGlobalTaskIds) 1 else 0
                    val pending = applicable - completed
                    totalApplicable += applicable
                    totalCompleted += completed
                    DashboardTaskCardState(
                        taskId = task.id,
                        name = task.name,
                        type = TaskType.GLOBAL,
                        displayOrder = task.displayOrder,
                        pendingCount = pending,
                        completedCount = completed,
                        totalApplicableCount = applicable,
                        isDefault = task.isDefault
                    )
                }
            }
        }

        val (monthLabel, processingHint) = formatMonthLabels(workMonthIso)

        return DashboardSummary(
            workMonthLabel = monthLabel,
            processingHint = processingHint,
            activeSiteCount = activeSites.size,
            totalApplicableTasks = totalApplicable,
            totalCompletedTasks = totalCompleted,
            taskCards = cards
        )
    }

    companion object {
        private val displayFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

        fun formatMonthLabels(isoYearMonth: String): Pair<String, String> {
            return try {
                val ym = YearMonth.parse(isoYearMonth)
                val next = ym.plusMonths(1)
                val label = ym.format(displayFormatter)
                val hint = "Typically processed 1st–12th ${next.format(displayFormatter)}"
                label to hint
            } catch (_: Exception) {
                isoYearMonth to "Monthly work cycle"
            }
        }
    }
}
