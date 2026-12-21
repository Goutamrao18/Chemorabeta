package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.example.ui.components.ChemoraBottomBar
import com.example.ui.components.ChemoraNavRail
import com.example.ui.components.ChemoraTopBar
import com.example.ui.navigation.ChemoraRoutes
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.BgDeep
import com.example.ui.theme.TextMuted

@Composable
fun ChemoraApp(viewModel: ChemoraViewModel) {
    val datasetState by viewModel.datasetState.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    val knowState by viewModel.knowState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ChemoraRoutes.HOME

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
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
            .background(BgDeep)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = BgDeep,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                ChemoraTopBar(streakDays = streak.count)
            },
            bottomBar = {
                if (!useNavRail) {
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
            ) {
                if (useNavRail) {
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
                            CircularProgressIndicator(color = AccentCyan)
                            Text(
                                text = stringResource(R.string.loading_lab_data),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }

                    is DatasetUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.error_loading_data),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextMuted
                            )
                        }
                    }

                    is DatasetUiState.Success -> {
                        val dataset = state.data
                        NavHost(
                            navController = navController,
                            startDestination = ChemoraRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ChemoraRoutes.HOME) {
                                HomeScreen(
                                    knowledgeCount = dataset.knowledge.size,
                                    levelCount = dataset.totalLevels,
                                    onStartChallenge = { navigateToTab(ChemoraRoutes.CHALLENGE) },
                                    onExploreLibrary = { navigateToTab(ChemoraRoutes.KNOW) }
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
                                    onStartLevel = openQuizLevel
                                )
                            }

                            composable(
                                route = ChemoraRoutes.QUIZ,
                                arguments = listOf(navArgument("level") { type = NavType.IntType })
                            ) { backStack ->
                                val levelArg = backStack.arguments?.getInt("level") ?: quizState.level
                                val questions = dataset.challenges[levelArg].orEmpty()
                                QuizScreen(
                                    session = if (quizState.level == levelArg) quizState else quizState.copy(level = levelArg),
                                    questions = questions,
                                    totalLevels = dataset.totalLevels,
                                    onSelectOption = viewModel::submitAnswer,
                                    onNextQuestion = viewModel::advanceQuiz,
                                    onRetryLevel = { viewModel.startQuizLevel(levelArg) },
                                    onNextLevel = { nextLevel ->
                                        viewModel.startQuizLevel(nextLevel)
                                        navController.navigate(ChemoraRoutes.quizRoute(nextLevel)) {
                                            popUpTo(ChemoraRoutes.CHALLENGE)
                                        }
                                    },
                                    onQuitToLevels = {
                                        if (!navController.popBackStack(ChemoraRoutes.CHALLENGE, inclusive = false)) {
                                            navigateToTab(ChemoraRoutes.CHALLENGE)
                                        }
                                    },
                                    onGoToProgress = {
                                        navigateToTab(ChemoraRoutes.PROGRESS)
                                    }
                                )
                            }

                            composable(ChemoraRoutes.PROGRESS) {
                                ProgressScreen(
                                    totalLevels = dataset.totalLevels,
                                    progressMap = progressMap,
                                    streak = streak,
                                    onContinueLevel = openQuizLevel,
                                    onResetProgress = viewModel::resetProgress
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
