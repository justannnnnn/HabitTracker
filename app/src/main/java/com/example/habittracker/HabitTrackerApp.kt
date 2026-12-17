package com.example.habittracker

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.presentation.archive.ArchivedHabitsScreen
import com.example.habittracker.presentation.habit_detailed.HabitDetailScreen
import com.example.habittracker.presentation.habits.HabitListScreen
import com.example.habittracker.presentation.statistics.StatsScreen

@Composable
fun HabitTrackerApp(
    repository: HabitRepository
) {
    val navController = rememberNavController()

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
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: return@composable

            HabitDetailScreen(
                habitId = habitId,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable("archive") {
            ArchivedHabitsScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }

        composable("statistics") {
            StatsScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}