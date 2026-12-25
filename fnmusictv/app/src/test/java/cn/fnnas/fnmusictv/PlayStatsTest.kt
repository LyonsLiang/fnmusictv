package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.PlayStats
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayStatsTest {

    @Test
    fun countsAndClear() {
        val ctx = RuntimeEnvironment.getApplication()
        val stats = PlayStats(ctx)
        stats.clear()

        stats.recordAlbum("album-a")
        stats.recordAlbum("album-a")
        stats.recordAlbum("album-b")

        val counts = stats.albumCounts()
        assertEquals(2, counts["album-a"])
        assertEquals(1, counts["album-b"])
        assertEquals(2, stats.albumLastPlayed().size)

        stats.clear()
        assertEquals(0, stats.albumCounts().size)
    }
}
