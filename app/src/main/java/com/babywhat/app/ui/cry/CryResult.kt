@file:OptIn(ExperimentalLayoutApi::class)

package com.babywhat.app.ui.cry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babywhat.app.analysis.Confidence
import com.babywhat.app.analysis.CryAnalysis
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.analysis.Evidence
import com.babywhat.app.analysis.EvidenceSource
import com.babywhat.app.analysis.Likelihood
import com.babywhat.app.analysis.PersonalModel
import com.babywhat.app.analysis.ReasonScore
import com.babywhat.app.analysis.SoundCheck
import kotlin.math.roundToInt
import com.babywhat.app.content.CalloutKind
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.model.CareType
import com.babywhat.app.ui.components.CalloutBox
import com.babywhat.app.ui.components.Disclaimer

@Composable
fun CryResultContent(
    result: CryUiState.Result,
    onConfirm: (CryReason?) -> Unit,
    onRetry: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onLog: (CareType) -> Unit,
    onOpenMindCare: () -> Unit,
) {
    val analysis = result.analysis
    val top = analysis.top
    val hasRecordClue = top.supporting.any { it.source == EvidenceSource.RECORD }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (analysis.painAlert) {
            CalloutBox(
                kind = CalloutKind.EMERGENCY,
                title = "평소와 다른 아픈 울음일 수 있어요",
                text = "체온을 재 보고, 다친 곳이나 손발가락에 머리카락이 감기지 않았는지 살펴보세요. " +
                    "생후 3개월 미만의 38℃ 이상 발열, 축 처짐, 반복되는 구토, 숨쉬기 힘들어함이 있거나 " +
                    "달래도 날카로운 울음이 멈추지 않으면 바로 병원에 가세요.",
            )
            TextButton(onClick = { onOpenArticle("emergency-signs") }) { Text("응급 증상 자세히 보기") }
        }

        when {
            !analysis.cryDetected -> NotDetectedCard(top, hasRecordClue, onRetry)
            analysis.confidence == Confidence.LOW -> UncertainCard(analysis)
            else -> TopReasonCard(analysis)
        }
        result.sound?.let { SoundCheckNote(it, analysis.cryDetected) }

        if (analysis.cryDetected || hasRecordClue) {
            RankingCard(analysis)
            EvidenceCard(top)
            TipsCard(top.reason, onOpenArticle, onLog)
        }

        if (result.recordId != null) {
            FeedbackCard(result.confirmed, analysis.personalSamples, onConfirm)
        }

        if (analysis.notes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                analysis.notes.forEach {
                    Text("· $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onRetry, modifier = Modifier.weight(1f)) { Text("다시 분석하기") }
            OutlinedButton(onClick = { onOpenArticle("crying-checklist") }, modifier = Modifier.weight(1f)) { Text("울음 체크리스트") }
        }

        Card(
            onClick = onOpenMindCare,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("💛 울음이 계속돼서 지치셨나요?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "모든 방법을 써도 그치지 않는 울음은 흔해요. 너무 힘들면 아기를 안전한 곳에 눕히고 잠시 숨을 고르세요. 아기는 절대 흔들면 안 돼요.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        Disclaimer("울음 분석은 소리와 기록을 바탕으로 한 추정이에요. 의학적 진단을 대신하지 않아요. 아기 상태가 걱정되면 소아청소년과 진료를 받으세요.")
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TopReasonCard(analysis: CryAnalysis) {
    val top = analysis.top
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                "아기가 하고 싶은 말",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Text(top.reason.emoji, fontSize = 44.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("“${top.reason.label}”", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(top.reason.description, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small) {
                    Text(
                        analysis.confidence.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(analysis.confidence.guide, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** YAMNet(기기 안 AI 소리 분류) 판정 한 줄. */
@Composable
private fun SoundCheckNote(sound: SoundCheck, cryDetected: Boolean) {
    val text = when {
        cryDetected -> "AI 소리 분류(YAMNet)도 울음으로 판단했어요 (울음 점수 ${(sound.peakCryScore * 100).roundToInt()}%)"
        !sound.isCry -> "AI 소리 분류(YAMNet)로는 '${sound.topLabelKo}'에 가까워요"
        else -> "AI 소리 분류(YAMNet)는 울음일 수 있다고 봤지만, 울음 구간이 짧았어요"
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🤖", fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 울음은 들었지만 기록이나 학습된 패턴이 뒷받침하지 않아 이유를 단정할 수 없을 때. */
@Composable
private fun UncertainCard(analysis: CryAnalysis) {
    val hasCare = analysis.ranked.any { score ->
        score.evidence.any { it.source == EvidenceSource.RECORD || it.source == EvidenceSource.PERSONAL }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "울음소리는 잘 들었어요",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Text(
                if (hasCare) "한 가지 이유로 좁히기 어려워요" else "소리만으로는 이유를 가리기 어려워요",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (hasCare) {
                    "아래 순서대로 하나씩 확인해 보세요."
                } else {
                    "수유·수면·기저귀를 기록해 두면 이유를 더 잘 좁힐 수 있어요. 지금은 흔한 이유부터 차례로 확인해 보세요."
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun NotDetectedCard(top: ReasonScore, hasRecordClue: Boolean, onRetry: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🙉 울음소리를 잘 듣지 못했어요", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "휴대폰을 아기에게 조금 더 가까이(30cm~1m) 두고, 주변 소리를 줄인 뒤 다시 들려주세요.",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (hasRecordClue) {
                Text(
                    "육아 기록으로 보면 ${top.reason.emoji} '${top.reason.label}' 쪽일 수 있어요.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            FilledTonalButton(onClick = onRetry) { Text("다시 듣기") }
        }
    }
}

@Composable
private fun RankingCard(analysis: CryAnalysis) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val shown = if (showAll) analysis.ranked else analysis.ranked.take(4)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                if (analysis.confidence == Confidence.LOW) "확인해 볼 순서" else "가능성 순위",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            shown.forEachIndexed { index, score ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                    Text(score.reason.emoji, fontSize = 20.sp, modifier = Modifier.width(32.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(score.reason.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(
                                score.likelihood.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = likelihoodColor(score.likelihood),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { score.probability.toFloat() },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                }
            }
            TextButton(onClick = { showAll = !showAll }, modifier = Modifier.align(Alignment.End)) {
                Text(if (showAll) "접기" else "모두 보기")
            }
        }
    }
}

@Composable
private fun likelihoodColor(likelihood: Likelihood): Color = when (likelihood) {
    Likelihood.HIGH -> MaterialTheme.colorScheme.primary
    Likelihood.MEDIUM -> MaterialTheme.colorScheme.secondary
    Likelihood.LOW -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun EvidenceCard(top: ReasonScore) {
    val supporting = top.supporting.take(5)
    val opposing = top.opposing.take(3)
    if (supporting.isEmpty() && opposing.isEmpty()) return
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("왜 '${top.reason.label}'일까요?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            supporting.forEach { EvidenceLine(it, muted = false) }
            if (opposing.isNotEmpty()) {
                Text(
                    "가능성을 낮춘 단서",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                opposing.forEach { EvidenceLine(it, muted = true) }
            }
        }
    }
}

@Composable
private fun EvidenceLine(evidence: Evidence, muted: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (evidence.source) {
        EvidenceSource.SOUND -> scheme.secondaryContainer to scheme.onSecondaryContainer
        EvidenceSource.RECORD -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        EvidenceSource.AGE -> scheme.surfaceContainerHighest to scheme.onSurfaceVariant
        EvidenceSource.PERSONAL -> scheme.primaryContainer to scheme.onPrimaryContainer
    }
    Row(verticalAlignment = Alignment.Top) {
        Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.small) {
            Text(
                evidence.source.label,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            evidence.text.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (muted) scheme.onSurfaceVariant else scheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TipsCard(reason: CryReason, onOpenArticle: (String) -> Unit, onLog: (CareType) -> Unit) {
    val articles = reason.articleIds.mapNotNull { GuideCatalog.article(it) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("이렇게 해 보세요", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            reason.tips.forEachIndexed { index, tip ->
                Row(verticalAlignment = Alignment.Top) {
                    Surface(color = MaterialTheme.colorScheme.secondary, shape = CircleShape, modifier = Modifier.size(22.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(tip, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
            val logAction = when (reason) {
                CryReason.HUNGRY -> CareType.FEED to "🍼 수유 기록하기"
                CryReason.TIRED -> CareType.SLEEP to "😴 수면 기록하기"
                CryReason.DISCOMFORT -> CareType.DIAPER to "🧷 기저귀 기록하기"
                else -> null
            }
            if (logAction != null) {
                FilledTonalButton(onClick = { onLog(logAction.first) }) { Text(logAction.second) }
            }
            if (articles.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    articles.forEach { article ->
                        AssistChip(
                            onClick = { onOpenArticle(article.id) },
                            label = { Text(article.title) },
                            leadingIcon = {
                                Icon(
                                    Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(AssistChipDefaults.IconSize),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackCard(confirmed: CryReason?, personalSamples: Int, onConfirm: (CryReason?) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("실제로 무엇이었나요?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "아기를 달랜 뒤 알려 주세요. 우리 아기 울음 패턴을 배워서 다음 분석이 더 정확해져요.",
                style = MaterialTheme.typography.bodySmall,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CryReason.entries.forEach { reason ->
                    FilterChip(
                        selected = confirmed == reason,
                        onClick = { onConfirm(if (confirmed == reason) null else reason) },
                        label = { Text("${reason.emoji} ${reason.label}") },
                    )
                }
            }
            val learned = personalSamples + if (confirmed != null) 1 else 0
            Text(
                if (confirmed != null) {
                    "고마워요! 지금까지 확인된 울음 ${learned}개를 학습에 써요."
                } else if (personalSamples < PersonalModel.MIN_SAMPLES) {
                    "확인된 울음이 ${PersonalModel.MIN_SAMPLES}개 이상 모이면 우리 아기 맞춤 분석이 시작돼요. (지금 ${personalSamples}개)"
                } else {
                    "지금까지 확인된 울음 ${personalSamples}개로 우리 아기에 맞춰 분석하고 있어요."
                },
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (confirmed != null) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}
