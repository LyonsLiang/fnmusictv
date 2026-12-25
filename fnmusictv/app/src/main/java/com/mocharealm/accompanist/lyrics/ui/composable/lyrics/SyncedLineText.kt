package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.player.LYRIC_STROKE_PX
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine

@Composable
fun SyncedLineText(
    line: SyncedLine,
    isLineRtl: Boolean,
    textStyle: TextStyle,
    textColor: Color,
    isFocused: Boolean = true,
    modifier: Modifier = Modifier,
    showTranslation: Boolean = true,
    lineVerticalPadding: Dp = 12.dp,
    fakeBold: Boolean = true,
) {
    // 行级 LRC 回落（拿不到在线逐字 YRC 时）也要和逐字路径（KaraokeLineText）同一套版式：
    // 行块上下内边距用外部传入的 lineVerticalPadding（当前 = 42）、横向 32、
    // 主行与译文之间 4px、译文与未唱尾部同一个灰（0.28 白）。否则断网回落时歌词会整体错位。
    val mainTextAlign = if (isLineRtl) TextAlign.End else TextAlign.Start
    // 行级 LRC 回落：非当前行主行也要压到 28% 白（与逐字路径的未唱 / 下一行一致），
    // 否则所有未播放行都会全白 = 「错误高亮」。译文始终 28%。
    //
    // 注意：需要描边（fakeBold）的行，28% 必须加在「描边 + 填充」两层**外面**
    // （整层 graphicsLayer alpha），不能把半透明颜色分别喂给两层 Text。2026-12-21
    // 真机/离屏复现：在 KaraokeLyricsView 的 LazyColumn 里，描边层存在时半透明的填充层
    // 会被吞掉（只剩 28% 的描边 → 空心字；单个 Text 用 drawText 先描边再填充也一样）。
    // 把颜色改成不透明、再整层压到 0.28 才同时保住描边和填充。纯拉丁行本来就不描边，
    // 仍直接用半透明颜色，免受额外离屏层。
    val needLayerAlpha = fakeBold && !isFocused
    val mainColor = if (needLayerAlpha) textColor else textColor.copy(alpha = if (isFocused) 1f else 0.28f)
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = lineVerticalPadding, horizontal = 32.dp),
        horizontalAlignment = if (isLineRtl) Alignment.End else Alignment.Start
    ) {
        // 主行加粗（LRC 回落路径）：叠图实测 Xbox（SF Pro Bold）的歌词比咱们细，
        // 所以中文 / 混排行用「描边 + 填充」合成 Bold（纯拉丁行已用 SF Pro Bold 700）：
        // 在填充层下面叠一层同文、同色、同 style 的描边层（style 仅多一个 drawStyle = Stroke），
        // 两层重叠后得到 fill + stroke 的加粗效果。
        // 两层都用 StretchedText，按相同约束测量；Box 内两层都从左上角对齐，字形位置完全一致。
        // 只加粗主行；下方译文行保持普通 StretchedText，不描边。
        Box(
            modifier = Modifier.graphicsLayer {
                alpha = if (needLayerAlpha) 0.28f else 1f
            },
            contentAlignment = Alignment.TopStart
        ) {
            // 描边层只用于中文 / 混排行模拟 Bold；纯拉丁行已用 SF Pro Bold（700），不叠描边。
            if (fakeBold) {
                // 描边层在下（先画）、填充层在上（后画）：同色，填充盖住描边的内半边，
                // 只留下笔画外侧各 0.8px 的厚度，和逐字 Canvas 路径的描边效果一致。
                StretchedText(
                    text = line.content,
                    style = textStyle.copy(
                        drawStyle = Stroke(width = LYRIC_STROKE_PX, join = StrokeJoin.Round)
                    ),
                    color = mainColor,
                    textAlign = mainTextAlign,
                )
            }
            StretchedText(
                text = line.content,
                // 显式 Fill：避免复用文本布局画笔时残留描边的 STROKE 样式。
                style = textStyle.copy(drawStyle = Fill),
                color = mainColor,
                textAlign = mainTextAlign,
            )
        }
        // 译文小歌词：渐显/渐隐 0.5s（电视缩放后）+ 纵向收展。4dp 行距包在译文块里，
        // 避免隐藏后 Column 的 spacedBy 多留一截空隙；隐藏时 AnimatedVisibility 为零高。
        line.translation?.let { translation ->
            AnimatedLyricTranslation(visible = showTranslation) {
                StretchedText(
                    text = translation,
                    color = textColor.copy(alpha = 0.28f),
                    textAlign = mainTextAlign,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
