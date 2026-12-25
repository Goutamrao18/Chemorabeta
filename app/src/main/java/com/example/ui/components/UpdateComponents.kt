package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckResult
import com.example.data.update.UpdateDownloadState
import com.example.ui.theme.BadCoral
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.LocalChemoraPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

fun formatLastChecked(context: Context, millis: Long): String {
    if (millis <= 0L) return context.getString(R.string.settings_last_checked_never)
    val ageMs = (System.currentTimeMillis() - millis).coerceAtLeast(0L)
    if (ageMs < 60_000L) return context.getString(R.string.settings_last_checked_just_now)
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(millis))
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        val kb = bytes.toDouble() / 1024.0
        String.format(Locale.US, "%.0f KB", kb)
    }
}

@Composable
fun InAppUpdateBanner(
    update: UpdateCheckResult.UpdateAvailable?,
    downloadState: UpdateDownloadState,
    onViewUpdate: () -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChemoraPalette.current
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary

    AnimatedVisibility(
        visible = update != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        if (update != null) {
            val titleText = when (downloadState) {
                is UpdateDownloadState.Downloading -> {
                    val pct = if (downloadState.progress >= 0f) (downloadState.progress * 100f).toInt() else 0
                    stringResource(R.string.update_downloading_banner, downloadState.version, pct)
                }
                is UpdateDownloadState.ReadyToInstall -> {
                    stringResource(R.string.update_ready_title, downloadState.version)
                }
                is UpdateDownloadState.Error -> {
                    stringResource(R.string.update_download_error_title)
                }
                else -> stringResource(R.string.update_banner_title, update.latestVersion)
            }
            val subtitleText = when (downloadState) {
                is UpdateDownloadState.Downloading -> {
                    if (downloadState.totalBytes > 0L) {
                        "${formatBytes(downloadState.downloadedBytes)} / ${formatBytes(downloadState.totalBytes)}"
                    } else {
                        formatBytes(downloadState.downloadedBytes)
                    }
                }
                is UpdateDownloadState.ReadyToInstall -> {
                    stringResource(R.string.update_ready_banner, downloadState.version)
                }
                is UpdateDownloadState.Error -> {
                    downloadState.message
                }
                else -> stringResource(R.string.update_banner_subtitle, update.currentVersion)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("in_app_update_banner")
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (downloadState) {
                                    is UpdateDownloadState.ReadyToInstall -> Icons.Rounded.InstallMobile
                                    is UpdateDownloadState.Downloading -> Icons.Rounded.Download
                                    else -> Icons.Rounded.SystemUpdate
                                },
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (downloadState !is UpdateDownloadState.Downloading) {
                            TextButton(
                                onClick = { onDismiss(update.latestVersion) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("update_banner_later_button")
                            ) {
                                Text(stringResource(R.string.update_action_later), color = TextMuted)
                            }
                        }
                        Button(
                            onClick = onViewUpdate,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("update_banner_now_button")
                        ) {
                            Text(
                                text = when (downloadState) {
                                    is UpdateDownloadState.ReadyToInstall -> stringResource(R.string.update_action_install_now)
                                    else -> stringResource(R.string.update_action_now)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                    if (downloadState is UpdateDownloadState.Downloading) {
                        if (downloadState.progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { downloadState.progress },
                                color = accent,
                                trackColor = colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                            )
                        } else {
                            LinearProgressIndicator(
                                color = accent,
                                trackColor = colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppUpdateDialog(
    state: UpdateCheckResult,
    downloadState: UpdateDownloadState,
    installedVersion: String,
    installedCode: Long,
    onCheckAgain: () -> Unit,
    onStartDownload: (UpdateCheckResult.UpdateAvailable) -> Unit,
    onCancelDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary

    var pendingInstallPath by rememberSaveable { mutableStateOf<String?>(null) }
    var installError by rememberSaveable { mutableStateOf<String?>(null) }
    var canInstallNow by rememberSaveable {
        mutableStateOf(AppUpdateChecker.canRequestPackageInstalls(context))
    }
    val installErrorMsg = stringResource(R.string.update_install_launch_error)

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstallNow = AppUpdateChecker.canRequestPackageInstalls(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val triggerInstall: (File) -> Unit = { apkFile ->
        installError = null
        val result = AppUpdateChecker.launchApkInstaller(context, apkFile)
        if (result.isFailure) {
            installError = result.exceptionOrNull()?.message ?: installErrorMsg
        }
    }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val path = pendingInstallPath
        pendingInstallPath = null
        canInstallNow = AppUpdateChecker.canRequestPackageInstalls(context)
        if (path != null && canInstallNow) {
            triggerInstall(File(path))
        }
    }

    val requestInstallWithPermission: (File) -> Unit = { apkFile ->
        canInstallNow = AppUpdateChecker.canRequestPackageInstalls(context)
        if (canInstallNow || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            triggerInstall(apkFile)
        } else {
            pendingInstallPath = apkFile.absolutePath
            runCatching {
                installPermissionLauncher.launch(AppUpdateChecker.createInstallPermissionIntent(context))
            }.onFailure {
                pendingInstallPath = null
                installError = installErrorMsg
            }
        }
    }

    val readyState = downloadState as? UpdateDownloadState.ReadyToInstall
    val downloadingState = downloadState as? UpdateDownloadState.Downloading
    val downloadErrorState = downloadState as? UpdateDownloadState.Error
    val availableState = state as? UpdateCheckResult.UpdateAvailable

    val icon = when {
        readyState != null -> Icons.Rounded.InstallMobile
        downloadingState != null -> Icons.Rounded.Download
        downloadErrorState != null -> Icons.Rounded.CloudOff
        state is UpdateCheckResult.UpdateAvailable -> Icons.Rounded.SystemUpdate
        state is UpdateCheckResult.UpToDate -> Icons.Rounded.CheckCircle
        state is UpdateCheckResult.Error -> Icons.Rounded.CloudOff
        else -> Icons.Rounded.Info
    }
    val iconTint = when {
        readyState != null -> GoodEmerald
        downloadErrorState != null || state is UpdateCheckResult.Error -> BadCoral
        state is UpdateCheckResult.UpToDate -> GoodEmerald
        else -> accent
    }
    val titleText = when {
        readyState != null -> stringResource(R.string.update_ready_title, readyState.version)
        downloadingState != null -> stringResource(R.string.update_downloading_title, downloadingState.version)
        downloadErrorState != null -> stringResource(R.string.update_download_error_title)
        state is UpdateCheckResult.Checking -> stringResource(R.string.settings_checking_updates)
        state is UpdateCheckResult.UpdateAvailable -> stringResource(R.string.update_available_title, state.latestVersion)
        state is UpdateCheckResult.UpToDate -> stringResource(R.string.update_up_to_date_title)
        state is UpdateCheckResult.NoReleasesYet -> stringResource(R.string.update_no_releases_title)
        state is UpdateCheckResult.Error -> stringResource(R.string.update_error_title)
        else -> stringResource(R.string.update_dialog_title)
    }

    AlertDialog(
        onDismissRequest = {
            if (downloadingState == null) onDismiss()
        },
        containerColor = colorScheme.surfaceVariant,
        titleContentColor = TextPrimary,
        textContentColor = TextMuted,
        icon = {
            if (state is UpdateCheckResult.Checking && downloadingState == null && readyState == null) {
                CircularProgressIndicator(
                    color = accent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = { Text(titleText) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    downloadingState != null -> {
                        if (downloadingState.progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { downloadingState.progress },
                                color = accent,
                                trackColor = colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            val pct = (downloadingState.progress * 100f).toInt()
                            val sizeText = if (downloadingState.totalBytes > 0L) {
                                "${formatBytes(downloadingState.downloadedBytes)} / ${formatBytes(downloadingState.totalBytes)} ($pct%)"
                            } else {
                                "$pct%"
                            }
                            Text(
                                text = sizeText,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        } else {
                            LinearProgressIndicator(
                                color = accent,
                                trackColor = colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Text(
                                text = formatBytes(downloadingState.downloadedBytes),
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }

                    readyState != null -> {
                        Text(
                            text = stringResource(
                                if (canInstallNow) R.string.update_ready_body
                                else R.string.update_permission_body
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }

                    downloadErrorState != null -> {
                        Text(
                            text = downloadErrorState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BadCoral
                        )
                    }

                    availableState != null -> {
                        val dateSuffix = if (availableState.publishedAt.isNotBlank()) " (${availableState.publishedAt})" else ""
                        Text(
                            text = stringResource(
                                R.string.update_available_body,
                                availableState.currentVersion,
                                availableState.latestVersion,
                                dateSuffix
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        if (availableState.hasDirectApk && availableState.apkSizeBytes > 0L) {
                            Text(
                                text = stringResource(
                                    R.string.update_apk_size_label,
                                    formatBytes(availableState.apkSizeBytes)
                                ),
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = accent
                            )
                        } else if (!availableState.hasDirectApk) {
                            Text(
                                text = stringResource(R.string.update_no_apk_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        if (availableState.releaseNotes.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.surface,
                                border = BorderStroke(1.dp, LineSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.update_notes_heading),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                    Text(
                                        text = availableState.releaseNotes,
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    state is UpdateCheckResult.Checking -> {
                        Text(
                            text = stringResource(R.string.settings_check_updates_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }

                    state is UpdateCheckResult.UpToDate -> {
                        Text(
                            text = stringResource(
                                R.string.update_up_to_date_body,
                                "Chemora v${state.currentVersion}",
                                "Build ${state.currentCode}",
                                state.latestTag
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }

                    state is UpdateCheckResult.NoReleasesYet -> {
                        Text(
                            text = stringResource(
                                R.string.update_no_releases_body,
                                "Chemora v${state.currentVersion}",
                                "Build ${state.currentCode}"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }

                    state is UpdateCheckResult.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }

                    else -> {
                        Text(
                            text = "Chemora v$installedVersion (Build $installedCode)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }

                if (installError != null) {
                    Text(
                        text = installError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = BadCoral
                    )
                }
            }
        },
        confirmButton = {
            when {
                downloadingState != null -> Spacer(modifier = Modifier.width(0.dp))

                readyState != null -> {
                    TextButton(
                        onClick = { requestInstallWithPermission(readyState.apkFile) },
                        modifier = Modifier.testTag("update_dialog_install_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (canInstallNow) R.string.update_action_install_now
                                else R.string.update_action_allow_install
                            ),
                            color = accent
                        )
                    }
                }

                downloadErrorState != null && availableState != null && availableState.hasDirectApk -> {
                    TextButton(
                        onClick = { onStartDownload(availableState) },
                        modifier = Modifier.testTag("update_dialog_retry_download_button")
                    ) {
                        Text(stringResource(R.string.update_action_retry), color = accent)
                    }
                }

                availableState != null -> {
                    TextButton(
                        onClick = {
                            if (availableState.hasDirectApk) {
                                onStartDownload(availableState)
                            } else {
                                openExternalUrl(context, availableState.releaseUrl)
                                onDismiss()
                            }
                        },
                        modifier = Modifier.testTag("update_dialog_download_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (availableState.hasDirectApk) R.string.update_action_download_install
                                else R.string.update_action_view_github
                            ),
                            color = accent
                        )
                    }
                }

                state is UpdateCheckResult.Error || state is UpdateCheckResult.NoReleasesYet -> {
                    TextButton(
                        onClick = onCheckAgain,
                        modifier = Modifier.testTag("update_dialog_retry_button")
                    ) {
                        Text(stringResource(R.string.update_action_check_again), color = accent)
                    }
                }

                state is UpdateCheckResult.Checking -> Spacer(modifier = Modifier.width(0.dp))

                else -> {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_dialog_ok), color = accent)
                    }
                }
            }
        },
        dismissButton = {
            when {
                downloadingState != null -> {
                    TextButton(
                        onClick = onCancelDownload,
                        modifier = Modifier.testTag("update_dialog_cancel_download_button")
                    ) {
                        Text(stringResource(R.string.update_action_cancel), color = BadCoral)
                    }
                }

                readyState != null -> {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_action_later), color = TextMuted)
                    }
                }

                downloadErrorState != null -> {
                    TextButton(
                        onClick = {
                            if (availableState != null) {
                                openExternalUrl(context, availableState.releaseUrl)
                            }
                            onDismiss()
                        }
                    ) {
                        Text(stringResource(R.string.update_action_view_github), color = TextMuted)
                    }
                }

                availableState != null -> {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_action_later), color = TextMuted)
                    }
                }

                state is UpdateCheckResult.NoReleasesYet -> {
                    TextButton(onClick = { openExternalUrl(context, AppUpdateChecker.REPO_URL) }) {
                        Text(stringResource(R.string.update_action_view_github), color = TextMuted)
                    }
                }

                state is UpdateCheckResult.UpToDate -> {
                    TextButton(onClick = { openExternalUrl(context, state.repoUrl) }) {
                        Text(stringResource(R.string.update_action_view_github), color = TextMuted)
                    }
                }

                else -> {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cd_close), color = TextMuted)
                    }
                }
            }
        }
    )
}
