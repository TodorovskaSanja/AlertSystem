package com.example.alertsystem.ui.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.database.ReminderEntity
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens

@Composable
fun ReminderScheduleScreen(
    viewModel: ReminderViewModel = rememberReminderViewModel(),
    onBack: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (Int) -> Unit
) {
    val reminders by viewModel.reminders.collectAsState()

    var reminderToDelete by remember {
        mutableStateOf<ReminderEntity?>(null)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddReminder,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Додај нов потсетник"
                )
            }
        }
    ) { innerPadding ->

        Column(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(FinkiDimens.Space4)
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Назад"
                    )
                }

                Text(
                    text = "Мои потсетници",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(modifier = Modifier.height(FinkiDimens.Space4))

            Text(text = "Сите потсетници",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(FinkiDimens.Space2))

            Text(text = "Прегледувајте и управувајте со вашите потсетници.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(FinkiDimens.Space4))

            if (reminders.isEmpty()) {
                Column(modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "Сè уште немате потсетници.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(FinkiDimens.Space2))
                    Text(text = "Притиснете + за да додадете нов потсетник.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)
                ) {
                    items(
                        items = reminders,
                        key = { it.id }
                    ) { reminder ->
                        ReminderScheduleCard(
                            reminder = reminder,
                            onToggle = { isActive ->
                                viewModel.updateReminderStatus(
                                    reminder.id,
                                    isActive
                                )
                            },
                            onEdit = {
                                onEditReminder(reminder.id)
                            },
                            onDelete = {
                                reminderToDelete = reminder
                            }
                        )
                    }
                }
            }
        }
    }

    if (reminderToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                reminderToDelete = null
            },
            title = { Text("Избриши потсетник?") },
            text = {
                Text("Дали сте сигурни дека сакате да го избришете потсетникот \"${reminderToDelete!!.title}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteReminder(reminderToDelete!!.id)
                        reminderToDelete = null
                    }
                ) {
                    Text("Избриши")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    reminderToDelete = null
                }
                ) {
                    Text("Откажи")
                }
            }
        )
    }
}

@Composable
private fun ReminderScheduleCard(
    reminder: ReminderEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier
                .fillMaxWidth()
                .padding(FinkiDimens.Space4),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = reminder.title,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(text = "%02d:%02d".format(
                            reminder.hour,
                            reminder.minute
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Switch(checked = reminder.isActive,
                    onCheckedChange = onToggle,
                    modifier = Modifier.padding(start = FinkiDimens.Space2)
                )
            }

            if (reminder.message.isNotBlank()) {
                Text(text = reminder.message,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(text = "Категорија: ${categoryLabel(reminder.icon)}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(text = "Повторување: ${repeatDaysLabel(reminder.repeatDays)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit,
                        contentDescription = "Измени ${reminder.title}"
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete,
                        contentDescription = "Избриши ${reminder.title}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

private fun categoryLabel(icon: String): String {
    return when (icon) {
        "medication" -> "Терапија"
        "water" -> "Вода"
        "meal" -> "Оброк"
        "walk" -> "Прошетка"
        else -> "Друго"
    }
}

private fun repeatDaysLabel(days: List<Int>): String {
    if (days.isEmpty()) return "Нема избрани денови"

    val labels = mapOf(1 to "Пон", 2 to "Вто", 3 to "Сре", 4 to "Чет",
                       5 to "Пет", 6 to "Саб", 7 to "Нед"
    )

    return days.sorted().mapNotNull { labels[it] }.joinToString(", ")
}
