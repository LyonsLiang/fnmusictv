package cn.fnnas.fnmusictv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.player.FavoriteToast
import cn.fnnas.fnmusictv.ui.player.FavoriteToastMetrics
import cn.fnnas.fnmusictv.ui.player.PlayerArtworkPlaceholder
import cn.fnnas.fnmusictv.ui.player.PlayerBackdrop
import cn.fnnas.fnmusictv.ui.player.PlayerChromeScrim
import cn.fnnas.fnmusictv.ui.player.PlayerColors
import cn.fnnas.fnmusictv.ui.player.PlayerControlBar
import cn.fnnas.fnmusictv.ui.player.PlayerControlPreviewFocus
import cn.fnnas.fnmusictv.ui.player.PlayerCoverFlow
import cn.fnnas.fnmusictv.ui.player.PlayerFavoriteToastHost
import cn.fnnas.fnmusictv.ui.player.PlayerFontFamily
import cn.fnnas.fnmusictv.ui.player.PlayerInfoSheet
import cn.fnnas.fnmusictv.ui.player.PlayerInfoTarget
import cn.fnnas.fnmusictv.ui.player.PlayerLyrics
import cn.fnnas.fnmusictv.ui.player.PlayerMetrics
import cn.fnnas.fnmusictv.ui.player.PlayerTitleRow
import cn.fnnas.fnmusictv.ui.player.infoAlbumAvailable
import cn.fnnas.fnmusictv.ui.player.infoArtistAvailable
import cn.fnnas.fnmusictv.ui.player.rememberPlayerBackdropTone
import cn.fnnas.fnmusictv.ui.player.rememberSmoothPosition
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** 播放页要渲染的全部状态；播放位置用取值函数传入，避免每 250ms 让整页重组。 */
data class PlayerUiState(
    val track: Track?,
    val lyrics: List<LyricLine>,
    /** 歌词仍在加载（服务端/在线源都没回来）。 */
    val lyricsLoading: Boolean = false,
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = 0,
    /** 队列来源固定名（首页卡片 / 歌单 / 专辑）；null = 顶部跟随当前曲的专辑名。 */
    val queueTitle: String? = null,
    val positionMs: () -> Long = { 0L },
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    /** 播放模式：随机播放 / 列表循环（默认）/ 单曲循环，三者互斥。 */
    val playMode: PlayMode = PlayMode.ListLoop,
    /** 软件音频增益级别（0 = 关闭，1 级 = 1 dB）。 */
    val gainLevel: Int = 0,
    /** 是否显示译文（来自全局设置；切换只影响歌词渲染）。 */
    val showTranslation: Boolean = true,
    /** 是否显示歌词（来自全局设置；关闭时右侧歌词隐藏，左侧封面+歌名/歌手/波形整体水平移到屏幕中线）。 */
    val showLyrics: Boolean = true,
    /** 右上角收藏提示（由 AppViewModel 触发；null = 无提示）。 */
    val favoriteToast: FavoriteToast? = null,
)

/** 播放页向外抛的所有动作。 */
data class PlayerCallbacks(
    val onToggle: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeekBy: (Long) -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onSelectPlayMode: (PlayMode) -> Unit,
    val onToggleFavorite: () -> Unit,
    val onSelectQueueIndex: (Int) -> Unit,
    val onMore: () -> Unit = {},
    val onClose: () -> Unit = {},
    /** 增益胶囊展开时按 ↑/↓：+1 / -1 dB；实时试听，不写 Prefs。 */
    val onGainStep: (Int) -> Unit = {},
    /** 自动收回时回退到展开前档位（绝对档位）；只实时生效，不写 Prefs。 */
    val onGainPreview: (Int) -> Unit = {},
    /** 增益胶囊保存并收起（OK / 返回）时落盘当前档位。 */
    val onGainCommit: () -> Unit = {},
    val onToggleTranslation: () -> Unit = {},
    val onToggleLyrics: () -> Unit = {},
    /** 切歌 / 进出队列页 / 离开播放页时清掉收藏提示，避免重进播放页时重放。 */
    val onDismissFavoriteToast: () -> Unit = {},
    /** 信息卡「前往专辑」：由 AppRoot 走 openAlbumFromInfo（播放继续，关闭播放页后打开详情页）。 */
    val onOpenInfoAlbum: () -> Unit = {},
    /** 信息卡「前往艺人页面」：由 AppRoot 走 openArtistFromInfo（只跳第一位艺人）。 */
    val onOpenInfoArtist: () -> Unit = {},
)

/** 封面流入场进度归零的判定阈值（与回声台同一个数）。 */
private const val COVER_FLOW_EXIT_EPSILON = 0.0005f

/** 歌词开/关时左列水平平移与右侧歌词显隐的时长。 */
private const val LYRICS_TOGGLE_MS = 460

/**
 * 队列页 OK 切歌后的「缓冲瞬时暂停」抑制窗口。
 *
 * 切歌会 seekTo 新曲并重新缓冲，ExoPlayer 在缓冲期间会先报 isPlaying=false，随后恢复 true；
 * 这不是用户按下的暂停，不该触发「暂停常显」把刚随封面落位隐藏的控制栏重新拉出。
 * 窗口只覆盖切歌瞬间，过后仍恢复「真正暂停常显」。
 */
private const val QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L

/** 信息卡入场：淡入 220ms + 自下 48px 上移 260ms；退场 180ms（淡出 + 下移回原位）。 */
private const val INFO_ENTER_FADE_MS = 220
private const val INFO_ENTER_SLIDE_MS = 260
private const val INFO_ENTER_SLIDE_DP = 48
private const val INFO_EXIT_MS = 180

/** 信息卡打开时控制栏退场时长：缩短到 120ms，避免与卡片 220ms 淡入重叠出「半透明双栏」。 */
private const val INFO_BAR_EXIT_MS = 120

/**
 * 信息卡 / 简介按钮的焦点重试节奏：15 次 × 40ms。
 * 卡片里的按钮 / 控制栏里的「简介」都要等首帧挂载（以及关闭时 180ms 退场移除旧节点）后才拿得到焦点。
 */
private const val INFO_FOCUS_RETRY_COUNT = 15
private const val INFO_FOCUS_RETRY_DELAY_MS = 40L

/**
 * 全屏播放页：版式按 **Xbox 版 Apple Music 截图**（2026-12-20）1:1 实测，交互沿用「回声台」。
 *
 * 三件事由本页统一负责，子组件只管画：
 *  1. **逐帧连续位置**：`rememberSmoothPosition` 把 250ms 的快照插值成每帧位置，
 *     歌词与进度条共用同一条曲线；
 *  2. **遥控器按键分层**：隐藏时任意键只唤出控制条并消费该键；根节点 OK 切播放/暂停；
 *     ←/→ 快退快进 10 秒；↓ 进入进度条；返回键按「增益胶囊 → 队列页（控制栏 / 封面卡片）→ 控制条 → 关闭」
 *     分层（播放过之后暂停时控制条常显，返回键直接关闭）；
 *     播放页左下角「简介」打开信息卡时：返回先关信息卡（焦点回「简介」、控制栏保持显示），
 *     卡片打开期间只响应 ↑↓OKBack，其余按键（←/→ 快进快退、OK 播放暂停等）不触发；
 *  3. **封面流**：队列以横向封面流呈现，当前曲封面从原位平移到屏幕中央，OK 直接跳播。
 */
@Composable
fun PlayerScreen(
    state: PlayerUiState,
    callbacks: PlayerCallbacks,
    /**
     * 控制条初始是否展开。44.67：正常进入播放页（首页 / 喜爱 / 专辑页播放 / 顶栏正在播放等）
     * 由 AppRoot 传 false——默认隐藏，即使进入时已暂停也隐藏，任意键先唤出控制栏并消费该键；
     * 仅预览 / 截图 / 测试直接使用本组件时保持默认 true（保留控制栏可见的旧画面）。
     */
    chromeInitiallyVisible: Boolean = true,
    /** 仅预览/截图用：音频增益胶囊初始是否展开。正常进入播放页时为收起。 */
    gainInitiallyExpanded: Boolean = false,
    /** 仅预览/截图用：是否直接以「队列页（封面流）」状态打开。正常进入时为 false。 */
    queueInitiallyVisible: Boolean = false,
    /** 仅预览/截图用：收藏提示是否自动淡出（false = 停留，便于截到稳定画面）。正常为 true。 */
    favoriteToastAutoHide: Boolean = true,
    /**
     * 信息卡初始是否打开。仅预览 / 从专辑 / 艺人页返回恢复（AppRoot 用 playerInfoRestore != null）时传 true；
     * 正常进入播放页为 false。
     */
    infoInitiallyVisible: Boolean = false,
    /** 恢复 / 预览：初始请求焦点的信息卡按钮（用户点的那颗）；null = 按「专辑可用→专辑，否则艺人」选。 */
    infoInitialFocus: PlayerInfoTarget? = null,
    /** 仅预览截图：强制某颗按钮显示聚焦态（Robolectric 持焦不可靠）；正常为 null。 */
    infoPreviewFocus: PlayerInfoTarget? = null,
    /** 仅预览截图：强制控制栏某颗按钮显示聚焦终态（非音频增益按钮含底部阴影；音频增益无阴影）；正常为 null。 */
    controlPreviewFocus: PlayerControlPreviewFocus? = null,
    /** 消费 VM 的 playerInfoRestore：仅在 infoInitiallyVisible=true 的首次组合调用一次。 */
    onInfoRestoreConsumed: () -> Unit = {},
) {
    // 用户指定：播放页的英文（纯拉丁）用 SF Pro 700，其余页面 500。
    androidx.compose.runtime.CompositionLocalProvider(
        cn.fnnas.fnmusictv.ui.theme.LocalLatinFontWeight provides FontWeight.Bold,
    ) {
        PlayerScreenContent(
            state = state,
            callbacks = callbacks,
            chromeInitiallyVisible = chromeInitiallyVisible,
            gainInitiallyExpanded = gainInitiallyExpanded,
            queueInitiallyVisible = queueInitiallyVisible,
            favoriteToastAutoHide = favoriteToastAutoHide,
            infoInitiallyVisible = infoInitiallyVisible,
            infoInitialFocus = infoInitialFocus,
            infoPreviewFocus = infoPreviewFocus,
            controlPreviewFocus = controlPreviewFocus,
            onInfoRestoreConsumed = onInfoRestoreConsumed,
        )
    }
}

@Composable
private fun PlayerScreenContent(
    state: PlayerUiState,
    callbacks: PlayerCallbacks,
    chromeInitiallyVisible: Boolean = true,
    gainInitiallyExpanded: Boolean = false,
    queueInitiallyVisible: Boolean = false,
    favoriteToastAutoHide: Boolean = true,
    infoInitiallyVisible: Boolean = false,
    infoInitialFocus: PlayerInfoTarget? = null,
    infoPreviewFocus: PlayerInfoTarget? = null,
    controlPreviewFocus: PlayerControlPreviewFocus? = null,
    onInfoRestoreConsumed: () -> Unit = {},
) {
    val track = state.track
    val coverUrl = FnHttp.coverUrl(track?.coverId, 1000)
    val durationMs = if (state.durationMs > 0L) state.durationMs else (track?.durationMs ?: 0L)
    val position = rememberSmoothPosition(
        position = state.positionMs,
        durationMs = durationMs,
        isPlaying = state.isPlaying,
        identity = track?.guid,
    )

    // 从专辑 / 艺人页返回恢复信息卡时，AppRoot 的 chromeInitiallyVisible 可能仍是 false：
    // 控制栏必须处于「已显示」状态，关卡片后才能立刻回来。
    var controlsVisible by remember { mutableStateOf(chromeInitiallyVisible || infoInitiallyVisible) }
    var coverFlowVisible by remember { mutableStateOf(queueInitiallyVisible) }
    // 信息卡：显隐 + 当前（用户选中 / 恢复的）焦点目标。初值只取首次组合参数：
    // 恢复场景下 AppRoot 在 onInfoRestoreConsumed 之后会把 infoInitiallyVisible 改回 false、infoInitialFocus 清 null，
    // remember 保住进入时的状态，卡片不会随参数变化被关掉。
    var infoVisible by remember { mutableStateOf(infoInitiallyVisible) }
    var infoFocusTarget by remember { mutableStateOf(infoInitialFocus) }
    // 关闭信息卡后把焦点还给「简介」的触发器：0 = 尚未关闭过（首次组合不抢根节点焦点）。
    var focusIntroTick by remember { mutableIntStateOf(0) }
    // 首次组合的参数快照：一次性 effect 只认进入时的值（同上，避免恢复消费后被 AppRoot 改掉的参数影响）。
    val startedWithInfoRestore = remember { infoInitiallyVisible }
    var browseIndex by remember { mutableIntStateOf(state.queueIndex.coerceAtLeast(0)) }
    // 队列页里封面层按 ↓ 唤出控制栏时焦点落随机播放（true）；
    // 其余情况（进入队列页 / 返回收起 / 5 秒自动收起）都落上次浏览的那张封面卡片。
    var revealToShuffle by remember { mutableStateOf(false) }
    // 44.66：焦点是否在封面卡片（封面行）上。返回键据此区分「直接退出队列页」与「先收起控制栏」。
    var coverRowFocused by remember { mutableStateOf(false) }
    // 竖向增益胶囊是否展开；展开时胶囊在控制栏内，焦点始终留在增益控件上。
    var gainExpanded by remember { mutableStateOf(gainInitiallyExpanded) }
    // 展开前的档位；5 秒自动收回时回退到这里（取消本次调整），OK / 返回则提交当前档位。
    var gainOpenLevel by remember { mutableIntStateOf(state.gainLevel) }
    var playerRootFocused by remember { mutableStateOf(true) }
    var rootHasFocus by remember { mutableStateOf(false) }
    var artworkMeasured by remember { mutableStateOf(false) }
    var coverSlideOrigin by remember { mutableStateOf<Offset?>(null) }
    // 队列按钮 OK 退出队列页时，焦点还给队列按钮（44.62）；封面卡片返回 / OK 退出则落播放页根节点。
    var returnFocusToQueue by remember { mutableStateOf(false) }
    var consumeCenterKeyUp by remember { mutableStateOf(false) }
    var consumeBackKeyUp by remember { mutableStateOf(false) }
    var interactionEpoch by remember { mutableIntStateOf(0) }
    // 队列页 OK 切歌后短窗口内忽略缓冲导致的瞬时 isPlaying=false（避免暂停常显拉出控制栏）。
    var suppressPauseReveal by remember { mutableStateOf(false) }
    // 44.67：只有「进入播放页之后真正播放过」再暂停，才触发暂停常显；
    // 进入瞬间就是暂停态（如首页点进暂停中的歌）不再自动展开控制栏。
    var pauseRevealArmed by remember { mutableStateOf(state.isPlaying) }
    // 本次 browseIndex 变化是否需要瞬时定位（播放模式重排队列 / 预览）：
    // 是则封面流不做滚动动画，避免动画期间吞掉方向键。
    var snapScroll by remember { mutableStateOf(false) }

    // 未提交的试听档位只在本次组合内存活：若播放页被销毁/重建（配置变化等）时仍处于展开态，
    // 按「只有 OK / 返回才保存」的约定回退到展开前档位，避免预览值残留成已提交状态。
    val latestGainExpanded by rememberUpdatedState(gainExpanded)
    val latestGainOpenLevel by rememberUpdatedState(gainOpenLevel)
    val latestOnGainPreview by rememberUpdatedState(callbacks.onGainPreview)
    DisposableEffect(Unit) {
        onDispose {
            if (latestGainExpanded) latestOnGainPreview(latestGainOpenLevel)
        }
    }

    // 2026-12-30 收藏提示：切歌 / 打开队列 / 从队列返回 / 离开播放页都立刻淡出。
    // 这里只清 VM 请求，真正的淡出动画由 PlayerFavoriteToastHost 负责。
    val latestOnDismissFavoriteToast by rememberUpdatedState(callbacks.onDismissFavoriteToast)
    LaunchedEffect(state.track?.guid) { latestOnDismissFavoriteToast() }
    LaunchedEffect(coverFlowVisible) { latestOnDismissFavoriteToast() }
    DisposableEffect(Unit) {
        onDispose { latestOnDismissFavoriteToast() }
    }

    val playerFocus = remember { FocusRequester() }
    val progressFocus = remember { FocusRequester() }
    val translationFocus = remember { FocusRequester() }
    val shuffleFocus = remember { FocusRequester() }
    val repeatAllFocus = remember { FocusRequester() }
    val repeatOneFocus = remember { FocusRequester() }
    val gainFocus = remember { FocusRequester() }
    val favoriteFocus = remember { FocusRequester() }
    val lyricsFocus = remember { FocusRequester() }
    val queueFocus = remember { FocusRequester() }
    val coverRowFocus = remember { FocusRequester() }
    // 信息卡入口 / 卡片内两颗按钮（由 PlayerInfoSheet 挂到对应节点）。
    val introFocus = remember { FocusRequester() }
    val infoAlbumFocus = remember { FocusRequester() }
    val infoArtistFocus = remember { FocusRequester() }

    // 歌词开/关动画：1 = 歌词开启（左列原位、右侧歌词可见），0 = 歌词关闭（左列整体水平居中、歌词隐藏）。
    // 初值直接取当前状态，进播放页时不会从另一侧滑入。
    val lyricsReveal = remember { Animatable(if (state.showLyrics) 1f else 0f) }
    // 只在 layout/draw 阶段读取，不触发每帧重组。
    val lyricsProgress: () -> Float = remember { { lyricsReveal.value } }

    val density = LocalDensity.current
    val coverRestCenter = with(density) {
        Offset(
            (PlayerMetrics.COVER_LEFT + PlayerMetrics.COVER_SIZE / 2f).dp.toPx(),
            (PlayerMetrics.COVER_TOP + PlayerMetrics.COVER_SIZE / 2f).dp.toPx(),
        )
    }
    val coverCenteredCenter = with(density) {
        Offset(
            (PlayerMetrics.SCREEN_W / 2f).dp.toPx(),
            // 只水平平移：纵向保持封面原位中心（封面底下的歌名/歌手/波形也跟着一起水平移动）。
            (PlayerMetrics.COVER_TOP + PlayerMetrics.COVER_SIZE / 2f).dp.toPx(),
        )
    }

    /** 当前封面中心：封面流从「此刻封面所在位置」起飞，而不是从写死的原位起飞。 */
    fun currentCoverCenter(): Offset {
        // lyricsReveal：1 = 歌词开启（原位），0 = 歌词关闭（左列水平移到屏幕中线）。
        val centeredProgress = 1f - lyricsReveal.value
        return Offset(
            coverRestCenter.x + (coverCenteredCenter.x - coverRestCenter.x) * centeredProgress,
            coverRestCenter.y + (coverCenteredCenter.y - coverRestCenter.y) * centeredProgress,
        )
    }

    fun revealControls() {
        controlsVisible = true
        interactionEpoch++
    }

    /** 队列页封面行在当前帧可能刚挂载：短重试直到拿到焦点，避免挂载前一次 requestFocus 静默失败。 */
    suspend fun focusCoverRowWhenReady() {
        repeat(6) {
            if (runCatching { coverRowFocus.requestFocus() }.getOrDefault(false)) return
            delay(40)
        }
    }

    fun enterCoverFlow() {
        if (state.queue.isEmpty()) return
        // 指针 / Air mouse 等非 D-pad 路径可能在展开时直接点开队列：按「未确认即取消」回退。
        if (gainExpanded) callbacks.onGainPreview(gainOpenLevel)
        gainExpanded = false
        // 进入队列页：控制栏保持显示，初始焦点落当前播放曲的封面卡片（不是队列按钮）。
        revealToShuffle = false
        controlsVisible = true
        returnFocusToQueue = false
        browseIndex = state.queueIndex.coerceIn(0, state.queue.lastIndex)
        coverSlideOrigin = if (artworkMeasured) currentCoverCenter() else null
        coverFlowVisible = true
    }

    /**
     * OK 选中别的歌：切歌 + **立刻退出列表**（不等 state 更新）。
     *
     * 退场时把 browseIndex 定到选中项：切歌是异步的，这一帧 `state.queueIndex` 还是旧值，
     * 这样飞回左列的就是刚选中的那张封面；退出后的控制栏 / 焦点口径与 [exitQueueToPlayer] 相同。
     */
    fun confirmSelection(index: Int) {
        // 44.66 补充：切歌会先进入缓冲（isPlaying 瞬时 false），这段窗口内不要触发暂停常显。
        suppressPauseReveal = true
        callbacks.onSelectQueueIndex(index)
        // 切歌后当前曲就是这一张，退场时它正好从中央飞回左列。
        browseIndex = index
        // 44.66：封面卡片 OK 退出后落播放页——控制栏隐藏、焦点在根节点（不再回队列按钮）。
        returnFocusToQueue = false
        revealToShuffle = false
        coverFlowVisible = false
        controlsVisible = false
        coverRowFocused = false
    }

    /**
     * 退出队列页回播放页（封面沿原路飞回左列）：控制栏随封面飞回同步淡出，落地后焦点在播放页根节点。
     * 44.66：封面卡片按返回 / OK（当前曲只关列表）都走这里；不再把焦点还给队列按钮。
     */
    fun exitQueueToPlayer() {
        returnFocusToQueue = false
        revealToShuffle = false
        coverFlowVisible = false
        controlsVisible = false
        coverRowFocused = false
    }

    /**
     * 队列页里点「队列按钮」OK 退出：保持 44.62 口径——播放页控制栏显示、焦点还给队列按钮。
     * 44.66 起只有这一条路径回队列按钮；封面卡片上返回 / OK 走 [exitQueueToPlayer]。
     */
    fun closeQueueFlow() {
        returnFocusToQueue = true
        revealToShuffle = false
        coverFlowVisible = false
        controlsVisible = true
        coverRowFocused = false
    }

    /**
     * 队列页里收起控制栏：封面流不动，焦点回上次浏览的那张封面卡片（browseIndex 保留，不重置到当前曲）。
     * 焦点由下方的焦点 effect 落 coverRowFocus；44.66 起不再 snapScroll 回当前曲。
     */
    fun hideQueueControls() {
        controlsVisible = false
        revealToShuffle = false
    }

    /** 队列页封面层（控制栏隐藏）按 ↓：显示控制栏，焦点落随机播放（最左圆钮）。 */
    fun revealQueueControls() {
        revealToShuffle = true
        controlsVisible = true
        interactionEpoch++
    }

    /**
     * 打开信息卡（播放页左下角「简介」OK / 点击，或在恢复场景下已由初值打开）。
     *
     * 焦点目标先清空，由信息卡焦点 effect 按「专辑可用 → 专辑，否则艺人，都不可用 → 根」重选；
     * 控制栏保持 `controlsVisible = true`，但由 `controlsVisible && !infoVisible` 隐藏（返回 / 关卡片后立刻回来）。
     * 若增益胶囊已展开先提交并收起（卡片打开期间不响应增益方向键）。
     */
    fun openInfo() {
        if (infoVisible || coverFlowVisible) return
        if (gainExpanded) {
            callbacks.onGainCommit()
            gainExpanded = false
        }
        infoFocusTarget = null
        infoVisible = true
        interactionEpoch++
    }

    /**
     * 关闭信息卡（Back / 都不可用时的 Back）：控制栏保持显示，焦点由 [focusIntroTick] effect
     * 在卡片 180ms 退场动画结束后重试还给「简介」。不退出播放页。
     */
    fun closeInfo() {
        if (!infoVisible) return
        infoVisible = false
        infoFocusTarget = null
        interactionEpoch++
        focusIntroTick++
    }

    fun handleDismissChrome() {
        when {
            // 信息卡打开时返回只关卡片：回控制栏、焦点回「简介」，不退出播放页。
            infoVisible -> closeInfo()
            gainExpanded -> {
                callbacks.onGainCommit()
                gainExpanded = false
            }
            // 队列页（44.66）：
            //  - 焦点在控制栏（圆钮 / 队列按钮）→ 先收起控制栏，焦点回上次浏览的封面卡片，仍在队列页；
            //  - 焦点在封面卡片（控制栏可见或隐藏）→ 直接退出队列页回播放页（控制栏隐藏 + 根节点）。
            coverFlowVisible -> if (controlsVisible && !coverRowFocused) {
                hideQueueControls()
            } else {
                exitQueueToPlayer()
            }
            controlsVisible -> {
                // 暂停时底部控制条常驻：不再收起控制条，返回键直接退出播放页。
                if (state.isPlaying) {
                    controlsVisible = false
                    runCatching { playerFocus.requestFocus() }
                } else {
                    callbacks.onClose()
                }
            }
            else -> callbacks.onClose()
        }
    }

    // ---- 封面流的三段入场进度 ----
    val coverFlowEnter = remember { Animatable(0f) }
    val otherCoversReveal = remember { Animatable(0f) }
    val otherCoversLabelReveal = remember { Animatable(0f) }
    var otherCoversSettled by remember { mutableStateOf(false) }
    var otherCoversLabelSettled by remember { mutableStateOf(false) }

    LaunchedEffect(coverFlowVisible) {
        if (coverFlowVisible) {
            otherCoversSettled = false
            otherCoversLabelSettled = false
            if (otherCoversReveal.value > 0f) otherCoversReveal.snapTo(0f)
            if (otherCoversLabelReveal.value > 0f) otherCoversLabelReveal.snapTo(0f)
            coverFlowEnter.animateTo(1f, tween(PlayerMetrics.FLOW_ENTER_MS, easing = FastOutSlowInEasing))
            otherCoversReveal.animateTo(1f, tween(PlayerMetrics.FLOW_COVERS_MS, easing = FastOutSlowInEasing))
            otherCoversSettled = true
            otherCoversLabelReveal.animateTo(1f, tween(PlayerMetrics.FLOW_LABELS_MS, easing = FastOutSlowInEasing))
            otherCoversLabelSettled = true
        } else {
            otherCoversSettled = false
            otherCoversLabelSettled = false
            launch { otherCoversLabelReveal.animateTo(0f, tween(160, easing = FastOutSlowInEasing)) }
            launch { otherCoversReveal.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
            // 退场用独立时长：封面飞回左列 + 内容渐显要收得干净，末尾不拖。
            coverFlowEnter.animateTo(0f, tween(PlayerMetrics.FLOW_EXIT_MS, easing = FastOutSlowInEasing))
        }
    }

    val coverFlowRendered by remember {
        derivedStateOf { coverFlowVisible || coverFlowEnter.value > COVER_FLOW_EXIT_EPSILON }
    }
    // 背景 = 封面取色的暖褐纯色（Xbox 实测 #706156）；歌手行 = 底色等量提亮（Xbox 实测 底色 + 113）。
    // 封面流退场飞回期间延后切换背景色，避免整窗背景动画和飞回抢 GPU。
    val coverFlowExiting = coverFlowRendered && !coverFlowVisible
    val backdrop = rememberPlayerBackdropTone(coverUrl, deferWhile = coverFlowExiting)
    val artistColor = PlayerColors.artistOn(backdrop)
    // 常规内容的可见度：进入时快速淡出（把舞台交给平移中的封面），退出时等封面飞回原位才亮起。
    // 只在绘制相里读，动画的每一帧都不会触发重组。
    val contentAlpha: () -> Float = remember(coverFlowVisible) {
        {
            val e = coverFlowEnter.value
            if (coverFlowVisible) {
                (1f - e * 2.5f).coerceIn(0f, 1f)
            } else {
                // 退场：封面在飞的那段时间整屏保持暗，落位后才亮起（镜头主体只有一张封面）。
                val progress = (1f - e).coerceIn(0f, 1f)
                ((progress - 0.95f) / 0.05f).coerceIn(0f, 1f)
            }
        }
    }
    // 常规封面在封面流打开后立刻隐身：位置由封面流接管，避免同一张封面画两层。
    val artworkAlpha: () -> Float = remember(coverFlowVisible, artworkMeasured) {
        {
            if (!artworkMeasured) {
                1f
            } else if (coverFlowVisible) {
                if (coverFlowEnter.value > 0f) 0f else 1f
            } else {
                // 退场：飞行的封面还没落到左列原位之前，常规封面必须完全透明，
                // 否则两张封面在同一位置叠画 → 目标位置提前 0.2s 出现封面（重影）。
                // 退场进度 > 0.985 时才交接，此时飞行封面已基本重合原位。
                val progress = (1f - coverFlowEnter.value).coerceIn(0f, 1f)
                ((progress - 0.985f) / 0.015f).coerceIn(0f, 1f)
            }
        }
    }
    val contentAlphaModifier = Modifier.graphicsLayer { alpha = contentAlpha() }

    val coverFlowEnterProvider = remember { { coverFlowEnter.value } }
    val otherCoversProvider = remember { { otherCoversReveal.value } }
    val otherLabelsProvider = remember { { otherCoversLabelReveal.value } }
    // 信息卡入场 / 退场的 48px 竖向位移（1dp = 1px 基准下即 48px）。
    val infoSlidePx = with(density) { INFO_ENTER_SLIDE_DP.dp.roundToPx() }

    // 从专辑 / 艺人页返回恢复信息卡：首次组合消费 VM 的 playerInfoRestore，只消费一次。
    // （AppRoot 消费后会立刻把 infoInitiallyVisible 改回 false，所以只认进入时的快照 startedWithInfoRestore。）
    val latestOnInfoRestoreConsumed by rememberUpdatedState(onInfoRestoreConsumed)
    LaunchedEffect(Unit) {
        if (startedWithInfoRestore) latestOnInfoRestoreConsumed()
    }
    // 进入播放页：焦点落在根节点，此时按 OK 只呼出控制条，不切换播放。
    // 页面可能在淡入动画里，首帧焦点目标还没挂上，所以 1 秒内重试。
    // 恢复信息卡时跳过：初始焦点由下面的信息卡焦点 effect 负责，不能先把焦点抢到根节点 / 封面行。
    LaunchedEffect(Unit) {
        if (startedWithInfoRestore) return@LaunchedEffect
        if (coverFlowVisible && state.queue.isNotEmpty()) {
            // 预览 / 截图直接以队列页打开：焦点落当前播放曲的封面行，不抢到根节点。
            var attempts = 0
            while (attempts < 60) {
                if (runCatching { coverRowFocus.requestFocus() }.getOrDefault(false)) break
                delay(50)
                attempts++
            }
        } else {
            var attempts = 0
            while (!rootHasFocus && attempts < 60) {
                runCatching { playerFocus.requestFocus() }
                delay(50)
                attempts++
            }
        }
    }
    // 控制条重新呼出 / 封面流开关时统一归位焦点。
    LaunchedEffect(controlsVisible, coverFlowVisible) {
        // 信息卡打开期间不归位焦点（恢复场景首帧也必须跳过：否则会把焦点抢回根节点 / 封面行）。
        if (infoVisible) return@LaunchedEffect
        when {
            coverFlowVisible && controlsVisible -> {
                // 队列页控制栏显示：进入队列页 / 暂停唤醒 → 上次浏览的封面卡片（刚进入时即当前曲）；
                // 封面层按 ↓ 唤出 → 随机播放。
                if (revealToShuffle) {
                    runCatching { shuffleFocus.requestFocus() }
                } else {
                    focusCoverRowWhenReady()
                }
            }
            coverFlowVisible -> focusCoverRowWhenReady()
            controlsVisible && returnFocusToQueue -> {
                // 关闭播放列表：焦点回到打开它的队列按钮，而不是页面根节点。
                returnFocusToQueue = false
                runCatching { queueFocus.requestFocus() }
            }
            else -> runCatching { playerFocus.requestFocus() }
        }
    }
    // ---- 信息卡焦点 ----
    val albumAvailable = infoAlbumAvailable(track)
    val artistAvailable = infoArtistAvailable(track)

    // 信息卡焦点 effect：只在「打开 / 切歌 / 按钮可用性变化」时重跑；故意不把 infoFocusTarget 放进 key——
    // 用户 ↑/↓ 换按钮时 onFocusTarget 会改它，若放进 key 会重启 effect 又把焦点 request 回去（抢焦）。
    // 内部读当时最新的 infoFocusTarget：当前目标仍可用就保持（不把已落在艺人上的焦点抢回专辑）；
    // 不可用则回退另一颗；都不可用 → 根节点（卡片仍显示、Back 仍可关）。
    LaunchedEffect(infoVisible, state.track?.guid, albumAvailable, artistAvailable) {
        if (!infoVisible) return@LaunchedEffect
        val current = infoFocusTarget
        val target = when {
            current == PlayerInfoTarget.Album && albumAvailable -> PlayerInfoTarget.Album
            current == PlayerInfoTarget.Artist && artistAvailable -> PlayerInfoTarget.Artist
            albumAvailable -> PlayerInfoTarget.Album
            artistAvailable -> PlayerInfoTarget.Artist
            else -> null
        }
        if (target != infoFocusTarget) infoFocusTarget = target
        val requester = when (target) {
            PlayerInfoTarget.Album -> infoAlbumFocus
            PlayerInfoTarget.Artist -> infoArtistFocus
            null -> null
        }
        if (requester == null) {
            // 两颗按钮都不可用（canFocus=false）：焦点放回根节点，键由根节点的信息卡守卫处理。
            runCatching { playerFocus.requestFocus() }.getOrDefault(false)
            return@LaunchedEffect
        }
        // 卡片首帧可能还没挂上按钮节点：15 × 40ms 重试；requestFocus 返回 true 才算成功。
        repeat(INFO_FOCUS_RETRY_COUNT) {
            if (runCatching { requester.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            delay(INFO_FOCUS_RETRY_DELAY_MS)
        }
        // 15 次都失败（卡片节点未就绪 / 焦点系统不可用）：兜底把焦点放回根节点，至少保证 Back 可用。
        // 只要卡片按钮拿到过焦点就不会走到这里（不会抢走卡片焦点）。
        runCatching { playerFocus.requestFocus() }.getOrDefault(false)
    }
    // 关闭信息卡后焦点回「简介」：等 180ms 退场动画移除旧按钮，再 15 × 40ms 重试
    // （控制栏 500ms 淡入期间「简介」节点已挂载但仍需容错）。
    // 只以 focusIntroTick 为 key（同一 tick 只处理一次）：不能把 controlsVisible 放进 key——
    // 否则关过一次卡片之后，控制栏 5s 自动收起再按键唤出时 effect 会重跑、把焦点从根节点抢到「简介」，
    // 破坏 44.67「隐藏态首键只唤出、焦点在根节点」。等待期间若卡片又打开 / 控制栏被收起（如连按 Back），
    // 分段检测后立即放弃，不与控制栏显隐 effect 抢焦。
    LaunchedEffect(focusIntroTick) {
        if (focusIntroTick == 0 || infoVisible || !controlsVisible || coverFlowVisible) return@LaunchedEffect
        val waitMs = INFO_EXIT_MS.toLong()
        var waited = 0L
        while (waited < waitMs) {
            val step = minOf(INFO_FOCUS_RETRY_DELAY_MS, waitMs - waited)
            delay(step)
            waited += step
            if (infoVisible || !controlsVisible || coverFlowVisible) return@LaunchedEffect
        }
        repeat(INFO_FOCUS_RETRY_COUNT) {
            if (infoVisible || !controlsVisible || coverFlowVisible) return@LaunchedEffect
            if (runCatching { introFocus.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            delay(INFO_FOCUS_RETRY_DELAY_MS)
        }
    }
    // 5 秒无操作自动收起控制条；任何按键 / 焦点移动都会重置计时。
    // 增益胶囊展开时 3s 到点（普通控制条仍是 5s）：先把实时档位回退到展开前（取消本次调整），
    // 再连同控制条一起收起；自动收回不 commit，只有 OK / 返回才落盘。
    // 暂停时控制条常驻不收起：到点仍自动收回增益胶囊，但不隐藏底部控制条。
    LaunchedEffect(interactionEpoch, controlsVisible, coverFlowVisible, gainExpanded, state.isPlaying, infoVisible) {
        // 2026-12-30：队列页同样 5 秒自动收起（暂停常显）。
        // 44.66：保留最后浏览位置（browseIndex 不动），收起后焦点由焦点 effect 落回那张封面卡片，不再重置到当前曲。
        // 信息卡打开期间不自动收起；关卡片后 interactionEpoch 已 ++，重新按 5s 计时。
        if (controlsVisible && !infoVisible) {
            val timeoutMs =
                if (gainExpanded) PlayerMetrics.GAIN_IDLE_TIMEOUT_MS else PlayerMetrics.CHROME_IDLE_TIMEOUT_MS
            delay(timeoutMs)
            if (gainExpanded) callbacks.onGainPreview(gainOpenLevel)
            gainExpanded = false
            if (state.isPlaying) {
                controlsVisible = false
                if (coverFlowVisible) revealToShuffle = false
            }
        }
    }
    // 播放过之后真正暂停时底部控制条常显；播放中恢复 5 秒自动收起。
    // 44.67：进入播放页瞬间的暂停不展开（pauseRevealArmed 初始取进入时的 isPlaying）；
    // 播放过（isPlaying=true）之后，外部（如播放结束、媒体键）暂停才走暂停常显。
    // 44.66 补充：队列页 OK 切歌后的缓冲瞬时暂停不展开（避免刚隐藏的控制栏被重新拉出）；
    // 恢复播放后清除抑制，之后再真正暂停仍走常显。
    LaunchedEffect(state.isPlaying) {
        if (state.isPlaying) {
            suppressPauseReveal = false
            pauseRevealArmed = true
        } else if (!suppressPauseReveal && pauseRevealArmed) {
            controlsVisible = true
            interactionEpoch++
        }
    }
    // 抑制窗口定时兜底：即使切歌后 isPlaying 一直为 true（没走 false 分支），2 秒后也恢复暂停常显。
    LaunchedEffect(suppressPauseReveal) {
        if (suppressPauseReveal) {
            delay(QUEUE_EXIT_PAUSE_SUPPRESS_MS)
            suppressPauseReveal = false
        }
    }
    LaunchedEffect(state.queue.size, coverFlowVisible) {
        if (coverFlowVisible && state.queue.isNotEmpty()) {
            browseIndex = browseIndex.coerceIn(state.queue.indices)
        }
    }
    // 播放模式切换会重排队列（随机 / 恢复原顺序）：队列页里立即回到当前曲并瞬时定位到新顺序。
    // 只用 guid 顺序做 key：切收藏只改 isFavorite，不应让队列页的浏览位置跳回当前曲。
    LaunchedEffect(state.queue.map { it.guid }) {
        if (coverFlowVisible && state.queue.isNotEmpty()) {
            snapScroll = true
            browseIndex = state.queueIndex.coerceIn(state.queue.indices)
        }
    }
    // 歌词开关动画：只驱动 layout/draw 读取的进度，切换时不会整页每帧重组。
    LaunchedEffect(state.showLyrics) {
        val target = if (state.showLyrics) 1f else 0f
        if (lyricsReveal.value != target) {
            lyricsReveal.animateTo(target, tween(LYRICS_TOGGLE_MS, easing = FastOutSlowInEasing))
        }
    }

    BackHandler { handleDismissChrome() }

    // 根节点的返回键：增益胶囊展开时先保存并收起胶囊；控制条可见时再收起控制条（并消费随后 KeyUp），
    // 否则交给上面的 BackHandler。
    Box(
        Modifier
            .fillMaxSize()
            .background(PlayerColors.Background)
            .testTag("player-root")
            .focusRequester(playerFocus)
            .onFocusChanged {
                playerRootFocused = it.isFocused || !it.hasFocus
                rootHasFocus = it.hasFocus
            }
            .focusProperties {
                // 控制条展开后焦点仍在根节点：圆钮行在上、胶囊在下。
                // 上 → 翻译（最左圆钮），下 → 底部歌词开关（胶囊左侧）。
                // 队列页里翻译按钮已渐隐，根节点上方向不指向它。
                // 信息卡打开期间（含控制栏 120ms 退场窗口、两按钮都禁用时）：根节点不把焦点
                // 送进正在退场的控制栏，避免方向键把焦点带到进度条 / 歌词 / 翻译上。
                up = if (infoVisible || coverFlowVisible) FocusRequester.Cancel else translationFocus
                down = if (infoVisible) FocusRequester.Cancel else lyricsFocus
                right = if (infoVisible) FocusRequester.Cancel else progressFocus
                left = FocusRequester.Cancel
            }
            .onPreviewKeyEvent { event ->
                // 任意 KeyDown 都续期 5 秒自动收起：OK/Enter 的点击在 KeyUp 才触发，
                // 如果只靠方向键续期，4.9s 按下的 OK 可能在超时之后才抬起。这里不改变消费结果。
                if (event.type == KeyEventType.KeyDown && controlsVisible) interactionEpoch++
                val isCenter = event.key == Key.DirectionCenter || event.key == Key.Enter
                if (consumeBackKeyUp && event.key == Key.Back) {
                    if (event.type == KeyEventType.KeyUp) consumeBackKeyUp = false
                    return@onPreviewKeyEvent true
                }
                if (consumeCenterKeyUp) {
                    if (event.type == KeyEventType.KeyUp) consumeCenterKeyUp = false
                    return@onPreviewKeyEvent true
                }
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                if (event.key == Key.Back) {
                    // 队列页里也由根节点统一处理返回（44.66）：
                    //   焦点在封面卡片（控制栏可见 / 隐藏）→ 直接退出队列页回播放页（控制栏隐藏 + 根节点）；
                    //   焦点在控制栏（圆钮 / 队列按钮）→ 先收起控制栏，焦点回上次浏览的封面卡片，仍在队列页。
                    // 信息卡打开时也由根节点统一处理：先关卡片回控制栏（焦点回「简介」），不退出播放页。
                    return@onPreviewKeyEvent if (coverFlowVisible || controlsVisible || gainExpanded || infoVisible) {
                        consumeBackKeyUp = true
                        if (gainExpanded) {
                            // 展开时「保存并收起」：控制条保持可见，焦点留在增益节点上。
                            callbacks.onGainCommit()
                            gainExpanded = false
                        } else {
                            handleDismissChrome()
                        }
                        true
                    } else {
                        false
                    }
                }
                if (coverFlowVisible) {
                    // 封面层（控制栏隐藏）按 ↓：显示底部控制栏，焦点落随机播放；其余按键交给封面流。
                    // 控制栏可见时 ↓ 不在这里消费，交给封面行 focusProperties 的 down → 随机播放。
                    // 控制栏内圆钮的 ↑ 回上次浏览的封面卡片（44.66）；队列按钮 ↑ 仍回上次圆钮。
                    return@onPreviewKeyEvent if (event.key == Key.DirectionDown && !controlsVisible) {
                        revealQueueControls()
                        true
                    } else {
                        false
                    }
                }
                when {
                    isCenter -> when {
                        !controlsVisible -> {
                            consumeCenterKeyUp = true
                            revealControls()
                            true
                        }

                        playerRootFocused -> {
                            // 信息卡打开时根节点不切换播放（两颗按钮都不可用时只显示信息）；
                            // 焦点在卡片按钮上时 playerRootFocused=false，OK 原样交给卡片按钮。
                            if (!infoVisible) {
                                consumeCenterKeyUp = true
                                callbacks.onToggle()
                                true
                            } else {
                                false
                            }
                        }

                        else -> false
                    }

                    event.key == Key.DirectionLeft ||
                        event.key == Key.DirectionRight ||
                        event.key == Key.DirectionUp ||
                        event.key == Key.DirectionDown -> {
                        if (!controlsVisible) {
                            revealControls()
                            true
                        } else if (!playerRootFocused) {
                            false
                        } else if (infoVisible) {
                            // 信息卡打开：根节点不 seek（焦点在卡片按钮时由卡片处理 ↑↓；←→ 无动作）。
                            // 不要在这里吞 ↑↓OK，否则卡片按钮收不到。
                            false
                        } else if (event.key == Key.DirectionLeft || event.key == Key.DirectionRight) {
                            callbacks.onSeekBy(if (event.key == Key.DirectionLeft) -10_000L else 10_000L)
                            interactionEpoch++
                            true
                        } else {
                            false
                        }
                    }

                    else -> false
                }
            }
            .focusable(),
    ) {
        PlayerBackdrop(backdrop = backdrop)

        // 常规内容：封面 + 曲名/歌手（左列）、歌词（右列）。
        Box(Modifier.fillMaxSize().then(contentAlphaModifier)) {
            PlayerMainContent(
                coverUrl = coverUrl,
                title = track?.title?.takeUnless(String::isBlank) ?: "尚未选择歌曲",
                artist = track?.artistLine.orEmpty(),
                isPlaying = state.isPlaying,
                lyrics = state.lyrics,
                lyricsLoading = state.lyricsLoading,
                positionMs = position,
                placeholderAccent = backdrop,
                artistColor = artistColor,
                showTranslation = state.showTranslation,
                lyricsProgress = lyricsProgress,
                artworkAlpha = artworkAlpha,
                onArtworkPositioned = { if (!artworkMeasured) artworkMeasured = true },
            )
        }

        if (coverFlowRendered) {
            PlayerCoverFlow(
                queue = state.queue,
                browseIndex = browseIndex,
                currentIndex = state.queueIndex,
                isPlaying = state.isPlaying,
                queueTitle = state.queueTitle,
                slideOrigin = coverSlideOrigin,
                enterProgress = coverFlowEnterProvider,
                otherCoversProgress = otherCoversProvider,
                otherCoversSettled = otherCoversSettled,
                labelProgress = otherLabelsProvider,
                labelSettled = otherCoversLabelSettled,
                focusRequester = coverRowFocus,
                // 封面卡片按 ↓ → 随机播放圆钮（控制栏可见时直接落圆钮；隐藏时先由根节点唤出控制栏）。
                downFocus = if (coverFlowVisible) shuffleFocus else FocusRequester.Cancel,
                // 控制栏隐藏（焦点在封面卡片）时滚动后把焦点交回封面行；
                // 关闭播放列表退场中，或控制栏显示、焦点在圆钮 / 队列按钮上时，封面流不能抢焦点。
                requestFocusOnBrowse = coverFlowVisible && !controlsVisible,
                // 44.66：记录焦点是否在封面卡片上；返回键据此区分「直接退出」与「先收起控制栏」。
                onFocusChanged = { focused ->
                    coverRowFocused = focused
                    // 焦点回到卡片后，不再保留「唤出控制栏落随机」的挂起意图。
                    if (focused) revealToShuffle = false
                },
                snapScroll = snapScroll,
                onMove = { delta ->
                    if (state.queue.isNotEmpty()) {
                        snapScroll = false
                        browseIndex = (browseIndex + delta).coerceIn(state.queue.indices)
                        // 封面卡片 ←/→ 浏览时直接收起底部控制栏，焦点留在封面卡片；
                        // 只隐藏、不把自己拉回当前曲（返回收起控制栏同样保留浏览位置，44.66）。
                        if (coverFlowVisible && controlsVisible && !gainExpanded) {
                            controlsVisible = false
                            revealToShuffle = false
                        }
                    }
                },
                onBack = ::exitQueueToPlayer,
                onConfirm = {
                    val target = state.queue.getOrNull(browseIndex) ?: return@PlayerCoverFlow
                    // 选中的就是当前曲：当作「关列表」，同样一次退出。
                    if (browseIndex != state.queueIndex) {
                        confirmSelection(browseIndex)
                    } else {
                        exitQueueToPlayer()
                    }
                },
                artistColor = artistColor,
            )
        }

        // 2026-12-31：底部 scrim 从控制栏里抽出单独渲染——信息卡打开时控制栏隐藏，但渐变必须保留
        // （参考图两图卡片外背景逐像素一致），所以按 `controlsVisible || infoVisible` 淡入淡出。
        // 正常 5s 收起 / 队列页仍是 500 / 350ms；视觉与原先画在控制栏内完全一致。
        AnimatedVisibility(
            visible = controlsVisible || infoVisible,
            enter = fadeIn(animationSpec = tween(PlayerMetrics.CHROME_FADE_IN_MS, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(PlayerMetrics.CHROME_FADE_OUT_MS, easing = FastOutSlowInEasing)),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        ) {
            PlayerChromeScrim()
        }

        // 2026-12-30：队列页也显示同一套底部控制栏（控制栏画在封面流之上，圆钮盖住卡片标签）。
        // 信息卡打开时控制栏隐藏；退场缩短到 120ms，避免与卡片 220ms 淡入重叠出「半透明双栏」。
        // 正常收起（5s 自动 / 队列页 / 返回）仍是 350ms。
        AnimatedVisibility(
            visible = controlsVisible && !infoVisible,
            enter = fadeIn(animationSpec = tween(PlayerMetrics.CHROME_FADE_IN_MS, easing = FastOutSlowInEasing)),
            exit = fadeOut(
                animationSpec = if (infoVisible) {
                    tween(durationMillis = INFO_BAR_EXIT_MS)
                } else {
                    tween(durationMillis = PlayerMetrics.CHROME_FADE_OUT_MS, easing = FastOutSlowInEasing)
                },
            ),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        ) {
            PlayerControlBar(
                positionMs = position,
                durationMs = durationMs,
                isPlaying = state.isPlaying,
                favorite = track?.isFavorite == true,
                queueCount = state.queue.size,
                gainLevel = state.gainLevel,
                gainExpanded = gainExpanded,
                showTranslation = state.showTranslation,
                showLyrics = state.showLyrics,
                playMode = state.playMode,
                queuePage = coverFlowVisible,
                progressFocus = progressFocus,
                translationFocus = translationFocus,
                shuffleFocus = shuffleFocus,
                repeatAllFocus = repeatAllFocus,
                repeatOneFocus = repeatOneFocus,
                gainFocus = gainFocus,
                favoriteFocus = favoriteFocus,
                lyricsFocus = lyricsFocus,
                queueFocus = queueFocus,
                introFocus = introFocus,
                queueCoverFocus = coverRowFocus,
                // 信息卡打开时控制栏正在退场（120ms）：期间吞掉落在控制栏节点上的按键，
                // 防止打开卡片瞬间焦点还停在「简介」/退场控件上时被方向键带走或触发点击。
                infoOpeningGuard = infoVisible,
                previewFocused = controlPreviewFocus,
                onInteraction = { interactionEpoch++ },
                onSeekBy = { delta ->
                    callbacks.onSeekBy(delta)
                    interactionEpoch++
                },
                onSeekTo = { targetMs ->
                    callbacks.onSeekTo(targetMs)
                    interactionEpoch++
                },
                onToggleFavorite = { callbacks.onToggleFavorite() },
                onToggleTranslation = { callbacks.onToggleTranslation() },
                onToggleLyrics = { callbacks.onToggleLyrics() },
                onSelectPlayMode = { mode -> callbacks.onSelectPlayMode(mode) },
                onOpenQueue = {
                    if (coverFlowVisible) closeQueueFlow() else enterCoverFlow()
                },
                onOpenInfo = ::openInfo,
                onGainClick = {
                    if (gainExpanded) {
                        callbacks.onGainCommit()
                        gainExpanded = false
                    } else if (controlsVisible) {
                        // 记录展开前档位，供 5 秒自动收回时回退。
                        gainOpenLevel = state.gainLevel
                        gainExpanded = true
                    }
                },
                onGainStep = { delta -> callbacks.onGainStep(delta) },
            )
        }

        // 2026-12-31 简介信息卡：画在控制栏之上、收藏提示之下；不画全屏遮罩（由 PlayerInfoSheet 负责卡片本体）。
        // 淡入 220ms + 自下 48px 上移 260ms；退场 180ms 反向。打开期间控制栏隐藏但 controlsVisible 保持 true。
        AnimatedVisibility(
            visible = infoVisible,
            enter = fadeIn(animationSpec = tween(INFO_ENTER_FADE_MS)) +
                slideInVertically(animationSpec = tween(INFO_ENTER_SLIDE_MS, easing = FastOutSlowInEasing)) {
                    infoSlidePx
                },
            exit = fadeOut(animationSpec = tween(INFO_EXIT_MS)) +
                slideOutVertically(animationSpec = tween(INFO_EXIT_MS)) { infoSlidePx },
            modifier = Modifier.fillMaxSize(),
        ) {
            PlayerInfoSheet(
                track = track,
                durationMs = durationMs,
                albumFocus = infoAlbumFocus,
                artistFocus = infoArtistFocus,
                previewFocused = infoPreviewFocus,
                // 退场 180ms 期间旧按钮仍挂着（并按 Back 后焦点还可能在它上面）：卡片已关时忽略
                // 迟到的获焦 / 点击回调，避免把 infoFocusTarget 写回旧目标或误跳专辑 / 艺人页。
                onFocusTarget = { if (infoVisible) infoFocusTarget = it },
                onAlbum = { if (infoVisible) callbacks.onOpenInfoAlbum() },
                onArtist = { if (infoVisible) callbacks.onOpenInfoArtist() },
                onInteraction = { interactionEpoch++ },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 2026-12-30 右上角收藏提示：右缘 x=1840、顶 y=58（参考图边缘 y≈57.5），画在控制条之上、不参与焦点。
        // 播放页与队列页共用同一宿主；切歌 / 进出队列 / 离开播放页时由上面的 effect 清掉请求。
        PlayerFavoriteToastHost(
            request = state.favoriteToast,
            autoHide = favoriteToastAutoHide,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(
                    x = -FavoriteToastMetrics.SCREEN_END,
                    y = FavoriteToastMetrics.SCREEN_TOP,
                ),
        )
    }
}

/**
 * 常规播放页：左列「封面 + 曲名 + 歌手」，右列歌词。
 *
 * 版式按 Xbox 版 Apple Music 截图（1920×1080）逐项实测：
 *  - 左列封面 (80, 212) 540×540；歌名（前带动态波形指示）字形顶 765、歌手字形顶 798，
 *    两者水平居中于封面中心 x=350；歌手行颜色 = 底色等量提亮；波形框底边对齐歌名底部；
 *    歌名超长时整组贴封面左缘、单行排到封面右缘后渐隐裁掉（见 [PlayerTitleRow]）；
 *  - 右列歌词视口顶 376（当前行首行字形顶 436 / 基线 490），文字区左 815.2、右边界 1736，
 *    视口一直铺到屏幕下沿，底部淡出落在 880 以下（下一行 780–906 保持全亮）。
 *
 * 左列不再用 Column 垂直居中：Xbox 的封面顶是固定值，不随标题一行/两行上下浮动；
 * 长标题换两行时只把歌手行往下推（与截图里的排法一致）。
 */
@Composable
private fun PlayerMainContent(
    coverUrl: String?,
    title: String,
    artist: String,
    isPlaying: Boolean,
    artistColor: Color,
    lyrics: List<LyricLine>,
    lyricsLoading: Boolean,
    positionMs: () -> Long,
    placeholderAccent: Color,
    showTranslation: Boolean,
    lyricsProgress: () -> Float,
    artworkAlpha: () -> Float,
    onArtworkPositioned: () -> Unit,
) {
    // 关闭歌词时左列整组水平移到屏幕中线：封面 x 690、纵向仍 y=212；歌名/歌手/波形跟着一起平移。
    val coverRestX = PlayerMetrics.COVER_LEFT.dp
    val coverCenteredX = ((PlayerMetrics.SCREEN_W - PlayerMetrics.COVER_SIZE) / 2f).dp
    val coverShiftX = coverCenteredX - coverRestX
    Row(Modifier.fillMaxSize()) {
        // 左列：封面 + 歌名（均衡器 + 标题）+ 歌手，全部用 Xbox 实测坐标绝对定位。
        // 权重 0.36 只用来把右列推到 x=691.2；内容不参与 Row 的纵向居中。
        Box(
            Modifier
                .weight(0.36f)
                .fillMaxHeight(),
        ) {
            val coverShape = RoundedCornerShape(PlayerMetrics.COVER_RADIUS.dp)
            // 封面：贴 (80, 212)，540×540；关闭歌词时同一节点水平平移到 x=690，纵向不变。
            // 动画进度只在绘制阶段读取，不会每帧重组。
            // 2026-12-20 深夜用户更正：播放页封面不要阴影（阴影是专辑详情页大封面的需求）。
            Box(
                Modifier
                    .offset(x = PlayerMetrics.COVER_LEFT.dp, y = PlayerMetrics.COVER_TOP.dp)
                    .offset {
                        IntOffset(
                            (coverShiftX.toPx() * (1f - lyricsProgress())).roundToInt(),
                            0,
                        )
                    }
                    .size(PlayerMetrics.COVER_SIZE.dp)
                    .graphicsLayer { alpha = artworkAlpha() }
                    .onGloballyPositioned { onArtworkPositioned() },
                contentAlignment = Alignment.Center,
            ) {
                if (!coverUrl.isNullOrBlank()) {
                    Cover(coverUrl, Modifier.fillMaxSize().clip(coverShape), contentScale = ContentScale.Crop, targetPx = PlayerMetrics.COVER_TARGET_PX)
                } else {
                    PlayerArtworkPlaceholder(title.take(1), placeholderAccent, Modifier.fillMaxSize(), coverShape)
                }
            }
            // 封面下文案组：水平居中于封面（x=80..620），盒顶锚定歌名字形顶 765；
            // 关闭歌词时跟封面一起水平平移（保持与封面的相对位置），纵向不动。
            // （2026-12-22 叠图回调：Apple 封面底→歌名顶 7dp，本机原 765 偏低 9px，改 756）。
            Column(
                Modifier
                    .offset(x = PlayerMetrics.COVER_LEFT.dp, y = PlayerMetrics.TITLE_TOP.dp)
                    .offset {
                        IntOffset(
                            (coverShiftX.toPx() * (1f - lyricsProgress())).roundToInt(),
                            0,
                        )
                    }
                    .width(PlayerMetrics.COVER_SIZE.dp)
                    .graphicsLayer { alpha = artworkAlpha() },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 歌名行：波形指示 + 歌名。短歌名整组居中；总宽超过封面宽度时贴封面左缘、
                // 单行排到封面右缘后渐隐裁掉（Apple《My Boy Only Breaks His Favorite Toys》同款）。
                PlayerTitleRow(title = title, isPlaying = isPlaying)
                // 歌手行：上拉 3px 贴近歌名（见 PlayerMetrics.ARTIST_PULL_UP）；颜色 = 底色 + 113。
                StretchedText(
                    artist.ifBlank { "未知演唱者" },
                    color = artistColor,
                    fontSize = PlayerMetrics.ARTIST_SIZE.sp,
                    lineHeight = PlayerMetrics.ARTIST_LINE_HEIGHT.sp,
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    // 用户指定：播放页歌手行用 500（标题 / 歌词等其余英文仍 700）；中文同样取 500。
                    fontWeight = FontWeight(500),
                    latinWeightOverride = FontWeight(500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = -PlayerMetrics.ARTIST_PULL_UP.dp),
                )
            }
        }

        // 右列：仅歌词。视口顶 = 当前行 item 顶 = 376；底边直接到屏幕下沿，
        // 这样组件的底部淡出从 y=880 才开始（Xbox 下一行 780–906 是全亮灰）。
        Box(
            Modifier
                .weight(0.64f)
                .fillMaxHeight()
                .padding(
                    start = PlayerMetrics.LYRIC_START_PADDING.dp,
                    end = PlayerMetrics.LYRIC_END_PADDING.dp,
                    top = PlayerMetrics.LYRIC_TOP.dp,
                ),
        ) {
            PlayerLyrics(
                lines = lyrics,
                positionMs = positionMs,
                // 保持组合、只按绘制阶段进度隐藏：重新打开歌词不会重置列表滚动位置。
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = lyricsProgress() },
                loading = lyricsLoading,
                showTranslation = showTranslation,
            )
        }
    }
}
