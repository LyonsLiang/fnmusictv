package cn.fnnas.fnmusictv

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.player.PlayerCoverFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 队列封面流：左右翻页时目标封面只能从一侧单调靠近中心，不能越过中线再弹回来。
 *
 * 回归的是 ui77/78 聚焦封面放大后出现的回弹（历史：焦点槽宽若跟着 spring 动画，
 * `animateScrollToItem` 会按旧槽宽算目标距离，到位后再 snap 到新槽宽对应的位置，
 * 目标项 offset 会先越过中心再回到 0）。现在所有槽宽固定 540，视觉缩放 / 平移由全局
 * 焦点进度派生；这里继续逐帧记录目标项 offset，守住「只从一侧单调靠近中心」。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerQueueFlowTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun scrollingRightThenLeftDoesNotOvershootCenter() {
        val queue = MockData.tracks
        val browseIndex = mutableIntStateOf(0)
        val listState = LazyListState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Box(Modifier.size(1920.dp, 1080.dp)) {
                PlayerCoverFlow(
                    queue = queue,
                    browseIndex = browseIndex.intValue,
                    currentIndex = 0,
                    isPlaying = false,
                    queueTitle = "为你精选",
                    slideOrigin = null,
                    enterProgress = { 1f },
                    otherCoversProgress = { 1f },
                    otherCoversSettled = true,
                    labelProgress = { 1f },
                    labelSettled = true,
                    focusRequester = remember { FocusRequester() },
                    requestFocusOnBrowse = false,
                    snapScroll = false,
                    onMove = {},
                    onConfirm = {},
                    onBack = {},
                    testListState = listState,
                )
            }
        }
        settleFrames(30)

        // 向右两下：目标从右侧过来，只能从正 offset 单调到 0，绝不能变成负值（越过中心再回弹）。
        moveAndCheck(newIndex = 1, direction = 1, listState = listState, browseIndex = browseIndex)
        moveAndCheck(newIndex = 2, direction = 1, listState = listState, browseIndex = browseIndex)
        // 向左两下：目标从左侧过来，只能从负 offset 单调到 0，不能越过中心到正侧。
        moveAndCheck(newIndex = 1, direction = -1, listState = listState, browseIndex = browseIndex)
        moveAndCheck(newIndex = 0, direction = -1, listState = listState, browseIndex = browseIndex)
    }

    private fun moveAndCheck(
        newIndex: Int,
        direction: Int,
        listState: LazyListState,
        browseIndex: androidx.compose.runtime.MutableIntState,
    ) {
        rule.runOnUiThread { browseIndex.intValue = newIndex }
        val offsets = mutableListOf<Int>()
        // 总时长约 900ms，足够任何 spring 动画停稳；逐帧采样目标项相对居中位置的 offset（居中 = 0）。
        repeat(60) {
            rule.mainClock.advanceTimeBy(16)
            rule.waitForIdle()
            listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == newIndex }
                ?.let { offsets.add(it.offset) }
        }
        assertTrue("目标项 $newIndex 应在采样帧内可见", offsets.isNotEmpty())
        assertEquals("目标项 $newIndex 最终必须精确居中", 0, offsets.last())
        if (direction > 0) {
            assertTrue(
                "向右翻到 $newIndex 时越过中心再回弹：min offset=${offsets.minOrNull()}，轨迹=$offsets",
                offsets.minOrNull()!! >= -1,
            )
        } else {
            assertTrue(
                "向左翻到 $newIndex 时越过中心再回弹：max offset=${offsets.maxOrNull()}，轨迹=$offsets",
                offsets.maxOrNull()!! <= 1,
            )
        }
    }

    private fun settleFrames(frames: Int) {
        repeat(frames) {
            rule.mainClock.advanceTimeBy(16)
            rule.waitForIdle()
        }
    }
}
