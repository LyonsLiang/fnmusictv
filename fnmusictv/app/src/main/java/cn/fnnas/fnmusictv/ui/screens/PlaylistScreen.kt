package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.components.PlayPill
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.TrackListRow
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily

@Composable
fun PlaylistScreen(
    playlist: Playlist?,
    tracks: List<Track>,
    onPlay: (Int) -> Unit,
    onMore: () -> Unit = {},
    onRemove: (Track) -> Unit = {},
    // 详情页由 AppRoot 直接按参数渲染、不经过 PageWithNav，拿不到 vm；播放返回快照存在 AppViewModel，
    // 这里默认从当前 Activity 取与 AppRoot 同一个实例（AppRoot 的调用点无需改动）。
    vm: AppViewModel = viewModel(),
) {
    // 2026-12-19 从播放页返回：播放页是单屏切换，本页整体退出组合树；用离开前的快照直接初始化滚动位置，
    // 避免先画顶部再滚到位的窜动；焦点在下面的 LaunchedEffect 里还给点播的那一行。
    val returnSnap = remember(playlist?.guid) { vm.playerReturn?.takeIf { it.overlay == vm.overlay } }
    val scroll = rememberScrollState(initial = returnSnap?.offset ?: 0)
    val playFocus = remember { FocusRequester() }
    val rowFocus = remember(playlist?.guid, tracks.size) { List(tracks.size) { FocusRequester() } }
    val coverUrl = FnHttp.coverUrl(playlist?.coverId ?: tracks.firstOrNull()?.coverId, 800)

    // 从播放页返回：把焦点交回离开前点播的那一行（focusKey == null = 从「播放」钮进的播放页，落回按钮）。
    // 消费即清：清掉 VM 里的快照后，即使焦点重试期间用户离开再重进，也不会被旧快照抢焦点。
    LaunchedEffect(returnSnap) {
        val snap = returnSnap ?: return@LaunchedEffect
        if (vm.playerReturn === snap) vm.playerReturn = null
        val rowIndex = snap.focusKey?.let { key -> tracks.indexOfFirst { it.guid == key } } ?: -1
        val target = if (snap.focusKey == null) playFocus else rowFocus.getOrNull(rowIndex)
        if (target == null) return@LaunchedEffect
        // 等首帧布局/滚动初值落位后再聚焦（与资料库详情返回同一节奏），避免被默认焦点还原抢走。
        repeat(6) { attempt ->
            kotlinx.coroutines.delay(if (attempt == 0) 80 else 60)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF1C1C1D))) {
        Cover(coverUrl, Modifier.fillMaxSize(), targetPx = 640)
        Box(Modifier.fillMaxSize().background(Color(0xDC141415)))
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x99000000), Color(0xF0141415))))
        )
        Row(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(
                Modifier
                    .padding(start = 80.dp, top = 80.dp)
                    .size(730.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2C2C2E))
            ) {
                if (coverUrl != null) {
                    Cover(coverUrl, Modifier.fillMaxSize(), targetPx = 730)
                } else {
                    Box(Modifier.fillMaxSize().background(Color(0xFF3A3A3C)), contentAlignment = Alignment.Center) {
                        StretchedText("歌单", style = TextStyle(fontFamily = SfProFontFamily, fontSize = 60.sp, color = Color(0xFF8A8A8C)))
                    }
                }
            }
            Column(Modifier.width(1025.dp).padding(start = 85.dp, top = 88.dp, end = 30.dp)) {
                StretchedText(
                    playlist?.name ?: "歌单",
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 56.sp, lineHeight = 62.sp, color = Color.White, fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(12.dp))
                StretchedText(
                    "${tracks.size} 首歌曲",
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFF939395)),
                )
                Spacer(Modifier.height(30.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayPill(
                        onClick = {
                            // 点「播放」钮 = 从第一首起播；返回落回按钮本身，focusKey 记 null。
                            vm.playerReturn = PlayerReturn(vm.overlay, 0, scroll.value, null)
                            onPlay(0)
                        },
                        focusRequester = playFocus,
                    )
                    Spacer(Modifier.width(24.dp))
                    cn.fnnas.fnmusictv.ui.components.CircleIconButton(onClick = onMore) { color ->
                        cn.fnnas.fnmusictv.ui.components.FnIcons.More(26.dp, color)
                    }
                }
                Spacer(Modifier.height(32.dp))
                tracks.forEachIndexed { index, track ->
                    TrackListRow(
                        track = track,
                        index = index + 1,
                        showArtwork = true,
                        onRemove = { onRemove(track) },
                        focusRequester = rowFocus.getOrNull(index),
                        onClick = {
                            // 点播前记返回落点：当前滚动位置 + 点播的这一行（返回时焦点落回它）。
                            vm.playerReturn = PlayerReturn(vm.overlay, 0, scroll.value, track.guid)
                            onPlay(index)
                        },
                    )
                }
                if (tracks.isEmpty()) {
                    StretchedText(
                        "这个歌单还没有歌曲",
                        modifier = Modifier.padding(top = 20.dp),
                        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Color(0xFF9A9A9C)),
                    )
                }
                Spacer(Modifier.height(120.dp))
            }
        }
    }
}
