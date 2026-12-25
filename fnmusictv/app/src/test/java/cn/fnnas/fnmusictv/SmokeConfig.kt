package cn.fnnas.fnmusictv

/**
 * 真实 NAS 联调冒烟测试的配置（不进版本库）。
 *
 * 取值顺序：**环境变量** → 工作目录下的 `local-smoke.properties`（已被 `.gitignore` 排除）。
 * 都缺省时返回默认地址（旧内网），此时冒烟用例会因连不上而失败——这是预期行为，
 * 它只是「需要一个可达 NAS」的用例，不是构建门槛。
 *
 * 用法：
 * ```
 * export FNMUSIC_SMOKE_BASE=http://192.168.x.x:5666
 * export FNMUSIC_SMOKE_USER=admin
 * export FNMUSIC_SMOKE_PASS=******
 * ```
 * 或在 `fnmusictv/local-smoke.properties` 写：
 * ```
 * base=http://192.168.x.x:5666
 * user=admin
 * pass=******
 * ```
 */
internal object SmokeConfig {
    private const val DEFAULT_BASE = "http://192.168.1.100:5666"

    private val local: java.util.Properties by lazy {
        val file = java.io.File("local-smoke.properties")
        java.util.Properties().apply {
            if (file.isFile) file.inputStream().use { load(it) }
        }
    }

    private fun pick(env: String, key: String, fallback: String = ""): String =
        System.getenv(env)?.takeIf { it.isNotBlank() }
            ?: local.getProperty(key)?.takeIf { it.isNotBlank() }
            ?: fallback

    val base: String = pick("FNMUSIC_SMOKE_BASE", "base", DEFAULT_BASE)
    val user: String = pick("FNMUSIC_SMOKE_USER", "user")
    val pass: String = pick("FNMUSIC_SMOKE_PASS", "pass")

    /** 没配账号密码时直接跳过：避免用例里出现任何明文口令。 */
    fun hasCredentials(): Boolean = user.isNotBlank() && pass.isNotBlank()
}