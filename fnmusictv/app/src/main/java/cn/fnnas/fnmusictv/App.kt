package cn.fnnas.fnmusictv

import android.app.Application
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.Diag
import cn.fnnas.fnmusictv.data.Prefs

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        AppContextHolder.ctx = this
        // 用户要求：仅在进程冷启动 / force-stop 后重开时把音频增益清零；
        // 同一进程内从桌面回到 app（Activity 重建或回前台）保留会话档位。
        // 放在 Application.onCreate（每进程只执行一次），不要放到 AppViewModel.init。
        Prefs.gainLevel = 0
        Diag.i(
            "App.onCreate debug=${BuildConfig.DEBUG} version=${BuildConfig.VERSION_NAME} " +
                "pkg=$packageName"
        )
        // 预解析内嵌 SF Pro 可变字体（21.5MB）：Resources 会缓存解析后的 Typeface，
        // 避免首个页面在主线程解析字体卡一下；后台线程且不阻塞启动，解析失败不影响启动。
        Thread { runCatching { resources.getFont(R.font.sf_pro) } }.start()
    }

    companion object {
        lateinit var instance: App
            private set
    }
}
