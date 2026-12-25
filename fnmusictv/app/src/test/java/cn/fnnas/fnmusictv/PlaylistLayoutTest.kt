package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.screens.AlbumMetrics
import org.junit.Assert.assertEquals
import org.junit.Test

/** 歌单详情页与专辑详情页共用的对齐标准：封面、右列、紧凑页头和曲目行几何。 */
class PlaylistLayoutTest {

    @Test
    fun playlistHeaderUsesAlbumColumnsAndCompactHeight() {
        // 标题 / 元信息 x=900，播放按钮 x=897，右缘 1850。
        assertEquals(900, AlbumMetrics.COL_LEFT)
        assertEquals(897, AlbumMetrics.ACTIONS_LEFT)
        assertEquals(1850, AlbumMetrics.COL_RIGHT)

        // 标题 103..173；元信息 187..225；播放按钮 262..332；首曲顶 366（比专辑无介绍态短 57）。
        assertEquals(187, AlbumMetrics.PLAYLIST_HEADER_META_TOP)
        assertEquals(262, AlbumMetrics.PLAYLIST_HEADER_ACTIONS_TOP)
        assertEquals(366, AlbumMetrics.PLAYLIST_HEADER_HEIGHT)
        assertEquals(
            AlbumMetrics.headerHeight(hasBio = false) - AlbumMetrics.ARTIST_BLOCK_HEIGHT,
            AlbumMetrics.PLAYLIST_HEADER_HEIGHT,
        )
    }

    @Test
    fun playlistCoverAndTrackRowsReuseAlbumGeometry() {
        assertEquals(80, AlbumMetrics.COVER_X)
        assertEquals(80, AlbumMetrics.COVER_Y)
        assertEquals(735, AlbumMetrics.COVER_SIZE)
        assertEquals(28, AlbumMetrics.COVER_RADIUS)

        // 曲目行：109 高、无小封面；序号槽 865..925、歌名 950、时长右缘 1850。
        assertEquals(109, AlbumMetrics.TRACK_HEIGHT)
        assertEquals(865, AlbumMetrics.TRACK_INDEX_LEFT)
        assertEquals(925, AlbumMetrics.TRACK_INDEX_LEFT + AlbumMetrics.TRACK_INDEX_WIDTH)
        assertEquals(950, AlbumMetrics.TRACK_INDEX_LEFT + AlbumMetrics.TRACK_INDEX_WIDTH + AlbumMetrics.TRACK_TITLE_GAP)
        assertEquals(1850, 1920 - AlbumMetrics.TRACK_ROW_END_PAD)
    }
}
