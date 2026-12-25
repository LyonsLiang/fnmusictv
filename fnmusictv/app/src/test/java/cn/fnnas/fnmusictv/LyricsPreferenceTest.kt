package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.Prefs
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LyricsPreferenceTest {

    @Test
    fun lyricsDefaultsOnAndPersists() {
        val ctx = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = ctx
        ctx.getSharedPreferences("fnmusic", 0).edit().remove("showLyrics").commit()

        assertTrue("默认应显示歌词", Prefs.showLyrics)

        Prefs.showLyrics = false
        assertFalse(Prefs.showLyrics)

        Prefs.showLyrics = true
        assertTrue(Prefs.showLyrics)
    }

    @Test
    fun lyricsAndTranslationPreferencesAreIndependent() {
        val ctx = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = ctx
        ctx.getSharedPreferences("fnmusic", 0).edit()
            .remove("showLyrics")
            .remove("showTranslation")
            .commit()

        Prefs.showLyrics = false
        Prefs.showTranslation = false
        assertFalse(Prefs.showLyrics)
        assertFalse(Prefs.showTranslation)

        Prefs.showLyrics = true
        assertFalse("改歌词开关不应影响译文开关", Prefs.showTranslation)

        Prefs.showTranslation = true
        assertTrue("改译文开关不应影响歌词开关", Prefs.showLyrics)
    }
}
