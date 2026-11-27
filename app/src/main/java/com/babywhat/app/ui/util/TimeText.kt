package com.babywhat.app.ui.util

import com.babywhat.app.model.formatMinutes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clockFormat = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)
private val dayFormat = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)
private val fullDateFormat = DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN)

fun Long.toLocalDateTime(zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(zone).toLocalDateTime()

/** "오후 3:20" */
fun clockText(millis: Long): String = millis.toLocalDateTime().format(clockFormat)

/** "오늘", "어제", "11월 24일 (월)" */
fun dayText(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> "오늘"
    today.minusDays(1) -> "어제"
    else -> date.format(dayFormat)
}

/** "2026년 10월 3일" */
fun fullDateText(date: LocalDate): String = date.format(fullDateFormat)

/** "방금", "2시간 10분 전", "3일 전" */
fun agoText(fromMillis: Long, nowMillis: Long): String {
    val minutes = ((nowMillis - fromMillis) / 60_000L).toInt()
    return when {
        minutes < 1 -> "방금"
        minutes < 60 * 24 -> "${formatMinutes(minutes)} 전"
        else -> "${minutes / (60 * 24)}일 전"
    }
}

/** 두 시각 사이 경과 시간 "1시간 5분". */
fun durationText(fromMillis: Long, toMillis: Long): String =
    formatMinutes(((toMillis - fromMillis) / 60_000L).toInt())

/**
 * 시:분을 고르면 지금 기준으로 가장 최근의 그 시각을 돌려준다.
 * 예) 새벽 0시 30분에 23:50을 고르면 어제 23:50.
 */
fun resolvePastTime(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Long {
    val zone = ZoneId.systemDefault()
    val now = nowMillis.toLocalDateTime(zone)
    var candidate = now.toLocalDate().atTime(hour, minute)
    if (candidate.isAfter(now.plusMinutes(1))) candidate = candidate.minusDays(1)
    return candidate.atZone(zone).toInstant().toEpochMilli()
}

/** periodMillis마다 현재 시각을 내보낸다 ("~분 전" 표시를 갱신하는 용도). */
fun ticker(periodMillis: Long): Flow<Long> = flow {
    while (true) {
        emit(System.currentTimeMillis())
        delay(periodMillis)
    }
}
