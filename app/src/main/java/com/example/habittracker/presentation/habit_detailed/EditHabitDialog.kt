package com.example.habittracker.presentation.habit_detailed

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.habittracker.domain.model.Habit

private val editWeekDays = listOf(
    "Пн" to 1,
    "Вт" to 2,
    "Ср" to 3,
    "Чт" to 4,
    "Пт" to 5,
    "Сб" to 6,
    "Вс" to 7
)

@Composable
fun EditHabitDialog(
    habit: Habit,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        hour: Int,
        minute: Int,
        daysMask: Int
    ) -> Unit
) {
    var title by remember(habit.id) { mutableStateOf(habit.title) }
    var description by remember(habit.id) { mutableStateOf(habit.description) }
    var hour by remember(habit.id) { mutableStateOf(habit.reminderHour) }
    var minute by remember(habit.id) { mutableStateOf(habit.reminderMinute) }
    var daysMask by remember(habit.id) { mutableStateOf(habit.daysOfWeekMask) }

    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать привычку") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Дни недели")

                editWeekDays.chunked(4).forEach { rowDays ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rowDays.forEach { (dayName, dayNumber) ->
                            val bit = 1 shl (dayNumber - 1)
                            val isSelected = daysMask and bit != 0

                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    daysMask = if (isSelected) daysMask and bit.inv() else daysMask or bit
                                },
                                label = {
                                    Text(dayName)
                                }
                            )
                        }
                    }
                }

                Text("Время напоминания")

                TextButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->
                                hour = selectedHour
                                minute = selectedMinute
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    }
                ) {
                    Text("%02d:%02d".format(hour, minute))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        title.trim(),
                        description.trim(),
                        hour,
                        minute,
                        daysMask
                    )
                },
                enabled = title.isNotBlank() && daysMask != 0
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}