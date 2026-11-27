@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.analysis.AgeNorms
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.content.AgeTip
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.content.VaccineDose
import com.babywhat.app.data.CareRepository
import com.babywhat.app.data.CryRepository
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.CryRecord
import com.babywhat.app.ui.components.Disclaimer
import com.babywhat.app.ui.components.EmojiBadge
import com.babywhat.app.ui.components.SectionHeader
import com.babywhat.app.ui.log.AddEventSheet
import com.babywhat.app.ui.log.CareActionsViewModel
import com.babywhat.app.ui.log.QuickAddRow
import com.babywhat.app.ui.util.agoText
import com.babywhat.app.ui.util.durationText
import com.babywhat.app.ui.util.ticker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class HomeUiState(
    val now: Long = System.currentTimeMillis(),
    val events: List<CareEvent> = emptyList(),
    val latestCry: CryRecord? = null,
) {
    val lastFeed: CareEvent? get() = events.filter { it.type == CareType.FEED && it.startTime <= now }.maxByOrNull { it.startTime }
    val lastDiaper: CareEvent? get() = events.filter { it.type == CareType.DIAPER && it.startTime <= now }.maxByOrNull { it.startTime }
    val ongoingSleep: CareEvent? get() = events.firstOrNull { it.isOngoingSleep }
    val lastWake: Long? get() = events.filter { it.type == CareType.SLEEP }.mapNotNull { it.endTime }.filter { it <= now }.maxOrNull()
}

class HomeViewModel(careRepository: CareRepository, cryRepository: CryRepository) : CareActionsViewModel(careRepository) {
    val state: StateFlow<HomeUiState> = combine(
        careRepository.observeSince(System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000),
        cryRepository.observeLatest(),
        ticker(30_000L),
    ) { events, cry, now -> HomeUiState(now, events, cry) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

@Composable
fun HomeScreen(
    profile: BabyProfile,
    onStartCry: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenVaccines: () -> Unit,
    onOpenCryHistory: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMindCare: () -> Unit,
) {
    val vm: HomeViewModel = viewModel(factory = appViewModelFactory { HomeViewModel(it.careRepository, it.cryRepository) })
    val state by vm.state.collectAsStateWithLifecycle()
    var sheetType by rememberSaveable { mutableStateOf<CareType?>(null) }
    val today = LocalDate.now()
    val ageDays = profile.ageDays(today)
    val tips = remember(ageDays) { GuideCatalog.tipsForAge(ageDays) }
    val vaccines = remember(ageDays) { GuideCatalog.upcomingVaccines(ageDays, limit = 4) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("베이비왓", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, contentDescription = "설정") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { BabyCard(profile, today) }
            item { CryCallToAction(onStartCry) }
            item { SectionHeader("지금 상황", actionLabel = "기록 보기", onAction = onOpenLog) }
            item { StatusCard(state, ageDays) }
            item { QuickAddRow(ongoingSleep = state.ongoingSleep, onAdd = { sheetType = it }) }
            state.latestCry?.let { cry ->
                item { LatestCryCard(cry, state.now, onOpenCryHistory) }
            }
            if (tips.isNotEmpty()) {
                item { SectionHeader("이 시기에 알아두면 좋아요") }
                items(tips) { tip -> TipCard(tip, onOpenArticle) }
            }
            if (vaccines.isNotEmpty()) {
                item { SectionHeader("다가오는 예방접종", actionLabel = "전체 일정", onAction = onOpenVaccines) }
                item { VaccineCard(vaccines, ageDays, onOpenVaccines) }
            }
            item { MindCareCard(onOpenMindCare) }
            item {
                Disclaimer("베이비왓의 정보와 울음 분석은 참고용이에요. 아기 상태가 걱정되면 소아청소년과 진료를 받으세요.")
            }
        }
    }

    sheetType?.let { type ->
        AddEventSheet(type = type, ongoingSleep = state.ongoingSleep, actions = vm, onDismiss = { sheetType = null })
    }
}

private data class DayMilestone(val label: String, val daysLeft: Int)

/** 50일·100일·200일·300일(태어난 날 = 1일째)과 첫돌 중 다음에 올 날. */
private fun nextDayMilestone(profile: BabyProfile, today: LocalDate): DayMilestone? {
    val count = profile.dayCount(today)
    listOf(50, 100, 200, 300).firstOrNull { it >= count }?.let { return DayMilestone("${it}일", it - count) }
    val left = ChronoUnit.DAYS.between(today, profile.birthDate.plusYears(1)).toInt()
    return if (left >= 0) DayMilestone("첫돌", left) else null
}

@Composable
private fun BabyCard(profile: BabyProfile, today: LocalDate) {
    val milestone = nextDayMilestone(profile, today)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge("👶", size = 56.dp, container = MaterialTheme.colorScheme.primaryContainer)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${profile.ageLabel(today)} · 태어난 지 ${profile.dayCount(today)}일째",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (milestone != null) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                    Text(
                        if (milestone.daysLeft == 0) "오늘 ${milestone.label}!" else "${milestone.label}\nD-${milestone.daysLeft}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CryCallToAction(onStartCry: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("아기가 울고 있나요?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(top = 4.dp))
            Text(
                "울음소리를 10초만 들려주세요. 육아 기록과 함께 우는 이유를 찾아볼게요.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.padding(top = 12.dp))
            Button(onClick = onStartCry, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("울음 분석 시작")
            }
        }
    }
}

@Composable
private fun MindCareCard(onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge("💛", size = 44.dp, container = MaterialTheme.colorScheme.surfaceContainerLowest)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("요즘 많이 지치셨나요?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "산후우울 자가검진, 1분 숨 고르기, 도움받을 곳을 모았어요.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "마음 돌보기 열기")
        }
    }
}

@Composable
private fun StatusCard(state: HomeUiState, ageDays: Int) {
    val now = state.now
    val feed = state.lastFeed
    val interval = AgeNorms.feedingInterval(ageDays)
    val window = AgeNorms.wakeWindow(ageDays)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(vertical = 6.dp)) {
            val feedHint = feed?.let {
                val minutes = ((now - it.startTime) / 60_000L).toInt()
                when {
                    minutes >= interval.max -> "평소 수유 간격(${interval.label})이 지났어요"
                    minutes >= interval.min -> "배고플 수 있는 시간이에요"
                    else -> "이 시기 수유 간격은 ${interval.label}예요"
                }
            }
            StatusRow(
                emoji = "🍼",
                title = "마지막 수유",
                value = feed?.let { "${agoText(it.startTime, now)} · ${it.summary}" } ?: "기록 없음",
                hint = feedHint,
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
            val sleep = state.ongoingSleep
            val wake = state.lastWake
            when {
                sleep != null -> StatusRow("😴", "자는 중", "${durationText(sleep.startTime, now)}째", null)
                wake != null -> {
                    val awake = ((now - wake) / 60_000L).toInt()
                    StatusRow(
                        emoji = "😊",
                        title = "깨어 있은 지",
                        value = durationText(wake, now),
                        hint = if (awake >= window.min) "졸릴 수 있는 시간이에요 (이 시기 ${window.label})" else "이 시기 깨어 있는 시간 ${window.label}",
                    )
                }
                else -> StatusRow("😴", "수면", "기록 없음", null)
            }
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
            val diaper = state.lastDiaper
            StatusRow(
                emoji = "🧷",
                title = "마지막 기저귀",
                value = diaper?.let { "${agoText(it.startTime, now)} · ${it.summary}" } ?: "기록 없음",
                hint = null,
            )
        }
    }
}

@Composable
private fun StatusRow(emoji: String, title: String, value: String, hint: String?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiBadge(emoji, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            if (hint != null) {
                Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun LatestCryCard(cry: CryRecord, now: Long, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(cry.topReason.emoji, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "최근 울음 분석 · ${agoText(cry.timestamp, now)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val confirmed = cry.confirmedReason
                Text(
                    if (confirmed != null) "실제 이유: ${confirmed.label}" else "추정: ${cry.topReason.label}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "분석 기록 보기")
        }
    }
}

@Composable
private fun TipCard(tip: AgeTip, onOpenArticle: (String) -> Unit) {
    val articleId = tip.articleId?.takeIf { GuideCatalog.article(it) != null }
    val content: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(tip.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(top = 4.dp))
            Text(tip.body, style = MaterialTheme.typography.bodyMedium)
            if (articleId != null) {
                Text(
                    "자세히 보기",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    if (articleId != null) {
        Card(onClick = { onOpenArticle(articleId) }, colors = colors) { content() }
    } else {
        Card(colors = colors) { content() }
    }
}

@Composable
private fun VaccineCard(doses: List<VaccineDose>, ageDays: Int, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            doses.forEach { dose ->
                val now = ageDays in dose.startDays..dose.endDays
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        dose.ageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(112.dp),
                    )
                    Text("${dose.vaccine} ${dose.dose}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    if (now) {
                        Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small) {
                            Text(
                                "접종 시기",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
