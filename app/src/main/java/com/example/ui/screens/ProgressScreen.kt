package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LevelProgress
import com.example.data.model.StreakState
import com.example.ui.components.LabAmbientParticles
import com.example.ui.components.ProgressGlowBar
import com.example.ui.components.RadialScoreGauge
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.TagBadge
import com.example.ui.components.bouncyPress
import com.example.ui.theme.BadCoral
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalChemoraPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WarnAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    totalLevels: Int,
    progressMap: Map<Int, LevelProgress>,
    streak: StreakState,
    onContinueLevel: (Int) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier,
    questionCounts: Map<Int, Int> = emptyMap()
) {
    var showResetDialog by remember { mutableStateOf(false) }

    var attempted = 0
    var attemptedQuestions = 0
    var done = 0
    var points = 0
    var correct = 0
    var nextLevel = totalLevels.coerceAtLeast(1)

    for (level in 1..totalLevels) {
        val record = progressMap[level]
        if (record != null) {
            attempted++
            attemptedQuestions += (questionCounts[level] ?: 10).coerceAtLeast(1)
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

    val accuracy = if (attemptedQuestions > 0) {
        ((correct.toFloat() / attemptedQuestions.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else {
        0
    }
    val fraction = if (totalLevels > 0) done.toFloat() / totalLevels.toFloat() else 0f

    val settings = LocalAppSettings.current
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalChemoraPalette.current
    val accent = colorScheme.primary
    val bg = colorScheme.background

    val animatedPoints by animateIntAsState(
        targetValue = points,
        animationSpec = if (settings.reduceMotion) tween(0) else tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "anim_points"
    )
    val animatedAccuracy by animateIntAsState(
        targetValue = accuracy,
        animationSpec = if (settings.reduceMotion) tween(0) else tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "anim_accuracy"
    )
    val animatedDone by animateIntAsState(
        targetValue = done,
        animationSpec = if (settings.reduceMotion) tween(0) else tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "anim_done"
    )

    val tierLabel = when {
        done >= 75 -> stringResource(R.string.tier_master)
        done >= 40 -> stringResource(R.string.tier_specialist)
        done >= 10 -> stringResource(R.string.tier_explorer)
        else -> stringResource(R.string.tier_novice)
    }

    val continueLabel = when {
        done == totalLevels && totalLevels > 0 -> stringResource(R.string.progress_replay_format, totalLevels)
        attempted > 0 -> stringResource(R.string.progress_continue_format, nextLevel)
        else -> stringResource(R.string.progress_start_level_1)
    }

    val continueInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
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
            StaggeredEntrance(index = 0) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(palette.border, LineSubtle, Color(0xFFA78BFA).copy(alpha = 0.45f))
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 152.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_progress_banner_1797839804891),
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
                                            0.0f to bg.copy(alpha = 0.90f),
                                            0.6f to bg.copy(alpha = 0.58f),
                                            1.0f to bg.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TagBadge(
                                    text = tierLabel,
                                    color = accent,
                                    background = bg.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = stringResource(R.string.progress_title),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = TextPrimary
                                )
                                ProgressGlowBar(
                                    progress = fraction,
                                    height = 8.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            RadialScoreGauge(
                                progress = fraction,
                                size = 92.dp,
                                strokeWidth = 8.dp,
                                startColor = accent,
                                endColor = Color(0xFFA78BFA)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${(fraction * 100).toInt()}%",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$animatedDone/$totalLevels",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            StaggeredEntrance(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Rounded.CheckCircle,
                        accent = GoodEmerald,
                        value = "$animatedDone / $totalLevels",
                        label = stringResource(R.string.progress_levels_completed),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Rounded.WorkspacePremium,
                        accent = accent,
                        value = animatedPoints.toString(),
                        label = stringResource(R.string.progress_best_points),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            StaggeredEntrance(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Rounded.TrackChanges,
                        accent = Color(0xFFA78BFA),
                        value = "$animatedAccuracy%",
                        label = stringResource(R.string.progress_accuracy),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = WarnAmber,
                        value = stringResource(R.string.progress_days_format, streak.count),
                        label = stringResource(R.string.progress_daily_streak),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            StaggeredEntrance(index = 3) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onContinueLevel(nextLevel) },
                        interactionSource = continueInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .bouncyPress(continueInteraction)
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
                            containerColor = colorScheme.surfaceVariant,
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
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colorScheme.surface,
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
    icon: ImageVector,
    accent: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(accent.copy(alpha = 0.35f), LineSubtle)
            )
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}
