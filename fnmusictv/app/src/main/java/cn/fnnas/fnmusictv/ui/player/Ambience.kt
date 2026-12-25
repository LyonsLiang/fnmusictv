package cn.fnnas.fnmusictv.ui.player

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * 由封面生成播放页氛围色。
 *
 * 算法照搬「回声台」（fn-music-tv 1.1.2）的取色结论，代码重写：
 *  1. 对封面做中位切分量化，得到若干色块（swatch）及其像素占比 —— 对应
 *     `androidx.palette` 的 `maximumColorCount(24)`；
 *  2. 按 `面积 × 饱和度权重 × 明度权重` 加权平均，避免取到封面边缘的一小块醒目颜色；
 *  3. 归一化：低饱和封面压成中性灰（0.27~0.33），高饱和封面压到 HSV 明度 0.34、
 *     饱和度 0.10~0.32，保留色相；
 *  4. 背景再叠一层「黑 25% + 白 2.5%」的常量覆盖（[tint]），让整页底色暗而带色调。
 *
 * 结果是播放页背景的渐变起点色；终点色由 [tint] 与页面底色按比例混合得到。
 */
object Ambience {

    /** 没有封面 / 取色失败时的中性色（回声台 fallbackAmbienceColor）。 */
    val fallback = Color(0xFF29312F)

    /** 一个量化色块：颜色（RGB）与像素数。 */
    data class Swatch(val rgb: Int, val population: Int)

    /**
     * 从一张位图的像素中取氛围色。
     *
     * @param pixels ARGB 像素（长度 = [width] × [height] 的前缀即可，采样由调用方决定）。
     * @return 氛围色；全部透明时返回 null。
     */
    fun fromPixels(
        pixels: IntArray,
        width: Int,
        height: Int,
        maxColors: Int = 24,
    ): Color? {
        if (width <= 0 || height <= 0 || pixels.isEmpty()) return null
        val colors = ArrayList<Int>(min(pixels.size, width * height))
        for (index in 0 until min(pixels.size, width * height)) {
            val argb = pixels[index]
            if ((argb ushr 24) and 0xFF < 24) continue
            colors += argb and 0xFFFFFF
        }
        if (colors.isEmpty()) return null
        return fromSwatches(medianCut(colors, maxColors))
    }

    /** 由若干色块计算氛围色；空列表返回 null。 */
    fun fromSwatches(swatches: List<Swatch>): Color? {
        val candidates = swatches.filter { it.population > 0 }
        if (candidates.isEmpty()) return null

        var weightedRed = 0f
        var weightedGreen = 0f
        var weightedBlue = 0f
        var totalWeight = 0f
        candidates.forEach { swatch ->
            val red = (swatch.rgb ushr 16 and 0xFF) / 255f
            val green = (swatch.rgb ushr 8 and 0xFF) / 255f
            val blue = (swatch.rgb and 0xFF) / 255f
            val peak = maxOf(red, green, blue)
            val floor = minOf(red, green, blue)
            val saturation = if (peak == 0f) 0f else (peak - floor) / peak
            val lightness = (peak + floor) / 2f
            // 中间调更「像封面的颜色」：极暗与极亮色块降低权重，纯黑/纯白进一步压低。
            val usefulLightness = (1f - abs(lightness - 0.52f) / 0.52f).coerceIn(0f, 1f)
            val extremeWeight = when {
                peak < 0.08f -> 0.05f
                floor > 0.94f -> 0.12f
                else -> 1f
            }
            val weight = swatch.population *
                (0.12f + saturation * 0.88f) *
                (0.35f + usefulLightness * 0.65f) *
                extremeWeight
            weightedRed += red * weight
            weightedGreen += green * weight
            weightedBlue += blue * weight
            totalWeight += weight
        }
        if (totalWeight <= 0f) return null
        return normalize(weightedRed / totalWeight, weightedGreen / totalWeight, weightedBlue / totalWeight)
    }

    /**
     * 把「平均色」压成适合做整页背景的暗色：低饱和走中性灰，高饱和保留色相。
     */
    private fun normalize(red: Float, green: Float, blue: Float): Color {
        val peak = maxOf(red, green, blue)
        val floor = minOf(red, green, blue)
        val delta = peak - floor
        val hue = hueOf(red, green, blue, peak, delta)
        val sourceSaturation = if (peak == 0f) 0f else delta / peak
        if (sourceSaturation < 0.12f) {
            val average = (red + green + blue) / 3f
            val value = (0.27f + average * 0.06f).coerceIn(0.27f, 0.33f)
            return Color(
                red = (value + (red - average) * 0.08f).coerceIn(0f, 1f),
                green = (value + (green - average) * 0.08f).coerceIn(0f, 1f),
                blue = (value + (blue - average) * 0.08f).coerceIn(0f, 1f),
            )
        }
        val saturation = (sourceSaturation * 0.52f).coerceIn(0.1f, 0.32f)
        return hsv(hue, saturation, 0.34f)
    }

    /**
     * 背景叠加「黑 25% + 白 2.5%」后的颜色：`out = in × 0.73125 + 0.025`。
     *
     * 这层常量覆盖直接折进颜色本身，省掉一次全屏读-改-写；前提是底色不透明。
     */
    fun tint(color: Color): Color = Color(
        red = (color.red * 0.73125f + 0.025f).coerceIn(0f, 1f),
        green = (color.green * 0.73125f + 0.025f).coerceIn(0f, 1f),
        blue = (color.blue * 0.73125f + 0.025f).coerceIn(0f, 1f),
        alpha = color.alpha,
    )

    // ---- 播放页纯色背景（Xbox 版 Apple Music 观感；2026-12-20 截图实测）----

    /** 没有封面 / 取色失败时播放页的兜底底色：同色相的暗暖灰（HSV 明度 0.30）。 */
    val playerFallback = Color(0xFF4C443F)

    private const val PLAYER_MIN_SATURATION = 0.14f
    private const val PLAYER_MIN_VALUE = 0.12f
    private const val PLAYER_BACKGROUND_VALUE = 0.439f
    private const val PLAYER_SATURATION_GAIN = 1.10f

    /**
     * 播放页的**纯色**背景色：从封面算「暖褐 / 低饱和 / 不发亮」的主色调。
     *
     * Xbox 实测（1989 封面）：整屏纯色 #706156 = (112,97,86)，四角与中心完全一致、没有渐变；
     * 其 HSV 为 (25°, 0.23, 0.44)。与 [fromPixels]（专辑页氛围色）刻意分开，避免影响专辑页：
     *  1. 只统计**有彩度**的像素（sat ≥ 0.14、明度 ≥ 0.12），白框 / 高光 / 纯黑不参与——
     *     1989 封面外圈是大面积米白相框，按面积平均会把色相洗成中性灰；
     *  2. 权重 = 0.2 + 2×饱和度，很亮的高光再打五折，让结果跟着「有颜色的中间调」走；
     *  3. 保留加权平均的色相，饱和度 ×1.10、明度固定 0.439（= Xbox 实测 0.44），
     *     不再压成中性灰、也不再叠 [tint] 的「黑 25% + 白 2.5%」。
     *
     * 对 1989 (Deluxe) 封面（与咱们截图同一张）：输出 ≈ #706255，与 Xbox 的 #706156 每通道差 ≤ 1。
     */
    fun playerToneFromPixels(pixels: IntArray, width: Int, height: Int): Color? {
        if (width <= 0 || height <= 0 || pixels.isEmpty()) return null
        var weightedRed = 0f
        var weightedGreen = 0f
        var weightedBlue = 0f
        var totalWeight = 0f
        var sumRed = 0f
        var sumGreen = 0f
        var sumBlue = 0f
        var opaque = 0
        val count = min(pixels.size, width * height)
        for (index in 0 until count) {
            val argb = pixels[index]
            if ((argb ushr 24) and 0xFF < 24) continue
            val red = (argb ushr 16 and 0xFF) / 255f
            val green = (argb ushr 8 and 0xFF) / 255f
            val blue = (argb and 0xFF) / 255f
            sumRed += red
            sumGreen += green
            sumBlue += blue
            opaque++
            val peak = maxOf(red, green, blue)
            val floor = minOf(red, green, blue)
            if (peak <= 0f) continue
            val saturation = (peak - floor) / peak
            if (saturation < PLAYER_MIN_SATURATION || peak < PLAYER_MIN_VALUE) continue
            // 很亮的高光（白框反光）权重减半，免得把色相拉向米白。
            val highlight = ((peak - 0.78f) / 0.22f).coerceIn(0f, 1f)
            val weight = (0.2f + saturation * 2f) * (1f - 0.5f * highlight)
            weightedRed += red * weight
            weightedGreen += green * weight
            weightedBlue += blue * weight
            totalWeight += weight
        }
        if (totalWeight > 0f) {
            val meanRed = weightedRed / totalWeight
            val meanGreen = weightedGreen / totalWeight
            val meanBlue = weightedBlue / totalWeight
            val peak = maxOf(meanRed, meanGreen, meanBlue)
            val floor = minOf(meanRed, meanGreen, meanBlue)
            val delta = peak - floor
            val hue = hueOf(meanRed, meanGreen, meanBlue, peak, delta)
            val sourceSaturation = if (peak <= 0f) 0f else delta / peak
            val saturation =
                (sourceSaturation * PLAYER_SATURATION_GAIN).coerceIn(0.18f, 0.36f)
            return hsv(hue, saturation, PLAYER_BACKGROUND_VALUE)
        }
        // 整张封面都是灰阶（黑白封面）：没有彩度可提，退回「平均亮度 → 暗灰」。
        if (opaque == 0) return null
        val meanRed = sumRed / opaque
        val meanGreen = sumGreen / opaque
        val meanBlue = sumBlue / opaque
        val peak = maxOf(meanRed, meanGreen, meanBlue)
        val floor = minOf(meanRed, meanGreen, meanBlue)
        val delta = peak - floor
        val hue = hueOf(meanRed, meanGreen, meanBlue, peak, delta)
        val sourceSaturation = if (peak <= 0f) 0f else delta / peak
        return hsv(hue, sourceSaturation.coerceIn(0.04f, 0.18f), 0.32f)
    }

    // ---- 中位切分量化 ----

    /**
     * 把一个像素颜色集合切成最多 [maxColors] 个色块：每次挑「像素最多、颜色跨度最大」的
     * 色块，沿跨度最大的通道从中位数切开，直到达到目标数量或无法再切。
     *
     * 这是 `androidx.palette` 的中位切分（median cut）的等价实现；对 96px 级别的采样图，
     * 结果与原库的 24 色量化基本一致，而无需引入额外依赖。
     */
    private fun medianCut(colors: List<Int>, maxColors: Int): List<Swatch> {
        if (colors.isEmpty()) return emptyList()
        var boxes = listOf(colors)
        while (boxes.size < maxColors) {
            var bestIndex = -1
            var bestScore = 0f
            boxes.forEachIndexed { index, box ->
                if (box.size < 2) return@forEachIndexed
                val score = boxScore(box)
                if (score > bestScore) {
                    bestScore = score
                    bestIndex = index
                }
            }
            if (bestIndex < 0) break
            val box = boxes[bestIndex]
            val split = splitBox(box) ?: break
            boxes = boxes.toMutableList().apply {
                removeAt(bestIndex)
                add(split.first)
                add(split.second)
            }
        }
        return boxes.map { box ->
            var red = 0L
            var green = 0L
            var blue = 0L
            box.forEach { rgb ->
                red += (rgb ushr 16) and 0xFF
                green += (rgb ushr 8) and 0xFF
                blue += rgb and 0xFF
            }
            val count = box.size
            Swatch(
                rgb = ((red / count).toInt() shl 16) or ((green / count).toInt() shl 8) or (blue / count).toInt(),
                population = count,
            )
        }
    }

    private fun boxScore(box: List<Int>): Float {
        val channel = widestChannel(box) ?: return 0f
        val range = (channelMax(box, channel) - channelMin(box, channel)).toFloat()
        return box.size * (1f + range)
    }

    private fun splitBox(box: List<Int>): Pair<List<Int>, List<Int>>? {
        val channel = widestChannel(box) ?: return null
        val sorted = box.sortedBy { (it ushr (channel * 8)) and 0xFF }
        if (sorted.size < 2) return null
        val mid = sorted.size / 2
        return sorted.subList(0, mid) to sorted.subList(mid, sorted.size)
    }

    private fun widestChannel(box: List<Int>): Int? {
        if (box.size < 2) return null
        var best = -1
        var bestRange = 0
        for (shift in intArrayOf(16, 8, 0)) {
            val range = channelMax(box, shift) - channelMin(box, shift)
            if (range > bestRange) {
                bestRange = range
                best = shift
            }
        }
        return if (best < 0) null else best
    }

    private fun channelMax(box: List<Int>, shift: Int): Int =
        box.maxOf { (it ushr shift) and 0xFF }

    private fun channelMin(box: List<Int>, shift: Int): Int =
        box.minOf { (it ushr shift) and 0xFF }

    private fun hueOf(red: Float, green: Float, blue: Float, peak: Float, delta: Float): Float {
        if (delta == 0f) return 0f
        val hue = when (peak) {
            red -> 60f * (((green - blue) / delta) % 6f)
            green -> 60f * ((blue - red) / delta + 2f)
            else -> 60f * ((red - green) / delta + 4f)
        }
        return if (hue < 0f) hue + 360f else hue
    }

    private fun hsv(hue: Float, saturation: Float, value: Float): Color {
        val chroma = value * saturation
        val segment = hue / 60f
        val second = chroma * (1f - abs(segment % 2f - 1f))
        val (red, green, blue) = when (segment.toInt().coerceIn(0, 5)) {
            0 -> Triple(chroma, second, 0f)
            1 -> Triple(second, chroma, 0f)
            2 -> Triple(0f, chroma, second)
            3 -> Triple(0f, second, chroma)
            4 -> Triple(second, 0f, chroma)
            else -> Triple(chroma, 0f, second)
        }
        val match = value - chroma
        return Color(
            red = (red + match).coerceIn(0f, 1f),
            green = (green + match).coerceIn(0f, 1f),
            blue = (blue + match).coerceIn(0f, 1f),
        )
    }
}
