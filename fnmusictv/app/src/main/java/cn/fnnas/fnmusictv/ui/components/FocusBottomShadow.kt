package cn.fnnas.fnmusictv.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 焦点态按钮底部阴影（2026-12-31，用户补发样式 `样式.txt` / shadow.design）。
 *
 * 与专辑曲目胶囊同一套 5 层 CSS `box-shadow`（1dp = 1px，px 直接按 dp 用；大封面使用另一套 5 层）：
 * ```
 * 0 12px 16px -12px rgb(0 0 0 / 0.32)
 * 0  4px  6px           rgb(0 0 0 / 0.053)
 * 0  8px 12px           rgb(0 0 0 / 0.053)
 * 0 16px 24px           rgb(0 0 0 / 0.053)
 * 0  0px  9px -17px     rgb(0 0 0 / 0.035)
 * ```
 * 第 5 层负扩展 -17 后基本藏在按钮不透明底下面，保留只为与 CSS 一一对应。
 *
 * 用与专辑曲目胶囊 / 大封面相同的 `buildCssShadowImage` 预烘焙位图（每帧只 drawImage 一次）：
 * 直接在窗口 Canvas 上按 8 步叠加 0.053 层时，每步 alpha 仅 2/255，实测累积不到名义强度
 * （峰值只到 layer1 的 0.32；预烘焙到软件位图后为 0.42 / 长尾约 43px）——所以必须预烘焙。
 *
 * 按钮节点必须是圆形 / 胶囊（圆角 = min(宽, 高) / 2；控制栏圆钮、专辑播放胶囊 / 圆钮、简介、歌词/队列 tab
 * 均满足）。绘制时用 EvenOdd Path 把按钮外形从投影里挖掉，半透明白的聚焦底（专辑播放胶囊 34%、
 * 增益展开轨道 8%）不会被投影透入；整张位图按 `progress` 透明度淡入淡出（与曲目胶囊一致）。
 */
internal object FocusBottomShadow {
    val CSS_LAYERS = listOf(
        CssShadowLayer(offsetY = 12f, blur = 16f, spread = -12f, alpha = 0.32f),
        CssShadowLayer(offsetY = 4f, blur = 6f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 8f, blur = 12f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 16f, blur = 24f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 0f, blur = 9f, spread = -17f, alpha = 0.035f),
    )

    /** 每层同心圆角矩形的步数（与 AlbumScreen 的 CSS 阴影烘焙一致）。 */
    const val STEPS = 8

    /** 焦点进出时投影淡入淡出时长（ms）。 */
    const val FADE_MS = 120

    private val images = HashMap<Triple<Int, Int, Int>, CssShadowImage>()

    /**
     * 按按钮尺寸取预烘焙阴影位图（同尺寸复用，避免每个圆钮各烘一张）；仅主线程 / Compose 调用。
     * `width` / `height` 为按钮布局尺寸，`radius = min(width, height) / 2`。
     */
    @Synchronized
    fun image(width: Float, height: Float, radius: Float): CssShadowImage {
        val key = Triple(
            (width * 100f).roundToInt(),
            (height * 100f).roundToInt(),
            (radius * 100f).roundToInt(),
        )
        return images.getOrPut(key) {
            buildCssShadowImage(width, height, radius, CSS_LAYERS, STEPS)
        }
    }
}

/** 记住某尺寸按钮的聚焦底部阴影位图（同尺寸全局复用）。 */
@Composable
internal fun rememberFocusShadow(width: Float, height: Float, radius: Float): CssShadowImage =
    remember(width, height, radius) { FocusBottomShadow.image(width, height, radius) }

/**
 * 给焦点按钮加底部阴影。`progress` 在绘制阶段读取（传 `animateFloatAsState` 的 State 即可），
 * 动画每帧只触发重绘，不触发重组；`progress` 同时作为整张预烘焙位图的透明度（0→1）。
 * `shadow` 必须按节点自身尺寸预烘焙（`rememberFocusShadow(width, height, radius)`）。
 */
internal fun Modifier.focusBottomShadow(
    progress: () -> Float,
    shadow: CssShadowImage,
): Modifier = drawBehind {
    val p = progress().coerceIn(0f, 1f)
    if (p <= 0.001f) return@drawBehind
    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return@drawBehind
    val radius = min(width, height) * 0.5f
    clipPath(buttonOutsidePath(width, height, radius)) {
        drawImage(
            image = shadow.image,
            topLeft = Offset(shadow.offsetX.toFloat(), shadow.offsetY.toFloat()),
            alpha = p,
        )
    }
}

/**
 * 高度会动画变化的竖胶囊（音频增益 70×70 ↔ 70×234）专用：用一张 70×234 的预烘焙阴影，
 * 底部对齐当前胶囊底边，并裁掉当前胶囊顶以上的部分（234 胶囊的顶部光晕不会提前出现）。
 * 阴影的下方 / 两侧与当前胶囊高度一致；顶部那一点 0.05 级光晕在未完全展开时被裁掉（可忽略）。
 */
internal fun Modifier.focusBottomShadowTall(
    progress: () -> Float,
    shadow: CssShadowImage,
    shadowCapsuleHeight: Float,
): Modifier = drawBehind {
    val p = progress().coerceIn(0f, 1f)
    if (p <= 0.001f) return@drawBehind
    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return@drawBehind
    val radius = min(width, height) * 0.5f
    // 未完全展开时裁掉 234 胶囊的顶部光晕（它不该提前出现在当前胶囊上方）；完全展开时保留顶部光晕。
    val clipTop = if (height >= shadowCapsuleHeight - 0.5f) -2000f else 0f
    clipPath(buttonOutsidePath(width, height, radius)) {
        clipRect(
            left = -2000f,
            top = clipTop,
            right = width + 2000f,
            bottom = height + 2000f,
        ) {
            drawImage(
                image = shadow.image,
                topLeft = Offset(
                    shadow.offsetX.toFloat(),
                    height - shadowCapsuleHeight + shadow.offsetY,
                ),
                alpha = p,
            )
        }
    }
}

/** EvenOdd 路径：巨大外矩形 − 按钮圆角矩形（投影只画在按钮外）。 */
private fun buttonOutsidePath(width: Float, height: Float, radius: Float): Path = Path().apply {
    fillType = PathFillType.EvenOdd
    addRect(Rect(-2000f, -2000f, width + 2000f, height + 2000f))
    addRoundRect(
        RoundRect(
            Rect(0f, 0f, width, height),
            CornerRadius(radius, radius),
        )
    )
}
