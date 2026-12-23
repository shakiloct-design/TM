package com.taskmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDefinitionDao {
    @Query("SELECT * FROM task_definitions ORDER BY display_order ASC, id ASC")
    fun observeAllTasks(): Flow<List<TaskDefinitionEntity>>

    @Query("SELECT * FROM task_definitions WHERE is_enabled = 1 ORDER BY display_order ASC, id ASC")
    fun observeEnabledTasks(): Flow<List<TaskDefinitionEntity>>

    @Query("SELECT * FROM task_definitions WHERE id = :taskId LIMIT 1")
    fun observeTaskById(taskId: Long): Flow<TaskDefinitionEntity?>

    @Query("SELECT COUNT(*) FROM task_definitions")
    suspend fun countTasks(): Int

    @Query("SELECT COALESCE(MAX(display_order), 0) FROM task_definitions")
    suspend fun maxDisplayOrder(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: TaskDefinitionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTasks(tasks: List<TaskDefinitionEntity>)

    @Update
    suspend fun updateTask(task: TaskDefinitionEntity)

    @Update
    suspend fun updateTasks(tasks: List<TaskDefinitionEntity>)

    @Delete
    suspend fun deleteTask(task: TaskDefinitionEntity)
}
