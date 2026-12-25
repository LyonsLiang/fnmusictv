package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.HOME_EXIT_BACK_MS
import cn.fnnas.fnmusictv.ui.isHomeExitBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 首页「再按一下返回退出应用」：第一次提示、2 秒内第二次才退出。 */
class HomeExitBackTest {

    @Test
    fun firstBackOnlyShowsHint() {
        assertFalse(isHomeExitBack(now = 1_000L, lastHomeBackAt = 0L))
        // 系统刚启动不到 2 秒时，不能因为 lastHomeBackAt=0 被误判成第二次。
        assertFalse(isHomeExitBack(now = 1_500L, lastHomeBackAt = 0L))
    }

    @Test
    fun secondBackInsideWindowExits() {
        assertTrue(isHomeExitBack(now = 2_000L, lastHomeBackAt = 1_000L))
        assertTrue(isHomeExitBack(now = 1_000L + HOME_EXIT_BACK_MS, lastHomeBackAt = 1_000L))
        assertEquals(2_000L, HOME_EXIT_BACK_MS)
    }

    @Test
    fun secondBackAfterWindowOnlyShowsHintAgain() {
        assertFalse(isHomeExitBack(now = 1_000L + HOME_EXIT_BACK_MS + 1L, lastHomeBackAt = 1_000L))
    }
}
