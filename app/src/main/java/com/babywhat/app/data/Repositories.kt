package com.babywhat.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.babywhat.app.analysis.CryAnalysis
import com.babywhat.app.analysis.CryFeatures
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.analysis.LabeledSample
import com.babywhat.app.analysis.PersonalModel
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.model.BabySex
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.CryRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate
import kotlin.math.max

class CareRepository(private val dao: CareEventDao) {
    fun observeRecent(limit: Int = 1000): Flow<List<CareEvent>> = dao.observeRecent(limit)

    /** fromMillis 이후 기록 + 아직 끝나지 않은 수면. */
    fun observeSince(fromMillis: Long): Flow<List<CareEvent>> = dao.observeSince(fromMillis)

    suspend fun add(event: CareEvent): Long = dao.insert(event)

    suspend fun update(event: CareEvent) = dao.update(event)

    suspend fun delete(event: CareEvent) = dao.delete(event)

    suspend fun startSleep(at: Long) {
        if (dao.ongoingSleep() == null) dao.insert(CareEvent(type = CareType.SLEEP, startTime = at))
    }

    suspend fun endSleep(at: Long) {
        val sleep = dao.ongoingSleep() ?: return
        dao.update(sleep.copy(endTime = max(at, sleep.startTime + 60_000L)))
    }

    suspend fun deleteAll() = dao.deleteAll()
}

class CryRepository(private val dao: CryRecordDao) {
    fun observeAll(): Flow<List<CryRecord>> = dao.observeAll()

    fun observeLatest(): Flow<CryRecord?> = dao.observeLatest()

    suspend fun save(features: CryFeatures, analysis: CryAnalysis, timestamp: Long): Long = dao.insert(
        CryRecord(
            timestamp = timestamp,
            durationSec = features.durationSec,
            topReason = analysis.top.reason,
            confidence = analysis.confidence,
            probabilities = RecordCodec.encodeProbabilities(analysis.ranked.associate { it.reason to it.probability }),
            featureVersion = CryFeatures.VERSION,
            featureVector = RecordCodec.encodeVector(features.toVector()),
            medianF0 = features.medianF0.takeIf { it.isFinite() },
            painAlert = analysis.painAlert,
        ),
    )

    suspend fun setConfirmed(id: Long, reason: CryReason?) = dao.setConfirmed(id, reason)

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun deleteAll() = dao.deleteAll()

    /** 부모가 실제 이유를 확인해 준 기록으로 만든 맞춤 학습 모델. */
    suspend fun personalModel(): PersonalModel = PersonalModel(
        dao.labeled(CryFeatures.VERSION).mapNotNull { record ->
            val label = record.confirmedReason ?: return@mapNotNull null
            LabeledSample(RecordCodec.decodeVector(record.featureVector), label)
        },
    )
}

private val Context.profileStore by preferencesDataStore(name = "profile")

class ProfileRepository(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val BIRTH_EPOCH_DAY = longPreferencesKey("birth_epoch_day")
        val SEX = stringPreferencesKey("sex")
    }

    /** 아직 아기 정보를 입력하지 않았으면 null. */
    val profile: Flow<BabyProfile?> = context.profileStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val name = prefs[Keys.NAME]
            val birth = prefs[Keys.BIRTH_EPOCH_DAY]
            if (name == null || birth == null) {
                null
            } else {
                BabyProfile(
                    name = name,
                    birthDate = LocalDate.ofEpochDay(birth),
                    sex = prefs[Keys.SEX]?.let { s -> BabySex.entries.firstOrNull { it.name == s } }
                        ?: BabySex.UNSPECIFIED,
                )
            }
        }

    suspend fun save(profile: BabyProfile) {
        context.profileStore.edit {
            it[Keys.NAME] = profile.name
            it[Keys.BIRTH_EPOCH_DAY] = profile.birthDate.toEpochDay()
            it[Keys.SEX] = profile.sex.name
        }
    }
}
