package com.babywhat.app.analysis

/**
 * 아기가 우는 이유. label은 "아기가 하고 싶은 말" 형태로 쓴다.
 * articleIds는 육아 정보 글(content/articles)의 id다.
 */
enum class CryReason(
    val label: String,
    val emoji: String,
    val description: String,
    val tips: List<String>,
    val articleIds: List<String>,
) {
    HUNGRY(
        label = "배고파요",
        emoji = "🍼",
        description = "배가 고파서 우는 것 같아요.",
        tips = listOf(
            "입맛을 다시거나 손을 빠는지, 고개를 돌려 젖을 찾는지 확인해 보세요.",
            "많이 울고 있다면 잠깐 안아서 진정시킨 뒤 먹이면 더 잘 먹어요.",
            "수유 중간과 수유 후에 트림을 시켜 주세요.",
            "울음은 배고픔의 늦은 신호예요. 다음에는 입맛 다시기 같은 이른 신호를 살펴보세요.",
        ),
        articleIds = listOf("hunger-cues"),
    ),
    TIRED(
        label = "졸려요",
        emoji = "😴",
        description = "졸린데 잠들기 어려워서 우는 것 같아요.",
        tips = listOf(
            "하품, 눈 비비기, 멍하게 한곳을 보는 행동은 졸림 신호예요.",
            "조명을 낮추고 조용하고 어두운 환경을 만들어 주세요.",
            "백색소음이나 부드러운 흔들기가 도움이 될 수 있어요.",
            "졸려 할 때 똑바로 눕혀서 잠들 기회를 주세요.",
        ),
        articleIds = listOf("sleep-cues-wake-windows", "safe-sleep"),
    ),
    DISCOMFORT(
        label = "불편해요",
        emoji = "🧷",
        description = "기저귀가 젖었거나, 덥거나 춥거나, 옷이 불편할 수 있어요.",
        tips = listOf(
            "기저귀가 젖었거나 대변을 봤는지 확인해 보세요.",
            "목 뒤나 가슴을 만져 보세요. 땀이 나면 더운 거고, 서늘하면 추운 거예요.",
            "옷 태그나 꽉 끼는 고무줄이 없는지, 머리카락이 손발가락에 감기지 않았는지 살펴보세요.",
            "자세를 바꿔 주거나 안아서 주변 환경을 바꿔 보세요.",
        ),
        articleIds = listOf("room-environment", "diaper-basics"),
    ),
    GAS(
        label = "배에 가스가 찼어요",
        emoji = "🌀",
        description = "배에 가스가 차거나 배앓이(영아 산통)로 불편한 것 같아요.",
        tips = listOf(
            "똑바로 눕히고 두 다리를 자전거 타듯 부드럽게 움직여 주세요.",
            "배꼽 주위를 시계 방향으로 부드럽게 마사지해 주세요.",
            "아기를 팔 위에 엎드리게 안아 배를 살짝 받쳐 주세요. 재울 때는 꼭 똑바로 눕혀요.",
            "수유 중간중간 트림을 시키고, 젖병 꼭지 구멍이 너무 크거나 작지 않은지 확인해 보세요.",
        ),
        articleIds = listOf("colic", "burping"),
    ),
    BURP(
        label = "트림하고 싶어요",
        emoji = "💨",
        description = "먹으면서 삼킨 공기 때문에 답답한 것 같아요.",
        tips = listOf(
            "어깨에 기대어 안고 등을 아래에서 위로 쓸어 올리거나 토닥여 주세요.",
            "무릎에 앉혀 손으로 턱과 가슴을 받치고, 몸을 살짝 앞으로 기울여 등을 토닥여 보세요.",
            "몇 분 해도 트림이 안 나오면 자세를 바꿔 다시 해 보세요.",
        ),
        articleIds = listOf("burping"),
    ),
    ATTENTION(
        label = "안아주세요",
        emoji = "🤗",
        description = "엄마 아빠의 품과 관심이 필요한 것 같아요.",
        tips = listOf(
            "안아 주고 눈을 맞추며 다정하게 말을 걸어 주세요.",
            "맨살을 맞대고 안아 주는 캥거루 케어는 아기를 안정시키는 데 효과적이에요.",
            "아기띠로 안고 천천히 걷거나 창밖 풍경을 보여 주세요.",
            "어린 아기를 자주 안아 준다고 버릇이 나빠지지 않아요.",
        ),
        articleIds = listOf("soothing-5s"),
    ),
    PAIN(
        label = "어딘가 아파요",
        emoji = "🩹",
        description = "평소와 다른 날카로운 울음이에요. 아픈 곳이 있는지 살펴봐 주세요.",
        tips = listOf(
            "체온을 재 보세요. 생후 3개월 미만인데 38℃ 이상이면 바로 진료를 받아야 해요.",
            "손가락·발가락에 머리카락이 감겼는지, 피부에 상처나 발진이 있는지 살펴보세요.",
            "구토, 설사, 처짐, 숨쉬기 힘들어함이 함께 있는지 확인하세요.",
            "평소와 다른 울음이 달래도 계속되면 소아청소년과 진료를 받으세요.",
        ),
        articleIds = listOf("fever", "emergency-signs"),
    ),
}
