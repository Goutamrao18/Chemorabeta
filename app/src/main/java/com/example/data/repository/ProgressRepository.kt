package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LevelProgress
import com.example.data.model.StreakState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.max
import kotlin.math.min

private val Context.chemoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "chemora_prefs")

class ProgressRepository(private val context: Context) {

    private object Keys {
        val PROGRESS_JSON = stringPreferencesKey("progress_json")
        val STREAK_LAST = stringPreferencesKey("streak_last")
        val STREAK_COUNT = intPreferencesKey("streak_count")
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

    suspend fun updateDailyStreak() {
        val today = todayKey()
        val yesterday = yesterdayKey()
        context.chemoraDataStore.edit { prefs ->
            val last = prefs[Keys.STREAK_LAST].orEmpty()
            val count = max(0, prefs[Keys.STREAK_COUNT] ?: 0)
            if (last != today) {
                val nextCount = if (last == yesterday) count + 1 else 1
                prefs[Keys.STREAK_LAST] = today
                prefs[Keys.STREAK_COUNT] = nextCount
            }
        }
    }

    suspend fun recordLevelResult(level: Int, correct: Int, points: Int, passed: Boolean) {
        context.chemoraDataStore.edit { prefs ->
            val current = decodeProgress(prefs[Keys.PROGRESS_JSON].orEmpty()).toMutableMap()
            val prev = current[level] ?: LevelProgress()
            current[level] = LevelProgress(
                bestCorrect = min(10, max(prev.bestCorrect, correct)),
                bestPoints = max(prev.bestPoints, points),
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

    private fun decodeProgress(raw: String): Map<Int, LevelProgress> {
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
                    bestCorrect = obj.optInt("bestCorrect", 0).coerceIn(0, 10),
                    bestPoints = max(0, obj.optInt("bestPoints", 0)),
                    done = obj.optBoolean("done", false)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeProgress(map: Map<Int, LevelProgress>): String {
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
    }
}
