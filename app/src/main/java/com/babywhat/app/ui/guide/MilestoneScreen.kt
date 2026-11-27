@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.babywhat.app.content.CalloutKind
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.ui.components.CalloutBox
import java.time.LocalDate
import java.time.Period

@Composable
fun MilestoneScreen(profile: BabyProfile, onBack: () -> Unit) {
    val groups = GuideCatalog.milestones
    val months = Period.between(profile.birthDate, LocalDate.now()).toTotalMonths().toInt()
    // 지금 월령까지 지났어야 할 가장 최근 체크리스트 (2개월 미만이면 첫 체크리스트)
    val defaultMonths = groups.lastOrNull { it.ageMonths <= months }?.ageMonths ?: groups.firstOrNull()?.ageMonths ?: 2
    var selected by rememberSaveable { mutableIntStateOf(defaultMonths) }
    val group = groups.firstOrNull { it.ageMonths == selected }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("발달 체크리스트") },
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(groups, key = { it.ageMonths }) { g ->
                        FilterChip(
                            selected = g.ageMonths == selected,
                            onClick = { selected = g.ageMonths },
                            label = { Text("${g.ageMonths}개월") },
                        )
                    }
                }
            }
            item {
                Text(
                    "생후 ${selected}개월까지 대부분(약 75%)의 아기가 할 수 있는 행동이에요. " +
                        "(지금 ${profile.name}: ${months}개월)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (group != null) {
                item { DomainCard("💕 사회성·정서", group.social) }
                item { DomainCard("🗣️ 언어·의사소통", group.language) }
                item { DomainCard("🧩 인지(배우기·생각하기)", group.cognitive) }
                item { DomainCard("🤸 운동·신체", group.movement) }
            }
            item {
                CalloutBox(
                    kind = CalloutKind.TIP,
                    text = "아기마다 발달 속도가 달라요. 일찍 태어난 아기는 출산 예정일 기준(교정 월령)으로 보세요. " +
                        "해당 시기 행동을 대부분 못 하거나, 할 수 있던 것을 못 하게 되면 영유아건강검진이나 소아청소년과에서 상담하세요.",
                )
            }
        }
    }
}

@Composable
private fun DomainCard(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            items.forEach { item ->
                Row {
                    Text("✓", color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(20.dp))
                    Text(item, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
