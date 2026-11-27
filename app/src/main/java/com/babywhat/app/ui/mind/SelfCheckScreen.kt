@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.mind

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.babywhat.app.content.Epds
import com.babywhat.app.content.EpdsLevel
import com.babywhat.app.content.EpdsResult
import com.babywhat.app.ui.components.Disclaimer

/** 산후우울 자가검진(EPDS). 답과 결과는 저장하지 않는다. */
@Composable
fun SelfCheckScreen(onBack: () -> Unit, onOpenMindCare: () -> Unit) {
    var answers by rememberSaveable { mutableStateOf(IntArray(Epds.questions.size) { -1 }) }
    var index by rememberSaveable { mutableIntStateOf(-1) } // -1: 안내, size: 결과
    val total = Epds.questions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("내 마음 점검하기") },
                navigationIcon = {
                    IconButton(onClick = { if (index in 0 until total) index-- else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                index < 0 -> Intro(onStart = { index = 0 })
                index < total -> {
                    val question = Epds.questions[index]
                    LinearProgressIndicator(progress = { (index + 1f) / total }, modifier = Modifier.fillMaxWidth())
                    Text("${index + 1} / $total · 지난 7일 동안", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(question.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    question.options.forEach { option ->
                        val selected = answers[index] == option.score
                        Surface(
                            onClick = {
                                answers = answers.copyOf().also { it[index] = option.score }
                                index++
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(option.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(18.dp))
                        }
                    }
                }
                else -> Result(
                    result = EpdsResult.of(answers.toList()),
                    onRetry = {
                        answers = IntArray(total) { -1 }
                        index = 0
                    },
                    onOpenMindCare = onOpenMindCare,
                )
            }
        }
    }
}

@Composable
private fun Intro(onStart: () -> Unit) {
    Text("📝", style = MaterialTheme.typography.displaySmall)
    Text("지난 7일 동안의 내 마음을\n10개 질문으로 점검해요", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text(
        "산후우울 선별에 세계적으로 쓰이는 에든버러 산후우울 척도(EPDS)예요. 2~3분이면 끝나요. 엄마뿐 아니라 아빠와 다른 양육자도 해 볼 수 있어요.",
        style = MaterialTheme.typography.bodyMedium,
    )
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("· 진단이 아니라, 도움이 필요한지 알아보는 점검이에요.", style = MaterialTheme.typography.bodySmall)
            Text("· 답과 결과는 휴대폰에도 저장하지 않아요.", style = MaterialTheme.typography.bodySmall)
            Text("· 정답은 없어요. 가장 가까운 답을 골라 주세요.", style = MaterialTheme.typography.bodySmall)
        }
    }
    Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("시작하기") }
    Disclaimer("EPDS: Cox, J.L., Holden, J.M., Sagovsky, R. (1987). British Journal of Psychiatry, 150, 782-786. 문장은 앱에서 쉽게 읽히도록 옮겼어요.")
}

@Composable
private fun Result(result: EpdsResult, onRetry: () -> Unit, onOpenMindCare: () -> Unit) {
    if (result.selfHarmRisk) {
        CrisisCard(
            title = "스스로를 해치고 싶은 생각이 든다고 답하셨어요",
            message = "그 생각을 털어놓는 것만으로도 도움이 돼요. 지금 109에 전화해 이야기해 주세요. 아기는 아기 침대에 똑바로 눕혀 안전하게 두고, 가까운 사람에게 곁에 있어 달라고 부탁하세요.",
        )
    }
    val container = when (result.level) {
        EpdsLevel.LOW -> MaterialTheme.colorScheme.secondaryContainer
        EpdsLevel.BORDER -> MaterialTheme.colorScheme.tertiaryContainer
        EpdsLevel.HIGH -> MaterialTheme.colorScheme.primaryContainer
    }
    Card(colors = CardDefaults.cardColors(containerColor = container)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("점검 결과 · ${result.total}점 / 30점", style = MaterialTheme.typography.labelLarge)
            Text(result.level.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(result.level.message, style = MaterialTheme.typography.bodyMedium)
        }
    }
    Text(
        "10점 이상이면 상담을 권하고, 13점 이상이면 전문가 진료를 꼭 받아 보길 권해요. 점수가 낮아도 힘들다면 도움을 받아도 괜찮아요.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = onOpenMindCare, modifier = Modifier.weight(1f)) { Text("도움받을 곳 보기") }
        OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) { Text("다시 하기") }
    }
    Spacer(Modifier.height(4.dp))
    Text(
        "결과는 저장되지 않아요. 2주 뒤에 다시 점검해 보세요.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
