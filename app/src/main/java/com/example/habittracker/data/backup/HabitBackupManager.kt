package com.example.habittracker.data.backup

import androidx.room.withTransaction
import com.example.habittracker.data.local.HabitDatabase
import com.example.habittracker.data.local.entity.HabitCompletionEntity
import com.example.habittracker.data.local.entity.HabitEntity
import com.example.habittracker.domain.model.AppSettings
import com.example.habittracker.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream

class HabitBackupManager(
    private val database: HabitDatabase,
    private val settingsRepository: SettingsRepository
) {

    suspend fun exportBackup(outputStream: OutputStream) {
        val habits = database.habitDao()
            .observeActiveHabits()
            .first() +
                database.habitDao()
                    .observeArchivedHabits()
                    .first()

        val completions = database.habitCompletionDao()
            .observeAllCompletions()
            .first()

        val settings = settingsRepository.observeSettings().first()

        val root = JSONObject().apply {
            put("formatVersion", FORMAT_VERSION)
            put("exportedAt", System.currentTimeMillis())

            put("habits", JSONArray().apply {
                habits.forEach { habit ->
                    put(habit.toJson())
                }
            })

            put("completions", JSONArray().apply {
                completions.forEach { completion ->
                    put(completion.toJson())
                }
            })

            put("settings", settings.toJson())
        }

        withContext(Dispatchers.IO) {
            outputStream.write(
                root.toString(2).toByteArray(Charsets.UTF_8)
            )
        }
        withContext(Dispatchers.IO) {
            outputStream.flush()
        }
    }

    suspend fun importBackup(inputStream: InputStream) {
        val json = inputStream
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val root = JSONObject(json)

        require(root.getInt("formatVersion") == FORMAT_VERSION) {
            "Неподдерживаемая версия резервной копии"
        }

        val habits = root.getJSONArray("habits")
            .let { array ->
                (0 until array.length()).map { index ->
                    array.getJSONObject(index).toHabitEntity()
                }
            }

        val completions = root.getJSONArray("completions")
            .let { array ->
                (0 until array.length()).map { index ->
                    array.getJSONObject(index).toCompletionEntity()
                }
            }

        val settings = root.getJSONObject("settings").toAppSettings()

        validateData(habits, completions, settings)

        database.withTransaction {
            database.habitCompletionDao().deleteAllCompletions()
            database.habitDao().deleteAllHabits()

            database.habitDao().insertHabits(habits)
            database.habitCompletionDao().insertCompletions(completions)
        }

        settingsRepository.saveSettings(settings)
    }

    private fun validateData(
        habits: List<HabitEntity>,
        completions: List<HabitCompletionEntity>,
        settings: AppSettings
    ) {
        require(habits.all { it.id > 0 }) {
            "Некорректный ID привычки"
        }

        require(habits.map { it.id }.distinct().size == habits.size) {
            "Обнаружены повторяющиеся ID привычек"
        }

        require(habits.all { it.title.isNotBlank() }) {
            "Название привычки не может быть пустым"
        }

        require(habits.all {
            it.reminderHour in 0..23 &&
                    it.reminderMinute in 0..59 &&
                    it.daysOfWeekMask in 0..127
        }) {
            "Некорректное расписание привычки"
        }

        val habitIds = habits.map { it.id }.toSet()

        require(completions.all { it.habitId in habitIds }) {
            "История содержит ссылку на отсутствующую привычку"
        }

        require(
            completions.map { it.habitId to it.dateEpochDay }
                .distinct()
                .size == completions.size
        ) {
            "Обнаружены повторяющиеся записи истории"
        }

        require(settings.quietHoursStart in 0..1439)
        require(settings.quietHoursEnd in 0..1439)
        require(settings.dailySummaryTime in 0..1439)
    }

    private fun HabitEntity.toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("reminderHour", reminderHour)
        put("reminderMinute", reminderMinute)
        put("daysOfWeekMask", daysOfWeekMask)
        put("isArchived", isArchived)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    private fun HabitCompletionEntity.toJson() = JSONObject().apply {
        put("habitId", habitId)
        put("dateEpochDay", dateEpochDay)
        put("completedAt", completedAt)
    }

    private fun AppSettings.toJson() = JSONObject().apply {
        put("quietHoursEnabled", quietHoursEnabled)
        put("quietHoursStart", quietHoursStart)
        put("quietHoursEnd", quietHoursEnd)
        put("dailySummaryEnabled", dailySummaryEnabled)
        put("dailySummaryTime", dailySummaryTime)
    }

    private fun JSONObject.toHabitEntity() = HabitEntity(
        id = getLong("id"),
        title = getString("title"),
        description = getString("description"),
        reminderHour = getInt("reminderHour"),
        reminderMinute = getInt("reminderMinute"),
        daysOfWeekMask = getInt("daysOfWeekMask"),
        isArchived = getBoolean("isArchived"),
        createdAt = getLong("createdAt"),
        updatedAt = getLong("updatedAt")
    )

    private fun JSONObject.toCompletionEntity() =
        HabitCompletionEntity(
            habitId = getLong("habitId"),
            dateEpochDay = getLong("dateEpochDay"),
            completedAt = getLong("completedAt")
        )

    private fun JSONObject.toAppSettings() = AppSettings(
        quietHoursEnabled = getBoolean("quietHoursEnabled"),
        quietHoursStart = getInt("quietHoursStart"),
        quietHoursEnd = getInt("quietHoursEnd"),
        dailySummaryEnabled = getBoolean("dailySummaryEnabled"),
        dailySummaryTime = getInt("dailySummaryTime")
    )

    companion object {
        private const val FORMAT_VERSION = 1
    }
}