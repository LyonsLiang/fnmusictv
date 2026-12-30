package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.player.FavoriteToastKind
import cn.fnnas.fnmusictv.ui.player.FavoriteToastTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 右上角收藏提示卡的时长/文案口径（纯 JVM，2026-12-30 用户确认）。 */
class FavoriteToastTimingTest {

    @Test
    fun defaultTimingMatchesApprovedValues() {
        // 用户确认：从开始淡入到完全消失总共 3 秒（2026-12-30 晚 1.7 秒 → 2 秒 → 3 秒）；淡入 200ms / 淡出 300ms；替换时旧提示 120ms 快速退场。
        assertEquals(3000, FavoriteToastTiming.TOTAL_MS)
        assertEquals(200, FavoriteToastTiming.FADE_IN_MS)
        assertEquals(300, FavoriteToastTiming.FADE_OUT_MS)
        assertEquals(120, FavoriteToastTiming.REPLACE_OUT_MS)
        assertEquals(2500, FavoriteToastTiming.HOLD_MS)
        assertEquals(
            FavoriteToastTiming.TOTAL_MS,
            FavoriteToastTiming.FADE_IN_MS + FavoriteToastTiming.HOLD_MS + FavoriteToastTiming.FADE_OUT_MS,
        )
    }

    @Test
    fun copyMatchesReferenceImages() {
        assertEquals("已收藏", FavoriteToastKind.Added.title)
        assertEquals("将为你推荐更多类似的内容。", FavoriteToastKind.Added.subtitle)
        assertEquals("已取消收藏", FavoriteToastKind.Removed.title)
        assertEquals("此内容已从你的个人收藏中移除。", FavoriteToastKind.Removed.subtitle)
        // 失败文案（用户确认：两种操作共用「收藏失败 / 请稍后重试。」）。
        assertEquals("收藏失败", FavoriteToastKind.Failed.title)
        assertEquals("请稍后重试。", FavoriteToastKind.Failed.subtitle)
        assertTrue(FavoriteToastKind.Added.iconTag != FavoriteToastKind.Removed.iconTag)
    }
}
