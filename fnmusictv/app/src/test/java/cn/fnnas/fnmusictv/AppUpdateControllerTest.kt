package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.AppUpdateException
import cn.fnnas.fnmusictv.data.UpdateRelease
import cn.fnnas.fnmusictv.ui.AppUpdateController
import cn.fnnas.fnmusictv.ui.InstallPhase
import cn.fnnas.fnmusictv.ui.UpdateRetry
import cn.fnnas.fnmusictv.ui.UpdateUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

/**
 * 2026-12-31 设置页「检查更新」状态机（AppUpdateController）。
 *
 * 网络 / 下载用 lambda 注入，不访问 GitHub；安装器 / 权限设置 / 校验全部注入，
 * 所以在 Robolectric 下就能覆盖：
 *  - 版本比较后的 Available / UpToDate / Failed；
 *  - 下载进度、取消、关闭弹窗、失败清理；
 *  - 校验失败删包；缓存复用不重复下载；
 *  - 安装权限流程（去设置 → 授权返回 → 自动拉起安装器）；
 *  - 安装器拉起失败后「重试」。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateControllerTest {

    private lateinit var updatesDir: File
    private lateinit var scope: CoroutineScope

    @Before
    fun setUp() {
        updatesDir = Files.createTempDirectory("fnmusictv-update-test").toFile()
        scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
    }

    @After
    fun tearDown() {
        scope.cancel()
        updatesDir.deleteRecursively()
    }

    // ── 检查 ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun checkFindsNewerRelease() {
        val release = release("0.1.3")
        val c = controller(fetch = { release }, download = { _, _, _ -> error("不该下载") })
        c.check()
        val state = c.await { it is UpdateUiState.Available } as UpdateUiState.Available
        assertEquals("当前版本", "0.1.2", state.currentVersion)
        assertEquals("最新版本", "0.1.3", state.release.versionName)
        assertEquals("v0.1.3", state.release.tagName)
    }

    @Test
    fun checkSameVersionIsUpToDate() {
        val c = controller(fetch = { release("0.1.2") }, download = { _, _, _ -> error("不该下载") })
        c.check()
        val state = c.await { it is UpdateUiState.UpToDate } as UpdateUiState.UpToDate
        assertEquals("0.1.2", state.currentVersion)
        assertEquals("0.1.2", state.latestVersion)
    }

    @Test
    fun checkHigherLocalVersionIsNotAnUpdate() {
        val c = controller(
            currentVersion = "0.2.0",
            fetch = { release("0.1.2") },
            download = { _, _, _ -> error("不该下载") },
        )
        c.check()
        val state = c.await { it is UpdateUiState.UpToDate } as UpdateUiState.UpToDate
        assertEquals("0.2.0", state.currentVersion)
        assertEquals("0.1.2", state.latestVersion)
    }

    @Test
    fun checkFailureShowsRetryableError() {
        val c = controller(
            fetch = { throw AppUpdateException("GitHub 接口访问受限（HTTP 403），请稍后再试。") },
            download = { _, _, _ -> error("不该下载") },
        )
        c.check()
        val state = c.await { it is UpdateUiState.Failed } as UpdateUiState.Failed
        assertEquals("检查更新失败", state.title)
        assertEquals("GitHub 接口访问受限（HTTP 403），请稍后再试。", state.message)
        assertEquals(UpdateRetry.Check, state.retry)
        assertNull(state.release)
    }

    @Test
    fun dismissDuringCheckClosesDialog() {
        val c = controller(fetch = { awaitCancellation() }, download = { _, _, _ -> error("不该下载") })
        c.check()
        c.await { it is UpdateUiState.Checking }
        c.dismiss()
        assertNull("关闭检查后不应残留弹窗状态", c.state)
    }

    // ── 下载 / 进度 / 取消 ───────────────────────────────────────────────────────────────

    @Test
    fun downloadReportsProgressThenReadyToInstall() {
        val bytes = ByteArray(16) { it.toByte() }
        val gate = CompletableDeferred<Unit>()
        var started = 0
        val c = controller(
            fetch = { release("0.1.3", size = bytes.size.toLong()) },
            download = { _, dest, onProgress ->
                started++
                writeApk(dest, bytes)
                onProgress(8L, bytes.size.toLong())
                gate.await()
                onProgress(bytes.size.toLong(), bytes.size.toLong())
                dest
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()

        val downloading = c.await {
            it is UpdateUiState.Downloading && it.downloadedBytes == 8L
        } as UpdateUiState.Downloading
        assertEquals(bytes.size.toLong(), downloading.totalBytes)
        assertEquals(0.5f, downloading.fraction, 0.0001f)

        gate.complete(Unit)
        val ready = c.await { it is UpdateUiState.ReadyToInstall } as UpdateUiState.ReadyToInstall
        assertEquals(1, started)
        assertTrue("安装包应写到缓存目录", ready.apk.isFile)
        assertEquals(bytes.size, ready.apk.length().toInt())
        assertTrue("下载完成时应删除 .part", !File(ready.apk.path + ".part").exists())
        assertEquals(InstallPhase.Ready, ready.phase)
    }

    @Test
    fun cancelDownloadReturnsToAvailableAndDeletesPartialFile() {
        val gate = CompletableDeferred<Unit>()
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                gate.await()
                dest
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.Downloading }
        val dest = File(updatesDir, "fnmusictv-0.1.3-release.apk")
        assertTrue("下载中的文件应存在", dest.isFile)

        c.cancelDownload()
        val state = c.state as UpdateUiState.Available
        assertEquals("取消后回到可重试下载的确认态", "0.1.3", state.release.versionName)
        assertFalse("取消下载应删除未完成的 APK", dest.exists())
        assertFalse(File(dest.path + ".part").exists())
    }

    @Test
    fun dismissDuringDownloadClosesDialogAndDeletesPartialFile() {
        val gate = CompletableDeferred<Unit>()
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                gate.await()
                dest
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.Downloading }
        c.dismiss()
        assertNull(c.state)
        assertFalse(File(updatesDir, "fnmusictv-0.1.3-release.apk").exists())
    }

    @Test
    fun downloadFailureShowsRetryableErrorAndCleansFiles() {
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                File(dest.path + ".part").writeBytes(ByteArray(3))
                throw AppUpdateException("下载被中断，请重试。")
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        val state = c.await { it is UpdateUiState.Failed && it.retry == UpdateRetry.Download } as UpdateUiState.Failed
        assertEquals("下载更新失败", state.title)
        assertEquals("下载被中断，请重试。", state.message)
        assertEquals("0.1.3", state.release?.versionName)
        assertFalse(File(updatesDir, "fnmusictv-0.1.3-release.apk").exists())
        assertFalse(File(updatesDir, "fnmusictv-0.1.3-release.apk.part").exists())
    }

    @Test
    fun retryDownloadStartsDownloadAgain() {
        var attempts = 0
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                attempts++
                if (attempts == 1) throw AppUpdateException("第一次下载失败")
                writeApk(dest, ByteArray(8))
                dest
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.Failed && it.retry == UpdateRetry.Download }
        c.retry()
        c.await { it is UpdateUiState.ReadyToInstall }
        assertEquals(2, attempts)
    }

    @Test
    fun verificationFailureDeletesApkAndAllowsRetryDownload() {
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                dest
            },
            verify = { _, _ -> "安装包签名与当前版本不一致，无法覆盖安装。" },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        val state = c.await { it is UpdateUiState.Failed && it.retry == UpdateRetry.Download } as UpdateUiState.Failed
        assertEquals("安装包校验失败", state.title)
        assertEquals("安装包签名与当前版本不一致，无法覆盖安装。", state.message)
        assertFalse("校验失败必须删掉安装包", File(updatesDir, "fnmusictv-0.1.3-release.apk").exists())
    }

    @Test
    fun cachedApkIsReusedWithoutDownloadingAgain() {
        var downloads = 0
        var checks = 0
        val c = controller(
            fetch = { checks++; release("0.1.3", size = 8) },
            download = { _, dest, _ ->
                downloads++
                writeApk(dest, ByteArray(8))
                dest
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.ReadyToInstall }
        c.dismiss()
        assertNull(c.state)

        c.check()
        val ready = c.await { it is UpdateUiState.ReadyToInstall } as UpdateUiState.ReadyToInstall
        assertEquals("再次检查应直接复用已下载的 APK", 1, downloads)
        assertEquals("每次打开弹窗都要重新询问 GitHub", 2, checks)
        assertTrue(ready.apk.isFile)
    }

    // ── 安装 / 权限 ──────────────────────────────────────────────────────────────────────

    @Test
    fun installWithoutPermissionOpensSettingsThenAutoInstallsOnResume() {
        var canInstall = false
        var settingsOpened = 0
        val launched = mutableListOf<File>()
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                dest
            },
            canInstall = { canInstall },
            openSettings = { settingsOpened++ },
            launch = { launched += it },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        val ready = c.await { it is UpdateUiState.ReadyToInstall } as UpdateUiState.ReadyToInstall

        c.install()
        assertEquals("缺权限时应去系统设置", 1, settingsOpened)
        assertTrue("授权前不应拉起安装器", launched.isEmpty())
        assertEquals(InstallPhase.NeedsPermission, (c.state as UpdateUiState.ReadyToInstall).phase)

        canInstall = true
        c.onResume()
        assertEquals("授权返回后应自动拉起安装器", 1, launched.size)
        assertEquals(ready.apk.absolutePath, launched.single().absolutePath)
        assertEquals(InstallPhase.InstallerOpened, (c.state as UpdateUiState.ReadyToInstall).phase)
    }

    @Test
    fun installWithPermissionLaunchesInstallerDirectly() {
        val launched = mutableListOf<File>()
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                dest
            },
            canInstall = { true },
            launch = { launched += it },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.ReadyToInstall }
        c.install()
        assertEquals(1, launched.size)
        assertEquals(InstallPhase.InstallerOpened, (c.state as UpdateUiState.ReadyToInstall).phase)
    }

    @Test
    fun openPermissionSettingsFailureShowsRetryableInstallError() {
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                dest
            },
            canInstall = { false },
            openSettings = { throw IllegalStateException("没有可用的系统设置页面") },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.ReadyToInstall }
        c.install()
        val state = c.await { it is UpdateUiState.Failed && it.retry == UpdateRetry.Install } as UpdateUiState.Failed
        assertEquals("无法打开系统设置", state.title)
        assertEquals("0.1.3", state.release?.versionName)
    }

    @Test
    fun installerLaunchFailureCanBeRetried() {
        var failLaunch = true
        val launched = mutableListOf<File>()
        val c = controller(
            fetch = { release("0.1.3") },
            download = { _, dest, _ ->
                writeApk(dest, ByteArray(8))
                dest
            },
            canInstall = { true },
            launch = {
                if (failLaunch) throw IllegalStateException("无法打开安装程序")
                launched += it
            },
        )
        c.check()
        c.await { it is UpdateUiState.Available }
        c.startDownload()
        c.await { it is UpdateUiState.ReadyToInstall }
        c.install()
        val failed = c.await { it is UpdateUiState.Failed && it.retry == UpdateRetry.Install } as UpdateUiState.Failed
        assertEquals("无法打开安装程序", failed.title)
        assertTrue(launched.isEmpty())

        failLaunch = false
        c.retry()
        c.await { it is UpdateUiState.ReadyToInstall && it.phase == InstallPhase.InstallerOpened }
        assertEquals(1, launched.size)
    }

    // ── 工具 ──────────────────────────────────────────────────────────────────────────────

    private fun controller(
        currentVersion: String = "0.1.2",
        currentVersionCode: Int = 3,
        fetch: suspend () -> UpdateRelease,
        download: suspend (UpdateRelease, File, (Long, Long) -> Unit) -> File,
        verify: (File, UpdateRelease) -> String? = { _, _ -> null },
        canInstall: () -> Boolean = { true },
        openSettings: () -> Unit = {},
        launch: (File) -> Unit = {},
    ): AppUpdateController = AppUpdateController(
        context = RuntimeEnvironment.getApplication(),
        scope = scope,
        currentVersionName = currentVersion,
        currentVersionCode = currentVersionCode,
        fetchLatest = fetch,
        downloadApk = download,
        updatesDir = updatesDir,
        verifyApk = verify,
        canInstallPackages = canInstall,
        openPermissionSettings = openSettings,
        launchInstaller = launch,
    )

    private fun release(version: String, size: Long = 8L): UpdateRelease = UpdateRelease(
        tagName = "v$version",
        versionName = version,
        title = "飞牛音乐 TV $version",
        notes = "## 更新内容\n- 测试更新",
        releaseUrl = "https://github.com/LyonsLiang/fnmusictv/releases/tag/v$version",
        assetName = "fnmusictv-$version-release.apk",
        assetUrl = "https://github.com/LyonsLiang/fnmusictv/releases/download/v$version/fnmusictv-$version-release.apk",
        assetSize = size,
        assetSha256 = "a".repeat(64),
    )

    private fun writeApk(dest: File, bytes: ByteArray) {
        dest.parentFile?.mkdirs()
        dest.writeBytes(bytes)
    }

    private fun AppUpdateController.await(
        timeoutMs: Long = 3_000L,
        predicate: (UpdateUiState?) -> Boolean,
    ): UpdateUiState {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val current = state
            if (predicate(current)) return current!!
            Thread.sleep(10)
        }
        throw AssertionError("等待更新状态超时，当前状态：$state")
    }
}
