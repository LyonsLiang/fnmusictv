package cn.fnnas.fnmusictv.ui.player

import cn.fnnas.fnmusictv.data.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerMathTest {

    private val lyrics = listOf(
        LyricLine(0, "第一行"),
        LyricLine(12_000, "第二行"),
        LyricLine(24_000, "第三行"),
    )

    @Test
    fun formatsDuration() {
        assertEquals("00:00", PlayerMath.formatTime(0))
        assertEquals("00:09", PlayerMath.formatTime(9_400))
        assertEquals("01:01", PlayerMath.formatTime(61_000))
        assertEquals("62:03", PlayerMath.formatTime(3_723_000))
        assertEquals("00:00", PlayerMath.formatTime(-1_000))
    }

    @Test
    fun formatsRemainingTime() {
        assertEquals("-02:27", PlayerMath.remainingTime(98_000, 245_000))
        assertEquals("-00:00", PlayerMath.remainingTime(245_000, 245_000))
        assertEquals("-00:00", PlayerMath.remainingTime(250_000, 245_000))
    }

    @Test
    fun computesProgressFraction() {
        assertEquals(0f, PlayerMath.progressFraction(0, 200_000), 0.0001f)
        assertEquals(0.5f, PlayerMath.progressFraction(100_000, 200_000), 0.0001f)
        assertEquals(1f, PlayerMath.progressFraction(300_000, 200_000), 0.0001f)
        assertEquals(0f, PlayerMath.progressFraction(100_000, 0), 0.0001f)
    }

    @Test
    fun interpolatesPositionOnlyWhilePlaying() {
        assertEquals(5_300L, PlayerMath.interpolatePosition(5_000, 1_000, 1_300, 200_000, true))
        assertEquals(5_000L, PlayerMath.interpolatePosition(5_000, 1_000, 9_000, 200_000, false))
        // 不允许外推到时长之外
        assertEquals(200_000L, PlayerMath.interpolatePosition(199_900, 0, 5_000, 200_000, true))
        // 负经过时间（时钟回拨）不应倒退
        assertEquals(5_000L, PlayerMath.interpolatePosition(5_000, 9_000, 1_000, 200_000, true))
    }

    @Test
    fun findsActiveLyricLine() {
        assertEquals(-1, PlayerMath.activeLyricIndex(emptyList(), 5_000))
        assertEquals(0, PlayerMath.activeLyricIndex(lyrics, 0))
        assertEquals(0, PlayerMath.activeLyricIndex(lyrics, 11_999))
        assertEquals(1, PlayerMath.activeLyricIndex(lyrics, 12_000))
        assertEquals(1, PlayerMath.activeLyricIndex(lyrics, 23_999))
        assertEquals(2, PlayerMath.activeLyricIndex(lyrics, 900_000))
    }

    @Test
    fun computesLyricLineProgress() {
        assertEquals(0f, PlayerMath.lyricLineProgress(lyrics, 1, 12_000), 0.0001f)
        assertEquals(0.5f, PlayerMath.lyricLineProgress(lyrics, 1, 18_000), 0.0001f)
        assertEquals(1f, PlayerMath.lyricLineProgress(lyrics, 1, 24_000), 0.0001f)
        assertEquals(1f, PlayerMath.lyricLineProgress(lyrics, 1, 99_000), 0.0001f)
        // 最后一行没有「下一行」，保持静止
        assertEquals(0f, PlayerMath.lyricLineProgress(lyrics, 2, 30_000), 0.0001f)
        assertEquals(0f, PlayerMath.lyricLineProgress(lyrics, -1, 30_000), 0.0001f)
    }

    @Test
    fun clampsCoverFlowBrowsing() {
        assertEquals(2, PlayerMath.coverFlowIndex(1, 1, 5))
        assertEquals(0, PlayerMath.coverFlowIndex(0, -1, 5))
        assertEquals(4, PlayerMath.coverFlowIndex(4, 1, 5))
        assertEquals(0, PlayerMath.coverFlowIndex(0, 1, 0))
    }

    @Test
    fun clampsCoverFlowStartIndex() {
        assertEquals(0, PlayerMath.coverFlowStartIndex(0, 0))
        assertEquals(3, PlayerMath.coverFlowStartIndex(3, 5))
        assertEquals(4, PlayerMath.coverFlowStartIndex(9, 5))
        assertEquals(0, PlayerMath.coverFlowStartIndex(-2, 5))
    }

    @Test
    fun convertsFractionToPosition() {
        assertEquals(0L, PlayerMath.fractionToPositionMs(-0.5f, 200_000))
        assertEquals(100_000L, PlayerMath.fractionToPositionMs(0.5f, 200_000))
        assertEquals(200_000L, PlayerMath.fractionToPositionMs(1.5f, 200_000))
        assertEquals(0L, PlayerMath.fractionToPositionMs(0.5f, 0))
    }
}
