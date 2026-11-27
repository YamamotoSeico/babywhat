package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 울음·달래기 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun cryingArticles(): List<GuideArticle> = listOf(
    cryingChecklist(),
    soothing5s(),
    colic(),
    purpleCryingShakenBaby(),
)

private fun cryingChecklist() = GuideArticle(
    id = "crying-checklist",
    category = GuideCategory.CRYING,
    title = "울음 원인 하나씩 확인하기",
    summary = "아기가 울 때는 흔한 원인부터 차례로 확인해 보세요. 배고픔부터 안아주기까지 한 단계씩 짚다 보면 마음도 조금 차분해져요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "울음은 아기의 말이에요",
            blocks = listOf(
                Paragraph(
                    text = "아기는 울음으로 '도와줘요'라고 말해요. 생후 6주 무렵에는 하루 평균 2시간 안팎 우는 것도 흔해요. 모든 울음에 정답이 있는 건 아니니, 아래 순서대로 하나씩 확인해 보세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "차례로 확인하기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "배고픔: 마지막 수유가 언제였나요? 입을 오물거리거나 손을 빨면 먼저 먹여 보세요.",
                        "기저귀: 젖었거나 대변이 있는지, 너무 조이지 않는지 봐요.",
                        "트림: 먹은 뒤 몸을 비틀거나 등을 젖히면 세워 안고 트림을 시켜 보세요.",
                        "졸림: 하품, 눈 비비기, 멍한 눈빛이 있었다면 졸려서 우는 걸 수 있어요. 조용하고 어두운 곳으로 옮겨요.",
                        "덥거나 추움: 목 뒤나 가슴을 만져 봐요. 땀이 나면 한 겹 벗기고, 서늘하면 한 겹 더 입혀요.",
                        "아픈 곳: 체온을 재 보고, 옷 속 상표나 머리카락이 손가락·발가락을 감고 있지 않은지, 발진이나 다친 곳은 없는지 살펴요.",
                        "안아주기: 다 괜찮다면 그냥 안기고 싶은 거예요. 품에 안고 토닥이며 낮은 목소리로 말을 걸어 주세요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "그래도 계속 운다면",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "자극을 줄여요. 불을 낮추고 TV 소리를 끄고, 한 사람만 달래요.",
                        "달래는 방법 하나를 몇 분은 이어서 해 보고 바꿔요. 너무 자주 바꾸면 더 보챌 수 있어요.",
                        "'아기를 달래는 방법' 글에서 5S, 백색소음, 산책 같은 방법을 더 볼 수 있어요.",
                        "울음소리가 평소와 다르거나 아파 보이면 아래 신호를 확인해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요한 울음",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119 또는 응급실",
                    text = "생후 3개월 미만인데 38.0℃ 이상일 때, 숨쉬기 힘들어하거나 입술이 파래질 때, 축 처져 잘 깨지 않을 때, 초록색 토를 할 때는 바로 응급실로 가거나 119에 전화하세요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "오늘 진료를 받아요",
                    text = "평소와 다르게 날카롭거나 힘없는 울음이 계속될 때, 잘 먹지 않거나 토를 반복할 때, 몇 시간째 어떤 방법으로도 달래지지 않을 때는 소아청소년과 진료를 받아 보세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "부모에게도 쉼이 필요해요",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.TIP,
                    text = "아무리 해도 울음이 멈추지 않고 화가 나거나 지칠 땐, 아기를 아기 침대에 등을 대고 눕힌 뒤 잠시 자리를 떠나도 괜찮아요. 아기를 절대 흔들지 마세요.",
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

private fun soothing5s() = GuideArticle(
    id = "soothing-5s",
    category = GuideCategory.CRYING,
    title = "아기를 달래는 방법 (5S 포함)",
    summary = "엄마 배 속과 비슷한 느낌을 주는 5S와 피부 맞닿기, 백색소음, 산책까지 아기를 달래는 방법을 모았어요. 한 가지씩 차분히 시도해 보세요.",
    minAgeDays = 0,
    maxAgeDays = 180,
    sections = listOf(
        GuideSection(
            heading = "5S: 배 속 느낌 다시 만들기",
            blocks = listOf(
                Paragraph(
                    text = "배 속에서 느끼던 감각을 비슷하게 만들어 아기가 스스로 진정하도록 돕는 다섯 가지 방법이에요. 여러 가지를 함께 쓸수록 잘 통해요.",
                ),
                Steps(
                    items = listOf(
                        "속싸개(Swaddle): 팔을 감싸 깜짝 놀라는 반사를 줄여요. 다리와 엉덩이는 무릎을 굽힐 수 있게 느슨하게 둬요.",
                        "옆으로·엎드려 안기(Side/Stomach): 품에 안고 있는 동안에만 옆이나 엎드린 자세로 안아요. 재울 때는 반드시 등을 대고 눕혀요.",
                        "쉬~ 소리(Shush): 아기 귀 가까이에서 '쉬~' 소리를 길게 내요. 크게 울 땐 조금 크게, 진정되면 점점 작게 해요.",
                        "흔들어 주기(Swing): 머리와 목을 잘 받친 채 작고 리듬감 있게 살살 흔들어요. 세게 흔드는 것은 절대 안 돼요.",
                        "빨기(Suck): 젖이나 공갈젖꼭지를 물려요. 빠는 동작 자체가 아기를 진정시켜요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "속싸개 안전하게 쓰기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "가슴은 손가락 2~3개가 들어갈 만큼, 엉덩이와 다리는 개구리 다리처럼 벌어질 만큼 여유 있게 감싸요.",
                        "속싸개를 한 아기는 반드시 등을 대고 재워요.",
                        "아기가 뒤집으려는 모습을 보이면(보통 생후 2~4개월) 속싸개를 그만하고 팔이 나오는 수면조끼로 바꿔요.",
                        "천이 얼굴 가까이 올라오지 않게 하고, 너무 두껍게 감싸지 않아요.",
                        "무게를 더한 속싸개나 수면조끼는 쓰지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "그 밖에 도움이 되는 방법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "피부 맞닿기: 기저귀만 찬 아기를 어른 맨가슴에 올려 안아요. 심장 소리와 체온이 아기를 편안하게 해요. 어른이 깨어 있을 때만 해요.",
                        "백색소음: 샤워기·환풍기 같은 일정한 소리를 들려줘요. 조용한 대화 정도의 크기로, 아기 머리에서 멀리 떨어뜨려 두세요.",
                        "산책: 유모차나 아기띠로 바깥 공기를 쐬면 기분이 바뀌어요. 아기띠를 쓸 땐 아기 얼굴이 보이고 코와 입이 막히지 않게 해요.",
                        "자극 줄이기: 불을 어둡게, 소리를 작게 하고 한 사람이 천천히 달래요.",
                        "따뜻한 목욕, 자장가, 일정한 리듬으로 토닥이기도 도움이 돼요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "달래기 요령",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "배고픔, 기저귀, 열 같은 기본 원인을 먼저 확인해요.",
                        "한 방법을 최소 몇 분은 이어서 해 보고 바꿔요.",
                        "진정되기 시작하면 소리와 움직임을 천천히 줄여요.",
                        "교대할 사람이 있다면 10~15분씩 번갈아 달래요. 부모가 숨 돌릴 틈이 있어야 오래 버틸 수 있어요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "몇 시간째 어떤 방법으로도 달래지지 않거나, 열·구토·처짐이 함께 있으면 소아청소년과 진료를 받아요. 생후 3개월 미만이 38.0℃ 이상이면 바로 응급실로 가요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국소아과학회 안전한 수면 권고(2022)",
        "대한소아청소년과학회",
    ),
)

private fun colic() = GuideArticle(
    id = "colic",
    category = GuideCategory.CRYING,
    title = "영아 산통과 배앓이",
    summary = "잘 먹고 잘 크는 아기가 이유 없이 오래 우는 영아 산통은 보통 생후 2~3주에 시작해 6주 무렵 가장 심하고, 3~4개월이면 대부분 좋아져요. 아기 잘못도, 부모 잘못도 아니에요.",
    minAgeDays = 7,
    maxAgeDays = 150,
    sections = listOf(
        GuideSection(
            heading = "영아 산통이란",
            blocks = listOf(
                Paragraph(
                    text = "건강한 아기가 특별한 이유 없이 오랫동안 심하게 우는 것을 말해요. 흔히 '3의 법칙'으로 설명해요.",
                ),
                Bullets(
                    items = listOf(
                        "하루 3시간 넘게 울고",
                        "일주일에 3일 넘게",
                        "3주 넘게 이어지는 경우",
                    ),
                ),
                Paragraph(
                    text = "주로 늦은 오후나 저녁에 심해지고, 얼굴이 빨개지며 주먹을 쥐고 다리를 배 쪽으로 끌어당기기도 해요. 울면서 공기를 삼켜 방귀가 잦아지기도 해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "언제 시작하고 언제 끝나나요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "시작: 보통 생후 2~3주 무렵",
                        "가장 심한 때: 생후 6주 안팎",
                        "좋아지는 때: 대부분 생후 3~4개월이면 눈에 띄게 줄어요",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "원인은 아직 확실히 밝혀지지 않았어요. 부모가 뭘 잘못해서 생기는 게 아니에요. 끝이 있는 시기라는 걸 기억해 주세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "도움이 되는 방법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "5S(속싸개, 옆으로 안기, 쉬~ 소리, 살살 흔들기, 빨기)를 함께 써 보세요.",
                        "안고 걷기, 아기띠, 유모차 산책처럼 일정한 움직임을 줘요.",
                        "백색소음과 어두운 조명으로 자극을 줄여요.",
                        "수유 중간중간 트림을 시키고, 젖병 꼭지 구멍이 아기에게 맞는지 확인해요.",
                        "깨어 있을 때 배를 시계 방향으로 부드럽게 문지르거나 다리를 자전거 타듯 움직여 줘요.",
                        "분유를 바꾸거나 엄마 식단에서 유제품을 빼는 것은 의사와 상의한 뒤에 해요.",
                        "가스 제거제나 유산균은 효과에 대한 근거가 엇갈려요. 쓰기 전에 의사·약사와 상의해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "부모가 버티는 법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "울음이 많은 저녁 시간에 교대할 사람을 미리 정해 두세요.",
                        "너무 힘들면 아기를 아기 침대에 등을 대고 눕힌 뒤 몇 분간 다른 방에서 숨을 고르세요.",
                        "아무리 지쳐도 아기를 절대 흔들지 마세요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요할 때",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "생후 3개월 미만인데 38.0℃ 이상일 때, 초록색 토를 할 때, 숨쉬기 힘들어할 때, 축 처지거나 깨우기 어려울 때는 바로 응급실로 가거나 119에 전화하세요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "소아청소년과 진료",
                    text = "처음으로 오래 우는 일이 생겼을 때, 구토·설사·혈변이 있을 때, 잘 먹지 않거나 체중이 잘 늘지 않을 때, 울음소리가 약하거나 날카로울 때, 생후 4~5개월이 지나도 계속될 때는 진료를 받아요. 부모가 너무 지쳐 버티기 힘들 때도 망설이지 말고 의사와 이야기하세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun purpleCryingShakenBaby() = GuideArticle(
    id = "purple-crying-shaken-baby",
    category = GuideCategory.CRYING,
    title = "울음이 멈추지 않을 때 (흔들린 아이 증후군 예방)",
    summary = "아무리 달래도 울음이 멈추지 않는 시기는 정상이고, 끝이 있어요. 화가 날 땐 아기를 절대 흔들지 말고, 아기 침대에 안전하게 눕힌 뒤 잠시 떨어지세요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "많이 우는 시기는 정상이에요",
            blocks = listOf(
                Paragraph(
                    text = "울음은 보통 생후 2주쯤부터 늘어 6~8주 무렵 가장 많고, 3~4개월이면 줄어들어요. 이 시기를 'PURPLE 울음 시기'라고도 불러요. 이 시기의 울음에는 이런 특징이 있어요.",
                ),
                Bullets(
                    items = listOf(
                        "울음이 몇 주에 걸쳐 점점 늘다가 정점을 지나 줄어들어요.",
                        "예고 없이 시작되고 이유를 알 수 없을 때가 많아요.",
                        "무엇을 해도 잘 달래지지 않을 수 있어요.",
                        "아프지 않은데도 아픈 것 같은 얼굴로 울어요.",
                        "하루 몇 시간씩 길게 울기도 해요.",
                        "늦은 오후와 저녁에 더 많이 울어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "울음이 멈추지 않을 때 할 일",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "배고픔, 기저귀, 열, 아픈 곳이 없는지 먼저 확인해요.",
                        "안고 걷기, 쉬~ 소리, 피부 맞닿기 같은 방법으로 차분히 달래 봐요.",
                        "그래도 울고 내가 화가 나거나 지치면, 아기를 아기 침대에 등을 대고 눕혀요. 침대 안에는 아무것도 두지 않아요.",
                        "방문을 닫고 다른 방에서 5~10분 숨을 고르세요. 물 한 잔, 심호흡, 창문 열기도 좋아요.",
                        "가족이나 친구에게 전화해 도움을 청해요.",
                        "5~15분마다 아기를 확인하고, 마음이 가라앉으면 다시 안아 줘요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "울게 두고 잠시 떨어지는 건 나쁜 부모라서가 아니라 아기를 지키는 행동이에요. 우는 아기는 다치지 않지만, 지친 어른의 손은 아기를 다치게 할 수 있어요.",
                ),
            ),
        ),
        GuideSection(
            heading = "절대 흔들지 마세요",
            blocks = listOf(
                Paragraph(
                    text = "아기는 목 근육이 약하고 머리가 상대적으로 무거워요. 단 몇 초만 세게 흔들려도 뇌출혈, 실명, 경련, 발달장애가 생기거나 목숨을 잃을 수 있어요. 이것을 흔들린 아이 증후군(학대성 머리 손상)이라고 해요.",
                ),
                Bullets(
                    items = listOf(
                        "화가 나서 흔드는 것뿐 아니라, 아기를 공중에 던졌다 받는 놀이도 하지 않아요.",
                        "아기를 돌보는 모든 사람(배우자, 조부모, 돌보미)에게 '화가 나면 눕히고 떨어지기'를 꼭 알려 주세요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이런 모습이면 바로 119",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "흔들렸거나 머리를 다쳤을 수 있을 때",
                    text = "아기가 심하게 처지거나 잘 깨지 않을 때, 토하거나 경련할 때, 숨쉬기가 이상할 때, 피부가 창백하거나 푸르스름할 때, 반응이 없을 때는 바로 119에 전화하세요. 있었던 일을 사실대로 말해야 아기를 살릴 수 있어요.",
                ),
            ),
        ),
        GuideSection(
            heading = "도움받을 곳",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "정신건강위기상담전화 1577-0199 (24시간)",
                        "자살예방상담전화 109 (24시간)",
                        "가까운 보건소, 정신건강복지센터",
                        "울음이 너무 길거나 아파 보여 걱정될 때는 소아청소년과",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국 흔들린아기증후군센터(NCSBS) PURPLE Crying",
        "미국소아과학회(AAP) HealthyChildren.org",
        "보건복지부",
    ),
)
