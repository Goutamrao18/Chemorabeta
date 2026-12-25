package com.example.data.repository

import com.example.data.model.LevelProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressRepositoryTest {

    @Test
    fun encodeAndDecodeProgress_roundTripsAndSupportsArbitraryQuestionCounts() {
        val original = mapOf(
            1 to LevelProgress(bestCorrect = 9, bestPoints = 900, done = true),
            2 to LevelProgress(bestCorrect = 12, bestPoints = 1400, done = true),
            3 to LevelProgress(bestCorrect = 5, bestPoints = 500, done = false)
        )
        val encoded = ProgressRepository.encodeProgress(original)
        val decoded = ProgressRepository.decodeProgress(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun decodeProgress_recoversGracefullyFromMalformedJson() {
        assertEquals(emptyMap<Int, LevelProgress>(), ProgressRepository.decodeProgress(""))
        assertEquals(emptyMap<Int, LevelProgress>(), ProgressRepository.decodeProgress("{not-json"))
        val partial = ProgressRepository.decodeProgress("""{"bad":{"bestCorrect":3},"1":{"bestCorrect":-4,"bestPoints":-10,"done":true}}""")
        assertEquals(mapOf(1 to LevelProgress(bestCorrect = 0, bestPoints = 0, done = true)), partial)
    }

    @Test
    fun computeNextStreak_handlesSameDayYesterdayAndGap() {
        assertNull(ProgressRepository.computeNextStreak("2026-12-25", 4, "2026-12-25", "2026-12-24"))
        assertEquals("2026-12-25" to 5, ProgressRepository.computeNextStreak("2026-12-24", 4, "2026-12-25", "2026-12-24"))
        assertEquals("2026-12-25" to 1, ProgressRepository.computeNextStreak("2026-12-20", 4, "2026-12-25", "2026-12-24"))
        assertEquals("2026-12-25" to 1, ProgressRepository.computeNextStreak("", 0, "2026-12-25", "2026-12-24"))
    }
}
