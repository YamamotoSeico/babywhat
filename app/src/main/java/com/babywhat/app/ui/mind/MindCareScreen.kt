@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.mind

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.content.MindCare
import com.babywhat.app.content.SupportService
import com.babywhat.app.ui.components.Disclaimer
import com.babywhat.app.ui.components.SectionHeader
import com.babywhat.app.ui.components.dial
import com.babywhat.app.ui.components.openUrl
import com.babywhat.app.ui.guide.ArticleCard

@Composable
fun MindCareScreen(
    onBack: () -> Unit,
    onOpenSelfCheck: () -> Unit,
    onOpenBreathing: () -> Unit,
    onOpenArticle: (String) -> Unit,
) {
    val articles = listOf("postpartum-mental-health", "teamwork-rest", "purple-crying-shaken-baby")
        .mapNotNull { GuideCatalog.article(it) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("마음 돌보기") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text("아기를 돌보는 당신도\n돌봄이 필요해요", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "출산 뒤 우울과 불안은 흔하고, 치료하면 좋아져요. 엄마뿐 아니라 아빠와 다른 양육자도 겪을 수 있어요. 힘든 건 당신이 부족해서가 아니에요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { CrisisCard() }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionCard("🫁", "1분 숨 고르기", "지금 너무 힘들 때", MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f), onOpenBreathing)
                    ActionCard("📝", "내 마음 점검하기", "산후우울 자가검진", MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f), onOpenSelfCheck)
                }
            }
            item { SectionHeader("도움받을 수 있는 곳") }
            items(MindCare.services.filterNot { it.crisis }, key = { it.name }) { ServiceCard(it) }
            if (articles.isNotEmpty()) {
                item { SectionHeader("함께 읽으면 좋은 글") }
                items(articles, key = { it.id }) { ArticleCard(it, onOpenArticle) }
            }
            item {
                Disclaimer("연락처와 운영 시간은 2026년 11월에 확인한 정보예요. 바뀔 수 있으니 이용 전에 한 번 더 확인하세요.")
            }
        }
    }
}

/** 지금 위험할 때 바로 걸 수 있는 번호. 다른 화면(자가검진 결과)에서도 쓴다. */
@Composable
fun CrisisCard(
    title: String = "지금 나 자신이나 아기를 해칠 것 같다면",
    message: String = "혼자 견디지 마세요. 아기를 아기 침대에 똑바로 눕혀 안전하게 둔 뒤 바로 전화하세요. 가족이나 친구에게 곁에 있어 달라고 부탁하세요.",
) {
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dial(context, "109") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("109 자살예방상담")
                }
                OutlinedButton(onClick = { dial(context, "119") }) { Text("119") }
            }
            Text("109는 24시간, 무료로 상담할 수 있어요.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun ActionCard(emoji: String, title: String, subtitle: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ServiceCard(service: SupportService) {
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row {
                Text(service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                service.hours?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary) }
            }
            Text(service.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                service.phone?.let { phone ->
                    FilledTonalButton(onClick = { dial(context, phone) }) {
                        Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(phone)
                    }
                }
                service.url?.let { url ->
                    OutlinedButton(onClick = { openUrl(context, url) }) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("누리집")
                    }
                }
            }
        }
    }
}
