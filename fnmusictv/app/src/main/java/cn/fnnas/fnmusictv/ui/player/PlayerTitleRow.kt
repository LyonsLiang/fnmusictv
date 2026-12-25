package cn.fnnas.fnmusictv.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.ui.components.PlayingWaveform
import cn.fnnas.fnmusictv.ui.components.StretchedText
import kotlin.math.roundToInt

/**
 * 歌名行：动态波形指示 + 间隔 + 歌名。
 *
 * 版式对齐 Apple Music（2026-12-22 叠图）：
 * - 短歌名：整组（波形 + 间隔 + 歌名）在封面宽度（540）内水平居中，与旧版一致；
 * - 长歌名：整组总宽超过封面宽度时，整组贴封面左缘开始排，歌名保持**单行**，
 *   超出封面右缘的部分直接裁掉，并在封面右缘做 [PlayerMetrics.TITLE_FADE_WIDTH] 宽的渐隐；
 *   不换第二行、不显示省略号（参考图《My Boy Only Breaks His Favorite Toys》）。
 *
 * 渐隐用离屏层的 `DstIn` 透明度遮罩实现，只影响这一行文字、不需要知道背景色，
 * 也不会像高斯模糊那样在电视上产生额外的渲染开销。
 */
@Composable
internal fun PlayerTitleRow(
    title: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    // layout 阶段写入、draw 阶段读取；标题变化时 layout 会重新执行，状态变化也会触发重绘。
    var overflow by remember { mutableStateOf(false) }
    Box(
        modifier
            .fillMaxWidth()
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                if (overflow) {
                    val fade = PlayerMetrics.TITLE_FADE_WIDTH.coerceAtMost(size.width)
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
            },
    ) {
        Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
                PlayingWaveform(
                    playing = isPlaying,
                    color = PlayerColors.Text,
                    barCount = PlayerMetrics.TITLE_WAVE_COUNT,
                    barWidth = PlayerMetrics.TITLE_WAVE_BAR.dp,
                    barGap = PlayerMetrics.TITLE_WAVE_BAR_GAP.dp,
                    minHeight = PlayerMetrics.TITLE_WAVE_MIN_HEIGHT.dp,
                    maxHeight = PlayerMetrics.TITLE_WAVE_MAX_HEIGHT.dp,
                    modifier = Modifier.padding(bottom = PlayerMetrics.TITLE_WAVE_BOTTOM_INSET.dp),
                )
                Spacer(Modifier.width(PlayerMetrics.TITLE_EQ_TITLE_GAP.dp))
                StretchedText(
                    title,
                    color = PlayerColors.Text,
                    fontSize = PlayerMetrics.TITLE_SIZE.sp,
                    lineHeight = PlayerMetrics.TITLE_LINE_HEIGHT.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    // 单行时与旧版一致：字形在自身测量宽度内居中，短歌名落位不变；
                    // 超长时测量宽度=自然宽度，居中/左对齐没有区别。
                    textAlign = TextAlign.Center,
                )
            },
        ) { measurables, constraints ->
            val rowWidth = constraints.maxWidth
            val wave = measurables[0].measure(Constraints())
            val gap = measurables[1].measure(Constraints()).width
            // 不限制宽度量出歌名自然宽度，才能判断「整组是否超过封面宽度」；
            // 超长时 Placeable 可以比行宽更宽，由外层 clipToBounds 裁掉并在右缘渐隐。
            val titlePlaceable = measurables[2].measure(Constraints(maxWidth = Constraints.Infinity))
            val placement = titleRowPlacement(
                rowWidth = rowWidth,
                waveWidth = wave.width,
                gap = gap,
                titleWidth = titlePlaceable.width,
            )
            overflow = placement.overflow
            // 统一行高：纯拉丁歌名的 Text 盒比混排歌名矮 4px，若逐标题取高，
            // 歌手行会随标题是否含中文上下跳；按 TITLE_ROW_HEIGHT 排并在行内垂直居中。
            val rowHeight = maxOf(titlePlaceable.height, PlayerMetrics.TITLE_ROW_HEIGHT.roundToInt())
            val titleTop = (rowHeight - titlePlaceable.height) / 2
            layout(rowWidth, rowHeight) {
                wave.placeRelative(placement.startX, rowHeight - wave.height)
                titlePlaceable.placeRelative(placement.startX + wave.width + gap, titleTop)
            }
        }
    }
}

/** 歌名行横向排布结果：[startX] 为整组左缘相对封面左缘的偏移，[overflow] 表示整组是否超过封面宽度。 */
internal data class TitleRowPlacement(val startX: Int, val overflow: Boolean)

/**
 * 纯几何：整组宽度不超过封面宽度时居中；超过时贴封面左缘（startX=0）并标记 overflow。
 * 抽出来便于单测短歌名居中、刚好放下、超长贴左缘三种情况。
 */
internal fun titleRowPlacement(
    rowWidth: Int,
    waveWidth: Int,
    gap: Int,
    titleWidth: Int,
): TitleRowPlacement {
    val total = waveWidth + gap + titleWidth
    return if (total <= rowWidth) {
        TitleRowPlacement(startX = (rowWidth - total) / 2, overflow = false)
    } else {
        TitleRowPlacement(startX = 0, overflow = true)
    }
}
