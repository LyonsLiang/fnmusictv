package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.FnApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {

    @Test
    fun parsesStandardLrc() {
        val lrc = """
            [ti:测试]
            [ar:歌手]
            [00:13.23]第一行
            [00:14.28]第二行
            [01:02.50]第三行
        """.trimIndent()

        val lyrics = FnApi.parseLrc(lrc)
        assertEquals(3, lyrics?.lines?.size)
        assertEquals(13_230L, lyrics!!.lines[0].timeMs)
        assertEquals("第一行", lyrics.lines[0].text)
        assertEquals(62_500L, lyrics.lines[2].timeMs)
        assertTrue(lyrics.synced)
    }

    @Test
    fun appliesOffsetAndMultiTags() {
        val lrc = """
            [offset:-500]
            [00:10.00][00:20.00]副歌
            [00:30.000]尾奏
        """.trimIndent()

        val lyrics = FnApi.parseLrc(lrc)!!
        assertEquals(3, lyrics.lines.size)
        // offset=-500 表示整体延后 500ms（实现按 time - offset 计算）
        assertEquals(10_500L, lyrics.lines[0].timeMs)
        assertEquals(20_500L, lyrics.lines[1].timeMs)
        assertEquals(30_500L, lyrics.lines[2].timeMs)
        assertEquals("副歌", lyrics.lines[0].text)
    }

    @Test
    fun returnsNullForPlainText() {
        assertNull(FnApi.parseLrc("just some text\nwithout timestamps"))
    }

    @Test
    fun mergesSameTimestampTranslationLines() {
        // 飞牛服务端对带翻译的外语歌会把译文作为「同时间戳的第二行」返回（实测：라일락）。
        // 解析时合并成「原文 + 译文」，否则译文会被当成独立正文行（播放时看起来只滚动译文）。
        val lrc = """
            [00:08.13]나리는 꽃가루에 눈이 따끔해 (아야)
            [00:08.13]纷飞的花粉迷眼（啊呀）
            [00:12.66]눈물이 고여도 꾹 참을래
            [00:12.66]泪水涌出也要忍住
        """.trimIndent()

        val lyrics = FnApi.parseLrc(lrc)!!
        assertEquals(2, lyrics.lines.size)
        assertEquals("나리는 꽃가루에 눈이 따끔해 (아야)", lyrics.lines[0].text)
        assertEquals("纷飞的花粉迷眼（啊呀）", lyrics.lines[0].translation)
        assertEquals("눈물이 고여도 꾹 참을래", lyrics.lines[1].text)
        assertEquals("泪水涌出也要忍住", lyrics.lines[1].translation)
    }
}
