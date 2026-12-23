package com.taskmanager.app.data.repository

import com.taskmanager.app.BuildConfig
import com.taskmanager.app.data.local.DefaultDataSeeder
import com.taskmanager.app.data.local.dao.SiteDao
import com.taskmanager.app.data.local.entity.SiteEntity
import kotlinx.coroutines.flow.Flow

class SiteRepository(private val siteDao: SiteDao) {
    fun observeAllSites(): Flow<List<SiteEntity>> = siteDao.observeAllSites()
    fun observeActiveSites(): Flow<List<SiteEntity>> = siteDao.observeActiveSites()
    fun observeSiteById(siteId: Long): Flow<SiteEntity?> = siteDao.observeSiteById(siteId)

    suspend fun getSiteById(siteId: Long): SiteEntity? = siteDao.getSiteById(siteId)

    suspend fun saveSite(site: SiteEntity): Long {
        return if (site.id == 0L) {
            siteDao.insertSite(site)
        } else {
            siteDao.updateSite(site)
            site.id
        }
    }

    suspend fun setSiteActive(siteId: Long, isActive: Boolean) {
        siteDao.setSiteActive(siteId, isActive)
    }

    suspend fun deleteSite(site: SiteEntity) {
        siteDao.deleteSite(site)
    }

    /**
     * Loads 30 realistic demo sites strictly when running a DEBUG build.
     */
    suspend fun seedDebugDemoSitesIfAllowed(): Boolean {
        if (!BuildConfig.DEMO_MODE_AVAILABLE) return false
        if (siteDao.countSites() > 0) return false
        siteDao.insertSites(DefaultDataSeeder.buildDebugDemoSites())
        return true
    }
}
