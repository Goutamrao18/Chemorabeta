package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LevelProgress
import com.example.data.model.StreakState
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentOnCyan
import com.example.ui.theme.BadCoral
import com.example.ui.theme.BgDeep
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    totalLevels: Int,
    progressMap: Map<Int, LevelProgress>,
    streak: StreakState,
    onContinueLevel: (Int) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }

    var attempted = 0
    var done = 0
    var points = 0
    var correct = 0
    var nextLevel = totalLevels.coerceAtLeast(1)

    for (level in 1..totalLevels) {
        val record = progressMap[level]
        if (record != null) {
            attempted++
            points += record.bestPoints
            correct += record.bestCorrect
            if (record.done) done++
        }
    }
    for (level in 1..totalLevels) {
        if (progressMap[level]?.done != true) {
            nextLevel = level
            break
        }
    }

    val accuracy = if (attempted > 0) {
        ((correct.toFloat() / (attempted * 10f)) * 100f).roundToInt()
    } else {
        0
    }
    val fraction by animateFloatAsState(
        targetValue = if (totalLevels > 0) done.toFloat() / totalLevels.toFloat() else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "overall_progress"
    )

    val continueLabel = when {
        done == totalLevels && totalLevels > 0 -> stringResource(R.string.progress_replay_format, totalLevels)
        attempted > 0 -> stringResource(R.string.progress_continue_format, nextLevel)
        else -> stringResource(R.string.progress_start_level_1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.progress_title),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    value = "$done / $totalLevels",
                    label = stringResource(R.string.progress_levels_completed),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = points.toString(),
                    label = stringResource(R.string.progress_best_points),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    value = "$accuracy%",
                    label = stringResource(R.string.progress_accuracy),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = stringResource(R.string.progress_days_format, streak.count),
                    label = stringResource(R.string.progress_daily_streak),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { fraction },
                color = AccentCyan,
                trackColor = CardElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onContinueLevel(nextLevel) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCyan,
                        contentColor = AccentOnCyan
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("progress_continue_button")
                ) {
                    Text(
                        text = continueLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardElevated,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("progress_reset_button")
                ) {
                    Text(
                        text = stringResource(R.string.progress_reset),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = CardSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = {
                Text(stringResource(R.string.reset_dialog_title))
            },
            text = {
                Text(stringResource(R.string.reset_dialog_body))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("reset_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.reset_dialog_confirm),
                        color = BadCoral
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("reset_cancel_button")
                ) {
                    Text(
                        text = stringResource(R.string.reset_dialog_cancel),
                        color = TextMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, LineSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = AccentCyan
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}
