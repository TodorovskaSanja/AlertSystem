package com.example.alertsystem.ui.reminders

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.alertsystem.core.model.longDate
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import java.text.SimpleDateFormat
import java.util.*

private val scheduleWeekDays = listOf(
    1 to "Пон", 2 to "Вто", 3 to "Сре", 4 to "Чет", 5 to "Пет", 6 to "Саб", 7 to "Нед"
)

// "Повторување" block shared by Add and Edit=
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleSection(
    onceMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    selectedDays: Set<Int>,
    onDaysChange: (Set<Int>) -> Unit,
    selectedDate: String,                 // "yyyy-MM-dd"
    onDateChange: (String) -> Unit,
) {
    val context = LocalContext.current

    fun openDatePicker() {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { time = format.parse(selectedDate) ?: Date() }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onDateChange("%04d-%02d-%02d".format(year, month + 1, day))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).apply {
            // no dates in the past
            datePicker.minDate = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }.show()
    }

    Text(text = "Повторување", style = MaterialTheme.typography.titleMedium)

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
    ) {
        FilterChip(
            selected = !onceMode,
            onClick = { onModeChange(false) },
            label = { Text("По денови") },
            leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null) },
        )
        FilterChip(
            selected = onceMode,
            onClick = { onModeChange(true) },
            label = { Text("Еднаш, на датум") },
            leadingIcon = { Icon(Icons.Rounded.Event, contentDescription = null) },
        )
    }

    if (onceMode) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = longDate(selectedDate),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { openDatePicker() }) { Text("Избери датум") }
        }
    } else {
        Text(
            text = "Изберете ги деновите во кои треба да се повторува потсетникот.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
        ) {
            scheduleWeekDays.forEach { (dayNumber, dayLabel) ->
                FilterChip(
                    selected = dayNumber in selectedDays,
                    onClick = {
                        onDaysChange(if (dayNumber in selectedDays) selectedDays - dayNumber else selectedDays + dayNumber)
                    },
                    label = { Text(dayLabel) },
                )
            }
        }
    }
}
