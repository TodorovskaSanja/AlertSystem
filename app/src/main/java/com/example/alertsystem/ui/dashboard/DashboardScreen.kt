package com.example.alertsystem.ui.dashboard

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.model.Reminder
import com.example.alertsystem.core.model.Status
import com.example.alertsystem.ui.components.FitText
import com.example.alertsystem.ui.components.ReminderCard
import com.example.alertsystem.ui.components.ReminderScheduleCard
import com.example.alertsystem.ui.components.scheduleLabel
import com.example.alertsystem.ui.history.HistoryViewModel
import com.example.alertsystem.ui.history.rememberHistoryViewModel
import com.example.alertsystem.ui.reminders.ReminderViewModel
import com.example.alertsystem.ui.reminders.rememberReminderViewModel
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiOutlinedButton
import mk.ukim.finki.blizu.core.designsystem.FinkiPalette
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import java.util.*

val sampleReminders = listOf(
    Reminder(1, "Утринска терапија", "09:00", Status.CONFIRMED, "Потврдено во 09:03"),
    Reminder(2, "Пиење вода", "11:00", Status.SNOOZED, "Одложено до 11:15"),
    Reminder(3, "Попладневна прошетка", "15:00", Status.MISSED, "Пропуштено"),
    Reminder(4, "Вечерна терапија", "20:00", Status.CONFIRMED, "Потврдено во 20:02")
)

val sampleSchedule = listOf(
    ReminderEntity(1, "Утринска терапија", "", "medication", 9, 0, (1..7).toList(), true, "Europe/Skopje"),
    ReminderEntity(2, "Пиење вода", "", "water", 11, 0, (1..7).toList(), true, "Europe/Skopje"),
    ReminderEntity(3, "Попладневна прошетка", "", "walk", 15, 0, (1..5).toList(), true, "Europe/Skopje"),
    ReminderEntity(4, "Вечерна терапија", "", "medication", 20, 0, (1..7).toList(), false, "Europe/Skopje"),
)

@Composable
fun DashboardScreen(
    onAddReminder: () -> Unit = {},
    onEditReminder: (Int) -> Unit = {},
    historyViewModel: HistoryViewModel = rememberHistoryViewModel(),
    reminderViewModel: ReminderViewModel = rememberReminderViewModel(),
) {
    val today by historyViewModel.today.collectAsState()
    val all by reminderViewModel.reminders.collectAsState()
    DashboardContent(
        today = today,
        all = all,
        onToggle = reminderViewModel::updateReminderStatus,
        onAddReminder = onAddReminder,
        onEditReminder = onEditReminder,
    )
}

@Composable
fun DashboardContent(
    today: List<Reminder>,
    all: List<ReminderEntity>,
    onToggle: (Int, Boolean) -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (Int) -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(0) }

    val confirmed = today.count { it.status == Status.CONFIRMED }
    val snoozed = today.count { it.status == Status.SNOOZED }
    val missed = today.count { it.status == Status.MISSED }
    val summary = "$confirmed од ${today.size} потврдени"
    val details = "Одложени: $snoozed · Пропуштени: $missed"

    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context) { ready = it == TextToSpeech.SUCCESS } }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    // Reads whichever tab is open
    fun readAloud() {
        if (!ready || tts.setLanguage(Locale("mk", "MK")) < TextToSpeech.LANG_AVAILABLE) {
            Toast.makeText(context, "Гласот не е достапен на овој уред", Toast.LENGTH_LONG).show()
            return
        }
        val text = if (tab == 0) {
            "$summary. $details. " + today.joinToString(". ") { "${it.time}, ${it.title}, ${it.detail}" }
        } else {
            "Имате ${all.size} потсетници. " + all.joinToString(". ") {
                "${it.title}, %02d:%02d, ${scheduleLabel(it)}, ".format(it.hour, it.minute) +
                    if (it.isActive) "вклучен" else "исклучен"
            }
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "screen")
    }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        // extra bottom space so the floating button never covers the last card
        contentPadding = PaddingValues(top = FinkiDimens.Space4, bottom = 112.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FitText(
                    "Потсетници",
                    modifier = Modifier.weight(1f).padding(end = FinkiDimens.Space2),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = ::readAloud,
                    modifier = Modifier.heightIn(min = FinkiDimens.TargetMin),
                    shape = RoundedCornerShape(FinkiDimens.RadiusLg),
                    border = BorderStroke(2.dp, FinkiPalette.Steel),
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(FinkiDimens.Space2))
                    Text("Прочитај", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item { SegmentedTabs(selected = tab, onSelect = { tab = it }) }

        if (tab == 0) {
            // ---------- Денес ----------
            item {
                OutlinedCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                    Column(Modifier.padding(FinkiDimens.Space4)) {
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
            if (today.isEmpty()) item { Text("Нема потсетници за денес", style = MaterialTheme.typography.bodyLarge) }
            items(today, key = { it.id }) { ReminderCard(it) }
        } else {
            // all reminders
            if (all.isEmpty()) item {
                Text("Сè уште немате потсетници.", style = MaterialTheme.typography.bodyLarge)
            }
            items(all, key = { it.id }) { reminder ->
                ReminderScheduleCard(
                    reminder = reminder,
                    onToggle = { onToggle(reminder.id, it) },
                    onClick = { onEditReminder(reminder.id) },
                )
            }
        }
    }

    // floating "add" button, shown on both tabs
    ExtendedFloatingActionButton(
        onClick = onAddReminder,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(FinkiDimens.Space4)
            .heightIn(min = FinkiDimens.TargetLarge),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary,
        icon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(FinkiDimens.IconMd)) },
        text = { Text("Додај", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
    )
    }
}

// Pill-shaped tab switcher
@Composable
private fun SegmentedTabs(selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FinkiTheme.extra.statusOkBg)
            .padding(FinkiDimens.Space1),
    ) {
        listOf("Денес", "Сите потсетници").forEachIndexed { index, label ->
            val isSelected = selected == index
            Box(
                modifier = Modifier
                    .weight(if (index == 0) 0.8f else 1.2f)   // the longer label gets more room
                    .heightIn(min = FinkiDimens.TargetMin)
                    .clip(shape)
                    .background(if (isSelected) MaterialTheme.colorScheme.tertiary else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) }),
                contentAlignment = Alignment.Center,
            ) {
                FitText(
                    label,
                    modifier = Modifier.padding(horizontal = FinkiDimens.Space3),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = if (isSelected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Preview
@Composable
fun DashboardPreview() {
    FinkiTheme {
        Surface {
            DashboardContent(
                today = sampleReminders,
                all = sampleSchedule,
                onToggle = { _, _ -> },
                onAddReminder = {},
                onEditReminder = {},
            )
        }
    }
}
