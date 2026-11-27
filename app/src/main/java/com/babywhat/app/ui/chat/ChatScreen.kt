@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.babywhat.app.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.chat.ChatMessage
import com.babywhat.app.chat.ChatViewModel
import com.babywhat.app.chat.SafetyFlag
import com.babywhat.app.content.CalloutKind
import com.babywhat.app.ui.components.CalloutBox
import com.babywhat.app.ui.mind.CrisisCard

private val SUGGESTIONS = listOf(
    "아기가 열이 38도예요. 병원에 가야 하나요?",
    "트림은 어떻게 시켜요?",
    "밤에 자꾸 깨서 울어요",
    "이유식은 언제 시작해요?",
    "2개월에 맞는 예방접종이 뭐예요?",
    "요즘 너무 지치고 우울해요",
)

@Composable
fun ChatScreen(onOpenArticle: (String) -> Unit, onOpenSettings: () -> Unit) {
    val vm: ChatViewModel = viewModel(factory = appViewModelFactory { ChatViewModel(it.apiKeys, it.profileRepository) })
    val messages by vm.messages.collectAsStateWithLifecycle()
    val hasKey by vm.hasKey.collectAsStateWithLifecycle()
    val searchUnavailable by vm.searchUnavailable.collectAsStateWithLifecycle()
    val sending = messages.any { it.streaming }
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 육아 상담", fontWeight = FontWeight.Bold) },
                actions = {
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = vm::clear) { Icon(Icons.Outlined.DeleteSweep, contentDescription = "대화 지우기") }
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { IntroCard(hasKey, searchUnavailable, onOpenSettings) }
                if (messages.isEmpty()) {
                    item {
                        Text("이렇게 물어보세요", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SUGGESTIONS.forEach { s -> SuggestionChip(onClick = { vm.send(s) }, label = { Text(s) }) }
                        }
                    }
                }
                items(messages, key = { it.id }) { m ->
                    if (m.fromUser) UserBubble(m.text) else AssistantBubble(m, onOpenArticle)
                }
            }
            InputBar(
                value = input,
                onValueChange = { input = it },
                sending = sending,
                onSend = {
                    vm.send(input)
                    input = ""
                },
                onStop = vm::stop,
            )
        }
    }
}

@Composable
private fun IntroCard(hasKey: Boolean, searchUnavailable: Boolean, onOpenSettings: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "앱의 육아 정보에서 관련 글을 찾아 Gemini AI가 답해요. 앱 자료에 없는 내용은 Google 검색으로 보완하고 '📎 앱 자료 밖 정보'로 따로 표시해요.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "답변은 참고용이며 진단이 아니에요. 질문과 아기 월령은 답변을 만들기 위해 Google 서버로 보내지고(아기 이름은 보내지 않아요), 무료 등급에서는 Google의 서비스 개선에 쓰일 수 있어요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (hasKey && searchUnavailable) {
                Text(
                    "이 API 키로는 지금 Google 검색 보완을 쓸 수 없어서, 앱 자료와 AI의 일반 지식으로 답하고 있어요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            if (!hasKey) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "API 키가 없어서 지금은 관련 글만 찾아 드려요.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onOpenSettings) { Text("키 설정") }
                }
            }
        }
    }
}

@Composable
private fun UserBubble(text: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

@Composable
private fun AssistantBubble(m: ChatMessage, onOpenArticle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (SafetyFlag.CRISIS in m.flags) CrisisCard()
        if (SafetyFlag.EMERGENCY in m.flags) {
            CalloutBox(
                kind = CalloutKind.EMERGENCY,
                title = "응급 신호일 수 있어요",
                text = "숨쉬기 힘들어하거나, 입술이 파래지거나, 경련을 하거나, 깨워도 잘 깨지 않으면 지금 바로 119에 전화하세요.",
            )
        }
        Surface(
            color = if (m.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (m.text.isBlank() && m.streaming) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("관련 글을 읽고 답을 쓰고 있어요…", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    MarkdownLite(m.text)
                }
            }
        }
        val linked = m.sources.filter { it.articleId != null }
        if (linked.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                linked.forEach { s ->
                    AssistChip(
                        onClick = { onOpenArticle(s.articleId!!) },
                        label = { Text(s.title) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(AssistChipDefaults.IconSize)) },
                    )
                }
            }
        }
        if (!m.streaming && m.webSources.isNotEmpty()) {
            val uriHandler = LocalUriHandler.current
            Text("웹 출처 (Google 검색)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                m.webSources.forEach { w ->
                    AssistChip(
                        onClick = { runCatching { uriHandler.openUri(w.uri) } },
                        label = { Text(w.title, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(AssistChipDefaults.IconSize)) },
                    )
                }
            }
        }
        if (!m.streaming) m.searchEntryHtml?.let { SearchSuggestions(it) }
    }
}

/** AI 답변의 간단한 마크다운(굵게, 목록)만 읽기 좋게 바꾼다. */
@Composable
private fun MarkdownLite(text: String) {
    text.lines().forEach { raw ->
        val line = raw.replace("**", "").trimEnd()
        when {
            line.isBlank() -> Spacer(Modifier.size(4.dp))
            line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") -> Row {
                Text("•", color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(16.dp))
                Text(line.trimStart().drop(2), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
            line.startsWith("#") -> Text(line.trimStart('#', ' '), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            else -> Text(line, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun InputBar(value: String, onValueChange: (String) -> Unit, sending: Boolean, onSend: () -> Unit, onStop: () -> Unit) {
    Surface(tonalElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("궁금한 것을 물어보세요") },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = MaterialTheme.shapes.large,
            )
            Spacer(Modifier.width(8.dp))
            if (sending) {
                FilledIconButton(onClick = onStop) { Icon(Icons.Outlined.Stop, contentDescription = "답변 멈추기") }
            } else {
                FilledIconButton(onClick = onSend, enabled = value.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "보내기")
                }
            }
        }
    }
}
