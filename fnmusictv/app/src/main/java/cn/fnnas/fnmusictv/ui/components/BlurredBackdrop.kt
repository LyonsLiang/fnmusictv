package cn.fnnas.fnmusictv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import cn.fnnas.fnmusictv.ui.player.rememberArtworkAmbience
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 详情页背景：由封面**氛围色**生成的横向渐变 + 底部压暗。
 *
 * 性能说明（E02，2026-12-02）：
 * 早先这里是对整屏封面做 `blur(70.dp)`。那是一个 `RenderEffect`，会生成离屏图层；
 * 而这台电视关闭了 HWUI 局部重绘（`debug.hwui.render_dirty_regions=false`），
 * 任何焦点变化都要重绘整窗，于是滚动时每帧多花约 34ms —— 专辑页 janky 53%，去掉后 15%。
 * 试过「图层隔离」「1/4 尺寸模糊」都无效（开销来自离屏合成机制本身，不是像素量）。
 *
 * 现在改成与**播放页一致**的氛围色渐变（`PlayerBackdrop` 同款做法）：
 * 在后台线程把封面缩到 ≤96px 做中位切分取色，再用纯色渐变绘制。
 * 原来的模糊层外面还压了 0.62 的黑，实际视觉上只是一个「暗色带色相的底」，
 * 换成氛围渐变后肉眼看不出差别，而且不再产生任何离屏图层。
 */
@Composable
fun BlurredBackdrop(url: String?, darken: Float = 0.55f) {
    val ambience = rememberArtworkAmbience(url)
    // 页面底色（深灰），与其余页面保持一致
    val page = Color(0xFF1B1B1C)

    // E02: the album page used to draw ANOTHER full-screen semi-transparent vertical gradient
    // on top of this backdrop (0x33000000 -> 0xE8141415). On this TV, with partial redraw
    // disabled, every frame had to re-composite that 1920x1080 translucent layer: 48ms -> 23ms
    // just by removing it. The gradient is folded into `mainGradient` below as opaque stops,
    // so there is no separate full-screen translucent layer any more.
    val mainGradient = Brush.verticalGradient(
        0f to lerp(lerp(ambience, page, darken), Color.Black, 0.20f),
        0.45f to lerp(lerp(ambience, page, darken), Color.Black, 0.33f),
        1f to Color(0xFF141415),
    )

    Box(Modifier.fillMaxSize().background(page)) {
        Box(Modifier.fillMaxSize().background(mainGradient))
    }
}