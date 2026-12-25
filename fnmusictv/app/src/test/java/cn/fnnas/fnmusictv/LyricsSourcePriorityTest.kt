package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.LyricWord
import cn.fnnas.fnmusictv.data.OnlineLyrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 服务端 / 在线歌词混合优先级（方案 C）：
 * - 服务端本身是 YRC/KRC（带逐字时间轴）→ 保留服务端；
 * - 服务端只有行级 LRC、在线有逐字 → 用在线（恢复逐字填充 + 逐词辉光）；
 * - 两边都只有行级 LRC → 服务端优先。
 */
class LyricsSourcePriorityTest {

    private val serverLrc = listOf(LyricLine(1_000, "服务端行级"))
    private val onlineLrc = listOf(LyricLine(1_000, "在线行级"))
    private val serverWorded = listOf(
        LyricLine(
            timeMs = 1_000,
            text = "服务端逐字",
            words = listOf(
                LyricWord(1_000, 1_300, "服务端"),
                LyricWord(1_300, 1_600, "逐字"),
            ),
        )
    )
    private val onlineWorded = listOf(
        LyricLine(
            timeMs = 1_000,
            text = "在线逐字",
            words = listOf(
                LyricWord(1_000, 1_300, "在线"),
                LyricWord(1_300, 1_700, "逐字"),
            ),
        )
    )

    @Test
    fun detectsWordTiming() {
        assertFalse(OnlineLyrics.hasWordTiming(serverLrc))
        assertTrue(OnlineLyrics.hasWordTiming(serverWorded))
    }

    @Test
    fun serverWordedWinsOverOnlineWorded() {
        val chosen = OnlineLyrics.chooseLyrics(serverWorded, onlineWorded)
        assertEquals(serverWorded, chosen)
    }

    @Test
    fun serverLrcUpgradesToOnlineWorded() {
        val chosen = OnlineLyrics.chooseLyrics(serverLrc, onlineWorded)
        assertEquals(onlineWorded, chosen)
        assertTrue(OnlineLyrics.hasWordTiming(chosen))
    }

    @Test
    fun serverLrcStaysWhenOnlineOnlyLineLevel() {
        assertEquals(serverLrc, OnlineLyrics.chooseLyrics(serverLrc, onlineLrc))
        assertEquals(serverLrc, OnlineLyrics.chooseLyrics(serverLrc, null))
        assertEquals(serverLrc, OnlineLyrics.chooseLyrics(serverLrc, emptyList()))
    }

    @Test
    fun onlineUsedWhenServerHasNoLyrics() {
        assertEquals(onlineWorded, OnlineLyrics.chooseLyrics(emptyList(), onlineWorded))
        assertEquals(onlineLrc, OnlineLyrics.chooseLyrics(emptyList(), onlineLrc))
        assertEquals(emptyList<LyricLine>(), OnlineLyrics.chooseLyrics(emptyList(), null))
    }
}
