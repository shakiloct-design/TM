package com.taskmanager.app.data.repository

import com.taskmanager.app.data.local.dao.AppSettingsDao
import com.taskmanager.app.data.local.entity.AppSettingsEntity
import com.taskmanager.app.domain.model.ThemeMode
import com.taskmanager.app.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDao: AppSettingsDao) {

    fun observeSettings(): Flow<AppSettingsEntity?> = settingsDao.observeSettings()

    suspend fun getSettings(): AppSettingsEntity? = settingsDao.getSettings()

    suspend fun completeFirstTimeSetup(password: String, enableBiometrics: Boolean) {
        val hashed = PasswordHasher.hash(password)
        settingsDao.upsertSettings(
            AppSettingsEntity(
                id = 1,
                passwordHash = hashed,
                biometricEnabled = enableBiometrics,
                themeMode = ThemeMode.LIGHT
            )
        )
    }

    suspend fun verifyPassword(password: String): Boolean {
        val current = settingsDao.getSettings() ?: return false
        return PasswordHasher.verify(password, current.passwordHash)
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        settingsDao.setBiometricEnabled(enabled)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        settingsDao.setThemeMode(mode)
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val current = settingsDao.getSettings() ?: return false
        if (!PasswordHasher.verify(currentPassword, current.passwordHash)) return false
        val newHash = PasswordHasher.hash(newPassword)
        settingsDao.upsertSettings(current.copy(passwordHash = newHash))
        return true
    }
}
