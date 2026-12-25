package com.example.habittracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.ui.theme.HabitTrackerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val pendingHabitId = mutableStateOf<Long?>(null)

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            requestExactAlarmPermission()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleHabitIntent(intent)

        val container = (application as HabitTrackerApplication).container
        val repository = container.habitRepository

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val habits = container.habitRepository
                    .observeActiveHabits()
                    .first()

                container.reminderScheduler.rescheduleAllReminders(habits)
                container.reminderScheduler.scheduleDailySummary()
            }
        }

        setContent {
            HabitTrackerApp(
                repository = repository,
                openHabitId = pendingHabitId.value,
                onHabitIntentHandled = {
                    pendingHabitId.value = null
                }
            )
        }

        requestNotificationPermission()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleHabitIntent(intent)
    }

    private fun handleHabitIntent(intent: Intent?) {
        val habitId = intent?.getLongExtra(
            EXTRA_OPEN_HABIT_ID,
            -1L
        ) ?: -1L

        pendingHabitId.value = habitId.takeIf { it != -1L }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS

            val isGranted = ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED

            if (!isGranted) {
                notificationPermissionLauncher.launch(permission)
                return
            }
        }

        requestExactAlarmPermission()
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(ALARM_SERVICE)
                    as android.app.AlarmManager

            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    "package:$packageName".toUri()
                )

                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(ALARM_SERVICE)
                    as android.app.AlarmManager

            Log.d(
                "MainActivity",
                "Exact alarm permission: ${alarmManager.canScheduleExactAlarms()}"
            )
        }
    }

    companion object {
        const val EXTRA_OPEN_HABIT_ID = "extra_open_habit_id"
    }
}