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
        val knowledgeCategories = listOf("all") + knowledge
            .map { it.category }
            .filter { it.isNotBlank() }
            .distinct()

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

    companion object {
        internal fun parseKnowledge(raw: String): List<KnowledgeItem> {
            val array = JSONArray(raw)
            return List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                KnowledgeItem(
                    id = obj.optNonNullString("id"),
                    name = obj.optNonNullString("name"),
                    category = obj.optNonNullString("category"),
                    tag = obj.optNonNullString("tag"),
                    description = obj.optNonNullString("description"),
                    image = obj.optNonNullString("image"),
                    formula = obj.optNonNullString("formula"),
                    formulaName = obj.optNonNullString("formulaName"),
                    info = obj.optNonNullString("info"),
                    isChemical = obj.optBoolean("isChemical", false)
                )
            }
        }

        internal fun parsePeriodic(raw: String): Pair<List<Pair<String, String>>, List<PeriodicElement>> {
            val root = JSONObject(raw)
            val categoriesObj = root.getJSONObject("categories")
            val categoryList = buildList {
                val keys = categoriesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    add(key to categoriesObj.optNonNullString(key))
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
                    symbol = obj.optNonNullString("symbol"),
                    name = obj.optNonNullString("name"),
                    atomicMass = obj.optNonNullString("atomicMass"),
                    category = obj.optNonNullString("category"),
                    period = obj.optInt("period"),
                    group = obj.optInt("group"),
                    block = obj.optNonNullString("block"),
                    electronConfiguration = obj.optNullableString("electronConfiguration"),
                    electronegativity = obj.optNullableDouble("electronegativity"),
                    meltingPoint = obj.optNullableDouble("meltingPoint"),
                    boilingPoint = obj.optNullableDouble("boilingPoint"),
                    density = obj.optNullableDouble("density"),
                    phase = obj.optNonNullString("phase"),
                    discoveredYear = obj.optNullableString("discoveredYear"),
                    summary = obj.optNonNullString("summary"),
                    shells = shells,
                    oxidationStates = obj.optNullableString("oxidationStates")
                )
            }
            return categoryList to elements
        }

        internal fun parseGlossary(raw: String): Pair<List<String>, List<GlossaryTerm>> {
            val root = JSONObject(raw)
            val categoriesArr = root.getJSONArray("categories")
            val categories = List(categoriesArr.length()) { categoriesArr.optNonNullString(it) }
                .filter { it.isNotBlank() }
            val termsArr = root.getJSONArray("terms")
            val terms = List(termsArr.length()) { index ->
                val obj = termsArr.getJSONObject(index)
                val relatedArr = obj.optJSONArray("relatedTerms")
                val related = if (relatedArr != null) {
                    List(relatedArr.length()) { relatedArr.optNonNullString(it) }
                        .filter { it.isNotBlank() }
                } else {
                    emptyList()
                }
                GlossaryTerm(
                    id = obj.optNonNullString("id"),
                    term = obj.optNonNullString("term"),
                    category = obj.optNonNullString("category"),
                    definition = obj.optNonNullString("definition"),
                    formula = obj.optNonNullString("formula"),
                    example = obj.optNonNullString("example"),
                    relatedTerms = related
                )
            }
            return categories to terms
        }

        internal fun parseChallenges(raw: String): Map<Int, List<QuizQuestion>> {
            val root = JSONObject(raw)
            val map = linkedMapOf<Int, List<QuizQuestion>>()
            val keys = root.keys().asSequence().mapNotNull { it.toIntOrNull() }.sorted().toList()
            for (level in keys) {
                val arr = root.getJSONArray(level.toString())
                val questions = List(arr.length()) { index ->
                    val obj = arr.getJSONObject(index)
                    val optsArr = obj.getJSONArray("options")
                    val options = List(optsArr.length()) { optsArr.optNonNullString(it) }
                    QuizQuestion(
                        id = obj.optNonNullString("id"),
                        question = obj.optNonNullString("question"),
                        options = options,
                        answer = obj.optInt("answer"),
                        explanation = obj.optNonNullString("explanation"),
                        difficulty = obj.optNonNullString("difficulty", "Easy"),
                        points = obj.optInt("points", 100),
                        topic = obj.optNonNullString("topic", "Chemistry")
                    )
                }
                map[level] = questions
            }
            return map
        }

        private fun JSONObject.optNonNullString(name: String, fallback: String = ""): String {
            if (!has(name) || isNull(name)) return fallback
            return optString(name, fallback)
        }

        private fun JSONArray.optNonNullString(index: Int, fallback: String = ""): String {
            if (isNull(index)) return fallback
            return optString(index, fallback)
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
}
