package com.babywhat.app.audio

import android.content.Context
import com.babywhat.app.analysis.dsp.Resampler
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Google의 사전 학습 소리 분류 모델 YAMNet(AudioSet 521개 클래스)으로 녹음이 아기 울음인지 판별한다.
 * 기기 안에서만 돌고(TFLite/LiteRT), 0.975초 창을 절반씩 겹쳐 가며 분류한 뒤 평균을 낸다.
 *
 * 모델: lite-model_yamnet_classification_tflite_1 (Apache 2.0), app/src/main/assets/yamnet.tflite
 */
class YamnetCryDetector(context: Context) : AutoCloseable {

    private val interpreter = Interpreter(loadModel(context, MODEL_FILE), Interpreter.Options().setNumThreads(2))
    private val windowLength = interpreter.getInputTensor(0).shape().last()
    private val classCount = interpreter.getOutputTensor(0).shape().last()
    private val labels: List<String> = context.assets.open(LABEL_FILE).bufferedReader().useLines { lines ->
        lines.drop(1).map { line -> line.substringAfter(',').substringAfter(',').trim('"') }.toList()
    }
    private val input = ByteBuffer.allocateDirect(4 * windowLength).order(ByteOrder.nativeOrder())
    private val output = ByteBuffer.allocateDirect(4 * classCount).order(ByteOrder.nativeOrder())

    @Synchronized
    fun classify(pcm: ShortArray, sampleRate: Int): YamnetResult {
        val wave = Resampler.resample(pcm, sampleRate, SAMPLE_RATE)
        val hop = windowLength / 2
        val starts = if (wave.size <= windowLength) listOf(0) else (0..wave.size - windowLength step hop).toList()
        val mean = FloatArray(classCount)
        val cryPerWindow = FloatArray(starts.size)
        starts.forEachIndexed { w, start ->
            input.rewind()
            for (i in 0 until windowLength) input.putFloat(if (start + i < wave.size) wave[start + i] else 0f)
            input.rewind()
            output.rewind()
            interpreter.run(input, output)
            output.rewind()
            for (c in 0 until classCount) {
                val s = output.float
                mean[c] += s / starts.size
                if (c in CRY_CLASSES) cryPerWindow[w] = maxOf(cryPerWindow[w], s)
            }
        }
        val top = mean.indices.maxBy { mean[it] }
        return YamnetResult(
            cryScore = CRY_CLASSES.maxOf { mean[it] },
            peakCryScore = cryPerWindow.max(),
            topClass = top,
            topLabel = labels.getOrElse(top) { "#$top" },
            topScore = mean[top],
        )
    }

    override fun close() = interpreter.close()

    companion object {
        const val SAMPLE_RATE = 16_000
        private const val MODEL_FILE = "yamnet.tflite"
        private const val LABEL_FILE = "yamnet_class_map.csv"

        /** 19 Crying, sobbing / 20 Baby cry, infant cry / 21 Whimper */
        val CRY_CLASSES = intArrayOf(19, 20, 21)

        private fun loadModel(context: Context, name: String): MappedByteBuffer =
            context.assets.openFd(name).use { fd ->
                FileInputStream(fd.fileDescriptor).channel.use { channel ->
                    channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
                }
            }
    }
}

/** YAMNet 판별 결과. 점수는 0~1. */
data class YamnetResult(
    /** 창들의 평균 점수 중 울음 계열(울음·아기 울음·칭얼거림) 최댓값. */
    val cryScore: Float,
    /** 가장 울음다운 창 하나의 점수. */
    val peakCryScore: Float,
    /** 평균 점수가 가장 높은 클래스. */
    val topClass: Int,
    val topLabel: String,
    val topScore: Float,
)
