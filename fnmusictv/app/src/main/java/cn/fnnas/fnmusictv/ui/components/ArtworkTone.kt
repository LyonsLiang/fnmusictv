package cn.fnnas.fnmusictv.ui.components

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

/**
 * 从专辑封面 / 歌手头像取色。
 *
 * - [panelColor]：文字背板色（封面亮部平均）——参考卡实测 181→159 灰，亮部平均实测 185；
 * - [themeColor]：卡片主题色（直方图里「饱和 × 占比 × 明度」最高的色块）——「三位歌手」
 *   卡实测：主歌手头像主色 (16,96,144)，渐变 top ×0.72 ≈ (11,69,104)（参考实测 (23,70,109)）、
 *   bottom ×1.55 ≈ (25,149,223)（参考实测 (30,165,228)）。
 */
object ArtworkTone {

    /** 采样分辨率（48×48 足够稳，且对 LruCache 里的封面位图无额外开销）。 */
    private const val SAMPLE = 48

    fun panelColor(bitmap: Bitmap): Color? {
        val scaled = Bitmap.createScaledBitmap(bitmap, SAMPLE, SAMPLE, true)
        val pixels = IntArray(SAMPLE * SAMPLE)
        scaled.getPixels(pixels, 0, SAMPLE, 0, 0, SAMPLE, SAMPLE)

        var lightR = 0L
        var lightG = 0L
        var lightB = 0L
        var lightCount = 0
        var allR = 0L
        var allG = 0L
        var allB = 0L
        var allCount = 0
        for (argb in pixels) {
            val alpha = (argb ushr 24) and 0xFF
            if (alpha < 200) continue
            val red = (argb ushr 16) and 0xFF
            val green = (argb ushr 8) and 0xFF
            val blue = argb and 0xFF
            allR += red; allG += green; allB += blue; allCount++
            val luminance = 0.299 * red + 0.587 * green + 0.114 * blue
            if (luminance > 140) {
                lightR += red; lightG += green; lightB += blue; lightCount++
            }
        }
        if (allCount == 0) return null
        return if (lightCount * 100 >= allCount * 3) {
            Color((lightR / lightCount).toInt(), (lightG / lightCount).toInt(), (lightB / lightCount).toInt())
        } else {
            Color((allR / allCount).toInt(), (allG / allCount).toInt(), (allB / allCount).toInt())
        }
    }

    /** 主题色：粗量化直方图里权重最高的色块（饱和 × 占比 × 明度），近似主色的「稳」版本。 */
    fun themeColor(bitmap: Bitmap): Color? {
        val scaled = Bitmap.createScaledBitmap(bitmap, 32, 32, true)
        val pixels = IntArray(32 * 32)
        scaled.getPixels(pixels, 0, 32, 0, 0, 32, 32)
        val bins = HashMap<Int, IntArray>()
        for (argb in pixels) {
            val alpha = (argb ushr 24) and 0xFF
            if (alpha < 200) continue
            val red = (argb ushr 16) and 0xFF
            val green = (argb ushr 8) and 0xFF
            val blue = argb and 0xFF
            val key = ((red / 32) shl 6) or ((green / 32) shl 3) or (blue / 32)
            val acc = bins.getOrPut(key) { IntArray(4) }
            acc[0] += red; acc[1] += green; acc[2] += blue; acc[3]++
        }
        if (bins.isEmpty()) return null
        var best: Color? = null
        var bestWeight = 0.0
        for (acc in bins.values) {
            val red = acc[0] / acc[3]
            val green = acc[1] / acc[3]
            val blue = acc[2] / acc[3]
            val peak = maxOf(red, green, blue)
            val floor = minOf(red, green, blue)
            val saturation = if (peak == 0) 0f else (peak - floor).toFloat() / peak
            val lightness = (peak + floor) / 510f
            val weight = acc[3] * (0.15 + saturation * 0.85) * (0.2 + lightness * 0.8)
            if (weight > bestWeight) {
                bestWeight = weight
                best = Color(red, green, blue)
            }
        }
        return best
    }
}

