package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * 歌词行容器：只负责透明度 / 模糊 / 点击 / 聚焦。
 *
 * 为什么 1.06 的拉丁拉伸不放在这一层：本容器同时包住主行与译文行，而两者的语言可能不同
 * （英文主行 + 中文译文），必须各判各的；若按主行文本把整个 item 一起拉，中文译文也会被拉宽 6%。
 * 行级拉伸由 [KaraokeLineText] / [SyncedLineText] 在各自的主行 / 译文行文本容器上应用
 * （`StretchLatinLayout` / `StretchedText`），本层不改任何几何。
 */
@Composable
fun LyricsLineItem(
    isFocused: Boolean,
    isRightAligned: Boolean,
    onLineClicked: () -> Unit,
    onLinePressed: () -> Unit,
    blurRadius: () -> Float,
    modifier: Modifier = Modifier,
    activeAlpha: Float = 1f,
    inactiveAlpha: Float = 0.4f,
    blendMode: BlendMode = BlendMode.SrcOver,
    isInteractive: Boolean = true,
    content: @Composable () -> Unit
) {
    val alphaState by animateFloatAsState(
        targetValue = if (isFocused) activeAlpha else inactiveAlpha,
        label = "alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                // 非当前行不再缩到 0.98（Xbox 版 Apple Music 的下一行与当前行同字号、同基线网格）。
                // 缩放在 transformOrigin=底边时会把整行向下推 ~2% 行高（4 行块 ≈ 10px），
                // 让「译文 → 下一行」的间距和实测对不上；去掉后位置就是布局算出来的值。
                alpha = alphaState
                this.blendMode = blendMode

                val radius = blurRadius()
                if (radius > 0f) {
                    renderEffect = BlurEffect(
                        radiusX = radius,
                        radiusY = radius,
                        edgeTreatment = TileMode.Clamp
                    )
                }

                // 只有真的需要隔离渲染时才强制离屏：模糊（renderEffect）或非 SrcOver
                // 混合。稳态下（useBlurEffect = false 且 blendMode = SrcOver，本项目播放页
                // 正是如此）这里原本是无条件 Offscreen —— 那会给**每一行**歌词都挂一个
                // 离屏层，而这个层又嵌在 LazyColumn 自己的离屏层内部，形成嵌套离屏。
                // 在 tile-based GPU 上，每次离屏都要把 tile memory 存回再读入，
                // 嵌套离屏尤其昂贵；Auto 会让 HWUI 在不需要时直接内联绘制。
                compositingStrategy =
                    if (radius > 0f || blendMode != BlendMode.SrcOver) {
                        CompositingStrategy.Offscreen
                    } else {
                        CompositingStrategy.Auto
                    }
            }
            .then(
                if (isInteractive) Modifier.clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        onClick = onLineClicked,
                        onLongClick = onLinePressed
                    )
                else Modifier
            )

    ) {
        content()
    }
}
