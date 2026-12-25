package com.example.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult

    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseName: String,
        val releaseNotes: String,
        val releaseUrl: String,
        val publishedAt: String,
        val checkedAtMillis: Long,
        val apkDownloadUrl: String = "",
        val apkFileName: String = "",
        val apkSizeBytes: Long = 0L,
        val apkSha256: String = ""
    ) : UpdateCheckResult {
        val hasDirectApk: Boolean get() = apkDownloadUrl.isNotBlank()
    }

    data class UpToDate(
        val currentVersion: String,
        val currentCode: Long,
        val latestTag: String,
        val repoUrl: String,
        val checkedAtMillis: Long
    ) : UpdateCheckResult

    data class NoReleasesYet(
        val currentVersion: String,
        val currentCode: Long,
        val repoUrl: String,
        val checkedAtMillis: Long
    ) : UpdateCheckResult

    data class Error(
        val message: String,
        val checkedAtMillis: Long
    ) : UpdateCheckResult
}

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState

    data class Downloading(
        val version: String,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState

    data class ReadyToInstall(
        val apkFile: File,
        val version: String
    ) : UpdateDownloadState

    data class Error(
        val message: String
    ) : UpdateDownloadState
}

data class InstalledVersionInfo(
    val versionName: String,
    val versionCode: Long
)

object AppUpdateChecker {

    const val REPO_OWNER = "Goutamrao18"
    const val REPO_NAME = "Chemorabeta"
    const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    const val RELEASES_URL = "$REPO_URL/releases"
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val TAGS_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/tags?per_page=20"
    private const val TIMEOUT_MS = 10_000
    private const val DOWNLOAD_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 5
    private const val UPDATES_DIR = "updates"
    private const val UNKNOWN_TOTAL_PROGRESS_STEP_BYTES = 64L * 1024L
    const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

    fun getInstalledVersion(context: Context): InstalledVersionInfo {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            InstalledVersionInfo(
                versionName = info.versionName?.ifBlank { "1.0" } ?: "1.0",
                versionCode = code
            )
        }.getOrDefault(InstalledVersionInfo(versionName = "1.0", versionCode = 1L))
    }

    suspend fun checkForUpdates(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        val installed = getInstalledVersion(context)
        val now = System.currentTimeMillis()
        try {
            val releaseResp = httpGet(LATEST_RELEASE_API)
            when (releaseResp.code) {
                HttpURLConnection.HTTP_OK -> {
                    val json = JSONObject(releaseResp.body)
                    val tagName = json.optNonNullString("tag_name").trim()
                    val cleanLatest = normalizeVersion(tagName)
                    val htmlUrl = json.optNonNullString("html_url").ifBlank { RELEASES_URL }
                    val name = json.optNonNullString("name").ifBlank { tagName.ifBlank { "New Release" } }
                    val body = json.optNonNullString("body").trim()
                    val publishedAt = json.optNonNullString("published_at").take(10)

                    val apkAsset = pickApkAsset(json.optJSONArray("assets"))

                    if (cleanLatest.isNotBlank() && compareVersions(cleanLatest, installed.versionName) > 0) {
                        UpdateCheckResult.UpdateAvailable(
                            currentVersion = installed.versionName,
                            latestVersion = cleanLatest,
                            releaseName = name,
                            releaseNotes = body,
                            releaseUrl = htmlUrl,
                            publishedAt = publishedAt,
                            checkedAtMillis = now,
                            apkDownloadUrl = apkAsset?.downloadUrl.orEmpty(),
                            apkFileName = apkAsset?.fileName.orEmpty(),
                            apkSizeBytes = apkAsset?.sizeBytes ?: 0L,
                            apkSha256 = apkAsset?.sha256.orEmpty()
                        )
                    } else {
                        UpdateCheckResult.UpToDate(
                            currentVersion = installed.versionName,
                            currentCode = installed.versionCode,
                            latestTag = tagName.ifBlank { "v${installed.versionName}" },
                            repoUrl = htmlUrl,
                            checkedAtMillis = now
                        )
                    }
                }

                HttpURLConnection.HTTP_NOT_FOUND -> {
                    val tagsResp = httpGet(TAGS_API)
                    if (tagsResp.code == HttpURLConnection.HTTP_FORBIDDEN) {
                        return@withContext UpdateCheckResult.Error(
                            message = "Update check temporarily rate-limited. Try again later.",
                            checkedAtMillis = now
                        )
                    }
                    if (tagsResp.code == HttpURLConnection.HTTP_OK) {
                        val arr = JSONArray(tagsResp.body)
                        val candidates = buildList {
                            for (i in 0 until arr.length()) {
                                val tagObj = arr.optJSONObject(i) ?: continue
                                val rawTag = tagObj.optNonNullString("name").trim()
                                val normalized = normalizeVersion(rawTag)
                                if (normalized.isNotBlank() && !isPreReleaseVersion(normalized)) {
                                    add(rawTag to normalized)
                                }
                            }
                        }
                        val best = candidates.maxWithOrNull { a, b -> compareVersions(a.second, b.second) }
                        if (best != null) {
                            val (tagName, cleanLatest) = best
                            if (compareVersions(cleanLatest, installed.versionName) > 0) {
                                return@withContext UpdateCheckResult.UpdateAvailable(
                                    currentVersion = installed.versionName,
                                    latestVersion = cleanLatest,
                                    releaseName = "Version $cleanLatest",
                                    releaseNotes = "",
                                    releaseUrl = "$REPO_URL/releases/tag/$tagName",
                                    publishedAt = "",
                                    checkedAtMillis = now
                                )
                            } else {
                                return@withContext UpdateCheckResult.UpToDate(
                                    currentVersion = installed.versionName,
                                    currentCode = installed.versionCode,
                                    latestTag = tagName,
                                    repoUrl = REPO_URL,
                                    checkedAtMillis = now
                                )
                            }
                        }
                    }
                    UpdateCheckResult.NoReleasesYet(
                        currentVersion = installed.versionName,
                        currentCode = installed.versionCode,
                        repoUrl = REPO_URL,
                        checkedAtMillis = now
                    )
                }

                HttpURLConnection.HTTP_FORBIDDEN -> {
                    UpdateCheckResult.Error(
                        message = "Update check temporarily rate-limited. Try again later.",
                        checkedAtMillis = now
                    )
                }

                else -> {
                    UpdateCheckResult.Error(
                        message = "Update server returned HTTP ${releaseResp.code}.",
                        checkedAtMillis = now
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                message = "Could not connect to check for updates. Check your internet connection.",
                checkedAtMillis = now
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        update: UpdateCheckResult.UpdateAvailable,
        onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        require(update.apkDownloadUrl.startsWith("https://")) {
            "Update URL must use HTTPS."
        }
        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply {
            if (exists()) {
                listFiles()?.forEach { it.delete() }
            } else {
                mkdirs()
            }
        }
        val safeName = "chemora-update-${normalizeVersion(update.latestVersion).ifBlank { "latest" }}.apk"
        val tempFile = File(updatesDir, "$safeName.part")
        val targetFile = File(updatesDir, safeName)

        var conn: HttpURLConnection? = null
        try {
            conn = openWithRedirects(update.apkDownloadUrl)
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                error("Download failed (HTTP $code).")
            }
            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: update.apkSizeBytes
            val expectedSha256 = extractSha256Hex(update.apkSha256)
            val digest = if (expectedSha256 != null) MessageDigest.getInstance("SHA-256") else null
            var downloaded = 0L
            var lastReportedPct = -1
            var lastReportedBytes = 0L

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest?.update(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            val progress = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            val pct = (progress * 100f).toInt()
                            if (pct != lastReportedPct || downloaded == totalBytes) {
                                lastReportedPct = pct
                                onProgress(downloaded, totalBytes, progress)
                            }
                        } else if (downloaded - lastReportedBytes >= UNKNOWN_TOTAL_PROGRESS_STEP_BYTES || lastReportedBytes == 0L) {
                            lastReportedBytes = downloaded
                            onProgress(downloaded, 0L, -1f)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded <= 0L) {
                error("Downloaded update file was empty.")
            }

            if (digest != null && expectedSha256 != null) {
                val actualHex = digest.digest().joinToString("") { "%02x".format(it) }
                if (actualHex != expectedSha256) {
                    error("Update checksum verification failed. Please retry.")
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile
        } catch (e: CancellationException) {
            tempFile.delete()
            targetFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            targetFile.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }

    fun clearCachedUpdates(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, UPDATES_DIR)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createInstallPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${context.packageName}".toUri()
        )
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return runCatching {
            require(apkFile.exists() && apkFile.length() > 0L) {
                "Update APK file is missing. Please download again."
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private data class ApkAsset(
        val fileName: String,
        val downloadUrl: String,
        val sizeBytes: Long,
        val sha256: String
    )

    private fun pickApkAsset(assets: JSONArray?): ApkAsset? {
        if (assets == null || assets.length() == 0) return null
        val candidates = mutableListOf<ApkAsset>()
        for (i in 0 until assets.length()) {
            val obj = assets.optJSONObject(i) ?: continue
            val name = obj.optNonNullString("name").trim()
            val url = obj.optNonNullString("browser_download_url").trim()
            if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://")) {
                candidates.add(
                    ApkAsset(
                        fileName = name,
                        downloadUrl = url,
                        sizeBytes = obj.optLong("size", 0L),
                        sha256 = obj.optNonNullString("digest").trim()
                    )
                )
            }
        }
        return candidates.firstOrNull { it.fileName.contains("release", ignoreCase = true) }
            ?: candidates.firstOrNull()
    }

    private fun openWithRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            val baseUrl = URL(currentUrl)
            val conn = (baseUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = DOWNLOAD_TIMEOUT_MS
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "Chemora-Android")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    error("Unsafe or missing redirect URL.")
                }
                val resolved = runCatching { URL(baseUrl, location) }.getOrNull()
                    ?: error("Invalid redirect URL.")
                if (!resolved.protocol.equals("https", ignoreCase = true)) {
                    error("Unsafe redirect protocol.")
                }
                currentUrl = resolved.toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while downloading update.")
    }

    internal fun normalizeVersion(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("+")
            .trim()
    }

    internal fun isPreReleaseVersion(version: String): Boolean {
        return normalizeVersion(version).contains("-")
    }

    internal fun extractSha256Hex(rawDigest: String): String? {
        val cleaned = rawDigest.trim().lowercase()
        if (cleaned.isBlank() || cleaned == "null") return null
        val hex = if (cleaned.startsWith("sha256:")) {
            cleaned.removePrefix("sha256:").trim()
        } else if (!cleaned.contains(":")) {
            cleaned
        } else {
            return null
        }
        return hex.takeIf { it.length == 64 && it.all { ch -> ch in '0'..'9' || ch in 'a'..'f' } }
    }

    internal fun compareVersions(a: String, b: String): Int {
        val normA = normalizeVersion(a)
        val normB = normalizeVersion(b)
        val coreA = normA.substringBefore("-")
        val coreB = normB.substringBefore("-")
        val preA = normA.substringAfter("-", "")
        val preB = normB.substringAfter("-", "")

        val partsA = coreA.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val partsB = coreB.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        if (preA.isEmpty() && preB.isEmpty()) return 0
        if (preA.isEmpty()) return 1
        if (preB.isEmpty()) return -1
        return comparePreRelease(preA, preB)
    }

    private fun comparePreRelease(a: String, b: String): Int {
        val idsA = a.split(".")
        val idsB = b.split(".")
        val minLen = minOf(idsA.size, idsB.size)
        for (i in 0 until minLen) {
            val sa = idsA[i]
            val sb = idsB[i]
            val na = sa.toIntOrNull()
            val nb = sb.toIntOrNull()
            val cmp = when {
                na != null && nb != null -> na.compareTo(nb)
                na != null -> -1
                nb != null -> 1
                else -> sa.compareTo(sb, ignoreCase = true)
            }
            if (cmp != 0) return cmp
        }
        return idsA.size.compareTo(idsB.size)
    }

    private fun JSONObject.optNonNullString(name: String, fallback: String = ""): String {
        if (!has(name) || isNull(name)) return fallback
        return optString(name, fallback)
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun httpGet(urlString: String): HttpResponse {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Chemora-Android")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s)).use { it.readText() }
            }.orEmpty()
            HttpResponse(code, body)
        } finally {
            conn.disconnect()
        }
    }
}
