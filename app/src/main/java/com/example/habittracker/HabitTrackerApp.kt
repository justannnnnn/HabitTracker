package com.example.habittracker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.presentation.archive.ArchivedHabitsScreen
import com.example.habittracker.presentation.archive.ArchivedHabitsViewModel
import com.example.habittracker.presentation.habit_detailed.HabitDetailScreen
import com.example.habittracker.presentation.habits.HabitListScreen
import com.example.habittracker.presentation.reminders.ReminderDebugScreen
import com.example.habittracker.presentation.reminders.ReminderDebugViewModel
import com.example.habittracker.presentation.settings.SettingsScreen
import com.example.habittracker.presentation.statistics.StatsScreen

@Composable
fun HabitTrackerApp(
    repository: HabitRepository,
    openHabitId: Long?,
    onHabitIntentHandled: () -> Unit
) {
    val navController = rememberNavController()

    LaunchedEffect(openHabitId) {
        openHabitId?.let { habitId ->
            navController.navigate("habit/$habitId") {
                launchSingleTop = true
            }
            onHabitIntentHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "habits"
    ) {
        composable("habits") {
            HabitListScreen(
                repository = repository,
                onHabitClick = { habitId ->
                    navController.navigate("habit/$habitId")
                },
                onArchiveClick = {
                    navController.navigate("archive")
                },
                onStatisticsClick = {
                    navController.navigate("statistics")
                },
                onReminderDebugClick = {
                    navController.navigate("reminder_debug")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable(
            route = "habit/{habitId}",
            arguments = listOf(
                navArgument("habitId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val habitId =
                backStackEntry.arguments?.getLong("habitId")
                    ?: return@composable

            HabitDetailScreen(
                habitId = habitId,
                repository = repository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("archive") {
            val context = LocalContext.current
            val application =
                context.applicationContext as HabitTrackerApplication

            val archiveViewModel: ArchivedHabitsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>
                    ): T {
                        if (modelClass.isAssignableFrom(ArchivedHabitsViewModel::class.java)) {
                            @Suppress("UNCHECKED_CAST")
                            return ArchivedHabitsViewModel(
                                repository = repository,
                                reminderScheduler = application.container.reminderScheduler
                            ) as T
                        }

                        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                    }
                }
            )

            ArchivedHabitsScreen(
                viewModel = archiveViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("statistics") {
            StatsScreen(
                repository = repository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("settings") {
            val context = LocalContext.current
            val application =
                context.applicationContext as HabitTrackerApplication

            SettingsScreen(
                appContainer = application.container,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("reminder_debug") {
            val context = LocalContext.current
            val application =
                context.applicationContext as HabitTrackerApplication

            val reminderDebugViewModel: ReminderDebugViewModel =
                viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(
                                    ReminderDebugViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return ReminderDebugViewModel(
                                    repository = repository,
                                    reminderScheduler =
                                        application.container.reminderScheduler
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class: ${modelClass.name}"
                            )
                        }
                    }
                )

            ReminderDebugScreen(
                viewModel = reminderDebugViewModel
            )
        }
    }
}