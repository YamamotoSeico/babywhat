package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 수유·이유식 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun feedingArticles(): List<GuideArticle> = listOf(
    hungerCues(),
    breastfeedingBasics(),
    formulaBasics(),
    burping(),
    spitUp(),
    startingSolids(),
)

private fun hungerCues() = GuideArticle(
    id = "hunger-cues",
    category = GuideCategory.FEEDING,
    title = "배고픔 신호와 수유 간격",
    summary = "울기 전에 먼저 나오는 배고픔 신호를 알면 수유가 훨씬 편해져요. 울음은 늦은 신호예요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "초기 신호: 지금 먹이면 가장 좋아요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "잠에서 깨며 꼼지락거려요.",
                        "입을 오물거리거나 입맛을 다셔요.",
                        "고개를 돌리며 입을 벌려 젖을 찾아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "중간 신호: 서둘러 준비해요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "손이나 주먹을 입으로 가져가 빨아요.",
                        "몸을 쭉 뻗고 움직임이 많아져요.",
                        "낑낑거리거나 숨이 빨라져요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "늦은 신호: 먼저 진정시켜요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "크게 울어요.",
                        "몸을 버둥대며 보채고 얼굴이 빨개져요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "울음은 늦은 배고픔 신호예요. 심하게 울 땐 안아서 토닥이거나 피부를 맞대 먼저 진정시킨 뒤 먹이면 더 잘 먹어요.",
                ),
            ),
        ),
        GuideSection(
            heading = "배부름 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "빠는 속도가 느려지거나 멈춰요.",
                        "입을 다물고 고개를 돌려요.",
                        "꽉 쥐었던 주먹이 펴지고 몸이 늘어져요.",
                        "젖이나 젖병을 밀어내거나 잠들어요.",
                    ),
                ),
                Paragraph(
                    text = "배부름 신호가 보이면 남은 양이 있어도 억지로 먹이지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "월령별 수유 횟수 (대략)",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "신생아~1개월: 모유는 하루 8~12번 이상(1.5~3시간마다), 분유는 2~4시간마다 먹어요.",
                        "1~3개월: 모유는 하루 7~9번 안팎, 분유는 3~4시간마다 먹어요.",
                        "4~6개월: 분유는 하루 4~6번 안팎이고, 모유는 이보다 조금 더 잦을 수 있어요.",
                        "6~12개월: 모유나 분유를 하루 3~5번 먹고, 이유식을 하루 1번에서 시작해 돌 무렵 3번으로 늘려요.",
                        "생후 첫 몇 주(출생 체중을 되찾기 전)는 4시간 넘게 자면 깨워서 먹여요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "시계보다 아기 신호를 먼저 봐요. 갑자기 자주 찾는 급성장기나, 저녁에 몰아서 먹는 날도 있어요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료가 필요해요",
                    text = "생후 5일 이후에도 소변 기저귀가 하루 6개보다 적거나, 깨워도 잘 먹지 않고 처지면 소아청소년과에 바로 연락하세요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "세계보건기구(WHO)",
        "대한소아청소년과학회",
    ),
)

private fun breastfeedingBasics() = GuideArticle(
    id = "breastfeeding-basics",
    category = GuideCategory.FEEDING,
    title = "모유 수유 기초",
    summary = "자주, 아기가 원할 때 먹이는 것이 모유 수유의 기본이에요. 깊게 물리는 법과 잘 먹고 있는지 확인하는 법, 도움받을 곳을 정리했어요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "처음 며칠",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "첫 젖(초유)은 양이 적어도 아기에게 필요한 영양과 면역 성분이 가득해요.",
                        "보통 출산 후 2~5일 사이에 젖이 돌면서 양이 늘어요.",
                        "하루 8~12번 이상, 아기가 원할 때마다 먹여요. 자주 물릴수록 젖이 잘 만들어져요.",
                        "피부를 맞대고 안아 주면 아기가 젖을 더 잘 찾아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "깊게 물리기",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "아기 배와 엄마 배가 마주 보게 안고, 아기 귀·어깨·엉덩이가 일직선이 되게 해요.",
                        "아기 코가 젖꼭지 높이에 오게 하고, 젖꼭지로 윗입술을 살짝 건드려 입을 크게 벌리게 해요.",
                        "입을 크게 벌리면 아기를 가슴 쪽으로 당겨 젖꽃판(유륜)까지 깊게 물려요.",
                        "입술이 바깥으로 말리고, 턱이 가슴에 닿고, 꿀꺽 삼키는 소리가 들리면 잘 문 거예요.",
                        "계속 아프면 새끼손가락을 입 가장자리에 넣어 빨기를 멈추게 한 뒤 다시 물려요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "편한 자세 찾기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "요람 자세: 수유하는 쪽 팔로 아기 머리와 몸을 받쳐요.",
                        "교차 요람 자세: 반대쪽 손으로 아기 목덜미를 받쳐요. 신생아 때 물리기 쉬워요.",
                        "풋볼 자세: 아기를 옆구리에 끼듯 안아요. 제왕절개 후에 편해요.",
                        "옆으로 누운 자세: 엄마가 쉴 수 있지만, 졸리면 아기를 아기 침대로 옮겨요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "잘 먹고 있다는 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "수유 중에 꿀꺽 삼키는 소리가 들려요.",
                        "생후 5일 이후 소변 기저귀가 하루 6개 이상이고, 생후 몇 주 동안 노란 변을 하루 3번 이상 봐요.",
                        "처음 며칠 체중이 줄었다가 생후 10~14일쯤 출생 체중을 되찾아요.",
                        "먹고 나면 편안해 보이고, 깨어 있을 때 또렷해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "모유 수유 아기는 비타민 D 보충이 권장돼요. 언제부터, 어떤 제품을, 얼마나 먹일지는 소아청소년과에서 확인하세요.",
                ),
            ),
        ),
        GuideSection(
            heading = "이럴 땐 도움을 받아요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "젖꼭지 통증이 며칠이 지나도 계속되거나 상처가 났을 때",
                        "젖이 너무 불어 딱딱하고 아플 때",
                        "아기가 잘 물지 못하거나 체중이 잘 늘지 않을 때",
                        "분만한 병원, 많은 보건소의 모유수유 클리닉, 국제모유수유전문가(IBCLC)에게 상담할 수 있어요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "유방염 의심",
                    text = "가슴 한쪽이 붉고 뜨겁고 아프면서 열이나 몸살 기운이 있으면 유방염일 수 있어요. 산부인과 진료를 받아요. 대부분 수유는 계속해도 괜찮아요.",
                ),
                Paragraph(
                    text = "모유든 분유든, 아기와 부모가 함께 건강하게 지낼 수 있는 방법이 가장 좋은 방법이에요.",
                ),
            ),
        ),
        GuideSection(
            heading = "유축한 젖 보관",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "실온(25℃ 이하): 4시간 안에 먹여요.",
                        "냉장: 4일 안에 먹여요.",
                        "냉동: 6개월 안에 먹이는 게 가장 좋고, 12개월까지 보관할 수 있어요.",
                        "냉장실에서 녹인 젖은 24시간 안에 먹이고, 다시 얼리지 않아요.",
                        "전자레인지로 데우지 말고, 따뜻한 물에 담가 데워요.",
                        "아기가 먹다 남긴 젖은 2시간 안에 먹이지 못하면 버려요.",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "세계보건기구(WHO)",
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국 질병통제예방센터(CDC) 모유 보관 지침",
        "대한소아청소년과학회",
    ),
)

private fun formulaBasics() = GuideArticle(
    id = "formula-basics",
    category = GuideCategory.FEEDING,
    title = "분유 수유 기초",
    summary = "분유는 정해진 비율대로, 깨끗하게 타는 것이 가장 중요해요. 월령별 대략적인 양과 잘 먹고 있는지 확인하는 법도 알아봐요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "위생이 먼저예요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "분유를 타기 전에 비누로 손을 씻어요.",
                        "젖병과 젖꼭지는 쓰고 나서 바로 씻고 잘 말려요.",
                        "처음 쓰기 전에는 꼭 소독해요. 생후 2개월 미만, 이른둥이, 면역이 약한 아기는 하루 한 번 소독하는 게 좋아요.",
                        "분유 통은 뚜껑을 꼭 닫아 서늘하고 마른 곳에 둬요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "분유 타는 순서",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "물을 한 번 팔팔 끓여요.",
                        "70℃ 이상일 때 젖병에 정해진 양의 물을 먼저 붓고 분유를 넣어요. 뜨거운 물이 분유 속 세균을 없애 줘요.",
                        "동봉된 계량스푼으로 깎아서 정확히 넣어요. 진하게 또는 묽게 타면 아기에게 해로울 수 있어요.",
                        "뚜껑을 닫고 흔들거나 돌려서 잘 녹여요.",
                        "흐르는 찬물에 대거나 찬물 그릇에 담가 빨리 식혀요.",
                        "손목 안쪽에 몇 방울 떨어뜨려 미지근하면 먹여요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "제품마다 물과 분유 비율이 달라요. 꼭 통에 적힌 방법대로 타세요. 전자레인지는 속만 뜨거워질 수 있어 쓰지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "탄 분유 보관",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "탄 분유는 실온에서 2시간 안에 먹여요.",
                        "먹다 남은 분유는 다시 먹이지 말고 버려요.",
                        "미리 타 둘 때는 빨리 식혀 냉장(5℃ 이하) 보관하고 24시간 안에 써요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "월령별 대략적인 양",
            blocks = listOf(
                Paragraph(
                    text = "아래는 평균적인 참고치예요. 아기마다 먹는 양이 다르고, 날마다 달라도 괜찮아요.",
                ),
                Bullets(
                    items = listOf(
                        "생후 첫 며칠: 한 번에 적은 양으로 시작해 하루하루 조금씩 늘어요.",
                        "첫 주 이후: 한 번에 60~90ml, 3~4시간마다",
                        "1개월 무렵: 한 번에 90~120ml",
                        "2개월: 한 번에 120~150ml, 3~4시간마다",
                        "4개월: 한 번에 120~180ml",
                        "6개월: 한 번에 180~240ml, 하루 4~5번 (이유식과 함께)",
                        "하루 1L 가까이 먹는데도 계속 더 찾으면 소아청소년과와 상의해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "젖병을 다 비우게 하려고 애쓰지 마세요. 고개를 돌리거나 빠는 속도가 느려지면 배부르다는 신호예요.",
                ),
            ),
        ),
        GuideSection(
            heading = "잘 먹고 있다는 신호",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "생후 5일 이후 소변 기저귀가 하루 6개 이상이에요.",
                        "건강검진에서 키와 몸무게가 자기 성장 곡선을 따라 늘어요.",
                        "먹은 뒤 편안하고, 깨어 있을 때 또렷해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이것만은 피해요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "젖병을 받쳐 두고 혼자 먹게 하지 않아요. 사레, 중이염, 충치 위험이 있어요.",
                        "젖병을 물린 채 재우지 않아요.",
                        "젖병에 쌀가루나 이유식을 섞지 않아요.",
                        "돌 전에는 생우유, 두유, 식물성 음료를 분유 대신 주지 않아요.",
                        "특수 분유(가수분해, 저알레르기 등)는 의사와 상의한 뒤에 바꿔요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료가 필요해요",
                    text = "자주 토하면서 체중이 잘 늘지 않거나, 분유를 먹은 뒤 두드러기, 심한 구토, 혈변이 생기면 소아청소년과 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "세계보건기구(WHO) 분유 조유 지침",
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국 질병통제예방센터(CDC) 수유 용품 위생 지침",
        "대한소아청소년과학회",
    ),
)

private fun burping() = GuideArticle(
    id = "burping",
    category = GuideCategory.FEEDING,
    title = "트림시키는 방법",
    summary = "수유 중간과 끝에 트림을 시키면 삼킨 공기가 빠져 아기가 편해져요. 세 가지 자세를 번갈아 써 보세요.",
    minAgeDays = 0,
    maxAgeDays = 180,
    sections = listOf(
        GuideSection(
            heading = "언제 시키나요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "분유: 60~90ml쯤 먹을 때마다 잠깐 멈추고 트림시켜요.",
                        "모유: 반대쪽 젖으로 바꿀 때 트림시켜요.",
                        "먹다가 보채거나 몸을 비틀면 잠시 멈추고 트림부터 시켜요.",
                        "수유가 끝나면 한 번 더 시켜요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "세 가지 자세",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "어깨에 기대기: 아기를 세워 안아 턱이 어깨에 오게 하고, 한 손으로 엉덩이를 받친 채 다른 손으로 등을 부드럽게 토닥이거나 쓸어 올려요.",
                        "무릎에 앉히기: 아기를 무릎에 앉히고 한 손으로 가슴과 턱을 받쳐요. 목을 누르지 않도록 손가락은 턱 아래에만 둬요. 몸을 살짝 앞으로 기울이고 등을 토닥여요.",
                        "무릎에 엎드리기: 아기를 허벅지 위에 엎드리게 놓고 머리를 가슴보다 조금 높게 받쳐요. 등을 부드럽게 토닥이거나 둥글게 문질러요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "요령",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "아기 입 아래에 손수건을 받쳐 두면 편해요.",
                        "토닥임은 부드럽게, 일정한 리듬으로 해요.",
                        "몇 분 해도 트림이 안 나오면 괜찮아요. 아기가 편안해 보이면 그대로 둬도 돼요.",
                        "잘 게워내는 아기는 먹은 뒤 15~30분 정도 세워 안아 주세요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "트림을 시키다 잠든 아기도 등을 대고 눕혀 재워요. 트림이 안 나왔다고 옆으로 눕히거나 엎드려 재우지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요할 때",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "소아청소년과 진료",
                    text = "먹을 때마다 심하게 울며 등을 젖히거나, 분수처럼 뿜는 구토가 있거나, 체중이 잘 늘지 않으면 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun spitUp() = GuideArticle(
    id = "spit-up",
    category = GuideCategory.FEEDING,
    title = "게워냄과 구토 구별하기",
    summary = "먹은 뒤 조금씩 게워내는 것은 아기에게 흔하고 자라면서 좋아져요. 다만 분수처럼 뿜는 구토, 초록색 구토, 피가 섞인 구토는 진료가 필요해요.",
    minAgeDays = 0,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "흔한 게워냄",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "먹은 뒤 입가로 젖이나 분유가 흘러나오거나, 트림할 때 조금 넘어와요.",
                        "생후 4개월 전후에 가장 많고, 대부분 돌 무렵이면 좋아져요.",
                        "아기가 잘 먹고, 편안하고, 체중이 잘 늘면 걱정하지 않아도 돼요.",
                        "게워낸 양은 실제보다 많아 보여요. 한두 숟가락도 옷에 퍼지면 많아 보여요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "줄이는 방법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "한 번에 많이 먹이기보다 조금씩 자주 먹여요.",
                        "수유 중간중간 트림을 시켜요.",
                        "먹은 뒤 15~30분은 세워 안고, 배를 누르는 놀이나 꽉 끼는 기저귀는 피해요.",
                        "분유 아기는 젖병 꼭지 구멍이 너무 크지 않은지 확인해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    title = "잘 때는 그래도 똑바로",
                    text = "잘 게워내는 아기도 잘 때는 반드시 등을 대고 평평한 곳에 눕혀요. 아기는 기도를 지키는 반사가 있어 똑바로 누워도 게워낸 것에 질식할 위험이 높아지지 않아요. 침대를 기울이거나 베개로 높이지 않아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "진료가 필요한 구토",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "바로 응급실",
                    text = "초록색(담즙색) 토를 할 때, 피를 토하거나 커피 찌꺼기 같은 것이 섞여 나올 때, 토하면서 축 처지거나 배가 빵빵하게 부풀고 아파할 때는 바로 응급실로 가요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "오늘 진료",
                    text = "분수처럼 세게 뿜는 구토가 반복될 때(특히 생후 2~8주), 토에 피가 조금 비칠 때, 체중이 늘지 않거나 줄 때, 먹기를 거부하거나 먹을 때마다 심하게 울며 등을 젖힐 때, 6개월이 지나 갑자기 게워내기 시작했을 때는 진료를 받아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "탈수 확인하기",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "소변 기저귀가 평소보다 확 줄거나 6~8시간 넘게 말라 있어요.",
                        "입술과 입안이 마르고, 울어도 눈물이 적어요.",
                        "정수리의 말랑한 곳(대천문)이 쑥 들어가 보여요.",
                        "축 처지고 잘 놀지 않아요.",
                    ),
                ),
                Paragraph(
                    text = "토를 하면서 이런 모습이 보이면 바로 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "대한소아청소년과학회",
    ),
)

private fun startingSolids() = GuideArticle(
    id = "starting-solids",
    category = GuideCategory.FEEDING,
    title = "이유식 시작하기",
    summary = "이유식은 생후 6개월 무렵, 아기가 준비 신호를 보일 때 시작해요. 4개월 전에는 시작하지 않고, 철분이 풍부한 음식부터 안전하게 시작해요.",
    minAgeDays = 120,
    maxAgeDays = 365,
    sections = listOf(
        GuideSection(
            heading = "언제, 어떤 신호로 시작하나요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "생후 6개월 무렵이 권장돼요. 아기에 따라 4~6개월 사이에 시작하기도 하지만, 4개월 전에는 시작하지 않아요.",
                        "목을 잘 가누고 머리를 똑바로 들 수 있어요.",
                        "받쳐 주면 앉을 수 있어요.",
                        "음식에 관심을 보이고, 숟가락이 다가오면 입을 벌려요.",
                        "음식을 혀로 밀어내지 않고 삼킬 수 있어요.",
                    ),
                ),
                Paragraph(
                    text = "돌까지는 모유나 분유가 여전히 주된 영양이에요. 이유식은 새로운 맛과 질감을 익히는 과정이에요.",
                ),
            ),
        ),
        GuideSection(
            heading = "처음 먹이는 음식",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "생후 6개월쯤이면 아기 몸에 저장된 철분이 줄어요. 소고기 같은 고기, 철분 강화 곡물처럼 철분이 풍부한 음식을 초기부터 넣어요.",
                        "쌀미음에 곱게 간 고기, 채소 퓨레처럼 부드러운 질감으로 시작해요.",
                        "새 재료는 한 번에 하나씩, 며칠 간격을 두고 늘리면 반응을 살피기 쉬워요.",
                        "처음엔 하루 1번, 한두 숟가락부터 시작해 돌 무렵 하루 3번으로 늘려요.",
                        "질감은 곱게 간 것, 으깬 것, 잘게 다진 것, 손으로 집어 먹는 부드러운 음식 순서로 바꿔 가요.",
                        "이유식을 시작하면 컵으로 물을 조금씩 줘도 돼요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "알레르기 음식도 미루지 않아요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "달걀, 땅콩, 생선 같은 음식도 몇 가지 첫 음식에 익숙해진 뒤 일찍 시도하는 것이 알레르기 예방에 도움이 될 수 있어요.",
                        "땅콩은 통째로 주지 말고, 곱게 간 땅콩버터를 물이나 이유식에 묽게 섞어 줘요.",
                        "새 음식을 처음 먹인 뒤 2시간 정도는 잘 지켜보고, 괜찮으면 꾸준히 먹여요.",
                        "심한 아토피피부염이 있거나 이미 음식 알레르기가 있다면 시작 전에 소아청소년과와 상의해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "알레르기 응급 신호",
                    text = "먹은 뒤 입술이나 얼굴이 붓거나, 숨쉬기 힘들거나 쌕쌕거릴 때, 반복해서 토하거나 온몸에 두드러기가 나고 축 처질 때는 바로 119에 전화하세요.",
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    text = "입 주변이 조금 붉어지거나 두드러기가 살짝 나는 등 가벼운 반응이 있었다면 그 음식을 멈추고 소아청소년과와 상의해요.",
                ),
            ),
        ),
        GuideSection(
            heading = "돌 전에는 주지 않아요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "꿀: 영아 보툴리누스증 위험이 있어 돌 전에는 익히거나 빵에 들어간 것도 주지 않아요.",
                        "생우유: 마시는 음료로는 돌 이후에 줘요. 요구르트, 치즈나 요리에 조금 넣는 것은 괜찮아요.",
                        "주스: 돌 전에는 필요 없어요.",
                        "소금, 설탕, 간장으로 간을 하지 않아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "질식 예방",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "반드시 똑바로 앉혀서, 어른이 옆에서 지켜볼 때만 먹여요. 누워서, 걸으면서, 차 안에서는 먹이지 않아요.",
                        "포도와 방울토마토는 세로로 4등분해요.",
                        "통견과류, 팝콘, 사탕, 젤리(특히 곤약젤리), 떡, 동그랗게 썬 소시지, 날 당근 같은 단단한 생채소는 피해요.",
                        "땅콩버터를 숟가락으로 떠서 그대로 주지 않아요.",
                        "켁켁거리며 뱉어 내려는 구역질은 스스로를 지키는 정상 반응이에요. 소리 없이 숨을 못 쉬는 것이 질식이에요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.EMERGENCY,
                    title = "질식이 의심될 때",
                    text = "기침이나 울음소리 없이 숨을 못 쉬고 얼굴이 파래지면 바로 119에 전화하고 등 두드리기와 가슴 밀어내기를 시작하세요. 방법은 '아기가 숨이 막혔을 때' 글에 있어요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "세계보건기구(WHO)",
        "미국소아과학회(AAP) HealthyChildren.org",
        "미국 국립알레르기·감염병연구소(NIAID) 땅콩 알레르기 예방 지침",
        "대한소아청소년과학회",
    ),
)
