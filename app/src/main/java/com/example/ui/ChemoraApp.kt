package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.DatasetUiState
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckResult
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ChemoraBottomBar
import com.example.ui.components.ChemoraNavRail
import com.example.ui.components.ChemoraTopBar
import com.example.ui.components.InAppUpdateBanner
import com.example.ui.navigation.ChemoraRoutes
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BadCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun ChemoraApp(viewModel: ChemoraViewModel) {
    val datasetState by viewModel.datasetState.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    val knowState by viewModel.knowState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var pendingTabRoute by remember { mutableStateOf<String?>(null) }

    val availableUpdate = (updateState as? UpdateCheckResult.UpdateAvailable)?.takeIf {
        it.latestVersion != settings.dismissedUpdateVersion
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ChemoraRoutes.HOME
    val isSettingsRoute = currentRoute == ChemoraRoutes.SETTINGS
    val isQuizRoute = currentRoute == ChemoraRoutes.QUIZ

    val bgColor = MaterialTheme.colorScheme.background
    val accentColor = MaterialTheme.colorScheme.primary

    val performTabNavigation: (String) -> Unit = { route ->
        while (navController.currentBackStackEntry?.destination?.route == ChemoraRoutes.QUIZ) {
            if (!navController.popBackStack()) break
        }
        if (navController.currentBackStackEntry?.destination?.route != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        val dataset = (datasetState as? DatasetUiState.Success)?.data
        val activeLevel = backStackEntry?.arguments?.getInt("level") ?: quizState.level
        val hasQuestions = dataset?.challenges?.get(activeLevel)?.isNotEmpty() == true
        if (isQuizRoute && !quizState.finished && hasQuestions && settings.confirmQuizExit) {
            pendingTabRoute = route
        } else {
            performTabNavigation(route)
        }
    }

    val openSettings: () -> Unit = {
        if (datasetState is DatasetUiState.Success) {
            navController.navigate(ChemoraRoutes.SETTINGS) {
                launchSingleTop = true
            }
        }
    }

    val openQuizLevel: (Int) -> Unit = { level ->
        viewModel.startQuizLevel(level)
        navController.navigate(ChemoraRoutes.quizRoute(level)) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = bgColor,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!isSettingsRoute) {
                    ChemoraTopBar(
                        streakDays = streak.count,
                        onOpenSettings = openSettings
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && !isSettingsRoute) {
                    ChemoraBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .let { if (useNavRail && !isSettingsRoute) it.navigationBarsPadding() else it }
            ) {
                if (useNavRail && !isSettingsRoute) {
                    ChemoraNavRail(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab
                    )
                }

                when (val state = datasetState) {
                    DatasetUiState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = accentColor)
                            Text(
                                text = stringResource(R.string.loading_lab_data),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }

                    is DatasetUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.error_loading_data),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            if (state.message.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = viewModel::loadDataset,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }

                    is DatasetUiState.Success -> {
                        val dataset = state.data
                        val questionCounts = remember(dataset.challenges) {
                            dataset.challenges.mapValues { it.value.size }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (!isSettingsRoute) {
                                InAppUpdateBanner(
                                    update = availableUpdate,
                                    downloadState = downloadState,
                                    onViewUpdate = { showUpdateDialog = true },
                                    onDismiss = viewModel::dismissUpdateVersion
                                )
                            }
                            NavHost(
                                navController = navController,
                                startDestination = ChemoraRoutes.HOME,
                                enterTransition = {
                                    if (settings.reduceMotion) {
                                        EnterTransition.None
                                    } else {
                                        fadeIn(animationSpec = tween(180)) + slideInVertically(
                                            animationSpec = tween(200),
                                            initialOffsetY = { it / 32 }
                                        )
                                    }
                                },
                                exitTransition = {
                                    if (settings.reduceMotion) {
                                        ExitTransition.None
                                    } else {
                                        fadeOut(animationSpec = tween(130))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(ChemoraRoutes.HOME) {
                                    HomeScreen(
                                        knowledgeCount = dataset.knowledge.size,
                                        elementCount = dataset.elements.size,
                                        levelCount = dataset.totalLevels,
                                        questionCount = dataset.challenges.values.sumOf { it.size },
                                        onStartChallenge = { navigateToTab(ChemoraRoutes.CHALLENGE) },
                                        onExploreLibrary = { navigateToTab(ChemoraRoutes.KNOW) },
                                        onOpenProgress = { navigateToTab(ChemoraRoutes.PROGRESS) }
                                    )
                                }

                                composable(ChemoraRoutes.KNOW) {
                                    KnowScreen(
                                        dataset = dataset,
                                        state = knowState,
                                        onSelectTab = viewModel::selectKnowTab,
                                        onCatalogQueryChange = viewModel::updateCatalogQuery,
                                        onCatalogCategoryChange = viewModel::selectCatalogCategory,
                                        onGlossaryQueryChange = viewModel::updateGlossaryQuery,
                                        onGlossaryCategoryChange = viewModel::selectGlossaryCategory,
                                        onOpenKnowledgeItem = viewModel::openKnowledgeDetail,
                                        onOpenElement = viewModel::openElementDetail,
                                        onToggleGlossaryTerm = viewModel::toggleGlossaryTerm
                                    )
                                }

                                composable(ChemoraRoutes.CHALLENGE) {
                                    ChallengeScreen(
                                        totalLevels = dataset.totalLevels,
                                        progressMap = progressMap,
                                        questionCounts = questionCounts,
                                        onStartLevel = openQuizLevel
                                    )
                                }

                                composable(
                                    route = ChemoraRoutes.QUIZ,
                                    arguments = listOf(navArgument("level") { type = NavType.IntType })
                                ) { backStack ->
                                    val levelArg = backStack.arguments?.getInt("level") ?: quizState.level
                                    LaunchedEffect(levelArg) {
                                        viewModel.ensureQuizLevel(levelArg)
                                    }
                                    val questions = dataset.challenges[levelArg].orEmpty()
                                    val sessionForLevel = if (quizState.level == levelArg) {
                                        quizState
                                    } else {
                                        QuizSessionState(level = levelArg)
                                    }
                                    QuizScreen(
                                        session = sessionForLevel,
                                        questions = questions,
                                        totalLevels = dataset.totalLevels,
                                        onSelectOption = viewModel::submitAnswer,
                                        onNextQuestion = viewModel::advanceQuiz,
                                        onRetryLevel = { viewModel.startQuizLevel(levelArg) },
                                        onNextLevel = { nextLevel ->
                                            viewModel.startQuizLevel(nextLevel)
                                            navController.navigate(ChemoraRoutes.quizRoute(nextLevel)) {
                                                popUpTo(backStack.destination.id) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        },
                                        onQuitToLevels = {
                                            performTabNavigation(ChemoraRoutes.CHALLENGE)
                                        },
                                        onGoToProgress = {
                                            performTabNavigation(ChemoraRoutes.PROGRESS)
                                        }
                                    )
                                }

                                composable(ChemoraRoutes.PROGRESS) {
                                    ProgressScreen(
                                        totalLevels = dataset.totalLevels,
                                        progressMap = progressMap,
                                        questionCounts = questionCounts,
                                        streak = streak,
                                        onContinueLevel = openQuizLevel,
                                        onResetProgress = viewModel::resetProgress
                                    )
                                }

                                composable(ChemoraRoutes.SETTINGS) {
                                    SettingsScreen(
                                        settings = settings,
                                        dataset = dataset,
                                        progressMap = progressMap,
                                        streak = streak,
                                        updateState = updateState,
                                        downloadState = downloadState,
                                        onCheckForUpdates = { viewModel.checkForUpdates(silent = false) },
                                        onStartDownload = viewModel::startUpdateDownload,
                                        onCancelDownload = viewModel::cancelUpdateDownload,
                                        onUpdateSettings = viewModel::updateSettings,
                                        onResetSettings = viewModel::resetSettings,
                                        onResetProgress = viewModel::resetProgress,
                                        onBack = { navController.popBackStack() },
                                        modifier = Modifier
                                            .statusBarsPadding()
                                            .navigationBarsPadding()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingTabRoute?.let { targetRoute ->
        AlertDialog(
            onDismissRequest = { pendingTabRoute = null },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = { Text(stringResource(R.string.quit_dialog_title)) },
            text = { Text(stringResource(R.string.quit_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingTabRoute = null
                        performTabNavigation(targetRoute)
                    },
                    modifier = Modifier.testTag("quit_confirm_button")
                ) {
                    Text(stringResource(R.string.quit_dialog_confirm), color = BadCoral)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingTabRoute = null },
                    modifier = Modifier.testTag("quit_cancel_button")
                ) {
                    Text(stringResource(R.string.reset_dialog_cancel), color = TextMuted)
                }
            }
        )
    }

    if (showUpdateDialog) {
        val context = LocalContext.current
        val installed = remember(context) { AppUpdateChecker.getInstalledVersion(context) }
        AppUpdateDialog(
            state = updateState,
            downloadState = downloadState,
            installedVersion = installed.versionName,
            installedCode = installed.versionCode,
            onCheckAgain = { viewModel.checkForUpdates(silent = false) },
            onStartDownload = viewModel::startUpdateDownload,
            onCancelDownload = viewModel::cancelUpdateDownload,
            onDismiss = { showUpdateDialog = false }
        )
    }
}
