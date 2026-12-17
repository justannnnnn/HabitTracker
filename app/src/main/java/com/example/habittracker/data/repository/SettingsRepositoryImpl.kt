package com.example.habittracker.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.habittracker.domain.model.AppSettings
import com.example.habittracker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

class SettingsRepositoryImpl(
    private val context: Context
) : SettingsRepository {

    private object PreferencesKeys {
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = intPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")

        val DAILY_SUMMARY_ENABLED = booleanPreferencesKey("daily_summary_enabled")
        val DAILY_SUMMARY_TIME = intPreferencesKey("daily_summary_time")
    }

    override fun observeSettings(): Flow<AppSettings> {
        return context.settingsDataStore.data.map { preferences ->
            AppSettings(
                quietHoursEnabled = preferences[PreferencesKeys.QUIET_HOURS_ENABLED] ?: false,
                quietHoursStart = preferences[PreferencesKeys.QUIET_HOURS_START] ?: (22 * 60),
                quietHoursEnd = preferences[PreferencesKeys.QUIET_HOURS_END] ?: (8 * 60),
                dailySummaryEnabled = preferences[PreferencesKeys.DAILY_SUMMARY_ENABLED] ?: false,
                dailySummaryTime = preferences[PreferencesKeys.DAILY_SUMMARY_TIME] ?: (20 * 60)
            )
        }
    }

    override suspend fun saveSettings(settings: AppSettings) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.QUIET_HOURS_ENABLED] = settings.quietHoursEnabled
            preferences[PreferencesKeys.QUIET_HOURS_START] = settings.quietHoursStart
            preferences[PreferencesKeys.QUIET_HOURS_END] = settings.quietHoursEnd
            preferences[PreferencesKeys.DAILY_SUMMARY_ENABLED] = settings.dailySummaryEnabled
            preferences[PreferencesKeys.DAILY_SUMMARY_TIME] = settings.dailySummaryTime
        }
    }
}
