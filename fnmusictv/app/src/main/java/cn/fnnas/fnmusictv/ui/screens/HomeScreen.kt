package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.runtime.Composable
import cn.fnnas.fnmusictv.data.HeroAction
import cn.fnnas.fnmusictv.data.HeroCard
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.components.NavTarget

@Composable
fun HomeScreen(vm: AppViewModel) {
    val home = vm.home ?: return
    HomeContent(
        home = home,
        selectedNav = NavTarget.Home,
        navFocusTick = vm.navFocusTick,
        restoreFocusKey = vm.homeReturnFocus,
        onRestoreFocusConsumed = { vm.homeReturnFocus = null },
        callbacks = HomeCallbacks(
            onHeroClick = { index ->
                val card: HeroCard? = home.heroCards.getOrNull(index)
                when (val action = card?.action) {
                    is HeroAction.PlayTracks -> vm.play(action.tracks, title = card.title)
                    // 「喜爱歌曲」卡：直接播放我的星标歌曲（空列表时 vm.play 不做任何事）。
                    HeroAction.OpenFavorites -> vm.play(home.favorites, title = card.title)
                    HeroAction.OpenRecent -> vm.open(Overlay.Library)
                    HeroAction.OpenNew -> vm.open(Overlay.NewReleases)
                    is HeroAction.OpenAlbum -> vm.openAlbum(action.album.guid)
                    is HeroAction.OpenArtist -> vm.openArtist(action.artist.guid)
                    null -> Unit
                }
            },
            onAlbumClick = { album -> vm.openAlbum(album.guid) },
            onAlbumPlay = { album -> vm.recentAlbumTracks(album) },
            onTrackClick = { track ->
                vm.play(
                    home.favorites,
                    home.favorites.indexOf(track).coerceAtLeast(0),
                    title = "喜爱歌曲",
                )
            },
            onNavSelect = { target ->
                when (target) {
                    NavTarget.Home -> Unit
                    NavTarget.New -> vm.selectNav(NavTarget.New)
                    NavTarget.Library -> vm.selectNav(NavTarget.Library)
                    NavTarget.NowPlaying -> vm.selectNav(NavTarget.NowPlaying)
                    NavTarget.Search -> vm.selectNav(NavTarget.Search)
                    NavTarget.Settings -> vm.selectNav(NavTarget.Settings)
                }
            },
            onHomeCardActivated = { key -> vm.homeReturnFocus = key },
        ),
    )
}
