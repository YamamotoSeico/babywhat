@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babywhat.app.content.GuideArticle
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.content.GuideCategory
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.ui.components.SectionHeader

@Composable
fun GuideScreen(
    profile: BabyProfile,
    onOpenArticle: (String) -> Unit,
    onOpenVaccines: () -> Unit,
    onOpenMilestones: () -> Unit,
    onOpenMindCare: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val category = categoryName?.let { name -> GuideCategory.entries.firstOrNull { it.name == name } }
    val ageDays = profile.ageDays()
    val forAge = remember(ageDays) { GuideCatalog.forAge(ageDays) }
    val results = remember(query, category) {
        if (query.isNotBlank()) GuideCatalog.search(query) else GuideCatalog.byCategory(category)
    }

    Scaffold(topBar = { TopAppBar(title = { Text("육아 정보", fontWeight = FontWeight.Bold) }) }) { padding ->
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
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("검색 (예: 열, 트림, 이유식)", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Clear, contentDescription = "검색어 지우기") }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                )
            }
            if (query.isBlank()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutCard("💉", "예방접종 일정", MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f), onOpenVaccines)
                        ShortcutCard("🌱", "발달 체크리스트", MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f), onOpenMilestones)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutCard("🚨", "응급 상황", MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f)) {
                            onOpenArticle("emergency-signs")
                        }
                        ShortcutCard("😢", "울음 체크리스트", MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f)) {
                            onOpenArticle("crying-checklist")
                        }
                    }
                }
                item {
                    ShortcutCard("💛", "부모 마음 돌보기 · 도움받을 곳", MaterialTheme.colorScheme.surfaceContainerHigh, Modifier.fillMaxWidth(), onOpenMindCare)
                }
                if (forAge.isNotEmpty()) {
                    item { SectionHeader("${profile.name}에게 지금 필요한 정보") }
                    items(forAge, key = { "age-${it.id}" }) { ArticleCard(it, onOpenArticle) }
                }
                item { SectionHeader("주제별로 보기") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(selected = category == null, onClick = { categoryName = null }, label = { Text("전체") })
                        }
                        items(GuideCategory.entries) { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { categoryName = if (category == c) null else c.name },
                                label = { Text("${c.emoji} ${c.label}") },
                            )
                        }
                    }
                }
            } else if (results.isEmpty()) {
                item {
                    Text(
                        "'$query'에 대한 글을 찾지 못했어요. 다른 낱말로 검색해 보세요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            items(results, key = { "list-${it.id}" }) { ArticleCard(it, onOpenArticle) }
        }
    }
}

@Composable
private fun ShortcutCard(emoji: String, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ArticleCard(article: GuideArticle, onOpenArticle: (String) -> Unit) {
    Card(
        onClick = { onOpenArticle(article.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            Text(article.category.emoji, fontSize = 22.sp, modifier = Modifier.width(36.dp))
            Column(Modifier.weight(1f)) {
                Text(article.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
