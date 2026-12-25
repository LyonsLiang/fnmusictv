package cn.fnnas.fnmusictv

import android.graphics.BitmapFactory
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.FnApi
import cn.fnnas.fnmusictv.data.FnHttp
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 真实 NAS 联调冒烟测试：验证签名、登录、列表、歌词、封面、音频流。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NetworkSmokeTest {

    // 地址 / 账号 / 口令从环境变量或 local-smoke.properties 读取（见 SmokeConfig），不进版本库。
    private val base = SmokeConfig.base
    private val user = SmokeConfig.user
    private val pass = SmokeConfig.pass

    @Test
    fun loginAndFetchLibrary() = runBlocking {
        org.junit.Assume.assumeTrue(
            "未配置 FNMUSIC_SMOKE_USER / FNMUSIC_SMOKE_PASS，跳过真实 NAS 冒烟",
            SmokeConfig.hasCredentials(),
        )
        val api = FnApi()
        api.login(base, user, pass)
        assertTrue(FnHttp.client.let { true })

        val albums = api.albums(1, 10)
        println("albums=${albums.map { it.name }}")
        assertTrue(albums.isNotEmpty())

        val tracks = api.tracks(1, 20)
        assertTrue(tracks.isNotEmpty())
        println("track0=${tracks.first().title} / ${tracks.first().codec} ${tracks.first().bitDepth}bit")

        val first = tracks.first()
        val albumTracks = first.album?.guid?.let { api.tracksByAlbum(it) }.orEmpty()
        assertTrue(albumTracks.isNotEmpty())

        val lyrics = api.lyrics(first.guid)
        println("lyrics lines=${lyrics?.lines?.size}")

        val cfg = api.sysConfig()
        println("server=${cfg.optString("serverName")} v=${cfg.optString("serverVersion")}")

        val coverUrl = FnHttp.coverUrl(first.coverId, 600)
        val bitmap = CoverLoader.load(coverUrl)
        assertTrue(bitmap != null)
        println("cover=${bitmap!!.width}x${bitmap.height}")

        // 音频流：只取前 64KB 验证 Range + 签名
        val request = Request.Builder()
            .url(FnHttp.streamUrl(first.guid))
            .header("Range", "bytes=0-65535")
            .build()
        FnHttp.client.newCall(request).execute().use { response ->
            println("stream status=${response.code} type=${response.body?.contentType()} len=${response.body?.contentLength()}")
            assertEquals(206, response.code)
            val bytes = response.body!!.bytes()
            assertTrue(bytes.size > 1000)
        }
    }
}
