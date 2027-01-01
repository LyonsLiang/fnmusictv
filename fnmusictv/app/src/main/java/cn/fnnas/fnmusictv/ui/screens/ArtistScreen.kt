package cn.fnnas.fnmusictv.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.ArtistAlbumEntry
import cn.fnnas.fnmusictv.ui.ArtistReturn
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 歌手页（2026-12-28 按用户确认的 p1/p2 重新对齐）。
 *
 * 结构（1920×1080，1dp = 1px；页面强制 density 160）：
 * - 满幅歌手写真**固定**铺满整屏作为整页背景，不随 LazyColumn 滚动；
 *   默认页（顶部）是清晰写真 + 静态竖向渐变压暗；焦点进入「代表专辑」及以下时，
 *   背景切换为预模糊 + 整体压暗的版本（同一模式，不再全局模糊）；
 * - 标题行：播放 / 收藏 / 更多三圆钮统一 68px，位于同一水平线；收藏与更多间距 22、右边距 80；
 *   艺人名 76 Bold；默认焦点在播放圆钮（收藏 / 更多是占位：可聚焦，点击无动作）；
 * - 标题行下方直接是「歌曲排行」：最多 14 首，2 行横向滚动（每列上下两首，上下键在同列切换），
 *   普通气泡 560×112、聚焦气泡 610×122（只缩放绘制不改布局槽），行列间距 40、左边距 80；
 *   p1 里「焦点落到代表专辑时，第二行歌曲在最上面」由本页的焦点滚动实现；
 * - 下面保持「代表专辑」（两张 1160×580 大卡，聚焦 1.043× 放大到 1210×605）与「专辑」横排不动。
 *   - 代表专辑取 Apple Music 编辑手记（`AlbumIntroStore`）；陶喆固定《黑色柳丁》《I'm O.K.》。
 * - 已按要求移除「最新发行」「热门歌曲」「音乐视频」。
 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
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
    // 性能：整页是 LazyColumn：hero、各分区按需组合；专辑横排改 LazyRow 惰性加载（2026-11-30）。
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
    // 2027-01-01 修「从底部专辑行 ↑ 回代表专辑卡两下」：纵向滚动要跨过「歌曲排行」，
    // 排行 item 在视口外已被回收，滚回来那一帧同步重新组合 RankGrid（8 张歌曲卡 + LazyRow 测量），
    // 真机一帧主线程 ~47ms、连累下一帧丢 vsync（表现为卡两下）。
    // 给 LazyColumn 配 cache window：视口上方的标题 / 排行留在预组合缓存里，上行时直接复用。
    val scroll = rememberLazyListState(
        cacheWindow = LazyLayoutCacheWindow(
            ahead = ARTIST_CACHE_AHEAD,
            behind = ARTIST_CACHE_BEHIND,
        ),
        initialFirstVisibleItemIndex = albumReturnSnap?.index ?: returnSnap?.index ?: 0,
        initialFirstVisibleItemScrollOffset = albumReturnSnap?.offset ?: returnSnap?.offset ?: 0,
    )
    val rankRowState = rememberLazyListState()
    // 背景模糊区间由「焦点在哪一段」决定，而不是滚动是否离开顶部：
    // 从代表专辑按上回歌曲排行时，焦点一离开代表专辑就开始淡出，和回顶动画同时进行，
    // 不再等滚到 0 才从模糊突然变清晰（2026-12-29 真机反馈）。
    // 初始值按快照的滚动位置取，避免从专辑页返回时先闪一帧清晰背景。
    // 2026-12-29：只有从专辑页返回（焦点在代表专辑 / 专辑卡）才以模糊态起手；
    // 从播放页返回歌曲第二行时滚动位置是 64，旧写法 offset>0 会闪一帧模糊（焦点其实在清晰区）。
    val backdropBlur = remember(scroll) { mutableStateOf(albumReturnSnap != null) }
    // 歌曲卡按 track guid 建 requester：歌曲排行是异步算的 / 冷启动快照后到时，requester 跟着歌走。
    val songs = remember(tracks) { tracks.take(14) }
    val cardFocus = remember(songs) { songs.associate { it.guid to FocusRequester() } }
    val playFocus = remember { FocusRequester() }
    // 专辑卡的 requester：两个区块各一张表（同一张专辑可能同时出现在代表专辑 / 底部横排，
    // 一个 FocusRequester 不能挂在多个节点上）。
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
    // 排行重排后歌卡 requester 跟着 guid 走（见 cardFocus），这里按当前 songs 找列并恢复横向位置。
    var restoreDone by remember(artist?.guid) { mutableStateOf(false) }
    LaunchedEffect(returnSnap, tracks) {
        val snap = returnSnap ?: return@LaunchedEffect
        // 从专辑页回来时由下面的专辑快照还原接管，避免两条恢复路径互相抢焦点。
        if (albumReturnSnap != null) return@LaunchedEffect
        val focusKey = snap.focusKey
        val target = if (focusKey == null) playFocus else cardFocus[focusKey]
        // 曲目还在加载时先别清快照，等 tracks 到了 effect 会以新 tracks 重来。
        if (target == null) return@LaunchedEffect
        if (focusKey != null && !restoreDone) {
            // 歌曲排行改成横向滚动后，focusKey 可能在当前视口之外：先把那一列滚回来。
            val trackIndex = songs.indexOfFirst { it.guid == focusKey }
            if (trackIndex >= 0) {
                runCatching { rankRowState.scrollToItem(trackIndex / 2) }
            }
        }
        if (restoreDone) {
            runCatching { target.requestFocus() }
            return@LaunchedEffect
        }
        if (vm.playerReturn === snap) vm.playerReturn = null
        repeat(15) {
            // 等首帧布局/滚动初值落位后再聚焦；排行结果回来前目标卡可能还没挂上 requester，失败就继续等。
            delay(80)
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
            ArtistAlbumEntry.Featured -> featuredFocus[snap.albumGuid] ?: return@LaunchedEffect
            ArtistAlbumEntry.Row -> albumRowFocus[snap.albumGuid] ?: return@LaunchedEffect
            // 「最新发行」已移除，旧快照的 Latest 入口没有目标：按消费处理即可。
            ArtistAlbumEntry.Latest -> return@LaunchedEffect
        }
        if (snap.entry == ArtistAlbumEntry.Row) suppressAlbumRowScroll = true
        repeat(15) {
            delay(80)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) {
                // 焦点落位后，焦点系统 / LazyRow 可能已经把行滚动挪过位置；等它稳定下来再把
                // 三个滚动容器强制回到快照值，保证纵向、两个横排都与离开前逐像素一致。
                delay(120)
                scroll.scrollToItem(snap.index, snap.offset)
                albumRowState.scrollToItem(snap.albumRowIndex, snap.albumRowOffset)
                featuredScroll.scrollTo(snap.featuredScroll)
                suppressAlbumRowScroll = false
                return@LaunchedEffect
            }
        }
        suppressAlbumRowScroll = false
    }
    // 打开歌手页（没有返回快照）默认焦点落在播放圆钮。
    LaunchedEffect(artist?.guid, returnSnap, albumReturnSnap) {
        if (returnSnap != null || albumReturnSnap != null) return@LaunchedEffect
        repeat(3) {
            delay(80)
            if (runCatching { playFocus.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }

    val density = LocalDensity.current
    // 参考 5/6/8：焦点在代表专辑时，第二行歌曲槽顶 = 视口 y≈26
    // （LazyRow 顶 + 5 内容内边距 + 112 卡高 + 40 行距）。
    val rankSecondRowOffsetPx = with(density) {
        (RANK_CONTENT_PADDING + RANK_CARD_HEIGHT + RANK_CARD_GAP).toPx()
    }
    val rankAnchorY = with(density) { 26.dp.toPx() }
    // 记录歌曲排行 LazyRow 在窗口中的 y（只在它的 onGloballyPositioned 时更新），用来平滑地
    // 把「第二行歌曲」对准视口顶部。返回自专辑页等极端情况由可见性守卫触发 fallback。
    // 用普通容器而不是 State：这个值只在焦点回调里按需读取，滚动时每帧写 State 会无谓地
    // 产生快照事务（真机上表现为滚动掉帧）。
    val rankRowTopPx = remember { FloatBox() }
    val scope = rememberCoroutineScope()
    var verticalScrollJob by remember { mutableStateOf<Job?>(null) }
    var featuredScrollJob by remember { mutableStateOf<Job?>(null) }
    // 参考 5/6/8：焦点在代表专辑时，下一段（专辑区）比焦点在专辑行（9 号）时整体低约 18px。
    // 用绘制位移复现（不改布局高度）：9 号页焦点在专辑行时位移为 0，专辑行 320 锚点保持精确。
    var featuredRowFocused by remember { mutableStateOf(false) }
    val featuredSectionShift by animateDpAsState(
        targetValue = if (featuredRowFocused) FEATURED_FOCUSED_SECTION_SHIFT else 0.dp,
        animationSpec = androidx.compose.animation.core.tween(FEATURED_FOCUS_MS),
        label = "artistFeaturedSectionShift",
    )
    // 2026-12-29：专辑横排获得焦点时，参考会为 1.15× 放大多让出约 20px 顶部空间
    // （5 号页未聚焦封面顶 941 / 标签字形底 922；9 号页聚焦封面顶 321 / 标签底 302）。
    var albumRowFocused by remember { mutableStateOf(false) }
    // 2026-12-29：按参考 1→9 顺序补显式跨区块焦点链（几何搜索落不到行首 / 跨不回代表专辑）。
    // 目标 requester 只在目标卡真正处于组合树 / 可见时才启用：LazyRow 横向滚走后首列会被回收，
    // 直接 requestFocus 会抛「FocusRequester is not initialized」；此时退回几何搜索（不崩）。
    val rankFirstColumnVisible by remember(songs) {
        derivedStateOf { rankRowState.layoutInfo.visibleItemsInfo.any { it.index == 0 } }
    }
    val featuredRowVisible by remember {
        derivedStateOf { scroll.layoutInfo.visibleItemsInfo.any { it.key == "featured-row" } }
    }
    val albumFirstVisible by remember {
        derivedStateOf { albumRowState.layoutInfo.visibleItemsInfo.any { it.index == 0 } }
    }
    val songFirstFocus = if (rankFirstColumnVisible) songs.getOrNull(0)?.let { cardFocus[it.guid] } else null
    val songSecondFocus = if (rankFirstColumnVisible) songs.getOrNull(1)?.let { cardFocus[it.guid] } else null
    val sortedAlbums = remember(albums) { albumsByReleaseYear(albums) }
    val featuredFirstFocus = if (featuredRowVisible) {
        topAlbums.firstOrNull()?.let { featuredFocus[it.guid] }
    } else {
        null
    }
    val albumFirstFocus = if (albumFirstVisible) {
        sortedAlbums.firstOrNull()?.let { albumRowFocus[it.guid] }
    } else {
        null
    }
    // 第二行歌曲的「下一段」：代表专辑第一张；没有代表专辑就落专辑横排第一张。
    val nextSectionFocus = featuredFirstFocus ?: albumFirstFocus
    // 2026-12-31（44.70）：第二行第一首按 ↑ 不能复用 nextSectionFocus。
    // 有代表专辑时仍回代表专辑第一张（参考 7→8）；没有代表专辑时回同列第一行第一首。
    // 旧实现复用 nextSectionFocus，无代表专辑时它会退化成 albumFirstFocus，
    // 于是第二行第一首 ↑ 落到专辑行，而专辑卡默认几何 ↑ 又正好取到正上方的第二行第一首，
    // 形成「专辑行第一张 ↔ 第二行第一首」两步循环，从底部按 ↑ 永远回不到第一行第一首（TWICE 真机实测）。
    val secondRowUpFocus = featuredFirstFocus ?: songFirstFocus
    // 代表专辑按 ↑：参考 6→7 落歌曲排行第二行第一首（没有第二行时退回第一首）。
    val featuredUpFocus = if (featuredRowVisible) songSecondFocus ?: songFirstFocus else null
    // 2026-12-29（返回路径修复）：参考 1→9 只定义了 7→8（第二行第一首 ↑ → 代表专辑左卡），
    // 没有定义左卡 ↑。若左卡 ↑ 也落第二行第一首，会形成 7↔8 循环：从底部按 ↑ 是
    // 9→8→7→8→…，永远回不到顶部（真机实测）。这里让左卡 ↑ 直接回第一行第一首
    // （1→9 的 6→7 / 7→8 / 8→9 都保持不变）；底部 ↑ 的路径变为 9→8→第一行第一首→播放。
    val featuredLeftUpFocus = if (featuredRowVisible) songFirstFocus ?: songSecondFocus else null
    // 专辑横排 item 在 LazyColumn 里的下标（有代表专辑时：标题0/排行1/代表头2/代表行3/专辑头4/专辑行5）。
    val albumRowItemIndex = if (topAlbums.isNotEmpty()) 5 else 3

    fun focusSongCard(row: Int) {
        // 2026-12-29 按参考 3/4/7：焦点在歌曲第一行 → 回页面顶部（滚动 0）；
        // 焦点在第二行 → 页面上滚约 64px，露出「代表专辑」标题和卡片顶，背景仍清晰。
        backdropBlur.value = false
        val targetOffset = with(density) { if (row == 1) RANK_SECOND_ROW_FOCUS_SCROLL.roundToPx() else 0 }
        if (scroll.firstVisibleItemIndex == 0 && scroll.firstVisibleItemScrollOffset == targetOffset) return
        verticalScrollJob?.cancel()
        verticalScrollJob = scope.launch {
            runCatching { scroll.animateScrollToItem(0, targetOffset) }
        }
    }

    fun focusFeaturedCard() {
        // 参考 5/6/8：焦点进入「代表专辑」时，第二行歌曲槽顶滚到视口 y≈26，
        // 代表专辑标题（字形 196..224）与聚焦后的卡片（237.5..842.5）完整可见。
        // 只在本页处理；代表专辑/专辑自身不再改版。
        backdropBlur.value = true
        verticalScrollJob?.cancel()
        verticalScrollJob = scope.launch {
            val rankItemVisible = scroll.layoutInfo.visibleItemsInfo.any { it.index == RANK_ITEM_INDEX }
            val rowTop = rankRowTopPx.value
            if (rankItemVisible && rowTop != null) {
                val delta = rowTop + rankSecondRowOffsetPx - rankAnchorY
                if (abs(delta) > 0.5f) runCatching { scroll.animateScrollBy(delta) }
                return@launch
            }
            // 当前歌曲排行不在视口：直接动画到「第二行顶 = 26」的最终锚点。
            // 排行 item 顶到第二行顶还要算分区标题 51 + 间距 2（旧实现用 142，少算标题 → 落 67px）。
            val labelOffsetPx = with(density) { (SECTION_LABEL_HEIGHT + RANK_LABEL_SPACER).toPx() }
            val anchorOffset = (labelOffsetPx + rankSecondRowOffsetPx - rankAnchorY).roundToInt()
            runCatching { scroll.animateScrollToItem(RANK_ITEM_INDEX, scrollOffset = anchorOffset) }
        }
    }

    /**
     * 2026-12-29（代表专辑缩放）：聚焦卡绕中心放大 1.043×，左右各外扩 25px。
     * 参考 5/6 号：左卡聚焦时行滚到 0（base 80..1240 → 放大 55..1265），
     * 右卡聚焦时行滚到末尾（base 680..1840 → 放大 655..1865）。
     * 规则 = 让未聚焦布局槽的卡片完整落在 80..1840 安全区内，放大后自然外扩到 55/1865。
     * 不用默认 bringIntoView：它只按布局槽滚动，算不出放大后的外扩量。
     */
    fun revealFeaturedCard(index: Int) {
        if (topAlbums.isEmpty()) return
        val cardPx = with(density) { FEATURED_CARD_WIDTH.toPx() }
        val gapPx = with(density) { FEATURED_CARD_GAP.toPx() }
        val marginPx = with(density) { FEATURED_ROW_MARGIN.toPx() }
        val pitchPx = cardPx + gapPx
        // 横向 80 边距在滚动内容里（滚动容器全屏 1920，不裁掉聚焦放大外扩的 25px）：
        // 内容宽 = 80 + 卡 + 间距 + 卡 + 80；viewport = 内容宽 − maxScroll。
        val contentPx = 2 * marginPx + topAlbums.size * cardPx + (topAlbums.size - 1) * gapPx
        val maxScroll = featuredScroll.maxValue
        if (maxScroll <= 0 || maxScroll == Int.MAX_VALUE) return
        val viewportPx = contentPx - maxScroll
        // 让布局槽卡片完整落在 80..1840：末张右缘 1840（放大后 1865），首张左缘 80（放大后 55）。
        val target = (marginPx + index * pitchPx + cardPx - (viewportPx - marginPx))
            .coerceIn(0f, maxScroll.toFloat())
            .roundToInt()
        if (featuredScroll.value == target) return
        featuredScrollJob?.cancel()
        featuredScrollJob = scope.launch {
            runCatching { featuredScroll.animateScrollTo(target) }
        }
    }

    /**
     * 2026-12-29 参考 9 号：专辑卡聚焦时把整行滚到视口 320（专辑标题字形顶 ≈279、聚焦封面顶 ≈320）。
     * 默认 bringIntoView 只把卡片带到视口底部（旧实现约 640），标题 / 年份会被裁掉。
     */
    fun focusAlbumCard() {
        backdropBlur.value = true
        // 从专辑详情返回时由 restore 精确还原三个滚动位置，这里不要抢滚动。
        if (suppressAlbumRowScroll) return
        // 2026-12-29 用户反馈：进入专辑行不改变代表行横向位置。
        // 默认 ↓ 路径（5→9）第一张保持 80..1240 完整可见；从右卡（6）下来保持其当前位置（600）。
        verticalScrollJob?.cancel()
        verticalScrollJob = scope.launch {
            val targetY = with(density) { ALBUM_CARD_FOCUS_ANCHOR.roundToPx() }
            if (scroll.layoutInfo.visibleItemsInfo.none { it.key == "albums-row" }) {
                runCatching { scroll.animateScrollToItem(albumRowItemIndex, 0) }
            }
            val placed = scroll.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "albums-row" }
            val delta = (placed?.offset ?: 0) - targetY
            if (abs(delta) > 0.5f) runCatching { scroll.animateScrollBy(delta.toFloat()) }
        }
    }

    val focusScrollSpec = remember(density.density) {
        ArtistFocusScrollSpec(
            suppressedSizesPx = setOf(
                with(density) { HERO_CIRCLE_SIZE.toPx() },      // 播放 / 收藏 / 更多圆钮
                with(density) { RANK_CARD_HEIGHT.toPx() },      // 歌曲气泡高度（LazyColumn 纵向）
                with(density) { RANK_CARD_WIDTH.toPx() },       // 歌曲气泡宽度（LazyRow 横向）
                with(density) { FEATURED_CARD_HEIGHT.toPx() },  // 代表专辑卡高度（LazyColumn 纵向）
                with(density) { FEATURED_CARD_WIDTH.toPx() },   // 代表专辑卡宽度（行内横向由 revealFeaturedCard 控制）
                with(density) { ALBUM_CARD_WIDTH.toPx() },      // 专辑卡宽度（LazyRow 横向，本页显式滚动）
            ),
            // 专辑卡焦点节点高度随标题行数约 417/426（离屏）——纵向也不让系统默认滚动，
            // 由 focusAlbumCard 精确把整行锚到 y=320（参考 9 号）。
            suppressedRangesPx = listOf(
                with(density) { 380.dp.toPx()..560.dp.toPx() },
            ),
        )
    }
    Box(Modifier.fillMaxSize()) {
        // 默认页（顶部）保持清晰写真；焦点进入「代表专辑」/「专辑」后切换成固定预模糊 + 压暗底图。
        ArtistBackdrop(
            coverId = artist?.coverId,
            blurZone = backdropBlur,
            modifier = Modifier.fillMaxSize(),
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides focusScrollSpec) {
            LazyColumn(Modifier.fillMaxSize(), state = scroll) {
                // ① 标题行（写真背景已经在背后，这里只占位让内容落在约 590）
                item(key = "title") {
                    Column {
                        Spacer(Modifier.height(572.dp))
                        Row(
                            Modifier.fillMaxWidth().height(ARTIST_TITLE_ROW_HEIGHT).padding(horizontal = 80.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlayCircle(
                                size = HERO_CIRCLE_SIZE,
                                focusRequester = playFocus,
                                downFocus = songs.getOrNull(0)?.let { cardFocus[it.guid] },
                                onFocused = { backdropBlur.value = false },
                            ) {
                                recordPlayerReturn(null)
                                onPlayAll(0)
                            }
                            Spacer(Modifier.width(34.dp))
                            StretchedText(
                                artist?.name.orEmpty(),
                                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 76.sp, color = Color.White, fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.weight(1f))
                            // 占位按钮：可聚焦（保留原有焦点导航），点击不做任何事。
                            // 收藏按参考用星形（2026-12-29）。
                            HeroCircleButton(
                                downFocus = songs.getOrNull(0)?.let { cardFocus[it.guid] },
                                onFocused = { backdropBlur.value = false },
                            ) { color ->
                                FnIcons.Star(38.dp, color, filled = false)
                            }
                            Spacer(Modifier.width(22.dp))
                            HeroCircleButton(
                                downFocus = songs.getOrNull(0)?.let { cardFocus[it.guid] },
                                onFocused = { backdropBlur.value = false },
                            ) { color ->
                                FnIcons.More(42.dp, color)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }
                }

                // ② 歌曲排行：最多 14 首，2 行横向滚动（每列上下两首，上下键在同列切换）
                item(key = "rank") {
                    Column(Modifier.fillMaxWidth()) {
                        Box(Modifier.padding(start = 80.dp)) { SectionLabel("歌曲排行") }
                        // 分区标题固定 51 行盒后，这里由 5 → 1，让第一行歌曲顶仍停在 759。
                        Spacer(Modifier.height(RANK_LABEL_SPACER))
                        RankGrid(
                            songs = songs,
                            state = rankRowState,
                            focusFor = { guid -> cardFocus[guid] },
                            firstRowUpFocus = playFocus,
                            secondRowUpFocus = secondRowUpFocus,
                            nextSectionFocus = nextSectionFocus,
                            onFocused = { row -> focusSongCard(row) },
                            onPlayAll = { index ->
                                val track = songs.getOrNull(index)
                                if (track != null) recordPlayerReturn(track.guid)
                                onPlayAll(index)
                            },
                            modifier = Modifier.fillMaxWidth().onGloballyPositioned {
                                rankRowTopPx.value = it.positionInRoot().y
                            },
                        )
                    }
                }

                // ③ 代表专辑（E05：带 Apple Music 编辑手记的专辑；陶喆固定黑色柳丁 / I'm O.K.）
                if (topAlbums.isNotEmpty()) {
                    item(key = "featured-header") {
                        // 参考 5 号：第二行歌曲底 137.5 → 标题字形顶 196（58.5）；
                        // 标题字形底 224 → 未聚焦卡顶 250（26），聚焦卡顶 237.5 由缩放外扩 12.5 得到。
                        Spacer(Modifier.height(43.dp))
                        Box(Modifier.padding(start = 80.dp)) { SectionLabel("代表专辑") }
                        Spacer(Modifier.height(0.dp))
                    }
                    item(key = "featured-row") {
                        Box(Modifier.fillMaxWidth().onFocusChanged { featuredRowFocused = it.hasFocus }) {
                            Row(
                                // 参考 5/6：行边距 80 + 间距 40 + base 卡 1160×580。
                                // 边距必须放在 horizontalScroll 的**内容里**（旧实现放外层会把滚动容器裁在
                                // x=80..1840：真机 06 帧左卡被裁到 x<60 不可见、聚焦外扩 25px 也会被切）。
                                // 内容宽 80+1160+40+1160+80 = 2520，viewport 1920，maxScroll 600；
                                // 滚动 0 时左卡 80..1240（放大 55..1265），滚到 600 时右卡 680..1840（放大 655..1865）。
                                // 高度 606 = 13 + 580 + 13：横向滚动容器会按自身高度裁切，必须把
                                // 聚焦时上下各外扩 12.5px 的余量留在滚动视口内（同歌曲行 5 / 专辑行 24 的做法）。
                                Modifier
                                    .fillMaxWidth()
                                    .height(FEATURED_ROW_HEIGHT)
                                    .horizontalScroll(featuredScroll)
                                    .padding(horizontal = FEATURED_ROW_MARGIN, vertical = FEATURED_ROW_VPAD),
                                horizontalArrangement = Arrangement.spacedBy(FEATURED_CARD_GAP),
                            ) {
                                topAlbums.forEachIndexed { index, album ->
                                    FeaturedAlbumCard(
                                        album = album,
                                        intro = topAlbumIntros.getOrNull(index),
                                        onOpen = {
                                            recordAlbumReturn(it, ArtistAlbumEntry.Featured)
                                            onOpenAlbum(it)
                                        },
                                        onFocused = {
                                            focusFeaturedCard()
                                            revealFeaturedCard(index)
                                        },
                                        focusRequester = featuredFocus[album.guid],
                                        upFocus = if (index == 0) featuredLeftUpFocus else featuredUpFocus,
                                        downFocus = albumFirstFocus,
                                        leftFocus = topAlbums.getOrNull(index - 1)?.let { featuredFocus[it.guid] },
                                        rightFocus = topAlbums.getOrNull(index + 1)?.let { featuredFocus[it.guid] },
                                    )
                                }
                            }
                        }
                    }
                }

                // ④ 专辑：LazyRow 惰性组合（周杰伦 15 张时只建视口内的几张）
                item(key = "albums-header") {
                    // 参考 9 号（行顶锚到 320）：代表专辑未聚焦卡底 231.5 → 专辑字形顶 278..306
                    // → 聚焦封面顶 320；这里 24 + 51 + 1 = 76 让行顶落在内容坐标 1805。
                    // 焦点在代表专辑（5/6/8）时整段视觉下移 18px（参考专辑区 895..921，而不是 877..905）。
                    Column(Modifier.graphicsLayer { translationY = featuredSectionShift.toPx() }) {
                        Spacer(Modifier.height(24.dp))
                        Box(Modifier.padding(start = 80.dp)) { SectionLabel("专辑") }
                        // 未聚焦时横排上内边距 2，聚焦后 24（由 AlbumLazyRow 内部切换）。
                        Spacer(Modifier.height(1.dp))
                    }
                }
                item(key = "albums-row") {
                    Column(Modifier.graphicsLayer { translationY = featuredSectionShift.toPx() }) {
                        Box(Modifier.fillMaxWidth().onFocusChanged { albumRowFocused = it.hasFocus }) {
                            AlbumLazyRow(
                                albums = sortedAlbums,
                                state = albumRowState,
                                rowFocused = albumRowFocused,
                                onOpen = {
                                    recordAlbumReturn(it, ArtistAlbumEntry.Row)
                                    onOpenAlbum(it)
                                },
                                focusFor = { guid -> albumRowFocus[guid] },
                                suppressAutoScroll = { suppressAlbumRowScroll },
                                onFocused = { focusAlbumCard() },
                            )
                        }
                        // 2026-12-29：参考 9 号页把专辑行滚到视口 320（下方由「音乐视频」行提供余量）；
                        // 本 App 按用户要求不做音乐视频，这里用底部留白提供同样的可滚动余量。
                        // 代表专辑卡降为 580 后上方内容少了 30px，留白 300 → 340 保证 320 锚点仍能滚到。
                        Spacer(Modifier.height(340.dp))
                    }
                }
            }
        }
    }
}

/** 歌曲排行 2×N（列优先）：每列上下两首，一屏约 3 列半，横向滚动。 */
@Composable
private fun RankGrid(
    songs: List<Track>,
    state: LazyListState,
    focusFor: (String) -> FocusRequester?,
    firstRowUpFocus: FocusRequester? = null,
    secondRowUpFocus: FocusRequester? = null,
    nextSectionFocus: FocusRequester? = null,
    onFocused: (Int) -> Unit,
    onPlayAll: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = remember(songs) { songs.chunked(2) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgeMarginPx = with(density) { 80.dp.toPx() }
    val pitchPx = with(density) { (RANK_CARD_WIDTH + RANK_CARD_GAP).toPx() }
    val cardWidthPx = with(density) { RANK_CARD_WIDTH.toPx() }
    // 横向只做「刚好露出」滚动：聚焦列已经完整在屏内时不移动整行。
    fun revealColumn(columnIndex: Int) {
        val layout = state.layoutInfo
        val visible = layout.visibleItemsInfo
        val anchor = visible.firstOrNull() ?: return
        // 目标列还没组合时，用可见列 + 固定列距推算它当前的位置；
        // 不能退回 animateScrollToItem(index)：那会把内容圆点对齐到视口 0，吃掉 80px 左边距。
        val item = visible.firstOrNull { it.index == columnIndex }
        val itemOffset: Float =
            item?.offset?.toFloat() ?: (anchor.offset.toFloat() + (columnIndex - anchor.index) * pitchPx)
        val delta = artistRevealDelta(
            itemOffsetPx = itemOffset,
            itemSizePx = item?.size?.toFloat() ?: cardWidthPx,
            viewportStartOffsetPx = layout.viewportStartOffset,
            viewportSizePx = layout.viewportSize.width,
            edgeInsetPx = edgeMarginPx,
        )
        if (abs(delta) > 0.5f) scope.launch { state.animateScrollBy(delta) }
    }
    LazyRow(
        modifier = modifier,
        state = state,
        contentPadding = PaddingValues(
            start = 80.dp,
            end = 80.dp,
            top = RANK_CONTENT_PADDING,
            bottom = RANK_CONTENT_PADDING,
        ),
        horizontalArrangement = Arrangement.spacedBy(RANK_CARD_GAP),
    ) {
        itemsIndexed(columns, key = { _, pair -> pair.joinToString("|") { it.guid } }) { columnIndex, pair ->
            Column(
                Modifier.width(RANK_CARD_WIDTH),
                verticalArrangement = Arrangement.spacedBy(RANK_CARD_GAP),
            ) {
                pair.forEach { track ->
                    // 按 track guid 加 key：重新排序时卡片跟着歌走，焦点不会留在旧槽位/别的歌上。
                    key(track.guid) {
                        // 用户确认：焦点按上下键应在「同一列」上下两首之间切换。
                        val top = pair.getOrNull(0)
                        val bottom = pair.getOrNull(1)
                        val isBottom = track === bottom
                        SongRankCard(
                            track = track,
                            modifier = Modifier.width(RANK_CARD_WIDTH),
                            focusRequester = focusFor(track.guid),
                            // 2026-12-29 参考 1→9：第一行 ↑ → 顶部播放圆钮、↓ → 同列第二行；
                            // 第二行 ↓ → 下一段（代表专辑第一张 / 无则专辑横排第一张），
                            // 第二行第一首 ↑ → 代表专辑第一张（参考 7→8；无代表专辑时回同列第一行第一首，
                            // 2026-12-31 修复：不再复用 down 目标，否则会与专辑行形成循环）、
                            // 其余列 ↑ → 同列第一行。
                            upFocus = if (isBottom) {
                                if (columnIndex == 0) {
                                    secondRowUpFocus ?: top?.let { focusFor(it.guid) }
                                } else {
                                    top?.let { focusFor(it.guid) }
                                }
                            } else {
                                firstRowUpFocus
                            },
                            downFocus = if (isBottom) {
                                nextSectionFocus
                            } else {
                                bottom?.let { focusFor(it.guid) } ?: nextSectionFocus
                            },
                            onFocused = {
                                onFocused(if (isBottom) 1 else 0)
                                // 聚焦列完整可见时不滚；只在列被裁切 / 不在视口时补足。
                                revealColumn(columnIndex)
                            },
                            onClick = { onPlayAll(songs.indexOf(track).coerceAtLeast(0)) },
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
    rowFocused: Boolean = false,
    onOpen: (Album) -> Unit,
    focusFor: (String) -> FocusRequester? = { null },
    suppressAutoScroll: () -> Boolean = { false },
    onFocused: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgeMarginPx = with(density) { 80.dp.toPx() }
    val pitchPx = with(density) { (ALBUM_CARD_WIDTH + ALBUM_CARD_GAP).toPx() }
    val cardWidthPx = with(density) { ALBUM_CARD_WIDTH.toPx() }
    // 与歌曲排行同一套「刚好露出」逻辑：左边距 80、右边距 80 常驻，
    // 不再用 animateScrollToItem(index) 把卡片硬对齐到视口 0（真机表现为整排贴左边界）。
    fun revealAlbum(index: Int) {
        if (suppressAutoScroll()) return
        val layout = state.layoutInfo
        val visible = layout.visibleItemsInfo
        val anchor = visible.firstOrNull() ?: return
        val item = visible.firstOrNull { it.index == index }
        val itemOffset: Float =
            item?.offset?.toFloat() ?: (anchor.offset.toFloat() + (index - anchor.index) * pitchPx)
        val delta = artistRevealDelta(
            itemOffsetPx = itemOffset,
            itemSizePx = item?.size?.toFloat() ?: cardWidthPx,
            viewportStartOffsetPx = layout.viewportStartOffset,
            viewportSizePx = layout.viewportSize.width,
            edgeInsetPx = edgeMarginPx,
        )
        if (abs(delta) > 0.5f) scope.launch { state.animateScrollBy(delta) }
    }
    LazyRow(
        Modifier.fillMaxWidth(),
        state = state,
        // 2026-12-29 聚焦放大 1.15×（320 → 368，上下各外扩 24）+ 文字下移 24：
        // 未聚焦上内边距 2（与参考标签→封面间距一致）；聚焦后 24，容纳放大并让封面整体下移；
        // 文字下移的 24 由卡片内底部留白承担，下内边距固定 12；横向仍保持左右 80。
        contentPadding = PaddingValues(
            start = 80.dp,
            end = 80.dp,
            top = if (rowFocused) 24.dp else 2.dp,
            bottom = 12.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
    ) {
        itemsIndexed(albums, key = { _, a -> a.guid }) { index, album ->
            AlbumCoverCard(
                album = album,
                onOpen = onOpen,
                focusRequester = focusFor(album.guid),
                onFocused = {
                    onFocused()
                    // LazyRow 不会像 Row+horizontalScroll 那样自动把聚焦卡滚进视野（Lazy 只管组合和回收），
                    // 这里按「保持左右边距」的规则显式滚过去；已可见时几乎不产生位移。
                    revealAlbum(index)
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
    // 聚焦放大 1.15×：只改绘制、不改布局槽；横排 contentPadding 已预留余量，放大后不会被裁。
    // 标题 / 年份不缩放，随封面底边一起下移 24（与资料库专辑 / 艺人网格、专辑页「更多作品」一致）。
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.15f else 1f,
        animationSpec = androidx.compose.animation.core.tween(220),
        label = "artistAlbumScale",
    )
    val labelShift by animateDpAsState(
        // 2026-12-29：专辑行锚点修正到 320 后，参考 9 号聚焦标题 703..724 / 年份 739..759；
        // 未聚焦卡片标题 676 与参考一致。24 → 26 让聚焦文字再下移 2px。
        targetValue = if (focused) 26.dp else 0.dp,
        animationSpec = androidx.compose.animation.core.tween(220),
        label = "artistAlbumLabelShift",
    )
    Column(
        Modifier
            .width(ALBUM_CARD_WIDTH)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onOpen(album) },
    ) {
        Box(
            Modifier
                .size(ALBUM_CARD_WIDTH)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2C2C2E))
        ) {
            Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
        }
        // 参考 9 号：未聚焦封面底 665 → 标题字形顶 676（+11）；封面盒底 + 间距 5 ≈ 字形顶。
        Spacer(Modifier.height(5.dp))
        Column(Modifier.fillMaxWidth().graphicsLayer { translationY = labelShift.toPx() }) {
            StretchedText(
                album.name,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 30.sp,
                    // 参考实测：聚焦 #E0E0E0；未聚焦标题核心约 #A0A0A0（当前 #EDEDED 过亮）。
                    color = if (focused) Color(0xFFE0E0E0) else Color(0xFFA0A0A0),
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            StretchedText(
                album.year.orEmpty(),
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 28.sp,
                    // 参考实测：聚焦年份约 #A0A0A0；未聚焦约 #7E7E80（当前 #8E8E90 略亮）。
                    color = if (focused) Color(0xFFA0A0A0) else Color(0xFF7E7E80),
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        // 文字下移 24 是绘制层位移；在卡内补 24 底部留白，让焦点节点高度包含它，
        // 真机默认 bringIntoView 才能把聚焦后下移的标题 / 年份一起滚进视口（参考 9 号）。
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    // 2026-12-29：分区标题行盒固定 51（此前依赖字体度量：离屏 47 / 真机 42，导致真机整体高 16px）。
    Box(Modifier.height(SECTION_LABEL_HEIGHT)) {
        StretchedText(
            text,
            // 真机实测：当前 51 行盒里字形顶比参考高约 4px；文字下移 4，盒高不变。
            modifier = Modifier.padding(top = 4.dp),
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 32.sp,
                lineHeight = SECTION_LABEL_LINE_HEIGHT.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun PlayCircle(
    size: androidx.compose.ui.unit.Dp,
    focusRequester: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    // 参考聚焦圆 74 / 未聚焦 68（≈1.088×）：只缩放绘制，68 的布局槽 / 间距 / 右边距不变。
    val focusScale by animateFloatAsState(
        targetValue = if (focused) HERO_FOCUS_SCALE else 1f,
        animationSpec = androidx.compose.animation.core.tween(180),
        label = "artistPlayCircleScale",
    )
    Box(
        Modifier
            .size(size)
            .graphicsLayer { scaleX = focusScale; scaleY = focusScale }
            .clip(CircleShape)
            .background(if (focused) HERO_FOCUS_BG else HERO_PLAY_IDLE_BG)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(if (downFocus != null) Modifier.focusProperties { down = downFocus } else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        FnIcons.Play(38.dp, if (focused) HERO_FOCUSED_ICON else HERO_IDLE_ICON)
    }
}

@Composable
private fun HeroCircleButton(
    downFocus: FocusRequester? = null,
    onFocused: () -> Unit = {},
    content: @Composable (Color) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusScale by animateFloatAsState(
        targetValue = if (focused) HERO_FOCUS_SCALE else 1f,
        animationSpec = androidx.compose.animation.core.tween(180),
        label = "artistHeroCircleScale",
    )
    Box(
        Modifier
            .size(HERO_CIRCLE_SIZE)
            .graphicsLayer { scaleX = focusScale; scaleY = focusScale }
            .clip(CircleShape)
            .background(if (focused) HERO_FOCUS_BG else HERO_BUTTON_IDLE_BG)
            .then(if (downFocus != null) Modifier.focusProperties { down = downFocus } else Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            // 占位：与用户确认「点击完没有反应即可」。
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {},
        contentAlignment = Alignment.Center,
    ) { content(if (focused) HERO_FOCUSED_ICON else HERO_IDLE_ICON) }
}

/** 歌曲卡（排行通用）：槽 560×112，聚焦时只缩放绘制到 610×122；聚焦白底深字。 */
@Composable
private fun SongRankCard(
    track: Track,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) RANK_FOCUS_SCALE else 1f,
        animationSpec = androidx.compose.animation.core.tween(200),
        label = "artistSongCardScale",
    )
    Row(
        modifier
            .height(RANK_CARD_HEIGHT)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .background(if (focused) SONG_FOCUS_BG else SONG_IDLE_FILL)
            // 参考未聚焦气泡：白 6% 填充 + 全周 1px 白 14% 描边；聚焦浅胶囊无描边。
            .then(
                if (focused) {
                    Modifier
                } else {
                    Modifier.border(1.dp, SONG_IDLE_BORDER, RoundedCornerShape(20.dp))
                },
            )
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || downFocus != null) {
                    Modifier.focusProperties {
                        if (upFocus != null) up = upFocus
                        if (downFocus != null) down = downFocus
                    }
                } else {
                    Modifier
                }
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(RANK_CARD_HEIGHT).background(Color(0xFF2C2C2E))) {
            Cover(FnHttp.coverUrl(track.coverId, 200), Modifier.fillMaxSize(), targetPx = 160)
        }
        Spacer(Modifier.width(18.dp))
        Column {
            StretchedText(
                track.title,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 32.sp,
                    color = if (focused) Color(0xFF000000) else Color(0xFFE0E0E0),
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            StretchedText(
                listOfNotNull(track.album?.name, track.artistLine).joinToString(" · "),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, color = if (focused) Color(0xFF5A5A5C) else Color(0xFFA4A4A4)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 代表专辑大卡：未聚焦 1160×580（左 580 封面 + 580 说明面板），聚焦时绕中心放大 1.043×
 * 到 1210×605（参考 5/6 号实测；只缩放绘制，布局槽保持 1160×580）。
 * 简介 = Apple Music 编辑手记（`AlbumIntroStore`），固定 3 行截断；没有介绍时退回占位文案 [albumBlurb]。
 */
@Composable
private fun FeaturedAlbumCard(
    album: Album,
    intro: String?,
    onOpen: (Album) -> Unit,
    onFocused: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    rightFocus: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    // 参考未聚焦 1160×580 → 聚焦 1210×605（1.043×，绕卡片中心）；与歌曲胶囊 / 专辑封面同一套绘制缩放。
    val scale by animateFloatAsState(
        targetValue = if (focused) FEATURED_FOCUS_SCALE else 1f,
        animationSpec = androidx.compose.animation.core.tween(FEATURED_FOCUS_MS),
        label = "artistFeaturedCardScale",
    )
    Row(
        Modifier
            .width(FEATURED_CARD_WIDTH)
            .height(FEATURED_CARD_HEIGHT)
            // 缩放放在 clip / background 之前：整张卡（封面 + 面板 + 文字）一起放大；
            // 焦点节点仍是 1160×580 的布局槽，聚焦命中区不随动画抖动。
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(22.dp))
            // 参考：聚焦卡面板 #E0E0E0；未聚焦卡是白色 13% 半透明面板（实测随背景 100→82）+ 浅色字。
            .background(if (focused) FEATURED_FOCUS_BG else FEATURED_IDLE_PANEL)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (upFocus != null || downFocus != null || leftFocus != null || rightFocus != null) {
                    Modifier.focusProperties {
                        if (upFocus != null) up = upFocus
                        if (downFocus != null) down = downFocus
                        if (leftFocus != null) left = leftFocus
                        if (rightFocus != null) right = rightFocus
                    }
                } else {
                    Modifier
                },
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onOpen(album) },
    ) {
        Box(Modifier.width(FEATURED_COVER_WIDTH).height(FEATURED_CARD_HEIGHT).background(Color(0xFF2C2C2E))) {
            Cover(FnHttp.coverUrl(album.coverId, 640), Modifier.fillMaxSize(), targetPx = 640)
        }
        // 参考面板文字左内边距 ≈19（面板 660 / 标题墨迹 679）→ 布局 17 + 字形左偏 2；
        // 标题字形顶 = 未聚焦卡顶 +204（聚焦后绕中心放大 ≈ +213）。
        // 卡顶由 238（旧 1210×600 聚焦槽）改为未聚焦 250：padding top 206 → 198，
        // 让未聚焦标题字形顶仍落在 454、聚焦放大后落在 450（参考 5/6 实测）。
        Column(Modifier.padding(start = 17.dp, top = 198.dp, end = 20.dp)) {
            StretchedText(
                album.name,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 32.sp,
                    // 2026-12-29：标题行推进固定 42（CJK fallback 自然 42.2 / 拉丁 36.5 差 5.7px，会把
                    // 同一行两张卡片的年份 / 正文错开）；配合 Trim.None 让单行标题的行高真正生效。
                    lineHeight = 42.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Top,
                        trim = LineHeightStyle.Trim.None,
                    ),
                    color = if (focused) Color(0xFF000000) else FEATURED_IDLE_TITLE,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            // 参考 5/6：标题字形顶 → 年份字形顶 = 39（CJK）/ 42（拉丁），而标题本身 y 已对齐；
            // CJK fallback 自然行高 42.2 无法再压低，所以年份 / 正文整组上移 3px。
            Column(Modifier.graphicsLayer { translationY = (-3).dp.toPx() }) {
                StretchedText(
                    album.year.orEmpty(),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 30.sp,
                        color = if (focused) Color(0xFF848484) else FEATURED_IDLE_TEXT,
                    ),
                )
                // 参考 5/6：年份墨迹底 514 → 正文顶 531（间距 17）。
                Spacer(Modifier.height(3.dp))
                StretchedText(
                    // Apple Music 编辑手记正文（换行分段按原样渲染）；没有介绍时退回占位文案。
                    intro?.takeIf { it.isNotBlank() } ?: albumBlurb(album),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 28.sp,
                        // 2026-12-29：参考聚焦正文行距 ≈37.5（未聚焦 36），÷ 1.043 缩放 → base 36。
                        lineHeight = 36.sp,
                        color = if (focused) Color(0xFF848484) else FEATURED_IDLE_TEXT,
                    ),
                    // 固定 3 行截断，与 Apple Music 卡片一致。
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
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

// ── 歌手页焦点滚动用常量 ───────────────────────────────────────────────────────

/** p1 里歌曲排行 LazyRow 的实际内容内边距（上下各 5，给 1.089× 聚焦放大的 5px 扩边留出裁切余量）。 */
private val RANK_CONTENT_PADDING = 5.dp

/** 歌曲气泡普通槽尺寸（聚焦只缩放绘制到 610×122，不改变布局槽）。 */
private val RANK_CARD_WIDTH = 560.dp
private val RANK_CARD_HEIGHT = 112.dp
private val RANK_CARD_GAP = 40.dp

/** 610 / 560（≈ 1.089）。 */
private const val RANK_FOCUS_SCALE = 610f / 560f

/** 浏览器/预览标题行圆钮统一 68px。 */
private val HERO_CIRCLE_SIZE = 68.dp

/** 2026-12-29（1.7）：标题行固定 112px（此前依赖 76sp 艺人名字体度量，真机 100 / 离屏 112）。 */
private val ARTIST_TITLE_ROW_HEIGHT = 112.dp

/** 2026-12-29（1.7）：分区标题固定 51px 行盒（此前真机 42 / 离屏 47，真机整体高 16px）。 */
private val SECTION_LABEL_HEIGHT = 51.dp
private const val SECTION_LABEL_LINE_HEIGHT = 51

/** 2026-12-29（1.5）：焦点落在歌曲排行第二行时页面整体上滚量（参考 4/7 号约 64px）。 */
private val RANK_SECOND_ROW_FOCUS_SCROLL = 64.dp

/**
 * 歌曲排行分区标题与 LazyRow 之间的间距（标题行盒 51 + 2，再加上 5+112+40 才是第二行顶）。
 * 2026-12-29 代表专辑缩放轮：参考 4/5 号实测第一行卡顶 760、第二行 912（旧实现 759 / 911，高 1px）。
 */
private val RANK_LABEL_SPACER = 2.dp

/** 2026-12-29：专辑卡聚焦时整行滚动锚点（参考 9 号：专辑标题字形顶 279、聚焦封面顶 320）。 */
private val ALBUM_CARD_FOCUS_ANCHOR = 320.dp

/** 2026-12-29（1.1）：顶部圆钮焦点反白；参考聚焦圆底 #E0E0E0 + 黑图标、未聚焦白 23% / 7% + #E0E0E0 图标。 */
private val HERO_FOCUS_BG = Color(0xFFE0E0E0)
private val HERO_PLAY_IDLE_BG = Color(0x3CFFFFFF)
private val HERO_BUTTON_IDLE_BG = Color(0x12FFFFFF)
private val HERO_FOCUSED_ICON = Color(0xFF000000)
private val HERO_IDLE_ICON = Color(0xFFE0E0E0)

/** 参考聚焦圆 74 / 未聚焦 68（≈1.088×）。 */
private const val HERO_FOCUS_SCALE = 1.088f

/** 2026-12-29（1.8）：歌曲聚焦白胶囊统一到参考 #E0E0E0；未聚焦白 6% + 1px 白 14% 描边。 */
private val SONG_FOCUS_BG = Color(0xFFE0E0E0)
private val SONG_IDLE_FILL = Color(0x0FFFFFFF)
private val SONG_IDLE_BORDER = Color(0x24FFFFFF)

/** 2026-12-29（1.2）：代表专辑聚焦面板 #E0E0E0；未聚焦 = 白 13% 半透明面板 + 浅色字。 */
private val FEATURED_FOCUS_BG = Color(0xFFE0E0E0)
private val FEATURED_IDLE_PANEL = Color(0x21FFFFFF)
private val FEATURED_IDLE_TITLE = Color(0xFFA5A6A6)
private val FEATURED_IDLE_TEXT = Color(0xFF8E8E8E)

/**
 * 代表专辑大卡（2026-12-29 参考 5/6 实测）：未聚焦 1160×580、聚焦 1210×605（1.043×，绕中心），
 * 行左右边距 80、卡间距 40、聚焦左卡 55..1265 / 右卡 655..1865。
 */
private val FEATURED_CARD_WIDTH = 1160.dp
private val FEATURED_CARD_HEIGHT = 580.dp
private val FEATURED_COVER_WIDTH = 580.dp
private val FEATURED_CARD_GAP = 40.dp
private val FEATURED_ROW_MARGIN = 80.dp

/** 横向滚动容器高度 606 = 13 + 580 + 13：给聚焦缩放上下各外扩 12.5px 留出裁切余量。 */
private val FEATURED_ROW_VPAD = 13.dp
private val FEATURED_ROW_HEIGHT = FEATURED_CARD_HEIGHT + FEATURED_ROW_VPAD * 2f

/**
 * 艺人页纵向外层 LazyColumn 的预组合窗口（cache window，2027-01-01 修「专辑行 ↑ 回代表专辑卡两下」）。
 * 本页内容总高约 2600dp：标题 ~702 + 歌曲排行 ~326 + 代表专辑头 94 + 代表行 606 + 专辑头 76 + 专辑行 ~780。
 * behind 取 1800 覆盖视口上方全部区块（重点是把歌曲排行留在缓存里），ahead 取 700 让下方专辑行提前组合。
 */
private val ARTIST_CACHE_BEHIND = 1800.dp
private val ARTIST_CACHE_AHEAD = 700.dp

/** 1210 / 1160 ≈ 1.0431（参考 5/6：未聚焦 1160×580 → 聚焦 1210×605）。 */
private const val FEATURED_FOCUS_SCALE = 1210f / 1160f

/** 代表专辑卡聚焦缩放时长；本机动画缩放 0.5× 时实际约 110ms（歌曲卡 200 / 专辑封面 220 同量级）。 */
private const val FEATURED_FOCUS_MS = 220

/**
 * 焦点在代表专辑（5/6/8 号）时，下一段「专辑」整体比焦点在专辑行（9 号）时低约 18px：
 * 参考 5/6/8 专辑字形 895..921、9 号 278..306（换算内容坐标差 ≈18.5）。
 * 用绘制位移复现，不改布局高度，9 号页专辑行 320 锚点仍精确。
 */
private val FEATURED_FOCUSED_SECTION_SHIFT = 18.dp

/** 底部「专辑」横排卡片尺寸 / 间距（与 AlbumLazyRow 的 contentPadding、槽位一致）。 */
private val ALBUM_CARD_WIDTH = 320.dp
private val ALBUM_CARD_GAP = 40.dp

/** 歌手页背景：整屏写真的预模糊目标尺寸 / 模糊半径 / 压暗系数。 */
private const val ARTIST_BACKDROP_TARGET_PX = 320
private const val ARTIST_BACKDROP_BLUR_RADIUS = 8

/** 0.30 = 亮度压到 30%（比之前顶部透明的渐变整体更暗），模糊后不会显得发灰。 */
private const val ARTIST_BACKDROP_DIM = 0.30f

/**
 * 清晰 → 模糊 / 模糊 → 清晰的过渡时长。
 *
 * 按本机系统动画缩放 0.5 实际约 300ms：原来 220ms 缩放后只有约 110ms，整屏从暗模糊
 * 突然亮成清晰写真会显得突兀；这层是全屏背景，需要比普通焦点缩放更长一点。
 */
private const val ARTIST_BACKDROP_FADE_MS = 600

/** 默认页清晰写真上的静态竖向遮罩（顶部透明 → 底部压暗）；只在顶部状态显示。 */
private val ARTIST_SHARP_GRADIENT_STOPS = arrayOf(
    0.00f to Color(0x00000000),
    0.22f to Color(0x1A000000),
    0.42f to Color(0x4D000000),
    0.55f to Color(0x80000000),
    0.68f to Color(0xB3000000),
    0.76f to Color(0xC0000000),
    0.90f to Color(0xCC000000),
    1.00f to Color(0xD9000000),
)

/** 预模糊底图内存缓存（按封面 URL）：返回歌手页时直接命中，不再重新模糊、也不会先闪一下黑底。 */
private object ArtistBackdropCache {
    private val cache = LruCache<String, ImageBitmap>(8)
    fun get(url: String?): ImageBitmap? = url?.let(cache::get)
    fun put(url: String?, image: ImageBitmap) {
        if (!url.isNullOrBlank()) cache.put(url, image)
    }
}

/** 清晰写真上的渐变遮罩缓存（按高度）：普通页返回 / 上下切换时不再重建。 */
private object ArtistSharpGradientCache {
    private val cache = LruCache<Int, ImageBitmap>(4)
    fun get(heightPx: Int): ImageBitmap =
        cache.get(heightPx) ?: buildArtistSharpGradient(heightPx).also { cache.put(heightPx, it) }
}

/**
 * 歌手页固定背景：
 * - 默认页（标题行 / 歌曲排行在顶部）：清晰写真 + 静态竖向压暗渐变；
 * - 焦点进入「代表专辑」或更下面的「专辑」后：交叉淡入到预模糊 + 整体压暗底图；
 *   回到歌曲排行 / 顶部圆钮时立即开始淡回清晰，不等回顶滚动结束。
 *
 * 不用 RenderEffect / graphicsLayer 的实时模糊：这台电视关闭了 HWUI 局部重绘，实时模糊
 * 会每帧生成离屏图层（项目里专辑页背景曾因此每帧多 34ms）。这里在后台线程一次性算好
 * 一张低分辨率位图，之后每帧只画一张不透明位图，滚动时不动、不重算。
 */
@Composable
private fun ArtistBackdrop(
    coverId: String?,
    blurZone: State<Boolean>,
    modifier: Modifier = Modifier,
) {
    val sharpUrl = FnHttp.coverUrl(coverId, 1920)
    val blurUrl = FnHttp.coverUrl(coverId, ARTIST_BACKDROP_TARGET_PX)
    // 焦点区间只读 Boolean：滚动每帧变化时不会让整页重组；只在进入 / 离开代表专辑时翻转。
    val blurActive by blurZone
    val blurred by produceState<ImageBitmap?>(initialValue = ArtistBackdropCache.get(blurUrl), blurUrl) {
        if (value != null) return@produceState
        val source = runCatching { CoverLoader.load(blurUrl, ARTIST_BACKDROP_TARGET_PX) }.getOrNull()
            ?: return@produceState
        val result = withContext(Dispatchers.Default) {
            runCatching { buildArtistBackdrop(source) }.getOrNull()
        } ?: return@produceState
        ArtistBackdropCache.put(blurUrl, result)
        value = result
    }
    // 预模糊图还没到时继续显示清晰写真，不出现一帧黑底。
    val showBlur = blurActive && blurred != null
    val blurProgress by animateFloatAsState(
        targetValue = if (showBlur) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(ARTIST_BACKDROP_FADE_MS),
        label = "artistBackdropBlur",
    )
    Box(modifier.background(Palette.Bg)) {
        if (blurProgress < 1f) {
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - blurProgress }) {
                Cover(
                    sharpUrl,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholderColor = Palette.Bg,
                    targetPx = 1920,
                )
                ArtistSharpGradient(Modifier.fillMaxSize())
            }
        }
        if (blurProgress > 0f) {
            blurred?.let { image ->
                Image(
                    bitmap = image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = blurProgress },
                )
            }
        }
    }
}

/** 静态竖向压暗遮罩（默认清晰页用）；渐变只画一次到位图。 */
@Composable
private fun ArtistSharpGradient(modifier: Modifier = Modifier) {
    Box(
        modifier.drawWithCache {
            val heightPx = size.height.roundToInt().coerceAtLeast(1)
            val gradient = ArtistSharpGradientCache.get(heightPx)
            onDrawBehind {
                drawImage(
                    image = gradient,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(gradient.width, gradient.height),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.roundToInt(), heightPx),
                    filterQuality = FilterQuality.Low,
                )
            }
        }
    )
}

/** 生成清晰页的竖向压暗位图（宽 4px 足够，横向拉伸）。 */
private fun buildArtistSharpGradient(heightPx: Int): ImageBitmap {
    val width = 4
    val height = heightPx.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            ARTIST_SHARP_GRADIENT_STOPS.map { it.second.toArgb() }.toIntArray(),
            ARTIST_SHARP_GRADIENT_STOPS.map { it.first }.toFloatArray(),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    return bitmap.asImageBitmap()
}

/**
 * 把封面缩到长边 320、做两遍可分离盒式模糊（近似高斯），最后把 RGB 整体乘以 [ARTIST_BACKDROP_DIM]。
 * 全程纯 CPU、不创建离屏 GPU 层；写入 0xFF alpha 后按不透明位图绘制。
 */
private fun buildArtistBackdrop(source: Bitmap): ImageBitmap {
    val scale = (ARTIST_BACKDROP_TARGET_PX.toFloat() / maxOf(source.width, source.height))
        .coerceAtMost(1f)
    val w = (source.width * scale).roundToInt().coerceAtLeast(1)
    val h = (source.height * scale).roundToInt().coerceAtLeast(1)
    val small = if (w == source.width && h == source.height) source
    else Bitmap.createScaledBitmap(source, w, h, true)
    val count = w * h
    val pixels = IntArray(count)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    val r = IntArray(count)
    val g = IntArray(count)
    val b = IntArray(count)
    for (i in 0 until count) {
        val c = pixels[i]
        r[i] = (c ushr 16) and 0xFF
        g[i] = (c ushr 8) and 0xFF
        b[i] = c and 0xFF
    }
    val temp = IntArray(count)
    repeat(2) {
        boxBlurHorizontal(r, temp, w, h)
        boxBlurVertical(temp, r, w, h)
        boxBlurHorizontal(g, temp, w, h)
        boxBlurVertical(temp, g, w, h)
        boxBlurHorizontal(b, temp, w, h)
        boxBlurVertical(temp, b, w, h)
    }
    for (i in 0 until count) {
        val rr = (r[i] * ARTIST_BACKDROP_DIM).roundToInt().coerceIn(0, 255)
        val gg = (g[i] * ARTIST_BACKDROP_DIM).roundToInt().coerceIn(0, 255)
        val bb = (b[i] * ARTIST_BACKDROP_DIM).roundToInt().coerceIn(0, 255)
        pixels[i] = (0xFF shl 24) or (rr shl 16) or (gg shl 8) or bb
    }
    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** 横向盒式模糊（running sum，边缘 clamp 复制）。 */
private fun boxBlurHorizontal(channel: IntArray, out: IntArray, w: Int, h: Int) {
    val radius = ARTIST_BACKDROP_BLUR_RADIUS
    val window = radius * 2 + 1
    for (y in 0 until h) {
        val row = y * w
        var sum = 0
        for (i in -radius..radius) sum += channel[row + i.coerceIn(0, w - 1)]
        for (x in 0 until w) {
            out[row + x] = sum / window
            val outX = (x - radius).coerceIn(0, w - 1)
            val inX = (x + radius + 1).coerceIn(0, w - 1)
            sum += channel[row + inX] - channel[row + outX]
        }
    }
}

/** 纵向盒式模糊（running sum，边缘 clamp 复制）。 */
private fun boxBlurVertical(channel: IntArray, out: IntArray, w: Int, h: Int) {
    val radius = ARTIST_BACKDROP_BLUR_RADIUS
    val window = radius * 2 + 1
    for (x in 0 until w) {
        var sum = 0
        for (i in -radius..radius) sum += channel[i.coerceIn(0, h - 1) * w + x]
        for (y in 0 until h) {
            out[y * w + x] = sum / window
            val outY = (y - radius).coerceIn(0, h - 1)
            val inY = (y + radius + 1).coerceIn(0, h - 1)
            sum += channel[inY * w + x] - channel[outY * w + x]
        }
    }
}

/** 歌曲排行所在的 LazyColumn item index（0 = 标题行）。 */
private const val RANK_ITEM_INDEX = 1

/** 给鼠标/遥控回调用的可变单值容器（不参与 Compose 快照，避免滚动期间每帧写 State）。 */
private class FloatBox(var value: Float? = null)

/**
 * 横向焦点「刚好露出」的滚动距离（0 表示不动）。
 *
 * 左/右边距是内容的一部分，但焦点滚动必须把它们当成不可侵占的安全区：
 * 目标项左边不够 80 就向右滚，右边超过 1920-80 就向左滚。
 * 不能直接用 LazyRow 的 `animateScrollToItem(index)` / 默认 bringIntoView——它们会把目标项
 * 对齐到视口 0，把左边距吃掉（真机上整排专辑会贴到屏幕左边界）。
 */
internal fun artistRevealDelta(
    itemOffsetPx: Float,
    itemSizePx: Float,
    viewportStartOffsetPx: Int,
    viewportSizePx: Int,
    edgeInsetPx: Float,
): Float {
    val left = itemOffsetPx - viewportStartOffsetPx
    val right = left + itemSizePx
    return when {
        left < edgeInsetPx -> left - edgeInsetPx
        right > viewportSizePx - edgeInsetPx -> right - (viewportSizePx - edgeInsetPx)
        else -> 0f
    }
}

/**
 * 歌手页专用 bringIntoView 策略：
 * - 歌曲气泡（112 高 / 560 宽）、三个圆钮（68）、代表专辑大卡（600 高）、专辑卡（节点高
 *   约 380..560，含聚焦文字下移留白）不再让系统自动滚动，分别由本页显式控制
 *   （歌曲 0 / 64 滚动、代表专辑 / 专辑锚点）；横向 LazyRow 由 RankGrid / AlbumLazyRow 自己滚。
 * size 参数是聚焦节点在该滚动轴上的尺寸（dp=px，这里按密度换算），所以按尺寸识别即可。
 */
private class ArtistFocusScrollSpec(
    private val suppressedSizesPx: Set<Float>,
    private val suppressedRangesPx: List<ClosedFloatingPointRange<Float>> = emptyList(),
) : BringIntoViewSpec {
    private val fallback: BringIntoViewSpec = object : BringIntoViewSpec {}
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        if (suppressedSizesPx.any { abs(it - size) <= 2f }) return 0f
        if (suppressedRangesPx.any { size in it }) return 0f
        return fallback.calculateScrollDistance(offset, size, containerSize)
    }
}
