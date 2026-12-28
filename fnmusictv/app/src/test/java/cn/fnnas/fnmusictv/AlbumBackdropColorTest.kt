package cn.fnnas.fnmusictv

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import cn.fnnas.fnmusictv.ui.components.ArtworkTone
import cn.fnnas.fnmusictv.ui.components.TextContrast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 打开专辑过渡页与专辑详情页共用的整屏背景色：
 * - 白 / 灰封面统一落到中性暗底，不再白底白字；
 * - 彩色封面去掉白/黑/灰后按色相簇取色，保留色相并压暗；
 * - 最终白色标题仍可读。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlbumBackdropColorTest {

    private fun bitmapOf(pixel: (x: Int, y: Int) -> Int): Bitmap {
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(32 * 32) { i -> pixel(i % 32, i / 32) }
        bitmap.setPixels(pixels, 0, 32, 0, 0, 32, 32)
        return bitmap
    }

    private fun solid(argb: Int): Bitmap = bitmapOf { _, _ -> argb }

    private fun backdrop(bitmap: Bitmap): Color =
        requireNotNull(ArtworkTone.albumBackdropColor(bitmap))

    private fun assertHex(expected: Int, actual: Color) {
        assertEquals("#%06X".format(expected and 0xFFFFFF), "#%06X".format(actual.toArgb() and 0xFFFFFF))
    }

    @Test
    fun whiteAndGrayCoversUseNeutralBackdrop() {
        for (argb in listOf(0xFFFFFFFF.toInt(), 0xFFF7F7F7.toInt(), 0xFF808080.toInt(), 0xFF000000.toInt())) {
            val background = backdrop(solid(argb))
            assertHex(0xFF5C5853.toInt(), background)
            assertTrue(TextContrast.ratio(Color.White, background) >= 7.0)
        }
    }

    @Test
    fun whiteBackgroundIsNotPickedWhenAColorIsPresent() {
        // 左半白、右半纯红：白色应被剔除，选中红色。
        val background = backdrop(bitmapOf { x, _ -> if (x < 16) 0xFFFFFFFF.toInt() else 0xFFFF0000.toInt() })
        assertHex(0xFF6B3838.toInt(), background)
    }

    @Test
    fun highSaturationSkyBlueBeatsOliveField() {
        // 17/32 列蓝天 vs 15/32 列橄榄绿：只有“高饱和天蓝不套用淡蓝惩罚”时才会选蓝。
        // 若把所有亮蓝都按旧规则压 0.75，会反过来选橄榄绿；用于锁住 2026-12-28 的蓝天规则。
        val background = backdrop(
            bitmapOf { x, _ ->
                if (x < 17) 0xFF8597E5.toInt() else 0xFFB9B471.toInt()
            },
        )
        assertHex(0xFF39426B.toInt(), background)
    }

    @Test
    fun skinToneIsDownweightedInFavorOfTeal() {
        // 21/32 列肤色 vs 11/32 列青蓝：没有高亮肤色额外 ×0.5 时肤色会赢；锁住肤色降权规则。
        val background = backdrop(
            bitmapOf { x, _ ->
                if (x < 21) 0xFFDBA384.toInt() else 0xFF74B5B9.toInt()
            },
        )
        assertHex(0xFF406A6B.toInt(), background)
    }

    @Test
    fun strongColorThresholdKeepsMostlyNeutralCoverNeutral() {
        // 4% 强彩阈值：35/1024（3.4%）仍走中性，42/1024（4.1%）才开始按彩色取色。
        val below = backdrop(bitmapOf { x, y -> if (x < 5 && y < 7) 0xFFFF0000.toInt() else 0xFFFFFFFF.toInt() })
        assertHex(0xFF5C5853.toInt(), below)
        val above = backdrop(bitmapOf { x, y -> if (x < 6 && y < 7) 0xFFFF0000.toInt() else 0xFFFFFFFF.toInt() })
        assertHex(0xFF6B3838.toInt(), above)
    }

    @Test
    fun transparentPixelsAreNotCounted() {
        // 播放页「喜爱歌曲」星图等本地位图可能带透明通道：只统计不透明像素，透明区不参与取色。
        val background = backdrop(
            bitmapOf { x, _ ->
                if (x < 16) 0x00FF0000 else 0xFF808080.toInt()
            },
        )
        assertHex(0xFF5C5853.toInt(), background)
    }

    @Test
    fun lowSaturationYellowKeepsMoreYellow() {
        // 低饱和黄：混 5% 暖褐、S 上限 0.55、V 额外 +12%，最终比普通黄更黄。
        assertHex(0xFF786C2C.toInt(), backdrop(solid(0xFFCCBC60.toInt())))
        // 纯亮黄不走黄色提纯分支，仍按通用映射。
        assertHex(0xFF6B6238.toInt(), backdrop(solid(0xFFF3CC0C.toInt())))
    }

    @Test
    fun brightCoversStayReadableAndNotTooLight() {
        val brightCovers = listOf(
            0xFFFFFFFF.toInt(),
            0xFFFFF4C2.toInt(),
            0xFFF2C7D0.toInt(),
            0xFFE8F4FF.toInt(),
            0xFFFF2D55.toInt(),
            0xFF00C853.toInt(),
            0xFFCCBC60.toInt(),
        )
        for (cover in brightCovers) {
            val background = backdrop(solid(cover))
            val maxChannel = maxOf(background.red, background.green, background.blue)
            assertTrue("cover=$cover background=$background max=$maxChannel", maxChannel <= 0.48f)
            assertTrue(
                "cover=$cover background=$background white text contrast too low",
                TextContrast.ratio(Color.White, background) >= 4.5,
            )
        }
    }

    @Test
    fun fallbackBackdropIsDarkEnoughForWhiteTitle() {
        val background = ArtworkTone.AlbumBackdropFallback
        assertTrue(TextContrast.ratio(Color.White, background) >= 7.0)
        val maxChannel = maxOf(background.red, background.green, background.blue)
        assertTrue("fallback not darkened: $background", maxChannel <= 0.37f)
    }
}
