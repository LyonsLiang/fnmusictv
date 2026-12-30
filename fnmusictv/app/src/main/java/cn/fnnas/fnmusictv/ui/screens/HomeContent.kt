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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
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
import cn.fnnas.fnmusictv.ui.HomeReturn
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
    /**
     * 用户点开首页某张卡片时上报返回快照（被点卡的 key：`hero:<HeroCard.id>` / `recent:<album.guid>` /
     * `new:<album.guid>` / `favorite:<track.guid>` + 当前页面纵向 / 四条横向行的滚动位置）：
     * 返回首页时据此首帧恢复位置并把焦点还原到这张卡。带默认值，预览 / 截图里的 HomeContent 调用无需改动。
     */
    val onHomeCardActivated: (HomeReturn) -> Unit = {},
)

/** 首页分区标题（同时作为 sectionTops / activeSection 的 key，以及焦点还原时定位分区用）。 */
private const val SectionHero = "专属精选推荐"
private const val SectionRecent = "最近播放"
private const val SectionNew = "最新发行"
private const val SectionFavorite = "喜爱歌曲"

/** 卡片焦点 key 前缀，与 [HomeCallbacks.onHomeCardActivated] / AppViewModel.homeReturn 对应。 */
private const val HeroKeyPrefix = "hero:"
private const val RecentKeyPrefix = "recent:"
private const val NewKeyPrefix = "new:"
private const val FavoriteKeyPrefix = "favorite:"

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
    /** 从首页点开卡片后返回时的返回快照（见 [HomeCallbacks.onHomeCardActivated]）；null = 正常入场。 */
    restoreHome: HomeReturn? = null,
    /** 返回快照已处理完（成功还原 / 卡已不在首页数据 / 回退顶栏）时回调，由调用方清掉待还原快照。 */
    onRestoreHomeConsumed: () -> Unit = {},
) {
    // 滚动位置用快照做初始值：返回首页的第一帧就停在离开时的位置（页面纵向 + 四条横向行），
    // 不再先画在顶部再滚过去。rememberScrollState 只在首次组合读 initial，之后由用户滚动驱动。
    val pageScroll = rememberScrollState(initial = restoreHome?.pageScroll ?: 0)
    val heroScroll = rememberScrollState(initial = restoreHome?.heroScroll ?: 0)
    val recentScroll = rememberScrollState(initial = restoreHome?.recentScroll ?: 0)
    val newScroll = rememberScrollState(initial = restoreHome?.newScroll ?: 0)
    val favoriteScroll = rememberScrollState(initial = restoreHome?.favoriteScroll ?: 0)
    val scope = rememberCoroutineScope()
    val searchFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val navHomeFocus = remember { FocusRequester() }
    val firstHeroFocus = remember { FocusRequester() }
    var navFocused by remember { mutableStateOf(false) }
    val sectionTops = remember { mutableStateMapOf<String, Int>() }
    var activeSection by remember { mutableStateOf<String?>(SectionHero) }

    // 各卡片行的 FocusRequester 提升到页面级：返回首页时按 key 找回刚才点开的那张卡直接请求焦点。
    // 行内卡片另用 key(id / guid) 绑定节点：home 刷新导致顺序变化时，已聚焦的那张卡节点跟着走、不丢焦点。
    val heroIds = home.heroCards.map { it.id }
    val recentIds = home.recentAlbums.map { it.guid }
    val newIds = home.newAlbums.map { it.guid }
    val favoriteIds = home.favorites.take(20).map { it.guid }
    val heroFocus = remember(heroIds) {
        home.heroCards.mapIndexed { index, _ -> if (index == 0) firstHeroFocus else FocusRequester() }
    }
    val recentFocus = remember(recentIds) { home.recentAlbums.map { FocusRequester() } }
    val newFocus = remember(newIds) { home.newAlbums.map { FocusRequester() } }
    val favoriteFocus = remember(favoriteIds) { home.favorites.take(20).map { FocusRequester() } }

    // 卡片 key → requester（与上面的行一一对应；喜爱歌曲只覆盖实际渲染的前 20 首）。
    val cardFocus: Map<String, FocusRequester> = remember(
        heroIds, recentIds, newIds, favoriteIds, heroFocus, recentFocus, newFocus, favoriteFocus,
    ) {
        buildMap {
            home.heroCards.forEachIndexed { index, card -> put("$HeroKeyPrefix${card.id}", heroFocus[index]) }
            home.recentAlbums.forEachIndexed { index, album -> put("$RecentKeyPrefix${album.guid}", recentFocus[index]) }
            home.newAlbums.forEachIndexed { index, album -> put("$NewKeyPrefix${album.guid}", newFocus[index]) }
            home.favorites.take(20).forEachIndexed { index, track -> put("$FavoriteKeyPrefix${track.guid}", favoriteFocus[index]) }
        }
    }
    // 返回首页时 closeOverlay 可能同时触发一次首页数据刷新（>5s 才刷）：重试期间始终按最新映射找卡，
    // 避免刷新换了 requester 后还拿着旧对象请求焦点、误回退到顶栏。
    val latestCardFocus by rememberUpdatedState(cardFocus)

    // 点卡片时把「被点卡的 key + 当前页面/四条横向行滚动位置」打包上报（在点击瞬间读取，不是组合时）。
    val onCardActivated: (String) -> Unit = { key ->
        callbacks.onHomeCardActivated(
            HomeReturn(
                focusKey = key,
                pageScroll = pageScroll.value,
                heroScroll = heroScroll.value,
                recentScroll = recentScroll.value,
                newScroll = newScroll.value,
                favoriteScroll = favoriteScroll.value,
            )
        )
    }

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
        // 从首页点开卡片后返回：滚动快照已在 rememberScrollState(initial=...) 里恢复到首帧；
        // 这里只把焦点还给刚才那张卡（首帧/次帧即可请求，不再等 sectionTops 量位置）。
        // key 在点开卡片前已写入；HomeContent 只会在 overlay / 播放页关闭后重新组合，所以这里读到的是本次返回的落点。
        val key = restoreHome?.focusKey
        val target = key?.let { cardFocus[it] }
        if (target != null) {
            var restored = false
            // 首帧挂载后即可请求；节点还没挂上时 requestFocus 返回 false，短重试到次帧之后。
            for (attempt in 0 until 10) {
                kotlinx.coroutines.delay(if (attempt == 0) 16 else 32)
                // 重试期间用户已把焦点移回顶栏（返回 / 双击返回）：放弃还原，不能把焦点再抢回卡片。
                if (navFocused) break
                // 数据刷新可能把这张卡移除或换了 requester：用最新映射里的 requester。
                val currentTarget = latestCardFocus[key]
                if (currentTarget == null) break
                if (runCatching { currentTarget.requestFocus() }.getOrDefault(false)) {
                    restored = true
                    break
                }
            }
            if (restored) {
                onRestoreHomeConsumed()
                return@LaunchedEffect
            }
        }
        // 冷启动 / 卡片已不在首页数据 / 还原失败：清掉返回快照，回退到原有顶栏「主页」焦点循环。
        if (key != null) onRestoreHomeConsumed()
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
                title = SectionHero,
                active = activeSection == SectionHero,
                onPositioned = { sectionTops[SectionHero] = it },
            )
            Spacer(Modifier.height(12.dp))
            HeroRow(
                home = home,
                callbacks = callbacks,
                focusRequesters = heroFocus,
                navFocus = navHomeFocus,
                viewport = viewport,
                scroll = heroScroll,
                onCardActivated = onCardActivated,
                onFocus = { focusSection(SectionHero, scroll = false) },
            ) {
                pageScroll.animateScrollTo(it)
            }
            // 行自身已含 38×2 的预留空间，这里只补足「视觉间距 60」的余下部分。
            Spacer(Modifier.height(22.dp))
            SectionHeaderTracked(
                title = SectionRecent,
                active = activeSection == SectionRecent,
                onPositioned = { sectionTops[SectionRecent] = it },
            )
            Spacer(Modifier.height(13.dp))
            AlbumRow(
                albums = home.recentAlbums,
                rowKeyPrefix = RecentKeyPrefix,
                callbacks = callbacks,
                focusRequesters = recentFocus,
                viewport = viewport,
                scroll = recentScroll,
                onCardActivated = onCardActivated,
                onFocus = { focusSection(SectionRecent, scroll = true) },
            )
            // 方卡行自身含 26×2 的预留空间，补足视觉间距 60。
            Spacer(Modifier.height(34.dp))
            SectionHeaderTracked(
                title = SectionNew,
                active = activeSection == SectionNew,
                onPositioned = { sectionTops[SectionNew] = it },
            )
            Spacer(Modifier.height(13.dp))
            AlbumRow(
                albums = home.newAlbums,
                rowKeyPrefix = NewKeyPrefix,
                callbacks = callbacks,
                focusRequesters = newFocus,
                viewport = viewport,
                scroll = newScroll,
                onCardActivated = onCardActivated,
                onFocus = { focusSection(SectionNew, scroll = true) },
            )
            Spacer(Modifier.height(34.dp))
            SectionHeaderTracked(
                title = SectionFavorite,
                active = activeSection == SectionFavorite,
                onPositioned = { sectionTops[SectionFavorite] = it },
            )
            Spacer(Modifier.height(13.dp))
            TrackRow(
                tracks = home.favorites,
                callbacks = callbacks,
                focusRequesters = favoriteFocus,
                viewport = viewport,
                scroll = favoriteScroll,
                onCardActivated = onCardActivated,
                onFocus = { focusSection(SectionFavorite, scroll = true) },
            )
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
                // 恢复卡片时首帧不显示顶栏「主页」白气泡（entryGrace 以初值为准，消费后 key 变 null 也不会补闪）；
                // 恢复失败回退顶栏时，顶栏真正获焦后白气泡照常出现。
                entryPillVisible = restoreHome == null,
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
    focusRequesters: List<FocusRequester>,
    navFocus: FocusRequester,
    viewport: Int,
    scroll: ScrollState,
    onCardActivated: (String) -> Unit,
    onFocus: () -> Unit,
    scrollPageTo: suspend (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    Row(
        Modifier
            .fillMaxWidth().horizontalScroll(scroll)
            .padding(start = RowStartPad.dp, top = HeroRowPad, bottom = HeroRowPad),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
    ) {
        home.heroCards.forEachIndexed { index, card ->
            // 按卡 id 作 key：返回首页时 home 刷新若改变 hero 列表，已聚焦的那张卡节点跟着走、不丢焦点。
            key(card.id) {
                val requester = focusRequesters[index]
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
                    HeroCardView(card, requester, index, upFocus = navFocus) {
                        onCardActivated("$HeroKeyPrefix${card.id}")
                        callbacks.onHeroClick(index)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumRow(
    albums: List<Album>,
    rowKeyPrefix: String,
    callbacks: HomeCallbacks,
    focusRequesters: List<FocusRequester>,
    viewport: Int,
    scroll: ScrollState,
    onCardActivated: (String) -> Unit,
    onFocus: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Row(
        Modifier
            .fillMaxWidth().horizontalScroll(scroll)
            .padding(start = RowStartPad.dp, top = CardRowPad, bottom = CardRowPad),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
    ) {
        albums.forEachIndexed { index, album ->
            // 按专辑 guid 作 key：返回首页时 home 刷新若改变排序（例如刚播放的专辑被挪到前面），
            // 已聚焦的那张卡节点跟着走、焦点仍留在同一张专辑上。
            key(album.guid) {
                val requester = focusRequesters[index]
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
                        onClick = {
                            onCardActivated("$rowKeyPrefix${album.guid}")
                            callbacks.onAlbumClick(album)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackRow(
    tracks: List<Track>,
    callbacks: HomeCallbacks,
    focusRequesters: List<FocusRequester>,
    viewport: Int,
    scroll: ScrollState,
    onCardActivated: (String) -> Unit,
    onFocus: () -> Unit,
) {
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
            key(track.guid) {
                val requester = focusRequesters[index]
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
                        onClick = {
                            onCardActivated("$FavoriteKeyPrefix${track.guid}")
                            callbacks.onTrackClick(track)
                        },
                    )
                }
            }
        }
    }
}
