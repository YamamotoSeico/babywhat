@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.cry

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.analysis.CryFeatures
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.analysis.PersonalModel
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.data.CryRepository
import com.babywhat.app.model.CryRecord
import com.babywhat.app.ui.components.EmojiBadge
import com.babywhat.app.ui.util.clockText
import com.babywhat.app.ui.util.dayText
import com.babywhat.app.ui.util.toLocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CryHistoryViewModel(private val cryRepository: CryRepository) : ViewModel() {
    val records: StateFlow<List<CryRecord>> = cryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun confirm(id: Long, reason: CryReason?) {
        viewModelScope.launch { cryRepository.setConfirmed(id, reason) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { cryRepository.delete(id) }
    }
}

@Composable
fun CryHistoryScreen(onBack: () -> Unit) {
    val vm: CryHistoryViewModel = viewModel(factory = appViewModelFactory { CryHistoryViewModel(it.cryRepository) })
    val records by vm.records.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<CryRecord?>(null) }
    var deleting by remember { mutableStateOf<CryRecord?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("울음 분석 기록") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { LearningCard(records) }
            if (records.isEmpty()) {
                item {
                    Text(
                        "아직 분석한 울음이 없어요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    )
                }
            }
            items(records, key = { it.id }) { record ->
                HistoryRow(record, onEdit = { editing = record }, onDelete = { deleting = record })
            }
        }
    }

    editing?.let { record ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("실제로 무엇이었나요?") },
            text = {
                Column {
                    CryReason.entries.forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.confirm(record.id, reason)
                                    editing = null
                                },
                        ) {
                            RadioButton(selected = record.confirmedReason == reason, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text("${reason.emoji} ${reason.label}")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { editing = null }) { Text("닫기") } },
            dismissButton = {
                TextButton(onClick = {
                    vm.confirm(record.id, null)
                    editing = null
                }) { Text("모르겠어요") }
            },
        )
    }
    deleting?.let { record ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("분석 기록을 지울까요?") },
            text = { Text("지우면 우리 아기 맞춤 학습에서도 빠져요.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(record.id)
                    deleting = null
                }) { Text("지우기") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("취소") } },
        )
    }
}

@Composable
private fun LearningCard(records: List<CryRecord>) {
    val confirmed = records.filter { it.confirmedReason != null && it.featureVersion == CryFeatures.VERSION }
    val progress = (confirmed.size / PersonalModel.FULL_TRUST_SAMPLES.toFloat()).coerceIn(0f, 1f)
    val frequent = confirmed
        .groupingBy { it.confirmedReason!! }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(3)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("우리 아기 맞춤 학습", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "분석 결과에 '실제로 무엇이었는지' 알려 주면 그 울음을 기억해 두었다가, 비슷한 울음이 들리면 참고해요.",
                style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
            Text(
                when {
                    confirmed.size < PersonalModel.MIN_SAMPLES ->
                        "확인된 울음 ${confirmed.size}개 · ${PersonalModel.MIN_SAMPLES}개부터 학습을 시작해요"
                    confirmed.size < PersonalModel.FULL_TRUST_SAMPLES ->
                        "확인된 울음 ${confirmed.size}개 · 많아질수록 더 크게 반영돼요"
                    else -> "확인된 울음 ${confirmed.size}개 · 충분히 배웠어요"
                },
                style = MaterialTheme.typography.labelMedium,
            )
            if (frequent.isNotEmpty()) {
                Text(
                    "자주 운 이유: " + frequent.joinToString(" · ") { "${it.key.emoji} ${it.key.label} ${it.value}번" },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(record: CryRecord, onEdit: () -> Unit, onDelete: () -> Unit) {
    val date = record.timestamp.toLocalDateTime().toLocalDate()
    Card(onClick = onEdit, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(record.topReason.emoji, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${dayText(date)} ${clockText(record.timestamp)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "추정: ${record.topReason.label} · ${record.confidence.label}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                val confirmed = record.confirmedReason
                Text(
                    if (confirmed != null) "실제: ${confirmed.emoji} ${confirmed.label}" else "눌러서 실제 이유를 알려 주세요",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (confirmed != null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                )
                if (record.painAlert) {
                    Text("통증 주의 알림이 있었어요", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "분석 기록 삭제", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
