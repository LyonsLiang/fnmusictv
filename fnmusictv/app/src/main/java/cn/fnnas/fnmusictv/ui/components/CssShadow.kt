package cn.fnnas.fnmusictv.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 一层 CSS `box-shadow`（`offsetY` / `blur` / `spread` / 黑色 `alpha`）。
 * 2026-12-31 由 `FocusBottomShadow.kt` 抽到公共层：专辑曲目胶囊、大封面预烘焙与焦点按钮共用同一类型 /
 * 同一套算法（大封面用自己的层表；曲目胶囊与焦点按钮用 `FocusBottomShadow.CSS_LAYERS`）。
 */
internal data class CssShadowLayer(
    val offsetY: Float,
    val blur: Float,
    val spread: Float,
    val alpha: Float,
)

/**
 * 一块预烘焙好的 CSS 阴影位图及其相对节点左上角的偏移（偏移可能为负，阴影会伸出节点外）。
 */
internal class CssShadowImage(
    val image: ImageBitmap,
    val offsetX: Int,
    val offsetY: Int,
)

/**
 * CSS `box-shadow`（多层 offsetY / blur / spread / 黑 alpha）的方案 B 近似，烘成一张位图：
 * 每层先按 spread 求阴影基体（`left=-spread`、`top=offsetY-spread`、`size=原尺寸+2×spread`、
 * 圆角 `max(0, radius+spread)`），再用 [steps] 个同心圆角矩形从 blur 半径向基体递减叠加；
 * 单步 alpha = `1-(1-A)^(1/steps)`，整层中心 alpha ≈ A，向外线性衰减到 blur 半径归零。
 * 负 spread 时基体收缩（甚至圆角收到 0）；左右 / 上下 / 圆角都按同一 grow 外扩。
 *
 * 性能背景（2026-12-21 晚真机实测）：直接每帧 `drawRoundRect` 40 次时，专辑页曲目换行
 * 50th 帧耗时约 46ms、头部按钮移动约 69ms；预烘焙后分别约 18ms / 17ms（详见 qa-device 44.27）。
 * 2026-12-31 焦点按钮也改用预烘焙：实测直接用低 alpha（0.053）的 8 步叠加在窗口 Canvas 上，
 * 每步 alpha 仅 2/255，累积不到名义强度（峰值只到 layer1 的 0.32，而预烘焙为 0.42）；
 * 预烘焙到软件位图可正确累积，同时每帧只 drawImage 一次。
 */
internal fun buildCssShadowImage(
    width: Float,
    height: Float,
    radius: Float,
    layers: List<CssShadowLayer>,
    steps: Int,
): CssShadowImage {
    var minX = 0f
    var minY = 0f
    var maxX = width
    var maxY = height
    for (layer in layers) {
        if (layer.alpha <= 0f) continue
        val grow = layer.blur
        minX = min(minX, -layer.spread - grow)
        minY = min(minY, layer.offsetY - layer.spread - grow)
        maxX = max(maxX, width + layer.spread + grow)
        maxY = max(maxY, height + layer.offsetY + layer.spread + grow)
    }
    // 留 2px 给抗锯齿边缘，避免最外层圆角被位图边界裁掉。
    minX -= 2f
    minY -= 2f
    maxX += 2f
    maxY += 2f
    val left = floor(minX).toInt()
    val top = floor(minY).toInt()
    val right = ceil(maxX).toInt()
    val bottom = ceil(maxY).toInt()
    val bitmap = Bitmap.createBitmap(
        (right - left).coerceAtLeast(1),
        (bottom - top).coerceAtLeast(1),
        Bitmap.Config.ARGB_8888,
    )
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
    }
    for (layer in layers) {
        if (layer.alpha <= 0f) continue
        val stepAlpha = 1f - (1f - layer.alpha).pow(1f / steps)
        paint.alpha = (stepAlpha * 255f).roundToInt().coerceIn(0, 255)
        val baseRadius = (radius + layer.spread).coerceAtLeast(0f)
        val baseLeft = -layer.spread - left
        val baseTop = layer.offsetY - layer.spread - top
        val baseWidth = width + layer.spread * 2f
        val baseHeight = height + layer.spread * 2f
        for (i in steps downTo 1) {
            val grow = layer.blur * i / steps
            canvas.drawRoundRect(
                RectF(
                    baseLeft - grow,
                    baseTop - grow,
                    baseLeft + baseWidth + grow,
                    baseTop + baseHeight + grow,
                ),
                baseRadius + grow,
                baseRadius + grow,
                paint,
            )
        }
    }
    return CssShadowImage(bitmap.asImageBitmap(), left, top)
}
