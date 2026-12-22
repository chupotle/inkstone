package com.chupotle.inkstone.updater

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chupotle.inkstone.ui.theme.EInkPalette
import com.chupotle.inkstone.ui.theme.InkstoneFonts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub-flavor in-app updater backed by GitHub Releases and Android's [PackageInstaller]
 * session API.
 *
 * Excluded automatically from `playStore` flavor builds (which compile the no-op stub in
 * `app/src/playStore/`). To remove permanently, delete `app/src/github/`, `app/src/playStore/`,
 * `app/src/testGithub/`, the `distribution` productFlavors block, and the single
 * `InAppUpdateRow(...)` call in `GameMenuDialog.kt`.
 */
@Composable
fun InAppUpdateRow(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val installedVersion = remember(context) { GitHubSelfUpdater.installedVersionName(context) }
    var state by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }
    var activeRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    val interactionSource = remember { MutableInteractionSource() }

    // Foreground-bound listener so launching PackageInstaller's confirmation Activity
    // runs from the foreground Activity (avoiding Android 10+ BAL blocks) and surfaces
    // any install failure status directly on the button.
    DisposableEffect(activity) {
        val listener: (Int, Intent?) -> Unit = { status, confirmIntent ->
            when (status) {
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    if (confirmIntent != null) {
                        val launched = runCatching {
                            confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                            if (activity != null) {
                                activity.startActivity(confirmIntent)
                            } else {
                                confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(confirmIntent)
                            }
                        }.isSuccess
                        state = if (launched) {
                            activeRelease?.let { UpdateUiState.UpdateAvailable(it) }
                                ?: UpdateUiState.Idle
                        } else {
                            UpdateUiState.Error("INSTALL PROMPT BLOCKED · RETRY")
                        }
                    } else {
                        state = UpdateUiState.Error("MISSING INSTALL PROMPT · RETRY")
                    }
                }

                PackageInstaller.STATUS_SUCCESS -> {
                    state = UpdateUiState.UpToDate(
                        activeRelease?.tagName?.removePrefix("v") ?: installedVersion,
                    )
                }

                PackageInstaller.STATUS_FAILURE_ABORTED -> {
                    state = activeRelease?.let { UpdateUiState.UpdateAvailable(it) }
                        ?: UpdateUiState.Idle
                }

                else -> {
                    val reason = when (status) {
                        PackageInstaller.STATUS_FAILURE_BLOCKED -> "BLOCKED"
                        PackageInstaller.STATUS_FAILURE_CONFLICT -> "CONFLICT"
                        PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> "INCOMPATIBLE"
                        PackageInstaller.STATUS_FAILURE_INVALID -> "INVALID APK"
                        PackageInstaller.STATUS_FAILURE_STORAGE -> "NO STORAGE"
                        else -> "ERR $status"
                    }
                    state = UpdateUiState.Error("INSTALL FAILED ($reason)")
                }
            }
        }
        UpdateInstallReceiver.activeListener = listener
        onDispose {
            if (UpdateInstallReceiver.activeListener === listener) {
                UpdateInstallReceiver.activeListener = null
            }
        }
    }

    fun checkForUpdate() {
        scope.launch {
            state = UpdateUiState.Checking
            val result = withContext(Dispatchers.IO) {
                runCatching { GitHubSelfUpdater.fetchLatestRelease() }
            }
            state = result.fold(
                onSuccess = { release ->
                    activeRelease = release
                    if (GitHubSelfUpdater.isNewerVersion(release.tagName, installedVersion)) {
                        UpdateUiState.UpdateAvailable(release)
                    } else {
                        UpdateUiState.UpToDate(installedVersion)
                    }
                },
                onFailure = { UpdateUiState.Error("CHECK FAILED · RETRY") },
            )
        }
    }

    fun downloadAndInstall(release: ReleaseInfo) {
        if (!GitHubSelfUpdater.canInstallPackages(context)) {
            GitHubSelfUpdater.openUnknownAppSourcesSettings(context)
            state = UpdateUiState.NeedsPermission(release)
            return
        }

        activeRelease = release
        scope.launch {
            state = UpdateUiState.Downloading(release, progressPercent = 0)
            val result = runCatching {
                GitHubSelfUpdater.downloadAndCommitInstallSession(
                    context = context,
                    release = release,
                    onProgress = { pct ->
                        if (state is UpdateUiState.Downloading) {
                            state = UpdateUiState.Downloading(release, progressPercent = pct)
                        }
                    },
                    onStaging = {
                        if (state is UpdateUiState.Downloading) {
                            state = UpdateUiState.Staging
                        }
                    },
                )
            }
            if (result.isFailure) {
                state = UpdateUiState.Error("DOWNLOAD FAILED · RETRY")
            }
        }
    }

    val (label, highlighted, enabled) = when (val s = state) {
        is UpdateUiState.Idle -> Triple("v$installedVersion · CHECK UPDATE", false, true)
        is UpdateUiState.Checking -> Triple("CHECKING FOR UPDATES…", false, false)
        is UpdateUiState.UpToDate -> Triple("UP TO DATE (v${s.version})", false, true)
        is UpdateUiState.UpdateAvailable -> Triple("UPDATE TO ${s.release.tagName.uppercase()}", true, true)
        is UpdateUiState.NeedsPermission -> Triple("ALLOW INSTALLS · TAP TO UPDATE", true, true)
        is UpdateUiState.Downloading -> {
            val pctText = if (s.progressPercent > 0) " ${s.progressPercent}%" else ""
            Triple("DOWNLOADING$pctText…", true, false)
        }
        is UpdateUiState.Staging -> Triple("OPENING INSTALLER…", true, false)
        is UpdateUiState.Error -> Triple(s.message, false, true)
    }

    val bg = if (highlighted) EInkPalette.Ink else EInkPalette.Paper
    val fg = if (highlighted) EInkPalette.Paper else EInkPalette.Ink

    Box(
        modifier = modifier
            .background(bg, shape = RoundedCornerShape(2.dp))
            .border(2.dp, EInkPalette.Ink, shape = RoundedCornerShape(2.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    when (val s = state) {
                        is UpdateUiState.UpdateAvailable -> downloadAndInstall(s.release)
                        is UpdateUiState.NeedsPermission -> downloadAndInstall(s.release)
                        else -> checkForUpdate()
                    }
                },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = InkstoneFonts.Heading,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = fg,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal data class ReleaseInfo(
    val tagName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long = -1L,
)

private sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val version: String) : UpdateUiState
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateUiState
    data class NeedsPermission(val release: ReleaseInfo) : UpdateUiState
    data class Downloading(val release: ReleaseInfo, val progressPercent: Int) : UpdateUiState
    data object Staging : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

internal object GitHubSelfUpdater {
    const val ACTION_INSTALL_COMMIT = "com.chupotle.inkstone.updater.INSTALL_COMMIT"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/chupotle/inkstone/releases/latest"
    private const val USER_AGENT = "Inkstone-Android-Updater"
    private const val TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 5
    private const val STREAM_BUFFER_BYTES = 64 * 1024

    fun installedVersionName(context: Context): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName?.removePrefix("v")?.removePrefix("V") ?: "0.0.0"
        } catch (_: Exception) {
            "0.0.0"
        }
    }

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latest = parseVersionSegments(latestTag)
        val current = parseVersionSegments(currentVersion)
        val count = maxOf(latest.size, current.size)
        for (i in 0 until count) {
            val l = latest.getOrElse(i) { 0 }
            val c = current.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun parseVersionSegments(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        return cleaned.split('.').map { it.toIntOrNull() ?: 0 }
    }

    fun fetchLatestRelease(): ReleaseInfo {
        val conn = openConnectionWithRedirects(
            urlString = LATEST_RELEASE_API,
            accept = "application/vnd.github+json",
            disableCompression = false,
        )
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("GitHub API HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim()
            if (tag.isEmpty()) throw IOException("Missing tag_name")

            val assets = json.optJSONArray("assets")
                ?: throw IOException("No release assets found")
            var apkUrl: String? = null
            var apkSize = -1L
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    apkSize = asset.optLong("size", -1L)
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) {
                throw IOException("No APK asset attached to $tag")
            }
            return ReleaseInfo(
                tagName = tag,
                apkDownloadUrl = apkUrl,
                apkSizeBytes = apkSize,
            )
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Streams the release APK directly into Android's system [PackageInstaller] staging session
     * and commits it via a foreground-priority broadcast to [UpdateInstallReceiver].
     */
    suspend fun downloadAndCommitInstallSession(
        context: Context,
        release: ReleaseInfo,
        onProgress: (Int) -> Unit,
        onStaging: () -> Unit,
    ) = withContext(Dispatchers.IO) {
        val packageInstaller = context.packageManager.packageInstaller
        var sessionId: Int? = null
        var session: PackageInstaller.Session? = null
        var committed = false

        val conn = openConnectionWithRedirects(
            urlString = release.apkDownloadUrl,
            accept = "application/octet-stream",
            disableCompression = true,
        )
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("APK download HTTP $code")
            }
            val headerBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                conn.contentLengthLong
            } else {
                conn.contentLength.toLong()
            }
            val totalBytes = if (headerBytes > 0L) headerBytes else release.apkSizeBytes

            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                if (totalBytes > 0L) {
                    setSize(totalBytes)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    setPackageSource(PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE)
                }
            }
            val id = packageInstaller.createSession(params)
            sessionId = id
            val activeSession = packageInstaller.openSession(id)
            session = activeSession

            val mainHandler = Handler(Looper.getMainLooper())
            var downloaded = 0L
            var lastReportedBucket = -1

            try {
                conn.inputStream.use { input ->
                    activeSession.openWrite("inkstone.apk", 0, if (totalBytes > 0L) totalBytes else -1L).use { output ->
                        val buffer = ByteArray(STREAM_BUFFER_BYTES)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
                                val bucket = (pct / 10) * 10
                                if (bucket != lastReportedBucket) {
                                    lastReportedBucket = bucket
                                    mainHandler.post { onProgress(bucket) }
                                }
                            }
                        }
                        withContext(Dispatchers.Main.immediate) {
                            onStaging()
                        }
                        activeSession.fsync(output)
                    }
                }
            } finally {
                conn.disconnect()
            }

            // Route the PackageInstaller status broadcast through Android's foreground queue
            // so STATUS_PENDING_USER_ACTION isn't stalled behind background broadcasts.
            val callbackIntent = Intent(context, UpdateInstallReceiver::class.java).apply {
                action = ACTION_INSTALL_COMMIT
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            }
            val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                callbackIntent,
                pendingFlags,
            )
            activeSession.commit(pendingIntent.intentSender)
            committed = true
        } finally {
            conn.disconnect()
            session?.close()
            if (!committed && sessionId != null) {
                runCatching { packageInstaller.abandonSession(sessionId) }
            }
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun openConnectionWithRedirects(
        urlString: String,
        accept: String,
        disableCompression: Boolean,
    ): HttpURLConnection {
        var currentUrl = urlString
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", accept)
                if (disableCompression) {
                    setRequestProperty("Accept-Encoding", "identity")
                }
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Redirect without Location header")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects")
    }
}
