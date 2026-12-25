package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.ArtistAlbumEntry
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.ArtistReturn
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette

/**
 * 歌手页（2026-11-25 按用户标注示例图改版）。
 *
 * 结构（1920×1080，1dp = 1px）：
 * - 满幅 hero 人像高约 880，底部渐隐到页面底色（人像先用圆形头像那张替代）；
 *   播放圆钮 65×65 @ (80,590)；艺人名 76sp；右上收藏/更多圆钮 52×52；
 * - 第一行：左「最新发行」560×265（封面 255 + 半透明浅色面板：日期 / 专辑名 / 「N 首歌曲可供聆听」，
 *   取**发行日期最近**的专辑）；右「歌曲排行」2×2 歌曲卡（580×124，封面 124 + 歌名 / 专辑 · 歌手），
 *   **按收听次数排序**（服务端播放历史计数，无记录保持原序）；
 * - 热门歌曲：全宽横排 3 张 565×124（排行 4~6 名）；
 * - 「代表专辑」：两张 1210×600 大卡（左 605 封面 + 浅色说明面板：名称 / 年份 / 简介），
 *   **取本机收听次数最多的两张专辑**（无播放记录时退回最近发行）；简介目前是占位文案，待接入数据源；
 * - 「专辑」：320 封面横排（名称 / 年份）；
 * - 已按要求移除「音乐视频」。
 */
@Composable
fun ArtistScreen(
    artist: Artist?,
    albums: List<Album>,
    topAlbums: List<Album>,
    /** 与 [topAlbums] 一一对应的介绍正文（来自 Apple Music 编辑手记）；某张没有介绍时为 null。 */
    topAlbumIntros: List<String?> = emptyList(),
    tracks: List<Track>,
    onPlayAll: (Int) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    // 详情页由 AppRoot 直接按参数渲染、不经过 PageWithNav，拿不到 vm；播放返回快照存在 AppViewModel，
    // 这里默认从当前 Activity 取与 AppRoot 同一个实例（AppRoot 的调用点无需改动）。
    vm: AppViewModel = viewModel(),
) {
    // 性能：原来整页是一个 verticalScroll + 全量组合（专辑横排把所有专辑卡一次性建出来）。
    // 周杰伦 15 张、孙燕姿 12 张时滚动要同时测量/绘制几十张卡，真机实测掉帧。
    // 改成 LazyColumn：hero、各分区按需组合；专辑横排改 LazyRow 惰性加载（2026-11-30）。
    // 2026-12-19 从播放页返回：播放页是单屏切换，本页整体退出组合树；快照属于本页（overlay 匹配）时，
    // 按离开前的 LazyColumn 首项位置直接初始化，避免先画顶部再滚到位的窜动。
    val returnSnap = remember(artist?.guid) { vm.playerReturn?.takeIf { it.overlay == vm.overlay } }
    // 2026-12-22 从专辑页返回：本页同样整体退出过组合树，但快照来自「艺人页点开专辑」时记下的
    // ArtistReturn（按艺人 guid 存）。返回时还原纵向 / 两个横排的滚动位置，并把焦点放回点开的那张专辑卡。
    val albumReturnSnap = remember(artist?.guid) { artist?.guid?.let { vm.artistReturns[it] } }
    val featuredScroll = rememberScrollState(initial = albumReturnSnap?.featuredScroll ?: 0)
    val albumRowState = rememberLazyListState(
        initialFirstVisibleItemIndex = albumReturnSnap?.albumRowIndex ?: 0,
        initialFirstVisibleItemScrollOffset = albumReturnSnap?.albumRowOffset ?: 0,
    )
    // 返回恢复焦点时，专辑横排的 onFocused 会自动 animateScrollToItem 把焦点卡挪到行首；
    // 这会覆盖从快照还原的横向位置。恢复那一下先抑制它，等焦点落位后再放开（用户要「精确还原」）。
    var suppressAlbumRowScroll by remember { mutableStateOf(false) }
    val scroll = rememberLazyListState(
        initialFirstVisibleItemIndex = albumReturnSnap?.index ?: returnSnap?.index ?: 0,
        initialFirstVisibleItemScrollOffset = albumReturnSnap?.offset ?: returnSnap?.offset ?: 0,
    )
    // 歌曲卡按 track guid 建 requester：歌曲排行是异步算的，返回后排行结果回来会重排，
    // requester 跟着歌走（而不是跟着第几个槽位），才能把焦点还给同一首歌。
    val cardFocus = remember(tracks.size) { tracks.associate { it.guid to FocusRequester() } }
    val playFocus = remember { FocusRequester() }
    // 专辑卡的 requester：三个区块各一张表（同一张专辑可能同时出现在最新发行 / 代表专辑 / 底部横排，
    // 一个 FocusRequester 不能挂在多个节点上）。
    val latestFocus = remember { FocusRequester() }
    val featuredFocus = remember(topAlbums) { topAlbums.associate { it.guid to FocusRequester() } }
    val albumRowFocus = remember(albums) { albums.associate { it.guid to FocusRequester() } }
    // 点开专辑前记下返回快照：纵向位置 + 两个横排的位置 + 点的是哪张专辑 / 哪个区块。
    val recordAlbumReturn: (Album, ArtistAlbumEntry) -> Unit = { album, entry ->
        val guid = artist?.guid
        if (guid != null) {
            vm.artistReturns = vm.artistReturns + (guid to ArtistReturn(
                index = scroll.firstVisibleItemIndex,
                offset = scroll.firstVisibleItemScrollOffset,
                albumGuid = album.guid,
                entry = entry,
                featuredScroll = featuredScroll.value,
                albumRowIndex = albumRowState.firstVisibleItemIndex,
                albumRowOffset = albumRowState.firstVisibleItemScrollOffset,
            ))
        }
    }
    // 点播前记返回快照：当前 Lazy 位置 + 所点歌曲 guid；「播放」圆钮记 null（返回落回圆钮）。
    val recordPlayerReturn: (String?) -> Unit = { focusKey ->
        vm.playerReturn = PlayerReturn(
            overlay = vm.overlay,
            index = scroll.firstVisibleItemIndex,
            offset = scroll.firstVisibleItemScrollOffset,
            focusKey = focusKey,
        )
    }
    // 从播放页返回：把焦点还给点播的那张歌卡 /「播放」圆钮；消费即清。
    // 排行结果回来前 tracks 可能还是原始顺序（目标卡可能还没出现），所以 effect 以 tracks 为键重试；
    // 排行重排后再请求一次（幂等），保证焦点仍在同一首歌上。
    var restoreDone by remember(artist?.guid) { mutableStateOf(false) }
    LaunchedEffect(returnSnap, tracks) {
        val snap = returnSnap ?: return@LaunchedEffect
        // 从专辑页回来时由下面的专辑快照还原接管，避免两条恢复路径互相抢焦点。
        if (albumReturnSnap != null) return@LaunchedEffect
        val focusKey = snap.focusKey
        val target = if (focusKey == null) playFocus else cardFocus[focusKey]
        // 曲目还在加载时先别清快照，等 tracks 到了 effect 会以新 tracks 重来。
        if (target == null) return@LaunchedEffect
        if (restoreDone) {
            runCatching { target.requestFocus() }
            return@LaunchedEffect
        }
        if (vm.playerReturn === snap) vm.playerReturn = null
        repeat(15) {
            // 等首帧布局/滚动初值落位后再聚焦；排行结果回来前目标卡可能还没挂上 requester，失败就继续等。
            kotlinx.coroutines.delay(80)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) {
                restoreDone = true
                return@LaunchedEffect
            }
        }
        restoreDone = true
    }
    // 从专辑页返回：还原快照消费 → 按区块找 requester → 等首帧布局后把焦点还给点开的那张专辑卡。
    LaunchedEffect(albumReturnSnap, albums, topAlbums) {
        val snap = albumReturnSnap ?: return@LaunchedEffect
        val guid = artist?.guid ?: return@LaunchedEffect
        // 只消费自己这一份快照（用户在恢复期间又点开别的专辑时不误删新快照）。
        if (vm.artistReturns[guid] === snap) vm.artistReturns = vm.artistReturns - guid
        val target: FocusRequester = when (snap.entry) {
            ArtistAlbumEntry.Latest -> latestFocus
            ArtistAlbumEntry.Featured -> featuredFocus[snap.albumGuid] ?: return@LaunchedEffect
            ArtistAlbumEntry.Row -> albumRowFocus[snap.albumGuid] ?: return@LaunchedEffect
        }
        if (snap.entry == ArtistAlbumEntry.Row) suppressAlbumRowScroll = true
        repeat(15) {
            kotlinx.coroutines.delay(80)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) {
                // 焦点落位后，焦点系统 / LazyRow 可能已经把行滚动挪过位置；等它稳定下来再把
                // 三个滚动容器强制回到快照值，保证纵向、两个横排都与离开前逐像素一致。
                kotlinx.coroutines.delay(120)
                scroll.scrollToItem(snap.index, snap.offset)
                albumRowState.scrollToItem(snap.albumRowIndex, snap.albumRowOffset)
                featuredScroll.scrollTo(snap.featuredScroll)
                suppressAlbumRowScroll = false
                return@LaunchedEffect
            }
        }
        suppressAlbumRowScroll = false
    }
    val heroOffset by remember { derivedStateOf { scroll.firstVisibleItemScrollOffset } }
    val atTop by remember { derivedStateOf { scroll.firstVisibleItemIndex == 0 } }

    Box(Modifier.fillMaxSize().background(Palette.Bg)) {
        // hero 人像：跟随页面滚动一起上移（只在第一个 item 可见时才有位移，之后的平移由 Lazy 自己完成）
        Box(
            Modifier
                .fillMaxWidth()
                .height(880.dp)
                .offset { androidx.compose.ui.unit.IntOffset(0, if (atTop) -heroOffset else -880) }
        ) {
            Cover(FnHttp.coverUrl(artist?.coverId, 1600), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0x22000000),
                        0.45f to Color(0x66000000),
                        0.62f to Color(0xC0151516),
                        0.74f to Color(0xFF151516),
                        1f to Color(0xFF151516),
                    )
                )
            )
        }

        LazyColumn(Modifier.fillMaxSize(), state = scroll) {
            // ① 标题行（人像区已经在背后，这里只占位让内容落在 590）
            item(key = "title") {
                Column {
                    Spacer(Modifier.height(590.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(80.dp))
                        PlayCircle(size = 65.dp, focusRequester = playFocus) {
                            recordPlayerReturn(null)
                            onPlayAll(0)
                        }
                        Spacer(Modifier.width(34.dp))
                        StretchedText(
                            artist?.name.orEmpty(),
                            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 76.sp, color = Color.White, fontWeight = FontWeight.Bold),
                        )
                        Spacer(Modifier.weight(1f))
                        HeroCircleButton { color -> FnIcons.Heart(24.dp, color, filled = false) }
                        Spacer(Modifier.width(40.dp))
                        HeroCircleButton { color -> FnIcons.More(24.dp, color) }
                        Spacer(Modifier.width(90.dp))
                    }
                    Spacer(Modifier.height(30.dp))
                }
            }

            // ② 最新发行 + 歌曲排行（2×2）
            item(key = "latest-rank") {
                Row {
                    Spacer(Modifier.width(80.dp))
                    Column(Modifier.width(560.dp)) {
                        SectionLabel("最新发行")
                        Spacer(Modifier.height(13.dp))
                        LatestReleaseCard(
                            albums.maxByOrNull { releaseDateKey(it) },
                            onOpen = { album ->
                                recordAlbumReturn(album, ArtistAlbumEntry.Latest)
                                onOpenAlbum(album)
                            },
                            focusRequester = latestFocus,
                        )
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.width(1180.dp)) {
                        Box(Modifier.padding(start = 25.dp)) { SectionLabel("歌曲排行") }
                        Spacer(Modifier.height(13.dp))
                        RankGrid(
                            picks = tracks.take(4),
                            tracks = tracks,
                            onPlayAll = { index ->
                                recordPlayerReturn(tracks.getOrNull(index)?.guid)
                                onPlayAll(index)
                            },
                            focusFor = { guid -> cardFocus[guid] },
                        )
                    }
                }
                Spacer(Modifier.height(55.dp))
            }

            // ③ 热门歌曲（排行 5~7）
            item(key = "hot") {
                Row(Modifier.padding(start = 80.dp), horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    tracks.drop(4).take(3).forEach { track ->
                        // 按 track guid 加 key：排行异步重排时卡片跟着歌走，焦点不会留在旧槽位/别的歌上。
                        key(track.guid) {
                            SongRankCard(
                                track = track,
                                modifier = Modifier.width(565.dp),
                                focusRequester = cardFocus[track.guid],
                                onClick = {
                                    val index = tracks.indexOf(track).coerceAtLeast(0)
                                    recordPlayerReturn(track.guid)
                                    onPlayAll(index)
                                },
                            )
                        }
                    }
                }
            }

            // ④ 代表专辑（E05：带 Apple Music 编辑手记的专辑；一张都没有时整块不出现）
            if (topAlbums.isNotEmpty()) {
                item(key = "featured-header") {
                    Spacer(Modifier.height(55.dp))
                    Box(Modifier.padding(start = 80.dp)) { SectionLabel("代表专辑") }
                    Spacer(Modifier.height(15.dp))
                }
                item(key = "featured-row") {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(featuredScroll).padding(start = 60.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        topAlbums.forEachIndexed { index, album ->
                            FeaturedAlbumCard(
                                album = album,
                                intro = topAlbumIntros.getOrNull(index),
                                onOpen = {
                                    recordAlbumReturn(it, ArtistAlbumEntry.Featured)
                                    onOpenAlbum(it)
                                },
                                focusRequester = featuredFocus[album.guid],
                            )
                        }
                    }
                }
            }

            // ⑤ 专辑：LazyRow 惰性组合（周杰伦 15 张时只建视口内的几张）
            item(key = "albums-header") {
                Spacer(Modifier.height(50.dp))
                Box(Modifier.padding(start = 80.dp)) { SectionLabel("专辑") }
                Spacer(Modifier.height(20.dp))
            }
            item(key = "albums-row") {
                AlbumLazyRow(
                    albums = albumsByReleaseYear(albums),
                    state = albumRowState,
                    onOpen = {
                        recordAlbumReturn(it, ArtistAlbumEntry.Row)
                        onOpenAlbum(it)
                    },
                    focusFor = { guid -> albumRowFocus[guid] },
                    suppressAutoScroll = { suppressAlbumRowScroll },
                )
                Spacer(Modifier.height(100.dp))
            }
        }
    }
}

/** 歌曲排行 2×2：抽出来避免 LazyColumn 的 item lambda 过大导致重组范围变宽。 */
@Composable
private fun RankGrid(
    picks: List<Track>,
    tracks: List<Track>,
    onPlayAll: (Int) -> Unit,
    focusFor: (String) -> FocusRequester? = { null },
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        picks.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                pair.forEach { track ->
                    // 按 track guid 加 key：排行异步重排时卡片跟着歌走，焦点不留在旧槽位。
                    key(track.guid) {
                        SongRankCard(
                            track = track,
                            modifier = Modifier.width(580.dp),
                            focusRequester = focusFor(track.guid),
                            onClick = {
                                val index = tracks.indexOf(track).coerceAtLeast(0)
                                onPlayAll(index)
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 专辑横排：用 LazyRow 惰性组合。
 * 歌曲多的艺人（周杰伦 15 张 / 孙燕姿 12 张）用普通 Row 会把所有卡片一次性建出来，
 * 滚动时同时测量、绘制几十张 320 封面 —— 真机掉帧的主因（2026-11-30）。
 */
@Composable
private fun AlbumLazyRow(
    albums: List<Album>,
    state: LazyListState,
    onOpen: (Album) -> Unit,
    focusFor: (String) -> FocusRequester? = { null },
    suppressAutoScroll: () -> Boolean = { false },
) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LazyRow(
        Modifier.fillMaxWidth(),
        state = state,
        // 预留聚焦放大 1.06× 的外扩（320×0.03 ≈ 10/边），放进 contentPadding 免得裁切
        contentPadding = PaddingValues(start = 80.dp, end = 80.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
    ) {
        itemsIndexed(albums, key = { _, a -> a.guid }) { index, album ->
            AlbumCoverCard(
                album = album,
                onOpen = onOpen,
                focusRequester = focusFor(album.guid),
                onFocused = {
                    // LazyRow 不会像 Row+horizontalScroll 那样自动把聚焦卡滚进视野（Lazy 只管组合和回收），
                    // 这里显式滚过去；挪动一个卡片位置，已可见时几乎不产生位移。
                    if (!suppressAutoScroll()) {
                        scope.launch { state.animateScrollToItem(index) }
                    }
                },
            )
        }
    }
}

@Composable
private fun AlbumCoverCard(
    album: Album,
    onOpen: (Album) -> Unit,
    focusRequester: FocusRequester? = null,
    onFocused: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    // 聚焦放大 1.06×：只改绘制、不改布局槽；横排 Row 的 padding 已预留左右余量，放大后不会被裁。
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = androidx.compose.animation.core.tween(220),
        label = "artistAlbumScale",
    )
    Column(
        Modifier
            .width(320.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onOpen(album) },
    ) {
        Box(
            Modifier
                .size(320.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2C2C2E))
        ) {
            Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
        }
        Spacer(Modifier.height(14.dp))
        StretchedText(
            album.name,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 30.sp, color = if (focused) Color.White else Color(0xFFEDEDED)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        StretchedText(album.year.orEmpty(), style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, color = Color(0xFF8E8E90)), maxLines = 1)
    }
}

@Composable
private fun SectionLabel(text: String) {
    StretchedText(
        text,
        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun PlayCircle(
    size: androidx.compose.ui.unit.Dp,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (focused) Color(0x66FFFFFF) else Color(0x40FFFFFF))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        FnIcons.Play(26.dp, Color.White)
    }
}

@Composable
private fun HeroCircleButton(content: @Composable (Color) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (focused) Color(0x66FFFFFF) else Color(0x33FFFFFF))
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {},
        contentAlignment = Alignment.Center,
    ) { content(Color.White) }
}

/** 最新发行：560×265，左 255 封面 + 半透明浅色面板（日期 / 专辑名 / 「N 首歌曲可供聆听」）。 */
@Composable
private fun LatestReleaseCard(
    album: Album?,
    onOpen: (Album) -> Unit,
    focusRequester: FocusRequester? = null,
) {
    if (album == null) {
        Box(Modifier.width(560.dp).height(265.dp))
        return
    }
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .width(560.dp)
            .height(265.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (focused) Color(0xC0E8E8E8) else Color(0x8CE8E8E8))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onOpen(album) },
    ) {
        Box(Modifier.width(255.dp).height(265.dp).background(Color(0xFF2C2C2E))) {
            Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
        }
        Column(Modifier.padding(start = 26.dp, top = 42.dp, end = 20.dp)) {
            StretchedText(
                formatReleaseDate(album.releaseDate),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Color(0xFFF0F0F0)),
                maxLines = 1,
            )
            Spacer(Modifier.height(12.dp))
            StretchedText(
                album.name,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 34.sp, lineHeight = 42.sp, color = Color.White, fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            StretchedText(
                "${album.trackCount} 首歌曲可供聆听",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Color(0xFFE0E0E0)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 歌曲卡（排行 / 热门通用）：高 124，左 124 封面 + 歌名 /「专辑 · 歌手」；聚焦白底深字。 */
@Composable
private fun SongRankCard(
    track: Track,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
            .height(124.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (focused) Color(0xFFF5F5F5) else Color(0x33FFFFFF))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(124.dp).background(Color(0xFF2C2C2E))) {
            Cover(FnHttp.coverUrl(track.coverId, 200), Modifier.fillMaxSize(), targetPx = 160)
        }
        Spacer(Modifier.width(24.dp))
        Column {
            StretchedText(
                track.title,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 32.sp,
                    color = if (focused) Color(0xFF111111) else Color(0xFFF2F2F2),
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            StretchedText(
                listOfNotNull(track.album?.name, track.artistLine).joinToString(" · "),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, color = if (focused) Color(0xFF5A5A5C) else Color(0xFFC9C9CB)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 代表专辑大卡：1210×600，左 605 封面 + 浅色说明面板（名称 / 年份 / 简介）。
 * 简介 = Apple Music 编辑手记（`AlbumIntroStore`），固定 3 行截断；没有介绍时退回占位文案 [albumBlurb]。
 */
@Composable
private fun FeaturedAlbumCard(
    album: Album,
    intro: String?,
    onOpen: (Album) -> Unit,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .width(1210.dp)
            .height(600.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) Color(0xFFF2F2F2) else Color(0xFFE4E4E6))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onOpen(album) },
    ) {
        Box(Modifier.width(605.dp).height(600.dp).background(Color(0xFF2C2C2E))) {
            Cover(FnHttp.coverUrl(album.coverId, 640), Modifier.fillMaxSize(), targetPx = 640)
        }
        Column(Modifier.padding(start = 40.dp, top = 195.dp, end = 40.dp)) {
            StretchedText(
                album.name,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 40.sp, color = Color(0xFF1A1A1A), fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            StretchedText(album.year.orEmpty(), style = TextStyle(fontFamily = SfProFontFamily, fontSize = 32.sp, color = Color(0xFF6B6B6D)))
            Spacer(Modifier.height(16.dp))
            StretchedText(
                // Apple Music 编辑手记正文（换行分段按原样渲染）；没有介绍时退回占位文案。
                intro?.takeIf { it.isNotBlank() } ?: albumBlurb(album),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, lineHeight = 40.sp, color = Color(0xFF6B6B6D)),
                // 固定 3 行截断，与 Apple Music 卡片一致。
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 代表专辑简介占位文案：按专辑散列取一段，让两张卡不至于一字不差；后续接入真实数据源后替换。 */
private fun albumBlurb(album: Album): String {
    val yearPart = album.year?.let { "$it 年" } ?: "早年"
    return when (((album.guid.hashCode() % 3) + 3) % 3) {
        0 -> "${album.artistLine} ${yearPart}发行的这张专辑，有想法也有态度，无论是歌词文本还是音乐形态，都是值得一听再听的作品……"
        1 -> "《${album.name}》收录 ${album.trackCount} 首歌曲，${yearPart}发行，编曲讲究、层次丰富，完整听下来别有韵味……"
        else -> "从第一首到最后一首，《${album.name}》都有着完整的表达，${yearPart}的作品，今天听来依然动人……"
    }
}

/** 服务端缺失发行日期时 releaseDate 是字符串 "null"，排序和显示都当空处理。 */
private fun releaseDateKey(album: Album): String =
    album.releaseDate.orEmpty().takeIf { it.isNotBlank() && it != "null" } ?: ""

/** 专辑按发行年份从近到远；无年份的放最后；同年按发行日期更近的在前。 */
private fun albumsByReleaseYear(albums: List<Album>): List<Album> {
    val yearOf = { a: Album -> a.year?.toIntOrNull() }
    return albums.sortedWith(
        compareBy<Album> { yearOf(it) == null }   // 有年份的在前
            .thenByDescending { yearOf(it) ?: 0 }  // 年份降序（近→远）
            .thenByDescending { releaseDateKey(it) }
    )
}

/** 2025-04-15 → 2025年4月15日；只有年份时 → 2025 年。 */
private fun formatReleaseDate(raw: String?): String {
    if (raw.isNullOrBlank() || raw == "null") return ""
    val parts = raw.split("-")
    return when (parts.size) {
        3 -> {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) "${y}年${m}月${d}日" else raw
        }
        else -> if (raw.length >= 4 && raw.take(4).all(Char::isDigit)) "${raw.take(4)} 年" else raw
    }
}
