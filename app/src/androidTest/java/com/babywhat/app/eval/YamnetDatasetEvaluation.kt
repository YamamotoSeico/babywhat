package com.babywhat.app.eval

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.babywhat.app.analysis.CryFeatureExtractor
import com.babywhat.app.audio.YamnetCryDetector
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Locale

/**
 * 공개 데이터로 YAMNet 울음 감지를 기존 DSP 감지와 비교한다 (에뮬레이터·기기에서 실행).
 *
 * 준비: 디버그 앱의 내부 저장소(files/datasets)에 데이터를 복사한다 (adb로 올린 파일은 앱이 직접 못 읽음).
 *   adb push (donateacry 정리본 폴더)/. /data/local/tmp/bw/donateacry/
 *   adb push datasets/esc50/. /data/local/tmp/bw/esc50/
 *   adb shell "chmod -R 755 /data/local/tmp/bw; run-as com.babywhat.app cp -r /data/local/tmp/bw files/datasets"
 * 실행: adb shell am instrument -w -e class com.babywhat.app.eval.YamnetDatasetEvaluation com.babywhat.app.test/androidx.test.runner.AndroidJUnitRunner
 * 결과: adb shell run-as com.babywhat.app cat files/yamnet_eval.csv
 * 데이터가 없으면 건너뛴다.
 */
@RunWith(AndroidJUnit4::class)
class YamnetDatasetEvaluation {

    @Test
    fun evaluate() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val base = context.filesDir
        val root = File(base, "datasets")
        assumeTrue("데이터셋이 없어 건너뜀: $root", root.isDirectory)

        val extractor = CryFeatureExtractor()
        val out = File(base, "yamnet_eval.csv")
        YamnetCryDetector(context).use { detector ->
            out.bufferedWriter().use { w ->
                w.appendLine("set,label,file,sampleRate,dspDetected,cryScore,peakCryScore,topClass,topLabel,topScore,millis")
                for (set in listOf("donateacry", "esc50")) {
                    val setDir = File(root, set)
                    setDir.listFiles { f -> f.isDirectory }.orEmpty().sortedBy { it.name }.forEach { labelDir ->
                        labelDir.listFiles { f -> f.extension.equals("wav", ignoreCase = true) }.orEmpty().sortedBy { it.name }.forEach { file ->
                            val wav = WavReader.read(file)
                            val dsp = extractor.extract(wav.samples, wav.sampleRate).cryDetected
                            val started = System.nanoTime()
                            val y = detector.classify(wav.samples, wav.sampleRate)
                            val millis = (System.nanoTime() - started) / 1_000_000
                            w.appendLine(
                                listOf(
                                    set, labelDir.name, file.name, wav.sampleRate.toString(), dsp.toString(),
                                    fmt(y.cryScore), fmt(y.peakCryScore), y.topClass.toString(),
                                    "\"" + y.topLabel.replace("\"", "") + "\"", fmt(y.topScore), millis.toString(),
                                ).joinToString(","),
                            )
                        }
                        Log.i("YamnetEval", "done $set/${labelDir.name}")
                    }
                }
            }
        }
    }

    private fun fmt(x: Float) = String.format(Locale.US, "%.4f", x)
}
