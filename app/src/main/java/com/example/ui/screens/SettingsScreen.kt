package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccentPreset
import com.example.data.model.AppSettings
import com.example.data.model.LabDataset
import com.example.data.model.LevelProgress
import com.example.data.model.StreakState
import com.example.data.model.SurfacePreset
import com.example.data.model.TextScalePreset
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckResult
import com.example.data.update.UpdateDownloadState
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.formatLastChecked
import com.example.ui.theme.BadCoral
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.GoodTint
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.accentColorFor
import com.example.util.ChemoraWebLinks
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    dataset: LabDataset?,
    progressMap: Map<Int, LevelProgress>,
    streak: StreakState,
    updateState: UpdateCheckResult,
    downloadState: UpdateDownloadState,
    onCheckForUpdates: () -> Unit,
    onStartDownload: (UpdateCheckResult.UpdateAvailable) -> Unit,
    onCancelDownload: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onResetSettings: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val installedInfo = remember(context) { AppUpdateChecker.getInstalledVersion(context) }
    val versionInfo = remember(installedInfo) {
        installedInfo.versionName to "Build ${installedInfo.versionCode}"
    }
    val installedVersionCode = installedInfo.versionCode

    var showUpdateDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(statusNotice) {
        if (statusNotice != null) {
            delay(3500)
            statusNotice = null
        }
    }

    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val bg = MaterialTheme.colorScheme.background

    val completedLevels = remember(progressMap, dataset) {
        val total = dataset?.totalLevels ?: 100
        (1..total).count { progressMap[it]?.done == true }
    }
    val totalPoints = remember(progressMap) { progressMap.values.sumOf { it.bestPoints } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(bg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 800.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }
        }

        if (statusNotice != null) {
            item {
                Surface(
                    onClick = { statusNotice = null },
                    shape = RoundedCornerShape(12.dp),
                    color = GoodTint,
                    border = BorderStroke(1.dp, GoodEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 800.dp)
                ) {
                    Text(
                        text = statusNotice.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoodEmerald,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Section 1: Appearance & Color
        item {
            SettingsCard(
                title = stringResource(R.string.settings_section_appearance),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.settings_accent_label),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            val swatch = accentColorFor(preset)
                            val selected = settings.accentPreset == preset
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) swatch.copy(alpha = 0.18f) else Color.Transparent)
                                    .clickable {
                                        onUpdateSettings { it.copy(accentPreset = preset) }
                                    }
                                    .semantics { contentDescription = preset.label }
                                    .testTag("accent_${preset.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else LineSubtle,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = LineSubtle)

                    Text(
                        text = stringResource(R.string.settings_surface_label),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SurfacePreset.entries.forEach { preset ->
                            OptionChip(
                                label = preset.label,
                                selected = settings.surfacePreset == preset,
                                accent = accent,
                                onClick = { onUpdateSettings { it.copy(surfacePreset = preset) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("surface_${preset.key}")
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = LineSubtle)

                    Text(
                        text = stringResource(R.string.settings_text_size_label),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextScalePreset.entries.forEach { preset ->
                            OptionChip(
                                label = preset.label,
                                selected = settings.textScalePreset == preset,
                                accent = accent,
                                onClick = { onUpdateSettings { it.copy(textScalePreset = preset) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("text_scale_${preset.key}")
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Performance & Motion
        item {
            SettingsCard(
                title = stringResource(R.string.settings_section_performance),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                ToggleRow(
                    title = stringResource(R.string.settings_hero_video_title),
                    description = stringResource(R.string.settings_hero_video_desc),
                    checked = settings.heroVideoEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(heroVideoEnabled = checked) } },
                    testTag = "toggle_hero_video"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_ambient_title),
                    description = stringResource(R.string.settings_ambient_desc),
                    checked = settings.ambientEffectsEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(ambientEffectsEnabled = checked) } },
                    testTag = "toggle_ambient_effects"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_reduce_motion_title),
                    description = stringResource(R.string.settings_reduce_motion_desc),
                    checked = settings.reduceMotion,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(reduceMotion = checked) } },
                    testTag = "toggle_reduce_motion"
                )
            }
        }

        // Section 3: App & Quiz Behaviour
        item {
            SettingsCard(
                title = stringResource(R.string.settings_section_behaviour),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                ToggleRow(
                    title = stringResource(R.string.settings_haptics_title),
                    description = stringResource(R.string.settings_haptics_desc),
                    checked = settings.hapticFeedback,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(hapticFeedback = checked) } },
                    testTag = "toggle_haptics"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_streak_badge_title),
                    description = stringResource(R.string.settings_streak_badge_desc),
                    checked = settings.showStreakBadge,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showStreakBadge = checked) } },
                    testTag = "toggle_streak_badge"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_auto_explain_title),
                    description = stringResource(R.string.settings_auto_explain_desc),
                    checked = settings.autoShowExplanation,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(autoShowExplanation = checked) } },
                    testTag = "toggle_auto_explain"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_confirm_quit_title),
                    description = stringResource(R.string.settings_confirm_quit_desc),
                    checked = settings.confirmQuizExit,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(confirmQuizExit = checked) } },
                    testTag = "toggle_confirm_quit"
                )
            }
        }

        // Section 4: App Status
        item {
            SettingsCard(
                title = stringResource(R.string.settings_section_status),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                StatusRow(
                    label = stringResource(R.string.status_offline),
                    value = stringResource(R.string.status_ready),
                    valueColor = GoodEmerald
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                StatusRow(
                    label = stringResource(R.string.status_dataset),
                    value = if (dataset != null) {
                        "${dataset.knowledge.size} items · ${dataset.elements.size} elements · ${dataset.totalLevels} levels"
                    } else {
                        stringResource(R.string.loading_lab_data)
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                StatusRow(
                    label = stringResource(R.string.status_progress),
                    value = "$completedLevels/${dataset?.totalLevels ?: 100} done · $totalPoints pts · ${streak.count}d streak"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                StatusRow(
                    label = stringResource(R.string.status_hero_video),
                    value = stringResource(
                        if (settings.heroVideoEnabled && !settings.reduceMotion) R.string.status_video_playing
                        else R.string.status_video_poster
                    ),
                    valueColor = if (settings.heroVideoEnabled && !settings.reduceMotion) accent else TextMuted
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                StatusRow(
                    label = stringResource(R.string.status_performance),
                    value = stringResource(
                        if (settings.ambientEffectsEnabled && !settings.reduceMotion) R.string.status_perf_full
                        else R.string.status_perf_smooth
                    ),
                    valueColor = GoodEmerald
                )
            }
        }

        // Section 5: Updates & Data
        item {
            val resetDoneMsg = stringResource(R.string.reset_settings_done)
            val isChecking = updateState is UpdateCheckResult.Checking || downloadState is UpdateDownloadState.Downloading
            val updateStatusText = when {
                downloadState is UpdateDownloadState.Downloading -> {
                    val pct = if (downloadState.progress >= 0f) (downloadState.progress * 100f).toInt() else 0
                    stringResource(R.string.update_downloading_banner, downloadState.version, pct)
                }
                downloadState is UpdateDownloadState.ReadyToInstall -> {
                    stringResource(R.string.update_ready_title, downloadState.version)
                }
                updateState is UpdateCheckResult.Checking -> stringResource(R.string.settings_checking_updates)
                updateState is UpdateCheckResult.UpdateAvailable -> stringResource(R.string.update_status_available, updateState.latestVersion)
                updateState is UpdateCheckResult.UpToDate -> stringResource(R.string.update_status_current)
                updateState is UpdateCheckResult.NoReleasesYet -> stringResource(R.string.update_status_no_release)
                updateState is UpdateCheckResult.Error -> stringResource(R.string.update_status_failed)
                else -> stringResource(R.string.settings_check_updates_desc)
            }
            val lastCheckedLabel = remember(settings.lastUpdateCheckMillis, context) {
                formatLastChecked(context, settings.lastUpdateCheckMillis)
            }
            SettingsCard(
                title = stringResource(R.string.settings_section_updates),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                StatusRow(
                    label = stringResource(R.string.settings_version_label),
                    value = "v${versionInfo.first} (${versionInfo.second})",
                    valueColor = accent
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                StatusRow(
                    label = stringResource(R.string.settings_last_checked_label),
                    value = lastCheckedLabel,
                    valueColor = if (updateState is UpdateCheckResult.UpdateAvailable) accent else TextMuted
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ToggleRow(
                    title = stringResource(R.string.settings_auto_check_updates_title),
                    description = stringResource(R.string.settings_auto_check_updates_desc),
                    checked = settings.autoCheckUpdates,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(autoCheckUpdates = checked) } },
                    testTag = "toggle_auto_check_updates"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            showUpdateDialog = true
                            if (downloadState is UpdateDownloadState.Idle && updateState !is UpdateCheckResult.UpdateAvailable) {
                                onCheckForUpdates()
                            }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("settings_check_updates_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            color = accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_check_updates),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary
                        )
                        Text(
                            text = updateStatusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                downloadState is UpdateDownloadState.ReadyToInstall -> GoodEmerald
                                downloadState is UpdateDownloadState.Downloading -> accent
                                updateState is UpdateCheckResult.UpdateAvailable -> accent
                                updateState is UpdateCheckResult.UpToDate -> GoodEmerald
                                updateState is UpdateCheckResult.Error -> BadCoral
                                else -> TextMuted
                            }
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.Refresh,
                    iconTint = TextPrimary,
                    title = stringResource(R.string.settings_reset_defaults),
                    description = stringResource(R.string.settings_reset_defaults_desc),
                    onClick = {
                        onResetSettings()
                        statusNotice = resetDoneMsg
                    },
                    testTag = "settings_reset_defaults_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    iconTint = BadCoral,
                    title = stringResource(R.string.progress_reset),
                    description = stringResource(R.string.settings_reset_progress_desc),
                    onClick = { showResetProgressDialog = true },
                    titleColor = BadCoral,
                    testTag = "settings_reset_progress_row"
                )
            }
        }

        // Section 6: Chemora Website
        item {
            val toolbarColor = bg.toArgb()
            val openSite: (String) -> Unit = { url ->
                ChemoraWebLinks.openInCustomTab(context, url, toolbarColor)
            }
            SettingsCard(
                title = stringResource(R.string.settings_section_website),
                surface = surface,
                modifier = Modifier.widthIn(max = 800.dp)
            ) {
                ActionRow(
                    icon = Icons.Rounded.Language,
                    iconTint = accent,
                    title = stringResource(R.string.web_row_home_title),
                    description = stringResource(R.string.web_row_home_desc),
                    onClick = { openSite(ChemoraWebLinks.BASE_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_home_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.Science,
                    iconTint = GoodEmerald,
                    title = stringResource(R.string.web_row_experiments_title),
                    description = stringResource(R.string.web_row_experiments_desc),
                    onClick = { openSite(ChemoraWebLinks.EXPERIMENTS_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_experiments_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconTint = accent,
                    title = stringResource(R.string.web_row_learn_title),
                    description = stringResource(R.string.web_row_learn_desc),
                    onClick = { openSite(ChemoraWebLinks.LEARN_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_learn_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.Policy,
                    iconTint = TextMuted,
                    title = stringResource(R.string.web_row_privacy_title),
                    description = ChemoraWebLinks.PRIVACY_URL,
                    onClick = { openSite(ChemoraWebLinks.PRIVACY_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_privacy_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.Info,
                    iconTint = TextMuted,
                    title = stringResource(R.string.web_row_terms_title),
                    description = ChemoraWebLinks.TERMS_URL,
                    onClick = { openSite(ChemoraWebLinks.TERMS_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_terms_row"
                )
                HorizontalDivider(thickness = 1.dp, color = LineSubtle)
                ActionRow(
                    icon = Icons.Rounded.Info,
                    iconTint = TextMuted,
                    title = stringResource(R.string.web_row_cookies_title),
                    description = ChemoraWebLinks.COOKIE_POLICY_URL,
                    onClick = { openSite(ChemoraWebLinks.COOKIE_POLICY_URL) },
                    trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    testTag = "settings_web_cookies_row"
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showUpdateDialog) {
        AppUpdateDialog(
            state = updateState,
            downloadState = downloadState,
            installedVersion = versionInfo.first,
            installedCode = installedVersionCode,
            onCheckAgain = onCheckForUpdates,
            onStartDownload = onStartDownload,
            onCancelDownload = onCancelDownload,
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            containerColor = surfaceVariant,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = { Text(stringResource(R.string.reset_dialog_title)) },
            text = { Text(stringResource(R.string.reset_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetProgressDialog = false
                        onResetProgress()
                    }
                ) {
                    Text(stringResource(R.string.reset_dialog_confirm), color = BadCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetProgressDialog = false }) {
                    Text(stringResource(R.string.reset_dialog_cancel), color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    surface: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = surface,
            border = BorderStroke(1.dp, LineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.7f) else LineSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) accent else TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    onClick: () -> Unit,
    titleColor: Color = TextPrimary,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = titleColor
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
