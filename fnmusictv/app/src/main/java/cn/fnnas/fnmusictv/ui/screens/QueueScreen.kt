package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.FocusableSurface
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.TrackListRow
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily

@Composable
fun QueueScreen(
    queue: List<Track>,
    currentIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(Color(0xFF1C1C1D))) {
        val cover = FnHttp.coverUrl(queue.getOrNull(currentIndex)?.coverId, 800)
        Cover(cover, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop, targetPx = 640)   // 背景层
        Box(Modifier.fillMaxSize().background(Color(0xE0141415)))
        Column(Modifier.fillMaxSize().padding(start = 80.dp, end = 80.dp, top = 120.dp)) {
            StretchedText(
                "播放队列",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 56.sp, color = Color.White, fontWeight = FontWeight.Bold),
            )
            Spacer(Modifier.height(8.dp))
            StretchedText(
                "共 ${queue.size} 首 · 当前第 ${(currentIndex + 1).coerceAtLeast(1)} 首",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFA8A8AA)),
            )
            Spacer(Modifier.height(28.dp))
            if (queue.isEmpty()) {
                StretchedText("队列是空的", style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Color(0xFF9A9A9C)))
                return@Column
            }
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                queue.forEachIndexed { index, track ->
                    QueueRow(
                        track = track,
                        index = index,
                        playing = index == currentIndex,
                        onClick = { onSelect(index) },
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun QueueRow(track: Track, index: Int, playing: Boolean, onClick: () -> Unit) {
    FocusableSurface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(86.dp),
        focusScale = 1.01f,
    ) { focused ->
        Row(
            Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    when {
                        playing -> Color(0xFF3E3235)
                        focused -> Color(0xFF3E3E40)
                        else -> Color(0x33FFFFFF)
                    }
                )
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(60.dp).clip(RoundedCornerShape(6.dp))) {
                Cover(FnHttp.coverUrl(track.coverId, 200), Modifier.fillMaxSize(), targetPx = 160)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                StretchedText(
                    track.title,
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 26.sp,
                        color = if (playing) Color(0xFFFF8A80) else Color.White,
                        fontWeight = if (playing) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                StretchedText(
                    track.artistLine,
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFFA4A4A6)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StretchedText(
                track.durationText,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF9A9A9C)),
            )
        }
    }
}
