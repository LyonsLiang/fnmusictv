package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.ui.player.duetAgentAlignments
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeAlignment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DuetLyricsLayoutTest {
    @Test
    fun twoAgentsUseFirstAppearanceForLeftRight() {
        val lines = listOf(
            LyricLine(0, "A1", agent = "v1"),
            LyricLine(1_000, "B1", agent = "v2"),
            LyricLine(2_000, "A2", agent = "v1"),
            LyricLine(3_000, "unlabeled", agent = null),
        )

        assertEquals(
            mapOf("v1" to KaraokeAlignment.Start, "v2" to KaraokeAlignment.End),
            duetAgentAlignments(lines),
        )
    }

    @Test
    fun twoPersonAgentsStillSplitWhenGroupLinesArePresent() {
        val lines = listOf(
            LyricLine(0, "A1", agent = "v1", agentType = "person"),
            LyricLine(1_000, "B1", agent = "v2", agentType = "person"),
            LyricLine(2_000, "Chorus", agent = "v3", agentType = "group"),
            LyricLine(3_000, "A2", agent = "v1", agentType = "person"),
        )

        assertEquals(
            mapOf("v1" to KaraokeAlignment.Start, "v2" to KaraokeAlignment.End),
            duetAgentAlignments(lines),
        )
    }

    @Test
    fun onePersonPlusGroupDoesNotSplit() {
        val lines = listOf(
            LyricLine(0, "A", agent = "v1", agentType = "person"),
            LyricLine(1_000, "Chorus", agent = "v3", agentType = "group"),
        )

        assertTrue(duetAgentAlignments(lines).isEmpty())
    }

    @Test
    fun oneOrThreeOrMoreAgentsDoNotSplit() {
        assertTrue(duetAgentAlignments(listOf(LyricLine(0, "A", agent = "v1"))).isEmpty())
        assertTrue(
            duetAgentAlignments(
                listOf(
                    LyricLine(0, "A", agent = "v1"),
                    LyricLine(1_000, "B", agent = "v2"),
                    LyricLine(2_000, "C", agent = "v3"),
                )
            ).isEmpty()
        )
    }
}
