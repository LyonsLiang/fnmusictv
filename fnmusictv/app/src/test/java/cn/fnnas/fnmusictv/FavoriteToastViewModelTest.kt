package cn.fnnas.fnmusictv

import android.os.Looper
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.FnSession
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.player.FavoriteToastKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * AppViewModel 的收藏提示流转（2026-12-30）：
 * 点击即弹成功提示；接口失败后回滚并换成「收藏失败」；离开播放页后失败退回底部 toast。
 *
 * 用本机 ServerSocket 假装 NAS 的 favorite-track 接口，不访问真实 NAS。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FavoriteToastViewModelTest {

    private lateinit var server: ServerSocket
    private lateinit var serverThread: Thread
    private lateinit var vm: AppViewModel
    private var savedBaseUrl: String = ""
    private var savedToken: String? = null
    private val respondSuccess = AtomicBoolean(true)

    @Before
    fun setUp() {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问真实 NAS。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("showLyrics")
            .remove("showTranslation")
            .remove("token")
            .remove("server")
            .commit()
        savedBaseUrl = FnSession.baseUrl
        savedToken = FnSession.token

        // Android 单测的 bootclasspath 没有 com.sun.net.httpserver，这里手写一个最小 HTTP 响应器。
        server = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
        serverThread = thread(isDaemon = true, name = "favorite-toast-fake-nas") {
            while (!server.isClosed) {
                try {
                    server.accept().use { socket ->
                        socket.soTimeout = 3_000
                        val reader = socket.getInputStream().bufferedReader(Charsets.UTF_8)
                        reader.readLine() // request line
                        var contentLength = 0
                        while (true) {
                            val line = reader.readLine() ?: break
                            if (line.isEmpty()) break
                            if (line.startsWith("Content-Length:", ignoreCase = true)) {
                                contentLength = line.substringAfter(':').trim().toIntOrNull() ?: 0
                            }
                        }
                        if (contentLength > 0) {
                            val body = CharArray(contentLength)
                            var read = 0
                            while (read < contentLength) {
                                val n = reader.read(body, read, contentLength - read)
                                if (n < 0) break
                                read += n
                            }
                        }
                        val json = if (respondSuccess.get()) {
                            "{\"code\":0,\"msg\":\"ok\",\"data\":{}}"
                        } else {
                            "{\"code\":500,\"msg\":\"boom\"}"
                        }
                        val bytes = json.toByteArray(Charsets.UTF_8)
                        val head = "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: application/json\r\n" +
                            "Content-Length: ${bytes.size}\r\n" +
                            "Connection: close\r\n\r\n"
                        socket.getOutputStream().apply {
                            write(head.toByteArray(Charsets.UTF_8))
                            write(bytes)
                            flush()
                        }
                    }
                } catch (_: Exception) {
                    if (server.isClosed) break
                }
            }
        }
        vm = AppViewModel(app)
        // VM.init 在无 token 时不会改 FnSession；这里把它指到本机假 NAS。
        FnSession.baseUrl = "http://127.0.0.1:${server.localPort}"
        FnSession.token = "test-token"
    }

    @After
    fun tearDown() {
        vm.player.player.release()
        server.close()
        serverThread.join(1_000)
        FnSession.baseUrl = savedBaseUrl
        FnSession.token = savedToken
    }

    private fun await(timeoutMs: Long = 5_000L, what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(10)
        }
        shadowOf(Looper.getMainLooper()).idle()
        if (!condition()) fail("等待超时：$what")
    }

    @Test
    fun favoriteClickShowsAddedImmediatelyAndSuccessKeepsIt() {
        val track = MockData.tracks.first { !it.isFavorite }
        respondSuccess.set(true)
        vm.openPlayer = true

        vm.toggleFavorite(track)
        assertEquals("点击后应立即显示已收藏提示", FavoriteToastKind.Added, vm.favoriteToast?.kind)
        val id = vm.favoriteToast!!.id

        await(what = "收藏接口成功后资料库喜爱歌曲更新") {
            vm.libraryFavorites.any { it.guid == track.guid }
        }
        assertEquals("成功后提示不应被清掉", FavoriteToastKind.Added, vm.favoriteToast?.kind)
        assertEquals("成功不应重放新提示", id, vm.favoriteToast?.id)
        assertNull("播放页内失败才用右上角提示，成功不应走底部 toast", vm.toast)

        vm.dismissFavoriteToast()
        assertNull("dismissFavoriteToast 应清空提示", vm.favoriteToast)
    }

    @Test
    fun favoriteFailureReplacesToastWithFailed() {
        val track = MockData.tracks.first { it.isFavorite }
        respondSuccess.set(false)
        vm.openPlayer = true

        vm.toggleFavorite(track)
        assertEquals("先显示取消收藏提示", FavoriteToastKind.Removed, vm.favoriteToast?.kind)
        val firstId = vm.favoriteToast!!.id

        await(what = "收藏接口失败后显示失败提示") {
            vm.favoriteToast?.kind == FavoriteToastKind.Failed
        }
        assertNotEquals("失败提示应是一条新提示（重新淡入）", firstId, vm.favoriteToast!!.id)
        assertNull("播放页内出错不再叠底部 toast", vm.toast)
    }

    @Test
    fun failureAfterLeavingPlayerUsesBottomToast() {
        val track = MockData.tracks.first { !it.isFavorite }
        respondSuccess.set(false)
        vm.openPlayer = true

        vm.toggleFavorite(track)
        assertEquals(FavoriteToastKind.Added, vm.favoriteToast?.kind)
        // 离开播放页（UI 会清空请求）；接口稍后失败。
        vm.openPlayer = false
        vm.dismissFavoriteToast()

        await(what = "离开播放页后失败退回底部 toast") { vm.toast == "收藏失败" }
        assertNull("离开播放页后不应再建右上角提示", vm.favoriteToast)
    }
}
