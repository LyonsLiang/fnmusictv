package cn.fnnas.fnmusictv

import android.os.Looper
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.FnSession
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.PlayerInfoRestore
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.player.PlayerInfoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * 2026-12-31 播放页「简介」跳转 + 返回恢复信息卡：AppViewModel 契约（impl-plan §0.8 / §3.5）。
 *
 * 只读公开状态断言（vm.overlay / vm.openPlayer / vm.playerInfoRestore / vm.homeReturn），
 * 私有 `infoReturn` 通过「之后从同一详情返回是否还会恢复信息卡」的行为来验证。
 *
 * 覆盖：
 *  - openAlbumFromInfo / openArtistFromInfo：先离开播放页（openPlayer=false）、overlay 为目标详情；
 *    back() 回到播放页并恢复信息卡（openPlayer=true、overlay 还原、playerInfoRestore.focus 正确）；
 *  - 播放页压在专辑页上时（overlay != null），信息卡打开专辑再返回，overlay 还原为下面那层专辑；
 *  - 嵌套：信息卡→专辑→艺人→back 回专辑（不恢复）→back 回信息卡；
 *    信息卡→艺人→专辑→back→back；
 *    以及「简介→专辑 A→艺人 B→从 B 再进同一张专辑 A」：overlay 等于目标但更深，先正常退到 B，
 *    退到原始那一层 A 才恢复信息卡（depth 判定，不误触发）；
 *  - 清理：closeOverlay / goHomeByNav / jumpToTopNav / selectNav（Library 与 NowPlaying 早退分支）/
 *    open / play 后 infoReturn 被清掉——之后正常打开同一详情再返回，不再恢复信息卡、openPlayer 不置 true；
 *  - 正常 play() 后 playerInfoRestore 为 null；
 *  - 常规 openAlbum（非简介）的 back 行为不变；
 *  - 空 guid 的 openXxxFromInfo 是 no-op（不留下 infoReturn）。
 *
 * 与 HomeFocusReturnTest 的 VM 段同一套隔离方式：清掉会话（不访问 NAS）、FnSession.baseUrl 指向
 * 本机不可达端口让详情/播放请求快速失败、finally 里排空主线程并 release ExoPlayer。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayerInfoViewModelTest {

    // ── 1) 从信息卡打开专辑 / 艺人，back 恢复 ───────────────────────────────────────────────────

    @Test
    fun openAlbumFromInfoLeavesPlayerAndBackRestoresInfoCard() {
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            assertTrue("先正常起播进播放页", vm.openPlayer)
            assertNull("从首页起播时播放页下面没有详情页", vm.overlay)

            vm.openAlbumFromInfo("album-1")
            assertEquals("应打开目标专辑页", Overlay.Album("album-1"), vm.overlay)
            assertFalse("从信息卡跳专辑要先离开播放页", vm.openPlayer)
            assertNull("打开详情页时还没有可恢复的信息卡标记", vm.playerInfoRestore)

            vm.back()
            assertTrue("从简介打开的专辑页返回应回到播放页", vm.openPlayer)
            assertNull("播放页下面没有别的页面：overlay 应还原为 null", vm.overlay)
            assertEquals(
                "返回播放页后应恢复信息卡，焦点回「前往专辑」",
                PlayerInfoRestore(PlayerInfoTarget.Album),
                vm.playerInfoRestore,
            )
        }
    }

    @Test
    fun openArtistFromInfoLeavesPlayerAndBackRestoresInfoCard() {
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))

            vm.openArtistFromInfo("artist-1")
            assertEquals("应打开目标艺人页", Overlay.Artist("artist-1"), vm.overlay)
            assertFalse("从信息卡跳艺人页要先离开播放页", vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            vm.back()
            assertTrue("从简介打开的艺人页返回应回到播放页", vm.openPlayer)
            assertNull("overlay 应还原为 null", vm.overlay)
            assertEquals(
                "返回播放页后应恢复信息卡，焦点回「前往艺人页面」",
                PlayerInfoRestore(PlayerInfoTarget.Artist),
                vm.playerInfoRestore,
            )
        }
    }

    @Test
    fun openAlbumFromInfoRestoresOverlayUnderPlayer() {
        // 真实场景：从专辑 A 的曲目起播 → 播放页压在专辑 A 上 → 简介打开专辑 B → 返回应回到
        // 播放页且 overlay 还原成专辑 A（再关播放页才看到专辑 A）。
        withVm { vm ->
            vm.openAlbum("album-a")
            assertEquals(Overlay.Album("album-a"), vm.overlay)
            vm.play(listOf(MockData.tracks.first()))
            assertTrue(vm.openPlayer)
            assertEquals("起播不改变播放页下方的详情页", Overlay.Album("album-a"), vm.overlay)

            vm.openAlbumFromInfo("album-b")
            assertEquals(Overlay.Album("album-b"), vm.overlay)
            assertFalse(vm.openPlayer)

            vm.back()
            assertTrue("返回应回到播放页", vm.openPlayer)
            assertEquals(
                "overlay 应还原为播放页下面原来的专辑页",
                Overlay.Album("album-a"),
                vm.overlay,
            )
            assertEquals(PlayerInfoTarget.Album, vm.playerInfoRestore?.focus)
        }
    }

    @Test
    fun doubleOpenAlbumFromInfoIsIdempotent() {
        // 连点两次「前往专辑」（同一帧重复回调）：不能多压一层同 guid 栈；
        // 否则返回后关播放页会先落到重复的专辑页，而不是打开简介前那一层。
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openAlbumFromInfo("album-1")
            vm.openAlbumFromInfo("album-1")
            assertEquals(Overlay.Album("album-1"), vm.overlay)
            assertFalse(vm.openPlayer)

            vm.back()
            assertTrue("返回应回到播放页", vm.openPlayer)
            assertEquals(PlayerInfoRestore(PlayerInfoTarget.Album), vm.playerInfoRestore)
            assertNull("overlay 应还原成打开简介前那一层（null），不能是重复的专辑页", vm.overlay)

            // 模拟关闭播放页：露出的仍是打开简介前那一层（首页）。
            vm.openPlayer = false
            assertNull(vm.overlay)
        }
    }

    @Test
    fun doubleOpenArtistFromInfoIsIdempotent() {
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openArtistFromInfo("artist-1")
            vm.openArtistFromInfo("artist-1")
            assertEquals(Overlay.Artist("artist-1"), vm.overlay)
            assertFalse(vm.openPlayer)

            vm.back()
            assertTrue(vm.openPlayer)
            assertEquals(PlayerInfoRestore(PlayerInfoTarget.Artist), vm.playerInfoRestore)
            assertNull("overlay 应还原成打开简介前那一层（null），不能是重复的艺人页", vm.overlay)

            vm.openPlayer = false
            assertNull(vm.overlay)
        }
    }

    // ── 2) 嵌套层级 ────────────────────────────────────────────────────────────────────────────

    @Test
    fun nestedAlbumThenArtistBacksLayerByLayer() {
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openAlbumFromInfo("album-1")
            assertEquals(Overlay.Album("album-1"), vm.overlay)

            // 在（简介打开的）专辑页里再进艺人页：普通入口，不覆盖 infoReturn。
            vm.openArtist("artist-1")
            assertEquals(Overlay.Artist("artist-1"), vm.overlay)

            // 第一次返回：回专辑页，还不该恢复信息卡、也不该打开播放页。
            vm.back()
            assertEquals("应先退回专辑页", Overlay.Album("album-1"), vm.overlay)
            assertFalse("深层返回不应提前置 openPlayer=true", vm.openPlayer)
            assertNull("深层返回不应提前恢复信息卡", vm.playerInfoRestore)

            // 第二次返回：回到了简介打开的那一层 → 恢复信息卡。
            vm.back()
            assertTrue(vm.openPlayer)
            assertNull(vm.overlay)
            assertEquals(
                "回到简介打开的那一层才恢复，焦点回「前往专辑」",
                PlayerInfoRestore(PlayerInfoTarget.Album),
                vm.playerInfoRestore,
            )
        }
    }

    @Test
    fun nestedArtistThenAlbumBacksLayerByLayer() {
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openArtistFromInfo("artist-1")
            assertEquals(Overlay.Artist("artist-1"), vm.overlay)

            vm.openAlbum("album-2")
            assertEquals(Overlay.Album("album-2"), vm.overlay)

            vm.back()
            assertEquals("应先退回艺人页", Overlay.Artist("artist-1"), vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            vm.back()
            assertTrue(vm.openPlayer)
            assertNull(vm.overlay)
            assertEquals(
                "回到简介打开的那一层才恢复，焦点回「前往艺人页面」",
                PlayerInfoRestore(PlayerInfoTarget.Artist),
                vm.playerInfoRestore,
            )
        }
    }

    @Test
    fun deeperSameAlbumDoesNotRestoreInfoCardUntilOriginalLayer() {
        // 简介→专辑 A→艺人 B→从 B 再点进同一张专辑 A：此时 overlay 又等于 infoReturn.target，
        // 但详情栈比打开简介时更深；back 必须先正常退到 B，不能误判成「回到简介那一层」。
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openAlbumFromInfo("album-a")
            assertEquals(Overlay.Album("album-a"), vm.overlay)
            vm.openArtist("artist-b")
            assertEquals(Overlay.Artist("artist-b"), vm.overlay)
            vm.openAlbum("album-a")
            assertEquals(Overlay.Album("album-a"), vm.overlay)

            vm.back()
            assertEquals("同 guid 的更深一层不能误触发恢复：应先退回艺人 B", Overlay.Artist("artist-b"), vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            vm.back()
            assertEquals("再退回应回到简介打开的那张专辑 A", Overlay.Album("album-a"), vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull("还没退到简介那一层，不能恢复信息卡", vm.playerInfoRestore)

            vm.back()
            assertTrue("退到简介打开的那一层后应回播放页", vm.openPlayer)
            assertNull(vm.overlay)
            assertEquals(PlayerInfoRestore(PlayerInfoTarget.Album), vm.playerInfoRestore)
        }
    }

    // ── 3) 清理路径：之后从同一详情 back 不再恢复信息卡 ─────────────────────────────────────────

    @Test
    fun selectNavClearsInfoReturn() {
        // 顶栏换根（Library）：清 infoReturn；之后正常重开同一专辑再返回，不恢复信息卡。
        withVm { vm ->
            playAndOpenInfoAlbum(vm)
            vm.selectNav(NavTarget.Library)
            assertEquals(Overlay.Library, vm.overlay)
            assertFalse(vm.openPlayer)

            reopenSameAlbumAndBack(vm, expectedOverlay = Overlay.Library)
        }
        // 顶栏「正在播放」（有歌时走早退分支直接 openPlayer=true）：同样要清 infoReturn。
        withVm { vm ->
            playAndOpenInfoAlbum(vm)
            vm.selectNav(NavTarget.NowPlaying)
            assertTrue("有当前曲时顶栏「正在播放」直接进播放页", vm.openPlayer)
            assertNull("切到「正在播放」后不应残留信息卡恢复标记", vm.playerInfoRestore)
            assertNull(vm.overlay)

            // 模拟 AppRoot 关闭播放页，再正常打开同一专辑并返回。
            vm.openPlayer = false
            reopenSameAlbumAndBack(vm, expectedOverlay = null)
        }
    }

    @Test
    fun goHomeByNavAndCloseOverlayClearInfoReturn() {
        withVm { vm ->
            playAndOpenInfoAlbum(vm)
            vm.goHomeByNav()
            assertNull("顶栏「主页」应回首页", vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            reopenSameAlbumAndBack(vm, expectedOverlay = null)
        }
        withVm { vm ->
            playAndOpenInfoAlbum(vm)
            vm.closeOverlay()
            assertNull("closeOverlay 应回首页", vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            reopenSameAlbumAndBack(vm, expectedOverlay = null)
        }
    }

    @Test
    fun jumpToTopNavClearsInfoReturn() {
        withVm { vm ->
            playAndOpenInfoAlbum(vm)
            val tick = vm.navFocusTick

            vm.jumpToTopNav()
            assertNull("双击返回应一路退到带顶栏的首页", vm.overlay)
            assertTrue("落在首页时顶栏应收到聚焦请求", vm.navFocusTick > tick)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            reopenSameAlbumAndBack(vm, expectedOverlay = null)
        }
    }

    @Test
    fun openClearsInfoReturn() {
        withVm { vm ->
            playAndOpenInfoAlbum(vm)

            vm.open(Overlay.NewReleases)
            assertEquals(Overlay.NewReleases, vm.overlay)
            assertFalse(vm.openPlayer)

            // 从「新发现」正常打开同一专辑再返回：回新发现，不恢复信息卡。
            reopenSameAlbumAndBack(vm, expectedOverlay = Overlay.NewReleases)
        }
    }

    @Test
    fun playClearsInfoReturnAndPendingRestore() {
        // 正常 play()（从简介打开的详情页里点播）→ 不再恢复信息卡。
        withVm { vm ->
            playAndOpenInfoAlbum(vm)

            vm.play(listOf(MockData.tracks.first()))
            assertTrue("play 应打开播放页", vm.openPlayer)
            assertNull("正常 play() 后不应残留恢复信息卡标记", vm.playerInfoRestore)

            // 模拟 AppRoot 关闭播放页（openPlayer=false），此时仍停在简介打开的专辑页上。
            vm.openPlayer = false
            assertFalse(vm.openPlayer)
            assertEquals(Overlay.Album("album-x"), vm.overlay)

            // 没有 infoReturn 后，从这层专辑返回应走正常层级回首页：不打开播放页、不恢复信息卡。
            vm.back()
            assertNull(vm.overlay)
            assertFalse("infoReturn 已清：从同一详情返回不应再置 openPlayer=true", vm.openPlayer)
            assertNull("infoReturn 已清：不应恢复信息卡", vm.playerInfoRestore)
        }
        // 待消费的 playerInfoRestore（从详情返回后还没被 PlayerScreen 消费）在正常 play() 时也要清掉。
        withVm { vm ->
            vm.play(listOf(MockData.tracks.first()))
            vm.openAlbumFromInfo("album-x")
            vm.back()
            assertEquals(
                "先确认返回已置恢复标记",
                PlayerInfoTarget.Album,
                vm.playerInfoRestore?.focus,
            )

            vm.play(listOf(MockData.tracks.first()))
            assertTrue(vm.openPlayer)
            assertNull("正常 play() 后 playerInfoRestore 必须清空", vm.playerInfoRestore)
        }
    }

    // ── 4) 常规 openAlbum 的 back 行为不变 ─────────────────────────────────────────────────────

    @Test
    fun normalOpenAlbumBackBehaviorIsUnchanged() {
        withVm { vm ->
            // 首页 → 专辑 → back 回首页：不开播放页、不恢复信息卡。
            vm.openAlbum("album-1")
            assertEquals(Overlay.Album("album-1"), vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            vm.back()
            assertNull(vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            // 资料库 → 专辑 → 艺人 → back 回专辑 → back 回资料库：层级照旧。
            vm.open(Overlay.Library)
            vm.openAlbum("album-2")
            vm.openArtist("artist-2")

            vm.back()
            assertEquals(Overlay.Album("album-2"), vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            vm.back()
            assertEquals(Overlay.Library, vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)
        }
    }

    // ── 5) 空 guid 的 openXxxFromInfo 是 no-op ─────────────────────────────────────────────────

    @Test
    fun blankGuidIsNoOpAndLeavesNoInfoReturn() {
        withVm { vm ->
            vm.openAlbumFromInfo("")
            vm.openAlbumFromInfo("   ")
            vm.openArtistFromInfo("")
            vm.openArtistFromInfo("   ")

            assertNull("空 guid 不应打开任何详情页", vm.overlay)
            assertFalse("空 guid 不应打开播放页", vm.openPlayer)
            assertNull(vm.playerInfoRestore)

            // 也没有留下 infoReturn：正常打开同一详情再返回，不恢复信息卡。
            vm.openAlbum("album-1")
            vm.back()
            assertNull(vm.overlay)
            assertFalse(vm.openPlayer)
            assertNull(vm.playerInfoRestore)
        }
    }

    // ── 工具 ──────────────────────────────────────────────────────────────────────────────────

    /**
     * 在一个隔离的 AppViewModel 上跑 [block]：清会话、baseUrl 指向本机不可达端口、屏蔽播放回调；
     * 结束后排空主线程（让失败的详情/播放请求落回）并 release ExoPlayer。
     */
    private fun withVm(block: (AppViewModel) -> Unit) {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问 NAS（与 HomeFocusReturnTest 同法）。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("token")
            .remove("server")
            .commit()
        val originalBaseUrl = FnSession.baseUrl
        // 本机拒绝连接：openAlbum/openArtist/play 里启动的网络请求快速失败，不访问 NAS / 外网。
        FnSession.baseUrl = "http://127.0.0.1:1"
        val vm = AppViewModel(app)
        try {
            // 首页刷新节流时间设为 now：closeOverlay / goHomeByNav 不再发起首页刷新。
            AppViewModel::class.java.getDeclaredField("lastHomeRefresh")
                .apply { isAccessible = true }
                .setLong(vm, System.currentTimeMillis())
            // 播放回调置空：play 不触发歌词 / 上报等网络副作用（仍走真实的 playQueue + openPlayer）。
            vm.player.onTrackStarted = {}
            vm.player.onError = {}
            // 等 init 的会话恢复协程跑完（无 token → 直接 booting=false）。
            drain()
            block(vm)
        } finally {
            drain()
            FnSession.baseUrl = originalBaseUrl
            vm.player.player.release()
        }
    }

    private fun drain() {
        repeat(6) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(10)
        }
    }

    /** 起播进播放页后，从信息卡打开专辑 album-x：此时 infoReturn 已记录、openPlayer=false。 */
    private fun playAndOpenInfoAlbum(vm: AppViewModel) {
        vm.play(listOf(MockData.tracks.first()))
        vm.openAlbumFromInfo("album-x")
        assertEquals(Overlay.Album("album-x"), vm.overlay)
        assertFalse("从信息卡跳专辑要先离开播放页", vm.openPlayer)
        assertNull(vm.playerInfoRestore)
    }

    /**
     * infoReturn 已被清理后：正常打开同一张专辑 album-x 再返回，不应恢复信息卡、不应打开播放页，
     * 且 overlay 回到打开它之前的那一层 [expectedOverlay]。
     */
    private fun reopenSameAlbumAndBack(vm: AppViewModel, expectedOverlay: Overlay?) {
        vm.openAlbum("album-x")
        assertEquals(Overlay.Album("album-x"), vm.overlay)
        assertFalse(vm.openPlayer)

        vm.back()
        assertFalse("infoReturn 已清理：从同一详情返回不应再置 openPlayer=true", vm.openPlayer)
        assertNull("infoReturn 已清理：从同一详情返回不应恢复信息卡", vm.playerInfoRestore)
        assertEquals("应正常退回打开专辑前的那一层", expectedOverlay, vm.overlay)
    }
}
