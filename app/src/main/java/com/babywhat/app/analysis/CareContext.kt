package com.babywhat.app.analysis

import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType

/**
 * 울음 분석에 쓰는 "지금 상황". 육아 기록에서 계산한다.
 * 기록이 없거나 너무 오래돼서 믿기 어려우면 null이다.
 */
data class CareContext(
    val ageDays: Int?,
    val hourOfDay: Int,
    val minutesSinceFeed: Int?,
    val lastFeedSummary: String?,
    val minutesAwake: Int?,
    val sleepingNow: Boolean,
    val minutesSinceDiaper: Int?,
) {
    val hasAnyRecord: Boolean
        get() = minutesSinceFeed != null || minutesAwake != null || minutesSinceDiaper != null || sleepingNow

    companion object {
        /** 프로필이 없을 때 쓰는 기본 월령 (생후 2개월). */
        const val DEFAULT_AGE_DAYS = 60
        private const val DAY_MS = 24L * 60 * 60 * 1000
        private const val MAX_DIAPER_MINUTES = 8 * 60

        fun from(events: List<CareEvent>, nowMillis: Long, ageDays: Int?, hourOfDay: Int): CareContext {
            val age = ageDays ?: DEFAULT_AGE_DAYS
            fun minutesSince(t: Long) = ((nowMillis - t) / 60_000L).toInt()
            val past = events.filter { it.startTime <= nowMillis }
            val lastDay = past.filter { nowMillis - it.startTime <= DAY_MS }

            val lastFeed = lastDay.filter { it.type == CareType.FEED }.maxByOrNull { it.startTime }
            val feedMinutes = lastFeed?.let { minutesSince(it.startTime) }
                ?.takeIf { it <= AgeNorms.feedingInterval(age).max * 3 }

            val ongoingSleep = lastDay
                .filter { it.type == CareType.SLEEP && it.endTime == null }
                .maxByOrNull { it.startTime }
            val lastWake = past
                .filter { it.type == CareType.SLEEP }
                .mapNotNull { it.endTime }
                .filter { it <= nowMillis }
                .maxOrNull()
            val awakeMinutes = if (ongoingSleep != null) {
                null
            } else {
                lastWake?.let { minutesSince(it) }?.takeIf { it <= AgeNorms.wakeWindow(age).max * 3 }
            }

            val lastDiaper = lastDay.filter { it.type == CareType.DIAPER }.maxByOrNull { it.startTime }
            val diaperMinutes = lastDiaper?.let { minutesSince(it.startTime) }?.takeIf { it <= MAX_DIAPER_MINUTES }

            return CareContext(
                ageDays = ageDays,
                hourOfDay = hourOfDay,
                minutesSinceFeed = feedMinutes,
                lastFeedSummary = if (feedMinutes != null) lastFeed.summary else null,
                minutesAwake = awakeMinutes,
                sleepingNow = ongoingSleep != null,
                minutesSinceDiaper = diaperMinutes,
            )
        }
    }
}
