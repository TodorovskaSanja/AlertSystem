package com.example.alertsystem.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alertsystem.core.model.Reminder
import com.example.alertsystem.core.model.Status
import mk.ukim.finki.blizu.core.designsystem.LocalFinkiExtraColors
import androidx.compose.ui.semantics.semantics

@Composable
fun ReminderCard(r: Reminder) {
    val missed = r.status == Status.MISSED
    val extra = LocalFinkiExtraColors.current
    val color = when (r.status) {
        Status.CONFIRMED -> extra.statusOk
        Status.MISSED -> extra.statusReview
        Status.SNOOZED, Status.PENDING -> extra.statusUnknown
    }
    val icon = when (r.status) {
        Status.CONFIRMED -> Icons.Default.Check
        Status.MISSED -> Icons.Default.Warning
        Status.SNOOZED -> Icons.Default.DateRange
        Status.PENDING -> Icons.Default.Notifications
    }
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        border = BorderStroke(if (missed) 2.dp else 1.dp, if (missed) color else Color(0xFFDADCE3))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(r.time, fontSize = 16.sp)
                Text(r.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(r.detail, fontSize = 16.sp, color = color)
            }
        }
    }
}