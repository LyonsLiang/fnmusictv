package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.FnApi
import cn.fnnas.fnmusictv.data.LyricCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LyricCandidateTest {

    private fun candidate(guid: String, source: Int, content: String, updatedAt: Long = 0L) =
        LyricCandidate(guid = guid, source = source, content = content, isLrc = true, updatedAt = updatedAt)

    @Test
    fun preferredWinsEvenWhenSourcePriorityIsLower() {
        val list = listOf(
            candidate("tag", source = 1, content = "[00:01.00]标签歌词", updatedAt = 10),
            candidate("sidecar", source = 2, content = "[00:01.00]外挂", updatedAt = 20),
        )
        assertEquals("tag", FnApi.pickLyricCandidate(list, "tag")?.guid)
    }

    @Test
    fun fallsBackToSourcePriorityWhenPreferredMissing() {
        val list = listOf(
            candidate("cloud", source = 1, content = "[00:01.00]云端", updatedAt = 99),
            candidate("sidecar", source = 2, content = "[00:01.00]外挂", updatedAt = 1),
        )
        assertEquals("sidecar", FnApi.pickLyricCandidate(list, "")?.guid)
        assertEquals("sidecar", FnApi.pickLyricCandidate(list, "missing")?.guid)
    }

    @Test
    fun sameSourcePrefersNewerAndSkipsBlankPreferred() {
        val list = listOf(
            candidate("old", source = 1, content = "[00:01.00]旧", updatedAt = 10),
            candidate("new", source = 1, content = "[00:01.00]新", updatedAt = 20),
            candidate("blank", source = 2, content = "", updatedAt = 99),
        )
        assertEquals("new", FnApi.pickLyricCandidate(list, "")?.guid)
        assertEquals("new", FnApi.pickLyricCandidate(list, "blank")?.guid)
    }

    @Test
    fun returnsNullWhenNoContent() {
        assertNull(FnApi.pickLyricCandidate(emptyList(), ""))
        assertNull(FnApi.pickLyricCandidate(listOf(candidate("a", 1, "  ")), ""))
    }
}
