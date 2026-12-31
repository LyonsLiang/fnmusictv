package cn.fnnas.fnmusictv.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.data.isFavoritesPlaylist
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.buildCssShadowImage
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlinx.coroutines.delay

private sealed interface PlaylistCover {
    data class Url(val url: String) : PlaylistCover
    data object Star : PlaylistCover
    data object Empty : PlaylistCover
}

/**
 * 歌单详情页（2026-12-25 起所有歌单统一按专辑详情页的右列对齐标准）：
 * - 左侧大封面：735×735 @ (80,80)、圆角 28、与专辑详情页同一套阴影，**固定不动**；
 * - 右列：标题 60sp / 元信息 30sp @ x=900；按钮行 x=897，只放播放（普通歌单另加最右的「…」）；
 * - 页头没有歌手 / 简介，按用户确认比专辑页无介绍态短 57px（首曲顶 366）；
 * - 曲目行直接用专辑页的 AlbumTrackRow（109 高、无小封面、序号 865..925、歌名 950、时长右缘 1850）；
 * - 焦点移到某首曲目时左侧大封面切到该曲封面；焦点回到播放 / 「…」时回到歌单封面
 *   （内置「喜爱歌曲」的默认封面是首页那张星形图）。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PlaylistScreen(
    playlist: Playlist?,
    tracks: List<Track>,
    onPlay: (Int) -> Unit,
    onMore: () -> Unit = {},
    onRemove: (Track) -> Unit = {},
    // 详情页由 AppRoot 直接按参数渲染、不经过 PageWithNav，拿不到 vm；播放返回快照存在 AppViewModel，
    // 这里默认从当前 Activity 取与 AppRoot 同一个实例（AppRoot 的调用点无需改动）。
    vm: AppViewModel = viewModel(),
) {
    // 2026-12-19 从播放页返回：播放页是单屏切换，本页整体退出组合树；用离开前的快照直接初始化滚动位置，
    // 避免先画顶部再滚到位的窜动；焦点在下面的 LaunchedEffect 里还给点播的那一行。
    val returnSnap = remember(playlist?.guid) { vm.playerReturn?.takeIf { it.overlay == vm.overlay } }
    val scroll = rememberScrollState(initial = returnSnap?.offset ?: 0)
    val playFocus = remember { FocusRequester() }
    val rowFocus = remember(playlist?.guid, tracks.size) { List(tracks.size) { FocusRequester() } }
    val coverShadow = remember {
        buildCssShadowImage(
            width = AlbumMetrics.COVER_SIZE.toFloat(),
            height = AlbumMetrics.COVER_SIZE.toFloat(),
            radius = AlbumMetrics.COVER_RADIUS.toFloat(),
            layers = AlbumMetrics.COVER_SHADOW_CSS_LAYERS,
            steps = AlbumMetrics.COVER_SHADOW_STEPS,
        )
    }
    val trackCapsuleShadow = remember {
        buildCssShadowImage(
            width = AlbumMetrics.TRACK_CAPSULE_WIDTH.toFloat(),
            height = AlbumMetrics.TRACK_CAPSULE_HEIGHT.toFloat(),
            radius = AlbumMetrics.TRACK_CAPSULE_RADIUS.toFloat(),
            layers = AlbumMetrics.TRACK_SHADOW_CSS_LAYERS,
            steps = AlbumMetrics.TRACK_SHADOW_STEPS,
        )
    }

    // 内置「喜爱歌曲」：不可重命名 / 删除（隐藏「…」），不显示行内「移除」（在播放页按星号取消收藏）。
    val isFavorites = isFavoritesPlaylist(playlist?.guid) ||
        isFavoritesPlaylist((vm.overlay as? Overlay.Playlist)?.guid)

    // 左侧大封面的默认图：普通歌单是歌单封面（没有则用第一首的封面）；喜爱歌曲用首页星形图。
    val defaultCover: PlaylistCover = remember(
        playlist?.guid,
        playlist?.coverId,
        tracks.firstOrNull()?.guid,
        isFavorites,
    ) {
        when {
            isFavorites -> PlaylistCover.Star
            else -> FnHttp.coverUrl(
                playlist?.coverId ?: tracks.firstOrNull()?.coverId,
                AlbumMetrics.COVER_TARGET_PX,
            )?.let { PlaylistCover.Url(it) } ?: PlaylistCover.Empty
        }
    }
    val backdropUrl = remember(playlist?.coverId, tracks.firstOrNull()?.guid) {
        FnHttp.coverUrl(playlist?.coverId ?: tracks.firstOrNull()?.coverId, AlbumMetrics.COVER_TARGET_PX)
    }
    val context = LocalContext.current
    val starBackdropBitmap = remember(isFavorites, context.resources) {
        if (!isFavorites) {
            null
        } else {
            runCatching {
                val options = BitmapFactory.Options().apply { inSampleSize = 8 }
                BitmapFactory.decodeResource(context.resources, R.drawable.home_star_art, options)
            }.getOrNull()
        }
    }
    var focusedTrackGuid by remember(playlist?.guid) { mutableStateOf<String?>(null) }
    val selectedTrack = tracks.firstOrNull { it.guid == focusedTrackGuid }
    val displayedCover: PlaylistCover = selectedTrack
        ?.let { track ->
            FnHttp.coverUrl(track.coverId, AlbumMetrics.COVER_TARGET_PX)
                ?.let { PlaylistCover.Url(it) }
        }
        ?: defaultCover

    // 普通歌单移除歌曲后的焦点恢复：记住移除前的 (index, size)，等 tracks 真的少了再聚焦同位置
    // （最后一首被移除时落到前一排；移除后歌单空了就回播放按钮）。
    var pendingFocusAfterRemove by remember(playlist?.guid) { mutableStateOf<Pair<Int, Int>?>(null) }

    // 返回还原期间关闭锚点滚动：先把快照里的滚动位置和焦点还原好，再恢复 180ms 的聚焦滚动。
    val restoreInProgress = remember(playlist?.guid) { mutableStateOf(returnSnap != null) }
    val focusAnchor = AlbumMetrics.PLAYLIST_HEADER_HEIGHT + 2 * AlbumMetrics.TRACK_HEIGHT
    val focusScrollSpec = remember(playlist?.guid, focusAnchor) {
        PlaylistFocusScrollSpec(focusAnchor) { !restoreInProgress.value }
    }

    // 从播放页返回：把焦点交回离开前点播的那一行（focusKey == null = 从「播放」钮进的播放页，落回按钮）。
    // 消费即清：清掉 VM 里的快照后，即使焦点重试期间用户离开再重进，也不会被旧快照抢焦点。
    LaunchedEffect(returnSnap) {
        val snap = returnSnap ?: return@LaunchedEffect
        if (vm.playerReturn === snap) vm.playerReturn = null
        val rowIndex = snap.focusKey?.let { key -> tracks.indexOfFirst { it.guid == key } } ?: -1
        val target = if (snap.focusKey == null) playFocus else rowFocus.getOrNull(rowIndex)
        if (target == null) {
            restoreInProgress.value = false
            return@LaunchedEffect
        }
        repeat(6) { attempt ->
            delay(if (attempt == 0) 80 else 60)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) {
                restoreInProgress.value = false
                return@LaunchedEffect
            }
        }
        restoreInProgress.value = false
    }

    // 进入歌单详情：焦点默认落「播放」；从播放页返回时由上面的快照还原接管。
    LaunchedEffect(playlist?.guid) {
        if (returnSnap != null) return@LaunchedEffect
        repeat(6) { attempt ->
            delay(if (attempt == 0) 150 else 80)
            if (runCatching { playFocus.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    // 移除成功后（tracks 变短），把焦点落到原来的位置，避免焦点留在已被复用的「移除」节点上。
    LaunchedEffect(tracks) {
        val pending = pendingFocusAfterRemove ?: return@LaunchedEffect
        if (tracks.size >= pending.second) return@LaunchedEffect
        pendingFocusAfterRemove = null
        val target = if (tracks.isEmpty()) {
            playFocus
        } else {
            rowFocus.getOrNull(pending.first.coerceAtMost(tracks.lastIndex))
        } ?: return@LaunchedEffect
        repeat(6) { attempt ->
            delay(if (attempt == 0) 60 else 50)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF1C1C1D))) {
        // 背景与专辑详情页同款：封面按色相簇取色后保留色相压暗（垂直只暗 10%），不再铺整张封面图。
        // 喜爱歌曲的默认封面是本地星图，直接把那张位图交给同一套取色逻辑。
        AlbumBackdrop(
            coverUrl = if (isFavorites) null else backdropUrl,
            localBitmap = starBackdropBitmap,
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides focusScrollSpec) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                PlaylistHeader(
                    title = playlist?.name ?: "歌单",
                    countText = "${tracks.size} 首歌曲",
                    playFocus = playFocus,
                    onPlayFocused = { focusedTrackGuid = null },
                    onPlay = {
                        // 点「播放」钮 = 从第一首起播；返回落回按钮本身，focusKey 记 null。
                        vm.playerReturn = PlayerReturn(vm.overlay, 0, scroll.value, null)
                        onPlay(0)
                    },
                    onMore = if (isFavorites) null else onMore,
                    onMoreFocused = { focusedTrackGuid = null },
                )
                tracks.forEachIndexed { index, track ->
                    val removeAction: (() -> Unit)? = if (isFavorites) {
                        null
                    } else {
                        {
                            pendingFocusAfterRemove = index to tracks.size
                            // 先把焦点从「移除」拉回本行，避免连按 OK 连删；真正的下一行焦点等 tracks 变短后再给。
                            runCatching { rowFocus.getOrNull(index)?.requestFocus() }
                            onRemove(track)
                        }
                    }
                    AlbumTrackRow(
                        track = track,
                        index = index,
                        isCurrent = track.guid == vm.player.current?.guid,
                        isPlaying = { vm.player.isPlaying },
                        focusRequester = rowFocus.getOrNull(index),
                        capsuleShadow = trackCapsuleShadow,
                        onClick = {
                            // 点播前记返回落点：当前滚动位置 + 点播的这一行（返回时焦点落回它）。
                            vm.playerReturn = PlayerReturn(vm.overlay, 0, scroll.value, track.guid)
                            onPlay(index)
                        },
                        onFocused = { focusedTrackGuid = track.guid },
                        onRemove = removeAction,
                    )
                }
                if (tracks.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(120.dp)) {
                        StretchedText(
                            "这个歌单还没有歌曲",
                            modifier = Modifier
                                .offset(x = AlbumMetrics.COL_LEFT.dp, y = 20.dp)
                                .width(AlbumMetrics.COL_WIDTH.dp),
                            style = TextStyle(
                                fontFamily = SfProFontFamily,
                                fontSize = 26.sp,
                                color = Color(0xFF9A9A9C),
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(120.dp))
            }
        }

        // 左侧大封面：固定在专辑详情页的位置，叠在滚动内容之上；不随列表滚动。
        Box(
            Modifier
                .offset(x = AlbumMetrics.COVER_X.dp, y = AlbumMetrics.COVER_Y.dp)
                .size(AlbumMetrics.COVER_SIZE.dp)
                .coverCardShadow(coverShadow)
                .clip(RoundedCornerShape(AlbumMetrics.COVER_RADIUS.dp))
                .background(Color(0xFF2C2C2E)),
        ) {
            when (val cover = displayedCover) {
                is PlaylistCover.Url -> Cover(
                    cover.url,
                    Modifier.fillMaxSize(),
                    targetPx = AlbumMetrics.COVER_TARGET_PX,
                )
                PlaylistCover.Star -> Image(
                    painter = painterResource(R.drawable.home_star_art),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                PlaylistCover.Empty -> Box(
                    Modifier.fillMaxSize().background(Color(0xFF3A3A3C)),
                    contentAlignment = Alignment.Center,
                ) {
                    StretchedText(
                        "歌单",
                        style = TextStyle(
                            fontFamily = SfProFontFamily,
                            fontSize = 60.sp,
                            color = Color(0xFF8A8A8C),
                        ),
                    )
                }
            }
        }
    }
}

/**
 * 歌单详情页的右列表头：使用专辑页同样的标题 / 元信息 / 播放按钮几何，但没有歌手和简介，
 * 所以按紧凑版排：标题 103、元信息 187、按钮行 262、首曲 366。
 */
@Composable
private fun PlaylistHeader(
    title: String,
    countText: String,
    playFocus: FocusRequester,
    onPlay: () -> Unit,
    onPlayFocused: () -> Unit,
    onMore: (() -> Unit)?,
    onMoreFocused: () -> Unit,
) {
    Box(Modifier.fillMaxWidth().height(AlbumMetrics.PLAYLIST_HEADER_HEIGHT.dp)) {
        StretchedText(
            title,
            modifier = Modifier
                .offset(x = AlbumMetrics.COL_LEFT.dp, y = AlbumMetrics.HEADER_TOP.dp)
                .width(AlbumMetrics.COL_WIDTH.dp),
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = AlbumMetrics.TITLE_FONT_SIZE.sp,
                lineHeight = AlbumMetrics.TITLE_LINE_HEIGHT.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        StretchedText(
            countText,
            modifier = Modifier
                .offset(x = AlbumMetrics.COL_LEFT.dp, y = AlbumMetrics.PLAYLIST_HEADER_META_TOP.dp)
                .width(AlbumMetrics.COL_WIDTH.dp),
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = AlbumMetrics.META_FONT_SIZE.sp,
                lineHeight = AlbumMetrics.META_BLOCK_HEIGHT.sp,
                color = Color(0xFFA6A6A8),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier
                .offset(x = AlbumMetrics.ACTIONS_LEFT.dp, y = AlbumMetrics.PLAYLIST_HEADER_ACTIONS_TOP.dp)
                .width((AlbumMetrics.COL_RIGHT - AlbumMetrics.ACTIONS_LEFT).dp)
                .height(AlbumMetrics.ACTIONS_HEIGHT.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumPlayButton(
                onClick = onPlay,
                focusRequester = playFocus,
                onFocused = onPlayFocused,
            )
            if (onMore != null) {
                Spacer(Modifier.weight(1f))
                AlbumMoreButton(onClick = onMore, onFocused = onMoreFocused)
            }
        }
    }
}

/**
 * 歌单曲目的聚焦滚动：与专辑页曲目行同样的 180ms 缓动、同样的「首行顶 + 2 行」锚点，
 * 但不做「更多专辑」阶段的阈值；播放 / 「…」/「移除」这些小于 100px 的控件不触发整列滚动。
 */
private class PlaylistFocusScrollSpec(
    private val focusAnchor: Int,
    private val scrollEnabled: () -> Boolean,
) : BringIntoViewSpec {
    override val scrollAnimationSpec: AnimationSpec<Float> =
        tween(durationMillis = 180, easing = FastOutSlowInEasing)

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        if (!scrollEnabled() || size < 100f) 0f else offset - focusAnchor
}
