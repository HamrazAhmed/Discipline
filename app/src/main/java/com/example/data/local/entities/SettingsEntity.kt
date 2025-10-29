package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: String = "primary_user_settings",
    val displayName: String = "Engineer",
    val email: String = "user@discipline.local",
    val timezone: String = "UTC",
    val theme: String = "dark", // dark, light, system
    val showTasksWidget: Boolean = true,
    val showLearningWidget: Boolean = true,
    val showSocialWidget: Boolean = true,
    val showPrayerWidget: Boolean = true,
    val showNotesWidget: Boolean = true,
    val isAppLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val lastSyncTimestamp: Long = System.currentTimeMillis()
)
