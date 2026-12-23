package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.usecase.CalculateDashboardUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlobalTaskUiState(
    val task: TaskDefinitionEntity? = null,
    val cycleId: Long = 0L,
    val workMonthLabel: String = "",
    val processingHint: String = "",
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class GlobalTaskViewModel(
    private val container: AppContainer,
    private val taskId: Long
) : ViewModel() {

    val uiState: StateFlow<GlobalTaskUiState> = container.monthlyCycleRepository
        .observeActiveCycle()
        .flatMapLatest { cycle ->
            if (cycle == null) {
                flowOf(GlobalTaskUiState())
            } else {
                combine(
                    container.taskRepository.observeTaskById(taskId),
                    container.taskRepository.observeCompletionsForCycle(cycle.id)
                ) { task, completions ->
                    val record = completions.firstOrNull {
                        it.taskDefinitionId == taskId && it.siteId == null
                    }
                    val (label, hint) = CalculateDashboardUseCase.formatMonthLabels(cycle.monthYear)
                    GlobalTaskUiState(
                        task = task,
                        cycleId = cycle.id,
                        workMonthLabel = label,
                        processingHint = hint,
                        isCompleted = record?.isCompleted ?: false,
                        completedAt = record?.completedAt
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GlobalTaskUiState()
        )

    fun setCompleted(isCompleted: Boolean) {
        val cycleId = uiState.value.cycleId
        if (cycleId == 0L) return
        viewModelScope.launch {
            container.taskRepository.setGlobalTaskCompleted(cycleId, taskId, isCompleted)
        }
    }

    companion object {
        fun factory(container: AppContainer, taskId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GlobalTaskViewModel(container, taskId) as T
                }
            }
    }
}
