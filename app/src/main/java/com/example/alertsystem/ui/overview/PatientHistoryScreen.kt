package com.example.alertsystem.ui.overview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertsystem.core.database.ReminderContainer
import com.example.alertsystem.core.database.ReminderLogDao
import com.example.alertsystem.core.database.ReminderRepository
import com.example.alertsystem.core.model.*
import com.example.alertsystem.ui.components.FitText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

// state

enum class HistoryFilter(val label: String) { ALL("Сите"), CONFIRMED("Потврдени"), MISSED("Пропуштени") }

data class HistoryGroup(val date: String, val label: String, val items: List<TodayItem>)

data class PatientHistoryState(
    val patientName: String = "Баба Марија",
    val filter: HistoryFilter = HistoryFilter.ALL,
    val date: String? = null,               // one day only, or null for all days
    val confirmed: Int = 0,
    val missed: Int = 0,
    val groups: List<HistoryGroup> = emptyList(),
)

// view model

class PatientHistoryViewModel(
    repository: ReminderRepository,
    logDao: ReminderLogDao,
    initialDate: String?,
) : ViewModel() {

    private val filter = MutableStateFlow(HistoryFilter.ALL)
    private val date = MutableStateFlow(initialDate)
    private val ticker = flow { while (true) { emit(System.currentTimeMillis()); delay(60_000) } }

    fun setFilter(f: HistoryFilter) { filter.value = f }
    fun clearDate() { date.value = null }

    val state: StateFlow<PatientHistoryState> = combine(
        logDao.all(),                    // newest day first
        repository.getAllReminders(),
        filter, date, ticker,
    ) { logs, reminders, f, d, now ->
        val byId = reminders.associateBy { it.id }
        val todayKey = dayKey(now)

        // Every occurrence that rang, with its resolved status
        val all = logs
            .filter { it.date <= todayKey && (d == null || it.date == d) }
            .map { log ->
                val due = dueMillis(log.date, log.time)
                val status = resolveStatus(log.status, log.at, due, now)
                val r = byId[log.reminderId]
                TodayItem(
                    reminderId = log.reminderId,
                    title = log.title,
                    time = log.time,
                    status = status,
                    date = log.date,
                    detail = statusDetail(status, log.at),
                    message = r?.message.orEmpty(),
                    icon = r?.icon.orEmpty(),
                )
            }

        val shown = all.filter {
            when (f) {
                HistoryFilter.ALL -> true
                HistoryFilter.CONFIRMED -> it.status == Status.CONFIRMED
                HistoryFilter.MISSED -> it.status == Status.MISSED
            }
        }

        PatientHistoryState(
            filter = f,
            date = d,
            confirmed = all.count { it.status == Status.CONFIRMED },
            missed = all.count { it.status == Status.MISSED },
            groups = shown.groupBy { it.date }.map { (key, items) ->
                HistoryGroup(key, dayTitle(key, now), items.sortedBy { it.time })
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PatientHistoryState(date = initialDate))

    private fun dayTitle(key: String, now: Long) = when (key) {
        dayKey(now) -> "Денес, ${shortDate(key)}"
        dayKey(now - 24 * 60 * 60 * 1000L) -> "Вчера, ${shortDate(key)}"
        else -> longDate(key)
    }
}

class PatientHistoryViewModelFactory(
    private val repository: ReminderRepository,
    private val logDao: ReminderLogDao,
    private val date: String?,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PatientHistoryViewModel(repository, logDao, date) as T
    }
}

@Composable
fun rememberPatientHistoryViewModel(date: String?): PatientHistoryViewModel {
    val context = LocalContext.current.applicationContext
    val factory = remember(context, date) {
        val container = ReminderContainer(context)
        PatientHistoryViewModelFactory(container.repository, container.logDao, date)
    }
    return viewModel(key = "patient-history-$date", factory = factory)
}

// screen

@Composable
fun PatientHistoryScreen(date: String?, onBack: () -> Unit) {
    val viewModel = rememberPatientHistoryViewModel(date)
    val state by viewModel.state.collectAsState()
    PatientHistoryContent(state, onBack, viewModel::setFilter, viewModel::clearDate)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientHistoryContent(
    state: PatientHistoryState,
    onBack: () -> Unit,
    onFilter: (HistoryFilter) -> Unit,
    onClearDate: () -> Unit,
) {
    var opened by remember { mutableStateOf<TodayItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        contentPadding = PaddingValues(vertical = FinkiDimens.Space4),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(FinkiDimens.TargetMin)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Column(Modifier.weight(1f)) {
                    FitText("Историја", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text(state.patientName, style = MaterialTheme.typography.bodyLarge,
                        color = FinkiTheme.extra.inkMuted)
                }
            }
        }

        // Totals
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3)) {
                TotalTile("Потврдени", state.confirmed, Status.CONFIRMED, Modifier.weight(1f))
                TotalTile("Пропуштени", state.missed, Status.MISSED, Modifier.weight(1f))
            }
        }

        // Filters
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            ) {
                HistoryFilter.values().forEach { f ->
                    FilterChip(
                        selected = state.filter == f,
                        onClick = { onFilter(f) },
                        label = { Text(f.label, maxLines = 1, softWrap = false) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                if (state.date != null) {
                    InputChip(
                        selected = true,
                        onClick = onClearDate,
                        label = { Text(shortDate(state.date)) },
                        trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Прикажи ги сите денови") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        if (state.groups.isEmpty()) item {
            Text("Нема записи", style = MaterialTheme.typography.bodyLarge)
        }

        state.groups.forEach { group ->
            item(key = "h-${group.date}") {
                Text(group.label, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = FinkiDimens.Space2))
            }
            items(group.items, key = { "${group.date}-${it.reminderId}" }) { item ->
                HistoryRow(item) { opened = item }
            }
        }
    }

    opened?.let { ReminderDetailDialog(it) { opened = null } }
}

@Composable
private fun TotalTile(label: String, count: Int, status: Status, modifier: Modifier) {
    val v = status.visual()
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = v.bg) {
        Column(Modifier.padding(horizontal = FinkiDimens.Space3, vertical = FinkiDimens.Space4)) {
            Text(count.toString(), style = MaterialTheme.typography.displaySmall, color = v.tint)
            // one line: shrinks a little on narrow phones / large system font instead of wrapping
            FitText(label, style = MaterialTheme.typography.titleMedium, color = v.tint)
        }
    }
}

@Composable
private fun HistoryRow(item: TodayItem, onClick: () -> Unit) {
    val v = item.status.visual()
    val missed = item.status == Status.MISSED
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(if (missed) 2.dp else 1.dp, if (missed) v.tint else FinkiTheme.extra.divider),
    ) {
        Row(Modifier.padding(FinkiDimens.Space4), verticalAlignment = Alignment.CenterVertically) {
            Circle(v.icon, v.tint, v.bg, 48.dp)
            Spacer(Modifier.width(FinkiDimens.Space4))
            Column(Modifier.weight(1f)) {
                Text(item.time, style = MaterialTheme.typography.bodyMedium)
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(item.detail, style = MaterialTheme.typography.bodyMedium, color = v.tint)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PatientHistoryPreview() {
    val items = listOf(
        TodayItem(1, "Утринска терапија", "09:00", Status.CONFIRMED, "2026-12-27", "Потврдено во 09:03"),
        TodayItem(3, "Попладневна прошетка", "15:00", Status.MISSED, "2026-12-27", "Пропуштено"),
    )
    FinkiTheme {
        Surface {
            PatientHistoryContent(
                PatientHistoryState(confirmed = 12, missed = 2,
                    groups = listOf(HistoryGroup("2026-12-27", "Вчера, 27 декември", items))),
                {}, {}, {},
            )
        }
    }
}
