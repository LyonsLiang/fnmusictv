package cn.fnnas.fnmusictv

import cn.fnnas.fnmusictv.data.ServerAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** NAS 地址规则：默认 http、默认端口 5666、手填端口优先。 */
class ServerAddressTest {

    @Test
    fun bareHostGetsHttpAndDefaultPort() {
        assertEquals("http://192.168.1.100:5666", ServerAddress.toBaseUrl("192.168.1.100", false))
        assertEquals("http://nas.local:5666", ServerAddress.toBaseUrl("nas.local", false))
    }

    @Test
    fun manuallyTypedPortWins() {
        assertEquals("http://192.168.1.100:8080", ServerAddress.toBaseUrl("192.168.1.100:8080", false))
        assertEquals("http://192.168.1.100:5000", ServerAddress.toBaseUrl("192.168.1.100:5000", false))
        // 手填的就是默认端口，也照原样保留（不重复追加）。
        assertEquals("http://192.168.1.100:5666", ServerAddress.toBaseUrl("192.168.1.100:5666", false))
    }

    @Test
    fun httpsToggleOrExplicitScheme() {
        assertEquals("https://nas.local:5666", ServerAddress.toBaseUrl("nas.local", true))
        // 输入里写了 scheme 就按输入的来。
        assertEquals("https://nas.local:5666", ServerAddress.toBaseUrl("https://nas.local", false))
        assertEquals("http://nas.local:5666", ServerAddress.toBaseUrl("http://nas.local", true))
        assertEquals("https://nas.local:8443", ServerAddress.toBaseUrl("https://nas.local:8443", false))
    }

    @Test
    fun toleratesWhitespaceTrailingSlashAndPaths() {
        assertEquals("http://192.168.1.100:5666", ServerAddress.toBaseUrl("  192.168.1.100/  ", false))
        assertEquals("http://192.168.1.100:5666", ServerAddress.toBaseUrl("http://192.168.1.100", false))
        assertEquals("http://192.168.1.100:5666", ServerAddress.toBaseUrl("http://192.168.1.100:5666/music/api/v1", false))
    }

    @Test
    fun emptyStaysEmpty() {
        assertEquals("", ServerAddress.toBaseUrl("", false))
        assertEquals("", ServerAddress.toBaseUrl("   ", true))
    }

    @Test
    fun displayHidesSchemeAndDefaultPort() {
        assertEquals("192.168.1.100", ServerAddress.toDisplay("http://192.168.1.100:5666"))
        assertEquals("192.168.1.100", ServerAddress.toDisplay("https://192.168.1.100:5666/"))
        assertEquals("192.168.1.100:8080", ServerAddress.toDisplay("http://192.168.1.100:8080"))
        assertEquals("", ServerAddress.toDisplay(""))
    }

    @Test
    fun displayAndNormalizeRoundTrip() {
        for (raw in listOf("192.168.1.100", "192.168.1.100:8080", "nas.local", "https://nas.local:9000")) {
            val base = ServerAddress.toBaseUrl(raw, false)
            val again = ServerAddress.toBaseUrl(ServerAddress.toDisplay(base), ServerAddress.isHttps(base))
            assertEquals(base, again)
        }
    }

    @Test
    fun httpsDetection() {
        assertTrue(ServerAddress.isHttps("https://nas.local:5666"))
        assertTrue(ServerAddress.isHttps("  HTTPS://nas.local"))
        assertFalse(ServerAddress.isHttps("http://nas.local:5666"))
        assertFalse(ServerAddress.isHttps("nas.local"))
    }
}
