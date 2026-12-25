package cn.fnnas.fnmusictv.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.player.PlayerFontFamily
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily

/**
 * 曲目行。
 *
 * 尺寸取自参考图（1920×1080，1dp = 1px；参考图实测，2026-12-18 校正）：
 * - 行高 110，行内高亮条高 **94**（= 行高 − 上下各 8，与资料库歌曲行 84→68 同一规律）、圆角 12、填充 #3E3E3E；
 * - 高亮条：左缘比内容列缩进 13（x=866）、右缘到内容列尾（x=1869）——参考图实测；
 *   时长字形右缘距内容列尾 31px（≈16dp@2x），修掉「时间贴胶囊右缘」；
 * - 序号槽：左内边距 37、宽 50、居中（中心 x=915）；标题字形 x=953（缩进 99）；
 * - 序号 / 标题 / 时长：**PingFang Medium 31sp**（参考图实测：标题 4 字 121×29、时长 65×22~23、
 *   序号 14×22；系统字体 Roboto/Noto 的 24sp 只有 44×17 / 17 高，且数字只有 0.55em 宽，对不上；
 *   PingFang Medium 31sp 实测渲染 121×29 / 62×23，与参考一致）；
 * - 聚焦行用播放三角替换序号（30dp，参考图 21×22），标题变白 Medium。
 */
@Composable
fun TrackListRow(
    track: Track,
    index: Int,
    showArtwork: Boolean = false,
    isCurrent: Boolean = false,
    onFocused: () -> Unit = {},
    onRemove: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val highlight by animateColorAsState(
        targetValue = if (focused) Color(0xFF3E3E3E) else Color.Transparent,
        animationSpec = tween(120),
        label = "rowBg",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(110.dp),
    ) {
        // 高亮条：左缘比内容列缩进 13（参考图实测 x=866 = 853+13），右缘到内容列尾 1869；
        // 高 94（行高 110，上下各留 8，与资料库歌曲行 84→68 一致）
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 13.dp)
                .height(94.dp)
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(12.dp))
                .background(highlight)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .height(94.dp)
                .align(Alignment.CenterStart)
                // 左 37 / 右 30：参考图实测序号中心 x=915、标题字形 x=953、时长字形右缘 x=1838
                // （右缘距行尾 31px ≈ 16dp@2x）；高亮条本身铺满整列
                .padding(start = 37.dp, end = 30.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(50.dp), contentAlignment = Alignment.Center) {
                if (focused) {
                    FnIcons.Play(30.dp, Color.White)
                } else if (isCurrent) {
                    // 当前播放：小圆点 + 三根跳动条（参考图 04 的「季候风」行）
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(5.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF9A9A9C)))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.width(3.dp).height(8.dp).background(Color(0xFF9A9A9C)))
                        Spacer(Modifier.width(2.dp))
                        Box(Modifier.width(3.dp).height(13.dp).background(Color(0xFF9A9A9C)))
                        Spacer(Modifier.width(2.dp))
                        Box(Modifier.width(3.dp).height(6.dp).background(Color(0xFF9A9A9C)))
                    }
                } else {
                    StretchedText(
                        index.toString(),
                        style = TextStyle(fontSize = 31.sp, color = Color(0xFF8E8E90), fontFamily = PlayerFontFamily),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            if (showArtwork) {
                cn.fnnas.fnmusictv.data.Cover(
                    cn.fnnas.fnmusictv.data.FnHttp.coverUrl(track.coverId, 200),
                    Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)),
                    targetPx = 160,
                )
                Spacer(Modifier.width(20.dp))
            }
            StretchedText(
                track.title,
                style = TextStyle(
                    fontSize = 31.sp,
                    color = if (focused) Color.White else Color(0xFFEDEDED),
                    fontWeight = if (focused) FontWeight.Medium else FontWeight.Normal,
                    fontFamily = PlayerFontFamily,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (focused && onRemove != null) {
                StretchedText(
                    "移除",
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .clickable { onRemove() },
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFFF8A80)),
                )
            } else if (track.durationMs > 0) {
                StretchedText(
                    track.durationText,
                    style = TextStyle(fontSize = 31.sp, color = Color(0xFF8E8E90), fontFamily = PlayerFontFamily),
                )
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onClick)
        )
    }
}
