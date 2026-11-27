package com.babywhat.app.analysis

/**
 * 사전 학습 소리 분류 모델(YAMNet)의 판정을 앱에서 쓰는 형태로 정리한 것.
 * isCry가 false면 기존 소리 분석이 울음이라고 해도 울음으로 치지 않는다.
 * 기준값은 공개 데이터 검증으로 정했다 (docs/cry-validation.md의 YAMNet 절).
 */
data class SoundCheck(
    /** 울음 계열 클래스(울음·아기 울음·칭얼거림)의 평균 점수 0~1. */
    val cryScore: Float,
    /** 가장 울음다운 0.975초 창의 점수 0~1. */
    val peakCryScore: Float,
    /** 녹음 전체에서 가장 그럴듯한 소리 (YAMNet 영어 라벨). */
    val topLabel: String,
    val topScore: Float,
    val isCry: Boolean,
) {
    /** 화면에 보여 줄 한국어 이름. 모르는 라벨은 영어 그대로. */
    val topLabelKo: String get() = KOREAN_LABELS[topLabel] ?: topLabel

    companion object {
        /**
         * 가장 울음다운 창의 점수가 이보다 낮으면 울음이 아니라고 본다.
         * 공개 데이터에서 0.1일 때 광대역 울음 감지율은 그대로(98%)이고,
         * 고양이 오탐 85%→32%, 웃음 55%→10%, 기침 20%→2%로 줄었다.
         */
        const val PEAK_CRY_THRESHOLD = 0.1f

        fun of(cryScore: Float, peakCryScore: Float, topLabel: String, topScore: Float) = SoundCheck(
            cryScore = cryScore,
            peakCryScore = peakCryScore,
            topLabel = topLabel,
            topScore = topScore,
            isCry = peakCryScore >= PEAK_CRY_THRESHOLD,
        )

        private val KOREAN_LABELS = mapOf(
            "Baby cry, infant cry" to "아기 울음",
            "Crying, sobbing" to "울음",
            "Whimper" to "칭얼거림",
            "Speech" to "말소리",
            "Child speech, kid speaking" to "아이 말소리",
            "Babbling" to "옹알이",
            "Laughter" to "웃음소리",
            "Baby laughter" to "아기 웃음소리",
            "Giggle" to "킥킥 웃음",
            "Cat" to "고양이 소리",
            "Meow" to "고양이 울음",
            "Caterwaul" to "고양이 울음",
            "Dog" to "개 소리",
            "Bark" to "개 짖는 소리",
            "Cough" to "기침",
            "Sneeze" to "재채기",
            "Music" to "음악",
            "Singing" to "노랫소리",
            "Silence" to "조용함",
            "Inside, small room" to "실내 소음",
            "Television" to "TV 소리",
            "Vehicle" to "차량 소리",
            "Animal" to "동물 소리",
            "Domestic animals, pets" to "반려동물 소리",
        )
    }
}
