package cn.fnnas.fnmusictv.ui

import cn.fnnas.fnmusictv.data.UpdateRelease
import java.io.File

/** 更新失败后「重试」应该回到哪一步：重新检查 GitHub、重新下载，还是重新拉起安装器。 */
enum class UpdateRetry { Check, Download, Install }

/** 安装阶段（决定弹窗底部按钮与提示文案）。 */
enum class InstallPhase {
    /** 已下载并校验通过，等待用户按「安装更新」。 */
    Ready,

    /** 缺少「安装未知应用」权限，需要先去系统设置授权。 */
    NeedsPermission,

    /** 已拉起系统安装程序；用户取消回来后可以再次打开。 */
    InstallerOpened,
}

/**
 * 设置页「检查更新」弹窗的 UI 状态。
 *
 * 由 AppViewModel 的更新协程驱动；所有状态都在主线程写入，Compose 直接读取。
 * [UpdateRelease] 来自 GitHub Release API；[ReadyToInstall.apk] 位于 App 的 `cacheDir/updates/`，
 * 已经过大小 / SHA-256 / 包名 / 版本 / 签名校验。
 */
sealed interface UpdateUiState {
    /** 正在请求 GitHub 最新 Release（含版本比较）。 */
    data object Checking : UpdateUiState

    /** 当前版本不低于 GitHub 最新正式版（可能相同，也可能是未发布的本地版本更高）。 */
    data class UpToDate(
        val currentVersion: String,
        val latestVersion: String,
    ) : UpdateUiState

    /** 发现更高版本，等待用户确认是否下载。 */
    data class Available(
        val currentVersion: String,
        val release: UpdateRelease,
    ) : UpdateUiState

    /** 正在下载 APK；[downloadedBytes] / [totalBytes] 用于进度条。 */
    data class Downloading(
        val release: UpdateRelease,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateUiState {
        /** 0f..1f；总大小未知时返回 0f（界面走不确定进度）。 */
        val fraction: Float
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    /** 下载并校验完成，可以安装 / 去授权 / 再次拉起安装器。 */
    data class ReadyToInstall(
        val release: UpdateRelease,
        val apk: File,
        val phase: InstallPhase = InstallPhase.Ready,
    ) : UpdateUiState

    /**
     * 检查、下载或校验失败。
     * [retry] 决定「重试」回到检查还是下载；[release] 仅下载 / 校验失败时携带。
     */
    data class Failed(
        val title: String,
        val message: String,
        val retry: UpdateRetry = UpdateRetry.Check,
        val release: UpdateRelease? = null,
    ) : UpdateUiState
}
