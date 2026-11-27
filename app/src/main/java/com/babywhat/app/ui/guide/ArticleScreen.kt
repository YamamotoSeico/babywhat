@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.babywhat.app.content.GuideBlock
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.ui.components.CalloutBox
import com.babywhat.app.ui.components.Disclaimer
import com.babywhat.app.ui.components.SectionHeader

@Composable
fun ArticleScreen(articleId: String, onBack: () -> Unit, onOpenArticle: (String) -> Unit) {
    val article = remember(articleId) { GuideCatalog.article(articleId) }
    val related = remember(articleId) {
        article?.let { a -> GuideCatalog.byCategory(a.category).filter { it.id != a.id }.take(3) }.orEmpty()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(article?.category?.label ?: "육아 정보") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로") }
                },
            )
        },
    ) { padding ->
        if (article == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("글을 찾을 수 없어요.", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text(
                        "${article.category.emoji} ${article.category.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        article.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        article.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            items(article.sections) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                    section.heading?.let {
                        Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    section.blocks.forEach { block -> Block(block) }
                }
            }
            if (article.sources.isNotEmpty()) {
                item {
                    HorizontalDivider(Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        "참고: " + article.sources.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            item {
                Disclaimer("일반적인 육아 정보예요. 아기마다 다를 수 있으니 걱정되는 점은 소아청소년과 의사와 상담하세요.")
            }
            if (related.isNotEmpty()) {
                item { SectionHeader("함께 읽으면 좋은 글") }
                items(related, key = { it.id }) { ArticleCard(it, onOpenArticle) }
            }
        }
    }
}

@Composable
private fun Block(block: GuideBlock) {
    val body = MaterialTheme.typography.bodyLarge
    when (block) {
        is GuideBlock.Paragraph -> Text(block.text, style = body)
        is GuideBlock.Bullets -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEach { item ->
                Row {
                    Text("•", style = body, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(18.dp))
                    Text(item, style = body, modifier = Modifier.weight(1f))
                }
            }
        }
        is GuideBlock.Steps -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            block.items.forEachIndexed { index, item ->
                Row(verticalAlignment = Alignment.Top) {
                    Surface(color = MaterialTheme.colorScheme.primary, shape = CircleShape, modifier = Modifier.size(24.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(item, style = body, modifier = Modifier.weight(1f))
                }
            }
        }
        is GuideBlock.Callout -> CalloutBox(kind = block.kind, text = block.text, title = block.title, modifier = Modifier.fillMaxWidth())
    }
}
