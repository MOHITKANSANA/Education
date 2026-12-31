package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "superedu_prefs")

class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val examKey = stringPreferencesKey("selected_exam")
    private val examsCsvKey = stringPreferencesKey("selected_exams_csv")
    private val lastNotifiedKey = stringPreferencesKey("last_notified_cloud_id")
    private val cachedUserNameKey = stringPreferencesKey("cached_user_name")
    private val cachedUserPhotoKey = stringPreferencesKey("cached_user_photo_url")
    private val enrolledBatchIdsKey = stringPreferencesKey("enrolled_batch_ids_csv")
    private val customCourseLectureIdsKey = stringPreferencesKey("custom_course_lecture_ids_csv")
    private val savedTricksJsonKey = stringPreferencesKey("saved_ai_tricks_json")
    private val testLoginNameKey = stringPreferencesKey("test_login_name")

    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeKey] ?: AppThemeMode.DARK.name
        runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.DARK)
    }

    val selectedExam: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[examKey] ?: ""
    }

    val selectedExams: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val csv = prefs[examsCsvKey].orEmpty()
        if (csv.isNotBlank()) csv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        else prefs[examKey]?.takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList()
    }

    val lastNotifiedCloudId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[lastNotifiedKey] ?: ""
    }

    val cachedUserName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[cachedUserNameKey] ?: ""
    }

    val cachedUserPhotoUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[cachedUserPhotoKey] ?: ""
    }

    val enrolledBatchIds: Flow<Set<Long>> = context.dataStore.data.map { prefs ->
        prefs[enrolledBatchIdsKey].orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()
    }

    val customCourseLectureIds: Flow<Set<Long>> = context.dataStore.data.map { prefs ->
        prefs[customCourseLectureIdsKey].orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()
    }

    val savedTricksJson: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[savedTricksJsonKey] ?: "[]"
    }

    val testLoginName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[testLoginNameKey] ?: ""
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setSelectedExam(examId: String) {
        context.dataStore.edit { it[examKey] = examId }
    }

    suspend fun setSelectedExams(examIds: List<String>) {
        val clean = examIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        context.dataStore.edit {
            it[examsCsvKey] = clean.joinToString(",")
            it[examKey] = clean.firstOrNull() ?: "ras"
        }
    }

    suspend fun setLastNotifiedCloudId(cloudId: String) {
        context.dataStore.edit { it[lastNotifiedKey] = cloudId }
    }

    suspend fun setEnrolledBatchIds(ids: Set<Long>) {
        context.dataStore.edit {
            it[enrolledBatchIdsKey] = ids.sorted().joinToString(",")
        }
    }

    suspend fun setCustomCourseLectureIds(ids: Set<Long>) {
        context.dataStore.edit {
            it[customCourseLectureIdsKey] = ids.sorted().joinToString(",")
        }
    }

    suspend fun setSavedTricksJson(json: String) {
        context.dataStore.edit {
            it[savedTricksJsonKey] = json
        }
    }

    suspend fun setCachedAuthProfile(displayName: String?, photoUrl: String?) {
        context.dataStore.edit { prefs ->
            if (!displayName.isNullOrBlank()) prefs[cachedUserNameKey] = displayName.trim()
            if (!photoUrl.isNullOrBlank()) prefs[cachedUserPhotoKey] = photoUrl.trim()
        }
    }

    suspend fun clearCachedAuthProfile() {
        context.dataStore.edit { prefs ->
            prefs.remove(cachedUserNameKey)
            prefs.remove(cachedUserPhotoKey)
        }
    }

    suspend fun setTestLoginName(name: String) {
        context.dataStore.edit { prefs ->
            if (name.isBlank()) prefs.remove(testLoginNameKey)
            else prefs[testLoginNameKey] = name.trim()
        }
    }
}

