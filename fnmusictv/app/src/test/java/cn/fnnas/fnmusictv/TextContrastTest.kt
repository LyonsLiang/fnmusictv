package cn.fnnas.fnmusictv

import androidx.compose.ui.graphics.Color
import cn.fnnas.fnmusictv.ui.components.TextContrast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 首页第 3 / 4 张卡的文字取色规则：
 * 亮底用深灰 `#222222`、暗底用白；必要时把底色明度微调到 WCAG AA（≥ 4.5:1）。
 */
class TextContrastTest {

    private val darkInk = Color(0xFF222222)
    private val lightInk = Color(0xFFFFFFFF)

    @Test
    fun luminanceMatchesWcagExtremes() {
        assertEquals(0.0, TextContrast.luminance(Color.Black), 0.001)
        assertEquals(1.0, TextContrast.luminance(Color.White), 0.001)
        // 黑 / 白对比度 = 21:1
        assertEquals(21.0, TextContrast.ratio(Color.Black, Color.White), 0.01)
        // 对称
        assertEquals(
            TextContrast.ratio(Color(0xFF3366CC), Color.White),
            TextContrast.ratio(Color.White, Color(0xFF3366CC)),
            1e-9,
        )
    }

    @Test
    fun lightBackgroundGetsDarkInk() {
        // 参考截图里那种浅粉背板：白字读不清，应改成深灰。
        val pink = Color(0xFFF2C7D0)
        assertEquals(darkInk, TextContrast.inkFor(pink))
        assertTrue(TextContrast.ratio(darkInk, pink) >= TextContrast.AA)
        // 底色本来就够亮 → 不该被改动
        assertEquals(listOf(pink), TextContrast.fitStops(darkInk, listOf(pink)))
    }

    @Test
    fun darkBackgroundGetsWhiteInk() {
        val deepBlue = Color(0xFF1B2A4A)
        assertEquals(lightInk, TextContrast.inkFor(deepBlue))
        assertTrue(TextContrast.ratio(lightInk, deepBlue) >= TextContrast.AA)
        assertEquals(listOf(deepBlue), TextContrast.fitStops(lightInk, listOf(deepBlue)))
    }

    @Test
    fun midToneBackgroundIsNudgedUntilAa() {
        // 中灰 #808080 对黑 / 白都不到 4.5 —— 必须把底色明度推开。
        val gray = Color(0xFF808080)
        val ink = TextContrast.inkFor(gray)
        val fitted = TextContrast.fitStops(ink, listOf(gray))
        assertTrue(TextContrast.ratio(ink, gray) < TextContrast.AA)
        assertTrue(TextContrast.ratio(ink, fitted[0]) >= TextContrast.AA)
        // 深灰字 → 底色被提亮；白字 → 底色被压暗（方向不能反）。
        if (ink == darkInk) {
            assertTrue(TextContrast.luminance(fitted[0]) > TextContrast.luminance(gray))
        } else {
            assertTrue(TextContrast.luminance(fitted[0]) < TextContrast.luminance(gray))
        }
    }

    @Test
    fun gradientStopsAreFittedTogether() {
        // 卡 3：100% → 88% 的同色渐变；两端都要满足 AA，且两端关系（谁更亮）不变。
        val top = Color(0xFFBFBCC8)
        val bottom = Color(0xFFA8A5B0)
        val ink = TextContrast.inkFor(TextContrast.mix(top, bottom, 0.75f))
        val fitted = TextContrast.fitStops(ink, listOf(top, bottom))
        assertTrue(TextContrast.ratio(ink, fitted[0]) >= TextContrast.AA)
        assertTrue(TextContrast.ratio(ink, fitted[1]) >= TextContrast.AA)
        assertTrue(TextContrast.luminance(fitted[0]) > TextContrast.luminance(fitted[1]))
    }

    @Test
    fun mixInterpolatesChannels() {
        // Compose 的 sRGB Color 把通道量化到 8 bit，所以给 1/255 量级的容差。
        val mid = TextContrast.mix(Color.Black, Color.White, 0.5f)
        assertEquals(0.5f, mid.red, 0.004f)
        assertEquals(0.5f, mid.green, 0.004f)
        assertEquals(0.5f, mid.blue, 0.004f)
    }
}
