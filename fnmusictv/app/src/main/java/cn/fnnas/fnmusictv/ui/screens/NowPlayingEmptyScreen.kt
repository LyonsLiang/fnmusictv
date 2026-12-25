package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.ui.theme.Palette

/*
 * 「正在播放」空态页的版式数值：来自 `am素材/没有歌曲播放时的“正在播放”页`
 * （1920×1080 截图逐像素实测，应用内 1dp = 1px，所以下面就是像素值）。
 *
 * 面板：x 628–1291 / y 213–876 → 664×664，水平居中（中心 x = 960），圆角 ≈14；
 * 填充 #1A1A1A；音符墨迹 225×277 @ (847,406)，相对面板正好居中，颜色 #2F2F2F。
 */
private val PanelTop = 213.dp
private val PanelSize = 664.dp
private val PanelRadius = 14.dp
private val NoteWidth = 225.dp
private val NoteHeight = 277.dp
private val PanelFill = Color(0xFF1A1A1A)

/**
 * 没有歌曲播放时的「正在播放」页：只有居中占位板 + 音符，没有任何文字。
 * 外层由 `PageWithNav` 提供顶栏（「正在播放」处于选中态）。
 */
@Composable
fun NowPlayingEmptyScreen() {
    Box(Modifier.fillMaxSize().background(Palette.Bg)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = PanelTop)
                .size(PanelSize)
                .clip(RoundedCornerShape(PanelRadius))
                .background(PanelFill),
            contentAlignment = Alignment.Center,
        ) {
            // 音符位图就是参考图里抠出的那张（225×277），按 1:1 像素摆放，不缩放。
            Image(
                painter = painterResource(R.drawable.nowplaying_note),
                contentDescription = null,
                modifier = Modifier.size(width = NoteWidth, height = NoteHeight),
            )
        }
    }
}
