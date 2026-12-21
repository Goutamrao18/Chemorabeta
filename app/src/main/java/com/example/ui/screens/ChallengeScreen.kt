package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LevelProgress
import com.example.data.model.QuizQuestion
import com.example.data.repository.ProgressRepository
import com.example.ui.QuizSessionState
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentOnCyan
import com.example.ui.theme.BadBorder
import com.example.ui.theme.BadCoral
import com.example.ui.theme.BadTint
import com.example.ui.theme.BgDeep
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoodBorder
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.GoodTint
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun ChallengeScreen(
    totalLevels: Int,
    progressMap: Map<Int, LevelProgress>,
    onStartLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = (1..totalLevels).count { progressMap[it]?.done == true }
    val levels = (1..totalLevels).toList()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 68.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = stringResource(R.string.challenge_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        R.string.challenge_summary,
                        completedCount,
                        totalLevels,
                        ProgressRepository.PASS_THRESHOLD
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }

        items(levels, key = { it }) { level ->
            val record = progressMap[level]
            val done = record?.done == true
            Surface(
                onClick = { onStartLevel(level) },
                shape = RoundedCornerShape(12.dp),
                color = if (done) GoodTint else CardSurface,
                border = BorderStroke(1.dp, if (done) GoodBorder else LineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .testTag("level_tile_$level")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = level.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (record != null) "${record.bestCorrect}/10" else "·",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = if (done) GoodEmerald else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun QuizScreen(
    session: QuizSessionState,
    questions: List<QuizQuestion>,
    totalLevels: Int,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRetryLevel: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onQuitToLevels: () -> Unit,
    onGoToProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onQuitToLevels)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        if (session.finished || questions.isEmpty()) {
            QuizResultsContent(
                level = session.level,
                correct = session.correctCount,
                total = questions.size.coerceAtLeast(10),
                points = session.points,
                hasNextLevel = session.level < totalLevels,
                onRetry = onRetryLevel,
                onNextLevel = { onNextLevel(session.level + 1) },
                onAllLevels = onQuitToLevels,
                onMyProgress = onGoToProgress
            )
        } else {
            val question = questions[session.questionIndex]
            val answered = session.selectedOption != null
            val isRight = session.selectedOption == question.answer
            val isLast = session.questionIndex >= questions.lastIndex
            val progress by animateFloatAsState(
                targetValue = session.questionIndex.toFloat() / questions.size.coerceAtLeast(1),
                animationSpec = tween(durationMillis = 250),
                label = "quiz_progress"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.quiz_meta_format,
                        session.level,
                        session.questionIndex + 1,
                        questions.size,
                        question.topic,
                        question.difficulty
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                LinearProgressIndicator(
                    progress = { progress },
                    color = AccentCyan,
                    trackColor = CardElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp, lineHeight = 29.sp),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))

                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = session.selectedOption == idx
                    val isAnswerOption = idx == question.answer

                    val bgColor = when {
                        answered && isAnswerOption -> GoodTint
                        answered && isSelected && !isAnswerOption -> BadTint
                        else -> CardSurface
                    }
                    val borderColor = when {
                        answered && isAnswerOption -> GoodBorder
                        answered && isSelected && !isAnswerOption -> BadBorder
                        else -> LineSubtle
                    }

                    Surface(
                        onClick = { if (!answered) onSelectOption(idx) },
                        enabled = !answered,
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = answered,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawRect(
                                        color = if (isRight) GoodEmerald else AccentCyan,
                                        topLeft = Offset.Zero,
                                        size = Size(width = 4.dp.toPx(), height = size.height)
                                    )
                                }
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isRight) GoodEmerald else BadCoral
                                        )
                                    ) {
                                        append(
                                            stringResource(
                                                if (isRight) R.string.quiz_correct_prefix
                                                else R.string.quiz_wrong_prefix
                                            )
                                        )
                                    }
                                    append(question.explanation)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)
                            )
                        }

                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentCyan,
                                contentColor = AccentOnCyan
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text(
                                text = stringResource(
                                    if (isLast) R.string.quiz_see_results else R.string.quiz_next_question
                                ),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onQuitToLevels,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardElevated,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quiz_quit_button")
                ) {
                    Text(
                        text = stringResource(R.string.quiz_quit_level),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizResultsContent(
    level: Int,
    correct: Int,
    total: Int,
    points: Int,
    hasNextLevel: Boolean,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit,
    onAllLevels: () -> Unit,
    onMyProgress: () -> Unit
) {
    val passed = correct >= ProgressRepository.PASS_THRESHOLD

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, if (passed) GoodBorder else LineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(
                        if (passed) R.string.result_level_complete else R.string.result_level_incomplete,
                        level
                    ).uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                    color = if (passed) GoodEmerald else AccentCyan,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$correct / $total",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                    color = AccentCyan
                )
                Text(
                    text = stringResource(R.string.result_points_run, points),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Text(
                    text = stringResource(
                        if (passed) R.string.result_pass_message else R.string.result_fail_message,
                        ProgressRepository.PASS_THRESHOLD
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LineSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .weight(1f)
                            .testTag("result_try_again_button")
                    ) {
                        Text(stringResource(R.string.result_try_again))
                    }
                    if (hasNextLevel) {
                        Button(
                            onClick = onNextLevel,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentCyan,
                                contentColor = AccentOnCyan
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .weight(1f)
                                .testTag("result_next_level_button")
                        ) {
                            Text(stringResource(R.string.result_next_level))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    OutlinedButton(
                        onClick = onAllLevels,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LineSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .weight(1f)
                            .testTag("result_all_levels_button")
                    ) {
                        Text(stringResource(R.string.result_all_levels))
                    }
                    OutlinedButton(
                        onClick = onMyProgress,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LineSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .weight(1f)
                            .testTag("result_progress_button")
                    ) {
                        Text(stringResource(R.string.result_my_progress))
                    }
                }
            }
        }
    }
}
