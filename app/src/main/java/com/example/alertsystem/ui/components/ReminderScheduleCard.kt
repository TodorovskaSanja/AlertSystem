package com.example.alertsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.model.dueMillis
import com.example.alertsystem.core.model.shortDate
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiPalette
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

// Card for one reminder in the "Сите потсетници" tab
@Composable
fun ReminderScheduleCard(
    reminder: ReminderEntity,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val time = "%02d:%02d".format(reminder.hour, reminder.minute)
    val repeat = scheduleLabel(reminder)
    val stateText = if (reminder.isActive) "Вклучен" else "Исклучен"

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        border = androidx.compose.foundation.BorderStroke(1.dp, FinkiTheme.extra.divider),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(FinkiDimens.Space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Large icon tile
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(FinkiTheme.extra.statusOkBg, RoundedCornerShape(FinkiDimens.RadiusMd)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    reminderIcon(reminder.icon),
                    contentDescription = null,
                    tint = reminderIconTint(reminder.icon),
                    modifier = Modifier.size(36.dp),
                )
            }

            Spacer(Modifier.width(FinkiDimens.Space4))

            // Title, time and repeat; read as one sentence by TalkBack
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${reminder.title}, $time, $repeat"
                    },
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space1),
            ) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(FinkiDimens.Space1))
                    Text(time, style = MaterialTheme.typography.bodyLarge)
                    Text(" · ", style = MaterialTheme.typography.bodyLarge)
                    Icon(
                        if (reminder.date == null && reminder.repeatDays.size == 7) Icons.Rounded.Repeat else Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(repeat, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.width(FinkiDimens.Space2))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = reminder.isActive,
                    onCheckedChange = onToggle,
                    modifier = Modifier.semantics {
                        contentDescription = reminder.title
                        stateDescription = stateText
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                        checkedThumbColor = Color.White,
                    ),
                )
                Text(
                    stateText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (reminder.isActive) MaterialTheme.colorScheme.tertiary
                            else FinkiTheme.extra.inkMuted,
                )
            }
        }
    }
}

fun reminderIcon(icon: String): ImageVector = when (icon) {
    "medication" -> Icons.Rounded.Medication
    "water" -> Icons.Rounded.LocalDrink
    "meal" -> Icons.Rounded.Restaurant
    "walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
    else -> Icons.Rounded.Notifications
}

@Composable
private fun reminderIconTint(icon: String): Color = when (icon) {
    "water", "walk" -> FinkiPalette.Blue
    "medication" -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.tertiary
}

/** "Еднаш · 15 јануари" for a dated reminder, otherwise the weekday label */
fun scheduleLabel(r: ReminderEntity): String {
    val date = r.date ?: return repeatLabel(r.repeatDays)
    val time = "%02d:%02d".format(r.hour, r.minute)
    val past = dueMillis(date, time) < System.currentTimeMillis()
    return "Еднаш · ${shortDate(date)}" + if (past) " (поминато)" else ""
}

/** "Секој ден", "Пон – Пет", "Викенд", or a list like "Пон, Сре, Пет" */
fun repeatLabel(days: List<Int>): String {
    val sorted = days.distinct().sorted()
    val names = mapOf(1 to "Пон", 2 to "Вто", 3 to "Сре", 4 to "Чет", 5 to "Пет", 6 to "Саб", 7 to "Нед")
    return when {
        sorted.isEmpty() -> "Нема избрани денови"
        sorted.size == 7 -> "Секој ден"
        sorted == listOf(1, 2, 3, 4, 5) -> "Пон – Пет"
        sorted == listOf(6, 7) -> "Викенд"
        else -> sorted.mapNotNull { names[it] }.joinToString(", ")
    }
}
