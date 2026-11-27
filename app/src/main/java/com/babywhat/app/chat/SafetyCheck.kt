package com.babywhat.app.chat

/**
 * 질문에서 위기·응급 신호를 찾는다. AI 답변을 기다리지 않고 앱이 먼저 안내를 띄우기 위한 것이라,
 * 놓치지 않는 쪽(넓게 잡기)을 우선한다.
 */
enum class SafetyFlag { CRISIS, EMERGENCY }

object SafetyCheck {
    private val crisisPatterns = listOf(
        "죽고싶", "죽고 싶", "죽고시퍼", "죽고 시퍼", "죽고파", "죽고 파", "자살", "극단적", "사라지고싶", "사라지고 싶", "살기싫", "살기 싫",
        "해치고싶", "해치고 싶", "해칠것같", "해칠 것 같", "때리고싶", "때리고 싶", "던지고싶", "던지고 싶",
        "흔들고싶", "흔들고 싶", "없어졌으면", "같이 죽", "끝내고 싶", "끝내고싶",
    )
    private val emergencyPatterns = listOf(
        "숨을 안", "숨을안", "숨을 못", "숨을못", "숨쉬기 힘들", "숨이 멈", "호흡곤란", "입술이 파", "얼굴이 파", "파랗게",
        "경련", "발작", "의식이 없", "의식없", "안 깨", "깨워도", "축 처", "축처", "목에 걸", "삼켰",
        "떨어졌", "머리를 부딪", "피를 토", "초록색 토",
    )

    fun check(text: String): Set<SafetyFlag> {
        val t = text.replace(Regex("\\s+"), " ")
        return buildSet {
            if (crisisPatterns.any { t.contains(it) }) add(SafetyFlag.CRISIS)
            if (emergencyPatterns.any { t.contains(it) }) add(SafetyFlag.EMERGENCY)
        }
    }
}
