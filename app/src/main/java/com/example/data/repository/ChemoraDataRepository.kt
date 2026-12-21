package com.example.data.repository

import android.content.Context
import com.example.data.model.GlossaryTerm
import com.example.data.model.KnowledgeItem
import com.example.data.model.LabDataset
import com.example.data.model.PeriodicElement
import com.example.data.model.QuizQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class ChemoraDataRepository(private val context: Context) {

    suspend fun loadDataset(): LabDataset = withContext(Dispatchers.IO) {
        val knowledge = parseKnowledge(readAsset("data/knowledge.json"))
        val knowledgeCategories = listOf("all") + knowledge.map { it.category }.distinct()

        val periodicPair = parsePeriodic(readAsset("data/periodic.json"))
        val glossaryPair = parseGlossary(readAsset("data/glossary.json"))
        val challenges = parseChallenges(readAsset("data/challenge.json"))

        LabDataset(
            knowledge = knowledge,
            knowledgeCategories = knowledgeCategories,
            elements = periodicPair.second,
            elementCategories = periodicPair.first,
            glossaryTerms = glossaryPair.second,
            glossaryCategories = glossaryPair.first,
            challenges = challenges
        )
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun parseKnowledge(raw: String): List<KnowledgeItem> {
        val array = JSONArray(raw)
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            KnowledgeItem(
                id = obj.optString("id"),
                name = obj.optString("name"),
                category = obj.optString("category"),
                tag = obj.optString("tag"),
                description = obj.optString("description"),
                image = obj.optString("image"),
                formula = obj.optString("formula"),
                formulaName = obj.optString("formulaName"),
                info = obj.optString("info"),
                isChemical = obj.optBoolean("isChemical", false)
            )
        }
    }

    private fun parsePeriodic(raw: String): Pair<List<Pair<String, String>>, List<PeriodicElement>> {
        val root = JSONObject(raw)
        val categoriesObj = root.getJSONObject("categories")
        val categoryList = buildList {
            val keys = categoriesObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                add(key to categoriesObj.optString(key))
            }
        }
        val elementsArr = root.getJSONArray("elements")
        val elements = List(elementsArr.length()) { index ->
            val obj = elementsArr.getJSONObject(index)
            val shellsArr = obj.optJSONArray("shells")
            val shells = if (shellsArr != null) {
                List(shellsArr.length()) { shellsArr.optInt(it) }
            } else {
                emptyList()
            }
            PeriodicElement(
                number = obj.optInt("number"),
                symbol = obj.optString("symbol"),
                name = obj.optString("name"),
                atomicMass = obj.optString("atomicMass"),
                category = obj.optString("category"),
                period = obj.optInt("period"),
                group = obj.optInt("group"),
                block = obj.optString("block"),
                electronConfiguration = obj.optNullableString("electronConfiguration"),
                electronegativity = obj.optNullableDouble("electronegativity"),
                meltingPoint = obj.optNullableDouble("meltingPoint"),
                boilingPoint = obj.optNullableDouble("boilingPoint"),
                density = obj.optNullableDouble("density"),
                phase = obj.optString("phase"),
                discoveredYear = obj.optNullableString("discoveredYear"),
                summary = obj.optString("summary"),
                shells = shells,
                oxidationStates = obj.optNullableString("oxidationStates")
            )
        }
        return categoryList to elements
    }

    private fun parseGlossary(raw: String): Pair<List<String>, List<GlossaryTerm>> {
        val root = JSONObject(raw)
        val categoriesArr = root.getJSONArray("categories")
        val categories = List(categoriesArr.length()) { categoriesArr.optString(it) }
        val termsArr = root.getJSONArray("terms")
        val terms = List(termsArr.length()) { index ->
            val obj = termsArr.getJSONObject(index)
            val relatedArr = obj.optJSONArray("relatedTerms")
            val related = if (relatedArr != null) {
                List(relatedArr.length()) { relatedArr.optString(it) }
            } else {
                emptyList()
            }
            GlossaryTerm(
                id = obj.optString("id"),
                term = obj.optString("term"),
                category = obj.optString("category"),
                definition = obj.optString("definition"),
                formula = obj.optString("formula"),
                example = obj.optString("example"),
                relatedTerms = related
            )
        }
        return categories to terms
    }

    private fun parseChallenges(raw: String): Map<Int, List<QuizQuestion>> {
        val root = JSONObject(raw)
        val map = linkedMapOf<Int, List<QuizQuestion>>()
        val keys = root.keys().asSequence().mapNotNull { it.toIntOrNull() }.sorted().toList()
        for (level in keys) {
            val arr = root.getJSONArray(level.toString())
            val questions = List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                val optsArr = obj.getJSONArray("options")
                val options = List(optsArr.length()) { optsArr.optString(it) }
                QuizQuestion(
                    id = obj.optString("id"),
                    question = obj.optString("question"),
                    options = options,
                    answer = obj.optInt("answer"),
                    explanation = obj.optString("explanation"),
                    difficulty = obj.optString("difficulty", "Easy"),
                    points = obj.optInt("points", 100),
                    topic = obj.optString("topic", "Chemistry")
                )
            }
            map[level] = questions
        }
        return map
    }

    private fun JSONObject.optNullableDouble(name: String): Double? {
        if (!has(name) || isNull(name)) return null
        val value = optDouble(name, Double.NaN)
        return if (value.isNaN()) null else value
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) return null
        val value = optString(name)
        return value.takeIf { it.isNotBlank() }
    }
}
