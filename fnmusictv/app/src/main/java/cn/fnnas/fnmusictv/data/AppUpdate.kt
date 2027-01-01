package cn.fnnas.fnmusictv.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** 检查更新 / 下载安装包过程中的可读错误；message 直接展示给用户。 */
class AppUpdateException(message: String) : Exception(message)

/** 版本号归一化与比较（SemVer 2.0.0 子集：X.Y.Z、可选 -prerelease、可选 +build）。 */
object AppUpdateVersions {
    /**
     * 数字段不允许前导 0；预发布标识符里的纯数字段同样不允许前导 0，构建元数据允许。
     * `v` / `V` 前缀只去一层，`vv1.2.3` 视为非法。
     */
    private val SEMVER = Regex(
        "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)" +
            "(?:-((?:0|[1-9]\\d*|\\d*[A-Za-z-][0-9A-Za-z-]*)" +
            "(?:\\.(?:0|[1-9]\\d*|\\d*[A-Za-z-][0-9A-Za-z-]*))*))?" +
            "(?:\\+([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?",
    )

    private data class ParsedVersion(
        val major: String,
        val minor: String,
        val patch: String,
        val preRelease: List<String>?,
    )

    /** 去掉首尾空白与 v/V 前缀；只接受 X.Y.Z（可带 -prerelease / +build）等合法版本，非法返回 null。 */
    fun normalize(raw: String): String? {
        val trimmed = raw.trim()
        val candidate = if (trimmed.startsWith("v") || trimmed.startsWith("V")) trimmed.substring(1) else trimmed
        return candidate.takeIf { SEMVER.matches(it) }
    }

    /** 纯数字段逐段比较；返回 -1/0/1；任一方无法解析返回 null。约定 prerelease 小于同核心版本正式版。 */
    fun compare(a: String, b: String): Int? {
        val va = parse(a) ?: return null
        val vb = parse(b) ?: return null

        var result = compareNumeric(va.major, vb.major)
        if (result != 0) return result
        result = compareNumeric(va.minor, vb.minor)
        if (result != 0) return result
        result = compareNumeric(va.patch, vb.patch)
        if (result != 0) return result

        val preA = va.preRelease
        val preB = vb.preRelease
        return when {
            preA == null && preB == null -> 0
            preA == null -> 1 // 同核心版本，正式版高于预发布版
            preB == null -> -1
            else -> comparePreRelease(preA, preB)
        }
    }

    /** remote 严格高于 current 才 true；无法解析时 false。 */
    fun isNewer(remote: String, current: String): Boolean = (compare(remote, current) ?: 0) > 0

    private fun parse(raw: String): ParsedVersion? {
        val normalized = normalize(raw) ?: return null
        val match = SEMVER.matchEntire(normalized) ?: return null
        val pre = match.groupValues[4].takeIf { it.isNotEmpty() }?.split('.')
        return ParsedVersion(
            major = match.groupValues[1],
            minor = match.groupValues[2],
            patch = match.groupValues[3],
            preRelease = pre,
        )
    }

    /** 无前导 0 的数字串：先比长度再比字典序，避免超长数字溢出。 */
    private fun compareNumeric(a: String, b: String): Int {
        if (a.length != b.length) return if (a.length < b.length) -1 else 1
        val c = a.compareTo(b)
        return if (c < 0) -1 else if (c > 0) 1 else 0
    }

    /** SemVer 预发布优先级：数字段按数值，数字段小于字母段，前缀相同时段数少者更小。 */
    private fun comparePreRelease(a: List<String>, b: List<String>): Int {
        val common = minOf(a.size, b.size)
        for (i in 0 until common) {
            val x = a[i]
            val y = b[i]
            val xNumeric = x.all { it in '0'..'9' }
            val yNumeric = y.all { it in '0'..'9' }
            val c = when {
                xNumeric && yNumeric -> compareNumeric(x, y)
                xNumeric -> -1
                yNumeric -> 1
                else -> x.compareTo(y).let { if (it < 0) -1 else if (it > 0) 1 else 0 }
            }
            if (c != 0) return c
        }
        return when {
            a.size < b.size -> -1
            a.size > b.size -> 1
            else -> 0
        }
    }
}

/** 解析 GitHub Release API（`releases/latest`）返回值，并校验安装包资产。 */
object GitHubReleaseParser {
    const val UPDATE_REPO = "LyonsLiang/fnmusictv"
    const val LATEST_RELEASE_URL = "https://api.github.com/repos/LyonsLiang/fnmusictv/releases/latest"

    private const val GITHUB_HOST = "github.com"
    private const val ASSET_PATH_PREFIX = "/$UPDATE_REPO/releases/download/"
    private val SHA256_DIGEST = Regex("sha256:[0-9a-f]{64}")

    /**
     * 解析 GitHub Release JSON；失败抛 [AppUpdateException]，message 为用户可读中文。
     *
     * - 只接受 GitHub 官方资产地址：HTTPS + host `github.com` + 路径以
     *   `/LyonsLiang/fnmusictv/releases/download/` 开头；
     * - 只选 `.apk`，有多个时优先 `-release.apk`，否则取第一个；`.idsig` 等被忽略；
     * - `digest` 缺失 / 空串 / 全空白 → `assetSha256 = null`（兼容旧资产）；
     *   存在但不是 `sha256:` + 64 位小写 hex → 直接报错，不静默降级。
     */
    fun parse(json: String): UpdateRelease {
        val root = try {
            JSONObject(json)
        } catch (e: JSONException) {
            throw AppUpdateException("GitHub Release 数据格式错误，无法解析")
        }

        val rawTag = root.stringOrNull("tag_name")
        if (rawTag.isNullOrBlank()) {
            throw AppUpdateException("GitHub Release 缺少版本号（tag_name）")
        }
        val versionName = AppUpdateVersions.normalize(rawTag)
            ?: throw AppUpdateException("无法识别最新版本号：$rawTag")

        val title = root.stringOrEmpty("name").ifBlank { rawTag }
        val notes = root.stringOrEmpty("body")
        val releaseUrl = root.stringOrEmpty("html_url")

        val assets = root.optJSONArray("assets")
        if (assets == null || assets.length() == 0) {
            throw AppUpdateException("最新版本没有可下载的 APK")
        }

        // 先按文件名挑出 APK 资产；优先 -release.apk，否则第一个 APK。
        var firstApk: JSONObject? = null
        var preferredApk: JSONObject? = null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.stringOrNull("name") ?: continue
            if (!name.endsWith(".apk", ignoreCase = true)) continue
            if (firstApk == null) firstApk = asset
            if (preferredApk == null && name.endsWith("-release.apk", ignoreCase = true)) {
                preferredApk = asset
            }
        }
        val chosen = preferredApk ?: firstApk
            ?: throw AppUpdateException("最新版本没有可下载的 APK")
        val assetName = chosen.stringOrNull("name")
            ?: throw AppUpdateException("最新版本的 APK 缺少文件名")

        val assetUrlText = chosen.stringOrNull("browser_download_url")
            ?: throw AppUpdateException("最新版本的 APK 缺少下载地址")
        val assetUrl = assetUrlText.toHttpUrlOrNull()
        if (assetUrl == null ||
            !assetUrl.isHttps ||
            assetUrl.host.lowercase() != GITHUB_HOST ||
            !assetUrl.encodedPath.startsWith(ASSET_PATH_PREFIX)
        ) {
            throw AppUpdateException("安装包下载地址不是 GitHub 官方地址，已拒绝")
        }

        val assetSize = chosen.optLong("size", -1L)
        if (assetSize <= 0L || assetSize > MAX_APK_BYTES) {
            throw AppUpdateException("最新版本的 APK 大小异常（$assetSize 字节），已拒绝")
        }

        val digestValue: Any? = if (chosen.has("digest") && !chosen.isNull("digest")) chosen.opt("digest") else null
        val assetSha256: String? = when {
            digestValue == null -> null
            digestValue !is String -> throw AppUpdateException("最新版本的 APK 摘要（digest）格式不正确")
            digestValue.isBlank() -> null
            !SHA256_DIGEST.matches(digestValue) ->
                throw AppUpdateException("最新版本的 APK 摘要（digest）格式不正确")
            else -> digestValue.removePrefix("sha256:")
        }

        return UpdateRelease(
            tagName = rawTag,
            versionName = versionName,
            title = title,
            notes = notes,
            releaseUrl = releaseUrl,
            assetName = assetName,
            assetUrl = assetUrlText,
            assetSize = assetSize,
            assetSha256 = assetSha256,
        )
    }

    private fun JSONObject.stringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return opt(key) as? String
    }

    private fun JSONObject.stringOrEmpty(key: String): String = stringOrNull(key).orEmpty()
}

/**
 * GitHub 更新检查 / 安装包下载客户端。
 *
 * 下载固定使用独立的 [OkHttpClient]（不共用 FnHttp，避免把 NAS Cookie / 签名带给 GitHub），
 * 并显式发送 `Accept-Encoding: identity`，保证 Content-Length、实际字节数与大小校验一致。
 */
class AppUpdateClient(
    private val http: OkHttpClient = defaultClient(),
    private val apiUrl: String = GitHubReleaseParser.LATEST_RELEASE_URL,
    /** 仅测试注入用；默认只允许 GitHub 资产域名（见下）。 */
    private val assetUrlAllowed: (HttpUrl) -> Boolean = ::defaultAssetUrlAllowed,
) {
    private val downloadHttp: OkHttpClient by lazy { defaultDownloadClient() }

    /**
     * 请求最新正式 Release 并解析；网络/HTTP/限流/数据异常抛 [AppUpdateException]（中文）。
     * 可取消：协程取消时会立即 `call.cancel()`，CancellationException 原样传播。
     */
    suspend fun fetchLatest(): UpdateRelease = withContext(Dispatchers.IO) {
        val url = apiUrl.toHttpUrlOrNull()
            ?: throw AppUpdateException("更新接口地址无效")
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", USER_AGENT)
            .header("Accept-Encoding", "identity")
            .build()
        val call = http.newCall(request)
        val watcher = watchCancellation(call)
        try {
            val response = try {
                call.execute()
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                throw AppUpdateException("网络连接失败，请检查网络后重试")
            }
            response.use { resp ->
                val code = resp.code
                if (!resp.isSuccessful) {
                    // 电视网络出口 / 代理可能与开发机不同：把 403 等拒绝的响应体留在 logcat，
                    // 便于区分「API 限流」与网络出口被拒绝。响应体只截前 500 字符，不含凭据。
                    val detail = runCatching { resp.body?.string() }.getOrNull().orEmpty().take(500)
                    Log.w(LOG_TAG, "fetchLatest HTTP $code rateRemaining=${resp.header("X-RateLimit-Remaining")} body=$detail")
                }
                when {
                    code == 403 || code == 429 -> throw AppUpdateException(
                        "GitHub 接口请求过于频繁（HTTP $code 限流），请稍后重试",
                    )
                    code == 404 -> throw AppUpdateException("未找到最新版本发布（HTTP 404），请稍后重试")
                    !resp.isSuccessful -> throw AppUpdateException("获取更新失败（HTTP $code），请稍后重试")
                }
                val body = resp.body ?: throw AppUpdateException("GitHub 返回的数据为空")
                if (body.contentLength() > MAX_API_RESPONSE_BYTES) {
                    throw AppUpdateException("GitHub 返回的数据过大")
                }
                val text = try {
                    inputStreamText(body.byteStream(), MAX_API_RESPONSE_BYTES)
                } catch (e: IOException) {
                    currentCoroutineContext().ensureActive()
                    throw AppUpdateException("读取更新信息失败，请检查网络后重试")
                }
                GitHubReleaseParser.parse(text)
            }
        } finally {
            watcher.cancel()
        }
    }

    /**
     * 下载到 [dest]：先写 `dest.part`，校验大小与 sha256（[UpdateRelease.assetSha256] 非空时），
     * 通过后原子改名为 [dest]。失败 / 取消时删除 `.part`；不覆盖已有 [dest] 直到成功。
     * [onProgress] 在 IO 线程回调，约每 1% 或 100ms 一次，首尾各至少一次。
     */
    suspend fun download(
        release: UpdateRelease,
        dest: File,
        onProgress: (downloaded: Long, total: Long) -> Unit = { _, _ -> },
    ): File = withContext(Dispatchers.IO) {
        val assetUrl = release.assetUrl.toHttpUrlOrNull()
            ?: throw AppUpdateException("安装包下载地址无效")
        val expectedSize = release.assetSize
        if (expectedSize <= 0L || expectedSize > MAX_APK_BYTES) {
            throw AppUpdateException("安装包大小异常（$expectedSize 字节），已停止下载")
        }

        val parent = dest.absoluteFile.parentFile
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory) {
            throw AppUpdateException("无法创建下载目录：${parent.path}")
        }
        val part = File(dest.path + ".part")
        if (part.exists() && !part.delete()) {
            throw AppUpdateException("无法清理未完成的下载文件，请重试")
        }

        val request = Request.Builder()
            .url(assetUrl)
            .header("Accept", "application/octet-stream")
            .header("User-Agent", USER_AGENT)
            .header("Accept-Encoding", "identity")
            .build()
        val call = downloadHttp.newCall(request)
        val watcher = watchCancellation(call)
        try {
            val response = try {
                call.execute()
            } catch (e: IOException) {
                currentCoroutineContext().ensureActive()
                throw AppUpdateException("下载安装包失败，请检查网络后重试")
            }
            response.use { resp ->
                // 只对最终 URL 调用；初始 URL 已由 GitHubReleaseParser 校验为 GitHub 官方地址。
                if (!assetUrlAllowed(resp.request.url)) {
                    throw AppUpdateException("下载地址不是受信任的 GitHub 地址，已拒绝")
                }
                val code = resp.code
                when {
                    code == 403 || code == 429 -> throw AppUpdateException(
                        "下载安装包被限流（HTTP $code），请稍后重试",
                    )
                    code == 404 -> throw AppUpdateException("安装包已不存在（HTTP 404），请稍后重试")
                    !resp.isSuccessful -> throw AppUpdateException("下载安装包失败（HTTP $code），请稍后重试")
                }
                val body = resp.body ?: throw AppUpdateException("下载安装包失败：响应内容为空")
                val contentLength = body.contentLength()
                if (contentLength >= 0L && contentLength != expectedSize) {
                    throw AppUpdateException(
                        "安装包大小与预期不符（服务器 $contentLength 字节，预期 $expectedSize 字节）",
                    )
                }

                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L
                var lastReportedBytes = -1L
                var lastReportedPercent = -1
                var lastReportedAtMs = 0L

                fun report(force: Boolean) {
                    val percent = ((downloaded.coerceAtMost(expectedSize) * 100L) / expectedSize)
                        .toInt()
                        .coerceIn(0, 100)
                    val nowMs = System.nanoTime() / 1_000_000L
                    // 约每 1% 或 100ms 上报一次；首尾强制上报。
                    if (!force && percent == lastReportedPercent && nowMs - lastReportedAtMs < 100L) return
                    // 末尾强制上报时，若循环里已在 100% 上报过同一字节数，则不重复回调。
                    if (downloaded == lastReportedBytes && percent == lastReportedPercent) return
                    lastReportedBytes = downloaded
                    lastReportedPercent = percent
                    lastReportedAtMs = nowMs
                    onProgress(downloaded, expectedSize)
                }

                report(force = true) // 起始至少一次：0 / total

                try {
                    part.outputStream().buffered().use { output ->
                        body.byteStream().use { input ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val read = try {
                                    input.read(buffer)
                                } catch (e: IOException) {
                                    currentCoroutineContext().ensureActive()
                                    throw AppUpdateException("下载安装包失败，请检查网络后重试")
                                }
                                if (read < 0) break
                                downloaded += read
                                if (downloaded > expectedSize || downloaded > MAX_APK_BYTES) {
                                    throw AppUpdateException("安装包大小与预期不符，下载已中止")
                                }
                                try {
                                    output.write(buffer, 0, read)
                                } catch (e: IOException) {
                                    throw AppUpdateException("保存安装包失败，请检查存储空间后重试")
                                }
                                digest.update(buffer, 0, read)
                                report(force = false)
                            }
                        }
                    }
                } catch (e: AppUpdateException) {
                    throw e
                } catch (e: IOException) {
                    currentCoroutineContext().ensureActive()
                    throw AppUpdateException("保存安装包失败，请检查网络和存储空间后重试")
                }

                report(force = true) // 结束至少一次：total / total
                if (downloaded != expectedSize) {
                    throw AppUpdateException(
                        "安装包下载不完整（已下载 $downloaded 字节，预期 $expectedSize 字节）",
                    )
                }
                val expectedSha = release.assetSha256
                if (expectedSha != null) {
                    val actualSha = digest.digest().toHex()
                    if (actualSha != expectedSha) {
                        throw AppUpdateException("安装包 SHA-256 校验失败，请重试")
                    }
                }
                replaceFile(part, dest)
                dest
            }
        } finally {
            watcher.cancel()
            if (part.exists()) part.delete()
        }
    }
}

private const val LOG_TAG = "FnMusicUpdate"
private const val USER_AGENT = "fnmusictv-updater"
private const val MAX_API_RESPONSE_BYTES = 2L * 1024 * 1024
private const val MAX_APK_BYTES = 200L * 1024 * 1024

/**
 * 检查更新（GitHub API）用客户端；独立于 FnHttp，不带 NAS Cookie / 签名，自动跟随重定向。
 * 超时比下载短：接口只返回很小的 JSON。
 */
internal fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(true)
    .retryOnConnectionFailure(true)
    .build()

/** 下载安装包专用客户端：不共用 FnHttp；connect 15s、read 60s；跟随重定向。 */
internal fun defaultDownloadClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(true)
    .retryOnConnectionFailure(true)
    .build()

/** 默认只允许 GitHub 资产最终地址：HTTPS + host 为 `github.com` 或 `*.githubusercontent.com`。 */
internal fun defaultAssetUrlAllowed(url: HttpUrl): Boolean {
    if (!url.isHttps) return false
    val host = url.host.lowercase()
    return host == "github.com" || host.endsWith(".githubusercontent.com")
}

/**
 * 当前协程被取消时立即取消阻塞中的 OkHttp Call。
 *
 * 不直接用稳定的 `Job.invokeOnCompletion {}`：它要等阻塞的 execute() 返回、协程真正结束后才回调，
 * 无法及时打断下载；这里用子协程等待取消，取消发生时其 finally 立刻执行 `call.cancel()`。
 */
private fun CoroutineScope.watchCancellation(call: Call): Job =
    launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            awaitCancellation()
        } finally {
            call.cancel()
        }
    }

/** 读取响应体文本，最多 [maxBytes] 字节（按解压后的实际字节数限制）。 */
private fun inputStreamText(input: InputStream, maxBytes: Long): String {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0L
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        total += read
        if (total > maxBytes) throw AppUpdateException("GitHub 返回的数据过大")
        out.write(buffer, 0, read)
    }
    return out.toByteArray().toString(Charsets.UTF_8)
}

/** 替换目标文件：优先原子 rename（Linux / Android 上会覆盖已有 dest），失败再走 Files.move。 */
private fun replaceFile(part: File, dest: File) {
    if (part.renameTo(dest)) return
    try {
        Files.move(
            part.toPath(),
            dest.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    } catch (e: AtomicMoveNotSupportedException) {
        try {
            Files.move(part.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } catch (e2: IOException) {
            throw AppUpdateException("保存安装包失败，请检查存储空间后重试")
        }
    } catch (e: IOException) {
        throw AppUpdateException("保存安装包失败，请检查存储空间后重试")
    }
}

private fun ByteArray.toHex(): String {
    val sb = StringBuilder(size * 2)
    for (b in this) {
        val v = b.toInt() and 0xFF
        if (v < 0x10) sb.append('0')
        sb.append(Integer.toHexString(v))
    }
    return sb.toString()
}
