package cn.fnnas.fnmusictv.ui.components

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.awaitNextFrame
import kotlin.random.Random

/**
 * 「正在播放」的动态矩形波形框（2026-12-20 深夜用户要求）。
 *
 * 播放页歌名左侧（4 根竖条）与专辑详情页「当前播放曲目」序号位置（3 根竖条）共用的实现：
 *  - 每根竖条宽度一致、固定间隔，底边对齐；高度在 [minHeight]..[maxHeight] 之间只向上伸缩。
 *  - 播放时每根竖条各自随机目标，`minDurationMs..maxDurationMs` 平滑过渡，启动错峰 [startStaggerMs]。
 *  - 暂停 / 不播放时 160ms 收回 [minHeight] 并停住（即截图里的一排小方块）。
 *  - 不做任何拾音，只用随机数 + `SystemClock`。
 *  - 性能：状态只在 Canvas 的绘制阶段读取，不进入组合阶段（不触发重组）；不建离屏层。
 *  - **时间推进用 [awaitNextFrame]**：release 包跟 vsync（Choreographer 帧时钟）逐帧推进；
 *    debug / Robolectric 仍走 16ms 定时器，避免零延迟帧回调把单测主循环灌满
 *    （与 `SmoothPosition` 同一套机制）。
 *
 * @param playing 播放中为 true；false 时收回到 minHeight 静止。
 * @param color 竖条颜色（播放页用标题白；专辑当前播放行用 #9A9A9C）。
 * @param barCount 竖条数量（播放页 4、专辑行 3）。
 * @param barWidth 单根竖条宽度。
 * @param barGap 相邻竖条间隔。
 * @param minHeight 最小高度（静止态高度）。
 * @param maxHeight 最大高度（伸缩上限）。
 */
@Composable
fun PlayingWaveform(
    playing: Boolean,
    color: Color,
    barCount: Int,
    barWidth: Dp,
    barGap: Dp,
    minHeight: Dp,
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    minDurationMs: Int = 180,
    maxDurationMs: Int = 360,
    startStaggerMs: Int = 45,
) {
    val bars = remember(barCount) { List(barCount) { mutableFloatStateOf(0f) } }
    LaunchedEffect(playing, barCount) {
        if (!playing) {
            // 不播放：从当前高度平滑收回并停住。
            val from = FloatArray(barCount) { bars[it].floatValue }
            if (from.any { it > 0.001f }) {
                val start = SystemClock.uptimeMillis()
                while (true) {
                    val t = ((SystemClock.uptimeMillis() - start) / 160f).coerceIn(0f, 1f)
                    val eased = t * t * (3f - 2f * t)
                    for (i in 0 until barCount) {
                        bars[i].floatValue = from[i] * (1f - eased)
                    }
                    if (t >= 1f) break
                    awaitNextFrame()
                }
            }
            for (i in 0 until barCount) bars[i].floatValue = 0f
            return@LaunchedEffect
        }

        fun randomDuration(): Int = Random.nextInt(minDurationMs, maxDurationMs + 1)
        val now = SystemClock.uptimeMillis()
        val from = FloatArray(barCount) { bars[it].floatValue }
        val to = FloatArray(barCount) { Random.nextFloat() }
        val start = LongArray(barCount) { now + it * startStaggerMs.toLong() }
        val duration = IntArray(barCount) { randomDuration() }
        while (true) {
            val time = SystemClock.uptimeMillis()
            for (i in 0 until barCount) {
                val raw = ((time - start[i]) / duration[i].toFloat()).coerceIn(0f, 1f)
                val eased = raw * raw * (3f - 2f * raw)
                bars[i].floatValue = from[i] + (to[i] - from[i]) * eased
                if (raw >= 1f) {
                    from[i] = to[i]
                    to[i] = Random.nextFloat()
                    start[i] = time
                    duration[i] = randomDuration()
                }
            }
            awaitNextFrame()
        }
    }
    Canvas(
        modifier = modifier.size(
            width = barWidth * barCount + barGap * (barCount - 1),
            height = maxHeight,
        ),
    ) {
        val barWidthPx = barWidth.toPx()
        val gapPx = barGap.toPx()
        val minHeightPx = minHeight.toPx()
        val maxHeightPx = maxHeight.toPx()
        for (index in 0 until barCount) {
            val height = minHeightPx + (maxHeightPx - minHeightPx) * bars[index].floatValue
            drawRect(
                color = color,
                topLeft = Offset(index * (barWidthPx + gapPx), size.height - height),
                size = Size(barWidthPx, height),
            )
        }
    }
}
