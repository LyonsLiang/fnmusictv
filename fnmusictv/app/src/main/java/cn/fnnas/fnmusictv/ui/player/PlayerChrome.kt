package cn.fnnas.fnmusictv.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.components.FocusBottomShadow
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.focusBottomShadow
import cn.fnnas.fnmusictv.ui.components.focusBottomShadowTall
import cn.fnnas.fnmusictv.ui.components.rememberFocusShadow
import kotlin.math.roundToInt

/** 增益级别上限：回声台的 20 级（1 级 = 1 dB）。 */
const val MAX_AUDIO_GAIN_LEVEL = 20

/** 聚焦态（也是翻译开启/选中反色态）共用的纯白底与深色图标，沿用 ui53 视觉。 */
private val FocusContainerColor = Color(0xFFF5F2EC)
private val FocusContentColor = Color(0xFF1D1A18)

/**
 * 仅预览 / 截图用：强制控制栏某颗按钮显示聚焦终态（Robolectric 下 clickable-only 节点不能持焦）。
 * 正常运行时始终为 null。
 */
enum class PlayerControlPreviewFocus { Translation, Gain, Lyrics, Queue, Intro }

/**
 * 播放页底部控制栏（2026-12-23 对齐新版 Apple Music 播放页）。
 *
 * 右下角布局（1920×1080，1dp = 1px）：
 *  - 进度条上方：译文 / 收藏两个 70px 圆钮 + 最右音频增益竖胶囊（70×234 槽，底边 867）；
 *    增益收起时是 70px 圆钮，展开后向上长成 234px 胶囊（0–20 级整根填充）；
 *  - 增益展开时方向键由增益节点吞掉（↑ +1 / ↓ −1 / ←→ 只续期控制栏），OK 仍走 clickable；
 *    焦点节点固定为 70×234 槽，展开/收起不换节点、焦点不丢；
 *  - 进度条下方：常显大胶囊内嵌左「歌词」/ 右「播放队列」两个焦点节点；歌词选中时才显示小胶囊，
 *    右侧打开现有队列封面流；
 *  - 进度条与时间左右各留 80px，与三圆 / 胶囊右缘对齐；
 *  - 左下角「简介」（118×66 @ (80,960)）：仅播放页显示，打开信息卡；队列页隐藏且不参与焦点链。
 *
 * 进度位置以取值函数传入，只在绘制/摆放相里读，逐帧前进不会触发重组。
 */
@Composable
fun PlayerControlBar(
    positionMs: () -> Long,
    durationMs: Long,
    isPlaying: Boolean,
    favorite: Boolean,
    queueCount: Int,
    gainLevel: Int,
    gainExpanded: Boolean,
    showTranslation: Boolean,
    showLyrics: Boolean,
    playMode: PlayMode,
    /** 是否在队列页（封面流上方）显示：翻译渐隐、歌词 tab 灰显不可聚焦、进度条不可聚焦、圆钮行 ↓ 到队列按钮。 */
    queuePage: Boolean,
    progressFocus: FocusRequester,
    translationFocus: FocusRequester,
    shuffleFocus: FocusRequester,
    repeatAllFocus: FocusRequester,
    repeatOneFocus: FocusRequester,
    favoriteFocus: FocusRequester,
    gainFocus: FocusRequester,
    lyricsFocus: FocusRequester,
    queueFocus: FocusRequester,
    /** 播放页「简介」入口的焦点节点（队列页隐藏、不挂载）。 */
    introFocus: FocusRequester,
    /**
     * 队列页里圆钮行按 ↑ 的去向：回到「上次浏览/落在的那张封面卡片」（browseIndex 指向的卡，44.66）。
     * 播放页传什么都不生效（up 仍是 Cancel）；每次进入队列页由 PlayerScreen 的 browseIndex 决定落点。
     */
    queueCoverFocus: FocusRequester,
    /** 信息卡打开、控制栏正在退场时（120ms）为 true：期间命中控制栏节点的按键一律吞掉。 */
    infoOpeningGuard: Boolean = false,
    /** 仅预览 / 截图用：强制某颗按钮显示聚焦终态（含底部阴影）；正常为 null。 */
    previewFocused: PlayerControlPreviewFocus? = null,
    onInteraction: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleLyrics: () -> Unit,
    onSelectPlayMode: (PlayMode) -> Unit,
    onOpenQueue: () -> Unit,
    /** 播放页左下角「简介」：打开信息卡（队列页不显示入口，不会触发）。 */
    onOpenInfo: () -> Unit,
    onGainClick: () -> Unit,
    onGainStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var progressFocused by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableStateOf(0) }
    var elapsedWidthPx by remember { mutableStateOf(0) }
    // 队列页里「队列按钮 ↑ → 刚才离开的那颗圆钮」；每次进入队列页重置为随机播放（首次打开口径）。
    var lastCircle by remember { mutableStateOf(QueueCircle.Shuffle) }
    LaunchedEffect(queuePage) {
        if (queuePage) lastCircle = QueueCircle.Shuffle
    }
    val circleDownFocus = if (queuePage) queueFocus else progressFocus
    // 44.66：队列页里圆钮行全部 5 颗（随机 / 列表 / 单曲 / 收藏 / 增益收起态）按 ↑ 都回上次浏览的封面卡片。
    // 增益展开时 ↑ 由 GainCapsuleButton 的 onPreviewKeyEvent 先吞掉调级（+1），不会走到这里。
    val circleUpFocus = if (queuePage) queueCoverFocus else FocusRequester.Cancel
    val queueTabUpFocus = when (lastCircle) {
        QueueCircle.Shuffle -> shuffleFocus
        QueueCircle.RepeatAll -> repeatAllFocus
        QueueCircle.RepeatOne -> repeatOneFocus
        QueueCircle.Favorite -> favoriteFocus
        QueueCircle.Gain -> gainFocus
    }

    val latestPosition = rememberUpdatedState(positionMs)
    val latestOnSeek = rememberUpdatedState(onSeekBy)
    val latestOnInteraction = rememberUpdatedState(onInteraction)

    val elapsedLabel by remember { derivedStateOf { PlayerMath.formatTime(latestPosition.value()) } }
    val remainingLabel by remember(durationMs) {
        derivedStateOf { "-" + PlayerMath.formatTime((durationMs - latestPosition.value()).coerceAtLeast(0L)) }
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(PlayerMetrics.BAR_HEIGHT.dp)
            // 信息卡打开后的退场窗口：焦点若还留在「简介」/其它控制栏节点上，方向键 / OK 一律吞掉，
            // 不让它们移动焦点或触发按钮；卡片按钮拿到焦点后本节点不在焦点路径上，不受影响。
            .onPreviewKeyEvent { infoOpeningGuard },
    ) {
        Box(Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = PlayerMetrics.BAR_PADDING_H.dp)) {
            // 圆钮列：译文 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益（竖胶囊）。
            // 右缘 1840，间距 24；6 个时 x=1300/1394/1488/1582/1676/1770，队列页译文渐隐后
            // 剩下 5 个仍落在 1394..1770（与参考图一致，无需挪动其它按钮）。
            // Row 以底边为基准：高度由增益槽撑到 234，底边 = 栏顶 780 + 17 + 70 = 867；
            // 上移 147 = BUTTONS_TOP + BUTTON_SIZE - GAIN_CAPSULE_HEIGHT，翻译/收藏仍在 797..867。
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(
                        y = (PlayerMetrics.BUTTONS_TOP + PlayerMetrics.BUTTON_SIZE -
                            PlayerMetrics.GAIN_CAPSULE_HEIGHT).dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(PlayerMetrics.BUTTON_GAP.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                // 翻译：队列页里渐隐消失（位置保持右对齐，其余 5 个圆钮位置不动）。
                AnimatedVisibility(
                    visible = !queuePage,
                    enter = fadeIn(animationSpec = tween(220)),
                    exit = fadeOut(animationSpec = tween(220)),
                ) {
                    PlayerCircleIconButton(
                        icon = PlayerCircleIconSpec.Asset(R.drawable.player_translate),
                        iconSize = 42.dp,
                        description = if (showTranslation) "关闭译文" else "显示译文",
                        selected = showTranslation,
                        // 2026-12-24：开启态改成「开关」样式，与底部歌词开关一致——
                        // 未聚焦选中 = 白 31% 圆底 + 白色图标；关闭 = 白 8% 圆底 + 白色图标；
                        // 只有聚焦才是纯白底 + 深色图标（不再默认纯白，视觉上不抢焦点）。
                        selectedAlpha = 0.31f,
                        unfocusedContentColor = PlayerColors.Text,
                        focusRequester = translationFocus,
                        previewFocused = previewFocused == PlayerControlPreviewFocus.Translation,
                        upFocus = FocusRequester.Cancel,
                        downFocus = progressFocus,
                        rightFocus = shuffleFocus,
                        onFocus = onInteraction,
                        onClick = {
                            onInteraction()
                            onToggleTranslation()
                        },
                    )
                }
                // 2026-12-30：三种播放模式互斥、始终亮一个（默认列表循环）；点已点亮无反应由控制器保证。
                PlayerCircleIconButton(
                    icon = PlayerCircleIconSpec.Asset(R.drawable.player_shuffle),
                    iconSize = 34.dp,
                    description = "随机播放",
                    selected = playMode == PlayMode.Shuffle,
                    selectedAlpha = 0.31f,
                    unfocusedContentColor = PlayerColors.Text,
                    focusRequester = shuffleFocus,
                    upFocus = circleUpFocus,
                    downFocus = circleDownFocus,
                    leftFocus = if (queuePage) FocusRequester.Cancel else translationFocus,
                    rightFocus = repeatAllFocus,
                    onFocus = {
                        lastCircle = QueueCircle.Shuffle
                        onInteraction()
                    },
                    onClick = {
                        onInteraction()
                        onSelectPlayMode(PlayMode.Shuffle)
                    },
                )
                PlayerCircleIconButton(
                    icon = PlayerCircleIconSpec.Asset(R.drawable.player_repeat_all),
                    iconSize = 34.dp,
                    description = "列表循环",
                    selected = playMode == PlayMode.ListLoop,
                    selectedAlpha = 0.31f,
                    unfocusedContentColor = PlayerColors.Text,
                    focusRequester = repeatAllFocus,
                    upFocus = circleUpFocus,
                    downFocus = circleDownFocus,
                    leftFocus = shuffleFocus,
                    rightFocus = repeatOneFocus,
                    onFocus = {
                        lastCircle = QueueCircle.RepeatAll
                        onInteraction()
                    },
                    onClick = {
                        onInteraction()
                        onSelectPlayMode(PlayMode.ListLoop)
                    },
                )
                PlayerCircleIconButton(
                    icon = PlayerCircleIconSpec.Asset(R.drawable.player_repeat_one),
                    iconSize = 34.dp,
                    description = "单曲循环",
                    selected = playMode == PlayMode.SingleLoop,
                    selectedAlpha = 0.31f,
                    unfocusedContentColor = PlayerColors.Text,
                    focusRequester = repeatOneFocus,
                    upFocus = circleUpFocus,
                    downFocus = circleDownFocus,
                    leftFocus = repeatAllFocus,
                    rightFocus = favoriteFocus,
                    onFocus = {
                        lastCircle = QueueCircle.RepeatOne
                        onInteraction()
                    },
                    onClick = {
                        onInteraction()
                        onSelectPlayMode(PlayMode.SingleLoop)
                    },
                )
                PlayerCircleIconButton(
                    icon = PlayerCircleIconSpec.Asset(
                        if (favorite) R.drawable.player_favorite_filled else R.drawable.player_favorite
                    ),
                    iconSize = 30.dp,
                    description = if (favorite) "取消收藏当前歌曲" else "收藏当前歌曲",
                    selected = favorite,
                    focusRequester = favoriteFocus,
                    upFocus = circleUpFocus,
                    downFocus = circleDownFocus,
                    leftFocus = repeatOneFocus,
                    rightFocus = gainFocus,
                    onFocus = {
                        lastCircle = QueueCircle.Favorite
                        onInteraction()
                    },
                    onClick = {
                        onInteraction()
                        onToggleFavorite()
                    },
                )
                // 音频增益：只放大本应用自己的输出（软件 PCM 增益），不动电视全局音量。
                // 焦点节点固定 70×234；展开时方向键由节点吞掉调级（↑ +1 / ↓ −1），OK 仍走 clickable 开合。
                GainCapsuleButton(
                    gainLevel = gainLevel,
                    expanded = gainExpanded,
                    focusRequester = gainFocus,
                    previewFocused = previewFocused == PlayerControlPreviewFocus.Gain,
                    upFocus = circleUpFocus,
                    downFocus = circleDownFocus,
                    leftFocus = favoriteFocus,
                    description = "音频增益，当前 ${audioGainLabel(gainLevel)}",
                    onFocus = {
                        lastCircle = QueueCircle.Gain
                        onInteraction()
                    },
                    onClick = onGainClick,
                    onStep = onGainStep,
                    onInteraction = onInteraction,
                )
            }

            // 进度条 + 时间：x=80..1840，轨道 y=897..911；相对栏顶偏移 84。
            Box(
                Modifier
                    .fillMaxWidth()
                    .offset(y = PlayerMetrics.PROGRESS_TOP.dp)
                    .height(PlayerMetrics.PROGRESS_ROW_HEIGHT.dp),
            ) {
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(PlayerMetrics.PROGRESS_CANVAS_HEIGHT.dp)
                        .onSizeChanged { trackWidthPx = it.width }
                        .focusProperties {
                            up = translationFocus
                            down = lyricsFocus
                            // 队列页里进度条不可聚焦（不在焦点链里）。
                            canFocus = !queuePage
                        }
                        .focusRequester(progressFocus)
                        .onFocusChanged {
                            progressFocused = it.isFocused
                            if (it.isFocused) latestOnInteraction.value()
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.DirectionLeft -> {
                                    latestOnSeek.value(-10_000L)
                                    latestOnInteraction.value()
                                    true
                                }

                                Key.DirectionRight -> {
                                    latestOnSeek.value(10_000L)
                                    latestOnInteraction.value()
                                    true
                                }

                                else -> false
                            }
                        }
                        .pointerInput(durationMs) {
                            if (durationMs > 0L) {
                                detectTapGestures { offset ->
                                    val current = latestPosition.value()
                                    val target = (durationMs * (offset.x / size.width).coerceIn(0f, 1f)).toLong()
                                    latestOnSeek.value(target - current)
                                    latestOnInteraction.value()
                                }
                            }
                        }
                        .focusable()
                        .semantics {
                            contentDescription = "播放进度 $elapsedLabel / ${PlayerMath.formatTime(durationMs)}"
                        },
                ) {
                    val fraction = PlayerMath.progressFraction(latestPosition.value(), durationMs)
                    val centerY = size.height / 2f
                    val playedX = size.width * fraction
                    val trackHeight = PlayerMetrics.PROGRESS_TRACK_HEIGHT.dp.toPx()
                    val radius = trackHeight / 2f
                    val thumbHeight = PlayerMetrics.PROGRESS_THUMB_HEIGHT.dp.toPx()
                    val thumbHalf = thumbHeight / 2f

                    drawLine(
                        color = Color.White.copy(alpha = 0.20f),
                        start = Offset(radius, centerY),
                        end = Offset(size.width - radius, centerY),
                        strokeWidth = trackHeight,
                        cap = StrokeCap.Round,
                    )
                    if (playedX > 0f) {
                        // 2026-12-30：已播放条左端保留圆角、右端在 playedX 处直角裁断，
                        // 由拇指盖住裁切边，避免旧版圆头收口在拇指左侧留下暗楔形缺口。
                        clipRect(right = playedX) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(radius, centerY),
                                end = Offset(size.width - radius, centerY),
                                strokeWidth = trackHeight,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    if (progressFocused) {
                        val haloWidth = PlayerMetrics.PROGRESS_HALO_WIDTH.dp.toPx()
                        val haloHeight = PlayerMetrics.PROGRESS_HALO_HEIGHT.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.20f),
                            topLeft = Offset(playedX - haloWidth / 2f, centerY - haloHeight / 2f),
                            size = Size(haloWidth, haloHeight),
                            cornerRadius = CornerRadius(haloWidth / 2f),
                        )
                    }
                    // 拇指：3×16 圆角矩形（可见高度严格 16 = 轨道 14 + 上下各 1px），中心仍在 playedX。
                    val thumbWidth = PlayerMetrics.PROGRESS_THUMB_WIDTH.dp.toPx()
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.80f),
                        topLeft = Offset(playedX - thumbWidth / 2f, centerY - thumbHalf),
                        size = Size(thumbWidth, thumbHeight),
                        cornerRadius = CornerRadius(thumbWidth / 2f),
                    )
                }

                Box(Modifier.fillMaxWidth().padding(top = PlayerMetrics.TIME_TOP.dp)) {
                    StretchedText(
                        elapsedLabel,
                        color = Color.White.copy(alpha = PlayerMetrics.TIME_ALPHA),
                        fontSize = PlayerMetrics.TIME_SIZE.sp,
                        lineHeight = 32.sp,
                        fontFamily = PlayerFontFamily,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .onSizeChanged { elapsedWidthPx = it.width }
                            .offset {
                                val fraction = PlayerMath.progressFraction(latestPosition.value(), durationMs)
                                val maxX = (trackWidthPx - elapsedWidthPx).coerceAtLeast(0)
                                val centered = trackWidthPx * fraction - elapsedWidthPx / 2f
                                IntOffset(centered.roundToInt().coerceIn(0, maxX), 0)
                            },
                    )
                    StretchedText(
                        remainingLabel,
                        color = Color.White.copy(alpha = PlayerMetrics.TIME_ALPHA),
                        fontSize = PlayerMetrics.TIME_SIZE.sp,
                        lineHeight = 32.sp,
                        fontFamily = PlayerFontFamily,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                    // 暂停图标：仅在暂停时显示在已播放时间右侧 16px，纯显示，不聚焦、不点击。
                    // x 复用已播放时间的居中/夹取公式，右缘最多贴到轨道右端（不出画）。
                    if (!isPlaying) {
                        Image(
                            painter = painterResource(R.drawable.player_pause_badge),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                // offset 必须在 size/alpha 之外：否则位移发生在 28×28 图层内部，
                                // alpha 图层会把图标裁在 28×28 原点处（真机实测过不可见）。
                                .offset {
                                    val fraction = PlayerMath.progressFraction(latestPosition.value(), durationMs)
                                    val maxX = (trackWidthPx - elapsedWidthPx).coerceAtLeast(0)
                                    val centered = trackWidthPx * fraction - elapsedWidthPx / 2f
                                    val timeX = centered.roundToInt().coerceIn(0, maxX)
                                    val gapPx = PlayerMetrics.PAUSE_BADGE_GAP.dp.toPx()
                                    val badgePx = PlayerMetrics.PAUSE_BADGE_SIZE.dp.toPx()
                                    val maxBadgeX = (trackWidthPx - badgePx).coerceAtLeast(0f)
                                    val rawX = timeX + elapsedWidthPx + gapPx
                                    IntOffset(
                                        rawX.roundToInt().coerceIn(0, maxBadgeX.roundToInt()),
                                        ((32f - PlayerMetrics.PAUSE_BADGE_SIZE) / 2f).dp.roundToPx(),
                                    )
                                }
                                .size(PlayerMetrics.PAUSE_BADGE_SIZE.dp)
                                .alpha(PlayerMetrics.TIME_ALPHA)
                                .testTag("playerPausedBadge"),
                        )
                    }
                }
            }

            // 歌词 / 队列胶囊：左=歌词开关，右=打开现有全屏队列封面流。
            PlayerLyricsQueuePill(
                showLyrics = showLyrics,
                queueCount = queueCount,
                queuePage = queuePage,
                lyricsFocus = lyricsFocus,
                queueFocus = queueFocus,
                introFocus = introFocus,
                previewFocused = previewFocused,
                upFocus = progressFocus,
                queueUpFocus = queueTabUpFocus,
                onInteraction = onInteraction,
                onToggleLyrics = onToggleLyrics,
                onOpenQueue = onOpenQueue,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = PlayerMetrics.PILL_TOP.dp),
            )

            // 左下角「简介」：仅播放页显示（队列页隐藏，队列页焦点链 / 返回层级完全不变）。
            if (!queuePage) {
                PlayerIntroPill(
                    focusRequester = introFocus,
                    previewFocused = previewFocused == PlayerControlPreviewFocus.Intro,
                    rightFocus = lyricsFocus,
                    upFocus = progressFocus,
                    onInteraction = onInteraction,
                    onOpenInfo = onOpenInfo,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(y = PlayerIntroMetrics.TOP_IN_BAR.dp),
                )
            }
        }
    }
}

/**
 * 底部控制栏 300 高全宽渐变。
 *
 * 2026-12-31 从 [PlayerControlBar] 抽出：信息卡打开时控制栏本身隐藏，但这层渐变必须保留
 * （参考图两图卡片外背景逐像素一致），所以由 PlayerScreen 单独按 `controlsVisible || infoVisible`
 * 淡入淡出（500 / 350ms）渲染。视觉与原先画在栏内完全一致。
 */
@Composable
fun PlayerChromeScrim(modifier: Modifier = Modifier) {
    // 渐变 Brush 缓存在重组之外，避免每次重组重建 SkShader、整条全宽渐变重画。
    val scrim = remember {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.38f to Color(0x2B090D0C),
            1f to Color(0xA3090D0C),
        )
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(PlayerMetrics.BAR_HEIGHT.dp)
            .background(scrim),
    )
}

/** 播放页「简介」按钮几何（2026-12-31 参考图实测）：118×66 @ (80,960)，圆角 33。 */
private object PlayerIntroMetrics {
    const val WIDTH = 118f
    const val HEIGHT = 66f
    const val RADIUS = 33f
    /** 圆角 / 字号：参考图「简介」约 30sp 白字，字形 56×27 居中。 */
    const val TEXT_SIZE = 30f
    const val TEXT_LINE_HEIGHT = 36f
    /** 按钮顶相对控制栏顶（780）的偏移：960 − 780 = 180。 */
    const val TOP_IN_BAR = 180f
    /** 未聚焦底：白 8%。 */
    const val UNFOCUSED_ALPHA = 0.08f
}

/**
 * 播放页左下角「简介」胶囊按钮。
 *
 * 未聚焦：白 8% 圆角底 + [PlayerColors.Text] 白字；聚焦：与同栏控件一致的 #F5F2EC 白底 + #1D1A18 深字。
 * 聚焦时按钮下方带一层与顶栏 / 信息卡按钮同口径的柔和底部投影（2026-12-31）。
 * 焦点链：→ 歌词 tab；↑ 进度条；↓ / ← = Cancel（不循环、不出页面）。
 * OK / 点击 → onInteraction + onOpenInfo；聚焦也回调 onInteraction（续期控制栏）。
 */
@Composable
private fun PlayerIntroPill(
    focusRequester: FocusRequester,
    previewFocused: Boolean = false,
    rightFocus: FocusRequester,
    upFocus: FocusRequester,
    onInteraction: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val active = focused || previewFocused
    // 阴影动画只在绘制阶段读，不触发重组；预览直接取终态。
    val shadowProgress = animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(FocusBottomShadow.FADE_MS),
        label = "playerIntroFocusShadow",
    )
    val shadow = rememberFocusShadow(
        PlayerIntroMetrics.WIDTH,
        PlayerIntroMetrics.HEIGHT,
        PlayerIntroMetrics.RADIUS,
    )
    Box(
        modifier
            .size(PlayerIntroMetrics.WIDTH.dp, PlayerIntroMetrics.HEIGHT.dp)
            .focusBottomShadow(
                progress = { if (previewFocused) 1f else shadowProgress.value },
                shadow = shadow,
            )
            .clip(RoundedCornerShape(PlayerIntroMetrics.RADIUS.dp))
            .background(
                if (active) FocusContainerColor else Color.White.copy(alpha = PlayerIntroMetrics.UNFOCUSED_ALPHA),
            )
            .focusProperties {
                up = upFocus
                down = FocusRequester.Cancel
                left = FocusRequester.Cancel
                right = rightFocus
            }
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onInteraction()
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onInteraction()
                onOpenInfo()
            }
            .semantics { contentDescription = "简介" }
            .testTag("playerIntro"),
        contentAlignment = Alignment.Center,
    ) {
        StretchedText(
            "简介",
            color = if (active) FocusContentColor else PlayerColors.Text,
            fontSize = PlayerIntroMetrics.TEXT_SIZE.sp,
            lineHeight = PlayerIntroMetrics.TEXT_LINE_HEIGHT.sp,
            fontFamily = PlayerFontFamily,
            fontWeight = FontWeight(500),
            latinWeightOverride = FontWeight(500),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * 歌词 / 队列分段胶囊（p3 局部图）。
 *
 * 外层 172×70、白 8% 只是常显背景，不是焦点节点/语义节点；内部左右两个 72×62 小胶囊各自可聚焦：
 *  - 左「歌词」：开启且未聚焦时白 31% 底（约 #887A7A）+ 白图标，关闭时小胶囊透明、图标保留；
 *  - 右「队列」：未聚焦透明 + 白图标，OK 打开现有全屏队列。
 *  - 2026-12-30 队列页：右「队列」是当前页（未聚焦也保持白 31% 泡泡），左「歌词」灰显且不可聚焦/不可点；
 *    队列 tab 的 OK 在队列页里退出队列页、在播放页里打开队列页。
 * 两 tab 聚焦时都是纯白底 + 深色图标（与 ui53 一致，不加外圈/缩放）；聚焦与点击都回调 onInteraction。
 * 2026-12-31：聚焦的 tab 下方带柔和底部投影（每个 tab 各自 120ms 淡入淡出；外胶囊不裁剪投影）。
 */
@Composable
private fun PlayerLyricsQueuePill(
    showLyrics: Boolean,
    queueCount: Int,
    /** 是否在队列页：队列 tab = 当前页（31% 白泡泡），歌词 tab 灰显且不可聚焦。 */
    queuePage: Boolean,
    lyricsFocus: FocusRequester,
    queueFocus: FocusRequester,
    /** 仅预览 / 截图用：强制某个 tab 显示聚焦终态；正常为 null。 */
    previewFocused: PlayerControlPreviewFocus? = null,
    /** 播放页里歌词 tab 的 ← 去向：左下角「简介」；队列页里仍为 Cancel。 */
    introFocus: FocusRequester,
    upFocus: FocusRequester,
    queueUpFocus: FocusRequester,
    onInteraction: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var lyricsFocused by remember { mutableStateOf(false) }
    var queueFocused by remember { mutableStateOf(false) }
    val lyricsActive = lyricsFocused || previewFocused == PlayerControlPreviewFocus.Lyrics
    val queueActive = queueFocused || previewFocused == PlayerControlPreviewFocus.Queue
    // 每个 tab 各自一份阴影进度（只在绘制阶段读，不触发重组）：焦点在 tab 间移动时旧的淡出、新的淡入，
    // 与按钮的 120ms 过渡一致，不会整块阴影一帧瞬移。
    val lyricsShadow = animateFloatAsState(
        targetValue = if (lyricsActive) 1f else 0f,
        animationSpec = tween(FocusBottomShadow.FADE_MS),
        label = "playerLyricsTabFocusShadow",
    )
    val queueShadow = animateFloatAsState(
        targetValue = if (queueActive) 1f else 0f,
        animationSpec = tween(FocusBottomShadow.FADE_MS),
        label = "playerQueueTabFocusShadow",
    )
    val shadow = rememberFocusShadow(
        PlayerMetrics.PILL_TAB_WIDTH,
        PlayerMetrics.PILL_TAB_HEIGHT,
        PlayerMetrics.PILL_TAB_HEIGHT / 2f,
    )
    val outerShape = RoundedCornerShape((PlayerMetrics.PILL_HEIGHT / 2f).dp)
    val tabShape = RoundedCornerShape((PlayerMetrics.PILL_TAB_HEIGHT / 2f).dp)
    Box(
        modifier
            .size(PlayerMetrics.PILL_WIDTH.dp, PlayerMetrics.PILL_HEIGHT.dp)
            // 不加 clip：tab 的投影要能溢出外胶囊；tab 自己会裁剪内容，外胶囊只画圆角底。
            .background(Color.White.copy(alpha = 0.08f), outerShape),
    ) {
        // 左：歌词开关 tab。
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = PlayerMetrics.PILL_INSET.dp)
                .size(PlayerMetrics.PILL_TAB_WIDTH.dp, PlayerMetrics.PILL_TAB_HEIGHT.dp)
                .focusBottomShadow(
                    progress = {
                        if (previewFocused == PlayerControlPreviewFocus.Lyrics) 1f else lyricsShadow.value
                    },
                    shadow = shadow,
                )
                .clip(tabShape)
                .background(
                    when {
                        lyricsActive -> FocusContainerColor
                        queuePage -> Color.Transparent
                        showLyrics -> Color.White.copy(alpha = 0.31f)
                        else -> Color.Transparent
                    }
                )
                .focusProperties {
                    up = upFocus
                    down = FocusRequester.Cancel
                    // 播放页：歌词 ← → 简介；队列页不显示简介，保持 Cancel。
                    left = if (queuePage) FocusRequester.Cancel else introFocus
                    right = if (queuePage) FocusRequester.Cancel else queueFocus
                    // 队列页里歌词 tab 灰显、不可聚焦。
                    canFocus = !queuePage
                }
                .focusRequester(lyricsFocus)
                .onFocusChanged {
                    lyricsFocused = it.isFocused
                    if (it.isFocused) onInteraction()
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !queuePage,
                ) {
                    onInteraction()
                    onToggleLyrics()
                }
                .semantics {
                    contentDescription = if (showLyrics) "隐藏歌词" else "显示歌词"
                    selected = showLyrics
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.player_lyrics),
                contentDescription = null,
                tint = when {
                    lyricsActive -> FocusContentColor
                    queuePage -> PlayerColors.Text.copy(alpha = 0.30f)
                    else -> PlayerColors.Text
                },
                modifier = Modifier.size(28.dp),
            )
        }
        // 右：播放队列 tab（动作焦点；聚焦时整块变白、图标反色）。
        // 队列页里它是当前页：未聚焦也保持 31% 白泡泡；播放页里只有聚焦时才亮。
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = (PlayerMetrics.PILL_WIDTH - PlayerMetrics.PILL_INSET - PlayerMetrics.PILL_TAB_WIDTH).dp)
                .size(PlayerMetrics.PILL_TAB_WIDTH.dp, PlayerMetrics.PILL_TAB_HEIGHT.dp)
                .focusBottomShadow(
                    progress = {
                        if (previewFocused == PlayerControlPreviewFocus.Queue) 1f else queueShadow.value
                    },
                    shadow = shadow,
                )
                .clip(tabShape)
                .background(
                    when {
                        queueActive -> FocusContainerColor
                        queuePage -> Color.White.copy(alpha = 0.31f)
                        else -> Color.Transparent
                    }
                )
                .focusProperties {
                    up = if (queuePage) queueUpFocus else upFocus
                    down = FocusRequester.Cancel
                    left = if (queuePage) FocusRequester.Cancel else lyricsFocus
                    right = FocusRequester.Cancel
                }
                .focusRequester(queueFocus)
                .onFocusChanged {
                    queueFocused = it.isFocused
                    if (it.isFocused) onInteraction()
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    onInteraction()
                    onOpenQueue()
                }
                .semantics {
                    contentDescription = "播放队列，共 $queueCount 首"
                    selected = queuePage
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.player_queue),
                contentDescription = null,
                tint = if (queueActive) FocusContentColor else PlayerColors.Text,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

/** 圆钮行里「最后获焦」的一颗；队列按钮 ↑ 回到它（首次进入队列页是随机播放）。 */
private enum class QueueCircle { Shuffle, RepeatAll, RepeatOne, Favorite, Gain }

/** 增益级别的展示文案：0 级 = 关闭，其余为「+N dB」。 */
fun audioGainLabel(level: Int): String =
    if (level <= 0) "关闭" else "+$level dB"

/**
 * 音频增益竖胶囊。
 *
 * 焦点节点固定为槽 70×234（x=1770..1840 / y=633..867，始终是同一个节点，展开/收起不换节点、
 * 不丢焦点）；可视胶囊在槽内底部对齐，高度在 70（圆钮）↔ 234（长胶囊）之间动画。
 *
 * - 展开：整个胶囊都是填充范围，填充高度 = 234 × level/20，自下而上、胶囊圆角裁切，20 档连续步进；
 *   填充色 #F5F2EC，图标盖在填充之上。顶部 70×70 圆始终是「白 8% + 黑 2%→10% 纵向渐变」的
 *   半透明层，聚焦也不换纯白底；0 档用 Canvas 喇叭（PlayerColors.Text@0.92），>0 档用
 *   player_gain 蒙版 tint GainRed（#FC3049）。
 * - 收起：还原三圆样式——未聚焦 0 档白 8% 圆底 + 浅色喇叭；未聚焦 >0 白 16% 选中底 + 红图标；
 *   聚焦 #F5F2EC 圆底 + 深色喇叭（0 档）/ 红图标（>0）。
 * - 展开时方向键在本节点被吞掉：↑ = +1、↓ = −1（并续期控制栏），←/→ 只续期并吞掉；长按重复同样
 *   逐次生效；焦点不离开节点。OK/Enter 不在这里处理，继续落到 clickable；Back 交 PlayerScreen 根节点。
 * - 展开/收起由同一个 expandProgress 驱动：胶囊高度、顶部圆暗化、收起态底色叠加、填充高度与
 *   0 档图标颜色一起过渡；填充在展开过程中从 0 长到 234 × level/20。
 * - 聚焦时可视胶囊下方带柔和底部投影（2026-12-31）；收起 / 展开都跟随可视胶囊高度。
 */
@Composable
private fun GainCapsuleButton(
    gainLevel: Int,
    expanded: Boolean,
    focusRequester: FocusRequester,
    previewFocused: Boolean = false,
    upFocus: FocusRequester,
    downFocus: FocusRequester,
    leftFocus: FocusRequester,
    description: String,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    onStep: (Int) -> Unit,
    onInteraction: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val active = focused || previewFocused
    val shadowProgress = animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(FocusBottomShadow.FADE_MS),
        label = "gainFocusShadow",
    )
    val shadow = rememberFocusShadow(
        PlayerMetrics.GAIN_CAPSULE_WIDTH,
        PlayerMetrics.GAIN_CAPSULE_HEIGHT,
        PlayerMetrics.GAIN_CAPSULE_RADIUS,
    )
    // 长按方向键会连续触发；回调用 rememberUpdatedState 取最新值，避免持有一帧前的回调。
    val latestOnInteraction = rememberUpdatedState(onInteraction)
    val latestOnStep = rememberUpdatedState(onStep)
    val latestOnClick = rememberUpdatedState(onClick)
    val latestOnFocus = rememberUpdatedState(onFocus)

    // 目标电视 animator_duration_scale = 0.5×：nominal 400ms → 体感约 200ms；填充 nominal 200ms → 约 100ms。
    val expandProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = PlayerMetrics.GAIN_EXPAND_MS, easing = FastOutSlowInEasing),
        label = "gainExpand",
    )
    val animatedFillHeight by animateFloatAsState(
        targetValue = gainFillHeightPx(gainLevel),
        animationSpec = tween(durationMillis = PlayerMetrics.GAIN_FILL_MS, easing = FastOutSlowInEasing),
        label = "gainFillHeight",
    )

    // 可视胶囊高度：70（圆钮）→ 234（长胶囊）。
    val capsuleHeight = PlayerMetrics.GAIN_TOP_CIRCLE +
        (PlayerMetrics.GAIN_CAPSULE_HEIGHT - PlayerMetrics.GAIN_TOP_CIRCLE) * expandProgress

    // 收起态圆底：聚焦纯白 / 选中白 16% / 默认白 8%；展开态轨道统一白 8%，中间随展开进度过渡。
    val collapsedTrack = when {
        active -> FocusContainerColor
        gainLevel > 0 -> Color.White.copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.08f)
    }
    val expandedTrack = Color.White.copy(alpha = 0.08f)
    val trackColor = lerp(collapsedTrack, expandedTrack, expandProgress)

    // 图标颜色：>0 固定红色；0 档在收起态（聚焦深色 / 未聚焦浅色）与展开态浅色之间随进度过渡。
    val collapsedIconColor = when {
        gainLevel > 0 -> PlayerColors.GainRed
        active -> FocusContentColor
        else -> PlayerColors.Text.copy(alpha = 0.92f)
    }
    val expandedIconColor =
        if (gainLevel > 0) PlayerColors.GainRed else PlayerColors.Text.copy(alpha = 0.92f)
    val iconColor = lerp(collapsedIconColor, expandedIconColor, expandProgress)
    val icon = if (gainLevel > 0) {
        PlayerCircleIconSpec.Asset(R.drawable.player_gain)
    } else {
        PlayerCircleIconSpec.Speaker
    }

    Box(
        Modifier
            .size(PlayerMetrics.GAIN_CAPSULE_WIDTH.dp, PlayerMetrics.GAIN_CAPSULE_HEIGHT.dp)
            .focusProperties {
                up = upFocus
                down = downFocus
                left = leftFocus
                right = FocusRequester.Cancel
            }
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) latestOnFocus.value()
            }
            .onPreviewKeyEvent { event ->
                if (!expanded) return@onPreviewKeyEvent false
                val isDirection = event.key == Key.DirectionUp ||
                    event.key == Key.DirectionDown ||
                    event.key == Key.DirectionLeft ||
                    event.key == Key.DirectionRight
                if (!isDirection) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        // 竖向胶囊：↑ 加、↓ 减（长按重复即逐级）。
                        Key.DirectionUp -> latestOnStep.value(1)
                        Key.DirectionDown -> latestOnStep.value(-1)
                        // ←/→ 只续期控制栏，不调级。
                        else -> Unit
                    }
                    latestOnInteraction.value()
                }
                // 展开时吞掉四个方向键（含长按重复与 KeyUp）：焦点留在增益节点；
                // OK/Enter 不在此处理（落 clickable），Back 交给 PlayerScreen 根节点。
                true
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                latestOnInteraction.value()
                latestOnClick.value()
            }
            .semantics {
                contentDescription = description
                this.selected = gainLevel > 0
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        // 可视胶囊：底部对齐、圆角 35、高度随展开动画；整个胶囊都是填充范围。
        Box(
            Modifier
                .width(PlayerMetrics.GAIN_CAPSULE_WIDTH.dp)
                .height(capsuleHeight.dp)
                .focusBottomShadowTall(
                    progress = { if (previewFocused) 1f else shadowProgress.value },
                    shadow = shadow,
                    shadowCapsuleHeight = PlayerMetrics.GAIN_CAPSULE_HEIGHT,
                )
                .clip(RoundedCornerShape(PlayerMetrics.GAIN_CAPSULE_RADIUS.dp))
                .background(trackColor),
        ) {
            // 填充：234 × level/20，自下而上；乘以展开进度，让收起/展开时填充与胶囊一起过渡。
            val fillHeight = animatedFillHeight * expandProgress
            if (fillHeight > 0f) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(fillHeight.dp)
                        .background(FocusContainerColor), // #F5F2EC
                )
            }
            // 顶部 70×70 圆：展开态始终是「白 8% 底 + 黑 2%→10% 纵向渐变」的半透明层，聚焦也不变白；
            // 收起时渐变随展开进度淡出。
            if (expandProgress > 0f) {
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .size(PlayerMetrics.GAIN_TOP_CIRCLE.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(
                                    alpha = PlayerMetrics.GAIN_TOP_SHADE_TOP * expandProgress,
                                ),
                                1f to Color.Black.copy(
                                    alpha = PlayerMetrics.GAIN_TOP_SHADE_BOTTOM * expandProgress,
                                ),
                            ),
                        ),
                )
            }
            // 图标盖在填充之上；0 档 Canvas 喇叭，>0 档 player_gain 蒙版（tint GainRed）。
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .size(PlayerMetrics.GAIN_TOP_CIRCLE.dp),
                contentAlignment = Alignment.Center,
            ) {
                PlayerCircleIcon(icon, iconColor, 34.dp)
            }
        }
    }
}

private sealed interface PlayerCircleIconSpec {
    data class Asset(val res: Int) : PlayerCircleIconSpec
    data object Speaker : PlayerCircleIconSpec
}

@Composable
private fun PlayerCircleIconButton(
    icon: PlayerCircleIconSpec,
    iconSize: Dp,
    description: String,
    focusRequester: FocusRequester,
    upFocus: FocusRequester,
    downFocus: FocusRequester,
    modifier: Modifier = Modifier,
    leftFocus: FocusRequester? = null,
    rightFocus: FocusRequester? = null,
    selected: Boolean = false,
    /** 选中（未聚焦）时的圆底白色浓度；翻译开关 0.31 与歌词开关一致，其余圆钮默认 0.16。 */
    selectedAlpha: Float = 0.16f,
    /** 未聚焦时的图标颜色；翻译开关用与歌词开关一致的纯白，其余默认 0.92 白。 */
    unfocusedContentColor: Color = PlayerColors.Text.copy(alpha = 0.92f),
    onFocus: () -> Unit,
    onClick: () -> Unit,
    previewFocused: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    val active = focused || previewFocused
    // 聚焦白底是瞬切（既有行为）；阴影用 120ms 淡入淡出，只在绘制阶段读，不触发重组。
    val shadowProgress = animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(FocusBottomShadow.FADE_MS),
        label = "playerCircleFocusShadow",
    )
    val shadow = rememberFocusShadow(
        PlayerMetrics.BUTTON_SIZE,
        PlayerMetrics.BUTTON_SIZE,
        PlayerMetrics.BUTTON_SIZE / 2f,
    )
    val containerColor = when {
        active -> FocusContainerColor
        selected -> Color.White.copy(alpha = selectedAlpha)
        else -> Color.White.copy(alpha = 0.08f)
    }
    val contentColor = if (active) FocusContentColor else unfocusedContentColor
    Box(
        modifier
            .size(PlayerMetrics.BUTTON_SIZE.dp)
            .focusBottomShadow(
                progress = { if (previewFocused) 1f else shadowProgress.value },
                shadow = shadow,
            )
            .clip(CircleShape)
            .background(containerColor)
            .focusProperties {
                up = upFocus
                down = downFocus
                left = leftFocus ?: FocusRequester.Cancel
                right = rightFocus ?: FocusRequester.Cancel
            }
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        PlayerCircleIcon(icon, contentColor, iconSize)
    }
}

/** 新素材图标按 1080p 实际尺寸预烘焙的 alpha 蒙版 1:1 绘制；音频增益 0 档沿用 Canvas 喇叭，>0 档用 player_gain。 */
@Composable
private fun PlayerCircleIcon(icon: PlayerCircleIconSpec, color: Color, iconSize: Dp) {
    when (icon) {
        is PlayerCircleIconSpec.Asset -> Icon(
            painter = painterResource(icon.res),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(iconSize),
        )

        PlayerCircleIconSpec.Speaker -> Canvas(Modifier.size(iconSize)) {
            val stroke = 2.8.dp.toPx()
            val body = Path().apply {
                moveTo(size.width * 0.09f, size.height * 0.38f)
                lineTo(size.width * 0.26f, size.height * 0.38f)
                lineTo(size.width * 0.48f, size.height * 0.15f)
                lineTo(size.width * 0.48f, size.height * 0.85f)
                lineTo(size.width * 0.26f, size.height * 0.62f)
                lineTo(size.width * 0.09f, size.height * 0.62f)
                close()
            }
            drawPath(body, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val waveCenterX = size.width * 0.48f
            val waveCenterY = size.height * 0.50f
            listOf(0.24f, 0.42f).forEach { fraction ->
                val radius = size.width * fraction
                drawArc(
                    color = color,
                    startAngle = -46f,
                    sweepAngle = 92f,
                    useCenter = false,
                    topLeft = Offset(waveCenterX - radius, waveCenterY - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}
