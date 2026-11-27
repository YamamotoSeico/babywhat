@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.data.CareRepository
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.formatMinutes
import com.babywhat.app.ui.components.EmojiBadge
import com.babywhat.app.ui.util.clockText
import com.babywhat.app.ui.util.dayText
import com.babywhat.app.ui.util.durationText
import com.babywhat.app.ui.util.ticker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class LogUiState(
    val now: Long = System.currentTimeMillis(),
    val events: List<CareEvent> = emptyList(),
) {
    val ongoingSleep: CareEvent? get() = events.firstOrNull { it.isOngoingSleep }
}

class LogViewModel(careRepository: CareRepository) : CareActionsViewModel(careRepository) {
    val state: StateFlow<LogUiState> = combine(careRepository.observeRecent(1500), ticker(60_000L)) { events, now ->
        LogUiState(now, events)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LogUiState())

    fun delete(event: CareEvent) {
        viewModelScope.launch { careRepository.delete(event) }
    }
}

@Composable
fun LogScreen() {
    val vm: LogViewModel = viewModel(factory = appViewModelFactory { LogViewModel(it.careRepository) })
    val state by vm.state.collectAsStateWithLifecycle()
    var sheetType by rememberSaveable { mutableStateOf<CareType?>(null) }
    var pendingDelete by remember { mutableStateOf<CareEvent?>(null) }
    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now(zone)
    val groups = remember(state.events, state.now) { groupByDay(state.events, state.now, zone) }
    val todaySummary = remember(state.events, state.now) { summarizeDay(today, state.events, state.now, zone) }

    Scaffold(topBar = { TopAppBar(title = { Text("육아 기록", fontWeight = FontWeight.Bold) }) }) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { SummaryCard(title = "오늘", summary = todaySummary) }
            item { QuickAddRow(ongoingSleep = state.ongoingSleep, onAdd = { sheetType = it }) }
            state.ongoingSleep?.let { sleep ->
                item { OngoingSleepBanner(sleep, state.now, onWake = { sheetType = CareType.SLEEP }) }
            }
            if (groups.isEmpty()) {
                item {
                    Text(
                        "아직 기록이 없어요.\n위의 버튼으로 첫 기록을 남겨 보세요.\n기록이 쌓이면 울음 분석이 더 정확해져요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    )
                }
            }
            groups.forEach { group ->
                item(key = "day-${group.date}") { DayHeader(group, today) }
                items(group.events, key = { it.id }) { event ->
                    EventRow(event = event, now = state.now, onDelete = { pendingDelete = event })
                }
            }
        }
    }

    sheetType?.let { type ->
        AddEventSheet(type = type, ongoingSleep = state.ongoingSleep, actions = vm, onDismiss = { sheetType = null })
    }
    pendingDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("기록을 지울까요?") },
            text = { Text("${clockText(event.startTime)} · ${event.summary}") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(event)
                    pendingDelete = null
                }) { Text("지우기") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("취소") } },
        )
    }
}

/** 수유·수면·기저귀 빠른 기록 버튼 줄. 홈 화면에서도 쓴다. */
@Composable
fun QuickAddRow(ongoingSleep: CareEvent?, onAdd: (CareType) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickButton("🍼", "수유", Modifier.weight(1f)) { onAdd(CareType.FEED) }
        QuickButton("😴", if (ongoingSleep != null) "깼어요" else "잠들었어요", Modifier.weight(1f)) { onAdd(CareType.SLEEP) }
        QuickButton("🧷", "기저귀", Modifier.weight(1f)) { onAdd(CareType.DIAPER) }
    }
}

@Composable
private fun QuickButton(emoji: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier,
    ) {
        Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 26.sp)
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun SummaryCard(title: String, summary: DaySummary, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(top = 8.dp))
            Row(Modifier.fillMaxWidth()) {
                SummaryStat(
                    "🍼 수유",
                    "${summary.feedCount}회",
                    if (summary.feedMl > 0) "총 ${summary.feedMl}ml" else null,
                    Modifier.weight(1f),
                )
                SummaryStat("😴 수면", formatMinutes(summary.sleepMinutes), null, Modifier.weight(1f))
                SummaryStat(
                    "🧷 기저귀",
                    "${summary.diaperCount}회",
                    if (summary.dirtyCount > 0) "대변 ${summary.dirtyCount}회" else null,
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, sub: String?, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun OngoingSleepBanner(sleep: CareEvent, now: Long, onWake: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("😴", fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                "${clockText(sleep.startTime)}부터 자는 중 · ${durationText(sleep.startTime, now)}째",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onWake) { Text("깼어요") }
        }
    }
}

@Composable
private fun DayHeader(group: DayGroup, today: LocalDate) {
    val s = group.summary
    val parts = buildList {
        if (s.feedCount > 0) add("수유 ${s.feedCount}회")
        if (s.sleepMinutes > 0) add("수면 ${formatMinutes(s.sleepMinutes)}")
        if (s.diaperCount > 0) add("기저귀 ${s.diaperCount}회")
    }
    Column(Modifier.padding(top = 12.dp, bottom = 2.dp)) {
        Text(dayText(group.date, today), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (parts.isNotEmpty()) {
            Text(
                parts.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EventRow(event: CareEvent, now: Long, onDelete: () -> Unit) {
    val detail = when {
        event.type == CareType.SLEEP && event.endTime == null -> "${durationText(event.startTime, now)}째 자는 중"
        event.endTime != null -> "${clockText(event.startTime)} ~ ${clockText(event.endTime)}"
        else -> null
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            clockText(event.startTime),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(76.dp),
        )
        EmojiBadge(event.type.emoji, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(event.summary, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            event.stoolColor?.warning?.let {
                Text("확인 필요: 진료가 필요할 수 있는 색이에요", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "기록 삭제", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
