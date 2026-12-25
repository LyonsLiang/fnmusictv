package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.player.PlayerMetrics
import cn.fnnas.fnmusictv.ui.player.titleRowPlacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 歌名行排布：短歌名居中、刚好放下、超长贴封面左缘并标记渐隐。
 * 对应 2026-12-22 版式调整（长歌名按 Apple《My Boy Only Breaks His Favorite Toys》处理）。
 */
class TitleRowPlacementTest {

    @Test
    fun shortTitleCentersWithinCover() {
        // 波形 25 + 间隔 16 + 歌名 391 = 432；余量 108 → 左边距 54。
        val placement = titleRowPlacement(rowWidth = 540, waveWidth = 25, gap = 16, titleWidth = 391)
        assertEquals(54, placement.startX)
        assertFalse(placement.overflow)
    }

    @Test
    fun exactFitStartsAtCoverLeftWithoutOverflow() {
        // 25 + 16 + 499 = 540：整组刚好等于封面宽度，仍居中（startX=0）、不渐隐。
        val placement = titleRowPlacement(rowWidth = 540, waveWidth = 25, gap = 16, titleWidth = 499)
        assertEquals(0, placement.startX)
        assertFalse(placement.overflow)
    }

    @Test
    fun onePixelOverOverflowsAndStartsAtCoverLeft() {
        val placement = titleRowPlacement(rowWidth = 540, waveWidth = 25, gap = 16, titleWidth = 500)
        assertEquals(0, placement.startX)
        assertTrue(placement.overflow)
    }

    @Test
    fun waveformAndGapAreIncludedInTotalWidth() {
        // 只看歌名 498 < 540 会误判为不超宽；加上波形与间隔后 539，剩余 1px 居中。
        val fits = titleRowPlacement(rowWidth = 540, waveWidth = 25, gap = 16, titleWidth = 498)
        assertFalse(fits.overflow)
        assertEquals(0, fits.startX)
        // 歌名 370 时才明显居中：25+16+370=411，余 129 → 64。
        assertEquals(64, titleRowPlacement(540, 25, 16, 370).startX)
    }

    @Test
    fun metricsReflect20261222OverlayAdjustments() {
        assertEquals(540f, PlayerMetrics.COVER_SIZE, 0f)
        assertEquals(16f, PlayerMetrics.TITLE_EQ_TITLE_GAP, 0f)
        assertEquals(3f, PlayerMetrics.ARTIST_PULL_UP, 0f)
        assertEquals(152f, PlayerMetrics.LYRIC_END_PADDING, 0f)
        assertEquals(26f, PlayerMetrics.TITLE_FADE_WIDTH, 0f)
        assertEquals(40f, PlayerMetrics.TITLE_ROW_HEIGHT, 0f)
    }
}
