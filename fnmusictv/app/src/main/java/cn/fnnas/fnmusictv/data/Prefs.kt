package cn.fnnas.fnmusictv.data

import android.content.Context

object Prefs {
    private const val NAME = "fnmusic"
    private const val KEY_RECENT = "recentLogins"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** 上次成功登录的地址；新装用户为空，登录页据此显示空白表单。 */
    var server: String
        get() = sp(AppContextHolder.ctx).getString("server", "") ?: ""
        set(value) = sp(AppContextHolder.ctx).edit().putString("server", value).apply()

    var username: String
        get() = sp(AppContextHolder.ctx).getString("username", "") ?: ""
        set(value) = sp(AppContextHolder.ctx).edit().putString("username", value).apply()

    /** 上次成功登录的密码（仅「保持登录」时保存；登录页用来显示「已保存密码」）。 */
    var password: String
        get() = sp(AppContextHolder.ctx).getString("password", "") ?: ""
        set(value) = sp(AppContextHolder.ctx).edit().putString("password", value).apply()

    var token: String?
        get() = sp(AppContextHolder.ctx).getString("token", null)
        set(value) = sp(AppContextHolder.ctx).edit().putString("token", value).apply()

    /** NAS 访问码（未启用时为空；非空时随请求发送 x-access-code）。 */
    var accessCode: String
        get() = sp(AppContextHolder.ctx).getString("accessCode", "") ?: ""
        set(value) = sp(AppContextHolder.ctx).edit().putString("accessCode", value).apply()

    /**
     * 播放页软件增益级别（0 = 关闭，1 级 = 1 dB）。
     * 进程冷启动时由 [cn.fnnas.fnmusictv.App.onCreate] 清零；同一进程内 OK / 返回时落盘并保留。
     */
    var gainLevel: Int
        get() = sp(AppContextHolder.ctx).getInt("gainLevel", 0)
        set(value) = sp(AppContextHolder.ctx).edit().putInt("gainLevel", value).apply()

    /** 播放页是否显示译文（默认开）。只影响渲染，不会重新请求或解析歌词。 */
    var showTranslation: Boolean
        get() = sp(AppContextHolder.ctx).getBoolean("showTranslation", true)
        set(value) = sp(AppContextHolder.ctx).edit().putBoolean("showTranslation", value).apply()

    /** 播放页是否显示歌词（默认开）。只影响渲染，不会重新请求或解析歌词。 */
    var showLyrics: Boolean
        get() = sp(AppContextHolder.ctx).getBoolean("showLyrics", true)
        set(value) = sp(AppContextHolder.ctx).edit().putBoolean("showLyrics", value).apply()

    /**
     * 最近成功登录的服务器 + 账号（最多 5 条，最新在前），供登录页「历史」按钮使用。
     * 存储格式：每行 `http|https` + TAB + 服务器 + TAB + 账号。
     */
    fun recentLogins(): List<Triple<String, String, Boolean>> =
        sp(AppContextHolder.ctx).getString(KEY_RECENT, "")
            .orEmpty()
            .split('\n')
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split('\t')
                if (parts.size == 3) {
                    Triple(parts[1], parts[2], parts[0] == "https")
                } else {
                    null
                }
            }

    fun addRecentLogin(server: String, username: String, useHttps: Boolean) {
        val head = (if (useHttps) "https" else "http") + "\t" + server + "\t" + username
        val entries = ArrayList<String>()
        entries.add(head)
        for ((s, u, h) in recentLogins()) {
            val line = (if (h) "https" else "http") + "\t" + s + "\t" + u
            if (line != head && entries.size < 5) entries.add(line)
        }
        sp(AppContextHolder.ctx).edit().putString(KEY_RECENT, entries.joinToString("\n")).apply()
    }

    fun clearRecentLogins() {
        sp(AppContextHolder.ctx).edit().remove(KEY_RECENT).apply()
    }
}

object AppContextHolder {
    lateinit var ctx: Context
}
