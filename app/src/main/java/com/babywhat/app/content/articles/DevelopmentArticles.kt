package com.babywhat.app.content.articles

import com.babywhat.app.content.*
import com.babywhat.app.content.GuideBlock.Bullets
import com.babywhat.app.content.GuideBlock.Callout
import com.babywhat.app.content.GuideBlock.Paragraph
import com.babywhat.app.content.GuideBlock.Steps

/** 발달·놀이 카테고리 글. 글 하나당 private 함수 하나 (JVM 메서드 64KB 제한). */
internal fun developmentArticles(): List<GuideArticle> = listOf(
    tummyTime(),
    milestonesGuide(),
    playByAge(),
)

private fun tummyTime() = GuideArticle(
    id = "tummy-time",
    category = GuideCategory.DEVELOPMENT,
    title = "터미타임 (엎드려 놀기)",
    summary = "깨어 있을 때 어른이 지켜보는 가운데 엎드려 노는 시간은 목과 어깨 힘을 키우고 뒤통수가 납작해지는 것을 줄여요. 퇴원한 뒤 첫 주부터 짧게 시작해요.",
    minAgeDays = 0,
    maxAgeDays = 180,
    sections = listOf(
        GuideSection(
            heading = "왜 필요한가요",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "목, 어깨, 팔, 등 근육이 튼튼해져 뒤집기, 기기, 앉기의 바탕이 돼요.",
                        "늘 등을 대고 자는 아기의 뒤통수 한쪽이 납작해지는 것을 줄여 줘요.",
                        "세상을 다른 각도에서 보면서 호기심이 자라요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "얼마나, 언제",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "퇴원 후 첫 주부터 시작해요. 처음엔 한 번에 2~3분씩, 하루 2~3번이면 충분해요.",
                        "조금씩 늘려 하루 합계 30분 이상을 목표로 해요.",
                        "기저귀를 갈거나 낮잠에서 깬 뒤처럼 기분이 좋을 때 해요. 먹은 직후는 피해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "쉽게 시작하는 방법",
            blocks = listOf(
                Steps(
                    items = listOf(
                        "어른이 비스듬히 기대 누운 채 가슴 위에 아기를 엎드리게 올리고, 눈을 맞추며 이야기해요.",
                        "어른 무릎 위에 엎드리게 하고 등을 부드럽게 토닥여요.",
                        "바닥 매트에서 어른도 엎드려 아기 눈높이에서 얼굴을 보여 줘요.",
                        "돌돌 만 수건을 가슴 아래에 받쳐 팔로 버티기 쉽게 해 줘요. 이때는 꼭 바로 옆에서 지켜봐요.",
                        "거울, 흑백 그림책, 딸랑이로 고개를 드는 걸 응원해요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "싫어하면 짧게, 자주 해요. 30초라도 괜찮아요. 우는 건 실패가 아니라 연습 중이라는 뜻이에요.",
                ),
            ),
        ),
        GuideSection(
            heading = "안전 수칙",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "반드시 깨어 있을 때, 어른이 바로 옆에서 지켜볼 때만 해요.",
                        "졸려하면 바로 등을 대고 아기 침대에 눕혀요.",
                        "푹신한 이불이나 소파가 아닌 단단하고 평평한 바닥에서 해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "뒤통수 모양과 고개 방향",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "잘 때 머리 방향을 번갈아 바꿔 주세요. 침대 머리 쪽과 발 쪽을 번갈아 눕히면 쉬워요.",
                        "카시트, 바운서, 흔들의자에 오래 앉혀 두지 않아요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "진료를 받아요",
                    text = "고개를 늘 한쪽으로만 돌리거나, 목에 멍울이 만져지거나, 뒤통수 한쪽이 눈에 띄게 납작해지면 소아청소년과 진료를 받아요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국소아과학회(AAP) HealthyChildren.org",
        "세계보건기구(WHO) 5세 미만 신체활동·좌식행동·수면 지침",
        "대한소아청소년과학회",
    ),
)

private fun milestonesGuide() = GuideArticle(
    id = "milestones-guide",
    category = GuideCategory.DEVELOPMENT,
    title = "발달 이정표 보는 법",
    summary = "발달 이정표는 또래 아이 대부분이 그 나이까지 할 수 있는 것들이에요. 아기마다 속도는 다르지만, 걱정이 되면 기다리기보다 일찍 상담하는 것이 좋아요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "이정표 읽는 법",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "이 앱의 발달 이정표는 미국 질병통제예방센터(CDC)의 2022년 개정 체크리스트를 바탕으로 해요.",
                        "각 항목은 그 나이 아이의 75% 이상이 할 수 있는 것들이에요. 그래서 평균보다 조금 여유 있는 기준이에요.",
                        "사회성·정서, 언어·의사소통, 인지, 운동·신체의 네 영역으로 나눠 봐요.",
                        "아기마다 발달 속도와 순서는 달라요. 다만 그 나이 항목을 하지 못한다면 '좀 더 기다려 보자'보다 의사와 상의하는 게 좋아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이른둥이는 교정 나이로",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "37주 전에 태어난 아기는 보통 만 2세까지 교정 나이로 발달을 봐요.",
                        "교정 나이 = 실제 나이 - (40주 - 태어난 주수)",
                        "예를 들어 32주에 태어나 지금 생후 6개월이면, 8주(약 2개월) 일찍 태어났으니 교정 나이는 약 4개월이에요.",
                        "영유아건강검진이나 진료 때 교정 나이로 보는지 함께 확인해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "이럴 땐 의사와 상의해요",
            blocks = listOf(
                Callout(
                    kind = CalloutKind.WARNING,
                    title = "기다리지 말고 상담해요",
                    text = "어느 나이든 할 줄 알던 말이나 행동을 못 하게 될 때, 그 나이 이정표 여러 개를 하지 못할 때, 이름을 불러도 반응이 거의 없거나 눈 맞춤이 드물 때, 소리에 반응하지 않을 때, 몸 한쪽만 쓰거나 몸이 너무 뻣뻣하거나 축 늘어질 때는 소아청소년과에 상담하세요.",
                ),
                Paragraph(
                    text = "부모의 걱정은 중요한 정보예요. '조금 더 지켜보자'는 말에 마음이 놓이지 않으면 다시 물어봐도 괜찮아요.",
                ),
            ),
        ),
        GuideSection(
            heading = "발달을 돕는 일상",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "눈을 맞추고 말을 걸고, 아기가 내는 소리에 대답해 주세요.",
                        "매일 책을 읽어 주고 노래를 불러 주세요.",
                        "엎드려 놀기, 기기, 걷기를 마음껏 할 수 있는 안전한 공간을 마련해요.",
                        "만 2세 전에는 영상통화 말고는 화면 노출을 피하는 게 좋아요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "도움받을 곳",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "영유아건강검진의 발달선별검사(K-DST)를 빠뜨리지 않고 받아요.",
                        "소아청소년과, 보건소, 발달 클리닉에서 상담할 수 있어요.",
                        "조건에 따라 발달 정밀검사비나 발달재활서비스 지원이 있으니 보건소나 주민센터에 물어보세요.",
                    ),
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국 질병통제예방센터(CDC) Learn the Signs. Act Early.",
        "미국소아과학회(AAP) HealthyChildren.org",
        "국민건강보험공단 영유아건강검진",
    ),
)

private fun playByAge() = GuideArticle(
    id = "play-by-age",
    category = GuideCategory.DEVELOPMENT,
    title = "월령별 놀이",
    summary = "아기에게 가장 좋은 장난감은 눈을 맞추고 말을 걸어 주는 부모예요. 월령에 맞는 간단한 놀이로 발달을 도와요.",
    minAgeDays = 0,
    maxAgeDays = 1095,
    sections = listOf(
        GuideSection(
            heading = "0~3개월",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "20~30cm 거리에서 얼굴을 보여 주며 말을 걸고 웃어 주기",
                        "아기가 옹알이하면 따라 하며 대답하기",
                        "흑백이나 선명한 색 그림을 천천히 움직여 눈으로 따라오게 하기",
                        "엎드려 놀기(터미타임)",
                        "노래 불러 주기, 손발을 부드럽게 마사지하기",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "4~6개월",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "딸랑이나 말랑한 장난감을 잡고 흔들게 하기",
                        "거울을 보며 표정 놀이하기",
                        "누워서 손발 잡고 놀기, 뒤집기 응원하기",
                        "두꺼운 보드북 그림책 함께 보기",
                        "소리 주고받기: 아기가 '아~' 하면 '아~' 하고 대답해요.",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "7~12개월",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "까꿍 놀이, 수건 밑에 장난감을 숨겼다 찾기",
                        "컵 쌓기, 블록 두드리기, 통에 넣었다 빼기",
                        "짝짜꿍, 빠이빠이 같은 손동작 노래",
                        "기고 잡고 일어서기 좋은 안전한 공간 만들기",
                        "물건 이름을 말해 주며 손가락으로 가리키기",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "12~24개월",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "밀고 끄는 장난감, 공 굴리기와 공 차기",
                        "굵은 크레용으로 끼적이기",
                        "인형에게 밥 주기, 전화 놀이 같은 흉내 놀이",
                        "모양 맞추기, 2~3조각 퍼즐",
                        "몸 부위 이름 말하기, 그림책 속 물건 가리키기",
                        "산책하며 보이는 것에 이름 붙여 주기",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "24~36개월",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "병원 놀이, 가게 놀이, 요리 놀이 같은 역할 놀이",
                        "블록으로 탑 쌓기, 점토 놀이, 그리기",
                        "색깔과 모양별로 나누기",
                        "두 발로 뛰기, 공 던지기, 세발자전거 같은 몸 놀이",
                        "차례 지키는 놀이, 장난감 정리처럼 집안일 돕기",
                    ),
                ),
            ),
        ),
        GuideSection(
            heading = "놀이 안전과 화면 시간",
            blocks = listOf(
                Bullets(
                    items = listOf(
                        "휴지심 구멍을 통과할 만큼 작은 장난감은 만 3세 전에는 주지 않아요.",
                        "건전지가 든 장난감은 건전지 뚜껑이 나사로 단단히 잠겨 있는지 확인해요.",
                        "만 2세 전에는 영상통화 말고는 화면 노출을 피하고, 2세 이후에도 하루 1시간 이내로 어른과 함께 봐요.",
                    ),
                ),
                Callout(
                    kind = CalloutKind.TIP,
                    text = "놀이가 길 필요는 없어요. 기저귀를 갈 때, 목욕할 때 말을 걸어 주는 짧은 순간도 훌륭한 놀이예요.",
                ),
            ),
        ),
    ),
    sources = listOf(
        "미국 질병통제예방센터(CDC) Learn the Signs. Act Early.",
        "미국소아과학회(AAP) HealthyChildren.org",
        "세계보건기구(WHO) 5세 미만 신체활동·좌식행동·수면 지침",
    ),
)
