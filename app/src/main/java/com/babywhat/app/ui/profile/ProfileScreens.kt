@file:OptIn(ExperimentalMaterial3Api::class)

package com.babywhat.app.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.babywhat.app.AppContainer
import com.babywhat.app.BuildConfigInfo
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.chat.ApiKeyStore
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.model.BabySex
import com.babywhat.app.ui.components.Disclaimer
import com.babywhat.app.ui.util.fullDateText
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** 첫 실행: 앱 소개 + 아기 정보 입력. */
@Composable
fun OnboardingScreen(onDone: (BabyProfile) -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("👶", fontSize = 56.sp)
            Text(
                "처음이라 모든 게 낯설죠?\n베이비왓이 함께할게요",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Feature("🎙️", "울음 분석", "울음소리와 육아 기록을 함께 보고 아기가 원하는 것을 찾아요.")
                    Feature("📝", "육아 기록", "수유·수면·기저귀를 버튼 몇 번으로 기록해요.")
                    Feature("📚", "육아 정보", "월령에 맞는 정보와 예방접종·발달 일정을 알려 드려요.")
                }
            }
            Text("아기 정보를 알려 주세요", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ProfileForm(initial = null, submitLabel = "시작하기", onSubmit = onDone)
            Disclaimer("입력한 정보와 기록은 이 휴대폰에만 저장돼요.")
        }
    }
}

@Composable
private fun Feature(emoji: String, title: String, body: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 22.sp, modifier = Modifier.width(36.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProfileForm(initial: BabyProfile?, submitLabel: String, onSubmit: (BabyProfile) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var birthEpochDay by rememberSaveable { mutableStateOf(initial?.birthDate?.toEpochDay()) }
    var sex by rememberSaveable { mutableStateOf(initial?.sex ?: BabySex.UNSPECIFIED) }
    var showDatePicker by remember { mutableStateOf(false) }
    val birthDate = birthEpochDay?.let { LocalDate.ofEpochDay(it) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(20) },
            label = { Text("아기 이름 또는 태명") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(birthDate?.let { "생일: ${fullDateText(it)}" } ?: "생일 선택")
        }
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            BabySex.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = sex == option,
                    onClick = { sex = option },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = BabySex.entries.size),
                ) { Text(option.label) }
            }
        }
        Button(
            onClick = { onSubmit(BabyProfile(name.trim(), birthDate!!, sex)) },
            enabled = name.isNotBlank() && birthDate != null,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(submitLabel) }
    }

    if (showDatePicker) {
        val todayUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val earliestUtc = LocalDate.now().minusYears(6).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = birthDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis in earliestUtc..todayUtc
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        birthEpochDay = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDatePicker = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("취소") } },
        ) {
            DatePicker(state = state)
        }
    }
}

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    fun save(profile: BabyProfile, onSaved: () -> Unit) {
        viewModelScope.launch {
            container.profileRepository.save(profile)
            onSaved()
        }
    }

    val userApiKey = container.apiKeys.userKey
    val webSearch = container.apiKeys.webSearch

    fun setWebSearch(enabled: Boolean) {
        viewModelScope.launch { container.apiKeys.setWebSearch(enabled) }
    }

    fun saveApiKey(key: String, onDone: () -> Unit) {
        viewModelScope.launch {
            if (key.isBlank()) container.apiKeys.clear() else container.apiKeys.save(key)
            onDone()
        }
    }

    fun deleteAllRecords(onDone: () -> Unit) {
        viewModelScope.launch {
            container.deleteAllRecords()
            onDone()
        }
    }
}

/** AI 육아 상담용 Gemini API 키. 화면에는 가려서 보여 주고, 기기 안에만 저장한다. */
@Composable
private fun ApiKeySection(vm: SettingsViewModel) {
    val context = LocalContext.current
    val saved by vm.userApiKey.collectAsStateWithLifecycle(initialValue = null)
    var input by rememberSaveable { mutableStateOf("") }
    val builtIn = ApiKeyStore.BUILT_IN_KEY != null

    Text("AI 육아 상담", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        when {
            saved != null -> "직접 넣은 Gemini API 키를 쓰고 있어요 (…${saved!!.takeLast(4)})."
            builtIn -> "앱에 내장된 Gemini API 키를 쓰고 있어요. 다른 키를 쓰려면 아래에 넣어 주세요."
            else -> "AI 답변을 받으려면 Gemini API 키(aistudio.google.com에서 무료 발급)를 넣어 주세요. 키는 이 휴대폰에만 저장돼요."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    OutlinedTextField(
        value = input,
        onValueChange = { input = it.trim() },
        label = { Text("Gemini API 키") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            if (!ApiKeyStore.isValidFormat(input)) {
                Toast.makeText(context, "키 형식이 올바르지 않아요. 영문·숫자로 된 키를 그대로 붙여 넣어 주세요.", Toast.LENGTH_LONG).show()
            } else {
                vm.saveApiKey(input) { Toast.makeText(context, "API 키를 저장했어요", Toast.LENGTH_SHORT).show() }
                input = ""
            }
        }, enabled = input.isNotBlank()) { Text("키 저장") }
        if (saved != null) {
            OutlinedButton(onClick = {
                vm.saveApiKey("") { Toast.makeText(context, "저장한 키를 지웠어요", Toast.LENGTH_SHORT).show() }
            }) { Text("저장한 키 지우기") }
        }
    }
    val webSearch by vm.webSearch.collectAsStateWithLifecycle(initialValue = true)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Google 검색으로 보완", style = MaterialTheme.typography.bodyLarge)
            Text(
                "앱 자료에 없는 내용은 Google 검색 결과를 근거로 답하고 웹 출처를 보여 줘요. 끄면 앱 자료와 AI의 일반 지식으로만 답해요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = webSearch, onCheckedChange = vm::setWebSearch)
    }
}

@Composable
fun SettingsScreen(profile: BabyProfile, onBack: () -> Unit) {
    val vm: SettingsViewModel = viewModel(factory = appViewModelFactory { SettingsViewModel(it) })
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("설정") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("아기 정보", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ProfileForm(initial = profile, submitLabel = "저장") {
                vm.save(it) { Toast.makeText(context, "저장했어요", Toast.LENGTH_SHORT).show() }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("데이터", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "모든 기록은 이 휴대폰에만 저장돼요. 울음 녹음은 분석 후 바로 버리고, 울음의 특징 값만 남겨요.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                Text("육아 기록과 울음 분석 기록 모두 지우기", color = MaterialTheme.colorScheme.error)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ApiKeySection(vm)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("앱 정보", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("베이비왓 ${BuildConfigInfo.versionName(context)}", style = MaterialTheme.typography.bodyMedium)
            Disclaimer(
                "베이비왓의 울음 분석은 울음소리의 특징과 육아 기록을 바탕으로 한 추정이며 의학적 진단이 아니에요. " +
                    "아기가 아파 보이거나 평소와 다르면 소아청소년과 진료를 받고, 응급 상황에는 119에 연락하세요.",
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("모든 기록을 지울까요?") },
            text = { Text("수유·수면·기저귀 기록과 울음 분석 기록(맞춤 학습 포함)이 모두 지워지고 되돌릴 수 없어요. 아기 정보는 남아요.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deleteAllRecords { Toast.makeText(context, "모든 기록을 지웠어요", Toast.LENGTH_SHORT).show() }
                }) { Text("모두 지우기", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("취소") } },
        )
    }
}
