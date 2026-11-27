@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.cry

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.analysis.CareContext
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.model.CareType
import com.babywhat.app.model.formatMinutes
import com.babywhat.app.ui.log.AddEventSheet

@Composable
fun CryScreen(
    autoStart: Boolean,
    onOpenArticle: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMindCare: () -> Unit,
) {
    val vm: CryViewModel = viewModel(
        factory = appViewModelFactory {
            CryViewModel(it.careRepository, it.cryRepository, it.profileRepository, it.cryRecorder) { it.yamnet }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val careContext by vm.careContext.collectAsStateWithLifecycle()
    val ongoingSleep by vm.ongoingSleep.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    var sheetType by rememberSaveable { mutableStateOf<CareType?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) vm.start()
    }
    val startWithPermission: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDenied = false
            vm.start()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    var autoStarted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(autoStart) {
        if (autoStart && !autoStarted && vm.state.value is CryUiState.Idle) {
            autoStarted = true
            startWithPermission()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("울음 분석", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenHistory) { Icon(Icons.Outlined.History, contentDescription = "분석 기록") }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                CryUiState.Idle -> IdleContent(
                    careContext = careContext,
                    permissionDenied = permissionDenied,
                    onStart = startWithPermission,
                    onOpenAppSettings = { openAppSettings(context) },
                    onOpenArticle = onOpenArticle,
                    onOpenHistory = onOpenHistory,
                )
                is CryUiState.Recording -> RecordingContent(s, onFinish = vm::finishNow, onCancel = vm::cancel)
                CryUiState.Analyzing -> AnalyzingContent()
                is CryUiState.Result -> CryResultContent(
                    result = s,
                    onConfirm = vm::confirm,
                    onRetry = {
                        vm.reset()
                        startWithPermission()
                    },
                    onOpenArticle = onOpenArticle,
                    onLog = { sheetType = it },
                    onOpenMindCare = onOpenMindCare,
                )
                is CryUiState.Failed -> FailedContent(
                    message = s.message,
                    onRetry = {
                        vm.reset()
                        startWithPermission()
                    },
                    onBack = vm::reset,
                )
            }
        }
    }

    sheetType?.let { type ->
        AddEventSheet(type = type, ongoingSleep = ongoingSleep, actions = vm, onDismiss = { sheetType = null })
    }
}

private fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
    )
}

@Composable
private fun IdleContent(
    careContext: CareContext,
    permissionDenied: Boolean,
    onStart: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenHistory: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "아기 울음소리를 10초 동안 들려주세요",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            "휴대폰을 아기 얼굴에서 30cm~1m 떨어진 곳에 두고, TV나 음악 소리는 잠시 줄여 주세요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        MicButton(onClick = onStart)
        if (permissionDenied) PermissionCard(onOpenAppSettings)
        ContextCard(careContext)
        Row {
            TextButton(onClick = onOpenHistory) { Text("지난 분석 기록") }
            TextButton(onClick = { onOpenArticle("crying-checklist") }) { Text("울음 체크리스트") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "녹음은 휴대폰 안에서만 분석하고 저장하지 않아요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MicButton(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseScale",
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
        Box(
            Modifier
                .size(176.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        )
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier.size(136.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(48.dp))
                Text("듣기 시작", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PermissionCard(onOpenAppSettings: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.MicOff, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("마이크 권한이 필요해요", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                "울음소리를 듣기 위해 마이크를 사용해요. 녹음은 분석에만 쓰고 저장하지 않아요. 권한을 다시 묻지 않는다면 설정에서 허용해 주세요.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp),
            )
            TextButton(onClick = onOpenAppSettings, modifier = Modifier.align(Alignment.End)) { Text("설정 열기") }
        }
    }
}

@Composable
private fun ContextCard(c: CareContext) {
    fun ago(minutes: Int) = if (minutes < 1) "방금" else "${formatMinutes(minutes)} 전"
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("함께 참고하는 육아 기록", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            ContextLine(
                "🍼",
                "마지막 수유",
                c.minutesSinceFeed?.let { m -> ago(m) + (c.lastFeedSummary?.let { " · $it" } ?: "") } ?: "기록 없음",
            )
            ContextLine(
                "😴",
                if (c.sleepingNow) "수면" else "깨어 있은 지",
                when {
                    c.sleepingNow -> "자는 중으로 기록되어 있어요"
                    c.minutesAwake != null -> formatMinutes(c.minutesAwake)
                    else -> "기록 없음"
                },
            )
            ContextLine("🧷", "마지막 기저귀", c.minutesSinceDiaper?.let { ago(it) } ?: "기록 없음")
            if (!c.hasAnyRecord) {
                Text(
                    "수유·수면·기저귀 기록이 있으면 더 정확하게 추정할 수 있어요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun ContextLine(emoji: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 18.sp, modifier = Modifier.width(30.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(92.dp),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun RecordingContent(state: CryUiState.Recording, onFinish: () -> Unit, onCancel: () -> Unit) {
    val remaining = ((CryViewModel.MAX_RECORD_MS - state.elapsedMillis + 999) / 1000).coerceAtLeast(0)
    val level by animateFloatAsState(state.levels.lastOrNull() ?: 0f, label = "level")
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        Text("듣고 있어요…", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            Box(
                Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        val s = 0.62f + 0.38f * level
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
            Box(
                Modifier.size(128.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$remaining",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
        LevelBars(state.levels, Modifier.fillMaxWidth().height(56.dp))
        LinearProgressIndicator(
            progress = { (state.elapsedMillis / CryViewModel.MAX_RECORD_MS.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            if (state.canFinish) "충분히 들었다면 바로 분석할 수 있어요." else "아기 가까이에서 그대로 기다려 주세요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel) { Text("취소") }
            Button(onClick = onFinish, enabled = state.canFinish) { Text("지금 분석하기") }
        }
    }
}

@Composable
private fun LevelBars(levels: List<Float>, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val count = CryViewModel.LEVEL_HISTORY
        val barWidth = size.width / (count * 1.6f)
        val gap = barWidth * 0.6f
        val padded = List((count - levels.size).coerceAtLeast(0)) { 0f } + levels.takeLast(count)
        padded.forEachIndexed { i, l ->
            val h = (0.06f + 0.94f * l) * size.height
            drawRoundRect(
                color = color.copy(alpha = 0.3f + 0.7f * l),
                topLeft = Offset(i * (barWidth + gap), (size.height - h) / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

@Composable
private fun AnalyzingContent() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator()
        Text("울음소리를 분석하고 있어요", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            "음높이·리듬·세기와 육아 기록을 함께 살펴보는 중이에요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FailedContent(message: String, onRetry: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Icon(Icons.Outlined.MicOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
        Text(message, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Button(onClick = onRetry) { Text("다시 듣기") }
        TextButton(onClick = onBack) { Text("처음으로") }
    }
}
