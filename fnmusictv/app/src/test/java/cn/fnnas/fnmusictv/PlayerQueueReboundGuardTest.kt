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
 * 队列封面流切歌「首帧反向」严格回归——按键驱动（真机遥控路径）。
 *
 * ## 背景
 * `PlayerQueueFlowTest` 只看目标项 raw offset 是否越过中线，覆盖不到本回归；ui79 之后用户仍反馈
 * 「向左切先轻微回弹、连按更明显」。根因是聚焦槽宽会随焦点变化（588px ↔ 540px，差 48px）：
 * 左切时旧焦点（在目标右侧）正好是 LazyList 的滚动锚点，新聚焦槽变宽会把旧焦点顶右，列表为保持
 * 旧焦点位置不动会自动把 scroll 加 48，于是目标与旧焦点整体向左退 24px（目标中心 -580 → -604），
 * 再被滚动动画拉回——观感就是先反向再回弹。
 *
 * 生产代码在 `PlayerCoverFlow` 的 SideEffect 里、布局测量前把滚动锚点改到新目标、保持物理 scroll
 * 不变（见 `PlayerQueueFlow.kt` 的 `reanchorBeforeFocusChange`，即 B 方案：左切时目标/旧焦点各
 * 沿行进方向前移 24px，**外围可见项完全不动**；右切保持旧逻辑，同样是目标/旧焦点前移 24px）。
 * 本测试用 `performKeyInput → onPreviewKeyEvent → onMove → browseIndex → SideEffect` 走**真按键**
 * 路径，与真机遥控一致（`PlayerQueueReboundProbeTest` 里的诊断用例是直接改 browseIndex，只走
 * SideEffect 兜底，不覆盖按键时序）。
 *
 * ## 断言（每步都查）
 * 1. 重排后首帧旧焦点/目标都只能沿行进方向前移（不反向）；旧焦点原本居中时前移量 ≤ 24px
 *    （B 方案实测 +24；A 方案为 0；旧实现左切为 -24 反向）。
 * 2. 旧焦点原本居中时，除旧焦点/新目标外的**外围可见项**在重排首帧不得移动（|Δ| ≤ 1px）。
 *    这是 A 方案（中心不动、scroll ±24，外围反向 24px）与 B 方案的分界。
 * 3. 目标从按下前到停稳单调接近中心，且不越过中线（左切 dC 不出现正、右切不出现负）。
 * 4. 连按的中间步在按键间隔内必须真的向中心推进（≥ 1px）——若新动画被取消协程误取消，会停在非 0。
 * 5. 最后一步必须停稳在 raw offset 精确 0、中心 dC=0，且离中线最近的就是目标项。
 *
 * 用例：慢速 ←/→ 单步、←/→ 80ms 连按（20 项中队）、队尾 9→4（首帧受 end-padding 钳制）、
 * 连按到 0、以及按键落在旧动画收尾附近（320ms）的连按。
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

    /** 队尾向左连按 5 次（80ms）：9 → 4。队尾首帧受 end-padding 钳制，旧焦点会正向补偿 24px。 */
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

            // 重排后首帧 = 目标槽宽或旧焦点槽宽相对按下前发生变化的那一帧（按下后第 0 帧仍是旧布局）。
            val postIndex = frames.indexOfFirst { f ->
                val targetSizeBefore = pre.sizeOf(to)
                val oldSizeBefore = pre.sizeOf(from)
                val targetSize = f.sizeOf(to)
                val oldSize = f.sizeOf(from)
                (targetSizeBefore != null && targetSize != null && targetSize != targetSizeBefore) ||
                    (oldSizeBefore != null && oldSize != null && oldSize != oldSizeBefore)
            }
            assertTrue("$label 没找到焦点槽宽重排后的首帧（按键可能没触发重排）", postIndex >= 0)
            val post = frames[postIndex]

            val preOld = pre.centerDelta(from)
            val postOld = post.centerDelta(from)
            assertTrue("$label 旧焦点 $from 在重排前后应可见：pre=$preOld post=$postOld", preOld != null && postOld != null)

            // 1) 旧焦点首帧不得反向。
            if (direction < 0) {
                assertTrue("$label 首帧旧焦点反向（应向右/增大）：pre=$preOld post=$postOld", postOld!! >= preOld!! - 1f)
            } else {
                assertTrue("$label 首帧旧焦点反向（应向左/减小）：pre=$preOld post=$postOld", postOld!! <= preOld!! + 1f)
            }

            // 2) 旧焦点原本居中（上一步已停稳）时：旧焦点只能沿行进方向前移 ≤24px；
            //    外围可见项必须原地不动（B 方案；A 方案会让外围反向 24px）。
            val oldAtRest = abs(preOld!!) <= 1f
            if (oldAtRest) {
                val oldForward = if (direction < 0) postOld!! - preOld!! else preOld!! - postOld!!
                assertTrue(
                    "$label 旧焦点中心应沿行进方向前移 ≤24px（B 方案 +24；A 方案 0；旧实现左切 -24 反向）：$preOld→$postOld",
                    oldForward >= -1f && oldForward <= 25f,
                )
                for (index in pre.visible.keys) {
                    if (index == from || index == to) continue
                    val before = pre.centerDelta(index) ?: continue
                    val after = post.centerDelta(index) ?: continue
                    assertTrue(
                        "$label 外围可见项 $index 不应随焦点切换移动（B 方案外围不动；A 方案反向 24px）：$before→$after",
                        abs(after - before) <= 1f,
                    )
                }
            }

            // 3) 目标首帧不得向外反向；原本在停稳状态时只允许沿行进方向前移 ≤24px。
            val preTarget = pre.centerDelta(to)
            val postTarget = post.centerDelta(to)
            assertTrue("$label 重排后目标 $to 应可见", postTarget != null)
            if (preTarget != null) {
                if (direction < 0) {
                    assertTrue("$label 目标向外反向（应向右/增大）：pre=$preTarget post=$postTarget", postTarget!! >= preTarget - 1f)
                } else {
                    assertTrue("$label 目标向外反向（应向左/减小）：pre=$preTarget post=$postTarget", postTarget!! <= preTarget + 1f)
                }
                if (oldAtRest) {
                    val targetForward = if (direction < 0) postTarget!! - preTarget else preTarget - postTarget!!
                    assertTrue(
                        "$label 目标首帧应沿行进方向前移 ≤24px（B 方案 -580→-556）：pre=$preTarget post=$postTarget",
                        targetForward >= -1f && targetForward <= 25f,
                    )
                }
            }

            // 4) 目标从按下前到本步最后一帧单调接近中心，且不越过中线。
            val seq = mutableListOf<Float>()
            if (preTarget != null) seq.add(preTarget)
            for (f in frames.drop(postIndex)) f.centerDelta(to)?.let { seq.add(it) }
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

            // 5) 停住 / 精确落点 / 没有停在中途不动。
            val last = frames.last()
            if (settle) {
                assertEquals("$label 停稳后目标 $to raw offset 应精确为 0", 0, last.rawOf(to))
                val dC = last.centerDelta(to)
                assertTrue("$label 停稳后目标 $to 应精确居中：dC=$dC", dC != null && abs(dC) <= 0.01f)
            } else {
                val lastDc = last.centerDelta(to)
                assertTrue("$label 连按间隔末帧目标 $to 应仍可见（疑似被甩出视口）", lastDc != null)
                // 新动画若被 requestScrollToItem 的取消协程误取消，目标会停在 postTarget 不动。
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
