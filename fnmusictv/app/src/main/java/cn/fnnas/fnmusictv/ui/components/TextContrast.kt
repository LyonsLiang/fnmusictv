package cn.fnnas.fnmusictv.ui.components

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 文字与底色的对比度工具（WCAG 2.x）。
 *
 * 首页第 3 / 4 张卡的背板颜色来自封面取色（可能是浅粉、浅黄这类高亮底），
 * 固定白字会糊掉——这里按「文字所在区域的平均明度」选墨色：
 * 底色亮 → `#222222` 深灰；底色暗 → `#FFFFFF`；再用 [fitStops] 把底色微调到
 * 对比度 ≥ 4.5:1（WCAG AA 正文标准），只动明度、不动色相。
 */
object TextContrast {

    /** AA 正文要求（字号 < 24px 视为正文；本项目的 21 / 24px 混合，统一按 4.5:1 兜底）。 */
    const val AA = 4.5

    val DarkInk = Color(0xFF222222)
    val LightInk = Color(0xFFFFFFFF)

    private fun channel(v: Float): Double {
        val s = v.toDouble()
        return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
    }

    /** WCAG 相对亮度（0 = 黑，1 = 白）。 */
    fun luminance(c: Color): Double =
        0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    /** 两色对比度（1:1 ~ 21:1）。 */
    fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    /** 在深灰 / 白色中选对比度更高的那个（= 底色亮用深灰、底色暗用白色）。 */
    fun inkFor(background: Color): Color =
        if (ratio(DarkInk, background) >= ratio(LightInk, background)) DarkInk else LightInk

    fun mix(a: Color, b: Color, t: Float): Color = Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = a.alpha + (b.alpha - a.alpha) * t,
    )

    /**
     * 把渐变的一组端点**整体**朝「远离墨色」的方向推（深灰字 → 提亮；白字 → 压暗），
     * 每档 12%、最多 6 档，直到每个端点对 [ink] 都 ≥ [minRatio]。
     * 整组一起推 → 渐变对比关系不变、色相不变。
     */
    fun fitStops(ink: Color, stops: List<Color>, minRatio: Double = AA): List<Color> {
        if (stops.all { ratio(ink, it) >= minRatio }) return stops
        val toward = if (ink == DarkInk) LightInk else Color.Black
        var current = stops
        repeat(6) {
            current = current.map { mix(it, toward, 0.12f) }
            if (current.all { ratio(ink, it) >= minRatio }) return current
        }
        return current
    }

    /** 文字阴影：极淡的同色投影（不加描边），只为在渐变上把字托起来一点。 */
    fun inkShadow(ink: Color) = androidx.compose.ui.graphics.Shadow(
        color = ink.copy(alpha = 0.16f),
        offset = androidx.compose.ui.geometry.Offset(0f, 1f),
        blurRadius = 3f,
    )
}
