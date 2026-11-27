package com.babywhat.app.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class CareType(val label: String, val emoji: String) {
    FEED("수유", "🍼"),
    SLEEP("수면", "😴"),
    DIAPER("기저귀", "🧷"),
}

enum class FeedKind(val label: String, val usesAmount: Boolean, val usesDuration: Boolean) {
    BREAST_LEFT("모유 왼쪽", usesAmount = false, usesDuration = true),
    BREAST_RIGHT("모유 오른쪽", usesAmount = false, usesDuration = true),
    BREAST_BOTH("모유 양쪽", usesAmount = false, usesDuration = true),
    FORMULA("분유", usesAmount = true, usesDuration = false),
    PUMPED("유축 모유", usesAmount = true, usesDuration = false),
    SOLID("이유식", usesAmount = true, usesDuration = false),
}

enum class DiaperKind(val label: String) {
    WET("소변"),
    DIRTY("대변"),
    MIXED("소변+대변"),
}

/** 대변 색. warning이 true면 진료가 필요할 수 있는 색이다. */
enum class StoolColor(val label: String, val warning: String?) {
    YELLOW("노란색", null),
    GREEN("초록색", null),
    BROWN("갈색", null),
    PALE(
        "흰색·회색",
        "흰색·회색·연한 미색 변은 담도폐쇄의 신호일 수 있어요. 바로 소아청소년과 진료를 받으세요.",
    ),
    RED(
        "빨간색",
        "변에 피가 섞인 것처럼 보이면 소아청소년과 진료를 받으세요.",
    ),
    BLACK(
        "검은색",
        "태변(생후 2~3일)이 지난 뒤에도 검은 변이 나오면 소아청소년과 진료를 받으세요.",
    ),
}

/** 육아 기록 한 건. 수면은 endTime이 null이면 아직 자는 중이다. */
@Entity(
    tableName = "care_events",
    indices = [Index(value = ["startTime"]), Index(value = ["type", "startTime"])],
)
data class CareEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: CareType,
    val startTime: Long,
    val endTime: Long? = null,
    val feedKind: FeedKind? = null,
    val amountMl: Int? = null,
    val diaperKind: DiaperKind? = null,
    val stoolColor: StoolColor? = null,
    val note: String? = null,
) {
    val isOngoingSleep: Boolean get() = type == CareType.SLEEP && endTime == null

    /** "분유 120ml", "모유 왼쪽 15분", "대변 · 노란색" 같은 한 줄 설명. */
    val summary: String
        get() = when (type) {
            CareType.FEED -> {
                val kind = feedKind?.label ?: "수유"
                val minutes = endTime?.let { ((it - startTime) / 60_000L).toInt() }
                when {
                    amountMl != null -> "$kind $amountMl${if (feedKind == FeedKind.SOLID) "g" else "ml"}"
                    minutes != null && minutes > 0 -> "$kind ${minutes}분"
                    else -> kind
                }
            }
            CareType.SLEEP -> if (endTime == null) "자는 중" else "수면 ${formatMinutes(((endTime - startTime) / 60_000L).toInt())}"
            CareType.DIAPER -> listOfNotNull(diaperKind?.label ?: "기저귀", stoolColor?.label).joinToString(" · ")
        }
}

/** 90 → "1시간 30분", 45 → "45분", 120 → "2시간" */
fun formatMinutes(minutes: Int): String {
    val m = minutes.coerceAtLeast(0)
    if (m < 60) return "${m}분"
    val h = m / 60
    val r = m % 60
    return if (r == 0) "${h}시간" else "${h}시간 ${r}분"
}
