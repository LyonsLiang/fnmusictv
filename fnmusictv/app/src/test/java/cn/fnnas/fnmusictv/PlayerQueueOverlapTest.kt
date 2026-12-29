package cn.fnnas.fnmusictv

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.player.PlayerCoverFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * 队列封面流几何回归：过渡帧不得重叠，焦点封面必须视觉居中，归位必须瞬时到位。
 *
 * 做法：把封面流真实渲染到白底上（MockData 封面为 null → 统一深色占位块），
 * 逐帧扫描 y=260 这一条横线（封面区域、避开文字）：每个非白像素连续段是一张封面，
 * 段宽大于单张封面最大宽度（588.6 + 抗锯齿余量）说明两张封面粘在了一起；
 * 相邻段的白色间隙应保持在约 15–16px。
 *
 * 旧实现「槽宽按最终焦点态立即到位、视觉缩放走 spring」时：焦点切换的过渡帧里，
 * 旧聚焦封面仍按 1.09×（588px）绘制，但槽宽已经缩到 540px，会压到**反行进方向**的
 * 相邻封面上；这一扫描会看到两个封面合并成一段（宽度 > 1000px），从而回归失败。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerQueueOverlapTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun focusSwitchNeverOverlapsCovers() {
        val browse = mutableIntStateOf(4)
        val snap = mutableIntStateOf(0)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Box(Modifier.fillMaxSize().background(Color.White)) {
                PlayerCoverFlow(
                    queue = MockData.tracks,
                    browseIndex = browse.intValue,
                    currentIndex = 0,
                    isPlaying = false,
                    queueTitle = "回弹回归",
                    slideOrigin = null,
                    enterProgress = { 1f },
                    otherCoversProgress = { 1f },
                    otherCoversSettled = true,
                    labelProgress = { 1f },
                    labelSettled = true,
                    focusRequester = FocusRequester(),
                    requestFocusOnBrowse = false,
                    snapScroll = snap.intValue != 0,
                    onMove = {},
                    onConfirm = {},
                    onBack = {},
                )
            }
        }

        val decor: View = rule.activity.window.decorView
        fun advanceFrame() {
            rule.mainClock.advanceTimeBy(16)
            rule.waitForIdle()
        }
        fun settle(frames: Int) = repeat(frames) { advanceFrame() }

        /** 扫描 y=260 的封面连续段；同时断言单张宽度与非重叠间隙。 */
        fun scanRuns(label: String, settled: Boolean = false): List<IntRange> {
            decor.measure(
                View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            )
            decor.layout(0, 0, 1920, 1080)
            val bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
            decor.draw(Canvas(bitmap))

            // y=260：在大封面内（聚焦封面顶约 153，非聚焦 177），远高于下方标签。
            val y = 260
            val runs = mutableListOf<IntRange>()
            var start = -1
            for (x in 0 until 1920) {
                val covered = bitmap.getPixel(x, y) != 0xFFFFFFFF.toInt()
                if (covered && start < 0) start = x
                if (!covered && start >= 0) {
                    runs += start until x
                    start = -1
                }
            }
            if (start >= 0) runs += start until 1920

            assertTrue("$label：应至少看到 3 张封面，实际 ${runs.size} 段", runs.size >= 3)
            for (run in runs) {
                val width = run.last - run.first + 1
                assertTrue("$label：单段宽 $width，超过单张封面上限（疑似两张封面重叠合并）：$runs", width <= 610)
            }
            for (i in 1 until runs.size) {
                val gap = runs[i].first - runs[i - 1].last - 1
                // 停稳后应约 15–16px；连按打断 spring 时允许间距略大，但绝不能重叠或贴身。
                val range = if (settled) 12..20 else 10..40
                assertTrue("$label：相邻封面间隙 $gap，不在 $range（疑似重叠）：$runs", gap in range)
            }
            return runs
        }

        fun assertFocusCentered(label: String, runs: List<IntRange>) {
            val run = runs.firstOrNull { it.first <= 960 && it.last >= 960 }
            val center = run?.let { (it.first + it.last) / 2f } ?: -1f
            assertTrue(
                "$label：焦点封面视觉中心应精确在 960（实际 $center，runs=$runs），不能还在做平移动画",
                abs(center - 960f) <= 2f,
            )
        }

        settle(80)
        assertFocusCentered("初始居中", scanRuns("初始居中", settled = true))

        // 连续左右切：每一步覆盖按下瞬间、缩放/平移动画中段、停稳。
        for (target in listOf(5, 6, 5, 4, 3, 4)) {
            rule.runOnUiThread { browse.intValue = target }
            repeat(50) { frame ->
                advanceFrame()
                scanRuns("转到 $target 第 $frame 帧")
            }
            assertFocusCentered("转到 $target 停稳", scanRuns("转到 $target 停稳", settled = true))
        }
        // 反向快速：隔 3 帧就换目标，覆盖动画被打断的过渡。
        rule.runOnUiThread { browse.intValue = 5 }
        repeat(3) { frame ->
            advanceFrame()
            scanRuns("快速反向 1-$frame")
        }
        rule.runOnUiThread { browse.intValue = 4 }
        repeat(3) { frame ->
            advanceFrame()
            scanRuns("快速反向 2-$frame")
        }
        rule.runOnUiThread { browse.intValue = 3 }
        repeat(50) { frame ->
            advanceFrame()
            scanRuns("快速反向 停稳-$frame")
        }
        assertFocusCentered("快速反向 停稳", scanRuns("快速反向 停稳", settled = true))

        // 32ms 连按（每步 2 帧）：向右 5 步再向左 5 步，专门覆盖两套 spring 被连续改目标时的过渡帧。
        for (direction in listOf(1, -1)) {
            repeat(5) { step ->
                rule.runOnUiThread { browse.intValue = (browse.intValue + direction).coerceIn(MockData.tracks.indices) }
                repeat(2) { frame ->
                    advanceFrame()
                    scanRuns("连按 ${if (direction > 0) "右" else "左"} $step-$frame")
                }
            }
        }
        settle(50)
        assertFocusCentered("连按停稳", scanRuns("连按停稳", settled = true))

        // snapScroll 归位（返回键回当前曲）：瞬时居中，itemShift 也必须同帧到位，
        // 否则 raw offset 已居中，焦点封面视觉上仍偏 24px 再滑回来。
        rule.runOnUiThread {
            snap.intValue = 1
            browse.intValue = 2
        }
        advanceFrame()
        advanceFrame()
        assertFocusCentered("snap 归位", scanRuns("snap 归位", settled = true))
    }
}
