package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricWord
import cn.fnnas.fnmusictv.data.OnlineLyrics
import cn.fnnas.fnmusictv.ui.player.filledCharsForWords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineLyricsTest {

    @Test
    fun parsesYrcWords() {
        val yrc = """
            [0,2000](0,500,0)你(500,500,0)好(1000,500,0)世(1500,500,0)界
            [2000,1000](2000,1000,0)啊
        """.trimIndent()
        val lines = OnlineLyrics.parseYrc(yrc)
        assertEquals(2, lines.size)
        assertEquals("你好世界", lines[0].text)
        assertEquals(0L, lines[0].timeMs)
        assertEquals(4, lines[0].words.size)
        assertEquals(LyricWord(0, 500, "你"), lines[0].words[0])
        assertEquals(LyricWord(500, 1000, "好"), lines[0].words[1])
        assertEquals("啊", lines[1].text)
        assertEquals(2000L, lines[1].timeMs)
    }

    @Test
    fun keepsSpacesAndAsciiWords() {
        val yrc = "[1000,2000](1000,500,0)We (1500,500,0)are(2000,1000,0) one"
        val lines = OnlineLyrics.parseYrc(yrc)
        assertEquals(1, lines.size)
        assertEquals("We are one", lines[0].text)
        assertEquals(3, lines[0].words.size)
    }

    @Test
    fun ignoresLinesWithoutWords() {
        val lines = OnlineLyrics.parseYrc("[ti:x]\n[0,100]没有时间轴\n[1000,500](1000,500,0)有")
        assertEquals(1, lines.size)
        assertEquals("有", lines[0].text)
    }

    @Test
    fun parsesKrcRelativeWordTiming() {
        // 酷狗 KRC：词时间是相对行开始的（lineStart + relativeStart）。
        val krc = """
            [id:1]
            [3661,3421]<0,202,0>I <202,206,0>was <408,376,0>supposed
            [7082,1000]<0,1000,0>away
        """.trimIndent()
        val lines = OnlineLyrics.parseKrc(krc)
        assertEquals(2, lines.size)
        assertEquals("I was supposed", lines[0].text)
        assertEquals(3661L, lines[0].timeMs)
        assertEquals(3421L, lines[0].durationMs)
        assertEquals(LyricWord(3661, 3863, "I "), lines[0].words[0])
        assertEquals(LyricWord(3863, 4069, "was "), lines[0].words[1])
        assertEquals(LyricWord(4069, 4445, "supposed"), lines[0].words[2])
        assertEquals(LyricWord(7082, 8082, "away"), lines[1].words[0])
    }

    @Test
    fun parsesNeteaseFallbackLrc() {
        val lrc = """
            [ti:x]
            [00:01.00]Hello
            [00:03.500]World
            [by:y]
        """.trimIndent()
        val lines = OnlineLyrics.parseLrc(lrc)
        assertEquals(2, lines.size)
        assertEquals(1_000L, lines[0].timeMs)
        assertEquals("Hello", lines[0].text)
        assertEquals(3_500L, lines[1].timeMs)
        assertEquals("World", lines[1].text)
    }

    @Test
    fun wordFillFollowsTiming() {
        val words = listOf(
            LyricWord(0, 500, "你"),
            LyricWord(500, 1000, "好世"),
            LyricWord(1000, 1500, "界"),
        )
        assertEquals(0, filledCharsForWords(words, -100))
        assertEquals(0, filledCharsForWords(words, 0))
        assertEquals(1, filledCharsForWords(words, 300)) // 第一词已唱完
        assertEquals(1, filledCharsForWords(words, 500)) // 第二词起点（尚未唱）
        assertEquals(2, filledCharsForWords(words, 750)) // 第二词过半取整
        assertEquals(3, filledCharsForWords(words, 1000)) // 第二词结束、第三词起点
        assertEquals(4, filledCharsForWords(words, 5000))
    }

    @Test
    fun wordFillNeverExceedsTextLength() {
        val words = listOf(LyricWord(0, 100, "abc"))
        assertTrue(filledCharsForWords(words, 10_000) <= 3)
    }

    @Test
    fun parsesServerYrcWithRelativeWordTiming() {
        // 服务端标签里可能把 YRC 词时间写成相对行首（词 start < 行 start）。
        val yrc = "[5000,12000](0,800,0)FN(800,600,0)LYRIC(1400,900,0)YRC-原文\n" +
            "[17000,9000](0,700,0)第二行"
        val lines = OnlineLyrics.parseYrc(yrc)
        assertEquals(2, lines.size)
        assertEquals(5000L, lines[0].timeMs)
        assertEquals(5000L, lines[0].words[0].startMs)
        assertEquals(5800L, lines[0].words[1].startMs)
        assertEquals(6400L, lines[0].words[2].startMs)
        assertEquals(17000L, lines[1].words[0].startMs)
    }

    @Test
    fun parseAnyLyricsDetectsYrcKrcAndLrcWithTranslation() {
        val yrc = "[0,2000](0,500,0)你(500,500,0)好"
        val krc = "[3661,3421]<0,202,0>I <202,206,0>was"
        val lrc = "[00:01.00]原文\n[00:01.00]译文\n[00:03.00]下一句"

        val yrcLines = OnlineLyrics.parseAnyLyrics(yrc)
        assertEquals(1, yrcLines.size)
        assertEquals("你好", yrcLines[0].text)
        assertTrue(yrcLines[0].words.isNotEmpty())

        val krcLines = OnlineLyrics.parseAnyLyrics(krc)
        assertEquals(1, krcLines.size)
        assertEquals("I was", krcLines[0].text)
        assertTrue(krcLines[0].words.isNotEmpty())

        val lrcLines = OnlineLyrics.parseAnyLyrics(lrc)
        assertEquals(2, lrcLines.size)
        assertEquals("原文", lrcLines[0].text)
        assertEquals("译文", lrcLines[0].translation)
        assertEquals("下一句", lrcLines[1].text)
    }
}
