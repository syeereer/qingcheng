package com.qingcheng.app.data.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import com.qingcheng.app.data.settings.AppSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

@Serializable
data class UpdateManifest(
    val schemaVersion: Int,
    val published: Boolean,
    val versionCode: Int,
    val versionName: String,
    val minSupportedVersionCode: Int,
    val publishedAt: String? = null,
    val releaseNotes: String = "",
    val sha256: String? = null,
    val apkUrls: List<String> = emptyList(),
)

sealed interface UpdateCheckResult {
    data object NotPublished : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Available(val manifest: UpdateManifest) : UpdateCheckResult
    data class Required(val manifest: UpdateManifest) : UpdateCheckResult
    data class Failed(val message: String) : UpdateCheckResult
}

sealed interface InstallLaunchResult {
    data object Started : InstallLaunchResult
    data object UnknownSourcesRequired : InstallLaunchResult
    data class Failed(val message: String) : InstallLaunchResult
}

class UpdateManager(
    private val context: Context,
    private val settingsRepository: AppSettingsRepository,
    baseClient: OkHttpClient,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = baseClient.newBuilder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun check(manual: Boolean): UpdateCheckResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val lastCheck = settingsRepository.lastUpdateCheckEpochMillis()
        if (!manual && now - lastCheck < DAY_MILLIS) {
            return@withContext UpdateCheckResult.UpToDate
        }

        var lastError = "无法获取更新信息"
        for (url in MANIFEST_URLS) {
            val manifest = runCatching {
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("HTTP ${response.code}")
                    json.decodeFromString<UpdateManifest>(
                        response.body?.string().orEmpty(),
                    )
                }
            }.getOrElse {
                lastError = it.message ?: lastError
                null
            } ?: continue

            settingsRepository.markUpdateChecked(now)
            return@withContext evaluate(manifest)
        }
        UpdateCheckResult.Failed(lastError)
    }

    suspend fun downloadApk(
        manifest: UpdateManifest,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit = { _, _ -> },
        onVerifying: () -> Unit = {},
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(manifest.published) { "当前没有已发布版本" }
            require(manifest.apkUrls.isNotEmpty()) { "更新清单没有 APK 地址" }
            val expectedHash = requireNotNull(manifest.sha256) { "更新清单缺少 SHA-256" }
            val target = File(context.cacheDir, "updates/qingcheng-${manifest.versionCode}.apk")
            target.parentFile?.mkdirs()
            var lastError: Throwable? = null

            if (
                target.exists() &&
                sha256(target).equals(expectedHash, ignoreCase = true) &&
                runCatching { verifyPackage(target, manifest) }.isSuccess
            ) {
                onProgress(target.length(), target.length())
                onVerifying()
                return@withContext Result.success(target)
            }

            for (url in manifest.apkUrls) {
                if (!url.startsWith("https://")) continue
                try {
                    onProgress(0, null)
                    val request = Request.Builder().url(url).get().build()
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) error("HTTP ${response.code}")
                        val body = response.body ?: error("响应为空")
                        val total = body.contentLength().takeIf { it > 0 }
                        if (total != null && total > MAX_APK_BYTES) error("APK 文件过大")
                        body.byteStream().use { input ->
                            target.outputStream().use { output ->
                                val buffer = ByteArray(DOWNLOAD_BUFFER_BYTES)
                                var downloaded = 0L
                                var lastReported = -1L
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                    downloaded += count
                                    if (downloaded > MAX_APK_BYTES) error("APK 文件过大")
                                    if (
                                        lastReported < 0 ||
                                        downloaded - lastReported >= PROGRESS_REPORT_BYTES ||
                                        downloaded == total
                                    ) {
                                        onProgress(downloaded, total)
                                        lastReported = downloaded
                                    }
                                }
                                onProgress(downloaded, total)
                            }
                        }
                    }
                    require(target.length() <= MAX_APK_BYTES) { "APK 文件过大" }
                    onVerifying()
                    require(sha256(target).equals(expectedHash, ignoreCase = true)) {
                        "APK SHA-256 校验失败"
                    }
                    verifyPackage(target, manifest)
                    return@withContext Result.success(target)
                } catch (error: Throwable) {
                    lastError = error
                    target.delete()
                }
            }
            throw IOException(lastError?.message ?: "所有下载源均不可用", lastError)
        }
    }

    fun launchInstaller(apk: File): InstallLaunchResult {
        if (!context.packageManager.canRequestPackageInstalls()) {
            return InstallLaunchResult.UnknownSourcesRequired
        }
        return runCatching {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL,
            ).apply {
                setAppPackageName(context.packageName)
            }
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("qingcheng-update", 0, apk.length()).use { output ->
                        input.copyTo(output)
                        session.fsync(output)
                    }
                }
                val resultIntent = Intent(context, InstallResultReceiver::class.java).apply {
                    setPackage(context.packageName)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    sessionId,
                    resultIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                )
                session.commit(pendingIntent.intentSender)
            }
            InstallLaunchResult.Started
        }.getOrElse {
            InstallLaunchResult.Failed(it.message ?: "无法启动安装器")
        }
    }

    private fun evaluate(manifest: UpdateManifest): UpdateCheckResult {
        if (!manifest.published) return UpdateCheckResult.NotPublished
        require(manifest.schemaVersion == 1) { "更新清单版本不受支持" }
        require(manifest.versionCode > 0) { "更新版本号无效" }
        require(manifest.sha256?.matches(Regex("^[0-9a-fA-F]{64}$")) == true) {
            "更新清单 SHA-256 无效"
        }
        require(manifest.apkUrls.isNotEmpty() && manifest.apkUrls.all { it.startsWith("https://") }) {
            "更新清单下载地址无效"
        }

        val current = currentVersionCode()
        return when {
            current < manifest.minSupportedVersionCode -> UpdateCheckResult.Required(manifest)
            current < manifest.versionCode -> UpdateCheckResult.Available(manifest)
            else -> UpdateCheckResult.UpToDate
        }
    }

    private fun currentVersionCode(): Long {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0),
        )
        return PackageInfoCompat.getLongVersionCode(info)
    }

    private fun verifyPackage(apk: File, manifest: UpdateManifest) {
        val flags = PackageManager.PackageInfoFlags.of(
            PackageManager.GET_SIGNING_CERTIFICATES.toLong(),
        )
        val archive = context.packageManager.getPackageArchiveInfo(apk.absolutePath, flags)
            ?: error("无法读取下载的 APK")
        require(archive.packageName == context.packageName) { "APK 包名不匹配" }
        require(PackageInfoCompat.getLongVersionCode(archive) == manifest.versionCode.toLong()) {
            "APK 版本号与清单不一致"
        }

        val installed = context.packageManager.getPackageInfo(context.packageName, flags)
        val expected = installed.signingInfo?.apkContentsSigners?.firstOrNull()
            ?: error("无法读取当前应用签名")
        val actual = archive.signingInfo?.apkContentsSigners?.firstOrNull()
            ?: error("下载的 APK 未签名")
        require(
            sha256(expected.toByteArray()).equals(
                sha256(actual.toByteArray()),
                ignoreCase = true,
            ),
        ) { "APK 签名与当前应用不一致" }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val DAY_MILLIS = 24L * 60L * 60L * 1000L
        const val MAX_APK_BYTES = 300L * 1024L * 1024L
        const val DOWNLOAD_BUFFER_BYTES = 64 * 1024
        const val PROGRESS_REPORT_BYTES = 256L * 1024L
        val MANIFEST_URLS = listOf(
            "https://gitee.com/dadikaihua/qingcheng-releases/raw/main/latest.json",
            "https://raw.githubusercontent.com/syeereer1/qingcheng-releases/main/latest.json",
        )
    }
}
