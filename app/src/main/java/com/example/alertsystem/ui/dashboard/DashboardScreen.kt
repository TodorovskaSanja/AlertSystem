package com.example.alertsystem.ui.dashboard

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.model.Reminder
import com.example.alertsystem.core.model.Status
import com.example.alertsystem.ui.components.ReminderCard
import com.example.alertsystem.ui.history.HistoryViewModel
import com.example.alertsystem.ui.history.rememberHistoryViewModel
import com.example.alertsystem.ui.history.HistoryDay
import com.example.alertsystem.core.model.todayUtcMillis
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import java.text.SimpleDateFormat
import java.util.*
import mk.ukim.finki.blizu.core.designsystem.FinkiSecondaryButton

val sampleReminders = listOf(
    Reminder(1, "Утринска терапија", "09:00", Status.CONFIRMED, "Потврдено во 09:03"),
    Reminder(2, "Пиење вода", "11:00", Status.SNOOZED, "Одложено до 11:15"),
    Reminder(3, "Попладневна прошетка", "15:00", Status.MISSED, "Пропуштено"),
    Reminder(4, "Вечерна терапија", "20:00", Status.CONFIRMED, "Потврдено во 20:02")
)

@Composable
fun DashboardScreen(
    onOpenReminderSchedule: () -> Unit = {},
    viewModel: HistoryViewModel = rememberHistoryViewModel(),
) {
    val today by viewModel.today.collectAsState()
    val history by viewModel.history.collectAsState()
    val filterDate by viewModel.filterDate.collectAsState()
    DashboardContent(
        today = today,
        history = history,
        filterDate = filterDate,
        onFilterChange = viewModel::setFilter,
        onOpenReminderSchedule = onOpenReminderSchedule,
    )
}

private fun dateLabel(millis: Long): String {
    val format = SimpleDateFormat("d MMMM", Locale("mk", "MK"))
    format.timeZone = TimeZone.getTimeZone("UTC")
    val date = format.format(Date(millis))
    return if (millis == todayUtcMillis()) "Денес, $date" else date
}

@Composable
fun DashboardContent(
    today: List<Reminder>,
    history: List<HistoryDay>,
    filterDate: Long?,
    onFilterChange: (Long?) -> Unit,
    onOpenReminderSchedule: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    val confirmed = today.count { it.status == Status.CONFIRMED }
    val snoozed = today.count { it.status == Status.SNOOZED }
    val missed = today.count { it.status == Status.MISSED }
    val summary = "$confirmed од ${today.size} потврдени"
    val details = "Одложени: $snoozed · Пропуштени: $missed"

    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context) { ready = it == TextToSpeech.SUCCESS } }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    fun readAloud() {
        if (!ready || tts.setLanguage(Locale("mk", "MK")) < TextToSpeech.LANG_AVAILABLE) {
            Toast.makeText(context, "Гласот не е достапен на овој уред", Toast.LENGTH_LONG).show()
            return
        }
        val list = today.joinToString(". ") { "${it.time}, ${it.title}, ${it.detail}" }
        tts.speak("$summary. $details. $list", TextToSpeech.QUEUE_FLUSH, null, "screen")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Потсетници",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (tab == 0) OutlinedButton(onClick = ::readAloud) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Прочитај")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Денес", "Сите потсетници").forEachIndexed { index, label ->
                    val modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics {
                        selected = tab == index
                        role = Role.Tab
                    }
                    if (tab == index) Button(
                        onClick = { tab = index },
                        modifier = modifier,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) { Text(label) }
                    else OutlinedButton(onClick = { tab = index }, modifier = modifier) { Text(label) }
                }
            }
        }
        item {
            FinkiSecondaryButton(
                text = "Управувај со потсетници",
                onClick = onOpenReminderSchedule,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (tab == 0) {
            item {
                OutlinedCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                    Column(Modifier.padding(16.dp)) {
                        Text(summary, style = MaterialTheme.typography.titleLarge)
                        val missedColor = FinkiTheme.extra.statusReview
                        Text(
                            buildAnnotatedString {
                                append("Одложени: $snoozed · ")
                                withStyle(SpanStyle(color = missedColor)) {
                                    append("Пропуштени: $missed")
                                }
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            if (today.isEmpty()) item { Text("Нема потсетници за денес") }
            items(today, key = { it.id }) { ReminderCard(it) }
        } else {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { showPicker = true },
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            filterDate?.let { dateLabel(it) } ?: "Сите датуми",
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Филтрирај по датум")
                    }
                    if (filterDate != null) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { onFilterChange(null) },
                            modifier = Modifier.heightIn(min = 56.dp)
                        ) { Text("Исчисти") }
                    }
                }
            }
            if (history.isEmpty()) item {
                Text(if (filterDate == null) "Сè уште нема записи" else "Нема потсетници за овој датум")
            }
            history.forEach { day ->
                item(key = "header-${day.date}") {
                    Text(
                        day.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                // the same reminder appears on many days, so the key needs the date too
                items(day.reminders, key = { "${day.date}-${it.id}" }) { ReminderCard(it) }
            }
        }
    }

    if (showPicker) DateDialog(
        initial = filterDate ?: todayUtcMillis(),
        onPick = { onFilterChange(it) },
        onClose = { showPicker = false }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(initial: Long, onPick: (Long) -> Unit, onClose: () -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial)
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let(onPick)
                onClose()
            }) { Text("Избери") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Откажи") } }
    ) { DatePicker(state) }
}

@Preview
@Composable
fun DashboardPreview() {
    FinkiTheme {
        Surface {
            DashboardContent(
                today = sampleReminders,
                history = listOf(HistoryDay("2026-12-19", "Денес, 19 декември", sampleReminders)),
                filterDate = null,
                onFilterChange = {},
            )
        }
    }
}