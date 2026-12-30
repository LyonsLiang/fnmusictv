package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 2026-12-30 播放页 / 队列页：播放模式圆钮 + 队列页底部控制栏（离线 Robolectric）。
 *
 * 说明：Robolectric 下 clickable-only 节点无法持有焦点（见 ArtistPageLayoutTest 里的实测记录），
 * 因此「圆钮行 ↔ 胶囊 ↔ 队列按钮」的焦点链与 OK 语义以真机遥控器验收为准；本文件覆盖可离线稳定验证的：
 *  - 播放页 6 个圆钮的顺序与几何（参考图位置 1300..1770 / 797..867）；
 *  - 三种模式互斥、默认列表循环、点亮语义（selected）；
 *  - 队列页控制栏显示、翻译渐隐、队列 tab 当前页泡泡、歌词 tab 灰显不可用；
 *  - 队列页控制栏隐藏 / ↓ 唤出；封面卡片返回 / OK 直接退出回播放页（控制栏隐藏 + 根节点）；
 *  - 队列页 5 秒自动收起（播放中，保留最后浏览位置）与暂停常显。
 *  - 队列页 OK 切歌后的缓冲瞬时暂停不触发暂停常显（控制栏保持隐藏），真正暂停仍常显。
 *
 * 44.66 新增的「焦点在控制栏时按返回先收起控制栏（焦点回上次浏览卡片）」与「圆钮 ↑ 回卡片」
 * 依赖圆钮 / 队列按钮可持焦；Robolectric 下 clickable-only 节点持不了焦，这两条留给真机验收。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerModesUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val playMode = mutableStateOf(PlayMode.ListLoop)
    private val playing = mutableStateOf(false)
    private var selectedIndex: Int? = null

    private fun setPlayer(
        isPlaying: Boolean = false,
        queueInitiallyVisible: Boolean = false,
        chromeInitiallyVisible: Boolean = true,
        afterSelect: ((Int) -> Unit)? = null,
    ) {
        playMode.value = PlayMode.ListLoop
        playing.value = isPlaying
        selectedIndex = null
        rule.mainClock.autoAdvance = false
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
                    playMode = playMode.value,
                ),
                callbacks = PlayerCallbacks(
                    onToggle = {},
                    onNext = {},
                    onPrevious = {},
                    onSeekBy = {},
                    onSeekTo = {},
                    onSelectPlayMode = { playMode.value = it },
                    onToggleFavorite = {},
                    onSelectQueueIndex = {
                        selectedIndex = it
                        afterSelect?.invoke(it)
                    },
                ),
                chromeInitiallyVisible = chromeInitiallyVisible,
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

    private fun press(key: Key) {
        rule.onRoot().performKeyInput { pressKey(key, 0L) }
        advance(150)
    }

    private fun node(description: String) =
        rule.onNodeWithContentDescription(description, substring = true)

    @Test
    fun playerPageShowsSixCircleButtonsInReferenceGeometry() {
        setPlayer()
        val circles = listOf("关闭译文", "随机播放", "列表循环", "单曲循环", "收藏当前歌曲")
        circles.forEach { node(it).assertIsDisplayed() }
        node("音频增益").assertIsDisplayed()

        val expectedLeft = mapOf(
            "关闭译文" to 1300f,
            "随机播放" to 1394f,
            "列表循环" to 1488f,
            "单曲循环" to 1582f,
            "收藏当前歌曲" to 1676f,
            "音频增益" to 1770f,
        )
        expectedLeft.forEach { (desc, left) ->
            val b = node(desc).getUnclippedBoundsInRoot()
            assertEquals("$desc 左缘", left, b.left.value, 1f)
            assertEquals("$desc 右缘", left + 70f, b.right.value, 1f)
            assertEquals("$desc 底边", 867f, b.bottom.value, 1f)
        }
        // 圆钮行 y=797..867（增益是 70×234 竖胶囊槽，只校验底边与宽度）。
        circles.forEach { desc ->
            val b = node(desc).getUnclippedBoundsInRoot()
            assertEquals("$desc 顶", 797f, b.top.value, 1f)
            assertEquals("$desc 高", 70f, (b.bottom - b.top).value, 1f)
            assertEquals("$desc 宽", 70f, (b.right - b.left).value, 1f)
        }
    }

    @Test
    fun listLoopIsDefaultAndModesAreMutuallyExclusive() {
        setPlayer()
        node("列表循环").assertIsSelected()
        node("随机播放").assertIsNotSelected()
        node("单曲循环").assertIsNotSelected()

        node("随机播放").performClick()
        advance(100)
        node("随机播放").assertIsSelected()
        node("列表循环").assertIsNotSelected()
        node("单曲循环").assertIsNotSelected()

        node("单曲循环").performClick()
        advance(100)
        node("单曲循环").assertIsSelected()
        node("随机播放").assertIsNotSelected()
        node("列表循环").assertIsNotSelected()
        // 点已点亮的模式：仍保持唯一选中（不存在全灭）。
        node("单曲循环").performClick()
        advance(100)
        node("单曲循环").assertIsSelected()
        node("随机播放").assertIsNotSelected()
        node("列表循环").assertIsNotSelected()

        node("列表循环").performClick()
        advance(100)
        node("列表循环").assertIsSelected()
        node("随机播放").assertIsNotSelected()
        node("单曲循环").assertIsNotSelected()
    }

    @Test
    fun queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent() {
        setPlayer(queueInitiallyVisible = true)
        advance(400)
        // 进入队列页默认焦点在当前播放曲封面卡片（不再落队列按钮）。
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
        // 圆钮行 5 个（翻译渐隐消失）；队列 tab 是当前页（selected 语义 + 31% 白泡泡）。
        node("随机播放").assertIsDisplayed()
        node("列表循环").assertIsSelected()
        node("单曲循环").assertIsDisplayed()
        node("收藏当前歌曲").assertIsDisplayed()
        node("音频增益").assertIsDisplayed()
        node("关闭译文").assertDoesNotExist()
        node("播放队列").assertIsSelected()
        // 5 个圆钮仍在 1394..1770（与参考图一致）。
        val expectedLeft = mapOf(
            "随机播放" to 1394f,
            "列表循环" to 1488f,
            "单曲循环" to 1582f,
            "收藏当前歌曲" to 1676f,
            "音频增益" to 1770f,
        )
        expectedLeft.forEach { (desc, left) ->
            val b = node(desc).getUnclippedBoundsInRoot()
            assertEquals("$desc 左缘", left, b.left.value, 1f)
        }
        // 歌词 tab 灰显且不可聚焦（不可用）；播放页的进度条不在队列页焦点链里（不可聚焦）。
        node("隐藏歌词").assertIsNotEnabled()

        // 队列页里也能切换模式（互斥、同一套按钮）。
        node("随机播放").performClick()
        advance(100)
        node("随机播放").assertIsSelected()
        node("列表循环").assertIsNotSelected()
        node("单曲循环").assertIsNotSelected()
    }

    @Test
    fun enterQueuePageFocusesCurrentCoverWithControlsVisible() {
        // 从播放页（控制栏可见）点队列 tab 进入：控制栏保持显示，默认焦点落当前曲封面卡片。
        setPlayer()
        node("播放队列").performClick()
        advance(600)
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
        node("播放队列").assertIsSelected()
        node("随机播放").assertIsDisplayed()
        node("关闭译文").assertDoesNotExist()
        // 封面卡片 ←/→ 只移动焦点，不切歌：selectedIndex 仍为 null；
        // 同时直接收起底部控制栏，焦点留在封面卡片。
        press(Key.DirectionRight)
        assertNull("左右键只移动焦点，不应切歌", selectedIndex)
        advance(600)
        node("随机播放").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
    }

    @Test
    fun queuePageHiddenControlsRevealedByDown() {
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = false)
        // 控制栏隐藏：圆钮 / 胶囊都不存在，焦点在当前曲封面。
        node("随机播放").assertDoesNotExist()
        node("播放队列").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()

        // ↓ 唤出控制栏（真机焦点落随机播放；Robolectric 无法给 clickable 圆钮焦点，只验证控制栏出现）。
        press(Key.DirectionDown)
        advance(400)
        node("随机播放").assertIsDisplayed()
        node("列表循环").assertIsSelected()
        node("播放队列").assertIsSelected()
    }

    @Test
    fun queuePageBackOnCoverCardExitsWithHiddenChrome() {
        // 控制栏可见、焦点在封面卡片（44.64 默认）：返回直接退出队列页，不再先收起控制栏（44.66 口径 B）。
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = true)
        node("随机播放").assertIsDisplayed()
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()

        press(Key.Back)
        advance(800)
        // 控制栏随封面飞回同步淡出；落到播放页时控制栏隐藏、焦点在根节点。
        node("关闭译文").assertDoesNotExist()
        node("随机播放").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertDoesNotExist()
        rule.onNodeWithTag("player-root").assertIsFocused()
    }

    @Test
    fun queuePageHiddenControlsBackExitsWithHiddenChrome() {
        // 控制栏隐藏、焦点在封面卡片：返回同样直接退出，落播放页控制栏隐藏 + 根节点。
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = false)
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()

        press(Key.Back)
        advance(800)
        node("关闭译文").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertDoesNotExist()
        rule.onNodeWithTag("player-root").assertIsFocused()
    }

    @Test
    fun coverRowLeftRightMovesFocusAndOkConfirmsOtherTrack() {
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = false)
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
        // ←/→ 只移动焦点，不切歌。
        press(Key.DirectionRight)
        assertNull("左右键只移动焦点，不应切歌", selectedIndex)
        // OK 确认别的歌：切歌并直接回播放页。
        press(Key.DirectionCenter)
        advance(800)
        assertEquals("OK 应回调选中的索引", 1, selectedIndex)
        // 退出后播放页控制栏隐藏（不会出现「关闭译文」）、焦点落根节点（44.66 口径 D）。
        node("关闭译文").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertDoesNotExist()
        rule.onNodeWithTag("player-root").assertIsFocused()
    }

    @Test
    fun coverRowOkOnCurrentTrackClosesQueueWithoutSelecting() {
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = false)
        press(Key.DirectionCenter)
        advance(800)
        assertNull("当前曲按 OK 应只关闭列表，不切歌", selectedIndex)
        node("关闭译文").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertDoesNotExist()
        rule.onNodeWithTag("player-root").assertIsFocused()
    }

    @Test
    fun queuePageOkSwitchDoesNotRevealChromeOnTransientPause() {
        // 44.66 补充：队列页 OK 切歌会 seekTo 新曲并重新缓冲，isPlaying 瞬时 false。
        // 这段缓冲暂停不能触发暂停常显，把刚随封面落位隐藏的播放页控制栏重新拉出。
        setPlayer(
            isPlaying = true,
            queueInitiallyVisible = true,
            chromeInitiallyVisible = false,
            afterSelect = { playing.value = false },
        )
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
        // 浏览到第 2 张，再按 OK 确认切歌（回调里模拟缓冲瞬时暂停）。
        press(Key.DirectionRight)
        press(Key.DirectionCenter)
        advance(600)
        assertEquals("OK 应回调选中的索引", 1, selectedIndex)
        // 缓冲暂停期间：控制栏保持隐藏。
        node("随机播放").assertDoesNotExist()
        node("关闭译文").assertDoesNotExist()

        // 缓冲结束恢复播放：抑制窗口结束，控制栏仍不出现。
        rule.runOnUiThread { playing.value = true }
        advance(400)
        node("随机播放").assertDoesNotExist()
        node("关闭译文").assertDoesNotExist()

        // 之后真正暂停：暂停常显恢复，控制栏重新出现。
        rule.runOnUiThread { playing.value = false }
        advance(400)
        node("关闭译文").assertExists()
        node("播放队列").assertIsDisplayed()
    }

    @Test
    fun queueTabClickExitsQueuePage() {
        setPlayer(queueInitiallyVisible = true)
        node("播放队列").performClick()
        advance(800)
        node("关闭译文").assertExists()
        node("隐藏歌词").assertIsEnabled()
        rule.onNodeWithTag("playerCoverRow").assertDoesNotExist()
    }

    @Test
    fun queuePageAutoHidesControlsWhilePlayingAndReturnsFocusToCover() {
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = true)
        advance(500)
        node("随机播放").assertIsDisplayed()
        // 播放中 5 秒无操作 → 控制栏收起，焦点回当前曲封面。
        advance(6_000)
        advance(500)
        node("随机播放").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()
    }

    @Test
    fun queuePageAutoHideKeepsLastBrowsedCard() {
        // 隐藏态先浏览到第 2 张（index 1），再 ↓ 唤出控制栏；5 秒自动收起后应保留这张，不重置回当前曲（index 0）。
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = false)
        press(Key.DirectionRight)
        assertNull("左右键只移动焦点，不应切歌", selectedIndex)
        advance(600)
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()

        press(Key.DirectionDown)
        advance(400)
        node("随机播放").assertIsDisplayed()

        advance(6_000)
        advance(500)
        // 自动收起：控制栏消失、焦点回封面卡片；浏览位置仍是 index 1。
        node("随机播放").assertDoesNotExist()
        rule.onNodeWithTag("playerCoverRow").assertIsFocused()

        // OK 选中的应是上次浏览的第 2 张（index 1）；若收起时被重置回当前曲 0，这里就会只关列表（selectedIndex=null）。
        press(Key.DirectionCenter)
        advance(800)
        assertEquals("自动收起后应保留最后浏览位置", 1, selectedIndex)
        rule.onNodeWithTag("player-root").assertIsFocused()
    }

    @Test
    fun queuePageControlsStayVisibleWhilePaused() {
        setPlayer(isPlaying = false, queueInitiallyVisible = true, chromeInitiallyVisible = true)
        advance(10_000)
        node("随机播放").assertIsDisplayed()
        node("播放队列").assertIsSelected()
    }
}
