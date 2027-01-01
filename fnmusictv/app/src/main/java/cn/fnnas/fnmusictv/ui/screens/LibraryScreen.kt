package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.data.AlbumSortField
import cn.fnnas.fnmusictv.data.ArtistSortField
import cn.fnnas.fnmusictv.data.SongSortField
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.data.isFavoritesPlaylist
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.LibraryScroll
import cn.fnnas.fnmusictv.ui.LocalNavHasFocus
import cn.fnnas.fnmusictv.ui.LocalNavUpFocus
import cn.fnnas.fnmusictv.ui.LocalPageFocus
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.player.PlayerFontFamily
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlinx.coroutines.launch

/**
 * 资料库（参考图 05/06/07）。
 *
 * 实测（1920×1080，1dp = 1px）：
 * - 左侧导航：x=36、宽 334、首项顶 193、行高 66、行距 10、文字 29、图标 26；
 * - 内容列起点 x=439、右边距 78（内容宽 1403）；
 * - 专辑网格：4 列，封面 320、列距 41、行距 76（含两行文字）；
 * - 歌曲列表：行高 84、封面 56、标题 x=542、歌手 x=1120、时长右端 1845；
 * - 页面标题 30（y=211 字形），副标题 22。
 */
private enum class LibrarySection(val label: String) {
    Recent("最近添加"),
    Playlists("播放列表"),
    Artists("艺人"),
    Albums("专辑"),
    Songs("歌曲"),
}

@Composable
fun LibraryScreen(vm: AppViewModel) {
    // 当前分区由 VM 持有：从专辑 / 歌手 / 歌单返回时还停在原来那一节
    // （详情页打开时资料库整页已退出组合树，页面内 remember 留不住）。
    // 顶栏进资料库时 selectNav 会把 librarySection 重置为 0 = 最近添加。
    val section = LibrarySection.entries.getOrElse(vm.librarySection) { LibrarySection.Recent }
    // 左栏 → / OK 进内容的「先回顶再聚焦首卡」请求计数：由当前页的 Catalog 消费后清零。
    var enterTick by remember { mutableIntStateOf(0) }
    // 触屏点左栏时焦点未必在左栏（railHasFocus=false）：点按路径置位，让 Catalog 放行一次；
    // 遥控器路径不走它（仍要求左栏持焦，防止旧请求抢焦点）。
    var forceEnter by remember { mutableStateOf(false) }
    val selectSection: (LibrarySection) -> Unit = {
        // 切分区时清掉未消费的请求：否则新 Catalog 会拿着旧计数把焦点从左栏抢进内容（切分区抢焦点）。
        enterTick = 0
        forceEnter = false
        vm.librarySection = it.ordinal
    }
    // 从详情页返回时要把焦点放回「刚才点开的那张卡」，与双击返回落到顶栏区分开。
    val restoreKey = vm.libraryFocusKey
    // 详情页打开时资料库整页退出组合树；返回时按离开前的 index/offset 直接初始化 Lazy 容器，
    // 否则会先画在顶部、60ms 后再 scrollToItem 到目标卡 → 画面上下窜一下。
    val restoreScroll = vm.libraryScroll?.takeIf { restoreKey != null && it.section == section.ordinal }
    val rememberScroll: (Int, Int) -> Unit = { index, offset ->
        vm.libraryScroll = LibraryScroll(section.ordinal, index, offset)
    }
    val onRestored: () -> Unit = {
        vm.libraryFocusKey = null
        vm.libraryScroll = null
    }
    LaunchedEffect(Unit) { vm.loadLibrary() }

    var contextMenu by remember { mutableStateOf<GridMenuState?>(null) }
    // 「歌曲」页右上角排序菜单：状态放在页面级，返回键才能在根节点先关菜单（否则会被当成「内容 → 左栏」）。
    var sortMenuOpen by remember { mutableStateOf(false) }
    LaunchedEffect(section) {
        if (section != LibrarySection.Songs && section != LibrarySection.Artists && section != LibrarySection.Albums) sortMenuOpen = false
    }
    val firstCardFocus = remember { FocusRequester() }

    // 左栏每一项的 requester。注意第一项「最近添加」挂的是 PageWithNav 的 `LocalPageFocus`
    // （顶栏 ↓ 进左栏的落点），所以这一项的对位要用它，不能用自己的新 requester。
    val pageFocus = LocalPageFocus.current
    val railRequesters = remember { LibrarySection.entries.associateWith { FocusRequester() } }
    fun railTargetOf(target: LibrarySection): FocusRequester? =
        if (target == LibrarySection.Recent) pageFocus else railRequesters[target]

    // 返回键分三层退回：内容 → 所属左栏项 → 顶栏（顶栏再按才由 AppRoot 退出资料库）；
    // 右键菜单打开时返回只关菜单。
    // 这里不用 BackHandler：真机上「菜单浮层/输入法在焦点链里」时 BACK 不一定走 OnBackPressed（实测菜单打开后
    // 返回键被上层吃掉、onBackPressed 根本不触发），改为在页面根节点用 onPreviewKeyEvent 显式消费，与登录页同一做法。
    var contentHasFocus by remember { mutableStateOf(false) }
    var railHasFocus by remember { mutableStateOf(false) }
    val navFocus = LocalNavUpFocus.current
    var eatBackKeyUp by remember { mutableStateOf(false) }
    // 2026-12-19：艺人 / 专辑 / 歌曲页表头进滚动容器后，深滚时第一张卡不在组合树里，左栏 → / OK 直接
    // requestFocus(firstCardFocus) 会静默失败（焦点悬空）。用上面的计数通知当前节的 Catalog：
    // 先滚回顶部，再把焦点交给第一张卡（最近添加 / 播放列表同样走这条，顺带修掉旧问题）。
    LaunchedEffect(section) {
        enterTick = 0
        forceEnter = false
    }

    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.key == Key.DirectionRight && event.type == KeyEventType.KeyDown && railHasFocus) {
                    enterTick++
                    return@onPreviewKeyEvent true
                }
                if (railHasFocus && (event.key == Key.DirectionCenter || event.key == Key.Enter)) {
                    // 遥控器 OK：在根节点直接记为「进当前节」，并吃掉按键——不再走左栏 clickable 的 40ms 延迟
                    // （延迟期间焦点若移到别的左栏项，迟到的那次请求会把焦点抢进新节；verifier R9）。
                    if (event.type == KeyEventType.KeyDown) enterTick++
                    return@onPreviewKeyEvent true
                }
                if (railHasFocus && event.key == Key.DirectionLeft && event.type == KeyEventType.KeyDown) {
                    // 左栏按 ←：取消尚未消费的进入请求（→ 后立刻 ← 不应再被 60ms 后的旧请求拉进内容；verifier R12/R13）。
                    enterTick = 0
                    forceEnter = false
                    return@onPreviewKeyEvent false
                }
                if (event.key != Key.Back) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyUp) {
                    val eat = eatBackKeyUp
                    eatBackKeyUp = false
                    return@onPreviewKeyEvent eat
                }
                val handled = when {
                    sortMenuOpen -> {
                        sortMenuOpen = false
                        true
                    }
                    contextMenu != null -> {
                        // 2026-12-19 修 BUG-#3：菜单行随重组消失，但卡片还在原视口里 —— 不再借 enterTick
                        // 回顶聚焦首卡（会丢滚动位置），改为记下打开菜单的那张卡，交 AlbumCatalog 的还原
                        // effect 只聚焦、不滚动地放回焦点。先把打开菜单时记的滚动快照清掉（那份只给
                        // 「前往艺人页面」离开资料库后返回用），让 effect 走「只有 focusKey」分支。
                        contextMenu?.let { menu ->
                            vm.libraryScroll = null
                            vm.libraryFocusKey = menu.album.guid
                        }
                        contextMenu = null
                        true
                    }
                    contentHasFocus -> {
                        railTargetOf(section)?.let { runCatching { it.requestFocus() } }
                        true
                    }
                    railHasFocus -> {
                        navFocus?.let { runCatching { it.requestFocus() } }
                        true
                    }
                    else -> false // 焦点在顶栏：放行，由 AppRoot 关闭资料库回首页
                }
                if (handled) eatBackKeyUp = true
                handled
            }
    ) {
    Row(Modifier.fillMaxSize().background(Palette.Bg)) {
        LibraryRail(
            selected = section,
            onSelect = selectSection,
            requesters = railRequesters,
            rightFocus = firstCardFocus,
            onFocusChange = { focused ->
                railHasFocus = focused
                // 焦点离开左栏（↑ 回顶栏 / 返回 / 已进入内容）：作废尚未消费的请求，避免 60ms 后抢焦点。
                if (!focused) {
                    enterTick = 0
                    forceEnter = false
                }
            },
            // 触屏点左栏：确认仍停在目标节才进（切到别的栏后迟到的点击不再生效）；
            // 遥控器 OK 已在根节点直接处理，不走这里。
            onEnterContent = { target ->
                if (vm.librarySection == target.ordinal) {
                    forceEnter = true
                    enterTick++
                }
            },
        )
        // 内容整体持有焦点时才算「在内容里」：容器用 hasFocus（isFocused 在父节点恒 false）。
        Box(Modifier.weight(1f).onFocusChanged { contentHasFocus = it.hasFocus }) {
            if (vm.libraryLoading && vm.libraryAlbums.isEmpty()) {
                StretchedText(
                    "正在载入曲库…",
                    modifier = Modifier.padding(start = 80.dp, top = 300.dp),
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Palette.TextSecondary),
                )
            } else when (section) {
                // leftFocus = FocusRequester.Cancel（2027-01-01 用户要求）：五节统一——第一列（歌曲列表为每一行）
                // 按 ← 不动、焦点留在卡片，只有返回键才按「内容 → 左栏该节项 → 顶栏」退（见根节点 Key.Back 处理）。
                // 必须显式给 Cancel 而不是 null，否则会退回几何搜索、落到坐标最近的左栏项（旧问题）。
                LibrarySection.Albums -> AlbumCatalog(
                    albums = vm.libraryAlbums,
                    onOpen = { album ->
                        vm.libraryFocusKey = album.guid
                        vm.openAlbum(album.guid)
                    },
                    onMenu = { album, x, y ->
                        // 2026-12-19 修 BUG-#3：打开菜单先清掉可能残留的还原标记（上次还原失败等），
                        // 这样关闭菜单时重新置 key 一定会再次触发还原 effect（同一张卡也不会因 key 值没变而跳过）。
                        vm.libraryFocusKey = null
                        contextMenu = GridMenuState(album, x, y)
                    },
                    firstFocus = firstCardFocus,
                    upFocus = LocalNavUpFocus.current,
                    leftFocus = FocusRequester.Cancel,
                    sortField = vm.albumSortField,
                    sortAsc = vm.albumSortAsc,
                    sortMenuOpen = sortMenuOpen,
                    onSortMenuOpen = { sortMenuOpen = it },
                    onSort = { field, asc -> vm.setAlbumSort(field, asc) },
                    restoreKey = restoreKey,
                    savedScroll = restoreScroll?.let { it.index to it.offset },
                    onScrollSnapshot = rememberScroll,
                    onRestored = onRestored,
                    enterTick = enterTick,
                    onEnterConsumed = {
                        enterTick = 0
                        forceEnter = false
                    },
                    canEnterFocus = { railHasFocus || forceEnter },
                )

                LibrarySection.Recent -> AlbumCatalog(
                    albums = vm.libraryRecentAlbums,
                    onOpen = { album ->
                        vm.libraryFocusKey = album.guid
                        vm.openAlbum(album.guid)
                    },
                    onMenu = { album, x, y ->
                        // 同上（最近添加的卡片菜单与专辑页共用同一套关闭还原逻辑）。
                        vm.libraryFocusKey = null
                        contextMenu = GridMenuState(album, x, y)
                    },
                    firstFocus = firstCardFocus,
                    upFocus = LocalNavUpFocus.current,
                    leftFocus = FocusRequester.Cancel,
                    restoreKey = restoreKey,
                    savedScroll = restoreScroll?.let { it.index to it.offset },
                    onScrollSnapshot = rememberScroll,
                    onRestored = onRestored,
                    enterTick = enterTick,
                    onEnterConsumed = {
                        enterTick = 0
                        forceEnter = false
                    },
                    canEnterFocus = { railHasFocus || forceEnter },
                )

                LibrarySection.Playlists -> PlaylistCatalog(
                    playlists = vm.libraryPlaylistsForDisplay,
                    onOpen = { playlist ->
                        vm.libraryFocusKey = playlist.guid
                        vm.openPlaylist(playlist.guid)
                    },
                    firstFocus = firstCardFocus,
                    upFocus = LocalNavUpFocus.current,
                    leftFocus = FocusRequester.Cancel,
                    restoreKey = restoreKey,
                    savedScroll = restoreScroll?.let { it.index to it.offset },
                    onScrollSnapshot = rememberScroll,
                    onRestored = onRestored,
                    enterTick = enterTick,
                    onEnterConsumed = {
                        enterTick = 0
                        forceEnter = false
                    },
                    canEnterFocus = { railHasFocus || forceEnter },
                )

                LibrarySection.Artists -> ArtistCatalog(
                    artists = vm.libraryArtists,
                    onOpen = { artist ->
                        vm.libraryFocusKey = artist.guid
                        vm.openArtist(artist.guid)
                    },
                    firstFocus = firstCardFocus,
                    upFocus = LocalNavUpFocus.current,
                    leftFocus = FocusRequester.Cancel,
                    sortField = vm.artistSortField,
                    sortAsc = vm.artistSortAsc,
                    sortMenuOpen = sortMenuOpen,
                    onSortMenuOpen = { sortMenuOpen = it },
                    onSort = { field, asc -> vm.setArtistSort(field, asc) },
                    restoreKey = restoreKey,
                    savedScroll = restoreScroll?.let { it.index to it.offset },
                    onScrollSnapshot = rememberScroll,
                    onRestored = onRestored,
                    enterTick = enterTick,
                    onEnterConsumed = {
                        enterTick = 0
                        forceEnter = false
                    },
                    canEnterFocus = { railHasFocus || forceEnter },
                )

                LibrarySection.Songs -> SongCatalog(
                    vm = vm,
                    tracks = vm.libraryTracks,
                    onPlay = { index ->
                        if (vm.libraryTracks.isNotEmpty()) vm.play(vm.libraryTracks, index)
                    },
                    firstFocus = firstCardFocus,
                    upFocus = LocalNavUpFocus.current,
                    leftFocus = FocusRequester.Cancel,
                    sortField = vm.songSortField,
                    sortAsc = vm.songSortAsc,
                    sortMenuOpen = sortMenuOpen,
                    onSortMenuOpen = { sortMenuOpen = it },
                    onSort = { field, asc -> vm.setSongSort(field, asc) },
                    enterTick = enterTick,
                    onEnterConsumed = {
                        enterTick = 0
                        forceEnter = false
                    },
                    canEnterFocus = { railHasFocus || forceEnter },
                )
            }
        }
    }

    contextMenu?.let { menu ->
        AlbumContextMenu(
            state = menu,
            onDismiss = {
                // 2026-12-19 修 BUG-#3：与返回键关闭一致 —— 只把焦点放回打开菜单的那张卡，不滚动、不回顶。
                // 清掉打开菜单时记的滚动快照（那份只给「前往艺人页面」离开资料库后返回用）。
                vm.libraryScroll = null
                vm.libraryFocusKey = menu.album.guid
                contextMenu = null
            },
            onOpenArtist = {
                // 2026-12-19 修 BUG-#3（顺手）：与卡片 OK 进详情一致 —— 记下这张卡，滚动快照在打开菜单时
                // 已由 AlbumCatalog 存好，从歌手页返回资料库时还原滚动位置与焦点；该专辑没有歌手（不跳转）
                // 时也靠这个 key 把焦点交还卡片。这里不能清滚动快照。
                vm.libraryFocusKey = menu.album.guid
                contextMenu = null
                menu.album.artists.firstOrNull()?.let { artist -> vm.openArtist(artist.guid) }
            },
            onToast = { text ->
                vm.toast = text
                // 与返回键 / 点空白关闭同一处理：焦点回原卡、不滚动、不回顶。
                vm.libraryScroll = null
                vm.libraryFocusKey = menu.album.guid
                contextMenu = null
            },
        )
    }
    }
}

/** 网格卡片的菜单锚点（参考图 01：贴着卡片右侧弹出）。 */
private data class GridMenuState(val album: Album, val x: Int, val y: Int)

@Composable
private fun AlbumContextMenu(
    state: GridMenuState,
    onDismiss: () -> Unit,
    onOpenArtist: () -> Unit,
    onToast: (String) -> Unit,
) {
    val panelWidth = 455
    val panelHeight = 470
    val x = (state.x + 360).coerceAtMost(1920 - panelWidth - 24)
    val y = state.y.coerceAtMost(1080 - panelHeight - 24)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x33000000))
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onDismiss() },
    ) {
        Column(
            Modifier
                .offset { androidx.compose.ui.unit.IntOffset(x, y) }
                .width(panelWidth.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xE81C1C1E))
                .padding(12.dp)
                .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {},
        ) {
            val firstRowFocus = remember { FocusRequester() }
            LaunchedEffect(state) {
                repeat(5) { attempt ->
                    kotlinx.coroutines.delay(if (attempt == 0) 120 else 90)
                    runCatching { firstRowFocus.requestFocus() }
                }
            }
            ContextMenuRow("置顶专辑", focusRequester = firstRowFocus) { onToast("已置顶") }
            Spacer(Modifier.height(14.dp))
            ContextMenuRow("从资料库中删除", danger = true) { onToast("已从资料库移除") }
            Spacer(Modifier.height(14.dp))
            ContextMenuRow("添加到播放列表…", trailingChevron = true) { onToast("请选择歌单") }
            Box(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
            ContextMenuRow("播播", dim = true) {}
            ContextMenuRow("最后播放", dim = true) {}
            Box(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
            ContextMenuRow("前往艺人页面") { onOpenArtist() }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    danger: Boolean = false,
    dim: Boolean = false,
    trailingChevron: Boolean = false,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val base = when {
        dim -> Color(0xFF77777A)
        danger -> Color(0xFFFF8A80)
        else -> Color(0xFFEDEDED)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(33.dp))
            .background(if (focused) Color(0xFFEDEDED) else Color.Transparent)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() }
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (focused) Color(0xFF161616) else base
        when {
            label.startsWith("置顶") -> FnIcons.Pin(20.dp, tint)
            label.startsWith("从资料库") -> FnIcons.Trash(20.dp, tint)
            label.startsWith("添加到") -> FnIcons.Plus(20.dp, tint)
            label.startsWith("前往") -> FnIcons.Person(20.dp, tint)
            else -> FnIcons.ListLines(20.dp, tint)
        }
        Spacer(Modifier.width(20.dp))
        StretchedText(
            label,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 26.sp,
                color = if (focused) Color(0xFF161616) else base,
            ),
            modifier = Modifier.weight(1f),
        )
        if (trailingChevron) {
            FnIcons.ChevronRight(18.dp, if (focused) Color(0xFF161616) else base)
        }
    }
}

@Composable
private fun LibraryRail(
    selected: LibrarySection,
    onSelect: (LibrarySection) -> Unit,
    requesters: Map<LibrarySection, FocusRequester>,
    rightFocus: FocusRequester? = null,
    onFocusChange: (Boolean) -> Unit = {},
    // 左栏 OK 进内容：默认走 rightFocus（首卡）；深滚时首卡未组合，改走计数通知当前 Catalog 先回顶部。
    onEnterContent: ((LibrarySection) -> Unit)? = null,
) {
    val navUp = LocalNavUpFocus.current
    val pageFocus = LocalPageFocus.current
    val scope = rememberCoroutineScope()
    // 左栏上下用显式链：最近添加 ↑ → 顶栏，其余项 ↑/↓ 就是「上一项 / 下一项」。
    // 不用几何搜索——栏内项高 66、间距 10，几何结果还稳，但显式链接能保证「歌曲 ↑ 一定到专辑」不会再漂。
    fun railRequesterOf(target: LibrarySection): FocusRequester? =
        if (target == LibrarySection.Recent) pageFocus else requesters[target]
    // 顶栏持有焦点时，顶栏已经有白色焦点气泡：左栏不再画「当前节」深灰胶囊 / 亮字，
    // 同一个界面只保留一个高亮（2026-12-19 用户确认：整栏回默认灰 #BBBBBB），立即切换、不做过渡。
    // 焦点进左栏或右侧内容（卡片 / 排序钮 / 排序菜单）后恢复原规则。
    val navHasFocus = LocalNavHasFocus.current?.value == true
    // 进入资料库时不抢焦点：焦点留在顶栏「资料库」上（滑块不会消失），按 ↓ 才进左栏。
    Column(
        Modifier
            .onFocusChanged { onFocusChange(it.hasFocus) }
            .padding(start = 36.dp, top = 193.dp)
            .width(334.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LibrarySection.entries.forEachIndexed { index, item ->
            val active = item == selected
            val showActive = active && !navHasFocus
            var focused by remember { mutableStateOf(false) }
            val bg = if (focused || showActive) Color(0xFF3B3B3D) else Color.Transparent
            // p2 实测：未选中项约 #BBBBBB；当前节（焦点在右侧内容区时）约 #E0E0E0；
            // 焦点回到左栏时保持深灰胶囊 + 纯白图标/文字（用户确认的当前行为）；
            // 焦点在顶栏时当前节也回到未选中观感（无胶囊、默认灰），避免与顶栏白色气泡叠成两个高亮。
            val fg = when {
                focused -> Color.White
                showActive -> Color(0xFFE0E0E0)
                else -> Color(0xFFBBBBBB)
            }
            val upTarget = if (index == 0) navUp else railRequesterOf(LibrarySection.entries[index - 1])
            val downTarget = LibrarySection.entries.getOrNull(index + 1)?.let { railRequesterOf(it) }
            Row(
                Modifier
                    .width(334.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(33.dp))
                    .background(bg)
                    .then(
                        if (upTarget != null || downTarget != null || rightFocus != null) Modifier.focusProperties {
                            if (upTarget != null) up = upTarget
                            if (downTarget != null) down = downTarget
                            if (rightFocus != null) right = rightFocus
                        } else Modifier
                    )
                    .then(
                        when {
                            index == 0 && pageFocus != null -> Modifier.focusRequester(pageFocus)
                            requesters[item] != null -> Modifier.focusRequester(requesters.getValue(item))
                            else -> Modifier
                        }
                    )
                    .onFocusChanged {
                        focused = it.isFocused
                        // 焦点到哪一节，右侧就显示哪一节：这样按 → 进的永远是「当前菜单对应的内容」。
                        if (it.isFocused && item != selected) onSelect(item)
                    }
                    // OK = 确认进这一节：把焦点送进右侧内容首项（否则「按确定没反应」）。
                    // 稍等一帧再请求：点击（触屏）时这一节的内容可能刚被换上来，requester 还没挂到节点。
                    .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                        onSelect(item)
                        scope.launch {
                            kotlinx.coroutines.delay(40)
                            if (onEnterContent != null) {
                                onEnterContent(item)
                            } else {
                                rightFocus?.let { runCatching { it.requestFocus() } }
                            }
                        }
                    }
                    // 参考 p2：图标左缘 x=58（36+22），图标宽 26，到文字的字形间距 13dp@2x=26px。
                    // 26px 图标盒 + 21px Spacer 让文字布局 x=105（字形 x≈106）。
                    .padding(start = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                    // 新素材已按 26px 预缩放（原图 352×352），density=1 下 1:1 绘制，
                    // 不会整张解码进内存，也不会因为缩小而发虚。
                    Image(
                        painter = painterResource(
                            when (item) {
                                LibrarySection.Recent -> R.drawable.lib_recent
                                LibrarySection.Playlists -> R.drawable.lib_playlist
                                LibrarySection.Artists -> R.drawable.lib_artist
                                LibrarySection.Albums -> R.drawable.lib_album
                                LibrarySection.Songs -> R.drawable.lib_song
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        colorFilter = ColorFilter.tint(fg),
                    )
                }
                Spacer(Modifier.width(20.dp))
                StretchedText(
                    item.label,
                    style = TextStyle(
                        // p2 实测：4 字标签字形宽约 97、高约 23 → PingFang Medium 25sp。
                        fontSize = 25.sp,
                        color = fg,
                        fontFamily = PlayerFontFamily,
                    ),
                )
            }
        }
    }
}

/**
 * 资料库 4 列网格（专辑 / 最近添加 / 艺人 / 播放列表）↑/↓ 的目标索引（2027-01-01 修「第四列快速连按 ↓ 掉到第一列」）。
 *
 * 不再依赖 LazyGrid 的几何焦点搜索：快速连按时下一排还没被组合出来，几何搜索在那一帧找不到落点，
 * 焦点会掉回当前排第一张。这里直接按「索引 ± 列数」算目标，再交给 [rememberLibraryGridVerticalNav]
 * 把目标滚进视口后请求焦点。
 *
 * @param base 当前聚焦（或已排队）的卡片索引
 * @param down true = ↓，false = ↑
 * @param size 卡片总数
 * @return 目标索引；-1 = 不处理（首排 ↑ 交给卡片上的 upFocus；已在首 / 末排则原地不动）
 */
internal fun libraryGridVerticalTarget(base: Int, down: Boolean, size: Int): Int {
    if (base !in 0 until size) return -1
    if (!down) return if (base >= LIB_COLUMNS) base - LIB_COLUMNS else -1
    val next = base + LIB_COLUMNS
    return when {
        next < size -> next
        // 末排不满 4 张时（如 446 张 = 111 排 + 2 张）落到末排最后一张：
        // 与旧几何搜索「就近往下」的结果一致，末排右半边不会变成死路。
        base / LIB_COLUMNS < (size - 1) / LIB_COLUMNS -> size - 1
        else -> -1
    }
}

/**
 * 资料库 4 列网格共用的 ↑/↓ 索引导航（专辑 / 最近添加 / 艺人 / 播放列表）。
 *
 * 用法：在网格的 `onPreviewKeyEvent` 里遇到 ↑/↓ 时调用返回的 `(down) -> Boolean`；
 * 返回 true = 已接管（含已到边界原地不动），false = 不处理（首排 ↑ 交给卡片上的 `upFocus`）。
 *
 * 为什么不用 LazyGrid 默认的几何焦点搜索：快速连按时下一排还没进组合树，几何搜索在那一帧找不到落点，
 * 焦点会掉回当前排第一张。这里按 [libraryGridVerticalTarget] 直接算「索引 ± 4」，
 * 目标还没组合就先 `animateScrollToItem` 把它滚进视口，进组合后立刻 `requestFocus`；
 * 剩余对齐仍交给原来的 `LibraryFocusScrollSpec`（300ms 锚点动画）。
 *
 * @param keys 卡片 key（guid）列表，顺序与网格 items 一致
 * @param gridState 该网格的 `LazyGridState`（网格第 0 项是表头，卡片从 index 1 起）
 * @param cardRequesters 卡片 guid → 该卡自己的 `FocusRequester`（卡片组合时登记）
 * @param focusedKey 当前聚焦卡片的 guid（焦点在网格外时为 null）
 */
@Composable
private fun rememberLibraryGridVerticalNav(
    keys: List<String>,
    gridState: LazyGridState,
    cardRequesters: Map<String, FocusRequester>,
    focusedKey: String?,
): (Boolean) -> Boolean {
    var pendingNav by remember { mutableIntStateOf(-1) }
    LaunchedEffect(pendingNav) {
        val target = pendingNav
        if (target < 0) return@LaunchedEffect
        val key = keys.getOrNull(target) ?: return@LaunchedEffect
        val gridIndex = target + 1
        if (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex }) {
            // 目标排还在组合窗口外：先按锚点动画把它滚进视口；进入组合后立刻请求焦点，
            // 剩下的对齐交给 Compose 的 bringIntoView（与普通换排同一套 spec）。
            val job = launch {
                runCatching {
                    gridState.animateScrollToItem(gridIndex, LIB_VIEWPORT_TOP - LIB_FOCUS_ANCHOR)
                }
            }
            val deadline = System.nanoTime() + 1_000_000_000L
            while (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex } &&
                System.nanoTime() < deadline
            ) {
                withFrameNanos { }
            }
            job.cancel()
        }
        runCatching { cardRequesters[key]?.requestFocus() }
        pendingNav = -1
    }
    // 焦点离开网格（排序钮 / 左栏 / 顶栏 / 排序菜单）时作废未消费的导航目标。
    LaunchedEffect(focusedKey) {
        if (focusedKey == null) pendingNav = -1
    }
    // 排序 / 重排后索引含义变了，作废待处理目标。
    LaunchedEffect(keys.size, keys.firstOrNull(), keys.lastOrNull()) {
        pendingNav = -1
    }
    return { down ->
        val cur = if (focusedKey == null) -1 else keys.indexOf(focusedKey)
        if (cur < 0) {
            false
        } else {
            // 连续按键时从「已排队的目标」继续累加，避免按键丢失。
            val base = if (pendingNav >= 0) pendingNav else cur
            val target = libraryGridVerticalTarget(base, down, keys.size)
            // 首排 ↑ 不归网格管：交给卡片上的 upFocus（排序钮 / 顶栏）。
            if (target < 0 && !down) {
                false
            } else {
                if (target >= 0) pendingNav = target
                true
            }
        }
    }
}

/**
 * 专辑网格（参考 05）：4 列、封面 320、标题与歌手居中。
 * 2026-12-19：「专辑」与「最近添加」共用同一套滚动模型 —— 表头进滚动容器（网格第 0 项，随内容上滚）、
 * 视口顶 132 + 36px 顶部渐隐、焦点行落视口中线 606、首排封面顶 313、封面聚焦 1.15×（只放大封面，文字不缩放并下移 24px）。
 * 传 sortField 的「专辑」页表头 = 专辑 / 计数 + 右上角排序按钮（灰圆底）；不传的「最近添加」表头 = 最近添加 / 计数、无排序钮。
 * 排序菜单（仅专辑页）= 按更新日期 / 按发行年份 / 按专辑名 / 按歌手名 / 按歌曲数 × 升序 / 降序。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun AlbumCatalog(
    albums: List<Album>,
    onOpen: (Album) -> Unit,
    onMenu: (Album, Int, Int) -> Unit = { _, _, _ -> },
    firstFocus: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    sortField: AlbumSortField? = null,
    sortAsc: Boolean = false,
    sortMenuOpen: Boolean = false,
    onSortMenuOpen: (Boolean) -> Unit = {},
    onSort: (AlbumSortField, Boolean) -> Unit = { _, _ -> },
    restoreKey: String? = null,
    savedScroll: Pair<Int, Int>? = null,
    onScrollSnapshot: (Int, Int) -> Unit = { _, _ -> },
    onRestored: () -> Unit = {},
    enterTick: Int = 0,
    onEnterConsumed: () -> Unit = {},
    canEnterFocus: () -> Boolean = { true },
) {
    val sortable = sortField != null
    val headerTitle = if (sortable) "专辑" else "最近添加"
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = savedScroll?.first ?: 0,
        initialFirstVisibleItemScrollOffset = savedScroll?.second ?: 0,
    )
    // 从详情页返回时把焦点放回刚才点开的那张卡（先滚到它，再请求焦点）。
    val restoreFocus = remember { FocusRequester() }
    LaunchedEffect(restoreKey, albums.size) {
        val key = restoreKey ?: return@LaunchedEffect
        val index = albums.indexOfFirst { it.guid == key }
        if (index < 0) return@LaunchedEffect
        // 网格第 0 项是表头，专辑卡从第 1 项起；savedScroll 记录的也是这套坐标。
        val gridIndex = index + 1
        if (savedScroll == null) {
            // 2026-12-19 修 BUG-#3：菜单关闭路径只有 restoreKey、没有滚动快照 —— 目标卡刚持有焦点、
            // 本来就在视口内，只聚焦，不能 scrollToItem + 补偿到锚点（否则菜单一关整页跳一下）。
            // 只有目标确实不在视口（旧逻辑的兜底场景，如列表在别处被重排）才滚到锚点，免得 requestFocus 悬空。
            kotlinx.coroutines.delay(60)
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex }) {
                scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, ALBUM_ROW0_TOP)
                kotlinx.coroutines.delay(80)
            }
        } else {
            // 位置已由 initialFirstVisibleItem* 直接恢复；等首帧布局确认目标仍在视口内，
            // 列表在详情页期间变了（如重新排序）才补一次滚动。
            // 2026-12-19 修 BUG-#3：从歌手页（菜单「前往艺人页面」）返回也带快照，目标在视口内时同样不滚。
            kotlinx.coroutines.delay(80)
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex }) {
                scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, ALBUM_ROW0_TOP)
                kotlinx.coroutines.delay(80)
            }
        }
        runCatching { restoreFocus.requestFocus() }.onSuccess { onRestored() }
    }
    // 左栏 → / OK 进内容：先滚回顶部再聚焦第一张卡（深滚时首卡不在组合树里，直接 requestFocus 会失败）。
    LaunchedEffect(enterTick) {
        if (enterTick <= 0) return@LaunchedEffect
        // 请求发出后用户可能已经 ↑ 回顶栏 / 返回（焦点离开左栏）：此时不能再把焦点送进内容。
        // 加载中发出的请求也会等 Catalog 挂载后走到这里，用同一个守卫判断。
        if (!canEnterFocus()) {
            onEnterConsumed()
            return@LaunchedEffect
        }
        runCatching { gridState.scrollToItem(0) }
        kotlinx.coroutines.delay(60)
        if (canEnterFocus()) runCatching { firstFocus?.requestFocus() }
        onEnterConsumed()
    }
    var focusedAlbum by remember { mutableStateOf<Album?>(null) }
    var focusedX by remember { mutableStateOf(0) }
    var focusedY by remember { mutableStateOf(0) }
    // 每张卡自己的 FocusRequester（用于索引导航）。key = album.guid；
    // 卡片组合时登记，卡片离开组合时不用清（key 不会复用）。
    val cardRequesters = remember { mutableMapOf<String, FocusRequester>() }
    // 2027-01-01 修「第四列快速连按 ↓ 掉到第一列」：↑/↓ 按索引走（见 rememberLibraryGridVerticalNav）。
    val gridVerticalNav = rememberLibraryGridVerticalNav(
        keys = remember(albums) { albums.map { it.guid } },
        gridState = gridState,
        cardRequesters = cardRequesters,
        focusedKey = focusedAlbum?.guid,
    )

    val sortButtonFocus = remember { FocusRequester() }
    val fieldFocus = remember { AlbumSortField.entries.associateWith { FocusRequester() } }
    val ascFocus = remember { FocusRequester() }
    val descFocus = remember { FocusRequester() }
    // 与歌手页同一套：打开菜单落到当前字段；关闭时还回按钮。
    var menuWasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(sortMenuOpen) {
        val field = sortField ?: return@LaunchedEffect
        if (sortMenuOpen) {
            val target = fieldFocus.getValue(field)
            kotlinx.coroutines.delay(30)
            runCatching { target.requestFocus() }
        } else if (menuWasOpen) {
            runCatching { sortButtonFocus.requestFocus() }
        }
        menuWasOpen = sortMenuOpen
    }

    CompositionLocalProvider(LocalBringIntoViewSpec provides LibraryFocusScrollSpec) {
        Box(Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(LIB_COLUMNS),
                state = gridState,
                // 与艺人页同一套几何 —— 网格视口 x=410..1870、y=132..1080，
                // contentPadding(start 29, end 28, top 75, bottom 30) → 表头内容顶 207、卡片 x=439..1842；
                // 表头项下留白 38 → 首排封面顶 313；卡片项下留白 40 → 行距 = 卡片高 + 40（≥ 聚焦文字下移 24）。
                contentPadding = PaddingValues(start = 29.dp, end = 28.dp, top = (LIB_CONTENT_TOP - LIB_VIEWPORT_TOP).dp, bottom = 30.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 40.dp, end = 50.dp, top = LIB_VIEWPORT_TOP.dp)
                    .onPreviewKeyEvent { event ->
                        // 2027-01-01 修「第四列快速连按 ↓ 掉到第一列」：↑/↓ 按索引走，不再靠几何搜索。
                        // 首排 ↑ 仍放行（卡片上有显式 upFocus → 排序钮 / 顶栏）；已到首 / 末排则吃掉按键。
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionDown || event.key == Key.DirectionUp)
                        ) {
                            if (gridVerticalNav(event.key == Key.DirectionDown)) return@onPreviewKeyEvent true
                        }
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Menu) {
                            focusedAlbum?.let { album ->
                                // 2026-12-19 修 BUG-#3：打开菜单先记下当前滚动位置 —— 菜单里「前往艺人页面」
                                // 会离开资料库，回来时按它直接初始化（与卡片 OK 进详情同一机制）；
                                // 菜单关闭路径会在关闭时清掉它（只聚焦不滚动）。
                                onScrollSnapshot(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
                                onMenu(album, focusedX, focusedY)
                            }
                        }
                        false
                    },
                horizontalArrangement = Arrangement.spacedBy(41.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                // 表头（标题 / 计数 / 可选排序钮）：网格第 0 项、跨 4 列，跟着内容一起滚。
                // 与艺人页表头同几何：标题字形 x=441 / 顶 211、计数顶 247；排序钮 x=1773..1838、y=209..274。
                item(key = if (sortable) "album-header" else "recent-header", span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 3.dp)
                            .padding(bottom = 38.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.offset(y = (-1).dp)) {
                            StretchedText(
                                headerTitle,
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            StretchedText(
                                "${albums.size} 张专辑",
                                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF8E8E90)),
                                modifier = Modifier.offset(x = (-1).dp, y = (-1).dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (sortable) {
                            Row(Modifier.offset(y = 1.dp)) {
                                CatalogIconButton(
                                    size = 66.dp,
                                    focusRequester = sortButtonFocus,
                                    // ↑ 回顶栏、↓ 进网格第一位：与艺人 / 歌曲页同一条路径。
                                    upFocus = upFocus,
                                    downFocus = firstFocus,
                                    onClick = { onSortMenuOpen(!sortMenuOpen) },
                                ) { color ->
                                    Image(
                                        painter = painterResource(R.drawable.sort_menu_34),
                                        contentDescription = "排序",
                                        colorFilter = ColorFilter.tint(color),
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                itemsIndexed(albums, key = { _, item -> item.guid }) { index, album ->
                    // 每张卡都挂一个 FocusRequester（索引导航要按 index 直接请求焦点，
                    // 不能只靠首卡 / 还原卡）；首次进入仍用页面传进来的 firstFocus。
                    val ownRequester = remember(album.guid) { FocusRequester() }
                    val cardRequester = when {
                        restoreKey != null && album.guid == restoreKey -> restoreFocus
                        index == 0 && firstFocus != null -> firstFocus
                        else -> ownRequester
                    }
                    cardRequesters[album.guid] = cardRequester
                    Box(Modifier.padding(bottom = ALBUM_ROW_BOTTOM.dp)) {
                        GridAlbumCard(
                            album = album,
                            onOpen = { clicked ->
                                onScrollSnapshot(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
                                onOpen(clicked)
                            },
                            focusRequester = cardRequester,
                            // 专辑页首行 ↑ 先到排序按钮（再 ↑ 才回顶栏）；最近添加首行 ↑ 直接回顶栏。
                            upFocus = if (index < LIB_COLUMNS) (if (sortable) sortButtonFocus else upFocus) else null,
                            // 第一列按 ← 不动（页面传 FocusRequester.Cancel，焦点留在卡片；返回键才回左栏）；
                            // 其余列保持「← 到左边一张卡」。
                            leftFocus = if (index % LIB_COLUMNS == 0) leftFocus else null,
                            // 专辑 / 最近添加统一：封面 1.15× 聚焦（只放大封面、文字不缩放并随封面下移 24px），对齐艺人页。
                            focusScale = 1.15f,
                            coverOnlyFocus = true,
                        ) { focused, x, y ->
                            if (focused) {
                                focusedAlbum = album
                                focusedX = x
                                focusedY = y
                                // 2026-12-20 性能：本排聚焦时预取再往后的两排封面（下一排在上一次聚焦时已预取；
                                // 初始首排时下一排已在视口内、由卡片自己加载）。每换一排只新触发一排 4 张解码，
                                // 等约 180ms 后 ↓ 到该排时已进 LruCache，不会在换排那一帧同时解 4 张 320 封面。
                                prefetchCoverRows(albums, LIB_COLUMNS, index / LIB_COLUMNS + 2, 2, 320) {
                                    FnHttp.coverUrl(it.coverId, 320)
                                }
                            } else if (focusedAlbum?.guid == album.guid) {
                                // 焦点离开卡片（移到排序钮 / 左栏 / 顶栏）时清掉菜单锚点：
                                // 否则在排序钮上按 MENU 会对「上一张聚焦过的专辑」弹出上下文菜单（表头进网格后才可能发生）。
                                focusedAlbum = null
                            }
                        }
                    }
                }
            }
            LibraryTopFade(Modifier.align(Alignment.TopStart))
            if (sortMenuOpen && sortField != null) {
                AlbumSortMenuPanel(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        // 与艺人 / 歌曲页同一高度：顶栏 207 + 标题行约 63 + 8 = 278；右缘与排序圆钮对齐（1920 - 81）。
                        // 排序钮只能滚到顶时聚焦（聚焦会自动滚回顶部），所以菜单锚点仍是固定 278。
                        .padding(top = 278.dp, end = 81.dp),
                    field = sortField,
                    asc = sortAsc,
                    fieldFocus = fieldFocus,
                    ascFocus = ascFocus,
                    descFocus = descFocus,
                    onPick = onSort,
                )
            }
        }
    }
}

/** 专辑排序菜单：五个字段一组、分隔线、升序 / 降序一组（样式同歌手页排序菜单）。 */
@Composable
private fun AlbumSortMenuPanel(
    modifier: Modifier = Modifier,
    field: AlbumSortField,
    asc: Boolean,
    fieldFocus: Map<AlbumSortField, FocusRequester>,
    ascFocus: FocusRequester,
    descFocus: FocusRequester,
    onPick: (AlbumSortField, Boolean) -> Unit,
) {
    val labels = mapOf(
        AlbumSortField.UpdatedAt to "按更新日期",
        AlbumSortField.ReleaseYear to "按发行年份",
        AlbumSortField.Name to "按专辑名",
        AlbumSortField.ArtistName to "按歌手名",
        AlbumSortField.TrackCount to "按歌曲数",
    )
    // 焦点链为一个环：五个字段 → 升序 → 降序 → 回到第一个字段（与歌手页同一规则）。
    val order: List<FocusRequester> = AlbumSortField.entries.map { fieldFocus.getValue(it) } + listOf(ascFocus, descFocus)
    fun upOf(i: Int) = order[(i - 1 + order.size) % order.size]
    fun downOf(i: Int) = order[(i + 1) % order.size]
    Column(
        modifier
            .width(360.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xF21C1C1E))
            .padding(vertical = 10.dp),
    ) {
        AlbumSortField.entries.forEachIndexed { i, f ->
            SortMenuRow(
                label = labels.getValue(f),
                checked = field == f,
                focusRequester = fieldFocus.getValue(f),
                upFocus = upOf(i),
                downFocus = downOf(i),
            ) { onPick(f, asc) }
        }
        Box(
            Modifier
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x22FFFFFF))
        )
        val n = AlbumSortField.entries.size
        SortMenuRow(
            label = "升序",
            checked = asc,
            focusRequester = ascFocus,
            upFocus = upOf(n),
            downFocus = downOf(n),
        ) { onPick(field, true) }
        SortMenuRow(
            label = "降序",
            checked = !asc,
            focusRequester = descFocus,
            upFocus = upOf(n + 1),
            downFocus = downOf(n + 1),
        ) { onPick(field, false) }
    }
}

@Composable
private fun GridAlbumCard(
    album: Album,
    onOpen: (Album) -> Unit,
    focusRequester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    focusScale: Float = 1.06f,
    coverOnlyFocus: Boolean = false,
    onFocusChange: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
) {
    var posX by remember { mutableStateOf(0) }
    var posY by remember { mutableStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    val scale = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (focused) focusScale else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 700f),
        label = "gridAlbum",
    )
    val cover: @Composable () -> Unit = {
        Box(
            Modifier.size(320.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2C2C2E)),
        ) {
            // 320 格：按 320 取图并降采样解码（原来 700 且不降采样 → 417 张专辑各占 4~8MB 位图）
            Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
            if (focused) Box(Modifier.fillMaxSize().background(Color(0x18FFFFFF)))
        }
    }
    val texts: @Composable () -> Unit = {
        Spacer(Modifier.height(19.dp))
        StretchedText(
            album.name,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 25.sp,
                lineHeight = 30.sp,
                color = if (focused) Color.White else Color(0xFFEDEDED),
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(320.dp),
        )
        Spacer(Modifier.height(4.dp))
        StretchedText(
            album.artistLine,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, lineHeight = 29.sp, color = Color(0xFF8E8E90), textAlign = TextAlign.Center),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(320.dp),
        )
    }
    Column(
        Modifier
            .width(320.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || leftFocus != null) Modifier.focusProperties {
                    if (upFocus != null) up = upFocus
                    if (leftFocus != null) left = leftFocus
                } else Modifier
            )
            .onGloballyPositioned { coords ->
                val p = coords.positionInWindow()
                posX = p.x.roundToInt()
                posY = p.y.roundToInt()
            }
            .onFocusChanged {
                focused = it.isFocused
                onFocusChange(it.isFocused, posX, posY)
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                onOpen(album)
            },
    ) {
        // 放大只作用在内容层：焦点节点（本 Column）的 bounds 保持 320×原高，
        // 否则 grid 的 bringIntoView 会按放大后的包围盒滚动，左右换卡时整页上下抖。
        if (coverOnlyFocus) {
            // 专辑页（对齐艺人页）：只放大封面（1.15× → 上下各外扩 24px），标题 / 歌手不缩放、
            // 随封面底边一起下移 24px，保持封面与文字间距（offset 在布局阶段读 scale，不触发重组）。
            Box(
                Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
            ) { cover() }
            Column(
                Modifier.offset { IntOffset(0, ((scale.value - 1f) * 160f * density).roundToInt()) },
            ) { texts() }
        } else {
            // 最近添加：沿用旧版整卡 1.06× 放大。
            Column(Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }) {
                cover()
                texts()
            }
        }
    }
}

// ── 资料库滚动模型（2026-12-19，艺人 / 专辑 / 歌曲三页共用；按 `am素材/资料库效果素材` 三张参考图实测）──
// 参考（Xbox Apple Music）：表头（标题 / 计数 / 排序钮）和内容（网格 / 列表）是同一个滚动整体，一起向上滚；
// 内容滚到 y=132 被裁掉，下面接一条与页面底色相同的渐隐带（132..168，约 36px），所以没有「半圆砍头 / 硬切」；
// 焦点行滚到滚动视口的垂直中线（y=606 = 132 + (1080-132)/2），滚到顶自然夹回 0（表头完整、首排 313 / 歌曲首行 305）。
// 下面这些常数是 1920×1080、1dp=1px 下的实测值；改布局时一起核对。
private const val LIB_COLUMNS = 4
private const val LIB_VIEWPORT_TOP = 132   // 滚动视口顶（上方是顶栏 + 空白；参考里内容在 y≈130 处消失）
private const val LIB_CONTENT_TOP = 207    // 表头内容顶（滚动 0 时）= 132 + contentPadding.top(75)
// 资料库三页（艺人 / 专辑 / 歌曲）共用滚动动画参数：
// 与离线调试页 `_work_tv/album-scroll-animation-lab.html` 导出的 Compose 常量一一对应，
// 调好滑块后把导出值贴回以下 6 个常量即可（真机行为只改这一处）。
private const val LIB_FOCUS_ANCHOR_RATIO = 0.5f   // 焦点行顶 = 视口高度 × 0.5（默认视口中线）
private const val LIB_SCROLL_DURATION_MS = 300
private const val LIB_SCROLL_CURVE_X1 = 0.4f
private const val LIB_SCROLL_CURVE_Y1 = 1f
private const val LIB_SCROLL_CURVE_X2 = 0f
private const val LIB_SCROLL_CURVE_Y2 = 1f
private val LIB_FOCUS_ANCHOR =
    LIB_VIEWPORT_TOP + ((1080 - LIB_VIEWPORT_TOP) * LIB_FOCUS_ANCHOR_RATIO).toInt()   // 默认 606
private const val LIB_FADE_HEIGHT = 36     // 顶部背景色渐隐带高度
private const val ARTIST_ROW0_TOP = 313    // 艺人首排头像顶（滚动 0 时）= 207 + 表头 68 + 下留白 38
private const val ALBUM_ROW0_TOP = 313     // 专辑 / 最近添加首排封面顶（滚动 0 时）= 207 + 表头 68 + 下留白 38
private const val PLAYLIST_ROW0_TOP = 313  // 播放列表首排封面顶（滚动 0 时）= 207 + 表头 68 + 下留白 38
private const val ALBUM_ROW_BOTTOM = 40    // 专辑卡片项下留白：行距 = 卡片高 + 40（给聚焦时文字下移 24 留余量）
private const val SONG_HEADER_BOTTOM = 31  // 歌曲表头下留白：首行行顶 = 207 + 表头 67 + 31 = 305

/**
 * 资料库三页共用的焦点滚动策略：焦点项滚到滚动视口的垂直中线（参考实测焦点行顶 y=606），
 * 而不是 Compose 在 Leanback 上默认的 30% 位置。
 * 实测（艺人页真机）：
 * - 焦点换排时总会按这个距离把焦点项滚到 606（首排 / 排序钮由滚动边界夹回 0 → 表头完整）；
 * - 详情返回走 savedScroll 初始化 + restoreFocus 时，目标就在原位置，不会再触发滚动（前后截图 sha256 一致）。
 */
private object LibraryFocusScrollSpec : BringIntoViewSpec {
    // 2026-12-20 性能：换排滚动加回过渡动画。真机 framestats 实测这台电视每帧有约 15ms 的固定开销
    //（vsync 唤醒 + 合成上屏），App 自己的工作只有 5~6ms；瞬跳把整段位移压进 1~2 帧，这几帧 UI 工作
    // 峰值 11ms、整帧 30ms+，前后帧一快一慢才被看成「卡」。改成 300ms 的 tween：位移摊到约 17 个轻帧上，
    // 帧节奏均匀（顶栏胶囊滑动的对照实验已证明均匀节奏在这台机器上观感丝滑）。连按时 Compose 会用新目标
    // 取消旧动画、从当前位置继续，不会吞键（与 E04 时期手动 animateScrollToItem 吞键的机制不同）。
    override val scrollAnimationSpec: androidx.compose.animation.core.AnimationSpec<Float> =
        androidx.compose.animation.core.tween(
            durationMillis = LIB_SCROLL_DURATION_MS,
            easing = androidx.compose.animation.core.CubicBezierEasing(
                LIB_SCROLL_CURVE_X1,
                LIB_SCROLL_CURVE_Y1,
                LIB_SCROLL_CURVE_X2,
                LIB_SCROLL_CURVE_Y2,
            ),
        )

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val target = containerSize * LIB_FOCUS_ANCHOR_RATIO
        // 目标项比「容器一半」还高时退回 Pivot 的兜底：贴齐容器末端。
        val anchor = if (containerSize - target >= size) target else (containerSize - size).coerceAtLeast(0f)
        return offset - anchor
    }
}

/**
 * 详情返回兜底（没有存档滚动位置 / 目标不在原视口 / 列表在详情页期间被重排）：把网格第 [gridIndex] 项
 * （即第 [row] 排）滚到参考位置 —— 首排 [row0Top]、其余排焦点锚点 606。
 *
 * 不用 `scrollToItem(index, 负偏移)`：偏移语义实测反直觉、受 contentPadding 影响，负值行为也不可靠。
 * 改为「先 `scrollToItem` 定位 → 等一帧读真实布局 → 一次性 `scrollBy` 补偿差额」，与
 * `PlayerQueueFlow.centerOnItemInstant` 同一做法；目标和视口都按绝对 y 换算，不依赖 contentPadding 的坐标约定。
 */
private suspend fun scrollLibraryRowToAnchor(
    state: LazyGridState,
    gridIndex: Int,
    row: Int,
    row0Top: Int,
) {
    runCatching { state.scrollToItem(gridIndex) }
    withFrameNanos { }
    val info = state.layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == gridIndex } ?: return
    val targetAbs = if (row <= 0) row0Top else LIB_FOCUS_ANCHOR
    // item.offset 以内容起点为 0；有 contentPadding.top 时 viewportStartOffset = -paddingTop，
    // 内容起点的绝对 y = 视口顶 132 - viewportStartOffset（= 207）。目标 offset = 目标绝对 y - 内容起点 y。
    val contentTopAbs = LIB_VIEWPORT_TOP - info.viewportStartOffset
    val targetOffset = targetAbs - contentTopAbs
    val delta = item.offset.y - targetOffset
    if (kotlin.math.abs(delta) > 1) runCatching { state.scrollBy(delta.toFloat()) }
}

/**
 * 2026-12-20 性能：资料库网格 / 歌曲列表换排时，提前把后面几排的封面解码进 [CoverLoader] 的 LruCache。
 *
 * 之前卡片第一次进入视口才解码：换排时滚动动画把下一排带进视口的那一帧要同时解码 4 张 320 封面
 * （真机实测 66~83ms 尖峰）。这里由卡片的 `onFocusChanged` 回调直接调用（事件回调不参与组合，
 * 不用把「焦点排」做成 State 在组合里读，避免每次换排重组整个 Catalog）；[CoverLoader.prefetch]
 * 内部在 IO 协程里加载，非挂起、不阻塞主线程，也不改卡片自身的加载 / 占位逻辑。
 * URL 与 targetPx 必须和卡片里的 [Cover] 完全一致（缓存 Key = (url, targetPx)），否则不会命中。
 *
 * [firstRow] / [rowCount] 按「当前排聚焦时，等后续 ↑/↓ 才会进入视口的是哪几排」来定：
 * 网格 4 列时下一排贴底（视口下沿露出几 px~30px）进视口时已会被 LazyGrid 组合、自行开始加载，
 * 且它在上一次聚焦时已经被预取过；这里提前取的是再往后的 [rowCount] 排（换排前 ~180ms 起步）。
 */
private fun <T> prefetchCoverRows(
    items: List<T>,
    columns: Int,
    firstRow: Int,
    rowCount: Int,
    targetPx: Int,
    coverUrl: (T) -> String?,
) {
    val start = firstRow * columns
    if (start < 0) return
    val end = minOf((firstRow + rowCount) * columns, items.size)
    for (i in start until end) CoverLoader.prefetch(coverUrl(items[i]), targetPx)
}

/**
 * 顶部渐隐：内容在视口顶 y=132 被裁掉后，用页面底色把 132..168（36px）盖住，滚到这里的卡片 / 文字
 * 是淡出而不是被硬切。单矩形 + remember 的 Brush，不建离屏层、不做模糊、不随滚动改 alpha。
 */
@Composable
private fun LibraryTopFade(modifier: Modifier = Modifier) {
    val fadeBrush = remember { Brush.verticalGradient(listOf(Palette.Bg, Palette.Bg.copy(alpha = 0f))) }
    Box(
        modifier
            .fillMaxWidth()
            .offset(y = LIB_VIEWPORT_TOP.dp)
            .height(LIB_FADE_HEIGHT.dp)
            .drawBehind { drawRect(brush = fadeBrush) },
    )
}

/**
 * 歌手网格（参考 07 + `am素材/资料库效果素材`）：圆形头像 320、4 列、首排 y=313、名字居中。
 * 2026-12-19 改版：表头进滚动容器（网格第 0 项）一起上滚；内容视口顶 132 + 36px 背景色渐隐；
 * 焦点行落在视口中线；头像聚焦 1.15×（名字不缩放、随头像下移），非聚焦名字 #8E8E90、聚焦白。
 * 右上角 66px 排序圆钮（新版汉堡菜单 `sort_menu_34` 34dp + 灰圆底，与歌曲页一致）；菜单 = 按歌手名 / 歌曲数 / 专辑数 × 升序 / 降序，
 * 走服务端 `/artist/list` 的 sort 参数（name / trackCount / albumCount，两个方向都原生支持）。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ArtistCatalog(
    artists: List<Artist>,
    onOpen: (Artist) -> Unit,
    firstFocus: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    sortField: ArtistSortField,
    sortAsc: Boolean,
    sortMenuOpen: Boolean,
    onSortMenuOpen: (Boolean) -> Unit,
    onSort: (ArtistSortField, Boolean) -> Unit,
    restoreKey: String? = null,
    savedScroll: Pair<Int, Int>? = null,
    onScrollSnapshot: (Int, Int) -> Unit = { _, _ -> },
    onRestored: () -> Unit = {},
    enterTick: Int = 0,
    onEnterConsumed: () -> Unit = {},
    canEnterFocus: () -> Boolean = { true },
) {
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = savedScroll?.first ?: 0,
        initialFirstVisibleItemScrollOffset = savedScroll?.second ?: 0,
    )
    val restoreFocus = remember { FocusRequester() }
    // 2027-01-01：与专辑网格同一套 ↑/↓ 索引导航（快速连按不掉列）；当前聚焦卡片的 guid 用于算目标。
    var focusedArtist by remember { mutableStateOf<Artist?>(null) }
    val cardRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val gridVerticalNav = rememberLibraryGridVerticalNav(
        keys = remember(artists) { artists.map { it.guid } },
        gridState = gridState,
        cardRequesters = cardRequesters,
        focusedKey = focusedArtist?.guid,
    )
    LaunchedEffect(restoreKey, artists.size) {
        val key = restoreKey ?: return@LaunchedEffect
        val index = artists.indexOfFirst { it.guid == key }
        if (index < 0) return@LaunchedEffect
        // 网格第 0 项是表头，艺人卡从第 1 项起；savedScroll 记录的也是这套坐标。
        val gridIndex = index + 1
        if (savedScroll == null) {
            kotlinx.coroutines.delay(60)
            scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, ARTIST_ROW0_TOP)
            kotlinx.coroutines.delay(80)
        } else {
            // 位置已由 initialFirstVisibleItem* 直接恢复；等首帧布局确认目标仍在视口内，
            // 列表在详情页期间变了（如重新排序）才补一次滚动。
            kotlinx.coroutines.delay(80)
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex }) {
                scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, ARTIST_ROW0_TOP)
                kotlinx.coroutines.delay(80)
            }
        }
        runCatching { restoreFocus.requestFocus() }.onSuccess { onRestored() }
    }
    // 左栏 → / OK 进内容：先滚回顶部再聚焦第一张卡。
    // （深滚时第一张卡还没进组合树，直接 requestFocus(firstFocus) 会失败 → 焦点悬空。）
    LaunchedEffect(enterTick) {
        if (enterTick <= 0) return@LaunchedEffect
        // 请求发出后用户可能已经 ↑ 回顶栏 / 返回（焦点离开左栏）：此时不能再把焦点送进内容。
        if (!canEnterFocus()) {
            onEnterConsumed()
            return@LaunchedEffect
        }
        runCatching { gridState.scrollToItem(0) }
        kotlinx.coroutines.delay(60)
        if (canEnterFocus()) runCatching { firstFocus?.requestFocus() }
        // 用完即清零：切分区重新组合 ArtistCatalog 时不能因为旧的计数再抢一次焦点
        //（否则左栏焦点刚移到「艺人」，焦点就被吸进内容第一张卡）。
        onEnterConsumed()
    }
    val sortButtonFocus = remember { FocusRequester() }
    val nameFocus = remember { FocusRequester() }
    val countFocus = remember { FocusRequester() }
    val albumCountFocus = remember { FocusRequester() }
    val ascFocus = remember { FocusRequester() }
    val descFocus = remember { FocusRequester() }
    // 打开菜单时把焦点放到「当前字段」那一行；关闭时还回按钮，免得焦点悬空（与歌曲页同一套）。
    var menuWasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(sortMenuOpen) {
        if (sortMenuOpen) {
            val target = when (sortField) {
                ArtistSortField.Name -> nameFocus
                ArtistSortField.TrackCount -> countFocus
                ArtistSortField.AlbumCount -> albumCountFocus
            }
            kotlinx.coroutines.delay(30)
            runCatching { target.requestFocus() }
        } else if (menuWasOpen) {
            runCatching { sortButtonFocus.requestFocus() }
        }
        menuWasOpen = sortMenuOpen
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides LibraryFocusScrollSpec) {
        Box(Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(LIB_COLUMNS),
                state = gridState,
                // 间距用各自 item 的 padding 控制（verticalArrangement 不再设 spacing）：
                // 横向：网格视口 410..1870，内容 439..1842（列起点 439 / 800 / 1161 / 1522，列距 41），
                //   两侧各留 29 / 28 给 1.15× 聚焦放大（439-24=415 ≥ 410，1842+24=1866 ≤ 1870）。
                // 纵向：视口 132..1080；contentPadding.top=75 → 表头内容顶 207；
                //   表头内容实测高 68（标题行 36 + 计数行 32）+ 下留白 38 → 底 313；
                //   卡片项高 = 364 + 下留白 49 → 行距 413。
                contentPadding = PaddingValues(start = 29.dp, end = 28.dp, top = (LIB_CONTENT_TOP - LIB_VIEWPORT_TOP).dp, bottom = 30.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 40.dp, end = 50.dp, top = LIB_VIEWPORT_TOP.dp)
                    .onPreviewKeyEvent { event ->
                        // 2027-01-01：↑/↓ 按索引走（同专辑网格），首排 ↑ 放行给卡片上的 upFocus。
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionDown || event.key == Key.DirectionUp)
                        ) {
                            if (gridVerticalNav(event.key == Key.DirectionDown)) return@onPreviewKeyEvent true
                        }
                        false
                    },
                horizontalArrangement = Arrangement.spacedBy(41.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                // 表头（艺人 / 计数 / 排序钮）：网格第 0 项、跨 4 列，跟着内容一起滚。
                // 参考 07：标题字形 x=441 / 顶 211、计数顶 247；排序钮 x=1773..1838、y=209..274。
                item(key = "artist-header", span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 3.dp)
                            .padding(bottom = 38.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.offset(y = (-1).dp)) {
                            StretchedText(
                                "艺人",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            StretchedText(
                                "${artists.size} 位艺人",
                                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF8E8E90)),
                                modifier = Modifier.offset(x = (-1).dp, y = (-1).dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Row(Modifier.offset(y = 1.dp)) {
                            CatalogIconButton(
                                size = 66.dp,
                                focusRequester = sortButtonFocus,
                                // ↑ 回顶栏、↓ 进网格第一位：与歌曲页同一条路径。
                                upFocus = upFocus,
                                downFocus = firstFocus,
                                onClick = { onSortMenuOpen(!sortMenuOpen) },
                            ) { color ->
                                Image(
                                    painter = painterResource(R.drawable.sort_menu_34),
                                    contentDescription = "排序",
                                    colorFilter = ColorFilter.tint(color),
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }
                }
                itemsIndexed(artists, key = { _, item -> item.guid }) { index, artist ->
                    // 每张卡挂自己的 FocusRequester（索引导航按 index 直接请求焦点）；首次进入仍用 firstFocus。
                    val ownRequester = remember(artist.guid) { FocusRequester() }
                    val cardRequester = when {
                        restoreKey != null && artist.guid == restoreKey -> restoreFocus
                        index == 0 && firstFocus != null -> firstFocus
                        else -> ownRequester
                    }
                    cardRequesters[artist.guid] = cardRequester
                    Box(Modifier.padding(bottom = 49.dp)) {
                        ArtistCircleCard(
                            artist = artist,
                            onOpen = { clicked ->
                                onScrollSnapshot(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
                                onOpen(clicked)
                            },
                            focusRequester = cardRequester,
                            // 首行 ↑ 先到排序按钮（再 ↑ 才回顶栏）。
                            upFocus = if (index < LIB_COLUMNS) sortButtonFocus else null,
                            // 第一列按 ← 不动（页面传 FocusRequester.Cancel），其余列「← 到左边一张卡」。
                            leftFocus = if (index % LIB_COLUMNS == 0) leftFocus else null,
                            // 2026-12-20 性能：本排聚焦时预取再往后的两排头像（同专辑页：下一排上一次已预取，这里取 r+2、r+3）。
                            onFocusChange = { focusedNow ->
                                if (focusedNow) {
                                    focusedArtist = artist
                                    prefetchCoverRows(artists, LIB_COLUMNS, index / LIB_COLUMNS + 2, 2, 320) {
                                        FnHttp.coverUrl(it.coverId, 320)
                                    }
                                } else if (focusedArtist?.guid == artist.guid) {
                                    // 焦点离开网格（排序钮 / 左栏 / 顶栏）时清掉，导航目标随之作废。
                                    focusedArtist = null
                                }
                            },
                        )
                    }
                }
            }
            LibraryTopFade(Modifier.align(Alignment.TopStart))
            if (sortMenuOpen) {
                ArtistSortMenuPanel(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        // 与歌曲页同一高度：顶栏 207 + 标题行约 63 + 8 = 278；右缘与按钮对齐（content 右缘 1839 = 1920 - 81）。
                        // 排序钮只能滚到顶时聚焦（聚焦会自动滚回顶部），所以菜单锚点仍是固定 278。
                        .padding(top = 278.dp, end = 81.dp),
                    field = sortField,
                    asc = sortAsc,
                    nameFocus = nameFocus,
                    countFocus = countFocus,
                    albumCountFocus = albumCountFocus,
                    ascFocus = ascFocus,
                    descFocus = descFocus,
                    onPick = onSort,
                )
            }
        }
    }
}

/** 艺人排序菜单：按歌手名 / 按歌曲数 / 按专辑数 一组，分隔线，升序 / 降序一组（样式同歌曲页排序菜单）。 */
@Composable
private fun ArtistSortMenuPanel(
    modifier: Modifier = Modifier,
    field: ArtistSortField,
    asc: Boolean,
    nameFocus: FocusRequester,
    countFocus: FocusRequester,
    albumCountFocus: FocusRequester,
    ascFocus: FocusRequester,
    descFocus: FocusRequester,
    onPick: (ArtistSortField, Boolean) -> Unit,
) {
    Column(
        modifier
            .width(360.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xF21C1C1E))
            .padding(vertical = 10.dp),
    ) {
        SortMenuRow(
            label = "按歌手名",
            checked = field == ArtistSortField.Name,
            focusRequester = nameFocus,
            upFocus = descFocus,
            downFocus = countFocus,
        ) { onPick(ArtistSortField.Name, asc) }
        SortMenuRow(
            label = "按歌曲数",
            checked = field == ArtistSortField.TrackCount,
            focusRequester = countFocus,
            upFocus = nameFocus,
            downFocus = albumCountFocus,
        ) { onPick(ArtistSortField.TrackCount, asc) }
        SortMenuRow(
            label = "按专辑数",
            checked = field == ArtistSortField.AlbumCount,
            focusRequester = albumCountFocus,
            upFocus = countFocus,
            downFocus = ascFocus,
        ) { onPick(ArtistSortField.AlbumCount, asc) }
        Box(
            Modifier
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x22FFFFFF))
        )
        SortMenuRow(
            label = "升序",
            checked = asc,
            focusRequester = ascFocus,
            upFocus = albumCountFocus,
            downFocus = descFocus,
        ) { onPick(field, true) }
        SortMenuRow(
            label = "降序",
            checked = !asc,
            focusRequester = descFocus,
            upFocus = ascFocus,
            downFocus = nameFocus,
        ) { onPick(field, false) }
    }
}

@Composable
private fun ArtistCircleCard(artist: Artist, onOpen: (Artist) -> Unit, focusRequester: FocusRequester? = null, upFocus: FocusRequester? = null, leftFocus: FocusRequester? = null, onFocusChange: (Boolean) -> Unit = {}) {
    var focused by remember { mutableStateOf(false) }
    // 交互源只建一次，别在每次重组时 new 一个（289 张卡每帧都会重建，是滚动的隐性开销之一）。
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    // 参考 `资料库效果素材` 实测：聚焦时头像 320 → 368（1.15×），名字不缩放、随头像底边一起下移；
    // 非聚焦名字 #8E8E90（与计数同色），聚焦才转白。
    // 2026-12-20 性能：保留 State 对象，scale 只在 graphicsLayer / offset 的 lambda 里读（layer / 布局阶段），
    // 聚焦缩放动画每帧不重组卡片。
    val scale = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (focused) 1.15f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 700f),
        label = "artistCircleScale",
    )
    Column(
        Modifier
            .width(320.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || leftFocus != null) Modifier.focusProperties {
                    if (upFocus != null) up = upFocus
                    if (leftFocus != null) left = leftFocus
                } else Modifier
            )
            .onFocusChanged {
                focused = it.isFocused
                onFocusChange(it.isFocused)
            }
            .clickable(indication = null, interactionSource = interaction) {
                onOpen(artist)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 缩放只作用在头像这一层：焦点节点（本 Column）与布局尺寸保持 320×364，
        // 否则 LazyGrid 的 bringIntoView 会按 1.15× 的包围盒滚动（与 GridAlbumCard 同一规则）。
        Box(
            Modifier
                .size(320.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(CircleShape)
                .background(Color(0xFF2C2C2E)),
        ) {
            // 头像格 320px：按 320 取图 + 320 降采样解码。
            // 原来传 700 且没给 targetPx（=0 不降采样），289 张卡等于把 289 张 700px 原图整张解码进内存 ——
            // 艺人页上下滚动卡顿的主因（2026-12-01 实测 janky 69%）。
            Cover(FnHttp.coverUrl(artist.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
            if (focused) Box(Modifier.fillMaxSize().background(Color(0x1FFFFFFF)))
        }
        Spacer(Modifier.height(6.dp))
        StretchedText(
            artist.name,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 29.sp, color = if (focused) Color.White else Color(0xFF8E8E90)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            // 头像放大后底边下移 160×(scale-1)（1.15 时 +24px）；名字跟着下移，保持与头像的间距
            //（参考实测：名字字形顶 643 → 668）。offset lambda 在布局阶段读 scale，不触发重组。
            modifier = Modifier.offset {
                IntOffset(0, ((scale.value - 1f) * 160f * density).roundToInt())
            },
        )
    }
}

/**
 * 歌曲列表：按 p2 复刻（行高 96、封面 80、白胶囊焦点行）；右上角两个 66px 排序圆钮（新版汉堡菜单 + 升降序）。
 * 2026-12-19：按艺人页同一套滚动模型 —— 表头进 LazyColumn 第 0 项（随列表上滚）、视口顶 132 + 36px 顶部渐隐、
 * 焦点行落视口中线 606、首行行顶 305（封面顶 313）、行高 96 连续排列。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SongCatalog(
    vm: AppViewModel,
    tracks: List<Track>,
    onPlay: (Int) -> Unit,
    firstFocus: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    sortField: SongSortField,
    sortAsc: Boolean,
    sortMenuOpen: Boolean,
    onSortMenuOpen: (Boolean) -> Unit,
    onSort: (SongSortField, Boolean) -> Unit,
    enterTick: Int = 0,
    onEnterConsumed: () -> Unit = {},
    canEnterFocus: () -> Boolean = { true },
) {
    // 2026-12-19 修 BUG-#1：从播放页返回时资料库整页退出过组合树，remember 的 listState 会回到顶部。
    // 与专辑页同一套快照：进入时取属于本页（资料库·歌曲节）的那份，直接用它的 index/offset 初始化列表，
    // 避免先画顶部再滚到位的窜动。只在首次组合取一次（之后清快照不能让 effect 二次接管）。
    val returnSnap = remember {
        vm.playerReturn?.takeIf {
            it.overlay == Overlay.Library && vm.librarySection == LibrarySection.Songs.ordinal
        }
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = returnSnap?.index ?: 0,
        initialFirstVisibleItemScrollOffset = returnSnap?.offset ?: 0,
    )
    // 每行按 track guid 建 requester：播放返回时按快照 focusKey 找回点播的那一行
    // （首行仍挂 firstFocus —— 左栏 → / 排序钮 ↓ 的落点不变，还原时首行命中直接请求 firstFocus）。
    val rowFocus = remember(tracks) { tracks.associate { it.guid to FocusRequester() } }
    // 顶栏焦点状态（只取 State 对象，不在组合里读 .value，免得顶栏进出焦点时重组整张列表）。
    val navFocusState = LocalNavHasFocus.current
    // 从播放页返回：首帧布局 / 滚动初值落位后把焦点交回点播的那一行；消费即清（与专辑页一致）。
    // PageWithNav 的 skipNavFocusOnEnter 进入时已冻结，这里清空不影响它；播放返回时 enterTick == 0，
    // 既有的「左栏进内容先回顶」effect 不会触发（左栏 → / OK 进歌曲页时无快照，本 effect 直接返回）。
    LaunchedEffect(returnSnap) {
        val snap = returnSnap ?: return@LaunchedEffect
        if (vm.playerReturn === snap) vm.playerReturn = null
        val key = snap.focusKey ?: return@LaunchedEffect
        val rowIndex = tracks.indexOfFirst { it.guid == key }
        if (rowIndex < 0) return@LaunchedEffect
        val target = if (rowIndex == 0) firstFocus else rowFocus[key]
        if (target == null) return@LaunchedEffect
        // 等首帧布局 / 滚动初值落位后再聚焦（与专辑页同一节奏），避免被默认焦点还原抢走。
        repeat(6) { attempt ->
            kotlinx.coroutines.delay(if (attempt == 0) 80 else 60)
            // 重试期间用户已把焦点移回顶栏（返回 / 双击返回）：放弃还原，不能把焦点再抢回旧行。
            if (navFocusState?.value == true) return@LaunchedEffect
            if (runCatching { target.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }
    // 左栏 → / OK 进歌曲页：先回顶再聚焦第一首（深滚时首行不在组合树里，直接 requestFocus 会静默失败）。
    LaunchedEffect(enterTick) {
        if (enterTick <= 0) return@LaunchedEffect
        // 请求发出后用户可能已经 ↑ 回顶栏 / 返回（焦点离开左栏）：此时不能再把焦点送进内容。
        if (!canEnterFocus()) {
            onEnterConsumed()
            return@LaunchedEffect
        }
        runCatching { listState.scrollToItem(0) }
        kotlinx.coroutines.delay(60)
        if (canEnterFocus()) runCatching { firstFocus?.requestFocus() }
        onEnterConsumed()
    }
    val sortButtonFocus = remember { FocusRequester() }
    val sortDirFocus = remember { FocusRequester() }
    val addedFocus = remember { FocusRequester() }
    val titleFocus = remember { FocusRequester() }
    val ascFocus = remember { FocusRequester() }
    val descFocus = remember { FocusRequester() }
    // 打开菜单时把焦点放到「当前字段」那一行；关闭时还回按钮，免得焦点悬空。
    var menuWasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(sortMenuOpen) {
        if (sortMenuOpen) {
            val target = if (sortField == SongSortField.AddedAt) addedFocus else titleFocus
            kotlinx.coroutines.delay(30)
            runCatching { target.requestFocus() }
        } else if (menuWasOpen) {
            runCatching { sortButtonFocus.requestFocus() }
        }
        menuWasOpen = sortMenuOpen
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides LibraryFocusScrollSpec) {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                // 与艺人 / 专辑页同一套滚动几何：列表视口 x=410..1870、y=132..1080，
                // contentPadding(start 29, end 28, top 75, bottom 30) → 表头内容顶 207、行内容 x=439..1842；
                // 表头项下留白 31 → 首行行顶 305（封面顶 313）；行高 96 连续排列（无行距）。
                contentPadding = PaddingValues(start = 29.dp, end = 28.dp, top = (LIB_CONTENT_TOP - LIB_VIEWPORT_TOP).dp, bottom = 30.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 40.dp, end = 50.dp, top = LIB_VIEWPORT_TOP.dp),
            ) {
                // 表头（歌曲 / 计数 / 两个排序钮）：列表第 0 项，跟着内容一起滚。
                // 参考 p2：标题字形 x=440；右上角两个 66px 圆钮右缘到 x=1838，两钮间距 24。
                // 内容右缘 1842 + 这里 end=3 → 第二枚按钮右缘 = 1839（像素 1838）。
                item(key = "song-header") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 3.dp)
                            .padding(bottom = SONG_HEADER_BOTTOM.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.offset(y = (-1).dp)) {
                            StretchedText(
                                "歌曲",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    // p2 实测：标题字形 54×27、行高 36 → 系统粗体 28sp。
                                    fontSize = 29.sp,
                                    lineHeight = 36.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            StretchedText(
                                "${tracks.size} 首歌曲",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 22.sp,
                                    color = Color(0xFF8E8E90),
                                ),
                                modifier = Modifier.offset(x = (-1).dp, y = (-1).dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Row(
                            modifier = Modifier.offset(y = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            CatalogIconButton(
                                size = 66.dp,
                                focusRequester = sortButtonFocus,
                                // ↑ 回顶栏、↓ 进列表第一首：第一首 ↑ 落到排序菜单按钮（再 ↑ 才回顶栏）。
                                upFocus = upFocus,
                                downFocus = firstFocus,
                                rightFocus = sortDirFocus,
                                onClick = { onSortMenuOpen(!sortMenuOpen) },
                            ) { color ->
                                Image(
                                    painter = painterResource(R.drawable.sort_menu_34),
                                    contentDescription = "排序",
                                    colorFilter = ColorFilter.tint(color),
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            CatalogIconButton(
                                size = 66.dp,
                                focusRequester = sortDirFocus,
                                upFocus = upFocus,
                                downFocus = firstFocus,
                                leftFocus = sortButtonFocus,
                                // p2 第二枚按钮 = 升/降序：OK 直接翻转当前排序方向。
                                onClick = { onSort(sortField, !sortAsc) },
                            ) { color ->
                                Image(
                                    painter = painterResource(R.drawable.sort_arrows),
                                    contentDescription = "切换升序降序",
                                    colorFilter = ColorFilter.tint(color),
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                    }
                }
                items(tracks.size) { index ->
                    val track = tracks[index]
                    // 歌曲列表只有一列：任何一行按 ← 都回所属左栏项；
                    // 第一首按 ↑ 落到右上角排序按钮（再按 ↑ 才回顶栏），其余行照常上一行。
                    SongRow(
                        track = track,
                        index = index,
                        // 首行继续挂 firstFocus；其余行挂按 guid 建的 requester，供播放返回还原焦点。
                        focusRequester = if (index == 0) firstFocus else rowFocus[track.guid],
                        upFocus = if (index == 0) sortButtonFocus else null,
                        leftFocus = leftFocus,
                        // 2026-12-20 性能：本行聚焦时预取后面几行封面（焦点行下方 4 行已在视口内会自行加载，
                        // 再往后 6 行要等继续 ↓ 才进视口 → 提前解码）。卡片是 Cover(url size=320, targetPx=160)，
                        // 这里 URL / targetPx 与卡片完全一致，否则 LruCache Key(url, targetPx) 不命中。
                        onFocusChange = { focusedNow ->
                            if (focusedNow) {
                                prefetchCoverRows(tracks, 1, index + 5, 6, 160) {
                                    FnHttp.coverUrl(it.coverId, 320)
                                }
                            }
                        },
                    ) {
                        // 2026-12-19 修 BUG-#1：点播前记返回落点 —— 当前 Lazy 位置 + 点播曲目 guid；
                        // 播放页打开时本页退出组合树，返回后靠这份快照还原滚动位置与焦点。
                        vm.playerReturn = PlayerReturn(
                            overlay = Overlay.Library,
                            index = listState.firstVisibleItemIndex,
                            offset = listState.firstVisibleItemScrollOffset,
                            focusKey = track.guid,
                        )
                        onPlay(index)
                    }
                }
            }
            LibraryTopFade(Modifier.align(Alignment.TopStart))
            if (sortMenuOpen) {
                SortMenuPanel(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        // 顶栏 207 + 标题行约 63 + 8 = 278；右缘与最右按钮对齐（1920 - 81）。
                        // 排序钮只能滚到顶时聚焦（聚焦会自动滚回顶部），所以菜单锚点仍是固定 278。
                        .padding(top = 278.dp, end = 81.dp),
                    field = sortField,
                    asc = sortAsc,
                    addedFocus = addedFocus,
                    titleFocus = titleFocus,
                    ascFocus = ascFocus,
                    descFocus = descFocus,
                    onPick = onSort,
                )
            }
        }
    }
}

/**
 * 排序菜单（对齐飞牛服务端已有的排序项）：按添加日期 / 按歌曲名、升序 / 降序。
 * 面板深色圆角、左侧勾选列、两组之间一条分隔线。
 */
@Composable
private fun SortMenuPanel(
    modifier: Modifier = Modifier,
    field: SongSortField,
    asc: Boolean,
    addedFocus: FocusRequester,
    titleFocus: FocusRequester,
    ascFocus: FocusRequester,
    descFocus: FocusRequester,
    onPick: (SongSortField, Boolean) -> Unit,
) {
    Column(
        modifier
            .width(360.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xF21C1C1E))
            .padding(vertical = 10.dp),
    ) {
        SortMenuRow(
            label = "按添加日期",
            checked = field == SongSortField.AddedAt,
            focusRequester = addedFocus,
            upFocus = descFocus,
            downFocus = titleFocus,
        ) { onPick(SongSortField.AddedAt, asc) }
        SortMenuRow(
            label = "按歌曲名",
            checked = field == SongSortField.Title,
            focusRequester = titleFocus,
            upFocus = addedFocus,
            downFocus = ascFocus,
        ) { onPick(SongSortField.Title, asc) }
        Box(
            Modifier
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x22FFFFFF))
        )
        SortMenuRow(
            label = "升序",
            checked = asc,
            focusRequester = ascFocus,
            upFocus = titleFocus,
            downFocus = descFocus,
        ) { onPick(field, true) }
        SortMenuRow(
            label = "降序",
            checked = !asc,
            focusRequester = descFocus,
            upFocus = ascFocus,
            downFocus = addedFocus,
        ) { onPick(field, false) }
    }
}

@Composable
private fun SortMenuRow(
    label: String,
    checked: Boolean,
    focusRequester: FocusRequester,
    upFocus: FocusRequester,
    downFocus: FocusRequester,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(if (focused) Color(0xFFEDEDED) else Color.Transparent)
            .focusRequester(focusRequester)
            .focusProperties {
                up = upFocus
                down = downFocus
                // 2026-12-19 修 BUG-A：菜单行只定义 ↑/↓ 时，←/→ 会漏给几何焦点搜索、落到菜单背后的网格卡片上；
                // 左右显式 Cancel 消费方向（框架的「禁止移动」哨兵，播放页控制条同写法），焦点留在当前行。
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                onClick()
            }
            .padding(start = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(30.dp), contentAlignment = Alignment.CenterStart) {
            if (checked) FnIcons.Check(20.dp, if (focused) Color(0xFF161616) else Color(0xFFEDEDED))
        }
        Spacer(Modifier.width(10.dp))
        StretchedText(
            label,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 26.sp,
                color = if (focused) Color(0xFF161616) else Color(0xFFEDEDED),
            ),
        )
    }
}

@Composable
private fun CatalogIconButton(
    size: Dp = 52.dp,
    focusRequester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    rightFocus: FocusRequester? = null,
    onClick: () -> Unit = {},
    content: @Composable (Color) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            // p2 实测（相对页面底色）：未聚焦 ~#4E4E4F；聚焦再提亮一级。
            .background(if (focused) Color(0xFF6A6A6C) else Color(0xFF4E4E4F))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || downFocus != null || leftFocus != null || rightFocus != null) Modifier.focusProperties {
                    if (upFocus != null) up = upFocus
                    if (downFocus != null) down = downFocus
                    if (leftFocus != null) left = leftFocus
                    if (rightFocus != null) right = rightFocus
                } else Modifier
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() },
        contentAlignment = Alignment.Center,
    ) { content(if (focused) Color.White else Color(0xFFE0E0E0)) }
}

@Composable
private fun SongRow(track: Track, index: Int, focusRequester: FocusRequester? = null, upFocus: FocusRequester? = null, leftFocus: FocusRequester? = null, onFocusChange: (Boolean) -> Unit = {}, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    // 参考 p2（@2x 标注）：
    // - 行高 96、封面 80（圆角 10，上下各留 8），行距 16；
    // - 焦点行：白色胶囊只盖封面右侧文字区（左缘=选中封面右缘、右端圆角 16、高 82），
    //   整行左右各外扩 24px（封面左移 24、时长右移 24），标题左移 21px、歌手列基本不动；
    // - 无播放三角；选中行文字转黑、时长深灰。
    // 这些几何按 1920 坐标硬编码，与 p2 实测一一对应；只有焦点行自己会跑动画。
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(150, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "librarySongRowFocus",
    )
    val titleColor = androidx.compose.ui.graphics.lerp(Color(0xFFE6E6E6), Color.Black, progress)
    val artistColor = androidx.compose.ui.graphics.lerp(Color(0xFFE6E6E6), Color.Black, progress)
    val durationColor = androidx.compose.ui.graphics.lerp(Color(0xFF868687), Color(0xFF5B5B5B), progress)
    val coverX = (-24f * progress).dp
    val titleX = (100f - 21f * progress).dp
    val artistX = (675f - 1f * progress).dp
    // p2 实测：常规行时长字形右缘约 x=1816，焦点行 x=1840（右缘再外扩 24）。
    val durationRight = (1380f + 23f * progress).dp
    val titleWidth = artistX - titleX
    val durationBoxWidth = 80.dp
    val artistWidth = durationRight - durationBoxWidth - 16.dp - artistX
    Box(
        Modifier
            .fillMaxWidth()
            .height(96.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || leftFocus != null) Modifier.focusProperties {
                    if (upFocus != null) up = upFocus
                    if (leftFocus != null) left = leftFocus
                } else Modifier
            )
            .onFocusChanged {
                focused = it.isFocused
                onFocusChange(it.isFocused)
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                onClick()
            },
    ) {
        // 白色胶囊（2027-01-01 用户确认）：原胶囊（x=56..1425、高 82）左边**延长半个封面长度 40dp**
        // → 左缘 x=16（= 封面右缘 56 − 40），高度改为 80 与封面上下齐平、右端圆角 16、右缘仍 1425（屏幕 1864）。
        // 不把左缘对齐到封面左缘（-24），封面左侧圆角仍落在深色背景上；只有封面右侧圆角缺口被白色填充。
        // 拆两段拼：单块宽 1409dp 超过行父容器 1403dp，会被 Compose 夹窄、右缘缩到 1818 切掉时长
        //（180e：requiredWidth 也无效）。左段 x=16..56（在封面右半后面）、右段 x=56..1425，
        // 两段同色同高同 alpha，在 x=56 无缝相接；封面压在封面右半上方，形状大小不变。
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = 16.dp)
                .width(40.dp)
                .height(80.dp)
                .background(Color(0xFFE0E0E0).copy(alpha = progress)),
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = 56.dp)
                .width(1369.dp)
                .height(80.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 16.dp,
                        bottomEnd = 16.dp,
                        bottomStart = 0.dp,
                    )
                )
                .background(Color(0xFFE0E0E0).copy(alpha = progress)),
        )
        // 封面：常规 x=0（屏幕 x=439）；焦点行外扩到 x=-24（屏幕 x=415）。
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = coverX)
                .size(80.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2C2C2E)),
        ) {
            Cover(FnHttp.coverUrl(track.coverId, 320), Modifier.fillMaxSize(), targetPx = 160)
        }
        StretchedText(
            track.title,
            style = TextStyle(
                fontSize = 31.sp,
                color = titleColor,
                fontFamily = PlayerFontFamily,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = titleX)
                .width(titleWidth),
        )
        StretchedText(
            track.artistLine,
            style = TextStyle(
                fontSize = 31.sp,
                color = artistColor,
                fontFamily = PlayerFontFamily,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = artistX)
                .width(artistWidth),
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = durationRight - durationBoxWidth)
                .width(durationBoxWidth)
                .height(96.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            StretchedText(
                track.durationText,
                style = TextStyle(
                    fontSize = 31.sp,
                    color = durationColor,
                    fontFamily = PlayerFontFamily,
                ),
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun PlaylistCatalog(
    playlists: List<Playlist>,
    onOpen: (Playlist) -> Unit,
    firstFocus: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    restoreKey: String? = null,
    savedScroll: Pair<Int, Int>? = null,
    onScrollSnapshot: (Int, Int) -> Unit = { _, _ -> },
    onRestored: () -> Unit = {},
    enterTick: Int = 0,
    onEnterConsumed: () -> Unit = {},
    canEnterFocus: () -> Boolean = { true },
) {
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = savedScroll?.first ?: 0,
        initialFirstVisibleItemScrollOffset = savedScroll?.second ?: 0,
    )
    val restoreFocus = remember { FocusRequester() }
    // 2027-01-01：与专辑 / 艺人网格同一套 ↑/↓ 索引导航（快速连按不掉列）。
    var focusedPlaylist by remember { mutableStateOf<Playlist?>(null) }
    val cardRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val gridVerticalNav = rememberLibraryGridVerticalNav(
        keys = remember(playlists) { playlists.map { it.guid } },
        gridState = gridState,
        cardRequesters = cardRequesters,
        focusedKey = focusedPlaylist?.guid,
    )
    LaunchedEffect(restoreKey, playlists.size) {
        val key = restoreKey ?: return@LaunchedEffect
        val index = playlists.indexOfFirst { it.guid == key }
        if (index < 0) return@LaunchedEffect
        // 网格第 0 项是表头，歌单卡从第 1 项起；savedScroll 记录的也是这套坐标。
        val gridIndex = index + 1
        if (savedScroll == null) {
            kotlinx.coroutines.delay(60)
            scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, PLAYLIST_ROW0_TOP)
            kotlinx.coroutines.delay(80)
        } else {
            // 位置已由 initialFirstVisibleItem* 直接恢复；等首帧布局确认目标仍在视口内，
            // 列表在详情页期间变了（如重新排序）才补一次滚动。
            kotlinx.coroutines.delay(80)
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == gridIndex }) {
                scrollLibraryRowToAnchor(gridState, gridIndex, index / LIB_COLUMNS, PLAYLIST_ROW0_TOP)
                kotlinx.coroutines.delay(80)
            }
        }
        runCatching { restoreFocus.requestFocus() }.onSuccess { onRestored() }
    }
    // 左栏 → / OK 进内容：先滚回顶部再聚焦第一张卡（深滚时首卡不在组合树里，直接 requestFocus 会失败）。
    LaunchedEffect(enterTick) {
        if (enterTick <= 0) return@LaunchedEffect
        // 请求发出后用户可能已经 ↑ 回顶栏 / 返回（焦点离开左栏）：此时不能再把焦点送进内容。
        if (!canEnterFocus()) {
            onEnterConsumed()
            return@LaunchedEffect
        }
        runCatching { gridState.scrollToItem(0) }
        kotlinx.coroutines.delay(60)
        if (canEnterFocus()) runCatching { firstFocus?.requestFocus() }
        onEnterConsumed()
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides LibraryFocusScrollSpec) {
        Box(Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(LIB_COLUMNS),
                state = gridState,
                // 与专辑 / 艺人页同一套几何：视口 x=410..1870、y=132..1080；
                // contentPadding(29/28/75/30) → 表头内容顶 207、卡片 x=439..1842；
                // 表头项下留白 38 → 首排封面顶 313；卡片项下留白 40（聚焦文字下移 24 的余量）。
                contentPadding = PaddingValues(start = 29.dp, end = 28.dp, top = (LIB_CONTENT_TOP - LIB_VIEWPORT_TOP).dp, bottom = 30.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 40.dp, end = 50.dp, top = LIB_VIEWPORT_TOP.dp)
                    .onPreviewKeyEvent { event ->
                        // 2027-01-01：↑/↓ 按索引走（同专辑 / 艺人网格），首排 ↑ 放行给卡片上的 upFocus。
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionDown || event.key == Key.DirectionUp)
                        ) {
                            if (gridVerticalNav(event.key == Key.DirectionDown)) return@onPreviewKeyEvent true
                        }
                        false
                    },
                horizontalArrangement = Arrangement.spacedBy(41.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                // 表头（播放列表 / 计数）：网格第 0 项、跨 4 列，跟着内容一起滚；无排序钮。
                item(key = "playlist-header", span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 3.dp)
                            .padding(bottom = 38.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.offset(y = (-1).dp)) {
                            StretchedText(
                                "播放列表",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            StretchedText(
                                "${playlists.size} 个播放列表",
                                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF8E8E90)),
                                modifier = Modifier.offset(x = (-1).dp, y = (-1).dp),
                            )
                        }
                    }
                }
                itemsIndexed(playlists, key = { _, item -> item.guid }) { index, playlist ->
                    Box(Modifier.padding(bottom = ALBUM_ROW_BOTTOM.dp)) {
                        var focused by remember { mutableStateOf(false) }
                        val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        // 2026-12-20 性能：保留 State 对象，scale 只在 graphicsLayer / offset 的 lambda 里读，
                        // 聚焦缩放动画每帧不重组卡片。
                        val scale = androidx.compose.animation.core.animateFloatAsState(
                            targetValue = if (focused) 1.15f else 1f,
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 700f),
                            label = "playlistCardFocus",
                        )
                        // 每张卡挂自己的 FocusRequester（索引导航按 index 直接请求焦点）；首次进入仍用 firstFocus。
                        val ownRequester = remember(playlist.guid) { FocusRequester() }
                        val cardFocus = when {
                            restoreKey != null && playlist.guid == restoreKey -> restoreFocus
                            index == 0 && firstFocus != null -> firstFocus
                            else -> ownRequester
                        }
                        cardRequesters[playlist.guid] = cardFocus
                        Column(
                            Modifier
                                .width(320.dp)
                                .then(Modifier.focusRequester(cardFocus))
                                .then(
                                    if ((index < LIB_COLUMNS && upFocus != null) || (index % LIB_COLUMNS == 0 && leftFocus != null)) Modifier.focusProperties {
                                        if (index < LIB_COLUMNS && upFocus != null) up = upFocus
                                        if (index % LIB_COLUMNS == 0 && leftFocus != null) left = leftFocus
                                    } else Modifier
                                )
                                .onFocusChanged {
                                    focused = it.isFocused
                                    // 2026-12-20 性能：本排聚焦时预取再往后的两排封面（同专辑 / 艺人页：取 r+2、r+3）。
                                    if (it.isFocused) {
                                        focusedPlaylist = playlist
                                        prefetchCoverRows(playlists, LIB_COLUMNS, index / LIB_COLUMNS + 2, 2, 320) {
                                            FnHttp.coverUrl(it.coverId, 320)
                                        }
                                    } else if (focusedPlaylist?.guid == playlist.guid) {
                                        // 焦点离开网格（左栏 / 顶栏）时清掉，导航目标随之作废。
                                        focusedPlaylist = null
                                    }
                                }
                                .clickable(indication = null, interactionSource = interaction) {
                                    onScrollSnapshot(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
                                    onOpen(playlist)
                                },
                        ) {
                            // 与专辑 / 艺人页一致：只放大封面（1.15× → 上下各外扩 24px），标题不缩放、随封面下移 24px；
                            // 焦点节点 bounds 仍 320×卡片高，避免 bringIntoView 按放大包围盒滚动。
                            Box(
                                Modifier.graphicsLayer {
                                    scaleX = scale.value
                                    scaleY = scale.value
                                },
                            ) {
                                Box(Modifier.size(320.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2C2C2E))) {
                                    if (isFavoritesPlaylist(playlist.guid)) {
                                        // 内置「喜爱歌曲」用首页同款星形内图（浅灰底红五角星），不走服务器封面。
                                        Image(
                                            painter = painterResource(R.drawable.home_star_art),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                        )
                                    } else {
                                        Cover(FnHttp.coverUrl(playlist.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
                                    }
                                    if (focused) Box(Modifier.fillMaxSize().background(Color(0x18FFFFFF)))
                                }
                            }
                            Column(
                                Modifier.offset { IntOffset(0, ((scale.value - 1f) * 160f * density).roundToInt()) },
                            ) {
                                Spacer(Modifier.height(19.dp))
                                StretchedText(
                                    playlist.name,
                                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 25.sp, color = if (focused) Color.White else Color(0xFFEDEDED), textAlign = TextAlign.Center),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(320.dp),
                                )
                            }
                        }
                    }
                }
            }
            LibraryTopFade(Modifier.align(Alignment.TopStart))
        }
    }
}

@Composable
fun NewScreen(vm: AppViewModel) {
    LaunchedEffect(Unit) { vm.loadLibrary() }
    Column(Modifier.fillMaxSize().background(Palette.Bg)) {
        PageTitle("新发现")
        AlbumGrid(vm.libraryAlbums, onOpen = { vm.openAlbum(it.guid) }, upFocus = LocalNavUpFocus.current, firstFocus = LocalPageFocus.current)
    }
}
