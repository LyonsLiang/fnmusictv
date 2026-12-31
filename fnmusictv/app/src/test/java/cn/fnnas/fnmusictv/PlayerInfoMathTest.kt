package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.player.PlayerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * 播放页「简介」信息卡的中文时长格式（2026-12-31，纯函数，离线单测）。
 *
 * 口径（impl-plan §0.3 / §3.2）：
 *  - `4 分钟 48 秒钟`、`<1 分钟` → `48 秒钟`、`≥1 小时` → `1 小时 2 分钟 3 秒钟`；
 *  - 整分钟省略秒；≥1 小时省略零的中间单位（全零单位不写）；
 *  - 0 / 负数 → null（信息卡据此隐藏时长行）。
 *
 * 亚秒边界（2026-12-31 独立审查 m7 后锁死）：按整秒向下取整；不足 1 秒（1..999ms）
 * 等同于未知时长 → null；288_999ms 仍显示 `4 分钟 48 秒钟`（不四舍五入）。
 */
class PlayerInfoMathTest {

    @Test
    fun zeroAndNegativeDurationsReturnNull() {
        assertNull("0ms 未知时长 → 隐藏时长行", PlayerMath.formatChineseDuration(0L))
        assertNull("负时长 → 隐藏时长行", PlayerMath.formatChineseDuration(-1L))
        assertNull(PlayerMath.formatChineseDuration(-60_000L))
        assertNull(PlayerMath.formatChineseDuration(Long.MIN_VALUE))
        // 不足 1 秒：整秒向下取整为 0 秒，按未知时长隐藏（不是「0 秒钟」）。
        assertNull(PlayerMath.formatChineseDuration(1L))
        assertNull(PlayerMath.formatChineseDuration(999L))
    }

    @Test
    fun underOneMinuteShowsSecondsOnly() {
        assertEquals("1 秒钟", PlayerMath.formatChineseDuration(1_000L))
        assertEquals("48 秒钟", PlayerMath.formatChineseDuration(48_000L))
        assertEquals("59 秒钟", PlayerMath.formatChineseDuration(59_000L))
    }

    @Test
    fun wholeMinutesOmitSeconds() {
        assertEquals("1 分钟", PlayerMath.formatChineseDuration(60_000L))
        assertEquals("2 分钟", PlayerMath.formatChineseDuration(120_000L))
        assertEquals("10 分钟", PlayerMath.formatChineseDuration(600_000L))
    }

    @Test
    fun minutesAndSeconds() {
        assertEquals("1 分钟 1 秒钟", PlayerMath.formatChineseDuration(61_000L))
        // 参考图上的那首歌：4:48。
        assertEquals("4 分钟 48 秒钟", PlayerMath.formatChineseDuration(288_000L))
        // 亚秒零头向下取整（不四舍五入）。
        assertEquals("4 分钟 48 秒钟", PlayerMath.formatChineseDuration(288_999L))
        assertEquals("1 秒钟", PlayerMath.formatChineseDuration(1_999L))
        assertEquals("4 分钟 5 秒钟", PlayerMath.formatChineseDuration(245_000L))
        assertEquals("59 分钟 59 秒钟", PlayerMath.formatChineseDuration(3_599_000L))
    }

    @Test
    fun hoursOmitZeroUnits() {
        // 整小时：分钟与秒都为零，只写「小时」。
        assertEquals("1 小时", PlayerMath.formatChineseDuration(3_600_000L))
        assertEquals("2 小时", PlayerMath.formatChineseDuration(7_200_000L))
        // 1h0m3s：省略零的分钟。
        assertEquals("1 小时 3 秒钟", PlayerMath.formatChineseDuration(3_603_000L))
        // 1h2m0s：省略零的秒。
        assertEquals("1 小时 2 分钟", PlayerMath.formatChineseDuration(3_720_000L))
        // 1h2m3s：三个单位都非零。
        assertEquals("1 小时 2 分钟 3 秒钟", PlayerMath.formatChineseDuration(3_723_000L))
        // 10h0m1s：中间零的单位同样省略。
        assertEquals("10 小时 1 秒钟", PlayerMath.formatChineseDuration(36_001_000L))
    }
}
