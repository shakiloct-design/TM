package com.taskmanager.app.di

import android.content.Context
import com.taskmanager.app.data.local.TaskManagerDatabase
import com.taskmanager.app.data.repository.MonthlyCycleRepository
import com.taskmanager.app.data.repository.SettingsRepository
import com.taskmanager.app.data.repository.SiteRepository
import com.taskmanager.app.data.repository.TaskRepository
import com.taskmanager.app.domain.usecase.CalculateDashboardUseCase
import com.taskmanager.app.domain.usecase.ResetMonthlyCycleUseCase
import com.taskmanager.app.security.BiometricAuthManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Lightweight manual dependency container. Recreated cleanly after permanent "Erase All Data".
 */
class AppContainer(private val appContext: Context) {

    @Volatile
    var database: TaskManagerDatabase = TaskManagerDatabase.build(appContext)
        private set

    var siteRepository: SiteRepository = SiteRepository(database.siteDao())
        private set

    var taskRepository: TaskRepository = TaskRepository(
        database.taskDefinitionDao(),
        database.taskCompletionDao()
    )
        private set

    var monthlyCycleRepository: MonthlyCycleRepository = MonthlyCycleRepository(database)
        private set

    var settingsRepository: SettingsRepository = SettingsRepository(database.appSettingsDao())
        private set

    val biometricAuthManager: BiometricAuthManager = BiometricAuthManager(appContext)
    val calculateDashboardUseCase: CalculateDashboardUseCase = CalculateDashboardUseCase()

    var resetMonthlyCycleUseCase: ResetMonthlyCycleUseCase =
        ResetMonthlyCycleUseCase(monthlyCycleRepository)
        private set

    init {
        CoroutineScope(Dispatchers.IO).launch {
            TaskManagerDatabase.seedDefaultsIfEmpty(database)
            monthlyCycleRepository.ensureActiveCycleExists()
        }
    }

    /**
     * Permanently deletes the Room database file, clears SharedPreferences,
     * and rebuilds a fresh blank database seeded only with the 8 default tasks.
     */
    suspend fun eraseAllAppDataPermanently() {
        database.close()
        TaskManagerDatabase.deleteDatabaseFiles(appContext)
        appContext.getSharedPreferences("task_manager_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        database = TaskManagerDatabase.build(appContext)
        siteRepository = SiteRepository(database.siteDao())
        taskRepository = TaskRepository(database.taskDefinitionDao(), database.taskCompletionDao())
        monthlyCycleRepository = MonthlyCycleRepository(database)
        settingsRepository = SettingsRepository(database.appSettingsDao())
        resetMonthlyCycleUseCase = ResetMonthlyCycleUseCase(monthlyCycleRepository)

        TaskManagerDatabase.seedDefaultsIfEmpty(database)
        monthlyCycleRepository.ensureActiveCycleExists()
    }
}
