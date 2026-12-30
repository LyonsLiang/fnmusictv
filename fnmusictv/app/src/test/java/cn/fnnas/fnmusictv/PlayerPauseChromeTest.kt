package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 播放页底部控制条显隐（离线 Robolectric）：
 * 暂停时常显、不因 5 秒无操作收起；继续播放后恢复 5 秒自动收起。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerPauseChromeTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val playing = mutableStateOf(false)

    private fun setPlayer(initiallyPlaying: Boolean, chromeInitiallyVisible: Boolean = true) {
        playing.value = initiallyPlaying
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
                    onToggle = { playing.value = !playing.value },
                    onNext = {},
                    onPrevious = {},
                    onSeekBy = {},
                    onSeekTo = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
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

    @Test
    fun pausedChromeShowsImmediatelyAndStaysVisible() {
        rule.mainClock.autoAdvance = false
        // 即使进入页面时控制条初始收起，只要处于暂停态也会立刻展开。
        setPlayer(initiallyPlaying = false, chromeInitiallyVisible = false)
        advance(500)
        chromeNode().assertIsDisplayed()
        // 远超 5 秒无操作时限，仍不收起。
        advance(10_000)
        chromeNode().assertIsDisplayed()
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
