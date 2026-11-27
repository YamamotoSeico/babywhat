package com.babywhat.app.ui.log

import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.DiaperKind
import com.babywhat.app.model.FeedKind
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min

data class DaySummary(
    val feedCount: Int,
    /** 분유·유축 모유의 합계 (이유식 제외). */
    val feedMl: Int,
    val sleepMinutes: Int,
    val diaperCount: Int,
    val dirtyCount: Int,
)

data class DayGroup(val date: LocalDate, val events: List<CareEvent>, val summary: DaySummary)

/** 기록을 시작 날짜별로 묶는다 (최근 날짜가 먼저). */
fun groupByDay(events: List<CareEvent>, nowMillis: Long, zone: ZoneId): List<DayGroup> {
    val byDate = events.groupBy { Instant.ofEpochMilli(it.startTime).atZone(zone).toLocalDate() }
    return byDate.keys.sortedDescending().map { date ->
        DayGroup(
            date = date,
            events = byDate.getValue(date).sortedByDescending { it.startTime },
            summary = summarizeDay(date, events, nowMillis, zone),
        )
    }
}

/** 하루 요약. 자정을 넘긴 수면은 그날에 걸친 만큼만 센다. */
fun summarizeDay(date: LocalDate, events: List<CareEvent>, nowMillis: Long, zone: ZoneId): DaySummary {
    val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
    val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val inDay = events.filter { it.startTime in dayStart until dayEnd }
    val feeds = inDay.filter { it.type == CareType.FEED }
    val diapers = inDay.filter { it.type == CareType.DIAPER }
    val sleepMillis = events
        .filter { it.type == CareType.SLEEP }
        .sumOf { e ->
            val end = e.endTime ?: nowMillis
            max(0L, min(end, dayEnd) - max(e.startTime, dayStart))
        }
    return DaySummary(
        feedCount = feeds.size,
        feedMl = feeds
            .filter { it.feedKind == FeedKind.FORMULA || it.feedKind == FeedKind.PUMPED }
            .sumOf { it.amountMl ?: 0 },
        sleepMinutes = (sleepMillis / 60_000L).toInt(),
        diaperCount = diapers.size,
        dirtyCount = diapers.count { it.diaperKind == DiaperKind.DIRTY || it.diaperKind == DiaperKind.MIXED },
    )
}
