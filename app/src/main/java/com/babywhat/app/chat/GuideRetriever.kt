package com.babywhat.app.chat

import com.babywhat.app.content.GuideArticle
import com.babywhat.app.content.GuideBlock
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.content.MilestoneGroup
import com.babywhat.app.content.MindCare
import com.babywhat.app.content.VaccineDose
import kotlin.math.ln

/** 검색 단위: 글 한 섹션, 예방접종 한 시기, 발달 한 월령 등. */
data class GuideChunk(
    val id: String,
    val title: String,
    val text: String,
    /** 앱에서 열 수 있는 글 id (없으면 null). */
    val articleId: String?,
)

data class RetrievedChunk(val chunk: GuideChunk, val score: Double)

/**
 * 앱에 들어 있는 육아 정보를 휴대폰 안에서 검색한다 (RAG의 R).
 * 한국어는 띄어쓰기·조사 때문에 단어 단위 매칭이 약해서, 글자 2개 단위(bigram) BM25를 쓴다.
 */
class GuideRetriever(private val chunks: List<GuideChunk>) {
    private val k1 = 1.2
    private val b = 0.75
    private val docTerms: List<Map<String, Int>> = chunks.map { bigrams("${it.title} ${it.title} ${it.text}").groupingBy { g -> g }.eachCount() }
    private val docLengths = docTerms.map { it.values.sum().toDouble() }
    private val avgLength = docLengths.average().coerceAtLeast(1.0)
    private val docFreq: Map<String, Int> = docTerms.flatMap { it.keys }.groupingBy { it }.eachCount()

    /** id로 특정 자료를 꺼낸다 (위기 질문에 상담 기관 자료를 꼭 붙일 때 사용). */
    fun chunk(id: String): GuideChunk? = chunks.firstOrNull { it.id == id }

    fun search(query: String, limit: Int = 5): List<RetrievedChunk> {
        val terms = bigrams(query).distinct()
        if (terms.isEmpty()) return emptyList()
        val n = chunks.size.toDouble()
        // 질문 낱말 조각 중 최소 2개, 그리고 30% 이상이 겹쳐야 관련 있다고 본다 (한 낱말만 우연히 겹치는 것 방지)
        val minMatched = maxOf(2, (terms.size * 0.3).toInt())
        return chunks.indices.mapNotNull { i ->
            val tf = docTerms[i]
            var score = 0.0
            var matched = 0
            for (term in terms) {
                val f = tf[term] ?: continue
                val df = docFreq[term] ?: continue
                matched++
                val idf = ln(1 + (n - df + 0.5) / (df + 0.5))
                score += idf * f * (k1 + 1) / (f + k1 * (1 - b + b * docLengths[i] / avgLength))
            }
            if (matched < minMatched) null else RetrievedChunk(chunks[i], score)
        }
            .filter { it.score > MIN_SCORE }
            .sortedByDescending { it.score }
            .take(limit)
    }

    companion object {
        private const val MIN_SCORE = 1.0

        /** 한글·영문·숫자만 남기고 띄어쓰기를 없앤 뒤 2글자씩 자른다. */
        fun bigrams(text: String): List<String> {
            val words = text.lowercase().split(Regex("[^0-9a-z가-힣]+")).filter { it.isNotEmpty() }
            return words.flatMap { w -> if (w.length == 1) listOf(w) else (0 until w.length - 1).map { w.substring(it, it + 2) } }
        }

        /** 앱 콘텐츠 전체로 검색 색인을 만든다. */
        fun fromCatalog(): GuideRetriever = GuideRetriever(buildChunks())

        internal fun buildChunks(): List<GuideChunk> = buildList {
            GuideCatalog.articles.forEach { addAll(articleChunks(it)) }
            GuideCatalog.vaccines.groupBy { it.ageLabel }.forEach { (age, doses) -> add(vaccineChunk(age, doses)) }
            GuideCatalog.milestones.forEach { add(milestoneChunk(it)) }
            add(
                GuideChunk(
                    id = "mindcare-services",
                    title = "양육자 마음 돌보기 - 도움받을 수 있는 곳",
                    text = MindCare.services.joinToString("\n") { s ->
                        listOfNotNull(s.name, s.phone, s.hours, s.description).joinToString(" · ")
                    } + "\n앱의 '마음 돌보기' 화면에서 산후우울 자가검진(EPDS)과 1분 숨 고르기를 할 수 있다.",
                    articleId = null,
                ),
            )
        }

        private fun articleChunks(a: GuideArticle): List<GuideChunk> {
            val sections = a.sections.mapIndexed { i, s ->
                GuideChunk(
                    id = "${a.id}#$i",
                    title = listOfNotNull(a.title, s.heading).joinToString(" - "),
                    text = s.blocks.joinToString("\n") { it.plain() },
                    articleId = a.id,
                )
            }
            val summary = GuideChunk("${a.id}#summary", a.title, a.summary, a.id)
            return listOf(summary) + sections
        }

        private fun vaccineChunk(age: String, doses: List<VaccineDose>) = GuideChunk(
            id = "vaccine-$age",
            title = "국가예방접종 일정 - $age",
            text = doses.joinToString("\n") { d -> "${d.vaccine}(${d.code}) ${d.dose}" + (d.note?.let { " - $it" } ?: "") },
            articleId = "vaccination-guide",
        )

        private fun milestoneChunk(g: MilestoneGroup) = GuideChunk(
            id = "milestone-${g.ageMonths}",
            title = "발달 이정표 - 생후 ${g.ageMonths}개월",
            text = listOf(
                "사회성·정서" to g.social, "언어·의사소통" to g.language, "인지" to g.cognitive, "운동·신체" to g.movement,
            ).joinToString("\n") { (name, items) -> "$name: ${items.joinToString(", ")}" },
            articleId = "milestones-guide",
        )

        private fun GuideBlock.plain(): String = when (this) {
            is GuideBlock.Paragraph -> text
            is GuideBlock.Bullets -> items.joinToString("\n") { "- $it" }
            is GuideBlock.Steps -> items.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")
            is GuideBlock.Callout -> listOfNotNull(title, text).joinToString(": ")
        }
    }
}
