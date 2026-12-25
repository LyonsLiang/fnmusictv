package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.filterLyricCredits
import cn.fnnas.fnmusictv.data.isLyricCreditLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricsSanitizerTest {

    @Test
    fun recognizesCreditLines() {
        val credits = listOf(
            " 作词 : Adam Young/Matthew Thiessen/Brian Lee",
            "作曲 : Jack Antonoff/Taylor Swift/Austin Post",
            "编曲 : Jack Antonoff",
            "制作人 : Taylor Swift/Jack Antonoff/Louis Bell",
            "词：方文山",
            "曲: 周杰伦",
            "Lyricist: Max Martin",
            "Composer : Shellback",
            "Produced by Max Martin",
        )
        // 最后一条没有冒号，不应误伤（只按明确标签 + 冒号识别）
        credits.take(credits.lastIndex).forEach { assertTrue("应识别为制作信息: $it", isLyricCreditLine(it)) }
        assertFalse(isLyricCreditLine(credits.last()))
    }

    @Test
    fun keepsRealLyrics() {
        val lyrics = listOf(
            "Woah-oh-oh-oh",
            "It's always a good time",
            "作词",
            "词不达意",
            "曲终人散",
        )
        lyrics.forEach { assertFalse("不应误伤正文歌词: $it", isLyricCreditLine(it)) }
    }

    @Test
    fun filtersCreditsAndTheirTranslations() {
        val lines = listOf(
            LyricLine(0, " 作词 : Adam Young/Matthew Thiessen/Brian Lee"),
            LyricLine(1_000, "作曲 : Adam Young/Matthew Thiessen/Brian Lee", translation = "（作曲）"),
            LyricLine(4_080, "Woah-oh-oh-oh", translation = "（欢呼）"),
            LyricLine(5_820, "It's always a good time", translation = "一直都是美好时光"),
        )
        val filtered = filterLyricCredits(lines)
        assertEquals(2, filtered.size)
        assertEquals("Woah-oh-oh-oh", filtered[0].text)
        assertEquals("（欢呼）", filtered[0].translation)
        assertEquals("It's always a good time", filtered[1].text)
    }

    @Test
    fun returnsOriginalWhenNothingToFilter() {
        val lines = listOf(LyricLine(0, "Hello"), LyricLine(1_000, "World"))
        assertEquals(lines, filterLyricCredits(lines))
    }
}
