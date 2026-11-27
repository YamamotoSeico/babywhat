package com.babywhat.app.analysis

import com.babywhat.app.model.formatMinutes

/**
 * 월령별 평균적인 수유 간격과 깨어 있는 시간.
 * 아기마다 차이가 크므로 "대략 이 정도"라는 참고치로만 쓴다.
 */
object AgeNorms {
    data class MinuteRange(val min: Int, val max: Int) {
        val label: String
            get() = when {
                max <= 60 -> "${min}~${max}분"
                min % 60 == 0 && max % 60 == 0 -> "${min / 60}~${max / 60}시간"
                else -> "${formatMinutes(min)}~${formatMinutes(max)}"
            }
    }

    /** 수유 시작부터 다음 수유까지의 간격. */
    fun feedingInterval(ageDays: Int): MinuteRange = when {
        ageDays < 30 -> MinuteRange(120, 180)
        ageDays < 90 -> MinuteRange(150, 210)
        ageDays < 180 -> MinuteRange(180, 240)
        ageDays < 365 -> MinuteRange(210, 300)
        else -> MinuteRange(180, 300)
    }

    /** 한 번 깨어서 다음 잠까지 버틸 수 있는 시간. */
    fun wakeWindow(ageDays: Int): MinuteRange = when {
        ageDays < 28 -> MinuteRange(35, 60)
        ageDays < 84 -> MinuteRange(60, 90)
        ageDays < 120 -> MinuteRange(75, 120)
        ageDays < 210 -> MinuteRange(120, 180)
        ageDays < 300 -> MinuteRange(150, 210)
        ageDays < 450 -> MinuteRange(180, 240)
        else -> MinuteRange(240, 360)
    }

    /** 영아 산통이 흔한 시기 가중치 0~1 (생후 2주 무렵 시작, 6주 무렵 정점, 4개월 무렵 줄어듦). */
    fun colicFactor(ageDays: Int): Double = when {
        ageDays < 10 -> 0.2
        ageDays < 42 -> 0.2 + 0.8 * (ageDays - 10) / 32.0
        ageDays <= 70 -> 1.0
        ageDays < 140 -> 1.0 - 0.85 * (ageDays - 70) / 70.0
        else -> 0.15
    }

    /** 트림이 필요한 정도 0~1 (어릴수록 큼). */
    fun burpFactor(ageDays: Int): Double = when {
        ageDays < 120 -> 1.0
        ageDays < 270 -> 1.0 - 0.6 * (ageDays - 120) / 150.0
        else -> 0.4
    }
}
