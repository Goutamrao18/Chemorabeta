package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DatasetUiState
import com.example.data.model.KnowledgeItem
import com.example.data.model.LevelProgress
import com.example.data.model.PeriodicElement
import com.example.data.model.StreakState
import com.example.data.repository.ChemoraDataRepository
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class KnowTab { CATALOG, PERIODIC, GLOSSARY }

data class KnowFilterState(
    val activeTab: KnowTab = KnowTab.CATALOG,
    val catalogQuery: String = "",
    val catalogCategory: String = "all",
    val glossaryQuery: String = "",
    val glossaryCategory: String = "All Terms",
    val selectedKnowledgeItem: KnowledgeItem? = null,
    val selectedElement: PeriodicElement? = null,
    val expandedGlossaryIds: Set<String> = emptySet()
)

data class QuizSessionState(
    val level: Int = 1,
    val questionIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val points: Int = 0,
    val finished: Boolean = false
)

class ChemoraViewModel(application: Application) : AndroidViewModel(application) {

    private val dataRepository = ChemoraDataRepository(application)
    private val progressRepository = ProgressRepository(application)

    private val _datasetState = MutableStateFlow<DatasetUiState>(DatasetUiState.Loading)
    val datasetState: StateFlow<DatasetUiState> = _datasetState.asStateFlow()

    val progressMap: StateFlow<Map<Int, LevelProgress>> = progressRepository.levelProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val streak: StateFlow<StreakState> = progressRepository.streakFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StreakState())

    private val _knowState = MutableStateFlow(KnowFilterState())
    val knowState: StateFlow<KnowFilterState> = _knowState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.updateDailyStreak()
        }
        loadDataset()
    }

    fun loadDataset() {
        viewModelScope.launch {
            _datasetState.value = DatasetUiState.Loading
            runCatching { dataRepository.loadDataset() }
                .onSuccess { _datasetState.value = DatasetUiState.Success(it) }
                .onFailure { _datasetState.value = DatasetUiState.Error(it.message ?: "Failed to load data") }
        }
    }

    fun selectKnowTab(tab: KnowTab) {
        _knowState.update { it.copy(activeTab = tab) }
    }

    fun updateCatalogQuery(query: String) {
        _knowState.update { it.copy(catalogQuery = query) }
    }

    fun selectCatalogCategory(category: String) {
        _knowState.update { it.copy(catalogCategory = category) }
    }

    fun updateGlossaryQuery(query: String) {
        _knowState.update { it.copy(glossaryQuery = query) }
    }

    fun selectGlossaryCategory(category: String) {
        _knowState.update { it.copy(glossaryCategory = category) }
    }

    fun openKnowledgeDetail(item: KnowledgeItem?) {
        _knowState.update { it.copy(selectedKnowledgeItem = item) }
    }

    fun openElementDetail(element: PeriodicElement?) {
        _knowState.update { it.copy(selectedElement = element) }
    }

    fun toggleGlossaryTerm(id: String) {
        _knowState.update { state ->
            val next = if (id in state.expandedGlossaryIds) {
                state.expandedGlossaryIds - id
            } else {
                state.expandedGlossaryIds + id
            }
            state.copy(expandedGlossaryIds = next)
        }
    }

    fun startQuizLevel(level: Int) {
        _quizState.value = QuizSessionState(level = level)
    }

    fun submitAnswer(optionIndex: Int) {
        val dataset = (_datasetState.value as? DatasetUiState.Success)?.data ?: return
        val session = _quizState.value
        if (session.selectedOption != null || session.finished) return
        val questions = dataset.challenges[session.level] ?: return
        val question = questions.getOrNull(session.questionIndex) ?: return
        val isCorrect = optionIndex == question.answer
        val earned = if (isCorrect) question.points else 0
        _quizState.update {
            it.copy(
                selectedOption = optionIndex,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                points = it.points + earned
            )
        }
    }

    fun advanceQuiz() {
        val dataset = (_datasetState.value as? DatasetUiState.Success)?.data ?: return
        val session = _quizState.value
        val questions = dataset.challenges[session.level] ?: return
        val isLast = session.questionIndex >= questions.lastIndex
        if (isLast) {
            val passed = session.correctCount >= ProgressRepository.PASS_THRESHOLD
            _quizState.update { it.copy(finished = true) }
            viewModelScope.launch {
                progressRepository.recordLevelResult(
                    level = session.level,
                    correct = session.correctCount,
                    points = session.points,
                    passed = passed
                )
            }
        } else {
            _quizState.update {
                it.copy(
                    questionIndex = it.questionIndex + 1,
                    selectedOption = null
                )
            }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressRepository.resetProgress()
        }
    }
}
