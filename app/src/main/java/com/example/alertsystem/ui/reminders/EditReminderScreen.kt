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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.database.ReminderEntity
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiOutlinedButton
import mk.ukim.finki.blizu.core.designsystem.FinkiPrimaryButton
import java.util.TimeZone
import com.example.alertsystem.core.model.dayKey
import com.example.alertsystem.core.model.dueMillis
import android.widget.Toast

private data class EditReminderCategory(
    val label: String,
    val icon: String
)

private val editReminderCategories = listOf(
    EditReminderCategory("Терапија", "medication"),
    EditReminderCategory("Вода", "water"),
    EditReminderCategory("Оброк", "meal"),
    EditReminderCategory("Прошетка", "walk"),
    EditReminderCategory("Друго", "other")
)

private val editWeekDays = listOf(1 to "Пон", 2 to "Вто", 3 to "Сре", 4 to "Чет",
                                  5 to "Пет", 6 to "Саб", 7 to "Нед"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditReminderScreen(reminderId: Int, viewModel: ReminderViewModel = rememberReminderViewModel(),
                       onBack: () -> Unit, onSaved: () -> Unit
) {
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }

    var reminder by remember(reminderId) {
        mutableStateOf<ReminderEntity?>(null)
    }

    var title by rememberSaveable(reminderId) {
        mutableStateOf("")
    }
    var message by rememberSaveable(reminderId) {
        mutableStateOf("")
    }
    var selectedIcon by rememberSaveable(reminderId) {
        mutableStateOf("medication")
    }
    var selectedHour by rememberSaveable(reminderId) {
        mutableStateOf(8)
    }
    var selectedMinute by rememberSaveable(reminderId) {
        mutableStateOf(0)
    }
    var selectedDays by rememberSaveable(reminderId) {
        mutableStateOf(setOf<Int>())
    }
    var onceMode by rememberSaveable(reminderId) {
        mutableStateOf(false)
    }
    var selectedDate by rememberSaveable(reminderId) {
        mutableStateOf(dayKey(System.currentTimeMillis()))
    }
    var isActive by rememberSaveable(reminderId) {
        mutableStateOf(true)
    }
    var isLoaded by rememberSaveable(reminderId) {
        mutableStateOf(false)
    }
    var titleError by rememberSaveable(reminderId) {
        mutableStateOf(false)
    }

    LaunchedEffect(reminderId) {
        val existingReminder = viewModel.getReminderById(reminderId)

        reminder = existingReminder

        if (existingReminder != null) {
            title = existingReminder.title
            message = existingReminder.message
            selectedIcon = existingReminder.icon
            selectedHour = existingReminder.hour
            selectedMinute = existingReminder.minute
            selectedDays = existingReminder.repeatDays.toSet().ifEmpty { (1..7).toSet() }
            onceMode = existingReminder.date != null
            existingReminder.date?.let { selectedDate = it }
            isActive = existingReminder.isActive
        }

        isLoaded = true
    }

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

    if (!isLoaded) {
        Column(modifier = Modifier
                .fillMaxSize()
                .padding(FinkiDimens.Space4),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Се вчитува потсетникот...")
        }
        return
    }

    if (reminder == null) {
        Column(modifier = Modifier
                .fillMaxSize()
                .padding(FinkiDimens.Space4),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Потсетникот не е пронајден.")
            TextButton(onClick = onBack) {
                Text("Назад")
            }
        }
        return
    }

    Column(modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

            Text(text = "Измени потсетник",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(text = "Категорија",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)
        ) {
            editReminderCategories.forEach { category ->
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
            label = { Text("Име на потсетникот") },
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
            label = { Text("Дополнителна порака") },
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
            Text(text = timeText, style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = { openTimePicker() }) {
                Text("Измени време")
            }
        }

        ScheduleSection(
            onceMode = onceMode,
            onModeChange = { onceMode = it },
            selectedDays = selectedDays,
            onDaysChange = { selectedDays = it },
            selectedDate = selectedDate,
            onDateChange = { selectedDate = it },
        )

        Spacer(modifier = Modifier.height(FinkiDimens.Space2))

        FinkiPrimaryButton(
            text = "Зачувај измени",
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else if (onceMode && dueMillis(selectedDate, timeText) <= System.currentTimeMillis()) {
                    Toast.makeText(context, "Избраниот датум и време веќе поминале.", Toast.LENGTH_LONG).show()
                } else {
                    val updatedReminder = reminder!!.copy(
                        title = title.trim(),
                        message = message.trim(),
                        icon = selectedIcon,
                        hour = selectedHour,
                        minute = selectedMinute,
                        repeatDays = if (onceMode) emptyList() else selectedDays.sorted(),
                        isActive = isActive,
                        timeZone = TimeZone.getDefault().id,
                        date = if (onceMode) selectedDate else null
                    )

                    viewModel.updateReminder(updatedReminder)
                    onSaved()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank()
        )

        // Delete lives here, since the list in "Сите потсетници" has no delete icon
        FinkiOutlinedButton(
            text = "Избриши потсетник",
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Default.Delete
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Избриши потсетник?") },
            text = { Text("Дали сте сигурни дека сакате да го избришете потсетникот \"$title\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteReminder(reminderId)
                    confirmDelete = false
                    onSaved()
                }) { Text("Избриши") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Откажи") }
            }
        )
    }
}
