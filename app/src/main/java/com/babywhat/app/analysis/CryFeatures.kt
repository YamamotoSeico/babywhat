package com.babywhat.app.analysis

/**
 * 녹음 한 번에서 뽑아낸 울음의 음향 특징.
 * 값을 알 수 없으면 NaN이다 (예: 울음 단위가 하나뿐이면 쉼 길이를 알 수 없다).
 */
data class CryFeatures(
    val durationSec: Double,
    /** 아기 울음으로 볼 만한 소리가 충분히 있었는지. */
    val cryDetected: Boolean,
    /** 울음 단위(숨을 내쉬며 한 번 우는 구간)의 개수. */
    val cryUnitCount: Int,
    val totalCrySec: Double,
    val noiseFloorDb: Double,
    val meanCryDb: Double,
    val peakDb: Double,
    /** 울음 세기 - 배경 소음 (dB). */
    val snrDb: Double,
    /** 0(작게 칭얼거림) ~ 1(아주 크게 욺). */
    val loudness: Double,
    val medianF0: Double,
    val f0P90: Double,
    /** 음높이 변동계수 (표준편차/평균). */
    val f0Variability: Double,
    /** F0가 1000Hz 이상인 날카로운 프레임의 비율. */
    val hyperphonationRatio: Double,
    /** 울음 구간 중 음높이가 잡힌(목소리다운) 비율. */
    val voicedRatio: Double,
    val meanUnitSec: Double,
    val longestUnitSec: Double,
    /** 첫 울음 단위 길이. 녹음 시작 전부터 울고 있었다면 NaN. */
    val firstUnitSec: Double,
    /** 울음 단위 사이 쉼의 평균 길이. */
    val meanPauseSec: Double,
    /** 0(불규칙) ~ 1(규칙적인 리듬). 단서가 적으면 0.5 쪽으로 당긴다. */
    val rhythmRegularity: Double,
    val unitsPerMinute: Double,
    /** 울음 단위별 세기의 변화 (dB/초). 양수면 점점 세지는 울음. */
    val intensitySlopeDbPerSec: Double,
    /** 0(서서히 커짐) ~ 1(갑자기 최대 세기). 알 수 없으면 0.5. */
    val onsetSharpness: Double,
    /** 0(맑은 소리) ~ 1(잡음 같은 거친 소리). */
    val spectralFlatness: Double,
    val spectralCentroidHz: Double,
    /** 2kHz 이상 고음역 에너지 비율. */
    val highBandRatio: Double,
) {
    /** 아기별 패턴 학습(최근접 이웃)에 쓰는 정규화된 특징 벡터. */
    fun toVector(): DoubleArray = doubleArrayOf(
        (medianF0.orDefault(450.0) - 450.0) / 150.0,
        f0Variability.orDefault(0.15) / 0.1,
        hyperphonationRatio.orDefault(0.0) / 0.1,
        loudness.orDefault(0.5) / 0.3,
        intensitySlopeDbPerSec.orDefault(0.0).coerceIn(-3.0, 3.0),
        meanUnitSec.orDefault(1.0).coerceAtMost(4.0) / 0.6,
        meanPauseSec.orDefault(0.6).coerceAtMost(4.0) / 0.6,
        rhythmRegularity.orDefault(0.5) / 0.25,
        unitsPerMinute.orDefault(30.0).coerceAtMost(90.0) / 15.0,
        spectralFlatness.orDefault(0.1) / 0.08,
        highBandRatio.orDefault(0.2) / 0.1,
        onsetSharpness.orDefault(0.5) / 0.4,
    )

    companion object {
        /** toVector() 구성이 바뀌면 올린다. 다른 버전의 저장된 벡터는 학습에서 제외된다. */
        const val VERSION = 1

        fun empty(durationSec: Double) = CryFeatures(
            durationSec = durationSec,
            cryDetected = false,
            cryUnitCount = 0,
            totalCrySec = 0.0,
            noiseFloorDb = Double.NaN,
            meanCryDb = Double.NaN,
            peakDb = Double.NaN,
            snrDb = Double.NaN,
            loudness = 0.0,
            medianF0 = Double.NaN,
            f0P90 = Double.NaN,
            f0Variability = Double.NaN,
            hyperphonationRatio = 0.0,
            voicedRatio = 0.0,
            meanUnitSec = Double.NaN,
            longestUnitSec = Double.NaN,
            firstUnitSec = Double.NaN,
            meanPauseSec = Double.NaN,
            rhythmRegularity = 0.5,
            unitsPerMinute = 0.0,
            intensitySlopeDbPerSec = 0.0,
            onsetSharpness = 0.5,
            spectralFlatness = Double.NaN,
            spectralCentroidHz = Double.NaN,
            highBandRatio = Double.NaN,
        )
    }
}
