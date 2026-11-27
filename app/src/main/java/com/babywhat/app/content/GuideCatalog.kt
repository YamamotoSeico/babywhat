package com.babywhat.app.content

import com.babywhat.app.content.articles.careArticles
import com.babywhat.app.content.articles.cryingArticles
import com.babywhat.app.content.articles.developmentArticles
import com.babywhat.app.content.articles.diaperArticles
import com.babywhat.app.content.articles.feedingArticles
import com.babywhat.app.content.articles.healthArticles
import com.babywhat.app.content.articles.parentArticles
import com.babywhat.app.content.articles.sleepArticles

/** 육아 정보 콘텐츠 조회. 데이터는 처음 쓸 때 한 번만 만든다. */
object GuideCatalog {
    val articles: List<GuideArticle> by lazy {
        cryingArticles() + feedingArticles() + sleepArticles() + diaperArticles() +
            healthArticles() + developmentArticles() + careArticles() + parentArticles()
    }

    val vaccines: List<VaccineDose> by lazy { vaccineDoses().sortedWith(compareBy({ it.startDays }, { it.endDays })) }

    val milestones: List<MilestoneGroup> by lazy { milestoneGroups().sortedBy { it.ageMonths } }

    private val tips: List<AgeTip> by lazy { ageTips() }

    fun article(id: String): GuideArticle? = articles.firstOrNull { it.id == id }

    fun byCategory(category: GuideCategory?): List<GuideArticle> =
        if (category == null) articles else articles.filter { it.category == category }

    /** 지금 월령에 특히 필요한 글. 해당 기간이 좁은 글(그 시기에만 해당하는 글)을 먼저 보여 준다. */
    fun forAge(ageDays: Int, limit: Int = 5): List<GuideArticle> = articles
        .filter { ageDays in it.minAgeDays..it.maxAgeDays }
        .sortedBy { it.maxAgeDays - it.minAgeDays }
        .take(limit)

    fun tipsForAge(ageDays: Int, limit: Int = 3): List<AgeTip> = tips
        .filter { ageDays in it.fromDays..it.toDays }
        .sortedBy { it.toDays - it.fromDays }
        .take(limit)

    /**
     * 아직 접종 시기가 지나지 않은 회차 (접종 기록은 따로 관리하지 않는다).
     * 인플루엔자처럼 접종 기간이 1년 넘게 열려 있는 회차는 시작 후 두 달까지만 보여 줘서
     * 홈 화면 자리를 계속 차지하지 않게 한다. 전체 일정 화면에는 그대로 나온다.
     */
    fun upcomingVaccines(ageDays: Int, limit: Int = 4): List<VaccineDose> = vaccines
        .filter { it.endDays >= ageDays }
        .filter { it.endDays - it.startDays <= LONG_WINDOW_DAYS || ageDays <= it.startDays + 60 }
        .take(limit)

    private const val LONG_WINDOW_DAYS = 365

    fun search(query: String): List<GuideArticle> {
        val q = query.trim()
        if (q.isEmpty()) return articles
        return articles.filter { a ->
            a.title.contains(q, ignoreCase = true) ||
                a.summary.contains(q, ignoreCase = true) ||
                a.sections.any { s -> s.heading?.contains(q, ignoreCase = true) == true || s.blocks.any { it.plainText().contains(q, ignoreCase = true) } }
        }
    }

    private fun GuideBlock.plainText(): String = when (this) {
        is GuideBlock.Paragraph -> text
        is GuideBlock.Bullets -> items.joinToString(" ")
        is GuideBlock.Steps -> items.joinToString(" ")
        is GuideBlock.Callout -> listOfNotNull(title, text).joinToString(" ")
    }
}
