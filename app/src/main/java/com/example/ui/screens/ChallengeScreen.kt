package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.components.CompletionConfettiCanvas
import com.example.ui.components.LabAmbientParticles
import com.example.ui.components.ProgressGlowBar
import com.example.ui.components.RadialScoreGauge
import com.example.ui.components.bouncyPress
import com.example.ui.theme.BadBorder
import com.example.ui.theme.BadCoral
import com.example.ui.theme.BadTint
import com.example.ui.theme.GoodBorder
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.GoodTint
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalChemoraPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun ChallengeScreen(
    totalLevels: Int,
    progressMap: Map<Int, LevelProgress>,
    onStartLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
    questionCounts: Map<Int, Int> = emptyMap()
) {
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalChemoraPalette.current
    val completedCount = remember(progressMap, totalLevels) {
        (1..totalLevels).count { progressMap[it]?.done == true }
    }
    val completionFraction = if (totalLevels > 0) completedCount.toFloat() / totalLevels.toFloat() else 0f
    val levels = remember(totalLevels) { (1..totalLevels).toList() }
    val tileShape = remember { RoundedCornerShape(12.dp) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 68.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(palette.border, LineSubtle, GoodBorder.copy(alpha = 0.5f))
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 136.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_challenge_banner_1797839788205),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    LabAmbientParticles(
                        modifier = Modifier.matchParentSize(),
                        particleCount = 10
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to colorScheme.background.copy(alpha = 0.88f),
                                        0.58f to colorScheme.background.copy(alpha = 0.62f),
                                        1.0f to colorScheme.background.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.challenge_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(
                                    R.string.challenge_summary,
                                    completedCount,
                                    totalLevels,
                                    ProgressRepository.PASS_THRESHOLD
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.82f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ProgressGlowBar(
                                progress = completionFraction,
                                height = 7.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        RadialScoreGauge(
                            progress = completionFraction,
                            size = 76.dp,
                            strokeWidth = 6.dp
                        ) {
                            Text(
                                text = "${(completionFraction * 100).toInt()}%",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        items(levels, key = { it }) { level ->
            val record = progressMap[level]
            val done = record?.done == true
            val levelQuestions = questionCounts[level] ?: 10
            // Lightweight Box avoids 100 Surface + animation coroutine allocations
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 62.dp)
                    .clip(tileShape)
                    .background(if (done) GoodTint else colorScheme.surface)
                    .border(1.dp, if (done) GoodBorder else LineSubtle, tileShape)
                    .clickable { onStartLevel(level) }
                    .padding(vertical = 10.dp, horizontal = 4.dp)
                    .testTag("level_tile_$level"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = level.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (done) GoodEmerald else TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (record != null) "${record.bestCorrect}/$levelQuestions" else "·",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = if (done) GoodEmerald else TextMuted
                )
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
    val settings = LocalAppSettings.current
    val colorScheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var showQuitDialog by remember { mutableStateOf(false) }
    var explanationRevealed by remember(session.level, session.questionIndex) { mutableStateOf(false) }
    val selectedByQuestion = remember(session.level) { mutableStateMapOf<Int, Int>() }
    if (session.questionIndex == 0 && session.selectedOption == null && selectedByQuestion.isNotEmpty()) {
        selectedByQuestion.clear()
    }
    session.selectedOption?.let { sel ->
        selectedByQuestion[session.questionIndex] = sel
    }

    val requestQuit: () -> Unit = {
        if (!session.finished && questions.isNotEmpty() && settings.confirmQuizExit) {
            showQuitDialog = true
        } else {
            onQuitToLevels()
        }
    }

    BackHandler(onBack = requestQuit)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (questions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.quiz_level_unavailable, session.level),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onQuitToLevels,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.result_all_levels))
                }
            }
        } else if (session.finished) {
            QuizResultsContent(
                level = session.level,
                correct = session.correctCount,
                total = questions.size.coerceAtLeast(1),
                points = session.points,
                hasNextLevel = session.level < totalLevels,
                onRetry = onRetryLevel,
                onNextLevel = { onNextLevel(session.level + 1) },
                onAllLevels = onQuitToLevels,
                onMyProgress = onGoToProgress
            )
        } else {
            val question = questions.getOrNull(session.questionIndex) ?: return@Box
            val answered = session.selectedOption != null
            val isRight = session.selectedOption == question.answer
            val isLast = session.questionIndex >= questions.lastIndex
            val progress = session.questionIndex.toFloat() / questions.size.coerceAtLeast(1)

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

                ProgressGlowBar(
                    progress = if (answered) (session.questionIndex + 1).toFloat() / questions.size.coerceAtLeast(1) else progress,
                    height = 8.dp
                )

                AnimatedContent(
                    targetState = session.level to session.questionIndex,
                    transitionSpec = {
                        if (settings.reduceMotion) {
                            EnterTransition.None.togetherWith(ExitTransition.None)
                        } else {
                            (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 6 })
                                .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { -it / 8 })
                        }
                    },
                    label = "quiz_question_transition"
                ) { (_, qIdx) ->
                    val currentQ = questions.getOrNull(qIdx) ?: question
                    val qSelectedOption = if (qIdx == session.questionIndex) {
                        session.selectedOption
                    } else {
                        selectedByQuestion[qIdx]
                    }
                    val qAnswered = qSelectedOption != null
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentQ.question,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 21.sp,
                                lineHeight = 29.sp
                            ),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        currentQ.options.forEachIndexed { idx, optionText ->
                            val isSelected = qSelectedOption == idx
                            val isAnswerOption = idx == currentQ.answer
                            val optionLetter = ('A' + idx).toString()

                            val bgColor = when {
                                qAnswered && isAnswerOption -> GoodTint
                                qAnswered && isSelected && !isAnswerOption -> BadTint
                                else -> colorScheme.surface
                            }
                            val borderColor = when {
                                qAnswered && isAnswerOption -> GoodBorder
                                qAnswered && isSelected && !isAnswerOption -> BadBorder
                                else -> LineSubtle
                            }
                            val badgeColor = when {
                                qAnswered && isAnswerOption -> GoodEmerald
                                qAnswered && isSelected && !isAnswerOption -> BadCoral
                                else -> colorScheme.primary
                            }
                            val interaction = remember { MutableInteractionSource() }

                            Surface(
                                onClick = {
                                    if (!qAnswered) {
                                        if (settings.hapticFeedback) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onSelectOption(idx)
                                    }
                                },
                                enabled = !qAnswered,
                                interactionSource = interaction,
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .bouncyPress(interaction, pressedScale = 0.98f)
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optionLetter,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                    }
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (qAnswered && isAnswerOption) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = GoodEmerald,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (qAnswered && isSelected && !isAnswerOption) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            tint = BadCoral,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = answered,
                    enter = if (settings.reduceMotion) EnterTransition.None else fadeIn(tween(200)) + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (settings.autoShowExplanation || explanationRevealed) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawWithContent {
                                            drawContent()
                                            drawRect(
                                                color = if (isRight) GoodEmerald else BadCoral,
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
                            }
                        } else {
                            OutlinedButton(
                                onClick = { explanationRevealed = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, LocalChemoraPalette.current.border),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colorScheme.surfaceVariant,
                                    contentColor = colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quiz_reveal_explanation_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_reveal_explanation),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        val nextInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onNextQuestion,
                            interactionSource = nextInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .bouncyPress(nextInteraction)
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
                    onClick = requestQuit,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surfaceVariant,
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

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            containerColor = colorScheme.surface,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = { Text(stringResource(R.string.quit_dialog_title)) },
            text = { Text(stringResource(R.string.quit_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showQuitDialog = false
                        onQuitToLevels()
                    },
                    modifier = Modifier.testTag("quit_confirm_button")
                ) {
                    Text(stringResource(R.string.quit_dialog_confirm), color = BadCoral)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuitDialog = false },
                    modifier = Modifier.testTag("quit_cancel_button")
                ) {
                    Text(stringResource(R.string.reset_dialog_cancel), color = TextMuted)
                }
            }
        )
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
    val colorScheme = MaterialTheme.colorScheme
    val passed = correct >= ProgressRepository.PASS_THRESHOLD
    val ratio = if (total > 0) correct.toFloat() / total.toFloat() else 0f

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (passed) {
            CompletionConfettiCanvas(
                triggerKey = "${level}_${correct}_${points}",
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surface,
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
                        color = if (passed) GoodEmerald else colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    RadialScoreGauge(
                        progress = ratio,
                        size = 128.dp,
                        strokeWidth = 10.dp,
                        startColor = if (passed) colorScheme.primary else BadCoral,
                        endColor = if (passed) GoodEmerald else colorScheme.primary
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$correct/$total",
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                                color = if (passed) GoodEmerald else TextPrimary
                            )
                            Text(
                                text = "${(ratio * 100).toInt()}%",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.result_points_run, points),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary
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
                                containerColor = colorScheme.surfaceVariant,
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
                                    containerColor = colorScheme.primary,
                                    contentColor = colorScheme.onPrimary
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
                                containerColor = colorScheme.surfaceVariant,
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
                                containerColor = colorScheme.surfaceVariant,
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
}
