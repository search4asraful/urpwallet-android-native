package io.github.search4asraful.urpwallet.sync

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@Serializable
data class GitHubAsset(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = ""
)

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAsset> = emptyList()
)

data class UpdateCheckResult(
    val currentVersion: String,
    val latestVersion: String,
    val isUpdateAvailable: Boolean,
    val releaseNotes: String,
    val downloadUrl: String,
    val message: String
)

object UpdateChecker {
    private const val RELEASES_API = "https://api.github.com/repos/search4asraful/urpwallet-android-native/releases/latest"
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latestParts = latestTag.trimStart('v', 'V').split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val currentParts = currentVersion.trimStart('v', 'V').split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    fun checkLatestRelease(currentVersion: String): Result<UpdateCheckResult> = runCatching {
        val req = Request.Builder()
            .url(RELEASES_API)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "UrpWallet-Android/$currentVersion")
            .build()

        client.newCall(req).execute().use { resp ->
            if (resp.code == 404) {
                return@runCatching UpdateCheckResult(
                    currentVersion = currentVersion,
                    latestVersion = currentVersion,
                    isUpdateAvailable = false,
                    releaseNotes = "",
                    downloadUrl = "https://github.com/search4asraful/urpwallet-android-native/releases",
                    message = "You are on v$currentVersion (no GitHub releases published yet)"
                )
            }
            if (!resp.isSuccessful) error("GitHub API error: HTTP ${resp.code}")

            val release = json.decodeFromString<GitHubRelease>(resp.body!!.string())
            val latest = release.tagName.trimStart('v', 'V').ifBlank { currentVersion }
            val hasUpdate = isNewerVersion(release.tagName, currentVersion)
            val apkUrl = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }?.browserDownloadUrl
            val targetUrl = apkUrl ?: release.htmlUrl.ifBlank {
                "https://github.com/search4asraful/urpwallet-android-native/releases"
            }

            UpdateCheckResult(
                currentVersion = currentVersion,
                latestVersion = latest,
                isUpdateAvailable = hasUpdate,
                releaseNotes = release.body.trim(),
                downloadUrl = targetUrl,
                message = if (hasUpdate) "New version v$latest available!" else "You're up to date (v$currentVersion)"
            )
        }
    }
}
