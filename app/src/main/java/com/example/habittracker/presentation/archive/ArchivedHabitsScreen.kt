package com.example.habittracker.presentation.archive

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ArchivedHabitsScreen(
    viewModel: ArchivedHabitsViewModel,
    onBack: () -> Unit
) {
    val habits by viewModel.archivedHabits.collectAsState(
        initial = emptyList()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) { Text("Назад") }

        Text(
            text = "Архив привычек",
            style = MaterialTheme.typography.headlineMedium
        )

        if (habits.isEmpty()) {
            Text("В архиве пока нет привычек")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = habits,
                    key = { it.id }
                ) { habit ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                if (habit.description.isNotBlank()) {
                                    Text(habit.description)
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.restoreHabit(habit)
                                }
                            ) {
                                Text("Восстановить")
                            }
                        }
                    }
                }
            }
        }
    }
}