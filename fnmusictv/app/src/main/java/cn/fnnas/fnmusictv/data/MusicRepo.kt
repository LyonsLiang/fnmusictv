package cn.fnnas.fnmusictv.data

import cn.fnnas.fnmusictv.R
import java.util.UUID
import kotlin.random.Random

class MusicRepo(val api: FnApi = FnApi()) {

    private val allTracksCache = mutableMapOf<String, List<Track>>()
    private var homeCache: HomeData? = null

    var playStats: PlayStats? = null

    suspend fun login(base: String, user: String, pass: String): JSONResult {
        return try {
            api.login(base, user, pass)
            val cfg = api.sysConfig()
            FnSession.serverName = cfg.optString("serverName").ifBlank { "飞牛" }
            FnSession.serverVersion = cfg.optString("serverVersion")
            JSONResult.Ok
        } catch (e: FnException) {
            JSONResult.Error(e.message ?: "登录失败")
        } catch (e: Exception) {
            JSONResult.Error("无法连接服务器：${e.message ?: "网络错误"}")
        }
    }

    suspend fun clear() {
        allTracksCache.clear()
        homeCache = null
        runCatching { api.logout() }
    }

    /** 全部专辑（分页取完，不再只取前 200 张）；sort 透传服务端 `/album/list`，null 时用服务端默认。 */
    suspend fun allAlbumsSorted(sort: String?): List<Album> {
        val out = ArrayList<Album>()
        var page = 1
        while (page <= 20) {
            val batch = api.albums(page = page, size = 200, sort = sort)
            out += batch
            if (batch.size < 200) break
            page++
        }
        return out
    }

    /** 全部歌手（分页取完，避免超过单页 200 位时被截断）；sort 直接透传服务端 `/artist/list`。 */
    suspend fun allArtists(sort: String? = null): List<Artist> {
        val out = ArrayList<Artist>()
        var page = 1
        while (page <= 10) {
            val batch = api.artists(page = page, size = 200, sort = sort)
            out += batch
            if (batch.size < 200) break
            page++
        }
        return out
    }

    suspend fun allTracks(sort: String? = null): List<Track> {
        // 按 sort 分开缓存：资料库「歌曲」用服务端排序（/track/list 的 sort 参数），首页等仍用默认顺序。
        val key = sort ?: "default"
        allTracksCache[key]?.let { return it }
        val out = ArrayList<Track>()
        var page = 1
        while (page <= 10) {
            val batch = api.tracks(page = page, size = 200, sort = sort)
            out += batch
            if (batch.size < 200) break
            page++
        }
        allTracksCache[key] = out
        return out
    }

    /** 最近播放：本机播放次数优先，服务端播放历史兜底。 */
    suspend fun recentAlbums(limit: Int = 10): List<Album> {
        val allAlbums = runCatching { api.albums(page = 1, size = 200) }.getOrDefault(emptyList())
        val albumByGuid = allAlbums.associateBy { it.guid }
        val localCounts = playStats?.albumCounts().orEmpty()
        val localLast = playStats?.albumLastPlayed().orEmpty()
        val localTop = localCounts.entries
            .filter { albumByGuid.containsKey(it.key) }
            .sortedWith(
                compareByDescending<Map.Entry<String, Int>> { it.value }
                    .thenByDescending { localLast[it.key] ?: 0L }
            )
            .mapNotNull { albumByGuid[it.key] }
            .take(limit)
        if (localTop.isNotEmpty()) return localTop

        val history = runCatching { api.playHistory(100) }.getOrDefault(emptyList())
        return history
            .mapNotNull { it.album }
            .groupingBy { it.guid }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .mapNotNull { entry -> history.firstOrNull { it.album?.guid == entry.key }?.album }
            .distinctBy { it.guid }
            .take(limit)
    }

    suspend fun home(force: Boolean = false): HomeData {
        homeCache?.let { if (!force) return it }

        val tracks = allTracks()
        val allAlbums = runCatching { api.albums(page = 1, size = 200) }.getOrDefault(emptyList())
        val newAlbums = allAlbums.take(10).ifEmpty { api.albums(page = 1, size = 10) }
        val favorites = runCatching { api.favorites() }.getOrDefault(emptyList())
        val recentAlbums = runCatching { recentAlbums(10) }.getOrDefault(emptyList())
        val recentFallback = if (recentAlbums.isEmpty()) newAlbums.take(10) else recentAlbums

        val picks = if (tracks.size <= 20) tracks.shuffled(Random(System.currentTimeMillis()))
        else tracks.shuffled(Random(System.currentTimeMillis())).take(20)

        val favoriteCovers = favorites.mapNotNull { FnHttp.coverUrl(it.coverId, 600) }.distinct().take(4)
        val newCovers = newAlbums.mapNotNull { FnHttp.coverUrl(it.coverId, 600) }.take(4)
        val heroAccent = 0xFFE23B3B.toInt()

        val hero = buildList {
            add(
                HeroCard(
                    id = "picks",
                    label = "专属推荐",
                    title = "为你精选",
                    subtitle = "",
                    images = picks.mapNotNull { FnHttp.coverUrl(it.coverId, 600) }.distinct().take(4),
                    style = HeroStyle.FullBleed,
                    accent = 0xFFD3512F.toInt(),
                    action = HeroAction.PlayTracks(picks),
                    bgRes = R.drawable.home_hero_bg,
                )
            )
            add(
                HeroCard(
                    id = "favorites",
                    label = "由你制作",
                    title = "喜爱歌曲",
                    subtitle = if (favorites.isEmpty()) "还没有收藏的歌曲" else "收藏的 ${favorites.size} 首歌曲，随时开播。",
                    images = favoriteCovers,
                    style = HeroStyle.Editorial,
                    accent = heroAccent,
                    action = HeroAction.OpenFavorites,
                    artRes = R.drawable.home_star_art,
                )
            )
            // 「更多<歌手>的作品」：随机取曲库里的一张专辑，展示 歌手 / 该歌手的一张专辑 / 歌手名
            val spotlight = allAlbums.filter { it.artists.isNotEmpty() }.randomOrNull()
                ?: allAlbums.randomOrNull()
            val spotlightArtist = spotlight?.artists?.firstOrNull()
            val spotlightName = spotlightArtist?.name ?: spotlight?.artistLine.orEmpty()
            add(
                HeroCard(
                    id = "artistMore",
                    label = if (spotlightName.isBlank()) "更多作品" else "更多${spotlightName}的作品",
                    title = spotlight?.name ?: "暂无专辑",
                    subtitle = spotlightName,
                    images = listOfNotNull(FnHttp.coverUrl(spotlight?.coverId, 800)),
                    style = HeroStyle.CoverPanel,
                    accent = 0xFF8E8E8E.toInt(),
                    action = when {
                        spotlightArtist != null -> HeroAction.OpenArtist(spotlightArtist)
                        spotlight != null -> HeroAction.OpenAlbum(spotlight)
                        else -> HeroAction.OpenNew
                    },
                )
            )
            // 「<歌手>与类似艺人」：随机 3 位有头像的歌手，三个圆形头像 + 主歌手主题色渐变
            val artistPool = runCatching { api.artists(1, 120) }.getOrDefault(emptyList())
                .filter { !it.coverId.isNullOrBlank() }
                .shuffled(Random(System.currentTimeMillis()))
                .take(3)
            if (artistPool.size == 3) {
                val leadArtist = artistPool[0]
                add(
                    HeroCard(
                        id = "artists",
                        label = "${leadArtist.name}参与的作品",
                        title = "${leadArtist.name}与类似艺人",
                        subtitle = "",
                        images = artistPool.mapNotNull { FnHttp.coverUrl(it.coverId, 600) },
                        style = HeroStyle.Artists,
                        accent = 0xFF1B5B86.toInt(),
                        action = HeroAction.OpenArtist(leadArtist),
                    )
                )
            }
            add(
                HeroCard(
                    id = "new",
                    label = "最新发行",
                    title = "新入库专辑",
                    subtitle = newAlbums.firstOrNull()?.name ?: "等待 NAS 入库",
                    images = listOfNotNull(FnHttp.coverUrl(newAlbums.firstOrNull()?.coverId, 800)),
                    style = HeroStyle.FullBleed,
                    accent = 0xFF2E6D8C.toInt(),
                    action = HeroAction.OpenNew,
                )
            )
        }

        val data = HomeData(
            heroCards = hero,
            recentAlbums = recentFallback,
            newAlbums = newAlbums,
            favorites = favorites,
            allTracks = tracks,
        )
        homeCache = data
        return data
    }

    suspend fun favorites(): List<Track> = api.favorites()

    suspend fun historyAlbums(): List<Track> = api.playHistory(100)

    suspend fun album(guid: String): Pair<Album?, List<Track>> {
        val album = api.albumDetail(guid)
        val tracks = api.tracksByAlbum(guid)
        return album to tracks
    }

    suspend fun artist(guid: String): Triple<Artist?, List<Album>, List<Track>> {
        val artist = api.artistDetail(guid)
        val albums = api.albumsByArtist(guid)
        val tracks = api.tracksByArtist(guid)
        return Triple(artist, albums, tracks)
    }

    suspend fun newReleases(): List<Album> = api.albums(page = 1, size = 10)

    suspend fun playlists(): List<Playlist> = api.playlists()

    suspend fun playlist(guid: String): Pair<Playlist?, List<Track>> =
        api.playlistDetail(guid) to api.tracksByPlaylist(guid)

    suspend fun reportsPlay(trackGuid: String) {
        runCatching { api.reportPlay(trackGuid) }
    }
}

sealed interface JSONResult {
    data object Ok : JSONResult
    data class Error(val message: String) : JSONResult
}

object Ids {
    fun deviceId(): String = UUID.randomUUID().toString().replace("-", "")
}
