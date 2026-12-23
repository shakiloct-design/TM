package com.taskmanager.app.data.repository

import androidx.room.withTransaction
import com.taskmanager.app.data.local.TaskManagerDatabase
import com.taskmanager.app.data.local.entity.MonthlyCycleEntity
import com.taskmanager.app.domain.usecase.MonthlyCycleResetGateway
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

class MonthlyCycleRepository(
    private val database: TaskManagerDatabase
) : MonthlyCycleResetGateway {

    private val cycleDao = database.monthlyCycleDao()
    private val completionDao = database.taskCompletionDao()

    fun observeActiveCycle(): Flow<MonthlyCycleEntity?> = cycleDao.observeActiveCycle()

    suspend fun ensureActiveCycleExists(): MonthlyCycleEntity {
        val existing = cycleDao.getActiveCycle()
        if (existing != null) return existing

        // Work performed early in a month typically tracks the previous calendar month.
        val defaultMonth = YearMonth.now().minusMonths(1).toString()
        val id = cycleDao.insertCycle(
            MonthlyCycleEntity(
                monthYear = defaultMonth,
                createdAt = System.currentTimeMillis(),
                isActive = true
            )
        )
        return MonthlyCycleEntity(id = id, monthYear = defaultMonth, isActive = true)
    }

    override suspend fun resetCycleAtomically(newMonthYear: String) {
        database.withTransaction {
            completionDao.deleteAllCompletions()
            cycleDao.deleteAllCycles()
            cycleDao.insertCycle(
                MonthlyCycleEntity(
                    monthYear = newMonthYear,
                    createdAt = System.currentTimeMillis(),
                    isActive = true
                )
            )
        }
    }
}
