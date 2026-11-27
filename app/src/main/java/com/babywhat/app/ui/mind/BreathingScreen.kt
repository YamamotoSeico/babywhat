@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.mind

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class BreathPhase(val label: String, val seconds: Int, val targetScale: Float)

/** 4초 들이쉬고, 4초 멈추고, 6초 내쉬기. 숨을 길게 내쉬면 몸이 진정되는 데 도움이 된다. */
private val PHASES = listOf(
    BreathPhase("천천히 들이쉬어요", 4, 1f),
    BreathPhase("잠깐 멈춰요", 4, 1f),
    BreathPhase("길게 내쉬어요", 6, 0.55f),
)
private const val ROUNDS = 4 // 약 1분

@Composable
fun BreathingScreen(onBack: () -> Unit, onOpenMindCare: () -> Unit) {
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    val scale = remember { Animatable(0.55f) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        for (r in 0 until ROUNDS) {
            round = r
            for ((i, p) in PHASES.withIndex()) {
                phase = i
                secondsLeft = p.seconds
                val anim = launchAnimation(scale, p)
                repeat(p.seconds) {
                    delay(1000)
                    secondsLeft--
                }
                anim.join()
            }
        }
        running = false
        finished = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("1분 숨 고르기") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "아기가 계속 울어도, 아기 침대에 똑바로 눕혀 안전하게 두었다면 몇 분 자리를 비워도 괜찮아요.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(260.dp)) {
                Box(
                    Modifier
                        .size(260.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        when {
                            finished -> "잘했어요"
                            running -> PHASES[phase].label
                            else -> "준비되면 시작하세요"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    if (running) {
                        Text("$secondsLeft", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
            if (running) {
                Text("${round + 1} / $ROUNDS", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { running = false }) { Text("그만하기") }
            } else {
                Button(
                    onClick = {
                        finished = false
                        running = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (finished) "한 번 더 하기" else "시작하기") }
            }
            if (finished) {
                Text(
                    "물 한 잔 마시고 어깨에 힘을 빼 보세요. 여전히 너무 힘들다면 혼자 버티지 말고 도움을 요청하세요.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(onClick = onOpenMindCare) { Text("도움받을 곳 보기") }
            }
        }
    }
}

private fun CoroutineScope.launchAnimation(scale: Animatable<Float, AnimationVector1D>, phase: BreathPhase) =
    launch { scale.animateTo(phase.targetScale, tween(phase.seconds * 1000, easing = LinearEasing)) }
