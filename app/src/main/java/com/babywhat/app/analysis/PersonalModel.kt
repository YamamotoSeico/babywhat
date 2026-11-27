package com.babywhat.app.analysis

import kotlin.math.min
import kotlin.math.sqrt

/** 부모가 "실제 이유"를 확인해 준 이전 울음. */
class LabeledSample(val vector: DoubleArray, val label: CryReason)

/**
 * 우리 아기 맞춤 학습: 부모가 확인해 준 이전 울음들 중 지금 울음과 가장 비슷한 것(k-최근접 이웃)을 찾아
 * 그때의 실제 이유에 가중치를 준다. 확인된 울음이 쌓일수록, 그리고 비슷할수록 영향이 커진다.
 */
class PersonalModel(samples: List<LabeledSample>) {
    private val samples = samples.toList()

    val sampleCount: Int get() = samples.size

    fun evidence(vector: DoubleArray): List<Evidence> {
        val usable = samples.filter { it.vector.size == vector.size }
        if (usable.size < MIN_SAMPLES) return emptyList()
        val k = min(K, usable.size)
        val nearest = usable
            .map { it to distance(it.vector, vector) }
            .sortedBy { it.second }
            .take(k)
        val meanDistance = nearest.map { it.second }.average()
        val similarity = (1.6 - 0.5 * meanDistance).coerceIn(0.2, 1.0)
        val trust = min(1.0, usable.size / FULL_TRUST_SAMPLES.toDouble())
        val scale = MAX_WEIGHT * trust * similarity
        val weights = nearest.map { 1.0 / (it.second + 0.25) }
        val total = weights.sum()
        return nearest.indices
            .groupBy { nearest[it].first.label }
            .map { (reason, indices) ->
                Evidence(
                    reason = reason,
                    weight = scale * indices.sumOf { weights[it] } / total,
                    source = EvidenceSource.PERSONAL,
                    text = "비슷했던 울음 ${k}번 중 ${indices.size}번은 실제로 '${reason.label}' 때문이었어요",
                )
            }
    }

    companion object {
        const val MIN_SAMPLES = 3
        const val K = 5
        const val FULL_TRUST_SAMPLES = 15
        const val MAX_WEIGHT = 2.0
        val EMPTY = PersonalModel(emptyList())

        internal fun distance(a: DoubleArray, b: DoubleArray): Double {
            var sum = 0.0
            for (i in a.indices) {
                val d = a[i] - b[i]
                sum += d * d
            }
            return sqrt(sum)
        }
    }
}
