package com.babywhat.app.analysis

/** 판단 근거가 어디서 왔는지. */
enum class EvidenceSource(val label: String) {
    SOUND("소리"),
    RECORD("기록"),
    /** 월령·시간대에 따른 일반적인 경향 (예: 저녁의 영아 산통). 육아 기록은 아니다. */
    AGE("월령"),
    PERSONAL("우리 아기 패턴"),
}

/** 한 가지 근거. weight가 양수면 그 이유일 가능성을 높이고, 음수면 낮춘다. text가 null이면 화면에 보이지 않는다. */
data class Evidence(
    val reason: CryReason,
    val weight: Double,
    val source: EvidenceSource,
    val text: String?,
)

enum class Likelihood(val label: String) {
    HIGH("높음"),
    MEDIUM("보통"),
    LOW("낮음");

    companion object {
        fun of(probability: Double): Likelihood = when {
            probability >= 0.45 -> HIGH
            probability >= 0.2 -> MEDIUM
            else -> LOW
        }
    }
}

data class ReasonScore(
    val reason: CryReason,
    val probability: Double,
    val evidence: List<Evidence>,
) {
    val likelihood: Likelihood get() = Likelihood.of(probability)

    /** 화면에 보여 줄 "이렇게 판단한 이유". */
    val supporting: List<Evidence>
        get() = evidence.filter { it.text != null && it.weight >= SHOW_THRESHOLD }.sortedByDescending { it.weight }

    /** 화면에 보여 줄 "가능성을 낮춘 이유". */
    val opposing: List<Evidence>
        get() = evidence.filter { it.text != null && it.weight <= -SHOW_THRESHOLD }.sortedBy { it.weight }

    companion object {
        const val SHOW_THRESHOLD = 0.3
    }
}

enum class Confidence(val label: String, val guide: String) {
    HIGH("꽤 분명해요", "가장 가능성 높은 이유부터 해결해 보세요."),
    MEDIUM("가능성이 있어요", "위에서부터 차례로 확인해 보세요."),
    LOW("단서가 부족해요", "한 가지로 좁히기 어려워요. 흔한 이유부터 차례로 확인해 보세요."),
}

data class CryAnalysis(
    val cryDetected: Boolean,
    /** 가능성 높은 순. */
    val ranked: List<ReasonScore>,
    val confidence: Confidence,
    /** 통증이 의심되는 울음이라 건강 상태를 꼭 확인해야 하는지. */
    val painAlert: Boolean,
    /** "수유 기록이 없어서…" 같은 참고 사항. */
    val notes: List<String>,
    /** 학습에 쓰인, 부모가 확인해 준 이전 울음 수. */
    val personalSamples: Int,
) {
    val top: ReasonScore get() = ranked.first()

    fun scoreOf(reason: CryReason): ReasonScore = ranked.first { it.reason == reason }
}
