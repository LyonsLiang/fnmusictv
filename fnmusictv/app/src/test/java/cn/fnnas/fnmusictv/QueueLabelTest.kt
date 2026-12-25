package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.player.queueSecondaryLine
import cn.fnnas.fnmusictv.ui.player.queueTopLabel
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 队列封面流歌手行：聚焦卡「歌手  —  专辑」（破折号左右各两个空格），未聚焦卡只显示歌手。
 * 规则来自 2026-12-25 用户确认（参考图：焦点卡显示专辑名，正在播放但未聚焦只显示歌手）。
 */
class QueueLabelTest {

    private fun track(
        title: String = "爱爱爱",
        artists: List<String> = listOf("方大同"),
        album: String? = "爱爱爱",
    ): Track = Track(
        guid = "t",
        title = title,
        coverId = null,
        album = album?.let {
            Album(
                guid = "a",
                name = it,
                coverId = null,
                releaseDate = null,
                artists = artists.mapIndexed { index, name -> Artist("ar-$index", name, null) },
                trackCount = 10,
                createdAt = 0L,
            )
        },
        artists = artists.mapIndexed { index, name -> Artist("ar-$index", name, null) },
        durationMs = 0L,
        trackNo = 1,
        discNo = 1,
        isFavorite = false,
    )

    @Test
    fun focusedShowsArtistDashAlbum() {
        assertEquals("方大同  —  爱爱爱", queueSecondaryLine(track(), focused = true))
    }

    @Test
    fun unfocusedShowsArtistOnly() {
        assertEquals("方大同", queueSecondaryLine(track(), focused = false))
    }

    @Test
    fun focusedWithoutAlbumFallsBackToArtist() {
        assertEquals("方大同", queueSecondaryLine(track(album = null), focused = true))
    }

    @Test
    fun focusedWithBlankAlbumFallsBackToArtist() {
        assertEquals("方大同", queueSecondaryLine(track(album = "   "), focused = true))
    }

    @Test
    fun multipleArtistsKeepExistingSeparator() {
        val track = track(artists = listOf("方大同", "王力宏"), album = "愛愛愛")
        assertEquals("方大同、王力宏  —  愛愛愛", queueSecondaryLine(track, focused = true))
        assertEquals("方大同、王力宏", queueSecondaryLine(track, focused = false))
    }

    @Test
    fun focusedWithoutArtistShowsFallbackAndAlbum() {
        assertEquals("未知演唱者  —  爱爱爱", queueSecondaryLine(track(artists = emptyList()), focused = true))
        assertEquals("未知演唱者", queueSecondaryLine(track(artists = emptyList()), focused = false))
    }

    @Test
    fun albumNameEqualTitleIsNotDeduplicated() {
        assert(queueSecondaryLine(track(title = "爱爱爱", album = "爱爱爱"), focused = true).endsWith("  —  爱爱爱"))
    }

    // ---- 队列封面流顶部：来源固定名 → 当前曲专辑名 → 歌手 ----

    @Test
    fun topLabelUsesFixedSourceName() {
        // 专辑详情页 / 歌单 / 首页卡片：整个队列都用来源名，不跟当前曲变。
        assertEquals("1989", queueTopLabel("1989", track(album = "其他专辑")))
    }

    @Test
    fun topLabelFallsBackToCurrentAlbumForMixedQueue() {
        // 资料库歌曲 / 搜索结果 / 歌手页：来源名为 null，顶部跟当前曲的专辑名。
        assertEquals("爱的艺术", queueTopLabel(null, track(album = "爱的艺术")))
        assertEquals("1989", queueTopLabel(null, track(album = "1989")))
    }

    @Test
    fun topLabelTreatsBlankSourceAsMissing() {
        assertEquals("1989", queueTopLabel("   ", track(album = "1989")))
    }

    @Test
    fun topLabelFallsBackToArtistWhenAlbumMissing() {
        assertEquals("方大同", queueTopLabel(null, track(album = null)))
    }

    @Test
    fun topLabelIsEmptyWithoutTrack() {
        assertEquals("", queueTopLabel(null, null))
    }
}
