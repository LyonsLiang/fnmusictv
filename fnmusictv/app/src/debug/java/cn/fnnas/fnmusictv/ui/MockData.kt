package cn.fnnas.fnmusictv.ui

import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.HeroAction
import cn.fnnas.fnmusictv.data.HeroCard
import cn.fnnas.fnmusictv.data.HeroStyle
import cn.fnnas.fnmusictv.data.HomeData
import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.Track

/** 截图测试与预览用的固定数据（不联网）。 */
object MockData {

    private fun artist(name: String) = Artist("a-" + name, name, null)

    private fun album(name: String, artistName: String, tracks: Int = 10) = Album(
        guid = "al-" + name,
        name = name,
        coverId = null,
        releaseDate = "2003",
        artists = listOf(artist(artistName)),
        trackCount = tracks,
        createdAt = 0L,
    )

    private fun track(title: String, artistName: String, albumName: String) = Track(
        guid = "t-" + title,
        title = title,
        coverId = null,
        album = album(albumName, artistName),
        artists = listOf(artist(artistName)),
        durationMs = 245000,
        trackNo = 1,
        discNo = 1,
        isFavorite = true,
    )

    private val albumNames = listOf(
        "An Evening with Silk Sonic" to "Bruno Mars、Anderson .Paak",
        "执迷不悔 (Remastered 2019)" to "王菲",
        "黑色柳丁" to "陶喆",
        "Soul Power (現場原音專輯)" to "陶喆",
        "David Tao: Love Songs" to "陶喆",
        "Dawn FM (Alternate World)" to "The Weeknd",
        "Sing to the Moon" to "Laura Mvula",
        "跟着感觉走" to "张震岳",
        "林忆莲" to "林忆莲",
        "You Are My Sunshine" to "YinQiao",
    )

    private val trackNames = listOf(
        "月亮代表谁的心" to "陶喆",
        "普通朋友" to "陶喆",
        "Melody" to "陶喆",
        "沙滩" to "乐之路",
        "爱过我的每一天" to "林忆莲",
        "红粉菲菲" to "王菲",
        "季候风" to "王菲",
        "搬家" to "张震岳",
        "答案" to "张震岳",
        "跟著感觉走" to "张震岳",
    )

    val home: HomeData = run {        val recent = albumNames.map { album(it.first, it.second) }
        val newest = albumNames.reversed().map { album(it.first, it.second) }
        val favorites = trackNames.map { track(it.first, it.second, "喜爱歌曲") }
        HomeData(
            heroCards = listOf(
                HeroCard(
                    id = "picks",
                    label = "专属推荐",
                    title = "为你精选",
                    subtitle = "20 首随机歌曲",
                    images = emptyList(),
                    style = HeroStyle.FullBleed,
                    accent = 0xFFD3512F.toInt(),
                    action = HeroAction.PlayTracks(favorites),
                    bgRes = R.drawable.home_hero_bg,
                ),
                HeroCard(
                    id = "favorites",
                    label = "由你制作",
                    title = "喜爱歌曲",
                    subtitle = "所有激励你追逐梦想的歌曲。",
                    images = emptyList(),
                    style = HeroStyle.Editorial,
                    accent = 0xFFE23B3B.toInt(),
                    action = HeroAction.OpenFavorites,
                    artRes = R.drawable.home_star_art,
                ),
                HeroCard(
                    id = "artistMore",
                    label = "更多王靖雯的作品",
                    title = "执迷不悔",
                    subtitle = "王靖雯",
                    images = emptyList(),
                    style = HeroStyle.CoverPanel,
                    accent = 0xFFB5B5B5.toInt(),
                    action = HeroAction.OpenArtist(artist("王靖雯")),
                ),
                HeroCard(
                    id = "artists",
                    label = "莫文蔚参与的作品",
                    title = "莫文蔚与类似艺人",
                    subtitle = "",
                    images = emptyList(),
                    style = HeroStyle.Artists,
                    accent = 0xFF1B5B86.toInt(),
                    action = HeroAction.OpenArtist(artist("莫文蔚")),
                ),
                HeroCard(
                    id = "new",
                    label = "最新发行",
                    title = "新入库专辑",
                    subtitle = "执迷不悔 (Remastered 2019)",
                    images = emptyList(),
                    style = HeroStyle.FullBleed,
                    accent = 0xFF2E6D8C.toInt(),
                    action = HeroAction.OpenNew,
                ),
            ),
            recentAlbums = recent,
            newAlbums = newest,
            favorites = favorites,
            allTracks = favorites,
        )
    }

    val sampleArtist = Artist("artist-1", "陶喆", null, trackCount = 10, albumCount = 3)

    val tracks: List<Track> = trackNames.mapIndexed { index, pair ->
        Track(
            guid = "t-$index",
            title = pair.first,
            coverId = null,
            album = album("执迷不悔 (Remastered 2019)", "王菲"),
            artists = listOf(artist(pair.second)),
            durationMs = 274_000L + index * 7_000,
            trackNo = index + 1,
            discNo = 1,
            isFavorite = index < 3,
            codec = "flac",
            bitrate = 1_804_725,
            sampleRate = 48_000,
            bitDepth = 24,
            channels = 2,
        )
    }

    val lyrics: List<LyricLine> = listOf(
        LyricLine(13_230, "我的情也真 我的愛也那麼真"),
        LyricLine(28_500, "月亮代表我的心"),
        LyricLine(45_000, "你問我愛你有多深"),
        LyricLine(62_000, "我愛你有幾分"),
        LyricLine(78_000, "我的情也真 我的愛也那麼真"),
        LyricLine(95_000, "月亮代表我的心 Oh, yeah"),
        LyricLine(112_000, "月亮"),
        LyricLine(129_000, "輕輕的一個吻"),
    )

    /** 与 `_ref_shots/11-player.png` 同曲同页，用来逐像素比对版式（封面用 NAS 上的真实封面）。 */
    val referenceTrack: Track = Track(
        guid = "t-reference",
        title = "跟着感觉走",
        coverId = "track_c35a4f8f97714776ac3b4330b6bc8028",
        album = album("跟着感觉走", "张震岳"),
        artists = listOf(artist("张震岳")),
        durationMs = 228_000,
        trackNo = 1,
        discNo = 1,
        isFavorite = false,
        codec = "flac",
        bitrate = 1_411_200,
        sampleRate = 44_100,
        bitDepth = 16,
        channels = 2,
    )

    val referenceLyrics: List<LyricLine> = listOf(
        LyricLine(0, "跟着感觉走 - 张震岳"),
        LyricLine(12_000, "快乐 要自己去找寻"),
        LyricLine(24_000, "别抱怨这世界 总是在亏欠你"),
        LyricLine(36_000, "感觉 对了就走下去"),
        LyricLine(48_000, "跟着感觉走 紧抓住梦的手"),
    )
}
