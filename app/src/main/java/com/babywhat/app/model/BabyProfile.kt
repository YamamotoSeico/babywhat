package com.babywhat.app.model

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

enum class BabySex(val label: String) {
    UNSPECIFIED("선택 안 함"),
    BOY("남아"),
    GIRL("여아"),
}

data class BabyProfile(
    val name: String,
    val birthDate: LocalDate,
    val sex: BabySex = BabySex.UNSPECIFIED,
) {
    /** 태어난 날을 0으로 센 생후 일수 (의학적 월령 계산용). */
    fun ageDays(today: LocalDate = LocalDate.now()): Int =
        ChronoUnit.DAYS.between(birthDate, today).toInt().coerceAtLeast(0)

    /** 태어난 날을 1일째로 센 날수 (백일·돌 계산에 쓰는 방식). */
    fun dayCount(today: LocalDate = LocalDate.now()): Int = ageDays(today) + 1

    /** "생후 12일", "2개월 5일", "2세 3개월" */
    fun ageLabel(today: LocalDate = LocalDate.now()): String {
        if (!today.isAfter(birthDate)) return "오늘 태어났어요"
        val p = Period.between(birthDate, today)
        val months = p.toTotalMonths()
        return when {
            months < 1 -> "생후 ${ageDays(today)}일"
            months < 24 -> if (p.days == 0) "${months}개월" else "${months}개월 ${p.days}일"
            else -> if (p.months == 0) "${p.years}세" else "${p.years}세 ${p.months}개월"
        }
    }
}
