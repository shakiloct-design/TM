package com.taskmanager.app

import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.data.local.entity.TaskCompletionEntity
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.domain.model.TaskType
import com.taskmanager.app.domain.usecase.CalculateDashboardUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateDashboardUseCaseTest {

    private val useCase = CalculateDashboardUseCase()

    private val defaultTasks = listOf(
        TaskDefinitionEntity(id = 1, name = "First Submission of Attendance", type = TaskType.SITE_WISE, displayOrder = 1, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 2, name = "Billing Done / Billing Prepared", type = TaskType.SITE_WISE, displayOrder = 2, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 3, name = "Billing Print Done / Print Given", type = TaskType.SITE_WISE, displayOrder = 3, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 4, name = "Salary Sent to Shubham", type = TaskType.SITE_WISE, displayOrder = 4, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 5, name = "Salary Received from Shubham", type = TaskType.SITE_WISE, displayOrder = 5, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 6, name = "Salary Print Done / Salary Sheet Print Given", type = TaskType.SITE_WISE, displayOrder = 6, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 7, name = "Bill Delivered", type = TaskType.SITE_WISE, displayOrder = 7, isEnabled = true, isDefault = true),
        TaskDefinitionEntity(id = 8, name = "Site Details Prepared", type = TaskType.GLOBAL, displayOrder = 8, isEnabled = true, isDefault = true)
    )

    @Test
    fun thirtyActiveSites_zeroCompletions_returns211ApplicableAnd30PendingPerSiteTask() {
        val sites = (1L..30L).map { id ->
            SiteEntity(id = id, name = "Site $id", isActive = true)
        }

        val summary = useCase(
            workMonthIso = "2026-12",
            sites = sites,
            tasks = defaultTasks,
            completions = emptyList()
        )

        assertEquals("December 2026", summary.workMonthLabel)
        assertEquals(30, summary.activeSiteCount)
        assertEquals(211, summary.totalApplicableTasks) // (30 * 7) + 1
        assertEquals(0, summary.totalCompletedTasks)
        assertEquals(211, summary.totalPendingTasks)
        assertEquals("30 Pending", summary.taskCards.first().statusLabel)
        assertEquals("1 Pending", summary.taskCards.last().statusLabel)
    }

    @Test
    fun inactiveSitesAndDisabledTasks_areExcludedFromCounts() {
        val sites = listOf(
            SiteEntity(id = 1, name = "Active A", isActive = true),
            SiteEntity(id = 2, name = "Active B", isActive = true),
            SiteEntity(id = 3, name = "Inactive C", isActive = false)
        )
        val tasks = listOf(
            defaultTasks[0], // enabled SITE_WISE
            defaultTasks[1].copy(isEnabled = false), // disabled
            defaultTasks[7]  // enabled GLOBAL
        )
        val completions = listOf(
            TaskCompletionEntity(id = 1, monthlyCycleId = 1, taskDefinitionId = 1, siteId = 1, isCompleted = true, completedAt = 100L),
            // Completion on inactive site must NOT count!
            TaskCompletionEntity(id = 2, monthlyCycleId = 1, taskDefinitionId = 1, siteId = 3, isCompleted = true, completedAt = 100L),
            // Global task completed
            TaskCompletionEntity(id = 3, monthlyCycleId = 1, taskDefinitionId = 8, siteId = null, isCompleted = true, completedAt = 200L)
        )

        val summary = useCase("2026-12", sites, tasks, completions)

        assertEquals(2, summary.activeSiteCount)
        assertEquals(3, summary.totalApplicableTasks) // (2 * 1) + 1
        assertEquals(2, summary.totalCompletedTasks)  // 1 active site + 1 global
        assertEquals(1, summary.totalPendingTasks)
        assertEquals("1 Pending", summary.taskCards[0].statusLabel)
        assertEquals("Completed", summary.taskCards[1].statusLabel)
    }

    @Test
    fun zeroActiveSites_globalTaskStillTracksIndependently() {
        val summary = useCase("2026-12", emptyList(), defaultTasks, emptyList())

        assertEquals(0, summary.activeSiteCount)
        assertEquals(1, summary.totalApplicableTasks)
        assertEquals("No Active Sites", summary.taskCards.first().statusLabel)
        assertEquals("1 Pending", summary.taskCards.last().statusLabel)
    }
}
