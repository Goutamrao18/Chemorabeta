package com.example.data.model

data class KnowledgeItem(
    val id: String,
    val name: String,
    val category: String,
    val tag: String,
    val description: String,
    val image: String,
    val formula: String,
    val formulaName: String,
    val info: String,
    val isChemical: Boolean
)

data class PeriodicElement(
    val number: Int,
    val symbol: String,
    val name: String,
    val atomicMass: String,
    val category: String,
    val period: Int,
    val group: Int,
    val block: String,
    val electronConfiguration: String?,
    val electronegativity: Double?,
    val meltingPoint: Double?,
    val boilingPoint: Double?,
    val density: Double?,
    val phase: String,
    val discoveredYear: String?,
    val summary: String,
    val shells: List<Int>,
    val oxidationStates: String?
)

data class GlossaryTerm(
    val id: String,
    val term: String,
    val category: String,
    val definition: String,
    val formula: String,
    val example: String,
    val relatedTerms: List<String>
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String,
    val difficulty: String,
    val points: Int,
    val topic: String
)

data class LevelProgress(
    val bestCorrect: Int = 0,
    val bestPoints: Int = 0,
    val done: Boolean = false
)

data class StreakState(
    val lastDate: String = "",
    val count: Int = 0
)

data class LabDataset(
    val knowledge: List<KnowledgeItem>,
    val knowledgeCategories: List<String>,
    val elements: List<PeriodicElement>,
    val elementCategories: List<Pair<String, String>>,
    val glossaryTerms: List<GlossaryTerm>,
    val glossaryCategories: List<String>,
    val challenges: Map<Int, List<QuizQuestion>>
) {
    val totalLevels: Int get() = challenges.size
}

sealed interface DatasetUiState {
    data object Loading : DatasetUiState
    data class Success(val data: LabDataset) : DatasetUiState
    data class Error(val message: String) : DatasetUiState
}
