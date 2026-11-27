package com.babywhat.app.chat

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.babywhat.app.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.chatSettings by preferencesDataStore(name = "chat_settings")

/**
 * Gemini API 키. 설정 화면에서 넣은 키가 있으면 그것을, 없으면 빌드할 때
 * local.properties의 GEMINI_API_KEY로 넣은 키를 쓴다. 키는 API 호출 외에는 기기 밖으로 보내지 않는다.
 */
class ApiKeyStore(private val context: Context) {
    private val key = stringPreferencesKey("gemini_api_key")
    private val webSearchKey = booleanPreferencesKey("web_search")

    /** 앱 자료가 부족할 때 Google 검색으로 보완할지 (기본: 켬). */
    val webSearch: Flow<Boolean> = context.chatSettings.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[webSearchKey] ?: true }

    suspend fun setWebSearch(enabled: Boolean) {
        context.chatSettings.edit { it[webSearchKey] = enabled }
    }

    val userKey: Flow<String?> = context.chatSettings.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[key]?.takeIf(String::isNotBlank) }

    val effectiveKey: Flow<String?> = userKey.map { it ?: BUILT_IN_KEY }

    suspend fun save(value: String) {
        context.chatSettings.edit { it[key] = value.trim() }
    }

    suspend fun clear() {
        context.chatSettings.edit { it.remove(key) }
    }

    companion object {
        /** API 키는 영문·숫자·기호(ASCII)로만 이뤄진다. 한글 자모가 섞이면 저장하지 않는다. */
        fun isValidFormat(value: String): Boolean {
            val v = value.trim()
            return v.length >= 10 && v.all { it.code in 33..126 }
        }

        val BUILT_IN_KEY: String? = BuildConfig.GEMINI_API_KEY.takeIf { it.isNotBlank() }
    }
}
