package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.LyricWord
import cn.fnnas.fnmusictv.data.OnlineLyrics
import cn.fnnas.fnmusictv.data.TtmlLyricsParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TtmlLyricsParserTest {
    @Test
    fun parsesAppleStyleWordTimingsWithSpacesAndCjkSpans() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:ttm="http://www.w3.org/ns/ttml#metadata"
                xmlns:itunes="http://music.apple.com/lyric-ttml-internal"
                itunes:timing="Word">
              <body>
                <div begin="00:15.531" end="00:19.890">
                  <p begin="15.531" end="19.890" ttm:agent="v1">
                    <span begin="15.531" end="16.109">Hello</span>
                    <span begin="16.109" end="16.507">world</span>
                  </p>
                  <p begin="1:09.454" end="1:15.485" ttm:agent="v2">
                    <span begin="1:09.454" end="1:10.433">中文</span><span begin="1:10.433" end="1:12.870">歌詞</span>
                    <span begin="1:12.870" end="1:15.485">測</span>
                  </p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val lines = OnlineLyrics.parseAnyLyrics(ttml)
        assertEquals(2, lines.size)
        assertEquals("Hello world", lines[0].text)
        assertEquals(15_531L, lines[0].timeMs)
        assertEquals(4_359L, lines[0].durationMs)
        assertEquals(
            listOf(
                LyricWord(15_531, 16_109, "Hello "),
                LyricWord(16_109, 16_507, "world"),
            ),
            lines[0].words,
        )

        assertEquals("中文歌詞 測", lines[1].text)
        assertEquals(69_454L, lines[1].timeMs)
        assertEquals(6_031L, lines[1].durationMs)
        assertEquals(
            listOf(
                LyricWord(69_454, 70_433, "中文"),
                LyricWord(70_433, 72_870, "歌詞 "),
                LyricWord(72_870, 75_485, "測"),
            ),
            lines[1].words,
        )
    }

    @Test
    fun lineLevelTtmlFallsBackToSyncedLine() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:itunes="http://music.apple.com/lyric-ttml-internal"
                itunes:timing="Line">
              <body><div><p begin="1s" end="3s">只有行时间</p></div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(1, lines.size)
        assertEquals(LyricLine(1_000, "只有行时间", words = emptyList(), durationMs = 2_000), lines[0])
    }

    @Test
    fun translationAndBackgroundRolesAreNotWordSyllables() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body><div><p begin="0" end="3">
                <span begin="0" end="1">One</span>
                <span ttm:role="x-translation">译文</span>
                <span begin="1" end="2" ttm:role="x-bg">(背景)</span>
                <span begin="2" end="3">two</span>
              </p></div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(1, lines.size)
        assertEquals("One two", lines[0].text)
        assertEquals("译文", lines[0].translation)
        assertEquals(
            listOf(
                LyricWord(0, 1_000, "One "),
                LyricWord(2_000, 3_000, "two"),
            ),
            lines[0].words,
        )
    }

    @Test
    fun keepsAgentAndReadsItunesMetadataTranslations() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:ttm="http://www.w3.org/ns/ttml#metadata"
                xmlns:itunes="http://music.apple.com/lyric-ttml-internal"
                itunes:timing="Word"
                xml:lang="zh-Hant">
              <head><metadata>
                <ttm:agent type="person" xml:id="v1"/>
                <ttm:agent type="person" xml:id="v2"/>
                <iTunesMetadata xmlns="http://music.apple.com/lyric-ttml-internal">
                  <translations>
                    <translation xml:lang="zh-Hans" type="replacement">
                      <text for="L1"><span begin="0" end="1">Hello</span> <span begin="1" end="2">world</span></text>
                      <text for="L2">这次季候风</text>
                    </translation>
                  </translations>
                </iTunesMetadata>
              </metadata></head>
              <body><div>
                <p begin="0" end="2" itunes:key="L1" ttm:agent="v1">
                  <span begin="0" end="1">Hello</span> <span begin="1" end="2">world</span>
                </p>
                <p begin="2" end="4" itunes:key="L2" ttm:agent="v2">
                  <span begin="2" end="3">這次</span><span begin="3" end="4">季候風</span>
                </p>
              </div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(2, lines.size)
        assertEquals("v1", lines[0].agent)
        assertEquals("v2", lines[1].agent)
        assertEquals("person", lines[0].agentType)
        assertEquals("person", lines[1].agentType)
        // 英文行的 zh-Hans 文本与原文相同，不应重复显示。
        assertNull(lines[0].translation)
        assertEquals("这次季候风", lines[1].translation)
    }

    @Test
    fun keepsPersonAndGroupAgentTypes() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <head><metadata>
                <ttm:agent type="person" xml:id="v1"/>
                <ttm:agent type="person" xml:id="v2"/>
                <ttm:agent type="group" xml:id="v3"/>
              </metadata></head>
              <body><div>
                <p begin="0" end="1" ttm:agent="v1"><span begin="0" end="1">A</span></p>
                <p begin="1" end="2" ttm:agent="v2"><span begin="1" end="2">B</span></p>
                <p begin="2" end="3" ttm:agent="v3"><span begin="2" end="3">C</span></p>
              </div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(listOf("v1", "v2", "v3"), lines.map { it.agent })
        assertEquals(listOf("person", "person", "group"), lines.map { it.agentType })
    }

    @Test
    fun agentCanBeInheritedFromDiv() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml"
                xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
              <body><div ttm:agent="v1">
                <p begin="0" end="1"><span begin="0" end="1">Hi</span></p>
              </div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(1, lines.size)
        assertEquals("v1", lines[0].agent)
    }

    @Test
    fun invalidSpanTimingFallsBackToLineText() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body><div><p begin="1" end="2">
                <span begin="5" end="6">unexpected</span>
              </p></div></body>
            </tt>
        """.trimIndent()

        val lines = TtmlLyricsParser.parse(ttml)
        assertEquals(1, lines.size)
        assertEquals("unexpected", lines[0].text)
        assertTrue(lines[0].words.isEmpty())
    }

    @Test
    fun doesNotMisdetectYrcAsTtml() {
        val yrc = "[0,1000](0,500,0)Hello"
        assertEquals(1, OnlineLyrics.parseAnyLyrics(yrc).size)
        assertTrue(OnlineLyrics.parseAnyLyrics(yrc).none { it.words.isEmpty() })
    }

    @Test
    fun rejectsDoctypeTtml() {
        val ttml = """
            <!DOCTYPE tt [<!ENTITY x "boom">]>
            <tt xmlns="http://www.w3.org/ns/ttml"><body><div/></body></tt>
        """.trimIndent()
        assertTrue(TtmlLyricsParser.parse(ttml).isEmpty())
    }
}
