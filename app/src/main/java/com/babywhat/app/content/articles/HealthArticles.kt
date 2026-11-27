package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 건강·응급 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun healthArticles(): List<GuideArticle> = listOf(
    fever(),
    emergencySigns(),
    chokingFirstAid(),
    vaccinationGuide(),
    checkups(),
    jaundice(),
    newbornNormal(),
)

private fun fever() = GuideArticle(
    id = "fever",
    category = GuideCategory.HEALTH,
    title = "아기가 열이 날 때",
    summary = "생후 3개월 미만 아기가 38.0℃ 이상이면 바로 진료를 받아야 해요. 그 뒤로는 숫자보다 아기의 상태가 더 중요해요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "열 재는 법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "대체로 38.0℃ 이상이면 열이 있다고 봐요.",
                        "가장 정확한 건 항문 체온이에요. 특히 생후 3개월 미만은 항문 체온이 권장돼요.",
                        "귀 체온계는 생후 6개월 이후에 더 정확해요. 귀를 살짝 뒤로 당겨 재요.",
                        "이마 체온계는 편하지만 주변 온도에 영향을 받아요. 결과가 애매하면 다른 방법으로 다시 재요.",
                        "겨드랑이 체온은 실제보다 낮게 나와요. 37.5℃ 이상이면 다른 방법으로 다시 확인해요.",
                        "목욕 직후, 두껍게 싸매 있을 때, 막 울고 난 뒤에는 15~30분 지나서 다시 재요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "월령별 기준",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "생후 3개월 미만",
                    text = "38.0℃ 이상이면 해열제를 먹이지 말고 바로 소아청소년과나 응급실로 가요. 밤이나 주말이어도 기다리지 마세요.",
                ),
                Bullets(
                    items = listOf(
                        "생후 3~6개월: 38.0℃ 이상이면 오늘 안에 소아청소년과 진료를 받아요.",
                        "생후 6개월 이상: 39℃ 이상이거나, 열이 나면서 잘 먹지 않고 처지면 진료를 받아요.",
                        "열이 오래갈 때: 2세 미만은 24시간 넘게, 2세 이상은 3일 넘게 계속되면 진료를 받아요.",
                        "40℃ 이상: 나이에 상관없이 진료를 받아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이런 모습이면 바로 응급실",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119 또는 응급실",
                    text = "숨쉬기 힘들어하거나 입술이 파랄 때, 축 처지고 깨우기 어려울 때, 경련을 할 때, 눌러도 사라지지 않는 붉은 점이나 보라색 점이 생길 때, 목이 뻣뻣해 숙이지 못할 때, 달래지지 않고 날카롭게 울 때, 소변이 거의 없을 만큼 탈수가 심할 때는 바로 119에 전화하거나 응급실로 가요.",
                ),
            ),
        ),
        GuideSection(
            heading = "집에서 돌보기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "옷을 가볍게 입히고, 방을 너무 덥지 않게 해요.",
                        "모유, 분유, 물을 자주 먹여 수분을 채워요.",
                        "열이 있어도 잘 놀고 잘 먹으면 지켜봐도 돼요. 열은 몸이 감염과 싸우는 반응이에요.",
                        "찬물이나 알코올로 몸을 닦지 않아요. 아기가 떨면 오히려 열이 오를 수 있어요.",
                        "체온과 해열제 먹인 시간을 적어 두면 진료 때 도움이 돼요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "해열제를 쓸 때",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "해열제는 아기를 편하게 해 주는 약이에요. 열이 조금 있다고 꼭 먹여야 하는 건 아니에요.",
                        "용량은 나이보다 체중에 맞춰요. 체중에 맞는 용량을 의사·약사와 확인하세요.",
                        "약에 들어 있는 계량 도구를 쓰고, 집에 있는 숟가락은 쓰지 않아요.",
                        "이부프로펜·덱시부프로펜 계열은 생후 6개월 이상에서 써요.",
                        "두 종류 해열제를 번갈아 먹이는 것은 의사가 권할 때만 해요.",
                        "아스피린은 어린이에게 먹이지 않아요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    text = "생후 3개월 미만 아기에게는 진료 없이 해열제를 먹이지 마세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
        "질병관리청 국가건강정보포털",
    ),
)

private fun emergencySigns() = GuideArticle(
    id = "emergency-signs",
    category = GuideCategory.HEALTH,
    title = "응급 신호: 119를 부를 때와 오늘 진료받을 때",
    summary = "바로 119를 부르거나 응급실로 가야 하는 신호와 오늘 안에 진료를 받으면 되는 신호를 나눠 정리했어요. 일이 생기기 전에 미리 한 번 읽어 두세요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "바로 119 또는 응급실",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "지금 바로",
                    text = "아래 중 하나라도 있으면 망설이지 말고 119에 전화하거나 응급실로 가세요.",
                ),
                Bullets(
                    items = listOf(
                        "숨쉬기 힘들어해요. 갈비뼈 사이나 목 아래가 쑥쑥 들어가고, 콧구멍이 벌렁거리고, 끙끙 앓는 소리를 내요.",
                        "입술이나 얼굴이 파랗거나 잿빛이에요.",
                        "숨을 멈추거나 반응이 없어요.",
                        "축 처져서 깨우기 어렵거나, 깨어 있어도 멍해요.",
                        "경련을 해요.",
                        "생후 3개월 미만인데 38.0℃ 이상이에요.",
                        "초록색 토를 하거나 피를 토해요.",
                        "열과 함께 눌러도 사라지지 않는 붉은 점이나 보라색 점이 생겨요.",
                        "머리를 다친 뒤 토하거나, 처지거나, 평소와 다르게 행동해요.",
                        "단추형 건전지, 자석, 약, 세제 등을 삼켰어요.",
                        "입술이나 얼굴이 붓고 숨쉬기 힘든 알레르기 반응이 있어요.",
                        "8시간 넘게 소변이 없고 축 처져 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "119에 전화할 때",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "'아기가 숨을 안 쉬어요'처럼 지금 상황을 먼저 말해요.",
                        "주소, 아기 개월 수, 증상이 시작된 시간을 말해요.",
                        "전화를 끊지 말고 상담원 안내에 따라요. 스피커폰으로 하면 응급처치를 하면서 통화할 수 있어요.",
                        "삼킨 물건이나 약이 있으면 포장째 챙겨 가요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "오늘 안에 진료",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "오늘 소아청소년과 진료",
                    text = "아래와 같은 모습은 응급은 아니어도 오늘 안에 진료를 받는 것이 좋아요.",
                ),
                Bullets(
                    items = listOf(
                        "생후 3~6개월인데 38.0℃ 이상이에요.",
                        "생후 6개월 이상인데 39℃ 이상이거나, 열이 2세 미만은 24시간, 2세 이상은 3일 넘게 계속돼요.",
                        "평소의 절반도 안 먹거나 소변이 눈에 띄게 줄었어요.",
                        "토나 설사를 반복해요.",
                        "귀를 잡아당기며 보채거나 귀에서 진물이 나요.",
                        "황달이 점점 심해지거나 2주 넘게 계속돼요.",
                        "대변이 흰색이나 회색이에요.",
                        "배꼽 주변이 붉게 붓고 고름이나 냄새가 나요.",
                        "평소와 다르게 계속 보채고, 부모가 보기에 뭔가 이상해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "미리 준비해 두기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "가까운 응급실과 야간·휴일에 진료하는 소아청소년과(달빛어린이병원 등)를 미리 알아 두세요.",
                        "응급의료포털(E-GEN)이나 119에서 지금 문을 연 병원과 약국을 찾을 수 있어요.",
                        "진료받으러 갈 때는 아기수첩(모자보건수첩), 먹는 약, 체온 기록을 챙겨요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "부모의 직감도 중요한 신호예요. 뭔가 이상하다고 느껴지면 망설이지 말고 진료를 받으세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "중앙응급의료센터 응급의료포털(E-GEN)",
        "보건복지부 달빛어린이병원",
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun chokingFirstAid() = GuideArticle(
    id = "choking-first-aid",
    category = GuideCategory.HEALTH,
    title = "아기가 숨이 막혔을 때 (기도 폐쇄 응급처치)",
    summary = "아기가 소리를 내지 못하고 숨을 못 쉬면 바로 119에 전화하고 등 두드리기와 가슴 밀어내기를 해야 해요. 위급할 때 떠올릴 수 있게 순서를 미리 익혀 두세요.",
    minAgeDays = 120,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "구역질과 질식 구별하기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "구역질·사레: 켁켁거리고 기침하고 울 수 있어요. 스스로 뱉어 내려는 반응이니 옆에서 지켜봐요. 이때는 등을 두드리거나 손가락을 넣지 않아요.",
                        "질식: 기침과 울음소리가 없거나 아주 약하고, 숨을 못 쉬며, 얼굴이 파래지거나 창백해져요. 바로 응급처치가 필요해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119",
                    text = "질식이 의심되면 바로 119에 전화하세요. 옆에 다른 사람이 있으면 전화를 부탁하고 곧바로 응급처치를 시작해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "돌 전 아기: 등 두드리기 5번, 가슴 밀어내기 5번",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "아기를 한쪽 팔뚝 위에 엎드리게 하고, 손으로 턱을 받쳐 머리가 가슴보다 낮게 해요. 팔뚝은 허벅지에 기대요.",
                        "다른 손바닥 아랫부분으로 양쪽 날개뼈 사이를 세게 5번 두드려요.",
                        "머리를 받친 채 아기를 뒤집어 반대 팔에 눕히고, 머리를 가슴보다 낮게 해요.",
                        "양쪽 젖꼭지를 이은 선 바로 아래, 가슴 한가운데를 두 손가락으로 가슴 두께의 3분의 1(약 4cm) 깊이까지 5번 빠르게 눌러요.",
                        "이물질이 나오거나 아기가 울고 숨을 쉴 때까지 등 두드리기 5번과 가슴 밀어내기 5번을 반복해요.",
                        "입안에 이물질이 보일 때만 꺼내요. 보이지 않는데 손가락을 넣어 휘젓지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "돌 이후 아이: 배 밀어 올리기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "아이 뒤에서 무릎을 꿇거나 서서 양팔로 아이 허리를 감싸요.",
                        "한 손 주먹을 배꼽과 명치 사이에 대고 다른 손으로 감싸 쥐어요.",
                        "안쪽 위로 빠르게 밀어 올려요. 이물질이 나오거나 아이가 의식을 잃을 때까지 반복해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "의식을 잃으면",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "단단하고 평평한 바닥에 등을 대고 눕혀요.",
                        "119 상담원의 안내에 따라 심폐소생술을 시작해요.",
                        "가슴 압박을 하다가 입안에 이물질이 보이면 꺼내요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "보건소, 소방서, 대한적십자사 등에서 영아 심폐소생술 교육을 받을 수 있어요. 한 번 배워 두면 위급할 때 몸이 기억해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "예방이 최선이에요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "휴지심 구멍을 통과할 만큼 작은 물건은 아기 손이 닿지 않는 곳에 둬요.",
                        "단추형 건전지, 자석, 동전, 풍선 조각은 특히 위험해요.",
                        "포도와 방울토마토는 4등분하고, 떡, 통견과류, 사탕, 젤리는 피해요.",
                        "음식은 꼭 앉혀서, 어른이 지켜보는 곳에서 먹여요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    text = "단추형 건전지나 자석을 삼켰거나 그런 것 같으면 증상이 없어도 바로 응급실로 가요. 몇 시간 만에 식도나 장이 크게 다칠 수 있어요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "대한심폐소생협회 한국 심폐소생술 가이드라인",
        "미국심장협회(AHA) 소아 응급처치 지침",
        "미국소아과학회(AAP) HealthyChildren.org",
    ),
)

private fun vaccinationGuide() = GuideArticle(
    id = "vaccination-guide",
    category = GuideCategory.HEALTH,
    title = "예방접종 기초와 접종 후 돌보기",
    summary = "국가예방접종은 보건소와 지정 의료기관에서 무료로 맞을 수 있어요. 접종 전후에 챙길 것과, 흔한 반응과 진료가 필요한 반응을 구별하는 법을 알려 드려요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "국가예방접종은 이렇게 해요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "질병관리청이 정한 표준 일정에 따라 어린이 필수 예방접종을 무료로 맞을 수 있어요.",
                        "가까운 보건소나 지정 의료기관(위탁의료기관)에서 맞아요. 접종 기관과 우리 아이 접종 기록은 질병관리청 예방접종도우미 누리집이나 앱에서 확인해요.",
                        "생후 2·4·6개월 접종은 보통 혼합백신(DTaP-IPV/Hib 5가, 또는 B형간염까지 든 6가)으로 맞아 주사 횟수를 줄여요.",
                        "6가 혼합백신을 맞을 계획이면 생후 1개월 B형간염 2차를 따로 맞지 않아요. 엄마가 B형간염 보유자인 아기는 6가 대신 기존 일정대로 맞으니 의료진과 미리 상의해요.",
                        "로타바이러스는 먹는 백신이에요. 1차를 생후 15주 0일 전에 시작해야 하니 2개월 접종 때 놓치지 마세요.",
                        "여러 백신을 같은 날 맞아도 괜찮아요.",
                        "일정이 늦어졌어도 처음부터 다시 맞을 필요는 없어요. 의사와 남은 일정을 정해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "접종 전에 챙길 것",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "전날 목욕을 시키고, 깨끗한 옷을 입혀 데려가요.",
                        "집에서 체온을 재서 열이 없는지 확인해요.",
                        "아기수첩(모자보건수첩)을 챙겨요.",
                        "아기 상태를 가장 잘 아는 보호자가 데려가요.",
                        "지난 접종 후 심한 반응이 있었거나 알레르기가 있으면 꼭 말해요.",
                        "허벅지에 맞기 쉽도록 벗기기 편한 옷을 입혀요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "주사를 맞을 때 꼭 안아 주거나 젖을 물리면 아기가 덜 아파해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "접종 후 돌보기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "접종 후 20~30분은 접종 기관에 머물며 아기 상태를 지켜봐요.",
                        "집에 와서도 적어도 3시간은 주의 깊게 살펴요.",
                        "접종 당일과 다음 날은 무리한 활동을 피해요.",
                        "주사 부위가 붉거나 붓고 아파하면 찬 물수건을 대 줘요.",
                        "주사 부위는 깨끗하게 유지해요.",
                        "재울 때는 반드시 등을 대고 바로 눕혀요.",
                        "적어도 3일 동안은 특별히 관심을 갖고 지켜봐요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "흔하고 가벼운 반응",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "주사 부위가 붉어지거나 붓고 아파요.",
                        "미열이 나거나 평소보다 보채고, 잠이 많아지거나 덜 먹어요. 보통 1~2일이면 좋아져요.",
                        "결핵(BCG): 2~4주 뒤 접종 부위가 붉게 부풀거나 작은 고름이 생겼다가 몇 달에 걸쳐 저절로 아물어요. 짜거나 연고를 바르지 말고 깨끗하게만 둬요.",
                        "MMR: 접종 1~2주 뒤 열이나 가벼운 발진이 생길 수 있어요.",
                        "로타바이러스: 가벼운 설사나 구토가 있을 수 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요한 반응",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119 또는 응급실",
                    text = "얼굴이나 입술이 붓거나 숨쉬기 힘들 때, 온몸에 두드러기가 나고 축 처질 때, 경련을 할 때는 바로 119에 전화하세요. 생후 3개월 미만 아기가 38.0℃ 이상이면 접종 뒤라도 바로 진료를 받고, 밤이면 응급실로 가요.",
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "로타바이러스 접종 뒤 장중첩증 신호",
                    text = "접종 뒤(특히 첫 접종 후 1주 안) 아기가 몇 분 간격으로 자지러지게 울며 다리를 배로 끌어당기거나, 반복해서 토하거나, 피 섞인 변을 보면 바로 응급실로 가요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "40℃ 이상의 고열, 3시간 넘게 달래지지 않는 울음, 점점 넓게 붓고 뜨거워지는 주사 부위, 2일 넘게 계속되는 열이 있으면 진료를 받아요. 해열제는 쓰기 전에 의사·약사와 상의해요.",
                ),
                Paragraph(
                    text = "접종 후 이상반응은 예방접종도우미 누리집에서 신고할 수 있어요. 예방접종으로 생긴 피해에는 국가 보상 제도가 있어요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "질병관리청 예방접종도우미",
        "질병관리청 국가예방접종 사업관리지침",
        "미국소아과학회(AAP) HealthyChildren.org",
    ),
)

private fun checkups() = GuideArticle(
    id = "checkups",
    category = GuideCategory.HEALTH,
    title = "영유아건강검진 일정과 내용",
    summary = "영유아건강검진은 생후 14일부터 71개월까지 8번, 구강검진은 4번 무료로 받을 수 있어요. 기간이 지나면 해당 차수는 받을 수 없으니 미리 예약하세요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "검진 시기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "1차: 생후 14~35일",
                        "2차: 생후 4~6개월",
                        "3차: 생후 9~12개월",
                        "4차: 생후 18~24개월",
                        "5차: 생후 30~36개월",
                        "6차: 생후 42~48개월",
                        "7차: 생후 54~60개월",
                        "8차: 생후 66~71개월",
                    ),
                ),
                Paragraph(
                    text = "정확한 기간은 생년월일로 정해지고, 제도가 바뀔 수도 있어요. 국민건강보험공단 안내문이나 앱에서 우리 아이 기간을 꼭 확인하세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "구강검진 시기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "1차: 생후 18~29개월",
                        "2차: 생후 30~41개월",
                        "3차: 생후 42~53개월",
                        "4차: 생후 54~65개월",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "무엇을 하나요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "문진과 진찰: 생활 습관, 보고 듣는 것에 대한 질문, 온몸 진찰",
                        "신체 계측: 키, 몸무게, 머리둘레 (5차부터 체질량지수도)",
                        "발달 평가: 3차(9~12개월)부터 한국 영유아 발달선별검사(K-DST)를 해요.",
                        "건강 교육: 월령에 맞춰 안전사고 예방, 영양, 수면, 전자미디어, 대소변 가리기 등을 상담해요.",
                        "자라면서 시력검사 같은 항목이 더해져요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "검진 준비",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "검진 기간이 시작되면 가까운 검진기관(소아청소년과 등)에 일찍 예약해요.",
                        "문진표와 발달선별검사지는 건강iN 누리집이나 The건강보험 앱에서 미리 작성할 수 있어요.",
                        "아기수첩(모자보건수첩)을 챙기고, 궁금한 점을 메모해 가요.",
                        "결과표는 나중에 다시 볼 수 있게 잘 보관해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "기간 안에 받으면 본인 부담 비용이 없어요. 기간이 지나면 그 차수는 받을 수 없고 기간 연장도 안 돼요.",
                ),
            ),
        ),
        GuideSection(
            heading = "'심화평가 권고'가 나오면",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "발달이 늦다고 확정된 게 아니라, 더 자세히 살펴보자는 뜻이에요.",
                        "소아청소년과, 소아정신건강의학과, 재활의학과 등에서 정밀 평가를 받아요.",
                        "조건에 따라 발달 정밀검사비를 지원받을 수 있으니 보건소에 물어보세요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    text = "검진 때까지 기다리지 않아도 돼요. 할 줄 알던 것을 못 하게 되거나 발달이 걱정되면 언제든 진료를 받으세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "국민건강보험공단 영유아건강검진",
        "질병관리청 국가건강정보포털",
        "보건복지부",
    ),
)

private fun jaundice() = GuideArticle(
    id = "jaundice",
    category = GuideCategory.HEALTH,
    title = "신생아 황달",
    summary = "신생아 황달은 흔하고 대부분 1~2주 안에 저절로 좋아져요. 하지만 생후 24시간 안에 나타나거나, 배와 다리까지 노래지거나, 2주 넘게 계속되면 진료가 필요해요.",
    minAgeDays = 0,
    maxAgeDays = 60,
    sections = listOf(
        GuideSection(
            heading = "왜 생기나요",
            blocks = listOf(
                Paragraph(
                    text = "빌리루빈이라는 노란 색소를 아기 간이 아직 잘 처리하지 못해 피부와 눈 흰자가 노랗게 보여요. 신생아 절반 이상이 겪는 흔한 일이에요.",
                ),
                Bullets(
                    items = listOf(
                        "보통 생후 2~3일에 나타나 3~5일쯤 가장 심하고, 1~2주 안에 옅어져요.",
                        "모유 수유 아기는 몇 주 더 이어지기도 해요. 그래도 2주가 넘으면 진료로 확인해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "집에서 확인하는 법",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "밝은 자연광 아래에서 봐요.",
                        "이마나 코, 가슴을 손가락으로 살짝 눌렀다 떼요.",
                        "눌렀던 자리가 하얗지 않고 노랗게 보이면 황달이 있는 거예요.",
                        "황달은 얼굴에서 시작해 가슴, 배, 다리 순서로 내려가요. 어디까지 노란지 확인해요.",
                        "눈 흰자와 잇몸 색도 함께 봐요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "돌보는 방법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "자주 먹여요. 모유는 하루 8~12번 이상 먹이면 빌리루빈이 대변으로 잘 빠져나가요.",
                        "의사 지시 없이 모유를 끊거나, 물이나 보리차를 먹이지 않아요.",
                        "햇볕을 직접 쬐게 하는 것은 권장되지 않아요. 치료가 필요하면 병원에서 광선요법을 해요.",
                        "퇴원 후 황달 확인 진료를 안내받았다면 날짜에 맞춰 꼭 가요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요할 때",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "바로 소아청소년과 진료",
                    text = "생후 24시간 안에 노래졌을 때, 배나 다리까지 노래질 때, 점점 더 노래질 때, 잘 먹지 않거나 평소보다 많이 졸려할 때, 2주(이른둥이는 3주) 넘게 계속될 때, 흰색·회색 변이나 진한 갈색 소변을 볼 때는 진료를 받아요.",
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "황달이 있는 아기가 깨우기 힘들 만큼 처지거나, 젖을 빨지 못하거나, 날카롭게 울거나, 목과 몸을 뒤로 활처럼 젖히면 바로 응급실로 가요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
        "질병관리청 국가건강정보포털",
    ),
)

private fun newbornNormal() = GuideArticle(
    id = "newborn-normal",
    category = GuideCategory.HEALTH,
    title = "신생아에게 흔한, 괜찮은 모습들",
    summary = "처음 보면 깜짝 놀라지만 대부분 정상인 신생아의 모습들이 있어요. 미리 알아 두면 불안이 줄고, 정말 진료가 필요한 신호도 더 잘 보여요.",
    minAgeDays = 0,
    maxAgeDays = 60,
    sections = listOf(
        GuideSection(
            heading = "숨과 몸짓",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "숨이 빨라졌다 느려졌다 하고, 5~10초 정도 잠깐 멈추기도 해요. 이것을 주기성 호흡이라고 해요.",
                        "딸꾹질, 재채기, 코에서 그르렁거리는 소리가 자주 나요.",
                        "큰 소리나 갑작스러운 움직임에 팔을 쫙 벌렸다 오므려요(모로 반사).",
                        "턱이나 팔다리가 살짝 떨리기도 해요. 부드럽게 잡았을 때 멈추면 대개 괜찮아요.",
                        "자면서 끙끙거리고 꿈틀대는 소리를 많이 내요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "피부",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "손발이 파르스름해 보일 수 있어요. 몸통과 입술이 분홍빛이면 괜찮아요.",
                        "엉덩이나 등의 푸른 반점(몽고반점)은 몇 년에 걸쳐 옅어져요.",
                        "눈꺼풀, 이마, 목덜미의 분홍빛 반점(연어반)은 흔하고 대부분 옅어져요.",
                        "코 주변의 하얀 좁쌀(비립종)이나 신생아 여드름은 저절로 없어져요. 짜지 않아요.",
                        "생후 며칠 동안 붉은 바탕에 노란 점이 있는 발진이 생겼다 사라지기도 해요.",
                        "머리에 생기는 노란 비듬 같은 딱지(지루성 피부염)는 목욕 때 부드럽게 씻어 내요.",
                        "피부 껍질이 벗겨지는 것도 흔해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "눈, 몸, 그 밖에",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "눈이 가끔 가운데로 몰리거나 따로 노는 것처럼 보이는 건 생후 몇 달 동안 흔해요. 4~6개월이 지나도 계속되면 진료 때 알려요.",
                        "눈물길이 막혀 한쪽 눈에 눈곱이 자주 끼기도 해요. 깨끗한 거즈로 눈 안쪽에서 바깥쪽으로 닦아요.",
                        "엄마 호르몬 때문에 아기 가슴이 살짝 붓거나 멍울이 만져질 수 있어요. 짜지 않아요.",
                        "생후 며칠 동안 출생 체중의 7~10%까지 줄었다가 10~14일쯤 되찾아요.",
                        "정수리의 말랑한 곳(대천문)은 부드럽게 만져도 괜찮아요. 보통 돌과 두 돌 사이에 닫혀요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이건 진료가 필요해요",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119",
                    text = "숨을 20초 넘게 멈추거나, 입술이나 얼굴이 파래지거나, 숨쉬기 힘들어하면 바로 119에 전화하세요. 잡아도 멈추지 않는 반복적인 떨림이나 눈이 한쪽으로 쏠리는 움직임은 경련일 수 있으니 이때도 바로 119예요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "피부와 눈 흰자가 점점 노래질 때, 눈곱이 노랗고 눈이 빨갛게 부을 때, 발진에 물집이나 고름이 생길 때는 소아청소년과 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)
