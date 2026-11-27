@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.content.VaccineDose
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.ui.components.openUrl

private enum class DoseStatus { PAST, NOW, UPCOMING }

@Composable
fun VaccineScreen(profile: BabyProfile, onBack: () -> Unit) {
    val context = LocalContext.current
    val ageDays = profile.ageDays()
    // 같은 시기(ageLabel + 시작일)끼리 묶는다
    val groups = remember { GuideCatalog.vaccines.groupBy { it.startDays to it.ageLabel }.entries.toList() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("예방접종 일정") },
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
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("국가예방접종 표준 일정이에요", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${profile.name}의 월령에 맞춰 지금 접종할 시기를 표시했어요. 실제 접종 날짜와 기록은 질병관리청 예방접종도우미나 소아청소년과에서 꼭 확인하세요.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        TextButton(onClick = { openUrl(context, "https://nip.kdca.go.kr") }, modifier = Modifier.align(Alignment.End)) {
                            Text("예방접종도우미 열기")
                        }
                    }
                }
            }
            items(groups, key = { "${it.key.first}-${it.key.second}" }) { (key, doses) ->
                VaccineGroup(ageLabel = key.second, doses = doses, ageDays = ageDays)
            }
        }
    }
}

@Composable
private fun VaccineGroup(ageLabel: String, doses: List<VaccineDose>, ageDays: Int) {
    val status = when {
        doses.any { ageDays in it.startDays..it.endDays } -> DoseStatus.NOW
        doses.all { it.endDays < ageDays } -> DoseStatus.PAST
        else -> DoseStatus.UPCOMING
    }
    val container = if (status == DoseStatus.NOW) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.alpha(if (status == DoseStatus.PAST) 0.6f else 1f),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(ageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                val badge = when (status) {
                    DoseStatus.NOW -> "지금 접종 시기"
                    DoseStatus.PAST -> "지난 시기"
                    DoseStatus.UPCOMING -> null
                }
                if (badge != null) {
                    Surface(
                        color = if (status == DoseStatus.NOW) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status == DoseStatus.NOW) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            doses.forEach { dose ->
                Column {
                    Text("${dose.vaccine} (${dose.code}) ${dose.dose}", style = MaterialTheme.typography.bodyMedium)
                    dose.note?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
