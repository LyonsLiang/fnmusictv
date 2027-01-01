package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.AppUpdateClient
import cn.fnnas.fnmusictv.data.AppUpdateException
import cn.fnnas.fnmusictv.data.AppUpdateVersions
import cn.fnnas.fnmusictv.data.GitHubReleaseParser
import cn.fnnas.fnmusictv.data.UpdateRelease
import cn.fnnas.fnmusictv.data.defaultAssetUrlAllowed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Headers
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.nio.file.Files
import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * 更新核心（AppUpdate.kt）单测：
 * - 版本归一化 / 比较；
 * - GitHub Release JSON 解析与资产校验；
 * - fetchLatest / download 走本地 HTTP 服务（测试内自带的 ServerSocket 实现），不依赖外网与额外依赖；
 * - 校验失败不覆盖已有 dest、不留下 dest / `.part`，取消时清理 `.part`。
 *
 * org.json 在纯 JVM 单测里是空壳（每个方法都抛 RuntimeException），所以必须走 Robolectric。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateCoreTest {

    // ---------- 版本 ----------

    @Test
    fun normalizesWhitespaceAndVPrefix() {
        assertEquals("0.1.3", AppUpdateVersions.normalize("v0.1.3"))
        assertEquals("0.1.3", AppUpdateVersions.normalize("  V0.1.3  "))
        assertEquals("1.2.3-beta.1+build.5", AppUpdateVersions.normalize("v1.2.3-beta.1+build.5"))
        assertEquals("0.0.0", AppUpdateVersions.normalize("0.0.0"))
        assertEquals("1.2.3-rc.1", AppUpdateVersions.normalize("1.2.3-rc.1"))
        assertNull(AppUpdateVersions.normalize(""))
        assertNull(AppUpdateVersions.normalize("   "))
        assertNull(AppUpdateVersions.normalize("v"))
        assertNull(AppUpdateVersions.normalize("1.2"))
        assertNull(AppUpdateVersions.normalize("1.2.3.4"))
        assertNull(AppUpdateVersions.normalize("vv1.2.3"))
        assertNull(AppUpdateVersions.normalize("release-0.1.3"))
        assertNull(AppUpdateVersions.normalize("1.2.x"))
        assertNull(AppUpdateVersions.normalize("1.2.3-"))
        assertNull(AppUpdateVersions.normalize("1.2.3+build..1"))
    }

    @Test
    fun comparesNumericSegmentsAndPrereleaseCorrectly() {
        assertEquals(-1, AppUpdateVersions.compare("0.1.2", "0.1.10"))
        assertEquals(1, AppUpdateVersions.compare("0.2.0", "0.1.99"))
        assertEquals(0, AppUpdateVersions.compare("v0.1.3", "0.1.3"))
        assertEquals(-1, AppUpdateVersions.compare("v0.1.2", "0.1.3"))
        assertEquals(1, AppUpdateVersions.compare("1.0.0", "0.99.99"))
        assertEquals(0, AppUpdateVersions.compare("1.2.3+build.1", "1.2.3+build.2"))
        // prerelease 小于同核心版本正式版
        assertEquals(-1, AppUpdateVersions.compare("1.2.3-beta", "1.2.3"))
        assertEquals(1, AppUpdateVersions.compare("1.2.3", "1.2.3-rc.1"))
        assertEquals(-1, AppUpdateVersions.compare("1.2.3-alpha", "1.2.3-beta"))
        assertEquals(-1, AppUpdateVersions.compare("1.2.3-rc.2", "1.2.3-rc.10"))
        // 任一方无法解析返回 null
        assertNull(AppUpdateVersions.compare("bad", "1.2.3"))
        assertNull(AppUpdateVersions.compare("1.2.3", "bad"))
        assertNull(AppUpdateVersions.compare("v", "1.2.3"))
    }

    @Test
    fun isNewerRequiresValidAndStrictlyGreater() {
        assertTrue(AppUpdateVersions.isNewer("v0.1.3", "0.1.2"))
        assertTrue(AppUpdateVersions.isNewer("v0.2.0", "v0.1.10"))
        assertFalse(AppUpdateVersions.isNewer("0.1.2", "0.1.2"))
        assertFalse(AppUpdateVersions.isNewer("0.1.1", "0.1.2"))
        assertFalse(AppUpdateVersions.isNewer("0.1.3-beta", "0.1.3"))
        assertFalse(AppUpdateVersions.isNewer("garbage", "0.1.2"))
        assertFalse(AppUpdateVersions.isNewer("0.1.3", "garbage"))
    }

    // ---------- 解析 ----------

    @Test
    fun parsesReleaseJsonAndIgnoresIdsig() {
        val idsig = apkAsset(
            name = "fnmusictv-v0.1.3-release.apk.idsig",
            size = 256L,
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/" +
                "fnmusictv-v0.1.3-release.apk.idsig",
        )
        val release = GitHubReleaseParser.parse(releaseJson(assetsJson = assets(idsig, apkAsset())))

        assertEquals("LyonsLiang/fnmusictv", GitHubReleaseParser.UPDATE_REPO)
        assertEquals(
            "https://api.github.com/repos/LyonsLiang/fnmusictv/releases/latest",
            GitHubReleaseParser.LATEST_RELEASE_URL,
        )
        assertEquals("v0.1.3", release.tagName)
        assertEquals("0.1.3", release.versionName)
        assertEquals("fnmusictv v0.1.3", release.title)
        assertEquals("## 更新内容\n- 新增检查更新\n- 修复若干问题", release.notes)
        assertEquals("https://github.com/LyonsLiang/fnmusictv/releases/tag/v0.1.3", release.releaseUrl)
        assertEquals("fnmusictv-v0.1.3-release.apk", release.assetName)
        assertEquals(APK_URL, release.assetUrl)
        assertEquals(12_345_678L, release.assetSize)
        assertEquals(GOOD_SHA256, release.assetSha256)
    }

    @Test
    fun fallsBackToTagForBlankTitleAndAllowsEmptyNotes() {
        val release = GitHubReleaseParser.parse(releaseJson(name = "   ", notes = ""))
        assertEquals("v0.1.3", release.title)
        assertEquals("", release.notes)

        val prerelease = GitHubReleaseParser.parse(
            releaseJson(tag = "v1.2.3-rc.1", name = "", notes = ""),
        )
        assertEquals("v1.2.3-rc.1", prerelease.tagName)
        assertEquals("1.2.3-rc.1", prerelease.versionName)
        assertEquals("v1.2.3-rc.1", prerelease.title)
    }

    @Test
    fun prefersReleaseSuffixedApkOverOtherApks() {
        val plain = apkAsset(
            name = "fnmusictv-v0.1.3.apk",
            size = 111L,
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/fnmusictv-v0.1.3.apk",
        )
        val preferred = apkAsset(name = "fnmusictv-v0.1.3-release.apk", size = 222L)
        val release = GitHubReleaseParser.parse(releaseJson(assetsJson = assets(plain, preferred)))
        assertEquals("fnmusictv-v0.1.3-release.apk", release.assetName)
        assertEquals(222L, release.assetSize)
    }

    @Test
    fun takesFirstApkWhenNoReleaseSuffix() {
        val idsig = apkAsset(
            name = "app-a.apk.idsig",
            size = 1L,
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/app-a.apk.idsig",
        )
        val first = apkAsset(
            name = "app-a.apk",
            size = 111L,
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/app-a.apk",
        )
        val second = apkAsset(
            name = "app-b.apk",
            size = 222L,
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/app-b.apk",
        )
        val release = GitHubReleaseParser.parse(releaseJson(assetsJson = assets(idsig, first, second)))
        assertEquals("app-a.apk", release.assetName)
        assertEquals(111L, release.assetSize)
    }

    @Test
    fun treatsMissingEmptyAndNullDigestAsUnknown() {
        assertNull(GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(digestLiteral = null))).assetSha256)
        assertNull(
            GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(digestLiteral = jsonString("")))).assetSha256,
        )
        assertNull(
            GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(digestLiteral = "null"))).assetSha256,
        )
    }

    @Test
    fun rejectsMalformedDigestInsteadOfSilentlyDroppingIt() {
        val badDigests = listOf(
            jsonString("sha256:" + "A".repeat(64)), // 大写 hex
            jsonString("sha256:" + "a".repeat(63)), // 长度不足
            jsonString("sha256:" + "a".repeat(65)), // 长度过长
            jsonString("sha256:sha256:" + "a".repeat(64)), // 多一层前缀
            jsonString("md5:" + "a".repeat(32)), // 算法不对
            jsonString("sha256:abc"),
            "123", // 非字符串
            "{}", // 非字符串
        )
        for (bad in badDigests) {
            val error = updateError {
                GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(digestLiteral = bad)))
            }
            assertTrue(
                "坏 digest 应直接报错：$bad -> ${error.message}",
                error.message.orEmpty().contains("摘要"),
            )
        }
    }

    @Test
    fun rejectsInvalidOrMissingTag() {
        for (tag in listOf("release-0.1.3", "v", "1.2", "vv0.1.3", "v1.2.3.4", "v1.2.3-")) {
            val error = updateError { GitHubReleaseParser.parse(releaseJson(tag = tag)) }
            assertTrue("坏 tag 应报错：$tag -> ${error.message}", error.message.orEmpty().contains("版本号"))
        }
        val missing = updateError { GitHubReleaseParser.parse("""{"name":"x","assets":[]}""") }
        assertTrue(missing.message.orEmpty().contains("版本号"))
    }

    @Test
    fun rejectsReleaseWithoutApk() {
        val onlyIdsig = apkAsset(
            name = "fnmusictv-v0.1.3-release.apk.idsig",
            url = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/" +
                "fnmusictv-v0.1.3-release.apk.idsig",
        )
        val idsigOnly = updateError { GitHubReleaseParser.parse(releaseJson(assetsJson = onlyIdsig)) }
        assertEquals("最新版本没有可下载的 APK", idsigOnly.message)

        val emptyAssets = updateError { GitHubReleaseParser.parse(releaseJson(assetsJson = "")) }
        assertEquals("最新版本没有可下载的 APK", emptyAssets.message)

        val missingAssets = updateError { GitHubReleaseParser.parse("""{"tag_name":"v0.1.3"}""") }
        assertEquals("最新版本没有可下载的 APK", missingAssets.message)
    }

    @Test
    fun rejectsNonGitHubOrInsecureAssetUrls() {
        val badUrls = listOf(
            "http://github.com$APK_PATH",
            "https://example.com$APK_PATH",
            "https://github.com.evil.com$APK_PATH",
            "https://github.com/LyonsLiang/other/releases/download/v0.1.3/app.apk",
            "https://github.com/LyonsLiang/fnmusictv/releases/downloadX/app.apk",
            "https://raw.githubusercontent.com/LyonsLiang/fnmusictv/main/app.apk",
            "not a url",
        )
        for (url in badUrls) {
            val error = updateError { GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(url = url))) }
            assertTrue(
                "非 GitHub 资产地址应拒绝：$url -> ${error.message}",
                error.message.orEmpty().contains("GitHub"),
            )
        }
    }

    @Test
    fun rejectsInvalidAssetSize() {
        for (size in listOf(0L, -1L, 200L * 1024 * 1024 + 1)) {
            val error = updateError { GitHubReleaseParser.parse(releaseJson(assetsJson = apkAsset(size = size))) }
            assertTrue("非法大小应报错：$size -> ${error.message}", error.message.orEmpty().contains("大小"))
        }
        // 恰好 200 MiB 属于「不超过 200 MiB」，应接受。
        val boundary = GitHubReleaseParser.parse(
            releaseJson(assetsJson = apkAsset(size = 200L * 1024 * 1024)),
        )
        assertEquals(200L * 1024 * 1024, boundary.assetSize)
    }

    @Test
    fun rejectsNonJsonRelease() {
        for (bad in listOf("", "not json", "[]", "null")) {
            val error = updateError { GitHubReleaseParser.parse(bad) }
            assertTrue("非法 JSON 应报错：$bad -> ${error.message}", error.message.orEmpty().contains("无法解析"))
        }
    }

    // ---------- 默认资产域名规则 ----------

    @Test
    fun defaultAssetUrlRuleOnlyAllowsGitHubHttpsHosts() {
        assertTrue(defaultAssetUrlAllowed("https://github.com$APK_PATH".toHttpUrl()))
        assertTrue(
            defaultAssetUrlAllowed(
                "https://release-assets.githubusercontent.com/github-production-release-asset/1/2".toHttpUrl(),
            ),
        )
        assertTrue(defaultAssetUrlAllowed("https://objects.githubusercontent.com/x".toHttpUrl()))
        assertFalse(defaultAssetUrlAllowed("http://github.com$APK_PATH".toHttpUrl()))
        assertFalse(defaultAssetUrlAllowed("https://github.com.evil.com$APK_PATH".toHttpUrl()))
        assertFalse(defaultAssetUrlAllowed("https://evilgithub.com$APK_PATH".toHttpUrl()))
        assertFalse(defaultAssetUrlAllowed("https://githubusercontent.com/x".toHttpUrl()))
        assertFalse(defaultAssetUrlAllowed("https://github.com@evil.com$APK_PATH".toHttpUrl()))
    }

    // ---------- fetchLatest ----------

    @Test
    fun fetchLatestParsesResponseAndSendsRequiredHeaders() = runBlocking {
        val captured = AtomicReference<Map<String, String>>(emptyMap())
        withServer({ exchange ->
            captured.set(
                mapOf(
                    "method" to exchange.requestMethod,
                    "path" to exchange.requestURI.path,
                    "accept" to exchange.requestHeaders.getFirst("Accept").orEmpty(),
                    "apiVersion" to exchange.requestHeaders.getFirst("X-GitHub-Api-Version").orEmpty(),
                    "userAgent" to exchange.requestHeaders.getFirst("User-Agent").orEmpty(),
                ),
            )
            exchange.respondJson(200, releaseJson())
        }) { base ->
            val release = AppUpdateClient(apiUrl = "$base/repos/LyonsLiang/fnmusictv/releases/latest")
                .fetchLatest()
            assertEquals("0.1.3", release.versionName)
            assertEquals("fnmusictv-v0.1.3-release.apk", release.assetName)
            assertEquals(APK_URL, release.assetUrl)
            assertEquals("fnmusictv v0.1.3", release.title)

            val request = captured.get()!!
            assertEquals("GET", request["method"])
            assertEquals("/repos/LyonsLiang/fnmusictv/releases/latest", request["path"])
            assertEquals("application/vnd.github+json", request["accept"])
            assertEquals("2022-11-28", request["apiVersion"])
            assertEquals("fnmusictv-updater", request["userAgent"])
        }
    }

    @Test
    fun fetchLatestFollowsRedirect() = runBlocking {
        withServer({ exchange ->
            when (exchange.requestURI.path) {
                "/latest" -> {
                    exchange.responseHeaders.set("Location", "/real/latest")
                    exchange.sendResponseHeaders(302, -1)
                }
                "/real/latest" -> exchange.respondJson(200, releaseJson())
                else -> exchange.respondJson(404, """{"message":"Not Found"}""")
            }
        }) { base ->
            val release = AppUpdateClient(apiUrl = "$base/latest").fetchLatest()
            assertEquals("0.1.3", release.versionName)
        }
    }

    @Test
    fun fetchLatestMapsHttpAndJsonErrorsToChinese() = runBlocking {
        withServer({ exchange ->
            when (exchange.requestURI.path) {
                "/missing" -> exchange.respondJson(404, """{"message":"Not Found"}""")
                "/limited" -> {
                    exchange.responseHeaders.set("X-RateLimit-Remaining", "0")
                    exchange.respondJson(403, """{"message":"API rate limit exceeded"}""")
                }
                "/too-many" -> exchange.respondJson(429, """{"message":"Too Many Requests"}""")
                "/broken" -> exchange.respondJson(500, """{"message":"boom"}""")
                "/bad-json" -> exchange.respondJson(200, "not-json")
                else -> exchange.respondJson(404, "{}")
            }
        }) { base ->
            val missing = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/missing").fetchLatest() }
            assertTrue(missing.message.orEmpty().contains("404"))

            val limited = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/limited").fetchLatest() }
            assertTrue(limited.message.orEmpty().contains("403"))
            assertTrue(limited.message.orEmpty().contains("限流"))

            val tooMany = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/too-many").fetchLatest() }
            assertTrue(tooMany.message.orEmpty().contains("429"))

            val broken = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/broken").fetchLatest() }
            assertTrue(broken.message.orEmpty().contains("500"))

            val badJson = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/bad-json").fetchLatest() }
            assertTrue(badJson.message.orEmpty().contains("无法解析"))
        }
    }

    @Test
    fun fetchLatestRejectsOversizedResponse() = runBlocking {
        val oversized = ByteArray(2 * 1024 * 1024 + 1) { ' '.code.toByte() }
        withServer({ exchange ->
            exchange.respondBytes(200, oversized, "application/json")
        }) { base ->
            val error = updateErrorSuspend { AppUpdateClient(apiUrl = "$base/latest").fetchLatest() }
            assertTrue(error.message.orEmpty().contains("过大"))
        }
    }

    @Test
    fun fetchLatestMapsNetworkFailure() = runBlocking {
        // 先占一个端口再释放，确保连接被拒绝且不依赖外网。
        val closedPort = ServerSocket(0).use { it.localPort }
        val error = updateErrorSuspend {
            AppUpdateClient(apiUrl = "http://127.0.0.1:$closedPort/latest").fetchLatest()
        }
        assertTrue("网络错误应映射为中文提示：${error.message}", error.message.orEmpty().contains("网络"))
    }

    // ---------- download ----------

    @Test
    fun downloadWritesDestVerifiesShaAndReportsProgress() = runBlocking {
        val payload = ByteArray(256 * 1024) { (it * 31 + 7).toByte() }
        val sha = sha256Hex(payload)
        val acceptEncoding = AtomicReference<String?>()
        val userAgent = AtomicReference<String?>()
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                acceptEncoding.set(exchange.requestHeaders.getFirst("Accept-Encoding"))
                userAgent.set(exchange.requestHeaders.getFirst("User-Agent"))
                exchange.respondBytes(200, payload)
            }) { base ->
                val dest = File(dir, "nested/updates/fnmusictv-v0.1.3.apk")
                val progress = Collections.synchronizedList(mutableListOf<Pair<Long, Long>>())
                val release = apkRelease(
                    url = "$base$APK_PATH",
                    size = payload.size.toLong(),
                    sha256 = sha,
                )
                val result = AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true })
                    .download(release, dest) { downloaded, total -> progress.add(downloaded to total) }

                assertEquals(dest.absoluteFile, result.absoluteFile)
                assertTrue("父目录应被自动创建", dest.exists())
                assertArrayEquals(payload, dest.readBytes())
                assertFalse(".part 应已改名 / 清理", File(dest.path + ".part").exists())

                assertEquals("identity", acceptEncoding.get())
                assertEquals("fnmusictv-updater", userAgent.get())

                assertTrue("至少应有首尾两次进度回调", progress.size >= 2)
                assertEquals(0L, progress.first().first)
                assertEquals(payload.size.toLong(), progress.first().second)
                assertEquals(payload.size.toLong(), progress.last().first)
                assertEquals(payload.size.toLong(), progress.last().second)
                for (i in 1 until progress.size) {
                    assertTrue("下载字节数不应倒退", progress[i].first >= progress[i - 1].first)
                    assertEquals(payload.size.toLong(), progress[i].second)
                }
                assertTrue("进度回调应节流（约每 1% / 100ms），实际 ${progress.size} 次", progress.size <= 110)
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadReplacesExistingDestAndHandlesUnknownContentLength() = runBlocking {
        val payload = ByteArray(128 * 1024) { (it * 17 + 3).toByte() }
        val sha = sha256Hex(payload)
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                exchange.responseHeaders.set("Content-Type", "application/octet-stream")
                // 0 表示 chunked，不带 Content-Length，验证按实际字节数校验。
                exchange.sendResponseHeaders(200, 0)
                exchange.responseBody.use { it.write(payload) }
            }) { base ->
                val dest = File(dir, "fnmusictv.apk")
                dest.writeText("old-apk")
                // 残留的 .part 也应被清理后重新写入。
                File(dest.path + ".part").writeText("stale-part")
                val release = apkRelease("$base/asset", payload.size.toLong(), sha)
                val result = AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true })
                    .download(release, dest)

                assertEquals(dest.absoluteFile, result.absoluteFile)
                assertArrayEquals(payload, dest.readBytes())
                assertFalse(File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadRejectsDeclaredContentLengthMismatchWithoutLeavingArtifacts() = runBlocking {
        val payload = ByteArray(4096) { 1 }
        val dir = newTempDir()
        try {
            withServer({ exchange -> exchange.respondBytes(200, payload) }) { base ->
                val release = apkRelease("$base/asset", payload.size + 100L, null)
                val client = AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true })

                val freshDest = File(dir, "fresh/app.apk")
                val error = updateErrorSuspend { client.download(release, freshDest) }
                assertTrue("大小不一致应报错：${error.message}", error.message.orEmpty().contains("大小"))
                assertFalse("失败时不应生成 dest", freshDest.exists())
                assertFalse("失败时不应留下 .part", File(freshDest.path + ".part").exists())

                val existingDest = File(dir, "existing.apk")
                existingDest.writeText("keep-me")
                val error2 = updateErrorSuspend { client.download(release, existingDest) }
                assertTrue(error2.message.orEmpty().contains("大小"))
                assertEquals("失败时不应覆盖已有 dest", "keep-me", existingDest.readText())
                assertFalse(File(existingDest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadRejectsIncompleteChunkedBodyAndRemovesPart() = runBlocking {
        val payload = ByteArray(4096) { 2 }
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                exchange.responseHeaders.set("Content-Type", "application/octet-stream")
                exchange.sendResponseHeaders(200, 0) // chunked，无 Content-Length
                exchange.responseBody.use { it.write(payload) }
            }) { base ->
                val dest = File(dir, "app.apk")
                // 预期比服务器实际发送的多，只能靠实际字节数发现。
                val release = apkRelease("$base/asset", payload.size + 8192L, sha256Hex(payload))
                val error = updateErrorSuspend {
                    AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true }).download(release, dest)
                }
                assertTrue("不完整应报错：${error.message}", error.message.orEmpty().contains("不完整"))
                assertFalse("失败时不应生成 dest", dest.exists())
                assertFalse("失败时不应留下 .part", File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadHashMismatchThrowsAndDoesNotTouchDest() = runBlocking {
        val payload = ByteArray(32 * 1024) { (it * 7 + 1).toByte() }
        val wrongSha = "0".repeat(64)
        val actualSha = sha256Hex(payload)
        assertTrue("测试数据本身的摘要不应全 0", wrongSha != actualSha)
        val dir = newTempDir()
        try {
            withServer({ exchange -> exchange.respondBytes(200, payload) }) { base ->
                val release = apkRelease("$base/asset", payload.size.toLong(), wrongSha)
                val client = AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true })

                val freshDest = File(dir, "fresh/app.apk")
                val error = updateErrorSuspend { client.download(release, freshDest) }
                assertTrue("SHA-256 不一致应报错：${error.message}", error.message.orEmpty().contains("SHA-256"))
                assertFalse("校验失败时不应生成 dest", freshDest.exists())
                assertFalse("校验失败时不应留下 .part", File(freshDest.path + ".part").exists())

                val existingDest = File(dir, "existing.apk")
                existingDest.writeText("keep-me")
                val error2 = updateErrorSuspend { client.download(release, existingDest) }
                assertTrue(error2.message.orEmpty().contains("SHA-256"))
                assertEquals("校验失败时不应覆盖已有 dest", "keep-me", existingDest.readText())
                assertFalse(File(existingDest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadRejectsFinalUrlOutsideGitHubByDefault() = runBlocking {
        val payload = ByteArray(1024) { 3 }
        val dir = newTempDir()
        try {
            withServer({ exchange -> exchange.respondBytes(200, payload) }) { base ->
                val dest = File(dir, "app.apk")
                val release = apkRelease("$base/asset", payload.size.toLong(), null)
                // 不注入 assetUrlAllowed，走默认规则：本地 HTTP 地址必须被拒绝。
                val error = updateErrorSuspend {
                    AppUpdateClient(apiUrl = "$base/latest").download(release, dest)
                }
                assertTrue("非 GitHub 最终地址应拒绝：${error.message}", error.message.orEmpty().contains("受信任"))
                assertFalse(dest.exists())
                assertFalse(File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadFollowsRedirectAndOnlyChecksFinalUrl() = runBlocking {
        val payload = ByteArray(16 * 1024) { (it * 5 + 9).toByte() }
        val sha = sha256Hex(payload)
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                when (exchange.requestURI.path) {
                    "/start" -> {
                        exchange.responseHeaders.set("Location", "/final")
                        exchange.sendResponseHeaders(302, -1)
                    }
                    "/final" -> exchange.respondBytes(200, payload)
                    else -> exchange.respondJson(404, """{"message":"Not Found"}""")
                }
            }) { base ->
                val dest = File(dir, "app.apk")
                val release = apkRelease("$base/start", payload.size.toLong(), sha)
                // 只允许最终路径 /final：初始 /start 不满足，但约定只对最终 URL 调用。
                val client = AppUpdateClient(
                    apiUrl = "$base/latest",
                    assetUrlAllowed = { it.encodedPath == "/final" },
                )
                client.download(release, dest)
                assertArrayEquals(payload, dest.readBytes())
                assertFalse(File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadRejectsRedirectTargetOutsideAllowList() = runBlocking {
        val payload = ByteArray(1024) { 4 }
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                when (exchange.requestURI.path) {
                    "/start" -> {
                        exchange.responseHeaders.set("Location", "/final")
                        exchange.sendResponseHeaders(302, -1)
                    }
                    "/final" -> exchange.respondBytes(200, payload)
                    else -> exchange.respondJson(404, "{}")
                }
            }) { base ->
                val dest = File(dir, "app.apk")
                val release = apkRelease("$base/start", payload.size.toLong(), null)
                val client = AppUpdateClient(
                    apiUrl = "$base/latest",
                    assetUrlAllowed = { it.encodedPath == "/allowed-only" },
                )
                val error = updateErrorSuspend { client.download(release, dest) }
                assertTrue("重定向最终地址不在白名单应拒绝：${error.message}", error.message.orEmpty().contains("受信任"))
                assertFalse(dest.exists())
                assertFalse(File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadRejectsHttpErrorWithoutLeavingArtifacts() = runBlocking {
        val dir = newTempDir()
        try {
            withServer({ exchange -> exchange.respondJson(404, """{"message":"Not Found"}""") }) { base ->
                val dest = File(dir, "app.apk")
                val release = apkRelease("$base/missing", 1234L, null)
                val error = updateErrorSuspend {
                    AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true }).download(release, dest)
                }
                assertTrue("HTTP 404 应报错：${error.message}", error.message.orEmpty().contains("404"))
                assertFalse(dest.exists())
                assertFalse(File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun downloadCancellationRemovesPartAndLeavesNoDest() = runBlocking {
        val total = 8 * 1024 * 1024
        val dir = newTempDir()
        try {
            withServer({ exchange ->
                exchange.responseHeaders.set("Content-Type", "application/octet-stream")
                exchange.sendResponseHeaders(200, total.toLong())
                exchange.responseBody.use { output ->
                    val chunk = ByteArray(64 * 1024) { 0x5A }
                    var sent = 0
                    while (sent < total) {
                        output.write(chunk)
                        output.flush()
                        sent += chunk.size
                        Thread.sleep(10)
                    }
                }
            }) { base ->
                val dest = File(dir, "app.apk")
                val release = apkRelease("$base/slow", total.toLong(), null)
                val started = CountDownLatch(1)
                val client = AppUpdateClient(apiUrl = "$base/latest", assetUrlAllowed = { true })
                val job = launch(Dispatchers.Default) {
                    client.download(release, dest) { downloaded, _ ->
                        if (downloaded > 0L) started.countDown()
                    }
                }
                assertTrue("下载应在 10 秒内开始并回调进度", started.await(10, TimeUnit.SECONDS))
                job.cancelAndJoin()
                assertTrue(job.isCancelled)
                assertFalse("取消后不应留下 dest", dest.exists())
                assertFalse("取消后不应留下 .part", File(dest.path + ".part").exists())
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    // ---------- 测试工具 ----------

    private fun apkRelease(url: String, size: Long, sha256: String?, name: String = "fnmusictv-v0.1.3-release.apk") =
        UpdateRelease(
            tagName = "v0.1.3",
            versionName = "0.1.3",
            title = "fnmusictv v0.1.3",
            notes = "",
            releaseUrl = "https://github.com/LyonsLiang/fnmusictv/releases/tag/v0.1.3",
            assetName = name,
            assetUrl = url,
            assetSize = size,
            assetSha256 = sha256,
        )

    private fun updateError(block: () -> Unit): AppUpdateException {
        try {
            block()
        } catch (e: AppUpdateException) {
            return e
        }
        throw AssertionError("应当抛出 AppUpdateException")
    }

    private suspend fun updateErrorSuspend(block: suspend () -> Unit): AppUpdateException {
        try {
            block()
        } catch (e: AppUpdateException) {
            return e
        }
        throw AssertionError("应当抛出 AppUpdateException")
    }

    /**
     * 极简本地 HTTP/1.1 测试服务（JDK 的 `com.sun.net.httpserver` 在 Android 单测编译环境不可见，
     * 所以用 `ServerSocket` 自己读请求行 + 头、写响应；支持 Content-Length、chunked、302）。
     */
    private suspend fun <T> withServer(handler: (TestExchange) -> Unit, block: suspend (String) -> T): T {
        val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
        val pool = Executors.newCachedThreadPool { r ->
            Thread(r, "fnmusictv-test-http").apply { isDaemon = true }
        }
        val acceptor = Thread {
            while (!server.isClosed) {
                val socket = try {
                    server.accept()
                } catch (e: IOException) {
                    break
                }
                pool.execute {
                    socket.use { s ->
                        try {
                            val exchange = readExchange(s)
                            handler(exchange)
                            exchange.close()
                        } catch (e: Exception) {
                            // 客户端取消 / 提前断开（如拒绝超大响应、取消慢速下载）时忽略。
                        }
                    }
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
        return try {
            block("http://127.0.0.1:${server.localPort}")
        } finally {
            runCatching { server.close() }
            runCatching { acceptor.join(1_000L) }
            pool.shutdownNow()
        }
    }

    private fun readExchange(socket: Socket): TestExchange {
        val input = BufferedInputStream(socket.getInputStream())
        val requestLine = readHttpLine(input) ?: throw IOException("空请求")
        val parts = requestLine.split(' ')
        val method = parts.getOrElse(0) { "GET" }
        val target = parts.getOrElse(1) { "/" }
        val headers = Headers.Builder()
        while (true) {
            val line = readHttpLine(input) ?: break
            if (line.isEmpty()) break
            val colon = line.indexOf(':')
            if (colon > 0) {
                headers.add(line.substring(0, colon).trim(), line.substring(colon + 1).trim())
            }
        }
        return TestExchange(method, URI(target), headers.build(), socket.getOutputStream())
    }

    private fun readHttpLine(input: InputStream): String? {
        val bytes = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b < 0) return if (bytes.size() == 0) null else bytes.toString("ISO-8859-1")
            if (b == '\n'.code) {
                return bytes.toString("ISO-8859-1").removeSuffix("\r")
            }
            bytes.write(b)
        }
    }

    private fun TestExchange.respondJson(code: Int, json: String) {
        respondBytes(code, json.toByteArray(Charsets.UTF_8), "application/json; charset=utf-8")
    }

    private fun TestExchange.respondBytes(
        code: Int,
        bytes: ByteArray,
        contentType: String = "application/octet-stream",
    ) {
        responseHeaders.set("Content-Type", contentType)
        sendResponseHeaders(code, bytes.size.toLong())
        responseBody.use { it.write(bytes) }
    }

    private fun newTempDir(): File = Files.createTempDirectory("fnmusictv-update-test").toFile()

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return buildString {
            for (b in digest) append(((b.toInt() and 0xFF) + 0x100).toString(16).substring(1))
        }
    }

    private fun releaseJson(
        tag: String = "v0.1.3",
        name: String = "fnmusictv v0.1.3",
        notes: String = "## 更新内容\n- 新增检查更新\n- 修复若干问题",
        assetsJson: String = apkAsset(),
    ): String = """
        {
          "url": "https://api.github.com/repos/LyonsLiang/fnmusictv/releases/123",
          "assets_url": "https://api.github.com/repos/LyonsLiang/fnmusictv/releases/123/assets",
          "upload_url": "https://uploads.github.com/repos/LyonsLiang/fnmusictv/releases/123/assets{?name,label}",
          "html_url": "https://github.com/LyonsLiang/fnmusictv/releases/tag/$tag",
          "id": 123,
          "author": {"login": "LyonsLiang", "id": 1, "type": "User"},
          "tag_name": ${jsonString(tag)},
          "target_commitish": "main",
          "name": ${jsonString(name)},
          "draft": false,
          "prerelease": false,
          "created_at": "2026-12-30T10:00:00Z",
          "published_at": "2026-12-30T10:05:00Z",
          "body": ${jsonString(notes)},
          "assets": [$assetsJson]
        }
    """.trimIndent()

    private fun apkAsset(
        name: String = "fnmusictv-v0.1.3-release.apk",
        size: Long = 12_345_678L,
        url: String = APK_URL,
        digestLiteral: String? = jsonString("sha256:$GOOD_SHA256"),
    ): String {
        val digestPart = if (digestLiteral == null) "" else ""","digest":$digestLiteral"""
        return """{"name":${jsonString(name)},"size":$size,"browser_download_url":${jsonString(url)}$digestPart}"""
    }

    private fun assets(vararg items: String): String = items.joinToString(",")

    private fun jsonString(value: String): String = buildString {
        append('"')
        for (c in value) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
        append('"')
    }
}

private const val APK_PATH = "/LyonsLiang/fnmusictv/releases/download/v0.1.3/fnmusictv-v0.1.3-release.apk"
private const val APK_URL = "https://github.com$APK_PATH"
private val GOOD_SHA256 = "0123456789abcdef".repeat(4)

/** `com.sun.net.httpserver.Headers` 的习惯写法；OkHttp 的 [Headers] 用 `get`。 */
private fun Headers.getFirst(name: String): String? = get(name)

/**
 * 测试用 HTTP 交换对象：只实现本文件用的接口（requestMethod / requestURI / requestHeaders /
 * responseHeaders / sendResponseHeaders / responseBody / close）。语义对齐 `com.sun.net.httpserver.HttpExchange`：
 * - length > 0：Content-Length + 原始响应体；
 * - length == 0：Transfer-Encoding: chunked + 分块响应体；
 * - length < 0：无响应体（如 302）。
 */
private class TestExchange(
    val requestMethod: String,
    val requestURI: URI,
    val requestHeaders: Headers,
    private val output: OutputStream,
) {
    val responseHeaders = Headers.Builder()
    private var status = 200
    private var declaredLength = 0L
    private var noBody = false
    private var chunked = false
    private var headersSent = false
    private var responseStream: OutputStream? = null

    fun sendResponseHeaders(code: Int, length: Long) {
        status = code
        when {
            length < 0L -> {
                noBody = true
                declaredLength = 0L
            }
            length == 0L -> chunked = true
            else -> declaredLength = length
        }
        writeHeadersIfNeeded()
    }

    val responseBody: OutputStream
        get() {
            if (!headersSent) sendResponseHeaders(200, -1L)
            responseStream?.let { return it }
            val stream = when {
                noBody -> OutputStream.nullOutputStream()
                chunked -> ChunkedOutputStream(output)
                else -> output
            }
            responseStream = stream
            return stream
        }

    fun close() {
        runCatching { responseStream?.close() }
        runCatching { writeHeadersIfNeeded() }
        runCatching { output.flush() }
        runCatching { output.close() }
    }

    private fun writeHeadersIfNeeded() {
        if (headersSent) return
        headersSent = true
        val headers = responseHeaders.build()
        val sb = StringBuilder()
        sb.append("HTTP/1.1 ").append(status).append(' ').append(reasonPhrase(status)).append("\r\n")
        for (i in 0 until headers.size) {
            sb.append(headers.name(i)).append(": ").append(headers.value(i)).append("\r\n")
        }
        val hasLength = headers.names().any { it.equals("Content-Length", ignoreCase = true) }
        val hasEncoding = headers.names().any { it.equals("Transfer-Encoding", ignoreCase = true) }
        if (!hasLength && !hasEncoding) {
            if (chunked) {
                sb.append("Transfer-Encoding: chunked\r\n")
            } else {
                sb.append("Content-Length: ").append(declaredLength).append("\r\n")
            }
        }
        sb.append("Connection: close\r\n\r\n")
        output.write(sb.toString().toByteArray(Charsets.ISO_8859_1))
        output.flush()
    }

    private fun reasonPhrase(code: Int): String = when (code) {
        200 -> "OK"
        302 -> "Found"
        403 -> "Forbidden"
        404 -> "Not Found"
        429 -> "Too Many Requests"
        500 -> "Internal Server Error"
        else -> "Status"
    }
}

/** 分块编码的响应体：每次 write 发一个 chunk，close 时写终止块。 */
private class ChunkedOutputStream(private val out: OutputStream) : OutputStream() {
    private var closed = false

    override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)

    override fun write(b: ByteArray, off: Int, len: Int) {
        if (closed) throw IOException("流已关闭")
        if (len == 0) return
        out.write((Integer.toHexString(len) + "\r\n").toByteArray(Charsets.ISO_8859_1))
        out.write(b, off, len)
        out.write("\r\n".toByteArray(Charsets.ISO_8859_1))
        out.flush()
    }

    override fun flush() = out.flush()

    override fun close() {
        if (closed) return
        closed = true
        out.write("0\r\n\r\n".toByteArray(Charsets.ISO_8859_1))
        out.flush()
    }
}
