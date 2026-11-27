package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph

/** 부모 마음 돌보기 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun parentArticles(): List<GuideArticle> = listOf(
    postpartumMentalHealth(),
    teamworkRest(),
)

private fun postpartumMentalHealth() = GuideArticle(
    id = "postpartum-mental-health",
    category = GuideCategory.PARENT,
    title = "산후우울과 부모의 마음 건강",
    summary = "출산 후 기분이 오르내리는 건 흔하지만, 2주 넘게 우울하고 힘들다면 산후우울증일 수 있어요. 엄마뿐 아니라 아빠와 배우자도 겪을 수 있고, 도움을 받으면 좋아져요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "베이비 블루스",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "출산한 엄마의 절반 이상이 겪을 만큼 흔해요.",
                        "출산 후 2~3일쯤 시작해 이유 없이 눈물이 나고, 기분이 오르내리고, 불안해요.",
                        "보통 2주 안에 저절로 좋아져요. 잠, 식사, 주변의 도움이 큰 힘이 돼요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "산후우울증",
            blocks = listOf(
                Paragraph(
                    text = "출산한 엄마 7명 중 1명 정도가 겪는 흔한 병이에요. 임신 중이나 출산 후 1년 안 언제든 시작될 수 있고, 아래 같은 모습이 2주 넘게 이어져요.",
                ),
                Bullets(
                    items = listOf(
                        "대부분의 시간 우울하고 공허하거나, 즐겁던 일에 흥미가 없어요.",
                        "아기가 자는데도 잠들지 못하거나, 식욕이 크게 변해요.",
                        "내가 나쁜 부모 같고, 죄책감과 무력감이 커요.",
                        "아기에게 정이 가지 않거나, 아기를 돌보는 게 두려워요.",
                        "불안과 걱정이 멈추지 않고, 원치 않는 무서운 생각이 자꾸 떠올라요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "산후우울증은 의지가 약하거나 사랑이 부족해서 생기는 게 아니에요. 치료하면 좋아지는 병이에요.",
                ),
            ),
        ),
        GuideSection(
            heading = "아빠와 배우자도 겪어요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아빠나 배우자도 산후우울을 겪을 수 있어요. 대략 10명 중 1명 정도로 알려져 있어요.",
                        "짜증과 분노, 일이나 술에 빠지기, 대화를 피하기처럼 우울이 다르게 보이기도 해요.",
                        "한 사람이 힘들면 다른 사람도 지치기 쉬워요. 서로의 마음 상태를 자주 물어봐 주세요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "도움받을 곳",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "자살예방상담전화 109 (24시간)",
                        "정신건강위기상담전화 1577-0199 (24시간)",
                        "가까운 보건소, 정신건강복지센터: 우울 선별검사와 상담을 받을 수 있어요.",
                        "산부인과, 정신건강의학과 진료",
                        "모유 수유 중에도 받을 수 있는 치료가 있어요. 의사와 상의하세요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "전문가와 상담해요",
                    text = "우울한 기분이 2주 넘게 이어지거나 일상생활이 어렵다면 정신건강의학과나 보건소, 정신건강복지센터에 상담하세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "지금 위험하다면",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119",
                    text = "나 자신이나 아기를 해칠 것 같은 생각이 들 때, 현실이 아닌 것이 보이거나 들릴 때, 며칠째 거의 못 자고 혼란스러울 때는 아기를 아기 침대처럼 안전한 곳에 두고 바로 119에 전화하거나 응급실로 가세요. 109에 전화해도 돼요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "보건복지부",
        "국립정신건강센터 국가정신건강정보포털",
        "세계보건기구(WHO)",
        "미국소아과학회(AAP) HealthyChildren.org",
    ),
)

private fun teamworkRest() = GuideArticle(
    id = "teamwork-rest",
    category = GuideCategory.PARENT,
    title = "함께 돌보고, 함께 쉬기",
    summary = "신생아 돌봄은 혼자 하기엔 너무 큰 일이에요. 밤 시간을 나누고, 도움을 구체적으로 받고, 부모의 잠을 지키는 방법을 정리했어요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "밤 시간 나누기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "밤을 두 구간으로 나눠 교대해요. 예를 들면 밤 9시~새벽 2시, 새벽 2시~아침 7시처럼요.",
                        "쉬는 사람은 다른 방에서 귀마개를 하고 푹 자요. 4~5시간을 이어서 자는 것만으로도 큰 차이가 있어요.",
                        "모유 수유 중이라면 배우자가 기저귀 갈기, 트림, 다시 재우기를 맡아요. 유축한 젖이나 분유로 한 번의 수유를 대신할 수도 있어요.",
                        "주말에는 번갈아 늦잠 자는 날을 정해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "도움은 구체적으로 받아요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "'도울 일 있으면 말해'라는 사람에게 할 일을 콕 집어 부탁해요. 반찬, 빨래, 장보기, 아기 보는 동안 샤워나 낮잠처럼요.",
                        "할 일 목록을 냉장고에 붙여 두면 누구든 바로 도울 수 있어요.",
                        "산모·신생아 건강관리 지원(산후도우미), 아이돌봄서비스, 육아종합지원센터 같은 제도를 보건소, 주민센터, 복지로에서 알아보세요.",
                        "집안일은 기준을 낮춰도 괜찮아요. 잠과 식사가 먼저예요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "부모의 잠과 몸 챙기기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아기가 낮잠 잘 때 하루 한 번은 같이 자요.",
                        "물을 자주 마시고, 한 손으로 먹을 수 있는 간식을 준비해 둬요.",
                        "하루 10분이라도 햇볕을 쬐며 걸어요.",
                        "너무 졸릴 때는 운전하지 않아요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    title = "졸릴 때 지킬 안전 수칙",
                    text = "밤중 수유 중 졸음이 쏟아지면 소파나 안락의자에 앉지 말고 아기를 아기 침대에 눕혀요. 어른 침대에서 수유하다 잠들 수 있다면 주변의 베개와 이불을 미리 치우고, 깨면 바로 아기를 아기 침대로 옮겨요.",
                ),
            ),
        ),
        GuideSection(
            heading = "팀으로 대화하기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "하루 5분이라도 '오늘 어땠어?' 하고 서로 물어요.",
                        "누가 더 힘든지 따지기보다, 지금 무엇이 필요한지 말해요.",
                        "작은 일에도 고맙다고 말해요.",
                        "서운한 일은 아기가 잘 때, 둘 다 덜 지쳤을 때 이야기해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "한 사람이 계속 지쳐 보이거나 우울해 보이면 '산후우울과 부모의 마음 건강' 글을 함께 읽어 보세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국소아과학회 안전한 수면 권고(2022)",
        "보건복지부",
    ),
)
