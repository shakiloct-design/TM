package com.taskmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.taskmanager.app.data.local.entity.TaskCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskCompletionDao {
    @Query("SELECT * FROM task_completions WHERE monthly_cycle_id = :cycleId")
    fun observeCompletionsForCycle(cycleId: Long): Flow<List<TaskCompletionEntity>>

    @Query(
        """
        SELECT * FROM task_completions
        WHERE monthly_cycle_id = :cycleId
          AND task_definition_id = :taskId
          AND site_id IS NULL
        LIMIT 1
        """
    )
    suspend fun getGlobalCompletion(cycleId: Long, taskId: Long): TaskCompletionEntity?

    @Query(
        """
        SELECT * FROM task_completions
        WHERE monthly_cycle_id = :cycleId
          AND task_definition_id = :taskId
          AND site_id = :siteId
        LIMIT 1
        """
    )
    suspend fun getSiteCompletion(cycleId: Long, taskId: Long, siteId: Long): TaskCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletion(completion: TaskCompletionEntity): Long

    @Query("DELETE FROM task_completions")
    suspend fun deleteAllCompletions()
}
