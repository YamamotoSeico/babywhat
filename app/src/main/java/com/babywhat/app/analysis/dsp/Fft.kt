package com.babywhat.app.analysis.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 크기가 2의 거듭제곱인 반복형 radix-2 FFT.
 * 회전 인자 테이블만 갖고 있어서 같은 크기로 여러 번 재사용할 수 있다.
 */
class Fft(val size: Int) {
    init {
        require(size >= 2 && size and (size - 1) == 0) { "FFT size must be a power of two: $size" }
    }

    private val levels = Integer.numberOfTrailingZeros(size)
    private val cosTable = DoubleArray(size / 2) { cos(2.0 * PI * it / size) }
    private val sinTable = DoubleArray(size / 2) { -sin(2.0 * PI * it / size) }

    /** re/im 배열을 제자리에서 순방향 변환한다. */
    fun transform(re: DoubleArray, im: DoubleArray) {
        require(re.size == size && im.size == size)
        for (i in 0 until size) {
            val j = Integer.reverse(i) ushr (32 - levels)
            if (j > i) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var half = 1
        while (half < size) {
            val step = size / (half * 2)
            var start = 0
            while (start < size) {
                var k = 0
                for (j in start until start + half) {
                    val l = j + half
                    val c = cosTable[k]
                    val s = sinTable[k]
                    val tre = re[l] * c - im[l] * s
                    val tim = re[l] * s + im[l] * c
                    re[l] = re[j] - tre
                    im[l] = im[j] - tim
                    re[j] += tre
                    im[j] += tim
                    k += step
                }
                start += half * 2
            }
            half *= 2
        }
    }

    companion object {
        fun nextPowerOfTwo(n: Int): Int {
            var p = 2
            while (p < n) p = p shl 1
            return p
        }
    }
}
