package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.AlbumIntroStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 专辑介绍数据：JSON 解析、归一化、匹配顺序（guid → 名字+艺人）、空正文不渲染。
 * 口径见 `fn-music-server/docs/专辑介绍接口-客户端接入.md` 第 2~3 节。
 */
// org.json 在纯 JVM 单测里是空壳（每个方法都抛 RuntimeException），必须走 Robolectric 提供的实现。
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlbumIntroStoreTest {

    private val json = """
        {
          "schema": 2,
          "generated": "2026-12-01 10:00:00",
          "count": 3,
          "albums": {
            "ac08282f50f14f569f82ce7b1fc8577d": {
              "n": "11月的萧邦", "a": "周杰伦",
              "t": "2005 年，原本固定在夏天带来新作……", "s": "摘要", "u": "https://music.apple.com/cn/album/912338316",
              "an": "11月的萧邦", "aa": "周杰伦", "aid": "912338316", "mt": "name+artist", "cf": "high"
            },
            "dc33103369204b65ae6b6afea73ce584": {
              "n": "黑色柳丁", "a": "陶喆",
              "t": "陶喆 2002 年发行的这张专辑……", "s": "当东方的月色遇上西方的 Melody"
            },
            "onlyshort": { "n": "只有摘要", "t": "", "s": "摘要兜底" }
          },
          "byName": {
            "黑色柳丁": { "n": "黑色柳丁", "a": "陶喆", "t": "纯名字索引（只给旧客户端）" }
          },
          "byNameArtist": {
            "黑色柳丁|陶喆": {
              "n": "黑色柳丁", "a": "陶喆", "t": "按名字+艺人兜底命中的正文",
              "an": "黑色柳丁", "aa": "陶喆", "aid": "912"
            },
            "11月的萧邦|jaychou": {
              "n": "11月的萧邦", "a": "周杰伦", "t": "Apple 艺人别名索引命中的正文"
            }
          }
        }
    """.trimIndent()

    @Test
    fun parsesAlbumsAndArtistIndex() {
        val d = AlbumIntroStore.parse(json)
        assertEquals("2026-12-01 10:00:00", d.generated)
        assertEquals(3, d.albums.size)
        assertEquals(1, d.byName.size)
        assertEquals(2, d.byNameArtist.size)
        assertEquals("11月的萧邦", d.albums["ac08282f50f14f569f82ce7b1fc8577d"]?.name)
        assertEquals("周杰伦", d.albums["ac08282f50f14f569f82ce7b1fc8577d"]?.artist)
        assertEquals("周杰伦", d.albums["ac08282f50f14f569f82ce7b1fc8577d"]?.appleArtist)
        assertEquals("912338316", d.albums["ac08282f50f14f569f82ce7b1fc8577d"]?.appleId)
        assertEquals("high", d.albums["ac08282f50f14f569f82ce7b1fc8577d"]?.confidence)
    }

    @Test
    fun guidHitTakesPriorityOverName() {
        val d = AlbumIntroStore.parse(json)
        // 有 guid 时直接用 guid 那条，不走名字索引
        assertEquals(
            "陶喆 2002 年发行的这张专辑……",
            d.pick("dc33103369204b65ae6b6afea73ce584", "黑色柳丁", "周杰伦")?.body,
        )
    }

    @Test
    fun fallsBackToNameArtistWhenGuidMissing() {
        val d = AlbumIntroStore.parse(json)
        // 真实数据里的情况：库里的 albumId 与 JSON 的 guid 对不上
        val rec = d.pick("e22d6f66b67d41b09b63af91a3c2371d", "黑色柳丁", "陶喆")
        assertEquals("按名字+艺人兜底命中的正文", rec?.body)
    }

    @Test
    fun pureNameIndexIsNotUsed() {
        val d = AlbumIntroStore.parse(json)
        // byName 里有「黑色柳丁」，但艺人对不上 → 必须不命中，避免同名串台
        assertNull(d.pick("e22d6f66b67d41b09b63af91a3c2371d", "黑色柳丁", "周杰伦"))
        assertFalse(d.has("e22d6f66b67d41b09b63af91a3c2371d", "黑色柳丁", "周杰伦"))
    }

    @Test
    fun artistKeyNormalizesWidthCaseAndSpaces() {
        val d = AlbumIntroStore.parse(json)
        assertTrue(d.has("nope", " 黑色 柳丁 ", " 陶 喆 "))
        assertEquals("黑色柳丁|陶喆", AlbumIntroStore.artistKey(" 黑色 柳丁 ", " 陶 喆 "))
        assertEquals("11月的萧邦|jaychou", AlbumIntroStore.artistKey("11月的萧邦", "Jay Chou"))
        assertEquals("abc(1)|abc", AlbumIntroStore.artistKey(" ＡＢＣ（１） ", " A B C "))
    }

    @Test
    fun appleArtistAliasKeyAlsoWorks() {
        val d = AlbumIntroStore.parse(json)
        // 服务端同时写 local a 和 Apple aa 两种 key；换库后本地标签用英文名也能命中
        assertEquals("Apple 艺人别名索引命中的正文", d.pick("other-guid", "11月的萧邦", "Jay Chou")?.body)
    }

    @Test
    fun emptyArtistUsesEmptyKey() {
        val d = AlbumIntroStore.parse(
            """{"albums":{},"byNameArtist":{"无名专辑|":{"n":"无名专辑","t":"无艺人时按名字+空艺人命中"}}}"""
        )
        assertEquals("无艺人时按名字+空艺人命中", d.pick("x", "无名专辑", "")?.body)
        assertEquals("无艺人时按名字+空艺人命中", d.pick("x", "无名专辑", null)?.body)
    }

    @Test
    fun missingAlbumReturnsNullAndDoesNotRender() {
        val d = AlbumIntroStore.parse(json)
        assertNull(d.pick("unknown-guid", "不存在的专辑", "未知艺人"))
        assertFalse(d.has("unknown-guid", "不存在的专辑", "未知艺人"))
    }

    @Test
    fun blankTextFallsBackToShort() {
        val d = AlbumIntroStore.parse(json)
        assertEquals("摘要兜底", d.albums["onlyshort"]?.body)
    }

    @Test
    fun emptyTextAndShortMeansNoBody() {
        val d = AlbumIntroStore.parse("""{"albums":{"g":{"n":"x","t":"","s":""}},"byName":{},"byNameArtist":{}}""")
        assertNull(d.albums["g"]?.body)
        // body 为 null 的一律不算「有介绍」
        assertNull(d.pick("g", null, null))
    }

    @Test
    fun toleratesLongFormKeys() {
        val d = AlbumIntroStore.parse(
            """{"albums":{"g":{"name":"N","artist":"A","text":"正文","appleName":"AN","appleArtist":"AA","appleId":"1","matchedBy":"name+artist","confidence":"high"}},"byName":{},"byNameArtist":{}}"""
        )
        assertEquals("N", d.albums["g"]?.name)
        assertEquals("AN", d.albums["g"]?.appleName)
        assertEquals("AA", d.albums["g"]?.appleArtist)
        assertEquals("正文", d.pick("g", null, null)?.body)
    }

    // —— 歌手页「代表专辑」的选取（与 AppViewModel.introAlbums 同一口径）——

    /** 复刻 AppViewModel.introAlbums 的规则：只要有介绍的，按 guid 哈希稳定取前 2。 */
    private fun pickFeatured(d: AlbumIntroStore.Data, albums: List<Triple<String, String, String>>): List<String> {
        fun rank(guid: String): Long {
            var h = 1125899906842597L
            for (c in guid) h = 31 * h + c.code
            return h and Long.MAX_VALUE
        }
        return albums
            .filter { (g, n, a) -> d.has(g, n, a) }
            .sortedBy { (g, _, _) -> rank(g) }
            .take(2)
            .map { it.first }
    }

    @Test
    fun featuredTakesOnlyAlbumsWithIntro() {
        val d = AlbumIntroStore.parse(json)
        val out = pickFeatured(
            d,
            listOf(
                Triple("ac08282f50f14f569f82ce7b1fc8577d", "11月的萧邦", "周杰伦"),  // 有
                Triple("no-intro-1", "没介绍的专辑", "某艺人"),                      // 无
                Triple("dc33103369204b65ae6b6afea73ce584", "黑色柳丁", "陶喆"),    // 有
                Triple("no-intro-2", "也没介绍", "某艺人"),                          // 无
            ),
        )
        assertEquals(setOf("ac08282f50f14f569f82ce7b1fc8577d", "dc33103369204b65ae6b6afea73ce584"), out.toSet())
    }

    @Test
    fun featuredHiddenWhenNoIntroAtAll() {
        val d = AlbumIntroStore.parse(json)
        // 一张介绍都没有 → 空列表 → 界面整块不渲染
        assertTrue(pickFeatured(d, listOf(Triple("x", "无关专辑", "甲"), Triple("y", "另一张", "乙"))).isEmpty())
    }

    @Test
    fun featuredOrderIsStableAcrossCalls() {
        val d = AlbumIntroStore.parse(json)
        val albums = listOf(
            Triple("ac08282f50f14f569f82ce7b1fc8577d", "11月的萧邦", "周杰伦"),
            Triple("dc33103369204b65ae6b6afea73ce584", "黑色柳丁", "陶喆"),
        )
        // 同样的输入多次调用结果一致（哈希固定，不用随机种子）
        assertEquals(pickFeatured(d, albums), pickFeatured(d, albums))
        // 输入顺序不同也一致
        assertEquals(pickFeatured(d, albums), pickFeatured(d, albums.reversed()))
    }

    @Test
    fun featuredShowsSingleCardWhenOnlyOneHasIntro() {
        val d = AlbumIntroStore.parse(json)
        val out = pickFeatured(
            d,
            listOf(
                Triple("ac08282f50f14f569f82ce7b1fc8577d", "11月的萧邦", "周杰伦"),
                Triple("nope", "无介绍", "某艺人"),
            ),
        )
        assertEquals(listOf("ac08282f50f14f569f82ce7b1fc8577d"), out)
    }

    @Test
    fun shortBodyIsRealButNotCardWorthy() {
        // Apple 对单曲只给一句简介：数据有效（能渲染到专辑页），但不够撑起大卡
        val short = "安静有时释放有时，记忆碎片与情绪收拢成歌。"
        val d = AlbumIntroStore.parse(
            """{"albums":{"g":{"n":"X (Deluxe Edition)","t":"$short"}},"byName":{},"byNameArtist":{}}"""
        )
        assertTrue(d.has("g", null, null))
        assertFalse(d.hasCardWorthy("g", null, null))
        assertEquals(short, d.pick("g", null, null)?.body)
    }

    @Test
    fun longBodyIsCardWorthy() {
        val long = "长".repeat(AlbumIntroStore.MIN_CARD_BODY)
        val d = AlbumIntroStore.parse("""{"albums":{"g":{"n":"N","t":"$long"}},"byName":{},"byNameArtist":{}}""")
        assertTrue(d.hasCardWorthy("g", null, null))
    }

    @Test
    fun minCardBodyIsTheThreshold() {
        // 正好等于阈值算够长，少一个字不算
        val exact = "长".repeat(AlbumIntroStore.MIN_CARD_BODY)
        val under = "长".repeat(AlbumIntroStore.MIN_CARD_BODY - 1)
        val d = AlbumIntroStore.parse(
            """{"albums":{"a":{"n":"A","t":"$exact"},"b":{"n":"B","t":"$under"}},"byName":{},"byNameArtist":{}}"""
        )
        assertTrue(d.hasCardWorthy("a", null, null))
        assertFalse(d.hasCardWorthy("b", null, null))
    }
}
