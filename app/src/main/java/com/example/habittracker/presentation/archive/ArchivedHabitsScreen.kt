package com.example.habittracker.presentation.archive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.launch

@Composable
fun ArchivedHabitsScreen(
    repository: HabitRepository,
    onBack: () -> Unit
) {
    val habits by repository
        .observeArchivedHabits()
        .collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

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

                            Button(onClick = {
                                coroutineScope.launch {
                                    repository.setArchived(habit.id, false)
                                }
                            }) {
                                Text("Восстановить")
                            }
                        }
                    }
                }
            }
        }
    }
}