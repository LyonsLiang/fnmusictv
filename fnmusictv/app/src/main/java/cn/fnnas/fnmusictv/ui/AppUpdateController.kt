package cn.fnnas.fnmusictv.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import cn.fnnas.fnmusictv.BuildConfig
import cn.fnnas.fnmusictv.data.AppUpdateVersions
import cn.fnnas.fnmusictv.data.UpdateRelease
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * 应用内更新的状态机：GitHub 检查 → 确认 → 下载 → 校验 → 系统安装器。
 *
 * 约定：
 * - [state] 只在主线程写入；网络 / 文件校验在 IO 线程，进度通过 `scope` 投回主线程。
 * - 检查与下载都只有一个在途任务；取消、关闭弹窗、重新检查通过 [generation] 让旧任务的结果失效，
 *   避免迟到的进度或错误覆盖新状态。
 * - 下载完成后先跑 [verifyApk]（大小、包名、版本、签名）；失败就删包并给出可重试的错误。
 * - 安装走系统 `ACTION_VIEW` + FileProvider（不申请静默安装）；缺少「安装未知应用」权限时先跳系统设置，
 *   用户授权返回后（[onResume]）自动继续拉起安装器。
 *
 * 依赖都用参数注入，方便单测；默认实现见文件末尾。
 */
class AppUpdateController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val currentVersionName: String = BuildConfig.VERSION_NAME,
    private val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    private val fetchLatest: suspend () -> UpdateRelease,
    private val downloadApk: suspend (UpdateRelease, File, (Long, Long) -> Unit) -> File,
    private val updatesDir: File = File(context.cacheDir, "updates"),
    private val verifyApk: (File, UpdateRelease) -> String? = { file, release ->
        verifyDownloadedApk(context, file, release, currentVersionCode)
    },
    private val canInstallPackages: () -> Boolean = { canRequestPackageInstalls(context) },
    private val openPermissionSettings: () -> Unit = { openUnknownSourcesSettings(context) },
    private val launchInstaller: (File) -> Unit = { launchSystemInstaller(context, it) },
) {
    /** null = 弹窗未显示；其它值见 [UpdateUiState]。 */
    var state by mutableStateOf<UpdateUiState?>(null)
        private set

    private var job: Job? = null

    /** 最近一次下载并通过校验（或从缓存复用）的 APK；用于「重试安装」。 */
    private var downloadedApk: File? = null

    /** 状态 / 任务代际：旧协程的迟到回调对比它来决定是否还能写状态。 */
    private var generation = 0

    /** 设置页「检查更新」：打开弹窗并请求 GitHub 最新正式 Release。 */
    fun check() {
        if (state is UpdateUiState.Checking || state is UpdateUiState.Downloading) return
        val gen = ++generation
        job?.cancel()
        state = UpdateUiState.Checking
        job = scope.launch {
            try {
                val release = fetchLatest()
                if (gen != generation) return@launch
                if (AppUpdateVersions.isNewer(release.versionName, currentVersionName)) {
                    val cached = cachedApk(release)
                    val cachedError = if (cached != null) {
                        withContext(Dispatchers.IO) { verifyApk(cached, release) }
                    } else {
                        null
                    }
                    if (gen != generation) return@launch
                    if (cached != null && cachedError == null) {
                        downloadedApk = cached
                        state = UpdateUiState.ReadyToInstall(release, cached)
                    } else {
                        if (cached != null) runCatching { cached.delete() }
                        state = UpdateUiState.Available(currentVersionName, release)
                    }
                } else {
                    state = UpdateUiState.UpToDate(currentVersionName, release.versionName)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (gen == generation) {
                    state = UpdateUiState.Failed(
                        title = "检查更新失败",
                        message = e.message?.takeIf { it.isNotBlank() }
                            ?: "无法连接 GitHub，请检查网络后重试。",
                        retry = UpdateRetry.Check,
                    )
                }
            }
        }
    }

    /** 「立即更新」：下载并校验当前 [UpdateUiState.Available] 里的 Release。 */
    fun startDownload() {
        val available = state as? UpdateUiState.Available ?: return
        beginDownload(available.release)
    }

    /** 「取消下载」：中止下载并回到可重新下载的确认态（弹窗不关）。 */
    fun cancelDownload() {
        val downloading = state as? UpdateUiState.Downloading ?: return
        val release = downloading.release
        generation++
        job?.cancel()
        job = null
        cleanupFiles(release)
        state = UpdateUiState.Available(currentVersionName, release)
    }

    /** 「重试」：按失败阶段回到检查 / 下载 / 安装。 */
    fun retry() {
        when (val s = state) {
            is UpdateUiState.Failed -> when (s.retry) {
                UpdateRetry.Check -> check()
                UpdateRetry.Download -> {
                    val release = s.release
                    if (release != null) beginDownload(release) else check()
                }
                UpdateRetry.Install -> {
                    val release = s.release
                    val apk = downloadedApk
                    if (release != null && apk != null && apk.isFile) {
                        state = UpdateUiState.ReadyToInstall(release, apk)
                        install()
                    } else {
                        check()
                    }
                }
            }
            else -> check()
        }
    }

    /** 弹窗返回 / 关闭：在途检查或下载一并取消；已下载好的 APK 留在缓存里供下次复用。 */
    fun dismiss() {
        generation++
        when (val s = state) {
            is UpdateUiState.Downloading -> {
                job?.cancel()
                job = null
                cleanupFiles(s.release)
            }
            is UpdateUiState.Checking -> {
                job?.cancel()
                job = null
            }
            else -> Unit
        }
        state = null
    }

    /** 「安装更新」/「重新打开安装程序」/「去设置」。 */
    fun install() {
        val s = state as? UpdateUiState.ReadyToInstall ?: return
        if (!canInstallPackages()) {
            requestPermission(s)
            return
        }
        val launched = runCatching { launchInstaller(s.apk) }
        if (launched.isSuccess) {
            state = s.copy(phase = InstallPhase.InstallerOpened)
        } else {
            state = UpdateUiState.Failed(
                title = "无法打开安装程序",
                message = "请确认系统允许「飞牛音乐」安装未知应用后重试。",
                retry = UpdateRetry.Install,
                release = s.release,
            )
        }
    }

    /** 弹窗从系统设置 / 安装器返回：若刚去授权且已放行，自动继续拉起安装器。 */
    fun onResume() {
        val s = state as? UpdateUiState.ReadyToInstall ?: return
        if (s.phase == InstallPhase.NeedsPermission && canInstallPackages()) {
            install()
        }
    }

    private fun requestPermission(s: UpdateUiState.ReadyToInstall) {
        state = s.copy(phase = InstallPhase.NeedsPermission)
        val opened = runCatching { openPermissionSettings() }
        if (opened.isFailure) {
            state = UpdateUiState.Failed(
                title = "无法打开系统设置",
                message = "请手动在系统设置中允许「飞牛音乐」安装未知应用，然后重试。",
                retry = UpdateRetry.Install,
                release = s.release,
            )
        }
    }

    private fun beginDownload(release: UpdateRelease) {
        val gen = ++generation
        job?.cancel()
        val dest = apkFileFor(release)
        state = UpdateUiState.Downloading(release, 0L, release.assetSize)
        job = scope.launch {
            try {
                dest.parentFile?.mkdirs()
                // 走到下载说明缓存里没有可复用的完整包；先清干净，避免旧文件干扰。
                cleanupFiles(release)
                val downloaded = downloadApk(release, dest) { done, total ->
                    if (gen == generation) {
                        // 回调在 IO 线程：投回主线程再改 Compose 状态；迟到的旧代进度直接丢弃。
                        scope.launch {
                            if (gen == generation && state is UpdateUiState.Downloading) {
                                state = UpdateUiState.Downloading(
                                    release = release,
                                    downloadedBytes = done.coerceAtLeast(0L),
                                    totalBytes = total.coerceAtLeast(0L),
                                )
                            }
                        }
                    }
                }
                if (gen != generation) {
                    runCatching { downloaded.delete() }
                    return@launch
                }
                val error = withContext(Dispatchers.IO) { verifyApk(downloaded, release) }
                if (gen != generation) {
                    runCatching { downloaded.delete() }
                    return@launch
                }
                if (error != null) {
                    runCatching { downloaded.delete() }
                    state = UpdateUiState.Failed(
                        title = "安装包校验失败",
                        message = error,
                        retry = UpdateRetry.Download,
                        release = release,
                    )
                } else {
                    downloadedApk = downloaded
                    state = UpdateUiState.ReadyToInstall(release, downloaded)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (gen == generation) {
                    cleanupFiles(release)
                    state = UpdateUiState.Failed(
                        title = "下载更新失败",
                        message = e.message?.takeIf { it.isNotBlank() }
                            ?: "无法从 GitHub 下载安装包，请检查网络后重试。",
                        retry = UpdateRetry.Download,
                        release = release,
                    )
                }
            }
        }
    }

    /** 缓存的 APK 文件名直接沿用 GitHub 资产名（只保留安全字符），与 [apkFileFor] 保持一致。 */
    private fun apkFileFor(release: UpdateRelease): File {
        val cleaned = release.assetName.replace(Regex("[^A-Za-z0-9._-]"), "_").trim('.')
        val name = if (cleaned.endsWith(".apk", ignoreCase = true) && cleaned.length > 4) {
            cleaned
        } else {
            val version = release.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            "fnmusictv-$version.apk"
        }
        return File(updatesDir, name)
    }

    private fun cachedApk(release: UpdateRelease): File? {
        val file = apkFileFor(release)
        return file.takeIf { it.isFile && it.length() > 0L && it.length() == release.assetSize }
    }

    private fun cleanupFiles(release: UpdateRelease) {
        val apk = apkFileFor(release)
        runCatching { File(apk.path + ".part").delete() }
        runCatching { apk.delete() }
    }
}

private fun canRequestPackageInstalls(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

private fun openUnknownSourcesSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.parse("package:${context.packageName}"),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun launchSystemInstaller(context: Context, apk: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileProvider", apk)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    intent.clipData = ClipData.newRawUri("apk", uri)
    context.startActivity(intent)
}

/**
 * 安装前校验（下载完成时调用；客户端已校验过大小与 SHA-256）：
 * 安装包必须存在、包名一致、versionName 与 Release 一致、versionCode 不降级、
 * 且签名证书集合与当前已安装版本完全相同（空集合按失败处理）。
 */
private fun verifyDownloadedApk(
    context: Context,
    file: File,
    release: UpdateRelease,
    currentVersionCode: Int,
): String? {
    if (!file.isFile || file.length() <= 0L) return "下载的安装包不存在或为空。"
    if (file.length() != release.assetSize) return "安装包大小与 Release 不一致，文件可能不完整。"
    val pm = context.packageManager
    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        PackageManager.GET_SIGNING_CERTIFICATES
    } else {
        @Suppress("DEPRECATION")
        PackageManager.GET_SIGNATURES
    }
    val installed = runCatching { pm.getPackageInfo(context.packageName, flags) }.getOrNull()
        ?: return "无法读取当前版本信息。"
    val archive = pm.getPackageArchiveInfo(file.absolutePath, flags)
        ?: return "无法解析下载的安装包，文件可能已损坏。"
    if (archive.packageName != context.packageName) {
        return "安装包应用标识不匹配（${archive.packageName}）。"
    }
    val archiveVersionName = archive.versionName ?: return "安装包缺少版本名称。"
    if (archiveVersionName != release.versionName) {
        return "安装包版本 v$archiveVersionName 与 Release v${release.versionName} 不一致。"
    }
    if (archive.versionCode < currentVersionCode) {
        return "安装包版本号 ${archive.versionCode} 低于当前版本 $currentVersionCode，已拒绝降级。"
    }
    val installedCerts = signerDigests(installed)
    val archiveCerts = signerDigests(archive)
    if (installedCerts.isEmpty() || archiveCerts.isEmpty()) return "无法验证安装包签名。"
    if (installedCerts != archiveCerts) return "安装包签名与当前版本不一致，无法覆盖安装。"
    return null
}

@Suppress("DEPRECATION")
private fun signerDigests(info: PackageInfo): Set<String> {
    val signatures: Array<Signature>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signing = info.signingInfo
        signing?.apkContentsSigners ?: signing?.signingCertificateHistory
    } else {
        info.signatures
    }
    return signatures.orEmpty()
        .map { sha256Hex(it.toByteArray()) }
        .toSet()
}

private fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    val sb = StringBuilder(digest.size * 2)
    for (b in digest) {
        val v = b.toInt() and 0xFF
        if (v < 0x10) sb.append('0')
        sb.append(Integer.toHexString(v))
    }
    return sb.toString()
}
