package com.example.alertsystem.ui.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.alertsystem.core.database.ReminderHistory
import com.example.alertsystem.core.firebase.FirebaseProvider
import com.example.alertsystem.core.model.Reminder
import com.example.alertsystem.core.model.Status
import com.example.alertsystem.ui.alarm.AlarmNotifications
import com.example.alertsystem.ui.components.FitText
import com.example.alertsystem.ui.alarm.AlarmScheduler
import com.example.alertsystem.ui.history.HistoryViewModel
import com.example.alertsystem.ui.history.rememberHistoryViewModel
import mk.ukim.finki.blizu.core.designsystem.*
import java.text.SimpleDateFormat
import java.util.*

// Home screen for the patient
@Composable
fun HomeScreen(viewModel: HistoryViewModel = rememberHistoryViewModel()) {
    val today by viewModel.today.collectAsState()
    val context = LocalContext.current

    // The next reminder that still needs an answer today
    val next = today.firstOrNull { it.status == Status.PENDING || it.status == Status.SNOOZED }

    fun comingSoon(feature: String) =
        Toast.makeText(context, "$feature – во изработка", Toast.LENGTH_SHORT).show()

    HomeContent(
        next = next,
        onConfirm = { reminder ->
            // Same as pressing "Потврди" on the alarm screen
            ReminderHistory.record(context, reminder.id, Status.CONFIRMED)
            AlarmScheduler.cancelSnooze(context, reminder.id)
            AlarmNotifications.cancel(context, reminder.id)
            Toast.makeText(context, "Потврдено: ${reminder.title}", Toast.LENGTH_SHORT).show()
        },
        onVoiceHelp = { comingSoon("Гласовен асистент") },
        onCall = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))) },
        onTakeMeHome = { comingSoon("Навигација до дома") },
        onSafety = { comingSoon("Безбедност и проверки") },
        onSignOut = { FirebaseProvider.auth.signOut() },
    )
}

@Composable
fun HomeContent(
    next: Reminder?,
    onConfirm: (Reminder) -> Unit,
    onVoiceHelp: () -> Unit,
    onCall: () -> Unit,
    onTakeMeHome: () -> Unit,
    onSafety: () -> Unit,
    onSignOut: () -> Unit,
    now: Date = Date(),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
    ) {
        // Header
        Column {
            Text(
                "БЛИЗУ",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(FinkiDimens.Space3))
            FitText(
                greeting(now),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                dateText(now),
                style = MaterialTheme.typography.titleMedium,
                color = FinkiTheme.extra.inkMuted,
            )
        }

        NextReminderCard(next, onConfirm)

        // Big voice-help button
        Button(
            onClick = onVoiceHelp,
            modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
            shape = RoundedCornerShape(FinkiDimens.RadiusLg),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
        ) {
            Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(FinkiDimens.IconLg))
            Spacer(Modifier.width(FinkiDimens.Space3))
            Text("Побарај помош со глас", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Two buttons
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
        ) {
            HomeTile("Јави се", Icons.Outlined.Phone, onCall, Modifier.weight(1f).fillMaxHeight())
            HomeTile("Однеси ме дома", Icons.Outlined.Home, onTakeMeHome, Modifier.weight(1f).fillMaxHeight())
        }

        // Safety and checks row
        OutlinedCard(
            onClick = onSafety,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(FinkiDimens.RadiusLg),
            border = BorderStroke(1.dp, FinkiTheme.extra.divider),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Row(
                modifier = Modifier.heightIn(min = FinkiDimens.TargetLarge).padding(horizontal = FinkiDimens.Space5),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(FinkiDimens.IconMd))
                Spacer(Modifier.width(FinkiDimens.Space4))
                Text("Безбедност и проверки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        TextButton(onClick = onSignOut, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Одјави се")
        }
    }
}

@Composable
private fun NextReminderCard(next: Reminder?, onConfirm: (Reminder) -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        border = BorderStroke(1.dp, FinkiTheme.extra.divider),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(FinkiDimens.Space4),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        ) {
            if (next == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null,
                        tint = FinkiTheme.extra.statusOk, modifier = Modifier.size(FinkiDimens.IconLg))
                    Spacer(Modifier.width(FinkiDimens.Space3))
                    Text("Нема повеќе потсетници за денес", style = MaterialTheme.typography.titleLarge)
                }
            } else {
                val label = if (next.status == Status.SNOOZED) next.detail else "Следен потсетник · ${next.time}"
                Text(label, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = FinkiTheme.extra.inkMuted)
                Text(next.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                FinkiSecondaryButton(
                    text = "Потврди",
                    onClick = { onConfirm(next) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = FinkiDimens.TargetLarge),
                    icon = Icons.Rounded.Check,
                )
            }
        }
    }
}

@Composable
private fun HomeTile(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        color = FinkiTheme.extra.statusOkBg,
        contentColor = MaterialTheme.colorScheme.tertiary,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(FinkiDimens.Space4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3, Alignment.CenterVertically),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(FinkiDimens.IconLg))
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
        }
    }
}

private fun greeting(now: Date): String {
    val hour = Calendar.getInstance().apply { time = now }.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Добро утро"
        in 12..17 -> "Добар ден"
        else -> "Добра вечер"
    }
}

private fun dateText(now: Date): String =
    SimpleDateFormat("EEEE, d MMMM", Locale("mk", "MK")).format(now)
        .replaceFirstChar { it.titlecase(Locale("mk", "MK")) }

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    FinkiTheme {
        Surface {
            HomeContent(
                next = Reminder(1, "Утринска терапија", "09:00", Status.PENDING, "Закажано"),
                onConfirm = {}, onVoiceHelp = {}, onCall = {}, onTakeMeHome = {}, onSafety = {}, onSignOut = {},
            )
        }
    }
}
