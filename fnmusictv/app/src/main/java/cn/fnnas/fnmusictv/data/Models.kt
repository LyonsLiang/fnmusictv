package cn.fnnas.fnmusictv.data

data class Artist(
    val guid: String,
    val name: String,
    val coverId: String?,
    val trackCount: Int = 0,
    val albumCount: Int = 0,
)

data class Album(
    val guid: String,
    val name: String,
    val coverId: String?,
    val releaseDate: String?,
    val artists: List<Artist>,
    val trackCount: Int,
    val createdAt: Long,
) {
    val artistLine: String get() = artists.joinToString("、") { it.name }

    /** 专辑主艺人（服务端 `a` 字段取的就是 album_artist 第一位），用于介绍兜底匹配。 */
    val primaryArtist: String? get() = artists.firstOrNull()?.name
    val year: String? get() = releaseDate?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }
}

data class Track(
    val guid: String,
    val title: String,
    val coverId: String?,
    val album: Album?,
    val artists: List<Artist>,
    val durationMs: Long,
    val trackNo: Int,
    val discNo: Int,
    val isFavorite: Boolean,
    val codec: String? = null,
    val bitrate: Int = 0,
    val sampleRate: Int = 0,
    val bitDepth: Int = 0,
    val channels: Int = 0,
    val sizeBytes: Long = 0,
) {
    val artistLine: String get() = artists.joinToString("、") { it.name }
    val durationText: String
        get() {
            val total = durationMs / 1000
            return "%d:%02d".format(total / 60, total % 60)
        }
    val qualityText: String
        get() {
            if (bitDepth > 0 && sampleRate > 0) {
                val khz = sampleRate / 1000.0
                val k = if (khz == khz.toInt().toDouble()) khz.toInt().toString() else "%.1f".format(khz)
                val kind = if (bitDepth >= 24) "高解析度无损" else "无损"
                return "$kind · $bitDepth 位/$k kHz"
            }
            return if (bitrate > 0) "${bitrate / 1000} kbps" else ""
        }
}

data class Playlist(
    val guid: String,
    val name: String,
    val coverId: String?,
    val trackCount: Int,
    val createdAt: Long,
)

/**
 * 内置「喜爱歌曲」歌单的固定 guid。它不是 NAS 上的真实歌单（`libraryPlaylists` 里不会出现），
 * 而是由本地收藏列表拼出来的默认歌单；用带前缀的值避免与 NAS 生成的 guid 冲突。
 */
const val FAVORITES_PLAYLIST_GUID = "__favorites__"

const val FAVORITES_PLAYLIST_NAME = "喜爱歌曲"

/** 内置「喜爱歌曲」歌单摘要；歌曲内容来自收藏接口（`repo.favorites()`），封面用首页「喜爱歌曲」卡的星形图。 */
fun favoritesPlaylist(trackCount: Int): Playlist = Playlist(
    guid = FAVORITES_PLAYLIST_GUID,
    name = FAVORITES_PLAYLIST_NAME,
    coverId = null,
    trackCount = trackCount,
    createdAt = 0L,
)

fun isFavoritesPlaylist(guid: String?): Boolean = guid == FAVORITES_PLAYLIST_GUID

/**
 * 资料库「播放列表」展示列表：内置「喜爱歌曲」永远第一张（在用户自建歌单之前），
 * 顶部「N 个播放列表」直接取列表大小时自然包含它。用户歌单保持原有顺序。
 */
fun playlistsForDisplay(userPlaylists: List<Playlist>, favoriteCount: Int): List<Playlist> =
    listOf(favoritesPlaylist(favoriteCount)) + userPlaylists.filterNot { isFavoritesPlaylist(it.guid) }

/** 「添加到播放列表」选择器：只列用户歌单，内置「喜爱歌曲」不可选（也不可被重命名 / 删除）。 */
fun playlistsForPicker(playlists: List<Playlist>): List<Playlist> =
    playlists.filterNot { isFavoritesPlaylist(it.guid) }

/** 同步单个曲目的收藏标记（其余曲目原样保留）。 */
fun withFavoriteState(tracks: List<Track>, guid: String, favorite: Boolean): List<Track> =
    tracks.map { if (it.guid == guid) it.copy(isFavorite = favorite) else it }

/** 收藏成功后的收藏列表：已在列表里只改标记，不在则追加到末尾。 */
fun favoritesAfterFavorite(favorites: List<Track>, track: Track): List<Track> =
    if (favorites.any { it.guid == track.guid }) {
        withFavoriteState(favorites, track.guid, true)
    } else {
        favorites + track.copy(isFavorite = true)
    }

/** 取消收藏后的收藏列表（也是内置「喜爱歌曲」详情里的曲目列表）：剔除该曲。 */
fun favoritesAfterUnfavorite(favorites: List<Track>, guid: String): List<Track> =
    favorites.filterNot { it.guid == guid }

data class LyricWord(val startMs: Long, val endMs: Long, val text: String)

/**
 * 一行歌词。[words] 非空时表示这句有**逐字时间轴**（在线源、服务端逐字标签或 Apple Music TTML），
 * 播放页会按词填充；为空时退回「整行线性填充」（服务端只给行级 LRC）。
 */
data class LyricLine(
    val timeMs: Long,
    val text: String,
    val words: List<LyricWord> = emptyList(),
    /** 本行时长（YRC 提供）；0 表示未知，渲染时按下一行推算。 */
    val durationMs: Long = 0,
    /** 译文（在线源 tlyric，按开始时间对齐）；没有则为 null。 */
    val translation: String? = null,
    /** TTML 的演唱者 id（如 v1 / v2）；其他歌词来源为 null。 */
    val agent: String? = null,
    /** TTML agent 的 type（person / group / other）；未声明时为 null。 */
    val agentType: String? = null,
)

data class Lyrics(
    val lines: List<LyricLine>,
    val raw: String,
    val synced: Boolean,
)

/** 服务端 `/music/api/v1/lyric/list` 返回的一个歌词候选（内嵌标签 / 外挂 .lrc / 云端抓取）。 */
data class LyricCandidate(
    val guid: String,
    val source: Int,
    val content: String,
    val isLrc: Boolean,
    val updatedAt: Long,
)

data class HomeData(
    val heroCards: List<HeroCard>,
    val recentAlbums: List<Album>,
    val newAlbums: List<Album>,
    val favorites: List<Track>,
    val allTracks: List<Track>,
)

enum class HeroStyle { FullBleed, Editorial, CoverPanel, Artists }

/** 资料库「歌曲」列表的排序字段（与飞牛服务端 `/track/list` 的 sort 对应：createdAt / title）。 */
enum class SongSortField { AddedAt, Title }

/** 资料库「艺人」的排序字段（与飞牛服务端 `/artist/list` 的 sort 对应：name / trackCount / albumCount，方向两端都支持）。 */
enum class ArtistSortField(val serverKey: String) { Name("name"), TrackCount("trackCount"), AlbumCount("albumCount") }

/**
 * 资料库「专辑」的排序字段。服务端 `/album/list` 原生支持 newTrackAddedAt / name / artistName / trackCount（两个方向都生效）；
 * 「发行年份」服务端没有可用的排序键（releaseDate / year 都回退默认），由客户端按 releaseDate 年份排序。
 */
enum class AlbumSortField(val serverKey: String?) {
    UpdatedAt("newTrackAddedAt"),
    ReleaseYear(null),
    Name("name"),
    ArtistName("artistName"),
    TrackCount("trackCount"),
}

data class HeroCard(
    val id: String,
    val label: String,
    val title: String,
    val subtitle: String,
    val images: List<String>,
    val style: HeroStyle,
    val accent: Int,
    val action: HeroAction,
    /** 本地背景图（drawable 资源 id）；非空时整卡满幅铺它，忽略 images（「专属推荐」卡用 `home_hero_bg`）。 */
    val bgRes: Int? = null,
    /** Editorial 大卡内嵌美术方块的本地 drawable；非空时美术方块铺它，忽略 images（「喜爱歌曲」卡用 `home_star_art`）。 */
    val artRes: Int? = null,
)

sealed interface HeroAction {
    data class PlayTracks(val tracks: List<Track>) : HeroAction
    data class OpenAlbum(val album: Album) : HeroAction
    data class OpenArtist(val artist: Artist) : HeroAction
    data object OpenFavorites : HeroAction
    data object OpenRecent : HeroAction
    data object OpenNew : HeroAction
}
