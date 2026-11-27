package com.babywhat.app.data

import com.babywhat.app.analysis.CryReason
import java.util.Locale

/** 울음 기록의 특징 벡터와 확률을 문자열 컬럼에 저장하기 위한 인코딩. */
object RecordCodec {
    fun encodeVector(vector: DoubleArray): String =
        vector.joinToString(",") { String.format(Locale.US, "%.4f", it) }

    fun decodeVector(text: String): DoubleArray =
        if (text.isBlank()) DoubleArray(0) else text.split(',').mapNotNull { it.trim().toDoubleOrNull() }.toDoubleArray()

    fun encodeProbabilities(probabilities: Map<CryReason, Double>): String =
        probabilities.entries.joinToString(";") { (reason, p) -> "${reason.name}=${String.format(Locale.US, "%.4f", p)}" }

    fun decodeProbabilities(text: String): Map<CryReason, Double> =
        text.split(';').mapNotNull { part ->
            val pieces = part.split('=')
            if (pieces.size != 2) return@mapNotNull null
            val reason = CryReason.entries.firstOrNull { it.name == pieces[0] } ?: return@mapNotNull null
            val p = pieces[1].toDoubleOrNull() ?: return@mapNotNull null
            reason to p
        }.toMap()
}
