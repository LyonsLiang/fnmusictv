package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.components.StretchLatinLayout
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.player.LYRIC_STROKE_PX
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeAlignment
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.ui.utils.LayerPaint
import com.mocharealm.accompanist.lyrics.ui.utils.easing.Bounce
import com.mocharealm.accompanist.lyrics.ui.utils.easing.DipAndRise
import com.mocharealm.accompanist.lyrics.ui.utils.easing.Swell
import com.mocharealm.accompanist.lyrics.ui.utils.isPunctuation
import com.mocharealm.accompanist.lyrics.ui.utils.isRtl
import kotlin.math.roundToInt

private const val FixedSimpleAnimationDurationMs = 700f
private const val MaxSimpleFloatOffsetY = 4f
private val SimpleFloatEasing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)

/**
 * 歌词主行描边笔：叠图实测 SF Pro Bold 比 PingFang Medium 粗，而 App 只内嵌了 Medium 一个字重、
 * 没有更粗的字重文件，所以在每次填充前先用同色描边把笔画加厚 [LYRIC_STROKE_PX] px。
 *
 * 为什么用 `drawText(..., drawStyle = ...)` 而不是自己拿 Android `TextPaint` 去画：
 * Compose 的 DrawStyle 底层就是对同一份文本布局的 `TextPaint` 副本设 `Style.STROKE` /
 * `strokeWidth`（见 DrawStyleSpan），字形位置直接复用同一个 `TextLayoutResult`——
 * 不重新测量、不改 advance，逐字进度 / 弹跳 / 辉光 / blendMode 都与原逻辑完全一致。
 * 描边与填充画在同一层里，已唱 / 未唱由后面的 DstIn 进度遮罩统一裁切，颜色跟随同一份 drawColor。
 */
private val LyricStroke = Stroke(width = LYRIC_STROKE_PX, join = StrokeJoin.Round)

/** 未唱行的整层透明度（与 Xbox 实测的未唱灰 0.28 白一致）；层内描边 + 填充不透明，层外统一压到 28%。 */
private const val UNSUNG_ROW_ALPHA = 0.28f
private val UnsungLayerPaint = Paint().apply { alpha = UNSUNG_ROW_ALPHA }

/**
 * Creates a horizontal gradient brush that represents the karaoke progress.
 * The gradient moves from inactive color to active color based on the current time.
 *
 * @param lineLayout The layout information for syllables in the line.
 * @param currentTimeMs The current playback time in milliseconds.
 * @param isRtl Whether the layout direction is Right-to-Left.
 */
private fun createLineGradientBrush(
    rowData: RowRenderData,
    currentTimeMs: Int,
    isRtl: Boolean
): Brush {
    val activeColor = Color.White
    // 按 Xbox 版 Apple Music 截图校准：未唱部分 / 下一行 / 译文在 #706156 底上实测都是
    // (151,136,125) = 底色 + 39；用白色 28% 叠加即得 (149,138,128)（每通道差 ≤ 3）。
    // 原 40% 在暖褐底上会明显偏亮，和「已唱白 / 未唱低对比灰」的截图关系不符。
    val inactiveColor = Color.White.copy(alpha = 0.28f)
    val minFadeWidth = 100f

    val lineLayout = rowData.rowLayouts
    val totalMinX = rowData.totalMinX
    val totalMaxX = rowData.totalMaxX
    val totalWidth = rowData.totalWidth

    if (totalWidth <= 0f) {
        val isFinished = currentTimeMs >= lineLayout.maxOf { it.syllable.end }
        val color = if (isFinished) activeColor else inactiveColor
        return SolidColor(color)
    }

    val firstSyllableStart = rowData.firstSyllableStart
    val lastSyllableEnd = rowData.lastSyllableEnd

    val lineProgress = run {
        if (currentTimeMs <= firstSyllableStart) return Brush.horizontalGradient(
            listOf(inactiveColor, inactiveColor)
        )
        if (currentTimeMs >= lastSyllableEnd) return Brush.horizontalGradient(
            listOf(activeColor, activeColor)
        )

        val activeSyllableLayout = lineLayout.find {
            currentTimeMs in it.syllable.start until it.syllable.end
        }

        val currentPixelPosition = when {
            activeSyllableLayout != null -> {
                val syllableProgress = activeSyllableLayout.syllable.progress(currentTimeMs)
                if (isRtl) {
                    activeSyllableLayout.position.x + activeSyllableLayout.width * (1f - syllableProgress)
                } else {
                    activeSyllableLayout.position.x + activeSyllableLayout.width * syllableProgress
                }
            }

            else -> {
                val lastFinished = lineLayout.lastOrNull { currentTimeMs >= it.syllable.end }
                if (isRtl) {
                    lastFinished?.position?.x ?: totalMaxX
                } else {
                    lastFinished?.let { it.position.x + it.width } ?: totalMinX
                }
            }
        }
        ((currentPixelPosition - totalMinX) / totalWidth).coerceIn(0f, 1f)
    }

    val fadeRange = (minFadeWidth / totalWidth).coerceAtMost(1f)
    val fadeCenterStart = -fadeRange / 2f
    val fadeCenterEnd = 1f + fadeRange / 2f
    val fadeCenter = fadeCenterStart + (fadeCenterEnd - fadeCenterStart) * lineProgress
    val fadeStart = fadeCenter - fadeRange / 2f
    val fadeEnd = fadeCenter + fadeRange / 2f

    val colorStops = if (isRtl) {
        arrayOf(
            0.0f to inactiveColor,
            fadeStart.coerceIn(0f, 1f) to inactiveColor,
            fadeEnd.coerceIn(0f, 1f) to activeColor,
            1.0f to activeColor
        )
    } else {
        arrayOf(
            0.0f to activeColor,
            fadeStart.coerceIn(0f, 1f) to activeColor,
            fadeEnd.coerceIn(0f, 1f) to inactiveColor,
            1.0f to inactiveColor
        )
    }

    return Brush.horizontalGradient(
        colorStops = colorStops,
        startX = totalMinX,
        endX = totalMaxX
    )
}

/**
 * Draws a multi-row lyrics line into the canvas.
 * Handles row wrapping, padding, and applying the karaoke progress gradient.
 *
 * @param lineLayouts The pre-calculated layout of syllables, organized by rows.
 * @param currentTimeMs The current playback time in milliseconds.
 * @param color The base text color.
 * @param blendMode The blend mode to use for drawing.
 * @param isRtl Whether the layout direction is Right-to-Left.
 * @param showDebugRectangles Whether to draw debug outlines around glyphs.
 */
fun DrawScope.drawLyricsLine(
    rowRenderData: List<RowRenderData>,
    currentTimeMs: Int,
    color: Color,
    blendMode: BlendMode,
    isRtl: Boolean,
    showDebugRectangles: Boolean = false,
    showPhonetic: Boolean = true,
    fakeBold: Boolean = true
) {
    rowRenderData.forEach { rowData ->
        val rowLayouts = rowData.rowLayouts
        val lastSyllableEnd = rowData.lastSyllableEnd

        if (currentTimeMs >= lastSyllableEnd) {
            drawRowText(
                rowLayouts,
                color,
                blendMode,
                showDebugRectangles,
                currentTimeMs,
                showPhonetic,
                fakeBold = fakeBold
            )
            return@forEach
        }

        // 尚未开始唱的 row（且该行没有逐字弹跳）：恢复「直接绘制」快路径，但把描边 + 填充整体画进一个
        // 28% 透明度的离屏层——层内不透明绘制，层外统一 28%，既不会出现「描边 + 填充叠加变亮」，
        // 也不会依赖 createLineGradientBrush 里那条从未在真机验证过的常量遮罩分支
        //（2026-12-20 真机：走那条分支时未唱行整行全白）。弹跳行仍走下面的进度遮罩路径。
        // 不再排除「带逐字弹跳」的行：弹跳阴影也在这个 28% 层内，会随层一起压暗，
        // 原版把弹跳行排除在快路径外是因为它没有层、阴影压不到。
        if (currentTimeMs <= rowData.firstSyllableStart) {
            drawIntoCanvas { canvas ->
                canvas.saveLayer(rowData.layerBounds, UnsungLayerPaint)
                drawRowText(
                    rowLayouts,
                    color,
                    blendMode,
                    showDebugRectangles,
                    currentTimeMs,
                    showPhonetic,
                    fakeBold = fakeBold
                )
                canvas.restore()
            }
            return@forEach
        }

        drawIntoCanvas { canvas ->
            val layerBounds = rowData.layerBounds
            canvas.saveLayer(layerBounds, LayerPaint)

            drawRowText(
                rowLayouts,
                color,
                blendMode,
                showDebugRectangles,
                currentTimeMs,
                showPhonetic,
                fakeBold = fakeBold
            )

            val progressBrush = createLineGradientBrush(rowData, currentTimeMs, isRtl)
            drawRect(
                brush = progressBrush,
                topLeft = layerBounds.topLeft,
                size = layerBounds.size,
                blendMode = BlendMode.DstIn
            )
            canvas.restore()
        }
    }
}

/**
 * Draws text for a single row, handling word and character animations.
 *
 * @param rowLayouts The layouts for syllables in this row.
 * @param drawColor The color to draw the text with.
 * @param blendMode The blend mode to use.
 * @param showDebugRectangles Whether to show debug bounds.
 * @param currentTimeMs Current playback time.
 * @param showPhonetic Whether to show syllable-level phonetics.
 */
private fun DrawScope.drawRowText(
    rowLayouts: List<SyllableLayout>,
    drawColor: Color,
    blendMode: BlendMode,
    showDebugRectangles: Boolean,
    currentTimeMs: Int,
    showPhonetic: Boolean = true,
    fakeBold: Boolean = true
) {
    rowLayouts.forEachIndexed { index, syllableLayout ->
        val wordAnimInfo = syllableLayout.wordAnimInfo
        val phoneticDrawColor = drawColor.copy(alpha = 0.4f)

        if (wordAnimInfo != null) {
            val fastCharAnimationThresholdMs = 200f
            val awesomeDuration = wordAnimInfo.wordDuration * 0.8f

            val charLayouts = syllableLayout.charLayouts ?: emptyList()
            val charBounds = syllableLayout.charOriginalBounds ?: emptyList()

            val numCharsInWord = wordAnimInfo.wordContent.length
            val earliestStartTime = wordAnimInfo.wordStartTime
            val latestStartTime = wordAnimInfo.wordEndTime - awesomeDuration
            val animationIntensityBase =
                ((wordAnimInfo.wordDuration - fastCharAnimationThresholdMs * numCharsInWord) / 1000)
            val dipAndRise = DipAndRise(dip = (0.5 * animationIntensityBase).coerceIn(0.0, 0.5))
            val swell = Swell((0.1 * animationIntensityBase).coerceIn(0.0, 0.1))

            syllableLayout.syllable.content.forEachIndexed { charIndex, _ ->
                val singleCharLayoutResult =
                    charLayouts.getOrNull(charIndex) ?: return@forEachIndexed
                val charBox = charBounds.getOrNull(charIndex) ?: return@forEachIndexed

                val absoluteCharIndex = syllableLayout.charOffsetInWord + charIndex
                val charRatio =
                    if (numCharsInWord > 1) absoluteCharIndex.toFloat() / (numCharsInWord - 1) else 0.5f
                val awesomeStartTime =
                    (earliestStartTime + (latestStartTime - earliestStartTime) * charRatio).toLong()
                val awesomeProgress =
                    ((currentTimeMs - awesomeStartTime).toFloat() / awesomeDuration).coerceIn(
                        0f, 1f
                    )

                val floatOffset = 4f * dipAndRise.transform(1.0f - awesomeProgress)
                val scale = 1f + swell.transform(awesomeProgress)

                val centeredOffsetX = (charBox.width - singleCharLayoutResult.size.width) / 2f
                val xPos = syllableLayout.position.x + charBox.left + centeredOffsetX
                val yPos = syllableLayout.position.y + charBox.top + floatOffset

                val blurRadius = 10f * Bounce.transform(awesomeProgress)
                val shadow = Shadow(
                    color = drawColor.copy(0.4f), offset = Offset(0f, 0f), blurRadius = blurRadius
                )
                withTransform({ scale(scale = scale, pivot = syllableLayout.wordPivot) }) {
                    // 同色描边（fakeBold）用于 PingFang Medium 模拟 Bold；纯拉丁行已用 SF Pro Bold（700），
                    // 不再叠描边，避免比参考字重更粗。
                    if (fakeBold) {
                        drawText(
                            textLayoutResult = singleCharLayoutResult,
                            color = drawColor,
                            topLeft = Offset(xPos, yPos),
                            drawStyle = LyricStroke,
                        )
                    }
                    // 填充必须显式 Fill：drawText 对同一 TextLayoutResult 复用缓存的 TextPaint，
                    // 上一行描边把它设成了 STROKE，不重置会连填充一起画成描边（真机：未唱行变空心字）。
                    drawText(
                        textLayoutResult = singleCharLayoutResult,
                        color = drawColor,
                        topLeft = Offset(xPos, yPos),
                        shadow = shadow,
                        drawStyle = Fill,
                    )

                    if (showDebugRectangles) {
                        drawRect(
                            color = Color.Red, topLeft = Offset(xPos, yPos), size = Size(
                                singleCharLayoutResult.size.width.toFloat(),
                                singleCharLayoutResult.size.height.toFloat()
                            ), style = Stroke(1f)
                        )
                    }
                }
            }

            if (showPhonetic) {
                syllableLayout.phoneticLayoutResult?.let { phoneticLayout ->
                    val syllableMidIndex =
                        syllableLayout.charOffsetInWord + (syllableLayout.syllable.content.length - 1) / 2f
                    val syllableRatio =
                        if (numCharsInWord > 1) syllableMidIndex / (numCharsInWord - 1) else 0.5f
                    val awesomeStartTime =
                        (earliestStartTime + (latestStartTime - earliestStartTime) * syllableRatio).toLong()
                    val awesomeProgress =
                        ((currentTimeMs - awesomeStartTime).toFloat() / awesomeDuration).coerceIn(
                            0f, 1f
                        )

                    val floatOffset = 4f * dipAndRise.transform(1.0f - awesomeProgress)
                    val scale = 1f + swell.transform(awesomeProgress)

                    val phoneticX = syllableLayout.position.x
                    val phoneticY =
                        syllableLayout.position.y - phoneticLayout.size.height + 4.dp.toPx() + floatOffset

                    withTransform({ scale(scale = scale, pivot = syllableLayout.wordPivot) }) {
                        drawText(
                            textLayoutResult = phoneticLayout,
                            color = phoneticDrawColor,
                            topLeft = Offset(phoneticX, phoneticY)
                        )
                    }
                }
            }
        } else {
            val driverLayout = if (syllableLayout.syllable.content.trim().isPunctuation()) {
                var searchIndex = index - 1
                while (searchIndex >= 0) {
                    val candidate = rowLayouts[searchIndex]
                    if (!candidate.syllable.content.trim().isPunctuation()) {
                        break
                    }
                    searchIndex--
                }
                if (searchIndex < 0) syllableLayout else rowLayouts[searchIndex]
            } else {
                syllableLayout
            }

            val timeSinceStart = currentTimeMs - driverLayout.syllable.start
            val animationProgress =
                (timeSinceStart / FixedSimpleAnimationDurationMs).coerceIn(0f, 1f)

            val floatCurveValue = SimpleFloatEasing.transform(1f - animationProgress)
            val floatOffset = MaxSimpleFloatOffsetY * floatCurveValue

            val finalPosition = syllableLayout.position.copy(
                y = syllableLayout.position.y + floatOffset
            )

            // 同色描边（fakeBold）仅用于 PingFang Medium 模拟 Bold；SF Pro Bold 行不叠描边。
            if (fakeBold) {
                drawText(
                    textLayoutResult = syllableLayout.textLayoutResult,
                    color = drawColor,
                    topLeft = finalPosition,
                    drawStyle = LyricStroke,
                )
            }
            // 同上：填充显式 Fill，抵消上一行描边留在缓存画笔上的 STROKE 样式。
            drawText(
                textLayoutResult = syllableLayout.textLayoutResult,
                color = drawColor,
                topLeft = finalPosition,
                drawStyle = Fill,
            )

            if (showPhonetic) {
                syllableLayout.phoneticLayoutResult?.let { phoneticLayout ->
                    val phoneticX = syllableLayout.position.x
                    val phoneticY = finalPosition.y - phoneticLayout.size.height + 4.dp.toPx()
                    drawText(
                        textLayoutResult = phoneticLayout,
                        color = phoneticDrawColor,
                        topLeft = Offset(phoneticX, phoneticY),
                    )
                }
            }

            if (showDebugRectangles) {
                drawRect(
                    color = Color.Green, topLeft = finalPosition, size = Size(
                        syllableLayout.textLayoutResult.size.width.toFloat(),
                        syllableLayout.textLayoutResult.size.height.toFloat()
                    ), style = Stroke(2f)
                )
            }
        }
    }
}

/**
 * Renders a single karaoke line, capable of handling multi-row wrapping.
 *
 * This composable pre-calculates the text layout and then
 * renders the frames using an efficient Canvas drawing strategy. It handles:
 * - Text measurement and line breaking
 * - Syllable and character-level animations (bounce, rise, swell)
 * - Karaoke fill gradient application
 *
 * @param line The karaoke line data.
 * @param currentTimeProvider Provider for the current playback time.
 * @param modifier Modifier for the layout.
 * @param normalLineTextStyle Style for normal lines.
 * @param accompanimentLineTextStyle Style for accompaniment lines.
 * @param phoneticTextStyle Style for phonetics.
 * @param activeColor Color for the active (sung) portion of text.
 * @param blendMode Blend mode for drawing.
 * @param showDebugRectangles Debug flag for layout bounds.
 * @param showTranslation Whether to show line-level translations.
 * @param showPhonetic Whether to show phonetics (both syllable and line level).
 * @param precalculatedLayouts Optional pre-calculated layouts (optimization).
 * @param isDuoView Whether this line is part of a duet view.
 * @param textMeasurer Text measurer for layout (default provided).
 */
@Composable
fun KaraokeLineText(
    line: KaraokeLine,
    currentTimeProvider: () -> Int,
    modifier: Modifier = Modifier,
    normalLineTextStyle: TextStyle = LocalTextStyle.current,
    accompanimentLineTextStyle: TextStyle = LocalTextStyle.current,
    phoneticTextStyle: TextStyle = LocalTextStyle.current,
    activeColor: Color = Color.White,
    blendMode: BlendMode = BlendMode.SrcOver,
    showDebugRectangles: Boolean = false,
    showTranslation: Boolean = true,
    showPhonetic: Boolean = true,
    precalculatedLayouts: List<SyllableLayout>? = null,
    isDuoView: Boolean = false,
    textMeasurer: TextMeasurer = rememberTextMeasurer(),
    lineVerticalPadding: Dp = 8.dp,
    fakeBold: Boolean = true,
) {
    val isLineRtl = remember(line.syllables) { line.syllables.any { it.content.isRtl() } }

    val isRightAligned = remember(line.alignment, isLineRtl) {
        when (line.alignment) {
            KaraokeAlignment.Start, KaraokeAlignment.Unspecified -> isLineRtl
            KaraokeAlignment.End -> !isLineRtl
        }
    }

    val translationTextAlign = remember(isRightAligned) {
        if (isRightAligned) TextAlign.End else TextAlign.Start
    }

    val columnHorizontalAlignment = remember(isRightAligned) {
        if (isRightAligned) Alignment.End else Alignment.Start
    }

    val mainLine = line as? KaraokeLine.MainKaraokeLine
    // 主行的纯拉丁判定：KaraokeLine 只有逐字 syllable，拼成整行文本再判；口径与 StretchedText 一致。
    val mainLineText = remember(line.syllables) { line.syllables.joinToString("") { it.content } }
    val accompanimentLinesBeforeMain =
        mainLine?.accompanimentLines?.filter { it.start < line.start }.orEmpty()
    val accompanimentLinesAfterMain =
        mainLine?.accompanimentLines?.filter { it.start >= line.start }.orEmpty()

    @Composable
    fun AccompanimentLines(isBefore: Boolean, accompanimentLines: List<KaraokeLine>) {
        accompanimentLines.forEach { bgLine ->
            val isAccompanimentVisible by remember(bgLine) {
                derivedStateOf {
                    val currentTime = currentTimeProvider()
                    // Use a simplified visibility range for nested lines, or pass ranges down
                    currentTime >= (bgLine.start - 600) && currentTime <= (bgLine.end + 600)
                }
            }

            AnimatedVisibility(
                visible = isAccompanimentVisible,
                enter = scaleIn(
                    tween(600), transformOrigin = TransformOrigin(
                        if (isRightAligned) 1f else 0f, if (isBefore) 1f else 0f
                    )
                ) + fadeIn(tween(600)) + slideInVertically(
                    tween(
                        600
                    )
                ) + expandVertically(tween(600), if (isBefore) Alignment.Top else Alignment.Bottom),
                exit = scaleOut(
                    tween(600), transformOrigin = TransformOrigin(
                        if (isRightAligned) 1f else 0f, if (isBefore) 1f else 0f
                    )
                ) + fadeOut(tween(600)) + slideOutVertically(
                    tween(
                        600
                    )
                ) + shrinkVertically(tween(600), if (isBefore) Alignment.Top else Alignment.Bottom),
            ) {
                LyricsLineItem(
                    isFocused = true,
                    isRightAligned = isRightAligned,
                    onLineClicked = { },
                    onLinePressed = { },
                    blurRadius = { 0f },
                    blendMode = blendMode,
                    activeAlpha = 0.6f,
                    inactiveAlpha = 0.2f
                ) {
                    KaraokeLineText(
                        line = bgLine,
                        currentTimeProvider = currentTimeProvider,
                        normalLineTextStyle = normalLineTextStyle,
                        accompanimentLineTextStyle = accompanimentLineTextStyle,
                        phoneticTextStyle = phoneticTextStyle,
                        activeColor = activeColor,
                        blendMode = blendMode,
                        showDebugRectangles = showDebugRectangles,
                        showTranslation = showTranslation,
                        showPhonetic = showPhonetic,
                        lineVerticalPadding = lineVerticalPadding,
                        textMeasurer = textMeasurer
                    )
                }
            }
        }
    }

    Column(
        // 16dp/2dp 是 960dp 基准下的值；本项目 1dp = 1px，按 2 倍换算成 32/4px。
        modifier = modifier.fillMaxWidth().padding(
            vertical = lineVerticalPadding, horizontal = if (line is KaraokeLine.AccompanimentKaraokeLine) 0.dp
            else 32.dp
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = columnHorizontalAlignment
    ) {
        AccompanimentLines(true, accompanimentLinesBeforeMain)

        // 主行 + 译文放进内层 Column：译文收起后不会让外层 Column 的 spacedBy 多留一截；
        // 主行与译文之间的 4dp 行距由译文块自身的 padding 提供（见下）。
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = columnHorizontalAlignment,
        ) {
            // 主行是 Canvas 逐字绘制（不是 Compose Text），拉伸只能包住整个绘制容器：
            // StretchLatinLayout 先把容器可用宽度按 1/1.06 收窄（换行与右对齐锚点都在收窄后的
            // 宽度内计算），再把整块 Canvas 横向拉 1.06 并预留拉伸后的宽度；含中文的行
            // isPureLatin=false，原样绘制。这样主行与普通 StretchedText 共用同一套收窄 / 预留规则。
            StretchLatinLayout(
                text = mainLineText,
                textAlign = if (isRightAligned) TextAlign.End else TextAlign.Start,
            ) {
                BoxWithConstraints {
                    val density = LocalDensity.current
                    val availableWidthPx = with(density) { maxWidth.toPx() }

                    val textStyle = remember(line is KaraokeLine.AccompanimentKaraokeLine) {
                        val baseStyle =
                            if (line is KaraokeLine.AccompanimentKaraokeLine) accompanimentLineTextStyle
                            else normalLineTextStyle
                        baseStyle.copy(textDirection = TextDirection.Content)
                    }

                    val spaceWidth = remember(textMeasurer, textStyle) {
                        textMeasurer.measure(" ", textStyle).size.width.toFloat()
                    }

                    val processedSyllables = remember(line.syllables, line.alignment) {
                        if (line.alignment == KaraokeAlignment.End) {
                            line.syllables.dropLastWhile { it.content.isBlank() }
                        } else {
                            line.syllables
                        }
                    }

                    val initialLayouts by remember(precalculatedLayouts) {
                        derivedStateOf {
                            precalculatedLayouts ?: measureSyllablesAndDetermineAnimation(
                                syllables = processedSyllables,
                                textMeasurer = textMeasurer,
                                style = textStyle,
                                phoneticStyle = phoneticTextStyle,
                                isAccompanimentLine = line is KaraokeLine.AccompanimentKaraokeLine,
                                spaceWidth = spaceWidth
                            )
                        }
                    }

                    val wrappedLines by remember {
                        derivedStateOf {
                            calculateBalancedLines(
                                syllableLayouts = initialLayouts,
                                availableWidthPx = availableWidthPx,
                                textMeasurer = textMeasurer,
                                style = textStyle
                            )
                        }
                    }

                    val lineHeight = remember(textStyle) {
                        textMeasurer.measure("M", textStyle).size.height.toFloat()
                    }

                    val phoneticHeight = remember(phoneticTextStyle) {
                        textMeasurer.measure("M", phoneticTextStyle).size.height.toFloat()
                    }

                    val finalLineLayouts = remember(
                        wrappedLines, availableWidthPx, lineHeight, isLineRtl, isRightAligned, showPhonetic
                    ) {
                        calculateStaticLineLayout(
                            wrappedLines = wrappedLines,
                            isLineRightAligned = isRightAligned,
                            canvasWidth = availableWidthPx,
                            lineHeight = lineHeight,
                            phoneticHeight = if (showPhonetic) phoneticHeight else 0f,
                            isRtl = isLineRtl
                        )
                    }

                    val rowRenderData = remember(finalLineLayouts, showPhonetic, density) {
                        calculateRowRenderData(
                            lineLayouts = finalLineLayouts,
                            showPhonetic = showPhonetic,
                            density = density.density
                        )
                    }

                    val hasPhonetics = remember(initialLayouts, showPhonetic) {
                        showPhonetic && initialLayouts.any { it.phoneticLayoutResult != null }
                    }

                    val totalHeight = remember(wrappedLines, lineHeight, hasPhonetics, phoneticHeight) {
                        var height = lineHeight * wrappedLines.size
                        if (hasPhonetics) {
                            height += phoneticHeight * wrappedLines.size
                        }
                        height
                    }

                    // 本行的绘制相只订阅「相位」这一个派生值。未开始 / 已唱完的行，其
                    // 绘制结果与播放进度无关，所以它们不再逐帧重绘 —— 每帧只有真正在唱的
                    // 那一行会重新提交 draw op（含它的 saveLayer），而不是所有可见行。
                    // 相位是派生状态，只在跨越边界时翻转，因此不会引入逐帧重组。
                    val rowFirstStart = remember(rowRenderData) {
                        rowRenderData.minOfOrNull { it.firstSyllableStart } ?: 0
                    }
                    val rowLastEnd = remember(rowRenderData) {
                        rowRenderData.maxOfOrNull { it.lastSyllableEnd } ?: 0
                    }
                    val linePhaseState = remember(rowRenderData) {
                        derivedStateOf {
                            val t = currentTimeProvider()
                            when {
                                t >= rowLastEnd -> 1
                                t <= rowFirstStart -> 0
                                else -> 2
                            }
                        }
                    }

                    Canvas(modifier = Modifier.size(maxWidth, (totalHeight.roundToInt() + 8).toDp())) {
                        // 相位 1 / 0 传入的是与该相位等价的**常量**时间，从而断开对真实播放
                        // 位置的订阅：
                        //  - 已唱完：传 rowLastEnd + 1000，保证每个逐字动画都已归位。
                        //    （不能图省事传 Int.MAX_VALUE：`currentTimeMs - syllable.start`
                        //      会溢出成负数，反而把动画打回起点。）
                        //    加法走 Long 再夹紧，避免 rowLastEnd 本身已接近 Int.MAX_VALUE 时溢出成负数。
                        val timeMs = when (linePhaseState.value) {
                            1 -> (rowLastEnd.toLong() + 1000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                            0 -> rowFirstStart
                            else -> currentTimeProvider()
                        }
                        drawLyricsLine(
                            rowRenderData = rowRenderData,
                            currentTimeMs = timeMs,
                            color = activeColor,
                            blendMode = blendMode,
                            isRtl = isLineRtl,
                            showDebugRectangles = showDebugRectangles,
                            showPhonetic = showPhonetic,
                            fakeBold = fakeBold
                        )
                    }
                }
            }

            line.translation?.let { translation ->
                AnimatedLyricTranslation(visible = showTranslation) {
                    // 译文行单独判定（与主行互不影响）：英文译文拉 1.06，中文译文保持原样。
                    StretchedText(
                        text = translation,
                        // 按 Xbox 截图校准：译文与未唱尾部 / 下一行同一个灰（底色 + 39），
                        // 不是比主歌词更亮的「62% 白」——原值在暖褐底上会亮到 (193,186,178)。
                        color = activeColor.copy(0.28f),
                        modifier = Modifier.padding(top = 4.dp).graphicsLayer {
                            this.blendMode = blendMode
                        },
                        textAlign = translationTextAlign
                    )
                }
            }
        }

        if (showPhonetic) {
            line.phonetic?.let { phonetic ->
                StretchedText(
                    text = phonetic,
                    style = phoneticTextStyle,
                    color = activeColor.copy(alpha = 0.6f),
                    modifier = Modifier.graphicsLayer {
                        this.blendMode = blendMode
                    },
                    textAlign = translationTextAlign
                )
            }
        }
        AccompanimentLines(false, accompanimentLinesAfterMain)
    }
}

@Composable
private fun Int.toDp(): Dp = with(LocalDensity.current) { this@toDp.toDp() }
