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
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Native Android Views implementation of the official-release updater.
 * Downloads are accepted only after SHA-256 verification against update.json.
 */
class NativeReleaseUpdater(private val activity: ComponentActivity) {
    private data class ReleaseInfo(
        val versionCode: Int,
        val versionName: String,
        val apkName: String,
        val sha256: String,
        val changelog: String,
        val apkUrl: String
    )

    private val releaseApi = "https://api.github.com/repos/Mrrdd64/Hokmdooni/releases/latest"
    private var container: LinearLayout? = null
    private var release: ReleaseInfo? = null
    private var message = "در حال بررسی نسخه جدید…"
    private var checking = false
    private var downloading = false
    private var downloadId = -1L
    private var downloadedUri: Uri? = null
    private var receiverRegistered = false

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) != downloadId) return
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val uri = manager.getUriForDownloadedFile(downloadId)
            if (uri == null) {
                downloading = false
                message = "دانلود کامل نشد. دوباره تلاش کن."
                renderCurrent()
                return
            }
            activity.lifecycleScope.launch {
                val expected = release?.sha256.orEmpty()
                val valid = withContext(Dispatchers.IO) { verifyDownloadedFile(context, uri, expected) }
                downloading = false
                if (valid) {
                    downloadedUri = uri
                    message = "دانلود کامل شد و صحت فایل با SHA-256 تأیید شد."
                } else {
                    manager.remove(downloadId)
                    downloadedUri = null
                    message = "فایل دریافتی با شناسه امنیتی انتشار مطابقت نداشت و حذف شد."
                }
                renderCurrent()
            }
        }
    }

    fun onStart() {
        if (receiverRegistered) return
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= 33) {
            activity.registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            activity.registerReceiver(downloadReceiver, filter)
        }
        receiverRegistered = true
    }

    fun onStop() {
        if (!receiverRegistered) return
        runCatching { activity.unregisterReceiver(downloadReceiver) }
        receiverRegistered = false
    }

    fun render(root: LinearLayout) {
        container = root
        root.removeAllViews()
        addPanel(root, "به‌روزرسانی حکم‌دونی", message)
        release?.let { info ->
            addPanel(root, "آخرین نسخه رسمی: ${info.versionName}", info.changelog.ifBlank { "نسخه منتشرشده در مخزن رسمی حکم‌دونی." })
            if (info.versionCode > installedVersionCode()) {
                addButton(root, "دریافت نسخه ${info.versionName}", 0xFF8F56D8.toInt(), !downloading && downloadedUri == null) {
                    startDownload(info)
                }
            } else {
                addPanel(root, "برنامه به‌روز است ✓", "نسخه نصب‌شده از آخرین نسخه پایدار کمتر نیست.")
            }
        }
        downloadedUri?.let {
            addButton(root, "نصب به‌روزرسانی", 0xFF42C99E.toInt()) { installDownloaded(it) }
            addButton(root, "فعلاً نه؛ نگه‌داشتن فایل", 0xFFB18ACD.toInt()) {
                downloadedUri = null
                message = "فایل دریافت‌شده فعلاً نصب نمی‌شود."
                renderCurrent()
            }
        }
        if (checking) {
            val progress = ProgressBar(activity).apply { isIndeterminate = true }
            root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER
            })
        }
        addButton(root, "بررسی دوباره نسخه‌ها", 0xFFFFA83E.toInt(), !checking) { checkForUpdate() }
        if (release == null && !checking) {
            addButton(root, "تلاش مجدد", 0xFF42A9E9.toInt(), true) { checkForUpdate() }
        }
        if (release == null && !checking) checkForUpdate()
    }

    private fun renderCurrent() {
        container?.let { render(it) }
    }

    private fun checkForUpdate() {
        if (checking) return
        checking = true
        message = "در حال بررسی آخرین انتشار رسمی…"
        renderCurrent()
        activity.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { fetchLatestRelease() }
            release = result
            checking = false
            message = when {
                result == null -> "بررسی نسخه ناموفق بود. اتصال اینترنت یا انتشار رسمی را بررسی کن."
                result.versionCode > installedVersionCode() -> "نسخه جدید ${result.versionName} آماده دریافت است."
                else -> "برنامه به‌روز است."
            }
            renderCurrent()
        }
    }

    private fun startDownload(info: ReleaseInfo) {
        runCatching {
            val request = DownloadManager.Request(Uri.parse(info.apkUrl))
                .setTitle("حکم‌دونی ${info.versionName}")
                .setDescription("دریافت نسخه رسمی و بررسی صحت فایل")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(activity, Environment.DIRECTORY_DOWNLOADS, info.apkName)
            val manager = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadId = manager.enqueue(request)
            downloading = true
            message = "دانلود نسخه جدید آغاز شد…"
        }.onFailure {
            downloading = false
            message = "شروع دانلود ناموفق بود: ${it.localizedMessage.orEmpty()}"
        }
        renderCurrent()
    }

    private fun installDownloaded(uri: Uri) {
        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(settingsIntent)
            message = "اجازه نصب برنامه از این منبع را برای حکم‌دونی فعال کن و دوباره نصب را بزن."
            renderCurrent()
            return
        }
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { activity.startActivity(installIntent) }
            .onFailure { Toast.makeText(activity, "بازکردن نصب‌کننده ناموفق بود: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
    }

    private fun installedVersionCode(): Int {
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt()
        else @Suppress("DEPRECATION") info.versionCode
    }

    private fun fetchLatestRelease(): ReleaseInfo? = runCatching {
        val connection = (URL(releaseApi).openConnection() as HttpURLConnection).apply {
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
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.optString("name") == "update.json") manifestUrl = asset.optString("browser_download_url")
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
            var apkUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.optString("name") == apkName) apkUrl = asset.optString("browser_download_url")
            }
            val hash = manifest.getString("sha256").lowercase()
            if (!hash.matches(Regex("[a-f0-9]{64}"))) return null
            ReleaseInfo(
                versionCode = manifest.getInt("versionCode"),
                versionName = manifest.getString("versionName"),
                apkName = apkName,
                sha256 = hash,
                changelog = manifest.optString("changelog"),
                apkUrl = apkUrl ?: return null
            )
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    private fun verifyDownloadedFile(context: Context, uri: Uri, expectedSha256: String): Boolean {
        if (!expectedSha256.matches(Regex("[a-fA-F0-9]{64}"))) return false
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

    private fun addPanel(root: LinearLayout, title: String, subtitle: String) {
        val panel = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        panel.addView(TextView(activity).apply {
            text = title
            textSize = 17f
            setTextColor(0xFF50365F.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        panel.addView(TextView(activity).apply {
            text = subtitle
            textSize = 13f
            setTextColor(0xFF866D91.toInt())
            setPadding(0, dp(6), 0, 0)
        })
        root.addView(panel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(10)
        })
    }

    private fun addButton(root: LinearLayout, label: String, color: Int, enabled: Boolean = true, onClick: () -> Unit) {
        val button = Button(activity).apply {
            text = label
            isAllCaps = false
            isEnabled = enabled
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(color)
            setOnClickListener { onClick() }
        }
        CandyMotion.bindPressFeedback(button)
        root.addView(button, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply {
            bottomMargin = dp(9)
        })
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()
}
