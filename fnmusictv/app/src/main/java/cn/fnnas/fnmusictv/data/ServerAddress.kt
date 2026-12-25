package cn.fnnas.fnmusictv.data

/**
 * NAS 地址解析规则（登录页「NAS 地址」一栏）：
 *
 * - 默认协议 **http**（勾 HTTPS 时用 https；输入里自带的 scheme 优先）；
 * - 默认端口 **5666**（飞牛音乐服务的默认端口）；
 * - 用户**手填端口**（如 `192.168.1.100:8080`）时以手填为准；
 * - 表单只显示 `主机[:端口]`，默认端口不显示（`http://h:5666` → `h`，`http://h:8080` → `h:8080`）。
 *
 * 这几条规则同时被「登录提交」和「会话恢复」使用，避免两处各写一套导致保存的地址与提交的不一致。
 */
object ServerAddress {

    /** 飞牛音乐服务默认端口。 */
    const val DEFAULT_PORT = 5666

    private val SCHEMES = listOf("https://", "http://")

    /** 表单输入 → 完整 base URL（含 scheme 与端口）；空输入返回空串。 */
    fun toBaseUrl(raw: String, useHttps: Boolean): String {
        var text = raw.trim()
        if (text.isEmpty()) return ""
        // 允许直接粘「http://host:5666/music/api/v1」这类完整地址。
        text = text.trimEnd('/')
        text = text.removeSuffix("/music/api/v1").removeSuffix("/api/v1").removeSuffix("/music")
        text = text.trimEnd('/')
        if (text.isEmpty()) return ""

        val explicit = SCHEMES.firstOrNull { text.startsWith(it, ignoreCase = true) }
        val scheme = when {
            explicit != null -> explicit.removeSuffix("://").lowercase()
            useHttps -> "https"
            else -> "http"
        }
        val hostPort = (if (explicit != null) text.substring(explicit.length) else text).trim().trimEnd('/')
        if (hostPort.isEmpty()) return ""
        // 路径部分不属于服务器地址。
        val hostOnly = hostPort.substringBefore('/')
        if (hostOnly.isEmpty()) return ""
        return "$scheme://" + withDefaultPort(hostOnly)
    }

    /** base URL → 登录表单里显示的样子：去掉 scheme，默认端口也去掉。 */
    fun toDisplay(base: String): String {
        var text = base.trim()
        for (scheme in SCHEMES) {
            if (text.startsWith(scheme, ignoreCase = true)) {
                text = text.substring(scheme.length)
                break
            }
        }
        text = text.trimEnd('/')
        if (text.isEmpty()) return ""
        if (hasPort(text) && portOf(text) == DEFAULT_PORT) {
            return text.substring(0, text.lastIndexOf(':'))
        }
        return text
    }

    /** 地址是否以 https 开头（历史记录 / 表单回填用）。 */
    fun isHttps(base: String): Boolean = base.trim().startsWith("https://", ignoreCase = true)

    /** 没写端口就补默认端口；写了（含非法）就按用户写的原样保留。 */
    private fun withDefaultPort(hostPort: String): String =
        if (hasPort(hostPort)) hostPort else "$hostPort:$DEFAULT_PORT"

    /** 判断 `host[:port]` 是否带端口（兼容 `[IPv6]:port`）。 */
    private fun hasPort(hostPort: String): Boolean {
        val idx = hostPort.lastIndexOf(':')
        if (idx < 0 || idx == hostPort.length - 1) return false
        if (hostPort.startsWith("[")) {
            val end = hostPort.indexOf(']')
            return end in 0 until idx
        }
        // 裸 IPv6（多个冒号）不带端口。
        if (hostPort.count { it == ':' } > 1) return false
        return hostPort.substring(idx + 1).all { it in '0'..'9' }
    }

    private fun portOf(hostPort: String): Int? =
        hostPort.substringAfterLast(':', "").toIntOrNull()
}
