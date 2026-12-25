package cn.fnnas.fnmusictv.ui.player

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AmbienceTest {

    private fun solid(argb: Int, count: Int = 64): IntArray = IntArray(count) { argb }

    @Test
    fun solidBlueArtworkProducesBlueAmbience() {
        val color = Ambience.fromPixels(solid(0xFF1E4FD8.toInt()), 8, 8)
        assertNotNull(color)
        val value = color!!
        assertTrue("blue=${value.blue} red=${value.red}", value.blue > value.red + 0.02)
        // 高饱和封面被压到 HSV 明度 0.34、饱和度 0.10~0.32：足够暗，白字对比度 > 4.5。
        assertTrue("red=${value.red}", value.red < 0.30f)
    }

    @Test
    fun grayArtworkStaysNeutral() {
        val color = Ambience.fromPixels(solid(0xFF808080.toInt()), 8, 8)!!
        assertTrue(abs(color.red - color.green) < 0.02f)
        assertTrue(abs(color.green - color.blue) < 0.02f)
        assertTrue("value=${color.red}", color.red in 0.27f..0.34f)
    }

    @Test
    fun darkCoverFallsBackToNeutralDarkValue() {
        val color = Ambience.fromPixels(solid(0xFF202020.toInt()), 8, 8)!!
        assertTrue("value=${color.red}", color.red in 0.27f..0.34f)
    }

    @Test
    fun mixedArtworkUsesWeightedSwatches() {
        // 大面积暗灰 + 一小块亮红：结果应仍偏暗、带一点红，而不是被亮红带跑。
        val pixels = IntArray(1000) { 0xFF303030.toInt() }
        for (index in 0 until 40) pixels[index] = 0xFFE02020.toInt()
        val color = Ambience.fromPixels(pixels, 40, 25)!!
        assertTrue("value=${color.red}", color.red < 0.5f)
        assertTrue(color.red > color.green)
    }

    @Test
    fun translucentAndEmptyInputAreHandled() {
        assertNull(Ambience.fromPixels(IntArray(0), 0, 0))
        assertNull(Ambience.fromPixels(solid(0x00FFFFFF), 8, 8))
    }

    @Test
    fun tintAppliesBlackAndWhiteOverlay() {
        val tinted = Ambience.tint(Color(0xFF484848))
        // out = in × 0.73125 + 0.025，72/255 = 0.2824 → 0.2314
        assertEquals(0.2824f * 0.73125f + 0.025f, tinted.red, 0.002f)
        assertEquals(tinted.red, tinted.green, 1e-4f)
        assertEquals(tinted.red, tinted.blue, 1e-4f)
    }
}
