package cn.fnnas.fnmusictv.ui.components

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 从专辑封面 / 歌手头像取色。
 *
 * - [panelColor]：文字背板色（封面亮部平均）——参考卡实测 181→159 灰，亮部平均实测 185；
 * - [themeColor]：卡片主题色（直方图里「饱和 × 占比 × 明度」最高的色块）——「三位歌手」
 *   卡实测：主歌手头像主色 (16,96,144)，渐变 top ×0.72 ≈ (11,69,104)（参考实测 (23,70,109)）、
 *   bottom ×1.55 ≈ (25,149,223)（参考实测 (30,165,228)）。
 *
 * 专辑整屏背景另走 [albumBackdropColor] 的封面取色：去白/黑/灰、按色相簇取色，
 * 再保留色相压暗；不再使用卡片主题色 [themeColor]。
 */
object ArtworkTone {

    /** 采样分辨率（48×48 足够稳，且对 LruCache 里的封面位图无额外开销）。 */
    private const val SAMPLE = 48

    private const val ALBUM_SAMPLE = 32
    private const val HUE_BINS = 24
    private const val VALUE_BANDS = 3
    private const val CANDIDATE_MIN_SATURATION = 0.14
    private const val CANDIDATE_MIN_VALUE = 0.12
    private const val STRONG_CHROMA = 0.06
    private const val NEUTRAL_STRONG_FRACTION = 0.04

    /** 专辑整屏背景的中性暗色兜底（取色失败 / 封面未到）。 */
    val AlbumBackdropFallback = Color(0xFF5C5853)

    private val AlbumNeutralBackdrop = AlbumBackdropFallback

    /** 专辑整屏背景的暖褐锚点（只用于彩色封面的轻微混色）。 */
    private val WarmAnchor = Color(0xFF6B5646)
    private val WarmR = WarmAnchor.red.toDouble()
    private val WarmG = WarmAnchor.green.toDouble()
    private val WarmB = WarmAnchor.blue.toDouble()

    private data class Hsv(val hue: Double, val saturation: Double, val value: Double)

    private data class AlbumPick(val color: Color, val neutral: Boolean)

    /**
     * 专辑底色（彩色分支）。算法来自 2026-12-28 与用户逐轮确认的取色原型：
     * - 选中色先与暖褐锚点混 10%（低饱和黄/橄榄色混 5%，避免把黄色洗成褐色）；
     * - 黄色系额外提高饱和度上限并略提明度；
     * - 最后 HSV 的 S、V 都再 ×1.2（用户要求“鲜艳度/明度各加 20%”）。
     * 最终整体仍偏暗；这组验证封面白字对比度最低约 4.5:1，专辑过渡页与详情页共用同一个结果。
     */
    fun backdropColor(source: Color): Color {
        val seed = mixWithWarm(source, 0.10)
        var hsv = seed
        var maxSaturation = 0.40
        var valueBoost = 1.0
        if (seed.hue >= 40.0 && seed.hue < 70.0 && seed.saturation < 0.75) {
            hsv = mixWithWarm(source, 0.05)
            maxSaturation = 0.55
            valueBoost = 1.12
        }
        val saturation = hsv.saturation.coerceIn(0.16, maxSaturation) * 1.20
        val value = hsv.value.coerceIn(0.27, 0.35) * 1.20 * valueBoost
        val rgb = hsvToRgb(
            hsv.hue,
            saturation.coerceIn(0.0, 1.0),
            value.coerceIn(0.0, 1.0),
        )
        return Color(rgb[0], rgb[1], rgb[2])
    }

    /**
     * 专辑整屏背景的**统一底色**：
     * - 32×32 采样后按 15° 色相 × 3 个明度档聚合，而不是只看单个 RGB 桶；
     * - 白色 / 黑色 / 灰色像素不参与彩色竞争；几乎都是灰阶时才走中性底色；
     * - 彩色候选按 面积 × 平均饱和度^1.5 × 平均明度^0.25 × 色相偏好 打分；
     * - 灰阶封面（或强彩像素不足 4%）统一用 [AlbumBackdropFallback]。
     * 打开专辑过渡页和专辑详情页都用这张封面、这个函数计算，保证两处底色一致。
     */
    fun albumBackdropColor(bitmap: Bitmap): Color? {
        val scaled = Bitmap.createScaledBitmap(bitmap, ALBUM_SAMPLE, ALBUM_SAMPLE, true)
        val pixels = IntArray(ALBUM_SAMPLE * ALBUM_SAMPLE)
        scaled.getPixels(pixels, 0, ALBUM_SAMPLE, 0, 0, ALBUM_SAMPLE, ALBUM_SAMPLE)
        val pick = pickAlbumColor(pixels) ?: return null
        return if (pick.neutral) AlbumNeutralBackdrop else backdropColor(pick.color)
    }

    private fun pickAlbumColor(pixels: IntArray): AlbumPick? {
        val counts = IntArray(HUE_BINS * VALUE_BANDS)
        val sumR = IntArray(HUE_BINS * VALUE_BANDS)
        val sumG = IntArray(HUE_BINS * VALUE_BANDS)
        val sumB = IntArray(HUE_BINS * VALUE_BANDS)
        val sumSaturation = DoubleArray(HUE_BINS * VALUE_BANDS)
        val sumValue = DoubleArray(HUE_BINS * VALUE_BANDS)
        var validCount = 0
        var strongCount = 0
        for (argb in pixels) {
            // 只统计不透明像素：本地星图等 PNG 可能有透明区，透明像素的 RGB 不参与取色。
            if (((argb ushr 24) and 0xFF) < 200) continue
            validCount++
            val red = (argb ushr 16) and 0xFF
            val green = (argb ushr 8) and 0xFF
            val blue = argb and 0xFF
            val hsv = rgbToHsv(red / 255.0, green / 255.0, blue / 255.0)
            if (hsv.saturation < CANDIDATE_MIN_SATURATION || hsv.value < CANDIDATE_MIN_VALUE) continue
            val chroma = (maxOf(red, green, blue) - minOf(red, green, blue)) / 255.0
            if (chroma >= STRONG_CHROMA) strongCount++
            val hueBin = (hsv.hue / 15.0).toInt().coerceIn(0, HUE_BINS - 1)
            val valueBin = when {
                hsv.value < 0.35 -> 0
                hsv.value < 0.65 -> 1
                else -> 2
            }
            val index = hueBin * VALUE_BANDS + valueBin
            counts[index]++
            sumR[index] += red
            sumG[index] += green
            sumB[index] += blue
            sumSaturation[index] += hsv.saturation
            sumValue[index] += hsv.value
        }
        if (validCount == 0) return null
        if (strongCount.toDouble() / validCount < NEUTRAL_STRONG_FRACTION) {
            return AlbumPick(AlbumNeutralBackdrop, neutral = true)
        }

        var bestScore = -1.0
        var bestColor: Color? = null
        for (index in counts.indices) {
            val count = counts[index]
            if (count == 0) continue
            val red = sumR[index] / count
            val green = sumG[index] / count
            val blue = sumB[index] / count
            val meanHsv = rgbToHsv(red / 255.0, green / 255.0, blue / 255.0)
            val meanSaturation = sumSaturation[index] / count
            val meanValue = sumValue[index] / count
            var weight = albumHueWeight(meanHsv.hue)
            // 淡青 / 淡蓝降权；高饱和的晴空蓝保留（用户要“童话”的蓝天）。
            if (meanHsv.hue >= 170.0 && meanHsv.hue < 195.0 && meanValue > 0.65) weight *= 0.75
            if (meanHsv.hue >= 195.0 && meanHsv.hue < 235.0 &&
                meanValue > 0.65 && meanSaturation < 0.40
            ) weight *= 0.75
            // 高亮肤色（橙 / 浅棕）再降权，避免整屏被染成肤色。
            if (meanHsv.hue >= 15.0 && meanHsv.hue < 35.0 && meanValue > 0.55) weight *= 0.5
            val score = count.toDouble() *
                meanSaturation.pow(1.5) *
                meanValue.pow(0.25) *
                weight
            if (score > bestScore) {
                bestScore = score
                bestColor = Color(red, green, blue)
            }
        }
        val color = bestColor ?: return AlbumPick(AlbumNeutralBackdrop, neutral = true)
        return AlbumPick(color, neutral = false)
    }

    private fun albumHueWeight(hue: Double): Double = when {
        hue >= 345.0 || hue < 15.0 -> 1.10  // 红
        hue < 40.0 -> 0.30                  // 橙 / 棕 / 肤色
        hue < 70.0 -> 1.10                  // 黄 / 橄榄
        hue < 165.0 -> 1.20                 // 绿
        hue < 195.0 -> 0.80                 // 青
        hue < 235.0 -> 0.90                 // 蓝
        hue < 300.0 -> 0.85                 // 紫
        else -> 1.15                        // 粉
    }

    private fun mixWithWarm(source: Color, fraction: Double): Hsv {
        val keep = 1.0 - fraction
        return rgbToHsv(
            source.red.toDouble() * keep + WarmR * fraction,
            source.green.toDouble() * keep + WarmG * fraction,
            source.blue.toDouble() * keep + WarmB * fraction,
        )
    }

    /** 等价于 Python `colorsys.rgb_to_hsv`，hue 用 0..360 度表示。 */
    private fun rgbToHsv(r: Double, g: Double, b: Double): Hsv {
        val maxc = maxOf(r, g, b)
        val minc = minOf(r, g, b)
        val value = maxc
        if (minc == maxc) return Hsv(0.0, 0.0, value)
        val saturation = (maxc - minc) / maxc
        val rc = (maxc - r) / (maxc - minc)
        val gc = (maxc - g) / (maxc - minc)
        val bc = (maxc - b) / (maxc - minc)
        val h = when {
            r == maxc -> bc - gc
            g == maxc -> 2.0 + rc - bc
            else -> 4.0 + gc - rc
        }
        val hh = ((h / 6.0) % 1.0 + 1.0) % 1.0
        return Hsv(hh * 360.0, saturation, value)
    }

    /** 等价于 Python `colorsys.hsv_to_rgb`，输出 0..255 的四舍五入 RGB。 */
    private fun hsvToRgb(hue: Double, saturation: Double, value: Double): IntArray {
        if (saturation == 0.0) {
            val grey = (value * 255.0).roundToInt().coerceIn(0, 255)
            return intArrayOf(grey, grey, grey)
        }
        val hh = ((hue % 360.0) / 360.0 + 1.0) % 1.0
        val sector = hh * 6.0
        val i = floor(sector).toInt()
        val f = sector - i
        val p = value * (1.0 - saturation)
        val q = value * (1.0 - saturation * f)
        val t = value * (1.0 - saturation * (1.0 - f))
        val (r, g, b) = when (i % 6) {
            0 -> Triple(value, t, p)
            1 -> Triple(q, value, p)
            2 -> Triple(p, value, t)
            3 -> Triple(p, q, value)
            4 -> Triple(t, p, value)
            else -> Triple(value, p, q)
        }
        return intArrayOf(
            (r * 255.0).roundToInt().coerceIn(0, 255),
            (g * 255.0).roundToInt().coerceIn(0, 255),
            (b * 255.0).roundToInt().coerceIn(0, 255),
        )
    }

    /**
     * 专辑整屏背景的统一渐变：顶部就是底色，底部压暗 10%。
     * 过渡页与详情页共用，淡出 / 切入时不会出现底色跳变。
     */
    fun albumBackdropBrush(color: Color): Brush = Brush.verticalGradient(
        0f to color,
        1f to lerp(color, Color.Black, 0.10f),
    )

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
