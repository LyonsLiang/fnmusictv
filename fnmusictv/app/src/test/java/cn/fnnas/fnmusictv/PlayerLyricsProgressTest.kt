package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.ui.player.syntheticLineProgress
import org.junit.Assert.assertEquals
import org.junit.Test

/** 当前歌词行的 K 歌填充进度（行级 LRC 的近似）。 */
class PlayerLyricsProgressTest {

    private val lines = listOf(
        LyricLine(0, "第一句"),
        LyricLine(12_000, "第二句"),
        LyricLine(20_000, "第三句"),
    )

    @Test
    fun progressFollowsLineSpan() {
        assertEquals(0f, syntheticLineProgress(lines, 0, 0), 1e-4f)
        assertEquals(0.25f, syntheticLineProgress(lines, 0, 3_000), 1e-4f)
        assertEquals(0.5f, syntheticLineProgress(lines, 1, 16_000), 1e-4f)
    }

    @Test
    fun progressIsClamped() {
        assertEquals(0f, syntheticLineProgress(lines, 0, -5_000), 1e-4f)
        assertEquals(1f, syntheticLineProgress(lines, 1, 99_000), 1e-4f)
    }

    @Test
    fun lastLineUsesFallbackSpan() {
        // 最后一行没有「下一行」，用 4 秒兜底：2 秒 → 0.5
        assertEquals(0.5f, syntheticLineProgress(lines, 2, 22_000), 1e-4f)
    }

    @Test
    fun outOfRangeIndexIsZero() {
        assertEquals(0f, syntheticLineProgress(lines, 9, 5_000), 1e-4f)
    }
}
