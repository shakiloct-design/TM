package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.DashboardSummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val container: AppContainer
) : ViewModel() {

    val dashboardState: StateFlow<DashboardSummary?> = container.monthlyCycleRepository
        .observeActiveCycle()
        .flatMapLatest { cycle ->
            if (cycle == null) {
                flowOf(null)
            } else {
                combine(
                    container.siteRepository.observeAllSites(),
                    container.taskRepository.observeAllTasks(),
                    container.taskRepository.observeCompletionsForCycle(cycle.id)
                ) { sites, tasks, completions ->
                    container.calculateDashboardUseCase(
                        workMonthIso = cycle.monthYear,
                        sites = sites,
                        tasks = tasks,
                        completions = completions
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun loadDebugDemoSites() {
        viewModelScope.launch {
            container.siteRepository.seedDebugDemoSitesIfAllowed()
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DashboardViewModel(container) as T
                }
            }
    }
}
