package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 播放页底部控制条显隐（离线 Robolectric）：
 * 44.67：从别页进入播放页默认隐藏控制栏（进入时已暂停也隐藏），第一下任意键只唤出并消费；
 * 播放过之后真正暂停才常显、不因 5 秒无操作收起；继续播放后恢复 5 秒自动收起。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerPauseChromeTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val playing = mutableStateOf(false)
    private var toggleCount = 0

    private fun setPlayer(initiallyPlaying: Boolean, chromeInitiallyVisible: Boolean = true) {
        playing.value = initiallyPlaying
        toggleCount = 0
        rule.setContent {
            PlayerScreen(
                state = PlayerUiState(
                    track = MockData.tracks.first(),
                    lyrics = emptyList(),
                    queue = MockData.tracks,
                    queueIndex = 0,
                    positionMs = { 0L },
                    durationMs = 245_000L,
                    isPlaying = playing.value,
                ),
                callbacks = PlayerCallbacks(
                    onToggle = {
                        toggleCount++
                        playing.value = !playing.value
                    },
                    onNext = {},
                    onPrevious = {},
                    onSeekBy = {},
                    onSeekTo = {},
                    onSelectPlayMode = {},
                    onToggleFavorite = {},
                    onSelectQueueIndex = {},
                ),
                chromeInitiallyVisible = chromeInitiallyVisible,
            )
        }
    }

    /** 同时推进 Robolectric 主线程时钟（delay）与 Compose 帧时钟（重组/动画）。 */
    private fun advance(ms: Long) {
        var remaining = ms
        while (remaining > 0) {
            val step = minOf(remaining, 50L)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(step))
            rule.mainClock.advanceTimeBy(step)
            rule.waitForIdle()
            remaining -= step
        }
    }

    private fun chromeNode() =
        rule.onNodeWithContentDescription("播放队列", substring = true)

    private fun press(key: Key) {
        rule.onRoot().performKeyInput { pressKey(key, 0L) }
        advance(150)
    }

    @Test
    fun pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible() {
        rule.mainClock.autoAdvance = false
        // 44.67：进入播放页时已暂停 → 默认隐藏控制栏，不自动展开。
        setPlayer(initiallyPlaying = false, chromeInitiallyVisible = false)
        advance(500)
        chromeNode().assertDoesNotExist()
        advance(6_000)
        chromeNode().assertDoesNotExist()

        // 第一下 OK：只唤出控制栏并消费，不触发播放/暂停。
        press(Key.DirectionCenter)
        chromeNode().assertIsDisplayed()
        assertFalse("第一下 OK 不应开始播放", playing.value)
        assertEquals("第一下 OK 只唤出控制栏，不应调用 onToggle", 0, toggleCount)

        // 第二下 OK 才真正开始播放。
        press(Key.DirectionCenter)
        assertTrue("第二下 OK 应开始播放", playing.value)
        assertEquals(1, toggleCount)

        // 播放过之后真正暂停：暂停常显，远超 5 秒也不收起。
        rule.runOnUiThread { playing.value = false }
        advance(500)
        chromeNode().assertIsDisplayed()
        advance(10_000)
        chromeNode().assertIsDisplayed()
    }

    @Test
    fun pausedEntryStaysHiddenUntilFirstDirectionDown() {
        rule.mainClock.autoAdvance = false
        setPlayer(initiallyPlaying = false, chromeInitiallyVisible = false)
        advance(500)
        chromeNode().assertDoesNotExist()

        // 隐藏态第一下方向键也只唤出控制栏并消费（不触发播放/暂停）。
        press(Key.DirectionDown)
        chromeNode().assertIsDisplayed()
        assertFalse("第一下方向键不应开始播放", playing.value)
        assertEquals("第一下方向键只唤出控制栏，不应调用 onToggle", 0, toggleCount)
    }

    @Test
    fun playingEntryStartsWithChromeHiddenUntilFirstKey() {
        rule.mainClock.autoAdvance = false
        // 44.67：进入播放页时正在播放 → 默认隐藏控制栏，5 秒/更久后仍不自动出现。
        setPlayer(initiallyPlaying = true, chromeInitiallyVisible = false)
        advance(500)
        chromeNode().assertDoesNotExist()
        advance(6_000)
        chromeNode().assertDoesNotExist()

        // 第一下方向键：只唤出控制栏并消费，不切歌/不暂停。
        press(Key.DirectionDown)
        chromeNode().assertIsDisplayed()
        assertTrue("第一下方向键不应暂停", playing.value)
        assertEquals(0, toggleCount)

        // 唤出后恢复播放中 5 秒自动收起。
        advance(6_000)
        chromeNode().assertDoesNotExist()
    }

    @Test
    fun resumeRestoresFiveSecondAutoHide() {
        rule.mainClock.autoAdvance = false
        setPlayer(initiallyPlaying = true, chromeInitiallyVisible = true)
        advance(500)
        chromeNode().assertIsDisplayed()

        // 播放中 5 秒无操作 → 自动收起（350ms 淡出动画后节点移除）。
        advance(6_000)
        chromeNode().assertDoesNotExist()

        // 暂停 → 控制条重新出现，并常驻。
        rule.runOnUiThread { playing.value = false }
        advance(500)
        chromeNode().assertIsDisplayed()
        advance(10_000)
        chromeNode().assertIsDisplayed()

        // 继续播放 → 重新按 5 秒计时收起。
        rule.runOnUiThread { playing.value = true }
        advance(1_000)
        chromeNode().assertIsDisplayed()
        advance(6_000)
        chromeNode().assertDoesNotExist()
    }

    @Test
    fun pausedBadgeShowsOnlyWhilePaused() {
        rule.mainClock.autoAdvance = false
        setPlayer(initiallyPlaying = false, chromeInitiallyVisible = true)
        advance(500)
        val badge = rule.onNodeWithTag("playerPausedBadge")
        badge.assertExists()
        badge.assertWidthIsEqualTo(28.dp)
        badge.assertHeightIsEqualTo(28.dp)
        // 图标在已播放时间右侧，且与时间行垂直居中（时间行 32、图标 28 → 上下各 2）。
        val time = rule.onNodeWithText("00:00").getUnclippedBoundsInRoot()
        val badgeBounds = badge.getUnclippedBoundsInRoot()
        assertTrue(
            "暂停图标应在已播放时间右侧（time.right=${time.right}, badge.left=${badgeBounds.left}）",
            badgeBounds.left > time.right,
        )
        assertTrue(
            "暂停图标应与时间行垂直居中（time.center.y=${(time.top + time.bottom) / 2}, badge.center.y=${(badgeBounds.top + badgeBounds.bottom) / 2}）",
            kotlin.math.abs(
                ((time.top + time.bottom) / 2).value - ((badgeBounds.top + badgeBounds.bottom) / 2).value,
            ) < 4f,
        )

        // 继续播放：即使控制条还没收起（未满 5 秒），暂停图标也必须消失。
        rule.runOnUiThread { playing.value = true }
        advance(200)
        chromeNode().assertIsDisplayed()
        rule.onNodeWithTag("playerPausedBadge").assertDoesNotExist()

        // 再次暂停：图标回来，且纯显示（不是可聚焦/可点击节点）。
        rule.runOnUiThread { playing.value = false }
        advance(200)
        rule.onNodeWithTag("playerPausedBadge").assertExists()
    }

    @Test
    fun timeLabelsAreZeroPadded() {
        rule.mainClock.autoAdvance = false
        setPlayer(initiallyPlaying = false, chromeInitiallyVisible = true)
        advance(500)
        rule.onNodeWithText("00:00").assertExists()
        rule.onNodeWithText("-04:05").assertExists()
    }
}
