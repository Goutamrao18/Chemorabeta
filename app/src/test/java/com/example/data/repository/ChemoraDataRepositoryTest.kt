package com.example.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChemoraDataRepositoryTest {

    private fun assetText(relativePath: String): String {
        val candidates = listOf(
            File("src/main/assets/$relativePath"),
            File("app/src/main/assets/$relativePath")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset $relativePath from ${File(".").absolutePath}")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun parseKnowledge_parsesBundledDatasetCleanly() {
        val items = ChemoraDataRepository.parseKnowledge(assetText("data/knowledge.json"))
        assertEquals(148, items.size)
        assertEquals(148, items.map { it.id }.toSet().size)
        assertTrue(items.all { it.name.isNotBlank() && it.category.isNotBlank() })
    }

    @Test
    fun parsePeriodic_parsesAll118ElementsWithValidShells() {
        val (categories, elements) = ChemoraDataRepository.parsePeriodic(assetText("data/periodic.json"))
        assertEquals(10, categories.size)
        assertEquals(118, elements.size)
        assertEquals((1..118).toList(), elements.map { it.number }.sorted())
        assertTrue(elements.all { it.shells.sum() == it.number })
        val oganesson = elements.first { it.number == 118 }
        assertEquals(7, oganesson.shells.size)
    }

    @Test
    fun parseGlossary_parsesAllTermsAndCategories() {
        val (categories, terms) = ChemoraDataRepository.parseGlossary(assetText("data/glossary.json"))
        assertTrue("All Terms" in categories)
        assertEquals(35, terms.size)
        assertTrue(terms.all { it.term.isNotBlank() && it.definition.isNotBlank() })
    }

    @Test
    fun parseChallenges_parses100LevelsWithValidOptionsAndAnswers() {
        val challenges = ChemoraDataRepository.parseChallenges(assetText("data/challenge.json"))
        assertEquals(100, challenges.size)
        assertEquals((1..100).toList(), challenges.keys.toList())
        challenges.values.forEach { questions ->
            assertEquals(10, questions.size)
            questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.answer in q.options.indices)
                assertTrue(q.points > 0)
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun parsers_treatExplicitJsonNullStringsSafely() {
        val knowledge = ChemoraDataRepository.parseKnowledge(
            """[{"id":"k1","name":"Test","category":"apparatus","tag":null,"description":"desc","image":null,"formula":null,"formulaName":null,"info":null,"isChemical":false}]"""
        )
        assertEquals("", knowledge[0].tag)
        assertEquals("", knowledge[0].formula)
        assertEquals("", knowledge[0].info)

        val challenges = ChemoraDataRepository.parseChallenges(
            """{"1":[{"id":"q1","question":"Q?","options":["A","B"],"answer":0,"explanation":"Exp","difficulty":null,"points":100,"topic":null}]}"""
        )
        val q = challenges.getValue(1).single()
        assertFalse(q.difficulty == "null")
        assertEquals("Easy", q.difficulty)
        assertEquals("Chemistry", q.topic)
    }
}
