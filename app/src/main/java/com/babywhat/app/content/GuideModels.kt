package com.babywhat.app.content

/**
 * 육아 정보 콘텐츠의 데이터 모델.
 *
 * 콘텐츠 본문은 content/articles/ 아래 카테고리별 파일에 Kotlin 데이터로 들어 있다.
 * (JVM 메서드 64KB 제한 때문에 글 하나당 private 함수 하나로 만든다.)
 */
enum class GuideCategory(val label: String, val emoji: String) {
    CRYING("울음·달래기", "😢"),
    FEEDING("수유·이유식", "🍼"),
    SLEEP("수면", "😴"),
    DIAPER("기저귀·배변", "🧷"),
    HEALTH("건강·응급", "🩺"),
    DEVELOPMENT("발달·놀이", "🌱"),
    CARE("목욕·생활", "🛁"),
    PARENT("부모 마음 돌보기", "💛"),
}

data class GuideArticle(
    /** 앱 안에서 링크로 쓰는 고정 id (예: "safe-sleep"). */
    val id: String,
    val category: GuideCategory,
    val title: String,
    /** 목록 카드에 보이는 1~2문장 요약. */
    val summary: String,
    /** 이 글이 특히 필요한 월령 범위(생후 일수). "우리 아기 맞춤" 추천에 쓴다. */
    val minAgeDays: Int = 0,
    val maxAgeDays: Int = 365 * 3,
    val sections: List<GuideSection>,
    /** 사람이 읽는 출처 이름 (예: "질병관리청 예방접종도우미"). */
    val sources: List<String> = emptyList(),
)

data class GuideSection(
    val heading: String? = null,
    val blocks: List<GuideBlock>,
)

sealed interface GuideBlock {
    data class Paragraph(val text: String) : GuideBlock

    /** 순서 없는 목록. */
    data class Bullets(val items: List<String>) : GuideBlock

    /** 번호가 붙는 단계별 목록. */
    data class Steps(val items: List<String>) : GuideBlock

    /** 강조 상자. EMERGENCY는 즉시 진료·119가 필요한 내용에만 쓴다. */
    data class Callout(val kind: CalloutKind, val text: String, val title: String? = null) : GuideBlock
}

enum class CalloutKind { TIP, WARNING, EMERGENCY }

/**
 * 국가예방접종 한 회차.
 * startDays/endDays: 표준 접종 시기(생후 일수). 1개월 = 30일로 환산한다.
 * 예) "생후 2개월" → 60..89, "생후 12~15개월" → 360..479
 */
data class VaccineDose(
    /** 표시 이름 (예: "B형간염"). */
    val vaccine: String,
    /** 약어 (예: "HepB"). */
    val code: String,
    /** 회차 (예: "1차", "추가접종"). */
    val dose: String,
    val startDays: Int,
    val endDays: Int,
    /** 표시용 시기 (예: "생후 2개월", "생후 12~15개월"). */
    val ageLabel: String,
    val note: String? = null,
)

/** CDC 발달 체크리스트(2022 개정) 기준의 월령별 발달 이정표. */
data class MilestoneGroup(
    val ageMonths: Int,
    /** 사회성·정서 */
    val social: List<String>,
    /** 언어·의사소통 */
    val language: List<String>,
    /** 인지(학습·사고·문제 해결) */
    val cognitive: List<String>,
    /** 운동·신체 발달 */
    val movement: List<String>,
)

/** 홈 화면의 "이 시기 알아두면 좋은 것" 카드. */
data class AgeTip(
    val fromDays: Int,
    val toDays: Int,
    val title: String,
    val body: String,
    /** 관련 글 id (없으면 null). */
    val articleId: String? = null,
)
