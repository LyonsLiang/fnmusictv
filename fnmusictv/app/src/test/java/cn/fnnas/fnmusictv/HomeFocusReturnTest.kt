package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.HomeData
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.screens.HomeCallbacks
import cn.fnnas.fnmusictv.ui.screens.HomeContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger

/**
 * 44.68 首页卡片焦点还原：从首页点开卡片后返回首页，焦点要回到刚才那张卡（而不是顶栏「主页」）。
 *
 * 可离线验证的部分：
 *  - 点 hero / 最近播放 / 最新发行 / 喜爱歌曲曲目卡时，先上报对应 key（`hero:<id>` / `recent:<guid>` /
 *    `new:<guid>` / `favorite:<guid>`），再调原有回调；
 *  - HomeContent 带 restoreFocusKey 进场时，处理完（成功还原 / 卡已不在首页数据 / 回退顶栏）会消费该 key，
 *    且不会重复消费；冷启动（restoreFocusKey=null）不会消费；
 *  - AppViewModel 契约：open（hero 打开根页路径）与 closeOverlay 不清 `homeReturnFocus`；
 *    selectNav / jumpToTopNav 清掉它。
 *
 * Robolectric 限制（同 ArtistPageLayoutTest / PlayerModesUiTest 的实测记录）：首页卡片是 clickable-only，
 * `FocusRequester.requestFocus()` 返回 false，无法观察「焦点真的落在卡片上」以及焦点回卡后触发的
 * focusSection/revealCard 滚动。这两项以真机遥控器验收为准：
 *   1) 点「为你精选」hero → 播放页 → 返回首页，焦点回到第一张 hero 卡且页面在顶部；
 *   2) 点「最近播放」/「最新发行」/「喜爱歌曲」里非首张卡 → 详情/播放 → 返回，焦点回原卡、
 *      页面滚到对应分区锚点、横向行滚到该卡；
 *   3) 顶栏切到资料库再切回主页 / 双击返回落顶栏 / 退出重登后，回首页焦点在顶栏「主页」，不还原卡片。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class HomeFocusReturnTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val recentAlbum = album("recent-1", "最近播放测试专辑")
    private val newAlbum = album("new-1", "最新发行测试专辑")
    private val favoriteTrack = track("favorite-1", "喜爱歌曲测试曲目", recentAlbum)

    private val testHome = MockData.home.copy(
        recentAlbums = listOf(recentAlbum),
        newAlbums = listOf(newAlbum),
        favorites = listOf(favoriteTrack),
        allTracks = listOf(favoriteTrack),
    )

    // ── 1) 点卡片上报 key（在原有回调之前） ────────────────────────────────────────────────────

    @Test
    fun clickingHeroCardReportsActivationKeyBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        mount(events = events)

        // 专属精选推荐第一张（testTag 由 HeroCardView 提供）。
        rule.onNodeWithTag("hero-0").performClick()
        advance(60)

        assertEquals(listOf("activated:hero:picks", "heroClick:0"), events)
    }

    @Test
    fun clickingRecentAlbumCardReportsActivationKeyBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        // 单独只留「最近播放」一张卡，卡片在首屏可见（Robolectric 下滚动后的卡片 performClick 点不到，
        // 点按语义用 OnClick 验证过；这里直接用可见卡片走真实 performClick）。
        mount(events = events, home = homeWith(recent = listOf(recentAlbum)))
        rule.onNodeWithText("最近播放测试专辑").performClick()
        advance(60)

        assertEquals(listOf("activated:recent:recent-1", "albumClick:recent-1"), events)
    }

    @Test
    fun clickingNewAlbumCardReportsActivationKeyBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        mount(events = events, home = homeWith(new = listOf(newAlbum)))
        rule.onNodeWithText("最新发行测试专辑").performClick()
        advance(60)

        assertEquals(listOf("activated:new:new-1", "albumClick:new-1"), events)
    }

    @Test
    fun clickingFavoriteTrackCardReportsActivationKeyBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        mount(events = events, home = homeWith(favorites = listOf(favoriteTrack)))
        rule.onNodeWithText("喜爱歌曲测试曲目").performClick()
        advance(60)

        assertEquals(listOf("activated:favorite:favorite-1", "trackClick:favorite-1"), events)
    }

    // ── 2) 待还原 key 的消费 ──────────────────────────────────────────────────────────────────

    @Test
    fun existingCardRestoreKeyIsConsumedOnce() {
        val consumed = AtomicInteger(0)
        mount(restoreFocusKey = "recent:recent-1", consumed = consumed)
        // 6 次卡片重试（80 + 60×5）后回退顶栏；Robolectric 里顶栏也持不了焦，循环最多 12×150ms。
        advance(2_800)

        assertEquals("待还原 key 应被消费且只消费一次", 1, consumed.get())
        // 页面仍正常渲染（还原失败回退顶栏不应影响首页内容）。
        rule.onNodeWithTag("hero-0").assertExists()
        rule.onNodeWithText("最近播放测试专辑").assertExists()
    }

    @Test
    fun missingCardRestoreKeyIsConsumedAndFallsBack() {
        val consumed = AtomicInteger(0)
        mount(restoreFocusKey = "favorite:gone", consumed = consumed)
        advance(2_800)

        assertEquals("卡已不在首页数据时也要消费掉待还原 key（回退顶栏）", 1, consumed.get())
        rule.onNodeWithTag("hero-0").assertExists()
    }

    @Test
    fun coldStartWithoutRestoreKeyDoesNotConsume() {
        val consumed = AtomicInteger(0)
        mount(restoreFocusKey = null, consumed = consumed)
        advance(2_800)

        assertEquals("首次冷启动没有待还原 key，不应调用 onRestoreFocusConsumed", 0, consumed.get())
        rule.onNodeWithTag("hero-0").assertExists()
    }

    // ── 3) AppViewModel：哪些路径清 / 不清 homeReturnFocus ────────────────────────────────────

    @Test
    fun appViewModelKeepsOrClearsHomeReturnFocusPerContract() {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问 NAS（与 LyricsToggleViewModelTest 同法）。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("token")
            .remove("server")
            .commit()
        val vm = AppViewModel(app)
        try {
            // 首页 hero「最近播放 / 最新发行」→ vm.open(Overlay.*)：打开根页前刚设置的 key 不能丢。
            vm.homeReturnFocus = "hero:new"
            vm.open(Overlay.NewReleases)
            assertEquals(
                "open（hero 打开根页）不能清掉待还原 key",
                "hero:new",
                vm.homeReturnFocus,
            )

            // 顶栏换根：待还原 key 作废（与 libraryFocusKey / playerReturn 同类清理）。
            vm.homeReturnFocus = "recent:recent-1"
            vm.selectNav(NavTarget.Library)
            assertNull("selectNav 要清掉待还原 key", vm.homeReturnFocus)

            // 双击返回落顶栏：落点是顶栏，不能再把焦点抢回卡片。
            vm.homeReturnFocus = "new:new-1"
            vm.jumpToTopNav()
            assertNull("jumpToTopNav 要清掉待还原 key", vm.homeReturnFocus)

            // 关闭 overlay 回首页是还原路径，不能清；把首页刷新节流时间设为 now，避免单测发起网络刷新。
            val lastHomeRefresh = AppViewModel::class.java
                .getDeclaredField("lastHomeRefresh")
                .apply { isAccessible = true }
            lastHomeRefresh.setLong(vm, System.currentTimeMillis())
            vm.homeReturnFocus = "favorite:favorite-1"
            vm.open(Overlay.Library)
            vm.closeOverlay()
            assertNull("closeOverlay 后应回到首页", vm.overlay)
            assertEquals(
                "closeOverlay（关闭 overlay 回首页）不能清掉待还原 key",
                "favorite:favorite-1",
                vm.homeReturnFocus,
            )
        } finally {
            vm.player.player.release()
        }
    }

    // ── 工具 ──────────────────────────────────────────────────────────────────────────────────

    private fun mount(
        home: HomeData = testHome,
        restoreFocusKey: String? = null,
        consumed: AtomicInteger? = null,
        events: MutableList<String>? = null,
    ) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            HomeContent(
                home = home,
                selectedNav = NavTarget.Home,
                callbacks = HomeCallbacks(
                    onHeroClick = { events?.add("heroClick:$it") },
                    onAlbumClick = { events?.add("albumClick:${it.guid}") },
                    onAlbumPlay = { events?.add("albumPlay:${it.guid}") },
                    onTrackClick = { events?.add("trackClick:${it.guid}") },
                    onNavSelect = { events?.add("nav:$it") },
                    onHomeCardActivated = { events?.add("activated:$it") },
                ),
                restoreFocusKey = restoreFocusKey,
                onRestoreFocusConsumed = { consumed?.incrementAndGet() },
            )
        }
        advance(600)
    }

    /** 同时推进 Robolectric 主线程时钟（delay）与 Compose 帧时钟（重组/布局/动画）。 */
    private fun advance(ms: Long) {
        var remaining = ms
        while (remaining > 0) {
            val step = minOf(remaining, 50L)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(step))
            rule.mainClock.advanceTimeBy(step)
            rule.waitForIdle()
            remaining -= step
        }
    }

    /** 只保留指定行、其余行清空的首页数据：让目标卡片在首屏可见，避免依赖 Robolectric 的滚动点按。 */
    private fun homeWith(
        recent: List<Album> = emptyList(),
        new: List<Album> = emptyList(),
        favorites: List<Track> = emptyList(),
    ) = testHome.copy(
        heroCards = emptyList(),
        recentAlbums = recent,
        newAlbums = new,
        favorites = favorites,
        allTracks = favorites,
    )

    private fun album(guid: String, name: String) = Album(
        guid = guid,
        name = name,
        coverId = null,
        releaseDate = "2003",
        artists = emptyList(),
        trackCount = 1,
        createdAt = 0L,
    )

    private fun track(guid: String, title: String, album: Album?) = Track(
        guid = guid,
        title = title,
        coverId = null,
        album = album,
        artists = emptyList(),
        durationMs = 200_000L,
        trackNo = 1,
        discNo = 1,
        isFavorite = true,
    )
}
