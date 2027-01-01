package cn.fnnas.fnmusictv.ui

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cn.fnnas.fnmusictv.data.AppUpdateClient
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.Diag
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.HomeData
import cn.fnnas.fnmusictv.data.MusicRepo
import cn.fnnas.fnmusictv.data.JSONResult
import cn.fnnas.fnmusictv.data.SongSortField
import cn.fnnas.fnmusictv.data.favoritesAfterFavorite
import cn.fnnas.fnmusictv.data.favoritesAfterUnfavorite
import cn.fnnas.fnmusictv.data.favoritesPlaylist
import cn.fnnas.fnmusictv.data.isFavoritesPlaylist
import cn.fnnas.fnmusictv.data.playlistsForDisplay
import cn.fnnas.fnmusictv.data.playlistsForPicker
import cn.fnnas.fnmusictv.player.PlayerController
import cn.fnnas.fnmusictv.ui.components.ArtworkTone
import cn.fnnas.fnmusictv.ui.player.FavoriteToast
import cn.fnnas.fnmusictv.ui.player.FavoriteToastKind
import cn.fnnas.fnmusictv.ui.player.PlayerInfoTarget
import cn.fnnas.fnmusictv.ui.screens.AlbumMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Overlay {
    data object NewReleases : Overlay
    data object Library : Overlay
    data object Search : Overlay
    data object Settings : Overlay
    data object Login : Overlay
    data object NowPlaying : Overlay
    data object Queue : Overlay
    data class Album(val guid: String) : Overlay
    data class Artist(val guid: String) : Overlay
    data class Playlist(val guid: String) : Overlay
}

data class AlbumDetail(val album: cn.fnnas.fnmusictv.data.Album?, val tracks: List<cn.fnnas.fnmusictv.data.Track>)
data class ArtistDetail(
    val artist: cn.fnnas.fnmusictv.data.Artist?,
    val albums: List<cn.fnnas.fnmusictv.data.Album>,
    val tracks: List<cn.fnnas.fnmusictv.data.Track>,
)
data class PlaylistDetail(
    val playlist: cn.fnnas.fnmusictv.data.Playlist?,
    val tracks: List<cn.fnnas.fnmusictv.data.Track>,
)

/** 资料库某一节的滚动位置：section = LibrarySection.ordinal。 */
data class LibraryScroll(val section: Int, val index: Int, val offset: Int)

/**
 * 播放页打开前记下的返回落点：播放页是单屏切换（下层页面退出组合树），返回时页面从零重组，
 * 用它还原滚动位置并把焦点放回刚才点播的那一行。
 * - [index] / [offset]：离开时滚动容器的首个可见项位置（Lazy 是 item index + offset；verticalScroll 页 index = 0、offset = 像素）；
 * - [focusKey]：点播的那一行 track guid；从「播放 / 播放全部」钮进播放页时为 null（返回落回按钮本身）。
 */
data class PlayerReturn(val overlay: Overlay?, val index: Int, val offset: Int, val focusKey: String?)

/**
 * 播放页「简介」信息卡从专辑 / 艺人页返回时的恢复快照：
 * - [focus]：返回播放页后信息卡初始聚焦的那颗按钮（就是刚才点开详情的那颗：前往专辑 / 前往艺人页面）。
 * 由 [AppViewModel.playerInfoRestore] 持有；PlayerScreen 首帧按它显示信息卡并请求焦点，
 * 随后通过 onInfoRestoreConsumed 消费（把 [AppViewModel.playerInfoRestore] 置回 null）。
 */
data class PlayerInfoRestore(val focus: PlayerInfoTarget)

/**
 * 从首页点开卡片时的返回快照：被点卡的 key + 离开时的页面纵向滚动 + 四条横向行滚动。
 * 返回首页时 HomeContent 用 `rememberScrollState(initial = ...)` 首帧就停在离开时的位置，
 * 再把焦点放回被点的卡（不再从首页顶部滚过去、也不闪顶栏「主页」白气泡）。
 *
 * [focusKey]：`hero:<HeroCard.id>` / `recent:<album.guid>` / `new:<album.guid>` / `favorite:<track.guid>`；
 * 滚动值都是像素（`ScrollState.value`）。
 */
data class HomeReturn(
    val focusKey: String,
    val pageScroll: Int = 0,
    val heroScroll: Int = 0,
    val recentScroll: Int = 0,
    val newScroll: Int = 0,
    val favoriteScroll: Int = 0,
)

/** 艺人页点开专辑时所在的区块（返回时要按区块找回同一张专辑卡）。 */
enum class ArtistAlbumEntry { Latest, Featured, Row }

/**
 * 从艺人页点开专辑前的返回落点：艺人页整页退出组合树，返回时据此还原滚动位置并把焦点放回点开的那张专辑卡。
 * - [index] / [offset]：离开时艺人页 LazyColumn 的首个可见项位置；
 * - [albumGuid]：点开的那张专辑（返回后焦点落回它）；
 * - [entry]：点开时所在区块（最新发行 / 代表专辑 / 底部「专辑」横排）；
 * - [featuredScroll]：「代表专辑」横排离开时的水平滚动值；
 * - [albumRowIndex] / [albumRowOffset]：底部「专辑」LazyRow 离开时的首项 index / offset。
 */
data class ArtistReturn(
    val index: Int,
    val offset: Int,
    val albumGuid: String,
    val entry: ArtistAlbumEntry,
    val featuredScroll: Int,
    val albumRowIndex: Int,
    val albumRowOffset: Int,
)

/**
 * 打开专辑时的全屏过渡页状态（见 `ui/screens/AlbumSplash.kt`）：
 * - [guid]：正在打开的专辑；只有从列表点开（[AppViewModel.openAlbum]）才会置位，
 *   返回栈恢复专辑、播放页返回都不会经过这里；
 * - [title]：居中显示的专辑名，先同步从手头的专辑摘要里取（取不到为空串，只铺底色，不阻塞打开）；
 * - [tint]：与专辑详情页相同的整屏底色（保留色相压暗，1000px/740 封面取色），后台取到后回填；
 *   null 时过渡页退回 `ArtworkTone.AlbumBackdropFallback`；
 * - [shownAtMs]：置位时刻（`uptimeMillis`，单调时钟，不受系统时间调整影响），
 *   用来保证标题至少显示 1s、详情 5s 未就绪时兜底消失。
 */
data class AlbumSplash(
    val guid: String,
    val title: String,
    val tint: Color?,
    val shownAtMs: Long,
)

/**
 * 打开歌手页时的全屏过渡页状态（见 `ui/screens/ArtistSplash.kt`），与 [AlbumSplash] 完全对称：
 * - [guid]：正在打开的歌手；只有正向进入（[AppViewModel.openArtist]）才会置位，
 *   返回栈恢复歌手页、播放页返回都不会经过这里；
 * - [title]：居中显示的歌手名，先同步从手头的歌手摘要里取（取不到为空串，只铺底色，不阻塞打开），
 *   只从摘要取、不从详情回填；
 * - [tint]：歌手过渡页的整屏底色，由歌手写真经 `ArtworkTone.albumBackdropColor` 取色（保留色相压暗），
 *   后台取到后回填；null 时过渡页退回 `ArtworkTone.AlbumBackdropFallback`；
 * - [shownAtMs]：置位时刻（`uptimeMillis`，单调时钟，不受系统时间调整影响），
 *   用来保证标题至少显示 1s、详情 5s 未就绪时兜底消失。
 */
data class ArtistSplash(
    val guid: String,
    val title: String,
    val tint: Color?,
    val shownAtMs: Long,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val repo = MusicRepo()
    private val diagSeq = java.util.concurrent.atomic.AtomicInteger(0)
    val player = PlayerController(app, viewModelScope)

    // ── 设置页「检查更新」───────────────────────────────────────────────────────────────
    // 设置页入口 → GitHub 最新 Release → 下载并校验 APK → 系统安装器。状态机见 AppUpdateController；
    // 这里只负责持有客户端和把状态暴露给 Compose。检查 / 下载都只在用户点击后触发，不做后台自动检查。
    private val updateClient = AppUpdateClient()
    val updater = AppUpdateController(
        context = app,
        scope = viewModelScope,
        fetchLatest = updateClient::fetchLatest,
        downloadApk = updateClient::download,
    )
    /** null = 更新弹窗未显示；非 null 时 AppRoot 渲染 UpdateDialog。 */
    val updateState: UpdateUiState? get() = updater.state

    /** 设置页「检查更新」行点击入口。 */
    fun checkForUpdates() = updater.check()

    var booting by mutableStateOf(true)
        private set
    var bootError by mutableStateOf<String?>(null)
        private set
    var loggedIn by mutableStateOf(false)
        private set
    var loginBusy by mutableStateOf(false)
        private set
    var loginError by mutableStateOf<String?>(null)
        private set

    /** 登录页是由设置页「账户」打开的（登录成功回首页，返回键回设置页）。 */
    var loginFromSettings by mutableStateOf(false)
        private set

    var home by mutableStateOf<HomeData?>(null)
        private set
    var overlay by mutableStateOf<Overlay?>(null)
    var nav by mutableStateOf(cn.fnnas.fnmusictv.ui.components.NavTarget.Home)
        private set

    /**
     * 播放计数快照（2026-12-28）：每个进程冷启动时拉一次播放历史（[refreshPlayCounts]），
     * 按每首歌在最近历史里出现的次数统计；歌手页「歌曲排行」只读这份快照，进入歌手页不再发网络请求。
     * 空 Map = 没有记录（排行保持原顺序）；退出登录时清空。
     */
    var playCounts by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    /** 播放计数请求序号：退出登录 / 重新登录会自增，旧请求回来时据此丢弃，避免回写过期计数。 */
    private var playCountsRequest = 0

    /**
     * 详情页（专辑 / 歌手 / 歌单）的「上一级」栈：返回键一次只退一级，不再直接回首页。
     * 栈里允许 `null`（上一级是首页）；栈底是打开第一个详情页时所在的那一页。
     */
    private val detailBackStack = ArrayDeque<Overlay?>()

    /** 详情页链接的上一级：根级页按类型还原，详情页保持当前顶栏不变。 */
    private fun navOf(o: Overlay?): cn.fnnas.fnmusictv.ui.components.NavTarget = when (o) {
        null -> cn.fnnas.fnmusictv.ui.components.NavTarget.Home
        Overlay.Library -> cn.fnnas.fnmusictv.ui.components.NavTarget.Library
        Overlay.NewReleases -> cn.fnnas.fnmusictv.ui.components.NavTarget.New
        Overlay.Search -> cn.fnnas.fnmusictv.ui.components.NavTarget.Search
        Overlay.Settings -> cn.fnnas.fnmusictv.ui.components.NavTarget.Settings
        Overlay.NowPlaying -> cn.fnnas.fnmusictv.ui.components.NavTarget.NowPlaying
        else -> nav
    }

    /** 打开详情页：先把当前页压栈，返回键才能回到「上一级」。 */
    private fun openDetail(next: Overlay) {
        detailBackStack.addLast(overlay)
        overlay = next
    }

    var albumDetail by mutableStateOf<AlbumDetail?>(null)
        private set
    /** 专辑过渡页状态（见 [AlbumSplash]）；null = 不显示，由 `AlbumSplash` 组合项在就绪 / 超时后清除。 */
    var albumSplash by mutableStateOf<AlbumSplash?>(null)
        private set
    /** 歌手过渡页状态（见 [ArtistSplash]）；null = 不显示，由 `ArtistSplash` 组合项在就绪 / 超时后清除。 */
    var artistSplash by mutableStateOf<ArtistSplash?>(null)
        private set
    var artistDetail by mutableStateOf<ArtistDetail?>(null)
        private set
    /**
     * 歌手详情请求序号：只采纳最新一次 openArtist 的详情，防止 A 的慢请求在 B 已打开后
     * 迟到回写，覆盖 B 的详情；否则 B 的过渡页会一直等不到「详情就绪」而卡到 5s 兜底。
     */
    private var artistDetailRequest = 0
    var playlistDetail by mutableStateOf<PlaylistDetail?>(null)
        private set
    var detailLoading by mutableStateOf(false)
        private set

    var libraryAlbums by mutableStateOf<List<cn.fnnas.fnmusictv.data.Album>>(emptyList())
        private set
    var libraryArtists by mutableStateOf<List<cn.fnnas.fnmusictv.data.Artist>>(emptyList())
        private set
    var libraryPlaylists by mutableStateOf<List<cn.fnnas.fnmusictv.data.Playlist>>(emptyList())
        private set
    var libraryFavorites by mutableStateOf<List<cn.fnnas.fnmusictv.data.Track>>(emptyList())
        private set

    /**
     * 资料库「播放列表」展示用：内置「喜爱歌曲」固定第一张，后面是 [libraryPlaylists]（原始 NAS 歌单）。
     * 顶部「N 个播放列表」直接取这个列表的大小；「添加到播放列表」选择器仍读 [libraryPlaylists] / [playlistsForPicker]。
     */
    val libraryPlaylistsForDisplay: List<cn.fnnas.fnmusictv.data.Playlist>
        get() = playlistsForDisplay(libraryPlaylists, libraryFavorites.size)

    var libraryRecentAlbums by mutableStateOf<List<cn.fnnas.fnmusictv.data.Album>>(emptyList())
        private set
    var libraryTracks by mutableStateOf<List<cn.fnnas.fnmusictv.data.Track>>(emptyList())

    /** 资料库「歌曲」的排序：字段（添加日期 / 歌曲名）× 方向（升序 / 降序）。 */
    var songSortField by mutableStateOf(SongSortField.AddedAt)
        private set
    var songSortAsc by mutableStateOf(false)
        private set

    /** 切换排序：服务端 `/track/list` 支持 `sort=title,asc` / `createdAt,desc`（见 docs/api.md），
     *  反向（升序）与按歌曲名由客户端在结果上补齐，保证两个方向都真的生效。 */
    fun setSongSort(field: SongSortField, asc: Boolean) {
        songSortField = field
        songSortAsc = asc
        if (!loggedIn) return
        viewModelScope.launch {
            runCatching { libraryTracks = sortedLibraryTracks() }.onFailure { toast = it.message }
        }
    }

    private suspend fun sortedLibraryTracks(): List<cn.fnnas.fnmusictv.data.Track> {
        val serverSort = when (songSortField) {
            SongSortField.AddedAt -> "createdAt,desc"
            SongSortField.Title -> "title,asc"
        }
        val base = repo.allTracks(serverSort)
        return when (songSortField) {
            // 服务端默认按添加日期倒序；升序 = 反转。
            SongSortField.AddedAt -> if (songSortAsc) base.asReversed() else base
            // 歌曲名用中文 Collator 排（拼音序），方向直接生效。
            SongSortField.Title -> {
                val collator = java.text.Collator.getInstance(java.util.Locale.CHINA)
                val asc = base.sortedWith { a, b -> collator.compare(a.title, b.title) }
                if (songSortAsc) asc else asc.asReversed()
            }
        }
    }
    var libraryLoading by mutableStateOf(false)
        private set

    /** 资料库「艺人」的排序：字段（歌手名 / 歌曲数 / 专辑数）× 方向；默认按歌曲数降序。 */
    var artistSortField by mutableStateOf(cn.fnnas.fnmusictv.data.ArtistSortField.TrackCount)
        private set
    var artistSortAsc by mutableStateOf(false)
        private set

    /** 切换艺人排序：服务端 `/artist/list` 原生支持 name / trackCount / albumCount 的升降序，直接透传。 */
    fun setArtistSort(field: cn.fnnas.fnmusictv.data.ArtistSortField, asc: Boolean) {
        artistSortField = field
        artistSortAsc = asc
        if (!loggedIn) return
        viewModelScope.launch {
            runCatching { libraryArtists = repo.allArtists(artistServerSort()) }.onFailure { toast = it.message }
        }
    }

    /** 资料库「专辑」的排序：字段 × 方向；默认按更新日期降序（与服务端 newTrackAddedAt 一致）。 */
    var albumSortField by mutableStateOf(cn.fnnas.fnmusictv.data.AlbumSortField.UpdatedAt)
        private set
    var albumSortAsc by mutableStateOf(false)
        private set

    fun setAlbumSort(field: cn.fnnas.fnmusictv.data.AlbumSortField, asc: Boolean) {
        albumSortField = field
        albumSortAsc = asc
        if (!loggedIn) return
        viewModelScope.launch {
            runCatching { libraryAlbums = sortedLibraryAlbums() }.onFailure { toast = it.message }
        }
    }

    private suspend fun sortedLibraryAlbums(): List<cn.fnnas.fnmusictv.data.Album> {
        val field = albumSortField
        val key = field.serverKey
        if (key != null) {
            // 服务端原生排序：字段,方向 直接透传（newTrackAddedAt / name / artistName / trackCount，两个方向都生效）。
            return repo.allAlbumsSorted("$key,${if (albumSortAsc) "asc" else "desc"}")
        }
        // 发行年份：服务端无可用排序键，取默认列表后按 releaseDate 的年份排；无年份的放最后。
        val base = repo.allAlbumsSorted(null)
        val (withYear, noYear) = base.partition { it.year != null }
        val sorted = withYear.sortedBy { it.year!!.toInt() }
        return (if (albumSortAsc) sorted else sorted.asReversed()) + noYear
    }

    private fun artistServerSort(): String =
        "${artistSortField.serverKey},${if (artistSortAsc) "asc" else "desc"}"

    var searchQuery by mutableStateOf("")
    var searchTracks by mutableStateOf<List<cn.fnnas.fnmusictv.data.Track>>(emptyList())
        private set
    var searchAlbums by mutableStateOf<List<cn.fnnas.fnmusictv.data.Album>>(emptyList())
        private set
    var searchArtists by mutableStateOf<List<cn.fnnas.fnmusictv.data.Artist>>(emptyList())
        private set
    var searching by mutableStateOf(false)
        private set

    /** 资料库当前分区（`LibrarySection.ordinal`：0 最近添加 / 1 播放列表 / 2 艺人 / 3 专辑 / 4 歌曲）。
     *  放在 VM 里而不是页面 `remember`：从专辑 / 歌手 / 歌单返回时要回到原来那一节，
     *  而详情页打开时资料库整页已退出组合树。 */
    var librarySection by mutableStateOf(0)

    /** 从资料库打开详情页时记下是哪一张卡；返回时把焦点放回这张卡（与「双击回顶栏」区分开）。 */
    var libraryFocusKey by mutableStateOf<String?>(null)

    /**
     * 从首页点开卡片（hero 卡 / 最近播放 / 最新发行 / 喜爱歌曲曲目）时记下返回快照（[HomeReturn]：
     * 被点卡的 key + 页面/四条横向行的滚动位置）；返回首页时 HomeContent 按它首帧恢复位置并把焦点放回那张卡。
     *
     * 顶栏换根（[selectNav]）、顶栏「主页」入口（[goHomeByNav]）、双击返回落顶栏（[jumpToTopNav]）、
     * 退出 / 重新登录时清空；关闭 overlay / 关闭播放页回首页时**保留**（那正是需要还原卡片的路径）。
     */
    var homeReturn by mutableStateOf<HomeReturn?>(null)

    /** 资料库打开详情前的滚动位置（分区 + 首项 index/offset）：返回时用它初始化 LazyGrid/List，
     *  避免先画在顶部、再 scrollToItem 造成的画面上下窜动。 */
    var libraryScroll by mutableStateOf<LibraryScroll?>(null)

    /** 从专辑 / 歌手 / 歌单点播进播放页前的返回落点（见 [PlayerReturn]）：播放页关闭后由对应详情页消费并清空。 */
    var playerReturn by mutableStateOf<PlayerReturn?>(null)

    /**
     * 从艺人页点开专辑前的返回落点（见 [ArtistReturn]），按艺人 guid 存：
     * 逐级返回（专辑 → 播放页 → 专辑 → … → 艺人页）时始终保留，回到艺人页后由该页消费并移除。
     */
    var artistReturns by mutableStateOf<Map<String, ArtistReturn>>(emptyMap())

    // —— 简介信息卡跳转的返回恢复（2026-12-31）——

    /**
     * 从播放页简介信息卡打开详情页时的返回上下文：
     * - [overlay]：打开前的那一层（[back] 恢复时还原成它；null = 首页）；
     * - [target]：本次打开的详情页（`Overlay.Album` / `Overlay.Artist`）；
     * - [focus]：返回播放页后信息卡要聚焦的按钮；
     * - [depth]：调用 openAlbum / openArtist 之后 `detailBackStack.size` 的值（目标页所在层）。
     *   back() 只有在「当前 overlay 就是 target 且栈已退到 depth 这一层」时才恢复信息卡；
     *   否则按正常层级退栈（例如从目标页再进艺人、又从艺人点进**同一张**专辑时，
     *   overlay 也等于 target，但那是更深一层，不能误判成回到简介打开的那一页）。
     */
    private data class InfoReturn(
        val overlay: Overlay?,
        val target: Overlay,
        val focus: PlayerInfoTarget,
        val depth: Int,
    )

    /**
     * 简介信息卡从专辑 / 艺人页返回时的恢复状态（公开读）：非 null = 播放页首帧显示信息卡、
     * 焦点落在 [PlayerInfoRestore.focus]；PlayerScreen 消费后通过 onInfoRestoreConsumed 置回 null。
     * 除 back() 恢复信息卡外，任何正常打开播放页 / 换根 / 关闭整页 / 登录退出路径都会清空。
     */
    var playerInfoRestore by mutableStateOf<PlayerInfoRestore?>(null)
    private var infoReturn: InfoReturn? = null

    /** 清掉「从简介跳到详情页」的返回上下文：离开这条返回路径时调用（back 恢复信息卡除外）。 */
    private fun clearInfoReturn() {
        infoReturn = null
        playerInfoRestore = null
    }

    var openPlayer by mutableStateOf(false)
    var toast by mutableStateOf<String?>(null)

    /**
     * 播放页 / 队列页收藏圆钮的右上角提示（2026-12-30 新增）。
     * 点击即写入（乐观更新）；接口失败时回滚星标并改成失败提示；离开播放页 / 切歌 / 进出队列页时清空。
     */
    var favoriteToast by mutableStateOf<FavoriteToast?>(null)
        private set
    private var favoriteToastSeq = 0L

    var dialog by mutableStateOf<DialogState?>(null)

    private var pendingAddTracks: List<String> = emptyList()

    private fun showFavoriteToast(kind: FavoriteToastKind) {
        favoriteToast = FavoriteToast(kind, ++favoriteToastSeq)
    }

    /** 播放页提示立刻收起（切歌 / 进出队列页 / 离开播放页 / 控件销毁时由 UI 调用）。 */
    fun dismissFavoriteToast() {
        if (favoriteToast != null) favoriteToast = null
    }

    fun showAlbumMenu(album: cn.fnnas.fnmusictv.data.Album, tracks: List<cn.fnnas.fnmusictv.data.Track>) {
        val items = mutableListOf(
            MenuItem(
                if (tracks.isNotEmpty() && tracks.all { it.isFavorite }) "取消收藏专辑" else "收藏整张专辑"
            ) {
                val target = !(tracks.isNotEmpty() && tracks.all { it.isFavorite })
                viewModelScope.launch {
                    tracks.forEach { track ->
                        runCatching { repo.api.favorite(track.guid, target) }
                    }
                    albumDetail?.let { d ->
                        albumDetail = d.copy(tracks = d.tracks.map { it.copy(isFavorite = target) })
                    }
                    toast = if (target) "已收藏整张专辑" else "已取消收藏"
                }
            },
            MenuItem("添加到歌单") { showAddToPlaylist(tracks.map { it.guid }) },
            MenuItem("查看歌手") { album.artists.firstOrNull()?.let { openArtist(it.guid) } },
        )
        dialog = DialogState.Menu(album.name, items)
    }

    fun showPlaylistMenu(playlist: cn.fnnas.fnmusictv.data.Playlist) {
        // 内置「喜爱歌曲」不可重命名 / 删除（详情页已隐藏「…」按钮，这里再兜一层）。
        if (isFavoritesPlaylist(playlist.guid)) return
        dialog = DialogState.Menu(
            playlist.name,
            listOf(
                MenuItem("重命名") {
                    dialog = DialogState.Input("重命名歌单", playlist.name, "歌单名称", "保存") { name ->
                        viewModelScope.launch {
                            runCatching { repo.api.playlistRename(playlist.guid, name) }
                            libraryPlaylists = repo.playlists()
                            if (playlistDetail?.playlist?.guid == playlist.guid) {
                                playlistDetail = playlistDetail?.let {
                                    it.copy(playlist = it.playlist?.copy(name = name))
                                }
                            }
                            toast = "已重命名"
                        }
                    }
                },
                MenuItem("删除歌单", danger = true) {
                    viewModelScope.launch {
                        runCatching { repo.api.playlistDelete(playlist.guid) }
                        libraryPlaylists = repo.playlists()
                        if (overlay is Overlay.Playlist && (overlay as Overlay.Playlist).guid == playlist.guid) {
                            // 删掉正在看的歌单：退回到打开它的那一页（资料库），不要直接跳首页。
                            back()
                        }
                        toast = "已删除歌单"
                    }
                },
            ),
        )
    }

    fun showAddToPlaylist(trackGuids: List<String>) {
        if (trackGuids.isEmpty()) return
        pendingAddTracks = trackGuids
        viewModelScope.launch {
            // 选择器只列用户歌单：内置「喜爱歌曲」不在其中（内容本来也来自收藏接口，不是 NAS 歌单）。
            val playlists = playlistsForPicker(runCatching { repo.playlists() }.getOrDefault(emptyList()))
            libraryPlaylists = playlists
            dialog = DialogState.PlaylistPicker(trackGuids, playlists)
        }
    }

    fun showCreatePlaylist() {
        dialog = DialogState.Input("新建歌单", "", "给歌单起个名字", "创建") { name ->
            viewModelScope.launch {
                runCatching { repo.api.playlistCreate(name) }
                    .onSuccess { created ->
                        libraryPlaylists = repo.playlists()
                        if (pendingAddTracks.isNotEmpty() && created != null) {
                            runCatching { repo.api.playlistAddTracks(created.guid, pendingAddTracks) }
                            toast = "已新建歌单并添加 ${pendingAddTracks.size} 首歌曲"
                            pendingAddTracks = emptyList()
                        } else {
                            toast = "已新建歌单"
                        }
                    }
                    .onFailure { toast = "新建失败" }
            }
        }
    }

    fun removeFromPlaylist(playlistGuid: String, track: cn.fnnas.fnmusictv.data.Track) {
        if (isFavoritesPlaylist(playlistGuid)) {
            // 内置「喜爱歌曲」里的「移除」= 取消收藏：写回服务器收藏接口，并同步本地各处状态。
            viewModelScope.launch {
                runCatching { repo.api.favorite(track.guid, false) }
                    .onSuccess {
                        libraryFavorites = favoritesAfterUnfavorite(libraryFavorites, track.guid)
                        playlistDetail = playlistDetail?.let { d ->
                            if (!isFavoritesPlaylist(d.playlist?.guid)) return@let d
                            val tracks = favoritesAfterUnfavorite(d.tracks, track.guid)
                            d.copy(playlist = d.playlist?.copy(trackCount = tracks.size), tracks = tracks)
                        }
                        player.toggleFavoriteState(track.guid, false)
                        toast = "已取消收藏"
                    }
                    .onFailure { toast = "取消收藏失败" }
            }
            return
        }
        viewModelScope.launch {
            runCatching { repo.api.playlistRemoveTracks(playlistGuid, listOf(track.guid)) }
                .onSuccess {
                    playlistDetail = playlistDetail?.let { d ->
                        d.copy(tracks = d.tracks.filterNot { it.guid == track.guid })
                    }
                    toast = "已从歌单移除"
                }
                .onFailure { toast = "移除失败" }
        }
    }

    fun addToPlaylist(playlistGuid: String) {
        val guids = pendingAddTracks
        if (guids.isEmpty()) return
        viewModelScope.launch {
            runCatching { repo.api.playlistAddTracks(playlistGuid, guids) }
                .onSuccess { toast = "已添加 ${guids.size} 首歌曲" }
                .onFailure { toast = "添加失败" }
            pendingAddTracks = emptyList()
        }
    }


    init {
        repo.playStats = cn.fnnas.fnmusictv.data.PlayStats(app)
        viewModelScope.launch {
            // 会话恢复：只认已保存的 token（「保持登录」时才写）。没有 token 就是新用户 → 登录页。
            cn.fnnas.fnmusictv.data.FnSession.accessCode =
                cn.fnnas.fnmusictv.data.Prefs.accessCode.takeIf { it.isNotBlank() }
            val savedToken = cn.fnnas.fnmusictv.data.Prefs.token
            val savedServer = cn.fnnas.fnmusictv.data.Prefs.server
            if (!savedToken.isNullOrBlank() && savedServer.isNotBlank()) {
                cn.fnnas.fnmusictv.data.FnSession.baseUrl = cn.fnnas.fnmusictv.data.FnApi.normalizeBase(savedServer)
                cn.fnnas.fnmusictv.data.FnSession.token = savedToken
                when (repo.api.sessionState()) {
                    cn.fnnas.fnmusictv.data.SessionState.Valid -> {
                        runCatching { home = repo.home(force = true) }
                        if (home != null) {
                            loggedIn = true
                            onLoggedInLibrary()
                            // 2026-12-28：冷启动会话恢复成功后拉一次播放历史，供歌手页「歌曲排行」排序。
                            viewModelScope.launch { refreshPlayCounts() }
                        }
                    }

                    cn.fnnas.fnmusictv.data.SessionState.Unauthorized -> {
                        // token 已失效：留在登录页，保留服务器/账号便于重新登录。
                        cn.fnnas.fnmusictv.data.FnSession.token = null
                        cn.fnnas.fnmusictv.data.Prefs.token = ""
                        loginError = "登录已失效，请重新登录"
                    }

                    cn.fnnas.fnmusictv.data.SessionState.Unreachable -> {
                        // 网络问题不清 token；直接给登录页并提示（重连后可用「保持登录」的密码再登）。
                        loginError = "无法连接 NAS，请检查地址和网络"
                    }
                }
            }
            booting = false
        }
        player.onError = { reason ->
            toast = "无法播放该音频（$reason），可尝试在飞牛音乐里转换格式"
        }
        player.onTrackStarted = { track ->
            val seq = diagSeq.incrementAndGet()
            Diag.i(
                "onTrackStarted#$seq guid=${track.guid} title=${track.title} " +
                    "artist=${track.artistLine} durationMs=${track.durationMs} " +
                    "playerCurrent=${player.current?.guid}"
            )
            repo.playStats?.recordAlbum(track.album?.guid)
            viewModelScope.launch {
                lyrics = emptyList()
                lyricsLoading = true
                // 2026-12-24：服务端歌词拉取+解析（TTML/YRC/LRC）放到后台线程。
                // 之前 rawCall 返回后，解析在调用方的 Main 线程上进行；43 行 TTML 解析可阻塞
                // 主线程 ~0.5s（实测封面流选曲飞回时 Skipped 31 frames + 352ms GC），
                // 直接导致「封面飞回卡顿」。状态赋值仍回到 Main。
                val serverResult = runCatching {
                    withContext(Dispatchers.Default) { repo.api.lyrics(track.guid) }
                }
                serverResult.exceptionOrNull()?.let {
                    Diag.w(
                        "onTrackStarted#$seq lyrics() threw ${it.javaClass.simpleName}: ${it.message}",
                        it,
                    )
                }
                val serverLyrics = serverResult.getOrNull()
                val serverLines = serverLyrics?.lines.orEmpty()
                val serverWorded = cn.fnnas.fnmusictv.data.OnlineLyrics.hasWordTiming(serverLines)
                Diag.i(
                    "onTrackStarted#$seq server result=${when {
                        serverResult.isFailure -> "exception"
                        serverLyrics == null -> "null"
                        else -> "ok"
                    }} lines=${serverLines.size} " +
                        "wordedLines=${serverLines.count { it.words.isNotEmpty() }} " +
                        "words=${serverLines.sumOf { it.words.size }} " +
                        "translatedLines=${serverLines.count { !it.translation.isNullOrBlank() }} " +
                        "hasWordTiming=$serverWorded rawChars=${serverLyrics?.raw?.length ?: 0} " +
                        "playerCurrent=${player.current?.guid} match=${player.current?.guid == track.guid}"
                )
                if (serverLines.isNotEmpty() && player.current?.guid == track.guid) {
                    // 服务端（MusicTag 写入的标签歌词 / 外挂 lrc）先显示，避免等在线源时歌词区空白。
                    lyrics = serverLines
                    lyricsLoading = false
                }
                repo.reportsPlay(track.guid)
                // 2026-12-21 晚（方案 C，混合）：服务端是逐字歌词（YRC/KRC）→ 直接用服务端；
                // 服务端只有行级 LRC 时继续尝试在线逐字源（网易云 YRC → 酷狗 KRC），
                // 拿到逐字就升级为在线版以恢复逐字填充 + 逐词辉光；拿不到则保留服务端 LRC。
                if (serverLines.isNotEmpty() &&
                    serverWorded
                ) {
                    Diag.i("onTrackStarted#$seq decision=server-worded skipOnline")
                    return@launch
                }
                Diag.i(
                    "onTrackStarted#$seq decision=request-online reason=" +
                        (if (serverLines.isEmpty()) "server-empty" else "server-no-word-timing")
                )
                val onlineResult = runCatching { cn.fnnas.fnmusictv.data.OnlineLyrics.fetch(track) }
                onlineResult.exceptionOrNull()?.let {
                    Diag.w(
                        "onTrackStarted#$seq online fetch threw ${it.javaClass.simpleName}: ${it.message}",
                        it,
                    )
                }
                val online = onlineResult.getOrNull()
                val chosen = cn.fnnas.fnmusictv.data.OnlineLyrics.chooseLyrics(serverLines, online)
                val chosenSource = when {
                    chosen.isEmpty() -> "none"
                    chosen === serverLines -> "server"
                    chosen === online -> "online"
                    else -> "unknown"
                }
                Diag.i(
                    "onTrackStarted#$seq online result=${when {
                        onlineResult.isFailure -> "exception"
                        online == null -> "null"
                        else -> "ok"
                    }} lines=${online?.size ?: -1} " +
                        "worded=${online?.let { cn.fnnas.fnmusictv.data.OnlineLyrics.hasWordTiming(it) }} " +
                        "chosenSource=$chosenSource chosenLines=${chosen.size} " +
                        "chosenWorded=${cn.fnnas.fnmusictv.data.OnlineLyrics.hasWordTiming(chosen)} " +
                        "match=${player.current?.guid == track.guid}"
                )
                if (player.current?.guid == track.guid) {
                    if (chosen.isNotEmpty()) lyrics = chosen
                    lyricsLoading = false
                }
            }
        }
        player.setGainLevel(cn.fnnas.fnmusictv.data.Prefs.gainLevel)
    }

    /**
     * 播放页软件增益级别（0 = 关闭，1 级 = 1 dB）。
     * 调整时实时试听，仅在收起胶囊（OK / 返回）时写 Prefs；进程冷启动时由 App.onCreate 清零。
     */
    var gainLevel by mutableStateOf(cn.fnnas.fnmusictv.data.Prefs.gainLevel)
        private set

    /**
     * 增益胶囊展开期间按 ↑/↓ 微调：1 级 = 1 dB，范围 0..20。
     * 只更新实时试听与 UI，不写 Prefs；收起（OK / 返回）时由 [commitGainLevel] 落盘。
     */
    fun stepGainLevel(delta: Int) {
        previewGainLevel(gainLevel + delta)
    }

    /**
     * 实时试听档位设为绝对 [level]（未落盘）：供自动收回回退到展开前档位使用。
     * 不写 Prefs；需要保存时由 [commitGainLevel] 落盘。
     */
    fun previewGainLevel(level: Int) {
        val target = level.coerceIn(0, 20)
        if (target == gainLevel) return
        gainLevel = target
        player.setGainLevel(target)
    }

    /** 收起增益胶囊时保存当前档位；自动收起 / 切封面流不调用。 */
    fun commitGainLevel() {
        cn.fnnas.fnmusictv.data.Prefs.gainLevel = gainLevel
    }

    /** 播放页译文显示开关（默认开；全局持久化）。 */
    var showTranslation by mutableStateOf(cn.fnnas.fnmusictv.data.Prefs.showTranslation)
        private set

    fun toggleTranslation() {
        showTranslation = !showTranslation
        cn.fnnas.fnmusictv.data.Prefs.showTranslation = showTranslation
    }

    /** 播放页歌词显示开关（默认开；全局持久化）。 */
    var showLyrics by mutableStateOf(cn.fnnas.fnmusictv.data.Prefs.showLyrics)
        private set

    fun toggleLyrics() {
        showLyrics = !showLyrics
        cn.fnnas.fnmusictv.data.Prefs.showLyrics = showLyrics
    }

    var lyrics by mutableStateOf<List<cn.fnnas.fnmusictv.data.LyricLine>>(emptyList())
        private set

    /** 歌词仍在加载（播放页显示「歌词加载中」，避免误报「纯音乐」）。 */
    var lyricsLoading by mutableStateOf(false)
        private set

    fun seekBy(deltaMs: Long) = player.seekBy(deltaMs)

    fun seekTo(positionMs: Long) = player.seekTo(positionMs)

    /**
     * 统一播放入口：起播并打开播放页。
     *
     * [title] = 队列来源名（首页卡片/歌单名/专辑名）；null 表示来源没有固定名字，
     * 队列封面流顶部会自动显示当前曲的专辑名。
     */
    fun play(
        tracks: List<cn.fnnas.fnmusictv.data.Track>,
        index: Int = 0,
        title: String? = null,
    ) {
        if (tracks.isEmpty()) return
        // 返回快照只对记下它的那一页有效：从首页 / 搜索等尚未接入快照的入口起播时丢掉旧快照，
        // 避免旧详情页的快照留在 VM 里、之后重进时抢焦点。
        if (playerReturn?.overlay != overlay) playerReturn = null
        // 正常起播（含从简介打开的专辑 / 艺人页里点播放）= 走正常播放页，不再恢复信息卡。
        clearInfoReturn()
        player.playQueue(tracks, index, title = title)
        openPlayer = true
    }

    // ---------------- 登录 ----------------

    /** 登录页初始内容：上次成功的地址/账号、访问码、是否可复用已保存密码、历史记录。 */
    fun loginFormState(): cn.fnnas.fnmusictv.ui.screens.LoginFormState {
        val savedServer = cn.fnnas.fnmusictv.data.Prefs.server
        val savedUser = cn.fnnas.fnmusictv.data.Prefs.username
        return cn.fnnas.fnmusictv.ui.screens.LoginFormState(
            server = displayServer(savedServer),
            username = savedUser,
            accessCode = cn.fnnas.fnmusictv.data.Prefs.accessCode,
            hasSavedPassword = cn.fnnas.fnmusictv.data.Prefs.password.isNotBlank() &&
                savedServer.isNotBlank() && savedUser.isNotBlank(),
            remember = true,
            useHttps = cn.fnnas.fnmusictv.data.ServerAddress.isHttps(savedServer),
            history = cn.fnnas.fnmusictv.data.Prefs.recentLogins().map { (server, user, https) ->
                cn.fnnas.fnmusictv.ui.screens.LoginHistoryEntry(displayServer(server), user, https)
            },
        )
    }

    fun clearLoginHistory() {
        cn.fnnas.fnmusictv.data.Prefs.clearRecentLogins()
        toast = "已清除登录历史"
    }

    /** 设置页「账户」→ 登录页。 */
    fun openLogin() {
        loginFromSettings = true
        loginError = null
        // 进登录页 = 离开当前页面：简介跳转的返回上下文作废（登录失败 / 返回后不能再恢复信息卡）。
        clearInfoReturn()
        overlay = Overlay.Login
    }

    /** 登录页返回：从设置进来的回设置页，启动时的登录页交给系统返回。 */
    fun closeLogin() {
        loginError = null
        loginFromSettings = false
        // 登录页回设置页同样是换根：简介跳转的返回上下文作废（与 openLogin 同口径，兜底）。
        clearInfoReturn()
        overlay = Overlay.Settings
        nav = cn.fnnas.fnmusictv.ui.components.NavTarget.Settings
    }

    fun submitLogin(submission: cn.fnnas.fnmusictv.ui.screens.LoginSubmission) {
        if (loginBusy) return
        val server = cleanServer(submission.server, submission.useHttps)
        if (server.isEmpty()) {
            loginError = "请填写 NAS 地址"
            return
        }
        if (submission.username.isBlank()) {
            loginError = "请填写账号"
            return
        }
        val password = submission.password.ifBlank { savedPasswordFor(server, submission.username) }
        if (password.isBlank()) {
            loginError = "请填写密码"
            return
        }
        loginBusy = true
        loginError = null
        viewModelScope.launch {
            when (val result = repo.login(server, submission.username, password)) {
                is JSONResult.Error -> {
                    loginError = friendlyLoginError(result.message)
                    loginBusy = false
                }

                JSONResult.Ok -> finishLogin(server, submission, password)
            }
        }
    }

    private suspend fun finishLogin(
        server: String,
        submission: cn.fnnas.fnmusictv.ui.screens.LoginSubmission,
        password: String,
    ) {
        cn.fnnas.fnmusictv.data.FnSession.accessCode = submission.accessCode.takeIf { it.isNotBlank() }
        cn.fnnas.fnmusictv.data.Prefs.accessCode = submission.accessCode
        cn.fnnas.fnmusictv.data.Prefs.server = server
        cn.fnnas.fnmusictv.data.Prefs.username = submission.username
        if (submission.remember) {
            cn.fnnas.fnmusictv.data.Prefs.password = password
            cn.fnnas.fnmusictv.data.Prefs.token = cn.fnnas.fnmusictv.data.FnSession.token
        } else {
            cn.fnnas.fnmusictv.data.Prefs.password = ""
            cn.fnnas.fnmusictv.data.Prefs.token = ""
        }
        cn.fnnas.fnmusictv.data.Prefs.addRecentLogin(server, submission.username, server.startsWith("https://", true))
        runCatching { home = repo.home(force = true) }.onFailure { bootError = it.message }
        loginBusy = false
        loginError = null
        bootError = null
        loggedIn = true
        loginFromSettings = false
        // 登录成功 → 回首页（设置页进来的同样回首页）。
        detailBackStack.clear()
        overlay = null
        nav = cn.fnnas.fnmusictv.ui.components.NavTarget.Home
        openPlayer = false
        playerReturn = null
        homeReturn = null
        // 登录成功 = 换根：简介跳转的返回上下文作废（打开的详情页 / 旧 overlay 都不再有效）。
        clearInfoReturn()
        artistReturns = emptyMap()
        onLoggedInLibrary()
        // 2026-12-28：手动登录成功后同样刷新一次播放计数快照（本进程内仅在冷启动 / 登录成功时各拉一次）。
        viewModelScope.launch { refreshPlayCounts() }
    }

    /** 登录失败文案：把服务端错误码翻成用户能懂的话。 */
    private fun friendlyLoginError(message: String): String = when {
        message.contains("120001") || message.contains("Unauthorized", true) ||
            message.contains("未授权") -> "账号或密码错误"
        else -> message
    }

    /** 表单输入 → base URL：默认 http + 5666 端口，手填端口优先（见 [cn.fnnas.fnmusictv.data.ServerAddress]）。 */
    private fun cleanServer(raw: String, useHttps: Boolean): String =
        cn.fnnas.fnmusictv.data.ServerAddress.toBaseUrl(raw, useHttps)

    private fun displayServer(base: String): String =
        cn.fnnas.fnmusictv.data.ServerAddress.toDisplay(base)

    private fun savedPasswordFor(server: String, username: String): String {
        val saved = cn.fnnas.fnmusictv.data.Prefs.password
        if (saved.isBlank()) return ""
        val savedServer = cn.fnnas.fnmusictv.data.Prefs.server
        val normalizedSaved = cn.fnnas.fnmusictv.data.ServerAddress.toBaseUrl(
            cn.fnnas.fnmusictv.data.ServerAddress.toDisplay(savedServer),
            cn.fnnas.fnmusictv.data.ServerAddress.isHttps(savedServer),
        )
        val sameServer = normalizedSaved == server || savedServer.trimEnd('/') == server
        return if (sameServer && username.trim() == cn.fnnas.fnmusictv.data.Prefs.username) saved else ""
    }

    fun logout() {
        viewModelScope.launch {
            repo.clear()
            cn.fnnas.fnmusictv.data.Prefs.password = ""
            cn.fnnas.fnmusictv.data.Prefs.token = ""
            cn.fnnas.fnmusictv.data.Prefs.accessCode = ""
            cn.fnnas.fnmusictv.data.FnSession.token = null
            cn.fnnas.fnmusictv.data.FnSession.accessCode = null
            loggedIn = false
            home = null
            detailBackStack.clear()
            playerReturn = null
            homeReturn = null
            // 退出登录 = 换根：简介跳转的返回上下文作废，避免重新登录后按旧上下文恢复信息卡。
            clearInfoReturn()
            artistReturns = emptyMap()
            // 2026-12-28：退出登录清空播放计数，并让在途的旧请求结果失效（见 [refreshPlayCounts]）。
            playCountsRequest++
            playCounts = emptyMap()
            loginError = null
            loginFromSettings = false
        }
    }

    fun retryHome() {
        viewModelScope.launch {
            bootError = null
            runCatching { home = repo.home(force = true) }
                .onFailure { bootError = it.message }
        }
    }

    private suspend fun loadHome() {
        runCatching { home = repo.home(force = true) }
            .onFailure { bootError = it.message }
    }

    fun selectNav(target: cn.fnnas.fnmusictv.ui.components.NavTarget) {
        // 顶栏导航是「换根」：清掉详情页返回栈，回到资料库一律先落在「最近添加」。
        detailBackStack.clear()
        nav = target
        // 换根后旧详情页的返回快照不再适用（与 libraryFocusKey 同一类清理，避免陈旧快照抢焦点）。
        playerReturn = null
        homeReturn = null
        // 简介跳转的返回上下文同样作废（含「正在播放」直接进播放页那条早退分支）。
        clearInfoReturn()
        artistReturns = emptyMap()
        if (target == cn.fnnas.fnmusictv.ui.components.NavTarget.Library) {
            librarySection = 0
            libraryFocusKey = null
            libraryScroll = null
        }
        // 「正在播放」：有歌时直接进全屏播放页；没有歌时进空态页（参考图：占位板 + 音符），
        // 不再弹提示并把用户送回首页。
        if (target == cn.fnnas.fnmusictv.ui.components.NavTarget.NowPlaying && player.current != null) {
            overlay = null
            openPlayer = true
            return
        }
        overlay = when (target) {
            cn.fnnas.fnmusictv.ui.components.NavTarget.Home -> null
            cn.fnnas.fnmusictv.ui.components.NavTarget.New -> Overlay.NewReleases
            cn.fnnas.fnmusictv.ui.components.NavTarget.Library -> Overlay.Library
            cn.fnnas.fnmusictv.ui.components.NavTarget.NowPlaying -> Overlay.NowPlaying
            cn.fnnas.fnmusictv.ui.components.NavTarget.Search -> Overlay.Search
            cn.fnnas.fnmusictv.ui.components.NavTarget.Settings -> Overlay.Settings
            else -> null
        }
    }

    fun open(overlay: Overlay?) {
        detailBackStack.clear()
        // 换根后旧详情页的返回快照不再适用。
        playerReturn = null
        // 换根（如首页 hero 打开根页）：简介跳转的返回上下文作废。
        clearInfoReturn()
        artistReturns = emptyMap()
        this.overlay = overlay
        if (overlay is Overlay.Library) {
            librarySection = 0
            libraryFocusKey = null
            libraryScroll = null
        }
    }

    fun recentAlbumTracks(album: cn.fnnas.fnmusictv.data.Album) {
        viewModelScope.launch {
            runCatching {
                val (_, tracks) = repo.album(album.guid)
                if (tracks.isNotEmpty()) player.playQueue(tracks, title = album.name)
            }
        }
    }

    fun openAlbum(guid: String) {
        openDetail(Overlay.Album(guid))
        albumDetail = null
        detailLoading = true
        // —— 过渡页（2026-12-20）：从列表点开专辑时先铺一屏实心主题色 + 居中专辑名，详情加载完再切入。
        // 标题 / 封面 id 必须同步拿到，所以从手头已有的专辑摘要列表里按 guid 查（不同入口来源不同）。
        val summary = albumSummary(guid)
        val splash = AlbumSplash(
            guid = guid,
            title = summary?.name.orEmpty(),
            tint = null,
            shownAtMs = SystemClock.uptimeMillis(),
        )
        albumSplash = splash
        // 取色放后台：过渡页必须和专辑详情页用**同一张封面、同一个解码尺寸、同一个取色函数**，
        // 否则小图 / 大图选中的主色色块不同（《完美世界》就是白边 vs 深色主体），两处底色会不一样。
        // 这里和 AlbumScreen.AlbumBackdrop 共用 AlbumMetrics 的 COVER_URL_SIZE / COVER_TARGET_PX 与
        // ArtworkTone.albumBackdropColor，保证同一张封面得到同一个最终底色。
        var tintSeq = 0
        fun requestSplashTint(coverId: String?) {
            if (coverId.isNullOrBlank()) return
            val seq = ++tintSeq
            viewModelScope.launch {
                val tint = runCatching {
                    val bitmap = CoverLoader.load(
                        FnHttp.coverUrl(coverId, AlbumMetrics.COVER_URL_SIZE),
                        AlbumMetrics.COVER_TARGET_PX,
                    )
                    // 取色要缩放 + 逐像素统计，放 Default 线程，别占主线程（与首页封面卡取色一致）。
                    bitmap?.let { withContext(Dispatchers.Default) { ArtworkTone.albumBackdropColor(it) } }
                }.getOrNull()
                // 只在仍是同一次打开、且这是最新一次取色请求时回填：期间用户可能已经返回或重新点了
                // 别的专辑，过期结果不能覆盖新过渡页（同 guid 重新打开时 shownAtMs 不同，同样视为过期）。
                val current = albumSplash
                if (seq == tintSeq && tint != null && current != null &&
                    current.guid == guid && current.shownAtMs == splash.shownAtMs
                ) {
                    albumSplash = current.copy(tint = tint)
                }
            }
        }
        requestSplashTint(summary?.coverId)
        viewModelScope.launch {
            runCatching { repo.album(guid) }
                .onSuccess {
                    val (album, tracks) = it
                    albumDetail = AlbumDetail(album, tracks)
                    // 摘要里封面 id 和详情不一致 / 摘要里没有封面时，用详情封面再取一次，最终仍与详情页一致。
                    if (album?.coverId != summary?.coverId) requestSplashTint(album?.coverId)
                }
                .onFailure {
                    toast = it.message
                }
            detailLoading = false
        }
    }

    /**
     * 播放页「简介」信息卡 →「前往专辑」：记下返回上下文（打开前的 overlay + 目标专辑页 + 信息卡聚焦按钮），
     * 关闭播放页并打开专辑（过渡页 / 取色 / 请求全部沿用 [openAlbum]）；播放不中断。
     * 返回时由 [back] 把播放页恢复出来并恢复信息卡（焦点回到「前往专辑」）；
     * 之后从播放页关闭（openPlayer=false）时露出的还是打开简介前的那一层 [InfoReturn.overlay]。
     * 注意：常规 [openAlbum] 不清 `infoReturn`（嵌套详情返回前不能误清），本函数也不清 `playerReturn`。
     */
    fun openAlbumFromInfo(guid: String) {
        if (guid.isBlank()) return
        // 连点两次（或同一帧重复回调）：第一次已经把当前页开成目标专辑并记下返回上下文；
        // 第二次直接忽略，避免多压一层同 guid 栈（否则关播放页会先落到重复的专辑页，而不是打开简介前那一层）。
        if (infoReturn?.target == Overlay.Album(guid) && overlay == Overlay.Album(guid)) return
        val oldOverlay = overlay
        openPlayer = false
        openAlbum(guid)
        // depth 在 openAlbum 之后取：此时目标页已压栈（打开前的 overlay 也在栈里），
        // back() 只有退到这一层才恢复信息卡（防止从目标页再进更深页时误触发）。
        infoReturn = InfoReturn(
            overlay = oldOverlay,
            target = Overlay.Album(guid),
            focus = PlayerInfoTarget.Album,
            depth = detailBackStack.size,
        )
    }

    /**
     * 收起过渡页：只清「当前这张」。否则先点 A 再点 B 时，A 的计时器 / 取色结果会把 B 的过渡页清掉或改色。
     */
    fun dismissAlbumSplash(guid: String) {
        if (albumSplash?.guid == guid) albumSplash = null
    }

    /**
     * 找专辑摘要（标题 + 封面 id）给过渡页用。打开入口不同，手头的列表也不同：
     * 资料库 / 最近添加 / 搜索 / 歌手页 / 首页（含 hero 卡）/ 当前专辑详情；逐个查，查不到返回 null。
     */
    private fun albumSummary(guid: String): cn.fnnas.fnmusictv.data.Album? =
        libraryAlbums.firstOrNull { it.guid == guid }
            ?: libraryRecentAlbums.firstOrNull { it.guid == guid }
            ?: searchAlbums.firstOrNull { it.guid == guid }
            ?: artistDetail?.albums?.firstOrNull { it.guid == guid }
            ?: home?.let { h -> (h.recentAlbums + h.newAlbums).firstOrNull { it.guid == guid } }
            ?: home?.heroCards?.firstNotNullOfOrNull {
                (it.action as? cn.fnnas.fnmusictv.data.HeroAction.OpenAlbum)?.album?.takeIf { a -> a.guid == guid }
            }
            ?: albumDetail?.album?.takeIf { it.guid == guid }

    /**
     * 拉取最近播放历史并统计每首歌的出现次数，写入 [playCounts]。
     * 只在进程冷启动会话恢复成功 / 手动登录成功后各触发一次（见 init、finishLogin）；失败静默留空。
     */
    private suspend fun refreshPlayCounts() {
        val request = ++playCountsRequest
        val history = runCatching { repo.historyAlbums() }.getOrNull()
        // 请求期间退出登录或重新登录：丢弃旧结果，避免把旧账号 / 过期计数写回。
        if (request != playCountsRequest) return
        if (history == null) {
            playCounts = emptyMap()
            return
        }
        val counts = HashMap<String, Int>(history.size)
        history.forEach { track -> counts[track.guid] = (counts[track.guid] ?: 0) + 1 }
        playCounts = counts
    }

    /**
     * 歌手页「歌曲排行」：按 [playCounts] 快照中每首歌的出现次数降序排序（稳定排序；
     * 没有记录 / 快照为空时保持原顺序），最多取 14 首。
     * 2026-12-28：改为同步读快照——进入歌手页不再发网络请求，冷启动后只拉过一次播放历史。
     */
    fun artistRankedTracks(tracks: List<cn.fnnas.fnmusictv.data.Track>): List<cn.fnnas.fnmusictv.data.Track> {
        if (tracks.isEmpty()) return tracks
        val counts = playCounts
        // sortedByDescending 是稳定排序：次数相同（含都没有记录）时保持曲目原顺序。
        val ranked = if (counts.isEmpty()) tracks else tracks.sortedByDescending { counts[it.guid] ?: 0 }
        return ranked.take(14)
    }

    /**
     * 歌手页「代表专辑」（2026-11-27 改为真实专辑介绍）：
     * - 只挑**带介绍**的专辑（Apple Music 编辑手记，见 [cn.fnnas.fnmusictv.data.AlbumIntroStore]）；
     * - 多于两张时按「guid 哈希」固定取两张——确定性，App 重启 / 重装都不变，纯装饰不跳动；
     * - 没有介绍的艺人不显示这一块（调用方按空列表处理）。
     */
    fun introAlbums(albums: List<cn.fnnas.fnmusictv.data.Album>): List<cn.fnnas.fnmusictv.data.Album> {
        val intros = intros ?: return emptyList()
        return albums
            // 只挑「正文够长」的：Apple 给单曲的一句话简介是真实数据，但撑不起 1210×600 的大卡。
            .filter { intros.hasCardWorthy(it.guid, it.name, it.primaryArtist) }
            .sortedBy { stableRank(it.guid) }
            .take(2)
    }

    /**
     * 歌手页「代表专辑」入口（2026-12-28）：
     * - 陶喆固定为《黑色柳丁》《I'm O.K.》两张（按专辑名匹配，不要求有 Apple Music 编辑手记；
     *   只找到其中一张就只返回找到的那张）；
     * - 其它歌手，以及陶喆两张都没找到时，仍走 [introAlbums]（有 cardWorthy 介绍的哈希取两张）。
     * 简介仍由调用方用 [introOf] 取，没有介绍时卡片自己显示占位文案。
     */
    fun featuredAlbums(
        artist: cn.fnnas.fnmusictv.data.Artist?,
        albums: List<cn.fnnas.fnmusictv.data.Album>,
    ): List<cn.fnnas.fnmusictv.data.Album> {
        if (isTaoZhe(artist, albums)) {
            val pinned = TAOZHE_FEATURED_ALBUM_NAMES.mapNotNull { targetName ->
                val key = featuredAlbumNameKey(targetName)
                albums.firstOrNull { featuredAlbumNameKey(it.name) == key }
            }
            if (pinned.isNotEmpty()) return pinned
        }
        return introAlbums(albums)
    }

    /** 是否陶喆页：优先看艺人名；艺人对象缺失时用专辑艺人兜底（兼容库里偶发的英文名 David Tao）。 */
    private fun isTaoZhe(
        artist: cn.fnnas.fnmusictv.data.Artist?,
        albums: List<cn.fnnas.fnmusictv.data.Album>,
    ): Boolean {
        if (artist != null) return isTaoZheName(artist.name)
        return albums.any { album -> album.artists.any { isTaoZheName(it.name) } }
    }

    private fun isTaoZheName(raw: String): Boolean {
        val name = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFKC)
            .trim()
            .lowercase()
            .filterNot { it.isWhitespace() }
        return name == "陶喆" || name == "davidtao"
    }

    /**
     * 专辑名归一化：兼容全角 / 半角、大小写、直 / 弯撇号、全角句点与空白差异。
     * 当前曲库里两张目标专辑叫「黑色柳丁」「I'm O.K.」，归一化后按名字稳定命中。
     */
    private fun featuredAlbumNameKey(raw: String): String =
        java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFKC)
            .trim()
            .lowercase()
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace('。', '.')
            .filterNot { it.isWhitespace() }

    /** 稳定的伪随机序：同一 guid 永远得到同一个整数，不依赖随机种子。 */
    private fun stableRank(guid: String): Long {
        var h = 1125899906842597L
        for (c in guid) h = 31 * h + c.code
        return h and Long.MAX_VALUE
    }

    /** 已加载的专辑介绍数据（null = 还没加载或加载失败）。 */
    var intros by mutableStateOf<cn.fnnas.fnmusictv.data.AlbumIntroStore.Data?>(null)
        private set

    /** 拉取 / 刷新专辑介绍：启动、登录后各调一次；失败静默，全部走本地缓存。 */
    fun loadAlbumIntros() {
        viewModelScope.launch {
            val ctx: android.content.Context = getApplication()
            cn.fnnas.fnmusictv.data.AlbumIntroStore.ensureLoaded(ctx)?.let { intros = it }
            cn.fnnas.fnmusictv.data.AlbumIntroStore.refresh(ctx)?.let { intros = it }
        }
    }

    /** 某张专辑的介绍（正文优先、摘要兜底），没有返回 null。 */
    fun introOf(album: cn.fnnas.fnmusictv.data.Album): String? =
        intros?.pick(album.guid, album.name, album.primaryArtist)?.body

    fun openArtist(guid: String) {
        // 新进某个艺人页时，该艺人的旧返回快照不再适用（返回路径不经过这里，见 back()）。
        artistReturns = artistReturns - guid
        openDetail(Overlay.Artist(guid))
        artistDetail = null
        detailLoading = true
        // —— 过渡页（2026-12-31）：与 openAlbum 对称，从列表点开歌手时先铺一屏实心主题色 + 居中歌手名，
        // 详情加载完再切入。标题 / 写真 id 必须同步拿到，所以从手头已有的歌手摘要里按 guid 查（不同入口来源不同）。
        val summary = artistSummary(guid)
        val splash = ArtistSplash(
            guid = guid,
            title = summary?.name.orEmpty(),
            tint = null,
            shownAtMs = SystemClock.uptimeMillis(),
        )
        artistSplash = splash
        // 取色放后台：与专辑过渡页同一套（FnHttp.coverUrl + CoverLoader.load + ArtworkTone.albumBackdropColor），
        // 用同样的 1000px 取图 / 740 解码与同一个取色函数（也共用 CoverLoader 缓存键）；
        // 歌手页背景是整屏写真、不是取色底，这里只保证过渡页自身的取色口径与专辑页一致。
        var tintSeq = 0
        fun requestSplashTint(coverId: String?) {
            if (coverId.isNullOrBlank()) return
            val seq = ++tintSeq
            viewModelScope.launch {
                val tint = runCatching {
                    val bitmap = CoverLoader.load(
                        FnHttp.coverUrl(coverId, AlbumMetrics.COVER_URL_SIZE),
                        AlbumMetrics.COVER_TARGET_PX,
                    )
                    // 取色要缩放 + 逐像素统计，放 Default 线程，别占主线程。
                    bitmap?.let { withContext(Dispatchers.Default) { ArtworkTone.albumBackdropColor(it) } }
                }.getOrNull()
                // 只在仍是同一次打开、且这是最新一次取色请求时回填：期间用户可能已经返回或重新点了
                // 别的歌手，过期结果不能覆盖新过渡页（同 guid 重新打开时 shownAtMs 不同，同样视为过期）。
                val current = artistSplash
                if (seq == tintSeq && tint != null && current != null &&
                    current.guid == guid && current.shownAtMs == splash.shownAtMs
                ) {
                    artistSplash = current.copy(tint = tint)
                }
            }
        }
        requestSplashTint(summary?.coverId)
        val detailRequest = ++artistDetailRequest
        viewModelScope.launch {
            runCatching { repo.artist(guid) }
                .onSuccess {
                    if (detailRequest != artistDetailRequest) return@onSuccess
                    artistDetail = ArtistDetail(it.first, it.second, it.third)
                    // 摘要里写真 id 和详情不一致 / 摘要里没有写真时，用详情写真再取一次，最终仍与详情页一致。
                    if (it.first?.coverId != summary?.coverId) requestSplashTint(it.first?.coverId)
                }
                .onFailure {
                    if (detailRequest == artistDetailRequest) toast = it.message
                }
            if (detailRequest == artistDetailRequest) detailLoading = false
        }
    }

    /**
     * 播放页「简介」信息卡 →「前往艺人页面」：与 [openAlbumFromInfo] 完全对称，目标为艺人页，
     * 返回后信息卡焦点回到「前往艺人页面」。空 guid 直接忽略（信息卡按钮不可用时不该走到这里）。
     */
    fun openArtistFromInfo(guid: String) {
        if (guid.isBlank()) return
        // 与 openAlbumFromInfo 同一幂等保护：连点两次不重复压栈。
        if (infoReturn?.target == Overlay.Artist(guid) && overlay == Overlay.Artist(guid)) return
        val oldOverlay = overlay
        openPlayer = false
        openArtist(guid)
        // depth 在 openArtist 之后取：含义与 openAlbumFromInfo 相同（目标页所在层）。
        infoReturn = InfoReturn(
            overlay = oldOverlay,
            target = Overlay.Artist(guid),
            focus = PlayerInfoTarget.Artist,
            depth = detailBackStack.size,
        )
    }

    /**
     * 收起歌手过渡页：只清「当前这位」。否则先点 A 再点 B 时，A 的计时器 / 取色结果会把 B 的过渡页清掉或改色。
     */
    fun dismissArtistSplash(guid: String) {
        if (artistSplash?.guid == guid) artistSplash = null
    }

    /**
     * 找歌手摘要（名字 + 写真 id）给过渡页用。打开入口不同，手头的列表也不同：
     * 资料库 / 搜索 / 首页 hero 卡携带的歌手 / 当前专辑详情 / 当前播放曲目；专辑列表里的 artists 兜底；
     * 逐个查，查不到返回 null（这时过渡页只铺底色、不显示标题；详情回来后正常显示歌手页）。
     * 注：[artistDetail] 在 [openArtist] 一开始就被清空，这里不再查它。
     */
    private fun artistSummary(guid: String): cn.fnnas.fnmusictv.data.Artist? =
        libraryArtists.firstOrNull { it.guid == guid }
            ?: searchArtists.firstOrNull { it.guid == guid }
            ?: home?.heroCards?.firstNotNullOfOrNull {
                (it.action as? cn.fnnas.fnmusictv.data.HeroAction.OpenArtist)?.artist?.takeIf { a -> a.guid == guid }
            }
            ?: albumDetail?.album?.artists?.firstOrNull { it.guid == guid }
            ?: player.current?.artists?.firstOrNull { it.guid == guid }
            // 兜底：专辑列表里的艺人（sequence + flatMap，避免为一次查找把所有专辑的艺人列表都拼出来）。
            ?: libraryRecentAlbums.asSequence().flatMap { it.artists.asSequence() }.firstOrNull { it.guid == guid }
            ?: libraryAlbums.asSequence().flatMap { it.artists.asSequence() }.firstOrNull { it.guid == guid }
            ?: searchAlbums.asSequence().flatMap { it.artists.asSequence() }.firstOrNull { it.guid == guid }

    fun openPlaylist(guid: String) {
        openDetail(Overlay.Playlist(guid))
        playlistDetail = null
        detailLoading = true
        if (isFavoritesPlaylist(guid)) {
            // 内置「喜爱歌曲」：先用已缓存的收藏铺上（避免空屏），再尽量刷新服务器收藏；
            // 刷新失败就保留缓存（收藏为空时也是一个正常的空歌单）。
            val cached = libraryFavorites
            playlistDetail = PlaylistDetail(favoritesPlaylist(cached.size), cached)
            viewModelScope.launch {
                runCatching { repo.favorites() }
                    .onSuccess { favorites ->
                        libraryFavorites = favorites
                        if ((overlay as? Overlay.Playlist)?.guid == guid) {
                            playlistDetail = PlaylistDetail(favoritesPlaylist(favorites.size), favorites)
                        }
                    }
                    .onFailure { toast = it.message }
                if ((overlay as? Overlay.Playlist)?.guid == guid) detailLoading = false
            }
            return
        }
        viewModelScope.launch {
            runCatching { repo.playlist(guid) }
                .onSuccess { playlistDetail = PlaylistDetail(it.first, it.second) }
                .onFailure { toast = it.message }
            detailLoading = false
        }
    }

    private var libraryPending = false
    private var pendingSearch: String? = null

    fun searchWhenReady(q: String) {
        searchQuery = q
        if (!loggedIn) {
            pendingSearch = q
            return
        }
        performSearch(q)
    }

    fun loadLibrary(force: Boolean = false) {
        if (!loggedIn) {
            libraryPending = true
            return
        }
        if (libraryLoading) return
        if (!force && (libraryAlbums.isNotEmpty() || libraryArtists.isNotEmpty())) return
        libraryLoading = true
        viewModelScope.launch {
            runCatching {
                libraryAlbums = sortedLibraryAlbums()
                libraryArtists = repo.allArtists(artistServerSort())
                libraryPlaylists = repo.playlists()
                libraryFavorites = repo.favorites()
                libraryRecentAlbums = repo.recentAlbums(30)
                libraryTracks = sortedLibraryTracks()
            }.onFailure { toast = it.message }
            libraryLoading = false
        }
    }

    private fun onLoggedInLibrary() {
        loadAlbumIntros()
        if (libraryPending) {
            libraryPending = false
            loadLibrary(force = true)
        }
        pendingSearch?.let { q ->
            pendingSearch = null
            performSearch(q)
        }
    }

    private var searchJob: kotlinx.coroutines.Job? = null

    fun performSearch(q: String) {
        searchQuery = q
        searchJob?.cancel()
        if (q.isBlank()) {
            searchTracks = emptyList()
            searchAlbums = emptyList()
            searchArtists = emptyList()
            searching = false
            return
        }
        searching = true
        searchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(320)
            runCatching {
                searchTracks = repo.api.searchTracks(q)
                searchAlbums = repo.api.searchAlbums(q)
                searchArtists = repo.api.searchArtists(q)
            }.onFailure {
                toast = it.message
            }
            searching = false
        }
    }

    fun toggleFavorite(track: cn.fnnas.fnmusictv.data.Track) {
        val target = !track.isFavorite
        // 只给播放页 / 队列页的收藏圆钮用右上角提示卡（见 FavoriteToast.kt）；
        // 其它收藏入口（整张专辑、「喜爱歌曲」移除）仍走各自的底部 toast。
        showFavoriteToast(if (target) FavoriteToastKind.Added else FavoriteToastKind.Removed)
        player.toggleFavoriteState(track.guid, target)
        viewModelScope.launch {
            runCatching { repo.api.favorite(track.guid, target) }
                .onSuccess {
                    // 成功后同步本地收藏（资料库「喜爱歌曲」的列表 / 计数）与正在查看的内置歌单。
                    // 普通用户歌单的详情保持原有行为，不在这里改。
                    libraryFavorites = if (target) {
                        favoritesAfterFavorite(libraryFavorites, track)
                    } else {
                        favoritesAfterUnfavorite(libraryFavorites, track.guid)
                    }
                    playlistDetail = playlistDetail?.let { d ->
                        if (!isFavoritesPlaylist(d.playlist?.guid)) return@let d
                        val tracks = if (target) {
                            favoritesAfterFavorite(d.tracks, track)
                        } else {
                            favoritesAfterUnfavorite(d.tracks, track.guid)
                        }
                        d.copy(playlist = d.playlist?.copy(trackCount = tracks.size), tracks = tracks)
                    }
                }
                .onFailure {
                    // 乐观更新失败要回滚；否则本地星星会与服务器相反，下一次点击还会继续失败。
                    player.toggleFavoriteState(track.guid, track.isFavorite)
                    Diag.w(
                        "toggleFavorite failed guid=${track.guid} target=$target " +
                            "${it.javaClass.simpleName}: ${it.message}"
                    )
                    // 播放页还开着 → 右上角提示换成失败卡；已经离开播放页 → 退回原来的底部 toast。
                    if (openPlayer) {
                        showFavoriteToast(FavoriteToastKind.Failed)
                    } else {
                        // 已离开播放页：右上角提示宿主已经不在了，清掉请求并退回原来的底部 toast。
                        favoriteToast = null
                        toast = "收藏失败"
                    }
                }
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            runCatching { repo.api.playlistCreate(name) }
                .onSuccess {
                    libraryPlaylists = repo.playlists()
                    toast = "已创建歌单"
                }
                .onFailure { toast = "创建失败" }
        }
    }

    fun addToPlaylist(playlistGuid: String, trackGuids: List<String>) {
        viewModelScope.launch {
            runCatching { repo.api.playlistAddTracks(playlistGuid, trackGuids) }
                .onSuccess { toast = "已添加到歌单" }
                .onFailure { toast = "添加失败" }
        }
    }

    /** 「双击返回键 → 回顶部导航栏」的跳转计数（2026-11-25 新增）。
     *  有顶栏的页面观察它把焦点挪到顶栏；无顶栏的整页由 [jumpToTopNav] 直接关闭回上一层。 */
    var navFocusTick by mutableStateOf(0)
        private set

    /** 单击返回键（AppRoot 的 BackHandler 调这个）：详情页退一级（专辑 / 歌手 / 歌单 → 打开它的那一页），
     *  根级页（资料库 / 新发现 / 搜索 / 设置 / 正在播放）回首页。 */
    fun back() {
        // 从简介信息卡打开的专辑 / 艺人页：退到这次打开的那一层时不再继续退栈，而是回到播放页并恢复信息卡
        // （overlay 还原为打开简介前的那一层，信息卡焦点落回刚才点的那颗按钮）。
        // depth 防误判：从目标页再进艺人、又从艺人点进同一张专辑时 overlay 也等于 target，
        // 但那是更深一层，应正常退栈（走下面的原逻辑）。
        val info = infoReturn
        if (info != null && overlay == info.target && detailBackStack.size == info.depth) {
            infoReturn = null
            // 弹掉目标页这层；上一级用记录下来的 overlay（与栈顶一致，但不依赖栈状态）。
            detailBackStack.removeLastOrNull()
            overlay = info.overlay
            nav = navOf(overlay)
            albumSplash = null
            artistSplash = null
            playerInfoRestore = PlayerInfoRestore(info.focus)
            openPlayer = true
            return
        }
        val o = overlay ?: return
        if (o is Overlay.Album || o is Overlay.Artist || o is Overlay.Playlist) {
            if (detailBackStack.isEmpty()) {
                closeOverlay()
            } else {
                overlay = detailBackStack.removeLast()
                nav = navOf(overlay)
            }
        } else {
            closeOverlay()
        }
    }

    /** 双击返回键的落点：顶部导航栏。播放页不参与。
     *  有顶栏的页面（首页 / 资料库 / 新发现 / 搜索 / 设置 / 正在播放空态）→ 让页面自己把焦点挪到顶栏（观察 [navFocusTick]）；
     *  详情页（专辑 / 歌手 / 歌单）→ 先一路退到最近的带顶栏页面（资料库 → 专辑 → 歌手 时直接落到「资料库」），
     *  再让那一页把焦点挪到顶栏。 */
    fun jumpToTopNav() {
        if (openPlayer && player.current != null) return
        // 双击返回的落点是顶栏：无条件清掉「返回时还原卡片焦点」的标记。
        // 否则资料库一回来就把焦点抢回卡片，顶栏滑块反而落到卡片上（两次按键几乎同时到时最明显）；
        // 清空还会让已在等待的还原协程随 LaunchedEffect 的键变化被取消。
        libraryFocusKey = null
        // 简介跳转的返回上下文同样作废：落点是顶栏，不能再把页面 / 焦点带回播放页信息卡。
        clearInfoReturn()
        // 详情页的播放返回快照同样作废：落点是顶栏，返回后不能再把焦点抢回旧行。
        playerReturn = null
        // 首页同样：双击返回的落点是顶栏「主页」，不能再把焦点还原到刚才点开的卡片。
        homeReturn = null
        artistReturns = emptyMap()
        while (overlay is Overlay.Album || overlay is Overlay.Artist || overlay is Overlay.Playlist) {
            if (detailBackStack.isEmpty()) {
                overlay = null
                nav = navOf(null)
                break
            }
            overlay = detailBackStack.removeLast()
            nav = navOf(overlay)
        }
        val o = overlay
        val hasNav = o == null ||
            o is Overlay.Library || o is Overlay.NewReleases || o is Overlay.Search ||
            o is Overlay.Settings || o is Overlay.NowPlaying
        if (hasNav) navFocusTick++ else closeOverlay()
    }

    /**
     * 顶栏「主页」入口（资料库 / 新发现 / 搜索 / 设置等 PageWithNav 根页调用）：
     * 焦点要落在顶栏「主页」，而不是上次点开的首页卡片 —— 先丢掉首页返回快照，再按「关闭 overlay 回首页」走。
     * 只有返回键 / 关闭播放页 / 详情返回才保留 [homeReturn] 还原卡片。
     */
    fun goHomeByNav() {
        homeReturn = null
        // 顶栏「主页」入口 = 换根：简介跳转的返回上下文作废（closeOverlay 内还会再清一次，显式保险）。
        clearInfoReturn()
        closeOverlay()
    }

    fun closeOverlay() {
        detailBackStack.clear()
        // 关闭整页（根级页 / 详情页退到首页）时丢弃播放返回快照，避免陈旧落点。
        playerReturn = null
        // 从简介信息卡打开的详情页到此结束：返回上下文作废（之后同一详情页返回不再恢复信息卡）。
        clearInfoReturn()
        // homeReturn 故意不在这里清：返回键 / 关闭播放页 / 详情返回回首页要还原首页卡片；
        // 顶栏「主页」入口走 goHomeByNav()，先清 homeReturn 再调本函数。
        artistReturns = emptyMap()
        if (overlay is Overlay.Login) {
            if (loginFromSettings) closeLogin() else overlay = null
            return
        }
        overlay = null
        nav = cn.fnnas.fnmusictv.ui.components.NavTarget.Home
        val now = System.currentTimeMillis()
        if (now - lastHomeRefresh > 5_000) {
            lastHomeRefresh = now
            viewModelScope.launch { runCatching { home = repo.home(force = true) } }
        }
    }

    private var lastHomeRefresh = 0L

    private companion object {
        /**
         * 陶喆页「代表专辑」固定两张，按此顺序显示：左《黑色柳丁》、右《I'm O.K.》。
         * 仅按专辑名匹配，不要求有 Apple Music 编辑手记。
         */
        val TAOZHE_FEATURED_ALBUM_NAMES = listOf("黑色柳丁", "I'm O.K.")
    }
}
