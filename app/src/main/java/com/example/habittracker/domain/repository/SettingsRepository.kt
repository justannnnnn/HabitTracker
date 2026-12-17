package com.example.habittracker.domain.repository

import com.example.habittracker.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun observeSettings(): Flow<AppSettings>

    suspend fun saveSettings(settings: AppSettings)
}
