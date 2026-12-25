package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.FAVORITES_PLAYLIST_GUID
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.data.favoritesAfterFavorite
import cn.fnnas.fnmusictv.data.favoritesAfterUnfavorite
import cn.fnnas.fnmusictv.data.favoritesPlaylist
import cn.fnnas.fnmusictv.data.isFavoritesPlaylist
import cn.fnnas.fnmusictv.data.playlistsForDisplay
import cn.fnnas.fnmusictv.data.playlistsForPicker
import cn.fnnas.fnmusictv.data.withFavoriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 资料库内置「喜爱歌曲」歌单的纯逻辑：始终排最前、计数包含、选择器排除、取消收藏的状态同步。 */
class FavoritesPlaylistTest {

    private fun track(guid: String, favorite: Boolean = false) = Track(
        guid = guid,
        title = "歌曲 $guid",
        coverId = null,
        album = null,
        artists = emptyList(),
        durationMs = 180_000L,
        trackNo = 1,
        discNo = 1,
        isFavorite = favorite,
    )

    private fun userPlaylist(guid: String, name: String = guid, count: Int = 3) =
        Playlist(guid = guid, name = name, coverId = "cover-$guid", trackCount = count, createdAt = 1_700_000_000_000L)

    @Test
    fun displayListStartsWithFavoritesAndHeaderCountIncludesIt() {
        val user = listOf(userPlaylist("p1", "通勤"), userPlaylist("p2", "健身"))
        val display = playlistsForDisplay(user, favoriteCount = 2)

        // 顶部「N 个播放列表」直接取 playlists.size：内置歌单计入其中。
        assertEquals(3, display.size)
        val first = display.first()
        assertEquals(FAVORITES_PLAYLIST_GUID, first.guid)
        assertEquals("喜爱歌曲", first.name)
        assertEquals(2, first.trackCount)
        assertNull("内置歌单不走服务器封面", first.coverId)
        assertEquals(0L, first.createdAt)

        // 用户自建歌单在其后，顺序不变。
        assertEquals(listOf("p1", "p2"), display.drop(1).map { it.guid })
        // 拼装是纯函数：原始用户歌单列表不被改动（选择器 / 重命名 / 删除仍用它）。
        assertEquals(listOf("p1", "p2"), user.map { it.guid })
    }

    @Test
    fun favoritesIsStillShownAsAnEmptyPlaylist() {
        val display = playlistsForDisplay(emptyList(), favoriteCount = 0)
        assertEquals(1, display.size)
        assertEquals(FAVORITES_PLAYLIST_GUID, display.single().guid)
        assertEquals(0, display.single().trackCount)
    }

    @Test
    fun displayDoesNotDuplicateReservedGuid() {
        val display = playlistsForDisplay(listOf(favoritesPlaylist(9), userPlaylist("p1")), favoriteCount = 2)
        assertEquals(2, display.size)
        assertEquals(FAVORITES_PLAYLIST_GUID, display.first().guid)
        assertEquals(2, display.first().trackCount)
        assertEquals(listOf("p1"), display.drop(1).map { it.guid })
    }

    @Test
    fun pickerExcludesBuiltInFavorites() {
        val picker = playlistsForPicker(listOf(favoritesPlaylist(2), userPlaylist("p1"), userPlaylist("p2")))
        assertEquals(listOf("p1", "p2"), picker.map { it.guid })
        assertFalse(picker.any { isFavoritesPlaylist(it.guid) })

        assertTrue(isFavoritesPlaylist(FAVORITES_PLAYLIST_GUID))
        assertFalse(isFavoritesPlaylist("p1"))
        assertFalse(isFavoritesPlaylist(null))
    }

    @Test
    fun removeInFavoritesPlaylistActsAsUnfavorite() {
        val fav1 = track("f1", favorite = true)
        val fav2 = track("f2", favorite = true)
        val favorites = listOf(fav1, fav2)
        val detailTracks = listOf(fav1, fav2)

        // 移除 = 取消收藏：收藏列表与「喜爱歌曲」详情都剔除该曲，计数同步。
        val favoritesAfter = favoritesAfterUnfavorite(favorites, "f2")
        val tracksAfter = favoritesAfterUnfavorite(detailTracks, "f2")
        assertEquals(listOf("f1"), favoritesAfter.map { it.guid })
        assertEquals(listOf("f1"), tracksAfter.map { it.guid })
        assertEquals(1, favoritesPlaylist(tracksAfter.size).trackCount)

        // 当前播放队列只把 isFavorite 置为 false，曲目本身留在队列里。
        val queue = listOf(fav1, fav2)
        val queueAfter = withFavoriteState(queue, "f2", false)
        assertEquals(listOf("f1", "f2"), queueAfter.map { it.guid })
        assertEquals(listOf(true, false), queueAfter.map { it.isFavorite })

        // 取消不存在的 / 空列表也安全。
        assertEquals(emptyList<String>(), favoritesAfterUnfavorite(emptyList(), "f2").map { it.guid })
        assertEquals(listOf("f1"), favoritesAfterUnfavorite(listOf(fav1), "missing").map { it.guid })
    }

    @Test
    fun favoriteSuccessUpdatesExistingOrAppendsAndUnfavoriteRemoves() {
        val existing = track("f1", favorite = false)
        val added = track("f2", favorite = false)

        // 收藏成功：不在收藏列表里的曲目追加到末尾，并标记为已收藏。
        val afterAdd = favoritesAfterFavorite(listOf(existing), added)
        assertEquals(listOf("f1", "f2"), afterAdd.map { it.guid })
        assertTrue(afterAdd.first { it.guid == "f2" }.isFavorite)

        // 已在收藏里的曲目不重复追加，只改标记。
        val afterFlag = favoritesAfterFavorite(afterAdd, existing.copy(isFavorite = true))
        assertEquals(2, afterFlag.size)
        assertTrue(afterFlag.first { it.guid == "f1" }.isFavorite)

        // 取消收藏后同步剔除；歌单详情内的曲目标记同步也走同一套纯逻辑。
        val afterRemove = favoritesAfterUnfavorite(afterFlag, "f1")
        assertEquals(listOf("f2"), afterRemove.map { it.guid })
        val detailAfter = withFavoriteState(listOf(existing), "f1", false)
        assertFalse(detailAfter.single().isFavorite)
    }
}
