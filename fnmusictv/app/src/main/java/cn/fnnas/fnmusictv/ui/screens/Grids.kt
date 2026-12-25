package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.MediaCard
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlinx.coroutines.delay

@Composable
fun PageTitle(text: String) {
    StretchedText(
        text,
        modifier = Modifier.padding(start = 80.dp, top = 150.dp, bottom = 26.dp),
        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 52.sp, lineHeight = 58.sp, color = Color.White, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun FocusFirst(index: Int, requester: FocusRequester) {
    LaunchedEffect(index) {
        if (index == 0) {
            delay(60)
            runCatching { requester.requestFocus() }
        }
    }
}

@Composable
fun AlbumGrid(albums: List<Album>, onOpen: (Album) -> Unit, topPadding: Int = 0, upFocus: FocusRequester? = null, firstFocus: FocusRequester? = null) {
    // 卡片聚焦放大只改绘制、不改布局槽，而 LazyVerticalGrid 会按自身边界裁剪 →
    // 第一排卡片放大后顶部被切。做法：网格整体不位移，把预留做进 contentPadding，
    // 卡片比网格边界低 topReserve，放大那一圈（约 13px）就落在网格内部，绝不会被裁。
    val topReserve = 24
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 80.dp, end = 40.dp, top = (topPadding + topReserve).dp, bottom = 80.dp),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
        verticalArrangement = Arrangement.spacedBy(46.dp),
    ) {
        itemsIndexed(albums, key = { _, item -> item.guid }) { index, album ->
            val requester = remember(album.guid) { FocusRequester() }
            // 不自动抢焦点：进入「新发现」时焦点留在顶栏那一项（滑块保留），按 ↓ 才进网格。
            // 但**必须**把页面级首个焦点目标挂到第一张卡上，否则顶栏的 ↓ 没有落点（PageWithNav 的 downFocus）。
            MediaCard(
                title = album.name,
                subtitle = album.artistLine,
                imageUrl = FnHttp.coverUrl(album.coverId, 600),
                focusRequester = if (index == 0 && firstFocus != null) firstFocus else requester,
                upFocus = if (index < 5) upFocus else null,
                onClick = { onOpen(album) },
            )
        }
    }
}

@Composable
fun ArtistGrid(artists: List<Artist>, onOpen: (Artist) -> Unit, topPadding: Int = 0) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 80.dp, end = 40.dp, top = topPadding.dp, bottom = 80.dp),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
        verticalArrangement = Arrangement.spacedBy(46.dp),
    ) {
        itemsIndexed(artists, key = { _, item -> item.guid }) { index, artist ->
            val requester = remember(artist.guid) { FocusRequester() }
            FocusFirst(index, requester)
            MediaCard(
                title = artist.name,
                subtitle = "${artist.albumCount} 张专辑 · ${artist.trackCount} 首歌曲",
                imageUrl = FnHttp.coverUrl(artist.coverId, 600),
                focusRequester = requester,
                onClick = { onOpen(artist) },
            )
        }
    }
}

@Composable
fun PlaylistGrid(playlists: List<Playlist>, onOpen: (Playlist) -> Unit, topPadding: Int = 0) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 80.dp, end = 40.dp, top = topPadding.dp, bottom = 80.dp),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
        verticalArrangement = Arrangement.spacedBy(46.dp),
    ) {
        itemsIndexed(playlists, key = { _, item -> item.guid }) { index, playlist ->
            val requester = remember(playlist.guid) { FocusRequester() }
            FocusFirst(index, requester)
            MediaCard(
                title = playlist.name,
                subtitle = if (playlist.trackCount > 0) "${playlist.trackCount} 首歌曲" else "歌单",
                imageUrl = FnHttp.coverUrl(playlist.coverId, 600),
                focusRequester = requester,
                onClick = { onOpen(playlist) },
            )
        }
    }
}

@Composable
fun TrackGrid(tracks: List<Track>, onPlay: (Track) -> Unit, topPadding: Int = 0) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 80.dp, end = 40.dp, top = topPadding.dp, bottom = 80.dp),
        horizontalArrangement = Arrangement.spacedBy(38.dp),
        verticalArrangement = Arrangement.spacedBy(46.dp),
    ) {
        itemsIndexed(tracks, key = { _, item -> item.guid }) { index, track ->
            val requester = remember(track.guid) { FocusRequester() }
            FocusFirst(index, requester)
            MediaCard(
                title = track.title,
                subtitle = track.artistLine,
                imageUrl = FnHttp.coverUrl(track.coverId, 600),
                focusRequester = requester,
                onClick = { onPlay(track) },
            )
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        StretchedText(text, style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Palette.TextSecondary))
    }
}

@Composable
fun TabRow(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.padding(start = 80.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        tabs.forEachIndexed { index, label ->
            cn.fnnas.fnmusictv.ui.components.FnButton(
                label = label,
                primary = index == selected,
                onClick = { onSelect(index) },
            )
        }
    }
}
