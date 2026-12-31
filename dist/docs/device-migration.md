# 上机调试准备：迁移到内网 + 电视真机

> 目标：把 `fnmusictv` 从「Windows + MuMu 模拟器（1920×1080）」切到「内网 + 小米电视 S Mini LED 85" 2024 真机」调试。
> 本文只讲**怎么把环境和流程准备好**；逐页面的用例清单在 `docs/qa-device.md`（阶段一～四十三 + 44.1～44.73，当前到 44.73），设计取值在 `docs/design-spec.md`（v44，含 v43 / v42 / v41 / v40 / v39 补充）。
> 最后更新：2026-12-31。正式包仍为 **0.1.2 / ui80**（`e3bd0ba8…f41926`，未发新版）；2026-12-28 本地提交专辑取色色相簇（`a3f87f3`）、播放页暂停控制条常显（`b0fb185`/`b6bbbe5`）、歌手页重做与修复（`68a7d4f`..`cdf2854`）及背景过渡（`2e9821d`）；2026-12-29 本地提交 vsync / ui81 / ui82（`9586709` / `bd5963e` / `9588a70`）、歌手页 1→9 收口（`de5169b`）、显示名映射（`bb4ded2`）、代表专辑聚焦放大（`426f43d`，44.58）、代表专辑返回路径修复（`f4c75a1`，44.59）与代表专辑进入专辑行保持左对齐（`9ee4158`，44.60）；2026-12-30 本地提交播放页暂停态整改（`3e1de65`，44.61）、暂停图标预烘焙（`180e718`，44.61 补充）、播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`，44.62）、播放页 / 队列页收藏右上角提示（`1647e7b`，44.63）、收藏提示时长 2 秒（`0c25267`，44.63 补充）、收藏提示时长 3 秒（`bb7a66d`）、队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64）、队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`，44.65）、队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`，44.66）与 44.66 补充（`ac224fe`：OK 切歌缓冲瞬时暂停 2s 抑制窗口不再拉出控制栏）、44.67 从别页进入播放页默认隐藏底部控制栏（`31f0ab2`：`AppRoot` 传 `chromeInitiallyVisible=false`；`PlayerScreen` 新增 `pauseRevealArmed`（初值取进入时 `isPlaying`），进入播放页默认隐藏控制栏、进入时已暂停也隐藏、第一下任意键只唤出并消费；播放过之后真正暂停仍常显、进入瞬间的暂停不自动展开；`PlayerPauseChromeTest` 4→6）、44.68 返回首页聚焦刚才点开的卡片（`102b0c4`：`AppViewModel.homeReturnFocus`；`HomeScreen` 接线；`HomeContent` 卡片 `FocusRequester` 提升 + key 映射 + 6 次短重试还原 + 回退顶栏；`HomeFocusReturnTest` 8）、44.68 补充 返回首页首帧直达卡片（`7d09f40`：`HomeReturn` 滚动快照 + 首帧恢复页面 / 四行滚动、`NavBar(entryPillVisible = restoreHome == null)` 去顶栏白气泡、焦点重试 16/32ms×10；`goHomeByNav()` 顶栏「主页」落顶栏不还原卡片；`HomeFocusReturnTest` 8→9）；均未发版。当时最新测试包（已被 44.69 artist-splash-fix 取代）`_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`（`2767ead0…35bc`，24,510,179 bytes，含全部已提交改动：`7d09f40` + `102b0c4` + `31f0ab2` + `ac224fe` + `fa17a0e` + `dc710c1` + `001b5d2` + `bb7a66d` + 之前各轮）；上一测试包 `_work/apk/fnmusictv-0.1.2-home-focus-return-2026-12-31.apk`（`0c47ee22…b19c`，44.68 首包）已被取代；更早的 `player-entry-hidden`（`82b08530…ba5d4`，44.67）、`queue-nav-fix`（`5360cfe7…0f55`，44.66 + 44.66 补充）亦已被取代；2026-12-30 真机验证 44.62（播放页 6 圆钮图标中心 1335/1429/1523/1617/1711/1805、队列页 5 圆钮 1429/1523/1617/1711/1805；默认列表循环 / 三模式互斥 / 冷启动重置；队列页控制栏 / 焦点链 / 返回分层 / 5s 自动收起 / 暂停常显；随机重排与恢复、专辑随机；44.61 回归暂停 11/11 + 播放 8/8；已知边界见 qa-device 44.62）；2026-12-30 真机验证 44.63（播放页已收藏 / 已取消 / 失败回滚、队列页提示、0.5s 可见 / 2.2s 消失、打开队列与从队列返回时消失，`measure_favorite_toast.py` added / removed / failed 均 17/17，证据 `_work/player-favorite-toast-2026-12-30/verify/`；已知边界见 qa-device 44.63）；2026-12-30 晚 44.63 补充（`0c25267`，收藏提示时长 2 秒）：2s 测试包已装电视 + AOT speed（base.apk SHA 一致），2 秒版播放态录屏 15.90s / 原始 445 帧、同口径时长对照 +约 0.3s；2026-12-30 晚提交收藏提示时长 3 秒（`bb7a66d`：`TOTAL_MS` 3000 / `HOLD_MS` 2500；仅代码 + 包，3 秒时长未单独验证）、队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64：进入队列页 / 暂停唤醒 → 当前曲封面卡片、控制栏仍显示；封面卡片 ←/→ 只移焦点不切歌、OK 确认；封面卡片 ↓ 控制栏可见 → 随机播放圆钮、隐藏 → 唤出控制栏并落随机；翻译仍渐隐；**用户已自测通过（2026-12-30 晚，口述验收通过；无具体截图 / 测量）**）与队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`，44.65：控制栏可见时 ←/→ 直接隐藏控制栏、焦点仍在封面卡片、浏览位置保留（不回当前曲）；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响；OK 确认切歌不变；未单独记录验收）、44.66（`fa17a0e`：圆钮行 5 颗 ↑ 回上次浏览卡片；焦点在封面卡片返回直退（控制栏隐藏 + 根节点）；焦点在控制栏返回先收控制栏落上次浏览卡片；5s 自动收起保留最后浏览位置；封面卡片 OK 退出控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 队列按钮；**用户实测反馈「OK 切歌后控制栏没立刻隐藏」（已由 44.66 补充 `ac224fe` 修复；修复后用户已确认无问题，2026-12-30 晚口述验收通过）**）与 44.66 补充（`ac224fe`：2s 抑制窗口 `QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` 忽略切歌缓冲瞬时暂停；`isPlaying` 回 true 立即清抑制 + 2s 定时兜底；之后真正暂停仍常显；已知边界：真正暂停恰在 2s 内且一直 false 时控制栏不会自动补显示，需按键唤出；**修复后用户已确认无问题（2026-12-30 晚，口述验收通过）**）；2026-12-30 真机验证 44.61（暂停 0:52：`00:52` / `-02:44`、图标 28×28 距时间 16px、拇指 3×16、已播放条逐行 gap=0、脚本暂停 11/11 + 播放 8/8；播放中控制条可见无图标；已知结尾边界未修）；2026-12-30 10:18–10:26 图标预烘焙复测（图标 bbox 28×28、中心 (573.0, 936.0)、脚本暂停 11/11；覆盖率参考 ≈293 / 本轮 ≈278 / 直 LANCZOS ≈238 / 旧运行时 ≈252）；2026-12-29 真机复测通过（队列 / 歌词 / vsync 44.55、歌手页 1→9 44.57、代表专辑缩放 44.58：measure 硬门禁 109/109 + 参考项 20/20、底部 ↑ 返回顶部 44.59、进入专辑行保持左对齐 44.60：默认 ↓×4 的 09 左对齐 / 6→↓ 右对齐 19/19 / 9→↑→8→第一行第一首→播放与专辑详情返回逐字节一致）；全量单测 **257 例 = 255 通过 + 2 跳过**（`HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerModesUiTest` 14/14，44.66 10→13、44.66 补充 13→14；`PlayerPauseChromeTest` 6/6，44.67 4→6）；2026-12-31 提交 44.70 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（`20860cd`：`ArtistScreen.kt` +20/−6，父提交 `25a6385`；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用，无代表专辑时退化为 `albumFirstFocus`、与专辑行首卡默认几何 ↑ 形成循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 拆 `secondRowUpFocus` / `nextSectionFocus`，列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；无新增单测，全量 257 = 255 + 2；真机验证 TWICE 无代表专辑 21:29→↑→Breakthrough→↑→播放、其他列 / 专辑行回归、专辑详情返回回归与陶喆有代表专辑回归，见 qa-device 44.70；本轮尚无用户验收记录）、2026-12-31 提交 44.69 进入歌手页过渡页（`ac142b4`：`CoverSplash` 公共实现 + `AlbumSplash` / `ArtistSplash` 薄包装；`AppViewModel` 新增 `artistSplash` / `artistSummary` / 取色（与专辑同一套 1000px / 740 + `ArtworkTone.albumBackdropColor`）/ `artistDetailRequest`；`AppRoot` 在 `AlbumSplash` 后调用 `ArtistSplash`；过渡期间离开该歌手页立即清；未改 `ArtistScreen` 与播放页「查看歌手」入口；真机验证见 qa-device 44.69，详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口未验证；本轮无用户验收记录）。全量单测 **257 例 = 255 通过 + 2 跳过**（`HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerModesUiTest` 14/14；`PlayerPauseChromeTest` 6/6）；**2026-12-31 提交 44.72 播放页 / 队列页与专辑页按钮焦点态底部阴影**（`a2da02b`：9 文件 +811/−134，父 `62ec008`；用户 `样式.txt` 5 层 CSS，与曲目胶囊同一套；`CssShadow.kt` 预烘焙 + `FocusBottomShadow.kt`；P1 已修、独立复核 8/8；峰值专辑 0.410–0.411 / 播放页 0.403–0.413；全量单测 **50 类 / 309 = 307 + 2**；测试包 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（24,559,443 bytes，`55bb52ef…3cd8`，**未安装电视**；电视离线只做离线验收、无用户验收；已被 44.73 取代）；**2026-12-31 提交 44.73 音频增益去掉焦点态底部阴影**（`c34471b`：4 文件 +99/−84，父 `fdf928b`；只去掉音频增益（播放页 / 队列页共用 `GainCapsuleButton`）收起 / 展开两种形态的焦点底部阴影，删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；`FocusBottomShadowTest` 3→5；测试补强 `09dfc0d`（1 文件 +8/−2，仅测试；APK 不变；全量 311 重跑）；独立复核 `review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；像素：增益旧峰值 α≈0.39 / 侧 0.09 / 顶 ≈0.05 → 新 0，其他按钮仍 α≈0.36 且像素不变；全量单测 **50 类 / 311 = 309 + 2**；测试包 `_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（24,559,443 bytes，`e9f754da…179d`，**未安装电视**；电视离线只做离线验收、无用户验收））；当前设计规范 v44、QA 范围到 44.73。**2026-12-31 提交 44.71 播放页左下角「简介」按钮 + 信息卡**（`f93a396` + 补充 `7ccb0b0`：主体 15 文件 +2228/−23、补充 6 文件 +119/−7，父提交 `ca7aa8a`；仅播放页（队列页隐藏）；简介 118×66@(80,960)、信息卡 1760×247@(80,768)、缩略图 204、歌名 / 歌手 / 时长（`4 分钟 48 秒钟`）、按钮 368×66↔376×74；初始焦点专辑、↑↓ 不循环、Back 关卡片回控制栏 + 焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；返回路径 A；**44.71 补充 `7ccb0b0`**：独立审查 `review.md` 无 blocker/major（m1 打开瞬间焦点守卫 / m3 连点幂等 / m2+m7 测试补强；m4 同 guid 空窗 / m5 Back 层数记录；m5：播放中 3 次 / 暂停态 2 次，待真机确认）；**电视离线，只做离线验收**（未安装、未真机、无用户验收记录）；离线误差 0–2px；单测 49 类 **298 = 296 + 2**（主体 37 + 补充 4）；最新测试包 `_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（`8b509dcf…f6cb4`，24,543,059 bytes，**未安装电视**；本包为 `7ccb0b0` 后重构建，首包 `f93a396` 已被取代）；上一测试包 `artist-up-loop-fix`（`657fe3c9…30e6`，44.70，已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动 1214ms）已被取代；真机 44.70 已验证（TWICE 无代表专辑 21:29→↑→Breakthrough→↑→播放、其他列 / 专辑行回归、陶喆有代表专辑回归）；**44.71 只做离线验收、无用户验收记录**；44.70 无新增单测、本轮尚无用户验收记录；agent 真机验证记录见 `_work/artist-no-featured-nav-fix-2026-12-31/verify/`；44.69 真机验证记录见 `_work/artist-splash-2026-12-31/verify/`（其未验证项 / 边界保持不变）；音量 / 代理 / 关屏等收尾未由 agent 确认。**44.68 首包用户实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）；44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent / 用户具体截图或测量）；3 秒时长未单独验证**。**用户 21:52 左右表示将自测 2 秒包；后于 2026-12-30 晚对 44.64 包自测并口述验收通过（新焦点行为；无具体截图 / 测量；3 秒时长未单独验证）；2 秒包已被 3s 包与 44.64 / 44.65 包含取代**。仍要注意「电视性能陷阱：快应用悬浮窗」——`com.miui.hybrid.tv` 残留透明悬浮窗使播放页约 52fps、HWC 从 `DEVICE` 掉 `CLIENT`，`am force-stop` 后恢复 60fps（2026-12-26 结论；12-29 复测无残留时 vsync 预热后 60.1fps / janky 0）。历史里程碑（当时口径）：2026-12-26 ui82 歌词脚本校验 + ui81 队列固定槽 + vsync + 过渡页压暗 / 同色测试包（当时单测 174 / 177 例）；2026-12-24 ui64 / 0.1.0；2026-12-22 ui50 / 单测 104；2026-12-21 标签歌词 / 服务端优先 + 在线逐字补齐（混合 C）、LRC 回落非当前行空心回归修复、恢复在线逐字歌词与辉光、专辑详情页 CSS 阴影预烘焙修复滚动 / 选曲卡顿、专辑当前播放行动态波形高度 -30%、专辑封面 / 胶囊阴影与圆角、顶栏字重、顶栏气泡字重跟随（ui47）、顶栏气泡颜色 / 图标跟随（ui48）、短专辑「更多」区块不被固定封面遮挡（ui49）、歌手页从专辑返回还原（ui50）、播放三角素材、资料库滚动缓动；已加 E02～E26；性能探索暂停；Windows 命令为历史备用，现行构建 / 部署 / 环境以 [`../README.md`](../README.md) §5 与 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md) 的「环境速查」为准。

---

## 0. 现状快照（迁之前先对齐事实）

| 项 | 当前值 |
| --- | --- |
| 包名 / 命名空间 | `cn.fnnas.fnmusictv` |
| 版本 | versionCode 3 / versionName `0.1.2`（正式包 ui80；2026-12-28/29/30/31 本地已提交专辑取色色相簇、暂停控制条常显、歌手页重做与 1→9 收口、显示名映射、代表专辑聚焦放大、代表专辑返回路径修复、代表专辑进入专辑行保持左对齐、播放页暂停态整改、暂停图标预烘焙、播放页 / 队列页播放模式 + 队列页底部控制栏（44.62）、播放页 / 队列页收藏右上角提示（44.63）、收藏提示时长 2 秒（`0c25267`，44.63 补充）、收藏提示时长 3 秒（`bb7a66d`）、队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64）、队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`，44.65）、队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`，44.66）、44.66 补充 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`）、从别页进入播放页默认隐藏底部控制栏（`31f0ab2`，44.67）、返回首页聚焦刚才点开的卡片（`102b0c4`，44.68）、44.68 补充 返回首页首帧直达卡片（`7d09f40`）、进入歌手页过渡页（`ac142b4`，44.69）、歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（`20860cd`，44.70）、背景过渡、vsync / ui81 / ui82；均未发版） |
| compileSdk / targetSdk / minSdk | 36 / 34 / 26 |
| 语言与框架 | Kotlin 2.3 + Jetpack Compose（BOM 2025.09.01）+ Media3 ExoPlayer 1.8.0 + OkHttp 4.12 |
| 构建 | Gradle 8.14（wrapper）、JDK 21、AGP 声明于 `settings.gradle.kts` |
| 屏幕假设 | 1920×1080 横屏，**1dp = 1px**（所有设计值按此写死） |
| 默认服务器 | 代码里两处写死 `http://192.168.1.100:5666`（见 §2.1），实际以登录页填入的地址为准 |
| 产物 | `dist/飞牛音乐-fnmusictv-0.1.2-release.apk`（**2026-12-26 0.1.2 / ui80 正式发包**，release 外部签名，`e3bd0ba8…f41926`；未含 2026-12-28/29/30/31 本地提交，含 vsync / ui81 / ui82 与歌手页 1→9 收口）；`_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（**最新测试包**，`e9f754daa5758eeda3c7a806c5c33a656cd013d6c65da8f970ec2f7fc91a179d`，release、versionCode 3 / 0.1.2，24,559,443 bytes；2026-12-31 44.73 音频增益去掉焦点态底部阴影（`c34471b`：只去掉音频增益（`GainCapsuleButton` 收起 / 展开）聚焦时的底部阴影，删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；`FocusBottomShadowTest` 3→5；单测 50 类 311 = 309 + 2；电视离线只做离线验收（未安装、未真机、无用户验收）；证据 `_work/gain-shadow-removal-2026-12-31/verify/`）；本包对应 `c34471b`（测试补强 `09dfc0d` 仅测试、APK 不变）；测试补强 `09dfc0d` 后全量 311 重跑；独立复核 `review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；本包取代 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（44.72））；`_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（**上一测试包（44.72，已被 gain-shadow-removed 取代）**，`55bb52ef76f429867b0e0dc495861cdb6bf1e7972ed9efdd34695eff49fd3cd8`，release、versionCode 3 / 0.1.2，24,559,443 bytes；2026-12-31 44.72 焦点态底部阴影（`a2da02b`：用户 5 层 CSS 预烘焙；独立复核 8/8、P1 关闭；峰值专辑 0.410–0.411 / 播放页 0.403–0.413；单测 50 类 309 = 307 + 2；电视离线只做离线验收（未安装、未真机、无用户验收）；证据 `_work/focus-bottom-shadow-2026-12-31/verify/`；音频增益阴影已于 44.73 移除））；`_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（**更早测试包（44.71，已被 44.72 focus-bottom-shadow 取代）**，`8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`，release、versionCode 3 / 0.1.2，24,543,059 bytes；2026-12-31 44.71 播放页左下角「简介」按钮 + 信息卡（`f93a396` + 补充 `7ccb0b0`：仅播放页（队列页隐藏）；简介 118×66@(80,960)、信息卡 1760×247@(80,768)、缩略图 204、歌名 / 歌手 / 时长（`4 分钟 48 秒钟`）、按钮 368×66↔376×74；初始焦点专辑、↑↓ 不循环、Back 关卡片回控制栏 + 焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；返回路径 A）+ 既有全部已提交改动；**44.71 补充 `7ccb0b0`**：独立审查无 blocker/major（m1/m2/m3/m7 修；m4/m5 记录）；m5 Back 层数播放中 3 次 / 暂停态 2 次（待真机确认）；**电视离线，只做离线验收（未安装、未真机、无用户验收记录）**；离线误差 0–2px；单测 49 类 298 = 296 + 2；已知差异：参考上半部分版式不同（本机卡片顶 768 会盖住封面下歌名 / 歌手整行）、字体 fallback、时间 / 圆钮既有差异）；本包为 `7ccb0b0` 后重构建（首包 `f93a396` 已被取代）；`_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（上一测试包（44.70，已被 player-info 取代），`657fe3c914beb7018d2b522eec116833550c5dcfc821131a45961f22773930e6`，release、versionCode 3 / 0.1.2，24,526,563 bytes；2026-12-31 44.70 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（`20860cd`：`ArtistScreen.kt` +20/−6；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用形成「专辑行第一张 ↔ 第二行第一首」循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 拆 `secondRowUpFocus` / `nextSectionFocus`；列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；未改几何 / 其他焦点链；无新增单测）+ 44.69 进入歌手页过渡页（`ac142b4`）+ 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动 1214ms；真机 TWICE 无代表专辑 21:29→↑→Breakthrough→↑→播放、其他列 / 专辑行回归、专辑详情返回回归、陶喆有代表专辑回归已验证；本轮尚无用户验收记录）；`_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`（上一测试包（44.69，已被取代），`b67f285367d61bf3ed628fada0373d95689aa908feb90e425ed629073e547b79`，release、versionCode 3 / 0.1.2，24,526,563 bytes；2026-12-31 44.69 进入歌手页过渡页（`ac142b4`：`CoverSplash` 公共实现 + `AlbumSplash` / `ArtistSplash` 薄包装；`AppViewModel` 新增 `artistSplash` / `artistSummary` / 取色 / `artistDetailRequest` 请求序号；`AppRoot` 在 `AlbumSplash` 后调用 `ArtistSplash`；过渡期间离开该歌手页立即清；未改 `ArtistScreen` 与播放页「查看歌手」入口）+ 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致；真机已验证首页 hero（陶喆 / 王菲）、资料库艺人（王菲）、专辑页歌手链接（Taylor Swift）、搜索歌手结果（Taylor Swift）、过渡中返回；未验证详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口；无新增单测；本轮无用户验收记录）；`_work/apk/fnmusictv-0.1.2-artist-splash-2026-12-31.apk`（首包（已被取代），`f4468104066770f945d19c8ace9bdc9903cb1e4f44b74cfc0688d59cc0362655`，release、versionCode 3 / 0.1.2，24,526,563 bytes；无详情请求序号修复）；`_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`（上一测试包（44.68 + 44.68 补充，已被取代），`2767ead09dac64de2f0033b90e4a2d7d8eca1f76a4568e48ccda6a01081235bc`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-31 44.68 补充 返回首页首帧直达卡片（`7d09f40`：`HomeReturn(focusKey, pageScroll, heroScroll, recentScroll, newScroll, favoriteScroll)` 取代 `homeReturnFocus`；`PageWithNav` 顶栏「主页」改调 `goHomeByNav()`；`HomeContent` 首帧 `rememberScrollState(initial = restoreHome?.… ?: 0)` 恢复页面 / 四行滚动、`NavBar(entryPillVisible = restoreHome == null)` 去顶栏白气泡、焦点重试 16/32ms×10） + 44.68 首包 返回首页聚焦刚才点开的卡片（`102b0c4`） + 44.67 `31f0ab2` 与既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页；**44.68 首包用户实测反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；agent 只做到安装 + AOT + 冷启动首页，未发送任何遥控按键；音量 / 代理 / 关屏未收尾**）；`_work/apk/fnmusictv-0.1.2-home-focus-return-2026-12-31.apk`（上一测试包（44.68 首包，已被取代），`0c47ee2276709755a75383d5ca90fa551880b2957b23a9b3665a0d305c85b19c`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-31 44.68 返回首页聚焦刚才点开的卡片（`102b0c4`）+ 44.67 `31f0ab2` + 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页；**用户实测后反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复**）；`_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（更早测试包（44.67，已被 home-focus-return / home-focus-return-fix 取代），`82b0853067c9c5860d0af6d93332d2e0978dd9e676f4b32c3a5db44b381ba5d4`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 44.67 从别页进入播放页默认隐藏底部控制栏（`31f0ab2`：`AppRoot` 传 `chromeInitiallyVisible=false`；`PlayerScreen` 新增 `pauseRevealArmed`（初值取进入时 `isPlaying`），进入播放页默认隐藏控制栏、进入时已暂停也隐藏、第一下任意键只唤出并消费；播放过之后真正暂停仍常显、进入瞬间的暂停不自动展开；`PlayerPauseChromeTest` 4→6）+ 44.66 补充 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`：`QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` / `suppressPauseReveal`，`confirmSelection` 后 2s 窗口忽略缓冲瞬时暂停；`isPlaying` 回 true 立即清抑制 + 2s 定时兜底；之后真正暂停仍常显；已知边界：真正暂停恰在 2s 内且一直 false 时控制栏不会自动补显示，需按键唤出）+ 44.66 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`）+ 44.65 队列页封面卡片 ←/→ 直接收起底部控制栏（`dc710c1`）+ 队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64，**用户已自测通过，口述**）+ 收藏提示总时长 3 秒（`bb7a66d`，仅代码 + 包，3 秒时长未单独验证）+ 收藏提示时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；已装电视 + AOT speed，设备内 base.apk SHA 一致、冷启动停在首页；**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）；agent 只做到安装 + AOT + 冷启动首页，未发送任何遥控按键；44.66 / 44.66 补充用户已确认无问题（口述验收通过）；44.65 未单独记录验收；音量 / 代理 / 关屏未收尾**）；`_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（上一测试包（44.66 + 44.66 补充），`5360cfe7371bab2c30c93e0b196d7d0ad21e57048d1a311aa11ac891b1c50f55`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 44.66 补充 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`）+ 44.66 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`）+ 44.65 队列页封面卡片 ←/→ 直接收起底部控制栏（`dc710c1`）+ 44.64 队列页默认焦点回到当前曲封面卡片（`001b5d2`，**用户已自测通过，口述**）+ 收藏提示总时长 3 秒（`bb7a66d`，仅代码 + 包，3 秒时长未单独验证）+ 收藏提示时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页；**44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；已被 44.67 包取代**）；`_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（上一测试包（44.66 首包），`05d637a6848de6681fea00c20e2252d50aab2b659d79d97c0d43a859663f9323`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 44.66 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`）+ 44.65 队列页封面卡片 ←/→ 直接收起底部控制栏（`dc710c1`）+ 44.64 队列页默认焦点回到当前曲封面卡片（`001b5d2`，**用户已自测通过，口述**）+ 收藏提示总时长 3 秒（`bb7a66d`，仅代码 + 包，3 秒时长未单独验证）+ 收藏提示时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；曾装电视 + AOT speed、冷启动停在首页（`pre-install.txt` 显示 44.66 补充包安装前设备内即该包）；**用户实测后反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」（未通过验收）；已由 44.66 补充 `ac224fe` 修复并出 `queue-nav-fix` 包**；已被 44.66 补充包取代）；`_work/apk/fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`（更早测试包（44.65），`789f19f596e37c8b7c41535ec1edd392e9b7a34c1a0ec628276c2b2f32f64c3e`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 44.65 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`：控制栏可见时 ←/→ 直接隐藏控制栏、焦点仍在封面卡片、浏览位置保留；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响；暂停时控制栏不自动收起但 ←/→ / 返回仍可收起）+ 队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64，**用户已自测通过，口述**）+ 收藏提示总时长 3 秒（`bb7a66d`，仅代码 + 包，3 秒时长未单独验证）+ 收藏提示时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；曾装电视 + AOT speed、冷启动停在首页；**44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题）；agent 只做到安装 + AOT + 冷启动首页，未发送任何遥控按键，音量 / 代理 / 关屏未收尾**；已被 queue-nav / queue-nav-fix 取代）；`_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（更早测试包，`8a1f13b1200662d25ec09bb70805b0b8b1d78203170ce1d52349933c2ebd35b9`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 44.64 队列页默认焦点回到当前曲封面卡片（`001b5d2`）+ 收藏提示总时长 3 秒（`bb7a66d`，仅代码 + 包，3 秒时长未单独验证）+ 收藏提示时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；曾装电视 + AOT speed（`pre-install.txt` 显示 44.65 包安装前设备内即该包）、启动停在首页；**44.64 新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无具体截图 / 测量）；agent 只做到安装 + AOT + 启动首页，音量 / 代理 / 关屏未收尾**；已被 44.65 包取代）；`_work/apk/fnmusictv-0.1.2-favorite-toast-3s-2026-12-30.apk`（中途测试包，`31a3feaf89a2a8b8e8fa72ab65a63c586bfb35785cee51c8094c1972ede96bf8`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 收藏提示总时长 2s→3s（`bb7a66d`）；曾装电视（`pre-install.txt` 显示最终包安装前设备 base.apk 即该包）；未做 agent 真机验证；已被 queue-cover-focus / queue-arrow-hide 取代）；`_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（上一测试包，`91dae9b740bfd7c71169eeec96bacefcf2df156898e205c7e98fc0cd9f01adab`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 收藏提示总时长 2 秒（`0c25267`，44.63 补充）+ 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；已装电视 + AOT speed，设备内 base.apk SHA 一致；已被 3s 包与 queue-cover-focus / queue-arrow-hide 取代，2 秒记录保留为历史）；`_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（上一测试包，`416388eeaf2a5f1386ad69c65ecd0efec29e783a96876311bddd7f04a397e3f9`，release、versionCode 3 / 0.1.2，24,510,179 bytes；2026-12-30 播放页 / 队列页收藏右上角提示（`1647e7b`）+ 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；已装电视 + AOT speed，设备内 base.apk SHA 一致）；`_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`（上一测试包，`939daf19c2ddb9802c37d603bb2f2bab26393c5c4d93f61b2f9ae09b7115acab`，release、versionCode 3 / 0.1.2，24,489,587 bytes；2026-12-30 播放页 / 队列页播放模式 + 队列页底部控制栏（`ffcb595`）+ 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有全部已提交改动；已装电视 + AOT speed，设备内 base.apk SHA 一致；已被 favorite-toast 取代）；`_work/apk/fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（上一测试包，`6928f50951d30637fdeab2778e8b67add34c7936cddd52d4405d4b0f68917507`，release、versionCode 3 / 0.1.2，24,485,323 bytes；2026-12-30 暂停图标预烘焙（`180e718`）+ 播放页暂停态整改（`3e1de65`）+ 既有改动；已装电视 + AOT speed；已被 player-play-modes 取代）；`_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（上一测试包，`2053264a080d27b79e9f28be9e2c88a747b41f0eb1fcb17821ce383a7f0a6174`，release、versionCode 3 / 0.1.2，24,493,515 bytes；2026-12-30 播放页暂停态整改（时间补零 / 28×28 暂停图标 / 拇指 3×16 / 已播放条左圆右直 / 时间亮度 0.92）首轮；已装电视 + AOT speed，设备内 base.apk SHA 一致；已被 paused-badge-icon 取代）；`_work/apk/fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（上一测试包，`e0842eba…f893`，2026-12-29 进入专辑行保持左对齐 + 返回路径修复 + 代表专辑聚焦放大 + 歌手页 1→9 真机通过 + 显示名映射）；`_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（上一测试包，`6af9c834…633e`，2026-12-29 返回路径修复 + 代表专辑聚焦放大 + 1→9 通过）；`_work/apk/fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk`（上一测试包，`2a40c827…0d7c`，2026-12-29 代表专辑聚焦放大 + 1→9 通过）；`_work/apk/fnmusictv-0.1.2-artist-gaps-2026-12-29.apk`（上一测试包，`7779b922…4ef71e`，2026-12-29 歌手页 1→9 真机通过）；`_work/apk/fnmusictv-0.1.2-artist-blur-2026-12-28.apk`（上一测试包，`2ebe976f…159a4`，2026-12-29 44.55 真机复测通过）；`_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk`（上一测试包，`aa773e6f…4a158`，当时含未提交 ui82 + ui81 + vsync + 过渡页同色）；`_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk`（更早测试包，`121b0f4d…dcde4`）；历史：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（ui64，`83c0c3e6…15baa`）；`app/build/outputs/apk/debug/app-debug.apk`（历史 debug 构建） |
| 签名 | release 已用测试 keystore 外部签名：`tools/fnmusictv-release.keystore` + build-tools 的 `zipalign` / `apksigner`（gradle 仍不配 signingConfig）；debug 包用 debug 签名（见 §3.3） |
| 明文 HTTP | `android:usesCleartextTraffic="true"`（局域网 http 必需，见 §7） |
| 单测 | **311 例 = 309 通过 + 2 例联网冒烟默认跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配；Robolectric 截图 / 逻辑 + 歌词解析；2026-12-31 当前工作区口径，全部已本地提交；**50 个测试类**；**44.73 +2 例**（`FocusBottomShadowTest` 3→5：删旧 tall 1 + 新增增益收起无阴影 / 展开无阴影 / 译文仍有阴影 3；`HomeScreenshotTest` 39 不变）；**44.72 新增 1 类 / 11 例**（`HomeScreenshotTest` 31→39 共 8 例、`FocusBottomShadowTest` 3/3）**；**44.71 新增 3 类 / 41 例**（主体 37 + 补充 4）：`PlayerInfoMathTest` 5、`PlayerInfoUiTest` 18、`PlayerInfoViewModelTest` 15，`HomeScreenshotTest` 28→31（基线 257 例 / 46 类）；**44.71 补充 `7ccb0b0` +4 例**：`lateClickDuringCardExitIsIgnored` / `immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar` / `doubleOpenAlbumFromInfoIsIdempotent` / `doubleOpenArtistFromInfoIsIdempotent`（恢复态按 AppRoot 实际传参 `chromeInitiallyVisible=false`；亚秒边界锁进单测）；**44.70 无新增测试、数量不变（257 例 / 46 类；`ArtistPageLayoutTest` 5/5）**；**44.69 无新增测试、数量不变（257 例 / 46 类）**；**44.68 新增 `HomeFocusReturnTest` 8 例、44.68 补充 8→**9 例**（新增 `restoreHomeScrollValuesAreAppliedAndCapturedOnCardClick`；其余用例改为断言 `HomeReturn` 快照），`HomeExitBackTest` 3、`PlayerPauseChromeTest` 6、`PlayerModesUiTest` 14；**44.67 `PlayerPauseChromeTest` 4→**6**（进入时暂停 / 播放均默认隐藏、首键只唤出并消费、播放过再暂停常显；6/6）**；44.64 新增 `PlayerModesUiTest` 9→**10**（新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`；`queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补初始焦点断言），**46 个测试类**；**44.65 扩展 `PlayerModesUiTest` 的 `enterQueuePageFocusesCurrentCoverWithControlsVisible` 断言**（→ 不切歌 / `advance(600)` 后控制栏收起 / `playerCoverRow` 仍获焦；数量仍 10，10/10）；**44.66 调整 `PlayerModesUiTest` 10→13**（拆 `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome` / `queuePageHiddenControlsBackExitsWithHiddenChrome` / `queuePageAutoHideKeepsLastBrowsedCard`；OK 退出断言改为控制栏隐藏 + `player-root` 获焦）；**44.66 补充 13→14**（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause` + `afterSelect` 钩子）；`bb7a66d` 将 `FavoriteToastTimingTest` 断言改为 `TOTAL_MS = 3000` / `HOLD_MS = 2500`（数量不变）；44.63 新增 `FavoriteToastUiTest` 6 例（文案 / 图标 / 位置 1840/58/110 / 快速替换旧文案先保留再换新 / 切歌 / 打开队列时提示消失 / 队列页显示）、`FavoriteToastTimingTest` 2 例（时长常量）、`FavoriteToastViewModelTest` 3 例（点击即弹 / 失败替换 / 离开播放页兜底 / 清空）；`HomeScreenshotTest` 24→28（4 个新预览）），0 失败 / 0 错误；历史口径：44.63 / 44.63 补充为 241 例 = 239 通过 + 2 跳过 / 45 类，44.62 为 226 例 = 224 通过 + 2 跳过 / 42 类，44.61 为 192 例（190 通过 + 2 跳过 / 40 类），2026-12-26 过渡页同色时为 177 例 = 175 通过 + 2 跳过 |
| 未验证项 | **44.73（音频增益去掉焦点态底部阴影）**：电视离线，只做离线验收；未安装、未真机、无用户验收记录；只去掉音频增益（收起 / 展开）的焦点态底部阴影，删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；测试补强 `09dfc0d`（仅测试；全量 311 重跑）；独立复核 `review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录；m6 展开态只能比增益区，区外为歌词 + 波形动画帧）；像素：增益旧峰值 α≈0.39 / 侧 0.09 / 顶 ≈0.05 → 新 0，其他按钮仍 α≈0.36 且像素不变；真机焦点切换 / 中间帧未验证；截图测试只落图、`FocusBottomShadowTest` 为像素回归；8 张证据截图按单测试方法隔离运行生成（`HomeScreenshotTest` 整类一起跑时队列页预览图可能截到过渡中间帧，既有截图时序问题，本轮代码未改）。**44.72（播放页 / 队列页控制栏按钮与专辑页按钮焦点态底部阴影）**：电视离线，只做离线验收；未安装、未真机、无用户验收记录；真机焦点切换 / 中间帧未验证；截图测试只落图、`FocusBottomShadowTest` 为像素回归；P1 已修、独立复核 8/8；遗留：上方 / 两侧光晕 CSS 固有、专辑软尾 ≤3/255、进度条尾 ≤2/255；`TextLink` 不加、`HeroCircleButton` 等未纳入、歌单页复用、信息卡保持 44.71。**44.71 + 44.71 补充 `7ccb0b0`（播放页左下角「简介」按钮 + 信息卡）**：**电视离线，只做离线验收**；未安装、未真机、无用户验收记录；真实焦点 / 遥控器、整页返回链路、真实封面、动画中间帧、播放连续性、**m5 Back 层数**（播放中 3 次 / 暂停态 2 次，待真机向用户确认）未验证；**44.71 补充 `7ccb0b0`**：独立审查 `review.md` 无 blocker/major；m1 打开瞬间焦点守卫 / m3 连点幂等 / m2+m7 测试补强已修，m4 同 guid 快速返回旧详情空窗保留记录；已知差异：参考上半部分版式不同（参考卡片只盖住封面下歌手下半截、本机卡片顶 768 会盖住封面下歌名 / 歌手整行；本轮未动上半部分）、字体 fallback（歌名 / 按钮 / 时长）、时间 / 圆钮既有差异。设置页「实验室」面板交互（Y-03）：验证时误触退出登录，模拟器会话被清空且未存密码；专辑取色色相簇（`a3f87f3`）真机视觉复验未见记录（仅单测 `AlbumBackdropColorTest` 9 例）；播放页超长歌名（IU《Voice Mail (Korean Ver) [Bonus Track]》）右侧被裁断、未见省略号（`PlayerTitleRow.kt` 既有问题，本轮未修）；SISTAR《바빠》本轮未真机复测（沿用既有单测）；44.60 真机已验证（默认 ↓×4 的 09 左对齐 / 6→↓ 右对齐 / 9→↑→8→row1→play / 专辑详情返回 09）；44.61 真机已验证（暂停 0:52 时间 / 图标 / 拇指 / 已播放条 / 亮度，暂停 00:01、播放 00:53 控制条可见无图标）；**44.61 未验证**：0:00 左端裁切、暂停态聚焦光晕显隐未单独复测、其他页面 / 焦点链未回归（代码未动）；**44.61 已知边界（未修）**：接近结尾（约 03:35）已播放时间与暂停图标夹到轨道右端、与剩余时间重叠（既有夹取 + 本轮图标夹取，目标 0:52 不触发）。**44.61 补充（图标预烘焙 `180e718`）**：暂停图标已改 28×28 预烘焙 alpha 蒙版（RGB 纯白 + alpha、889 bytes，源 alpha 外扩 2px 补偿线宽），真机 10:18–10:26 复测图标 bbox 28×28、脚本暂停 11/11、覆盖率参考 ≈293 / 本轮 ≈278 / 直 LANCZOS ≈238 / 旧运行时 ≈252；结尾边界与 0:00 / 聚焦光晕未复测项沿用上条。以上未验证项不受 44.60 / 44.61（含预烘焙补充）影响。**44.62 真机已验证**：播放页 6 圆钮 / 队列页 5 圆钮几何（`focus-measurements.txt`）、默认列表循环 / 三模式互斥 / 冷启动重置、队列页控制栏 / 焦点链 / 返回分层 / 封面层 ↓ / OK / 5s 自动收起 / 暂停常显、随机重排与切回恢复、专辑页随机按钮、44.61 回归（暂停 11/11 + 播放 8/8）；**44.62 已知 / 未单独复测**：随机末首播完停止 / 单曲循环播完重播仅由 `repeatMode = OFF / ONE` + 单测保证（真机未等整首播完）、队列页暂停按返回仍收起控制栏（播放页暂停按返回仍直接退出）、专辑页随机当前曲从 `00:00` 重播（不续播原进度）、Robolectric 下 clickable-only 节点无法持焦（焦点链以真机为准）、队列卡片 / 标签与圆钮行位置遮挡按用户确认不处理、不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**） / 不做 ∞ 与 "…" / 不持久化模式。**44.63 真机已验证**：播放页已收藏 / 已取消 / 失败（代理注入后星标回滚）、队列页提示、0.5s 可见 / 2.2s 消失、打开队列与从队列返回时消失，`measure_favorite_toast.py` added / removed / failed 均 17/17；**44.63 已知 / 未单独复测**：1.7s 精确时序仅由常量 + 单测锁定（真机 0.5s / 2.2s 静帧，暂停静止画面 `screenrecord` 只录到 72 帧 / 8.31s）、阴影尾部比参考略浅、真机 MiSans 1px 级字形差异（图标 71×67 vs 参考 70×68）、离开播放页随 `PlayerScreen` 卸载（页内切歌 / 进出队列为 300ms 淡出）、队列页暂停第一次返回只收起控制栏（提示按计时继续）、失败注入用系统代理 `127.0.0.1:9`（已恢复 `:0`）、失败提示无参考图（宽 289）、其他收藏入口未改、离线 4 个新增预览需逐个单跑；**44.63 补充（时长 2 秒）**：用户将自测（此后未再上机测试，未写用户已验证通过）；2.0s 精确时序仅由常量 + 单测锁定，2 秒版以播放态录屏做同口径时长对照（旧约 1.40s / 新约 1.70s，+约 0.3s；阈值 / 采样 / 丢帧限制，不是秒表级 2.000s 证明）；其余 44.63 边界沿用上条。**44.64 真机**：新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent / 用户具体截图或测量，细节以用户口述为准）；agent 只做到安装 + AOT + 启动停在首页；音量 / 代理 / 关屏未由 agent 收尾确认。**44.64 已知**：3 秒收藏提示（`bb7a66d`）仅代码 + 包，未做 agent 真机验证、无 3 秒版录屏 / 时长对照、3 秒时长未单独验证；2 秒记录保留为历史。**44.65 真机 / 未验证**：**新行为未经 agent 真机按键验证；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；**已知边界**：暂停时控制栏不自动收起但 ←/→ / 返回仍可手动收起，←/→ 收起后不会自动再出现（需 ↓ 唤回）；队列首 / 末卡片越界 ←/→ 同样收起；`onMove` 未加 `coverFlowVisible` 防护（退出动画窗口 / 增益胶囊展开等极端路径未真机验证）；Robolectric 下 clickable-only 圆钮无法持焦。**44.66 真机 / 验证**：**44.66 功能用户已实测并反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」（首包未通过验收）；已由 44.66 补充 `ac224fe` 修复；修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；44.65 未单独记录验收。**44.66 已知边界**：暂停态退出队列页回到播放页时控制栏同样隐藏；OK 切歌后 2s 抑制窗口内若真正暂停且随后一直 false，控制栏不会自动补显示（需任意键唤出）；窗口后真正暂停仍常显；Robolectric 下 clickable-only 圆钮 / 队列按钮无法持焦（圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证）；模式切换重排仍回当前曲；队列按钮 ↑ 仍回上次圆钮。**44.67 真机 / 验证**：**用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；**已知边界**：① 从顶栏「正在播放」进入时若播放器瞬间缓冲 / 切歌造成 `isPlaying` true→false，`pauseRevealArmed` 已为 true 仍可能拉出控制栏（弱网待观察）；② 进入时暂停 → 控制栏隐藏，首下按键唤出后因暂停态按暂停常显（不再 5s 收起，需返回关闭）；③ PreviewActivity / 离线预览画面不变；44.66 补充 `suppressPauseReveal` 2s 抑制窗口保留。**44.70 真机 / 验证**：**真机已验证**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080）：TWICE（无代表专辑）从播放圆钮 ↓ 第一行第一首「Breakthrough」→ ↓ 第二行第一首「21:29」→ ↓ 专辑行第一张「BETWEEN 1&2」→ ↑ 回「21:29」→ **↑ 到「Breakthrough」**（修复前回专辑行第一张）→ ↑ 播放；第二行「Trick It」↑→同列「Love Foolish」、专辑行第四张「More & More - EP」↑→第二行第三列「Rainbow」、最终画面与测试前 `00-current.png` 逐字节一致；陶喆（有代表专辑）4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首 / ↑→播放均正常；专辑详情返回回归：焦点在「21:29」→ ↓ 专辑第一张 → OK 进专辑页 → 返回焦点精确回到专辑第一张 → ↑「21:29」→ ↑「Breakthrough」，均与修复前对应帧逐字节一致；**未验证**：44.69 的未验证项 / 边界保持不变；**本轮尚无用户验收记录**；**44.70 已知边界**：无新增单测（Robolectric 下 clickable-only 焦点树不可驱动，项目既有口径；`ArtistPageLayoutTest` 5/5 通过）；7→8 仍依赖 featured row 已组合（既有前提，与 4→5 相同，本次未改变）；专辑行 ↑ 仍走默认几何；未改几何 / 其他焦点链；电视最终停在 TWICE 页「21:29」焦点，音量 / 代理 / 关屏等收尾未在本轮记录中确认。**44.69 真机 / 验证**：**真机已验证**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080）：首包 hero「更多陶喆的作品」→ 取色底 + 居中「陶喆」约 1.6s 后进入歌手页、过渡中返回可直接回首页并恢复卡片焦点、资料库艺人「王菲」、专辑页歌手链接「Taylor Swift」；最终包 hero「更多王菲的作品」→ 取色底 + 居中「王菲」、搜索 "Taylor" → 歌手结果「Taylor Swift」→ 取色底 + 居中「Taylor Swift」随后进入歌手页；**未验证**：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口；**本轮无用户验收记录**；**44.69 已知边界**：无新增单测；播放页「查看歌手」入口未改（当前入口不关闭播放页，过渡页会立即收起）；未改 `ArtistScreen` 与 `openAlbum` 的专辑详情请求竞态；取色算法与专辑页相同，但歌手页本身是整屏写真、不是取色底，淡出后直接露出歌手页。**44.68 真机 / 验证**：**44.68 首包用户实测后反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；**44.68 已知边界**：① 恢复首帧位置后焦点请求仍触发既有 `focusSection` / `revealCard`；正常遥控浏览快照≈锚点，若离开时滚动动画未结束或触摸滚动到非锚点，焦点落位后可能小幅回锚；② 数据刷新排序 / 卡片被移除：还原成功后若卡片再被移除无自动回退（低概率）；③ 卡片缺失时仍按快照恢复滚动再回退顶栏，极端情况可能看到一次回顶；④ Robolectric 下 clickable 卡不能持焦，首帧视觉 / 气泡 / 焦点真机验收；⑤ 双击返回从单层详情回首页不经过 `jumpToTopNav` 的既有路径 |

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
| **release APK（主用，真机/模拟器）** | `dist/飞牛音乐-fnmusictv-0.1.2-release.apk`（`assembleRelease` → zipalign → apksigner 外部签名；**2026-12-26 0.1.2 / ui80：队列左切首帧 24px 反向回弹修复；含 0.1.1 喜爱歌曲歌单 / 歌单详情专辑化 / 队列聚焦放大与回弹修复 / 首页双击退出等**，APK SHA-256 `e3bd0ba8…f41926`；2026-12-28/29/30 本地提交（专辑取色 / 暂停控制条 / 歌手页 1→9 收口 / 显示名映射 / 播放页暂停态整改 / 暂停图标预烘焙 / 播放页、队列页播放模式 + 队列页底部控制栏（44.62）/ vsync / ui81 / ui82）均不在正式包；测试包见 §0） |
| 调试 APK（历史构建） | `fnmusictv/app/build/outputs/apk/debug/app-debug.apk` → 归档副本 `dist/飞牛音乐-fnmusictv-0.1.0.apk`（debug 签名） |
| 源码快照 | `dist/fnmusictv-src.zip`（**仍为 2026-12-24 ui64 快照，147 文件**；未含 0.1.1 / 0.1.2、2026-12-28 本地提交、2026-12-26 未发布 ui81 / ui82 / vsync 与 2026-12-30 暂停态 / 播放模式改动，待下次发版刷新） |
| 真机/模拟器截图 | `dist/screenshots/device/`（当前 144 张，含 2026-12-19 五节滚动模型证据 `artist-scroll-*` / `album-scroll-*` / `song-scroll-*` / `recent-scroll-*` / `playlist-scroll-*`） |

校验电视上的包与 `dist` 一致：

```bash
adb shell pm path cn.fnnas.fnmusictv            # 拉出 base.apk
sha256sum base.apk dist/飞牛音乐-fnmusictv-0.1.2-release.apk   # 应相同
```

### 3.3 签名（重要）

- **当前主用 release 签名（测试 keystore）**：`tools/fnmusictv-release.keystore`（alias / 密码见本机配置，**不入库**）；`assembleRelease` 后 `zipalign -f 4` + `apksigner sign`，产物放 `dist/飞牛音乐-fnmusictv-0.1.2-release.apk`；装完必须 `adb shell cmd package compile -m speed -f cn.fnnas.fnmusictv` 做 AOT，否则掉帧。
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

1. 把 `dist/飞牛音乐-fnmusictv-0.1.2-release.apk` 拷到 U 盘（FAT32/exFAT 均可）；
2. U 盘插电视 → 用电视的「媒体中心/U 盘」打开该 apk → 安装；
3. 装完在「应用」里找到「飞牛音乐」图标（`android:banner` 已配 TV 横幅）。

**B. adb 无线（推荐，能抓日志）**

```powershell
$adb = "C:\Users\<你>\AppData\Local\Android\Sdk\platform-tools\adb.exe"
& $adb connect <电视IP>:5555        # 首次会弹「允许调试」对话框，用遥控器确认
& $adb devices                       # 看到 device 才算通
& $adb -s <电视IP>:5555 install -r "dist\飞牛音乐-fnmusictv-0.1.2-release.apk"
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
   - 重点看：首帧时间、切歌是否有爆音、进度条拖动、歌词与音频同步；暂停态看时间补零（`00:52` / `-02:44`）、已播放时间右侧 28×28 暂停图标（播放中不显示；28×28 预烘焙 alpha 蒙版、1:1 绘制，清晰不发糊）、拇指 3×16、已播放条左圆右直贴拇指、时间 / 图标白 92%；播放模式看默认列表循环点亮、随机 / 列表循环 / 单曲循环互斥切换、随机重排与切回恢复原顺序；队列页看 5 圆钮（翻译渐隐）、队列 tab 当前页、歌词 / 进度条不可聚焦、返回分层与 5s 自动收起 / 播放过之后暂停常显；**44.67 进入播放页默认隐藏控制栏**：从首页「为你精选」/ 喜爱歌曲 / 专辑页「播放」/ 顶栏「正在播放」等进入播放页默认不显示底部控制栏（进入时已暂停也隐藏），第一下任意键只唤出并消费（不切歌 / 不暂停），播放过之后再暂停仍常显、进入瞬间的暂停不自动展开；队列按钮 OK 返回仍显示控制栏 + 焦点队列按钮；**44.64 队列页默认焦点**：进入队列页 / 暂停唤醒 → 当前曲封面卡片（控制栏仍显示）、封面卡片 ←/→ 只移焦点不切歌、OK 确认、封面卡片 ↓ 控制栏可见 → 随机播放圆钮（隐藏时唤出控制栏并落随机）；队列按钮仍经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮。收藏提示（44.63，44.63 补充后 3 秒 `bb7a66d`）：播放页 / 队列页底部收藏圆钮按 OK，右上角弹双行卡（成功「已收藏」/ 取消「已取消收藏」/ 失败「收藏失败」，**3000ms 淡入淡出** = 淡入 200 + 停留 2500 + 淡出 300（`0c25267` 44.63 补充为 2000ms，`bb7a66d` 改为 3000ms；3 秒时长未单独验证）、再按旧提示 120ms 加速淡出、切歌 / 打开队列 / 返回时淡出，底部圆钮焦点与星标不变）。**44.65 队列页封面卡片 ←/→**：控制栏可见时按 ←/→ 浏览相邻封面并**直接收起底部控制栏**、焦点仍在封面卡片、浏览位置保留（不回当前曲）；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响；暂停时控制栏不自动收起但 ←/→ / 返回仍可收起（收起后不会自动再出现，需 ↓ 唤回）；队列首 / 末卡片越界 ←/→ 也会收起；**44.65 未单独记录验收**。**44.66 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏**：圆钮行 5 颗 ↑ 回上次浏览卡片（控制栏保持显示）；焦点在封面卡片返回直退（控制栏隐藏 + 根节点）；焦点在控制栏返回先收控制栏落上次浏览卡片；5s 自动收起保留最后浏览位置；封面卡片 OK 退出控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 队列按钮；**44.66 功能用户已实测并反馈「OK 切歌后控制栏没立刻隐藏」，已由 44.66 补充修复；修复后用户已确认无问题（2026-12-30 晚，口述验收通过）**。**44.66 补充**：OK 切歌缓冲瞬时暂停 2s 抑制窗口不再拉出控制栏（`QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L`；之后真正暂停仍常显；边界：真正暂停恰在 2s 内且一直 false 不自动补显示，需按键唤出）。**44.64 新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无具体截图 / 测量）；3 秒时长未单独验证**。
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

### 6.1 电视性能陷阱：快应用悬浮窗（播放页约 52fps）

> 2026-12-26 真机结论；明细见 [qa-device 44.47](./qa-device.md) 与 [交接](../.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md)。2026-12-29 复测（qa-device 44.55）：无残留悬浮窗时，vsync 改动预热后 10s 604 帧 / 60.1fps、janky 0；首次 10s 586 帧 / 58.2fps、janky 19（3.24%，刚进页 / 歌词加载）；SurfaceFlinger 126 个帧间隔中位 16.648ms / p90 16.905ms / max 17.317ms。

**症状**：播放页恒定约 52fps（10s `gfxinfo` 521–524 帧 / 52.1–52.4fps，jank 11.4–15.6%），帧间隔呈高度确定的 `6×16.7ms + 1×33.3ms`（约 6/7 vsync，≈51.4fps）；SurfaceFlinger 中本应用全屏层 `Comp Type` 为 `CLIENT`（GPU 合成），而不是 HWC `DEVICE`；首页 / 资料库顶栏动画也可能同样掉帧。**不是** App 的 16ms 定时器、KeepFrames、动画缩放、刷新率或温控。

**根因**：小米电视上 `com.miui.hybrid.tv`（快应用服务框架，`APPLICATION_OVERLAY`）残留的**完全透明悬浮窗**（实测 520×200 @ (1370,30)；2026-12-25 一次快应用启动后残留）。它在顶层使飞牛音乐全屏层只能走 GPU 合成，播放页因此掉到约 52fps。

**排查与恢复**（IP 按实际替换；以下为电视 `192.168.6.182:5555`）：

```bash
# 1) 看是否残留悬浮窗（有输出 / 计数 > 0 基本可确认）
adb -s 192.168.6.182:5555 shell dumpsys window windows | grep -i hybrid
adb -s 192.168.6.182:5555 shell "pidof com.miui.hybrid.tv; dumpsys window windows | grep -c com.miui.hybrid.tv"

# 2) 看全屏层合成方式（Comp Type：HWC DEVICE = 硬件直出，CLIENT = GPU 合成；可按需配合 HWC dump）
adb -s 192.168.6.182:5555 shell "dumpsys SurfaceFlinger | grep -i -E 'fnmusictv|Comp Type|DEVICE|CLIENT'"

# 3) 停掉残留（只停止，不禁用）
adb -s 192.168.6.182:5555 shell am force-stop com.miui.hybrid.tv

# 4) 恢复后验证：应回到 HWC DEVICE；10s 约 600 帧（60fps）、jank 接近 0
adb -s 192.168.6.182:5555 shell "dumpsys gfxinfo cn.fnnas.fnmusictv | grep -E 'Total frames|Janky frames|50th percentile|90th percentile'"
adb -s 192.168.6.182:5555 shell "dumpsys SurfaceFlinger | grep -i -E 'fnmusictv|Comp Type' | head -20"
```

- 恢复后的实测：10s 602–603 帧（60.2–60.3fps）、jank 0.17–0.33%，SurfaceFlinger 中位 16.67ms / p90 16.92ms；官方 0.1.2（`delay(16)`）停窗后同样 60.1fps / jank 0.33%，**vsync 不是达到 60fps 的必要条件**。
- force-stop 后 30+ 分钟未自动重启；**重启电视预计可清掉残留**（未实际重启验证）；**打开快应用后可能再次拉起并复发**，重复 `am force-stop com.miui.hybrid.tv` 即可。
- **不要为性能用 `pm disable-user` 永久禁用该包**（会让快应用功能失效）；当前只是停掉残留窗口，用户需要快应用时仍可正常打开。
- 若确认已是 HWC `DEVICE`、仍不到 60fps，再按 App 侧排查（`dumpsys gfxinfo` / 录屏 / logcat）；**歌词辉光 / 模糊 / 逐字效果不要为性能改动**（用户明确要求，属核心美观）。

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
- [ ] **音频增益去掉焦点态底部阴影（44.73，2026-12-31；本轮只做离线验收，电视离线未安装）**：播放页 / 队列页音频增益（收起圆钮 / 展开竖胶囊）聚焦时不再出现底部阴影；其余 44.72 按钮阴影保持（译文 / 随机 / 列表循环 / 单曲循环 / 收藏 / 歌词与队列 tab / 简介 / 专辑页按钮）；`FocusBottomShadowTest` 5/5；测试补强 `09dfc0d` 后全量 311 重跑；独立复核通过（无 blocker / 无 major，m1 已修，m2–m6 记录）；真机焦点切换 / 中间帧未验证
- [ ] **播放页 / 队列页与专辑页按钮焦点态底部阴影（44.72，2026-12-31；本轮只做离线验收，电视离线未安装）**：播放页 / 队列页控制栏与专辑页按钮聚焦时出现与曲目胶囊同一套的 5 层 CSS 预烘焙阴影（峰值专辑 0.410–0.411 / 播放页 0.403–0.413）；未聚焦控件无阴影；信息卡保持 44.71、`TextLink` 未加；歌单复用生效；P1 已修、独立复核 8/8；真机焦点切换 / 中间帧未验证；音频增益阴影已于 44.73 移除
- [ ] **播放页左下角「简介」按钮 + 信息卡（44.71 + 补充 `7ccb0b0`，2026-12-31；本轮只做离线验收，电视离线未安装）**：播放页控制栏左下角「简介」→ 信息卡（封面缩略图 + 歌名 / 歌手 / 时长 `4 分钟 48 秒钟` + 前往专辑 / 前往艺人页面）；初始焦点「前往专辑」（缺专辑回退「前往艺人页面」、都缺仍弹且可 Back 关）；↑↓ 不循环；卡片期间只响应 ↑↓OKBack，不 5s 自动收起；Back 关卡片回控制栏并回焦点「简介」；切歌刷新、暂停也可开；从专辑 / 艺人页返回恢复信息卡并聚焦刚才点的按钮，再 Back 关卡片；队列页无简介；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；**44.71 补充 `7ccb0b0`**：打开瞬间方向键不落入退场控制栏（控制栏 120ms 退场窗口吞键）、连点前往专辑 / 艺人幂等；**Back 层数（m5，待确认）**：播放中 3 次（关卡片→收控制栏→退播放页）/ 暂停态 2 次（关卡片→退播放页）；已知差异：参考图上半部分版式与当前不同（本机卡片顶 768 会盖住封面下歌名 / 歌手整行），字体 fallback；真机未验证：真实焦点 / 整页返回 / 真实封面 / 动画中间帧 / 播放连续性 / m5
- [ ] **歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（44.70，2026-12-31；用户待自测）**：没有「代表专辑」的歌手页（如 TWICE），专辑行第一张 ↑ → 第二行第一首 → ↑ 第一行第一首 → ↑ 播放（不再与专辑行第一张循环）；有代表专辑（如陶喆）仍 7→8（第二行第一首 ↑ → 代表专辑左卡）、6→7 / 8→9 / 9→8 / 左卡 ↑→第一行第一首 / 第二行其他列 ↑→同列第一行 / 专辑行第一张以上 ↑ 走默认几何均不变；无新增单测；本轮尚无用户验收记录
- [ ] **进入歌手页过渡页（44.69，2026-12-31）**：首页 hero「更多{歌手}的作品」/ 资料库艺人 / 专辑页歌手链接 / 搜索歌手结果进入歌手页时出现实心取色底 + 居中歌手名（约 1.6s 后进入歌手页；过渡中按返回可直接退回并恢复原焦点）；歌手页本身不变（整屏写真，淡出后直接露出）；未验证：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口（未改）
- [ ] **首页卡片返回焦点还原（44.68 + 44.68 补充，用户已确认无问题，2026-12-31 凌晨口述验收通过）**：从首页点进任意卡片（hero / 最近播放 / 最新发行 / 喜爱歌曲）→ 返回键 / 关闭播放页 / 详情返回 → **首帧直接落在刚才那张卡**（不闪顶栏「主页」白气泡、不从首页顶部滚过去，页面纵向 / 横向行位置与离开时一致或收拢到锚点）；**点顶栏「主页」→ 焦点落顶栏「主页」、不还原卡片**；卡不在首页数据 → 回退顶栏；首次冷启动仍聚焦顶栏；已知边界：离开时滚动动画未结束 / 触摸滚到非锚点可能小幅回锚，还原成功后卡再被移除无自动回退，卡缺失时按快照恢复滚动再回退顶栏（极端可能看到一次回顶），双击返回从单层详情回首页不经过 `jumpToTopNav`
- [ ] 资料库：左栏 ↔ 内容焦点链、BACK 分层、歌曲行高亮、排序菜单生效且与服务端一致
- [ ] 专辑网格：第一排聚焦不被裁；最近添加同样
- [ ] 艺人 / 播放列表 / 搜索：进入、返回、焦点不丢
- [ ] 新发现：↓ 进网格、首排卡片不被裁
- [ ] 播放页：封面圆角（当前 16）、封面 540 @ (80,212)、纯色取色背景、歌词 74 / 行距 92 / 译文 30 / 未唱 28% 白、歌词加粗、封面底 / 右侧淡阴影、进度条（拇指 3×16；已播放条左圆右直贴拇指）、时间（补零 `00:52` / `-02:44`，白 92%；暂停时已播放时间右侧 16px 显示 28×28 暂停图标（28×28 预烘焙 alpha 蒙版、1:1 绘制），纯显示、不可聚焦）、音量增益、队列（封面 540）；播放模式 6 圆钮（默认列表循环、随机 = 当前曲第 1 位 + 其余打乱 / 切回恢复、单曲循环）；队列页底部控制栏（5 圆钮、翻译渐隐、队列 tab 当前页、5s 自动收起 / 暂停常显、返回分层）；**44.64 队列页默认焦点**：进入 / 暂停唤醒 → 当前曲封面卡片（控制栏可见）、封面卡片 ←/→ 只移焦点、OK 确认、封面卡片 ↓ 控制栏可见 → 随机播放（隐藏时唤出控制栏并落随机）；**44.65**：封面卡片 ←/→ 浏览时直接收起底部控制栏（焦点留封面、浏览位置保留；控制栏隐藏时 ←/→ 行为不变；圆钮行 ←/→ 不受影响；暂停时 ←/→ / 返回仍可收起、收起后不会自动再出现）；队列按钮仍经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮；**44.66**：圆钮行 5 颗 ↑ 回上次浏览卡片（控制栏保持显示）、焦点在封面卡片返回直退（控制栏隐藏 + 根节点）、焦点在控制栏返回先收控制栏落上次浏览卡片（不归位当前曲）、5s 自动收起保留最后浏览位置、封面卡片 OK 退出控制栏隐藏 + 根节点、队列按钮 OK 保持控制栏显示 + 队列按钮；**44.66 补充**：OK 切歌缓冲瞬时暂停 2s 内不再拉出控制栏，之后真正暂停仍常显（边界：真正暂停恰在 2s 内且一直 false 不自动补显示，需按键唤出）；**44.67**：从别页进入播放页默认隐藏底部控制栏（首页为你精选 / 喜爱歌曲 / 专辑页播放 / 顶栏正在播放等所有进入方式；进入时已暂停也隐藏）；第一下任意键只唤出并消费（不切歌 / 不暂停）；播放过之后真正暂停仍常显、进入瞬间的暂停不自动展开；队列按钮 OK 返回仍显示控制栏 + 焦点队列按钮；**已知边界**：从顶栏进入时瞬时缓冲 / 切歌造成 `isPlaying` true→false 仍可能拉出控制栏（弱网待观察）；进入时暂停唤出后不再 5s 收起（需返回关闭）
- [ ] 收藏提示（44.63，44.63 补充后 3 秒 `bb7a66d`；播放页 / 队列页）：收藏圆钮按 OK → 右上角双行卡（已收藏 / 已取消收藏 / 收藏失败；实心星 / 划线星），3000ms 淡入淡出（淡入 200 + 停留 2500 + 淡出 300；`0c25267` 44.63 补充为 2000ms、`bb7a66d` 改为 3000ms；3 秒时长未单独验证）；再按旧提示 120ms 加速淡出；切歌 / 打开队列 / 返回时淡出；底部圆钮焦点白底与星标切换不变；其他收藏入口仍走底部 toast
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
& $adb -s <IP>:5555 install -r "dist\飞牛音乐-fnmusictv-0.1.2-release.apk"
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
