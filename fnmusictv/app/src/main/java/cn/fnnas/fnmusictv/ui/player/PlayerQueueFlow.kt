package cn.fnnas.fnmusictv.ui.player

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.PlayingWaveform
import cn.fnnas.fnmusictv.ui.components.StretchedText
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * 播放队列的封面流（回声台版式）。
 *
 * 进场不是淡入，而是「当前曲封面从播放页原位平移到屏幕中央」：
 *  - 0–520ms：只有当前曲封面在动，其余封面与文字都不可见；
 *  - 520–820ms：其余封面渐显；
 *  - 820–1040ms：其余歌曲的标题/歌手才渐显。
 *
 * 三个进度都以取值函数传入，并且只在 `offset {}` / `graphicsLayer {}` 里读取，
 * 所以动画期间不会触发每帧重组。
 *
 * 所有封面基准等大（与播放页左列封面一致，[PlayerMetrics.COVER_SIZE] = 540px）；
 * 正在浏览（聚焦）的那张按 [PlayerMetrics.FLOW_FOCUS_SCALE] = 1.09× 放大，其余保持 1.0×。
 * 只放大封面，歌名 / 歌手 / 专辑行文字不缩放，但整体下移 (scale - 1) × 封面边长 / 2，
 * 让文字与放大后封面底边仍保持 [PlayerMetrics.FLOW_LABEL_GAP]；动画与资料库卡片一致：
 * spring(dampingRatio = 0.75f, stiffness = 700f)。「当前曲」仍只由文案颜色与播放页焦点位置区分。
 * 进场 / 退场飞行期间，聚焦封面的视觉缩放随封面流进度收放，起止保持 540×540，
 * 与播放页左列封面无缝交接。
 */
@Composable
fun PlayerCoverFlow(
    queue: List<Track>,
    browseIndex: Int,
    currentIndex: Int,
    isPlaying: Boolean,
    queueTitle: String?,
    slideOrigin: androidx.compose.ui.geometry.Offset?,
    enterProgress: () -> Float,
    otherCoversProgress: () -> Float,
    otherCoversSettled: Boolean,
    labelProgress: () -> Float,
    labelSettled: Boolean,
    focusRequester: FocusRequester,
    /**
     * 浏览时是否把焦点拉回封面行。
     * 关闭播放列表（coverFlowVisible=false）时列表还在退场动画里，不能再把焦点抢回去，
     * 否则会盖掉「返回后焦点落回队列按钮」。
     */
    requestFocusOnBrowse: Boolean = true,
    /** true = 本次浏览序号变化来自返回键归位：瞬时居中，不做滚动动画（动画会吞方向键）。 */
    snapScroll: Boolean,
    onMove: (Int) -> Unit,
    onConfirm: () -> Unit,
    /** 返回键：必须在这里显式接收。焦点在这一行时，BACK 不会冒泡到外层 BackHandler。 */
    onBack: () -> Unit,
    /** 歌手行颜色：与播放页左列歌手一致（由底色提亮得到），退场交叉淡化时不会跳色。 */
    artistColor: Color = PlayerColors.Muted,
    modifier: Modifier = Modifier,
    /** 仅测试用：注入外部 [LazyListState] 以逐帧检查滚动轨迹。 */
    testListState: LazyListState? = null,
) {
    if (queue.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        // 与播放页左列封面同尺寸（Xbox 实测 540px），保证「大小不变」。
        // 中心仍落在 (屏宽/2, 0.414×屏高)：套用播放页封面的边长后，目标中心与旧版一致。
        val coverSize = PlayerMetrics.COVER_SIZE.dp
        val coverTop = PlayerMetrics.FLOW_TOP.dp
        val coverSizePx = with(density) { coverSize.toPx() }
        // 与下方条目 layout 使用同一套取整：非聚焦槽宽 = coverSizePx、聚焦槽宽 = coverSizePx + focusExtraPx、
        // 槽间距 = FLOW_GAP。焦点切换前重设滚动锚点时会用到这些几何量。
        val coverSlotPx = coverSizePx.roundToInt()
        val flowGapPx = with(density) { PlayerMetrics.FLOW_GAP.dp.toPx() }
        val focusExtraPx: Float =
            (((PlayerMetrics.FLOW_FOCUS_SCALE - 1f) * coverSizePx / 2f).roundToInt() * 2).toFloat()
        val queuePitchPx = coverSlotPx + flowGapPx
        // 聚焦封面围绕中心放大，顶部会高出布局顶 (scale - 1) × coverSize / 2 ≈ 24px。
        // 给 LazyRow 留出裁剪余量（spring 会轻微回弹，再留 1px），避免聚焦封面顶部被裁。
        val clipExtra = (ceil((PlayerMetrics.FLOW_FOCUS_SCALE - 1f) * PlayerMetrics.COVER_SIZE / 2f) + 1f).dp
        // 聚焦项的布局槽会随封面一起加宽，首末留白按最大槽宽计算；这样首帧和居中定位都不偏移。
        val sidePadding = ((maxWidth - coverSize * PlayerMetrics.FLOW_FOCUS_SCALE) / 2f).coerceAtLeast(0.dp)

        val targetCenter = with(density) {
            androidx.compose.ui.geometry.Offset(
                maxWidth.toPx() / 2f,
                (coverTop + coverSize / 2f).toPx(),
            )
        }
        val startCenter = slideOrigin ?: targetCenter
        val slideDx = startCenter.x - targetCenter.x
        val slideDy = startCenter.y - targetCenter.y

        // 首帧就定位到浏览项，避免先画「第 0 项居中」再跳过去的一帧闪烁。
        val rememberedListState = rememberLazyListState(
            initialFirstVisibleItemIndex = browseIndex.coerceIn(0, (queue.size - 1).coerceAtLeast(0)),
        )
        val listState = testListState ?: rememberedListState
        var listInitialized by remember { mutableStateOf(false) }
        // 记录上一次完成布局的焦点下标。焦点切换时，LazyList 会用旧的滚动锚点（通常是旧焦点）重新测量；
        // 当新焦点在旧焦点左侧时，新聚焦槽变宽 48px 会把旧焦点往右推，列表为保持旧焦点不动会自动
        // scroll +48，把新目标连同画面整体向左推 24px——这就是「向左翻先反向再回来」的回弹。
        // 在重组应用后、布局测量前，把锚点改到新目标并保持物理 scroll 不变（详见
        // [reanchorBeforeFocusChange]），新旧焦点只会朝行进方向移动，即可消除这次反向补偿。
        val lastFocusedRef = remember { mutableStateOf(browseIndex) }
        // 预锚定时如果旧动画仍在跑，LazyList 会额外起一个中断协程；新动画要等它收尾后再开始，
        // 否则可能被它取消后停在原地。慢速单步（未滚动）不需要等，避免白白多延迟一帧。
        val waitForScrollCancelRef = remember { mutableStateOf(false) }
        SideEffect {
            val old = lastFocusedRef.value
            if (old != browseIndex) {
                val wasScrolling = listState.isScrollInProgress
                // 返回键归位走瞬时居中，不要插入预锚定帧。
                val didReanchor = !snapScroll && reanchorBeforeFocusChange(
                        state = listState,
                        oldFocus = old,
                        newFocus = browseIndex,
                        itemCount = queue.size,
                        pitchPx = queuePitchPx,
                        focusExtraPx = focusExtraPx,
                    )
                // 只有本次确实重锚、且当时旧动画还在跑，才需要等取消协程收尾；
                // 右切 / 慢速单步 / 无重锚的左跳保持原来的起滚时机。
                waitForScrollCancelRef.value = didReanchor && wasScrolling
                lastFocusedRef.value = browseIndex
            }
        }
        // 记住上一次的浏览序号：只有「用户主动左右翻」才用动画滚动；
        // 由返回键触发的「滑回当前曲」用瞬时定位——动画滚动期间会吞掉方向键，
        // 会让用户觉得第一下返回之后列表就不能再左右翻了。
        LaunchedEffect(browseIndex, queue.size) {
            if (queue.isEmpty()) return@LaunchedEffect
            val target = browseIndex.coerceIn(queue.indices)
            if (waitForScrollCancelRef.value) {
                // 等预锚定触发的取消协程 / 旧动画收尾，避免新动画被取消后「按住不动」。
                withFrameNanos { }
                while (listState.isScrollInProgress) {
                    withFrameNanos { }
                }
                waitForScrollCancelRef.value = false
            }
            // snapScroll 不进 key：它只是「这次变化要不要瞬时定位」的标志。
            if (!listInitialized || snapScroll) {
                // 首次打开 / 返回键归位：都直接**瞬时居中**，不做滚动动画。
                centerOnItemInstant(listState, target)
                listInitialized = true
            } else {
                // 用户左右翻：平滑滚动 + 精确居中。
                centerOnItem(listState, target)
            }
            // 滚动中可能被回收的 item 会带走焦点：滑完把焦点交回封面流这一行。
            // 但关闭播放列表时（退场动画中）不要抢焦点，交给播放页的队列按钮。
            if (requestFocusOnBrowse) {
                runCatching { focusRequester.requestFocus() }
            }
        }

        // 顶部：队列来源名（首页卡片 / 歌单名 / 专辑名）。
        // 来源没有固定名字（资料库歌曲 / 搜索结果 / 歌手页）时显示当前曲的专辑名，
        // 随切歌跟着变；专辑也拿不到才退回当前歌手。
        queueTopLabel(queueTitle, queue.getOrNull(currentIndex))
            .takeIf(String::isNotBlank)?.let { label ->
            StretchedText(
                label,
                color = artistColor,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontFamily = PlayerFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight(500),
                latinWeightOverride = FontWeight(500),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = (maxHeight * 0.0725f - 20.dp).coerceAtLeast(0.dp))
                    .fadeAlpha(layerNeeded = !otherCoversSettled, otherCoversProgress),
            )
        }

        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(coverSize + 144.dp + clipExtra)
                .offset {
                    val e = enterProgress()
                    // 进场 / 退场都走同一条位移曲线（同一个 Center）：
                    // 第二下返回时，当前封面沿原路飞回播放页左列原位——对称、不打折。
                    IntOffset((slideDx * (1f - e)).roundToInt(), (slideDy * (1f - e)).roundToInt())
                }
                .offset(y = coverTop - clipExtra)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionLeft -> {
                            onMove(-1)
                            true
                        }

                        Key.DirectionRight -> {
                            onMove(1)
                            true
                        }

                        Key.DirectionCenter, Key.Enter -> {
                            onConfirm()
                            true
                        }

                        Key.Back -> {
                            onBack()
                            true
                        }

                        else -> false
                    }
                }
                .focusable(),
            // 整体上移 clipExtra 后，用顶部 contentPadding 把内容推回原位：
            // 非聚焦封面的纵向位置不变，只是 LazyRow 的裁剪上沿多出一段余量。
            contentPadding = PaddingValues(start = sidePadding, end = sidePadding, top = clipExtra),
            horizontalArrangement = Arrangement.spacedBy(PlayerMetrics.FLOW_GAP.dp),
        ) {
            itemsIndexed(
                items = queue,
                key = { index, track -> "$index:${track.guid}" },
            ) { index, track ->
                val coverShape = RoundedCornerShape(PlayerMetrics.COVER_RADIUS.dp)
                val labelAlphaModifier = if (index == currentIndex || labelSettled) {
                    Modifier
                } else {
                    Modifier.fadeAlpha(layerNeeded = true, labelProgress)
                }
                // 唯一焦点 = 居中的浏览项；它与正在播放曲（currentIndex）可以不同。
                val focused = index == browseIndex
                // 只放大封面（资料库卡片同一套 spring）。
                val coverScale = animateFloatAsState(
                    targetValue = if (focused) PlayerMetrics.FLOW_FOCUS_SCALE else 1f,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 700f),
                    label = "queueCoverScale",
                )
                // 进场 / 退场时让视觉缩放跟随封面流进度一起收放：
                // 飞行起止仍是 540×540，与播放页左列封面无缝交接，不改变现有飞回 / 进场动画的路径与时长。
                // 布局槽按最终焦点态预留（见下方 layout）；封面视觉缩放仍走 spring。
                val visualScale = {
                    1f + (coverScale.value - 1f) * enterProgress()
                }
                // 聚焦的歌名变白；未聚焦歌名与歌手行同灰（用户确认），120ms 跟随焦点过渡。
                val titleColor by animateColorAsState(
                    targetValue = if (focused) PlayerColors.Text else artistColor,
                    animationSpec = tween(120),
                    label = "queueTitleColor",
                )
                val secondaryLine = queueSecondaryLine(track, focused)
                Column(
                    Modifier
                        // 布局槽宽度 = 封面边长 × 最终焦点缩放，封面在槽内居中：
                        // 放大后与两侧相邻封面的间距仍然恰好是 FLOW_GAP，不会压住 / 重叠相邻封面。
                        // 槽宽只按 focused 的最终态定值，不读取动画值；因此滚动目标不会边滚边变。
                        .layout { measurable, constraints ->
                            val width = coverSizePx.roundToInt()
                            // 槽宽按最终焦点态直接到位（视觉缩放仍走 spring）：
                            // 若槽宽跟着 spring 一起变，animateScrollToItem 会按旧槽宽算目标距离，
                            // 到位后再 snap 到新槽宽对应的位置，观感就是先冲过头再弹回来。
                            val slotScale = if (focused) PlayerMetrics.FLOW_FOCUS_SCALE else 1f
                            val extra = ((slotScale - 1f) * coverSizePx / 2f).roundToInt()
                            val placeable = measurable.measure(
                                constraints.copy(minWidth = width, maxWidth = width),
                            )
                            layout(width + extra * 2, placeable.height) {
                                placeable.placeRelative(extra, 0)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .graphicsLayer {
                                scaleX = visualScale()
                                scaleY = visualScale()
                            }
                            // 当前曲始终不透明，让「平移」而不是「淡入」被看见；
                            // 其余封面在第一段（平移）期间保持隐藏，第二段到位后再淡入。
                            .fadeAlpha(
                                layerNeeded = index != currentIndex && !otherCoversSettled,
                                otherCoversProgress,
                            ),
                    ) {
                        val url = FnHttp.coverUrl(track.coverId, 1000)
                        if (!url.isNullOrBlank()) {
                            Cover(url, Modifier.fillMaxSize().clip(coverShape), contentScale = ContentScale.Crop, targetPx = PlayerMetrics.COVER_TARGET_PX)
                        } else {
                            PlayerArtworkPlaceholder(
                                track.title.take(1).ifBlank { "音" },
                                PlayerColors.Surface,
                                Modifier.fillMaxSize(),
                                coverShape,
                            )
                        }
                    }
                    // 文字不缩放：整体下移 (scale - 1) × 封面边长 / 2，与放大后封面底边保持原有间距。
                    // offset 在布局阶段读取 scale，动画期间不触发重组。
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .offset {
                                IntOffset(
                                    0,
                                    ((visualScale() - 1f) * coverSizePx / 2f).roundToInt(),
                                )
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(PlayerMetrics.FLOW_LABEL_GAP.dp))
                        // 字号/行高/字重与播放页左列逐项一致：退场时两套文案会交叉淡化。
                        // 正在播放的卡（无论是否聚焦）歌名前带波形，聚焦卡标题白、其余灰；
                        // 单行排不下时与播放页歌名同一套处理：贴左缘、右缘渐隐，不换行、不省略号。
                        QueueLabelLine(
                            text = track.title.ifBlank { "未知歌曲" },
                            color = titleColor,
                            fontSize = PlayerMetrics.TITLE_SIZE.sp,
                            lineHeight = PlayerMetrics.TITLE_LINE_HEIGHT.sp,
                            fontWeight = FontWeight.Bold,
                            leading = if (index == currentIndex) {
                                {
                                    PlayingWaveform(
                                        playing = isPlaying,
                                        color = titleColor,
                                        barCount = PlayerMetrics.TITLE_WAVE_COUNT,
                                        barWidth = PlayerMetrics.TITLE_WAVE_BAR.dp,
                                        barGap = PlayerMetrics.TITLE_WAVE_BAR_GAP.dp,
                                        minHeight = PlayerMetrics.TITLE_WAVE_MIN_HEIGHT.dp,
                                        maxHeight = PlayerMetrics.TITLE_WAVE_MAX_HEIGHT.dp,
                                        modifier = Modifier.padding(bottom = PlayerMetrics.TITLE_WAVE_BOTTOM_INSET.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth().then(labelAlphaModifier),
                        )
                        Spacer(Modifier.height(2.dp))
                        // 聚焦卡：歌手  —  专辑；未聚焦卡只保留歌手（与参考图一致）。
                        // 专辑出现 / 收起用 120ms 淡入淡出，不做硬切。
                        Crossfade(
                            targetState = secondaryLine,
                            animationSpec = tween(120),
                            label = "queueSecondaryLine",
                            modifier = Modifier.fillMaxWidth().then(labelAlphaModifier),
                        ) { line ->
                            QueueLabelLine(
                                text = line,
                                color = artistColor,
                                fontSize = PlayerMetrics.ARTIST_SIZE.sp,
                                lineHeight = PlayerMetrics.ARTIST_LINE_HEIGHT.sp,
                                fontWeight = FontWeight(500),
                                latinWeightOverride = FontWeight(500),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 封面流标签的歌手行：未聚焦只显示歌手，聚焦时加上「  —  专辑名」（破折号左右各两个空格，用户确认）。
 *
 * 专辑缺失 / 为空时回退为只显示歌手（不显示「未知专辑」）；歌名与专辑名相同也不去重。
 * 抽成纯函数便于单测拼接口径（多歌手沿用 [Track.artistLine] 的「、」分隔）。
 */
internal fun queueSecondaryLine(track: Track, focused: Boolean): String {
    val artist = track.artistLine.ifBlank { "未知演唱者" }
    if (!focused) return artist
    val album = track.album?.name?.trim().orEmpty()
    return if (album.isEmpty()) artist else "$artist  —  $album"
}

/**
 * 队列封面流顶部的文字。
 *
 * 优先级：来源固定名（首页卡片 / 专辑名 / 歌单名）→ 当前播放曲的专辑名 → 当前歌手名。
 * null/空白来源（资料库歌曲 / 搜索结果 / 歌手页）会走专辑名，因此切歌时跟着当前曲变。
 */
internal fun queueTopLabel(queueTitle: String?, current: Track?): String {
    queueTitle?.takeIf(String::isNotBlank)?.let { return it }
    current?.album?.name?.takeIf(String::isNotBlank)?.let { return it }
    return current?.artistLine.orEmpty()
}

/**
 * 封面流里的一行单行文字（可选前置波形）。
 *
 * 版式与播放页歌名行 [titleRowPlacement] 完全同一套几何：整组不超过卡片宽度时居中；
 * 超过时贴左缘、超出部分裁掉，并在右缘做 [PlayerMetrics.TITLE_FADE_WIDTH] 宽的渐隐
 * （与 [PlayerTitleRow] 相同的离屏 `DstIn` 遮罩）。只有真的溢出时才建离屏层，
 * 普通卡片不加额外图层，避免队列里多张卡同时多出离屏绘制。
 */
@Composable
private fun QueueLabelLine(
    text: String,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    latinWeightOverride: FontWeight? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    var overflow by remember { mutableStateOf(false) }
    val fade = PlayerMetrics.TITLE_FADE_WIDTH
    val fadeModifier = if (overflow) {
        Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                if (fade > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Black, Color.Transparent),
                            startX = size.width - fade,
                            endX = size.width,
                        ),
                        topLeft = Offset(size.width - fade, 0f),
                        size = Size(fade, size.height),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
    } else {
        Modifier
    }
    Box(
        modifier
            .fillMaxWidth()
            .clipToBounds()
            .then(fadeModifier),
    ) {
        Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(PlayerMetrics.TITLE_EQ_TITLE_GAP.dp))
                }
                StretchedText(
                    text,
                    color = color,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    fontWeight = fontWeight,
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                    latinWeightOverride = latinWeightOverride,
                )
            },
        ) { measurables, constraints ->
            val rowWidth = constraints.maxWidth
            var index = 0
            val lead = if (leading != null) measurables[index++].measure(Constraints()) else null
            val gap = if (leading != null) measurables[index++].measure(Constraints()).width else 0
            // 不限制宽度量出整行自然宽度，才能判断是否超出卡片。
            val label = measurables[index].measure(Constraints(maxWidth = Constraints.Infinity))
            val placement = titleRowPlacement(
                rowWidth = rowWidth,
                waveWidth = lead?.width ?: 0,
                gap = gap,
                titleWidth = label.width,
            )
            overflow = placement.overflow
            val rowHeight = maxOf(label.height, PlayerMetrics.TITLE_ROW_HEIGHT.roundToInt())
            val labelTop = (rowHeight - label.height) / 2
            layout(rowWidth, rowHeight) {
                val leadWidth = lead?.width ?: 0
                lead?.placeRelative(placement.startX, rowHeight - lead.height)
                label.placeRelative(placement.startX + leadWidth + gap, labelTop)
            }
        }
    }
}
/**
 * 焦点向左切换前，把 LazyList 的滚动锚点放到**新焦点**上并保持当前物理滚动位置不变。
 *
 * 背景：LazyRow 的每个条目槽宽随焦点变化（聚焦 588px、非聚焦 540px，差 48px）。Compose 在重新测量时
 * 会以 `firstVisibleItemIndex / firstVisibleItemScrollOffset` 所指的项为锚点。翻到左侧时，旧焦点（在
 * 新目标右边）正好是当时的锚点：新聚焦槽变宽 48px 会把旧焦点顶右，LazyList 为保持旧焦点位置不动会
 * 自动把 scroll 加 48，于是新目标与画面先整体向左退 24px（目标中心 -580 → -604），再被滚动动画拉回
 * 右侧中线——观感就是「向左翻先轻微回弹一下」；快速连按时每按一次都插入一次这种反向补偿，回弹更明显。
 *
 * 修法：在布局测量之前，把锚点改成新目标本身，并让布局后的物理 scroll 与当前完全相同。这样：
 *  - 新目标左缘不动（raw 不变），槽宽 540→588，中心向行进方向（右）移 24px；
 *  - 旧焦点失焦后槽宽 588→540，中心同样向右移 24px；
 *  - 其余可见封面（旧焦点两侧的外围项）位置完全不动。
 * 也就是整行没有任何一项向左退，随后滚动动画再把目标拉到中线。右侧翻页（新焦点在右）原来就不会反向
 * 补偿，这里保持原逻辑不动。
 *
 * 只在相邻翻页 / 少量连按时使用；返回键归位、换队列等整段跳转仍走原先的定位路径。
 */
internal fun reanchorBeforeFocusChange(
    state: androidx.compose.foundation.lazy.LazyListState,
    oldFocus: Int,
    newFocus: Int,
    itemCount: Int,
    pitchPx: Float,
    focusExtraPx: Float,
): Boolean {
    if (newFocus == oldFocus) return false
    // 只有焦点向左移时，旧焦点才会成为「挡在新目标右侧」的锚点并触发 +48 反向补偿。
    // 向右翻时锚点在新目标左侧，槽宽变化只让目标/旧焦点朝行进方向移动，保持原逻辑即可。
    if (newFocus > oldFocus) return false
    if (itemCount <= 0) return false
    if (state.layoutInfo.totalItemsCount == 0) return false
    // 整段跳转（返回键归位 / 换队列）不做预锚定，避免把锚点放到离视口很远的位置。
    // 6 足以覆盖同一帧内连续快速按键（通常 1～3 次），又不会让返回归位这类大跳变走这里。
    if (abs(newFocus - oldFocus) > 6) return false
    val anchorIndex = state.firstVisibleItemIndex
    val anchorOffset = state.firstVisibleItemScrollOffset
    // 当前布局下锚点项的内容起点（与 LazyListItemInfo.offset 同一套坐标系，不含 contentPadding）：
    // 只有位于旧焦点之后的项，才会因为旧聚焦槽多出来的 focusExtraPx 而右移。
    val scroll = pitchPx * anchorIndex +
        (if (anchorIndex > oldFocus) focusExtraPx else 0f) +
        anchorOffset
    // 物理 scroll 保持原值；锚点必须 <= 新目标，这样它前面没有聚焦槽，内容起点就是 pitch * newAnchor。
    // 优先让偏移非负，避免依赖负的 firstVisibleItemScrollOffset 语义。
    val clampedScroll = scroll.coerceIn(0f, pitchPx * (itemCount - 1).coerceAtLeast(0))
    val newAnchor = minOf(newFocus, (clampedScroll / pitchPx).toInt()).coerceAtLeast(0)
    state.requestScrollToItem(newAnchor, (clampedScroll - pitchPx * newAnchor).roundToInt())
    return true
}

/**
 * 瞬时把第 [target] 项定到**视口正中**（返回键归位用）。
 *
 * 不用 `scrollToItem(target, scrollOffset)` 的偏移语义（方向实测反直觉、且受 contentPadding 影响），
 * 改成「定位 → 读真实布局 → 一次性补偿差额」：
 * 这样无论 LazyRow 的视口起点是 0 还是 -sidePadding，都能算对。
 * 因为是瞬时滚动（scrollBy），不会像 animateScroll 那样吞掉方向键。
 */
private suspend fun centerOnItemInstant(
    state: androidx.compose.foundation.lazy.LazyListState,
    target: Int,
) {
    state.scrollToItem(target)
    withFrameNanos { }
    val info = state.layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == target }
    if (item != null) {
        val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
        val itemCenter = item.offset + item.size / 2f
        val delta = itemCenter - viewportCenter
        if (kotlin.math.abs(delta) > 1f) {
            // 与 animateScrollBy 同号：delta>0 表示项偏右，正 scrollBy 往前滚（内容左移）把项拉回中心。
            state.scrollBy(delta)
        }
    }
}

/**
 * 把第 [target] 项**像素级居中**（不是「可见」）。
 *
 * `animateScrollToItem(target)` 的终点由「目标项当前 offset + 最后 snapToItem(target, 0)」决定；
 * 槽宽已按最终焦点态固定（见条目布局），目标项 offset 不再随焦点缩放 spring 变化，
 * 因此它会直接滚到居中位置、末尾的 snap 是空操作。末尾再按真实布局补一次差额，
 * 只用于极少数边界情况（正常情况下差额为 0）。
 */
private suspend fun centerOnItem(state: androidx.compose.foundation.lazy.LazyListState, target: Int) {
    state.animateScrollToItem(target)
    // 等这一帧的布局信息就绪（可见项 + 各自 offset）。
    withFrameNanos { }
    val info = state.layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == target } ?: return
    val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    val itemCenter = item.offset + item.size / 2f
    val delta = itemCenter - viewportCenter
    if (kotlin.math.abs(delta) > 1f) {
        state.animateScrollBy(delta)
    }
}

/**
 * alpha 的「取值函数」版本：alpha 在绘制相读取，动画期间不触发重组；
 * [layerNeeded] 为 false 时返回裸 Modifier，稳态下不会给每个封面/文案挂离屏图层。
 */
private fun Modifier.fadeAlpha(layerNeeded: Boolean, value: () -> Float): Modifier =
    if (layerNeeded) graphicsLayer { alpha = value() } else this
