package com.babywhat.app.content

/**
 * 양육자 마음 돌보기: 한국의 도움받을 곳과 산후우울 자가검진(EPDS).
 * 연락처는 2026-11 기준으로 확인했다. 바뀔 수 있으니 주기적으로 다시 확인할 것.
 */
data class SupportService(
    val name: String,
    val description: String,
    /** 전화번호 (다이얼 화면으로 연결). 없으면 null. */
    val phone: String? = null,
    val hours: String? = null,
    val url: String? = null,
    /** 위기 상황에서 바로 써야 하는 곳. */
    val crisis: Boolean = false,
)

object MindCare {
    val services: List<SupportService> = listOf(
        SupportService(
            name = "자살예방상담전화",
            description = "죽고 싶은 마음이 들거나, 나 또는 아기를 해칠 것 같을 때 바로 전화하세요. 가족이 대신 걸어도 돼요.",
            phone = "109",
            hours = "24시간",
            crisis = true,
        ),
        SupportService(
            name = "응급 상황",
            description = "지금 당장 위험하거나 몸을 다쳤다면 119(응급), 112(경찰)에 연락하세요.",
            phone = "119",
            hours = "24시간",
            crisis = true,
        ),
        SupportService(
            name = "정신건강위기상담전화",
            description = "불안, 우울, 잠을 못 잘 만큼 힘든 마음을 전문 상담사와 이야기할 수 있어요.",
            phone = "1577-0199",
            hours = "24시간",
        ),
        SupportService(
            name = "중앙난임·임산부심리상담센터",
            description = "임신·출산 전후의 우울과 불안을 무료로 상담해요(예약제). 지역마다 권역 센터가 있어요.",
            phone = "02-2276-2276",
            hours = "평일 9~12시, 14~17시",
            url = "https://22762276.nmc.or.kr",
        ),
        SupportService(
            name = "가까운 보건소·정신건강복지센터",
            description = "산후우울 선별검사와 상담, 필요하면 치료 연계까지 도와줘요. 지역 센터는 국가정신건강정보포털에서 찾을 수 있어요.",
            url = "https://www.mentalhealth.go.kr",
        ),
        SupportService(
            name = "정신건강 심리상담 바우처",
            description = "전문 심리상담 8회를 지원해요(옛 '전국민 마음투자 지원사업'). 정신건강의학과 소견서 등이 필요할 수 있고, 복지로나 행정복지센터에서 신청해요. 접수 시기는 지역마다 달라요.",
            url = "https://www.bokjiro.go.kr",
        ),
        SupportService(
            name = "보건복지상담센터",
            description = "산후도우미(산모·신생아 건강관리), 아이돌봄서비스 같은 지원 제도를 안내받을 수 있어요.",
            phone = "129",
        ),
        SupportService(
            name = "여성긴급전화",
            description = "가정폭력 등으로 안전하지 않다고 느낄 때 상담과 보호를 받을 수 있어요.",
            phone = "1366",
            hours = "24시간",
        ),
    )

    val crisisServices: List<SupportService> get() = services.filter { it.crisis }
}

/** EPDS(Edinburgh Postnatal Depression Scale) 한 문항. 지난 7일 동안을 기준으로 답한다. */
data class EpdsQuestion(val text: String, val options: List<EpdsOption>)

data class EpdsOption(val text: String, val score: Int)

enum class EpdsLevel(val title: String, val message: String) {
    LOW(
        "지금은 우울 위험이 낮아 보여요",
        "그래도 힘든 날은 누구에게나 있어요. 잠과 식사를 챙기고, 혼자 버티지 말고 주변에 도움을 요청하세요. 2주 뒤에 다시 점검해 보세요.",
    ),
    BORDER(
        "마음이 많이 지쳐 있어요",
        "산후우울의 신호일 수 있어요. 보건소, 정신건강복지센터, 임산부심리상담센터에서 상담을 받아 보길 권해요. 상담은 대부분 무료예요.",
    ),
    HIGH(
        "전문가의 도움이 꼭 필요해 보여요",
        "산후우울은 치료하면 좋아지는 병이에요. 가까운 정신건강의학과나 산부인과, 보건소에 꼭 상담하세요. 당신 잘못이 아니에요.",
    ),
}

data class EpdsResult(val total: Int, val level: EpdsLevel, val selfHarmRisk: Boolean) {
    companion object {
        /** 한국어판 EPDS 타당화 연구의 기준점(9/10)을 따른다. */
        const val BORDER_CUTOFF = 10
        const val HIGH_CUTOFF = 13
        const val SELF_HARM_INDEX = 9

        fun of(answers: List<Int>): EpdsResult {
            require(answers.size == Epds.questions.size) { "모든 문항에 답해야 해요" }
            val total = answers.sum()
            return EpdsResult(
                total = total,
                level = when {
                    total >= HIGH_CUTOFF -> EpdsLevel.HIGH
                    total >= BORDER_CUTOFF -> EpdsLevel.BORDER
                    else -> EpdsLevel.LOW
                },
                selfHarmRisk = answers[SELF_HARM_INDEX] > 0,
            )
        }
    }
}

/**
 * EPDS 10문항 (Cox, Holden & Sagovsky, 1987, British Journal of Psychiatry).
 * 출처를 밝히면 비용 없이 쓸 수 있는 선별 도구이며, 아래는 앱에서 쉽게 읽히도록 옮긴 문장이다.
 * 진단 도구가 아니라 선별 도구다. 아빠나 다른 양육자가 해 봐도 된다.
 */
object Epds {
    private fun q(text: String, vararg options: Pair<String, Int>) =
        EpdsQuestion(text, options.map { EpdsOption(it.first, it.second) })

    val questions: List<EpdsQuestion> = listOf(
        q("웃을 수 있었고, 일의 재미있는 면을 볼 수 있었다", "예전과 똑같이" to 0, "예전보다 조금 덜" to 1, "예전보다 확실히 덜" to 2, "전혀 그렇지 못했다" to 3),
        q("즐거운 마음으로 어떤 일을 기대했다", "예전과 똑같이" to 0, "예전보다 조금 덜" to 1, "예전보다 확실히 덜" to 2, "거의 그렇지 못했다" to 3),
        q("일이 잘못되면 필요 이상으로 나를 탓했다", "대부분 그랬다" to 3, "가끔 그랬다" to 2, "별로 그렇지 않았다" to 1, "전혀 그렇지 않았다" to 0),
        q("특별한 이유 없이 불안하거나 걱정됐다", "전혀 그렇지 않았다" to 0, "거의 그렇지 않았다" to 1, "가끔 그랬다" to 2, "자주 그랬다" to 3),
        q("특별한 이유 없이 무섭거나 겁에 질렸다", "꽤 자주 그랬다" to 3, "가끔 그랬다" to 2, "별로 그렇지 않았다" to 1, "전혀 그렇지 않았다" to 0),
        q(
            "해야 할 일들이 감당하기 벅찼다",
            "대부분 전혀 감당하지 못했다" to 3,
            "가끔 평소만큼 감당하지 못했다" to 2,
            "대부분 꽤 잘 감당했다" to 1,
            "평소처럼 잘 감당했다" to 0,
        ),
        q("너무 불행하다고 느껴 잠들기 어려웠다", "대부분 그랬다" to 3, "가끔 그랬다" to 2, "별로 그렇지 않았다" to 1, "전혀 그렇지 않았다" to 0),
        q("슬프거나 비참하다고 느꼈다", "대부분 그랬다" to 3, "꽤 자주 그랬다" to 2, "별로 그렇지 않았다" to 1, "전혀 그렇지 않았다" to 0),
        q("너무 불행하다고 느껴 울었다", "대부분 그랬다" to 3, "꽤 자주 그랬다" to 2, "가끔 그랬다" to 1, "전혀 그렇지 않았다" to 0),
        q("나 자신을 해치고 싶다는 생각이 들었다", "꽤 자주 그랬다" to 3, "가끔 그랬다" to 2, "거의 없었다" to 1, "전혀 없었다" to 0),
    )
}
