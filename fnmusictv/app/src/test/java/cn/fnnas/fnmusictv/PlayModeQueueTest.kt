package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.media3.common.Player
import cn.fnnas.fnmusictv.data.FnSession
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.player.PlayerController
import cn.fnnas.fnmusictv.player.shuffleWithFirst
import cn.fnnas.fnmusictv.ui.MockData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * 播放模式（随机 / 列表循环 / 单曲循环）与队列重排的离线单测（2026-12-30）。
 *
 * - 纯函数 [shuffleWithFirst]：固定 seed 断言「当前曲固定第 1 位 + 其余是排列」、越界钳制、空/单曲/双曲。
 * - [PlayerController]：Robolectric 下启动真实 ExoPlayer，不联网——baseUrl 指向本机不可用端口、
 *   `playQueue` 一律 autoPlay=false，只断言 `setMediaItems` / `moveMediaItems` 后的队列、索引、
 *   media item 顺序与 repeatMode。测试不依赖时间；需要等主线程回调时显式 `idle()` 一次。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlayModeQueueTest {

    /** MockData.tracks：10 首，guid = t-0..t-9，isFavorite = index < 3（不联网、不含资源读取）。 */
    private val tracks: List<Track> = MockData.tracks

    private var controller: PlayerController? = null
    private var savedBaseUrl: String? = null

    /**
     * 每个 controller 测试用独立的 PlayerController。
     * 把 baseUrl 指到本机不可用端口：即使 ExoPlayer 后台尝试加载，也会立刻连接失败，不真联网、不长时间等待。
     */
    private fun newController(): PlayerController {
        savedBaseUrl = FnSession.baseUrl
        FnSession.baseUrl = "http://127.0.0.1:1"
        return PlayerController(
            RuntimeEnvironment.getApplication(),
            CoroutineScope(Dispatchers.Main),
        ).also { controller = it }
    }

    @After
    fun tearDown() {
        controller?.player?.release()
        controller = null
        savedBaseUrl?.let { FnSession.baseUrl = it }
        savedBaseUrl = null
    }

    private fun guids(list: List<Track>): List<String> = list.map { it.guid }

    private fun playerGuids(c: PlayerController): List<String?> =
        (0 until c.player.mediaItemCount).map { c.player.getMediaItemAt(it).mediaId }

    private fun assertPermutation(original: List<Track>, reordered: List<Track>, label: String) {
        assertEquals("$label：长度不变", original.size, reordered.size)
        assertEquals("$label：元素不丢不重", guids(original).sorted(), guids(reordered).sorted())
        assertEquals("$label：无重复", original.size, guids(reordered).toSet().size)
    }

    // ---------------------------------------------------------------- 纯函数 shuffleWithFirst

    @Test
    fun shuffleWithFirst_keepsCurrentTrackFirstAndPermutesTheRest() {
        val queue = tracks
        val before = guids(queue)
        val currentIndex = 4
        val seed = 20261230
        val shuffled = shuffleWithFirst(queue, currentIndex, Random(seed))

        assertEquals("当前曲固定第 1 位", queue[currentIndex].guid, shuffled[0].guid)
        assertPermutation(queue, shuffled, "固定 seed 随机")
        assertEquals(
            "其余曲目集合 = 除当前曲外的原集合",
            guids(queue).toSet() - queue[currentIndex].guid,
            guids(shuffled.drop(1)).toSet(),
        )
        assertEquals("原队列不被修改", before, guids(queue))
        assertEquals(
            "同 seed 结果确定",
            guids(shuffled),
            guids(shuffleWithFirst(queue, currentIndex, Random(seed))),
        )
        // 固定 seed 下其余曲目确实被重新排列（不是原样保留）；同时恰是原集合的排列。
        val originalRemaining = guids(queue.filterIndexed { i, _ -> i != currentIndex })
        val shuffledRemaining = guids(shuffled.drop(1))
        assertNotEquals("固定 seed 下其余曲目应被打乱（不应与原顺序相同）", originalRemaining, shuffledRemaining)
        assertEquals("其余曲目数量 = 原队列 - 1", queue.size - 1, shuffledRemaining.size)
    }

    @Test
    fun shuffleWithFirst_clampsOutOfRangeFirstIndex() {
        val queue = tracks

        val negative = shuffleWithFirst(queue, -5, Random(1))
        assertEquals("firstIndex < 0 钳到第 1 首", queue.first().guid, negative[0].guid)
        assertPermutation(queue, negative, "负下标")

        val tooLarge = shuffleWithFirst(queue, queue.size + 99, Random(2))
        assertEquals("firstIndex 过大钳到末首", queue.last().guid, tooLarge[0].guid)
        assertPermutation(queue, tooLarge, "越界大下标")

        val exactlySize = shuffleWithFirst(queue, queue.size, Random(3))
        assertEquals("firstIndex == size 钳到末首", queue.last().guid, exactlySize[0].guid)
        assertPermutation(queue, exactlySize, "下标等于长度")
    }

    @Test
    fun shuffleWithFirst_emptyQueueReturnsEmpty() {
        assertTrue(shuffleWithFirst(emptyList(), 0, Random(1)).isEmpty())
        assertTrue(shuffleWithFirst(emptyList(), 5, Random(2)).isEmpty())
        assertTrue(shuffleWithFirst(emptyList(), -3).isEmpty())
    }

    @Test
    fun shuffleWithFirst_singleAndTwoTrackQueues() {
        val one = tracks.take(1)
        assertEquals(listOf(one[0].guid), guids(shuffleWithFirst(one, 0, Random(1))))
        assertEquals("单曲：越界 firstIndex 也原样返回", listOf(one[0].guid), guids(shuffleWithFirst(one, 7, Random(2))))
        assertEquals("单曲：负 firstIndex 也原样返回", listOf(one[0].guid), guids(shuffleWithFirst(one, -3, Random(3))))

        val two = tracks.take(2)
        // 双曲：当前曲固定第 1 位后只剩另一首，顺序唯一。
        assertEquals("双曲 firstIndex=0 保持原序", guids(two), guids(shuffleWithFirst(two, 0, Random(4))))
        assertEquals(
            "双曲 firstIndex=1 交换为 [当前曲, 另一首]",
            listOf(two[1].guid, two[0].guid),
            guids(shuffleWithFirst(two, 1, Random(5))),
        )
        assertEquals(
            "双曲越界 firstIndex 钳到末首",
            listOf(two[1].guid, two[0].guid),
            guids(shuffleWithFirst(two, 99, Random(6))),
        )
    }

    // ---------------------------------------------------------------- 默认模式 / repeatMode 映射

    @Test
    fun defaultModeIsListLoopWithRepeatAllAndShuffleDisabled() {
        val c = newController()
        assertEquals("默认播放模式 = 列表循环", PlayMode.ListLoop, c.playMode)
        assertEquals("列表循环 → ExoPlayer REPEAT_MODE_ALL", Player.REPEAT_MODE_ALL, c.player.repeatMode)
        assertFalse("不使用 ExoPlayer 随机（由队列重排实现）", c.player.shuffleModeEnabled)
        assertTrue(c.queue.isEmpty())
        assertEquals(-1, c.index)
    }

    @Test
    fun sameModeSelectionAndLoopModeSwitchDoNotReassignQueue() {
        val c = newController()
        c.playQueue(tracks, startIndex = 2, autoPlay = false)
        val original = c.queue
        assertEquals(2, c.index)
        assertEquals(2, c.player.currentMediaItemIndex)

        // 同模式：无任何副作用（同一队列实例、索引与 repeatMode 不变）。
        c.setPlayMode(PlayMode.ListLoop)
        assertSame("同模式切换不改队列实例", original, c.queue)
        assertEquals(2, c.index)
        assertEquals(2, c.player.currentMediaItemIndex)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)

        // 列表循环 → 单曲循环：只改 repeatMode，队列不重排。
        c.setPlayMode(PlayMode.SingleLoop)
        assertEquals(PlayMode.SingleLoop, c.playMode)
        assertSame("列表循环→单曲循环只改 repeatMode", original, c.queue)
        assertEquals(Player.REPEAT_MODE_ONE, c.player.repeatMode)
        assertEquals(2, c.index)
        assertEquals(2, c.player.currentMediaItemIndex)

        val afterSingle = c.queue
        c.setPlayMode(PlayMode.SingleLoop)
        assertSame("单曲循环同模式切换不改队列实例", afterSingle, c.queue)
        assertEquals(Player.REPEAT_MODE_ONE, c.player.repeatMode)

        // 单曲循环 → 列表循环：只改 repeatMode，队列不重排。
        c.setPlayMode(PlayMode.ListLoop)
        assertSame("单曲循环→列表循环只改 repeatMode", original, c.queue)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
        assertEquals(2, c.index)
        assertEquals(2, c.player.currentMediaItemIndex)
    }

    // ---------------------------------------------------------------- 切随机：重排 + 不中断

    @Test
    fun shuffleReordersQueueKeepingCurrentFirstAndPlaybackPosition() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false)
        c.player.seekTo(4_000L) // 重排不应重置播放位置
        assertEquals(4_000L, c.player.currentPosition)
        val currentGuid = tracks[4].guid
        assertEquals(currentGuid, c.player.currentMediaItem?.mediaId)

        c.setPlayMode(PlayMode.Shuffle)

        assertEquals(PlayMode.Shuffle, c.playMode)
        assertEquals("随机：repeatMode=OFF（播完最后一首停）", Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertFalse("随机不启用 ExoPlayer shuffle", c.player.shuffleModeEnabled)
        assertEquals("当前曲固定第 1 位", currentGuid, c.queue[0].guid)
        assertPermutation(tracks, c.queue, "切随机后的队列")
        assertEquals("index 指向当前曲（第 1 位）", 0, c.index)
        assertEquals("当前曲 guid 不变", currentGuid, c.current?.guid)
        assertEquals("ExoPlayer 当前项索引与 queue/index 对齐", 0, c.player.currentMediaItemIndex)
        assertEquals("ExoPlayer 当前 media item 仍是当前曲", currentGuid, c.player.currentMediaItem?.mediaId)
        assertEquals("播放项顺序与 queue 一致", guids(c.queue), playerGuids(c))
        assertEquals("moveMediaItems 不打断当前曲、播放位置不变", 4_000L, c.player.currentPosition)
    }

    @Test
    fun shuffleAgainSameModeIsNoOp() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)
        val shuffledQueue = c.queue
        val shuffledOrder = guids(shuffledQueue)

        // 随机模式下再点随机：同模式直接返回，不重新打乱、不换队列实例。
        c.setPlayMode(PlayMode.Shuffle)
        assertSame("随机同模式切换不改队列实例", shuffledQueue, c.queue)
        assertEquals("随机同模式切换不重新打乱", shuffledOrder, guids(c.queue))
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
    }

    // ---------------------------------------------------------------- 切回：恢复原顺序 + 不中断

    @Test
    fun switchingBackToListLoopRestoresOriginalOrderAndCurrentTrack() {
        val c = newController()
        c.playQueue(tracks, startIndex = 6, autoPlay = false)
        c.player.seekTo(2_500L)
        val currentGuid = tracks[6].guid
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(currentGuid, c.queue[0].guid)
        assertEquals(0, c.index)

        c.setPlayMode(PlayMode.ListLoop)

        assertEquals(PlayMode.ListLoop, c.playMode)
        assertEquals("恢复原队列顺序", guids(tracks), guids(c.queue))
        assertEquals("恢复后当前曲在原位置", 6, c.index)
        assertEquals("当前曲 guid 不变", currentGuid, c.current?.guid)
        assertEquals("ExoPlayer 当前项回到原位置", 6, c.player.currentMediaItemIndex)
        assertEquals(currentGuid, c.player.currentMediaItem?.mediaId)
        assertEquals("播放项顺序恢复原顺序", guids(tracks), playerGuids(c))
        assertEquals("恢复不重置播放位置", 2_500L, c.player.currentPosition)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
        assertFalse(c.player.shuffleModeEnabled)
    }

    @Test
    fun shuffleThenSingleLoopRestoresOrderAndSetsRepeatOne() {
        val c = newController()
        c.playQueue(tracks, startIndex = 3, autoPlay = false)
        val currentGuid = tracks[3].guid
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(currentGuid, c.queue[0].guid)

        c.setPlayMode(PlayMode.SingleLoop)

        assertEquals(PlayMode.SingleLoop, c.playMode)
        assertEquals("随机→单曲循环同样恢复原顺序", guids(tracks), guids(c.queue))
        assertEquals(3, c.index)
        assertEquals(currentGuid, c.current?.guid)
        assertEquals(3, c.player.currentMediaItemIndex)
        assertEquals(Player.REPEAT_MODE_ONE, c.player.repeatMode)
        assertFalse(c.player.shuffleModeEnabled)
        val restoredQueue = c.queue

        // 之后再切列表循环：只改 repeatMode，不重排队列。
        c.setPlayMode(PlayMode.ListLoop)
        assertSame("单曲循环→列表循环不重排队列", restoredQueue, c.queue)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
        assertEquals(3, c.index)
        assertEquals(3, c.player.currentMediaItemIndex)
    }

    @Test
    fun shuffleAfterPlayAtRestoresTheNewCurrentTrackToItsOriginalPosition() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(tracks[4].guid, c.queue[0].guid)

        // 随机队列里跳到第 8 张卡片（不是进入随机时固定的那首）。
        c.playAt(7)
        val chosen = c.queue[7]
        assertEquals("playAt 按重排后的队列切歌", chosen.guid, c.current?.guid)
        assertEquals(7, c.player.currentMediaItemIndex)
        val expectedOriginal = tracks.indexOfFirst { it.guid == chosen.guid }
        assertTrue("MockData.guid 唯一，必能在原队列找到", expectedOriginal >= 0)

        c.setPlayMode(PlayMode.ListLoop)

        assertEquals(guids(tracks), guids(c.queue))
        assertEquals("切回后当前曲回到它的原位置", expectedOriginal, c.index)
        assertEquals(chosen.guid, c.current?.guid)
        assertEquals(chosen.guid, c.player.currentMediaItem?.mediaId)
        assertEquals(expectedOriginal, c.player.currentMediaItemIndex)
    }

    // ---------------------------------------------------------------- playQueue 的 mode 参数

    @Test
    fun playQueueWithShuffleModeStartsSelectedTrackFirstAndRestoresOriginalOrder() {
        val c = newController()
        var startedGuid: String? = null
        c.onTrackStarted = { startedGuid = it.guid }

        c.playQueue(tracks, startIndex = 5, autoPlay = false, title = "黑色柳丁", mode = PlayMode.Shuffle)

        assertEquals(PlayMode.Shuffle, c.playMode)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertFalse(c.player.shuffleModeEnabled)
        assertEquals("起播曲固定第 1 位", tracks[5].guid, c.queue[0].guid)
        assertEquals("随机播放索引 = 0", 0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertEquals(tracks[5].guid, c.player.currentMediaItem?.mediaId)
        assertEquals(tracks[5].guid, c.current?.guid)
        assertEquals("queueTitle 沿用原语义", "黑色柳丁", c.queueTitle)
        assertEquals("durationMs 沿用原语义（起播曲时长）", tracks[5].durationMs, c.durationMs)
        assertEquals("onTrackStarted 报起播曲", tracks[5].guid, startedGuid)
        assertEquals("播放项顺序与 queue 一致", guids(c.queue), playerGuids(c))
        assertPermutation(tracks, c.queue, "playQueue(mode=Shuffle) 的队列")

        c.setPlayMode(PlayMode.ListLoop)

        assertEquals("切回列表循环恢复专辑原顺序", guids(tracks), guids(c.queue))
        assertEquals("当前曲回到原位置", 5, c.index)
        assertEquals(tracks[5].guid, c.current?.guid)
        assertEquals(5, c.player.currentMediaItemIndex)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
    }

    @Test
    fun playQueueWithoutModeInheritsCurrentShuffleMode() {
        val c = newController()
        // 空队列时切随机：只切模式 + repeatMode，没有队列可重排。
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(PlayMode.Shuffle, c.playMode)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertTrue(c.queue.isEmpty())

        c.playQueue(tracks, startIndex = 3, autoPlay = false, title = "为你精选")

        assertEquals("mode=null 沿用当前随机模式", PlayMode.Shuffle, c.playMode)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertEquals(tracks[3].guid, c.queue[0].guid)
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertEquals(guids(c.queue), playerGuids(c))

        c.setPlayMode(PlayMode.ListLoop)
        assertEquals(guids(tracks), guids(c.queue))
        assertEquals(3, c.index)
        assertEquals(3, c.player.currentMediaItemIndex)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
    }

    @Test
    fun playQueueInShuffleReplacesOriginalQueueForLaterRestore() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)

        // 随机模式下再播新队列（专辑页“随机播放”复用同一路径：mode=Shuffle 或沿用当前模式）。
        val album = tracks.take(4).reversed() // t-3, t-2, t-1, t-0
        c.playQueue(album, startIndex = 2, autoPlay = false, title = "专辑")

        assertEquals("新队列起播曲固定第 1 位", album[2].guid, c.queue[0].guid)
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertPermutation(album, c.queue, "随机下新队列")

        c.setPlayMode(PlayMode.ListLoop)

        assertEquals("切回列表循环恢复的是新队列的原顺序", guids(album), guids(c.queue))
        assertEquals("当前曲回到新队列里的原位置", 2, c.index)
        assertEquals(album[2].guid, c.current?.guid)
        assertEquals(2, c.player.currentMediaItemIndex)
    }

    @Test
    fun playQueueEmptyListIsIgnored() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false, title = "A")
        val queueBefore = c.queue

        c.playQueue(emptyList(), startIndex = 2, autoPlay = false, title = "B", mode = PlayMode.Shuffle)

        assertSame("空列表直接 return：队列不动", queueBefore, c.queue)
        assertEquals(4, c.index)
        assertEquals("A", c.queueTitle)
        assertEquals("空列表不切模式", PlayMode.ListLoop, c.playMode)
        assertEquals(tracks.size, c.player.mediaItemCount)
    }

    // ---------------------------------------------------------------- 播完停 / 回绕 / 边界

    @Test
    fun shuffleRepeatOffDoesNotWrapAtLastTrack() {
        val c = newController()
        c.playQueue(tracks, startIndex = 0, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals("随机模式 repeatMode=OFF（末首播完停止）", Player.REPEAT_MODE_OFF, c.player.repeatMode)

        c.playAt(tracks.lastIndex)
        assertEquals(tracks.lastIndex, c.player.currentMediaItemIndex)
        val lastGuid = c.current?.guid

        c.next()
        assertEquals("随机模式末首 next() 不回绕", tracks.lastIndex, c.player.currentMediaItemIndex)
        assertEquals(lastGuid, c.current?.guid)
    }

    @Test
    fun listLoopWrapsAtLastTrackAndSingleLoopKeepsRepeatOne() {
        val c = newController()

        // 列表循环：末首 next() 回绕到第一首。
        c.playQueue(tracks, startIndex = tracks.lastIndex, autoPlay = false)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
        c.next()
        assertEquals("列表循环末首 next() 回绕到第一首", 0, c.player.currentMediaItemIndex)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("onMediaItemTransition 回调后 index 与播放器对齐", 0, c.index)
        assertEquals(tracks[0].guid, c.current?.guid)

        // 单曲循环：repeatMode=ONE；手动 next() 仍前进到下一首，末首不回绕。
        c.playQueue(tracks, startIndex = 2, autoPlay = false)
        c.setPlayMode(PlayMode.SingleLoop)
        assertEquals(Player.REPEAT_MODE_ONE, c.player.repeatMode)
        c.next()
        assertEquals("单曲循环下非末首 next() 仍前进", 3, c.player.currentMediaItemIndex)

        c.playQueue(tracks, startIndex = tracks.lastIndex, autoPlay = false)
        assertEquals("mode=null 沿用单曲循环", Player.REPEAT_MODE_ONE, c.player.repeatMode)
        c.next()
        assertEquals("单曲循环下末首 next() 不回到第一首", tracks.lastIndex, c.player.currentMediaItemIndex)
    }

    @Test
    fun singleAndTwoTrackQueuesShuffleBoundaries() {
        val c = newController()

        // 单曲：随机无特别效果，仍切模式、repeatMode 正确。
        val one = tracks.take(1)
        c.playQueue(one, startIndex = 0, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(PlayMode.Shuffle, c.playMode)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertEquals(guids(one), guids(c.queue))
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        c.setPlayMode(PlayMode.ListLoop)
        assertEquals(Player.REPEAT_MODE_ALL, c.player.repeatMode)
        assertEquals(guids(one), guids(c.queue))
        assertEquals(0, c.index)

        // 双曲：随机 = [当前曲, 另一首]；切回单曲循环恢复原顺序并回到原位置。
        val two = tracks.take(2)
        c.playQueue(two, startIndex = 1, autoPlay = false)
        c.setPlayMode(PlayMode.Shuffle)
        assertEquals(Player.REPEAT_MODE_OFF, c.player.repeatMode)
        assertEquals(
            "双曲随机：当前曲（第 2 首）固定第 1 位，另一首第 2 位",
            guids(listOf(two[1], two[0])),
            guids(c.queue),
        )
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertEquals(guids(c.queue), playerGuids(c))

        c.setPlayMode(PlayMode.SingleLoop)
        assertEquals(Player.REPEAT_MODE_ONE, c.player.repeatMode)
        assertEquals("切回单曲循环恢复原顺序", guids(two), guids(c.queue))
        assertEquals(1, c.index)
        assertEquals(two[1].guid, c.current?.guid)
        assertEquals(1, c.player.currentMediaItemIndex)
    }

    /**
     * 同一 guid 在队列里出现多次（例如同一首歌重复加入队列）：队列重排 / 恢复按位置映射，
     * 不依赖 guid 唯一；恢复后顺序与当前项位置都正确。
     */
    @Test
    fun duplicateTrackGuidsRestoreByPosition() {
        val c = newController()
        val dup = listOf(tracks[0], tracks[1], tracks[0], tracks[2], tracks[1])
        c.playQueue(dup, startIndex = 2, autoPlay = false)
        assertEquals(2, c.index)
        assertEquals(dup[2].guid, c.current?.guid)

        c.setPlayMode(PlayMode.Shuffle)
        assertEquals("随机后当前曲固定第 1 位", dup[2].guid, c.queue[0].guid)
        assertEquals("随机不丢不重", dup.map { it.guid }.sorted(), c.queue.map { it.guid }.sorted())
        assertEquals(0, c.index)
        assertEquals(0, c.player.currentMediaItemIndex)
        assertEquals(c.queue.map { it.guid }, playerGuids(c))

        c.setPlayMode(PlayMode.ListLoop)
        assertEquals("恢复原顺序（含重复 guid）", dup.map { it.guid }, c.queue.map { it.guid })
        assertEquals("当前曲回到原位置（按位置映射）", 2, c.index)
        assertEquals(2, c.player.currentMediaItemIndex)
        assertEquals(dup[2].guid, c.current?.guid)
    }

    // ---------------------------------------------------------------- 收藏同步

    @Test
    fun toggleFavoriteStateSyncsQueueAndOriginalQueueWithoutRebuildingMediaItems() {
        val c = newController()
        c.playQueue(tracks, startIndex = 4, autoPlay = false)
        val other = tracks[1]
        assertTrue("MockData：t-1 初始为收藏", other.isFavorite)

        c.setPlayMode(PlayMode.Shuffle)
        c.toggleFavoriteState(other.guid, false)
        assertFalse("随机队列里收藏标记立即更新", c.queue.first { it.guid == other.guid }.isFavorite)
        assertEquals("收藏切换不重建 media items", tracks.size, c.player.mediaItemCount)
        assertEquals("收藏切换不影响当前播放项", tracks[4].guid, c.player.currentMediaItem?.mediaId)

        c.setPlayMode(PlayMode.ListLoop)
        assertFalse(
            "切回原顺序后收藏显示不回退（originalQueue 已同步）",
            c.queue.first { it.guid == other.guid }.isFavorite,
        )
        assertEquals("原顺序恢复", guids(tracks), guids(c.queue))
        assertEquals(4, c.index)

        // 随机模式下切换当前曲收藏，切回后同样保留。
        c.setPlayMode(PlayMode.Shuffle)
        val currentGuid = tracks[4].guid
        assertFalse("MockData：t-4 初始未收藏", c.current!!.isFavorite)
        c.toggleFavoriteState(currentGuid, true)
        assertTrue("当前曲收藏即时更新", c.current!!.isFavorite)

        c.setPlayMode(PlayMode.ListLoop)
        assertTrue("切回后当前曲收藏不回退", c.current!!.isFavorite)
        assertEquals(currentGuid, c.current?.guid)
        assertEquals(4, c.index)
        assertEquals(4, c.player.currentMediaItemIndex)
    }
}
