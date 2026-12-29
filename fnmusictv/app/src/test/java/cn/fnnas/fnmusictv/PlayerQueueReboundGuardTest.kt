package cn.fnnas.fnmusictv

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.data.Track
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
import kotlin.math.abs

/**
 * 队列封面流切歌「不回弹 / 不跳变」严格回归——按键驱动（真机遥控路径）。
 *
 * ## 背景（2026-12-26 几何模型）
 * ui79/ui80 曾用「焦点槽宽 588 ↔ 540」表达 1.09× 放大：槽宽一变，LazyList 的锚点补偿会让目标 / 旧焦点
 * 在首帧先跳 24px（左切甚至先反向回弹）；同时槽宽先到位、视觉缩放后到位的过渡帧里，旧聚焦封面会盖到
 * 相邻封面约 8px。现在槽宽统一固定 540、间距固定 16，聚焦放大与左右让位由**同一个全局焦点进度**
 * 统一派生（平移 + 绘制缩放），LazyList 的滚动目标不再随焦点变化，也不再需要重锚。
 *
 * 本测试用 `performKeyInput → onPreviewKeyEvent → onMove → browseIndex` 走**真按键**路径，
 * 与真机遥控一致（直接改 browseIndex 的诊断用例只覆盖兜底路径，不覆盖按键时序）。
 *
 * ## 断言（每步都查）
 * 1. 所有可见项的槽宽恒为 540（布局不随焦点重排；视觉放大只做绘制缩放 + 平移）。
 * 2. 按键后首帧，旧焦点与所有原有可见项都不得向行进反方向移动（不出现先跳 / 回弹）。
 * 3. 目标从按下前到停稳单调接近中心，且不越过中线（左切 dC 不出现正、右切不出现负）。
 * 4. 连按的中间步在按键间隔内必须真的向中心推进（≥ 1px）——若新动画被取消协程误取消，会停在非 0。
 * 5. 最后一步必须停稳在 raw offset 精确 0、中心 dC=0，且离中线最近的就是目标项。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerQueueReboundGuardTest {

    @get:Rule
    val rule = createComposeRule()

    /** 慢速单步：→ 4→5、← 5→4、← 4→3、→ 3→4，每步等停稳（旧焦点在中心，首帧不得跳）。 */
    @Test
    fun slowSingleStepsRightAndLeft() {
        runScenario(queue = MockData.tracks, start = 4) {
            pressAndSettle(Key.DirectionRight) // 4 → 5
            pressAndSettle(Key.DirectionLeft)  // 5 → 4
            pressAndSettle(Key.DirectionLeft)  // 4 → 3
            pressAndSettle(Key.DirectionRight) // 3 → 4
        }
    }

    /** 20 项队列中段，← 连按 5 次（80ms）：15 → 10。 */
    @Test
    fun rapidLeft80msMidQueue() {
        runScenario(queue = longQueue(), start = 15) {
            pressRapid(Key.DirectionLeft, times = 5, intervalMs = 80)
        }
    }

    /** 20 项队列中段，→ 连按 5 次（80ms）：10 → 15。 */
    @Test
    fun rapidRight80msMidQueue() {
        runScenario(queue = longQueue(), start = 10) {
            pressRapid(Key.DirectionRight, times = 5, intervalMs = 80)
        }
    }

    /** 队尾向左连按 5 次（80ms）：9 → 4。队尾首帧受 end-padding 钳制，目标停在边界。 */
    @Test
    fun rapidLeft80msFromQueueEnd() {
        runScenario(queue = MockData.tracks, start = 9) {
            pressRapid(Key.DirectionLeft, times = 5, intervalMs = 80)
        }
    }

    /** 向左连按到队首（80ms）：4 → 0，验证目标 0 的边界与最终精确居中。 */
    @Test
    fun rapidLeft80msToQueueStart() {
        runScenario(queue = MockData.tracks, start = 4) {
            pressRapid(Key.DirectionLeft, times = 4, intervalMs = 80)
        }
    }

    /** 按键落在旧动画收尾附近：20 项中段 ← 连按 5 次（320ms），查旧动画末尾 snap、锚点是否打架。 */
    @Test
    fun rapidLeft320msMidQueue() {
        runScenario(queue = longQueue(), start = 15) {
            pressRapid(Key.DirectionLeft, times = 5, intervalMs = 320)
        }
    }

    // ---------------------------------------------------------------------------------------------
    // 测试夹具
    // ---------------------------------------------------------------------------------------------

    private fun longQueue(): List<Track> = MockData.tracks + MockData.tracks

    private fun runScenario(queue: List<Track>, start: Int, block: Session.() -> Unit) {
        val session = Session(queue, start)
        session.mount()
        session.settleInitial()
        session.block()
        session.verify()
    }

    /** 一帧的可见项布局快照：index → (raw offset, size) + 视口中心（raw 294）。 */
    private data class Snapshot(
        val visible: Map<Int, Pair<Int, Int>>,
        val viewportCenter: Float,
    ) {
        fun rawOf(index: Int): Int? = visible[index]?.first
        fun sizeOf(index: Int): Int? = visible[index]?.second
        fun centerDelta(index: Int): Float? =
            visible[index]?.let { (offset, size) -> offset + size / 2f - viewportCenter }

        /** 可见项布局指纹（用来判断停稳）。 */
        fun layoutKey(): String =
            visible.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value.first}:${it.value.second}" }

        fun nearestIndex(): Int? =
            visible.keys.minByOrNull { abs(centerDelta(it) ?: Float.MAX_VALUE) }
    }

    private data class Step(
        val from: Int,
        val to: Int,
        val direction: Int,
        val settle: Boolean,
        val intervalMs: Int,
        val pre: Snapshot,
        val frames: List<Snapshot>,
    )

    private inner class Session(val queue: List<Track>, val start: Int) {
        val browseIndex = mutableIntStateOf(start)
        val listState = LazyListState(
            firstVisibleItemIndex = start.coerceIn(queue.indices),
            firstVisibleItemScrollOffset = 0,
        )
        val rowFocusRequester = FocusRequester()

        val steps = mutableListOf<Step>()
        var target: Int = start
        var lastFrame: Snapshot? = null

        fun mount() {
            rule.mainClock.autoAdvance = false
            rule.setContent {
                Box(Modifier.size(1920.dp, 1080.dp)) {
                    PlayerCoverFlow(
                        queue = queue,
                        browseIndex = browseIndex.intValue,
                        currentIndex = 0,
                        isPlaying = false,
                        queueTitle = "回归",
                        slideOrigin = null,
                        enterProgress = { 1f },
                        otherCoversProgress = { 1f },
                        otherCoversSettled = true,
                        labelProgress = { 1f },
                        labelSettled = true,
                        focusRequester = rowFocusRequester,
                        // 真机打开封面流时焦点在 LazyRow 上；effect 结束也会把焦点交回这一行。
                        requestFocusOnBrowse = true,
                        snapScroll = false,
                        onMove = { delta ->
                            // 真机路径：方向键在 onPreviewKeyEvent 里回调 onMove，由外层更新 browseIndex。
                            browseIndex.intValue = (browseIndex.intValue + delta).coerceIn(queue.indices)
                        },
                        onConfirm = {},
                        onBack = {},
                        testListState = listState,
                    )
                }
            }
        }

        /** 初始居中 + 确认 LazyRow 持焦；之后才允许发方向键。 */
        fun settleInitial() {
            settleUntilStable()
            rule.runOnUiThread { runCatching { rowFocusRequester.requestFocus() } }
            repeat(4) { advanceFrame() }

            val frame = lastFrame!!
            val dC = frame.centerDelta(start)
            assertTrue("初始目标 $start 应可见", dC != null)
            assertEquals("初始目标 $start 应精确居中（raw offset）", 0, frame.rawOf(start))
            assertTrue("初始目标 $start 应精确居中（dC=$dC）", abs(dC!!) <= 0.01f)
        }

        /** 慢速单步：按一次方向键，等停稳，记录完整轨迹。 */
        fun pressAndSettle(key: Key) {
            val pre = lastFrame!!
            val from = target
            pressKey(key)
            val to = browseIndex.intValue
            val frames = settleUntilStable()
            record(from, to, settle = true, intervalMs = 0, pre = pre, frames = frames)
        }

        /**
         * 快速连按：每次按键后只推进约 [intervalMs]（最后一次等停稳）。
         * 中间步用来抓「动画被取消后停在非 0」与「首帧反向」。
         */
        fun pressRapid(key: Key, times: Int, intervalMs: Int) {
            require(times >= 2) { "连按至少 2 次" }
            val intervalFrames = (intervalMs / FRAME_MS).toInt().coerceAtLeast(1)
            repeat(times) { i ->
                val pre = lastFrame!!
                val from = target
                pressKey(key)
                val to = browseIndex.intValue
                val isLast = i == times - 1
                val frames = mutableListOf<Snapshot>()
                if (isLast) {
                    frames.addAll(settleUntilStable())
                } else {
                    repeat(intervalFrames) { frames.add(advanceFrame()) }
                }
                record(from, to, settle = isLast, intervalMs = if (isLast) 0 else intervalMs, pre = pre, frames = frames)
            }
        }

        private fun record(from: Int, to: Int, settle: Boolean, intervalMs: Int, pre: Snapshot, frames: List<Snapshot>) {
            assertTrue("按键未生效：browseIndex 仍为 ${browseIndex.intValue}（期望 $to）", to != from)
            val direction = if (to > from) 1 else -1
            assertEquals("方向键应只移动一项：$from→$to", from + direction, to)
            steps.add(Step(from, to, direction, settle, intervalMs, pre, frames))
            target = to
            lastFrame = frames.last()
        }

        /** 发一次真按键。durationMillis=0：默认 50ms 会让 pressKey 推进测试时钟，吞掉按下后的前几帧。 */
        private fun pressKey(key: Key) {
            rule.onRoot().performKeyInput { pressKey(key, 0L) }
        }

        private fun advanceFrame(): Snapshot {
            rule.mainClock.advanceTimeBy(FRAME_MS)
            rule.waitForIdle()
            val info = listState.layoutInfo
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
            val frame = Snapshot(
                visible = info.visibleItemsInfo.associate { it.index to (it.offset to it.size) },
                viewportCenter = viewportCenter,
            )
            lastFrame = frame
            return frame
        }

        /** 推进到停稳：目标可见，且可见项布局连续 14 帧不变（覆盖动画收尾 + 末尾 snap）。 */
        private fun settleUntilStable(): List<Snapshot> {
            val out = mutableListOf<Snapshot>()
            var lastKey: String? = null
            var stable = 0
            var guard = 0
            while (guard++ < 300) {
                val frame = advanceFrame()
                out.add(frame)
                val key = frame.layoutKey()
                if (frame.centerDelta(target) != null && key == lastKey) stable++ else stable = 0
                lastKey = key
                if (stable >= 14) break
            }
            return out
        }

        // -----------------------------------------------------------------------------------------
        // 断言
        // -----------------------------------------------------------------------------------------

        fun verify() {
            assertTrue("没有记录到按键步骤", steps.isNotEmpty())
            var expected = start
            for (step in steps) {
                assertEquals("步骤顺序异常：期望从 $expected 出发", expected, step.from)
                expected = step.to
                step.verify()
            }
            assertEquals("最终 browseIndex 应为 $expected", expected, browseIndex.intValue)

            // 最后一步必须精确停在目标中心（raw offset 0 / dC 0），且最近中线的就是目标。
            val last = lastFrame!!
            assertEquals("最终目标 $expected 的 raw offset 必须精确为 0", 0, last.rawOf(expected))
            val finalDc = last.centerDelta(expected)
            assertTrue("最终目标 $expected 应可见", finalDc != null)
            assertTrue("最终目标 $expected 中心应精确居中：dC=$finalDc", abs(finalDc!!) <= 0.01f)
            assertEquals("停稳后离中线最近的项应为目标 $expected", expected, last.nearestIndex())
        }

        private fun Step.verify() {
            val label = "步骤 ${from}→${to}（${if (direction < 0) "左切" else "右切"}）"
            assertTrue("$label 没有任何采样帧", frames.isNotEmpty())

            // 1) 槽宽必须全程固定 540：焦点切换不再改布局宽度，LazyRow 也就不会出现锚点补偿式跳变。
            for (frame in listOf(pre) + frames) {
                for ((index, value) in frame.visible) {
                    assertEquals("$label 可见项 $index 的槽宽应恒为 540", 540, value.second)
                }
            }

            val post = frames.first()
            // 2) 首帧所有原有可见项都不得向行进反方向移动（直接改布局宽度会先跳 24px）。
            for (index in pre.visible.keys) {
                val before = pre.centerDelta(index) ?: continue
                val after = post.centerDelta(index) ?: continue
                val forward = if (direction < 0) after - before else before - after
                assertTrue(
                    "$label 首帧可见项 $index 向反方向移动（应沿行进方向）：before=$before after=$after",
                    forward >= -1f,
                )
            }

            val preTarget = pre.centerDelta(to)
            val postTarget = post.centerDelta(to)
            assertTrue("$label 按键后目标 $to 应可见：pre=$preTarget post=$postTarget", postTarget != null)
            if (preTarget != null) {
                if (direction < 0) {
                    assertTrue("$label 目标向外反向（应向右/增大）：pre=$preTarget post=$postTarget", postTarget!! >= preTarget - 1f)
                } else {
                    assertTrue("$label 目标向外反向（应向左/减小）：pre=$preTarget post=$postTarget", postTarget!! <= preTarget + 1f)
                }
            }

            // 3) 目标从按下前到本步最后一帧单调接近中心，且不越过中线。
            val seq = mutableListOf<Float>()
            if (preTarget != null) seq.add(preTarget)
            for (frame in frames) frame.centerDelta(to)?.let { seq.add(it) }
            assertTrue("$label 目标可见帧不足：$seq", seq.size >= 2)
            if (direction < 0) {
                for (i in 1 until seq.size) {
                    assertTrue("$label 目标非单调（左切应递增）：$seq", seq[i] >= seq[i - 1] - 1f)
                }
                assertTrue("$label 目标越过中线（左切 max 应 ≤1）：$seq", seq.maxOrNull()!! <= 1f)
            } else {
                for (i in 1 until seq.size) {
                    assertTrue("$label 目标非单调（右切应递减）：$seq", seq[i] <= seq[i - 1] + 1f)
                }
                assertTrue("$label 目标越过中线（右切 min 应 ≥-1）：$seq", seq.minOrNull()!! >= -1f)
            }

            // 4) 停住 / 精确落点 / 连按时确实在推进。
            val last = frames.last()
            if (settle) {
                assertEquals("$label 停稳后目标 $to raw offset 应精确为 0", 0, last.rawOf(to))
                val dC = last.centerDelta(to)
                assertTrue("$label 停稳后目标 $to 应精确居中：dC=$dC", dC != null && abs(dC) <= 0.01f)
            } else {
                val lastDc = last.centerDelta(to)
                assertTrue("$label 连按间隔末帧目标 $to 应仍可见（疑似被甩出视口）", lastDc != null)
                val movedForward = if (direction < 0) lastDc!! - postTarget!! else postTarget!! - lastDc!!
                assertTrue(
                    "$label 按键后目标停在 $postTarget 没向中心推进（疑似 cancel 竞态）：末帧=$lastDc 轨迹=$seq",
                    movedForward >= 1f,
                )
            }
        }
    }

    private companion object {
        private const val FRAME_MS = 16L
    }
}
