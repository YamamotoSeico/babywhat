package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 수면 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun sleepArticles(): List<GuideArticle> = listOf(
    safeSleep(),
    sleepCuesWakeWindows(),
    sleepByAge(),
)

private fun safeSleep() = GuideArticle(
    id = "safe-sleep",
    category = GuideCategory.SLEEP,
    title = "안전한 잠자리 (영아돌연사 예방)",
    summary = "등을 대고, 단단하고 평평한 곳에, 아무것도 없이 재우는 것이 영아돌연사증후군(SIDS)을 줄이는 가장 중요한 습관이에요. 낮잠도 밤잠도 똑같이 지켜요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "잘 때마다 지키는 기본",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "등을 대고 눕혀요. 낮잠과 밤잠 모두, 돌까지 매번 똑바로 눕혀 재워요.",
                        "단단하고 평평한 매트리스에 몸에 꼭 맞는 시트만 씌워요. 기울어진 곳이나 푹신한 이불 위는 안 돼요.",
                        "잠자리에는 아무것도 두지 않아요. 베개, 이불, 범퍼, 인형, 수유쿠션, 자세 고정 쿠션을 모두 빼요.",
                        "같은 방, 다른 잠자리: 적어도 생후 6개월까지는 부모 방에 아기 침대를 따로 두고 재워요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "피해야 할 곳과 물건",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "소파나 안락의자에서 아기를 안고 잠드는 것은 특히 위험해요. 졸리면 아기를 먼저 아기 침대에 눕혀요.",
                        "카시트, 유모차, 바운서, 흔들침대에서 잠들었다면 가능한 한 빨리 평평한 잠자리로 옮겨요.",
                        "짱구베개, 좁쌀베개 같은 아기 베개와 무게를 더한 속싸개·수면조끼는 쓰지 않아요.",
                        "바닥에 재운다면 단단한 매트를 쓰고, 어른 이불과 베개에서 떨어뜨려요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "덥지 않게, 연기 없이",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "어른이 편한 옷차림에 한 겹 정도만 더 입히고, 이불 대신 수면조끼(슬리핑백)를 써요.",
                        "잘 때는 모자를 씌우지 않고, 얼굴과 머리를 덮지 않아요.",
                        "목 뒤나 가슴에 땀이 나면 너무 더운 거예요.",
                        "임신 중에도, 출산 후에도 아기 주변에서는 담배를 피우지 않아요. 옷에 밴 담배 성분도 아기에게 해로워요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "속싸개와 뒤집기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "속싸개는 신생아를 진정시키는 데 도움이 되지만, 아기가 뒤집으려는 모습을 보이면 바로 그만해요(보통 생후 2~4개월).",
                        "속싸개를 했든 안 했든 항상 등을 대고 눕혀요.",
                        "아기가 스스로 앞뒤로 자유롭게 뒤집게 되면, 처음엔 등을 대고 눕히되 자다가 뒤집은 자세는 그대로 둬도 괜찮아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "위험을 더 줄이는 습관",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "모유 수유는 영아돌연사 위험을 낮춰요.",
                        "잘 때 공갈젖꼭지를 물려 보세요. 잠든 뒤 빠지면 다시 물리지 않아도 돼요. 모유 수유 아기는 수유가 자리 잡은 뒤(보통 생후 3~4주) 시작해요.",
                        "예방접종을 제때 맞혀요.",
                        "깨어 있을 때 어른이 지켜보는 엎드려 놀기(터미타임)를 매일 해요.",
                        "아기 모니터나 호흡 감지 기기가 영아돌연사를 막아 주지는 않아요. 기본 수칙이 먼저예요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119",
                    text = "아기가 숨을 쉬지 않거나 입술이 파랗고 반응이 없으면 즉시 119에 전화하고, 상담원 안내에 따라 심폐소생술을 시작하세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) 안전한 수면 권고(2022)",
        "미국 국립보건원(NIH) Safe to Sleep 캠페인",
        "대한소아청소년과학회",
    ),
)

private fun sleepCuesWakeWindows() = GuideArticle(
    id = "sleep-cues-wake-windows",
    category = GuideCategory.SLEEP,
    title = "졸림 신호와 깨어 있는 시간",
    summary = "아기가 너무 피곤해지기 전에 재우면 더 쉽게 잠들어요. 졸림 신호와 월령별로 깨어 있기 알맞은 시간을 알아봐요.",
    minAgeDays = 0,
    maxAgeDays = 730,
    sections = listOf(
        GuideSection(
            heading = "졸림 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "하품을 해요.",
                        "눈을 비비거나 귀를 만져요.",
                        "멍하게 한곳을 바라보거나 눈을 피해요.",
                        "움직임이 줄고 조용해지거나, 칭얼거리기 시작해요.",
                        "눈가가 붉어져요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "너무 피곤하다는 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "크게 울며 보채고 잘 달래지지 않아요.",
                        "등을 활처럼 젖히고 몸을 버둥거려요.",
                        "오히려 흥분해서 눈이 말똥말똥해져요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "졸림 신호가 보이면 10~20분 안에 재울 준비를 해요. 너무 피곤해지면 오히려 잠들기 어려워요.",
                ),
            ),
        ),
        GuideSection(
            heading = "월령별 깨어 있는 시간 (참고 범위)",
            blocks = listOf(
                Paragraph(
                    text = "한 번 깬 뒤 다시 잠들 때까지의 시간이에요. 공식 기준이 아니라 흔히 쓰는 대략적인 범위이니, 시계보다 아기 신호를 먼저 보세요.",
                ),
                Bullets(
                    items = listOf(
                        "0~1개월: 35분~1시간",
                        "1~2개월: 1시간~1시간 30분",
                        "3~4개월: 1시간 15분~2시간",
                        "5~6개월: 2시간~2시간 30분",
                        "7~8개월: 2시간 30분~3시간",
                        "9~12개월: 3~4시간",
                        "12~18개월: 3~5시간 (낮잠이 한 번으로 줄면 5시간 안팎)",
                        "18~24개월: 5~6시간",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "잠들기 쉽게 만드는 법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "자기 전 순서를 매일 비슷하게 해요. 예를 들면 목욕, 수유, 그림책, 자장가 순서예요.",
                        "낮에는 밝고 활기차게, 밤에는 어둡고 조용하게 돌봐 낮과 밤을 익히게 해요.",
                        "생후 3~4개월쯤부터는 졸려하지만 깨어 있을 때 눕혀 보는 연습을 해요.",
                        "밤중 수유와 기저귀 갈기는 불을 낮추고 말을 아껴 조용히 해요.",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun sleepByAge() = GuideArticle(
    id = "sleep-by-age",
    category = GuideCategory.SLEEP,
    title = "월령별 수면 시간과 낮잠",
    summary = "아기에게 필요한 잠은 월령에 따라 달라요. 하루 총 수면 시간과 낮잠 횟수의 대략적인 흐름을 알아 두면 하루 계획이 쉬워져요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "하루 총 수면 시간 (낮잠 포함)",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "0~3개월: 14~17시간 정도. 낮밤 구분 없이 2~4시간마다 깨서 먹어요.",
                        "4~12개월: 12~16시간",
                        "1~2세: 11~14시간",
                        "3~5세: 10~13시간",
                    ),
                ),
                Paragraph(
                    text = "범위 안이라면 아기마다 달라도 괜찮아요. 잘 먹고, 잘 놀고, 잘 크고 있는지가 더 중요해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "낮잠 흐름",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "0~3개월: 짧은 낮잠을 하루 여러 번 자고, 아직 일정하지 않아요.",
                        "4~6개월: 하루 3~4번으로 조금씩 자리를 잡아요.",
                        "6~9개월: 하루 2~3번",
                        "9~12개월: 보통 하루 2번",
                        "12~18개월: 2번에서 1번으로 줄어요(보통 15~18개월 무렵).",
                        "2~3세: 하루 1번이고, 점점 짧아지거나 없어지기도 해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "밤잠은 이렇게 변해요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "신생아는 밤낮을 몰라요. 생후 2~3개월쯤부터 밤잠이 조금씩 길어져요.",
                        "생후 3~4개월 무렵 잠 패턴이 바뀌면서 자주 깨는 시기가 오기도 해요. 대개 일시적이에요.",
                        "6개월이 넘어도 밤에 깨는 아기가 많아요. 정상 범위예요.",
                        "분리불안, 이앓이, 뒤집기·서기 같은 새 기술을 익힐 때는 잠깐 잠이 흐트러질 수 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "좋은 잠 습관",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "매일 비슷한 시간에 재우고 깨워요.",
                        "자기 전 30분은 화면을 끄고 조용한 활동을 해요.",
                        "잠자리는 어둡고 조용하고 덥지 않게 해요.",
                        "수면 교육은 보통 생후 4~6개월 이후에 가족에게 맞는 방법으로 고려해요. 궁금하면 소아청소년과와 상의하세요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "매일 코를 심하게 골거나 자다가 숨을 멈추는 것처럼 보일 때, 낮에도 지나치게 졸려할 때는 소아청소년과 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국수면의학회(AASM) 소아 수면 권고",
        "미국 국립수면재단(NSF)",
        "미국소아과학회(AAP) HealthyChildren.org",
    ),
)
