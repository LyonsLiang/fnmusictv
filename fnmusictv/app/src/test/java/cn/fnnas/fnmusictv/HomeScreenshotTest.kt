package cn.fnnas.fnmusictv

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class HomeScreenshotTest {

    @Test
    fun renderHome() = render("home")

    @Test
    fun renderAlbum() = render("album")

    // 2026-12-31 焦点底部阴影：专辑页按钮聚焦终态（预览强制，Robolectric 持焦不可靠）。
    @Test
    fun renderAlbumFocusPlay() = render("albumfocusplay", 400)

    @Test
    fun renderAlbumFocusShuffle() = render("albumfocusshuffle", 400)

    @Test
    fun renderAlbumCurrent() = render("albumcurrent")

    @Test
    fun renderPlayer() = render("player")

    @Test
    fun renderPlayerQueue() = render("playerqueue")

    @Test
    fun renderPlayerRef() = render("playerref")

    @Test
    fun renderPlayerChrome() = render("playerchrome")

    // 2026-12-31 焦点底部阴影：播放页控制栏聚焦终态（预览强制）。
    @Test
    fun renderPlayerFocusTranslation() = render("playerfocustranslation", 400)

    @Test
    fun renderPlayerFocusLyrics() = render("playerfocuslyrics", 400)

    @Test
    fun renderPlayerFocusGain() = render("playerfocusgain", 400)
    @Test
    fun renderPlayerFocusGainCollapsed() = render("playerfocusgaincollapsed", 400)

    @Test
    fun renderPlayerFocusIntro() = render("playerfocusintro", 400)

    @Test
    fun renderPlayerQueueFocus() = render("playerqueuefocus", 4000)

    @Test
    fun renderPlayerShuffle() = render("playershuffle")

    @Test
    fun renderPlayerSingle() = render("playersingle")

    @Test
    fun renderPlayerQueueBar() = render("playerqueuebar", 4000)

    @Test
    fun renderPlayerQueueBarHidden() = render("playerqueuebarhidden", 4000)

    @Test
    fun renderPlayerQueueShuffle() = render("playerqueueshuffle", 4000)

    // 2026-12-30 右上角收藏提示（成功 / 取消成功 / 失败）+ 队列页提示。
    @Test
    fun renderPlayerFavoriteToast() = render("playerfavoritetoast", 300)

    @Test
    fun renderPlayerFavoriteRemoved() = render("playerfavoriteremoved", 300)

    @Test
    fun renderPlayerFavoriteFailed() = render("playerfavoritefailed", 300)

    @Test
    fun renderPlayerQueueToast() = render("playerqueuetoast", 300)

    @Test
    fun renderPlayerGain0() = render("playergain0")

    @Test
    fun renderPlayerGain7() = render("playergain7")

    @Test
    fun renderPlayerGain20() = render("playergain20")

    @Test
    fun renderPlayerLyricsOff() = render("playerlyricsoff")

    // 2026-12-31 播放页「简介」信息卡：专辑聚焦 / 艺人聚焦 / 两个按钮都禁用（无专辑无艺人）。
    @Test
    fun renderPlayerInfo() = render("playerinfo", 800)

    @Test
    fun renderPlayerInfoArtist() = render("playerinfoartist", 800)

    @Test
    fun renderPlayerInfoDisabled() = render("playerinfodisabled", 800)

    @Test
    fun renderSettings() = render("settings", 3000)

    // 2026-12-31 设置页「检查更新」弹窗：假 Release v0.1.3，各状态离线截图。
    @Test
    fun renderUpdateAvailable() = render("updateavailable", 700)

    @Test
    fun renderUpdateDownloading() = render("updatedownloading", 700)

    @Test
    fun renderUpdateReady() = render("updateready", 700)

    @Test
    fun renderUpdatePermission() = render("updatepermission", 700)

    @Test
    fun renderUpdateInstaller() = render("updateinstaller", 700)

    @Test
    fun renderUpdateFailed() = render("updatefailed", 700)

    @Test
    fun renderUpdateUpToDate() = render("updateuptodate", 700)

    @Test
    fun renderUpdateChecking() = render("updatechecking", 700)

    @Test
    fun renderArtist() = render("artist")

    @Test
    fun renderLibrary() = render("library", 9000)

    @Test
    fun renderSearch() = render("search", 9000)

    @Test
    fun renderQueue() = render("queue")

    @Test
    fun renderLogin() = render("login")

    @Test
    fun renderLoginRef() = render("loginref", 600)

    /** 没有歌曲播放时的「正在播放」页（对照 `am素材/没有歌曲播放时的“正在播放”页`）。 */
    @Test
    fun renderNowPlayingEmpty() = render("nowplaying", 600)

    private fun render(screen: String, waitMs: Long = 300) {
        val intent = Intent(org.robolectric.RuntimeEnvironment.getApplication(), cn.fnnas.fnmusictv.ui.PreviewActivity::class.java)
            .putExtra("screen", screen)
        val controller = Robolectric.buildActivity(cn.fnnas.fnmusictv.ui.PreviewActivity::class.java, intent).setup()
        val activity = controller.get()
        idle()

        val decor: View = activity.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)

        var remaining = waitMs
        while (remaining > 0) {
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50))
            Thread.sleep(20)
            remaining -= 50
        }
        // 让挂起的重组/动画落地
        repeat(40) {
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
        }
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)
        idle()

        val bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        decor.draw(canvas)

        val out = File("build/screenshots")
        out.mkdirs()
        File(out, "$screen.png").outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    private fun idle() {
        repeat(10) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(16)
        }
    }
}
