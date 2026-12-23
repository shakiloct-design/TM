package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.TaskFilter
import com.taskmanager.app.domain.model.TaskSiteStatusItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskWiseUiState(
    val task: TaskDefinitionEntity? = null,
    val cycleId: Long = 0L,
    val filter: TaskFilter = TaskFilter.PENDING,
    val allItems: List<TaskSiteStatusItem> = emptyList(),
    val filteredItems: List<TaskSiteStatusItem> = emptyList(),
    val pendingCount: Int = 0,
    val completedCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class TaskWiseViewModel(
    private val container: AppContainer,
    private val taskId: Long
) : ViewModel() {

    private val filterFlow = MutableStateFlow(TaskFilter.PENDING)

    val uiState: StateFlow<TaskWiseUiState> = container.monthlyCycleRepository
        .observeActiveCycle()
        .flatMapLatest { cycle ->
            if (cycle == null) {
                flowOf(TaskWiseUiState())
            } else {
                combine(
                    container.taskRepository.observeTaskById(taskId),
                    container.siteRepository.observeActiveSites(),
                    container.taskRepository.observeCompletionsForCycle(cycle.id),
                    filterFlow
                ) { task, activeSites, completions, filter ->
                    val items = activeSites.map { site ->
                        val record = completions.firstOrNull {
                            it.taskDefinitionId == taskId && it.siteId == site.id
                        }
                        TaskSiteStatusItem(
                            siteId = site.id,
                            siteName = site.name,
                            siteCode = site.code,
                            location = site.location,
                            isCompleted = record?.isCompleted ?: false,
                            completedAt = record?.completedAt
                        )
                    }
                    val filtered = when (filter) {
                        TaskFilter.PENDING -> items.filter { !it.isCompleted }
                        TaskFilter.COMPLETED -> items.filter { it.isCompleted }
                        TaskFilter.ALL -> items
                    }
                    TaskWiseUiState(
                        task = task,
                        cycleId = cycle.id,
                        filter = filter,
                        allItems = items,
                        filteredItems = filtered,
                        pendingCount = items.count { !it.isCompleted },
                        completedCount = items.count { it.isCompleted }
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskWiseUiState()
        )

    fun setFilter(filter: TaskFilter) {
        filterFlow.value = filter
    }

    fun setSiteTaskCompleted(siteId: Long, isCompleted: Boolean) {
        val cycleId = uiState.value.cycleId
        if (cycleId == 0L) return
        viewModelScope.launch {
            container.taskRepository.setSiteTaskCompleted(cycleId, taskId, siteId, isCompleted)
        }
    }

    companion object {
        fun factory(container: AppContainer, taskId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TaskWiseViewModel(container, taskId) as T
                }
            }
    }
}
