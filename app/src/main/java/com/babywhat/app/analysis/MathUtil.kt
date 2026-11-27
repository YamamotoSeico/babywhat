package com.babywhat.app.analysis

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/** x가 from 이하이면 0, to 이상이면 1, 그 사이는 선형. NaN이면 0. */
internal fun ramp(x: Double, from: Double, to: Double): Double {
    if (x.isNaN()) return 0.0
    if (to == from) return if (x >= to) 1.0 else 0.0
    return ((x - from) / (to - from)).coerceIn(0.0, 1.0)
}

/** [low, high] 안이면 1, 바깥으로 fade만큼 벗어나면 0으로 줄어든다. NaN이면 0. */
internal fun bell(x: Double, low: Double, high: Double, fade: Double): Double = when {
    x.isNaN() -> 0.0
    x < low -> ramp(x, low - fade, low)
    x > high -> 1.0 - ramp(x, high, high + fade)
    else -> 1.0
}

internal fun Double.orDefault(default: Double): Double = if (isFinite()) this else default

internal fun DoubleArray.percentile(p: Double): Double {
    if (isEmpty()) return Double.NaN
    val sorted = sortedArray()
    val idx = (p * (sorted.size - 1)).coerceIn(0.0, (sorted.size - 1).toDouble())
    val lo = floor(idx).toInt()
    val hi = ceil(idx).toInt()
    return sorted[lo] + (sorted[hi] - sorted[lo]) * (idx - lo)
}

internal fun List<Double>.percentile(p: Double): Double = toDoubleArray().percentile(p)

internal fun List<Double>.meanOrNaN(): Double = if (isEmpty()) Double.NaN else average()

/** 모표준편차. */
internal fun List<Double>.stdOrNaN(): Double {
    if (isEmpty()) return Double.NaN
    val m = average()
    return sqrt(sumOf { (it - m) * (it - m) } / size)
}

/** 최소제곱 직선의 기울기. 점이 2개 미만이거나 x가 모두 같으면 0. */
internal fun linearSlope(xs: List<Double>, ys: List<Double>): Double {
    require(xs.size == ys.size)
    if (xs.size < 2) return 0.0
    val mx = xs.average()
    val my = ys.average()
    var num = 0.0
    var den = 0.0
    for (i in xs.indices) {
        num += (xs[i] - mx) * (ys[i] - my)
        den += (xs[i] - mx) * (xs[i] - mx)
    }
    return if (den > 0.0) num / den else 0.0
}
