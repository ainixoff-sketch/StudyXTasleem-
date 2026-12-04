package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val commitSha: String,
    val apkUrl: String,
    val releasePageUrl: String,
    val hasUpdate: Boolean
)

sealed interface AppUpdateCheckState {
    data object Idle : AppUpdateCheckState
    data object Checking : AppUpdateCheckState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : AppUpdateCheckState
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateCheckState
    data class Error(val message: String) : AppUpdateCheckState
}

object AppUpdateChecker {
    private const val TAG = "AppUpdateChecker"
    const val REPO_SLUG = "ainixoff-sketch/StudyXTasleem-"
    const val DEFAULT_RELEASES_URL = "https://github.com/$REPO_SLUG/releases/tag/latest"
    const val DEFAULT_APK_URL = "https://github.com/$REPO_SLUG/releases/download/latest/StudyXTasleem-debug.apk"
    private const val VERSION_MANIFEST_URL = "https://github.com/$REPO_SLUG/releases/download/latest/version.json"

    private fun isTrustedGithubUrl(url: String): Boolean {
        val parsed = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        if (!parsed.scheme.equals("https", ignoreCase = true)) return false
        val host = parsed.host?.lowercase() ?: return false
        return host == "github.com" ||
            host.endsWith(".github.com") ||
            host == "githubusercontent.com" ||
            host.endsWith(".githubusercontent.com")
    }

    suspend fun checkForUpdate(): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val rawJson = fetchWithHttpsRedirects(VERSION_MANIFEST_URL)
            val json = JSONObject(rawJson)
            val remoteCode = json.optInt("versionCode", 0)
            val remoteName = json.optString("versionName", "1.0").ifBlank { "1.0" }
            val commitSha = json.optString("commitSha", "").take(12)
            val rawApkUrl = json.optString("apkUrl", DEFAULT_APK_URL)
            val rawReleaseUrl = json.optString("releasePageUrl", DEFAULT_RELEASES_URL)

            val safeApkUrl = if (isTrustedGithubUrl(rawApkUrl)) rawApkUrl else DEFAULT_APK_URL
            val safeReleaseUrl = if (isTrustedGithubUrl(rawReleaseUrl)) rawReleaseUrl else DEFAULT_RELEASES_URL

            val hasNewerBuild = remoteCode > BuildConfig.VERSION_CODE
            AppUpdateInfo(
                versionCode = remoteCode,
                versionName = remoteName,
                commitSha = commitSha,
                apkUrl = safeApkUrl,
                releasePageUrl = safeReleaseUrl,
                hasUpdate = hasNewerBuild
            )
        }.onFailure { err ->
            Log.w(TAG, "Update check skipped or failed: ${err.message}")
        }
    }

    private fun fetchWithHttpsRedirects(startUrl: String, maxRedirects: Int = 5): String {
        var currentUrl = startUrl
        repeat(maxRedirects + 1) {
            require(isTrustedGithubUrl(currentUrl)) { "Untrusted update host" }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "StudyXTasleem-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location").orEmpty()
                    require(location.isNotBlank()) { "Empty redirect target" }
                    currentUrl = URL(URL(currentUrl), location).toString()
                } else if (code in 200..299) {
                    return conn.inputStream.bufferedReader().use { it.readText() }
                } else {
                    error("HTTP $code while checking updates")
                }
            } finally {
                conn.disconnect()
            }
        }
        error("Too many redirects while checking updates")
    }

    fun openUpdateDownload(context: Context, targetUrl: String) {
        val safeUrl = if (isTrustedGithubUrl(targetUrl)) targetUrl else DEFAULT_RELEASES_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                val fallback = Intent(Intent.ACTION_VIEW, Uri.parse(DEFAULT_RELEASES_URL)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }
}
