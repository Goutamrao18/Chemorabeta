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
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckResult
import com.example.data.update.UpdateDownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val _downloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val downloadState: StateFlow<UpdateDownloadState> = _downloadState.asStateFlow()

    private var downloadJob: Job? = null
    private var updateCheckJob: Job? = null
    private var datasetLoadJob: Job? = null
    private var pendingInteractiveUpdateCheck = false

    init {
        viewModelScope.launch {
            progressRepository.updateDailyStreak()
            val prefs = progressRepository.settingsFlow.first()
            val elapsed = System.currentTimeMillis() - prefs.lastUpdateCheckMillis
            if (prefs.autoCheckUpdates && elapsed >= AppUpdateChecker.AUTO_CHECK_INTERVAL_MS) {
                checkForUpdates(silent = true)
            }
        }
        loadDataset()
    }

    fun refreshDailyStreak() {
        viewModelScope.launch {
            progressRepository.updateDailyStreak()
        }
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (updateCheckJob?.isActive == true) {
            if (!silent) {
                pendingInteractiveUpdateCheck = true
                _updateState.value = UpdateCheckResult.Checking
            }
            return
        }
        pendingInteractiveUpdateCheck = !silent
        if (!silent) {
            _updateState.value = UpdateCheckResult.Checking
            if (_downloadState.value is UpdateDownloadState.Error) {
                _downloadState.value = UpdateDownloadState.Idle
            }
        }
        updateCheckJob = viewModelScope.launch {
            val result = AppUpdateChecker.checkForUpdates(getApplication())
            val interactive = pendingInteractiveUpdateCheck
            val checkedAt = when (result) {
                is UpdateCheckResult.UpdateAvailable -> result.checkedAtMillis
                is UpdateCheckResult.UpToDate -> result.checkedAtMillis
                is UpdateCheckResult.NoReleasesYet -> result.checkedAtMillis
                is UpdateCheckResult.Error -> result.checkedAtMillis
                else -> System.currentTimeMillis()
            }
            if (interactive || result !is UpdateCheckResult.Error) {
                progressRepository.updateSettings { it.copy(lastUpdateCheckMillis = checkedAt) }
            }
            if (interactive || result is UpdateCheckResult.UpdateAvailable) {
                _updateState.value = result
            }
        }
    }

    fun startUpdateDownload(update: UpdateCheckResult.UpdateAvailable) {
        if (_downloadState.value is UpdateDownloadState.Downloading || !update.hasDirectApk) return
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _downloadState.value = UpdateDownloadState.Downloading(
                version = update.latestVersion,
                progress = if (update.apkSizeBytes > 0L) 0f else -1f,
                downloadedBytes = 0L,
                totalBytes = update.apkSizeBytes
            )
            try {
                val apkFile = AppUpdateChecker.downloadApk(
                    context = getApplication(),
                    update = update
                ) { downloaded, total, progress ->
                    _downloadState.value = UpdateDownloadState.Downloading(
                        version = update.latestVersion,
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                _downloadState.value = UpdateDownloadState.ReadyToInstall(
                    apkFile = apkFile,
                    version = update.latestVersion
                )
            } catch (e: CancellationException) {
                _downloadState.value = UpdateDownloadState.Idle
                throw e
            } catch (e: Exception) {
                _downloadState.value = UpdateDownloadState.Error(
                    message = e.message ?: "Could not download the update package."
                )
            }
        }
    }

    fun cancelUpdateDownload() {
        downloadJob?.cancel()
        downloadJob = null
        AppUpdateChecker.clearCachedUpdates(getApplication())
        _downloadState.value = UpdateDownloadState.Idle
    }

    fun resetDownloadState() {
        if (_downloadState.value !is UpdateDownloadState.Downloading) {
            _downloadState.value = UpdateDownloadState.Idle
        }
    }

    fun dismissUpdateVersion(version: String) {
        viewModelScope.launch {
            progressRepository.updateSettings { it.copy(dismissedUpdateVersion = version) }
        }
    }

    fun loadDataset() {
        if (datasetLoadJob?.isActive == true) return
        datasetLoadJob = viewModelScope.launch {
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

    fun ensureQuizLevel(level: Int) {
        if (_quizState.value.level != level) {
            _quizState.value = QuizSessionState(level = level)
        }
    }

    fun submitAnswer(optionIndex: Int) {
        val dataset = (_datasetState.value as? DatasetUiState.Success)?.data ?: return
        val session = _quizState.value
        if (session.selectedOption != null || session.finished) return
        val questions = dataset.challenges[session.level] ?: return
        val question = questions.getOrNull(session.questionIndex) ?: return
        if (optionIndex !in question.options.indices) return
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
        if (session.finished || session.selectedOption == null) return
        val questions = dataset.challenges[session.level] ?: return
        if (session.questionIndex !in questions.indices) return
        val isLast = session.questionIndex >= questions.lastIndex
        if (isLast) {
            val passed = session.correctCount >= ProgressRepository.PASS_THRESHOLD
            _quizState.update { it.copy(finished = true) }
            viewModelScope.launch {
                progressRepository.updateDailyStreak()
                progressRepository.recordLevelResult(
                    level = session.level,
                    correct = session.correctCount,
                    points = session.points,
                    passed = passed,
                    totalQuestions = questions.size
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

    val settings: StateFlow<com.example.data.model.AppSettings> = progressRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.example.data.model.AppSettings())

    fun updateSettings(transform: (com.example.data.model.AppSettings) -> com.example.data.model.AppSettings) {
        viewModelScope.launch {
            progressRepository.updateSettings(transform)
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            progressRepository.resetSettings()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressRepository.resetProgress()
        }
    }
}
