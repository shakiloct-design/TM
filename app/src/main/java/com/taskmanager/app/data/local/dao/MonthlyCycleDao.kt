package com.taskmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.taskmanager.app.data.local.entity.MonthlyCycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthlyCycleDao {
    @Query("SELECT * FROM monthly_cycles WHERE is_active = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveCycle(): Flow<MonthlyCycleEntity?>

    @Query("SELECT * FROM monthly_cycles WHERE is_active = 1 ORDER BY id DESC LIMIT 1")
    suspend fun getActiveCycle(): MonthlyCycleEntity?

    @Query("DELETE FROM monthly_cycles")
    suspend fun deleteAllCycles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(cycle: MonthlyCycleEntity): Long
}
