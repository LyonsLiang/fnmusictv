package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.Prefs
import cn.fnnas.fnmusictv.ui.AppViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LyricsToggleViewModelTest {

    @Test
    fun toggleLyricsUpdatesViewModelAndPrefs() {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问 NAS。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("showLyrics")
            .remove("showTranslation")
            .remove("token")
            .remove("server")
            .commit()

        val vm = AppViewModel(app)
        try {
            assertTrue("默认应显示歌词", vm.showLyrics)
            assertTrue(Prefs.showLyrics)

            vm.toggleLyrics()
            assertFalse(vm.showLyrics)
            assertFalse(Prefs.showLyrics)
            assertTrue("切歌词不应改变译文开关", vm.showTranslation)

            vm.toggleLyrics()
            assertTrue(vm.showLyrics)
            assertTrue(Prefs.showLyrics)
        } finally {
            vm.player.player.release()
        }
    }
}
