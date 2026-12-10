package ir.hokmdooni.app

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private const val RELEASE_API = "https://api.github.com/repos/Mrrdd64/Hokmdooni/releases/latest"

private data class HokmRelease(
    val versionCode: Int,
    val versionName: String,
    val apkName: String,
    val sha256: String,
    val changelog: String,
    val apkUrl: String
)

@Composable
fun ReleaseUpdaterCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var release by remember { mutableStateOf<HokmRelease?>(null) }
    var message by remember { mutableStateOf("در حال بررسی نسخه جدید…") }
    var checking by remember { mutableStateOf(true) }
    var downloadId by remember { mutableLongStateOf(-1L) }
    var downloadedUri by remember { mutableStateOf<Uri?>(null) }
    var downloading by remember { mutableStateOf(false) }

    fun checkUpdate() {
        checking = true
        message = "در حال بررسی نسخه جدید…"
        scope.launch {
            val result = withContext(Dispatchers.IO) { fetchLatestRelease() }
            release = result
            checking = false
            message = when {
                result == null -> "بررسی نسخه ناموفق بود. اتصال اینترنت را بررسی و دوباره تلاش کن."
                result.versionCode > installedVersionCode(context) -> "نسخه جدید ${result.versionName} آماده دریافت است."
                else -> "برنامه به‌روز است."
            }
        }
    }

    LaunchedEffect(Unit) { checkUpdate() }

    DisposableEffect(context, downloadId) {
        if (downloadId < 0L) return@DisposableEffect onDispose { }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) != downloadId) return
                val manager = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val uri = manager.getUriForDownloadedFile(downloadId)
                if (uri == null) {
                    downloading = false
                    message = "دانلود کامل نشد. دوباره تلاش کن."
                    return
                }
                scope.launch {
                    val valid = withContext(Dispatchers.IO) {
                        verifyDownloadedFile(ctx, uri, release?.sha256.orEmpty())
                    }
                    downloading = false
                    if (valid) {
                        downloadedUri = uri
                        message = "دانلود و بررسی امنیتی فایل با موفقیت انجام شد."
                    } else {
                        manager.remove(downloadId)
                        message = "فایل دریافتی با شناسه امنیتی انتشار مطابقت ندارد و حذف شد."
                    }
                }
            }
        }
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") context.registerReceiver(receiver, filter)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("به‌روزرسانی حکم‌دونی", style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            release?.let { info ->
                Text("نسخه منتشرشده: ${info.versionName}", style = MaterialTheme.typography.labelLarge)
                if (info.changelog.isNotBlank()) Text(info.changelog, style = MaterialTheme.typography.bodySmall)
                if (info.versionCode > installedVersionCode(context)) {
                    Button(
                        enabled = !downloading && downloadedUri == null,
                        onClick = {
                            val request = DownloadManager.Request(Uri.parse(info.apkUrl))
                                .setTitle("حکم‌دونی ${info.versionName}")
                                .setDescription("دریافت نسخه جدید حکم‌دونی")
                                .setMimeType("application/vnd.android.package-archive")
                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, info.apkName)
                            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            downloadId = manager.enqueue(request)
                            downloading = true
                            message = "دانلود نسخه جدید آغاز شد…"
                        }
                    ) {
                        if (downloading) CircularProgressIndicator() else Text("دریافت و بررسی نسخه جدید")
                    }
                }
            }
            downloadedUri?.let { uri ->
                Button(onClick = {
                    if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
                        val settingsIntent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(settingsIntent)
                        message = "اجازه نصب برای حکم‌دونی را فعال کن و سپس دوباره دکمه نصب را بزن."
                    } else {
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(installIntent)
                    }
                }) { Text("نصب به‌روزرسانی") }
                OutlinedButton(onClick = {
                    downloadedUri = null
                    downloadId = -1L
                    message = "فایل دریافت‌شده کنار گذاشته شد."
                }) { Text("فعلاً نه") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(enabled = !checking, onClick = { checkUpdate() }) {
                    Text("بررسی دوباره")
                }
                if (checking) CircularProgressIndicator()
            }
        }
    }
}

private fun installedVersionCode(context: Context): Int {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else @Suppress("DEPRECATION") info.versionCode
}

private fun fetchLatestRelease(): HokmRelease? = runCatching {
    val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15000
        readTimeout = 15000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "Hokmdooni-Android")
    }
    try {
        if (connection.responseCode !in 200..299) return null
        val releaseJson = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        if (releaseJson.optBoolean("draft") || releaseJson.optBoolean("prerelease")) return null
        val assets = releaseJson.getJSONArray("assets")
        var manifestUrl: String? = null
        var apkUrl: String? = null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            val name = asset.getString("name")
            if (name == "update.json") manifestUrl = asset.getString("browser_download_url")
        }
        val manifestLink = manifestUrl ?: return null
        val manifestConnection = (URL(manifestLink).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("User-Agent", "Hokmdooni-Android")
        }
        val manifest = try {
            JSONObject(manifestConnection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            manifestConnection.disconnect()
        }
        val apkName = manifest.getString("apkName")
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            if (asset.getString("name") == apkName) apkUrl = asset.getString("browser_download_url")
        }
        HokmRelease(
            versionCode = manifest.getInt("versionCode"),
            versionName = manifest.getString("versionName"),
            apkName = apkName,
            sha256 = manifest.getString("sha256").lowercase(),
            changelog = manifest.optString("changelog"),
            apkUrl = apkUrl ?: return null
        )
    } finally {
        connection.disconnect()
    }
}.getOrNull()

private fun verifyDownloadedFile(context: Context, uri: Uri, expectedSha256: String): Boolean {
    if (expectedSha256.length != 64) return false
    val digest = MessageDigest.getInstance("SHA-256")
    context.contentResolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    } ?: return false
    val actual = digest.digest().joinToString("") { "%02x".format(it) }
    return actual.equals(expectedSha256, ignoreCase = true)
}
