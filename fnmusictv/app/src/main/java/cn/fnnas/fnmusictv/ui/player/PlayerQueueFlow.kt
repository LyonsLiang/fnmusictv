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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.PlayingWaveform
import cn.fnnas.fnmusictv.ui.components.StretchedText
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
 *
 * 几何模型（2026-12-26，解决慢动作下焦点切换时的封面轻微重叠 / 首帧跳变）：
 *  - 所有条目槽宽固定为 [PlayerMetrics.COVER_SIZE]（540），间距固定 [PlayerMetrics.FLOW_GAP]（16），
 *    因此 LazyRow 的滚动锚点、目标 offset 与 `animateScrollToItem` 的终点都不再随焦点变化；
 *  - 聚焦封面的视觉放大（540→588.6）会超出槽宽 24.3px/侧；为了让视觉间距始终是 16，
 *    槽本身按焦点位置整体平移：聚焦项 0、左侧项 -24、右侧项 +24（用与缩放相同的 spring 过渡）。
 *    这样焦点切换那一帧不再改布局宽度，旧聚焦封面缩小与平移同步进行，不会先盖到相邻封面，
 *    也不会出现之前「槽宽先到位、视觉缩放后到位」造成的 8px 重叠。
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
    /** 封面行按 ↓ 的去向：队列页里指向随机播放圆钮；[FocusRequester.Cancel]（默认）表示无动作。 */
    downFocus: FocusRequester = FocusRequester.Cancel,
    /**
     * 浏览时是否把焦点拉回封面行。
     * 关闭播放列表（coverFlowVisible=false）时列表还在退场动画里，不能再把焦点抢回去，
     * 否则会盖掉「返回后焦点落回队列按钮」；队列页控制栏显示时焦点可能在圆钮 / 队列按钮上，同样不能抢。
     */
    requestFocusOnBrowse: Boolean = true,
    /**
     * 封面行焦点变化回调（44.66）：PlayerScreen 用它判断「返回键此刻落在封面卡片还是控制栏」——
     * 落在卡片 → 直接退出队列页；落在控制栏 → 先收起控制栏。进入队列页 / 收起控制栏回卡片时也会触发。
     */
    onFocusChanged: (Boolean) -> Unit = {},
    /** true = 本次浏览序号变化需要瞬时居中（模式重排 / 预览），不做滚动动画。 */
    snapScroll: Boolean,
    onMove: (Int) -> Unit,
    onConfirm: () -> Unit,
    /**
     * 返回键回调（焦点在封面行时由此显式接收）。
     * 2026-12-30 起队列页的返回由 PlayerScreen 根节点预览统一分层处理；44.66 起卡片上返回直接回播放页，
     * 此回调保留作兜底。
     */
    onBack: () -> Unit,
    /** 歌手行颜色：与播放页左列歌手一致（由底色提亮得到），退场交叉淡化时不会跳色。 */
    artistColor: Color = PlayerColors.Muted,
    modifier: Modifier = Modifier,
    /** 仅测试用：注入外部 [LazyListState] 以逐帧检查滚动轨迹。 */
    testListState: LazyListState? = null,
) {
    if (queue.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxSize()) {
        // 滚动 / 定位是异步的：完成时按「此刻」是否仍该把焦点交回封面行判断，
        // 避免期间按 ↓ 进控制栏后，旧 requestFocusOnBrowse=true 又把焦点抢回封面行。
        val latestRequestFocusOnBrowse by rememberUpdatedState(requestFocusOnBrowse)
        val density = LocalDensity.current
        // 与播放页左列封面同尺寸（Xbox 实测 540px），保证「大小不变」。
        // 中心仍落在 (屏宽/2, 0.414×屏高)：套用播放页封面的边长后，目标中心与旧版一致。
        val coverSize = PlayerMetrics.COVER_SIZE.dp
        val coverTop = PlayerMetrics.FLOW_TOP.dp
        val coverSizePx = with(density) { coverSize.toPx() }
        // 聚焦封面每侧溢出槽宽的量：与旧实现的「聚焦槽多 48px（每侧 24）」取整口径一致。
        // 这个值同时是左右非聚焦封面让开的距离：视觉间距 = FLOW_GAP（16）不变。
        val focusExtraPx: Float =
            ((PlayerMetrics.FLOW_FOCUS_SCALE - 1f) * coverSizePx / 2f).roundToInt().toFloat()
        // 聚焦封面围绕中心放大，顶部会高出布局顶 (scale - 1) × coverSize / 2 ≈ 24px。
        // 给 LazyRow 留出裁剪余量（spring 会轻微回弹，再留 1px），避免聚焦封面顶部被裁。
        val clipExtra = (ceil((PlayerMetrics.FLOW_FOCUS_SCALE - 1f) * PlayerMetrics.COVER_SIZE / 2f) + 1f).dp
        // 所有槽宽固定 540：首末留白按槽宽计算，`animateScrollToItem(target)` 滚到项起点时
        // 槽中心正好落在屏幕中线（聚焦封面的 24.3px 溢出两侧对称，视觉中心仍是中线）。
        val sidePadding = ((maxWidth - coverSize) / 2f).coerceAtLeast(0.dp)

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
        // 焦点位置（连续浮点）：平移与绘制缩放都由它派生，而不是两个独立的 spring。
        // 两个独立 spring 在快速连按 / 反向时进度会失步：旧聚焦封面可能还没缩回去，
        // 新聚焦/被越过的封面就已经靠过来，导致过渡帧重叠。单一进度下对任意 i：
        //   平移 = 24 * clamp(i - f, -1, 1)
        //   缩放 = 1 + 0.09 * clamp(1 - |i - f|, 0, 1)
        // 相邻两项的间隙恒为约 15.7px（540*1.09 比 588 多 0.6px），任意时刻都不会互相压住。
        val focusPosition = remember { Animatable(browseIndex.toFloat()) }
        LaunchedEffect(browseIndex, snapScroll) {
            val target = browseIndex.toFloat()
            if (snapScroll) {
                focusPosition.snapTo(target)
            } else {
                focusPosition.animateTo(
                    targetValue = target,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 700f),
                )
            }
        }
        // 记住上一次的浏览序号：只有「用户主动左右翻」才用动画滚动；
        // 由返回键触发的「滑回当前曲」用瞬时定位——动画滚动期间会吞掉方向键，
        // 会让用户觉得第一下返回之后列表就不能再左右翻了。
        // 队列顺序变化（播放模式切换：随机重排 / 恢复原顺序）也要重新定位到当前浏览项。
        LaunchedEffect(browseIndex, queue.map { it.guid }) {
            if (queue.isEmpty()) return@LaunchedEffect
            val target = browseIndex.coerceIn(queue.indices)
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
            // 但关闭播放列表时（退场动画中）不要抢焦点，交给返回目标（队列按钮 / 播放页根节点）；
            // 队列页控制栏显示时焦点可能在圆钮 / 队列按钮上，也不能抢。
            if (latestRequestFocusOnBrowse) {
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
                // 封面层 ↑ 无动作（2026-12-30：不要从封面流跳到根节点 / 控制栏）。
                // ↓ 由 downFocus 指定：队列页里落随机播放圆钮（控制栏隐藏时由 PlayerScreen 根节点先消费、先唤出控制栏）。
                .focusProperties {
                    up = FocusRequester.Cancel
                    down = downFocus
                }
                .testTag("playerCoverRow")
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionLeft -> {
                            prefetchQueueCoversAhead(queue, (browseIndex - 1).coerceIn(queue.indices), -1)
                            onMove(-1)
                            true
                        }

                        Key.DirectionRight -> {
                            prefetchQueueCoversAhead(queue, (browseIndex + 1).coerceIn(queue.indices), 1)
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
                // 焦点是否在封面卡片上：返回键据此区分「直接退出」与「先收起控制栏」（44.66）。
                .onFocusChanged { onFocusChanged(it.isFocused) }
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
                // 所有视觉几何由全局 focusPosition 派生（只在绘制相读取，不触发重组）：
                // 焦点项 scale 1.09 / shift 0，左侧项 -24，右侧项 +24；焦点在两项之间时连续插值。
                val itemShift = {
                    ((index - focusPosition.value).coerceIn(-1f, 1f) * focusExtraPx)
                }
                val focusScale = {
                    val distance = kotlin.math.abs(index - focusPosition.value)
                    1f + (PlayerMetrics.FLOW_FOCUS_SCALE - 1f) * (1f - distance).coerceIn(0f, 1f)
                }
                // 进场 / 退场时让视觉缩放跟随封面流进度一起收放：
                // 飞行起止仍是 540×540，与播放页左列封面无缝交接，不改变现有飞回 / 进场动画的路径与时长。
                // 布局槽固定为封面边长（540），焦点造成的 1.09× 放大由上面的平移 + 绘制缩放表达。
                val visualScale = {
                    1f + (focusScale() - 1f) * enterProgress()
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
                        // 所有槽宽固定 540，间距固定 16：LazyRow 的布局与滚动目标不随焦点变化，
                        // animateScrollToItem 的终点稳定；视觉上的「展开」由整项水平平移表达。
                        .width(coverSize)
                        // 平移放 graphicsLayer（层属性更新，不触发每帧重排、也不用重录整项绘制指令）。
                        .graphicsLayer { translationX = itemShift() },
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
                    // 同在层属性里读取 scale：动画期间不触发重组 / 重排，也不重录文字。
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationY = ((visualScale() - 1f) * coverSizePx / 2f).roundToInt().toFloat()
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
 * 预取新焦点继续前进方向上的 2 张封面（按键事件里调用，不触发重组）。
 *
 * 封面的 URL 与 targetPx 必须和 [Cover] 完全一致，才能命中同一个 LruCache key；
 * 队列翻页时下一张封面往往还没进入 LazyRow 的可见区，提前解码能避免首次进入视口时
 * 同时下载 / 解码造成的掉帧（与资料库网格的 [CoverLoader.prefetch] 用法一致）。
 */
private fun prefetchQueueCoversAhead(queue: List<Track>, center: Int, direction: Int) {
    for (d in 1..2) {
        queue.getOrNull(center + direction * d)?.let { track ->
            CoverLoader.prefetch(FnHttp.coverUrl(track.coverId, 1000), PlayerMetrics.COVER_TARGET_PX)
        }
    }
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
 * 所有条目槽宽固定为 540、间距固定 16（视觉放大与让位只做平移 + 绘制缩放），目标项 offset
 * 不随焦点变化，因此它会直接滚到居中位置、末尾的 snap 是空操作。末尾再按真实布局补一次差额，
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
