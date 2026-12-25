package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastRoundToInt
import com.mocharealm.accompanist.lyrics.core.model.ISyncedLine
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeAlignment
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.ui.utils.isRtl
import cn.fnnas.fnmusictv.ui.components.isPureLatin
import cn.fnnas.fnmusictv.ui.theme.LocalLatinFontWeight
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.absoluteValue

internal data class FocusState(
    val firstIndex: Int,
    val allIndices: List<Int>,
    val activeInterludeIndex: Int?,
    val activeIntro: Boolean
)

/** 切行时整列歌词上滚的时长（Xbox 版 Apple Music 的歌词滚动是连续上卷，不是瞬跳）。 */
private const val LYRIC_SCROLL_DURATION_MS = 320

/** 纯拉丁歌词行使用 SF Pro 时的样式：按页面字重 + 可选字号 / 字距放大。 */
private fun TextStyle.asLatinLyricStyle(
    weight: FontWeight,
    fontSizeScale: Float,
    letterSpacingFactor: Float,
): TextStyle {
    val scaledSize = (fontSize.value * fontSizeScale).sp
    return copy(
        fontFamily = SfProFontFamily,
        fontWeight = weight,
        fontSize = scaledSize,
        letterSpacing = (scaledSize.value * letterSpacingFactor).sp,
    )
}

/**
 * A comprehensive lyrics view that supports Karaoke and Synced lyrics with advanced rendering.
 *
 * This composable handles:
 * - Scrolling and auto-scrolling to the current line
 * - Rendering karaoke lines with syllable-level timing and animations
 * - Rendering synced lines
 * - Displaying breathing dots during instrumental interludes
 * - Determining active and accompaniment lines
 *
 * @param listState The scroll state for the lazy list.
 * @param lyrics The lyrics data to display.
 * @param currentPosition A lambda returning the current playback position in milliseconds.
 * @param onLineClicked Callback when a line is clicked (seek to position).
 * @param onLinePressed Callback when a line is long-pressed (share/menu).
 * @param modifier The modifier to apply to the layout.
 * @param normalLineTextStyle The style for normal text lines.
 * @param accompanimentLineTextStyle The style for accompaniment/background vocals lines.
 * @param textColor The primary text color.
 * @param breathingDotsDefaults Styling defaults for the breathing dots.
 * @param blendMode The blend mode used for rendering text (e.g., [BlendMode.Plus] for glowing effects).
 * @param useBlurEffect Whether to apply blur effect to non-active lines.
 * @param offset The vertical padding/offset at the start and end of the list.
 * @param showDebugRectangles Debug flag to draw bounding boxes around glyphs.
 */
@Composable
fun KaraokeLyricsView(
    listState: LazyListState,
    lyrics: SyncedLyrics,
    currentPosition: () -> Int,
    onLineClicked: (ISyncedLine) -> Unit,
    onLinePressed: (ISyncedLine) -> Unit,
    modifier: Modifier = Modifier,
    normalLineTextStyle: TextStyle = LocalTextStyle.current.copy(
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        textMotion = TextMotion.Animated,
    ),
    accompanimentLineTextStyle: TextStyle = LocalTextStyle.current.copy(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        textMotion = TextMotion.Animated,
    ),
    textColor: Color = Color.White,
    breathingDotsDefaults: KaraokeBreathingDotsDefaults = KaraokeBreathingDotsDefaults(),
    phoneticTextStyle: TextStyle = normalLineTextStyle.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
    ),
//    TODO: expose it
//    verticalFadeBrush: Brush = Brush.verticalGradient(
//        0f to Color.White.copy(0f),
//        0.05f to Color.White,
//        0.6f to Color.White,
//        1f to Color.White.copy(0f)
//    ),
    blendMode: BlendMode = BlendMode.Plus,
    useBlurEffect: Boolean = true,
    showTranslation: Boolean = true,
    showPhonetic: Boolean = true,
    offset: Dp = 32.dp,
    keepAliveZone: Dp = 100.dp,
    blurDelta: Float = 3f,
    hidePlayedLines: Boolean = false,
    lineVerticalPadding: Dp = 8.dp,
    showDebugRectangles: Boolean = false,
    latinFontSizeScale: Float = 1f,
    latinLetterSpacingFactor: Float = 0f,
) {
    val density = LocalDensity.current
    val latinFontWeight = LocalLatinFontWeight.current
    val stableNormalTextStyle = remember(normalLineTextStyle) { normalLineTextStyle }
    val stableAccompanimentTextStyle =
        remember(accompanimentLineTextStyle) { accompanimentLineTextStyle }
    val stablePhoneticTextStyle = remember(phoneticTextStyle) { phoneticTextStyle }
    val stableOffset = remember(offset) { offset }
    val stableOffsetPx =
        remember(stableOffset) { with(density) { stableOffset.toPx().fastRoundToInt() } }
    val keepAliveZonePx = with(density) { keepAliveZone.toPx() }
    val stableBlendMode = remember(blendMode) { blendMode }

    val textMeasurer = rememberTextMeasurer()
    val layoutCache = remember { mutableStateMapOf<Int, List<SyllableLayout>>() }

    LaunchedEffect(
        lyrics,
        stableNormalTextStyle,
        stableAccompanimentTextStyle,
        stablePhoneticTextStyle,
        latinFontWeight,
        latinFontSizeScale,
        latinLetterSpacingFactor,
    ) {
        layoutCache.clear()
        withContext(Dispatchers.Default) {
            val normalStyle = stableNormalTextStyle.copy(textDirection = TextDirection.Content)
            val accompanimentStyle =
                stableAccompanimentTextStyle.copy(textDirection = TextDirection.Content)
            val phoneticStyle = stablePhoneticTextStyle.copy(textDirection = TextDirection.Content)

            lyrics.lines.forEachIndexed { index, line ->
                if (!isActive) return@forEachIndexed
                if (line is KaraokeLine) {
                    val lineText = line.syllables.joinToString("") { it.content }
                    val baseStyle =
                        if (line is KaraokeLine.AccompanimentKaraokeLine) accompanimentStyle else normalStyle
                    val style =
                        if (isPureLatin(lineText)) {
                            baseStyle.asLatinLyricStyle(latinFontWeight, latinFontSizeScale, latinLetterSpacingFactor)
                        } else {
                            baseStyle
                        }
                    val spaceWidth = textMeasurer.measure(" ", style).size.width.toFloat()

                    val processedSyllables = if (line.alignment == KaraokeAlignment.End) {
                        line.syllables.dropLastWhile { it.content.isBlank() }
                    } else {
                        line.syllables
                    }

                    val layout = measureSyllablesAndDetermineAnimation(
                        syllables = processedSyllables,
                        textMeasurer = textMeasurer,
                        style = style,
                        phoneticStyle = phoneticStyle,
                        isAccompanimentLine = line is KaraokeLine.AccompanimentKaraokeLine,
                        spaceWidth = spaceWidth
                    )

                    withContext(Dispatchers.Main) {
                        layoutCache[index] = layout
                    }
                }
            }
        }
    }

    val currentTimeMs: () -> Int = currentPosition

    val timeProvider = remember { currentPosition }

    val accompanimentToMainMap = remember(lyrics.lines) {
        val map = mutableMapOf<Int, Int>()
        val mainLinesIndices = lyrics.lines.indices.filter { index ->
            val line = lyrics.lines[index]
            line !is KaraokeLine || line !is KaraokeLine.AccompanimentKaraokeLine
        }
        if (mainLinesIndices.isNotEmpty()) {
            lyrics.lines.forEachIndexed { index, line ->
                if (line is KaraokeLine && line is KaraokeLine.AccompanimentKaraokeLine) {
                    // Find the main line that is closest in time (either the one just before or just after)
                    val beforeIdx = mainLinesIndices.findLast { it <= index }
                    val afterIdx = mainLinesIndices.find { it >= index }

                    val anchorIndex = when {
                        beforeIdx != null && afterIdx != null -> {
                            val distBefore =
                                (line.start - lyrics.lines[beforeIdx].start).absoluteValue
                            val distAfter =
                                (lyrics.lines[afterIdx].start - line.start).absoluteValue
                            if (distBefore <= distAfter) beforeIdx else afterIdx
                        }

                        beforeIdx != null -> beforeIdx
                        afterIdx != null -> afterIdx
                        else -> mainLinesIndices.first()
                    }
                    map[index] = anchorIndex
                }
            }
        }
        map
    }
    val effectiveEndTimes = remember(lyrics.lines) {
        IntArray(lyrics.lines.size) { index ->
            val line = lyrics.lines[index]
            var maxEnd = line.end

            if (line is KaraokeLine.MainKaraokeLine) {
                line.accompanimentLines?.forEach { acc ->
                    if (acc.end > maxEnd) maxEnd = acc.end
                }
            }
            maxEnd
        }
    }

    val firstLine = lyrics.lines.firstOrNull()

    val haveDotsIntro by remember(firstLine) {
        derivedStateOf {
            if (firstLine == null) false
            else (firstLine.start > 5000)
        }
    }

    val lyricsFocusState by remember(lyrics, effectiveEndTimes, accompanimentToMainMap, haveDotsIntro) {
        derivedStateOf {
            val time = currentTimeMs()
            val lines = lyrics.lines
            val base = lines.indices.filter { index ->
                time >= lines[index].start && time < effectiveEndTimes[index]
            }
            val activeIndex = base.lastOrNull()

            // 最后一条已经开始的歌词。同一 start 的多行（在线 YRC 里 0ms 的版权信息行等）
            // 取组里第一条，随后由 activeIndex / effectiveEndTimes 判断是否仍是当前行。
            val latestStarted = lines.indices.lastOrNull { time >= lines[it].start }?.let { last ->
                val startOfLast = lines[last].start
                var i = last
                while (i > 0 && lines[i - 1].start == startOfLast) i--
                i
            }

            val activeInterludeIndex = lines.indices.find { index ->
                val line = lines[index]
                val previousLine = lines.getOrNull(index - 1)
                previousLine != null && (line.start - previousLine.end > 5000) && time in previousLine.end..line.start
            }
            val activeIntro = haveDotsIntro && time in 0 until (firstLine?.start ?: 0)

            // 滚动锚点 = 当前正在唱的行。在线 YRC 的行末（end）常比下一行 start 早几百毫秒，
            // 此时保留上一行，等下一行真正 start 再滚（原实现这里会直接跳到下一行，
            // 真机表现为上一行刚唱完就滚、下一行提前显示并与上行重叠）。
            // 长间奏保留原行为：滚到下一行，由它渲染呼吸点。
            val first = when {
                latestStarted != null && time < effectiveEndTimes[latestStarted] -> latestStarted
                activeInterludeIndex != null -> activeInterludeIndex
                activeIndex != null -> activeIndex
                latestStarted != null -> latestStarted
                else -> {
                    val nextIdx = lines.indexOfFirst { it.start > time }
                    if (nextIdx != -1) nextIdx else lines.lastIndex
                }
            }

            val result = base.toMutableSet()
            base.forEach { index ->
                val line = lines.getOrNull(index)
                if (line is KaraokeLine && line is KaraokeLine.AccompanimentKaraokeLine) {
                    accompanimentToMainMap[index]?.let { result.add(it) }
                }
            }

            FocusState(first, result.toList().sorted(), activeInterludeIndex, activeIntro)
        }
    }

    val scrollInCode = remember { mutableStateOf(false) }

    val isManualScrolling by remember {
        derivedStateOf {
            listState.isScrollInProgress && !scrollInCode.value
        }
    }

    LaunchedEffect(
        layoutCache,
        stableOffsetPx,
    ) {
        // 第一次定位（进播放页 / 拖动进度后重建列表）瞬时到位；之后的切行走 320ms 的整列滚动，
        // 旧行随列表一起上滑出视口，不再用「瞬间 scrollBy + 每行独立弹簧」——
        // 后者各行刚度不同会互相追尾，真机上就是「上一行还在往上飞，下一行已经出现在顶部」。
        var firstScroll = true
        androidx.compose.runtime.snapshotFlow { lyricsFocusState.firstIndex }
            .collectLatest { firstIndex ->
                if (!scrollInCode.value) {
                    val items = listState.layoutInfo.visibleItemsInfo
                    val targetItem = items.firstOrNull { it.index == firstIndex }
                    val desiredOffset =
                        listState.layoutInfo.viewportStartOffset + stableOffsetPx + keepAliveZonePx
                    val instant = firstScroll
                    firstScroll = false
                    try {
                        scrollInCode.value = true
                        if (targetItem != null) {
                            val delta = targetItem.offset - desiredOffset
                            if (instant) {
                                listState.scrollBy(delta.toFloat())
                            } else {
                                listState.animateScrollBy(
                                    value = delta.toFloat(),
                                    animationSpec = tween(
                                        durationMillis = LYRIC_SCROLL_DURATION_MS,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            }
                        } else if (instant) {
                            listState.scrollToItem(
                                firstIndex,
                                (-stableOffsetPx - keepAliveZonePx).toInt()
                            )
                        } else {
                            listState.animateScrollToItem(
                                firstIndex,
                                (-stableOffsetPx - keepAliveZonePx).toInt()
                            )
                        }
                    } catch (_: Exception) {
                    } finally {
                        scrollInCode.value = false
                    }
                }
            }
    }
    Crossfade(lyrics) { lyrics ->
            Box(modifier = modifier.clipToBounds()) {
                LazyColumn(
                    state = listState,
                    modifier = modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithCache {
                            onDrawWithContent {
                                drawContent()
                                // 本仓库 1dp = 1px、基准 1920×1080；参考项目是 960dp 基准，故上下淡出按 2 倍换算（20dp/100dp → 40/200px）
                                val topFade = 40.dp.toPx() / size.height
                                val bottomFade = 200.dp.toPx() / size.height
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        topFade to Color.Black,
                                        1f - bottomFade to Color.Black,
                                        1f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                        }
                        .layout { measurable, constraints ->
                            val extraHeightPx = (keepAliveZone * 2).roundToPx()

                            val placeable = measurable.measure(
                                constraints.copy(
                                    maxHeight = constraints.maxHeight + extraHeightPx
                                )
                            )

                            layout(constraints.maxWidth, constraints.maxHeight) {
                                placeable.place(0, -(keepAliveZone.roundToPx()))
                            }
                        },
                    contentPadding = PaddingValues(vertical = stableOffset + keepAliveZone)
                ) {
                    itemsIndexed(
                        items = lyrics.lines,
                        key = { index, line -> "${line.start}-${line.end}-$index" }
                    ) { index, line ->
                        if (hidePlayedLines && index < lyricsFocusState.firstIndex) {
                            return@itemsIndexed
                        }
                        val isCurrentFocusLine = index in lyricsFocusState.allIndices
                        val lineText = remember(line) {
                            when (line) {
                                is KaraokeLine -> line.syllables.joinToString("") { it.content }
                                is SyncedLine -> line.content
                                else -> ""
                            }
                        }
                        val useLatinFont = remember(lineText) { isPureLatin(lineText) }
                        val lineNormalTextStyle = if (useLatinFont) {
                            stableNormalTextStyle.asLatinLyricStyle(
                                latinFontWeight, latinFontSizeScale, latinLetterSpacingFactor
                            )
                        } else {
                            stableNormalTextStyle
                        }
                        val lineAccompanimentTextStyle = if (useLatinFont) {
                            stableAccompanimentTextStyle.asLatinLyricStyle(
                                latinFontWeight, latinFontSizeScale, latinLetterSpacingFactor
                            )
                        } else {
                            stableAccompanimentTextStyle
                        }
                        val isLineRtl =
                            when (line) {
                                is KaraokeLine -> {
                                    remember(line.syllables) { line.syllables.any { it.content.isRtl() } }
                                }

                                else -> false
                            }
                        val isLineRightAligned = when (line) {
                            is KaraokeLine -> {
                                remember { line.alignment == KaraokeAlignment.End }
                            }

                            else -> false
                        }
                        val isVisualRightAligned = remember(isLineRightAligned, isLineRtl) {
                            if (isLineRightAligned) !isLineRtl
                            else isLineRtl
                        }

                        val distanceWeightState = remember(useBlurEffect, lyricsFocusState) {
                            derivedStateOf {
                                val start = lyricsFocusState.allIndices.firstOrNull() ?: lyricsFocusState.firstIndex
                                val end = lyricsFocusState.allIndices.lastOrNull() ?: lyricsFocusState.firstIndex
                                maxOf(0, start - index, index - end)
                            }
                        }
                        // Xbox 版 Apple Music 实测：未唱尾部、下一行、译文是同一个灰
                        // （#706156 底上都是 (151,136,125)），不按离当前行的距离再变暗；
                        // 离屏边缘由歌词区上下淡出收边。distanceWeightState 仅用于模糊（本项目已关模糊）。
                        val inactiveAlpha = 1f

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isVisualRightAligned) Alignment.End else Alignment.Start
                        ) {
                            val animDuration = 600

                            val previousLine = lyrics.lines.getOrNull(index - 1)

                            val showDotsInterlude = lyricsFocusState.activeInterludeIndex == index
                            val showDotsIntro = lyricsFocusState.activeIntro && index == 0

                            AnimatedVisibility(showDotsInterlude || showDotsIntro) {
                                KaraokeBreathingDots(
                                    alignment = when (val line = previousLine ?: firstLine) {
                                        is KaraokeLine -> line.alignment
                                        is SyncedLine -> if (line.content.isRtl()) KaraokeAlignment.End else KaraokeAlignment.Start
                                        else -> KaraokeAlignment.Start
                                    },
                                    startTimeMs = previousLine?.end ?: 0,
                                    endTimeMs = if (showDotsIntro) firstLine!!.start else line.start,
                                    currentTimeProvider = timeProvider,
                                    defaults = breathingDotsDefaults,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }


                            val blurRadiusState = animateFloatAsState(
                                targetValue = (
                                        if (!useBlurEffect) 0f
                                        else if (distanceWeightState.value > 0 && (!listState.isScrollInProgress || scrollInCode.value)) {
                                            distanceWeightState.value * blurDelta
                                        } else 0f),
                                animationSpec = tween(300),
                            )

                            when (line) {
                                is KaraokeLine -> {
                                    if (line is KaraokeLine.MainKaraokeLine) {
                                        LyricsLineItem(
                                            isFocused = isCurrentFocusLine,
                                            isRightAligned = isVisualRightAligned,
                                            onLineClicked = { onLineClicked(line) },
                                            onLinePressed = { onLinePressed(line) },
                                            blurRadius = { blurRadiusState.value },
                                            blendMode = stableBlendMode,
                                            inactiveAlpha = inactiveAlpha,
                                        ) {
                                            KaraokeLineText(
                                                line = line,
                                                currentTimeProvider = timeProvider,
                                                normalLineTextStyle = lineNormalTextStyle,
                                                accompanimentLineTextStyle = lineAccompanimentTextStyle,
                                                phoneticTextStyle = stablePhoneticTextStyle,
                                                activeColor = textColor,
                                                blendMode = stableBlendMode,
                                                showDebugRectangles = showDebugRectangles,
                                                showTranslation = showTranslation,
                                                showPhonetic = showPhonetic,
                                                lineVerticalPadding = lineVerticalPadding,
                                                precalculatedLayouts = layoutCache[index],
                                                fakeBold = !useLatinFont,
                                            )
                                        }
                                    }
                                }

                                is SyncedLine -> {
                                    val isLineRtl = remember(line.content) { line.content.isRtl() }
                                    LyricsLineItem(
                                        isFocused = isCurrentFocusLine,
                                        isRightAligned = isLineRtl,
                                        onLineClicked = { onLineClicked(line) },
                                        onLinePressed = { onLinePressed(line) },
                                        blurRadius = { blurRadiusState.value },
                                        blendMode = stableBlendMode,
                                        inactiveAlpha = inactiveAlpha,
                                    ) {
                                        SyncedLineText(
                                            line = line,
                                            isLineRtl = isLineRtl,
                                            isFocused = isCurrentFocusLine,
                                            // 沿用 74sp/92sp（与逐字路径同一基线网格），不再覆写成 1.2em。
                                            textStyle = lineNormalTextStyle,
                                            textColor = textColor,
                                            showTranslation = showTranslation,
                                            lineVerticalPadding = lineVerticalPadding,
                                            fakeBold = !useLatinFont,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item("BottomSpacing") {
                        Spacer(
                            modifier = Modifier.fillMaxWidth().height(2000.dp)
                        )
                    }
                }
            }
        }
}
