package com.taskmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.taskmanager.app.data.local.entity.SiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteDao {
    @Query("SELECT * FROM sites ORDER BY LOWER(name) ASC")
    fun observeAllSites(): Flow<List<SiteEntity>>

    @Query("SELECT * FROM sites WHERE is_active = 1 ORDER BY LOWER(name) ASC")
    fun observeActiveSites(): Flow<List<SiteEntity>>

    @Query("SELECT * FROM sites WHERE id = :siteId LIMIT 1")
    fun observeSiteById(siteId: Long): Flow<SiteEntity?>

    @Query("SELECT * FROM sites WHERE id = :siteId LIMIT 1")
    suspend fun getSiteById(siteId: Long): SiteEntity?

    @Query("SELECT COUNT(*) FROM sites")
    suspend fun countSites(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSite(site: SiteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSites(sites: List<SiteEntity>)

    @Update
    suspend fun updateSite(site: SiteEntity)

    @Delete
    suspend fun deleteSite(site: SiteEntity)

    @Query("UPDATE sites SET is_active = :isActive WHERE id = :siteId")
    suspend fun setSiteActive(siteId: Long, isActive: Boolean)
}
