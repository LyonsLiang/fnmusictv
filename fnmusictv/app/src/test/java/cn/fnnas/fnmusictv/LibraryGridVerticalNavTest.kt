package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.ui.screens.libraryGridVerticalTarget
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 2027-01-01 修「第四列快速往下按会到第一列」（专辑 / 最近添加 / 艺人 / 播放列表 4 列网格共用）：
 * ↑/↓ 的目标索引改成纯索引计算（不依赖 LazyGrid 的几何焦点搜索）。
 *
 * 这里只覆盖可离线验证的索引口径；「快速连按时焦点不丢列」「目标不在组合窗口时先滚动再聚焦」
 * 依赖真实 LazyGrid 组合 / 焦点树，按项目既有结论（Robolectric 下 clickable-only 节点无法驱动焦点）
 * 只能在电视上按遥控器验收。
 */
class LibraryGridVerticalNavTest {

    private val cols = 4

    @Test
    fun downStaysInSameColumn() {
        // 4 列网格：index 3 = 第四列，↓ 必须还是第四列（4*1+3 = 7），不能掉到第一列。
        assertEquals(7, libraryGridVerticalTarget(3, down = true, size = 446))
        // 第一列 ↓ 到下一排第一列。
        assertEquals(4, libraryGridVerticalTarget(0, down = true, size = 446))
        // 第二 / 第三列同理。
        assertEquals(5, libraryGridVerticalTarget(1, down = true, size = 446))
        assertEquals(6, libraryGridVerticalTarget(2, down = true, size = 446))
        // 中间某排第四列 ↓ 仍是第四列。
        assertEquals(4 * 20 + 3, libraryGridVerticalTarget(4 * 19 + 3, down = true, size = 446))
    }

    @Test
    fun upStaysInSameColumn() {
        assertEquals(3, libraryGridVerticalTarget(7, down = false, size = 446))
        assertEquals(0, libraryGridVerticalTarget(4, down = false, size = 446))
    }

    @Test
    fun firstRowUpIsNotHandled() {
        // 首排 ↑ 交给卡片上的 upFocus（排序钮 / 顶栏）。
        for (i in 0 until cols) assertEquals(-1, libraryGridVerticalTarget(i, down = false, size = 446))
    }

    @Test
    fun lastRowDownIsNotHandled() {
        // 446 张 = 111 排 + 2 张；末排两张（index 444 / 445）再按 ↓ 原地不动。
        assertEquals(-1, libraryGridVerticalTarget(444, down = true, size = 446))
        assertEquals(-1, libraryGridVerticalTarget(445, down = true, size = 446))
        // 末排上面那排的第四列（index 443）↓ 落到末排最后一张，而不是死路。
        assertEquals(445, libraryGridVerticalTarget(443, down = true, size = 446))
        // 倒数第二排（index 440..443）：440/441 直接落到末排同列，442/443 落到末排最后一张。
        assertEquals(444, libraryGridVerticalTarget(440, down = true, size = 446))
        assertEquals(445, libraryGridVerticalTarget(441, down = true, size = 446))
        assertEquals(445, libraryGridVerticalTarget(442, down = true, size = 446))
    }

    @Test
    fun singleRowAlbumList() {
        // 1～3 张：只有一排，↑/↓ 都不处理。
        for (n in 1..3) {
            for (i in 0 until n) {
                assertEquals("n=$n i=$i down", -1, libraryGridVerticalTarget(i, down = true, size = n))
                assertEquals("n=$n i=$i up", -1, libraryGridVerticalTarget(i, down = false, size = n))
            }
        }
    }

    @Test
    fun outOfRangeInput() {
        assertEquals(-1, libraryGridVerticalTarget(-1, down = true, size = 10))
        assertEquals(-1, libraryGridVerticalTarget(10, down = true, size = 10))
        assertEquals(-1, libraryGridVerticalTarget(0, down = true, size = 0))
    }

    @Test
    fun fullLastRow() {
        // 8 张 = 2 排整；末排第四列 ↓ 原地不动。
        assertEquals(-1, libraryGridVerticalTarget(7, down = true, size = 8))
        assertEquals(7, libraryGridVerticalTarget(3, down = true, size = 8))
    }
}
