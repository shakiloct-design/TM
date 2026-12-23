package com.taskmanager.app.domain.usecase

interface MonthlyCycleResetGateway {
    suspend fun resetCycleAtomically(newMonthYear: String)
}

/**
 * Starts a new monthly work cycle.
 *
 * Guarantees:
 * - All previous task completion records are permanently removed to keep only one month locally.
 * - Registered sites (active and inactive) remain saved for the new month.
 * - Task definitions (default and custom) remain saved for the new month.
 */
class ResetMonthlyCycleUseCase(
    private val gateway: MonthlyCycleResetGateway
) {
    suspend operator fun invoke(newMonthYear: String) {
        val trimmed = newMonthYear.trim()
        require(Regex("""^\d{4}-(0[1-9]|1[0-2])$""").matches(trimmed)) {
            "Month must follow YYYY-MM format (e.g., 2026-12)."
        }
        gateway.resetCycleAtomically(trimmed)
    }
}
