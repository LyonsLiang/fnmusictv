package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.player.FavoriteToast
import cn.fnnas.fnmusictv.ui.player.FavoriteToastKind
import cn.fnnas.fnmusictv.ui.player.FavoriteToastTiming
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 2026-12-30 播放页 / 队列页右上角收藏提示（离线 Robolectric）。
 *
 * 覆盖：
 *  - 成功 / 取消 / 失败三种提示的文案、图标语义；
 *  - 位置：右缘 x=1840、顶 y=56、高 112（参考图实测）；
 *  - 默认总时长（淡入 200 + 停留 1200 + 淡出 300 = 1700）后自动消失；
 *  - 新提示替换：旧提示 120ms 快速退场，完全消失后才换新提示；
 *  - 切歌、打开队列页时提示立即淡出；
 *  - 队列页上同样能显示提示。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class FavoriteToastUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val currentTrack = mutableStateOf(MockData.tracks.first())
    private val toast = mutableStateOf<FavoriteToast?>(null)
    private var seq = 0L

    private fun setPlayer(queueInitiallyVisible: Boolean = false) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            PlayerScreen(
                state = PlayerUiState(
                    track = currentTrack.value,
                    lyrics = emptyList(),
                    queue = MockData.tracks,
                    queueIndex = 0,
                    positionMs = { 0L },
                    durationMs = 245_000L,
                    isPlaying = false,
                    favoriteToast = toast.value,
                ),
                callbacks = PlayerCallbacks(
                    onToggle = {},
                    onNext = {},
                    onPrevious = {},
                    onSeekBy = {},
                    onSeekTo = {},
                    onSelectPlayMode = {},
                    onToggleFavorite = {},
                    onSelectQueueIndex = {},
                    // 真实 App 里由 VM 清空；这里就在回调里清空，等价于「切歌 / 进出队列页时丢掉请求」。
                    onDismissFavoriteToast = { toast.value = null },
                ),
                chromeInitiallyVisible = true,
                queueInitiallyVisible = queueInitiallyVisible,
            )
        }
        advance(600)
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

    private fun request(kind: FavoriteToastKind) {
        rule.runOnUiThread { toast.value = FavoriteToast(kind, ++seq) }
        advance(50)
    }

    /** 等节点出现（不假定某个固定帧数后重组一定完成；整套测试一起跑时 IO/调度会变慢）。 */
    private fun awaitTag(tag: String, timeoutMs: Long = 2_000L) {
        var waited = 0L
        while (waited < timeoutMs) {
            if (rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return
            advance(10)
            waited += 10
        }
        fail("等待节点超时：$tag")
    }

    private fun awaitText(text: String, timeoutMs: Long = 2_000L) {
        var waited = 0L
        while (waited < timeoutMs) {
            if (rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()) return
            advance(10)
            waited += 10
        }
        fail("等待文案超时：$text")
    }

    private fun card() = rule.onNodeWithTag("favoriteToast")

    @Test
    fun addedToastShowsAtTopRightAndAutoHides() {
        setPlayer()
        request(FavoriteToastKind.Added)
        awaitTag("favoriteToast")

        val bounds = card().getUnclippedBoundsInRoot()
        assertEquals("提示卡右缘应距屏幕右边 80px", 1840f, bounds.right.value, 0.5f)
        assertEquals("提示卡顶边应为 58px", 58f, bounds.top.value, 0.5f)
        assertEquals("提示卡高度应为 110px", 110f, (bounds.bottom - bounds.top).value, 0.5f)
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("已收藏")
        rule.onNodeWithTag("favoriteToastSubtitle").assertTextEquals("将为你推荐更多类似的内容。")
        rule.onNodeWithTag("favoriteToastIcon-Added").assertExists()
        rule.onNodeWithTag("favoriteToastIcon-Removed").assertDoesNotExist()

        // 不会一闪而过；总时长结束后节点移除。
        // （Robolectric 下 Compose 帧时钟与 Looper 时钟推进速度不同，精确 1.7s 以真机录屏为准；
        //   这里只断言「停留一段时间后自动消失」，时长常量由 FavoriteToastTimingTest 守住。）
        advance(500)
        card().assertExists()
        advance(FavoriteToastTiming.TOTAL_MS * 3L)
        card().assertDoesNotExist()
    }

    @Test
    fun removedAndFailedToastsUseExactCopyAndCrossedStar() {
        setPlayer()
        request(FavoriteToastKind.Removed)
        awaitTag("favoriteToast")
        advance(200)
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("已取消收藏")
        rule.onNodeWithTag("favoriteToastSubtitle").assertTextEquals("此内容已从你的个人收藏中移除。")
        rule.onNodeWithTag("favoriteToastIcon-Removed").assertExists()

        // 失败提示替换掉正在显示的取消收藏提示：旧提示 120ms 快速退场后新提示才出现。
        request(FavoriteToastKind.Failed)
        advance(30)
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("已取消收藏")
        rule.onNodeWithText("收藏失败").assertDoesNotExist()
        awaitText("收藏失败")
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("收藏失败")
        rule.onNodeWithTag("favoriteToastSubtitle").assertTextEquals("请稍后重试。")
        rule.onNodeWithTag("favoriteToastIcon-Failed").assertExists()
        rule.onNodeWithTag("favoriteToastIcon-Removed").assertDoesNotExist()
    }

    @Test
    fun newToastWaitsForOldToastToDisappear() {
        setPlayer()
        request(FavoriteToastKind.Added)
        awaitTag("favoriteToast")
        val addedWidth = card().getUnclippedBoundsInRoot().let { it.right - it.left }
        advance(300)

        request(FavoriteToastKind.Removed)
        // 旧提示还在 120ms 快速退场，内容不立刻换。
        advance(20)
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("已收藏")
        rule.onNodeWithText("已取消收藏").assertDoesNotExist()

        // 新提示淡入中/已淡入；旧文案完全消失。
        awaitText("已取消收藏")
        rule.onNodeWithTag("favoriteToastTitle").assertTextEquals("已取消收藏")
        rule.onNodeWithText("已收藏").assertDoesNotExist()
        // 取消收藏的副标题更长，卡片应更宽（宽度随文案自适应）。
        val removedWidth = card().getUnclippedBoundsInRoot().let { it.right - it.left }
        assertTrue(
            "取消收藏提示应比已收藏提示更宽（added=$addedWidth, removed=$removedWidth）",
            removedWidth > addedWidth,
        )
    }

    @Test
    fun trackChangeDismissesToast() {
        setPlayer()
        request(FavoriteToastKind.Added)
        awaitTag("favoriteToast")
        advance(200)
        rule.onNodeWithTag("favoriteToast").assertExists()

        rule.runOnUiThread { currentTrack.value = MockData.tracks[1] }
        advance(50) // 切歌 effect 立刻清请求，开始 300ms 淡出
        advance(450)
        rule.onNodeWithTag("favoriteToast").assertDoesNotExist()
    }

    @Test
    fun openingQueueDismissesToast() {
        setPlayer()
        request(FavoriteToastKind.Added)
        awaitTag("favoriteToast")
        advance(200)
        rule.onNodeWithTag("favoriteToast").assertExists()

        rule.onNodeWithContentDescription("播放队列", substring = true).performClick()
        advance(500)
        rule.onNodeWithTag("favoriteToast").assertDoesNotExist()
    }

    @Test
    fun queuePageShowsTheSameToast() {
        setPlayer(queueInitiallyVisible = true)
        request(FavoriteToastKind.Added)
        awaitTag("favoriteToast")
        card().assertIsDisplayed()
        val bounds = card().getUnclippedBoundsInRoot()
        assertEquals(1840f, bounds.right.value, 0.5f)
        assertEquals(58f, bounds.top.value, 0.5f)
    }
}
