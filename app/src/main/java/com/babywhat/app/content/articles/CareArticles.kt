package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Steps

/** 목욕·생활 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun careArticles(): List<GuideArticle> = listOf(
    umbilicalCord(),
    bathing(),
    roomEnvironment(),
    teething(),
    homeSafety(),
    carSeat(),
)

private fun umbilicalCord() = GuideArticle(
    id = "umbilical-cord",
    category = GuideCategory.CARE,
    title = "배꼽 관리",
    summary = "탯줄은 보통 생후 1~3주 사이에 저절로 떨어져요. 깨끗하고 마르게만 해 주면 되고, 붉게 붓거나 고름·냄새가 나면 진료를 받아요.",
    minAgeDays = 0,
    maxAgeDays = 30,
    sections = listOf(
        GuideSection(
            heading = "탯줄이 떨어지기까지",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "탯줄은 점점 마르면서 검게 변하고, 보통 생후 1~3주 사이에 떨어져요.",
                        "떨어질 때 피가 몇 방울 묻어나는 건 흔해요.",
                        "떨어진 자리는 다 아물 때까지 며칠 더 촉촉할 수 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "관리 방법",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "만지기 전에 손을 씻어요.",
                        "깨끗하고 마르게 두는 것이 기본이에요. 지저분해지면 깨끗한 물로 닦고 톡톡 두드려 말려요.",
                        "기저귀 윗부분을 배꼽 아래로 접어 공기가 잘 통하게 해요.",
                        "병원에서 소독 방법을 따로 안내받았다면 그대로 따라요.",
                        "억지로 떼거나 당기지 않아요.",
                        "탯줄이 떨어지기 전에는 물에 담그지 않고 몸을 닦아 주는 부분 목욕을 해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요할 때",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "소아청소년과 진료",
                    text = "배꼽 주변 피부가 붉게 번지거나 붓고 뜨거울 때, 고름이나 고약한 냄새가 날 때, 피가 계속 날 때, 떨어진 뒤에도 분홍색 살덩이가 촉촉하게 남아 있을 때, 3~4주가 지나도 떨어지지 않을 때는 진료를 받아요.",
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "배꼽 주변의 붉은 기운이 넓게 퍼지면서 열이 나거나, 아기가 처지고 잘 먹지 않으면 바로 응급실로 가요.",
                ),
            ),
        ),
        GuideSection(
            heading = "배꼽 탈장",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "울 때 배꼽이 볼록 튀어나왔다 들어가는 배꼽 탈장은 흔하고, 대부분 몇 년 안에 저절로 좋아져요.",
                        "동전이나 테이프로 눌러 두지 않아요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    text = "튀어나온 부분이 딱딱해져 들어가지 않거나 색이 변할 때, 아기가 아파하며 토할 때는 바로 응급실로 가요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "세계보건기구(WHO) 신생아 관리 권고",
        "대한소아청소년과학회",
    ),
)

private fun bathing() = GuideArticle(
    id = "bathing",
    category = GuideCategory.CARE,
    title = "아기 목욕시키기",
    summary = "신생아는 매일 목욕하지 않아도 괜찮아요. 준비물을 먼저 챙기고, 따뜻한 물로 짧게, 한순간도 아기에게서 눈과 손을 떼지 않는 것이 핵심이에요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "얼마나 자주",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "첫돌까지는 일주일에 2~3번 목욕으로도 충분해요. 매일 하고 싶다면 짧게 해요.",
                        "얼굴, 목 주름, 손, 엉덩이는 매일 닦아 줘요.",
                        "탯줄이 떨어지기 전에는 물에 담그지 않고 몸을 닦아 주는 부분 목욕을 해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "준비물",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아기 욕조, 수건, 거즈 손수건, 순한 아기 세정제",
                        "갈아입힐 옷과 기저귀, 보습제",
                        "물 온도계(있으면 편해요)",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "준비물을 모두 손 닿는 곳에 먼저 챙겨요. 목욕하는 동안 물건을 가지러 자리를 뜨지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "목욕 순서",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "욕실을 따뜻하게 하고, 물은 37~38℃ 정도로 받아요. 팔꿈치를 넣었을 때 따뜻하게 느껴지는 정도예요.",
                        "물 높이는 5cm 안팎으로 얕게 해요.",
                        "눈은 깨끗한 물을 적신 거즈로 안쪽에서 바깥쪽으로 닦아요.",
                        "얼굴은 물로만 닦고, 머리는 손으로 받친 채 엄지와 중지로 귀를 살짝 막고 감겨요.",
                        "목, 겨드랑이, 팔다리, 몸통 순서로 씻고 엉덩이는 마지막에 씻어요.",
                        "5~10분 안에 마치고, 수건으로 감싸 주름 사이까지 톡톡 두드려 말려요.",
                        "피부가 건조하면 향이 없는 보습제를 발라요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "안전 수칙",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아기는 몇 cm 물에서도 순식간에 빠질 수 있어요. 한순간도 혼자 두지 말고, 초인종이나 전화가 울려도 아기를 수건에 싸서 데리고 가요.",
                        "물을 받을 때는 찬물을 먼저 받고 뜨거운 물을 섞은 뒤, 손으로 고루 저어 확인해요.",
                        "아기가 욕조에 있는 동안에는 수도꼭지를 틀지 않아요. 갑자기 뜨거운 물이 나올 수 있어요.",
                        "온수 온도를 50℃ 이하로 맞춰 두면 화상 위험을 줄일 수 있어요.",
                        "목욕 의자나 목욕 링은 안전장치가 아니에요. 써도 손을 떼지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "피부와 몸 관리",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "목욕을 오래 하거나 세정제를 많이 쓰면 피부가 건조해져요.",
                        "건조하거나 아토피가 있으면 목욕 후 3분 안에 보습제를 발라요.",
                        "면봉은 귓구멍 안에 넣지 말고 귀 바깥만 닦아요.",
                        "손톱은 아기가 잘 때 아기용 손톱깎이나 손톱줄로 다듬어요.",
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

private fun roomEnvironment() = GuideArticle(
    id = "room-environment",
    category = GuideCategory.CARE,
    title = "아기 방 온도·습도와 옷차림",
    summary = "아기가 보채는 이유가 덥거나 추워서일 때가 많아요. 실내 온도와 습도, 옷차림을 점검하고 목 뒤나 가슴을 만져 확인해 보세요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "알맞은 실내 환경",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "실내 온도: 겨울에는 20~22℃, 여름에는 24~26℃ 정도가 알맞아요.",
                        "습도: 40~60%를 유지해요.",
                        "어른이 얇은 긴소매를 입고 쾌적하게 느끼는 정도면 충분해요.",
                        "하루 몇 번 짧게 환기해요. 미세먼지가 나쁜 날은 짧게 하고 공기청정기를 함께 써요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "옷 입히기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "깨어 있을 때는 어른보다 한 겹 더 입히는 정도가 기본이에요.",
                        "잘 때는 이불 대신 수면조끼(슬리핑백)를 쓰고, 두껍게 싸매지 않아요.",
                        "실내에서 잘 때는 모자를 씌우지 않아요.",
                        "옷 속 상표, 꽉 끼는 고무줄, 까슬까슬한 솔기도 아기를 불편하게 할 수 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "더운지 추운지 확인하기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "목 뒤나 가슴, 등을 손으로 만져 봐요.",
                        "땀이 나거나 뜨겁고, 얼굴이 붉고, 숨이 빠르면 더운 거예요. 한 겹 벗기고 시원하게 해 줘요.",
                        "가슴과 등이 서늘하고 보채면 한 겹 더 입혀요.",
                        "손발은 원래 차가울 때가 많아요. 손발만 만져 보고 판단하지 않아요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "너무 더운 환경은 영아돌연사 위험을 높여요. 춥게 키우라는 뜻이 아니라, 덥지 않게 하는 게 중요해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "난방·냉방 기기 쓸 때",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "전기장판이나 온수매트 위에 아기를 바로 눕혀 재우지 않아요. 몸이 너무 더워지거나 저온 화상을 입을 수 있어요.",
                        "에어컨과 선풍기 바람이 아기에게 직접 닿지 않게 해요.",
                        "가습기는 매일 물을 갈고 깨끗이 씻어요. 살균제 같은 첨가제는 넣지 않아요.",
                        "가습기는 아기와 떨어진 곳에 두고, 뜨거운 김이 나오는 제품은 화상에 주의해요.",
                        "집 안에서는 절대 담배를 피우지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "불편함 체크리스트",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "기저귀가 젖었거나 너무 조이지 않나요?",
                        "머리카락이나 실이 손가락, 발가락을 감고 있지 않나요?",
                        "옷이 너무 두껍거나 얇지 않나요?",
                        "조명이 너무 밝거나 주변이 시끄럽지 않나요?",
                        "같은 자세로 오래 있지는 않았나요? 안아서 자세를 바꿔 줘요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "열이 있을 수 있어요",
                    text = "옷을 가볍게 하고 15~30분이 지나도 몸이 뜨거우면 체온을 재 보세요. 열이 있으면 '아기가 열이 날 때' 글의 월령별 기준에 따라 진료를 받아요.",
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

private fun teething() = GuideArticle(
    id = "teething",
    category = GuideCategory.CARE,
    title = "첫니와 이 닦기",
    summary = "첫니는 보통 생후 6개월 무렵 나지만 아기마다 차이가 커요. 이가 나기 시작하면 바로 불소 치약을 쌀알만큼 묻혀 닦아 주세요.",
    minAgeDays = 120,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "이가 나는 시기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "첫니는 보통 생후 6개월 무렵 아래 앞니부터 나요. 4개월에 나기도 하고, 돌이 지나서 나기도 해요.",
                        "만 3세 무렵이면 젖니 20개가 거의 다 나요.",
                        "18개월이 지나도 이가 하나도 나지 않으면 치과나 소아청소년과에 물어봐요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이앓이 신호와 달래기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "침을 많이 흘리고, 손이나 물건을 자주 물어요.",
                        "잇몸이 붓고 평소보다 보채거나 잠을 설쳐요.",
                        "깨끗한 손가락으로 잇몸을 부드럽게 문질러 줘요.",
                        "냉장고에서 시원하게 한(얼리지 않은) 치아발육기를 물려요.",
                        "침 때문에 턱과 목이 짓무르지 않게 자주 닦아 줘요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "열은 이앓이 때문이 아닐 수 있어요",
                    text = "이앓이로 높은 열이나 심한 설사가 생기지는 않아요. 열이 나면 다른 원인이 있을 수 있으니 '아기가 열이 날 때' 기준에 따라 진료를 받아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "피해야 할 것",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "호박(앰버) 목걸이, 팔찌 같은 이앓이 장신구는 질식과 목 졸림 위험이 있어요.",
                        "잇몸에 바르는 마취 성분 젤은 아기에게 위험할 수 있어 쓰지 않아요.",
                        "꽁꽁 얼린 단단한 치아발육기는 잇몸을 다치게 할 수 있어요.",
                        "단단한 과자나 작은 음식 조각은 질식 위험이 있어요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이 닦기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "첫니가 나면 바로 하루 2번 닦아요. 자기 전에는 꼭 닦아요.",
                        "만 3세 전에는 불소 치약을 쌀알만큼, 3세부터는 완두콩만큼 써요.",
                        "아기용 부드러운 칫솔로 이와 잇몸 경계를 살살 닦아요.",
                        "아이가 혼자 닦기 시작해도 잘 닦을 수 있을 때까지는 어른이 마무리해 줘요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "젖병을 물려 재우면 충치가 잘 생겨요. 밤중 수유 뒤에는 거즈로 이를 닦아 주고, 돌 무렵부터 컵으로 마시는 연습을 해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "치과 검진",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "첫니가 나고 6개월 안, 늦어도 첫돌 무렵에 첫 치과 검진을 받으면 좋아요.",
                        "무료 영유아 구강검진은 생후 18~29개월에 처음 받을 수 있어요.",
                        "이에 하얀 띠나 갈색 점이 보이면 초기 충치일 수 있으니 치과에 가요.",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국소아치과학회(AAPD)",
        "미국 식품의약국(FDA) 이앓이 제품 안전 경고",
        "국민건강보험공단 영유아 구강검진",
    ),
)

private fun homeSafety() = GuideArticle(
    id = "home-safety",
    category = GuideCategory.CARE,
    title = "집 안 안전사고 예방",
    summary = "아기는 생각보다 빨리 뒤집고, 기고, 손을 뻗어요. 떨어짐, 화상, 삼킴, 질식 사고는 대부분 미리 막을 수 있어요.",
    minAgeDays = 90,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "떨어짐",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아직 못 뒤집는 아기도 갑자기 뒤집을 수 있어요. 침대, 소파, 기저귀 교환대 위에 혼자 두지 않아요.",
                        "바운서나 카시트를 식탁, 소파 같은 높은 곳에 올려 두지 않아요.",
                        "기기 시작하면 계단 위아래에 안전문을 달아요.",
                        "창문에는 열림 제한 장치를 달고, 창가에 딛고 올라갈 수 있는 가구를 두지 않아요.",
                        "보행기는 넘어지거나 계단에서 떨어지는 사고가 잦아 권장되지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "화상",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "뜨거운 음료를 든 채 아기를 안지 않아요.",
                        "식탁보를 늘어뜨리지 않아요. 아기가 잡아당기면 뜨거운 것이 쏟아져요.",
                        "전기포트, 다리미, 고데기의 줄을 아기 손이 닿지 않게 정리해요.",
                        "목욕물은 손으로 고루 저어 온도를 확인해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    title = "화상 응급처치",
                    text = "흐르는 시원한 물에 10~20분 식혀요. 얼음, 연고, 된장, 치약 같은 것은 바르지 않아요.",
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    text = "물집이 크거나 넓게 데었을 때, 얼굴, 손, 발, 생식기를 데었을 때, 전기나 화학약품에 데었을 때는 식히면서 바로 119에 전화하거나 응급실로 가요.",
                ),
            ),
        ),
        GuideSection(
            heading = "삼킴과 중독",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "약, 세제, 화장품, 담배, 전자담배 액상은 잠금장치가 있는 높은 곳에 둬요.",
                        "단추형 건전지와 자석은 삼키면 몇 시간 만에 몸속을 크게 다치게 할 수 있어요. 리모컨과 장난감의 건전지 뚜껑을 확인해요.",
                        "세탁 세제 캡슐은 아기 눈에 사탕처럼 보여요. 손 닿지 않는 곳에 둬요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 119",
                    text = "단추형 건전지, 자석, 약, 세제, 담배나 니코틴 액상을 삼켰거나 그랬을 수 있으면 증상이 없어도 바로 119에 전화하거나 응급실로 가요. 억지로 토하게 하지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "질식과 목 졸림",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "휴지심 구멍을 통과할 만큼 작은 물건은 치워요.",
                        "블라인드와 커튼 줄은 묶어서 높이 올리거나 줄 없는 제품을 써요.",
                        "비닐봉지와 풍선은 손 닿지 않는 곳에 둬요.",
                        "공갈젖꼭지에 긴 줄을 달아 목에 걸지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "가구와 물",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "TV와 서랍장은 벽이나 바닥에 고정해요.",
                        "욕조, 대야, 양동이에 물을 받아 두지 않아요. 몇 cm 물에도 빠질 수 있어요.",
                        "변기 뚜껑은 닫고, 욕실 문도 닫아 둬요.",
                        "쓰지 않는 콘센트에는 안전 덮개를 씌워요.",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "한국소비자원 어린이 안전사고 예방",
        "질병관리청 국가건강정보포털",
    ),
)

private fun carSeat() = GuideArticle(
    id = "car-seat",
    category = GuideCategory.CARE,
    title = "카시트 안전",
    summary = "아기는 병원에서 집에 오는 첫날부터 카시트를 타야 해요. 뒤보기로 최대한 오래 태우고, 하네스는 몸에 꼭 맞게 채우는 것이 핵심이에요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "기본 원칙",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "만 6세 미만 아이는 차에서 카시트를 써야 해요(도로교통법).",
                        "퇴원해서 집에 오는 첫날부터 카시트를 써요. 어른이 안고 타는 것은 매우 위험해요.",
                        "카시트는 뒷좌석에 설치해요. 에어백이 있는 앞좌석에 뒤보기 카시트를 두지 않아요.",
                        "아기를 차 안에 혼자 두지 않아요. 잠깐 사이에도 차 안 온도가 위험하게 올라가요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "뒤보기로 최대한 오래",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "카시트가 허용하는 키와 몸무게 한도까지 뒤보기로 태워요. 많은 카시트가 만 2세가 넘어서까지 뒤보기를 할 수 있어요.",
                        "뒤보기 자세는 사고가 났을 때 아기의 머리, 목, 척추를 가장 잘 보호해요.",
                        "다리가 등받이에 닿아도 뒤보기를 계속해도 괜찮아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "하네스 채우기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "두꺼운 패딩이나 겉옷은 벗기고 태워요. 추우면 하네스를 채운 뒤 위에 담요를 덮어요.",
                        "뒤보기일 때는 어깨끈이 아기 어깨와 같은 높이거나 조금 아래에서 나오게 맞춰요.",
                        "가슴 클립은 겨드랑이 높이에 맞춰요.",
                        "끈을 채운 뒤 어깨 부분 끈을 손가락으로 집었을 때 접히지 않을 만큼 조여요.",
                        "설치한 뒤 카시트를 벨트가 지나는 부분에서 잡고 흔들어 2.5cm 넘게 움직이지 않는지 확인해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "카시트는 잠자리가 아니에요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "도착하면 잠든 아기도 카시트에서 꺼내 평평한 잠자리로 옮겨요.",
                        "카시트를 차 밖에서 바운서처럼 오래 쓰지 않아요.",
                        "신생아는 고개가 앞으로 꺾이지 않도록 설명서대로 등받이 기울기를 맞춰요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "중고 카시트는 사고 이력과 사용 기한을 꼭 확인해요. 사고가 난 카시트는 새것으로 바꾸는 것이 원칙이에요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "도로교통법(영유아 보호용 장구 착용 의무)",
        "미국소아과학회(AAP) HealthyChildren.org",
    ),
)
