package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.HomeData
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.HeroCardView
import cn.fnnas.fnmusictv.ui.components.MediaCard
import cn.fnnas.fnmusictv.ui.components.NavBar
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.components.SectionHeader
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class HomeCallbacks(
    val onHeroClick: (Int) -> Unit,
    val onAlbumClick: (Album) -> Unit,
    val onAlbumPlay: (Album) -> Unit,
    val onTrackClick: (Track) -> Unit,
    val onNavSelect: (NavTarget) -> Unit,
)

/** 参考图里「当前聚焦分区」的标题会变白，并把该区标题滚到 y≈300。 */
private const val SectionAnchorY = 299

/** 行首留白（与参考图一致）。 */
private const val RowStartPad = 80

/**
 * 行内上下预留空间。
 *
 * 聚焦时大卡放大 1.13（550 → 621.5）、方卡 1.12（约 400 → 448），绘制范围会超出布局槽；
 * 而 `horizontalScroll` 会裁掉超出容器的内容 —— 卡片的圆角上半被切平、并且压住上面的分区标题。
 * 所以在**滚动容器内部**留出这部分余量（= 行距），放大后刚好放得下、也不会盖住标题：
 * 大卡 550×0.13/2 ≈ 36 → 38；方卡 400×0.12/2 ≈ 24 → 26。
 */
private val HeroRowPad = 38.dp
private val CardRowPad = 26.dp

/**
 * 焦点换卡时横向行的滚动策略（与参考客户端一致）：
 * 卡片已完整可见就**不动**（1→2、2→3、3→4 不整体移动）；越界时按「最小位移」滚到能放下
 * 这张卡为止——大卡步长 450、方卡步长 360，等价于一次露出一张完整卡片（含右侧间距）。
 */
private suspend fun ScrollState.revealCard(index: Int, cardWidth: Int, gap: Int, viewport: Int) {
    val left = RowStartPad + index * (cardWidth + gap)
    val right = left + cardWidth
    val target = when {
        right + gap > value + viewport -> right + gap - viewport
        left < value -> left - RowStartPad
        else -> return
    }
    animateScrollTo(target.coerceIn(0, maxValue))
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeContent(
    home: HomeData,
    selectedNav: NavTarget,
    navFocusTick: Int = 0,
    callbacks: HomeCallbacks,
) {
    val pageScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val searchFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val navHomeFocus = remember { FocusRequester() }
    val firstHeroFocus = remember { FocusRequester() }
    var navFocused by remember { mutableStateOf(false) }
    val sectionTops = remember { mutableStateMapOf<String, Int>() }
    var activeSection by remember { mutableStateOf<String?>("专属精选推荐") }

    // 双击返回键的落点（AppRoot 的 vm.jumpToTopNav 触发）：焦点挪到顶栏「主页」。
    // 挂到顶栏容器的 onFocusChanged 会顺带把页面滚回顶部（见下），正好符合「回到顶部导航栏」。
    // 只在计数变化时执行（首次组合不触发，避免抢 LaunchedEffect(Unit) 的入场焦点）。
    var seenNavTick by remember { mutableIntStateOf(navFocusTick) }
    androidx.compose.runtime.LaunchedEffect(navFocusTick) {
        if (navFocusTick != seenNavTick) {
            seenNavTick = navFocusTick
            runCatching { navHomeFocus.requestFocus() }
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        // 等窗口拿到焦点后再把焦点放到「主页」；
        // 若用户已经手动移动焦点（navFocused=false 但焦点在别处），循环会自然结束。
        var tries = 0
        while (!navFocused && tries < 12) {
            runCatching { navHomeFocus.requestFocus() }
            kotlinx.coroutines.delay(150)
            tries++
        }
    }

    val rootView = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(rootView) {
        val listener = android.view.ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) runCatching { navHomeFocus.requestFocus() }
        }
        rootView.viewTreeObserver.addOnWindowFocusChangeListener(listener)
        onDispose { rootView.viewTreeObserver.removeOnWindowFocusChangeListener(listener) }
    }

    // 「按 ↑ 回到顶栏」时先把页面滚回顶部：归位过程中顶栏先不淡入，避免它浮在还没落位的卡片上。
    var returningToTop by remember { mutableStateOf(false) }
    // 页面滚动值每帧都在变：只在「超过 40px」这个布尔值翻转时才重组；
    // navAlpha 保留 State 对象，在 graphicsLayer（draw 阶段）读取，避免滚动 / 淡入淡出时每帧重组整页。
    val nearTop by remember { derivedStateOf { pageScroll.value < 40 } }
    val navVisibleTarget = if (nearTop || (navFocused && !returningToTop)) 1f else 0f
    val navAlpha = animateFloatAsState(
        targetValue = navVisibleTarget,
        label = "navAlpha",
    )

    fun focusSection(name: String, scroll: Boolean) {
        activeSection = name
        if (!scroll) return
        val top = sectionTops[name] ?: return
        // 焦点进入行内元素时 Compose 会先做一次最小 bringIntoView；
        // 等它结束再滚到分区锚点，否则两个滚动会互相打断。
        scope.launch {
            kotlinx.coroutines.delay(80)
            pageScroll.animateScrollTo((top - SectionAnchorY).coerceAtLeast(0))
        }
    }

    // 焦点系统的自动 bringIntoView 会把整页滚一下（卡片包围盒 + 行内上下留白，比分区锚点多 50px 左右），
    // 和我们自己的分区锚点动画互相拉扯 → 左右换卡时整页上下抖一次。首页的纵向/横向滚动都由本页显式控制
    // （focusSection 锚点、revealCard），这里把自动滚动距离固定为 0（2026-11-27 修）。
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides NoAutoScrollSpec,
    ) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Palette.Bg)) {
        // 行视口宽 = 本页可用宽度（px）。注意不能用 LocalConfiguration.screenWidthDp：
        // 系统的 density 是 2，它返回 960，而应用内 density 被强制为 1、真实宽度是 1920px。
        val viewport = with(LocalDensity.current) { maxWidth.toPx() }.toInt()
        Column(Modifier.fillMaxSize().verticalScroll(pageScroll)) {
            Spacer(Modifier.height(201.dp))
            SectionHeaderTracked(
                title = "专属精选推荐",
                active = activeSection == "专属精选推荐",
                onPositioned = { sectionTops["专属精选推荐"] = it },
            )
            Spacer(Modifier.height(12.dp))
            HeroRow(home, callbacks, firstHeroFocus, navHomeFocus, viewport, onFocus = { focusSection("专属精选推荐", scroll = false) }) {
                pageScroll.animateScrollTo(it)
            }
            // 行自身已含 38×2 的预留空间，这里只补足「视觉间距 60」的余下部分。
            Spacer(Modifier.height(22.dp))
            SectionHeaderTracked(
                title = "最近播放",
                active = activeSection == "最近播放",
                onPositioned = { sectionTops["最近播放"] = it },
            )
            Spacer(Modifier.height(13.dp))
            AlbumRow(home.recentAlbums, callbacks, viewport, onFocus = { focusSection("最近播放", scroll = true) })
            // 方卡行自身含 26×2 的预留空间，补足视觉间距 60。
            Spacer(Modifier.height(34.dp))
            SectionHeaderTracked(
                title = "最新发行",
                active = activeSection == "最新发行",
                onPositioned = { sectionTops["最新发行"] = it },
            )
            Spacer(Modifier.height(13.dp))
            AlbumRow(home.newAlbums, callbacks, viewport, onFocus = { focusSection("最新发行", scroll = true) })
            Spacer(Modifier.height(34.dp))
            SectionHeaderTracked(
                title = "喜爱歌曲",
                active = activeSection == "喜爱歌曲",
                onPositioned = { sectionTops["喜爱歌曲"] = it },
            )
            Spacer(Modifier.height(13.dp))
            TrackRow(home.favorites, callbacks, viewport, onFocus = { focusSection("喜爱歌曲", scroll = true) })
            Spacer(Modifier.height(177.dp))
        }

        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp)
                .graphicsLayer { alpha = navAlpha.value }
                .onFocusChanged {
                    navFocused = it.hasFocus
                    // 焦点回到顶栏时把页面滚回顶部：卡片回到初始位置、顶栏回到页面自己的区域，
                    // 而不是让顶栏浮在已经滚上去的卡片上面。
                    if (it.hasFocus && pageScroll.value > 0) {
                        scope.launch {
                            returningToTop = true
                            pageScroll.animateScrollTo(0)
                            returningToTop = false
                        }
                    }
                }
        ) {
            NavBar(
                selected = selectedNav,
                onSelect = {
                    callbacks.onNavSelect(it)
                    if (it == NavTarget.Home) scope.launch { pageScroll.animateScrollTo(0) }
                },
                searchFocus = searchFocus,
                settingsFocus = settingsFocus,
                homeFocus = navHomeFocus,
                downFocus = firstHeroFocus,
            )
        }
    }
    }
}

/**
 * 首页专用的「焦点自动滚动距离 = 0」策略：纵向滚动只由分区锚点控制，横向只由 [revealCard] 控制。
 */
private object NoAutoScrollSpec : androidx.compose.foundation.gestures.BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = 0f
}

@Composable
private fun SectionHeaderTracked(
    title: String,
    active: Boolean,
    onPositioned: (Int) -> Unit,
) {
    SectionHeader(
        title,
        Modifier
            .onGloballyPositioned { onPositioned(it.positionInParent().y.roundToInt()) }
            .padding(start = 80.dp),
        active = active,
    )
}

@Composable
private fun HeroRow(
    home: HomeData,
    callbacks: HomeCallbacks,
    firstFocus: FocusRequester,
    navFocus: FocusRequester,
    viewport: Int,
    onFocus: () -> Unit,
    scrollPageTo: suspend (Int) -> Unit,
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    Row(
        Modifier
            .fillMaxWidth().horizontalScroll(scroll)
            .padding(start = RowStartPad.dp, top = HeroRowPad, bottom = HeroRowPad),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
    ) {
        home.heroCards.forEachIndexed { index, card ->
            val requester = if (index == 0) firstFocus else remember(index) { FocusRequester() }
            Box(
                Modifier.onFocusChanged {
                    if (it.hasFocus) {
                        onFocus()
                        scope.launch {
                            scroll.revealCard(index, cardWidth = 410, gap = 40, viewport = viewport)
                            scrollPageTo(0)
                        }
                    }
                }
            ) {
                // 第一行卡片按 ↑ 回到顶部导航栏（显式指定，几何搜索在这条边上不可靠）。
                HeroCardView(card, requester, index, upFocus = navFocus) { callbacks.onHeroClick(index) }
            }
        }
    }
}

@Composable
private fun AlbumRow(albums: List<Album>, callbacks: HomeCallbacks, viewport: Int, onFocus: () -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    Row(
        Modifier
            .fillMaxWidth().horizontalScroll(scroll)
            .padding(start = RowStartPad.dp, top = CardRowPad, bottom = CardRowPad),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
    ) {
        albums.forEachIndexed { index, album ->
            val requester = remember(index, album.guid) { FocusRequester() }
            Box(
                Modifier.onFocusChanged {
                    if (it.hasFocus) {
                        onFocus()
                        scope.launch {
                            scroll.revealCard(index, cardWidth = 322, gap = 38, viewport = viewport)
                        }
                    }
                }
            ) {
                MediaCard(
                    title = album.name,
                    subtitle = album.artistLine,
                    imageUrl = FnHttp.coverUrl(album.coverId, 600),
                    focusRequester = requester,
                    onClick = { callbacks.onAlbumClick(album) },
                )
            }
        }
    }
}

@Composable
private fun TrackRow(tracks: List<Track>, callbacks: HomeCallbacks, viewport: Int, onFocus: () -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    if (tracks.isEmpty()) {
        Row(Modifier.padding(start = RowStartPad.dp)) {
            StretchedText("还没有收藏的歌曲", color = Palette.TextSecondary, fontSize = 24.sp)
        }
        return
    }
    Row(
        Modifier
            .fillMaxWidth().horizontalScroll(scroll)
            .padding(start = RowStartPad.dp, top = CardRowPad, bottom = CardRowPad),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
    ) {
        tracks.take(20).forEachIndexed { index, track ->
            val requester = remember(index, track.guid) { FocusRequester() }
            Box(
                Modifier.onFocusChanged {
                    if (it.hasFocus) {
                        onFocus()
                        scope.launch {
                            scroll.revealCard(index, cardWidth = 322, gap = 38, viewport = viewport)
                        }
                    }
                }
            ) {
                MediaCard(
                    title = track.title,
                    subtitle = track.artistLine,
                    imageUrl = FnHttp.coverUrl(track.coverId, 600),
                    focusRequester = requester,
                    onClick = { callbacks.onTrackClick(track) },
                )
            }
        }
    }
}
