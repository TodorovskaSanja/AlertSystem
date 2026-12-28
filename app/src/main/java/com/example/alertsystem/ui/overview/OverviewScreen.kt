package com.example.alertsystem.ui.overview

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertsystem.core.database.ReminderContainer
import com.example.alertsystem.core.model.Status
import mk.ukim.finki.blizu.core.designsystem.*

@Composable
fun rememberOverviewViewModel(): OverviewViewModel {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        val container = ReminderContainer(context)
        OverviewViewModelFactory(container.repository, container.logDao, ReviewedStore(context))
    }
    return viewModel(factory = factory)
}

@Composable
fun OverviewScreen(
    onOpenHistory: (date: String?) -> Unit = {},
    viewModel: OverviewViewModel = rememberOverviewViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    OverviewContent(
        state = state,
        // ACTION_DIAL opens the dialer with the number filled in; needs no permission
        onCall = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${state.patientPhone}"))) },
        onMarkReviewed = viewModel::markReviewed,
        onOpenHistory = onOpenHistory,
    )
}

@Composable
fun OverviewContent(
    state: OverviewUiState,
    onCall: () -> Unit,
    onMarkReviewed: (TodayItem) -> Unit,
    onOpenHistory: (date: String?) -> Unit = {},
) {
    var opened by remember { mutableStateOf<TodayItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        contentPadding = PaddingValues(vertical = FinkiDimens.Space4),
    ) {
        item { PatientHeader(state.patientName, state.dateLabel) }
        items(state.needsCheck, key = { it.reminderId }) { item ->
            NeedsCheckCard(item, state.patientName.split(" ").last(), onCall) { onMarkReviewed(item) }
        }
        item { TodayCard(state, onOpen = { opened = it }) }
        item { WeekCard(state.week, state.weekSummary, onOpenDay = { onOpenHistory(it) }) }
        item {
            FinkiOutlinedButton(
                text = "Целосна историја",
                onClick = { onOpenHistory(null) },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.History,
            )
        }
    }

    opened?.let { ReminderDetailDialog(it) { opened = null } }
}

@Composable
private fun PatientHeader(name: String, date: String) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, FinkiTheme.extra.border),
    ) {
        Row(Modifier.padding(FinkiDimens.Space4), verticalAlignment = Alignment.CenterVertically) {
            Circle(Icons.Default.Person, MaterialTheme.colorScheme.primary, FinkiTheme.extra.statusOkBg, 56.dp)
            Spacer(Modifier.width(FinkiDimens.Space4))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(date, style = MaterialTheme.typography.bodyLarge)
            }
            // Picker for several patients comes later, once Team 1 has caregiver↔patient linking
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Избери лице")
        }
    }
}

@Composable
private fun NeedsCheckCard(item: TodayItem, firstName: String, onCall: () -> Unit, onReviewed: () -> Unit) {
    val x = FinkiTheme.extra
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = x.statusReviewBg),
        border = BorderStroke(2.dp, x.statusReview),
    ) {
        Column(Modifier.padding(FinkiDimens.Space4), verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, null, tint = x.statusReview, modifier = Modifier.size(FinkiDimens.IconMd))
                Spacer(Modifier.width(FinkiDimens.Space2))
                Text("Потребна проверка", style = MaterialTheme.typography.titleLarge,
                    color = x.statusReview, fontWeight = FontWeight.Bold)
            }
            Text("${item.title} во ${item.time} не е потврдено.", style = MaterialTheme.typography.bodyLarge)
            FinkiPrimaryButton("Јави се на $firstName", onCall, Modifier.fillMaxWidth(), icon = Icons.Default.Phone)
            FinkiOutlinedButton("Означи како прегледано", onReviewed, Modifier.fillMaxWidth(), icon = Icons.Default.Check)
        }
    }
}

@Composable
private fun TodayCard(state: OverviewUiState, onOpen: (TodayItem) -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(FinkiDimens.Space4), verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3)) {
            Text("Денес: ${state.confirmedToday} од ${state.today.size} потврдени",
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (state.today.isEmpty()) {
                Text("Нема потсетници за денес", style = MaterialTheme.typography.bodyLarge)
            } else {
                Text("Допрете за детали", style = MaterialTheme.typography.bodySmall, color = FinkiTheme.extra.inkMuted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    state.today.forEach { item ->
                        val (icon, tint, bg, label) = item.status.visual()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            // TalkBack reads "09:00, Утринска терапија, Потврдено"
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClickLabel = "Отвори детали") { onOpen(item) }
                                .padding(FinkiDimens.Space1)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${item.time}, ${item.title}, $label"
                                },
                        ) {
                            Circle(icon, tint, bg, 56.dp)
                            Spacer(Modifier.height(FinkiDimens.Space2))
                            Text(item.time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekCard(week: List<WeekDay>, summary: String, onOpenDay: (String) -> Unit) {
    val x = FinkiTheme.extra
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(FinkiDimens.Space4), verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)) {
            Text("Оваа седмица", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(summary, style = MaterialTheme.typography.bodyLarge)
            Text("Допрете ден за историја", style = MaterialTheme.typography.bodySmall, color = x.inkMuted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                week.forEach { day ->
                    val canOpen = day.state == DayState.OK || day.state == DayState.MISSED
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable(enabled = canOpen, onClickLabel = "Историја за денот") { onOpenDay(day.date) },
                    ) {
                        val border = if (day.isToday) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        else if (day.state == DayState.FUTURE) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        else null
                        when (day.state) {
                            DayState.OK -> Circle(Icons.Default.Check, x.statusOk, x.statusOkBg, 40.dp, border)
                            DayState.MISSED -> Circle(Icons.Default.Warning, x.statusReview, x.statusReviewBg, 40.dp, border)
                            DayState.NO_DATA -> Circle(null, Color.Unspecified, x.statusUnknownBg, 40.dp, border)
                            DayState.FUTURE -> Circle(null, Color.Unspecified, Color.Transparent, 40.dp, border)
                        }
                        Text(day.label, style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

@Composable
internal fun Circle(icon: ImageVector?, tint: Color, background: Color, size: Dp, border: BorderStroke? = null) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(background)
            .then(if (border != null) Modifier.border(border, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size / 2))
    }
}

internal data class StatusVisual(val icon: ImageVector, val tint: Color, val bg: Color, val label: String)

@Composable
internal fun Status.visual(): StatusVisual {
    val x = FinkiTheme.extra
    return when (this) {
        Status.CONFIRMED -> StatusVisual(Icons.Default.Check, x.statusOk, x.statusOkBg, "Потврдено")
        Status.MISSED -> StatusVisual(Icons.Default.Warning, x.statusReview, x.statusReviewBg, "Пропуштено")
        Status.SNOOZED -> StatusVisual(Icons.Default.Schedule, x.statusUnknown, x.statusUnknownBg, "Одложено")
        Status.PENDING -> StatusVisual(Icons.Default.Notifications, x.statusUnknown, x.statusUnknownBg, "Чека")
    }
}

@Preview(showBackground = true)
@Composable
private fun OverviewPreview() {
    val missed = TodayItem(3, "Попладневна прошетка", "15:00", Status.MISSED)
    val state = OverviewUiState(
        dateLabel = "Денес, 19 декември",
        today = listOf(
            TodayItem(1, "Утринска терапија", "09:00", Status.CONFIRMED),
            TodayItem(2, "Пиење вода", "11:00", Status.SNOOZED),
            missed,
            TodayItem(4, "Вечерна терапија", "20:00", Status.CONFIRMED),
        ),
        needsCheck = listOf(missed),
        week = listOf("Пон", "Вто", "Сре", "Чет", "Пет").map { WeekDay(it, DayState.OK, false) } +
                WeekDay("Саб", DayState.MISSED, true) + WeekDay("Нед", DayState.FUTURE, false),
        weekSummary = "5 од 6 дена без пропуштено",
    )
    FinkiTheme { Surface { OverviewContent(state, {}, {}, {}) } }
}