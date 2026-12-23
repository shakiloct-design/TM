package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.TaskType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ManageTasksViewModel(
    private val container: AppContainer
) : ViewModel() {

    val tasks: StateFlow<List<TaskDefinitionEntity>> = container.taskRepository
        .observeAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addTask(name: String, type: TaskType) {
        if (name.isBlank()) return
        viewModelScope.launch {
            container.taskRepository.addTask(name, type)
        }
    }

    fun renameTask(task: TaskDefinitionEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            container.taskRepository.updateTask(task.copy(name = newName.trim()))
        }
    }

    fun toggleEnabled(task: TaskDefinitionEntity) {
        viewModelScope.launch {
            container.taskRepository.updateTask(task.copy(isEnabled = !task.isEnabled))
        }
    }

    fun moveUp(index: Int) {
        val current = tasks.value.toMutableList()
        if (index <= 0 || index >= current.size) return
        val item = current.removeAt(index)
        current.add(index - 1, item)
        viewModelScope.launch {
            container.taskRepository.reorderTasks(current)
        }
    }

    fun moveDown(index: Int) {
        val current = tasks.value.toMutableList()
        if (index < 0 || index >= current.lastIndex) return
        val item = current.removeAt(index)
        current.add(index + 1, item)
        viewModelScope.launch {
            container.taskRepository.reorderTasks(current)
        }
    }

    fun deleteTask(task: TaskDefinitionEntity) {
        viewModelScope.launch {
            container.taskRepository.deleteTask(task)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ManageTasksViewModel(container) as T
                }
            }
    }
}
