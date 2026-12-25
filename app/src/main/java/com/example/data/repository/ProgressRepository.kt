package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentPreset
import com.example.data.model.AppSettings
import com.example.data.model.LevelProgress
import com.example.data.model.StreakState
import com.example.data.model.SurfacePreset
import com.example.data.model.TextScalePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.max

private val Context.chemoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "chemora_prefs")

class ProgressRepository(private val context: Context) {

    private object Keys {
        val PROGRESS_JSON = stringPreferencesKey("progress_json")
        val STREAK_LAST = stringPreferencesKey("streak_last")
        val STREAK_COUNT = intPreferencesKey("streak_count")

        // Settings keys
        val ACCENT_PRESET = stringPreferencesKey("setting_accent")
        val SURFACE_PRESET = stringPreferencesKey("setting_surface")
        val TEXT_SCALE_PRESET = stringPreferencesKey("setting_text_scale")
        val HERO_VIDEO_ENABLED = booleanPreferencesKey("setting_hero_video")
        val AMBIENT_EFFECTS_ENABLED = booleanPreferencesKey("setting_ambient_effects")
        val REDUCE_MOTION = booleanPreferencesKey("setting_reduce_motion")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("setting_haptics")
        val SHOW_STREAK_BADGE = booleanPreferencesKey("setting_show_streak")
        val AUTO_SHOW_EXPLANATION = booleanPreferencesKey("setting_auto_explanation")
        val CONFIRM_QUIZ_EXIT = booleanPreferencesKey("setting_confirm_quit")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("setting_auto_check_updates")
        val LAST_UPDATE_CHECK = longPreferencesKey("setting_last_update_check")
        val DISMISSED_UPDATE_VERSION = stringPreferencesKey("setting_dismissed_update_version")
    }

    val levelProgressFlow: Flow<Map<Int, LevelProgress>> = context.chemoraDataStore.data.map { prefs ->
        decodeProgress(prefs[Keys.PROGRESS_JSON].orEmpty())
    }

    val streakFlow: Flow<StreakState> = context.chemoraDataStore.data.map { prefs ->
        StreakState(
            lastDate = prefs[Keys.STREAK_LAST].orEmpty(),
            count = max(0, prefs[Keys.STREAK_COUNT] ?: 0)
        )
    }

    val settingsFlow: Flow<AppSettings> = context.chemoraDataStore.data.map { prefs ->
        AppSettings(
            accentPreset = AccentPreset.fromKey(prefs[Keys.ACCENT_PRESET]),
            surfacePreset = SurfacePreset.fromKey(prefs[Keys.SURFACE_PRESET]),
            textScalePreset = TextScalePreset.fromKey(prefs[Keys.TEXT_SCALE_PRESET]),
            heroVideoEnabled = prefs[Keys.HERO_VIDEO_ENABLED] ?: true,
            ambientEffectsEnabled = prefs[Keys.AMBIENT_EFFECTS_ENABLED] ?: false,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            showStreakBadge = prefs[Keys.SHOW_STREAK_BADGE] ?: true,
            autoShowExplanation = prefs[Keys.AUTO_SHOW_EXPLANATION] ?: true,
            confirmQuizExit = prefs[Keys.CONFIRM_QUIZ_EXIT] ?: true,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            lastUpdateCheckMillis = prefs[Keys.LAST_UPDATE_CHECK] ?: 0L,
            dismissedUpdateVersion = prefs[Keys.DISMISSED_UPDATE_VERSION].orEmpty()
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.chemoraDataStore.edit { prefs ->
            val current = AppSettings(
                accentPreset = AccentPreset.fromKey(prefs[Keys.ACCENT_PRESET]),
                surfacePreset = SurfacePreset.fromKey(prefs[Keys.SURFACE_PRESET]),
                textScalePreset = TextScalePreset.fromKey(prefs[Keys.TEXT_SCALE_PRESET]),
                heroVideoEnabled = prefs[Keys.HERO_VIDEO_ENABLED] ?: true,
                ambientEffectsEnabled = prefs[Keys.AMBIENT_EFFECTS_ENABLED] ?: false,
                reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
                showStreakBadge = prefs[Keys.SHOW_STREAK_BADGE] ?: true,
                autoShowExplanation = prefs[Keys.AUTO_SHOW_EXPLANATION] ?: true,
                confirmQuizExit = prefs[Keys.CONFIRM_QUIZ_EXIT] ?: true,
                autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
                lastUpdateCheckMillis = prefs[Keys.LAST_UPDATE_CHECK] ?: 0L,
                dismissedUpdateVersion = prefs[Keys.DISMISSED_UPDATE_VERSION].orEmpty()
            )
            val next = transform(current)
            prefs[Keys.ACCENT_PRESET] = next.accentPreset.key
            prefs[Keys.SURFACE_PRESET] = next.surfacePreset.key
            prefs[Keys.TEXT_SCALE_PRESET] = next.textScalePreset.key
            prefs[Keys.HERO_VIDEO_ENABLED] = next.heroVideoEnabled
            prefs[Keys.AMBIENT_EFFECTS_ENABLED] = next.ambientEffectsEnabled
            prefs[Keys.REDUCE_MOTION] = next.reduceMotion
            prefs[Keys.HAPTIC_FEEDBACK] = next.hapticFeedback
            prefs[Keys.SHOW_STREAK_BADGE] = next.showStreakBadge
            prefs[Keys.AUTO_SHOW_EXPLANATION] = next.autoShowExplanation
            prefs[Keys.CONFIRM_QUIZ_EXIT] = next.confirmQuizExit
            prefs[Keys.AUTO_CHECK_UPDATES] = next.autoCheckUpdates
            prefs[Keys.LAST_UPDATE_CHECK] = next.lastUpdateCheckMillis
            prefs[Keys.DISMISSED_UPDATE_VERSION] = next.dismissedUpdateVersion
        }
    }

    suspend fun resetSettings() {
        updateSettings { AppSettings() }
    }

    suspend fun updateDailyStreak() {
        val today = todayKey()
        val yesterday = yesterdayKey()
        context.chemoraDataStore.edit { prefs ->
            val last = prefs[Keys.STREAK_LAST].orEmpty()
            val count = max(0, prefs[Keys.STREAK_COUNT] ?: 0)
            val next = computeNextStreak(lastDate = last, currentCount = count, today = today, yesterday = yesterday)
            if (next != null) {
                prefs[Keys.STREAK_LAST] = next.first
                prefs[Keys.STREAK_COUNT] = next.second
            }
        }
    }

    suspend fun recordLevelResult(
        level: Int,
        correct: Int,
        points: Int,
        passed: Boolean,
        totalQuestions: Int = 10
    ) {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorrect = correct.coerceIn(0, safeTotal)
        val safePoints = max(0, points)
        context.chemoraDataStore.edit { prefs ->
            val current = decodeProgress(prefs[Keys.PROGRESS_JSON].orEmpty()).toMutableMap()
            val prev = current[level] ?: LevelProgress()
            current[level] = LevelProgress(
                bestCorrect = max(prev.bestCorrect, safeCorrect),
                bestPoints = max(prev.bestPoints, safePoints),
                done = prev.done || passed
            )
            prefs[Keys.PROGRESS_JSON] = encodeProgress(current)
        }
    }

    suspend fun resetProgress() {
        context.chemoraDataStore.edit { prefs ->
            prefs[Keys.PROGRESS_JSON] = "{}"
        }
    }

    private fun todayKey(): String = formatCalendar(Calendar.getInstance())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatCalendar(cal)
    }

    private fun formatCalendar(cal: Calendar): String {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "$year-$month-$day"
    }

    companion object {
        const val PASS_THRESHOLD = 7

        internal fun computeNextStreak(
            lastDate: String,
            currentCount: Int,
            today: String,
            yesterday: String
        ): Pair<String, Int>? {
            if (lastDate == today) return null
            val safeCount = max(0, currentCount)
            val nextCount = if (lastDate == yesterday) safeCount + 1 else 1
            return today to nextCount
        }

        internal fun decodeProgress(raw: String): Map<Int, LevelProgress> {
            if (raw.isBlank()) return emptyMap()
            return runCatching {
                val root = JSONObject(raw)
                val result = linkedMapOf<Int, LevelProgress>()
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val level = key.toIntOrNull() ?: continue
                    val obj = root.optJSONObject(key) ?: continue
                    result[level] = LevelProgress(
                        bestCorrect = max(0, obj.optInt("bestCorrect", 0)),
                        bestPoints = max(0, obj.optInt("bestPoints", 0)),
                        done = obj.optBoolean("done", false)
                    )
                }
                result
            }.getOrDefault(emptyMap())
        }

        internal fun encodeProgress(map: Map<Int, LevelProgress>): String {
            val root = JSONObject()
            map.forEach { (level, record) ->
                root.put(
                    level.toString(),
                    JSONObject()
                        .put("bestCorrect", record.bestCorrect)
                        .put("bestPoints", record.bestPoints)
                        .put("done", record.done)
                )
            }
            return root.toString()
        }
    }
}
