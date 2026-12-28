package com.example.alertsystem.ui.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.model.longDate
import com.example.alertsystem.ui.components.reminderIcon
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

// Details of one occurrence of a reminder (used in Преглед and in the history screen)
@Composable
fun ReminderDetailDialog(item: TodayItem, onDismiss: () -> Unit) {
    val visual = item.status.visual()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                Modifier.size(64.dp).background(FinkiTheme.extra.statusOkBg, RoundedCornerShape(FinkiDimens.RadiusMd)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(reminderIcon(item.icon), contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            }
        },
        title = { Text(item.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3)) {
                if (item.date.isNotEmpty()) DetailRow("Датум", longDate(item.date))
                DetailRow("Закажано за", item.time)

                // Status pill: icon + word, never colour alone
                Row(
                    modifier = Modifier
                        .background(visual.bg, RoundedCornerShape(50))
                        .padding(horizontal = FinkiDimens.Space3, vertical = FinkiDimens.Space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(visual.icon, contentDescription = null, tint = visual.tint,
                        modifier = Modifier.size(FinkiDimens.IconMd))
                    Spacer(Modifier.width(FinkiDimens.Space2))
                    Text(item.detail.ifEmpty { visual.label }, style = MaterialTheme.typography.titleMedium,
                        color = visual.tint)
                }

                if (item.message.isNotBlank()) DetailRow("Порака", item.message)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Затвори") } },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = FinkiTheme.extra.inkMuted)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
