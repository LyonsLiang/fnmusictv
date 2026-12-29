package cn.fnnas.fnmusictv.ui

import androidx.compose.runtime.withFrameNanos
import cn.fnnas.fnmusictv.BuildConfig
import kotlinx.coroutines.delay

/** debug / Robolectric 单测使用的兜底帧间隔；release 真机不读这个值。 */
private const val FRAME_FALLBACK_MS = 16L

/**
 * 等下一帧再继续。
 *
 * release 包跟随 Compose 帧时钟（Choreographer vsync）走，60Hz 屏就是每 16.7ms 一次，
 * 位置 / 波形更新不再由 16ms 定时器决定。
 * debug 包仍保留 16ms 定时器：Robolectric 的帧回调是零延迟任务，逐帧循环会把单测主循环
 * 灌满、截图测试直接卡死（见 `SmoothPosition` / `PlayingWaveform` 的历史注释）。
 *
 * 注意：2026-12-26 实测这台小米电视播放页只有约 52fps 的根因并不是 `delay(16)`，而是
 * 快应用服务框架残留的透明悬浮窗让 SurfaceFlinger 走 CLIENT（GPU）合成；停掉后官方
 * delay 版同样到 60fps。本函数只负责让位置 / 波形严格跟 vsync，不承诺单独解决丢帧。
 */
internal suspend fun awaitNextFrame() {
    if (BuildConfig.DEBUG) delay(FRAME_FALLBACK_MS) else withFrameNanos { }
}
