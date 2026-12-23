package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.SiteTaskItem
import com.taskmanager.app.domain.model.TaskType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SiteDetailUiState(
    val site: SiteEntity? = null,
    val cycleId: Long = 0L,
    val workMonth: String = "",
    val tasks: List<SiteTaskItem> = emptyList()
) {
    val completedCount: Int get() = tasks.count { it.isCompleted }
    val totalCount: Int get() = tasks.size
}

@OptIn(ExperimentalCoroutinesApi::class)
class SiteDetailViewModel(
    private val container: AppContainer,
    private val siteId: Long
) : ViewModel() {

    val uiState: StateFlow<SiteDetailUiState> = container.monthlyCycleRepository
        .observeActiveCycle()
        .flatMapLatest { cycle ->
            if (cycle == null) {
                flowOf(SiteDetailUiState())
            } else {
                combine(
                    container.siteRepository.observeSiteById(siteId),
                    container.taskRepository.observeEnabledTasks(),
                    container.taskRepository.observeCompletionsForCycle(cycle.id)
                ) { site, tasks, completions ->
                    // Show ONLY SITE_WISE tasks (Global task 8 is never repeated per site).
                    val siteTasks = tasks
                        .filter { it.type == TaskType.SITE_WISE }
                        .map { task ->
                            val record = completions.firstOrNull {
                                it.taskDefinitionId == task.id && it.siteId == siteId
                            }
                            SiteTaskItem(
                                taskId = task.id,
                                taskName = task.name,
                                displayOrder = task.displayOrder,
                                isDefault = task.isDefault,
                                isCompleted = record?.isCompleted ?: false,
                                completedAt = record?.completedAt
                            )
                        }
                    SiteDetailUiState(
                        site = site,
                        cycleId = cycle.id,
                        workMonth = cycle.monthYear,
                        tasks = siteTasks
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SiteDetailUiState()
        )

    fun setTaskCompleted(taskId: Long, isCompleted: Boolean) {
        val cycleId = uiState.value.cycleId
        if (cycleId == 0L) return
        viewModelScope.launch {
            container.taskRepository.setSiteTaskCompleted(cycleId, taskId, siteId, isCompleted)
        }
    }

    companion object {
        fun factory(container: AppContainer, siteId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SiteDetailViewModel(container, siteId) as T
                }
            }
    }
}
