package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HeroLoopingVideo
import com.example.ui.components.LabAmbientParticles
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyPress
import com.example.ui.theme.AccentSky
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalChemoraPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarnAmber
import com.example.util.ChemoraWebLinks
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    knowledgeCount: Int,
    elementCount: Int,
    levelCount: Int,
    questionCount: Int,
    onStartChallenge: () -> Unit,
    onExploreLibrary: () -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val faqs = listOf(
        R.string.faq_q1 to R.string.faq_a1,
        R.string.faq_q2 to R.string.faq_a2,
        R.string.faq_q3 to R.string.faq_a3
    )

    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val toolbarColor = colorScheme.background.toArgb()
    val openSite: (String) -> Unit = { url ->
        ChemoraWebLinks.openInCustomTab(context, url, toolbarColor)
    }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            StaggeredEntrance(index = 0) {
                HeroBanner(
                    onStartChallenge = onStartChallenge,
                    onExploreLibrary = onExploreLibrary,
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        }

        item {
            StaggeredEntrance(index = 1) {
                LabMetricsStrip(
                    knowledgeCount = knowledgeCount,
                    elementCount = elementCount,
                    levelCount = levelCount,
                    questionCount = questionCount,
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StaggeredEntrance(index = 2) {
                    FeatureCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = colorScheme.primary,
                        title = stringResource(R.string.feature_know_title),
                        description = stringResource(R.string.feature_know_desc, knowledgeCount),
                        onClick = onExploreLibrary
                    )
                }
                StaggeredEntrance(index = 3) {
                    FeatureCard(
                        icon = Icons.Rounded.Quiz,
                        accent = GoodEmerald,
                        title = stringResource(R.string.feature_challenge_title),
                        description = stringResource(R.string.feature_challenge_desc, levelCount),
                        onClick = onStartChallenge
                    )
                }
                StaggeredEntrance(index = 4) {
                    FeatureCard(
                        icon = Icons.Rounded.Insights,
                        accent = WarnAmber,
                        title = stringResource(R.string.feature_progress_title),
                        description = stringResource(R.string.feature_progress_desc),
                        onClick = onOpenProgress
                    )
                }
                StaggeredEntrance(index = 5) {
                    WebLabCard(
                        onOpenUrl = openSite,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            StaggeredEntrance(index = 6) {
                Text(
                    text = stringResource(R.string.faq_heading),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                        .padding(top = 10.dp, bottom = 2.dp)
                )
            }
        }

        faqs.forEachIndexed { index, (questionRes, answerRes) ->
            item(key = "faq_$index") {
                StaggeredEntrance(index = 7 + index) {
                    FaqItem(
                        question = stringResource(questionRes),
                        answer = stringResource(answerRes),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp)
                            .testTag("faq_item_$index")
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    TextButton(onClick = { openSite(ChemoraWebLinks.BASE_URL) }) {
                        Text(
                            text = "chemora.runs-on.dev",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.primary
                        )
                    }
                    TextButton(onClick = { openSite(ChemoraWebLinks.PRIVACY_URL) }) {
                        Text(
                            text = stringResource(R.string.web_row_privacy_title),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    TextButton(onClick = { openSite(ChemoraWebLinks.TERMS_URL) }) {
                        Text(
                            text = stringResource(R.string.web_row_terms_title),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    TextButton(onClick = { openSite(ChemoraWebLinks.COOKIE_POLICY_URL) }) {
                        Text(
                            text = stringResource(R.string.web_row_cookies_title),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.home_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WebLabCard(
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val accent = AccentSky
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(accent.copy(alpha = 0.40f), LineSubtle)
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_web_lab_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.08f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.web_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.web_card_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenUrl(ChemoraWebLinks.BASE_URL) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = accent.copy(alpha = 0.12f),
                        contentColor = accent
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("home_open_web_lab_button")
                ) {
                    Text(
                        text = stringResource(R.string.web_action_open_site),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                OutlinedButton(
                    onClick = { onOpenUrl(ChemoraWebLinks.EXPERIMENTS_URL) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("home_open_experiments_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = GoodEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.web_action_experiments),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = { onOpenUrl(ChemoraWebLinks.LEARN_URL) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, LineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("home_open_guides_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.web_action_guides),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroBanner(
    onStartChallenge: () -> Unit,
    onExploreLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val palette = LocalChemoraPalette.current
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary
    val onAccent = colorScheme.onPrimary
    val bg = colorScheme.background

    // Animate strictly in graphicsLayer draw phase when ambient effects are on
    val animateDot = settings.ambientEffectsEnabled && !settings.reduceMotion
    val dotPulseState = if (animateDot) {
        rememberInfiniteTransition(label = "live_dot").animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "live_dot_alpha"
        )
    } else null
    val startInteraction = remember { MutableInteractionSource() }
    val exploreInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(accent.copy(alpha = 0.45f), LineSubtle, Color(0xFFA78BFA).copy(alpha = 0.35f))
            )
        ),
        color = colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 390.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.BottomStart
        ) {
            HeroLoopingVideo(
                videoResId = R.raw.hero,
                posterResId = R.drawable.img_hero_poster,
                enabled = settings.heroVideoEnabled && !settings.reduceMotion,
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
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to bg.copy(alpha = 0.06f),
                                0.38f to bg.copy(alpha = 0.28f),
                                0.72f to bg.copy(alpha = 0.72f),
                                1.0f to bg.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to bg.copy(alpha = 0.32f),
                                0.65f to Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = bg.copy(alpha = 0.58f),
                    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .graphicsLayer {
                                    alpha = dotPulseState?.value ?: 1f
                                }
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = stringResource(R.string.hero_eyebrow).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp
                            ),
                            color = accent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = bg.copy(alpha = 0.9f),
                            blurRadius = 16f
                        )
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        shadow = Shadow(
                            color = bg.copy(alpha = 0.75f),
                            blurRadius = 8f
                        )
                    ),
                    color = TextSecondary,
                    modifier = Modifier.widthIn(max = 560.dp)
                )
                Spacer(modifier = Modifier.height(22.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onStartChallenge,
                        interactionSource = startInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = onAccent
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .bouncyPress(startInteraction)
                            .testTag("home_start_challenge_button")
                    ) {
                        Text(
                            text = stringResource(R.string.cta_start_challenge),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onExploreLibrary,
                        interactionSource = exploreInteraction,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LineSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colorScheme.surfaceVariant.copy(alpha = 0.84f),
                            contentColor = TextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .bouncyPress(exploreInteraction)
                            .testTag("home_explore_library_button")
                    ) {
                        Text(
                            text = stringResource(R.string.cta_explore_library),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabMetricsStrip(
    knowledgeCount: Int,
    elementCount: Int,
    levelCount: Int,
    questionCount: Int,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val formattedQuestions = remember(questionCount) {
        when {
            questionCount >= 1000 && questionCount % 1000 == 0 -> "${questionCount / 1000}k"
            questionCount >= 1000 -> String.format(Locale.US, "%.1fk", questionCount / 1000f)
            else -> questionCount.toString()
        }
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, LineSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MetricPill(
                value = knowledgeCount.toString(),
                label = stringResource(R.string.stat_items),
                accent = colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                value = elementCount.toString(),
                label = stringResource(R.string.stat_elements),
                accent = AccentSky,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                value = levelCount.toString(),
                label = stringResource(R.string.stat_levels),
                accent = GoodEmerald,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                value = formattedQuestions,
                label = stringResource(R.string.stat_questions),
                accent = WarnAmber,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricPill(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(accent.copy(alpha = 0.34f), LineSubtle)
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .bouncyPress(interactionSource, pressedScale = 0.98f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.08f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accent.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FaqItem(
    question: String,
    answer: String,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalChemoraPalette.current
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 200),
        label = "faq_chevron"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, if (expanded) palette.border else LineSubtle),
        modifier = modifier
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) colorScheme.primary else TextMuted,
                    modifier = Modifier.rotate(rotation)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                )
            }
        }
    }
}
