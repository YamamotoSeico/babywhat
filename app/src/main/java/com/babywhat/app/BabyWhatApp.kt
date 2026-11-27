package com.babywhat.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.babywhat.app.audio.CryRecorder
import com.babywhat.app.audio.YamnetCryDetector
import com.babywhat.app.chat.ApiKeyStore
import com.babywhat.app.data.AppDatabase
import com.babywhat.app.data.CareRepository
import com.babywhat.app.data.CryRepository
import com.babywhat.app.data.ProfileRepository

/** 앱 전체에서 하나만 쓰는 의존성 모음 (간단한 수동 DI). */
class AppContainer(private val context: Context) {
    private val database = AppDatabase.build(context)

    /** YAMNet 모델은 처음 분석할 때 불러온다. 불러오지 못하면 기존 소리 분석만 쓴다. */
    val yamnet: YamnetCryDetector? by lazy { runCatching { YamnetCryDetector(context) }.getOrNull() }
    val careRepository = CareRepository(database.careEventDao())
    val cryRepository = CryRepository(database.cryRecordDao())
    val profileRepository = ProfileRepository(context)
    val cryRecorder = CryRecorder(demoInput = if (BuildConfig.DEBUG) java.io.File(context.filesDir, "demo_cry.pcm") else null)
    val apiKeys = ApiKeyStore(context)

    suspend fun deleteAllRecords() {
        careRepository.deleteAll()
        cryRepository.deleteAll()
    }
}

class BabyWhatApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** 설정 화면에 보여 줄 버전 정보 (AGP 9는 BuildConfig를 기본으로 만들지 않는다). */
object BuildConfigInfo {
    fun versionName(context: Context): String =
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
}

/** AppContainer에서 의존성을 받아 ViewModel을 만드는 팩토리. */
inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BabyWhatApp
        create(app.container)
    }
}
