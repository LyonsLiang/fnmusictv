package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.media3.common.Player
import cn.fnnas.fnmusictv.data.FnApi
import cn.fnnas.fnmusictv.player.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** 真实播放链路：ExoPlayer + OkHttpDataSource 拉 NAS FLAC 流，验证能进入 READY 并拿到时长。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaybackSmokeTest {

    @Test
    fun prepareAndReadDuration() = runBlocking {
        org.junit.Assume.assumeTrue(
            "未配置 FNMUSIC_SMOKE_USER / FNMUSIC_SMOKE_PASS，跳过真实播放冒烟",
            SmokeConfig.hasCredentials(),
        )
        val api = FnApi()
        api.login(SmokeConfig.base, SmokeConfig.user, SmokeConfig.pass)
        val tracks = api.tracks(1, 3)
        assertTrue(tracks.isNotEmpty())

        val context = RuntimeEnvironment.getApplication()
        val controller = PlayerController(context, CoroutineScope(Dispatchers.Main))
        controller.playQueue(tracks, 0)

        var ready = false
        repeat(160) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(50)
            if (controller.player.playbackState == Player.STATE_READY) ready = true
            if (ready && controller.durationMs > 0) return@repeat
        }

        println(
            "playback state=${controller.player.playbackState} " +
                "duration=${controller.player.duration} buffered=${controller.player.bufferedPosition} " +
                "error=${controller.player.playerError}"
        )
        assertTrue("ExoPlayer 未进入 READY（state=${controller.player.playbackState}）", ready)
        assertTrue("时长应为正数", controller.player.duration > 0)
    }
}
