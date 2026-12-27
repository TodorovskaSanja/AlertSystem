package com.example.alertsystem.ui.reminders

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiPrimaryButton
import java.util.Calendar
import java.util.TimeZone

import androidx.compose.ui.tooling.preview.Preview
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
private data class ReminderCategory(val label: String, val icon: String)

private val reminderCategories = listOf(
    ReminderCategory("Терапија", "medication"),
    ReminderCategory("Вода", "water"),
    ReminderCategory("Оброк", "meal"),
    ReminderCategory("Прошетка", "walk"),
    ReminderCategory("Друго", "other")
)

private val weekDays = listOf(1 to "Пон", 2 to "Вто", 3 to "Сре", 4 to "Чет",
                              5 to "Пет", 6 to "Саб", 7 to "Нед"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddReminderScreen(viewModel: ReminderViewModel = rememberReminderViewModel(), onBack: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current

    var title by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var selectedIcon by rememberSaveable { mutableStateOf("medication") }

    var selectedHour by rememberSaveable { mutableStateOf(8) }
    var selectedMinute by rememberSaveable { mutableStateOf(0) }

    var selectedDays by rememberSaveable { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }

    var titleError by rememberSaveable { mutableStateOf(false) }

    val timeText = "%02d:%02d".format(selectedHour, selectedMinute)

    fun openTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                selectedHour = hour
                selectedMinute = minute
            },
            selectedHour,
            selectedMinute,
            true
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Назад"
                )
            }

            Text(text = "Додај нов потсетник",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(text = "Категорија",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)
        ) {
            reminderCategories.forEach { category ->
                FilterChip(selected = selectedIcon == category.icon,
                    onClick = { selectedIcon = category.icon },
                    label = { Text(category.label) }
                )
            }
        }

        Text(text = "Име на потсетникот",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("На пример: Време е за терапија") },
            singleLine = true,
            isError = titleError,
            supportingText = {
                if (titleError) {
                    Text("Внесете име за потсетникот.")
                }
            }
        )

        Text(text = "Дополнителна порака",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("На пример: Земете една таблета") },
            minLines = 2,
            maxLines = 4
        )

        Text(text = "Време",
            style = MaterialTheme.typography.titleMedium
        )

        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = timeText,
                style = MaterialTheme.typography.headlineMedium
            )

            TextButton(onClick = { openTimePicker() }) {
                Text("Избери време")
            }
        }

        Text(text = "Повторување",
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = "Изберете ги деновите во кои треба да се повторува потсетникот.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)
        ) {
            weekDays.forEach { (dayNumber, dayLabel) ->
                FilterChip(
                    selected = dayNumber in selectedDays,
                    onClick = {
                        selectedDays = if (dayNumber in selectedDays) {
                            selectedDays - dayNumber
                        } else {
                            selectedDays + dayNumber
                        }
                    },
                    label = { Text(dayLabel) }
                )
            }
        }

        Spacer(modifier = Modifier.height(FinkiDimens.Space2))


        FinkiPrimaryButton(
            text = "Зачувај потсетник",
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    val reminder = com.example.alertsystem.core.database.ReminderEntity(
                        title = title.trim(),
                        message = message.trim(),
                        icon = selectedIcon,
                        hour = selectedHour,
                        minute = selectedMinute,
                        repeatDays = selectedDays.sorted(),
                        isActive = true,
                        timeZone = TimeZone.getDefault().id
                    )

                    viewModel.addReminder(reminder)
                    onSaved()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank()
        )

    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=360dp,height=800dp"
)
@Composable
fun AddReminderScreenPreview() {
    FinkiTheme {
        AddReminderScreen(
            onBack = {},
            onSaved = {}
        )
    }
}
