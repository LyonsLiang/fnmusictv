package cn.fnnas.fnmusictv

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.AnimatedLyricTranslation
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.LYRIC_TRANSLATION_ANIM_MS
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 译文小歌词显隐动画：标称 [LYRIC_TRANSLATION_ANIM_MS]（电视 0.5× 缩放后约 0.5s）。
 * 动画跑完前内容要一直留在组合树里（渐隐/渐显 + 纵向收展），结束后才移除。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class LyricTranslationAnimationTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun exitKeepsContentUntilAnimationEnds() {
        var visible by mutableStateOf(true)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Box {
                AnimatedLyricTranslation(visible = visible) { Text("翻译") }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("翻译").assertExists()

        rule.runOnUiThread { visible = false }
        rule.mainClock.advanceTimeBy(16)
        rule.onNodeWithText("翻译").assertExists()

        // 中途仍在做渐隐/收展，内容不能提前消失。
        rule.mainClock.advanceTimeBy(LYRIC_TRANSLATION_ANIM_MS / 2L)
        rule.onNodeWithText("翻译").assertExists()

        rule.mainClock.advanceTimeBy(LYRIC_TRANSLATION_ANIM_MS.toLong())
        rule.waitForIdle()
        rule.onNodeWithText("翻译").assertDoesNotExist()
    }
}
