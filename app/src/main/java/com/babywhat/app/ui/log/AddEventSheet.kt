@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.babywhat.app.ui.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babywhat.app.content.CalloutKind
import com.babywhat.app.data.CareRepository
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.DiaperKind
import com.babywhat.app.model.FeedKind
import com.babywhat.app.model.StoolColor
import com.babywhat.app.ui.components.CalloutBox
import com.babywhat.app.ui.components.TimeChooser
import com.babywhat.app.ui.util.clockText
import com.babywhat.app.ui.util.durationText
import kotlinx.coroutines.launch

/** 기록을 남기는 화면들(홈·기록·울음 분석)이 공유하는 동작. */
interface CareActions {
    fun addEvent(event: CareEvent)
    fun startSleep(at: Long)
    fun endSleep(at: Long)
}

abstract class CareActionsViewModel(protected val careRepository: CareRepository) : ViewModel(), CareActions {
    override fun addEvent(event: CareEvent) {
        viewModelScope.launch { careRepository.add(event) }
    }

    override fun startSleep(at: Long) {
        viewModelScope.launch { careRepository.startSleep(at) }
    }

    override fun endSleep(at: Long) {
        viewModelScope.launch { careRepository.endSleep(at) }
    }
}

@Composable
fun AddEventSheet(
    type: CareType,
    ongoingSleep: CareEvent?,
    actions: CareActions,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            when (type) {
                CareType.FEED -> FeedForm(onSave = { actions.addEvent(it); close() })
                CareType.DIAPER -> DiaperForm(onSave = { actions.addEvent(it); close() })
                CareType.SLEEP -> SleepForm(
                    ongoing = ongoingSleep,
                    onStart = { actions.startSleep(it); close() },
                    onEnd = { actions.endSleep(it); close() },
                    onSavePast = { actions.addEvent(it); close() },
                )
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun FeedForm(onSave: (CareEvent) -> Unit) {
    var kind by rememberSaveable { mutableStateOf(FeedKind.FORMULA) }
    var amount by rememberSaveable { mutableIntStateOf(100) }
    var minutes by rememberSaveable { mutableIntStateOf(15) }
    var time by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }

    SheetTitle("🍼 수유 기록")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("종류", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeedKind.entries.forEach {
                FilterChip(selected = kind == it, onClick = { kind = it }, label = { Text(it.label) })
            }
        }
    }
    if (kind.usesAmount) {
        Stepper(
            label = "먹은 양",
            value = amount,
            unit = if (kind == FeedKind.SOLID) "g" else "ml",
            step = 10,
            range = 0..500,
            onChange = { amount = it },
        )
    }
    if (kind.usesDuration) {
        Stepper(label = "수유 시간", value = minutes, unit = "분", step = 5, range = 0..90, onChange = { minutes = it })
    }
    TimeChooser(label = "시작 시각", value = time, onChange = { time = it })
    Button(
        onClick = {
            onSave(
                CareEvent(
                    type = CareType.FEED,
                    startTime = time,
                    endTime = if (kind.usesDuration && minutes > 0) time + minutes * 60_000L else null,
                    feedKind = kind,
                    amountMl = if (kind.usesAmount) amount else null,
                ),
            )
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("저장") }
}

@Composable
private fun DiaperForm(onSave: (CareEvent) -> Unit) {
    var kind by rememberSaveable { mutableStateOf(DiaperKind.WET) }
    var color by rememberSaveable { mutableStateOf<StoolColor?>(null) }
    var time by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }

    SheetTitle("🧷 기저귀 기록")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DiaperKind.entries.forEach {
            FilterChip(selected = kind == it, onClick = { kind = it }, label = { Text(it.label) })
        }
    }
    if (kind != DiaperKind.WET) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("대변 색 (선택)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoolColor.entries.forEach {
                    FilterChip(
                        selected = color == it,
                        onClick = { color = if (color == it) null else it },
                        label = { Text(it.label) },
                    )
                }
            }
            color?.warning?.let { CalloutBox(kind = CalloutKind.WARNING, text = it) }
        }
    }
    TimeChooser(label = "시각", value = time, onChange = { time = it })
    Button(
        onClick = {
            onSave(
                CareEvent(
                    type = CareType.DIAPER,
                    startTime = time,
                    diaperKind = kind,
                    stoolColor = if (kind != DiaperKind.WET) color else null,
                ),
            )
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("저장") }
}

@Composable
private fun SleepForm(
    ongoing: CareEvent?,
    onStart: (Long) -> Unit,
    onEnd: (Long) -> Unit,
    onSavePast: (CareEvent) -> Unit,
) {
    val now = System.currentTimeMillis()
    if (ongoing != null) {
        var end by rememberSaveable { mutableLongStateOf(now) }
        SheetTitle("😴 아기가 깼어요")
        Text(
            "${clockText(ongoing.startTime)}부터 자고 있어요 (${durationText(ongoing.startTime, now)}째)",
            style = MaterialTheme.typography.bodyLarge,
        )
        TimeChooser(label = "깬 시각", value = end, onChange = { end = it })
        Button(onClick = { onEnd(end) }, modifier = Modifier.fillMaxWidth()) { Text("깼어요") }
        return
    }

    var mode by rememberSaveable { mutableIntStateOf(0) }
    SheetTitle("😴 수면 기록")
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf("지금 재우기", "지난 잠 기록").forEachIndexed { index, label ->
            SegmentedButton(
                selected = mode == index,
                onClick = { mode = index },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
            ) { Text(label) }
        }
    }
    if (mode == 0) {
        var start by rememberSaveable { mutableLongStateOf(now) }
        TimeChooser(label = "잠든 시각", value = start, onChange = { start = it })
        Text(
            "아기가 깨면 '깼어요'를 눌러 주세요. 깨어 있던 시간을 울음 분석에 함께 써요.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = { onStart(start) }, modifier = Modifier.fillMaxWidth()) { Text("잠들었어요") }
    } else {
        var start by rememberSaveable { mutableLongStateOf(now - 60 * 60_000L) }
        var end by rememberSaveable { mutableLongStateOf(now) }
        TimeChooser(label = "잠든 시각", value = start, onChange = { start = it })
        TimeChooser(label = "깬 시각", value = end, onChange = { end = it })
        val valid = end > start
        if (!valid) {
            Text(
                "깬 시각이 잠든 시각보다 늦어야 해요.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(
            onClick = { onSavePast(CareEvent(type = CareType.SLEEP, startTime = start, endTime = end)) },
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("저장") }
    }
}

@Composable
private fun Stepper(label: String, value: Int, unit: String, step: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = { onChange((value - step).coerceIn(range)) }) {
            Icon(Icons.Outlined.Remove, contentDescription = "${step}${unit} 줄이기")
        }
        Text(
            "$value$unit",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 92.dp),
        )
        FilledTonalIconButton(onClick = { onChange((value + step).coerceIn(range)) }) {
            Icon(Icons.Outlined.Add, contentDescription = "${step}${unit} 늘리기")
        }
    }
}
