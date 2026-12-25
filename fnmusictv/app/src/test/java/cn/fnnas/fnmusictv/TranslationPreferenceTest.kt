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
class TranslationPreferenceTest {

    @Test
    fun translationDefaultsOnAndPersists() {
        val ctx = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = ctx
        ctx.getSharedPreferences("fnmusic", 0).edit().remove("showTranslation").commit()

        assertTrue("默认应显示译文", Prefs.showTranslation)

        Prefs.showTranslation = false
        assertFalse(Prefs.showTranslation)

        Prefs.showTranslation = true
        assertTrue(Prefs.showTranslation)
    }
}
