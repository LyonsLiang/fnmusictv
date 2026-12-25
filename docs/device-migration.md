# 上机调试准备：迁移到内网 + 电视真机

> 目标：把 `fnmusictv` 从「Windows + MuMu 模拟器（1920×1080）」切到「内网 + 小米电视 S Mini LED 85" 2024 真机」调试。
> 本文只讲**怎么把环境和流程准备好**；逐页面的用例清单在 `docs/qa-device.md`（阶段一～四十三 + 44.1～44.36），设计取值在 `docs/design-spec.md`。
> 最后更新：2026-12-22 上午（ui50；单测 104 例：102 通过 + 2 例联网冒烟跳过；已加 E02～E26；2026-12-21 收尾：标签歌词 / 服务端优先 + 在线逐字补齐（混合 C）、LRC 回落非当前行空心回归修复、恢复在线逐字歌词与辉光、专辑详情页 CSS 阴影预烘焙修复滚动 / 选曲卡顿、专辑当前播放行动态波形高度 -30%、专辑封面 / 胶囊阴影与圆角、顶栏字重、顶栏气泡字重跟随（ui47）、顶栏气泡颜色 / 图标跟随（ui48）、短专辑「更多」区块不被固定封面遮挡（ui49）、歌手页从专辑返回还原（ui50）、播放三角素材、资料库滚动缓动；性能探索暂停；Windows 命令为历史备用，现行构建 / 部署 / 环境以 [`../README.md`](../README.md) §5 与 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md) 的「环境速查」为准）。

---

## 0. 现状快照（迁之前先对齐事实）

| 项 | 当前值 |
| --- | --- |
| 包名 / 命名空间 | `cn.fnnas.fnmusictv` |
| 版本 | versionCode 1 / versionName `0.1.0` |
| compileSdk / targetSdk / minSdk | 36 / 34 / 26 |
| 语言与框架 | Kotlin 2.3 + Jetpack Compose（BOM 2025.09.01）+ Media3 ExoPlayer 1.8.0 + OkHttp 4.12 |
| 构建 | Gradle 8.14（wrapper）、JDK 21、AGP 声明于 `settings.gradle.kts` |
| 屏幕假设 | 1920×1080 横屏，**1dp = 1px**（所有设计值按此写死） |
| 默认服务器 | 代码里两处写死 `http://192.168.1.100:5666`（见 §2.1），实际以登录页填入的地址为准 |
| 产物 | `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（**2026-12-22 ui50 正式发包**，release 外部签名，`1ac6c61a…ab3962c7`）；`_work/apk/fnmusictv-0.1.0-release-ui50-2026-12-22.apk`（同构建测试包）；`app/build/outputs/apk/debug/app-debug.apk`（历史 debug 构建） |
| 签名 | release 已用测试 keystore 外部签名：`tools/fnmusictv-release.keystore` + build-tools 的 `zipalign` / `apksigner`（gradle 仍不配 signingConfig）；debug 包用 debug 签名（见 §3.3） |
| 明文 HTTP | `android:usesCleartextTraffic="true"`（局域网 http 必需，见 §7） |
| 单测 | 104 例：102 通过 + 2 例联网冒烟默认跳过（Robolectric 截图/逻辑 + 歌词解析；2026-12-22 上午 ui50 口径），全绿 |
| 未验证项 | 设置页「实验室」面板交互（Y-03）：验证时误触退出登录，模拟器会话被清空且未存密码 |

---

## 1. 迁移前必须确认的三件事

1. **NAS 的内网访问方式**：地址（IP 或内网域名）、端口（默认 `5666`）、是否走 https、证书是否自签。
2. **电视和 NAS / 构建机是否同网段**：电视若不是同一网段（很多是访客 Wi-Fi / AP 隔离），登录和播放都会超时。
3. **谁来装 APK**：U 盘安装（最省事）还是 `adb connect` 无线调试（推荐，能抓日志）。

---

## 2. 网络与服务器地址

### 2.1 代码里写死的默认地址（迁内网要改或确认）

| 位置 | 内容 | 影响 |
| --- | --- | --- |
| `data/FnHttp.kt:14` | `@Volatile var baseUrl: String = "http://192.168.1.100:5666"` | 请求基地址的初值 |
| `data/FnApi.kt:296` | `if (raw.isBlank()) return "http://192.168.1.100:5666"` | 地址补全的兜底值 |

- 如果内网 NAS 就是 `192.168.1.100:5666`：**不用改**，登录页直接填这个地址即可。
- 如果换了地址：改这两处默认值重新打包；或者不改代码，**每次在登录页手填**（推荐先用这种方式试，确认内网可达后再决定是否改默认值）。
- 登录页地址支持简化写法：填 `192.168.1.100` 会自动补成 `http://…:5666`；手填端口优先。

### 2.2 连通性自查（在电视上或同网段 PC 上）

```powershell
# 端口是否通（PC 上）
Test-NetConnection 192.168.1.100 -Port 5666
# 服务端是否响应（PC 上）
curl.exe -s -o NUL -w "%{http_code}`n" http://192.168.1.100:5666/music/api/v1/health
```

电视上没法直接 curl，验证方式就是**应用里登录**：登录成功 = 网络通；`网络错误` = 网络/端口；`账号或密码错误` = 通但凭据不对。

### 2.3 内网注意事项

- **AP 隔离 / 访客网络**：电视连不上 NAS 的头号原因，先关隔离或换主网络。
- **DHCP 续租换 IP**：NAS 建议在路由器上做静态绑定，否则地址一变，登录页要重填。
- **IPv6**：应用按 IPv4 写地址，别填只有 IPv6 的地址。
- **防火墙**：Windows 构建机装 APK 走 adb 时，首次连接要允许 `adb.exe` 通过防火墙（私网）。

---

## 3. 构建机准备

> 2026-11-25 起，本仓库也有一套 **NAS（Linux）构建链**：JDK 21 / Gradle 8.14 / Android SDK 36 全在 `tools/`，命令与坑见 [`.dsh-handoff/handoff-session-lyrics-parity.md`](../.dsh-handoff/handoff-session-lyrics-parity.md) §2；现行 release 构建 + 签名 + AOT 部署用 `_work/tv/deploy.sh`（构建命令见 [`.dsh-handoff/README.md`](../.dsh-handoff/README.md)「环境速查」）。下面保留 Windows 流程作为备用。

### 3.1 环境

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.12.1"
# 构建（产物见 §3.2）
C:\Users\<你>\.gradle\wrapper\dists\gradle-8.14-bin\<hash>\gradle-8.14\bin\gradle.bat `
  -g C:\work\am_tv\.gradle-home --console=plain -p C:\work\am_tv\fnmusictv :app:assembleDebug
```

- 本仓库**自带** `gradle-8.14` wrapper 与工作区级 Gradle Home（`C:\work\am_tv\.gradle-home`），换机器时把整个 `.gradle-home` 一起拷走可以少下一次依赖。
- 依赖走阿里云镜像（`settings.gradle.kts` 已配），内网如果完全不能出网，见 §3.4。

### 3.2 产物

| 产物 | 路径 |
| --- | --- |
| **release APK（主用，真机/模拟器）** | `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（`assembleRelease` → zipalign → apksigner 外部签名；**2026-12-22 深夜 ui52：播放页版式对齐 Apple 参考图（歌词右缘 1732 / 歌名顶 765 / 歌手顶 800）、超长歌名右缘渐隐、对唱 person 计数修复（2 人 + 合唱仍分左右）/ 保留 ui51 TTML 逐字 / 对唱左右对齐 / iTunesMetadata 译文 / 混合 C 歌词 / 阴影与圆角预烘焙 / 顶栏气泡跟随 / 歌手页返回还原**，APK SHA-256 `a55c1b6b…20f62bf6d`） |
| 调试 APK（历史构建） | `fnmusictv/app/build/outputs/apk/debug/app-debug.apk` → 归档副本 `dist/飞牛音乐-fnmusictv-0.1.0.apk`（debug 签名） |
| 源码快照 | `dist/fnmusictv-src.zip`（2026-12-22 重新打包，含 TTML 解析 / 对唱 / 播放页版式与超长歌名源码 / 测试，142 文件） |
| 真机/模拟器截图 | `dist/screenshots/device/`（当前 144 张，含 2026-12-19 五节滚动模型证据 `artist-scroll-*` / `album-scroll-*` / `song-scroll-*` / `recent-scroll-*` / `playlist-scroll-*`） |

校验电视上的包与 `dist` 一致：

```bash
adb shell pm path cn.fnnas.fnmusictv            # 拉出 base.apk
sha256sum base.apk dist/飞牛音乐-fnmusictv-0.1.0-release.apk   # 应相同
```

### 3.3 签名（重要）

- **当前主用 release 签名（测试 keystore）**：`tools/fnmusictv-release.keystore`（alias / 密码见本机配置，**不入库**）；`assembleRelease` 后 `zipalign -f 4` + `apksigner sign`，产物放 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；装完必须 `adb shell cmd package compile -m speed -f cn.fnnas.fnmusictv` 做 AOT，否则掉帧。
- debug 包用 debug 签名，与 release **签名不同**：覆盖安装前先 `adb uninstall cn.fnnas.fnmusictv`。长期发布前建议换正式 keystore（放仓库外、密码用环境变量或 `keystore.properties`，**不要提交**）。
- 如果之前电视上装过别的 key 签的同包名应用，装不上时先卸载：`adb uninstall cn.fnnas.fnmusictv`。

### 3.4 完全离网构建（可选）

内网构建机不能出网时：

1. 先在能出网的机器上跑一次 `:app:assembleDebug`，把 `C:\work\am_tv\.gradle-home`（含 caches）+ `%USERPROFILE%\.gradle` 一起拷过去；
2. 构建时加 `--offline`；
3. Robolectric 单测需要 `android-all-instrumented-*.jar`，按 `build.gradle.kts` 注释把它平铺到 `C:\work\am_tv\.robolectric-deps\`，测试会自动改用它（离线跑测试）。

---

## 4. 电视（小米电视 S Mini LED 85" 2024）准备

### 4.1 一次性设置

1. **开发者模式**：设置 → 关于 → 连续点「版本号」7 次，出现「开发者选项」。
2. **USB 调试 / 无线调试**：开发者选项里打开「USB 调试」；无线调试在小米上通常是「网络调试」或通过 USB 首次授权后 `adb tcpip 5555`。
3. **未知来源安装**：设置 → 安全 → 允许安装未知来源应用（或首次安装时按提示允许「文件管理器/U 盘」）。
4. **输入法/网络**：确认电视已连内网 Wi-Fi（有线更好）。

### 4.2 两种安装方式

**A. U 盘（最稳，不需要 adb）**

1. 把 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 拷到 U 盘（FAT32/exFAT 均可）；
2. U 盘插电视 → 用电视的「媒体中心/U 盘」打开该 apk → 安装；
3. 装完在「应用」里找到「飞牛音乐」图标（`android:banner` 已配 TV 横幅）。

**B. adb 无线（推荐，能抓日志）**

```powershell
$adb = "C:\Users\<你>\AppData\Local\Android\Sdk\platform-tools\adb.exe"
& $adb connect <电视IP>:5555        # 首次会弹「允许调试」对话框，用遥控器确认
& $adb devices                       # 看到 device 才算通
& $adb -s <电视IP>:5555 install -r "dist\飞牛音乐-fnmusictv-0.1.0-release.apk"
& $adb -s <电视IP>:5555 shell cmd package compile -m speed -f cn.fnnas.fnmusictv   # AOT，否则掉帧
& $adb -s <电视IP>:5555 shell am start -n cn.fnnas.fnmusictv/.MainActivity
```

小米电视若 5555 连不上：先用 USB 线连一次 `adb devices` 授权，再 `adb tcpip 5555`，拔线后用 IP 连。

### 4.3 遥控器按键对照（应用里的行为）

| 遥控器 | KeyEvent | 应用内行为 |
| --- | --- | --- |
| 方向键 | DPAD_UP/DOWN/LEFT/RIGHT | 焦点移动（显式焦点链，见 design-spec §5.1 / §12） |
| OK / 确定 | DPAD_CENTER / ENTER | 打开、播放、确认 |
| 返回 | BACK | 分层返回：内容 → 左栏 → 顶栏 → 首页；弹层（排序菜单/实验室/上下文菜单）关弹层 |
| 菜单键（部分遥控器有，或长按 OK） | MENU | 专辑/歌曲的上下文菜单、队列 |
| 音量/电源 | 系统处理 | 应用不拦截 |

> 如果电视遥控器没有「菜单键」，需要准备替代入口（长按 OK 或设置页），这是上机时要重点确认的一条。

### 4.4 屏幕与缩放

- 应用假定 **1920×1080 横屏、1dp=1px**。小米电视 4K 面板通常系统按 1080p 渲染，但**部分机型 UI 有缩放（overscan）**：如果界面四周被裁，去 设置 → 图像 → 「屏幕缩放/过扫描」调成 100% 或「点对点」。
- 首次启动先看顶栏是否完整、左右留白是否对称（设计：内容左缘 x=439、右留白 78）。

---

## 5. 上机调试流程（建议顺序）

1. **装机 + 启动**：冷启动看启动页/登录页是否正常（首次启动无 token 直接进登录页）。
2. **登录**：NAS 地址填内网地址 → 账号密码 → 勾「保持登录」→ 登录。
   - 失败分支：网络错误 / 账号密码错误 / 服务端版本不符（`关于` 里可看到 `服务端 x.y.z`）。
3. **首页**：顶栏胶囊、滑块阴影、大卡片文字对比度（浅底是否自动切深灰）、横向滚动。
4. **焦点链**（最容易在真机上暴露问题，逐条走）：
   - 顶栏 ← → 切项、↓ 进内容、↑ 回顶栏；
   - 首页大卡左右、上下排；
   - 资料库：顶栏 ↓ → 左栏首项；左栏 ←/→/↑/↓；内容 ← 回到**对应那一节**的左栏项；BACK 分层；
   - 新发现：OK 进页后焦点留在「新发现」，↓ 进第一张卡（**首排卡片放大不被裁**）；
   - 设置：↓ 进「账户」行，行间 ↓，实验室面板打开/关闭。
5. **播放**：点歌 → 全屏播放页（2026-12-20 起为 Xbox 版式：封面取色纯色背景 / 540 封面 / 74px 歌词；全 App SF Pro（播放页 700 / 其他页 500；中文系统 fallback））→ 封面圆角 / 歌词滚动 / 进度条 → 音量增益面板 → 队列。
   - 重点看：首帧时间、切歌是否有爆音、进度条拖动、歌词与音频同步。
6. **返回分层**：内容 → 左栏 → 顶栏 → 首页，逐层确认不会「一步跳到底」也不会卡住。
7. **长稳**：连续播放 30 分钟以上，看内存（`adb shell dumpsys meminfo cn.fnnas.fnmusictv`）与是否掉帧。

---

## 6. 抓日志与问题定位

```powershell
$adb = "C:\Users\<你>\AppData\Local\Android\Sdk\platform-tools\adb.exe"; $serial = "<电视IP>:5555"
# 清空后复现问题，再抓
& $adb -s $serial logcat -c
& $adb -s $serial logcat -d *:E AndroidRuntime:E ExoPlayerImplInternal:E | Out-File -Encoding utf8 _work\logcat-tv.txt

# 崩溃栈
& $adb -s $serial logcat -d | Select-String -Pattern "FATAL|AndroidRuntime|cn.fnnas.fnmusictv" | Select-Object -Last 60

# 进程内存 / 是否 ANR
& $adb -s $serial shell dumpsys meminfo cn.fnnas.fnmusictv
& $adb -s $serial shell dumpsys activity processes | Select-String fnmusictv
```

常见日志关键字：

| 关键字 | 含义 |
| --- | --- |
| `ExoPlaybackException` / `DecoderInitializationException` | 电视解码器不支持该音频/容器（重点：FLAC/ALAC/多声道） |
| `UnknownHostException` / `ConnectException` / `SocketTimeoutException` | 网络或 NAS 地址问题 |
| `401` / `403` | token 过期，需重新登录 |
| `ANR in cn.fnnas.fnmusictv` | 主线程阻塞（图片解码/大列表） |

---

## 7. 内网安全与合规提醒

- `usesCleartextTraffic="true"` 是为了局域网 http 能跑；如果 NAS 支持 https，建议后面换成 https + 自签证书（需要在 `res/xml/network_security_config.xml` 里信任该证书，或系统安装 CA）。
- 登录 token 存在 SharedPreferences 明文（`shared_prefs/fnmusic.xml`），电视属于家庭内网设备，风险可接受，但**不要把带 token 的截图/日志直接发出去**。
- 调试用的 adb 端口用完后关掉（开发者选项里关 USB/网络调试），避免同网段任意设备连上。
- 密码不要写进任何提交文件。

---

## 8. 上机验收清单（对照打勾）

- [ ] 装机成功，图标/横幅正常，可冷启动（无闪退）
- [ ] 登录成功，`关于` 显示的服务端版本正确
- [ ] 首页：顶栏胶囊、滑块阴影、大卡文字对比度、横向滚动正常
- [ ] 资料库：左栏 ↔ 内容焦点链、BACK 分层、歌曲行高亮、排序菜单生效且与服务端一致
- [ ] 专辑网格：第一排聚焦不被裁；最近添加同样
- [ ] 艺人 / 播放列表 / 搜索：进入、返回、焦点不丢
- [ ] 新发现：↓ 进网格、首排卡片不被裁
- [ ] 播放页：封面圆角（当前 16）、封面 540 @ (80,212)、纯色取色背景、歌词 74 / 行距 92 / 译文 30 / 未唱 28% 白、歌词加粗、封面底 / 右侧淡阴影、进度条、音量增益、队列（封面 540）
- [ ] 设置：账户 / 通用（关于、退出登录）/ 实验室；实验室面板开关与返回关闭
- [ ] 长稳 30 分钟：内存平稳、无 ANR、无掉帧（主观流畅即可）
- [ ] 网络异常分支：拔网线/关 NAS，应用给出错误提示且不崩溃

---

## 9. 已知待办（上机时一起看）

| 项 | 说明 |
| --- | --- |
| Y-03 实验室面板 | 上一轮验证时误触「退出登录」，模拟器会话被清空且未存密码，面板交互仍未真机确认 |
| release 签名 | 当前用测试 keystore 外部签名（`tools/fnmusictv-release.keystore`）；长期使用前换正式 keystore，并考虑关掉 cleartext |
| 排序精确到日期 | 目前「按添加日期」用服务端 `createdAt,desc` + 本地反转；若服务端返回的 `createdAt` 缺失需补 |
| 搜索页 ↑ 落点 | 搜索结果首卡 ↑ 目前回输入框的行为未最终确认 |
| 设置/搜索页 ↑ 落点 | ✅ 已修复（2026-11-27）：`NavBar` 图标项也挂 `selectedFocus`，↑ 回当前页那一项；设置页四行显式上下链 |
| 4K/高刷新 | 若电视强制 4K 或 60Hz 以上，注意缩放与掉帧 |

---

## 10. 命令速查

```powershell
# 构建 + 单测
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.12.1"
& C:\Users\<你>\.gradle\wrapper\dists\gradle-8.14-bin\<hash>\gradle-8.14\bin\gradle.bat `
  -g C:\work\am_tv\.gradle-home --console=plain -p C:\work\am_tv\fnmusictv :app:assembleDebug :app:testDebugUnitTest

# adb
& $adb connect <电视IP>:5555
& $adb -s <IP>:5555 install -r "dist\飞牛音乐-fnmusictv-0.1.0-release.apk"
& $adb -s <IP>:5555 shell cmd package compile -m speed -f cn.fnnas.fnmusictv        # AOT
& $adb -s <IP>:5555 shell am force-stop cn.fnnas.fnmusictv
& $adb -s <IP>:5555 shell am start -n cn.fnnas.fnmusictv/.MainActivity
& $adb -s <IP>:5555 shell screencap -p /sdcard/s.png; & $adb -s <IP>:5555 pull /sdcard/s.png _work\tv\01.png
& $adb -s <IP>:5555 shell input keyevent 19  # ↑  20 ↓  21 ←  22 →  23 OK  4 BACK

# 卸载（换签名/重装前）
& $adb -s <IP>:5555 uninstall cn.fnnas.fnmusictv
```

> 关键事件编号：`19`↑ `20`↓ `21`← `22`→ `23`OK/ENTER `3`HOME `4`BACK `82`MENU。
> 真机按键可能一次丢事件（冷启动首次按键常丢），调试脚本里每次按键间隔建议 1.4–1.8s。
