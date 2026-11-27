package com.babywhat.app.eval

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavAudio(val sampleRate: Int, val samples: ShortArray)

/** 검증용 WAV 읽기. PCM 8/16/24/32비트와 float32, 모노/스테레오(평균해서 모노로)를 지원한다. */
object WavReader {
    private const val WAVE_FORMAT_PCM = 1
    private const val WAVE_FORMAT_FLOAT = 3
    private const val WAVE_FORMAT_EXTENSIBLE = 0xFFFE

    fun read(file: File): WavAudio {
        val bytes = file.readBytes()
        require(bytes.size >= 12) { "too short: ${file.name}" }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(ascii(bytes, 0) == "RIFF" && ascii(bytes, 8) == "WAVE") { "not a WAV: ${file.name}" }

        var format = -1
        var channels = 0
        var rate = 0
        var bits = 0
        var dataStart = -1
        var dataLength = 0
        var pos = 12
        while (pos + 8 <= bytes.size) {
            val id = ascii(bytes, pos)
            val size = buf.getInt(pos + 4)
            val body = pos + 8
            when (id) {
                "fmt " -> {
                    format = buf.getShort(body).toInt() and 0xFFFF
                    channels = buf.getShort(body + 2).toInt()
                    rate = buf.getInt(body + 4)
                    bits = buf.getShort(body + 14).toInt()
                    if (format == WAVE_FORMAT_EXTENSIBLE && size >= 26) format = buf.getShort(body + 24).toInt() and 0xFFFF
                }
                "data" -> {
                    dataStart = body
                    val remaining = bytes.size - body
                    dataLength = if (size <= 0 || size > remaining) remaining else size
                }
            }
            if (size < 0 || id == "data") break
            pos = body + size + (size and 1)
        }
        require(format != -1 && dataStart >= 0 && channels > 0) { "missing fmt/data chunk: ${file.name}" }

        val bytesPerSample = bits / 8
        val frames = dataLength / (bytesPerSample * channels)
        val out = ShortArray(frames)
        for (i in 0 until frames) {
            var sum = 0.0
            for (c in 0 until channels) {
                val p = dataStart + (i * channels + c) * bytesPerSample
                sum += when {
                    format == WAVE_FORMAT_PCM && bits == 16 -> buf.getShort(p) / 32768.0
                    format == WAVE_FORMAT_PCM && bits == 8 -> ((bytes[p].toInt() and 0xFF) - 128) / 128.0
                    format == WAVE_FORMAT_PCM && bits == 24 -> {
                        val v = (bytes[p].toInt() and 0xFF) or ((bytes[p + 1].toInt() and 0xFF) shl 8) or (bytes[p + 2].toInt() shl 16)
                        v / 8388608.0
                    }
                    format == WAVE_FORMAT_PCM && bits == 32 -> buf.getInt(p) / 2147483648.0
                    format == WAVE_FORMAT_FLOAT && bits == 32 -> buf.getFloat(p).toDouble()
                    else -> error("unsupported WAV (format=$format, bits=$bits): ${file.name}")
                }
            }
            out[i] = (sum / channels * 32767.0).coerceIn(-32768.0, 32767.0).toInt().toShort()
        }
        return WavAudio(rate, out)
    }

    private fun ascii(bytes: ByteArray, offset: Int) = String(bytes, offset, 4, Charsets.US_ASCII)
}
