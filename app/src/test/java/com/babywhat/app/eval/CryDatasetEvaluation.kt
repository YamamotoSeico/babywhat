package com.babywhat.app.eval

import com.babywhat.app.analysis.CareContext
import com.babywhat.app.analysis.Confidence
import com.babywhat.app.analysis.CryAnalysis
import com.babywhat.app.analysis.CryFeatureExtractor
import com.babywhat.app.analysis.CryFeatures
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.analysis.CryReasonEngine
import com.babywhat.app.analysis.LabeledSample
import com.babywhat.app.analysis.PersonalModel
import org.junit.Assume
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.sqrt

/**
 * 공개 울음 데이터셋으로 울음 분석 엔진을 검증한다. 평소 테스트에서는 건너뛴다.
 *
 * 실행 (PowerShell):
 *   $env:BABYWHAT_DATASETS = "$PWD\datasets"   # 프로젝트 폴더에서 실행
 *   .\gradlew.bat :app:testDebugUnitTest --tests "*CryDatasetEvaluation*"
 * 결과: app/build/reports/cry-eval/report.md, clips.csv
 *
 * 데이터 배치 (각 폴더 안에 WAV 파일):
 *   datasets/donateacry-corpus/donateacry_corpus_cleaned_and_updated_data/(라벨 폴더)
 *   datasets/esc50/(클래스 폴더: crying_baby, cat, laughing, coughing)
 */
class CryDatasetEvaluation {
    private val root = System.getenv("BABYWHAT_DATASETS")?.let(::File)?.takeIf { it.isDirectory }
    private val extractor = CryFeatureExtractor()
    private val engine = CryReasonEngine()

    private class Clip(val file: File, val label: String, val ageDays: Int?)

    private class Outcome(val clip: Clip, val sampleRate: Int, val features: CryFeatures, val analysis: CryAnalysis) {
        val detected get() = features.cryDetected
        val top1 get() = analysis.ranked[0].reason
        val top2 get() = analysis.ranked.take(2).map { it.reason }
    }

    /** donateacry 라벨 → 앱의 울음 이유. 배앓이(belly_pain)는 '가스·배앓이'로 본다. */
    private val labelToReason = linkedMapOf(
        "hungry" to CryReason.HUNGRY,
        "tired" to CryReason.TIRED,
        "discomfort" to CryReason.DISCOMFORT,
        "belly_pain" to CryReason.GAS,
        "burping" to CryReason.BURP,
    )

    /** 파일 이름의 월령 태그 → 생후 일수(구간 중간값). */
    private val ageTagDays = mapOf("04" to 14, "48" to 42, "26" to 120, "72" to 450, "22" to 900)

    @Test
    fun evaluate() {
        val datasets = root
        Assume.assumeTrue("BABYWHAT_DATASETS가 없어 검증을 건너뜀", datasets != null)
        datasets!!
        val outDir = File("build/reports/cry-eval").apply { mkdirs() }
        val md = StringBuilder()
        md.appendLine("# 울음 분석 검증 결과 (자동 생성)").appendLine()

        val donate = File(datasets, "donateacry-corpus/donateacry_corpus_cleaned_and_updated_data")
        val outcomes = if (donate.isDirectory) analyzeDonateACry(donate) else emptyList()
        if (outcomes.isNotEmpty()) {
            reportDonateACry(outcomes, md)
            writeCsv(outcomes, File(outDir, "clips.csv"))
        } else {
            md.appendLine("donateacry 데이터가 없어요: $donate").appendLine()
        }

        val esc = File(datasets, "esc50")
        if (esc.isDirectory) reportEsc50(esc, md, outcomes.filter { it.detected }.map { it.features })

        File(outDir, "report.md").writeText(md.toString())
        println(md)
    }

    private fun analyzeDonateACry(dir: File): List<Outcome> {
        val ageRegex = Regex("""-[mf]-(\d\d)-[a-z]{2}\.wav$""")
        val clips = labelToReason.keys.flatMap { label ->
            File(dir, label).listFiles { f -> f.extension.equals("wav", ignoreCase = true) }.orEmpty().sortedBy { it.name }.map { f ->
                Clip(f, label, ageRegex.find(f.name)?.groupValues?.get(1)?.let { ageTagDays[it] })
            }
        }
        return clips.map { clip ->
            val wav = WavReader.read(clip.file)
            val features = extractor.extract(wav.samples, wav.sampleRate)
            Outcome(clip, wav.sampleRate, features, engine.analyze(features, contextFor(clip)))
        }
    }

    /** 육아 기록 없이 월령만 아는 상황 (정오 기준이라 저녁 산통 가중치는 빠진다). */
    private fun contextFor(clip: Clip) = CareContext(
        ageDays = clip.ageDays,
        hourOfDay = 12,
        minutesSinceFeed = null,
        lastFeedSummary = null,
        minutesAwake = null,
        sleepingNow = false,
        minutesSinceDiaper = null,
    )

    private fun reportDonateACry(all: List<Outcome>, md: StringBuilder) {
        val labels = labelToReason.keys.toList()
        val byLabel = all.groupBy { it.clip.label }
        val detected = all.filter { it.detected }

        md.appendLine("## 1. donateacry-corpus (원인 라벨 457개, 부모가 직접 태그)").appendLine()
        md.appendLine("- 샘플레이트: " + all.groupingBy { it.sampleRate }.eachCount().entries.joinToString { "${it.key}Hz ${it.value}개" })
        md.appendLine("- 길이: 중앙값 ${fmt(all.map { it.features.durationSec }.median())}초")
        md.appendLine("- 분석 조건: 소리 + 월령만 사용 (육아 기록 없음, 정오 기준)").appendLine()

        md.appendLine("### 1-1. 울음 감지율 (모두 실제 울음)").appendLine()
        md.appendLine("| 라벨 | 감지 | 미감지 원인(울음 단위 0개 / 총 울음 0.8초 미만) |").appendLine("|---|---|---|")
        labels.forEach { label ->
            val group = byLabel[label].orEmpty()
            val missed = group.filter { !it.detected }
            md.appendLine("| $label | ${ratio(group.count { it.detected }, group.size)} | ${missed.count { it.features.cryUnitCount == 0 }} / ${missed.count { it.features.cryUnitCount > 0 }} |")
        }
        md.appendLine("| **전체** | **${ratio(detected.size, all.size)}** | |").appendLine()

        md.appendLine("### 1-2. 원인 추정 정확도").appendLine()
        val recalls = labels.map { label ->
            val group = byLabel[label].orEmpty()
            label to group.count { it.detected && it.top1 == labelToReason[label] }.toDouble() / group.size
        }
        val top1All = all.count { it.detected && it.top1 == labelToReason[it.clip.label] }
        val top1Det = detected.count { it.top1 == labelToReason[it.clip.label] }
        val top2Det = detected.count { labelToReason[it.clip.label] in it.top2 }
        md.appendLine("| 지표 | 엔진 | 항상 '배고파요' | 무작위(7가지 중 1) |").appendLine("|---|---|---|---|")
        md.appendLine("| 1순위 정확도 (전체, 미감지=오답) | ${ratio(top1All, all.size)} | ${ratio(byLabel["hungry"].orEmpty().size, all.size)} | 14% |")
        md.appendLine("| 1순위 정확도 (감지된 것만) | ${ratio(top1Det, detected.size)} | | |")
        md.appendLine("| 2순위 안에 정답 (감지된 것만) | ${ratio(top2Det, detected.size)} | | 29% |")
        md.appendLine("| 균형 정확도 (라벨별 재현율 평균) | ${pct(recalls.map { it.second }.average())} | 20% | 14% |").appendLine()

        md.appendLine("라벨별 1순위 재현율 (미감지 포함):").appendLine()
        md.appendLine("| 라벨 | 앱의 이유 | 1순위 맞음 | 2순위 안 |").appendLine("|---|---|---|---|")
        labels.forEach { label ->
            val group = byLabel[label].orEmpty()
            val reason = labelToReason.getValue(label)
            md.appendLine("| $label | ${reason.label} | ${ratio(group.count { it.detected && it.top1 == reason }, group.size)} | ${ratio(group.count { it.detected && reason in it.top2 }, group.size)} |")
        }
        val belly = byLabel["belly_pain"].orEmpty()
        md.appendLine().appendLine("배앓이를 '가스' 또는 '아파요'로 답하면 맞은 것으로 볼 때: ${ratio(belly.count { it.detected && it.top1 in setOf(CryReason.GAS, CryReason.PAIN) }, belly.size)}").appendLine()

        md.appendLine("### 1-3. 혼동 행렬 (행: 실제 라벨, 열: 엔진의 1순위)").appendLine()
        val columns = CryReason.entries
        md.appendLine("| 실제 \\ 추정 | " + columns.joinToString(" | ") { it.label } + " | 미감지 |")
        md.appendLine("|---|" + columns.joinToString("") { "---|" } + "---|")
        labels.forEach { label ->
            val group = byLabel[label].orEmpty()
            md.appendLine("| $label | " + columns.joinToString(" | ") { r -> group.count { it.detected && it.top1 == r }.toString() } + " | ${group.count { !it.detected }} |")
        }
        md.appendLine()

        md.appendLine("### 1-4. 이유별 점수의 변별력 (AUC, 감지된 울음만)").appendLine()
        md.appendLine("엔진이 매긴 해당 이유의 확률로 그 라벨 울음과 나머지를 얼마나 잘 가르는지예요. 0.5는 동전 던지기와 같아요.").appendLine()
        md.appendLine("| 라벨 | 양성 수 | AUC |").appendLine("|---|---|---|")
        labels.forEach { label ->
            val reason = labelToReason.getValue(label)
            val pos = detected.filter { it.clip.label == label }.map { it.analysis.scoreOf(reason).probability }
            val neg = detected.filter { it.clip.label != label }.map { it.analysis.scoreOf(reason).probability }
            md.appendLine("| $label (${reason.label}) | ${pos.size} | ${fmt(auc(pos, neg))} |")
        }
        md.appendLine()

        md.appendLine("### 1-5. 확신도와 통증 경고").appendLine()
        md.appendLine("| 확신도 | 개수 | 1순위 정확도 |").appendLine("|---|---|---|")
        Confidence.entries.forEach { c ->
            val group = detected.filter { it.analysis.confidence == c }
            md.appendLine("| ${c.label} | ${group.size} | ${ratio(group.count { it.top1 == labelToReason[it.clip.label] }, group.size)} |")
        }
        md.appendLine().appendLine("| 라벨 | 통증 경고가 뜬 비율 |").appendLine("|---|---|")
        labels.forEach { label ->
            val group = byLabel[label].orEmpty()
            md.appendLine("| $label | ${ratio(group.count { it.analysis.painAlert }, group.size)} |")
        }
        md.appendLine()

        md.appendLine("### 1-6. 특징값 분포 (감지된 울음의 라벨별 중앙값)").appendLine()
        val featureNames = featureColumns.map { it.first }
        md.appendLine("| 라벨 | n | " + featureNames.joinToString(" | ") + " |")
        md.appendLine("|---|---|" + featureNames.joinToString("") { "---|" })
        labels.forEach { label ->
            val group = detected.filter { it.clip.label == label }
            md.appendLine("| $label | ${group.size} | " + featureColumns.joinToString(" | ") { (_, get) -> fmt(group.map { get(it.features) }.filter { it.isFinite() }.median()) } + " |")
        }
        md.appendLine().appendLine("라벨 대 나머지 AUC (0.5에서 멀수록 그 특징이 라벨을 가르는 데 쓸모 있음):").appendLine()
        md.appendLine("| 라벨 | " + featureNames.joinToString(" | ") + " |")
        md.appendLine("|---|" + featureNames.joinToString("") { "---|" })
        labels.forEach { label ->
            md.appendLine("| $label | " + featureColumns.joinToString(" | ") { (_, get) ->
                val pos = detected.filter { it.clip.label == label }.map { get(it.features) }.filter { it.isFinite() }
                val neg = detected.filter { it.clip.label != label }.map { get(it.features) }.filter { it.isFinite() }
                fmt(auc(pos, neg))
            } + " |")
        }
        md.appendLine()

        md.appendLine("### 1-7. 소리 규칙 가중치에 따른 변화").appendLine()
        md.appendLine("앱 기본값은 ${CryReasonEngine.DEFAULT_SOUND_WEIGHT}예요. 1.0이 처음 설계한 규칙 그대로예요.").appendLine()
        md.appendLine("| 소리 가중치 | 1순위 정확도 | 균형 정확도 | 이유별 AUC 평균 | '어딘가 아파요' 1순위 | '단서가 부족해요' |")
        md.appendLine("|---|---|---|---|---|---|")
        listOf(1.0, 0.5, CryReasonEngine.DEFAULT_SOUND_WEIGHT, 0.0).distinct().forEach { w ->
            val e = CryReasonEngine(soundWeight = w)
            val analyses = all.map { o -> o to e.analyze(o.features, contextFor(o.clip)) }
            val correct = analyses.count { (o, a) -> o.detected && a.top.reason == labelToReason[o.clip.label] }
            val balanced = labels.map { label ->
                val group = analyses.filter { it.first.clip.label == label }
                group.count { (o, a) -> o.detected && a.top.reason == labelToReason[label] }.toDouble() / group.size
            }.average()
            val det = analyses.filter { it.first.detected }
            val meanAuc = labels.map { label ->
                val reason = labelToReason.getValue(label)
                auc(
                    det.filter { it.first.clip.label == label }.map { it.second.scoreOf(reason).probability },
                    det.filter { it.first.clip.label != label }.map { it.second.scoreOf(reason).probability },
                )
            }.filter { it.isFinite() }.average()
            md.appendLine(
                "| $w | ${ratio(correct, all.size)} | ${pct(balanced)} | ${fmt(meanAuc)} | " +
                    "${ratio(det.count { it.second.top.reason == CryReason.PAIN }, det.size)} | " +
                    "${ratio(det.count { it.second.confidence == Confidence.LOW }, det.size)} |",
            )
        }
        md.appendLine()

        md.appendLine("### 1-8. 같은 특징으로 학습한 단순 분류기 (leave-one-out 교차 검증)").appendLine()
        md.appendLine("엔진 규칙이 아니라 데이터로 학습해도 이 특징들로 라벨을 가를 수 있는지 보는 기준선이에요.").appendLine()
        val vectors = detected.map { it.features.toVector() }
        val truth = detected.map { it.clip.label }
        val learners = listOf(
            "최근접 중심" to looPredict(vectors, truth, ::nearestCentroid),
            "클래스 가중 7-NN" to looPredict(vectors, truth) { tr, lb, x -> weightedKnn(tr, lb, x, 7) },
        )
        md.appendLine("| 분류기 | 균형 정확도 | " + labels.joinToString(" | ") + " |")
        md.appendLine("|---|---|" + labels.joinToString("") { "---|" })
        learners.forEach { (name, predicted) ->
            val perLabel = labels.map { label ->
                val idx = truth.indices.filter { truth[it] == label }
                idx.count { predicted[it] == label } to idx.size
            }
            val balanced = perLabel.filter { it.second > 0 }.map { it.first.toDouble() / it.second }.average()
            md.appendLine("| $name | ${pct(balanced)} | " + perLabel.joinToString(" | ") { ratio(it.first, it.second) } + " |")
        }
        md.appendLine()
        md.appendLine("주의: 같은 아기(앱 설치)의 울음이 학습과 평가에 함께 들어가서 실제보다 좋게 나올 수 있어요. 예를 들어 배앓이 16개 중 8개가 한 아기의 울음이에요.").appendLine()

        md.appendLine("### 1-9. 같은 아기 안에서의 학습 (우리 아기 패턴)").appendLine()
        md.appendLine("파일 이름의 앱 설치 ID로 같은 아기를 묶었어요. 울음이 4개 이상이고 라벨이 2가지 이상인 아기만 써요. 각 울음을 그 아기의 나머지 울음으로 학습한 '우리 아기 패턴'으로 추정해요.").appendLine()
        val babies = detected.groupBy { it.clip.file.name.take(36).lowercase() }
            .filter { (_, list) -> list.size >= 4 && list.map { it.clip.label }.distinct().size >= 2 }
        var clipsTested = 0
        var personalHits = 0
        var majorityHits = 0
        babies.values.forEach { list ->
            list.forEachIndexed { i, o ->
                val others = list.filterIndexed { j, _ -> j != i }
                val model = PersonalModel(others.map { LabeledSample(it.features.toVector(), labelToReason.getValue(it.clip.label)) })
                val truth = labelToReason.getValue(o.clip.label)
                val predicted = engine.analyze(o.features, contextFor(o.clip), model).top.reason
                val majority = others.groupingBy { it.clip.label }.eachCount().maxBy { it.value }.key
                clipsTested++
                if (predicted == truth) personalHits++
                if (labelToReason[majority] == truth) majorityHits++
            }
        }
        md.appendLine("| 아기 수 | 울음 수 | 우리 아기 패턴 적용 1순위 정확도 | 기준선: 이 아기가 가장 자주 운 이유 |")
        md.appendLine("|---|---|---|---|")
        md.appendLine("| ${babies.size} | $clipsTested | ${ratio(personalHits, clipsTested)} | ${ratio(majorityHits, clipsTested)} |")
        md.appendLine()
    }

    private fun reportEsc50(dir: File, md: StringBuilder, donateCries: List<CryFeatures>) {
        md.appendLine("## 2. ESC-50 일부 (울음 감지 / 오탐)").appendLine()
        md.appendLine("| 클래스 | 울음으로 감지 | 의미 |").appendLine("|---|---|---|")
        val detectedByClass = linkedMapOf<String, List<CryFeatures>>()
        dir.listFiles { f -> f.isDirectory }.orEmpty().sortedBy { it.name }.forEach { classDir ->
            val files = classDir.listFiles { f -> f.extension.equals("wav", ignoreCase = true) }.orEmpty()
            val features = files.map { f ->
                val wav = WavReader.read(f)
                extractor.extract(wav.samples, wav.sampleRate)
            }
            val hits = features.filter { it.cryDetected }
            detectedByClass[classDir.name] = hits
            val meaning = if (classDir.name == "crying_baby") "감지율 (높을수록 좋음)" else "오탐률 (낮을수록 좋음)"
            md.appendLine("| ${classDir.name} | ${ratio(hits.size, files.size)} | $meaning |")
        }
        md.appendLine()

        md.appendLine("울음으로 감지된 소리들의 특징 (10% / 50% / 90% 백분위):").appendLine()
        val columns: List<Pair<String, (CryFeatures) -> Double>> = listOf(
            "F0(Hz)" to { f -> f.medianF0 },
            "단위길이" to { f -> f.meanUnitSec },
            "최장단위" to { f -> f.longestUnitSec },
            "총울음초" to { f -> f.totalCrySec },
            "분당단위" to { f -> f.unitsPerMinute },
            "유성비" to { f -> f.voicedRatio },
            "F0변동" to { f -> f.f0Variability },
        )
        md.appendLine("| 소리 | n | " + columns.joinToString(" | ") { it.first } + " |")
        md.appendLine("|---|---|" + columns.joinToString("") { "---|" })
        val rows = linkedMapOf("donateacry 울음" to donateCries) + detectedByClass
        rows.forEach { (name, list) ->
            md.appendLine("| $name | ${list.size} | " + columns.joinToString(" | ") { (_, get) ->
                val values = list.map(get).filter { it.isFinite() }
                listOf(0.1, 0.5, 0.9).joinToString(" / ") { q -> fmt(values.quantile(q), if (get == columns[0].second) 0 else 2) }
            } + " |")
        }
        md.appendLine()
    }

    private fun List<Double>.quantile(q: Double): Double {
        if (isEmpty()) return Double.NaN
        val s = sorted()
        val idx = (q * (s.size - 1)).coerceIn(0.0, (s.size - 1).toDouble())
        val lo = idx.toInt()
        val hi = minOf(lo + 1, s.size - 1)
        return s[lo] + (s[hi] - s[lo]) * (idx - lo)
    }

    private val featureColumns: List<Pair<String, (CryFeatures) -> Double>> = listOf(
        "F0(Hz)" to { f -> f.medianF0 },
        "F0변동" to { f -> f.f0Variability },
        "고음비율" to { f -> f.hyperphonationRatio },
        "세기" to { f -> f.loudness },
        "세기변화" to { f -> f.intensitySlopeDbPerSec },
        "단위길이" to { f -> f.meanUnitSec },
        "쉼길이" to { f -> f.meanPauseSec },
        "리듬" to { f -> f.rhythmRegularity },
        "분당단위" to { f -> f.unitsPerMinute },
        "거칠기" to { f -> f.spectralFlatness },
        "시작급함" to { f -> f.onsetSharpness },
        "유성비" to { f -> f.voicedRatio },
    )

    private fun writeCsv(outcomes: List<Outcome>, file: File) {
        val header = listOf("file", "label", "ageDays", "sampleRate", "detected", "top1", "top2", "confidence", "painAlert") +
            CryReason.entries.map { "p_${it.name}" } + featureColumns.map { it.first }
        file.bufferedWriter().use { w ->
            w.appendLine(header.joinToString(","))
            outcomes.forEach { o ->
                val cells = listOf(
                    o.clip.file.name, o.clip.label, o.clip.ageDays?.toString().orEmpty(), o.sampleRate.toString(),
                    o.detected.toString(), o.top1.name, o.top2[1].name, o.analysis.confidence.name, o.analysis.painAlert.toString(),
                ) + CryReason.entries.map { fmt(o.analysis.scoreOf(it).probability, 4) } +
                    featureColumns.map { (_, get) -> fmt(get(o.features), 4) }
                w.appendLine(cells.joinToString(","))
            }
        }
    }

    // ---- 통계 도우미 ----

    private fun auc(pos: List<Double>, neg: List<Double>): Double {
        if (pos.isEmpty() || neg.isEmpty()) return Double.NaN
        var wins = 0.0
        for (p in pos) for (n in neg) wins += if (p > n) 1.0 else if (p == n) 0.5 else 0.0
        return wins / (pos.size.toDouble() * neg.size)
    }

    private fun List<Double>.median(): Double {
        if (isEmpty()) return Double.NaN
        val s = sorted()
        return if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2
    }

    private fun looPredict(
        vectors: List<DoubleArray>,
        labels: List<String>,
        classify: (List<DoubleArray>, List<String>, DoubleArray) -> String,
    ): List<String> = vectors.indices.map { i ->
        val trainIdx = vectors.indices.filter { it != i }
        val train = trainIdx.map { vectors[it] }
        val dims = vectors[i].size
        val mean = DoubleArray(dims) { j -> train.sumOf { it[j] } / train.size }
        val std = DoubleArray(dims) { j ->
            sqrt(train.sumOf { (it[j] - mean[j]) * (it[j] - mean[j]) } / train.size).takeIf { it > 1e-9 } ?: 1.0
        }
        fun z(v: DoubleArray) = DoubleArray(dims) { j -> (v[j] - mean[j]) / std[j] }
        classify(train.map(::z), trainIdx.map { labels[it] }, z(vectors[i]))
    }

    private fun nearestCentroid(train: List<DoubleArray>, labels: List<String>, x: DoubleArray): String =
        train.indices.groupBy { labels[it] }
            .mapValues { (_, idx) -> DoubleArray(x.size) { j -> idx.sumOf { train[it][j] } / idx.size } }
            .minBy { distance(it.value, x) }
            .key

    /** 이웃 표를 클래스 크기로 나눠서 적은 클래스도 뽑힐 수 있게 한다. */
    private fun weightedKnn(train: List<DoubleArray>, labels: List<String>, x: DoubleArray, k: Int): String {
        val counts = labels.groupingBy { it }.eachCount()
        return train.indices.sortedBy { distance(train[it], x) }.take(k)
            .groupBy { labels[it] }
            .mapValues { (label, idx) -> idx.size.toDouble() / counts.getValue(label) }
            .maxBy { it.value }
            .key
    }

    private fun distance(a: DoubleArray, b: DoubleArray): Double {
        var s = 0.0
        for (i in a.indices) s += (a[i] - b[i]) * (a[i] - b[i])
        return sqrt(s)
    }

    private fun fmt(x: Double, digits: Int = 2): String =
        if (x.isFinite()) String.format(Locale.US, "%.${digits}f", x) else "-"

    private fun pct(x: Double): String = if (x.isFinite()) "${String.format(Locale.US, "%.0f", x * 100)}%" else "-"

    private fun ratio(k: Int, n: Int): String = if (n == 0) "-" else "$k/$n (${pct(k.toDouble() / n)})"
}
