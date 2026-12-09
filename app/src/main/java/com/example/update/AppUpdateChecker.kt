package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class GitHubReleaseInfo(
    val tagName: String,
    val versionLabel: String,
    val releaseName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val apkSizeBytes: Long,
    val publishedAt: String,
    val isDirectApk: Boolean = true
)

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(
        val currentVersion: String,
        val latestVersion: String,
        val checkedAtMillis: Long
    ) : AppUpdateStatus

    data class UpdateAvailable(
        val currentVersion: String,
        val release: GitHubReleaseInfo
    ) : AppUpdateStatus

    data class NeedsRepoConfig(val currentVersion: String) : AppUpdateStatus
    data class Error(val message: String) : AppUpdateStatus
}

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(
        val versionLabel: String,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState {
        val progress: Float?
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }
    }

    data class NeedsInstallPermission(
        val versionLabel: String,
        val apkFilePath: String
    ) : ApkDownloadState

    data class ReadyToInstall(
        val versionLabel: String,
        val apkFilePath: String
    ) : ApkDownloadState

    data class Error(val message: String) : ApkDownloadState
}

class AppUpdatePreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getConfiguredRepoSlug(): String {
        val saved = prefs.getString(KEY_REPO_SLUG, "")?.trim().orEmpty()
        if (saved.isNotEmpty()) return saved
        return BuildConfig.GITHUB_REPOSITORY.trim()
    }

    fun setConfiguredRepoSlug(slug: String) {
        prefs.edit().putString(KEY_REPO_SLUG, slug.trim()).apply()
    }

    fun isAutoCheckEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_CHECK, true)

    fun setAutoCheckEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CHECK, enabled).apply()
    }

    fun getLastCheckedMillis(): Long = prefs.getLong(KEY_LAST_CHECKED, 0L)

    fun setLastCheckedMillis(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_CHECKED, timestamp).apply()
    }

    fun getDismissedTag(): String = prefs.getString(KEY_DISMISSED_TAG, "").orEmpty()

    fun setDismissedTag(tag: String) {
        prefs.edit().putString(KEY_DISMISSED_TAG, tag).apply()
    }

    private companion object {
        const val PREFS_NAME = "staynote_updates"
        const val KEY_REPO_SLUG = "github_repo_slug"
        const val KEY_AUTO_CHECK = "auto_check_enabled"
        const val KEY_LAST_CHECKED = "last_checked_millis"
        const val KEY_DISMISSED_TAG = "dismissed_tag"
    }
}

object AppUpdateChecker {
    private const val TAG = "StayNoteUpdate"
    private val SEGMENT_REGEX = Regex("^[A-Za-z0-9_.-]+$")
    const val AUTO_CHECK_INTERVAL_MILLIS = 6L * 60L * 60L * 1000L
    private const val MAX_REDIRECTS = 6

    fun parseGitHubRepoSlug(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        val normalized = trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .let { path ->
                if (path.startsWith("github.com/", ignoreCase = true)) {
                    path.substringAfter("github.com/", "")
                } else {
                    path
                }
            }
            .trim('/')

        val parts = normalized.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null

        val owner = parts[0]
        val repo = parts[1].removeSuffix(".git")
        if (!SEGMENT_REGEX.matches(owner) || !SEGMENT_REGEX.matches(repo)) return null
        return "$owner/$repo"
    }

    fun normalizeVersionLabel(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    fun compareVersions(installed: String, remote: String): Int {
        val left = parseVersionSegments(installed)
        val right = parseVersionSegments(remote)
        val maxLen = maxOf(left.size, right.size)
        for (i in 0 until maxLen) {
            val l = left.getOrElse(i) { 0 }
            val r = right.getOrElse(i) { 0 }
            if (l != r) return l.compareTo(r)
        }
        return 0
    }

    private fun parseVersionSegments(version: String): List<Int> {
        val core = normalizeVersionLabel(version)
            .substringBefore('-')
            .substringBefore('+')
        if (core.isEmpty()) return listOf(0)
        return core.split('.').map { part ->
            part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    fun parseReleaseJson(jsonBody: String): GitHubReleaseInfo? {
        val root = JSONObject(jsonBody)
        val tagName = root.optString("tag_name", "").trim()
        if (tagName.isEmpty()) return null

        val releaseName = root.optString("name", "").trim().ifEmpty { tagName }
        val body = root.optString("body", "").trim()
        val htmlUrl = root.optString("html_url", "").trim()
        val publishedAt = root.optString("published_at", "").trim()

        var apkUrl = ""
        var apkSize = 0L
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "")
                if (assetName.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", "").trim()
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }
        }

        val hasDirectApk = apkUrl.isNotEmpty()
        val downloadUrl = apkUrl.ifEmpty { htmlUrl }
        if (downloadUrl.isEmpty()) return null

        return GitHubReleaseInfo(
            tagName = tagName,
            versionLabel = normalizeVersionLabel(tagName),
            releaseName = releaseName,
            releaseNotes = body,
            downloadUrl = downloadUrl,
            releasePageUrl = htmlUrl.ifEmpty { downloadUrl },
            apkSizeBytes = apkSize,
            publishedAt = publishedAt,
            isDirectApk = hasDirectApk
        )
    }

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersion: String = BuildConfig.VERSION_NAME
    ): AppUpdateStatus = withContext(Dispatchers.IO) {
        val cleanSlug = parseGitHubRepoSlug(repoSlug)
            ?: return@withContext AppUpdateStatus.NeedsRepoConfig(currentVersion)

        var connection: HttpURLConnection? = null
        try {
            val apiUrl = URL("https://api.github.com/repos/$cleanSlug/releases/latest")
            connection = (apiUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "StayNote-Android/$currentVersion")
            }

            val code = connection.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val release = parseReleaseJson(body)
                        ?: return@withContext AppUpdateStatus.Error("GitHub release did not contain a valid tag or download link.")
                    val cmp = compareVersions(currentVersion, release.tagName)
                    if (cmp < 0) {
                        AppUpdateStatus.UpdateAvailable(
                            currentVersion = currentVersion,
                            release = release
                        )
                    } else {
                        AppUpdateStatus.UpToDate(
                            currentVersion = currentVersion,
                            latestVersion = release.versionLabel,
                            checkedAtMillis = System.currentTimeMillis()
                        )
                    }
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    AppUpdateStatus.Error("No published GitHub Releases found yet for $cleanSlug.")
                }
                HttpURLConnection.HTTP_FORBIDDEN, 429 -> {
                    AppUpdateStatus.Error("GitHub rate limit reached. Try again in a few minutes.")
                }
                else -> {
                    AppUpdateStatus.Error("Could not check GitHub updates (HTTP $code).")
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to check GitHub releases", e)
            AppUpdateStatus.Error("Unable to reach GitHub. Check your internet connection.")
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun downloadUpdateApk(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val tempFile = File(updatesDir, "StayNote-update.apk.tmp")
            val finalFile = File(updatesDir, "StayNote-update.apk")
            if (tempFile.exists()) tempFile.delete()

            var currentUrl = release.downloadUrl
            var connection: HttpURLConnection? = null
            try {
                var redirects = 0
                while (true) {
                    connection?.disconnect()
                    connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        instanceFollowRedirects = false
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        setRequestProperty("User-Agent", "StayNote-Android/${BuildConfig.VERSION_NAME}")
                    }
                    val status = connection.responseCode
                    if (status in listOf(
                            HttpURLConnection.HTTP_MOVED_PERM,
                            HttpURLConnection.HTTP_MOVED_TEMP,
                            HttpURLConnection.HTTP_SEE_OTHER,
                            307,
                            308
                        )
                    ) {
                        val location = connection.getHeaderField("Location")
                            ?: throw IllegalStateException("Redirect missing Location header")
                        currentUrl = URL(URL(currentUrl), location).toString()
                        redirects++
                        if (redirects > MAX_REDIRECTS) {
                            throw IllegalStateException("Too many redirects while downloading APK")
                        }
                        continue
                    }
                    if (status != HttpURLConnection.HTTP_OK) {
                        throw IllegalStateException("Download failed (HTTP $status)")
                    }
                    break
                }

                val conn = checkNotNull(connection)
                val headerLength = conn.contentLengthLong
                val totalBytes = if (headerLength > 0L) headerLength else release.apkSizeBytes

                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastReported = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (downloaded - lastReported >= 64 * 1024L || downloaded == totalBytes) {
                                lastReported = downloaded
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                        onProgress(downloaded, totalBytes)
                    }
                }

                if (!isValidApkFile(tempFile)) {
                    tempFile.delete()
                    throw IllegalStateException("Downloaded file is not a valid Android APK package.")
                }

                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                finalFile
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 4L) return false
        return runCatching {
            file.inputStream().use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                read == 4 &&
                    header[0] == 0x50.toByte() &&
                    header[1] == 0x4B.toByte() &&
                    header[2] == 0x03.toByte() &&
                    header[3] == 0x04.toByte()
            }
        }.getOrDefault(false)
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure { error ->
            Log.e(TAG, "Failed to open install unknown apps settings", error)
        }.isSuccess
    }

    fun installDownloadedApk(context: Context, apkFilePath: String): Boolean {
        val file = File(apkFilePath)
        if (!isValidApkFile(file)) return false
        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure { error ->
            Log.e(TAG, "Failed to launch APK package installer", error)
        }.isSuccess
    }

    fun openUpdateDownload(context: Context, release: GitHubReleaseInfo): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(release.downloadUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure { error ->
            Log.e(TAG, "Failed to open update download URL", error)
        }.isSuccess
    }

    fun formatApkSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }
}
