package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 기저귀·배변 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun diaperArticles(): List<GuideArticle> = listOf(
    diaperBasics(),
    stoolColors(),
    diaperRash(),
)

private fun diaperBasics() = GuideArticle(
    id = "diaper-basics",
    category = GuideCategory.DIAPER,
    title = "기저귀 갈기와 소변·대변 횟수",
    summary = "기저귀는 아기가 잘 먹고 있는지 알려 주는 가장 쉬운 신호예요. 가는 방법과 생후 날짜별 기저귀 개수, 탈수 신호를 확인하세요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "기저귀 가는 순서",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "새 기저귀, 물티슈나 미지근한 물과 거즈, 필요하면 엉덩이 크림을 미리 준비해요.",
                        "기저귀를 열고, 앞부분으로 대변을 한 번 크게 닦아 내요.",
                        "앞에서 뒤로 닦아요. 여자아기는 특히 이 방향을 지켜요.",
                        "엉덩이 주름 사이까지 닦고, 톡톡 두드려 완전히 말려요.",
                        "새 기저귀를 대고, 배와 허리 사이에 손가락 두 개가 들어갈 만큼 여유 있게 채워요.",
                        "탯줄이 아직 안 떨어졌다면 기저귀 윗부분을 배꼽 아래로 접어요.",
                        "다 갈고 나면 손을 씻어요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "기저귀 교환대나 침대 위에서는 한 손을 늘 아기 몸에 대고 있어요. 아직 못 뒤집는 아기도 순식간에 떨어질 수 있어요.",
                ),
            ),
        ),
        GuideSection(
            heading = "생후 날짜별 기저귀 개수 (모유 수유 참고)",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "1일째: 소변 1번 이상, 검고 끈적한 태변",
                        "2일째: 소변 2번 이상, 태변",
                        "3일째: 소변 3번 이상, 초록빛 갈색으로 바뀌는 변",
                        "4일째: 소변 4번 이상, 노란빛으로 바뀌는 변",
                        "5일째 이후: 소변 6번 이상, 노란 변 하루 3번 이상",
                    ),
                ),
                Paragraph(
                    text = "생후 6주쯤 지나면 모유 아기는 대변 횟수가 확 줄기도 해요. 며칠에 한 번 봐도 부드럽고 아기가 편안하면 괜찮아요. 분유 아기는 대변이 조금 더 되고 횟수가 적은 편이에요.",
                ),
            ),
        ),
        GuideSection(
            heading = "알아 두면 좋은 것",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "처음 며칠 기저귀에 주황빛이나 분홍빛 가루 같은 얼룩(요산염)이 보일 수 있어요. 생후 4~5일이 지나도 계속되면 먹는 양이 부족할 수 있으니 소아청소년과에 알려요.",
                        "여자아기는 생후 1주 안팎에 기저귀에 하얀 분비물이나 피가 살짝 비칠 수 있어요. 엄마 호르몬 영향으로 대개 저절로 없어져요.",
                        "남자아기는 성기 끝이 아래를 향하게 채우면 위로 새는 걸 줄일 수 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "탈수 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "생후 5일 이후인데 소변 기저귀가 하루 6개보다 적어요.",
                        "6~8시간 넘게 기저귀가 말라 있어요.",
                        "소변 색이 진한 노란색이에요.",
                        "입안이 마르고, 울어도 눈물이 적어요.",
                        "대천문(정수리의 말랑한 곳)이 쑥 들어가 있고, 축 처져 있어요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "오늘 진료",
                    text = "탈수 신호가 보이면 오늘 바로 소아청소년과 진료를 받아요.",
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "8시간 넘게 소변이 없으면서 축 처지고 잘 깨지 않으면 바로 응급실로 가거나 119에 전화하세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun stoolColors() = GuideArticle(
    id = "stool-colors",
    category = GuideCategory.DIAPER,
    title = "대변 색깔로 보는 건강 신호",
    summary = "노란색, 초록색, 갈색 변은 대부분 정상이에요. 하지만 흰색·회색·찰흙색 변은 담도폐쇄증 신호일 수 있어 바로 진료가 필요해요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "정상인 색깔",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "검은 녹색 태변: 생후 1~3일에 보여요. 끈적하고 냄새가 거의 없어요.",
                        "노란색, 겨자색: 모유 아기에게 흔해요. 묽고 좁쌀 같은 알갱이가 섞여 있어요.",
                        "황갈색, 갈색: 분유 아기에게 흔하고 조금 더 되직해요.",
                        "초록색: 모유 아기, 분유 아기 모두 흔하게 볼 수 있어요. 잘 먹고 편안하면 괜찮아요.",
                        "이유식을 시작하면 먹은 음식에 따라 색과 냄새가 다양해져요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "흰색·회색 변은 바로 진료",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "담도폐쇄증 신호일 수 있어요",
                    text = "흰색, 회색, 찰흙색, 아주 연한 미색 변은 담즙이 장으로 내려오지 못한다는 신호일 수 있어요. 담도폐쇄증은 생후 2개월 안에 수술해야 결과가 훨씬 좋아요. 이런 변을 한 번이라도 보면 바로 소아청소년과 진료를 받아요.",
                ),
                Bullets(
                    items = listOf(
                        "밝은 곳에서 기저귀 사진을 찍어 의사에게 보여 주세요.",
                        "황달이 2주 넘게 이어지거나 소변 색이 진한 갈색이면 함께 알려요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요한 색",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "빨간색(피): 태변이 끝난 뒤 변에 피가 섞이면 진료를 받아요. 항문이 살짝 찢어진 경우가 흔하지만, 우유 단백 알레르기나 장 문제일 수도 있어요.",
                        "검은색: 태변 시기가 지난 뒤 까만 변이 나오면 진료를 받아요. 철분제를 먹으면 짙은 녹색이나 검은색이 될 수 있으니 의사에게 알려 주세요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "딸기잼 같은 피 섞인 변을 보면서 몇 분 간격으로 자지러지게 울며 다리를 배로 끌어당기거나 토한다면 장중첩증일 수 있어요. 바로 응급실로 가요.",
                ),
            ),
        ),
        GuideSection(
            heading = "변비와 설사",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "모유 아기는 며칠씩 대변을 안 봐도 부드럽고 편안하면 변비가 아니에요.",
                        "토끼똥처럼 딱딱하고 동글동글하거나, 볼 때마다 많이 아파하면 변비일 수 있어요. 분유를 정해진 비율대로 탔는지 확인해요.",
                        "평소보다 훨씬 묽고 잦은 물 같은 변은 설사예요. 수유를 계속하면서 탈수 신호를 살펴요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "설사와 함께 열이 나거나, 소변이 줄거나, 변에 피나 점액이 많거나, 생후 3개월 미만 아기가 설사를 하면 진료를 받아요.",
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

private fun diaperRash() = GuideArticle(
    id = "diaper-rash",
    category = GuideCategory.DIAPER,
    title = "기저귀 발진",
    summary = "기저귀 발진은 대부분 축축함과 마찰 때문에 생기고, 자주 갈고 잘 말리면 며칠 안에 좋아져요. 2~3일이 지나도 낫지 않거나 물집·고름이 보이면 진료를 받아요.",
    minAgeDays = 0,
    maxAgeDays = 730,
    sections = listOf(
        GuideSection(
            heading = "왜 생기나요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "소변과 대변에 오래 닿아 피부가 짓무를 때",
                        "기저귀에 쓸리거나 꽉 낄 때",
                        "설사를 할 때, 새 음식을 먹기 시작했을 때, 항생제를 먹을 때",
                        "새 물티슈나 세제에 피부가 자극받을 때",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "돌보는 방법",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "젖거나 대변을 보면 바로 갈아요.",
                        "미지근한 물로 씻거나 향 없는 물티슈로 살살 닦아요. 문지르지 말고 톡톡 두드려요.",
                        "완전히 말린 뒤 기저귀를 채워요. 하루 몇 번은 기저귀를 벗겨 공기를 쐬어 줘요.",
                        "산화아연이나 바셀린 성분 연고를 두껍게 발라 피부를 보호해요. 갈 때마다 다 닦아 내지 않아도 돼요.",
                        "기저귀는 너무 조이지 않게, 필요하면 한 치수 넉넉하게 채워요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "가루 형태의 베이비파우더는 아기가 들이마실 수 있어 쓰지 않는 게 좋아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "곰팡이(칸디다) 발진 의심",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "새빨갛고 경계가 뚜렷하며, 주변에 작은 붉은 점이 흩어져 있어요.",
                        "피부가 접히는 주름 안쪽까지 붉어요.",
                        "기본 관리를 해도 2~3일 넘게 낫지 않아요.",
                    ),
                ),
                Paragraph(
                    text = "이럴 땐 곰팡이를 치료하는 연고가 필요할 수 있으니 진료를 받아요. 스테로이드 연고는 의사 처방 없이 쓰지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요할 때",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "소아청소년과 진료",
                    text = "2~3일 관리해도 좋아지지 않을 때, 물집·고름·진물·딱지가 생길 때, 피가 날 때, 발진이 기저귀 밖으로 퍼질 때, 열이 함께 날 때는 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)
