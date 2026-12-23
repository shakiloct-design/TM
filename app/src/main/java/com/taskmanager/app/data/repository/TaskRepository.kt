package com.taskmanager.app.data.repository

import com.taskmanager.app.data.local.dao.TaskCompletionDao
import com.taskmanager.app.data.local.dao.TaskDefinitionDao
import com.taskmanager.app.data.local.entity.TaskCompletionEntity
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.domain.model.TaskType
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDefinitionDao: TaskDefinitionDao,
    private val taskCompletionDao: TaskCompletionDao
) {
    fun observeAllTasks(): Flow<List<TaskDefinitionEntity>> = taskDefinitionDao.observeAllTasks()
    fun observeEnabledTasks(): Flow<List<TaskDefinitionEntity>> = taskDefinitionDao.observeEnabledTasks()
    fun observeTaskById(taskId: Long): Flow<TaskDefinitionEntity?> = taskDefinitionDao.observeTaskById(taskId)
    fun observeCompletionsForCycle(cycleId: Long): Flow<List<TaskCompletionEntity>> =
        taskCompletionDao.observeCompletionsForCycle(cycleId)

    suspend fun addTask(name: String, type: TaskType): Long {
        val nextOrder = taskDefinitionDao.maxDisplayOrder() + 1
        return taskDefinitionDao.insertTask(
            TaskDefinitionEntity(
                name = name.trim(),
                type = type,
                displayOrder = nextOrder,
                isEnabled = true,
                isDefault = false
            )
        )
    }

    suspend fun updateTask(task: TaskDefinitionEntity) {
        taskDefinitionDao.updateTask(task.copy(name = task.name.trim()))
    }

    suspend fun deleteTask(task: TaskDefinitionEntity) {
        taskDefinitionDao.deleteTask(task)
    }

    suspend fun reorderTasks(orderedTasks: List<TaskDefinitionEntity>) {
        val reindexed = orderedTasks.mapIndexed { idx, task ->
            task.copy(displayOrder = idx + 1)
        }
        taskDefinitionDao.updateTasks(reindexed)
    }

    suspend fun setSiteTaskCompleted(
        cycleId: Long,
        taskId: Long,
        siteId: Long,
        isCompleted: Boolean
    ) {
        val existing = taskCompletionDao.getSiteCompletion(cycleId, taskId, siteId)
        val record = TaskCompletionEntity(
            id = existing?.id ?: 0L,
            monthlyCycleId = cycleId,
            taskDefinitionId = taskId,
            siteId = siteId,
            isCompleted = isCompleted,
            completedAt = if (isCompleted) System.currentTimeMillis() else null
        )
        taskCompletionDao.upsertCompletion(record)
    }

    suspend fun setGlobalTaskCompleted(
        cycleId: Long,
        taskId: Long,
        isCompleted: Boolean
    ) {
        val existing = taskCompletionDao.getGlobalCompletion(cycleId, taskId)
        val record = TaskCompletionEntity(
            id = existing?.id ?: 0L,
            monthlyCycleId = cycleId,
            taskDefinitionId = taskId,
            siteId = null,
            isCompleted = isCompleted,
            completedAt = if (isCompleted) System.currentTimeMillis() else null
        )
        taskCompletionDao.upsertCompletion(record)
    }
}
