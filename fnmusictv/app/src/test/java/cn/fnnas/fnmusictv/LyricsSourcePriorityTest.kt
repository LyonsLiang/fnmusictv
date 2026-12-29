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
    fun serverKoreanLyricsStayOverOnlinePhoneticLyrics() {
        val serverKorean = listOf(
            LyricLine(
                timeMs = 1_000,
                text = "왜이래 나도 바빠 바빠 바빠",
                translation = "真是的 我也很忙",
            )
        )
        val onlinePhonetic = listOf(
            LyricLine(
                timeMs = 1_000,
                text = "为一嘞 那都 吧boy 吧boy 吧boy",
                words = listOf(
                    LyricWord(1_000, 1_200, "为一嘞"),
                    LyricWord(1_200, 1_400, "那都"),
                ),
            )
        )
        assertEquals(serverKorean, OnlineLyrics.chooseLyrics(serverKorean, onlinePhonetic))
    }

    /** 日文服务端行级歌词遇到中文「空耳」在线逐字歌词时，保留服务端。 */
    @Test
    fun serverJapaneseLyricsStayOverOnlinePhoneticLyrics() {
        // Vaundy《踊り子》第 1 句（服务端 LRC 里是日文原文 + 中文译文）
        val serverJapanese = listOf(
            LyricLine(
                timeMs = 11_600,
                text = "ねぇ、どっかに置いてきたような",
                translation = "喂 像是早就遗落某处",
            )
        )
        val onlinePhonetic = listOf(
            LyricLine(
                timeMs = 11_600,
                text = "内伊 兜卡尼 哦伊忒基塔哟那",
                words = listOf(
                    LyricWord(11_600, 12_000, "内伊"),
                    LyricWord(12_000, 12_500, "兜卡尼"),
                    LyricWord(12_500, 13_000, "哦伊忒基塔哟那"),
                ),
            )
        )
        assertEquals(serverJapanese, OnlineLyrics.chooseLyrics(serverJapanese, onlinePhonetic))
    }

    /** 日文服务端只有行级、在线拿到正确的日文逐字歌词时，仍应升级。 */
    @Test
    fun japaneseKanaOnlineStillUpgradesLineLevelServer() {
        val serverJapanese = listOf(
            LyricLine(
                timeMs = 11_600,
                text = "ねぇ、どっかに置いてきたような",
                translation = "喂 像是早就遗落某处",
            )
        )
        val onlineJapaneseWorded = listOf(
            LyricLine(
                timeMs = 11_600,
                text = "ねぇ、どっかに置いてきたような",
                words = listOf(
                    LyricWord(11_600, 11_900, "ねぇ、"),
                    LyricWord(11_900, 12_600, "どっかに"),
                    LyricWord(12_600, 13_400, "置いてきたような"),
                ),
            )
        )
        assertEquals(
            onlineJapaneseWorded,
            OnlineLyrics.chooseLyrics(serverJapanese, onlineJapaneseWorded),
        )
    }

    @Test
    fun kugouCandidatePrefersHigherScoreOverCloserDuration() {
        val candidates = listOf(
            OnlineLyrics.KugouLyricCandidate(
                id = "phonetic",
                accessKey = "a",
                durationMs = 211_513,
                score = 10,
            ),
            OnlineLyrics.KugouLyricCandidate(
                id = "korean",
                accessKey = "b",
                durationMs = 211_462,
                score = 60,
            ),
        )
        val picked = OnlineLyrics.chooseKugouLyricCandidate(candidates, 211_504)
        assertEquals("korean", picked?.id)
    }

    @Test
    fun onlineUsedWhenServerHasNoLyrics() {
        assertEquals(onlineWorded, OnlineLyrics.chooseLyrics(emptyList(), onlineWorded))
        assertEquals(onlineLrc, OnlineLyrics.chooseLyrics(emptyList(), onlineLrc))
        assertEquals(emptyList<LyricLine>(), OnlineLyrics.chooseLyrics(emptyList(), null))
    }
}
