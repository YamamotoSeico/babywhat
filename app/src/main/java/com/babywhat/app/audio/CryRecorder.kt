package com.babywhat.app.audio

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * 마이크에서 16kHz 모노 PCM을 메모리로만 녹음한다. 파일로 저장하지 않는다.
 * VOICE_RECOGNITION 소스는 대부분의 기기에서 자동 음량 조절(AGC)을 끄기 때문에
 * 울음의 세기 변화를 분석하기에 알맞다.
 */
class CryRecorder(
    val sampleRate: Int = 16_000,
    /**
     * 디버그 빌드 시연용: 이 파일(16kHz 모노 16비트 PCM)이 있으면 마이크 대신 이 소리를 실제 속도로 흘려 넣는다.
     * 에뮬레이터에는 아기 울음을 들려줄 수 없어서 쓴다. 릴리스 빌드에서는 null이다.
     */
    private val demoInput: File? = null,
) {

    class MicUnavailableException(message: String) : Exception(message)

    /**
     * maxMillis가 지나거나 stopRequested()가 true가 되면 멈추고 녹음된 만큼 돌려준다.
     * onLevel은 약 0.1초마다 0~1 사이 음량으로 호출된다 (백그라운드 스레드).
     */
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    suspend fun record(
        maxMillis: Long,
        stopRequested: () -> Boolean,
        onLevel: (Float) -> Unit,
    ): ShortArray = withContext(Dispatchers.IO) {
        demoInput?.takeIf { it.isFile }?.let { return@withContext playDemo(it, maxMillis, stopRequested, onLevel) }
        val minBuffer = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuffer <= 0) throw MicUnavailableException("이 기기에서는 녹음을 시작할 수 없어요.")
        val chunk = sampleRate / 10
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            max(minBuffer, chunk * 2 * 4),
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw MicUnavailableException("마이크를 사용할 수 없어요. 통화 중이거나 다른 앱이 마이크를 쓰고 있는지 확인해 주세요.")
        }
        val maxSamples = (sampleRate * maxMillis / 1000).toInt()
        val output = ShortArray(maxSamples)
        val buffer = ShortArray(chunk)
        var total = 0
        try {
            recorder.startRecording()
            if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                throw MicUnavailableException("녹음을 시작하지 못했어요. 다른 앱이 마이크를 쓰고 있는지 확인해 주세요.")
            }
            while (total < maxSamples && !stopRequested()) {
                ensureActive()
                val read = recorder.read(buffer, 0, min(chunk, maxSamples - total))
                if (read < 0) throw MicUnavailableException("녹음 중 오류가 생겼어요. (코드 $read)")
                if (read == 0) continue
                System.arraycopy(buffer, 0, output, total, read)
                total += read
                onLevel(levelOf(buffer, read))
            }
        } finally {
            runCatching { recorder.stop() }
            recorder.release()
        }
        output.copyOf(total)
    }

    private suspend fun playDemo(file: File, maxMillis: Long, stopRequested: () -> Boolean, onLevel: (Float) -> Unit): ShortArray {
        val bytes = file.readBytes()
        val all = ShortArray(bytes.size / 2).also { ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(it) }
        val maxSamples = min(all.size, (sampleRate * maxMillis / 1000).toInt())
        val chunk = sampleRate / 10
        var total = 0
        while (total < maxSamples && !stopRequested()) {
            val n = min(chunk, maxSamples - total)
            onLevel(levelOf(all.copyOfRange(total, total + n), n))
            total += n
            delay(100)
        }
        return all.copyOf(total)
    }

    private fun levelOf(buffer: ShortArray, count: Int): Float {
        var sum = 0.0
        for (i in 0 until count) {
            val v = buffer[i] / 32768.0
            sum += v * v
        }
        val db = 20 * log10(sqrt(sum / count) + 1e-9)
        return ((db + 60.0) / 50.0).coerceIn(0.0, 1.0).toFloat()
    }
}
