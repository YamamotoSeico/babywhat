package com.babywhat.app.analysis

import com.babywhat.app.analysis.CryReason.ATTENTION
import com.babywhat.app.analysis.CryReason.BURP
import com.babywhat.app.analysis.CryReason.DISCOMFORT
import com.babywhat.app.analysis.CryReason.GAS
import com.babywhat.app.analysis.CryReason.HUNGRY
import com.babywhat.app.analysis.CryReason.PAIN
import com.babywhat.app.analysis.CryReason.TIRED
import com.babywhat.app.model.formatMinutes
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * 울음의 이유를 추정한다.
 *
 * 세 가지 단서를 합친다.
 * - 기록: 마지막 수유·잠·기저귀 이후 지난 시간과 월령별 평균 (주된 단서)
 * - 우리 아기 패턴: 부모가 확인해 준 이전 울음과의 유사도
 * - 소리: 음높이, 리듬, 세기, 거친 정도 (울음 음향 연구에서 알려진 경향을 옮긴 규칙)
 *
 * 공개 데이터(donateacry-corpus 457개) 검증에서 소리 규칙은 이유를 가르지 못했다
 * (이유별 AUC 0.34~0.46, 균형 정확도 18%, 무작위 20%). 그래서 소리 규칙은 soundWeight로
 * 약하게만 반영하고, 확신도는 기록이나 우리 아기 패턴이 뒷받침할 때만 올린다. 자세한 내용은 docs/cry-validation.md.
 * 소리는 대신 울음 감지, 통증 위험 신호(매우 높은 음·갈라지는 고음), 우리 아기 패턴 학습에 쓴다.
 *
 * 각 단서는 이유별 점수(로그 가능도처럼 다룸)에 더해지고, 소프트맥스로 확률이 된다.
 * 모든 근거는 문장과 함께 남겨서 화면에서 "왜 이렇게 판단했는지" 보여 준다.
 */
class CryReasonEngine(private val soundWeight: Double = DEFAULT_SOUND_WEIGHT) {

    fun analyze(
        features: CryFeatures,
        context: CareContext,
        personal: PersonalModel = PersonalModel.EMPTY,
    ): CryAnalysis {
        val age = context.ageDays ?: CareContext.DEFAULT_AGE_DAYS
        val evidence = mutableListOf<Evidence>()
        val notes = mutableListOf<String>()

        if (features.cryDetected) soundEvidence(features, evidence)
        recordEvidence(context, age, evidence, notes)
        if (features.cryDetected) evidence += personal.evidence(features.toVector())
        val hasCare = evidence.any { it.source == EvidenceSource.RECORD || it.source == EvidenceSource.PERSONAL }
        val headline = when {
            !features.cryDetected && hasCare -> "울음소리가 잘 들리지 않아서 기록으로만 추정했어요."
            !features.cryDetected -> "울음소리가 잘 들리지 않았고, 참고할 육아 기록도 없어요."
            !hasCare -> "육아 기록이 없어서 소리만 참고했어요. 소리만으로는 우는 이유를 가리기 어려워요."
            else -> null
        }
        if (headline != null) notes.add(0, headline)

        val raw = CryReason.entries.associateWith { reason ->
            prior(reason, age) + evidence.filter { it.reason == reason }.sumOf { it.weight }
        }
        val max = raw.values.max()
        val exps = raw.mapValues { exp(it.value - max) }
        val sum = exps.values.sum()
        val ranked = CryReason.entries
            .map { reason -> ReasonScore(reason, exps.getValue(reason) / sum, evidence.filter { it.reason == reason }) }
            .sortedByDescending { it.probability }

        val first = ranked[0].probability
        val second = ranked[1].probability
        // 소리 규칙과 월령 경향은 개별 울음의 이유를 가리지 못하므로,
        // 실제 육아 기록이나 우리 아기 패턴이 1순위를 뒷받침할 때만 확신도를 올린다.
        val backedByCare = ranked[0].supporting.any {
            it.source == EvidenceSource.RECORD || it.source == EvidenceSource.PERSONAL
        }
        val confidence = when {
            !backedByCare -> Confidence.LOW
            first >= 0.45 && first - second >= 0.15 -> Confidence.HIGH
            first >= 0.28 -> Confidence.MEDIUM
            else -> Confidence.LOW
        }
        // 통증 경고는 확률이 아니라 명시적 위험 신호로만 띄운다 (공개 데이터의 일반 울음 중 약 4%에서 뜸).
        val f0 = features.medianF0.orDefault(0.0)
        val painAlert = features.cryDetected && (
            f0 >= PAIN_ALERT_F0_HZ ||
                (features.hyperphonationRatio >= PAIN_ALERT_HYPER_RATIO && f0 >= PAIN_ALERT_HYPER_F0_HZ) ||
                (ranked[0].reason == PAIN && backedByCare)
            )

        return CryAnalysis(
            cryDetected = features.cryDetected,
            ranked = ranked,
            confidence = confidence,
            painAlert = painAlert,
            notes = notes,
            personalSamples = personal.sampleCount,
        )
    }

    private fun prior(reason: CryReason, age: Int): Double = when (reason) {
        HUNGRY -> 0.35
        TIRED -> 0.25
        DISCOMFORT -> 0.15
        GAS -> -0.4 * (1.0 - AgeNorms.colicFactor(age))
        BURP -> -0.25 - 0.6 * (1.0 - AgeNorms.burpFactor(age))
        ATTENTION -> 0.0
        PAIN -> -0.5
    }

    private fun soundEvidence(f: CryFeatures, out: MutableList<Evidence>) {
        fun add(reason: CryReason, weight: Double, text: String?) {
            val w = weight * soundWeight
            if (abs(w) >= 0.01) out += Evidence(reason, w, EvidenceSource.SOUND, text)
        }

        val loud = f.loudness
        val f0 = f.medianF0
        val rhythm = f.rhythmRegularity
        val enoughUnits = f.cryUnitCount >= 4
        val soft = 1.0 - ramp(loud, 0.35, 0.75)
        val crySecRatio = if (f.durationSec > 0) f.totalCrySec / f.durationSec else 0.0

        // 통증: 갑자기 시작되는 매우 높고 날카로운 울음, 긴 첫 울음
        add(PAIN, 1.4 * ramp(f0, 520.0, 700.0), "울음 음높이가 매우 높아요 (약 ${f0.orDefault(0.0).roundToInt()}Hz)")
        add(PAIN, 1.3 * ramp(f.hyperphonationRatio, 0.03, 0.20), "날카롭게 갈라지는 아주 높은 소리가 섞여 있어요")
        add(
            PAIN,
            0.9 * ramp(f.firstUnitSec, 1.5, 3.5) * (0.5 + 0.5 * f.onsetSharpness),
            "갑자기 크게 시작해서 길게 이어지는 울음이에요",
        )
        add(PAIN, 0.5 * ramp(loud, 0.6, 0.95), "울음소리가 아주 커요")
        if (enoughUnits) add(PAIN, -0.5 * ramp(rhythm, 0.5, 0.9), "울음 리듬이 규칙적이에요")

        // 배고픔: 규칙적인 리듬으로 반복되며 점점 세지는 울음
        add(HUNGRY, 1.0 * ramp(rhythm, 0.45, 0.85), "울음과 숨 고르기가 규칙적인 리듬으로 반복돼요")
        add(HUNGRY, 0.8 * ramp(f.intensitySlopeDbPerSec, 0.2, 1.5), "울음이 점점 세지고 있어요")
        add(HUNGRY, 0.3 * bell(f0, 330.0, 550.0, 80.0), null)
        add(HUNGRY, 0.4 * ramp(crySecRatio, 0.35, 0.65), "거의 쉬지 않고 울고 있어요")

        // 졸림: 약하고 칭얼거리며 끊겼다 이어지는 울음
        add(TIRED, 0.8 * soft, "울음이 비교적 약하고 칭얼거리는 소리예요")
        add(TIRED, 0.6 * ramp(f.meanPauseSec, 0.7, 2.0), "울다 멈추다를 반복해요")
        if (enoughUnits) add(TIRED, 0.4 * (1.0 - rhythm), "울음 리듬이 불규칙해요")
        add(TIRED, 0.3 * ramp(-f.intensitySlopeDbPerSec, 0.2, 1.2), "울음이 점점 잦아들고 있어요")

        // 불편함: 약하고 짧게 끊기는 칭얼거림
        add(DISCOMFORT, 0.6 * soft, "울음이 비교적 약하고 칭얼거리는 소리예요")
        add(DISCOMFORT, 0.5 * ramp(f.meanPauseSec, 0.5, 1.5), "울다 멈추다를 반복해요")
        add(DISCOMFORT, 0.3 * (1.0 - ramp(f.meanUnitSec, 0.6, 1.5)), null)

        // 가스·배앓이: 힘을 주는 거친 소리, 길게 끄는 울음, 큰 음높이 변화
        add(GAS, 0.9 * ramp(f.spectralFlatness, 0.12, 0.30), "힘을 주거나 쥐어짜는 듯한 거친 소리가 섞여 있어요")
        add(GAS, 0.7 * ramp(f.meanUnitSec, 1.2, 2.5), "한 번 울 때 길게 끌어요")
        add(GAS, 0.5 * ramp(f.f0Variability, 0.12, 0.30), "울음 높낮이 변화가 커요")
        add(GAS, 0.4 * ramp(loud, 0.55, 0.9), "울음소리가 커요")

        // 트림: 짧은 소리의 반복
        add(
            BURP,
            1.0 * ramp(f.unitsPerMinute, 25.0, 50.0) * (1.0 - ramp(f.meanUnitSec, 0.4, 0.9)),
            "짧은 소리를 여러 번 반복해요",
        )
        add(BURP, 0.3 * (1.0 - ramp(loud, 0.4, 0.8)), null)

        // 관심: 작게 칭얼거리다 한참씩 멈춤
        add(ATTENTION, 0.5 * (1.0 - ramp(loud, 0.3, 0.6)), "작게 칭얼거리는 소리예요")
        add(ATTENTION, 0.4 * ramp(f.meanPauseSec, 1.2, 3.0), "울다가 한참씩 멈춰요. 반응을 기다리는 것일 수 있어요")
    }

    private fun recordEvidence(
        c: CareContext,
        age: Int,
        out: MutableList<Evidence>,
        notes: MutableList<String>,
    ) {
        fun add(reason: CryReason, weight: Double, text: String?, source: EvidenceSource = EvidenceSource.RECORD) {
            if (abs(weight) >= 0.01) out += Evidence(reason, weight, source, text)
        }
        val missing = mutableListOf<String>()
        val interval = AgeNorms.feedingInterval(age)
        val feed = c.minutesSinceFeed
        if (feed != null) {
            val fm = feed.toDouble()
            add(
                HUNGRY,
                2.2 * ramp(fm, interval.min * 0.8, interval.max.toDouble()),
                "마지막 수유 후 ${formatMinutes(feed)} 지났어요 (이 시기 수유 간격 ${interval.label})",
            )
            add(HUNGRY, -1.6 * (1.0 - ramp(fm, 20.0, 45.0)), "${ago(feed)} 수유했어요")
            add(
                BURP,
                1.8 * AgeNorms.burpFactor(age) * (1.0 - ramp(fm, 15.0, 40.0)),
                if (feed < 3) "막 수유를 마쳤어요. 트림이 덜 나왔을 수 있어요"
                else "수유한 지 ${formatMinutes(feed)}밖에 안 됐어요. 트림이 덜 나왔을 수 있어요",
            )
            add(BURP, -0.6 * ramp(fm, 60.0, 120.0), null)
            add(GAS, 0.4 * bell(fm, 20.0, 90.0, 20.0), "수유 후 소화가 한창인 시간이에요")
        } else {
            missing += "수유"
        }

        val window = AgeNorms.wakeWindow(age)
        val awake = c.minutesAwake
        when {
            c.sleepingNow -> notes += "지금 '자는 중'으로 기록되어 있어요. 아기가 깼다면 기록에서 '깼어요'를 눌러 주세요."
            awake != null -> {
                val am = awake.toDouble()
                add(
                    TIRED,
                    2.0 * ramp(am, window.min.toDouble(), window.max * 1.15),
                    "깨어 있은 지 ${formatMinutes(awake)} 지났어요 (이 시기 깨어 있는 시간 ${window.label})",
                )
                add(TIRED, -1.2 * (1.0 - ramp(am, 5.0, 20.0)), "${ago(awake)} 깼어요")
            }
            else -> missing += "수면"
        }

        val diaper = c.minutesSinceDiaper
        if (diaper != null) {
            val dm = diaper.toDouble()
            add(DISCOMFORT, 1.3 * ramp(dm, 120.0, 240.0), "기저귀를 간 지 ${formatMinutes(diaper)} 지났어요")
            add(DISCOMFORT, -0.9 * (1.0 - ramp(dm, 5.0, 20.0)), "${ago(diaper)} 기저귀를 갈았어요")
        } else {
            missing += "기저귀"
        }
        // 기록이 하나도 없으면 analyze()에서 한 문장으로 안내한다.
        if (missing.isNotEmpty() && missing.size < 3) notes += "최근 ${missing.joinToString("·")} 기록이 없어요."

        // 월령·시간대에 따른 일반적인 경향 (실제 육아 기록은 아니라서 따로 표시한다)
        val colic = AgeNorms.colicFactor(age)
        val evening = when (c.hourOfDay) {
            in 17..23 -> 1.0
            in 15..16 -> 0.5
            else -> 0.0
        }
        if (evening > 0.0) {
            add(GAS, 1.2 * colic * evening, "저녁 시간대이고, 영아 산통이 흔한 시기(생후 2주~4개월)예요", EvidenceSource.AGE)
        } else {
            add(GAS, 0.3 * colic, "영아 산통이 흔한 시기(생후 2주~4개월)예요", EvidenceSource.AGE)
        }

        // 기록된 기본 욕구가 모두 최근에 채워졌다면 품과 관심이 필요한 것일 수 있다.
        val needs = listOfNotNull(
            feed?.let { "수유" to (it < interval.min * 0.6) },
            awake?.let { "수면" to (!c.sleepingNow && it < window.min * 0.7) },
            diaper?.let { "기저귀" to (it < 90) },
        )
        if (needs.size >= 2 && needs.all { it.second }) {
            val names = needs.map { it.first }
            val particle = if (names.last() == "수면") "이" else "가"
            add(ATTENTION, 1.2, "${names.joinToString("·")}${particle} 모두 최근에 해결됐어요. 안아 주길 바랄 수 있어요")
        }
    }

    private fun ago(minutes: Int): String = if (minutes < 1) "방금" else "${formatMinutes(minutes)} 전에"

    companion object {
        /**
         * 소리 규칙을 점수에 반영하는 비율. 공개 데이터 검증에서 이유 판별력이 없어서(AUC 0.5 미만)
         * 1.0에서 0.25로 낮췄다. 실제 데이터가 쌓이면 다시 조정한다 (docs/cry-validation.md).
         */
        const val DEFAULT_SOUND_WEIGHT = 0.25

        /** 통증 위험 신호: 울음 음높이 중앙값이 이 이상이면 경고. */
        const val PAIN_ALERT_F0_HZ = 700.0

        /** 통증 위험 신호: 갈라지는 고음(1000Hz 이상) 비율과 음높이가 함께 높으면 경고. */
        const val PAIN_ALERT_HYPER_RATIO = 0.15
        const val PAIN_ALERT_HYPER_F0_HZ = 600.0
    }
}
