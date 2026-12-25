package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.player.PlayerMetrics
import cn.fnnas.fnmusictv.ui.player.audioGainLabel
import cn.fnnas.fnmusictv.ui.player.gainFillFraction
import cn.fnnas.fnmusictv.ui.player.gainFillHeightPx
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 音频增益竖胶囊的纯函数与布局常量。
 * 用户确认：展开后整根 234 高的胶囊都是填充范围（不是顶部圆以下的 164 轨道）。
 */
class GainCapsuleTest {

    @Test
    fun fillFractionMapsLevelsToCapsuleRatio() {
        assertEquals(0f, gainFillFraction(0), 0.0001f)
        assertEquals(0.35f, gainFillFraction(7), 0.0001f)
        assertEquals(1f, gainFillFraction(20), 0.0001f)
    }

    @Test
    fun fillFractionClampsOutOfRangeLevels() {
        assertEquals(0f, gainFillFraction(-5), 0.0001f)
        assertEquals(1f, gainFillFraction(25), 0.0001f)
    }

    @Test
    fun fillHeightUsesWholeCapsule() {
        assertEquals(0f, gainFillHeightPx(0), 0.001f)
        assertEquals(81.9f, gainFillHeightPx(7), 0.001f)
        assertEquals(234f, gainFillHeightPx(20), 0.001f)
    }

    @Test
    fun fillHeightClampsOutOfRangeLevels() {
        assertEquals(0f, gainFillHeightPx(-5), 0.001f)
        assertEquals(234f, gainFillHeightPx(25), 0.001f)
    }

    @Test
    fun gainLabelShowsOffOrDecibels() {
        assertEquals("关闭", audioGainLabel(0))
        assertEquals("+1 dB", audioGainLabel(1))
        assertEquals("+20 dB", audioGainLabel(20))
    }

    @Test
    fun metricsReflectGainCapsuleLayout() {
        assertEquals(234f, PlayerMetrics.GAIN_CAPSULE_HEIGHT, 0f)
        assertEquals(70f, PlayerMetrics.GAIN_TOP_CIRCLE, 0f)
        assertEquals(70f, PlayerMetrics.GAIN_CAPSULE_WIDTH, 0f)
        assertEquals(633f, PlayerMetrics.GAIN_CAPSULE_TOP, 0f)
    }

    @Test
    fun gainAutoCloseUsesThreeSecondsWhileControlsKeepFive() {
        assertEquals(3_000L, PlayerMetrics.GAIN_IDLE_TIMEOUT_MS)
        assertEquals(5_000L, PlayerMetrics.CHROME_IDLE_TIMEOUT_MS)
    }
}
