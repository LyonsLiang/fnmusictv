package cn.fnnas.fnmusictv.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import android.os.SystemClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs

/** 位置快照与真实播放位置相差超过这个值，就认为发生了 seek / 卡顿，重建锚点。 */
private const val REANCHOR_THRESHOLD_MS = 700L

/** 逐帧插值的刷新间隔（约 60Hz）。 */
private const val FRAME_INTERVAL_MS = 16L

/**
 * 把「每秒几次的播放位置快照」变成**逐帧连续**的位置取值函数。
 *
 * 为什么不是直接传 Long：
 *  - 传值的话，位置每变一次（本项目 250ms）就会让播放页重组一次；
 *  - 而消费方（进度条绘制、歌词摆放）真正需要的是每一帧的连续值。
 *
 * 所以这里返回一个 `() -> Long`，并且只在**绘制 / 摆放相**里被调用（`Canvas` /
 * `Modifier.offset { }`），State 的失效范围就停在那一相，不会波及重组。
 *
 * 外推规则见 [PlayerMath.interpolatePosition]：以最新快照为锚点按真实经过时间线性前进；
 * 快照与预期差超过 [REANCHOR_THRESHOLD_MS] 时重置锚点（seek、缓冲、切曲）。
 */
@Composable
fun rememberSmoothPosition(
    position: () -> Long,
    durationMs: Long,
    isPlaying: Boolean,
    identity: Any?,
): () -> Long {
    val interpolated = remember(identity) { mutableLongStateOf(0L) }
    val latestPosition: State<() -> Long> = rememberUpdatedState(position)
    val playing: State<Boolean> = rememberUpdatedState(isPlaying)

    LaunchedEffect(identity, durationMs) {
        var anchorPosition = latestPosition.value()
        var anchorAt = SystemClock.uptimeMillis()
        interpolated.longValue = anchorPosition
        while (isActive) {
            if (playing.value) {
                val now = SystemClock.uptimeMillis()
                val observed = latestPosition.value()
                val expected = anchorPosition + (now - anchorAt)
                if (abs(observed - expected) > REANCHOR_THRESHOLD_MS) {
                    anchorPosition = observed
                    anchorAt = now
                }
                interpolated.longValue =
                    PlayerMath.interpolatePosition(anchorPosition, anchorAt, now, durationMs, playing = true)
                // 用 16ms 定时而不是 withFrameNanos：Robolectric 的帧回调是零延迟任务，
                // 逐帧循环会把单元测试的主循环灌满（渲染截图测试会直接卡死）；
                // 16ms 在真机上同样是每帧一次更新，绘制仍走正常的帧节奏。
                delay(FRAME_INTERVAL_MS)
            } else {
                // 暂停时以快照为准（拖动后立刻对齐），低频轮询即可。
                interpolated.longValue = latestPosition.value()
                delay(200)
            }
        }
    }

    return remember(identity) {
        { if (playing.value) interpolated.longValue else latestPosition.value() }
    }
}
