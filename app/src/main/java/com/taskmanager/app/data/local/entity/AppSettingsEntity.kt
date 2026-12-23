package com.taskmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.taskmanager.app.domain.model.ThemeMode

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = 1, // Singleton row
    @ColumnInfo(name = "password_hash")
    val passwordHash: String = "", // Format: pbkdf2$iterations$saltBase64$hashBase64
    @ColumnInfo(name = "biometric_enabled")
    val biometricEnabled: Boolean = false,
    @ColumnInfo(name = "theme_mode")
    val themeMode: ThemeMode = ThemeMode.LIGHT
)
