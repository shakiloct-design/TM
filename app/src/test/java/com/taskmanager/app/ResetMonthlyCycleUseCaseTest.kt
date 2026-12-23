package com.taskmanager.app

import com.taskmanager.app.domain.usecase.MonthlyCycleResetGateway
import com.taskmanager.app.domain.usecase.ResetMonthlyCycleUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeMonthlyCycleResetGateway : MonthlyCycleResetGateway {
    var activeMonth: String = "2026-12"
    val sites = mutableListOf("Apex Industrial Park", "Bajaj Logistics Hub")
    val taskDefinitions = mutableListOf("First Submission of Attendance", "Site Details Prepared")
    val completions = mutableListOf("1:1", "1:2", "8:global")

    override suspend fun resetCycleAtomically(newMonthYear: String) {
        completions.clear()
        activeMonth = newMonthYear
    }
}

class ResetMonthlyCycleUseCaseTest {

    @Test
    fun validReset_clearsCompletions_preservesSitesAndTasks_switchesMonth() = runTest {
        val fake = FakeMonthlyCycleResetGateway()
        val useCase = ResetMonthlyCycleUseCase(fake)

        useCase("2027-01")

        assertEquals("2027-01", fake.activeMonth)
        assertTrue(fake.completions.isEmpty())
        assertEquals(2, fake.sites.size)
        assertEquals(2, fake.taskDefinitions.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidMonthFormat_throwsIllegalArgument() = runTest {
        val fake = FakeMonthlyCycleResetGateway()
        val useCase = ResetMonthlyCycleUseCase(fake)

        useCase("December 2026")
    }
}
