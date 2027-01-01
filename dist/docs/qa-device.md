# 真机验证报告

> **当前状态（最近更新 2026-12-31）**
> - **版本 / 正式包**：0.1.2 / ui80；`dist/飞牛音乐-fnmusictv-0.1.2-release.apk`（SHA-256 `e3bd0ba8…f41926`）。**未发新版**，正式包仍是 0.1.2 / ui80。
> - **最新测试 APK（44.73，2026-12-31）**：`_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（release / 0.1.2 / versionCode 3，**24,559,443 bytes**，SHA-256 `e9f754daa5758eeda3c7a806c5c33a656cd013d6c65da8f970ec2f7fc91a179d`），含 `c34471b`（44.73：只去掉音频增益（播放页 / 队列页共用 `GainCapsuleButton`）收起 / 展开两种形态的焦点底部阴影；删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；`FocusBottomShadowTest` 3→5；`HomeScreenshotTest` 39/39）+ 既有全部已提交改动；`zipalign` / `apksigner` v2/v3 通过；**未安装电视（电视离线，只做离线验收）**；单测 50 类 311 = 309 + 2（测试补强 `09dfc0d` 后重跑）；独立复核 `verify/review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；像素：增益旧峰值 α≈0.39 / 侧 0.09 → 新 0，其他按钮仍 α≈0.36 且像素不变；证据 `_work/gain-shadow-removal-2026-12-31/verify/`；**本轮尚无用户验收记录**。
> - **上一测试 APK（44.72，2026-12-31，已被 gain-shadow-removed 取代）**：`_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（release / 0.1.2 / versionCode 3，**24,559,443 bytes**，SHA-256 `55bb52ef76f429867b0e0dc495861cdb6bf1e7972ed9efdd34695eff49fd3cd8`），含 `a2da02b`（44.72：用户 `样式.txt` 5 层 CSS、与专辑曲目胶囊同一套；`CssShadow.kt` 预烘焙 + `FocusBottomShadow`；播放页 / 队列页控制栏与专辑页按钮；信息卡保持 44.71、`TextLink` 未加）+ 既有全部已提交改动；`zipalign` / `apksigner` v2/v3 通过；**未安装电视（电视离线，只做离线验收）**；单测 50 类 309 = 307 + 2；独立复核 8/8、P1 关闭；证据 `_work/focus-bottom-shadow-2026-12-31/verify/`；**本轮尚无用户验收记录**；音频增益阴影已于 44.73 移除。
> - **更早测试 APK（44.71 + 44.71 补充，2026-12-31，已被 44.72 focus-bottom-shadow 取代）**：`_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（release / 0.1.2 / versionCode 3，**24,543,059 bytes**，SHA-256 `8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`），含 `f93a396` + `7ccb0b0`（44.71 主体 + 补充）播放页左下角「简介」按钮 + 信息卡（44.71：仅播放页 / 队列页隐藏；简介 118×66@(80,960) 白 8% 底、聚焦同同栏控件；信息卡 1760×247@(80,768) 圆角 16 底 `#2C2222`、缩略图 204@(101,787)、歌名 30sp Bold `#D7D3D4` / 歌手 26sp / 时长 26sp `#A19696`（`4 分钟 48 秒钟`）、按钮 368×66↔376×74（聚焦底 `#CFCDCC`、禁用灰）；初始焦点专辑（不可用回退艺人）、↑↓ 不循环、Back 关卡片回控制栏 + 焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；返回路径 A 恢复信息卡并聚焦刚才点的按钮）；**44.71 补充 `7ccb0b0`**：独立审查 `review.md` 无 blocker/major（m1/m2/m3/m7 修；m4/m5 记录）；打开瞬间焦点守卫（根 up/down/right=Cancel + 控制栏 120ms 退场窗口吞键）、连点幂等、m5 Back 层数（播放中 3 次 / 暂停态 2 次）；本包为 `7ccb0b0` 后重构建（首包 `f93a396` 已被取代）+ 既有全部已提交改动；`zipalign -c -v 4` 通过、`apksigner verify` v2/v3 通过；**未安装电视（电视离线 `192.168.6.182:5555` 不可达，本轮只做离线验收）**；单测 49 类 298 = 296 + 2（`PlayerInfoMathTest` 5、`PlayerInfoUiTest` 18、`PlayerInfoViewModelTest` 15、`HomeScreenshotTest` 28→31）；证据 `_work/player-intro-2026-12-31/verify/`；**本轮尚无用户验收记录**。
> - **更早测试 APK（44.70，已被 player-info 取代）**：`_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（release / 0.1.2 / versionCode 3，**24,526,563 bytes**，SHA-256 `657fe3c914beb7018d2b522eec116833550c5dcfc821131a45961f22773930e6`），含 `20860cd` 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（44.70：`ArtistScreen.kt` +20/−6；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用，无代表专辑时退化为 `albumFirstFocus`、与专辑行首卡默认几何 ↑ 形成循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 拆 `secondRowUpFocus` / `nextSectionFocus`；列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；未改几何 / 其他焦点链；无新增单测）+ `ac142b4` 进入歌手页过渡页（44.69：`CoverSplash` 公共实现 + `AlbumSplash` / `ArtistSplash` 薄包装；`AppViewModel` 新增 `ArtistSplash` / `artistSplash` / `dismissArtistSplash` / `artistSummary` / 取色（与专辑同一套 1000px / 740 + `ArtworkTone.albumBackdropColor`）/ `artistDetailRequest` 请求序号；`AppRoot` 在 `AlbumSplash` 后调用 `ArtistSplash`；过渡期间离开该歌手页（返回 / 双击回顶栏 / 打开别的详情 / 进播放页）立即清；未改 `ArtistScreen` 与播放页「查看歌手」入口；`openAlbum` 的专辑详情请求竞态未改）+ 既有全部已提交改动；`zipalign -c -v 4` 通过、`apksigner verify` v2/v3 通过（证书 SHA-256 `e4ac308ce968461c38ece01ae49fc1aa2260cc100fd4b9cb6eb9418e4db92e12`）；已装电视（`192.168.6.182:5555`）+ AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；安装前设备内为 44.69 包（`pre-install.txt`）；冷启动 TotalTime 1214ms（启动前设备内为 TWICE 页，冷启动后停在首页 `00-launched.png`）；真机：TWICE（无代表专辑）从播放圆钮 ↓ 第一行第一首「Breakthrough」→ ↓ 第二行第一首「21:29」→ ↓ 专辑行第一张「BETWEEN 1&2」→ ↑ 回「21:29」→ **↑ 到「Breakthrough」**（修复前回专辑行第一张）→ ↑ 到播放圆钮；其他列：第二行「Trick It」↑→同列「Love Foolish」、专辑行第四张「More & More - EP」↑→第二行第三列「Rainbow」；陶喆（有代表专辑）4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首 / ↑→播放均正常；专辑详情返回路径回归（`21:29` → ↓ 专辑第一张 → OK 进专辑页 → 返回焦点回到专辑第一张 → ↑`21:29` → ↑`Breakthrough`）与最终画面（`32` / `38`）均与修复前 / 测试前对应帧逐字节一致（`_work/artist-no-featured-nav-fix-2026-12-31/verify/`）。**未验证**：44.69 的未验证项（详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口）保持不变。**本轮尚无用户验收记录**。上一测试包 `_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`（`b67f2853…b79`，44.69）已被取代；首包 `artist-splash`（`f4468104…2655`）已被取代；更早的 `home-focus-return-fix`（`2767ead0…35bc`，44.68 + 44.68 补充）已被取代；正式包仍 0.1.2 / ui80。**44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；44.66 / 44.66 补充用户已确认无问题（口述验收通过）；44.65 未单独记录验收；3 秒时长未单独验证。**
> - **已提交（2026-12-28，本地 main，未 push）**：`a3f87f3` 专辑过渡页 / 详情页取色改为色相簇并保留色相（44.52）；`b0fb185` / `b6bbbe5` 播放页暂停时底部控制条常显（44.53）；`68a7d4f` / `f1d1484` / `2b11fda` / `cdf2854` 歌手页默认版式重做 + 边界 / 背景 / 回弹修复（44.54）。
> - **已提交（2026-12-29，本地 main，未 push）**：vsync `9586709`（44.47）、ui81 队列 `bd5963e`（44.48）、ui82 在线歌词 `9588a70`（44.49）；44.55 的真机复测即基于含这三组改动的测试包。**`de5169b`**（44.57）歌手页 1→9 参考差异收口（`ArtistScreen.kt` / `Icons.kt` / `ArtistPageLayoutTest.kt`）；**`bb4ded2`**（44.57 补充）`David Tao` → `陶喆同名专辑` 客户端显示映射（`data/DisplayNames.kt` / `data/FnApi.kt` / 测试断言）；**`426f43d`**（44.58）代表专辑聚焦放大 1.043× 与参考 5/6/9 页几何对齐（`ArtistScreen.kt` / `ArtistPageLayoutTest.kt`）；**`f4c75a1`**（44.59）代表专辑左卡 ↑ 回第一行第一首，打破 7↔8 循环、底部 ↑ 可回顶部（`ArtistScreen.kt`）；**`9ee4158`**（44.60）删除 `focusAlbumCard()` 无条件右滚到行尾，默认 ↓ 到专辑行第一张保持左对齐、6→↓ 仍右对齐（`ArtistScreen.kt`，2 insertions / 3 deletions）。
> - **已提交（2026-12-30，本地 main，未 push）**：`3e1de65` 播放页暂停态整改（时间补零 `00:52` / `-02:44`、28×28 暂停图标仅暂停显示、拇指 3×16、已播放条左圆右直贴拇指、`TIME_ALPHA` 0.72→0.92；`PlayerMath.kt` / `PlayerStyle.kt` / `PlayerChrome.kt` / `PlayerScreen.kt` / 新增 `res/drawable-nodpi/player_pause_badge.png`；44.61）；`180e718` 暂停图标预烘焙（仅 `res/drawable-nodpi/player_pause_badge.png`：352×352 源图直拷 → 28×28 RGBA、RGB 纯白 + alpha、889 bytes；源 alpha `MaxFilter(5)` 外扩 2px 后 LANCZOS 降采样，消除运行时缩放发糊；44.61 补充）；`ffcb595` 播放页 / 队列页播放模式整改（`PlayMode { ListLoop, SingleLoop, Shuffle }` 三选一互斥、默认列表循环、随机重排 / 切换恢复原顺序、`moveMediaItems` 原地重排；播放页 6 圆钮 + 队列页底部控制栏 + 队列页焦点 / 返回分层 + 封面层 ↓ / OK；专辑页随机按钮统一；`PlayerController.kt` / `PlayerChrome.kt` / `PlayerScreen.kt` / `PlayerQueueFlow.kt` / `AppRoot.kt` / `PreviewActivity.kt` / 3 个新图标 / 测试；44.62）；`1647e7b` 播放页 / 队列页收藏右上角提示（只作用于收藏圆钮、右上角双行提示卡、1700ms 淡入淡出 / 120ms 加速替换 / 失败回滚替换 / 切歌·进出队列·离开播放页收起；新增 `ui/player/FavoriteToast.kt` + `res/drawable-nodpi/player_favorite_toast_add.png` / `player_favorite_toast_remove.png`，改 `AppViewModel.kt` / `AppRoot.kt` / `PlayerScreen.kt` / `PreviewActivity.kt` / 测试；44.63）；`0c25267` 收藏提示时长 1.7s→2s（`FavoriteToastTiming` `TOTAL_MS` 2000 / `HOLD_MS` 1500，3 文件 +9/−9；44.63 补充）；`bb7a66d` 收藏提示时长 2s→3s（`FavoriteToastTiming` `TOTAL_MS` 3000 / `HOLD_MS` 2500；`FavoriteToast.kt` / `FavoriteToastTimingTest.kt` / `FavoriteToastUiTest.kt`，3 文件 +9/−9；仅代码 + 包，**未做 agent 真机验证**，3 秒时长未单独验证）；`001b5d2` 队列页默认焦点回到当前曲封面卡片（`PlayerScreen.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`，3 文件 +63/−18；进入 / 暂停唤醒 → 当前曲封面卡片、控制栏仍显示；封面卡片 ←/→ 只移焦点、OK 确认；封面卡片 ↓ 控制栏可见 → 随机播放；44.64）；`dc710c1` 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`PlayerScreen.kt` `onMove` 中 `controlsVisible=false; revealToShuffle=false`；`PlayerModesUiTest.kt` 扩展 `enterQueuePageFocusesCurrentCoverWithControlsVisible` 断言；2 文件 +11/−1；44.65）；`fa17a0e` 队列页圆钮 ↑ 回上次浏览卡片 / 封面卡片返回直退 / 退出隐藏控制栏（`PlayerScreen.kt` / `PlayerChrome.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`，4 文件 +147/−59；44.66）；`ac224fe` 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（44.66 补充：`PlayerScreen.kt` 新增 `QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L` 与 `suppressPauseReveal`，`confirmSelection` 置抑制、`LaunchedEffect(state.isPlaying)` 在窗口内不展开控制栏、`LaunchedEffect(suppressPauseReveal)` 2s 定时兜底；`PlayerModesUiTest.kt` 新增 `afterSelect` 钩子与 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`；2 文件 +64/−2；父提交 `fa17a0e`；44.66 补充）；文档同步 `21a6cdb`（v33 / 44.62 / 7 源 + 7 dist 副本）、`2d21c8a` + `3f9a505`（44.62 整理 / 返工引用）、`7c2a06e` + `4facd40`（44.63 / v34 / 补录播放态录屏）、`5bd9d1d`（44.64 / v35 / 7 源 + 7 dist 副本）、`b7f261b`（44.65 / v36 / 7 源 + 7 dist 副本）、`1f17145`（44.66 + 44.66 补充 / v37 / 7 源 + 7 dist 副本）；`31f0ab2` 从别页进入播放页默认隐藏底部控制栏（44.67：`AppRoot.kt` +2 传 `chromeInitiallyVisible = false`；`PlayerScreen.kt` +14/−5 新增 `pauseRevealArmed`（初值取进入时 `isPlaying`），进入瞬间暂停不展开、播放过再暂停仍常显，保留 `suppressPauseReveal`；`PlayerPauseChromeTest.kt` +76/−5 改写 / 新增 3 例；3 文件 +92/−10；父提交 `1f17145`；44.67）；`102b0c4` 返回首页聚焦刚才点开的卡片（44.68：`AppViewModel.kt` +14 新增 `homeReturnFocus`（登录成功 / logout / selectNav / jumpToTopNav 清空；play / open / openAlbum / openArtist / closeOverlay / closePlayer 不清）；`HomeScreen.kt` +3 接线 `restoreFocusKey` / `onRestoreFocusConsumed` / `onHomeCardActivated`；`HomeContent.kt` +263/−61 卡片 `FocusRequester` 提升 + key 映射 + 首次组合 6 次短重试还原 + 回退顶栏 + `key(card.id / guid)` 绑定 + `latestCardFocus`；新增 `HomeFocusReturnTest.kt` +278（8 例）；4 文件 +497/−61；父提交 `2100c60`；44.68）；`7d09f40` 返回首页首帧直达卡片（44.68 补充：`AppViewModel.kt` 新增 `HomeReturn`（focusKey + pageScroll + heroScroll/recentScroll/newScroll/favoriteScroll）、`homeReturnFocus` → `homeReturn`、新增 `goHomeByNav()`；`PageWithNav.kt` 顶栏「主页」改调 `goHomeByNav()`；`HomeContent.kt` 滚动状态提升 + `rememberScrollState(initial = restoreHome?.… ?: 0)` 首帧恢复、点击时组装 `HomeReturn`、焦点重试 16/32ms×10、`NavBar(entryPillVisible = restoreHome == null)`、失败 / 卡不存在回退顶栏；`HomeScreen.kt` 接线；`HomeFocusReturnTest.kt` 8→9 例；5 文件 +267/−115；父提交 `102b0c4`；44.68 补充）；**本轮文档同步 `1b8c437`（44.68 + 44.68 补充 / v39（含 v39 补充）/ 7 源 + 7 dist 副本）**。
> - **已提交（2026-12-31，本地 main，未 push）**：`102b0c4` 返回首页聚焦刚才点开的卡片（44.68）；`7d09f40` 返回首页首帧直达卡片（44.68 补充）；`ac142b4` 进入歌手页过渡页（44.69：`CoverSplash.kt` 公共实现、`AlbumSplash.kt` / `ArtistSplash.kt` 薄包装、`AppViewModel.kt` 新增 `artistSplash` / `artistSummary` / 取色 / `artistDetailRequest`、`AppRoot.kt` 在 `AlbumSplash` 后调用 `ArtistSplash`，5 文件 +353/−147；父提交 `6bc15a0`）；`20860cd` 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（44.70：`ArtistScreen.kt` +20/−6；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用，无代表专辑时退化为 `albumFirstFocus`、与专辑行首卡默认几何 ↑ 形成循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 的 `secondRowFocus` 拆为 `secondRowUpFocus` 与 `nextSectionFocus`（第二行 ↓ 用，值不变）；列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；父提交 `25a6385`；44.70）；`f93a396` 播放页左下角「简介」按钮 + 信息卡（44.71：15 文件 +2228/−23；父提交 `ca7aa8a`；新增 `ui/player/PlayerInfoSheet.kt` / `PlayerInfoTarget.kt`；`PlayerMath.formatChineseDuration`；`PlayerChrome` 的 `PlayerIntroPill` / `PlayerChromeScrim` 与歌词←→简介、简介→→歌词、简介↑→进度条；`PlayerScreen` 信息卡状态机 / 焦点 / 键守卫 / 恢复参数；`AppViewModel` 的 `PlayerInfoRestore` / `playerInfoRestore` / `openAlbumFromInfo` / `openArtistFromInfo` / `back()` 恢复分支 / 清理点；`AppRoot` 接线；新图标 `player_info_album.png`(30×30) / `player_info_artist.png`(28×28)；`PreviewActivity` 3 个预览 `playerinfo` / `playerinfoartist` / `playerinfodisabled`；`HomeScreenshotTest` 28→31；新增 `PlayerInfoMathTest` 5、`PlayerInfoUiTest` 18、`PlayerInfoViewModelTest` 15；未安装电视）；`7ccb0b0` 44.71 补充（独立审查后修 m1/m2/m3/m7；6 文件 +119/−7；父提交 `f93a396`；信息卡打开时根 `focusProperties` up/down/right=Cancel + `PlayerControlBar.infoOpeningGuard` 120ms 退场窗口吞键；`openAlbumFromInfo` / `openArtistFromInfo` 幂等；`back()` 用记录的 `InfoReturn.overlay` 还原；恢复态测试改传 `chromeInitiallyVisible=false`；新增 4 例；`formatChineseDuration` 亚秒边界；本地 main，未 push）；`a2da02b` 播放页 / 队列页与专辑页按钮加焦点态底部阴影（44.72：9 文件 +811/−134；`CssShadow.kt` 预烘焙 + `FocusBottomShadow.kt`；`FocusBottomShadowTest` 3 例；父提交 `62ec008`；未安装电视）；`c34471b` 去掉音频增益的焦点底部阴影（44.73：4 文件 +99/−84，父提交 `fdf928b`；`PlayerChrome` 删除 `GainCapsuleButton` 的 `shadowProgress` / `rememberFocusShadow`（70×234）与 `.focusBottomShadowTall` 及 import；`FocusBottomShadow` 删除仅增益使用的 `focusBottomShadowTall`（含 `clipRect` import）；`PlayerScreen` 仅更新 `controlPreviewFocus` 注释；`FocusBottomShadowTest` 3→5；本地 main，未 push）；`09dfc0d` 测试补强（父 `c34471b`；1 文件 +8/−2，仅测试；`FocusBottomShadowTest` 展开用例改顶光晕断言 y=629/630/632 + 展开填充前置断言；APK 不变；本地 main，未 push）。
> - **全量单测**：**311 例 = 309 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（2026-12-31，**50 个测试类**；**44.73 +2 例**（`FocusBottomShadowTest` 3→5：删旧 tall 1 + 新增 `gainCollapsedFocusHasNoShadow` / `gainExpandedFocusHasNoShadow` / `translationFocusStillHasBottomShadow` 3；`HomeScreenshotTest` 39 不变）；**最终全量在测试补强 `09dfc0d` 后重跑（15:59 左右，`:app:testDebugUnitTest` BUILD SUCCESSFUL；`unit-test-counts.txt` 由本次 XML 汇总）；独立复核 `verify/review.md` 通过、无 blocker / 无 major（m1 已修复，m2–m6 记录）**；**44.72 新增 1 类 / 11 例**（`HomeScreenshotTest` 31→39、`FocusBottomShadowTest` 3/3）；最终全量 15:02 运行（44.72）**；**44.71 新增 3 类 / 41 例**：`PlayerInfoMathTest` 5/5、`PlayerInfoUiTest` 18/18、`PlayerInfoViewModelTest` 15/15，`HomeScreenshotTest` 28→31；**44.71 补充 `7ccb0b0` +4 例**（`PlayerInfoUiTest` 16→**18**：`lateClickDuringCardExitIsIgnored` / `immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar`；`PlayerInfoViewModelTest` 13→**15**：`doubleOpenAlbumFromInfoIsIdempotent` / `doubleOpenArtistFromInfoIsIdempotent`；`PlayerInfoMathTest` 亚秒边界 999ms→null / 288_999ms→`4 分钟 48 秒钟`；主体 37 + 补充 4 = 41）；基线 257 = 255 + 2（46 类）；**44.70 无新增测试、数量不变**（Robolectric 下 clickable-only 焦点树不可驱动，项目既有口径；`ArtistPageLayoutTest` 5/5）；**44.69 无新增测试、数量不变**；**44.68 新增 `HomeFocusReturnTest` 8 例、44.68 补充 8→9 例**（新增 `restoreHomeScrollValuesAreAppliedAndCapturedOnCardClick`：滚动快照首帧应用 + 点击时捕获；其余用例改为断言 `HomeReturn` 快照（4 类卡片点击先上报快照再调原回调；待还原快照只消费一次；冷启动不消费；`AppViewModel` 契约：`open` / `closeOverlay` 保留、`selectNav` / `jumpToTopNav` 清除）；9/9）；`HomeExitBackTest` 3/3、`HomeScreenshotTest.renderHome` 通过；**44.67 `PlayerPauseChromeTest` 4→**6**（`pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible` / `pausedEntryStaysHiddenUntilFirstDirectionDown` / `playingEntryStartsWithChromeHiddenUntilFirstKey`；原 `pausedChromeShowsImmediatelyAndStaysVisible` 改写为第一例，`resumeRestoresFiveSecondAutoHide`、`pausedBadgeShowsOnlyWhilePaused`、`timeLabelsAreZeroPadded` 保留；6/6）**；`PlayerModesUiTest` 10→**13**（44.66：拆 `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome` / `queuePageHiddenControlsBackExitsWithHiddenChrome` / `queuePageAutoHideKeepsLastBrowsedCard`；`coverRowLeftRightMovesFocusAndOkConfirmsOtherTrack` / `coverRowOkOnCurrentTrackClosesQueueWithoutSelecting` 退出断言改为控制栏隐藏 + `player-root` 获焦）；**44.66 补充 13→14**（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`：OK 切歌缓冲瞬时暂停 600ms 后控制栏仍隐藏、恢复播放 400ms 后仍隐藏、之后真正暂停控制栏出现；`setPlayer` 增 `afterSelect` 钩子；`TEST-cn.fnnas.fnmusictv.PlayerModesUiTest.xml` tests=14 / skipped=0 / failures=0 / errors=0，`PlayerPauseChromeTest` 当时 4/4）；44.64 新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`（9→10），44.65 扩展其断言（数量仍 10，10/10）；`bb7a66d` 将 `FavoriteToastTimingTest` 断言改为 `TOTAL_MS = 3000` / `HOLD_MS = 2500`（数量不变）；44.63 新增 `FavoriteToastUiTest` 6 例（文案 / 图标 / 位置 1840/58/110 / 快速替换旧文案先保留再换新 / 切歌 / 打开队列时提示消失 / 队列页显示）、`FavoriteToastTimingTest` 2 例（时长常量）、`FavoriteToastViewModelTest` 3 例（点击即弹 / 失败替换 / 离开播放页兜底 / 清空）；`HomeScreenshotTest` 24→28（新增 4 个预览）；`PlayModeQueueTest` 20、`PlayerPauseChromeTest` 6、`PlayerMathTest` 9 不变）。
> - **记录范围**：阶段一～四十三 + 44.1～44.73；最新一条为 **44.73**（2026-12-31：音频增益去掉焦点态底部阴影，`c34471b`，父提交 `fdf928b`；4 文件 +99/−84；只去掉音频增益（播放页 / 队列页共用 `GainCapsuleButton`）收起 / 展开两种形态的焦点底部阴影，删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；`FocusBottomShadowTest` 3→5（删旧 tall 1 + 新增增益收起无阴影 / 展开无阴影 / 译文仍有阴影 3）；测试补强 `09dfc0d`（仅测试；全量 311 重跑）；独立复核 `verify/review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；**电视离线，只做离线验收**（未安装、未真机、无用户验收）；单测 50 类 **311 = 309 + 2**；测试包 `_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（24,559,443 bytes，`e9f754da…179d`，未安装电视）；像素：增益旧峰值 α≈0.39 / 侧 0.09 → 新 0，其他按钮仍 α≈0.36 且像素不变；详见 44.73 节）；前一条为 **44.72**（2026-12-31：播放页 / 队列页控制栏按钮与专辑页按钮焦点态底部阴影，`a2da02b`，父提交 `62ec008`；9 文件 +811/−134；用户 `样式.txt` 5 层 CSS；`CssShadow.kt` 预烘焙 + `FocusBottomShadow`；信息卡保持 44.71；**电视离线，只做离线验收**（未安装、未真机、无用户验收）；单测 50 类 **309 = 307 + 2**；测试包 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（24,559,443 bytes，`55bb52ef…3cd8`，未安装电视；音频增益阴影已于 44.73 移除）；详见 44.72 节）；前一条为 **44.71**（含 44.71 补充 `7ccb0b0`；2026-12-31：播放页左下角「简介」按钮 + 信息卡，`f93a396`，父提交 `ca7aa8a`；15 文件 +2228/−23；仅播放页（队列页隐藏）；简介 118×66@(80,960) 白 8% 底、聚焦同同栏控件；信息卡 1760×247@(80,768) 圆角 16 底 `#2C2222`、缩略图 204@(101,787)、歌名 30sp Bold `#D7D3D4` / 歌手 26sp / 时长 26sp `#A19696`（`4 分钟 48 秒钟`）、按钮 368×66↔376×74（聚焦底 `#CFCDCC`、禁用灰）；初始焦点专辑（不可用回退艺人）、↑↓ 不循环、Back 关卡片回控制栏 + 焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；返回路径 A 恢复信息卡并聚焦刚才点的按钮（`PlayerInfoRestore` + depth 防误触发）；离线验收：简介 / 卡片 / 按钮 / 图标误差 0–2px，卡片底 `(44,34,34)` / 聚焦按钮底 `(207,205,204)` 一致；**电视离线，只做离线验收**（未安装、未真机、无用户验收记录）；单测 49 类 **298 = 296 + 2**（`PlayerInfoMathTest` 5、`PlayerInfoUiTest` 18、`PlayerInfoViewModelTest` 15、`HomeScreenshotTest` 28→31）；测试包 `_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（24,543,059 bytes，`8b509dcf…f6cb4`，未安装电视）；已知差异：参考上半部分版式不同（卡片盖住封面下歌名 / 歌手整行）、字体 fallback、时间 / 圆钮既有差异）；**44.71 补充 `7ccb0b0`**（独立审查后修 m1/m2/m3/m7；m4/m5 记录；打开瞬间焦点守卫 / 连点幂等；新增 4 例；全量 298 = 296 + 2；新包 SHA `8b509dcf…f6cb4`，同路径重建、首包 `f93a396` 已被取代；电视离线仍未安装）；前一条为 **44.70**（2026-12-31：歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首，`20860cd`，父提交 `25a6385`；`ArtistScreen.kt` +20/−6；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用，无代表专辑时退化为 `albumFirstFocus`、与专辑行首卡默认几何 ↑ 形成循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 拆 `secondRowUpFocus` / `nextSectionFocus`；列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；有代表专辑 7→8 不变；全量单测 **257 = 255 + 2**（无新增测试，`ArtistPageLayoutTest` 5/5）；最新包 `artist-up-loop-fix` 已装电视 + AOT、设备内 base.apk SHA 一致、冷启动 1214ms；真机 TWICE 播放 → ↓ 第一行第一首「Breakthrough」→ ↓ 第二行第一首「21:29」→ ↓ 专辑行第一张「BETWEEN 1&2」→ ↑ 回「21:29」→ ↑「Breakthrough」→ ↑ 播放；第二行「Trick It」↑→同列「Love Foolish」、专辑行第四张「More & More - EP」↑→第二行第三列「Rainbow」、专辑详情返回路径回归（`21:29` → ↓ 专辑第一张 → OK 进专辑页 → 返回焦点回到专辑第一张 → ↑`21:29` → ↑`Breakthrough`）与最终画面（`32` / `38`）均与修复前 / 测试前对应帧逐字节一致；陶喆（有代表专辑）4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首 / ↑→播放均正常；未验证项同 44.69；本轮尚无用户验收记录）；前一条为 **44.69**（2026-12-31：进入歌手页过渡页，`ac142b4`，父提交 `6bc15a0`；`CoverSplash` 公共实现 + `AlbumSplash` / `ArtistSplash` 薄包装；`AppViewModel` 新增 `artistSplash` / `artistSummary` / 取色 / `artistDetailRequest` 请求序号；`AppRoot` 在 `AlbumSplash` 后调用 `ArtistSplash`；过渡期间离开该歌手页立即清；未改 `ArtistScreen` 与播放页「查看歌手」入口；全量单测 **257 = 255 + 2**（无新增测试）；最终包 `artist-splash-fix` 已装电视 + AOT、设备内 base.apk SHA 一致；真机 hero「更多陶喆的作品」/ 资料库艺人「王菲」/ 专辑页歌手链接「Taylor Swift」/ 最终包 hero「更多王菲的作品」/ 搜索歌手结果「Taylor Swift」/ 过渡中返回均有记录；未验证：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口；本轮无用户验收记录）；前一条为 **44.68 补充**（2026-12-31 凌晨：返回首页首帧直达卡片，`7d09f40`，父提交 `102b0c4`；`HomeReturn` 滚动快照 + `rememberScrollState(initial = …)` 首帧恢复页面 / 四行滚动、`NavBar(entryPillVisible = restoreHome == null)` 去顶栏白气泡、焦点重试 16/32ms×10；`PageWithNav` 顶栏「主页」改调 `goHomeByNav()`（焦点落顶栏、不还原卡片）；`HomeFocusReturnTest` 8→9；全量单测 **257 = 255 + 2**（`HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14）；最新包 `home-focus-return-fix` 已装电视 + AOT + 冷启动首页；**44.68 首包用户已实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）**；已知边界：恢复首帧位置后焦点请求仍触发既有 `focusSection` / `revealCard`（离开时滚动动画未结束或触摸滚到非锚点可能小幅回锚）；还原成功后卡再被移除无自动回退；卡缺失时仍按快照恢复滚动再回退顶栏（极端可能看到一次回顶）；Robolectric 下 clickable 卡不能持焦；双击返回从单层详情回首页不经过 `jumpToTopNav`）；前一条为 **44.68 首包**（2026-12-31 凌晨：从首页点进任意卡片再返回首页，焦点回到刚才点开的卡片，`102b0c4`，父提交 `2100c60`；`AppViewModel.homeReturnFocus`；`HomeScreen` 接线；`HomeContent` 卡片 `FocusRequester` 提升 + key 映射 + 首次组合 6 次短重试还原 + 失败回退顶栏 + `key(card.id / guid)` 绑定 + `latestCardFocus`；`HomeFocusReturnTest` 8 例；全量单测 **256 = 254 + 2**（`HomeFocusReturnTest` 8/8、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14）；最新包 `home-focus-return` 已装电视 + AOT + 冷启动首页；**用户已确认无问题（2026-12-31 凌晨，口述验收通过）；首包反馈顶栏白气泡问题已由 44.68 补充 `7d09f40` 修复**；已知边界：`PageWithNav` 根页顶栏「主页」走 `closeOverlay`——从 hero 卡进 Library / NewReleases 再点顶栏「主页」会还原到 hero 卡（已由补充 `goHomeByNav` 处理）；首页刷新排序变化已用 key() 绑定与 `latestCardFocus` 缓解、卡移出横向可视区可能需再按一次方向键才 reveal；hero 卡被刷新移除时回退顶栏；卡片点击后原动作未跳转时 key 可能残留；Robolectric 下 clickable 卡不能持焦）；前一条为 **44.67**（2026-12-30 晚：从别页进入播放页默认隐藏底部控制栏，`31f0ab2`，父提交 `1f17145`；`AppRoot.kt` 传 `chromeInitiallyVisible = false`；`PlayerScreen.kt` 新增 `pauseRevealArmed`（初值取进入时 `isPlaying`）：进入播放页默认隐藏控制栏、进入时已暂停也隐藏、第一下任意键只唤出并消费；播放过之后真正暂停仍常显、进入瞬间的暂停不自动展开；`PlayerPauseChromeTest` 4→**6**；全量单测 **248 = 246 + 2**（`PlayerModesUiTest` 14/14、`PlayerPauseChromeTest` 6/6）；最新包 `player-entry-hidden` 已装电视 + AOT + 冷启动首页；**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）**；已知边界：从顶栏「正在播放」进入时若瞬时缓冲 / 切歌造成 `isPlaying` true→false 仍可能拉出控制栏（弱网待观察）；进入时暂停唤出后不再 5s 收起；PreviewActivity / 离线预览不变）；前一条为 **44.66 补充**（2026-12-30 晚：队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏，`ac224fe`，父提交 `fa17a0e`；2s 抑制窗口 `QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` 忽略缓冲瞬时暂停（`isPlaying` 回 true 立即清抑制 + 2s 定时兜底），之后真正暂停仍常显；已知边界：真正暂停恰在 2s 内且随后一直 false 时控制栏不会自动补显示，需按键唤出；单测 **246**、`PlayerModesUiTest` 13→**14**；最终包 `queue-nav-fix` 已装电视 + AOT + 冷启动首页；**修复后用户已确认无问题（2026-12-30 晚，口述验收通过）**）；前一条为 **44.66**（2026-12-30 晚：队列页圆钮 ↑ 回上次浏览卡片 / 封面卡片返回直退 / 退出隐藏控制栏，`fa17a0e`；圆钮行 5 颗 ↑ 回 `browseIndex` 对应卡、控制栏保持显示；焦点在封面卡片按返回直接退出（控制栏隐藏 + 根节点）；焦点在控制栏按返回先收控制栏、落上次浏览卡片，再按返回才退出；5s 自动收起保留最后浏览位置；封面卡片 OK 退出控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 队列按钮；附安装 / AOT / 冷启动首页证据，**用户实测后反馈「OK 切歌后控制栏没立刻隐藏」（已由 44.66 补充 `ac224fe` 修复，见上条）；修复后用户已确认无问题（2026-12-30 晚，口述验收通过）；agent 未做真机按键验证**；已知边界：暂停态退出同样隐藏控制栏、Robolectric 下 clickable 圆钮不能持焦、模式切换重排仍回当前曲）；前一条为 **44.65**（2026-12-30 晚：队列页封面卡片 ←/→ 浏览时直接收起底部控制栏，`dc710c1`；控制栏可见时 ←/→ 直接隐藏控制栏、焦点仍在封面卡片、浏览位置保留（不回当前曲）；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响；OK 确认切歌不变；附安装 / AOT / 冷启动首页证据，**未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题；agent 未做真机按键验证）**；已知边界：暂停时 ←/→ / 返回仍可收起、←/→ 收起后不会自动再出现（需 ↓ 唤回）、队列首 / 末卡片越界也收起、`onMove` 未加 `coverFlowVisible` 防护）；前一条为 **44.64**（2026-12-30 晚：队列页默认焦点回到当前曲封面卡片，`001b5d2`；进入队列页 / 暂停唤醒 → 当前曲封面卡片、控制栏仍显示；封面卡片 ←/→ 只移焦点不切歌、OK 确认；封面卡片 ↓：控制栏可见 → 随机播放圆钮，隐藏 → 唤出控制栏并落随机；翻译仍渐隐；附安装 / AOT / 启动首页证据，**用户已自测通过（2026-12-30 晚，用户口述验收通过）**）；前一条为 44.63 补充（2026-12-30 晚：收藏提示总时长 1.7s → 2s，`0c25267`，`TOTAL_MS = 2000` / `HOLD_MS = 1500`；2s 测试包、2 秒版播放态录屏 15.90s / 原始 445 帧、同口径时长对照 +约 0.3s；**用户将自测**；后续 `bb7a66d` 再改为 3 秒，见 44.64 说明与最新包）；此前为 44.59（2026-12-29 从底部按↑回顶部：代表专辑左卡↑→第一行第一首，打破 7↔8 循环，附「下到底部再上去」录屏）、44.60（2026-12-29 默认 ↓ 到专辑行第一张不再左移代表专辑：删去 `focusAlbumCard()` 强制右滚，默认路径 09 左对齐、6→↓ 保持右对齐，附修复录屏与复测）、44.61（2026-12-30 播放页暂停态整改：时间补零 `00:52` / `-02:44`、暂停图标 28×28 仅暂停显示、拇指 3×16、已播放条左圆右直贴拇指、`TIME_ALPHA` 0.92；附 0:52 对比与播放 / 暂停截图；含图标预烘焙补充 `180e718`：28×28 预烘焙 alpha 蒙版、附 8× 放大对比）、44.62（2026-12-30 播放页 / 队列页播放模式 + 队列页底部控制栏：随机 / 列表循环 / 单曲循环三选一互斥、默认列表循环、随机重排与恢复、6 圆钮 / 队列页 5 圆钮、当前页队列 tab、歌词 / 进度条不可聚焦、5s 自动收起 / 暂停常显、返回分层、封面层 ↓ / OK、专辑页随机统一；附焦点测量 / 录屏 / 离线截图；已知边界见 44.62；其测试包已被 44.63 的 favorite-toast 包取代）、**44.63（2026-12-30 播放页 / 队列页收藏右上角提示：只作用于收藏圆钮、底部圆钮不变、成功 / 取消 / 失败文案、1700ms 淡入淡出 / 120ms 替换、切歌·队列·离开收起；附真机 0.5s / 2.2s 静帧、队列页与失败注入、测量 17/17、录屏；已知边界见 44.63）**。
>
> 说明：本报告只记录**实际执行过**的测试与观察到的现象；未验证项单独列出，不视为通过。**44.73 本轮只做离线验收（电视离线：`adb devices` 为空、`adb connect 192.168.6.182:5555` 无设备；未安装、未真机、无用户验收记录）；44.72 本轮只做离线验收（电视离线，未安装、未真机、无用户验收）；44.71（含 44.71 补充 `7ccb0b0`）本轮只做离线验收（电视离线，未安装、未真机），无用户口述验收记录；44.70 本轮尚无用户口述验收记录（agent 真机验证见 44.70 节）；44.69 亦无用户口述验收记录（见 44.69 节）**。**用户口述验收**（44.64 新焦点行为：2026-12-30 晚用户自测并口述通过，无 agent / 用户截图或测量；44.66 / 44.66 补充：2026-12-30 晚用户口述确认无问题；44.67：2026-12-30 晚用户口述确认无问题；44.68 + 44.68 补充：2026-12-31 凌晨用户口述确认「没啥问题了」）单独标注，不与 agent 实测或截图混同。**44.68 首包用户已实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）；agent 只做到安装 + AOT + 冷启动首页，未发送任何遥控按键，未做行为验证。44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；agent 只做到安装 + AOT + 冷启动首页，未发送任何遥控按键。44.66 首包曾由用户实测反馈「列表按完 OK 切歌后，封面飞到目标位置时控制栏没有立刻隐藏」，已由 44.66 补充 `ac224fe` 修复；44.66 / 44.66 补充用户已确认无问题（口述验收通过）。44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中）；44.64 新焦点行为用户口述验收通过（见 44.64 节）。**
> 历史：阶段一～四十三（功能链路 D-01～D-18 → 界面复刻 → 播放页 / 登录页 / 首页 / 资料库 / 设置 / 搜索 / 专辑过渡页 → 1:1 复刻 Xbox 版 Apple Music，§2～§44）与 44.1～44.51（2026-12-20～2026-12-26，含 ui75～ui80、44.47 vsync、44.48 ui81、44.49 ui82、44.50 / 44.51 过渡页取色）按时间顺序保留在下方各节，头部不再展开。

## 1. 测试环境

| 项 | 值 |
| --- | --- |
| 设备 | MuMu 模拟器，`product: aurora`，`model: 24031PN0DC` |
| 系统 | Android 12（API 32），x86_64 |
| 屏幕 | 物理 1080×1920，应用为横屏 1920×1080，320 dpi；应用内 density 固定 1（1dp = 1px） |
| 连接 | `adb connect 127.0.0.1:7555`（`:5555`、`:16384` 为同一设备）；每次 adb 调用都要重连（daemon 不常驻） |
| 服务端 | 飞牛音乐 1.1.19 / mediasrv 0.8.45，`http://192.168.1.100:5666` |
| 曲库 | 4 张专辑、约 46 首；界面校验轮补齐到 145 首（含多张推荐位专辑） |
| 被测包 | `cn.fnnas.fnmusictv`（debug） |
| 本轮（阶段六）连接 | 同一台模拟器另有 `emulator-5554` 端点：`adb connect 127.0.0.1:7555` 后直接 `-s emulator-5554`；先 `settings put system user_rotation 1` 转横屏，截图用 `screencap -p /sdcard/x.png` + `adb pull`（`exec-out >` 会被 PowerShell 写坏） |

安装、启动、按键：

```powershell
adb -s 127.0.0.1:7555 install -r dist\飞牛音乐-fnmusictv-0.1.0.apk
adb -s 127.0.0.1:7555 shell am start -n cn.fnnas.fnmusictv/.MainActivity
adb shell input keyevent 20   # DOWN
adb shell input keyevent 19   # UP
adb shell input keyevent 21   # LEFT
adb shell input keyevent 22   # RIGHT
adb shell input keyevent 23   # CENTER / OK
adb shell input keyevent 4    # BACK
adb shell input keyevent 82   # MENU
adb shell input tap 200 950   # 触摸（仅模拟器调试用）
```

> ⚠️ 模拟器处于触摸模式：点按不会把焦点移到被点控件，用方向键操作时焦点起点总在导航栏；截图验证前先按一次方向键。

---

## 2. 阶段一：0.1.0 功能用例（2026-11-19）

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| D-01 | 冷启动登录并渲染首页（真实 NAS 数据、封面） | 通过 | `../dist/screenshots/device/device-01-home.png` |
| D-02 | 方向键从导航移动到首行卡片，卡片放大 | 通过（修复后） | `device-02-focus.png` |
| D-03 | OK 在卡片上起播并打开播放页 | 通过（修复后） | `device-03-player-controls.png` |
| D-04 | 播放页展示真实歌词、进度与时长 | 通过 | `device-04-lyrics.png` |
| D-05 | OK 唤出播放控制条，5 秒后自动隐藏 | 通过 | `device-03-player-controls.png` |
| D-06 | BACK 从播放页返回首页 | 通过 | — |
| D-07 | 导航 OK 进入资料库，五个 tab 与真实封面 | 通过（修复后） | `device-06-library.png` |
| D-08 | 打开专辑页：封面、标题/歌手/年份/曲目数、曲目列表 | 通过（修复后） | `device-05-album.png` |
| D-09 | 设置页：头像、账户、服务器、关于、重设统计 | 通过 | `device-08-settings.png` |
| D-10 | 搜索页输入 `zhang` 返回歌手与专辑结果 | 通过 | `device-07-search.png` |
| D-11 | 搜索框按 OK 唤起系统输入法 | 通过 | — |
| D-12 | 播放实际出声 | **未验证**：模拟器音频无法确认 | — |
| D-13 | 播放队列页 | **未验证**（仅离屏渲染） | `../dist/screenshots/queue.png` |
| D-14 | 歌手页、专辑内歌手跳转 | **未验证** | `../dist/screenshots/artist.png` |
| D-15 | 歌单新建/重命名/删除/移除 | **未验证** | — |
| D-16 | 收藏红心、整张专辑收藏 | **未验证** | — |
| D-17 | 模糊封面（RenderEffect）在真机上的效果 | 通过（Android 12 正常） | `device-03-player-controls.png` |
| D-18 | 中文/英文混排、超长曲名截断 | 通过 | `device-05-album.png` |

### 阶段一的问题与修复（历史记录）

- **BUG-01 卡片与导航按 OK 无响应**：`focusable` 与 `clickable` 各自创建焦点节点，焦点落在没有按键处理的节点上。修复：移除重复 `focusable`，焦点视觉改由 `onFocusChanged` 驱动。
- **BUG-02 从导航按 DOWN 进不了内容区**：内容在 `verticalScroll` 里，几何焦点搜索未命中。修复：导航项加 `focusProperties { down = firstHeroFocus }`。
- **BUG-03 专辑页空白**：首页回调绕过 `openAlbum()`。修复：入口统一调用 `openAlbum()` / `openPlaylist()`。
- **BUG-04 导航图标选中无胶囊**：改为 `focused || selected` 高亮。
- **BUG-05 搜索结果不可滚动**：结果区加 `verticalScroll`。

---

## 3. 阶段二：界面复刻逐页核对（2026-11-23）

### 3.1 方法

1. `am素材/<页面名>/` 里的参考截图先转成真 PNG（原文件是 JPEG 扩名），统一放 `_work/refs/`，编号见 `manifest.json`；
2. 用 `_work/measure.py` / `_work/compare.py` 做**像素度量**：卡片矩形、文字字形行、导航项列、行高等，逐项对比参考图与本项目截图；
3. 每改一版：Gradle 构建 → adb 安装 → 冷启动 → 按键走到目标页面 → 截图 → 复测；
4. 记录「参考 / 现在」两组数字，误差 > 5px 的视为未通过并继续调。

> 备注：`am素材` 里的「-标注」图实际没有可见标注（与原图逐像素对比只有 JPEG 噪声），所有数值均为从原图实测。

### 3.2 逐页结果

| 页面 | 参考 | 现在 | 结论 |
| --- | --- | --- | --- |
| 首页 | 导航胶囊 475–599、标题 204–233、首行卡 251–799、第二行 863/910 | 474–599、203–233、250–799、863/910 | 通过（≤2px） |
| 首页 · 第二行聚焦 | 分区标题吸附到 298，卡片 344–667 | 302 / 349–670 | 通过 |
| 全部专辑 | 首行 160–479、第二行 605 | 159–478、605 | 通过 |
| 全部歌曲 | 标题 211、计数 248、首行 329 | 210、250、330 | 通过 |
| 所有歌手 | 标题 211、首行头像 323、第二行 736 | 209、334、737 | 通过（首行 +11，因头像明暗边缘） |
| 歌手页 | 播放钮 80–145、名字 590、分区标题 713、卡片 755 | 同、713、750–752 | 通过 |
| 歌手页下半 | 代表专辑 234–845、专辑封面 345、视频 845 | 同结构（数据量少时部分空位） | 通过（见 4.2） |
| 专辑页 | 标题 104、歌手 187、信息 246、行 461/570/680/789 | 104、187、246、461/571/681/790 | 通过 |
| 专辑页下半 | 滚到第 10 首封面仍固定、信息区三行、更多作品 | 同行为 / 同结构 | 通过 |
| 菜单弹框 | 面板 800–1255、行高 66、首项白胶囊 | 805–1235、66、白胶囊 | 通过（宽度差 20，透明面板边界） |
| 播放页 | 封面 540@(80,205)、歌词 80sp/行距 185/左起 820 | 同 | 通过（旧版；现版见阶段四） |
| 设置页 | 头像环 540@(260,247)、列表 1080/760/顶 190、行 66 | 同；行位置 210/368/449/528/608/688/768/849 | 通过（≤2px） |

### 3.3 本阶段发现并修复的问题

| 编号 | 现象 | 根因 | 处理 |
| --- | --- | --- | --- |
| UI-01 | 二级页打开后方向键串到首页 | 首页与覆盖层同时组合，首页焦点节点存活 | `AppRoot` 改单屏切换：`if (overlay == null) HomeScreen()` |
| UI-02 | 第二/三行卡片聚焦无吸附、无分区高亮 | 父容器 `onFocusChanged` 用 `isFocused`（父节点恒 false） | 改用 `hasFocus`，并在 80ms 后滚动以避开 bringIntoView |
| UI-03 | 专辑页 `null` 文本 | 接口把缺失发行日期返回成字符串 `"null"` | `takeIf { it != "null" }` 过滤 |
| UI-04 | 歌手页滚动时人像压在卡片后 | hero 是固定背景层 | hero 改为随滚动位移（`offset { -scroll }`） |
| UI-05 | 专辑页滚动时封面跟着走 | 整页一个滚动容器 | 拆成「外层页面滚动 + 右侧列表内层滚动」 |
| UI-06 | 导航「视频/广播」空白入口 | 无对应页面 | 按要求删除；资料库「音乐视频」同样删除 |
| UI-07 | 点按详情页无反应（排查） | 非代码缺陷：模拟器触摸模式 + 操作时序 | 加指针事件探针确认事件可达，探针已移除；改用方向键验证 |

### 3.4 仍未验证

- 播放出声与 FLAC 24bit 直通（模拟器音频不可确认）；
- 播放页控制条展开态（参考图未提供）与进度条拖拽；
- 歌单 CRUD、收藏红心、专辑整张收藏、队列页、搜索结果滚动的**真机复验**（代码已实现，未逐项截图）。
- 设置页各展示项（语言 / 访问限制 / 辅助功能 / 控制器提示 / 更大字体）均未接逻辑。

---

## 4. 阶段三：播放页功能真机验证（2026-11-23）

> **历史记录**：本阶段的播放页是旧版（Apple Music 式：540 封面、80sp 连续滚动歌词、7 键控制条）。播放页随后已按用户要求改为「回声台」版式（阶段四），下述 P-01～P-11 只证明当时的实现，当前行为以阶段四为准。

### 4.1 方法

1. `gradle :app:assembleDebug` → `adb -s 127.0.0.1:7555 install -r` → 冷启动；
2. **全程只用遥控器按键**（`input keyevent`），不点按，复现真实 TV 焦点环境；
3. 每步截图，按「参考/预期 → 实际」核对；数值类（进度、时间、间距）直接读截图。

### 4.2 用例与结果

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| P-01 | 封面氛围取色：换 4 张不同封面（红/蓝/暖黄/粉） | 通过，背景主色随封面变化 | `device-09-player.png`、`device-10-player-lyrics.png` |
| P-02 | 歌词连续上滚：同一行在 0:14→0:15 内平滑上移，切行不跳 | 通过 | `device-09-player.png` |
| P-03 | 音质行：FLAC 显示「无损 · 16 位/44.1 kHz · FLAC」，MP3 显示「320 kbps · MP3」 | 通过 | 两张播放页截图 |
| P-04 | 控制条收起态按 DOWN：只唤出控制条，不切歌、不暂停 | 通过 | 设备截图 |
| P-05 | 焦点链：根节点 → 进度条（聚焦光晕）→ 播放键 → 按钮行 | 通过 | `device-09-player.png` |
| P-06 | 进度条快进：0:07 → 0:29（两次 →，每次 10 秒） | 通过 | `device-12-player-seek.png` |
| P-07 | 播放/暂停：根节点 OK 与播放键 OK 都能切换 | 通过 | 设备截图 |
| P-08 | 返回分层：控制条可见 → 收起；再按 → 关闭播放页 | 通过 | 设备截图 |
| P-09 | 队列封面流：列表按钮打开、←→ 浏览、OK 跳播并关闭 | 通过 | `device-11-queue-flow.png` |
| P-10 | 自动隐藏：5 秒收起；焦点在控制条上 6 秒不收起；任意按键重置计时 | 通过 | 设备截图 |
| P-11 | 从「正在播放」导航进入播放页后按键立即生效 | 通过（进入后重试抢焦点） | — |

### 4.3 残留与限制

- 播放出声与 FLAC 24bit 直通仍无法在模拟器确认（同 D-12），需电视实测；
- 逐字歌词无数据源（服务端只有行级 LRC），本阶段只验证行级连续滚动；
- 极快连发 `adb input` 时偶发丢键（重按一次即恢复），真遥控器未复现，待电视实测；
- 队列封面流选曲后进度从 0 开始，未做「记住上次进度」。

---

## 5. 阶段四：播放页回声台对齐验证（2026-11-23）

### 5.1 方法

1. 以 `_ref_shots/11-player.png`（回声台 1.1.2 真机截图）为基准，先在 Robolectric 里渲染同曲同页的 `playerref` 截图，用像素度量脚本比对封面/文字/进度条/按钮的包围盒；
2. 为消除「假数据」差异，debug 版新增 `PreviewActivity --es screen playerref`：复用已登录会话，加载 NAS 上的真实封面与同一组歌词，在真机上出图；
3. 版式收敛后，走真实播放链路（首页 → 专辑 → 播放）只用遥控器按键复验交互；
4. 每项记录「参考 / 现在」的像素值或行为，误差 > 5px 或行为不符视为未通过。

### 5.2 用例与结果

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| E-01 | 同曲同页版式：封面 `80,175,583×583`、曲名 `776–818`、歌手 `839–865`、歌词 `485 / 657`、进度条 `94–1825@888`、时间 `913`、三钮 `1489–1818` | 通过（≤2px） | `dist/screenshots/device/echo-player.png` |
| E-02 | 背景取色：同一封面的 `(10,10)`、`(960,10)`、`(1900,500)` 采样与回声台逐点相同 | 通过 | 同上 |
| E-03 | 收起态按任意键：只唤出控制条并消费按键（不暂停/不切歌） | 通过 | 设备截图 |
| E-04 | 焦点链：根 → 进度条（光晕）→ 收藏（白圆）→ ← 增益 / → 播放列表 | 通过 | 设备截图 |
| E-05 | 增益面板：OK 开合、←/→ 逐级（+3 dB）、↓ 或返回收起 | 通过 | `dist/screenshots/device/echo-gain.png` |
| E-06 | 队列封面流：列表按钮打开、←/→ 浏览、OK 切歌并退出、返回关闭 | 通过 | `dist/screenshots/device/echo-flow.png` |
| E-07 | 返回分层：收起控制条 → 关闭播放页 → 下层页面可继续操作 | 通过 | — |
| E-08 | 单屏路由：播放页打开时下层页面不参与焦点（方向键不再串层） | 通过 | — |

### 5.3 逐项数值（真机截图实测）

| 元素 | 回声台 | 本项目 | 偏差 |
| --- | --- | --- | --- |
| 封面 | 175–758 / 80–663 | 175–758 / 80–663 | 0 |
| 曲名 | 776–818 | 776–818 | 0 |
| 歌手 | 839–865 | 839–865 | 0 |
| 当前歌词行 | 485–571 | 485–570 | 0–1 |
| 下一行 | 658–740 | 657–740 | 0–1 |
| 进度条 | 881–894 / 94–1825 | 881–894 / 94–1825 | 0 |
| 时间 | 913–932 | 913–932 | 0 |
| 三圆钮 | 966–1049 / 1489–1818 | 966–1049 / 1489–1818 | 0 |
| 背景采样 | 59 / 36 / 32 | 59 / 36 / 32 | 0 |

### 5.4 残留与限制

- 歌词逐字填充：回声台的歌词来自在线逐字源（截图里能看到逐字断点），本项目只有行级 LRC，当前行按「本行→下一行」线性填充，长间奏/拖长音时会与真实演唱有出入；
- 换行断点：回声台按逐字数据断行，本项目按 829px 宽自动换行，长句断点可能不同；
- 封面区域像素：同一封面的解码/缩放不同，封面区域平均亮度差 5–10 级（版式与取色不受影响）；
- 播放出声与 FLAC 24bit 直通仍无法在模拟器确认（同 D-12）；
- 增益的峰值限制器为无前瞻版本，+20 dB 极端瞬态失真略高于回声台。

---

## 6. 阶段五：登录页（回声台版）验证（2026-11-23，历史）

### 6.1 方法

1. 以 `_ref_shots/02-login.png`（回声台 1.1.2 真机截图）为基准：MuMu 上截图后做横向投影取文字/控件带，再逐项比对；
2. 新装状态用 `adb shell pm clear` 触发（无 token → 登录页）；
3. 全程用 `adb shell input keyevent` / `input text` 走遥控器路径；触摸只用于「顶栏设置图标 → 账户」这一点击入口。

### 6.2 逐项数值（真机截图实测）

| 元素 | 参考（回声台） | 本项目 | 偏差 |
| --- | --- | --- | --- |
| 品牌字 | 69–100 | 69–100 | 0 |
| 标题「登录」 | 140–204 | 140–204 | 0 |
| 「NAS 地址」标签 | 234–267 | 234–266 | 0–1 |
| 地址框 | 284–387 | 284–387 | 0 |
| 「账号」标签 / 输入框 | 401–436 / 452–555 | 401–436 / 452–555 | 0 |
| 「密码」标签 / 输入框 | 570–603 / 620–723 | 569–603 / 620–723 | 0–1 |
| 保持登录 / HTTPS 行 | 736–843 | 736–843 | 0 |
| 状态行 | 859–894 | 858–894 | 0–1 |
| 登录钮 | 912–1019 | 912–1019 | 0 |
| 字段节奏（相邻框顶距） | 168 | 168 | 0 |

### 6.3 用例与结果

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| F-01 | 新装冷启动（无 token）直接落在登录页 | 通过 | `dist/screenshots/device/login.png` |
| F-02 | 版式与参考逐项 ≤1px（见 6.2） | 通过 | 同上 |
| F-03 | 空表单：登录钮禁用（`#292A2F` + 灰字）、状态行「局域网 HTTP 连接未加密」 | 通过 | 同上 |
| F-04 | 按键填写 地址 / 账号 / 密码 → 登录成功自动回首页；prefs 写入 token / server / username / password / recentLogins | 通过 | `login-filled.png`、`login-to-home.png` |
| F-05 | 顶栏设置按钮 → 设置页「账户」→ 登录页：预填地址 / 账号、密码显示「已保存密码」；返回键回设置页 | 通过 | `login-from-settings.png` |
| F-06 | 已登录状态冷启动：token 有效 → 直接进首页 | 通过 | — |
| F-07 | 登录后打开「登录历史」：浮层列出账号 + 服务器（HTTP/HTTPS），底部「清除所有历史记录」 | 通过 | `login-history.png` |
| F-08 | 勾选 HTTPS：勾选框变实心、状态行隐去；同时作废「已保存密码」（与参考实现一致），登录钮回到禁用 | 通过 | `login-https.png` |

### 6.4 未验证

- 显示/隐藏密码（眼睛钮）：密码为空时看不出效果，未单独截图；
- 安全码：已接入 `x-access-code`，本环境服务端未启用，无法验证；
- 输入法实际弹出、以及在电视软键盘上用遥控器输入（模拟器用 `input text` 直接注入，与电视软键盘路径不同）；
- 登录失败态（密码错误 / 服务不可达）未截图，只有代码路径。

### 6.5 观察

- 参考图里账号框是聚焦态（珊瑚描边），因为它的地址/账号都已预填；本项目新装时地址为空，焦点落在地址框；从设置进入时焦点落在账号框，与参考一致。

---

## 7. 阶段六：登录页 v6（飞牛官方版式）验证（2026-11-24）

### 7.1 引言

1. 以 `am素材/登录页/登录页.png`（2047×1152 截图，按 ×0.938 换算到 1920×1080 基准）重做登录页版式；
2. 设备：MuMu / Android 13 模拟器（物理 1080×1920，旋转为 1920×1080 横屏），应用内 density 强制 1（1dp = 1px）；
3. 全部用 `adb shell input keyevent` / `input text` 走遥控器路径（模拟器是触摸模式，先按方向键把焦点移到表单）；
4. 截图见 `dist/screenshots/device/login*.png`。

### 7.2 版式数值（逐项对照见 `docs/design-spec.md` §11.2）

| 元素 | 参考（换算后） | 本项目真机 | 偏差 |
| --- | --- | --- | --- |
| Logo | x 922–1009 / y 74–158 | x 917–1003 / y 76–158 | 水平居中（参考自带 5px 右偏） |
| 标题「登录」 | x 906–1013 / y 197–249 | x 905–1012 / y 195–247 | ≤2 |
| 副标题 | x 772–1148 / y 277–307 | x 777–1140 / y 276–305 | ≤2 |
| 「NAS 地址」标签 | y 372–400 | y 370–399 | ≤2 |
| 地址框（聚焦态） | y 420–495 | y 420–495 | 0 |
| 账号 / 安全码 框 | y 558–639 | y 557–640 | ≤1 |
| 密码框 | y 698–779 | y 698–781 | ≤2 |
| 保持登录 / HTTPS 行 | y 795–879 | y 795–878 | ≤1 |
| 状态行 | y 895–925 | y 892–921 | ≤3 |
| 登录钮 | x 403–1517 / y 939–1027 | x 403–1516 / y 938–1025 | ≤2 |

### 7.3 功能用例

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| G-01 | 首启（`pm clear` 后无 token）进登录页；版式与参考逐项 ≤2px | 通过 | `login.png` |
| G-02 | 「保持登录」默认勾选（首启 / 设置进入 / 退出登录后） | 通过 | `login.png`、`login-filled.png` |
| G-03 | NAS 地址只填主机名（不写端口）→ 按 `http://…:5666` 登录成功，prefs 写入 `server=http://192.168.1.100:5666` | 通过 | `login-filled.png`、`login-to-home.png` |
| G-04 | 手填端口优先：填 `192.168.1.100:8080` → 实际连 8080（连接被拒，状态行显示 `Failed to connect to /192.168.1.100:8080`） | 通过 | `login-error.png` |
| G-05 | 设置 → 账户 进登录页：地址回填 `192.168.1.100`（默认端口不显示）、账号回填、密码显示「已保存密码」 | 通过 | `login-from-settings.png` |
| G-06 | 登录历史浮层显示 `192.168.1.100 (HTTP)`；返回键关闭浮层（本轮修复） | 通过 | `login-history.png` |
| G-07 | 勾选 HTTPS：状态行隐去，「未加密」提示消失 | 通过 | `login-https.png` |
| G-08 | 空表单点登录钮：按钮满色可点，状态行提示缺项（「请填写密码」） | 通过 | 同上 |
| G-09 | 单元测试 `ServerAddressTest` 8 例覆盖端口/协议/容错/回填往返 | 通过 | `:app:testDebugUnitTest` |

### 7.4 本轮修复

- **登录历史浮层返回键不关闭**：面板根部显式消费 BACK（`onPreviewKeyEvent`），不再只依赖 `BackHandler`；
- **字段编辑中按返回**：由字段自己消费，先退出编辑；
- **登录钮空表单时被画成禁用灰**：参考图空表单也是满色红钮，改为始终满色，缺项交给状态行提示。

### 7.5 未验证 / 已知偏差

- 安全码：本环境服务端未启用，`x-access-code` 仍按「未验证」对待；
- 登录失败态只验证了「连不上端口」，「密码错误」文案沿用上一轮结论；
- 软键盘真实输入路径仍未在电视上验证（本轮仍是 adb 注入文本）。

## 8. 阶段七：正在播放空态页 + 顶栏图标（2026-11-24）

### 8.1 方法

1. 参考图 `am素材/没有歌曲播放时的“正在播放”页/…png`（1920×1080，JPEG 扩名 → 先转真 PNG 到 `_work/refs_empty/`）；
2. 设备：MuMu / Android 12 模拟器（物理 1080×1920，已转 1920×1080 横屏），应用内 density 强制 1；
3. 冷启动（已登录 token）→ 方向键把顶栏焦点移到「正在播放」→ OK 进入；
4. 截图后跑 `_work/compare_nowplaying.py` 取「占位板 / 音符 / 顶栏图标」包围盒，与参考图逐项对照。

### 8.2 版式数值（逐项对照见 `docs/design-spec.md` §9.2）

| 元素 | 参考 | 本项目真机 | 偏差 |
| --- | --- | --- | --- |
| 占位板 | x 628–1291 / y 213–876（664×664） | x 628–1291 / y 213–876（664×664） | 0 |
| 音符 | x 847–1071 / y 406–682（225×277） | x 848–1072 / y 408–683（225×276） | ≤2 |
| 占位板填充 / 音符颜色 | `#1A1A1A` / `#2F2F2F` | `#1A1A1A` / `#2F2F2F` | 0 |
| 搜索图标墨迹（素材 120 画布，墨迹 97 → 画布 43） | 35×35 | 35×35 | 0 |
| 设置图标墨迹（墨迹 104 → 画布 46） | 40×40 | 40×40 | 0 |
| 聚焦胶囊宽 | 搜索 112 / 设置 117 | 搜索 113 / 设置 118 | ≤1 |

### 8.3 功能用例

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| H-01 | 没有歌曲播放时点顶栏「正在播放」→ 显示空态页（**不再**弹「暂无正在播放的歌曲」并回首页） | 通过 | `dist/screenshots/device/nowplaying-empty.png` |
| H-02 | 空态页版式与参考逐项 ≤2px（见 8.2） | 通过 | 同上 |
| H-03 | 空态页按返回键回首页（焦点回到「主页」胶囊） | 通过 | — |
| H-04 | 有歌曲播放时点「正在播放」→ 直接进全屏播放页（旧行为保持，进度接着放） | 通过 | `nowplaying-playing.png` |
| H-05 | 顶栏搜索 / 设置图标：常态为素材灰；聚焦时白胶囊 + 黑色图标（与 `搜索页` / `设置页` 参考同态） | 通过 | `nav-search-focused.png`、`nav-settings-focused.png` |
| H-06 | 离屏截图用例 `HomeScreenshotTest.renderNowPlayingEmpty` 出图并与参考比对 | 通过 | `../dist/screenshots/nowplaying.png` |

### 8.4 本轮变更

- 新增 `ui/screens/NowPlayingEmptyScreen.kt`（664×664 占位板 + 225×277 音符，全部数值取自参考图实测）；
- `AppViewModel.selectNav`：「正在播放」在 `player.current != null` 时直接 `openPlayer`，否则 `Overlay.NowPlaying` → 空态页；
  `AppRoot` 的 `Overlay.NowPlaying` 分支改为渲染空态页（删掉旧的 toast + 回首页逻辑）；
- 顶栏搜索 / 设置图标由手绘 `FnIcons` 换成 `am素材/图标素材` 位图（`nav_search_off/on`、`nav_settings_off/on`），
  画布按墨迹 35 / 40 反算 43 / 46，图标项内边距 27.5（文字项 29.75），颜色按状态着色；
- 新增 `res/drawable-nodpi/nowplaying_note.png`（从参考图 1:1 抠出的透明 PNG）。

### 8.5 未验证 / 已知偏差

- 「设置被选中」素材是 `#E6E6E6`（与聚焦胶囊同色），直接贴到白胶囊上会不可见 → 已改为按状态着色（见 design-spec §13）；
- 只在模拟器（1920×1080）验证，电视真机未复测；
- 素材为位图，4K 输出会由系统放大（与全项目 1080p 基准一致）。

---

## 9. 阶段八：首页大卡素材（专属推荐背景图 + 喜爱歌曲五角星）（2026-11-24）

### 9.1 方法

两轮改动：① 把首页「专属精选推荐」行的「专属推荐」卡（大卡 1）背景换成 `am素材/图标素材/首页专属推荐背景图.png`（941×1254 真 PNG；改 `HeroCard.bgRes` + `FullBleedCard` 满幅铺图）；② 把第二张卡（「由你制作 / 喜爱歌曲」，Editorial）的 370×370 美术方块换成「浅灰底 + 红五角星」固定美术（`HeroCard.artRes` + `EditorialCard` 美术方块铺图，位图 `home_star_art.png` 由用户素材星形按 mockup / `am素材/首页` 参考色合成）。每轮流程：改代码 → 构建 + 53 例单测 → 离屏截图 → 装真机（1920×1080 模拟器）冷启动截屏比对；美术几何/颜色用 `_work/analyze_hero2.py` 对 mockup、参考图、素材逐项实测。

### 9.2 用例与结果

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| I-01 | 离屏截图 `home.png`：「专属推荐」卡满幅显示素材图（`ContentScale.Crop` 居中裁切），底部渐变蒙层与标签/标题排版不变，其余三张大卡不变 | ✅ |
| I-02 | 真机冷启动首页：「专属推荐」卡背景为素材图（`dist/screenshots/device/home-hero-bg.png`），文字可读、圆角裁切正常、返回/焦点无异常 | ✅ |
| I-03 | 离屏截图 `home.png`：「喜爱歌曲」卡美术方块显示五角星美术——星宽 = 方块 53.0%（196/370）、中心 (0.50, 0.49)、底 `#D6D6D8` / 星 `#DB3D3C`，与 `am素材/首页` 参考卡逐项一致（实测星 196×188 @ (87,89)）；标签/标题/副标题排版不变 | ✅ |
| I-04 | 真机冷启动首页：「喜爱歌曲」卡美术方块为五角星美术（`dist/screenshots/device/home-star-art.png`），圆角 10、边距 20、聚焦放大正常，第三张卡（最近常听）仍为封面 | ✅ |

### 9.3 残留与限制

- 素材为位图，4K 输出由系统放大（与全项目 1080p 基准一致）；
- 真机/离屏记录见上表 I-02、I-04；其余数值以离屏核对为准。
- 封面拼图/封面/渐变逻辑保留在 `bgRes == null` / `artRes == null` 分支，仅「专属推荐」「喜爱歌曲」两张卡走位图；
- 五角星素材原色（`#ECEEF0` 底 / `#FB233C` 星）与参考/mockup（`#D6D6D8` / `#DB3D3C`）不同，按「改成这样」以参考色为准（素材原件存 `am素材/图标素材/首页第二卡片五角星.png`，如需亮色版本改 `home_star_art.png` 合成脚本两行即可）。

---

## 10. 阶段九：首页第三卡「更多<歌手>的作品」随机专辑卡（2026-11-24）

### 10.1 方法

按用户要求，把首页第三张卡（原「最近常听 / 最近播放」）改为随机展示曲库里的一张专辑：**更多xxx的作品 / yyy（该歌手的一张专辑）/ xxx（歌手名）**；方形封面 + 长方形卡片 → 文字背板从专辑取色、与专辑做渐变（按 `am素材/首页` 卡 3）。参考图与 mockup 几何/颜色用 `_work/analyze_hero3.py` / `analyze_hero3b.py` 实测。流程：改代码 → 构建 + 53 例单测 → 离屏截图 → 装真机冷启动截屏（随机性：force-stop 再启动一次）→ 点按验证进歌手页。

### 10.2 版式数值（逐项对照见 `docs/design-spec.md` §4）

| 项 | 参考（`am素材/首页` 卡 3，1:1） | 本实现 |
| --- | --- | --- |
| 卡片 | 410×550、圆角 18 | 同 |
| 封面 | 410×410 方形、满宽 | 同 |
| 文字背板 | 高 140；纵向 181→159 | 高 140；亮部取色（该 b/w 封面实测 185）→ ×0.88 |
| 封面→背板过渡 | 约 10–12px | 16px 渐隐 |
| 文字 | `#E5E5E5`；左 21；墨迹顶 444/470/501（标签 21 / 标题 24 Bold / 副标题 24） | 同规格（左 20、距底 20） |

### 10.3 功能用例

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| J-01 | 离屏 `home.png`：第三卡显示「更多<歌手>的作品 / 专辑 / 歌手」，410 方形封面 + 140 背板 + 文字排版正常（MockData 无网络封面，封面为占位灰） | ✅ |
| J-02 | 真机冷启动：第三卡 = 随机专辑（`dist/screenshots/device/home-artist-more.png` = 「更多莫文蔚的作品 / 就是 莫文蔚 / 莫文蔚」，背板随封面取到绿灰色调；`home-artist-more-focus.png` 为聚焦态），背板渐变与封面同调、文字可读、圆角裁切正常 | ✅ |
| J-03 | 随机性：两次冷启动第三卡分别为「更多莫文蔚的作品 / 就是 莫文蔚」与「更多林俊杰的作品 / 学不会」（换页时还出现过方大同 / 回到未来），歌手/专辑随曲库随机变化 | ✅ |
| J-04 | 聚焦第三卡（`home-artist-more-focus.png`）按 OK 进入该歌手页（`dist/screenshots/device/artist-from-card.png` = 方大同页：hero + 最新发行 + 歌曲排行），返回键回首页 | ✅ |

### 10.4 残留与限制

- 随机取专辑在 `home()` 构建时决定一次（同一会话内不变；重进 app 后变化）；
- 背板色为「封面亮部平均」，与苹果的取色算法不完全相同；亮封面 + 白字对比度偏低，与参考一致；
- 本机 NAS 有个别专辑的封面与专辑元数据不匹配（如「回到未来」显示的是别的专辑封面），属 NAS 侧标签问题，卡片只按专辑自带 `coverId` 显示；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 11. 阶段十：首页第四卡「<歌手>与类似艺人」（2026-11-24）

### 11.1 方法

按用户要求新增第四张卡（「最新发行」顺延为第五张）：随机 3 位歌手，三个不同尺寸的圆形头像 + 参考图同款渐变背景，主题色取自主歌手头像。几何按 mockup（406×572）与标注图（704×922，dp 标注按 ×2 换算到 410×550 卡）逐项实测：大圆 30/20/244、相机圆 274/123/136、小圆 128/268/122、文字左 24/距底 26、渐变 `#17466D`→`#1EA5E4`（主题色实测 (16,96,144) → ×0.72 / ×1.55）。流程：改代码 → 构建 + 53 例单测 → 离屏截图 → 装真机冷启动截屏（随机性：force-stop 重启）→ 点按验证进主歌手页。

### 11.2 版式数值

| 项 | 参考（mockup / 标注，1:1 换算） | 本实现 |
| --- | --- | --- |
| 大圆 A | 30 / 20 / ⌀244 | 同 |
| 相机圆 B | 左缘 274（左缘→卡右 68dp）、⌀136 | 同 |
| 小圆 C | 128 / 268 / ⌀122（C 底→卡底 78dp） | 同 |
| 背景 | 竖直渐变 `#17466D` → `#1EA5E4`（主歌手头像主题色 ×0.72 → ×1.55） | 同（主题色随头像实时取色） |
| 文字 | 左 24、距底 26；标签 `#7FE0FA` 21（墨迹顶 468）/ 标题白 24 Bold（墨迹顶 493） | 同 |

### 11.3 功能用例

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| K-01 | 离屏 `home.png`：第四卡为三圆头像卡（MockData 无网络头像 → 圆形占位灰 + 兜底主题色），文字为「莫文蔚参与的作品 / 莫文蔚与类似艺人」；第五张为「最新发行」 | ✅ |
| K-02 | 真机冷启动：第四卡显示 3 个歌手头像圆（`dist/screenshots/device/home-artists.png` = 「陶喆参与的作品 / 陶喆与类似艺人」，蓝调渐变），三圆直径/位置与参考一致（A 30/20/⌀244、B 274/123/⌀136 紧贴右缘、C 128/268/⌀122 实测 128/270/⌀122） | ✅ |
| K-03 | 随机性：force-stop 重启后第四卡变为「Count Basie and His Orchestra参与的作品」（`device-h4b.png`），再回首页又变为「二手玫瑰乐队参与的作品」（`home-artists-focus.png`，绿色渐变 = 该歌手头像主题色） | ✅ |
| K-04 | 点按第四卡进入主歌手页（`dist/screenshots/device/artists-from-card.png` = 二手玫瑰乐队页），返回键回首页 | ✅ |

### 11.4 残留与限制

- 参考卡右上角的「music」Logo 为第三方品牌，本 App 不渲染（与前三卡一致，均不带该 Logo）；
- 主题色为「饱和×占比×明度」最高色块的近似，与苹果取色不完全相同；头像偏灰时渐变会偏低饱和；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 12. 阶段十一：首页横向行滚动策略（2026-11-24）

### 12.1 方法

按用户要求，横向行（大卡行 + 最近播放 / 最新发行 / 喜爱歌曲）不再「每换一张卡就整体滚动」：焦点卡片在视口内时**保持不动**；越界时按「最小位移」滚动、**一次露出一张完整卡片**（大卡步长 450、方卡步长 360）。实现：`HomeContent.kt` 的 `ScrollState.revealCard()`（视口 = `LocalConfiguration.screenWidthDp`，density=1 时即 px）。验证：真机依次按 → 从第 1 张走到第 5 张并对比行内卡片位置；再放回首页验证下方三行。

### 12.2 用例与结果

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| L-01 | 大卡行 1→2、2→3、3→4：行**不滚动**，卡片位置不变（`dist/screenshots/device/home-scroll-1to4.png`） | ✅ |
| L-02 | 大卡行 4→5：行按最小位移滚动，第 5 张卡（最新发行）**完整显示**、右缘不裁切（`home-scroll-5.png`） | ✅ |
| L-03 | 下方三行（最近播放 / 最新发行 / 喜爱歌曲）同策略：焦点在视口内不动，越界才一次露出一张完整卡 | ✅ |
| L-04 | 向左回移：卡片左缘越界时滚回；回到首卡恢复 80 行首留白 | ✅ |

### 12.3 残留与限制

- 视口取屏幕宽（本机 density=1、1920px）；其他分辨率按 px 自适应，但数值未另测；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 13. 阶段十二：顶栏焦点滑块（2026-11-24）

### 13.1 方法

按用户反馈修 bug：顶栏搜索 / 设置那一段的高亮**压边重叠**。原实现每个导航项各自用 `drawBehind` 画胶囊（聚焦白 `#E6E6E6` + 当前页暗 `#3B3B3D`），两者各向外扩 7.25px，相邻两项就叠 14.5px。改为：全栏只画**一个**滑块（导航栏 `drawBehind` 一次绘制），删掉「当前页」暗胶囊；滑块 `left` / `width` 走 `tween(240, FastOutSlowIn)`，宽度由 `TextMeasurer` 实测文字宽度决定（文字项 = 文字宽 + 59.5、图标项 = 画布 + 55，滑块 = 项宽 + 14.5）。

### 13.2 版式数值（真机 1920×1080 实测）

| 项 | 数值 |
| --- | --- |
| 滑块高 / 顶 | 58 / 52（容器高 74、顶 44、内边距 12） |
| 主页 | x 584..706、宽 123（= 文字宽 + 74） |
| 新发现 | x 694..841、宽 148 |
| 资料库 | x 828..975、宽 148 |
| 正在播放 | x 963..1135、宽 173 |
| 搜索 | x 1122..1233、宽 112 |
| 设置 | x 1220..1334、宽 115 |
| 圆角 | 29（= 高 / 2） |

> 表内坐标是各项**自己聚焦时**的位置；宽度各不相同，正是「宽度随文字动态调整」的证据。

### 13.3 用例与结果

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| M-01 | 焦点在导航栏：任意时刻只有**一个**白色滑块，搜索 / 设置那一段不再出现第二个胶囊（`nav-focus-home` / `nav-focus-new` / `nav-focus-library` / `nav-focus-nowplaying` / `nav-focus-search` / `nav-focus-settings`）；**用户报的场景**（设置页为当前页 + 焦点在搜索）单独复验：搜索白滑块独立、设置图标仅变白、背后无暗胶囊（`nav-search-focus-settings-selected.png`） | ✅ |
| M-02 | 滑块宽度随文字变化：123 / 148 / 148 / 173 / 112 / 115，高度恒 58、顶 52 不变 | ✅ |
| M-03 | 是**平移**不是淡入淡出：方向键连按抓到中间帧（`nav-slide-home-to-new.png`：滑块 613..714，介于主页 584..706 与新发现 694..841 之间） | ✅ |
| M-04 | 焦点离开导航栏（搜索页 / 新发现页）时**没有任何暗胶囊**，当前页只用白色文字或白色图标表示（`nav-selected-search-page` / `nav-selected-new-page`） | ✅ |
| M-05 | 返回首页后焦点回「主页」、滑块恢复到 123×58（`nav-back-home.png`） | ✅ |
| M-06 | 离屏图（Robolectric，无焦点）：`home.png` 顶栏无滑块、无暗胶囊，「主页」为白色文字；53 例单测全绿 | ✅ |

### 13.4 残留与限制

- 「当前页」与「焦点」重合时（如首页停在主页）只看得到滑块、文字转 `#161616`——这是预期，滑块本身就是当前位置；
- 滑块宽度依赖 `TextMeasurer` 实测；系统字体缩放变化时会跟着变，未另测；
- 240ms 为观感取值，改 `NavBar.kt` 的 `SliderMs` 可调；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

### 13.5 追加（2026-11-24）：顶栏改成「镂空大胶囊」+ 焦点滑块投影

用户给了一张参考图：顶栏不是实心条，而是**一枚大镂空胶囊把控件圈住**——胶囊自身是 `#343436`，胶囊内侧的底色和页面底色一样（`#28282A`）。追加说明：**阴影不在大胶囊上，而在左右横移的白色小胶囊（焦点滑块）上**。

实现（`NavBar.kt`）：

- 大胶囊：容器内填 `Palette.Bg`（`#282829`，页面底色；参考图 JPEG 量到 `#28282A`，差 1 级）、外圈 2px 描边 `#343436`；**没有任何投影**；
- 白色滑块：从「`drawBehind` 画一个圆角矩形」改成**真实节点**（`Box` + `Modifier.offset` + 随焦点动画的宽高）：
  投影 = `shadow(elevation = 6, CircleShape, clip = false, 黑)` + **12 层手绘柔光**（每层向外 2px、上扩 0.2× / 下扩 1.4×、每层 `2.2%` 黑，合计约满强度的一半）；
  为了不让投影被胶囊裁掉，**胶囊底色与描边改成 `drawRoundRect` 手绘、去掉子项 clip**；
- 内边距 12 → **15**，使滑块距描边 ≈ 8（与滑块上下留 8 一致），项位置相对屏幕不变；胶囊本身仍是 wrap-content（内部行**不能** `fillMaxWidth`，否则会把胶囊拉成整屏宽）。

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| Q-01 | 首页：大胶囊内填页面底色、2px `#343436` 描边，**胶囊外没有任何阴影**（`nav-capsule-home.png`：远离滑块的胶囊下方恒为 `(40,40,41)` = 页面底色） | ✅ |
| Q-02 | 白色滑块投影隐约但立体（`nav-capsule-pill-zoom.png` 放大图）：滑块下缘往下 `230 → 26 → 28 → 31 → 33 → 35 → 37 → 40`（约 30px 衰减完）；左侧 `40 → 38 → 34 → 26`；滑块**上方**只轻微变暗、胶囊上描边 `(52,52,54)` 清晰可见——整体约为「满强度版」的 50% | ✅ |
| Q-03 | 资料库页：胶囊跨页面外观一致（`nav-capsule-library.png`）；焦点切到「新发现」时**整块阴影跟着滑块平移**（`nav-capsule-new.png`）；首页向下滚 > 40px 时顶栏（含滑块与其阴影）一起淡出，不残留暗带（`nav-capsule-faded.png`） | ✅ |

---

## 14. 阶段十三：聚焦卡片被裁切 / 压住分区标题（2026-11-24）

### 14.1 方法

用户反馈两张截图：①「专属精选推荐」大卡选中时，卡片上下各被切掉一小截、上面的分区标题被挡了一半；②「最近播放」第一个方卡选中时同样挡住标题。

根因：卡片聚焦放大（大卡 1.13、方卡 1.12）只改变**绘制**（`graphicsLayer`），布局槽仍是原尺寸；而横向行是 `horizontalScroll` 容器，**会裁剪超出自身边界的绘制内容**——放大后向外扩的 36 / 24px 被行容器切掉，向上扩的部分又压住了上面的分区标题（行与标题只隔 12 / 13px）。

修法（按用户建议「略微增大每行的距离」）：在**滚动容器内部**给每行加上下预留——大卡行 38、方卡行 26（≥ 放大外扩量）；行后间距相应从 60 收到 22 / 34，视觉间距仍是 60。放大后的卡片完整落在行内，与标题之间留 20px 左右空隙。

### 14.2 数值（真机 1920×1080 实测）

| 项 | 修复前 | 修复后 |
| --- | --- | --- |
| 大卡未聚焦：图区顶 / 底 | 251 / 800 | **288 / 837** |
| 大卡聚焦：绘制顶（分区标题墨迹底 232） | 215（被行容器裁掉 36，压住标题） | **252（+20，圆角完整）** |
| 方卡行未聚焦：封面顶 | 910 | **974** |
| 方卡聚焦：绘制顶（相对所在分区标题墨迹底） | 被压住（负间距） | **+21** |
| 行内预留 | 0 | 大卡行 38 ×2、方卡行 26 ×2 |
| 大卡聚焦后绘制尺寸 | 463 × 621（超出 550 槽 → 被裁） | 463 × 621（行高 626，完整容纳） |

### 14.3 用例与结果

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| N-01 | 首页聚焦第 1 张大卡：卡片完整（四角圆角都在、上下不裁切），「专属精选推荐」标题完整可见（`home-focus-clip-before.png` → `home-focus-hero-after.png`） | ✅ |
| N-02 | 聚焦「最近播放」第 1 张方卡：卡片完整、标题完整可见、下一分区标题不被压（`home-focus-recent-before.png` → `home-focus-recent-after.png`） | ✅ |
| N-03 | 继续下移到「最新发行」「喜爱歌曲」行：同样不裁切、不压标题（`home-focus-new-after.png` / `home-focus-favorites-after.png`） | ✅ |
| N-04 | 离屏渲染 `home.png` 随新布局更新；53 例单测全绿 | ✅ |
| N-05 | 「最近播放」只有 5 张时聚焦第 5 张：修复前右侧被切约 19px（行容器只有内容宽 1842）；行改 `fillMaxWidth()` 后容器 1920，卡片缩放后右缘 1861、圆角完整（`home-focus-recent-5th.png`） | ✅ |

### 14.4 残留与限制

- 视觉上首屏卡片比参考图整体下移 37px（大卡）/ 64px（方卡行），这是为聚焦放大预留空间；参考图给的是未聚焦版式，聚焦态在参考图里本身就压标题；
- 只改首页三行（大卡行 + 两张方卡行）；资料库网格、专辑页等未出现同类反馈，未动；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 15. 阶段十四：焦点回归导航栏 / 资料库右栏（2026-11-24）

### 15.1 方法

用户报三个焦点 bug：①首页大卡按 ↑ 回不到顶部导航栏；②进入「新发现」后按 ↑ 高亮落在「主页」；③资料库只有左栏 5 项能选，右栏内容按 → 进不去。

根因三条：

1. **首页大卡**：导航项有显式 `down`，卡片侧没有 `up`；几何焦点搜索在「横向滚动容器 → 覆盖层」这条边上不可靠 → 显式 `up` 指向导航「主页」项；
2. **新发现 / 资料库**：从内容按 ↑ 的几何落点是导航第一项（主页），而页面不会跟着切换 → 内容侧首个可聚焦元素的 `up` 显式指向「当前页那一项」（`LocalNavUpFocus` 由 `PageWithNav` 提供）；
3. **资料库**：`GridAlbumCard` 收了 `focusRequester` 参数但**从未挂到节点上**（悬空 requester），且只有「专辑」一节传了它，其余四节与后续目录都没有 → 左栏的 `right` 指向一个不存在的焦点目标。另外左栏「焦点」与「当前节」原本不同步（要按 OK 才切换），按 → 会进旧一节的内容。

### 15.2 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| O-01 | 首页聚焦任意大卡按 ↑：回到导航栏且「主页」高亮（`nav-up-from-hero.png`） | ✅ |
| O-02 | 进入「新发现」→ 内容区按 ↑：高亮落在**「新发现」**（不再是「主页」，`nav-up-from-new.png`） | ✅ |
| O-03 | 资料库左栏焦点切到「歌曲」：右侧立即切成歌曲列表（1255 首，`lib-songs-focus.png`）——左栏**焦点即切换** | ✅ |
| O-04 | 左栏按 →：进入当前节首个卡片（`lib-songs-right.png`）；歌曲节按 OK 直接播放第一行「舞女泪」，证明焦点确在第一行 | ✅ |
| O-05 | 右栏 / 左栏首项按 ↑：回到导航栏且「资料库」高亮（`nav-up-from-library.png`） | ✅ |
| O-06 | 导航栏内部 ←/→ 不受影响（`nav-focus-*` 仍正确）；53 例单测全绿 | ✅ |
| O-07 | 页面滚到下方行后按 ↑ 回顶栏：**页面先滚回顶部**（卡片回初始位置、标题回 204），归位过程中顶栏保持隐藏，归位完成才淡入（`home-up-scroll-mid.png` 中途 / `home-up-scroll-top.png` 到位）——不再出现「顶栏浮在卡片上」 | ✅ |
| O-08 | 滑块停在「资料库」按 OK：进入资料库后**滑块仍留在「资料库」**（不再消失，`nav-ok-library.png`），按 ↓ 才进左栏；随后 ←/→ 在导航项间移动时滑块**直接从原位滑动、不再闪回「主页」**（`nav-slide-lib-to-nowplaying.png`：资料库 → 正在播放） | ✅ |
| O-09 | 滑块停在「新发现」按 OK：进入后**滑块仍留在「新发现」**（`nav-ok-new.png`，连拍 3 张都在），按 ↓ 才进网格第一张卡（`new-down-grid.png`）；↑ 回顶栏仍在「新发现」 | ✅ |
| O-10 | 资料库左栏内 ↑/↓：**只在栏内上下移动**（艺人 ↑ → 播放列表、艺人 ↓ → 专辑，`lib-rail-artist.png` → `lib-rail-up-playlist.png`），不再跳回顶栏；只有首项「最近添加」按 ↑ 才回顶栏「资料库」；顶栏按 ↓ 进左栏首项 | ✅ |

### 15.3 残留与限制

- **「设置」「搜索」页按 ↑ 仍会落到导航第一项（主页）**：同类问题尚未接（这两页的 `up` 目标在个别时序会命中未初始化的 `FocusRequester`，logcat 有 `FocusRequester is not initialized`），留待下轮处理；
- 资料库左栏改为「焦点即切换」会即时重组右侧内容（数据已预载，无网络请求，切换无感）；
- 模拟器上 `adb` 注入**每次冷启动的第一个按键常被丢掉**，验证时先按一次无害键（如左）预热。

---

## 16. 阶段十五：资料库 ← 与返回分层（2026-11-24）

### 16.1 方法

用户反馈：左栏停在「艺人」按 → 能进艺人网格，但**按 ← 却落到左栏「歌曲」**（不是「艺人」）；并希望返回键按「内容 → 所属菜单项 → 顶栏」逐层退。

根因两条：

1. **← 的目标是几何搜索出来的**：网格卡没有显式 `left`，从艺人卡（首行圆形头像 top≈318）往左找焦点时，最近的可聚焦项按坐标落在左栏下方（「歌曲」那一项），不是「艺人」——「离得近」和「是从哪进来的」是两件事；
2. **返回键只有一层**：页面自己不处理 BACK，一律交给 `AppRoot` 关掉资料库回首页，没有「内容 → 左栏 → 顶栏」的中间层；卡片右键菜单打开时更没有「先关菜单」这一层。

修法（`ui/screens/LibraryScreen.kt`）：

- 左栏 5 项的 `FocusRequester` 上提到 `LibraryScreen`（第一项「最近添加」仍复用 `LocalPageFocus`，因为它是顶栏 ↓ 的落点）；
- 每节内容拿 `leftFocus = railTargetOf(section)`：网格**只给第一列**挂 `left`，歌曲列表**每行**都挂；
- 返回键在页面根节点用 `onPreviewKeyEvent` 消费 `Key.Back`（并吞掉随后的 KeyUp），三层判断：菜单 → 内容 → 左栏，都不满足才放行给 `AppRoot`（关资料库回首页）；关菜单时把焦点还给该节首张卡。

> 实测教训：一开始用三个 `BackHandler(enabled = …)` 实现，**内容/左栏那两层能触发，菜单那层永远不触发**——logcat 证明 BACK 的 KeyDown/KeyUp 都到了 Compose 根节点，但 `OnBackPressed` 根本不回调（菜单浮层拿到焦点后事件被上层吃掉）。改成 `onPreviewKeyEvent` 后三个场景全部正常，与登录页「不依赖 BackHandler」的既有结论一致。

### 16.2 用例与结果（真机 1920×1080，adb 按键）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| P-01 | 顶栏「资料库」按 OK 进入：焦点留在顶栏「资料库」（滑块在），内容不抢焦点（`lib-back-01-library-nav.png`） | ✅ |
| P-02 | 左栏移到「艺人」按 →：进艺人网格首张卡（`lib-back-03-artist-card.png`） | ✅ |
| P-03 | 艺人网格首张卡按 ←：回到左栏**「艺人」**（`lib-back-04-left-to-artists.png` 与进入前 `lib-back-02-rail-artists.png` 像素一致），不再是「歌曲」 | ✅ |
| P-04 | 艺人网格再按一次**返回**：同样回左栏「艺人」（`lib-back-05-back-to-rail.png` 与 02 一致）；随后按 ↓ 切到「专辑」节（`lib-back-06-down-proves-rail.png`）——反证焦点确实停在左栏「艺人」而不是内容里 | ✅ |
| P-05 | 左栏任意项按**返回**：焦点回顶栏「资料库」（`lib-back-07-back-to-nav.png`，白色滑块在「资料库」） | ✅ |
| P-06 | 顶栏再按**返回**：关闭资料库回首页 | ✅ |
| P-07 | 「歌曲」列表任一行按 ←：回左栏「歌曲」（`lib-back-08-songs-left.png`）；再按 ↑ 切到「专辑」节，证明焦点在左栏 | ✅ |
| P-08 | 「专辑」网格按 MENU 打开卡片菜单 → 按返回：**只关菜单**、焦点回该节首张卡（`lib-back-09-context-menu.png` → `lib-back-10-menu-closed.png`），资料库不退出；再按返回才回左栏 | ✅ |
| P-09 | 53 例单测全绿（无新增用例；本次为焦点/按键行为，以真机 adb 用例为准） | ✅ |

### 16.3 残留与限制

- 左栏「焦点即切换」保持原行为：焦点移过 5 项时右侧内容立即切换（数据已预载，无网络请求）；
- 卡片菜单返回后焦点回到**该节首张卡**（不是打开菜单的那张卡）——菜单行随重组消失后 Compose 不会自动还原到原卡，若要精确还原需给每张卡建 requester，留待后续；
- 「设置」「搜索」页按 ↑ 仍落「主页」（阶段十四残留，未在本轮处理）。

### 16.4 追加（同轮，用户复验后）：左栏「歌曲」按 OK 没反应 / 歌曲列表看不出焦点

用户复验又报两条：①左栏停在「歌曲」按 → 或 OK「不能选择歌曲」；②在歌曲列表里按 ↑「直接回到顶栏」，看着像还在左栏。

根因是同一个：**歌曲列表原来只有标题从 `#EDEDED` 换成白色 Medium**，在 1255 行里几乎看不出哪行被选中——按 → 其实已经进了列表、按 ↑ 其实是「列表第一首 → 顶栏」，但用户以为焦点还在左栏。另外左栏项按 OK 只是「再选一次同一节」，没有任何反应。

修法（`LibraryScreen.kt`）：

1. **歌曲行加明显焦点态**：整行 68 高、圆角 12 的高亮条 `#3E3E3E`（行高 84，上下各留 8）+ 封面上播放三角 + 标题白色 Medium + 歌手/时长提亮，与专辑页/歌单页的曲目行 `TrackListRow` 同一套视觉；
2. **左栏 OK = 确认进这一节**：把焦点送进右侧内容首项（延 40ms，等这一节内容把 `firstCardFocus` 挂上节点；触屏点左栏同样生效）；
3. **左栏 ↑/↓ 改显式链**：首项 ↑ → 顶栏，其余项 ↑/↓ = 栏内上一项/下一项，不再依赖几何搜索——「歌曲 ↑ 到专辑」永远不会再漂。

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| P-10 | 左栏停在「歌曲」按 **OK**：直接进歌曲列表，第一行出现高亮条 + 播放三角（`lib-back-12-songs-row-focus.png`）——不再「按确定没反应」 | ✅ |
| P-11 | 歌曲列表第一行按 OK：正常播放并打开播放页（回归） | ✅ |
| P-12 | 左栏「歌曲」按 **↑**：到左栏「专辑」，右侧同时切成专辑网格（`lib-back-13-songs-up-albums.png`） | ✅ |
| P-13 | 回归：艺人 / 专辑的 ← 回左栏、返回三层退、卡片菜单返回只关菜单均不变；53 例单测全绿 | ✅ |

---

## 17. 阶段十六：搜索页 ↓ 进结果（2026-11-24）

### 17.1 方法

用户报：**搜索出结果后，按 ↓ 不能移动到目标卡片**。

根因：搜索框是 `AndroidView` 里的真实 `EditText`——它不是 Compose 焦点节点，`DPAD_DOWN` 不被它消费，于是冒泡回 Compose，由**几何搜索**从「最后一次 Compose 焦点」往下找最近的可聚焦元素：
输入框宽 900、横跨前两张卡，落点算出来是**正下方中间那张卡**（实测落到第 2 张「Lover」，跳过第 1 张），所以看起来「下不去 / 去错地方」；如果输入法正在显示，↓ 还会先被 IME 吃掉。

修法（`ui/screens/SearchScreen.kt`）：

1. `EditText.setOnKeyListener` 显式截 `KEYCODE_DPAD_DOWN`（有结果时）→ `requestFocus(结果首卡)` 并消费按键；
2. 页内新增 `firstResultFocus`，挂到**第一个非空节的第一张卡**（歌手 → 专辑 → 歌曲的优先级与渲染顺序一致）；
3. 顺带补布局：结果行上下留 24 / 10 的余量——卡片聚焦放大 1.12× 后不再压住上面的分区标题、也不与下一节标题贴在一起。

### 17.2 用例与结果（真机 1920×1080，adb 按键）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| R-01 | 搜索 `love` 出结果后按 ↓：焦点落到**「专辑」第一张**「Love Runs Out」（`search-01-down-first-card.png`），不再跳到第 2 张 | ✅ |
| R-02 | 结果行内 → 走到第 3 张，再 ↓ 落到「歌曲」行同一列的「Love Song」（`search-02-down-tracks.png`） | ✅ |
| R-03 | 结果出现前（输入框里只有文字、无结果）按 ↓ 不会被吞掉，仍按几何走；输入法与文字输入不受影响 | ✅ |
| R-04 | 结果行上下留白后，聚焦卡片不再盖住「专辑 / 歌曲」标题（同一张图可见） | ✅ |
| R-05 | 53 例单测全绿 | ✅ |

### 17.3 残留与限制

- 结果区第一张卡按 ↑ 目前仍是几何搜索（可能落到顶栏），没有显式回到输入框——本轮未改；
- 模拟器上 `adb` 注入不显示系统输入法；电视上用遥控器打字时，↓ 可能先被 IME 消费一次，需先按返回收起输入法再按 ↓（与所有输入框一致）。

---

## 18. 阶段十七：首页大卡 3 / 4 的文字对比度（2026-11-24）

### 18.1 方法

用户反馈：首页第 3、4 张大卡的文字「可读性太差」——背板颜色来自封面取色，遇到浅粉 / 浅米 / 浅蓝这类高亮底时固定白字直接糊掉。要求：按文字所在区域的平均明度选色（亮底 `#222222`、暗底 `#FFFFFF`）、必须满足 WCAG AA、不要粗描边（可用极淡同色阴影），并保留卡 4 的封面取色设计。

实现（`ui/components/TextContrast.kt` + `Cards.kt`）：

1. 取文字所在区域的背景：卡 3 用背板渐变 75% 处、卡 4 用 85% 处（文字都在下半部）；
2. `inkFor()` 按 WCAG 相对亮度在 `#222222` / `#FFFFFF` 里取对比度更高者；
3. `fitStops()`：若 < 4.5:1，把背板渐变**两端一起**朝「远离墨色」的方向推（12%/档、最多 6 档），只动明度不动色相；
4. 文字加 `Shadow(同色 α0.16, 0/1, blur 3)`；卡 4 的「{歌手}参与的作品」不再固定 `#7FE0FA`，与标题同色（保证对比度一致）。

### 18.2 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| S-01 | 卡 3 浅米背板（布施明）：文字变深灰，标题/副标题清晰（`home-contrast-01.png`） | ✅ |
| S-02 | 卡 3 浅灰绿背板（张震岳）：深灰字，像素实测背板 `(196,197,162)`、对比度 **8.98:1**（旧白字仅 1.77:1） | ✅ |
| S-03 | 卡 4 深色背板（Eagles）：文字自动转白，实测背板 `(2,0,0)`、对比度 **20.95:1**（`home-contrast-02.png`） | ✅ |
| S-04 | 卡 4 浅蓝 / 浅灰背板（Blitz Kids、Wiener Philharmoniker）：深灰字；**头像取色渐变保留**（`home-contrast-01/03.png`） | ✅ |
| S-05 | 单测：`TextContrastTest` 6 例（亮度极值、浅底选深灰、深底选白、中灰被推到 AA、渐变两端同时达标、mix 插值）＋ 既有 53 例 = **59 例全绿** | ✅ |

### 18.3 残留与限制

- 中灰底（对黑白都不到 4.5:1）会把背板明度推 12%~72%，极端情况下取色会明显变淡/变深（保色相）；
- 参考图（`am素材/首页`）本身是白字；本实现按可读性优先，与参考图的文字色在浅底上会不同；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 19. 阶段十八：资料库「歌曲」排序（2026-11-24）

### 19.1 方法

按用户要求改造歌曲页右上角：删掉右边的「升/降序」图标，把剩下的按钮移到右侧、**右缘与下面时长列对齐**，图标换成 `am素材/图标素材/排序菜单-渐短.png`（灰圆底不变），点开是排序菜单——选项与飞牛音乐服务端已有的排序一致（图二：**按添加日期 / 按歌曲名**、**升序 / 降序**）。

实现：

- 数据：`MusicRepo.allTracks(sort)` 透传 `/track/list` 的 `sort`（服务端支持 `sort=title,asc` / `createdAt,desc`，见 `docs/api.md`），按 sort 分别缓存；`AppViewModel.setSongSort(field, asc)` 重新取数：
  - 按添加日期 → 用服务端 `createdAt,desc`，升序 = 结果反转（服务端默认就是添加日期倒序）；
  - 按歌曲名 → 服务端 `title,asc` 打底，再用中文 `Collator` 排序保证拼音序，降序 = 反转；
- UI：`SongCatalog` 表头只保留一个 `CatalogIconButton`（图标 `sort_menu.png`、26dp、按状态着色），表头行右内边距 24 与 `SongRow` 的时长列对齐；排序面板 `SortMenuPanel`：宽 360、深色 `#F21C1C1E` 圆角 18、两组之间 1px 分隔线、左侧勾选列、聚焦行白胶囊；
- 焦点：第一首 ↑ → 排序按钮 → ↑ 才回顶栏；按钮 ↓ → 列表第一首；打开菜单落到当前字段行，`OK` 立即生效（菜单保持打开、勾选实时更新），`返回` 关闭并还焦点给按钮；离开「歌曲」节自动收起菜单。

### 19.2 用例与结果（真机 1920×1080，adb 按键）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| T-01 | 表头只剩一个按钮（`sort-01-button.png`）：灰圆底 + 「渐短」图标，右缘与下面 `3:12 / 4:29 …` 的时长右缘对齐；原「升/降序」图标已删 | ✅ |
| T-02 | 列表第一首按 ↑：焦点到排序按钮（再按 ↑ 回顶栏）；按 OK 打开菜单，默认停在「按添加日期」，勾选「按添加日期 / 降序」（`sort-02-menu.png`） | ✅ |
| T-03 | 选「按歌曲名」：列表立即按标题排序（降序），勾选更新；再选「升序」后变成 `… Ready For It? / 'tis the damn season / 04 - 小方 / 100種表情 / 1234567 / 13 / 180度 / 24K Magic …`（`sort-03-title-asc.png`） | ✅ |
| T-04 | 选「按添加日期 + 升序」：列表变成最早添加在前（`Wife / Get Ready for This / No Limit / I AM THE BEST …`，`sort-04-added-asc.png`） | ✅ |
| T-05 | 返回键：只关菜单、焦点回到排序按钮，不退出资料库；`OK` 选中后菜单保持打开、勾选实时刷新；59 例单测全绿 | ✅ |

### 19.3 残留与限制

- 「按添加日期」依赖服务端返回顺序（`Track` 模型没有 createdAt 字段），升序是结果反转，不是重新按时间戳排；
- 按歌曲名用中文 `Collator`（拼音序），与服务端 jieba/拼音实现可能有极小差异；
- 排序状态只存在会话内（`AppViewModel`），重启 App 回到默认「按添加日期 · 降序」；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 20. 阶段十九：专辑网格第一排聚焦被裁切（2026-11-24）

### 20.1 方法

用户报：资料库 → 专辑，选中**第一排**的专辑时卡片上方被裁掉一部分。

根因：`GridAlbumCard` 的聚焦放大 1.06× 只是绘制缩放（`graphicsLayer`），布局槽不变；`LazyVerticalGrid` 会**按自身边界裁剪**，而网格的第一排就贴在网格顶边（159），放大后向上外扩约 10px 直接被切；第一列/最后一列同样会被左右裁。

修法（`LibraryScreen.kt` `AlbumCatalog`）：把「内边距」拆成两半——网格外框 `padding(start 59, end 68, top 141)`，网格内 `contentPadding(start/end 10, top/bottom 18)`，卡片位置仍为 (439, 159)，但网格边界比卡片早 18px / 10px，放大那一圈有地方画（与首页行内预留同一手法）。「最近添加」复用同一组件，一并修好。

### 20.2 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| U-01 | 专辑第一排第一张聚焦：封面顶边 159 → 147（放大后），**完整可见**、四角圆角不缺（`album-clip-01-first-row.png`） | ✅ |
| U-02 | 最近添加第一排第一张聚焦：同样完整（`album-clip-02-recent.png`） | ✅ |
| U-03 | 未聚焦布局未变（首行仍 159、左缘 439）；59 例单测全绿 | ✅ |

### 20.3 残留与限制

- 网格只有上下 18 / 左右 10 的余量，若以后把聚焦放大调大（>1.06×）需要同步加大；
- 歌手网格 / 播放列表网格的卡片没有缩放聚焦，本轮未加余量。

---

## 21. 阶段二十：播放页封面圆角 32 → 16（2026-11-24）

### 21.1 方法

用户给了「目前 vs 参考图」的对照：播放页大封面（583×583）的圆角与参考图不一致。过程是两轮：先调到 40、再收到 36，用户用工具把参考图**半透明叠在我们截图上**对比后仍指出「太圆了」→ 最终收到 **16**（按参考图 480 宽封面/圆角 13 ≈ 583 宽封面 16 折算）。

处理：`PlayerMetrics.COVER_RADIUS`（`fnmusictv/…/ui/player/PlayerStyle.kt`）32 → 40 → 36 → **16**，一个常量同时作用于播放页主封面与队列封面流。

### 21.2 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| V-01 | 播放页主封面：圆角最终 16，四角只剩很小的圆弧、与参考图叠图吻合（`player-radius-32.png` 旧 / `player-radius-16.png` 新，同区域 3× 放大对照） | ✅ |
| V-02 | 队列封面流用同一常量，封面圆角同步变成 16，卡片间距 16 不变 | ✅ |
| V-03 | 59 例单测全绿 | ✅ |

### 21.3 残留与限制

- 16 是按参考图实测比例折算的整数值；要再微调改 `COVER_RADIUS` 一个数即可；
- 叠图对比比单看两张图可靠：同一缩放、同一位置叠半透明后看边缘差；
- 当轮只在模拟器验证（后续轮次如需真机复测，以对应阶段的真机记录为准）。

---

## 22. 阶段二十一：新发现页 ↓ 进不了网格（2026-11-24）

用户报：顶栏「新发现」按 ↓ 不能进网格选卡。

**根因**：`PageWithNav` 把顶栏的 `downFocus` 指到页面级首个焦点目标 `LocalPageFocus`，但「新发现」页用的 `AlbumGrid` 只接了 `upFocus`、**从未把 `LocalPageFocus` 挂到任何卡片上** → 顶栏 ↓ 没有落点，按键被丢掉。

**修法**：`AlbumGrid` 增加 `firstFocus` 参数，挂到第 0 张卡的 `Modifier.focusRequester`；`NewScreen` 传 `LocalPageFocus.current`（照样不自动抢焦点，进页面时焦点仍在顶栏，按 ↓ 才进网格）。

### 22.1 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| W-01 | 顶栏 OK 进「新发现」→ 焦点留在「新发现」（滑块不消失） | ✅ |
| W-02 | 按 ↓ → 焦点落到第一张专辑卡（首卡左缘外扩约 10px 即放大态，`new-down-01.png`） | ✅ |
| W-03 | 再按 OK → 进入该专辑页；↑ 回顶栏「新发现」；59 例单测全绿 | ✅ |

---

## 23. 阶段二十二：新发现第一排卡片聚焦被裁（2026-11-24）

用户报：新发现页选中第一排专辑时，卡片上方被裁一截（与资料库专辑网格同一类问题）。

**根因**：「新发现」用的是 `AlbumGrid`，`LazyVerticalGrid` 按自身边界裁剪，而第一排卡片贴着网格内容顶边；`MediaCard` 聚焦放大只改绘制、不改布局槽 → 放大那几像素被裁。

**修法（两版）**：① 先试「网格 `offset(y = -18)` + `contentPadding(top + 18)`」，卡片位置不变、网格边界上移——实机上仍被上层容器裁掉 1~2px；② 改为**让卡片比网格边界低 24px**（`contentPadding(top = topPadding + 24)`，网格不位移）：聚焦放大只改绘制、约 13px/边，24px 余量足够，放大那一圈完全落在网格内部。最终采用 ②。

### 23.1 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| X-01 | 新发现第一排第一张聚焦：卡片顶边有圆角与上方留白、整幅封面完整可见（`new-discover-clip-01.png`，上=未聚焦、下=聚焦） | ✅ |
| X-02 | 未聚焦布局：首排整体下移 24px（标题与网格留白略增）；↓ / OK / ↑ 焦点链正常 | ✅ |
| X-03 | 59 例单测全绿 | ✅ |

### 23.2 残留与限制

- 余量 18 与资料库网格一致；若以后放大倍数调大需同步加大；
- `ArtistGrid` / `PlaylistGrid` 未加余量（卡片同样放大，后续如出现同样问题照此处理）。

---

## 24. 阶段二十三：设置页精简 + 实验室（2026-11-24）

用户要求：设置页只保留「账户 / 关于 / 退出登录」三项，新增「实验室」项（为以后扩展），账户加分组标题，实验室点开是一个面板并预置一两个占位功能。

**改动**（`ui/screens/SettingsScreen.kt`）：
- 行序改为 分组「账户」→ 行「账户」；分组「通用」→ 关于 / 退出登录；分组「实验室」→ 行「实验室」（原语言/访问限制/辅助功能/控制器提示/重设播放统计/帮助/歌词分组删除）；
- 新增 `LabPanel`：遮罩 + 面板（宽 820、圆角 28），两条占位开关（实验一 卡片聚焦动效 2.0、实验二 歌词平滑滚动），`返回键` 关闭，打开时焦点落第一行；
- 顺带修焦点入口：`SettingsRow` 支持 `requester` / `upFocus`，账户行挂 `LocalPageFocus`，顶栏「设置」按 ↓ 能进列表、账户行 ↑ 回顶栏（此前设置页没挂 `LocalPageFocus`，↓ 会落到别处）。

### 25.1 用例与结果（真机 1920×1080）

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| Y-01 | 设置页版式：分组标题「账户 / 通用 / 实验室」+ 四个行，头像占位不变（`settings-lab-01.png`） | ✅ |
| Y-02 | 顶栏「设置」↓ 进列表、行间 ↓ 顺序正常（退出登录 → 实验室） | ✅ |
| Y-03 | 点「实验室」弹面板、两条开关可切换、返回键关闭 | ⏳ 未真机验证：测试中在设置页按到了「退出登录」，模拟器会话被清空、密码未保存，无法重新登录；代码路径已按项目既有弹层模式实现，待登录后复测 |

---

## 25. 阶段二十四：真机帧率与 release 构建（2026-11-25）

> 设备：小米电视 S Mini LED 85"（`MiTV-MFTR0`，Android 14 / API 34，1920×1080@60Hz），adb over Wi-Fi `192.168.1.50:5555`。
> 工具：`_work/tv/tv_perf.py`（按脚本发方向键 + `dumpsys gfxinfo` + `dumpsys SurfaceFlinger --latency`，按 burst 统计真实出帧间隔）。

### 25.1 根因：之前测的是 debug 构建

- `dumpsys package cn.fnnas.fnmusictv` → `flags=[ DEBUGGABLE ... ]`；`simpleperf record --app` 在顶栏动画期间采到 2537 个样本，几乎全落在 ART 解释器（`art::interpreter::ExecuteSwitchImplCpp`、`artQuickToInterpreterBridge`、`Jit::PrepareForOsr`）——debug 构建不走 AOT；
- 同一份代码改成 release（`assembleRelease` + apksigner，无 DEBUGGABLE）并 `cmd package compile -m speed -f`（`status=speed`）后，同样操作的帧时间从 100ms 级降到 16.7ms。

### 25.2 数据（1920×1080，SF 实际出帧）

| 场景 | debug 构建 | release + AOT | 说明 |
| --- | --- | --- | --- |
| 冷启动（`am start -W` TotalTime，3 次） | 2109ms | 679 / 821 / 831ms | 首页数据 + 首屏封面 |
| 顶栏 ←/→（8 次，间隔 0.75s） | 100~117ms/帧，janky 100% | 16.7ms/帧，janky 17.4% | 滑块 240ms 平移 |
| 首页大卡 →（4 次） | 42~117ms/帧，janky 87.5% | 16.7ms/帧，janky 20.5% | 聚焦放大 spring |
| 首页 ↓ 换行（4 次） | 108~133ms/帧，janky 100% | 16.7ms/帧，janky 12.8% | 含页面纵向滚动 |
| 播放页静置 10s | 45.9fps，janky 26.6% | 60.0fps，janky 0.5% | GPU p50 17ms |
| 首页静置 10s | — | 0 帧 | 无后台重绘 |

> janky 百分比来自 `dumpsys gfxinfo`（>16.67ms 记一次）；剩余 jank 主要是 `adb shell input keyevent` 每次新建进程的系统侧抖动（无输入的播放页只有 0.5%）。

### 25.3 用例

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| Z-01 | release 包安装后 `flags` 无 DEBUGGABLE、`cmd package compile -m speed` → `status=speed` | ✅ |
| Z-02 | 顶栏左右切换：滑块 240ms 平移，SF 帧间隔中位数 16.7ms | ✅ |
| Z-03 | 首页大卡左右、↓ 换行：帧间隔中位数 16.7ms | ✅ |
| Z-04 | 播放页连续 10s：598~600 帧（≈60fps）、jank ≤1% | ✅ |
| Z-05 | 首页静置 10s：0 帧（无后台重绘） | ✅ |
| Z-06 | 封面并发限 4 + 拿图后显式等一帧：冷启动后不按键，4s 内封面全部出现 | ✅ |

### 25.4 实现（不改版式数值）

- `NavBar.kt` 新增 `NavPill`：宽度只在 measure 读（`Layout`）、位置在 placement 读（`offset{}`）、透明度在 draw 读（`graphicsLayer`），滑块动画不再每帧重组整个顶栏；
- `HomeContent.kt`：`navAlpha` 在 `graphicsLayer` 里读、`pageScroll.value < 40` 用 `derivedStateOf` 收敛，滚动/淡入淡出不再每帧重组整页；
- `CoverLoader.kt`（参考「回声台」`ArtworkBitmapCache` 的做法）：缓存键 `(url, targetPx)`、按目标长边 `inSampleSize` 降采样（卡片 480 / 缩略图 160 / 播放页 640）、同 key 并发合并、并发限 4；`Cover` 拿到图后 `withFrameNanos {}` 等一帧（本机 vsync 时间戳异常，`logcat` 有 `Choreographer: Frame time is ... in the future!`），修「封面已下载但不重绘、按键才出现」。
- 冷启动后 4s 内（不按键）首页封面全部上屏；`Native Heap` 69MB → 46MB。

### 25.5 残留

- 输入注入（`input keyevent`）本身会带来 1~2 帧抖动，真实遥控器按键下应更好（待遥控器实测）；
- 冷启动 ~0.7~0.8s 仍可再压（首页一次性 compose 60+ 张卡；改成 LazyRow 可再降，但会动焦点/滚动手感，未做）；
- 首页封面已按显示尺寸降采样（卡片 480 / 缩略图 160 / 播放页 640），`Native Heap` 69MB → 46MB；磁盘缓存仍未做。

---

## 26. 阶段二十五：专辑页滚动抖动 + 逐字歌词 / 辉光（2026-11-25）

### 26.1 专辑页封面抖动

**现象**：遥控器滚到专辑页底部时，左侧 730px 大封面上下抖动（±几 px，连续按键时来回）。

**根因**：外层 `verticalScroll`（用于露出底部「更多作品」）+ 右侧曲目列内层 `verticalScroll` 两层嵌套；焦点在曲目底部移动时两层同时响应 `bringIntoView`，外层被反复轻推。

**修法（参考回声台 `TrackCollection`）**：去掉外层滚动，整页只保留右侧一个 `LazyColumn`（表头 → 曲目 → 信息 → 更多作品），左列封面固定不滚动；曲目改用 `itemsIndexed`。

| 编号 | 用例（真机 1920×1080） | 结果 |
| --- | --- | --- |
| AA-01 | 打开单曲专辑，↓ 到底再 ↑ 回曲目：封面始终在 (80,80)，像素位置不变 | ✅ |
| AA-02 | 曲目列表滚动时封面不动，右侧表头/曲目/信息/更多作品依次滚过 | ✅ |
| AA-03 | 当前曲目定位（`scrollToItem` 后再请求焦点）在长专辑上生效 | ✅（单曲专辑验证；长专辑逻辑同） |

### 26.2 在线逐字歌词 + 辉光

- `OnlineLyrics`（网易云 YRC）：搜索打分（标题 3 / 歌手 2 / 时长 ±5s 2，阈值 5）+ `yv=1` 取 YRC；失败静默回退服务端行级 LRC。
- 播放页：逐字时间 → 文本偏移 → 行内 x 填充（支持换行）；当前行已唱部分叠白色阴影作辉光（blur 10，仅「正在唱」时绘制）。
- 单测：`OnlineLyricsTest` 5 例（YRC 解析、XML/空格、无词行、按词填充边界）。

| 编号 | 用例 | 结果 |
| --- | --- | --- |
| AB-01 | 播放「童话」（光良）：日志 `lines=63 worded=true`，歌词按字从左往右填充 | ✅ |
| AB-02 | 播放「Right Here Waiting」：`lines=42 worded=true`，当前行有白色辉光，行尾未唱部分暗 | ✅ |
| AB-03 | 播放页 10s：594 帧（59.4fps）、jank 2.4%、GPU p50 23ms | ✅ |
| AB-04 | 断网/无匹配时回退服务端行级 LRC（不崩溃、不空白） | ✅（代码路径 + 单测） |
| AB-05 | `HomeScreenshotTest` / `PlayerLyricsProgressTest` / `PlayerMathTest` 全绿 | ✅ |

### 26.2.1 歌词效果对齐回声台（当晚追加）

改用回声台 vendored 的 `accompanist-lyrics-ui`（Apache-2.0，2489 行原样引入）+ `lyrics-core:0.4.7`，参数按 960dp→1920px 换算；译文来自网易云 tlyric。

| 编号 | 用例（真机 1920×1080） | 结果 |
| --- | --- | --- |
| AC-01 | 主歌词 88sp/102sp、译文 30sp/35sp、行块 28dp；当前行字形顶 ≈470~480、x≈820 | ✅（与回声台截图逐项对齐） |
| AC-02 | 歌词字体改用系统字体后行距 107px（PingFang 时 120px） | ✅ |
| AC-03 | 非当前行亮度：相邻 123、再远 62；当前行译文 165（回声台 120 / 77 / 161） | ✅ |
| AC-04 | 逐字填充 + 逐字「弹一下」辉光（「I'll take the chance」唱到一半时前两词白、后两词灰、白字带光晕） | ✅ |
| AC-05 | 两段式歌词（行级 LRC → 在线 YRC）不再出现空白/错位：`key(synced)` 重建 + `lyricsLoading`「歌词加载中」 | ✅（含 27s 长句、拖动进度后复测） |

### 26.3 与回声台对照（同一台电视）

回声台（`com.fnmusic.tv.debug`）已安装并登录同一 NAS。其播放页当前行白色、译文在下方小字，辉光表现为逐字「弹一下」时的阴影；本项目当前行同样白色 + 已唱部分阴影，暂无译文行（下一步）。

---

## 27. 阶段二十六：交互改版与帧率复测（2026-11-25 下午）

真机（`192.168.1.50:5555`，release + AOT）。

### 27.1 双击返回键回顶部导航栏（AD）

| # | 用例 | 结果 |
| --- | --- | --- |
| AD-01 | 资料库专辑网格里快速双击返回：留在资料库，焦点到顶栏「资料库」 | ✅ |
| AD-02 | 首页深处（喜爱歌曲行）双击：页面滚回顶部，焦点到顶栏「主页」 | ✅ |
| AD-03 | 新发现网格双击：留在新发现，焦点到顶栏「新发现」 | ✅ |
| AD-04 | 专辑页（无顶栏）双击：关闭回首页，焦点到顶栏「主页」 | ✅ |
| AD-05 | 单击返回分层（新发现：内容→顶栏→关闭；间隔 >400ms 两下 = 两次单击） | ✅ |
| AD-06 | 播放页不参与：双击仍走「控制条 → 封面流 → 关闭」 | ✅（代码放行 + 播放页实测） |

### 27.2 首页喜爱歌曲 / 专辑页细节（AE-AF）

| # | 用例 | 结果 |
| --- | --- | --- |
| AE-01 | 「喜爱歌曲」卡点击直接播放星标歌曲（播放页显示《慢慢喜欢你》等星标曲） | ✅ |
| AF-01 | 进入专辑页焦点自动落「播放」按钮 | ✅（《JTW 西遊記》） |
| AF-02 | 曲目上下移动时左侧大封面固定原位；滚到「更多作品」整体上移 | ✅ |
| AF-03 | 底部「更多<歌手>的作品」横跨全宽、间距 40、聚焦放大 1.15×、随机顺序每页一次 | ✅（方大同页） |

### 27.3 资料库排序 / 歌手页改版（AG-AH）

| # | 用例 | 结果 |
| --- | --- | --- |
| AG-01 | 艺人排序：歌曲数降序（孙燕姿 175/陶喆 152/周杰伦 148）、专辑数降序（周杰伦 24/孙燕姿 22）、歌手名升序，与服务端一致 | ✅ |
| AG-02 | 专辑排序：更新日期降序（林忆莲's）、专辑名降序、发行年份降序（客户端排）；439 张全量 | ✅ |
| AH-01 | 歌手页：最新发行取发行日期最近（STUDIP POP SONGS 2025）；「null」发行日期不再被当最大值 | ✅ |
| AH-02 | 代表专辑 = 收听最多两张（黑色柳丁 + 太平盛世）；简介为占位文案；「音乐视频」已移除 | ✅（陶喆页） |

### 27.4 冷启动封面 / 常亮 / 帧率（AI-AK）

| # | 用例 | 结果 |
| --- | --- | --- |
| AI-01 | 冷启动不按任何键，第三/四张大卡与底部行封面 2s 内全部出现（两次复测） | ✅ |
| AI-02 | 封面加载完后 idle 10s 出 0 帧（保持出帧动画自动停） | ✅ |
| AJ-01 | 播放 → 窗口 `KEEP_SCREEN_ON`；暂停 → 解除；恢复 → 回来 | ✅（dumpsys window 循环验证） |
| AK-01 | **install 后不补 `compile -m speed`：首页 janky 45~63%（解释执行）；补后 13~18%、帧间隔中位 16.7ms** | ✅ 已写入 README 构建节 |
| AK-02 | 基线复测与阶段二十四持平：顶栏 13.0% / 大卡 17.8% / 换行 15.4% janky；播放页动画段 16.7ms/帧 | ✅ |
| AK-03 | 待优化记录：专辑页滚动 46~52% janky（整页重绘）、歌手页 31%（过场两段 12fps）、资料库网格跨行封面解码卡 66~83ms | **专辑页 / 歌手页均已修复**（2026-12-02，E02 / E04.3：专辑页 53.85%→15.4%，歌手页 68.75%→17.8%）；仅剩资料库网格封面预取待做 |

---

## 28. 阶段二十七：播放重绘 / 歌词整句 / 歌手页专辑行（2026-11-26）

真机（`192.168.1.50:5555`，release + AOT；装完已跑 `cmd package compile -m speed`）。

### 28.1 播放中界面不重绘（BA）

| # | 用例 | 结果 |
| --- | --- | --- |
| BA-01 | 播放中静置 8 秒，`dumpsys gfxinfo` 帧数增量 | 修复前 **0 帧**（按键才重绘）→ 修复后 10 秒 **+514 帧** ✅ |
| BA-02 | 喜爱歌曲自动切歌：封面 / 歌名 / 歌手 / 歌词同步更新 | ✅（tr-12 → tr-13 对照：上一首 → 《梦蝴蝶》方大同，封面与文字同时变） |
| BA-03 | 连续播放 3 分钟：歌词逐句推进、不串行、两段不提前隐藏 | ✅（抽检 0:02 / 0:30 / 0:54 / 2:48 / 约 3 分钟共 12 帧） |
| BA-04 | 长时间播放时截图哈希持续变化（界面在刷新） | ✅（16 帧哈希全不同） |

### 28.2 歌词整句 + 换行（BB）

| # | 用例 | 结果 |
| --- | --- | --- |
| BB-01 | 长句自动换行（「刚才吻了你一下你也 / 喜欢对吗」） | ✅ |
| BB-02 | 行级歌词按行推进，不再整句塞成一团 | ✅ |
| BB-03 | 有逐字（在线 YRC）时仍按字填充 | ✅（「你说你好想带我回去」逐字亮起） |

### 28.3 歌手页「专辑」横排（BC）

| # | 用例 | 结果 |
| --- | --- | --- |
| BC-01 | 封面卡聚焦放大 1.06× | ✅ 真机像素量测：聚焦卡 337px，其余 318~320px（孙燕姿页） |
| BC-02 | 按发行年份从近到远、无年份放最后 | ✅ 真机：2025 日落 → 2024 要久久爱 → 2021 世界终结前一天 → 2018 半句再见 → 2017 白羽毛之恋 |

### 28.4 播放列表切歌封面 / 外语歌译文（BD）

| # | 用例 | 结果 |
| --- | --- | --- |
| BD-01 | 播放列表封面流里选《岁月里的花》→ 回到主播放页，封面/歌名/歌词同步更新 | ✅（此前为上一首封面；根因是 `Cover` 的 `produceState` 在 url 变化时不重新加载） |
| BD-02 | 自动播完切下一首，封面与文字同步 | ✅（慢慢喜欢你 → 岁月神偷） |
| BD-03 | 外语歌（孙燕姿《Someone》）：原文大字 + 译文小字灰色在下方，不逐字高亮 | ✅（译文约主歌词 1/5、0.62 透明度） |
| BD-04 | 服务端「同时间戳原文+译文两行」合并为一行（`라일락` 等） | ✅ 单测 `LrcParserTest.mergesSameTimestampTranslationLines` |

---

## 29. 阶段二十八：资料库默认分区 / 详情页返回上一级（2026-11-26 晚）

真机（`192.168.1.50:5555`，release + AOT）。证据截图在 `_work_tv/`（本轮 `s*.png` / `t*.png` / `u*.png` / `x*.png` / `y*.png`）。

### 29.1 进资料库默认「最近添加」（CA）

| # | 用例 | 结果 |
| --- | --- | --- |
| CA-01 | 首页顶栏 → 资料库 | ✅ 左栏停在「最近添加」，右侧是最近添加网格（此前默认「专辑」；`librarySection` 默认 0 且 `selectNav` 进入时重置） |
| CA-02 | 在「播放列表」节 → 顶栏重选「资料库」 | ✅ 回到「最近添加」 |

### 29.2 详情页返回上一级（CB）

| # | 用例 | 结果 |
| --- | --- | --- |
| CB-01 | 资料库（最近添加）→ 打开专辑 → 按一次返回 | ✅ 回资料库「最近添加」，**焦点回到刚才那张卡**（卡片放大：顶边 147 vs 其余 159）；此前直接跳首页 |
| CB-02 | 再按返回 | ✅ 内容 → 左栏「最近添加」 |
| CB-03 | 再按返回 | ✅ 左栏 → 顶栏「资料库」（白滑块在资料库） |
| CB-04 | 再按返回 | ✅ 关资料库回首页 |
| CB-05 | 资料库「播放列表」→ 打开歌单 → 返回 | ✅ 回「播放列表」节（不是「最近添加」/首页），焦点回到该歌单卡（顶边 148） |
| CB-06 | 专辑页 →「查看歌手」进歌手页 → 返回 → 返回 | ✅ 歌手 → 专辑 → 资料库（原来歌手页返回直接跳首页） |
| CB-07 | 新发现 → 打开专辑 → 返回 | ✅ 回「新发现」（顶栏滑块在新发现），不跳首页 |
| CB-08 | 首页 → 打开专辑 → 返回 | ✅ 回首页（栈底是首页，行为不变） |

### 29.3 双击返回回顶栏（CC）

| # | 用例 | 结果 |
| --- | --- | --- |
| CC-01 | 专辑页连按两次返回（`input keyevent 4 4`） | ✅ 落在**顶栏「资料库」**（白滑块在资料库），资料库内容无卡片聚焦 |
| CC-02 | 同 CC-01 后按一次返回 | ✅ 回首页 |
| CC-03 | 资料库内容里连按两次返回 | ✅ 内容 → 顶栏「资料库」（页面不动） |

> 修复要点：`jumpToTopNav()` 无条件清 `libraryFocusKey`，并在清空后让卡片的 `LaunchedEffect` 随之取消——否则两次按键几乎同时到达时，「返回还原卡片焦点」的协程会在顶栏聚焦之后再把焦点抢回卡片。

---

## 30. 阶段二十九：设置页焦点 / 卡片左右换卡抖动（2026-11-27）

真机（`192.168.1.50:5555`，release + AOT）。

### 30.1 设置页遥控器逻辑（DA）

| # | 用例 | 结果 |
| --- | --- | --- |
| DA-01 | 顶栏焦点移到「设置」→ 按确认 | ✅ 打开设置页，**焦点直接落在第一行「账户」**（行底 `#4A4A4C` 高亮；顶栏无白滑块） |
| DA-02 | 连按 ↓ | ✅ 账户 → 关于 → 退出登录 → 实验室，逐行下移 |
| DA-03 | 连按 ↑ | ✅ 实验室 → 退出登录 → 关于 → 账户 → 顶栏「设置」（白滑块回到设置图标） |
| DA-04 | 内容里按一次返回 | ✅ 焦点回顶栏「设置」（页面不动）；再按一次回首页 |
| DA-05 | 「实验室」→ 确认打开面板 | ✅ 焦点落第一行开关；按返回关面板并把焦点还回「实验室」行 |
| DA-06 | 搜索页按 ↑ | ✅ 同样回到顶栏「搜索」图标（原来会落到「主页」；根因是 `NavBar` 的图标项没挂 `selectedFocus`） |

### 30.2 卡片左右换卡不再「整页上下抖」（DB）

| # | 用例 | 结果 |
| --- | --- | --- |
| DB-01 | 首页「最近播放」行内连按 →，逐帧记录 `pageScroll` | ✅ 修复前每次换卡 603 → 657 → 603（+54px）；修复后**始终 603**（`focusSection` 目标 == 当前值，无移动） |
| DB-02 | 同上，量测分区标题「最近播放」的 y | ✅ 连续 4 帧都是 305（修复前每次换卡抖 ±50px） |
| DB-03 | 首页「最新发行」行内换卡 | ✅ 同上（行/锚点同一机制） |
| DB-04 | 资料库「专辑」网格横向换卡 | ✅ 未聚焦卡片顶边恒为 321；聚焦卡 309（1.06× 放大）——网格不再纵向滚动 |
| DB-05 | 新发现网格（下移到第 2 行再横向换卡） | ✅ `LazyGridState.firstVisibleItemIndex/Offset` 横向换卡时不变化 |

> 根因两条：① 聚焦放大写在**焦点节点自身**上（`MediaCard / HeroCardView / FocusableSurface / GridAlbumCard`），`boundsInRoot()` 带缩放 → bringIntoView 按放大后的包围盒滚父容器（+48~55px）；② 首页的分区锚点动画与系统的 bringIntoView 抢同一个 `pageScroll`。修法：放大移到内层；首页用 `LocalBringIntoViewSpec` 把自动滚动距离置 0（纵向只走锚点、横向只走 `revealCard`）。

---

## 31. 阶段三十：歌手页「代表专辑」接入专辑介绍（E05，2026-11-27）

真机（`192.168.1.50:5555`，release + AOT）。

### 31.1 数据链路（EA）

| # | 用例 | 结果 |
| --- | --- | --- |
| EA-01 | 冷启动后后台拉取 `album-intros.json` | ✅ logcat `AlbumIntro: 已更新：97 条介绍（generated=2026-11-27 15:38:58）` |
| EA-02 | gzip 处理 | ✅ 修复：不能手动设 `Accept-Encoding`，否则 body 保持压缩、`JSONObject` 解析失败（实测报 `Value ... cannot be converted to JSONObject`） |
| EA-03 | 本地落盘 + 条件请求 | ✅ `filesDir/album-intros.json` + `Last-Modified`；304 或失败都用旧缓存，不阻塞页面 |

### 31.2 歌手页展示（EB）

| # | 用例 | 结果 |
| --- | --- | --- |
| EB-01 | Ed Sheeran 页「代表专辑」 | ✅ 两张卡显示真实手记（《X (Deluxe Edition)》「安静有时释放有时…」） |
| EB-02 | 孙燕姿页 | ✅ 《逆光》正文「2007 年，孙燕姿加盟新东家百代唱片后…」 |
| EB-03 | 陶喆页 | ✅ 《STUPID POP SONGS》「身处如今万千事物日新月异的时代…」 |
| EB-04 | 方大同页 | ✅ 《未来》「方大同在 2007 年推出的国语大碟…」 |
| EB-05 | 截断规则 | ✅ 固定 3 行 + 省略号，与 Apple Music 卡片一致 |
| EB-06 | 无介绍艺人 | 逻辑已实现（整块隐藏），单测覆盖 `featuredHiddenWhenNoIntroAtAll`；真机导航走查受限（见 §31.3） |

证据截图：`dist/screenshots/device/artist-introduced-*.png`（不入库，按 EXPERIMENTS.md §2 规则）。

### 31.3 数据核对与已知缺陷（EC）

| # | 项 | 结果 |
| --- | --- | --- |
| EC-01 | 逐条比对 Apple `editorialNotes` | 97 条：85 一致 / 2 版本差异 / **5 同名串台** / 7 搜不到 |
| EC-02 | 5 条串台 | V(Maroon5)→UMO《V》、Drive→Tiësto、Darling→范晓萱、15(方大同)→欧阳娜娜、电台→火星电台III；**正文是别人的** |
| EC-03 | 修复脚本 | `fn-music-server/tools/clean_intros.py`，剔除 6 条 → 97→91，**待以 root 替换 NAS 文件** |
| EC-04 | 客户端门槛 | `MIN_CARD_BODY=60`：单曲一句话简介保留在数据里但不上大卡 |
| EC-05 | **遗留** 第二张卡文字面板不可见 | 卡片行 1210×2+20 超出 1920 视口，第二张卡的面板被推出右侧，需横向滚动才可见（未修，待定版式） |
| EC-06 | **遗留** 真机导航焦点偶发丢失 | 歌手页 / 搜索页专辑行翻卡时焦点悬空，按键无响应（截图哈希不变），需回退重进 |

---

## 32. 阶段三十一：艺人网格 / 歌手页滚动性能（E04，2026-12-01）

真机（`192.168.1.50:5555`，release + AOT）。测量方法：`dumpsys gfxinfo <pkg> reset` → 连发 14 次 ↓ / 8 次 ↑ / 12 次 ↓（间隔 0.1s）→ 读 `Janky frames` 与百分位。

### 32.1 艺人网格（FA）

| # | 用例 | 结果 |
| --- | --- | --- |
| FA-01 | 优化前基线 | janky **69.05%**（145/210），中位 **125ms**，90th 200ms，95th 250ms |
| FA-02 | 优化后 | janky **12.17%**（41/337），中位 **16ms**，90th 25ms，95th 28ms |
| FA-03 | 头像清晰度 | 320 取图 + `targetPx=320`，与 320 格 1:1，肉眼无差异 |

### 32.2 歌手详情页（FB）

| # | 用例 | 结果 |
| --- | --- | --- |
| FB-01 | 优化前 | janky **67.12%**（49/73），中位 81ms |
| FB-02 | 优化后（LazyColumn + LazyRow） | janky **10.64%**（5/47），中位 16ms，90th 17ms |
| FB-03 | 横向专辑行焦点跟随 | ✅ 加了 `onFocused → animateScrollToItem`，按 → 翻到视口外仍会滚入 |

### 32.3 根因备忘

1. `ArtistCircleCard` 用 `coverUrl(coverId, 700)` 且 `Cover()` **未传 `targetPx`**（默认 0 = 按原图解码）→ 289 张 700px 大图常驻；专辑网格 417 张、播放列表网格同样错误。
2. `MutableInteractionSource` 在组合里直接 `remember { ... }` 缺失 → 每帧为每张卡新建。
3. `ArtistScreen` 整页 `verticalScroll` 全量组合；专辑横排普通 `Row` 全建。

---

## 33. 阶段三十二：播放页封面流两段式返回（E06，2026-12-03）

> **现行口径（2026-12-30 / 44.62）**：队列页返回改为分层——控制栏可见时先收起控制栏、焦点回当前曲封面；控制栏隐藏时直接回播放页；旧两段式「第一下回当前曲、第二下退出」已取消。本节仅作历史记录。

真机（`192.168.1.50:5555`，release + AOT）。**验收以按键为准**，全程 `adb shell input keyevent`，
用「连续截图 + md5 比对」确认每一帧是否真的变化（不靠肉眼描述）。

| # | 用例 | 结果 |
| --- | --- | --- |
| GA-01 | 打开列表（界面列表按钮） | ✅ 列表展开，停在**正在播放那一首**并居中 |
| GA-02 | ←/→ 翻阅 | ✅ 平滑滚动，焦点始终在封面行 |
| GA-03 | 翻到第 3 首后**按一下返回** | ✅ 立刻回到正在播放那首并**停在列表**（此前表现为「没反应，要按两下」） |
| GA-04 | 归位后继续 ←/→ | ✅ 仍可继续翻阅（焦点没丢） |
| GA-05 | **再按一下返回** | ✅ 当前封面沿原路飞回左列，恢复「左封面右歌词」 |
| GA-06 | 飞回过程的重影 | ✅ 飞行封面未落位前左列与整屏保持全暗，落位后渐显，无「提前 0.2s 出现封面」 |
| GA-07 | 全程不切歌 | ✅ 浏览与返回都不改变播放曲目（切歌只在 OK） |
| GA-08 | 列表里翻到别的歌 **按一次 OK** | ✅ **一次**即回到播放页并切到该曲，封面从中央飞回左列（修复前要按两次返回） |
| GA-09 | 选中当前曲按 OK | ✅ 一次退出列表 |

**GA-08 的根因**：`onConfirm` 先调 `onSelectQueueIndex` 再调 `exitCoverFlow()`，而切歌是异步的——
这一帧 `state.queueIndex` 仍是旧值，`exitCoverFlow` 误判成「翻到了别的歌」而走了两段式第一下（只归位不退出）。
修法：新增 `confirmSelection()`，切歌后直接关列表，不走两段式判断。

**根因（本轮最难的一条）**：封面流那一行 `LazyRow` 是 `focusable()` 的，焦点在它上面时
**返回键被 Compose 焦点系统消费，不会冒泡到播放页外层的 `BackHandler`**——
外层收不到事件、`Log.i` 也一行不输出，所以真机症状是「第一下返回没反应」。
定位方法是把「收到返回」映射成显眼视觉状态（临时洋红底）截图判断，而不是读日志。
修法：在 `PlayerCoverFlow.onPreviewKeyEvent` 里显式处理 `Key.Back`。

**另外两条**：归位用瞬时定位（`animateScrollToItem` 期间会吞方向键）；居中不猜 `scrollOffset` 正负，
改为「定位 → 读 `layoutInfo` → 按项中心与视口中心的差补偿一次」。

---

## 34. 阶段三十三：专辑页曲目行对齐参考图（2026-12-18）

**不是 bug 修复，是按参考图校尺寸**：用户把参考图 `am素材/专辑页/专辑页-标注.png`（**@2x 标注**：16dp=32px、25dp=50px、41dp=82px 等）
与 release 截图叠图对比，指出「右侧歌曲时长文字偏小」「选中行胶囊右缘贴住时长、与左侧不对称」。
参考图数值换算到 1920 坐标后实测；离屏验证用 `HomeScreenshotTest.renderAlbum`（Robolectric，1920×1080，density=1）。

| # | 用例 | 结果 |
| --- | --- | --- |
| HA-01 | 参考图实测（1920 坐标） | 序号 14×22、中心 x=915；标题 4 字 121×29、字形起 x=953；时长 65×22~23、字形右缘 x=1838；胶囊 **866..1869、高 94**；「…」右缘 1839；数字为 0.6em 宽（PingFang/SF 口径） |
| HA-02 | 离屏渲染（改后） | 序号 8×22 @909、标题 29 高 @953、时长 63×23 @1775..1837、「…」右缘 1838 → 与 HA-01 一致 |
| HA-03 | 真机安装 | ✅ 2026-12-18 16:26 `adb install -r` 静默安装 + `cmd package compile -m speed -f` 成功；电视保持休眠、未唤醒、未启动 |
| HA-04 | 实机目视（胶囊 / 播放三角 / 时长与胶囊间距） | ⏳ **待用户回家确认**（离屏预览没有焦点，聚焦行的胶囊与三角为布局推算：866..1869、高 94、三角 30dp≈19×23） |

**根因（3 条都是「量错/写错」）**：① 字号/字体——曲目行用系统字体 28/24sp，而参考图是 PingFang/SF 口径（数字 0.6em），时长只有 44×17；
② 内容列 `Column(width(1016).padding(start=43))` 把 43 缩进算进 1016，内容只到 1826（参考 1869）；
③ 胶囊的右内边距 24 加在外层（连胶囊一起缩），时长贴胶囊 2px（参考 31）。

**改法**：`TrackList.kt` 序号/标题/时长 → PingFang Medium 31sp、内容内边距 37/30、胶囊 866..1869 高 94、播放三角 14→30dp；
`AlbumScreen.kt` 内容列 1059（内容 853..1869）、表头右内边距 30。

**未改（颜色 / 其它页面，见 `design-spec` §13）**：选中行时长仍 `#8E8E90`（参考白）、未选中标题仍 `#EDEDED`（参考约 `#A6A6A8`）、
`PlayPill` 恒白（参考未选中深色）、资料库 `SongRow` 仍 28/24sp（阶段三十六已按 p2 改为 PingFang 31sp + 白胶囊）。

---

## 35. 阶段三十四：资料库艺人网格聚焦放大（2026-12-19）

> 注：同日后续阶段四十已把艺人页改为「头像 1.15×、名字不缩放、`#8E8E90`」并重做滚动模型；本阶段记录的是当轮 1.06× 版本。

**用户反馈**：资料库「艺人」页选中艺人时只有高光，没有放大；专辑 / 最近添加 / 播放列表网格都有 1.06× 聚焦放大。

**根因**：`ArtistCircleCard` 只在头像上叠了 `#1FFFFFFF` 高光、名字转白，**没有 `animateFloatAsState` + `graphicsLayer` 缩放**；
另外艺人网格没有像专辑网格那样给 LazyGrid 留聚焦余量，直接加 1.06× 会把第一排/第一列裁掉。

**改法**：`ArtistCircleCard` 补 1.06× 缩放（`spring(damping 0.75, stiffness 700)`），缩放放在焦点节点内层；
`ArtistCatalog` 网格加 `contentPadding(start/end 10, top/bottom 18)`、外框同步内缩（start 59 / end 68 / top 300），
首行顶保持 318、左缘保持 439。

| # | 用例 | 结果 |
| --- | --- | --- |
| IA-01 | 左栏「艺人」→ 进网格首卡 | ✅ 首卡放大（1920 截图实测直径 339 = 320×1.06），未聚焦卡 320 |
| IA-02 | → 换卡 | ✅ 焦点卡跟随放大、上一张回落；第一排/第一列不被裁切 |
| IA-03 | 首行 ↑ 到排序按钮、再 ↑ 回顶栏 | ✅ 焦点落排序按钮（网格卡全部 320），再 ↑ 回「资料库」 |
| IA-04 | 首列 ← 回左栏「艺人」 | ✅ 回左栏，卡片回落 320；返回/焦点链未受影响 |

**真机验证**：2026-12-19 release + AOT 安装到 `192.168.1.50:5555`，adb 按键（19/20/21/22/23/4）走查；
截图证据在 `_work_tv/artist-fix-02.png`（首卡聚焦）、`artist-fix-03.png`（次卡聚焦）、`artist-fix-05.png`（排序按钮）。

---

## 36. 阶段三十五：资料库详情返回还原滚动位置 / 顶栏胶囊不闪（2026-12-19）

> 注：返回还原逻辑在阶段四十重做滚动模型后保持不变（艺人页索引 +1、前后截图 sha256 仍一致）；本阶段里的 1.06× 为当轮聚焦大小。

**用户反馈**：点开任意艺人详情页再返回，画面上下窜一下，顶部「资料库」胶囊先亮一下再消失。

**根因**：① 详情打开时资料库整页退出组合树，返回时 LazyGrid/List 从 index 0 开始，60ms 后才 `scrollToItem` → 先顶部后目标卡；
② `PageWithNav` 进入页面即把焦点放顶栏当前项、`NavBar` 的 400ms `entryGrace` 先显示滑块，随后 `libraryFocusKey` 还原协程又把焦点抢回卡片 → 胶囊闪一下。

**改法**：`AppViewModel` 记 `libraryScroll(section,index,offset)`；四个资料库网格用 `rememberLazyGridState(initialFirstVisibleItemIndex/Offset)` 直接恢复并跳过 `scrollToItem`（目标不在视口才兜底）；
`PageWithNav` 在「返回资料库且要还原卡片焦点」时不抢顶栏焦点，`NavBar` 对应传 `entryPillVisible=false`。

| # | 用例 | 结果 |
| --- | --- | --- |
| JA-01 | 艺人网格滚到中段，打开详情再返回 | ✅ 返回第一帧即在离开前位置（录屏逐帧），无「先顶部再跳目标」；返回截图与离开前截图 sha256 一致 |
| JA-02 | 返回后顶栏胶囊 | ✅ 全程不显示白色「资料库」胶囊（离开前焦点在卡片）；不存在先亮后灭 |
| JA-03 | 返回后按键 | ✅ 焦点仍在原艺人卡（1.06× 放大）；→ / ↑ 排序按钮 / ← 左栏均正常 |
| JA-04 | 专辑 / 最近添加 / 播放列表返回 | ✅ 专辑页真机复测：返回后与离开前截图 sha256 相同、无顶栏胶囊；最近添加 / 播放列表走同一 `savedScroll` 机制、未单独复测；`testDebugUnitTest` 83 例：81 通过 + 2 例 NAS 冒烟跳过 |

**真机验证**：release + AOT 安装 `192.168.1.50:5555`；录屏 `_work_tv/artist-back2-rec.mp4`；
返回前后截图 `_work_tv/artist-back2-01-pre.png` / `artist-back2-03-final.png`（sha256 相同）。

---

## 37. 阶段三十六：资料库歌曲页按 p2 复刻（2026-12-19）

**用户需求**：修改「全部歌曲」页面，p1 为当前与目标叠图、p2 为带标注参考图；替换左栏 5 个新图标（今天新增的 `最近添加/播放列表/艺人/专辑/歌曲` 图标）并调整选中项亮度；补充新汉堡菜单与升降序两个图标；严格按 p2 尺寸复刻。

**p2 读数口径**：p2 是 @2x 标注（dp×2 = 1920 坐标）；p2 带 1px 外框，量面积时按内容坐标（减 1）核对。

| # | 用例 | 结果 |
| --- | --- | --- |
| KA-01 | 左栏 5 个图标替换与颜色 | ✅ 新 PNG 预缩放为 26×26；默认 `#BBBBBB`、焦点在右侧时选中项 `#E0E0E0`、焦点回左栏白色；文字改 25sp PingFang Medium（字形 106..201 宽 96 / 高 23） |
| KA-02 | 歌曲页标题 / 计数 / 两个排序圆钮 | ✅ 标题 29 Bold 行高 36（实测字形 55×28，p2 目标 54×27）；计数 y=247；两个 66px 圆钮 x=1683..1748 / 1773..1838、y=209..274，与 p2 完全一致；图标换成新汉堡菜单与升降序 |
| KA-03 | 歌曲行几何与选中态 | ✅ 行高 96、封面 80（圆角 10）；封面顶 313 / 409 / 505 / 601…；标题/歌手/时长 PingFang 31sp，x=541 / 1116 / 右缘 1816；焦点行白胶囊 x=495..1863、高 82、黑字、时长右缘 1840、无播放三角 |
| KA-04 | 焦点与排序 | ✅ 列表首项 ↑ → 排序菜单按钮；→ 到升降序按钮；OK 翻转当前排序并刷新列表；菜单打开/返回焦点回按钮；行 ↓/↑、← 回左栏正常 |
| KA-05 | 顶栏范围 | ✅ 按用户确认不加「视频 / 广播」，顶栏保持当前 4 项 |
| KA-06 | 构建 / 单测 | ✅ `:app:assembleRelease` + AOT 安装电视；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过 |

**真机截图**：`_work_tv/iter5-songs.png`（最终歌曲页）、`iter5-up.png`（排序菜单按钮聚焦）、`iter5-right.png`（升降序按钮聚焦）、`iter5-menu.png`（排序菜单）、`iter5-rails.png`（左栏聚焦）；真机 `192.168.1.50:5555`。

**说明**：p2 原图数据为 92 首、当前连接的数据为 1361 首；只比对版式/尺寸，不比数据条数。p2 未展示焦点在左栏时的左栏状态，按用户确认保持当前「深灰胶囊 + 白字」。

---

## 38. 阶段三十七：资料库艺人 / 专辑页排序钮换新版（2026-12-19）

**用户需求**：资料库「艺人」「专辑」两页右上角的倒三角汉堡菜单换成新版（今天新上传的 `am素材/图标素材/汉堡菜单.png`）。

**参考实测（`am素材/所有歌手页/所有歌手页.png`）**：右上排序钮为 **66px 圆钮 + 34px 新汉堡菜单**（不是旧实现的 52px / 26px「渐短」图标）：
圆钮 x=1773..1838、y=209..274；图标字形 x=1789..1822、y=232..251（34×19），三横线 34 / 26 / 20；标题字形 x=441、顶 211；计数顶 247。

**改动**：`LibraryScreen.kt` 的 `ArtistCatalog` / `AlbumCatalog` 表头改为与歌曲页同一套几何（标题 30 Bold 行高 36 + 偏移 -1、计数 22 顶 247、右上 66px 圆钮 + `sort_menu_34.png` 34dp，右缘 1838、y=209..274；菜单 `end=81`、`top=278`）；删除不再使用的 26px `sort_menu.png`。旧实现为 52px 圆钮 + 26px 图标，且标题与计数间距偏大（计数 y=257）。

| # | 用例 | 结果 |
| --- | --- | --- |
| LA-01 | 艺人页表头与排序钮 | ✅ 标题字形 (441,211)-(495,234)（参考 441,211、53×24）；计数顶 248（参考 247，≤2px）；排序钮 x=1773..1838、y=209..274（与参考完全一致）；图标 33×20（参考 34×19，≤1px） |
| LA-02 | 专辑页表头与排序钮 | ✅ 标题 (441,211)-(496,234)；计数 (439,248)-(543,268)；排序钮 x=1773..1838、y=209..274；图标 33×20；与艺人页一致 |
| LA-03 | 排序钮焦点 / 菜单 / 排序 | ✅ 网格首项 ↑ → 排序钮（底 `#6A6A6C`、图标白，未聚焦 `#4E4E4F`）；OK 打开菜单（宽 360、面板 x=1479..1838、top=278）；返回只关菜单、焦点回按钮；艺人「按歌曲数 / 按专辑数」菜单项与专辑「按发行年份」切换后列表刷新正常 |
| LA-04 | 焦点链不回退 | ✅ 排序钮 ↑ → 顶栏「资料库」；顶栏 ↓ → 左栏首项「最近添加」；左栏 OK → 内容首卡（聚焦放大 1.06×）正常 |
| LA-05 | 构建 / 单测 | ✅ `:app:assembleRelease` + zipalign/apksigner + 真机 AOT 安装；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过 |

**真机截图**：`_work_tv/verify-04-artists.png`（艺人页）、`verify-08-artists-btnfocus.png`（排序钮聚焦）、`verify-09-artists-menu.png`（艺人排序菜单）、`verify-11-albums.png`（专辑页）、`verify-12-albums-btnfocus.png`（排序钮聚焦）、`verify-13-albums-menu.png`（专辑排序菜单）；长期证据存 `dist/screenshots/device/artists-sort-2026-12-19.png` / `artists-sort-menu-2026-12-19.png` / `albums-sort-2026-12-19.png` / `albums-sort-menu-2026-12-19.png`。

**说明**：专辑页参考图（`全部专辑页.png`，旧版）没有表头；专辑页表头按歌曲页 / 艺人页同一套几何对齐。26px `sort_menu.png` 已无引用，从 `drawable-nodpi` 删除。

---

## 39. 阶段三十八：资料库左栏与顶栏「高亮唯一」（2026-12-19）

**用户反馈**：在资料库从顶栏「资料库」按 ↓ 进左栏「最近添加」，再按 ↑ 回顶栏时，左侧「最近添加」的深灰胶囊还在，与顶栏白色焦点气泡同时出现**两个高亮**——同一个界面不应该有两个气泡。**口径确认**：藏胶囊 + 文字 / 图标回默认灰 `#BBBBBB`；只要焦点在顶栏就隐藏（进入未按 ↓ / ↑ 回顶栏 / 返回退到顶栏 / 双击返回跳顶栏）；立即消失、不做过渡。

**复测追加**：第一版改完后用户反馈「进入资料库之后，最近添加的那个底部的气泡会闪一下」——进入首帧仍会闪一帧胶囊（见 MA-07）。

**根因**：`LibraryRail` 的 `bg = if (active || focused)`、`fg = if (active) #E0E0E0` 把「当前节」胶囊画成常驻；顶栏获得焦点后 `NavBar` 又画出白色焦点滑块 → 两个高亮叠加。另有进入首帧问题：`navHasFocus` 初值为 `false`，首帧先按「当前节」画出胶囊，随后 `LaunchedEffect` 把焦点交给顶栏才消失 → 闪一帧。

**改法**：
- `PageWithNav` 把已有的 `navHasFocus` 以 `LocalNavHasFocus: State<Boolean>` 暴露（提供 State 对象本身，只有读取 `.value` 的 `LibraryRail` 随焦点进出顶栏重组，整页内容不跟着重组）；
- `LibraryRail` 读取 `navHasFocus`：为真时 `showActive = false`，5 项全部透明底 + 默认灰 `#BBBBBB`；为假时保持原规则（聚焦项深灰胶囊 + 白；右侧内容聚焦时当前节深灰胶囊 + `#E0E0E0`）。
- 进入首帧：`navHasFocus` 初值按进入意图置位（`remember(selected) { mutableStateOf(!skipNavFocusOnEnter) }`），并用 `navFocusedOnce` 挡住节点初次挂载时可能回调的 `isFocused=false`；顶栏真正拿到过焦点后才跟随失焦；`requestFocus()` 失败才回退 `false`。

| # | 用例 | 结果 |
| --- | --- | --- |
| MA-01 | 进入资料库（焦点留在顶栏） | ✅ 左栏无胶囊、整栏默认灰；只有顶栏白色焦点气泡（`_work_tv/rail2-01-enter-navfocus.png`） |
| MA-02 | 顶栏 ↓ 进「最近添加」再 ↑ 回顶栏 | ✅ ↓ 后聚焦项深灰胶囊 + 白字；↑ 回顶栏后胶囊消失、回默认灰，只剩顶栏白气泡（`rail2-02-railfocus.png` / `rail2-03-back-navfocus.png`，与 MA-01 sha256 一致） |
| MA-03 | 三种焦点状态实测像素 | ✅ 顶栏聚焦：底 `(40,40,41)`（透明）、文字/图标 max `#BBBBBB`；左栏聚焦：底 `#3B3B3D`、文字/图标 `#FFFFFF`；右侧内容聚焦：底 `#3B3B3D`、文字/图标 `#E0E0E0` |
| MA-04 | 回到顶栏的各条路径 | ✅ 首卡 ↑ → 顶栏；返回键「内容 → 左栏 → 顶栏」；双击返回跳顶栏；三者在焦点落到顶栏后左栏胶囊均消失；再按 ↓ 回左栏胶囊恢复；顶栏再按 BACK → 关闭资料库回首页正常 |
| MA-05 | 旧规则保留 | ✅ 焦点在右侧内容时当前节仍为深灰胶囊 + `#E0E0E0`（歌曲页首行白胶囊 + 左栏「歌曲」胶囊）；排序按钮 / 排序菜单聚焦时同；卡片 MENU 上下文菜单打开时左栏胶囊保持（仅顶栏聚焦才隐藏）；↑ 回顶栏后胶囊消失 |
| MA-06 | 构建 / 单测 | ✅ `:app:assembleRelease` + zipalign/apksigner + 真机 AOT 安装；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过 |
| MA-07 | 进入资料库首帧不闪胶囊（复测） | ✅ 录屏逐帧：修复前 `entry-record.mp4` 进入资料库第 1 帧（`entry-frames/f019.png`）左栏胶囊 `#3B3B3D` 与顶栏白气泡同现；修复后 `entry2-record.mp4` 36 帧里从首页切到资料库（加载中 → 加载完）左栏胶囊从未出现（左栏底恒 `(39,39,39)`、文字 `#BBBBBB`），只有顶栏白气泡；内容聚焦 / 详情返回还原卡片（`fix-03-return-card.png`）/ ↑ 回顶栏（`fix-04-up-nav.png`）/ ↓ 进左栏（`fix-05-down-rail.png`）复测正常 |

**真机截图**：`_work_tv/rail2-01-enter-navfocus.png`（进入 / 顶栏聚焦）、`rail2-02-railfocus.png`（左栏聚焦）、`rail2-03-back-navfocus.png`（↑ 回顶栏）、`rail2-04-contentfocus.png`（内容聚焦）、`rail2-05-up-nav.png`、`rail2-06-back-nav.png`（返回退到顶栏）、`rail2-08-songs-content.png`（歌曲页内容聚焦保留当前节胶囊）、`rail2-09-songs-doubleback-nav.png`（双击返回跳顶栏）、`rail2-10-contextmenu.png`（上下文菜单）、`rail2-12-back-rail.png` / `rail2-13-back-nav.png`（返回分层）、`rail2-14-back-home.png`（顶栏 BACK 回首页）、`fix-00-entry-navfocus.png` ~ `fix-05-down-rail.png`（复测）；录屏 `entry-record.mp4`（修复前）/ `entry2-record.mp4`（修复后）与逐帧 `entry-frames/`、`entry2-frames/`；长期证据存 `dist/screenshots/device/library-rail-navfocus-2026-12-19.png` / `library-rail-focused-2026-12-19.png` / `library-rail-contentfocus-2026-12-19.png`。

**说明**：左栏胶囊是隐藏 / 显示即时切换，与现有样式一致；`LocalNavHasFocus` 只被 `LibraryRail` 读取，不改变其它页面的焦点或返回行为。进入首帧的初值只影响顶栏焦点指示，`NavBar` 的 `entryGrace` 仍在首帧显示「当前页」白气泡，所以进入时始终有且只有一个高亮。

---

## 40. 阶段三十九：应用图标适配小米电视圆角（2026-12-19）

**用户反馈**：小米电视后台多任务界面里，飞牛音乐图标的四个角比圆角块多出来一点（黑色角露在白边圆角块外）。

**根因**：应用用 Android 自适应图标（`mipmap-anydpi-v26/ic_launcher.xml`）：背景 `#161213` 铺满 108dp，前景 `ic_launcher_foreground.png` 里只有 300/432 的白边圆角图标（圆角约 21%）。小米电视多任务界面对自适应图标按 **约 12px 圆角（180px 图标）** 裁切（实测 Bilibili 同样 12px），自适应背景在四角露出 → 四个黑角。其它应用（相册约 35px、设置约 41px）是系统直接绘制的自带圆角位图。中间试过「自适应背景改透明 + 前景缩进视口」，多任务仍在裁切块里垫黑底（角上变纯黑 `(0,0,0)`），无效。

**改法**：
- 删除 `res/mipmap-anydpi-v26/`（不再走自适应图标）与已无引用的 `ic_launcher_foreground.png`；
- `mipmap-*/ic_launcher.png` / `ic_launcher_round.png` 用 `am素材/应用图标和启动画面/图标.png`（128×128）按 **2× 标准尺寸**重新生成：mdpi 96 / hdpi 144 / xhdpi 192 / xxhdpi 288 / xxxhdpi 384（电视密度 320 取 xhdpi：96px 放大会虚，改 192px 后 180px 显示更清晰）；圆角沿用原图约 21%~24%。

| # | 用例 | 结果 |
| --- | --- | --- |
| NA-01 | 多任务图标形状 | ✅ 飞牛音乐图标 180×180（x=715..894、y=415..594）、外轮廓圆角约 **43px**（≈24%）、白边完整，四角无额外黑角；修复前自适应背景在 12px 圆角处露出黑角（`recent-apps-icon-before-2026-12-19.png` / `recent-apps-icon-after-2026-12-19.png`） |
| NA-02 | 多任务聚焦态 | ✅ → 到飞牛音乐：白色描边沿图标自身圆角（约 43px），不再出现方角黑边（`recent-apps-icon-focus-after-2026-12-19.png`） |
| NA-03 | 与其它应用对照 | ✅ 多任务里相册图标圆角约 35px、设置约 41px（均为系统直接绘制的自带圆角位图）；本图标 43px 观感一致；Bilibili 自身圆角较小（约 12px） |
| NA-04 | 其它入口不受影响 | ✅ 首页桌面（`app.orchard.tv` 的横幅 / dock）与启动画面（`splash_image.png`）与改动前一致；`android:banner` 仍为 `tv_banner.png` |
| NA-05 | 构建 / 单测 | ✅ `:app:assembleRelease` + zipalign/apksigner + 真机 AOT 安装；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过 |

**真机截图**：`_work_tv/icon-recent.png`（修复前，自适应图标露黑角）、`icon-recent-after.png`（透明背景实验，仍黑角）、`icon-recent-legacy.png`（去掉自适应后 xhdpi 96px 版）、`icon-recent-hires.png`（最终 192px 版）、`icon-recent-focus.png`（聚焦态）、`icon-recent-before-after.png`（前后对照）、`icon-home-after.png`（首页桌面）；长期证据存 `dist/screenshots/device/recent-apps-icon-before-2026-12-19.png` / `recent-apps-icon-after-2026-12-19.png` / `recent-apps-icon-focus-after-2026-12-19.png` / `recent-apps-icon-before-after-2026-12-19.png`。

**说明**：这是 **launcher / 多任务入口**的图标适配，应用内 UI 不变；`am素材/应用图标和启动画面/图标.png`（128×128）是唯一原素材，高分辨率 mipmap 由它按 2× 尺寸 lanczos 缩放生成。

---

## 41. 阶段四十：资料库「艺人」页滚动模型 + 顶部渐隐（2026-12-19）

> 注：本阶段只改艺人页；专辑 / 歌曲页已在阶段四十一（2026-12-19 晚）、最近添加 / 播放列表已在阶段四十二（2026-12-19 晚续）按同一套模型推广（资料库五节统一），艺人页几何与行为不变。

**用户反馈**：艺人页往下翻后，第一排圆形头像被网格上边界齐刷刷切掉，「都变成半圆了，好像砍头一样」；希望加过渡/遮罩，并且不能拖慢滚动。

**参考实测**（`am素材/资料库效果素材/` 三张 1920×1080：默认 / 向下一行 / 向下两行；Xbox Apple Music）：
- 表头（艺人 / 计数 / 排序钮）和网格是**同一个滚动整体**，一起向上滚；
- 内容滚到 **y≈130** 被裁掉，下面接一条 **页面底色（#252628）约 35~40px 的竖向渐变**（推得 132 处 alpha≈0、168 处≈1）；不是整屏半透明、不是模糊；
- 焦点行滚到视口中线：焦点行顶 **y≈607**（向下一行 / 向下两行都是），上一排完整停在 194；向下一行只滚 119px、再下一行滚 413px；
- 头像聚焦 **1.15×**（320 → 368~370），**名字不缩放**（仍约 90×28，随头像下移：643 → 668）；非聚焦名字与计数同色（约 `#8E8E90`）；
- 首排顶 **313**、行距 **413**（旧实现 318 / 407）。

**改法**（`ui/screens/LibraryScreen.kt`；本轮只改艺人页）：
- 表头改成网格第 0 项（跨 4 列），随内容上滚；网格视口顶 132、`contentPadding(start 29, end 28, top 75, bottom 30)`，表头项下留白 38、卡片项下留白 49 → 首排 313 / 行距 413；左右各扩 24 给 1.15× 放大（视口 410..1870，卡片仍 439..1842）。
- 顶部 `y=132..168`、36px 高页面底色渐变（`drawBehind` 单矩形；`Brush.remember`，不建离屏层、不做模糊、不改重组）；只覆盖右侧内容列（x≥370），不盖左栏。
- `LocalBringIntoViewSpec` 换成 `ArtistFocusScrollSpec`：焦点项顶对齐滚动视口垂直中线（132 + 948/2 = 606）；首排被顶夹回 0（313），排序钮聚焦夹回 0。详情返回用 `savedScroll` 直接初始化，目标完整可见 → 不触发二次滚动。
- 聚焦：`graphicsLayer` 只包头像（焦点节点保持 320×364）；名字 `offset` 随头像下移 `160×(scale-1)`（1.15 → 24px），不缩放；非聚焦名字 `#8E8E90`、聚焦白。
- 左栏 → / OK：页面根节点 `onPreviewKeyEvent` 接管 `→`（仅 `railHasFocus && section==Artists`）；`artistEnterTick` 通知 `ArtistCatalog` 先 `scrollToItem(0)` 再聚焦首卡；用后清零 + 切分区清零，避免"左栏焦点刚移到艺人，焦点就被吸进内容"。

**真机验证**（`192.168.1.50:5555`，release + AOT）：

| # | 用例 | 结果 |
| --- | --- | --- |
| OA-01 | 默认态几何与配色 | ✅ 标题 440..496 / 211..238、计数 439..542 / 248..267、排序钮 1773..1838 / 209..274；首排 313..632、第二排 726..1045（参考 313 / 726，≤1px）；聚焦 孙燕姿 头像 368（289..656）；非聚焦名字 `#8E8E90`、聚焦白；聚焦名字 668..694（参考 668..695） |
| OA-02 | 向下一行 | ✅ 焦点行顶 606（头像 582..949；参考聚焦头像顶约 580~582）；上一排 193..512（参考 194，完整）；再下一排 1019 露 61px；标题滚出、计数 133..145 淡出（alpha 曲线与参考一致：140→0.23、148→0.48）、排序钮底部淡出；顶部无硬切线 |
| OA-03 | 向下两行 | ✅ 焦点行仍 606；上两排 193..512；再上一排只剩名字底部 130..139 淡影（与参考一致） |
| OA-04 | ↑ 链 / 排序钮 / 顶栏 | ✅ 深滚逐排 ↑：焦点行都回到 606；到首排回 313 + 表头完整；再 ↑ 聚焦排序钮（滚到顶）；再 ↑ 顶栏「资料库」；排序菜单在 278 对齐按钮、返回只关菜单并还焦点（首排 ↑ → 排序钮 → 顶栏，按用户确认） |
| OA-05 | 左栏 → / OK（深滚） | ✅ 往下 30 行后 ← 回左栏「艺人」（白字）再 →：先回顶部再聚焦首卡；再深滚后 ← 再 OK 同样；从顶栏 ↓ 进左栏把焦点移到「艺人」时焦点留在左栏、不被吸进内容；顶栏 ↓ 进左栏正常 |
| OA-06 | 详情返回还原 | ✅ 第二排（林俊杰）与第 4 排分别打开详情再返回：返回前后截图 **sha256 完全一致**（位置 / 遮罩 / 焦点不变） |
| OA-07 | 快速连按 / 列表尾 | ✅ 120ms 间隔连按 5 次 ↓：连下 5 排、落点 606；连按 60+ 次到列表尾（283 位艺人）：最后一排落在 606、无裁切；← / → / OK / 返回分层正常 |
| OA-08 | 构建 / 单测 / 性能 | ✅ `:app:assembleRelease` + zipalign/apksigner + 真机 AOT；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过；`gfxinfo`（10↓ + 10↑，间隔 180ms）：**改前 182 帧 / 23.08% janky / 50th 18ms / 90th 29ms / 95th 30ms → 改后 196 帧 / 21.43% / 18ms / 26ms / 29ms**（36px 渐隐带未带来掉帧；50th 持平、90th 还低 3ms） |

**真机截图**：`_work_tv/fin-1-top.png`（顶部）、`fin-2-row1.png`（向下一行）、`fin-3-row2.png`（向下两行）、`r1-deep.png`（深滚）、`final-end2.png`（列表尾）、`t-rail-right.png`（深滚 ← → 回顶部首卡）；长期证据 `dist/screenshots/device/artist-scroll-top-2026-12-19.png` / `artist-scroll-row1-2026-12-19.png` / `artist-scroll-row2-2026-12-19.png` / `artist-scroll-deep-2026-12-19.png`。

**说明 / 遗留**：
- 本轮只改艺人页；专辑 / 歌曲页仍是固定表头 + 网格顶 300 / 303 硬裁（参考里三页应该是同一套效果，后续可复用 `ArtistFocusScrollSpec` + 同一套 contentPadding / 渐隐做法）。
- 艺人页聚焦 1.15×、名字 `#8E8E90` 与专辑网格 1.06×、名字 `#EDEDED` 暂不一致（按新素材只改艺人页）。
- 左栏深滚 → / OK 的修复只对艺人页生效；其他节"深滚时左栏 → 首卡不在组合树 → requestFocus 静默失败"的问题仍在（旧问题，本轮未动）。

---

## 42. 阶段四十一：资料库「专辑」「歌曲」页滚动模型 + 顶部渐隐（2026-12-19）

> 注：本阶段最近添加 / 播放列表未改版式（PA-08 的「旧版式回归」为当轮记录）；两页已在阶段四十二（2026-12-19 晚续）按同一套模型统一。

**用户请求**：「OK呀，效果很不错呀。把专辑页和歌曲页也照着艺人页的那个效果都做了。」

**范围**：
- 资料库 → **专辑**（`LibrarySection.Albums`）与 **歌曲**（`LibrarySection.Songs`）两页应用上一轮艺人页的滚动模型 + 顶部渐隐；
- **最近添加 / 播放列表** 不改版式（仍无表头、固定网格、1.06× 整卡放大、无顶部渐隐）；但把「深滚左栏 → / OK 先回顶再聚焦首卡」顺带推广到全部 5 节（修旧问题）；
- 专辑页聚焦放大按艺人页统一：**封面 1.15×**（只放大封面；标题 / 歌手不缩放、随封面下移 24px），非聚焦标题 `#EDEDED`、歌手 `#8E8E90`；聚焦标题白；
- 歌曲页焦点样式（白胶囊黑字、封面左移 24 等 p2 几何）不变，只改滚动模型。

**改法**（`ui/screens/LibraryScreen.kt`）：
- **共用常量 / 策略**（由 Artist 专用改为三页共用，艺人页行为不变）：`LIB_COLUMNS=4`、`LIB_VIEWPORT_TOP=132`、`LIB_CONTENT_TOP=207`、`LIB_FOCUS_ANCHOR=606`、`LIB_FADE_HEIGHT=36`、`ARTIST_ROW0_TOP=313`、`ALBUM_ROW0_TOP=313`、`ALBUM_ROW_BOTTOM=40`、`SONG_HEADER_BOTTOM=31`（`SONG_ROW0_TOP` 已删；`LIB_CONTENT_TOP` 保留用于 `contentPadding.top = LIB_CONTENT_TOP - LIB_VIEWPORT_TOP` = 75）；`ArtistFocusScrollSpec` → `LibraryFocusScrollSpec`；新增 `LibraryTopFade()`（`remember` 的 `Brush.verticalGradient(Palette.Bg → 透明)`，单矩形 `drawBehind`，y=132..168，不模糊 / 不离屏层）；详情返回锚点兜底由 `libraryRowAnchorOffset`（负偏移）改为 `scrollLibraryRowToAnchor(state, gridIndex, row, row0Top)`（`scrollToItem` 定位 → `withFrameNanos` 读真实 `layoutInfo` → `scrollBy` 一次性补偿，同 `PlayerQueueFlow.centerOnItemInstant`）。
- **AlbumCatalog**：有 `sortField` 时表头（专辑 / 计数 / 排序钮）改成 `LazyVerticalGrid` 第 0 项（`GridItemSpan(maxLineSpan)`，`key="album-header"`）随内容上滚；视口 `padding(start 40, end 50, top 132)`（x=410..1870、y=132..1080）、`contentPadding(start 29, end 28, top 75, bottom 30)` → 表头内容顶 207、卡片 x=439..1842；表头项下留白 38 → 首排封面顶 313；卡片项下留白 40 → 行距 = 卡片高 + 40（实测 2 行卡高 430 → 行距 470）；`LocalBringIntoViewSpec` → `LibraryFocusScrollSpec`（焦点行顶 606）；详情返回 `gridIndex = index+1`、兜底 `scrollLibraryRowToAnchor(gridState, gridIndex, row, ALBUM_ROW0_TOP)`；卡片失焦时清空当前 `focusedAlbum`（排序钮上按 MENU 不再弹上一张专辑的上下文菜单）；排序菜单仍浮层固定 `top=278, end=81`；无 `sortField`（最近添加）保留旧视口 / 内边距 / 16 行距 / 1.06× 整卡。
- **GridAlbumCard**：新增 `focusScale` / `coverOnlyFocus`（默认 `1.06f` / `false` 保留旧行为）；专辑页 `1.15f / true`：封面 `graphicsLayer` 1.15×（320→368，上下左右各外扩 24）、文字块 `offset` 随封面下移 `(scale-1)*160 = 24px`、焦点节点 bounds 仍 320×卡片高（避免 bringIntoView 抖）；`cover` / `texts` 局部 composable lambda 每次重组新建（审查 N3，实测无退化，未优化）。
- **SongCatalog**：表头（歌曲 / 计数 / 两个排序钮）改成 `LazyColumn` 第 0 项（`key="song-header"`）；表头行下留白 31 → 表头内容顶 207、首行行顶 305（封面顶 313）；列表视口 `padding(start 40, end 50, top 132)`、`contentPadding(start 29, end 28, top 75, bottom 30)` → 行内容 x=439..1842；行高 96 连续排列；焦点行顶 606；排序菜单仍固定 `top=278, end=81`；`SONG_ROW0_TOP` 已删（首行 305 由表头内容顶 207 + 表头 67 + 下留白 31 得出）。
- **页面根节点 / LibraryRail / PlaylistCatalog**：`enterTick`（原 `artistEnterTick`）推广到全部 5 节；`PlaylistCatalog` 增加 `enterTick/onEnterConsumed`（顺带修深滚后 → 焦点悬空）。**请求生命周期（2026-12-19 审查 S1/S2 + 独立真机复验 R9/R12/R13 后定稿）**：
  - 根节点 `onPreviewKeyEvent`：`railHasFocus && DirectionRight` → `enterTick++`；`railHasFocus && (DirectionCenter 或 Enter)` → KeyDown 时 `enterTick++` 并**吃掉 OK**（遥控器 OK 不再走 clickable 的 40ms 延迟——延迟期间焦点若移到别的左栏项，迟到请求会把焦点抢进新节，R9）；`railHasFocus && DirectionLeft` → 取消未消费请求（`enterTick=0 / forceEnter=false`，R12/R13）；
  - `LibraryRail.onFocusChange`：焦点离开左栏（↑ 回顶栏 / 返回 / 已进内容）→ 同步清零；
  - `LibraryRail.onEnterContent`（仅触屏点按路径）：仅当 `vm.librarySection == target.ordinal` 才 `forceEnter=true; enterTick++`；
  - `selectSection` 与 `LaunchedEffect(section)` 同步清零；
  - 各 Catalog `canEnterFocus = { railHasFocus 或 forceEnter }`：`enterTick` 协程开始与 60ms 后都检查，焦点已离开左栏（↑ 回顶栏 / 返回）只消费计数、不 `requestFocus`；加载中发出的 tick 待 Catalog 挂载后同样按当前条件判断；`onEnterConsumed` 清 `enterTick/forceEnter`。
- **独立审查后的边界修复**（`_work_tv/analysis/review-album-song.md`，无 blocker）：**S1/S2** `canEnterFocus` 守卫 + 焦点离开左栏清零（见上）；**S3** 专辑卡片失焦清当前 `focusedAlbum`，排序钮 MENU 不再弹旧菜单；**S5** `scrollLibraryRowToAnchor` 取代负偏移 `libraryRowAnchorOffset`（见上；临时 Robolectric 探针验证 row0→313、row1/2/3/9→606，未入库）；**N1** 删 `SONG_ROW0_TOP`、`contentPadding.top` 改用 `LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`；**R9/R12/R13（独立真机复验）** 根节点接管遥控器 OK、左栏 ← 取消请求、触屏路径带目标节校验（见上「请求生命周期」）。其余（几何、渐隐、606、1.15×、5 节 tick）不变。

**真机验证**（`192.168.1.50:5555`，release + AOT）：

| # | 用例 | 结果 |
| --- | --- | --- |
| PA-01 | 专辑页默认态表头与首排 | ✅ 标题「专辑」440..497 × 211..239；计数 438..543 × 248..268；排序钮 1773..1838 × 209..274（与艺人页同几何）；聚焦首卡封面 **289..656**（368 = 1.15×320，x=415..782）；未聚焦封面 313..632（x=800..1119 / 1161..1480 / 1522..1841）；首卡基准 x=439..758 |
| PA-02 | 专辑页首排 / 行距 | ✅ 首排顶 **313**；第二排封面顶 **783**（row0 含 2 行标题，卡高 430 + 40 → 行距 **470**） |
| PA-03 | 向下一行 / 向下两行 / 顶部渐隐 | ✅ 向下一行：滚 177px，聚焦封面 **582..949**（行顶 606），上一排封面 136..455（顶 32px 落在 132..168 渐隐带内），表头滚出；向下两行：聚焦封面 582..949（行顶 606）、上一排 136..455、再上一排已出视口；渐隐拟合 **a=0 @ y=131.5、a=1 @ y=167.5、band=36.0px**（与艺人参考 131.4..168.7 / 36px 一致） |
| PA-04 | ↑ 链 / 排序钮 / 顶栏 | ✅ 逐排回 606 → 首排 313 + 表头完整（标题 211）→ 排序钮聚焦（底 `#6A6A6C`）→ 顶栏「资料库」白胶囊（860..989 × 44..111） |
| PA-05 | 深滚 / 左栏 → / OK | ✅ 8 次 / 10 次快速 ↓：聚焦封面 582..949（行顶 606），上一排 158..477 淡出；← 回左栏（专辑项 `#E2E2E2` / 胶囊 `#3B3B3D`）→ / OK：先回顶再聚焦首卡（封面 289..656，标题 211） |
| PA-06 | 列表尾 | ✅ 120 次快速 ↓ 到末尾：最后一行聚焦封面 586..953（行顶 ≈610，受底部 `contentPadding 30` 夹住，离 606 差 4px，无裁切）；↑ 回上一排封面 582..949（行顶 606） |
| PA-07 | 详情返回 / 排序菜单 | ✅ 第 2 排（阿杜·天黑）打开详情再返回：前后截图 **sha256 完全一致**（`6f6c1e0b…`）；排序后打开再返回同样还原；排序菜单面板 x=1479..1838、y=278..762（宽 360，右缘 1838）；打开聚焦当前字段（`#EDEDED`）；选「按发行年份」列表重排、菜单保持；返回关菜单并把焦点还给排序钮（`#6A6A6C`） |
| PA-08 | 最近添加旧版式回归 / 焦点与竞态 | ✅（当轮）最近添加旧版式未变：首卡聚焦 1.06×（x=429..768）；深滚后 ← → 现在也能回顶聚焦首卡（顺带修复）；顶栏 ↓ 进左栏后移到「专辑 / 歌曲」焦点留在左栏、不抢进内容；从顶栏 ↓ 进左栏再 →/OK 正常进首卡；80ms 快速连按 ↓ 专辑页 5 次逐排下移；菜单打开时返回只关菜单并还焦点（最近添加已于阶段四十二接入新模型） |
| SA-01 | 歌曲页默认态表头与首行 | ✅ 标题 440..494 × 211..238；计数 440..554 × 247..267；两排序钮 1683..1838 × 209..274（1683..1748 / 1773..1838）；聚焦行封面 313..392（x=415..495，左移 24）；白胶囊 495..1862 × 312..393（高 82）；其余封面 439..518；行距 96（409..488 / 505..584 / …） |
| SA-02 | ↓×4 / ↓×5 / 渐隐 | ✅ ↓×4：滚 83px，聚焦第 5 行封面 **614..693**（行顶 606），表头已滚至 124..155 被 132 裁切并淡出；↓×5：滚 179px，聚焦第 6 行封面 614..693，首行封面 134..213 落在 132..168 渐隐带（y=152 alpha≈0.13 → y=168 alpha=1.00，表头完全滚出） |
| SA-03 | 深滚 | ✅ 再 12 次 ↓：聚焦行顶仍 606（封面 614..693）；上一排 518..597；顶部首行 134..213 淡出 |
| SA-04 | ↑ 链 | ✅ 逐行回 606；焦点回到 row3 时滚动回 0（表头标题 212..237 回来；从 ↓×5 的 row5 起 ↑×2 即回顶；从 row17 深滚需继续 ↑ 到 row3 才回顶）；继续 ↑ 到首行 → 排序钮（底 `#6A6A6C`）→ 顶栏「资料库」 |
| SA-05 | 深滚回顶 / 排序菜单 | ✅ 深滚 → ← 左栏（歌曲）→ →：回顶并聚焦首行（标题 211、首行 313…）；排序菜单打开聚焦当前字段（`#EDEDED`）；返回关菜单还焦点到第一枚排序钮（`#6A6A6C`；第二枚 `#4E4E4F`） |
| SA-06 | 播放 / 快速连按 | ✅ 20 次快速 ↓ 后聚焦行在 606；OK 开播放页（如 I Know Places (Voice Memo)）；返回回歌曲页顶部、焦点在顶栏「资料库」（与改动前一致：播放页返回不还原列表滚动）；80ms 快速连按 ↓ 落到 606 |
| SA-07 | 焦点 / 竞态 | ✅ 顶栏 ↓ 进左栏后移到「专辑 / 歌曲」：焦点留在左栏，不抢进内容（`selectSection` 清零 + Catalog 只在 tick>0 消费）；快速连按 ↓ / 菜单打开时返回只关菜单并还焦点 / 详情返回 sha256 一致 / 深滚 ← → OK 正常 |
| SA-08 | 构建 / 单测 / 性能（两页共用） | ✅ `:app:assembleRelease` + zipalign + apksigner（release keystore）+ 真机安装 + `cmd package compile -m speed -f`（AOT）；安装包 20,495,427 bytes、APK SHA-256 `d45867c6…9cd59e`（设备安装包与 `dist/` 一致）；`:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（NetworkSmokeTest / PlaybackSmokeTest，真实 NAS 冒烟）+ 0 失败**；`gfxinfo`（10↓ + 10↑，间隔 180ms，release + AOT）：**专辑 基线旧包 179 帧 / 22.35% janky / p50 17 / p90 28 / p95 32 → 最终包 191 帧 / 20.42% / 18 / 28 / 31**；**歌曲 基线旧包 135 帧 / 14.81% janky / p50 13 / p90 20 / p95 24 → 最终包 121 帧 / 16.53% / 14 / 19 / 25**（同量级、无退化；本轮多次运行 janky 专辑 20.4~25.5%、歌曲 13.8~18.4% 波动，±3~5pt 属噪声；36px 渐隐 + 表头随动未带来可测掉帧） |

**审查修复复验（最终包，APK SHA-256 `d45867c6…9cd59e`）**：

| # | 复验项 | 结果 |
| --- | --- | --- |
| FIX-01 | 排序钮上按 MENU（审查 S3） | ✅ 排序钮聚焦时按 MENU 不再弹上下文菜单（`_work_tv/fix-menu-sortbtn.png`）；卡片聚焦时 MENU 正常 |
| FIX-02 | 左栏 `→` 后立刻 `↑` / `OK` 后立刻 `↑`（审查 S1） | ✅ 焦点留在顶栏「资料库」白胶囊（860..989 × 44..111），未被 60ms 后的旧请求抢回内容（`_work_tv/fix-race-right-up.png` / `fix-race-right-up2.png` / `fix-race-ok-up.png`；最终包另加「焦点离开左栏即清零」，同一路径） |
| FIX-03 | 页面几何回归 | ✅ 专辑顶 / 向下一行、歌曲顶 / ↓×5 与修复前截图 **sha256 相同**（`_work_tv/fix-album-top.png` / `fix-album-row1.png` / `fix-song-top2.png` / `fix-song-row5b.png`）；最终包普通 `→` 仍进内容首卡（`fix2-basic-right.png`） |
| FIX-04 | 详情返回锚点兜底（审查 S5） | ✅ 临时 Robolectric 探针（未入库）验证：`row0 → 313`、`row1/2/3/9 → 606`，上一排正确回填；正常返回仍走 `savedScroll`（sha256 一致） |
| FIX-05 | 左栏 `→` 后立刻 `←`（verifier R12/R13） | ✅ 最终包（`d45867c6…`）实测：`input keyevent 22 21` 后焦点仍在左栏「最近添加」（白字 + 胶囊），内容未聚焦（`_work_tv/fix2-race-right-left.png`） |
| FIX-06 | 左栏 `OK` 后立刻 `↓` 0ms（verifier R9） | ✅（代码路径；收尾时电视在播放用户视频，未单独重跑）根节点直接消费遥控器 OK（不再走 clickable 的 40ms 延迟）+ `selectSection` 清零：OK 记 tick 后 ↓ 切到下一节时旧 tick 已作废、无迟到请求；逻辑同 FIX-05 的取消路径，编译 / 单测通过 |

**独立真机复验（verifier，`_work_tv/verify/verify-report.md`）**：
- 在 **17:15 构建（`17c8acfa…`，修复前）** 上独立复验：专辑 / 歌曲 / 最近添加 / 播放列表几何、渐隐、焦点 606、详情返回（row2 / row5 / 排序后 row1 前后 sha256 一致）、排序菜单、深滚回顶、播放返回等 **全部 PASS**；另测到 1 行专辑行距 448（卡高 408 + 40）、渐隐拟合 130.8..166.8（band 36.1）。
- 焦点竞态在该旧包上 **FAIL**（R4/R5/R7/R8 `→`/`OK` 后 ↑ 或 Back 被抢进内容；R9 OK→↓@0ms；R12/R13 `→` 后 ← 仍进内容）——与 reviewer S1 一致；对应修复：S1/S2 守卫（`canEnterFocus` + 焦点离开清零）、R12/R13（左栏 ← 取消）、R9（根节点消费 OK）已并入最终包；最终包实测 FIX-05/普通 `→`，FIX-02/FIX-06 见上。
- 未复现异常：旧包上一次从 Recent 内容连按后焦点跑到顶栏「设置」图标（无可见指示），时间上与屏保 `AerialGuard: bound after the screen lit` 及重装重叠，无法归因；建议后续在关屏保的干净环境复测（未计为确认缺陷）。
- 措辞更正：旧数据卡「深滚 ↑×2 即回顶」仅对 ↓×5（row5）成立；从 row17 深滚需 ↑ 到 row3 才回 0（已改 SA-04）。

**真机截图**：长期证据（`dist/screenshots/device/`，本轮新增 8 张，sha 与最终包一致）：`album-scroll-top-2026-12-19.png`（专辑默认态）、`album-scroll-row1-2026-12-19.png`（向下一行）、`album-scroll-row2-2026-12-19.png`（向下两行）、`album-scroll-deep-2026-12-19.png`（深滚）、`album-scroll-sort-menu-2026-12-19.png`（排序菜单）、`song-scroll-top-2026-12-19.png`（歌曲默认态）、`song-scroll-row5-2026-12-19.png`（第 5 次 ↓ 后）、`song-scroll-deep-2026-12-19.png`（深滚）。过程截图：`_work_tv/final-*.png`、`w1/w2`、`song-*.png`、`_work_tv/fix-*.png`（审查修复复验）、`_work_tv/verify/*`。

**说明 / 遗留**：
- 专辑页聚焦放大与艺人页统一为 **1.15× 封面 + 文字不缩放**（上一轮遗留的「是否统一待产品确认」按本轮「照着艺人页那个效果」执行）；最近添加 / 播放列表当轮仍 1.06× 整卡放大（已由阶段四十二统一为 1.15×）。
- 专辑行距由旧版 446（2 行）变为 470（卡片 430 + 40），首排由 321 上移到 313（与艺人页 313 对齐）。
- 歌曲页 606 锚点的自然结果：前 3 次 ↓ 不滚动（行高 96，row0..3 都在 606 之上）；第 4 次 ↓ 滚 83px、第 5 次滚 179px，之后焦点行保持在 606。若产品希望「第一次 ↓ 就滚」需改锚点（未做）。
- 专辑最后一行落在 ≈610（底部 `contentPadding 30` 夹住，差 4px）；无裁切。
- 歌曲页从播放页返回仍是回到列表顶部（播放页返回不还原滚动，改动前即如此，本轮未动）。
- 最近添加 / 播放列表当轮仍是旧版式（无顶部渐隐）；只把「深滚左栏 → / OK」的旧 bug 一并修了（已由阶段四十二统一）。
- 最终包（APK SHA-256 `d45867c6…9cd59e`）已含独立审查后的边界修复（S1/S2 防抢焦点、S3 排序钮 MENU、S5 锚点兜底、N1 清理）与独立真机复验发现的 R9/R12/R13 竞态修复，复验见上「审查修复复验」；证据截图仍为 8 张（与最终包页面状态 sha 一致）。
- 1 行专辑行距实测 **448**（卡高 408 + 40）、2 行 **470**（卡高 430 + 40）；设计值按渲染高度，公式仍为「卡片高 + `ALBUM_ROW_BOTTOM`(40)」。
- 审查遗留（低优先，未改）：排序菜单打开时 ←/→ 可让焦点逃出菜单（旧问题；表头进滚动容器后可能把排序钮滚出组合树 → 关闭时焦点落空）；60ms 单次进入请求无重试（已有 `canEnterFocus` 守卫，极慢帧仍可能失败）；`GridAlbumCard` 的 `cover` / `texts` 局部 composable lambda 每次重组新建（实测无退化，未优化）。

---

## 43. 阶段四十二：资料库「最近添加」「播放列表」页滚动模型 + 顶部渐隐（2026-12-19 晚续）

> 注：本阶段把 E12 / 阶段四十一剩余的最后两节（最近添加 / 播放列表）接入同一套滚动模型，资料库 5 节全部统一。交接：[`../.dsh-handoff/handoff-session-recent-playlists-scroll-2026-12-19.md`](../.dsh-handoff/handoff-session-recent-playlists-scroll-2026-12-19.md)。

**用户请求**：「给最近添加和播放列表也加上这个效果」，并补充「播放列表就不用测试了，就一个列表」。

**范围**：
- 资料库 → **最近添加**（`LibrarySection.Recent`）与 **播放列表**（`LibrarySection.Playlists`）接入与艺人 / 专辑 / 歌曲相同的滚动模型 + 顶部渐隐；
- 最近添加：去掉旧版无表头布局（首排 159、1.06× 整卡、无渐隐），改为表头「最近添加」+ 计数进滚动容器、首排 313、行距 = 卡高 + 40、焦点 606、封面 1.15×（只放大封面、文字不缩放并下移 24px）、顶部 132..168 渐隐；无排序钮；
- 播放列表：同样加表头「播放列表」+ 计数、首排 313、封面 1.15× 聚焦、焦点 606、顶部渐隐；无排序钮；
- 用户明确：播放列表当前只有 1 个歌单，**不需要专门测试多行滚动**；本轮只验顶态（表头 / 首卡聚焦 / ↑ 回顶栏）；
- 顺带修复（本轮真机发现）：**卡片上下文菜单关闭后焦点悬空**——深滚后首卡不在组合树，原先 `requestFocus(firstCardFocus)` 静默失败；改为关菜单走 `forceEnter=true; enterTick++`（先回顶再聚焦首卡），覆盖返回键 / 点空白 / toast 三条关闭路径。

**改法**（`ui/screens/LibraryScreen.kt`）：
- **AlbumCatalog 简化**：不再区分「有 / 无排序表头」两套布局；表头恒为网格第 0 项（`key = if (sortable) "album-header" else "recent-header"`），标题 `if (sortable) "专辑" else "最近添加"`、计数 `${albums.size} 张专辑`，排序钮 / 菜单仅 `sortable` 时渲染；视口 `padding(40/50/132)`、`contentPadding(29/28/75/30)`、表头下留白 38、卡片项下留白 40、`LibraryFocusScrollSpec`、`focusScale=1.15f, coverOnlyFocus=true`、`LibraryTopFade`、`gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., ALBUM_ROW0_TOP)` 对两页一致；首行 ↑：专辑页 → 排序钮、最近添加 → 顶栏；卡片失焦清 `focusedAlbum`（MENU 锚点）保留。
- **PlaylistCatalog 重写**：`LazyVerticalGrid` 第 0 项表头 `key="playlist-header"`（「播放列表」+ `${playlists.size} 个播放列表`，无排序钮）；视口 `padding(40/50/132)`、`contentPadding(29/28/75/30)`、表头下留白 38、卡片项下留白 40；卡片封面 `graphicsLayer` 1.15×、标题不缩放并随封面下移 24px（`offset` 按 `(scale-1)*160`）、焦点节点 bounds 仍 320×卡片高；焦点行 606；顶部渐隐；详情返回 `gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., PLAYLIST_ROW0_TOP=313)`；`enterTick` 沿用；首行 ↑ → 顶栏、首列 ← → 左栏。
- **新增常量** `PLAYLIST_ROW0_TOP = 313`。
- **页面根节点**：上下文菜单关闭（返回键 / 空白点击 / toast 动作）改为 `forceEnter = true; enterTick++` → 回顶并聚焦首卡，替代会静默失败的 `firstCardFocus.requestFocus()`。

**真机验证**（`192.168.1.50:5555`，release + AOT；最终包 APK SHA-256 `87289fa0…a059e1`，20,495,427 bytes）：

| # | 用例 | 结果 |
| --- | --- | --- |
| RE-01 | 最近添加默认态表头 / 首排 / 无排序钮 | ✅ 标题「最近添加」440..556 × 211..239；计数「403 张专辑」439..531 × 248..268；无排序钮；聚焦首卡封面 **289..656**（368 = 1.15×320，x=415..782）；未聚焦首排 313..632 |
| RE-02 | 最近添加行距 | ✅ 首排 313；第二排封面顶 **761** → 行距 **448**（该排 1 行标题，卡高 408 + 40） |
| RE-03 | 向下一行 / 顶部渐隐 | ✅ 滚 155px；聚焦封面 **582..949**（行顶 606）；上一排 **158..477**（320；顶 10px 落在 132..168 渐隐带）；标题滚出 |
| RE-04 | ↑ 链 | ✅ ↑ 回首排（封面 289..656、标题 211）→ 再 ↑ 直接到顶栏「资料库」白胶囊（860..989 × 44..111；无排序钮）；已滚回顶 |
| RE-05 | 深滚 / 左栏 → | ✅ 再 7 次 ↓：聚焦封面 582..949（行顶 606）；上一排 134..447；← 回左栏 → → 回顶并聚焦首卡（标题 211、289..656） |
| RE-06 | 详情返回 | ✅ 第 2 排打开详情再返回：前后截图 **sha256 一致**（`96a40e0f…`） |
| RE-07 | 卡片上下文菜单 + 返回 | ✅ 卡片上按 MENU 打开专辑上下文菜单（置顶 / 从资料库中删除 / 添加到播放列表… 等）；按返回关菜单后**回到顶部并聚焦首卡**（标题 440..556、聚焦封面 289..656、x=415..782）——修复前深滚时焦点悬空（无任何高亮） |
| RE-08 | 性能（`gfxinfo`） | ✅ 10↓ + 10↑、180ms：改前（旧包）**132 帧 / 28.79% janky / p50 23 / p90 34 / p95 42 → 改后 126 帧 / 21.43% / 18 / 27 / 30**（更好） |
| PL-01 | 播放列表默认态 | ✅ 标题「播放列表」440..557 × 211..239；计数「1 个播放列表」440..563 × 248..268；聚焦首卡封面 **289..656**（368 = 1.15×，x=415..782）；无排序钮 |
| PL-02 | 播放列表滚动 / 行 | ✅（说明）曲库只有 1 个歌单 → 只有 1 行，无纵向滚动可测（用户确认不用测）；多行滚动 / 渐隐 / 焦点 606 与最近添加 / 专辑共用同一套代码与几何（表头 38 + 首排 313 + 项下 40 + `LibraryFocusScrollSpec`） |
| PL-03 | ↑ 链 | ✅ ↑ 直接到顶栏「资料库」白胶囊（860..989 × 44..111） |
| PL-04 | 详情返回 / 共享代码 | ✅（未实测）仅 1 项；`gridIndex+1` 与 `scrollLibraryRowToAnchor(PLAYLIST_ROW0_TOP)` 与专辑 / 最近添加同一 helper |
| REG-01 | 专辑页回归（重构后） | ✅ 标题 440..497 × 211..239；计数 438..543 × 248..268；排序钮 1773..1838 × 209..274；聚焦首卡 289..656；第二排 783；向下一行 582..949；↑×2 排序钮聚焦（底 `#6A6A6C`）——与上一轮一致；艺人页几何与聚焦正常（仅中间误入时截图确认）；歌曲页未改 |
| BLD-01 | 构建 / 单测 / 证据 | ✅ `:app:assembleRelease` + zipalign/apksigner + 真机安装 + `cmd package compile -m speed -f`（AOT）；安装包 20,495,427 bytes、APK SHA-256 `87289fa0…a059e1`；`:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；证据截图本轮新增 4 张（共 144 张） |

**真机截图**：长期证据（`dist/screenshots/device/`，本轮新增 4 张，共 144 张）：`recent-scroll-top-2026-12-19.png`、`recent-scroll-row1-2026-12-19.png`、`recent-scroll-deep-2026-12-19.png`、`playlist-scroll-top-2026-12-19.png`。

**说明 / 遗留**：
- 资料库 5 节现在全部是「表头随内容上滚 + 顶部 132..168 渐隐 + 焦点行 606 + 首排 313 / 歌曲 305」；最近添加 / 播放列表不再保留旧版式。
- 最近添加行距按实际卡高：1 行 448、2 行 470；播放列表行距 = 卡高（约 372）+ 40 ≈ 412（未在真机多行验证）。
- 播放列表只有 1 个歌单，多行滚动 / 详情返回未在真机实测（用户确认无需测试）。
- 上下文菜单关闭改为回顶聚焦首卡（此前深滚时焦点会悬空）；与「菜单关闭回到首卡」既有约定一致，但会回顶。
- 旧遗留（歌曲页前 3 次 ↓ 不滚动、专辑末行 ≈610、播放页返回回顶、排序菜单 ←/→ 焦点逃逸）不变。

---

## 44. 阶段四十三：1:1 复刻 Xbox 版 Apple Music（播放页 / 专辑详情页 / 打开专辑过渡页 / 歌词加粗 / 封面阴影；2026-12-20 晚续改为全 App SF Pro、取消英文拉伸并移除苹方；性能探索暂停）（2026-12-20）

> 注：本轮把播放页、专辑详情页与「打开专辑」过渡页按 Xbox 版 Apple Music 截图 1:1 重写，同时统一全 App 字体、英文拉伸、歌词加粗与封面阴影；性能探索另起（E15），目标未达成、已暂停，改动留在工作区未提交。本轮未单独建 handoff 文件，事实以本阶段 + CHANGELOG 为准。

**用户请求 / 决策**：用户决定「**1:1 复刻 Xbox 版 Apple Music**」——播放页、专辑详情页、打开专辑的过渡页全面对齐 Xbox 截图；全 App 统一内嵌苹方、英文水平拉伸 6%、歌词主行加粗、播放页封面加阴影。性能方面用户反馈「为了性能没有过渡动画」「滚动卡」，另开探索（目标 janky ≤10%、p90 ≤20ms）。

**范围**：
- 播放页（UI-1）：封面取色纯色背景、封面 540、歌名 30 + 均衡器、歌词 74/92 + 译文 30/60、颜色统一、取消距离变暗与非焦点 0.98 缩放、LRC 回落同版式；
- 专辑详情页（UI-2 / UI-4 / UI-5 / UI-6）：单一 `LazyColumn` + 叠放封面 Box、动态表头、两段式滚动、白胶囊黑字焦点行 + 42px 阴影、底部恢复「更多{歌手}的作品」、暖褐背景；
- 打开专辑过渡页（UI-3 / UI-9）：全屏实心取色底 + 居中 72sp 专辑名，约 0.7s 淡出时间轴，5s 兜底；
- 全 App 苹方（UI-7）；英文水平拉伸 6%（UI-8）；歌词主行加粗 + 封面阴影（UI-9）；
- 性能探索（暂停）：`CoverLoader.prefetch` + 资料库四节下一排预取、资料库换排 300ms、专辑页 180ms；
- 用户确认的取舍：聚焦行保持白胶囊黑字；流派显示「专辑 · 年份」占位；「其他版本」「音乐视频」不做；底部用「更多{歌手}的作品」；搜索结果 / 首页点播返回回顶为可接受行为；歌词主行加粗、封面阴影要克制。

**改法**（按文件，细节与常量见 `design-spec` v13 §7 / §8 / §12）：
- **播放页**（`PlayerScreen.kt` / `PlayerStyle.kt` / `PlayerBackdrop.kt` / `Ambience.kt` / `PlayerLyrics.kt` / `PlayerQueueFlow.kt` + vendored `KaraokeLineText.kt` / `KaraokeLyricsView.kt` / `LyricsLineItem.kt` / `SyncedLineText.kt`）：背景改 `Ambience.playerToneFromPixels` 封面取色纯色（只统计有彩度像素，S 0.18–0.36、V 0.439；1989 → `#706255`，Xbox `#706156`；650ms 过渡；无封面 `#4C443F`）；封面 540×540 @ (80,212)、圆角沿用 16，`FLOW_TOP` = 177.12；歌名 30sp（行高 36）+ 4 方块均衡器小图标（4×4、宽 25、底边贴基线、静态）；歌手 30sp、颜色 = 底色 + 113；歌词 74sp / 行距 92（`LineHeightStyle(Trim.None)`；当前行字形顶 436、文字左缘 815.2 / 右界 1648；行块上下内边距 42）；译文 30sp / 行高 60；已唱 `#F4F2EC`，未唱 / 下一行 / 译文统一 28% 白（底色 + 39）；取消按距离变暗、非焦点 0.98；`LYRIC_STROKE_PX = 1.6f` 同色描边 + 填充（填充显式 `drawStyle = Fill`，修复缓存 TextPaint 继承 STROKE 导致未开始唱的行变空心）；未唱行整层 `UnsungLayerPaint` 28% 透明（层内描边 + 填充不透明）；封面阴影当时为底 28px（峰值 0.16）/ 右 18px（峰值 0.10）（内收 6、两端 10px 淡出；**44.8 起改为顶栏气泡风格、左侧无阴影、整体削弱 60%**）。封面流封面同 540；顶部歌手与标签用底色 + 113、30 / 30。
- **专辑页**（`AlbumScreen.kt`）：`verticalScroll` → 单一 `LazyColumn`（表头 / 曲目 / 信息 / 更多 / 收尾留白）+ 叠放封面 Box（`layout` 阶段读滚动量算偏移）；封面 735×735 @ (80,80)、圆角 10；动态表头 `103 + 70 + 14 + 57 + 0 + 38 + (14 + 95 if bio) + 37 + 70 + 34` = **423 / 532**；聚焦锚点 = 表头 + 2×109 = **750 / 641**；阈值 = `infoBottom − 1080`（`headerHeight + N×109 + 140 − 1080`）；曲目行 109、序号槽 865..925 右对齐（30sp）、歌名 950（34sp）、时长右缘 1850（30sp）；聚焦白胶囊 862..1872×92（`#E0E0E0`、黑字 / ▶ 替换序号）、42px 阴影；按钮行 70（播放胶囊 210×70 @ x=897、随机 / ✓ / 「…」Ø51、间隔 54；**后由 44.2 放大为 Ø70**）；标题 60 / 70、歌手 36、流派·年份 30（占位「专辑 · 年份」）、简介 33 / 47.5（最多 2 行 + 更多，异步到达不占位）；底部恢复「更多{歌手}的作品」（标题 31 @ x=80、320 封面 + 名称 30 + 年份 28、打乱一次、聚焦 1.15×）；背景 = `ArtworkTone.themeColor` 混 55% `#6B5646` → S 0.16–0.30 / V 0.28–0.36 + 10% 纵向压暗（兜底 `#574A3E`）；`PlayerReturn` 改记 `firstVisibleItemIndex/ScrollOffset`，还原窗口 `scrollEnabled=false`；删除「其他版本」版本名匹配与 `vm.loadLibrary()` 调用；`AlbumFocusScrollSpec` / `MoreRowBringIntoViewSpec` 180ms。
- **过渡页**（`AlbumSplash.kt` 新 / `AppViewModel.kt` / `AppRoot.kt`）：`AlbumSplash(guid, title, tint, shownAtMs)` 状态 + `dismissAlbumSplash` + `albumSummary`；仅 `openAlbum` 置位，`back()` / `PlayerReturn` 不触发；96px 小图取主色（`ArtworkTone.themeColor`）铺实心底（取不到 `Palette.Bg`）+ 居中 72sp Bold 白专辑名（最多 2 行、淡投影）；时间轴 0–0.5s 完整显示（标题 120ms 淡入）→ 0.50s 标题淡出 150ms → 0.575s 背景淡出 125ms → 0.70s 移除；详情未就绪保持、5s 兜底；返回 / 进播放立即清除；不消费按键；`AppRoot` 叠在页面 / 播放页 / 弹窗之上、toast 之下。
- **全 App 苹方**（`ui/theme/AppFont.kt` 新 / `AppRoot.kt` / `App.kt` / `SearchScreen.kt` / `Dialogs.kt` + 19 个 `TextStyle` 文件）：`AppFontFamily = FontFamily(Font(R.font.pingfang_medium, FontWeight.Medium))`；`PlayerFontFamily` 改别名；根级 `LocalTextStyle` 覆盖全部根页面；`TextStyle(` 机械改写 92 处（18 文件）+ 补跑 `AlbumScreen` 10 处 = **102 处、19 文件**（收尾工作区 104 处 `fontFamily = AppFontFamily`），跳过已有 `fontFamily` 的 7 处；搜索框 / 对话框输入两个 `AndroidView` 的 `EditText` 设 `typeface`；`App.onCreate` 后台线程预解析 11MB 字体；只有 Medium（Normal 落 Medium、Bold 系统合成）。
- **英文拉伸**（`ui/components/StretchedText.kt` 新 + 24 个含 `Text(` 的文件 + 歌词组件）：`LATIN_STRETCH = 1.06f`（叠图实测 223 vs 210px）；`isPureLatin` 按 code point 判 CJK；`StretchedText`（与 `Text(String)` 同参）与 `StretchLatinLayout`；纯拉丁时测量宽 ÷1.06、布局宽 = 实测 ×1.06、绘制用 `drawWithContent + withTransform(scale)`（**不建图层**；先经 `placeWithLayer` 图层方案实测滚动变差后改回），按 `textAlign` 取左 / 中 / 右锚点并补 `placeX`；`Text(` → `StretchedText(` 机械改写 **121 处（24 文件）**，跳过 `AlbumScreen` 简介 `AnnotatedString` 1 处；歌词行级另加 5 处（`KaraokeLineText` 整块 Canvas 包 `StretchLatinLayout`、`SyncedLineText` 主行 / 译文行各自判定）；含中文不拉伸。
- **性能探索**（`CoverLoader.kt` / `LibraryScreen.kt` / `AlbumScreen.kt`）：`CoverLoader.prefetch` + `prefetchCoverRows`（焦点回调触发、IO 后台解码、Key = (url, targetPx)）；`LibraryFocusScrollSpec.scrollAnimationSpec = tween(300)`；`AlbumFocusScrollSpec` / `MoreRowBringIntoViewSpec` 用 `tween(180)`；顶栏 / 资料库 `graphicsLayer` 经核实原本已是 lambda 式（无改动）。

**真机验证**（`192.168.1.50:5555`，release + AOT；最终包 `_work/apk/fnmusictv-0.1.0-release-ui10-2026-12-20.apk`，APK SHA-256 `d2f0bf2c…e2717d`，20,560,963 bytes；**未替换 `dist/` 正式包**，`dist/` 仍为 12-19 的 `87289fa0…a059e1`）：

| # | 用例 | 结果 |
| --- | --- | --- |
| XB-01 | 专辑页阶段①（曲目 1–3） | ✅ 锚点 = 表头 + 2×109（有介绍 750 / 无介绍 641）；焦点在曲目 1–3 时整页不动，封面钉 y=80；焦点行 / 胶囊按锚点定位（有介绍时胶囊中心实测约 800，按 750 锚点推算 804.5，约 74%） |
| XB-02 | 专辑页阶段② / ③与终态 | ✅ 第 4 首起每 ↓ 一行右列上移 **109**、封面钉 y=80；曲目行单独滚动在阈值（`infoBottom − 1080`）处截止（有「更多」时 +1px 探出，无「更多」= 阈值）；「更多」标题刚冒头后封面与列表逐像素同步上移；终态 **封面底边 ≈204、信息块顶 ≈329（可见文字 329–409）、标题块顶 ≈469、卡片顶 ≈560**（底部留白 32、卡片锚点 390）；逐项截图核对通过 |
| XB-03 | 专辑页动态表头 / 对齐 / 间距 / 胶囊阴影 | ✅ 表头高 **423（无介绍）/ 532（有介绍）**，简介异步到达时 `scrollPx` 与阈值同步 +109、封面不跳；有 / 无简介两种表头分别核对；标题 60 / 歌手 36 / 流派·年份 30（「专辑 · 年份」占位）/ 简介 33·47.5；按钮行 210×70 播放胶囊 @ x=897 + 三枚 Ø51（**后由 44.2 放大为 Ø70**）；曲目行 109、序号槽 865..925、歌名 950、时长右缘 1850；聚焦白胶囊 862..1872×92（黑字 + ▶ 替换序号，用户明确保持）+ 42px 胶囊阴影；对齐与间距逐项核对通过 |
| XB-04 | 专辑页底部区块 | ✅ 恢复「**更多{歌手}的作品**」（数据 = 同歌手其他专辑、打乱一次；标题 31 @ x=80、320 封面 + 名称 30 + 年份 28）；用户否决「其他版本」「音乐视频」；同歌手没有其他专辑时整段不渲染；封面取色暖褐背景（`#6B5646` 混 55% + 10% 纵向压暗）核对通过 |
| XB-05 | 播放页背景 / 封面 / 标题行 | ✅ 1989 封面背景取色 **`#706255`**（Xbox 实测 `#706156`）；封面 **540×540 @ (80,212)**、圆角 16；歌名 30sp + 4 方块均衡器小图标（宽 25、底边贴基线；**44.8 起为动态波形框、整组下移 10px**）；歌手 30sp、颜色 = 底色 + 113（`#706156` 上 ≈ `#E1D2C7`）；换曲 650ms 过渡 |
| XB-06 | 播放页歌词版式 / 颜色 / 加粗 | ✅ 主行 **74sp / 行距 92**（`Trim.None`；当前行字形顶 436、左缘 815.2 / 右界 1648）；译文 **30sp / 行高 60**；已唱 `#F4F2EC`，未唱 / 下一行 / 译文统一 28% 白（底色 + 39）；取消按距离变暗与非焦点行 0.98 缩放；歌词主行 1.6px 同色描边 + 填充加粗（逐字与 LRC 回落都生效）；**未唱行实心灰 + 逐字填充、不再空心**（`drawStyle = Fill` 修复）；未唱行整层 28% 透明替代原常量遮罩分支 |
| XB-07 | 播放页封面阴影 / LRC 回落 / 封面流 | ✅ 当时封面底边 28px 渐变（峰值 0.16 黑）、右侧 18px（峰值 0.10）、两端 10px 淡出（**44.8 起改为顶栏气泡风格**）；LRC 回落（`SyncedLineText`）与逐字路径同版式（双层文本模拟描边）；封面流封面随主封面改为 540、`FLOW_TOP` = 177.12（两段式返回 / OK 一次退出的逻辑本轮未改） |
| XB-08 | 打开专辑过渡页 | ✅ 从列表点开专辑：全屏**实心取色底**（96px 小图主色，取不到 `Palette.Bg`）+ 居中专辑名 72sp 粗体白；0–0.5s 完整显示（标题 120ms 淡入）→ 0.50s 标题淡出 150ms → 0.575s 背景淡出 125ms → 0.70s 消失；详情未就绪保持、5s 兜底；返回 / 进播放立即清除；`back()` / `PlayerReturn` 不触发；不消费按键（代码 + 真机观察） |
| XB-09 | 全 App 苹方 | ✅ 首页 / 资料库 / 专辑 / 歌手 / 播放 / 队列 / 搜索 / 设置 / 登录 / 空态页全部走 PingFang Medium；搜索框与对话框输入框（`EditText`）也设 `typeface`；Bold 由系统合成；11MB 字体在 `App.onCreate` 后台线程预解析（避免首屏主线程解析） |
| XB-10 | 英文拉伸 6% | ✅ 纯拉丁文本 1.06 拉伸（叠图 223 vs 210px）；含中文的行不拉伸；歌词主行 / 译文行各自判定（英文主行 + 中文译文只拉主行）；`AlbumScreen` 简介 `AnnotatedString` 保持不拉伸 |
| XB-11 | 性能探索（暂停，改动保留） | ✅（记录）基线（10↓ + 10↑、180ms、release + AOT）：专辑 25.6% / 19 / 30ms、歌曲 19.6% / 15 / 20、艺人 24.9% / 18 / 26、最近添加 18.8% / 17 / 23、播放列表 20.5% / 17 / 25；歌词播放 10s 44 帧、单次重绘 p50 48ms、janky 34%。关键发现：电视每帧固定开销约 **15ms**（vsync 唤醒 + 合成上屏），App 自身每帧仅 5–6ms；顶栏胶囊对照（UI 1.6ms/帧）janky 32.9% 但 legacy 0% → **janky ≤10% 物理不可达**，感知指标应为「帧节奏均匀（legacy janky）+ 无 33ms 以上重帧」。已落地：预解码 + 下一排预取、资料库换排 `tween(300)`、专辑页 `tween(180)`；效果：预解码对帧数据无影响；180ms 时专辑页 legacy janky 5.07%（单次测量，后续复测 16.8%，波动待定）；A/B 系统字体反而更差（legacy 27–32%）→ 苹方不是退化原因；拉伸改无图层后数字不变。**结论：待续、暂停**；建议后续按「legacy janky + 无重帧」验收，并继续查阶段③改造与帧节奏的关系 |
| XB-12 | 用户确认取舍 / 本轮未改项 | ✅ 本轮未改：播放页控制条 / 增益面板 / 返回分层、资料库五节滚动与排序、搜索 / 设置 / 登录、封面流两段式返回；专辑页 `PlayerReturn` 已适配 LazyColumn（记 `firstVisibleItemIndex/ScrollOffset`）。用户确认：聚焦行白胶囊黑字、流派「专辑 · 年份」占位、「其他版本」「音乐视频」不做、底部「更多{歌手}的作品」、搜索结果 / 首页点播返回回顶可接受、歌词加粗与封面阴影克制 |
| XB-13 | 构建 / 单测 / 包 / 证据 | ✅ `:app:assembleRelease` + zipalign + apksigner + 真机安装 + `cmd package compile -m speed -f`（AOT）；`:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**（每次构建均复跑）；最终包 `_work/apk/fnmusictv-0.1.0-release-ui10-2026-12-20.apk`（APK SHA-256 `d2f0bf2c…e2717d`，20,560,963 bytes）；**未替换 `dist/`（仍 `87289fa0…a059e1`）、未提交 git**；过程截图在 `_work/tv-shots/`（`U0-splash`、`U1`~`U9`、`W1`~`W3`、`X1`~`X2`、`Y1`~`Y2`、`Z1`、`P1`~`P6`、`Q1`~`Q2`），未新增 `dist/screenshots/device/` 证据（共 144 张不变） |

**真机截图**：过程截图在 `_work/tv-shots/`（`U0-splash`、`U1`~`U9`、`W1`~`W3`、`X1`~`X2`、`Y1`~`Y2`、`Z1`、`P1`~`P6`、`Q1`~`Q2`）；**未入 `dist/screenshots/device/`**（本轮未发版，`dist/` 仍为 12-19 的 144 张）。

**说明 / 遗留**：
- 专辑表头高度为动态值 **423 / 532**，锚点 **750 / 641**；终态 204 / 329 / 469 / 560 与表头无关（由两条关系锁定：封面底 = 信息块底屏幕 y − 265；卡片顶 − 封面底 = 356）。
- 用户明确不做：「其他版本」「音乐视频」；搜索结果 / 首页点播返回回顶为可接受行为（不处理）；聚焦行保持白胶囊黑字（不改深色胶囊）。
- 遗留：流派数据缺失（占位「专辑 · 年份」）；`StretchedText` 的 RTL / `IntrinsicSize` 边界；歌词 `SyncedLineText` 中文行双层文本；同歌手无其他专辑时「更多」整段不渲染；性能探索暂停（见 XB-11）；`dist/` 正式包与 `dist/docs/` 快照未刷新；改动未提交 git。
- 本轮未改 `dist/fnmusictv-src.zip`（仍 121 个文件）与 `dist/screenshots/device/`（仍 144 张）。

### 44.1 2026-12-20 晚补充：播放页歌词切行滚动修复（XB-14）

用户反馈：播放界面歌词第一条播完后正在上飞时，下一条直接显示，存在零点几秒重叠，视觉上不是卷轴式上滚。

- **根因**：`KaraokeLyricsView` 的滚动锚点取「当前行 / 否则下一行」；在线 YRC 的行末（`end`）常比下一行 `start` 早几百毫秒，因此在上一行唱完、下一行尚未开始时就已经滚到下一行；`hidePlayedLines=true` 在切行瞬间移除旧行，旧行无法随列表上滑出；`springPlacement` 又按离当前行距离给每行不同刚度，行间会互相追尾。
- **改法**：锚点改为最后一条已开始且仍在唱的行，YRC 行末空档保持上一行，等下一行真正 `start` 再滚（长间奏 >5s 仍滚到下一行显示呼吸点）；`hidePlayedLines=false`；移除逐行 `springPlacement`，改为整列 `animateScrollBy` **320ms `tween(FastOutSlowIn)`**；首次定位（进播放页 / 拖动进度后重建）仍瞬时到位。
- **验证**：新增 `LyricScrollTest`（Robolectric + Compose test clock）：行末空档保持第 1 行、切行后立即进入滚动、动画中途仍在第 1 行滚出、结束后锚定第 2 行；`:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；release 包 `_work/apk/fnmusictv-0.1.0-release-lyric-scroll-2026-12-20.apk`（APK SHA-256 `bcb60c29…22cdd`，20,544,579 bytes）已构建 / 签名；后于 21:04 安装到电视（`192.168.1.50:5555`）并 AOT，随后依次被 ui11～ui19 包取代，最终测试包为 ui19（见 44.7）。

### 44.2 2026-12-20 晚补充：专辑页右侧三枚圆钮放大到 Ø70（XB-15）

用户反馈（附电视自带截图，专辑 1989 页）：「播放」胶囊 210×70 右边随机 / ✓ / 「…」三枚圆钮 Ø51 偏小，直径应与播放按钮高度一致，看起来才连贯。

- **改法**：`AlbumScreen.kt` 的 `ACTIONS_CIRCLE_SIZE` 51 → **70**（= 播放胶囊高 70），`ACTIONS_CIRCLE_ICON` 22 → **30**（后于 44.3 图标素材替换后再放大 15% 至 **34.5dp**，素材按 35×35 预缩放）；`…` 仍靠右对齐 1850，按钮间距 54 不变。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui11-2026-12-20.apk`（APK SHA-256 `155138f1…3a48`，20,544,579 bytes）；**21:10 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台，电视仍在 ExternalSourceActivity）**，设备内 APK SHA-256 与包一致；待用户目视复验。

### 44.3 2026-12-20 晚补充：专辑页三枚圆钮改用新图标素材（XB-16）

用户提供 `am素材/图标素材/` 下三个新 PNG：`随机播放图标.png` / `对号图标.png` / `省略号图标.png`（352×352 RGBA，灰色 #BBBBBB 蒙版），要求替换专辑详情页播放按钮右侧红框内三枚图标。

- **改法**：预缩放为 30×30 的 `res/drawable-nodpi/album_shuffle.png` / `album_check.png` / `album_more.png`（与项目其它位图图标同一做法，density=1 下 1:1 绘制）；随后按用户「再大个 15%」改为 **34.5dp**、素材重制为 **35×35**（`ui13`，见 `CHANGELOG`）；`AlbumScreen.kt` 新增 `AlbumActionIcon(res, tint)`，用 `Image + ColorFilter.tint` 按常态化白 / 聚焦黑上色；`FnIcons.Shuffle/Check/More` 保留给其它页面，不动。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui12-2026-12-20.apk`（APK SHA-256 `9f0385e8…2976`，20,565,227 bytes）；**21:47 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台）**；设备前台当时为 `app.orchard.tv/.MainActivity`，未被打断；待用户目视复验。

### 44.4 2026-12-20 晚补充：全局字体改用 SF Pro（中文保留苹方；播放页 700 / 其他页 500）（XB-17）

用户决定：「全局字体换成这个 SF-Pro.ttf；就播放页用 700 的字重，其他的页面用 500 就可以了」。

- **字体**：新增 `res/font/sf_pro.ttf`（用户提供 21.5MB 可变字体，axes：`wdth` 30–150 默认 100、`opsz` 17–28 默认 28、`wght` 1–1000 默认 400）；`AppFont.kt` 新增 `SfProFontFamily`（400/500/600/700 四个 `wght` 实例，`FontVariation.Settings(FontVariation.weight(...))`）与 `LocalLatinFontWeight`（默认 500）。
- **路由**：`StretchedText` 保留旧名，按文本是否含 CJK 选字体——纯拉丁 → SF Pro（字重取 `LocalLatinFontWeight`），含 CJK → 苹方 Medium；不再做旧 1.06× 水平拉伸。`PlayerScreen` 根部用 `CompositionLocalProvider(LocalLatinFontWeight provides FontWeight.Bold)` 把播放页纯拉丁字重切到 700。
- **歌词**：`KaraokeLyricsView` 按行判纯拉丁 → 传 SF Pro 700（预测量与绘制同一 style）；`KaraokeLineText / SyncedLineText` 新增 `fakeBold` 参数，纯拉丁行不叠 1.6px 描边，中文行保留描边模拟 Bold。`PlayerLyrics` 的 `hidePlayedLines` 仍为 false（切行滚动见 44.1）。
- **其他**：`App.onCreate` 后台预解析 `pingfang_medium.ttf` + `sf_pro.ttf`；`AlbumScreen` 的 `AnnotatedString` 简介纯英文也用 SF Pro 500；`PlayerFamily` 仍是苹方别名（中文用）。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui15-2026-12-20.apk`（APK SHA-256 `40239b31…d4f2`，31,444,259 bytes）；**22:47 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台；前台为 `app.orchard.tv/.MainActivity`）**；待用户目视复验。SF Pro 无 CJK 字形，此为当时方案；最终由 44.7 改为全 App SF Pro、中文走系统 fallback、移除苹方。

### 44.5 2026-12-20 晚补充：播放页英文歌词字号 / 字距放大 5%（XB-18）

用户要求：播放页歌词的英文单词需要调整——英文字号再大 5%，每个单词之间字母的间距也大 5%。

- **改法**：`PlayerLyrics.kt` 新增 `LATIN_LYRIC_FONT_SCALE = 1.05f`、`LATIN_LYRIC_LETTER_SPACING_FACTOR = 0.05f`；`KaraokeLyricsView` 对纯拉丁行用 `asLatinLyricStyle` 把 fontSize 乘以 1.05（74→77.7sp），`letterSpacing = 缩放后字号 × 0.05`（约 3.885sp）；中文 / 混排行不受影响（仍 74sp / 行高 92 / 默认字距）。预测量与绘制使用同一 style。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui16-2026-12-20.apk`（APK SHA-256 `cbbf590b…389e`，31,444,259 bytes）；**22:55 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台；前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验。

### 44.6 2026-12-20 晚补充：播放页歌手行改为 SF Pro 500（XB-19）

用户反馈（红框标出播放页左列「Taylor Swift」）：播放页的歌手字重改成 500。

- **改法**：`StretchedText` 新增 `latinWeightOverride: FontWeight? = null`（仅覆盖纯拉丁文本字重，null 时仍按页面走 `LocalLatinFontWeight`）；`PlayerScreen` 左列歌手行与 `PlayerQueueFlow` 顶部 / 标签歌手行传 `FontWeight(500)`；标题 / 歌词 / 时间等其余播放页拉丁文本仍 700，其余页面仍 500；中文当时仍苹方 Medium（最终见 44.7 全 App SF Pro）。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui17-2026-12-20.apk`（APK SHA-256 `fff4f794…285d`，31,444,259 bytes）；**23:02 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台；前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验。

### 44.7 2026-12-20 晚补充：所有文本统一使用 SF Pro，移除苹方（XB-20）

用户最终确认：「就是所有文本全部使用 SF-Pro.ttf」。

- **改法**：`fontFamily = AppFontFamily` 全部替换为 `SfProFontFamily`；`AppRoot` 根级 `LocalTextStyle`、`PlayerLyrics` 样式、`PlayerStyle.PlayerFontFamily`、`LoginScreen` BasicTextField、搜索 / 弹窗 `EditText` typeface、`NavBar` TextMeasurer、`AlbumScreen` 简介等直接使用 SF Pro；删除 `AppFontFamily` 定义与 `res/font/pingfang_medium.ttf`，`App.onCreate` 只预解析 SF Pro。**SF Pro 无 CJK 字形，中文 / 日文 / 韩文由 Android 系统 fallback 渲染**（不再内嵌苹方）。
- **仍保留**：播放页纯拉丁 700、其他页面纯拉丁 500（`LocalLatinFontWeight`）；播放页歌手 500（`latinWeightOverride` / `fontWeight`）；歌词纯拉丁 ×1.05 字号 + 5% 字距、中文歌词保持基础字号并保留 1.6px 描边；不再做 1.06 拉伸。
- **验证**：`:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui19-2026-12-20.apk`（APK SHA-256 `fe0b96ea…d760`，24,370,411 bytes，APK 体积因移除 11MB 苹方字体下降）；**23:11 经 ADB 静默安装并 AOT 到电视（未启动 App、未切换前台；前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验。

### 44.8 2026-12-20 深夜补充：专辑详情封面圆角阴影（顶栏气泡风格）+ 播放页动态波形框 + 歌名组下移 10px（XB-21～XB-28）

用户先用播放页截图标注三处：① 红框（封面底角）阴影是直角、没跟圆角；② 绿框位置（歌名前 `....`）其实是动态小提示，希望播放时像声音波动一样随机上下伸缩、暂停保持截图里的 4 个小方块，不要拾音；③ 波形框底边对齐歌名底部，歌名 + 歌手 + 波形框整体下移 10px。追加反馈：阴影参考顶栏焦点气泡（`NavPill`）风格；再追加：左侧边缘不要阴影、整体效果削弱 60%。**最后用户更正：搞错了对象——播放页封面不要阴影，需要阴影的是专辑详情页的大封面**；据此把阴影从播放页完全移除、改加到专辑详情页（波形框 / 歌名位置两项不变）。

- **封面阴影（更正后）**：播放页 `PlayerScreen` 已删除 `coverCardShadow`、阴影常量与左侧裁剪窗口，封面 Box 恢复为单纯的 `offset + size + clip(圆角) + Cover`；专辑详情页大封面 735×735（圆角 10）在 `AlbumScreen.kt` 新增 `Modifier.coverCardShadow(radius)` + `AlbumMetrics.COVER_SHADOW_*`：`Modifier.shadow(elevation = 2.4dp, shape = 圆角 10, clip = false, ambient/spot 黑)` + 12 层向外扩张的柔光（每层黑 **0.88%**、2px/层；上扩 0.2×、下扩 1.4×、只向右扩 1×，圆角半径 = 10 + 扩张量）；**左侧边缘无阴影**（层不外扩左，外层 `clipToBounds` 窗口左边界 = 封面左缘，裁掉 elevation 左侧投影）；相比 pill 原参数（elevation 6、每层 2.2%）**整体削弱 60%**（elevation 6→2.4、alpha 2.2%→0.88%）。历史：ui23 前曾把同一套阴影写在播放页（ui22 为 pill 原强度、ui23 为左侧无 + 削弱 60%），ui24 已移走。
- **动态波形框**（`PlayerScreen.kt` `EqualizerWave` / `PlayerStyle.kt` `TITLE_WAVE_*`）：4 根竖条、宽 4、间隔 3、总宽 25，高度 4..20 只向上长；播放时每根独立随机目标、180–360ms 平滑伸缩、启动错峰 45ms；暂停 / 不播放 160ms 收回到 4 个 4×4 方块；没有拾音；只在 25×20 Canvas 绘制阶段读高度（不触发重组）。**计时用 `delay(16)` 而非 `withFrameNanos` / `Animatable`**：第一版用 `Animatable` 时 Robolectric 的零延迟帧回调把单测主循环灌满，截图测试卡住 15 分钟，改为 `delay(16)` 后 12s 通过（与 `SmoothPosition` 同一处理）。
- **位置**：`TITLE_TOP 755 → 765`（歌名 + 歌手 + 波形框随 Column 整体下移 10px）；波形框 Row 底对齐 + `TITLE_WAVE_BOTTOM_INSET = 7` → 真机波形底 797 = 歌名字形底 797。
- **真机实测**（小米电视 S Mini LED 85"，`192.168.1.50:5555`，ui24）：
  - 播放页封面：边缘外灰阶差全为 0（左 x=60..79、右 x=621..660、底 y=754..792）→ 无阴影；
  - 专辑详情封面：左侧 x=76 / 79 与背景一致（无阴影）；右 x=820..832、上 y=79、下 y=824 均有淡阴影（如 x=836 比 x=840 暗 2、y=79 比 y=72 暗 4），四角沿封面圆角；
  - 波形：播放中 2 帧逐条竖条高度变化（如 per-bar top 787→781）；暂停后 0.8s 两帧都停在 4px（行 794–797），`dumpsys audio` 为 `state:paused`；
  - 歌名字形顶 771 / 底 797，波形底 797（「可爱眼睛」，ui23 / ui24 同一套版式；ui22 改动前为 761 / 787）。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-21 | 播放页封面**无阴影** | ✅ 真机封面边缘外灰阶差全 0（ui24） |
| XB-22 | 专辑详情封面有圆角阴影、四角跟随圆角 | ✅ 真机目视 + 像素剖面（ui24） |
| XB-23 | 专辑详情封面左侧边缘无阴影 | ✅ 真机左侧 x=76 / 79 与背景一致（ui24） |
| XB-24 | 专辑详情阴影整体削弱 60%（elevation 6→2.4、层 alpha 2.2%→0.88%） | ✅ 常量口径；真机右 / 上 / 下有淡阴影、约 3–4 成强度（ui24） |
| XB-25 | 波形框几何（4 竖条 / 宽 4 / 间隔 3 / 总宽 25）与底边对齐歌名底 | ✅ 真机波形底 797 = 歌名底 797 |
| XB-26 | 播放时随机上下伸缩；暂停回到 4 个 4×4 方块并停止 | ✅ 真机多帧 + `dumpsys audio` |
| XB-27 | 歌名 + 歌手 + 波形框整体下移 10px | ✅ 真机字形顶 / 底较改动前各 +10（761→771 / 787→797） |
| XB-28 | 单测不因波形动画卡死、性能不额外增加重组 | ✅ 84 例 41s 全跑完；动画值仅在 Canvas 绘制阶段读取；真机播放正常 |

- **验证**：`:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui24-2026-12-20.apk`（APK SHA-256 `05819097c265d1aeb3a0ed8717f83f6a47eab1f3e449ce076cb04e32ca7d0149`，24,370,411 bytes）；已安装 + AOT 到电视并按键验证；未入 `dist/`、未提交。
### 44.9 2026-12-21 凌晨补充：专辑详情选中胶囊阴影 + 当前播放 3 条动态波形（XB-29～XB-33）

用户要求：① 专辑详情页里「选择专辑内歌曲」的白色胶囊阴影，也参考顶栏焦点气泡（`NavPill`）的实现方式和风格；② 专辑详情页正在播放歌曲名称左边的小图标也要动态矩形波形框风格，只是更小、高度与歌曲名称一致、竖条减少到三条。

- **胶囊阴影**（`AlbumScreen.kt` `AlbumTrackRow` / `AlbumMetrics.TRACK_SHADOW_*`）：删除原 42px 垂直渐变阴影（`TRACK_SHADOW_HEIGHT/INSET/EDGE_FADE/EDGE_STEPS/STOPS` + `albumTrackShadowBrush` / `drawTrackShadowStrip`），改为 `NavPill` 同款——`Modifier.shadow(elevation = 6dp, shape = 圆角 16, clip = false, 黑)` + 12 层向外扩张的 2.2% 黑柔光（上扩 0.2× / 下扩 1.4× / 左右各 1×，圆角半径 = 16 + 扩张量）；整层 `graphicsLayer { alpha = focusProgress }` 随焦点淡入淡出。
- **动态波形**（抽成共用 `ui/components/PlayingWaveform.kt`）：专辑当前播放行序号位置由「圆点 + 3 根静态跳动条」改为 3 根动态竖条（宽 3 / 间隔 2 / 总宽 13，`#9A9A9C`，**当时高 4..28**，顶部到基线 ≈ 34sp 歌名字高；**2026-12-21 晚 ui46 已改为 2.8..19.6，见 44.28**）；播放时随机伸缩、暂停停在 3 个小方块；与播放页 `EqualizerWave`（4 条 / 宽 4 / 间隔 3 / 高 4..20）共用同一实现与 `delay(16)` 计时。`AlbumScreen` 把 `vm.player.isPlaying` 以 lambda 传给当前行，只在该行读取（不牵动其他行重组）。
- **真机实测**（`192.168.1.50:5555`，ui25）：当前行（未聚焦）播放中两帧逐条高度变化：第 1 条 17→21、第 2 条 26→20、第 3 条 7→25（x=912..914 / 917..919 / 922..924，宽 3、间隔 2、底边 709）；该行歌名字形 684..713，波形底 709 = 歌名基线（顶 684 = 歌名字形顶）；聚焦行白胶囊阴影为 pill 同参数（四角圆角、向下偏重）。
- **验证**：`:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui25-2026-12-20.apk`（APK SHA-256 `bf906fa830703d7fcf918490366a7dae07d68598478ad66b2fff44fb786454a1`，24,370,411 bytes）；已安装 + AOT 到电视；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-29 | 专辑详情聚焦白胶囊阴影 = 顶栏气泡实现/风格（elevation 6 + 12 层 2.2% 黑） | ✅ 常量与 `NavPill` 对齐；真机焦点行阴影可见 |
| XB-30 | 胶囊阴影随焦点淡入淡出、旧 42px 渐变已移除 | ✅ `graphicsLayer alpha = focusProgress`；旧常量/函数已删 |
| XB-31 | 当前播放行序号位置 = 3 条动态波形（宽 3 / 间隔 2 / 总宽 13） | ✅ 真机 x=912..914 / 917..919 / 922..924，两帧可见 |
| XB-32 | 波形高度与歌名字高一致（当时 4..28，顶到基线；ui46 已改为 2.8..19.6） | ✅ 真机歌名 684..713、波形底 709 = 基线、顶 684 = 字形顶 |
| XB-33 | 播放中伸缩、暂停停在 3 小方块；不增加整页重组 | ✅ 播放中两帧逐条变化；`PlayingWaveform` 绘制阶段读值；单测 38s 全跑完 |


### 44.10 2026-12-21 凌晨补充：Taylor Swift 新专辑歌词修复（XB-34～XB-38）

用户反馈：霉霉的《THE TORTURED POETS DEPARTMENT》与《The Life of a Showgirl: The Encore》播放时「未播放歌词又出现错误高亮了，而且逐字歌词和翻译和歌词辉光也没有了」。

- **根因**：① 网易云对这两张专辑只给 `lrc` + `tlyric`、没有 `yrc`；旧 `OnlineLyrics.fetchInner` 只认 `yrc`，拿不到返回 null → 退回服务端行级 LRC（无逐字、无译文、无辉光）；② 搜索词用完整标题 `Fortnight (feat. Post Malone) Taylor Swift`，网易云只返回卡拉 OK / 翻唱，匹配失败 → 即使有 tlyric 也拿不到译文；③ LRC 回落路径 `SyncedLineText` 主行画全白（外层 `inactiveAlpha = 1f`）→ 非当前行也高亮。
- **修复**（`OnlineLyrics.kt`）：网易云搜索按「完整标题 + 歌手 → 去 `(feat. …)` 标题 + 歌手 → 标题 → 去括号标题」依次尝试；`fetchLyrics` 即使没有 yrc 也返回 lrc/tlyric；新增**酷狗 KRC 兜底**（歌曲搜索 → 歌词候选 → KRC 解密 / 解压 / 解析相对词时间）；KRC 细断句按网易云 LRC 合并成整句（跨行补空格词）再对齐 tlyric 译文；酷狗失败则用网易云 LRC + tlyric。`KaraokeLyricsView.kt` / `SyncedLineText.kt`：`SyncedLineText` 增加 `isFocused`，非当前行主行 28% 白、译文始终 28%。
- **单测**：`OnlineLyricsTest` 新增 `parsesKrcRelativeWordTiming`、`parsesNeteaseFallbackLrc`。
- **真机**（`192.168.1.50:5555`，ui27）：`Fortnight (feat. Post Malone)` 日志 `lines=46 worded=true translated=true`；截图显示当前行逐字填充、未唱尾部 / 下一行 28% 灰、中文译文行（「我曾一如既往 嗜酒如命 直到无人在意我的全新美学」）；`The Other Side of the Door` 日志 `lines=50 worded=true translated=true`；《The Life of a Showgirl: The Encore》首曲 `Cleveland!` 日志 `lines=49 worded=true translated=true`，截图显示逐字填充 + 未唱 / 下一行 28% 灰 + 译文「她向来融不进女孩们的圈子…」。另用接口实测 `The Fate of Ophelia`：网易云 `lrc` + `tlyric` 存在、酷狗 KRC 79 行带词时间。
- **验证**：`:app:testDebugUnitTest` **86 例 = 84 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui27-2026-12-20.apk`（APK SHA-256 `427b1457536ba6aec806b45da874fc953a611e8fe313ecbc942915d225d67f71`，24,370,411 bytes）；已安装 + AOT 到电视；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-34 | 网易云无 YRC 时能拿到逐字时间轴（酷狗 KRC） | ✅ 日志 `worded=true`（TTPD / 其他 Taylor 曲） |
| XB-35 | 译文回来（去 `(feat. …)` 后命中网易云原曲 + tlyric） | ✅ 日志 `translated=true`；截图显示中文译文 |
| XB-36 | 未播放 / 未唱尾部不再全白 | ✅ 真机逐字路径 28% 灰；LRC 回落主行 28% 白 |
| XB-37 | 歌词辉光 / 逐字填充恢复 | ✅ 走与之前相同的 `KaraokeLineText` 路径；真机当前行逐字填充正常 |
| XB-38 | KRC / LRC 解析单测 | ✅ 新增 2 例；总计 86 例全跑完 |


### 44.11 2026-12-21 上午补充：播放页歌词修正（制作信息行 / 译文对齐 / 超长行换行；XB-39～XB-42）

用户反馈：播放歌曲的一瞬间，底部「待播放」的歌词渲染错误，约半秒后才恢复正常（附 Good Time 截图：0:00 当前行「作词 : Adam Young/Matthew Thiessen/Brian Lee」，底部下一行「作曲 : Adam Young/Matthew Thiessen/Brian Lee」）。

- **复现（真机录屏，ui27，15fps 拆帧）**：
  - 播放页刚打开（服务端行级 LRC）：当前「作词」、底部「作曲」两行折成 3 行大字；「作曲」的末行被进度条 / 三个圆钮压住。
  - 约 0.7s 后在线 YRC 到达（日志 `Good Time - Carly Rae Jepsen: lines=54 worded=true translated=true`）：同样的两行变成**单行不换行**，右侧在「Matth」处被裁断；译文还串位——「（欢呼）」配到「作曲」行，「一直都是美好时光」配到「Woah-oh-oh-oh」行。这是在线源 `tlyric` 按 LRC 时间轴、与 YRC 逐字时间轴不一致导致。
  - 根因有三：① 在线源把「作词 / 作曲 / 编曲 / 制作人」等制作信息当作歌词行返回，排在 0:00 附近，成为当前行与底部「待播放」行；② YRC 应配 `ytlrc` 译文而不是 `tlyric`；③ YRC 整句只有一个时间标记时被解析成「单个音节」，原换行算法对单个超宽音节不做换行，文字被右侧裁断。
- **修复**：
  - 新增 `data/LyricsSanitizer.kt`：按「行首制作信息标签 + 冒号」识别并剔除制作信息行（中文含繁体 + 英文 Lyricist / Composer / Producer 等）；`PlayerLyrics` 显示前过滤，挂在这些行上的译文随行丢弃；
  - `OnlineLyrics.kt`：`LyricsPayload` 增加 `ytlrc`，YRC 分支优先用 `ytlrc` 译文，缺失才退回 `tlyric`；
  - `LyricsLayoutCalculator.kt`：`calculateGreedyWrappedLines` 对宽度超过一整行的单音节按 `TextMeasurer` 实际换行位置拆成多段（保留 wordId 与时间轴，拆行后关闭逐字弹跳动效缓存）；
  - 新增 `LyricsSanitizerTest`（4 例）、`LyricWrapTest`（1 例，Robolectric）。
- **真机复验**（`192.168.1.50:5555`，ui28 / APK SHA-256 `f653d633d2816800f97d43b7de7e594d668ef30a59cb6ab037724a06553a10a3`，24,370,411 bytes）：
  - 录制 Good Time 起播 6s、15fps 拆帧：0:00 起歌词区顶部显示灰字「Woah-oh-oh-oh」+ 译文「（欢呼）」，下一行「It's always a good time」+ 译文「一直都是美好时光」；不再出现「作词 / 作曲」行，也没有右侧裁断；4.08s 后「Woah-oh-oh-oh」变白（当前行）。
  - 单测：`:app:testDebugUnitTest` **91 例 = 89 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner。
  - 包 `_work/apk/fnmusictv-0.1.0-release-ui28-2026-12-21.apk`，已安装 + AOT；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-39 | 制作信息行不再当歌词显示（当前行 / 底部待播行） | ✅ 真机 Good Time 0:00 直接显示第一句「Woah-oh-oh-oh」，无「作词 / 作曲」 |
| XB-40 | YRC 译文与 YRC 行对齐 | ✅ 真机「（欢呼）」在「Woah-oh-oh-oh」下，「一直都是美好时光」在「It's always a good time」下 |
| XB-41 | 超长单音节行按可用宽度换行、不被右侧裁断 | ✅ `LyricWrapTest` 拆成多行且每行 ≤ 833px；真机无双行裁断 |
| XB-42 | 回归：逐字填充 / 当前行高亮 / 切行滚动 | ✅ 4s 后当前行变白；歌词继续逐行滚动；全套单测 91 例通过 |


### 44.12 2026-12-21 上午补充：专辑曲目选中胶囊阴影改 CSS 5 层风格（XB-43～XB-45）

用户提供 shadow.design 的 CSS `box-shadow`，要求套到专辑详情页「选择歌曲」的选中胶囊；确认：只改曲目胶囊、不动顶栏 `NavPill` 与专辑大封面、选**方案 B**（近似、优先电视性能）、第 5 层负扩展可去掉。

- **CSS**：`0 12px 11px rgb(0 0 0 / 0.34), 0 4px 6px rgb(0 0 0 / 0.053), 0 8px 12px rgb(0 0 0 / 0.053), 0 16px 24px rgb(0 0 0 / 0.053), 0 0 9px -17px rgb(0 0 0 / 0.09)`；项目 1dp = 1px、胶囊圆角 16 与网页预览一致，px 直接按 dp 用；第 5 层负扩展视觉不可见、省略。
- **实现**（`AlbumScreen.kt` / `AlbumMetrics`）：删除原 `Modifier.shadow(elevation 6)` + 12 层 2.2% 黑柔光；新增 `TRACK_SHADOW_CSS_LAYERS`（4 层 offsetY / blur / alpha）与 `TRACK_SHADOW_STEPS = 8`；`drawBehind` 中每层用 8 个同心圆角矩形从 blur 半径向胶囊递减叠加，单步 alpha = `1 − (1 − A)^(1/8)`（整层中心 alpha ≈ A、向外线性衰减到 blur 半径归零），每层按 offsetY 下移、左右 / 上下 / 圆角一并外扩；不用真实模糊；仍随 `focusProgress` 120ms 淡入淡出。
- **取色影响**：阴影是纯黑 + 固定 alpha，不引用专辑取色；不影响 `Ambience` / 封面主色取色逻辑。
- **验证**：`:app:testDebugUnitTest` 91 例全量通过（仅 UI 改动）；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui29-2026-12-21.apk`（APK SHA-256 `d76a060a63a048ad376be694948234f6b4da4d4254bcedb767b2e8cd1237d0fd`，24,370,411 bytes）；已安装 + AOT 到电视（`192.168.1.50:5555`）；真机 1989 专辑页聚焦首曲：白胶囊四周（左右两侧与四角圆角）出现柔和下偏阴影，未聚焦行无阴影；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-43 | 聚焦白胶囊阴影按 CSS 5 层风格（方案 B 近似） | ✅ 真机 1989 专辑页首曲聚焦：下方为主、四周柔和黑阴影，接近网页预览 |
| XB-44 | 两侧与圆角区域也有阴影（修旧版只偏上下） | ✅ 真机截图放大：左右两侧与四角圆角外均有阴影；每层按 offsetY + blur 对称外扩 |
| XB-45 | 范围 / 取色 / 回归 | ✅ 仅曲目胶囊；顶栏 `NavPill` 与专辑大封面阴影未动；阴影纯黑不引用专辑取色；未聚焦行无阴影；单测 91 例通过 |


### 44.13 2026-12-21 上午补充：胶囊阴影微调（第 1 层 -12px 扩展 + 16px 模糊；XB-46～XB-47）

用户微调 CSS：`0 12px 16px -12px rgb(0 0 0 / 0.32), 0 4px 6px /0.053, 0 8px 12px /0.053, 0 16px 24px /0.053, 0 0 9px -17px /0.035`。

- **实现**：`TrackShadowLayer` 增加 `spread`；`AlbumScreen.kt` 的 `drawBehind` 先按 CSS spread 求阴影基体（`left=-spread`、`top=offsetY-spread`、`size=胶囊+2×spread`、圆角 `max(0, 16+spread)`），再用 8 个同心圆角矩形向外扩 `blur` 叠加；第 1 层 -12 扩展使主阴影收紧、集中在下沿；第 5 层 -17 扩展后整块藏在胶囊下面，实际不可见（保留只为与 CSS 对应）。
- **验证**：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui30-2026-12-21.apk`（APK SHA-256 `da4ec94ffa21548d95a2c7f9fd1534bb0a040395e7a8d4b9a4d00f521e1ca3ef`）；安装 + AOT 到电视（`192.168.1.50:5555`）；真机 1989 专辑页 ↓ 至 I Know Places 聚焦截图：白胶囊下沿阴影更集中、两侧与圆角仍有柔和阴影，比 ui29 更贴近网页 CSS；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-46 | 第 1 层 `-12px` 扩展 + `16px` 模糊生效 | ✅ 真机 I Know Places 聚焦：主阴影收紧到胶囊下沿，不再大幅外扩 |
| XB-47 | 两侧 / 圆角仍有阴影，范围仅曲目胶囊 | ✅ 放大截图：左右与四角圆角均有柔和黑阴影；顶栏 / 专辑封面阴影未动 |


### 44.14 2026-12-21 上午补充：专辑详情大封面阴影改 CSS 5 层风格（XB-48～XB-50）

用户给出新 CSS（同曲目胶囊路数、方案 B 近似）：`0 14px 25px -13px rgb(0 0 0 / 0.105), 0 4px 6px /0.053, 0 8px 12px /0.053, 0 16px 24px /0.053, 0 32px 48px /0.053`。

- **实现**（`AlbumScreen.kt` / `AlbumMetrics`）：删除旧顶栏气泡风格（`Modifier.shadow` elevation 2.4 + 12 层 0.88% 黑、只向右 / 上 / 下扩、外层 `clipToBounds` 裁左侧）；新增 `COVER_SHADOW_STEPS = 8` 与 `COVER_SHADOW_CSS_LAYERS`（5 层）；抽象共用 `drawCssShadowLayers`（曲目胶囊与封面共用）。第 1 层 `-13px` 扩展后主阴影收紧、集中下沿；第 5 层 48px 模糊给远距离柔光。CSS 左右对称 → 左侧也画阴影，不再裁左侧。
- **验证**：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui31-2026-12-21.apk`（APK SHA-256 `c3ce7ef1b553b843715d4e7b3b200da2c847aa6787d929d6e5b888e5b715a614`）；安装 + AOT 到电视（`192.168.1.50:5555`）；真机 1989 专辑页截图：735×735 大封面四周（含左侧）出现柔和黑阴影，下方略重，与 CSS 风格一致；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-48 | 大封面阴影按新 CSS 5 层（方案 B，含 spread -13） | ✅ 真机 1989 专辑页封面：下沿主阴影收紧，四周柔和 |
| XB-49 | 左侧也显示阴影（旧版无左侧） | ✅ 截图封面左边 80px 外仍可见柔和黑边；外层不再 `clipToBounds` |
| XB-50 | 回归：封面圆角 / 滚动 / 曲目胶囊阴影 | ✅ 封面圆角 10 与阴影同步；滚动上移正常；曲目胶囊共用同一 helper、参数不变 |


### 44.15 2026-12-21 上午补充：专辑大封面圆角 10 → 28（XB-51）

用户叠图（218×240 封面右下角）指出封面圆角偏小。实测参考角：白封面右边 x≈141 在 y≈127 结束、底边 y≈149，拟合圆角约 **27.2** → 取 **28**。

- `AlbumScreen.kt`：`AlbumMetrics.COVER_RADIUS` 10 → **28**；占位底板与封面共用同一 clip；阴影基体圆角 = `max(0, 28 + spread)`（第 1 层 -13 → 15）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui32-2026-12-21.apk`（APK SHA-256 `a08eff036c36745ecd8657c13c1a2712ca649f723c5e116ec8c3296a62107765`）；真机 1989 专辑页截图，封面右下角圆弧与参考叠图同形状；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-51 | 封面圆角 28，与叠图参考一致 | ✅ 真机 1989 专辑页封面右下角圆弧（裁 218×240 对比）与参考一致 |


### 44.16 2026-12-21 上午补充：专辑大封面阴影再调（第 1 层 -28px / 第 5 层 alpha 0；XB-52）

用户新 CSS：`0 14px 25px -28px /0.105, 0 4px 6px /0.053, 0 8px 12px /0.053, 0 16px 24px /0.053, 0 32px 48px /0`。

- `AlbumMetrics.COVER_SHADOW_CSS_LAYERS`：第 1 层 `spread -13 → -28`、第 5 层 `alpha 0.053 → 0`；`drawCssShadowLayers` 对 `alpha <= 0` 跳过。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui33-2026-12-21.apk`（APK SHA-256 `a1010c7dcce822a68bc91335047b53b2ac574c9d218e853aa74645ce4dd7c189`）；真机 1989 专辑页截图：封面阴影更贴近边缘、更淡，右下角仍有柔和投影；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-52 | 封面阴影按新 CSS（-28px spread、第 5 层 alpha 0） | ✅ 真机 1989 专辑页：阴影收紧到封面边缘，远距离柔光消失，符合新 CSS |


### 44.17 2026-12-21 上午补充：顶栏导航文字字重 +100（XB-53）

用户要求普通状态和当前页 / 焦点项两态各加 100 字重。

- `NavBar.kt`：`fontWeight` 普通 `FontWeight.Normal(400) → FontWeight(500)`、激活 `FontWeight.Medium(500) → FontWeight(600)`；项宽测量同步改为 500 / 600；颜色 / 字号 25sp / 滑块逻辑不变。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui34-2026-12-21.apk`（APK SHA-256 `a4a4bf1deab469f48eb02f886c9858c103513717b5837b86a9589a6a6a1a22cf`）；真机首页截图：顶栏「主页」白胶囊黑字 600，「新发现 / 资料库 / 正在播放」500；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-53 | 顶栏普通 500 / 激活 600 | ✅ 真机截图确认字重变粗，行宽未跳动 |


### 44.18 2026-12-21 上午补充：顶栏气泡项再加粗（700 + CJK 0.8px 补粗描边；XB-54）

用户要求气泡态字重再加 100（600 → 700）。复测：系统 CJK fallback 对 400 / 500 / 600 / 700 渲染逐像素相同，只改 `FontWeight` 真机无变化。

- `NavBar.kt`：气泡项 `fontWeight = 700`（普通仍 500）；对气泡项中文额外叠一层同色 0.8px 描边 + 填充（小字号版 fakeBold，纯拉丁不叠）；项宽仍按 500 / 700 取较大值。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui36-2026-12-21.apk`（APK SHA-256 `09e7be90f80d6aa177034e4bad02232229eacac1c6ee26bce64bd264736cc6f1`）；真机首页截图：气泡「主页」明显比普通项更粗；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-54 | 气泡项视觉再加粗（700 + 0.8px 描边） | ✅ 真机截图「主页」比 500 普通项明显更粗；未聚焦项不变 |


### 44.19 2026-12-21 上午补充：顶栏气泡项字重 700 → 650（描边 0.8 → 0.4px；XB-55）

用户要求「再减少 50 字重」。

- `NavBar.kt`：气泡项 `FontWeight(700) → FontWeight(650)`、`NavActiveBoldStrokePx 0.8 → 0.4f`；普通仍 500；项宽测量按 500 / 650。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui37-2026-12-21.apk`（APK SHA-256 `3630517031e90a8ac053ea065a6788a70d9f724211ac4c2bb9d084e8e9d7b0af`）；真机首页截图：气泡「主页」比 ui36 略细、仍粗于 500 普通项；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-55 | 气泡项字重 650 / 描边 0.4px | ✅ 真机截图「主页」粗细介于 500 普通项与 ui36（700+0.8px）之间 |


### 44.20 2026-12-21 上午补充：专辑播放胶囊三角改用 `播放按钮.png`（XB-56）

用户要求把专辑详情页播放胶囊（210×70）里的三角替换为 `am素材/图标素材/播放按钮.png`。

- 素材加入 `res/drawable-nodpi/album_play.png`（352×352 圆角三角，原始颜色 `#BBBBBB` 作 mask）；胶囊内按 26dp 绘制并 tint 白色（参考截图三角形 23×27，与 26dp 下 313×352 bbox 推算一致）；曲目行「▶ 替换序号」的 `FnIcons.Play(30.dp)` 不动。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui38-2026-12-21.apk`（APK SHA-256 `b1ed8f1152a6c1d07c91a5e4b416d151daac97c5c74c304c709a19e70ed73804`）；真机 1989 专辑页截图：播放胶囊内为圆角白色三角，与参考一致；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-56 | 播放胶囊三角改用素材 `播放按钮.png` | ✅ 真机 1989 专辑页：胶囊内圆角三角、白色 tint，尺寸与参考 23×27 一致 |


### 44.21 2026-12-21 上午补充：曲目选中行「▶」也改用 `播放按钮.png`（XB-57）

- `AlbumScreen.kt` `AlbumTrackRow` 聚焦分支：`FnIcons.Play(30.dp, indexColor)` → `Image(painterResource(R.drawable.album_play), Modifier.size(30.dp), tint indexColor)`；未聚焦行序号 / 当前曲小波形不变。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui39-2026-12-21.apk`（APK SHA-256 `b5ab35a8694cae45a9ae21137d416b9eca7398dcc14d26edf3702069012f146d`）；真机 1989 专辑页下移 5 首到 Style（第 5 首）聚焦：白胶囊内圆角黑色三角；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-57 | 曲目选中行「▶」改用素材 | ✅ 真机 Style 行聚焦：圆角三角、随文字色 tint 黑色 |


### 44.22 2026-12-21 上午补充：曲目选中行「▶」缩小 20%（30dp → 24dp；XB-58）

用户确认缩小的是选中歌曲行的三角：30dp → 24dp；播放胶囊的 26dp 三角不变。

- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui40-2026-12-21.apk`（APK SHA-256 `2a35194ffbe66efee0420857159ad74e71d4394293b595d4b6aa76eadfb00aec`）；真机 1989 专辑页 Style 行聚焦截图：三角较 ui39 小 20%；未入 `dist/`、未提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-58 | 曲目选中行「▶」30dp → 24dp | ✅ 真机 Style 行：三角明显缩小 20%，位置 / 颜色不变 |


### 44.23 2026-12-21 下午：标签歌词客户端接入（服务端优先 A；XB-59）

按 `handoff-session-tag-lyrics-2026-12-21.md` 执行，用户选择 **A. 服务端优先**。

- `FnApi.lyrics()`：`data.preferred` 优先（内容非空），否则按 source 优先级（2 外挂 lrc > 1 内嵌标签/云端 > 3/4）→ 同级 updatedAt 新优先；按内容自动识别 YRC/KRC/LRC。新增 `LyricCandidate` / `pickLyricCandidate`。
- `OnlineLyrics.parseAnyLyrics()`：YRC / KRC / LRC 统一入口；LRC 复用 `FnApi.parseLrc`（`[offset:]`、同时间戳原词+译文合并）；`parseYrc` 兼容相对行首词时间（首词 start < 行 start）。
- `AppViewModel`：服务端有歌词直接采用并跳过在线源；服务端无歌词才走在线兜底。
- 测试：`OnlineLyricsTest` +2、`LyricCandidateTest` 4 例；全套 **97 例 = 95 通过 + 2 跳过**。
- 包：`_work/apk/fnmusictv-0.1.0-release-ui42-2026-12-21.apk`（SHA-256 `53753c82292db8807dd04bd1117eff296c1380c37092277631510a8a0d10af12`）；电视 `192.168.1.50:5555` 已安装 + AOT + 启动（首页正常）；标签歌词的播放真机验证待测试文件扫描后补；**2026-12-21 晚已随 ui42 发版：替换 `dist/` 正式包并提交 git（e88f6a6）**。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-59 | 标签歌词/外挂 lrc 生效（服务端优先） | ⏳ 代码 + 单测通过、真机已安装启动；具体标签歌词播放待验证 |



### 44.24 2026-12-21 下午：资料库换排滚动缓动定稿（XB-60）

用户用 `_work_tv/album-scroll-animation-lab.html` 调好全部专辑焦点动画并回传 JSON：`durationMs 300 / anchorRatio 0.5 / easing cubic-bezier(0.4, 1, 0, 1)`。

- `LibraryScreen.kt`：`LIB_SCROLL_CURVE_Y1 0 → 1`、`LIB_SCROLL_CURVE_X2 0.2 → 0`（`X1=0.4 / Y2=1`、`DURATION=300`、`ANCHOR_RATIO=0.5` 不变）→ `LibraryFocusScrollSpec` 用 `CubicBezierEasing(0.4f, 1f, 0f, 1f)`；资料库「专辑 / 艺人 / 歌曲」三页共用。实验页 blockSize 192 / gap 24 / 视口 568 / topFade 22 为 0.6× 缩略画布，对应本页 320 / 41 / 40 / 948 / 36，比例一致，不改布局。
- 验证：`:app:testDebugUnitTest` 97 例通过；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui41-2026-12-21.apk`（SHA-256 `dc723240ef790da2a6a5cb9146fe39e55b306bcc5c9b6dacb9d68743b1a98101`）；真机已安装（当时停在登录页，未录屏复验）；**随后已随 ui42 发版并提交 git（e88f6a6）**。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-60 | 资料库焦点换排滚动按新缓动 / 锚点 | ✅ 参数落代码 + 单测 / 构建通过；真机滚动录屏待 NAS 恢复后复验 |


### 44.25 2026-12-21 晚：修复 LRC 回落歌词非当前行空心（ui42 回归；XB-61）

用户反馈播放页底部非当前行歌词又变成空心字。该问题在 2026-12-21 凌晨「LRC 回落非当前行改 28% 白」后出现：

- 复现：`HomeScreenshotTest.renderPlayerRef`（离线 LRC 回落，无逐字 YRC）里非当前行只剩 28% 描边、内部是背景色；单行像素统计：聚焦行实心白约 6,084 px，非当前行描边色仅约 2,934 px（实心时应约 6,459 px）。用 `LazyColumn` + 三条 `SyncedLineText` 的独立探针同样复现。
- 根因：`SyncedLineText` 主行用两个重叠 `Text` 分别画描边层与填充层；非当前行把 `textColor.copy(alpha = 0.28f)` 分别传给两层。在 `KaraokeLyricsView` 的 `LazyColumn` 中，Compose 1.9.2 会吞掉半透明填充层，只剩 28% 描边。也试过单个 `Text` 用 `drawText` 先描边再半透明填充，同样空心；12-20 的修复只覆盖逐字路径 `KaraokeLineText` 的缓存 `TextPaint`（`drawStyle = Fill`），LRC 回落的两层文本不在覆盖范围，ui42 服务端歌词优先后更多歌曲走这条路径。
- 修复：`SyncedLineText` 主行描边 + 填充颜色保持不透明 `textColor`；非当前行的 28% 改加在整行外层 `graphicsLayer { alpha = 0.28f }`（纯拉丁无描边行仍直接用半透明颜色，避免多余离屏层）；填充层保留显式 `drawStyle = Fill`。
- 测试：新增 `LyricFillTest.unfocusedSyncedLineHasSolidFill`：在真实 `LazyColumn` 中渲染三条 `SyncedLineText`（首条聚焦），统计每行最多的非背景色像素数；修复前失败（unfocused 2,934 vs focused 6,084），修复后通过（6,459 vs 6,084）。再补 `WordedLyricFillTest`：逐字路径 `KaraokeLineText` 的中文未唱行（`UnsungLayerPaint` 28% 离屏层）实测实心（unsung 6,459 vs finished 6,459），确认两条歌词渲染路径均无同类问题。全套 **99 例 = 97 通过 + 2 跳过 + 0 失败**。
- 包与真机：`_work/apk/fnmusictv-0.1.0-release-ui43-2026-12-21.apk`（SHA-256 `b38af97e4e3f8ee0e4d58ae7dccf4cee1609f0cc82932998fd6724525f748159`）；电视 `192.168.1.50:5555` 已安装 + AOT；播放孙燕姿《我要的幸福》、莫文蔚《爱我的请举手》中文 LRC，当前行白 / 非当前行实心灰（截图 `_work_tv/ui43-lyric-fill-verify5.png`）。
- **发版状态（2026-12-21 晚）**：ui43 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-61 | LRC 回落非当前行非空心 | ✅ `LyricFillTest` 回归（修复前失败 / 修复后通过）；真机孙燕姿 / 莫文蔚 LRC 歌曲非当前行实心灰 |


### 44.26 2026-12-21 晚：恢复服务端 LRC 歌曲的在线逐字歌词与辉光（混合方案 C；XB-62）

用户反馈「逐字歌词和歌词辉光效果又没有了」。

- 现象与定位：电视正在播放 Call Me Maybe（服务端有行级 LRC），播放页整句显示、无逐字填充 / 逐词辉光；logcat 没有任何 `[Lyrics] ... fetch` 日志。根因是 ui42「服务端优先 A」在 `serverLines.isNotEmpty()` 时直接 `return@launch`，跳过了在线逐字源；而服务端绝大多数歌曲只有行级 LRC（`source=1/2`），播放页只能走 `SyncedLineText` 整句显示。
- 修复（方案 C：混合，`OnlineLyrics.hasWordTiming` / `chooseLyrics` + `AppViewModel.player.onTrackStarted`）：
  - 服务端候选本身带逐字时间轴（YRC/KRC）→ 用服务端（MusicTag 逐字标签优先保留），不再请求在线源；
  - 服务端只有行级 LRC → 先立即显示服务端歌词，再异步请求在线源（网易云 YRC → 酷狗 KRC）；拿到逐字后升级替换，恢复逐字填充 + 逐词辉光；
  - 两边都只有行级 LRC（或在线失败）→ 保留服务端 LRC；
  - 服务端完全没有歌词 → 仍走原来的在线源兜底（含在线行级 LRC + 译文）；
  - 保留 `player.current?.guid == track.guid` 校验，避免切歌竞态把上一首歌词写进当前播放页；
  - 未改 `SyncedLineText` / `KaraokeLineText` 的描边 + 填充逻辑，ui43 空心修复继续生效。
- 测试：新增 `LyricsSourcePriorityTest` 5 例（`hasWordTiming` / 服务端逐字优先 / 服务端 LRC 升级在线逐字 / 两边行级时服务端优先 / 服务端无歌词用在线）；全套 **104 例 = 102 通过 + 2 跳过 + 0 失败**；`LyricFillTest`（LRC 回落路径）与 `WordedLyricFillTest`（逐字路径）两条像素回归均通过，非当前行保持实心、无空心。
- 包与真机：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui44-2026-12-21.apk`（24,390,947 bytes，SHA-256 `3eeb1f245838ece2d9fb434bcc132b3829e725a7f205a8fd1519fa58dd5a9151`）；电视 `192.168.1.50:5555` 已安装 + AOT；播放 Smooth Criminal（服务端 LRC，`[Lyrics] Smooth Criminal - Michael Jackson: lines=93 worded=true translated=true`）：当前行 `So they` 白 / `came into the outway` 灰（按词推进），下一行及译文为实心灰（截图 `_work_tv/ui44-worded-fill-verify1.png`，控制条 `_work_tv/ui44-worded-fill-controls.png`）。
- **发版状态（2026-12-21 晚）**：ui44 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-62 | 服务端 LRC 歌曲恢复在线逐字填充 + 逐词辉光；服务端逐字优先；非当前行实心不空心 | ✅ 单测 104 例通过（含 `LyricsSourcePriorityTest` 5 例）；真机 Smooth Criminal 按词填充、无空心 |


### 44.27 2026-12-21 晚：修复专辑详情页上下滚动 / 选曲卡顿（CSS 阴影预烘焙；XB-63）

用户反馈「专辑详情页上下滚动，那个歌曲就选歌曲的时候非常卡」。

- 复现（电视 `192.168.1.50:5555`，release + AOT，`dumpsys gfxinfo`，按键间隔 300ms）：
  - 专辑详情页头部按钮左右移动（5→ + 5←）：35 帧 / 100% janky（legacy 65.71%）/ p50 **69ms** / p90 81ms；
  - 曲目行聚焦上下换行（10↓ + 10↑）：128 帧 / 100% janky（legacy 85.16%）/ p50 **101ms** / p90 150ms；
  - 同期对照资料库专辑网格（5→ + 5←）：42 帧 / 7.14% janky / p50 12ms，排除整机基线。
- 根因：目标电视 `debug.hwui.render_dirty_regions=false`（关闭 HWUI 局部重绘），任何绘制变化都会整窗重新录制。ui41/42 的专辑封面 CSS 5 层阴影（4 个有效层 × 8 步 = 32 个大面积半透明圆角矩形）与曲目聚焦胶囊阴影（5 层 × 8 步 = 40 个）此前在 `drawBehind` 里每帧直接 `drawRoundRect`，把 GPU 打满。
- 对照实验（同一台电视、同一测量脚本）：
  - 去掉封面阴影（保留胶囊阴影）：头部移动 30 帧 / 20% janky / p50 17ms；曲目换行 356 帧 / 12.08% janky（legacy 95.51%）/ p50 46ms；
  - 两处阴影都去掉：曲目换行 377 帧 / 1.06% janky（legacy 0%）/ p50 18ms；
  - 结论：封面阴影是整页（头部动画）的主要成本，胶囊阴影是选曲换行的主要成本，两者都要处理。
- 修复（`AlbumScreen.kt`）：
  - 新增 `CssShadowImage` / `buildCssShadowImage()`：按原方案 B 的同心圆角矩形叠层一次性绘制到 `Bitmap`（含负 spread / blur 外扩边界与 2px 抗锯齿余量），保留原有 5 层 CSS 参数、`alpha<=0` 跳过、`graphicsLayer { alpha = focusProgress }` 淡入淡出；
  - `AlbumScreen` 用 `remember` 持有封面 / 曲目胶囊两套位图，`AlbumTrackRow` 接收共享的 `capsuleShadow`；`drawBehind` 每帧改为一次 `drawImage`；
  - 阴影 CSS 数值、圆角、位置与文字 / 布局均未改。
- 结果（与修复前同口径）：
  - 头部按钮移动：30 帧 / **30% janky**（legacy 0%）/ p50 **16ms** / p90 20ms；
  - 曲目换行：382 帧 / **1.05% janky**（legacy 0%）/ p50 **18ms** / p90 21ms；
  - 视觉：封面 + 阴影区域相对修改前截图 PSNR **46.57dB**；胶囊阴影外围条带平均通道差 2.2–2.9/255、最大 7–9，目视一致；截图 `_work_tv/ui45-album-cached-shadow.png`。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 包与真机：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui45-2026-12-21.apk`（24,390,947 bytes，SHA-256 `42974b489308dc213c3e0893b869b9cdb46990b0cafdce84529318c33ef3569c`）；电视已安装 + AOT。
- **发版状态（2026-12-21 晚）**：ui45 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-63 | 专辑详情页上下滚动 / 选曲不再卡顿；封面与胶囊阴影视觉保持；未引入新回归 | ✅ 头部按钮移动 p50 69ms → 16ms；曲目换行 p50 101ms → 18ms（janky 100% → 1.05%）；PSNR 46.57dB；单测 104 例通过 |


### 44.28 2026-12-21 晚：专辑当前播放行小动态波形高度 -30%（XB-64）

用户指着专辑详情页当前播放曲目（截图里的「普通朋友 (Live)」）序号位置左侧的小动态波形，要求「高度减少 30%」。

- 修改（`AlbumScreen.kt` `AlbumMetrics`）：
  - `TRACK_WAVE_MIN_HEIGHT 4 → 2.8`、`TRACK_WAVE_MAX_HEIGHT 28 → 19.6`（dp，1dp=1px）；
  - 条数 3、单条宽 3、间隔 2、总宽 13、颜色 `#9A9A9C` 均不变，仍用 `PlayingWaveform`；
  - 播放页歌名左侧 4 条动态波形（4..20）不在本次改动内。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui46-2026-12-21.apk`（24,390,947 bytes，SHA-256 `b1b5c3de3e883bf7ce8f2f1e38ed87831933aebc663d2c796c7afc9c98ef5305`）；电视 `192.168.1.50:5555` 已安装 + AOT。
- 真机：播放 Fortnight 后移开焦点，曲目 1 左侧显示 3 条动态波形；连续抓 16 帧，实测单条最高 18px（代码上限 19.6px，旧上限 28px），宽度 / 间距与改前一致；截图 `_work_tv/ui46-album-waveform.png`、局部放大 `_work_tv/ui46-album-waveform-crop.png`。
- **发版状态（2026-12-21 晚）**：ui46 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-64 | 专辑当前播放行 3 条动态波形高度减少 30%，宽度 / 间距 / 位置不变，播放页 4 条波形不变 | ✅ 高度上限 28 → 19.6；真机 16 帧最高 18px；截图与代码常量一致 |


### 44.29 2026-12-21 晚：顶栏字重只跟随白色气泡并随滑块平滑过渡（XB-65）

用户反馈顶栏字重有问题；明确口径：**气泡移到哪一项，那一项文字字重就加重，气泡挪走恢复默认**。确认三点：① 只跟白色气泡，当前页白字不再加粗；② 加重程度不变（650 + 中文 0.4px 补粗描边）；③ 字重随滑块（240ms）平滑过渡。

- 旧行为：`NavBar.kt` 用 `active = focused || selected` 决定加粗，导致气泡与「当前页」两处同时加粗；焦点进内容、气泡淡出后当前页仍保持加粗。
- 修改（`NavBar.kt`）：
  - `NavTextItem` 新增 `bubbleOn: Boolean`，加粗不再看 `focused || selected`；`bubbleOn = pillVisible && sliderTarget == target`，`pillVisible = focusedItems.isNotEmpty() || entryGrace`（跟随白色气泡是否可见；含进页面的 400ms 展示期）；
  - 每项内部 `boldProgress = animateFloatAsState(if (bubbleOn) 1f else 0f, tween(240, FastOutSlowInEasing))`；`fontWeight = FontWeight((500 + 150 × boldProgress).roundToInt())`；中文描边宽度 `0.4 × boldProgress`，进度 ≤ 0.01 不叠描边层（避免 `Stroke(0)` 画成发丝线）；
  - 颜色规则不变（聚焦黑字 / 当前页白字 / 常态灰）；项宽测量仍按 500 / 650 取较大值。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui47-2026-12-21.apk`（24,390,947 bytes，SHA-256 `bbd6701d0fc47cb2147add94ce7bb60b32461e54ff76b956b04bc1d7dd8e6dc9`）；电视 `192.168.1.50:5555` 已安装 + AOT。
- 真机：
  - `_work_tv/ui47-00-launch.png`：气泡在「主页」，「主页」加粗；
  - `_work_tv/ui47-01-focus-new.png`：气泡移到「新发现」，「新发现」加粗；当前页「主页」白字恢复默认字重；
  - `_work_tv/ui47-02-focus-left-nav.png`：焦点进内容、气泡淡出后，全栏无加粗项；
  - `_work_tv/ui47-nav-right.mp4`（录屏）与 `_work_tv/ui47-transition-strip.png`（抽帧条）：气泡平移与字重同步过渡；
  - 墨迹像素统计（同字号字形裁切，灰度阈值法）：气泡态「主页」1029/4800 = 21.4% vs 当前页白字 453/4800 = 9.4%；气泡态「新发现」1588/6600 = 24.1% vs 常态灰 573/6600 = 8.7%；
  - `gfxinfo`（顶栏内 8 次左右移动，450ms 间隔）：66 帧 / janky 15.15%（legacy 3.03%）/ p50 20ms / p95 22ms / Slow UI thread 0。
- **发版状态（2026-12-21 晚）**：ui47 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-65 | 气泡项加粗、当前页与焦点离开后恢复默认字重；加粗 / 描边随滑块平滑过渡；单测与真机按键 | ✅ 真机截图 + 录屏抽帧 + 墨迹统计；单测 104 例 |


### 44.30 2026-12-21 晚：顶栏颜色 / 图标也只跟随白色气泡（当前页不再白字高亮；XB-66）

用户看 ui47 真机截图反馈：气泡挪走后「主页」仍高亮（白字），「新发现」颜色又不一样；要求气泡挪到哪项哪项加粗发亮，挪走时字要回到暗灰，不能是白的亮色。

- 旧行为（ui47）：`selected`（当前页）仍用白色文字 / 白色图标，即使气泡已移到别项或淡出；用户看到气泡外的白字 / 白图标，以为仍是高亮。
- 修改（`NavBar.kt`）：
  - 删除 `NavSelectedText`；`NavTextItem` / `NavIconItem` 去掉 `selected` 入参，颜色、图标 `on/off` 全部改看 `bubbleOn`（= `pillVisible && sliderTarget == target`）；
  - 文字：气泡内 `#161616` 黑字，气泡外一律 `#9A9A9C` 默认灰（当前页不再白字）；图标：气泡内黑、气泡外素材原灰（搜索 `#8A8A8C` / 设置 `#888888`）；焦点进内容、气泡淡出后全栏回默认灰；
  - 字重 / 中文补粗描边 / 240ms 过渡与 ui47 一致；颜色仍 140ms 过渡。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui48-2026-12-21.apk`（24,390,947 bytes，SHA-256 `293710b1c32f79e593f52155af1960f9f19fba81229bedb896e6e6dc45c369a5`）；电视 `192.168.1.50:5555` 已安装 + AOT。
- 真机：
  - `_work_tv/ui48-00-launch.png`：气泡在「主页」且「主页」加粗；
  - `_work_tv/ui48-01-focus-library.png`：首页上气泡 → 移到「资料库」（当前页仍是主页）：只有「资料库」加粗黑字；「主页」不再白字，灰度最高值 255 → 154（`#9A9A9C`），与「新发现」一致；
  - `_work_tv/ui48-02-library-page.png`：OK 进入资料库页后气泡仍在「资料库」（焦点留在顶栏），其余项灰；
  - `_work_tv/ui48-03-focus-left-nav.png`：↓ 焦点进左栏「最近添加」、气泡淡出后，顶栏全灰（当前页「资料库」也不高亮）；
  - `_work_tv/ui48-04-nav-back.png`：↑ 回顶栏，气泡回到「资料库」。
- **发版状态（2026-12-21 晚）**：ui48 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-66 | 气泡外（含当前页）颜色回默认暗灰、气泡内黑字加粗；焦点离开气泡淡出后全栏灰；真机按键 | ✅ 真机截图（主页白 255 → 灰 154）；单测 104 例 |


### 44.31 2026-12-21 晚：短专辑「更多{歌手}的作品」不再被固定封面遮住（XB-67）

用户看单曲专辑《半句再见》详情页截图，要求检查该界面有没有 bug：发现底部「更多孙燕姿的作品」标题完全被 735×735 固定封面盖住，前两张卡片上沿也被切平。

- 复现（无简介、1 首）：表头 423 + 曲目 109 + 末尾信息 140 → 「更多」标题顶（内容 y=672）；封面固定在 y=80..815；标题 672..718 完全落在封面内；卡片可见封面顶 = 672+46+45+24 = **787**，被封面盖住 **28px**。
- 根因：`infoBottom` 之后直接接「更多」区块，短专辑滚动量 0 时信息块底边还在封面下沿之上；代码注释假设「短专辑更多标题滚动 0 就可见」不成立（标题 x=80 正在封面下方）。
- 修复（`AlbumScreen.kt`）：
  - `AlbumMetrics.MORE_MIN_TOP_GAP = 45`；有「更多」区块时 `infoExtraBottom = (封面底 815 + 45 − (infoTop + 140)).coerceAtLeast(0)`，`infoHeight = 140 + infoExtraBottom`，`infoBottom = infoTop + infoHeight`；
  - `AlbumInfo(extraBottom = infoExtraBottom)` 高度 = 140 + 额外留白；`albumItemStart` 增加 `infoHeight` 参数，`moreItemStart = infoStart + infoHeight`；`scrollPx` 的 remember key 加入 `infoHeight`；
  - 长专辑 / 无「更多」区块 / 差值 ≤ 0 时行为不变；短专辑标题顶 = 860（封面底 815 + 45），卡片可见封面顶 = 975。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui49-2026-12-21.apk`（24,390,947 bytes，SHA-256 `fbcd7a1ecfe40bd4a9bc61d696c5fff55299a7aa5183bdec1187f927c98c8633`）；电视 `192.168.1.50:5555` 已安装 + AOT。
- 真机（路径：资料库 → 艺人 → 孙燕姿 → 专辑行 → 半句再见）：
  - `_work_tv/ui49-11-album-banju-fixed.png`：单曲《半句再见》初始页——「更多孙燕姿的作品」标题完整可见（y≈860），卡片封面从 y≈975 开始，不再被封面遮挡；
  - `_work_tv/ui49-12-more-card-focus.png`：↓ 到「更多」卡片（日落 2025）——卡片聚焦放大 / 列表上滚，标题随内容移到 y≈490，正常；
  - 同时保持 ui48 顶栏行为（资料库 / 艺人 / 歌手页截图 `_work_tv/ui49-01`～`ui49-05`）。
- **发版状态（2026-12-21 晚）**：ui49 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-67 | 短专辑初始页「更多{歌手}的作品」标题与卡片不被固定封面遮挡；↓ 聚焦更多卡片正常滚动；长专辑不变 | ✅ 真机单曲专辑截图；单测 104 例 |


### 44.32 2026-12-22 上午：歌手页从专辑返回还原滚动位置与专辑卡焦点（XB-68）

> **2026-12-28 后布局变化注记**：歌手页默认版式重做后，「最新发行」区块已移除，相关入口不再存在（旧快照里的 `ArtistAlbumEntry.Latest` 无目标，按消费处理）；「代表专辑 / 底部专辑横排」的返回还原机制仍保留。以下为 2026-12-22 当时布局的真机记录，保留不改。

用户反馈：在歌手详情页最下面的「专辑」横排点开专辑，返回时直接回到歌手页顶部（列表位置和焦点都丢了）。确认口径：覆盖艺人页所有专辑入口（最新发行 / 代表专辑 / 底部专辑横排）；精确还原（纵向位置、底部横排横向位置、焦点回到点开的专辑卡）；经播放页或其他专辑逐级返回时同样还原。

- 根因：`ArtistScreen` 只在从播放页返回时用 `PlayerReturn` 还原滚动与歌曲卡焦点；从专辑页返回时页面整体重建，`LazyColumn` 回顶、底部 `LazyRow` 回到开头，焦点落回默认项。`openAlbum` 不记艺人页快照，`back()` 直接恢复 `Overlay.Artist`。
- 修复（`AppViewModel.kt` + `ArtistScreen.kt`）：
  - `AppViewModel` 新增 `ArtistAlbumEntry { Latest, Featured, Row }`、`ArtistReturn(index, offset, albumGuid, entry, featuredScroll, albumRowIndex, albumRowOffset)` 与 `artistReturns: Map<艺人 guid, ArtistReturn>`；登录 / 登出 / 换根 / 双击回顶栏 / 关闭整页时清空，`openArtist(guid)` 移除该艺人的旧快照；
  - `ArtistScreen` 三个专辑入口各自的 FocusRequester（`latestFocus` / `featuredFocus` / `albumRowFocus`，同专辑可能出现在多个区块所以不能共用一个）；点专辑时 `recordAlbumReturn` 记下当前纵向 index/offset、`featuredScroll.value`、`albumRowState` index/offset、专辑 guid 与区块，再 `onOpenAlbum`；
  - 从专辑返回：`rememberLazyListState` / `rememberScrollState` / 底部 LazyRow 的 state 用快照初始化（先画在正确位置）；`LaunchedEffect(albumReturnSnap, albums, topAlbums)` 消费快照、按区块取 requester 请求焦点（最多 15×80ms 重试）；焦点落位后等 120ms 让焦点系统滚动稳定，再 `scroll.scrollToItem(snap.index, snap.offset)`、`albumRowState.scrollToItem(...)`、`featuredScroll.scrollTo(...)` 强制精确位置；底部横排 `onFocused` 的自动 `animateScrollToItem` 在恢复期间用 `suppressAlbumRowScroll` 抑制；
  - 直接播歌返回仍走原有 `PlayerReturn` 路径（`albumReturnSnap != null` 时播放恢复让位给专辑恢复）。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui50-2026-12-22.apk`（24,390,947 bytes，SHA-256 `1ac6c61a1423afca27f36d5770259968eaf679af318e0e2412079a72ab3962c7`）；电视 `192.168.1.50:5555` 已安装 + AOT。
- 真机（孙燕姿歌手页，1920×1080）：
  - 底部「专辑」横排 半句再见（focus bounds `[576,559][896,968]`）：点开 → BACK，前后截图 sha256 一致（`ui50-30-before.png` / `ui50-31-after.png`，`750999d3…`）；从 `[80,559][400,968]`（半句再见在行首）再测一次，前后 sha256 一致（`ui50-32-before-x80.png` / `ui50-33-after-x80.png`，`292d88f1…`）——横向位置精确还原；
  - 「代表专辑」大卡 逆光（focus `[60,324][1270,924]`）：点开 → BACK，前后 sha256 一致（`ui50-34-featured-before.png` / `ui50-35-featured-after.png`，`bceb46ff…`）；
  - 「最新发行」卡（focus `[80,324][640,589]`）：点开 → BACK，前后 sha256 一致（`ui50-38-latest-before.png` / `ui50-39-latest-after.png`，`7b34a4ff…`）；
  - 逐级返回：歌手页底部专辑卡 → 专辑页 → 播放页 → BACK 回专辑 → BACK 回歌手页，前后截图 sha256 一致（`ui50-36-chain-before.png` / `ui50-37-chain-after.png`，`6d83c74f…`）；焦点 `[576,559][896,968]`。
- **发版状态（2026-12-22 上午）**：ui50 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；已提交 git。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-68 | 歌手页三个专辑入口点开专辑后返回：滚动位置 / 横排位置 / 焦点回到原专辑卡；经播放页逐级返回仍还原；单测与真机按键 | ✅ 四组前后截图 sha256 一致（含底部横排两种横向位置、代表专辑、播放页链路）；单测 104 例 |


### 44.33 2026-12-22 下午：Apple Music TTML 逐字歌词（TT-01）

用户提供 Apple Music 原始 TTML（《Hong Kong (feat. 王菲季候風) - Single》）要求评估播放端逐字 / 译文 / 辉光。结论：客户端可解析服务端返回的 TTML 原文（内嵌 `LYRICS` 标签或同名 `.lrc` 内容）；fnOS 服务端不读取外挂 `.ttml`，当时测试用同目录 `.lrc` 临时替换成 TTML 内容。

- 解析（`TtmlLyricsParser.kt`；`OnlineLyrics.parseAnyLyrics` 自动识别）：`<p>` 行时间、`<span>` 词/字时间；支持 `15.531` / `1:09.454` / `00:01:09.454` / `ms` / `s`；`x-translation` 译文、`x-bg` / `x-roman` 不进正文与逐字时间；拒绝 DOCTYPE，限制 2MB / 5000 行 / 每行 512 段；坏时间轴自动退回行级 `LyricLine`。
- 当时单测：110 例 = 108 通过 + 2 跳过（`TtmlLyricsParserTest` 新增 6 例）。
- 真机（测试包 `_work/apk/fnmusictv-0.1.0-release-ttml-2026-12-22.apk`，`7c5a41db…37f85`）：播放 26 行 Apple Music TTML 歌词；英文按词填充，`Still remember when we met` 的 `met` 可见 Bounce 辉光；中文按 TTML span 粒度（短语 / 词）填充；中文行当前无阴影辉光（`shouldUseSimpleAnimation()` 对 CJK 走简单路径，未擅自改全局行为）。TTML 播放 10 秒 `gfxinfo`：604 帧、0 现代 janky、p50 15ms、p99 21ms。
- 测试文件当时为 12,398 字节无翻译的 TTML；后续导出为 29,428 字节、带 `zh-Hans` 的版本。原行级 `.lrc` 备份：`_work/ab_test/hongkong-original.lrc`；后续测试标签路径时该 `.lrc` 已移走。详细报告：`_work/ab_test/ttml-test.md`。
- 当时仅在实验分支 `experiment/ttml-lyrics`；2026-12-22 晚随 ui51 合并进 `main`。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| TT-01 | TTML `<p>` / `<span>` 逐字、译文、`x-bg` / `x-roman` 不混正文、坏时间轴回退；真机逐字与 `met` 辉光 | ✅ 当时单测 110 例；真机《Hong Kong》26 行、英文逐词 / 中文短语填充；10s gfxinfo 604 帧 / 0 现代 janky |


### 44.34 2026-12-22 晚：TTML 对唱左右对齐 + iTunesMetadata 译文（TT-02）

用户提供 Apple Music 网页对唱截图确认效果：**按行左右对齐、行宽不变**，不是切成两个半宽栏；v1（The Weeknd）在左、v2（王菲）在右，译文跟随右对齐。需求文档：`tmp/ttml-duet-layout-request.md`。

- 改动（`main` `2584d7e`）：
  - `Models.kt`：`LyricLine` 增加 `agent: String?`；
  - `TtmlLyricsParser.kt`：解析 `<p ttm:agent>`（支持外层 `<div>` 继承）；读取 `<iTunesMetadata><translations>`，优先 `zh-Hans`、按 `for` / `itunes:key` 对齐；与原文相同的译文不返回（英文行不重复，繁体中文行显示简体）；
  - `PlayerLyrics.kt`：按时间顺序收集 agent，恰好两个时第一个 `KaraokeAlignment.Start`（左）、第二个 `End`（右）；0 / 1 / 3 个以上保持 `Unspecified` 通栏；译文跟随行对齐；复用组件原有对齐、填充、辉光、滚动；
  - 只对词级 `KaraokeLine` 对唱行设左右；只有行级时间的 TTML 仍走 `SyncedLine`，不左右分列；`x-bg` 和声仍不显示在正文。
- 单测：**114 例 = 112 通过 + 2 跳过 + 0 失败**（新增 `DuetLyricsLayoutTest` 2 例、TTML agent / 译文 2 例）。
- 真机（`fnmusictv-0.1.0-release-ui51-2026-12-22.apk`，SHA-256 `b5671f61…59dd556`；`_work/tv-shots/duet-*.png`）：
  - 播放前重启 `trim.music` 1.1.30；电视登录后搜索并播放《Hong Kong》；
  - v1 英文行左对齐 + 逐字填充（`duet-10-v1-fill.png`，`65861103…`）；
  - v2 中文行右对齐 + 简体译文右对齐（`duet-11-v2.png`，`869f3830…`）；
  - v2 行内逐词推进对照（`duet-v2fill-2.png` `825eb252…` / `duet-v2fill-4.png` `38a864ca…`）；
  - v2 唱完切回 v1 左对齐（`duet-14-v1-return.png`，`a265b7c2…`）；
  - 目录无同名 `.lrc`；`/music/api/v1/lyric/list` 只有 `source=1`、`isLRC=false` 的 TTML 标签候选；播放期间没有新生成 `.lrc`。
- 排障结论：MusicTag 保存 FLAC 时会**额外生成同目录行级 `.lrc`**（属主 root；保存后约 4 秒出现）；fnOS 服务端 `source=2` 外挂 `.lrc` 优先于 `source=1` 内嵌标签，因此会盖住标签里的 TTML。批量用 MusicTag 写标签前须关闭该行为或在保存后备份 / 清理 `.lrc`；本次标签路径验证前该 `.lrc` 不在目录。网页播放 / 网页扫描 / 电视播放 / 普通重扫不会生成它。
- 发版状态（2026-12-22 晚）：ui51 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（`b5671f61…59dd556`）；`dist/docs/` 与 `dist/fnmusictv-src.zip` 已刷新；测试包 `_work/apk/fnmusictv-0.1.0-release-ui51-2026-12-22.apk` 已安装电视并 AOT。详细报告：`_work/ab_test/ttml-duet-test.md`。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| TT-02 | 两个 agent 的 TTML：v1 左 / v2 右、译文右对齐、逐字填充切换正常；无 agent / 1 个 / 3 个以上回退通栏；真机 | ✅ 单测 114 例；v1 / v2 / v2-fill / v1-return 截图；接口仅 `source=1` 标签候选，无 `.lrc` |

### 44.35 2026-12-22 晚：对唱 2 人 + 合唱 group 仍分左右（TT-03）

用户反馈《今天你要嫁给我》（陶喆 / 蔡依林）TTML 里有 v1 / v2 区分，但歌词显示没有分开。排查：该 TTML 实际有 **3 个 agent**——`v1` person（陶喆）、`v2` person（蔡依林）、`v3` **group**（两人合唱）；此前「恰好两个 agent 才分左右」把 group 当成第三个，整首退化为通栏左对齐。

- 改动（`main` `87fd1e0`）：
  - `TtmlLyricsParser.kt`：解析 `<ttm:agent type="person|group|other">` 并写入 `LyricLine.agentType`；
  - `PlayerLyrics.kt`：`duetAgentAlignments` 只统计 `type=person`（未声明 type 的旧样本按 person）；`group` / `other` 不计入、保持通栏；2 人 + 合唱时仍 v1 左 / v2 右 / v3 合唱通栏；
  - 新增 2 例对唱布局测试（2 person + group 仍分左右；1 person + group 不分）与 1 例 parser agent type 测试。
- 真机（`_work/tv-shots/tz2-*.png`；测试曲标签经 FPK 写入原音频的 `LYRICS`）：
  - v1 左对齐（`tz2-04-v1.png`）、v2 右对齐（`tz2-05-v2a.png`）、v3 合唱行通栏（`tz2-07-v3.png`）；译文与逐字填充正常；
  - 标签检查：FLAC Vorbis `lyrics` 为 55,107 字符完整 TTML、56 行 / 56 条 `zh-Hans` 译文；同目录无 `.lrc` / `.ttml`；`/lyric/list` 只有 `source=1`、`isLRC=false` 的 TTML 候选；
  - 另发现该曲 `album=太美麗` / `album_artist=David Tao` / `date=2006-07-31` 与同目录其余 12 首（`太美丽` / `陶喆` / `2006`）不一致，服务端归为单独 1 首专辑；TTML 本身无问题，未动标签。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| TT-03 | 2 person + 1 group 的 TTML：v1 左 / v2 右 / group 通栏；1 person + group 不分；旧无 type 样本按 person | ✅ 单测；真机《今天你要嫁给我》v1 / v2 / v3 截图 |


### 44.36 2026-12-22 深夜：播放页版式对齐 + 超长歌名渐隐（XB-69）

用户提供两张 1921×1081 截图做叠图（Apple Music 参考图 + 项目当前图，带 dp 标注）：封面 540×540 与歌词左缘已重合；要求调整 **歌词右对齐位置、歌名与封面底边距离、歌手与歌名相遇距离**。另提供超长歌名参考图（《My Boy Only Breaks His Favorite Toys》）：波形 + 间隔 + 歌名总宽不超过封面，超出封面右缘做渐隐或裁掉。用户确认口径：只调位置不动字号（方案 A）、波形→歌名间距一起改、折行不要求与 Apple 一致、长歌名优先做渐隐。

- 改动（`main` `d4fcecf`；按 1dp=2px 换算）：
  - `PlayerStyle.kt`：`LYRIC_END_PADDING 240→152`（文字右界 1648→1736）；`TITLE_TOP 765→756`；`ARTIST_PULL_UP 8→3`；新增 `TITLE_FADE_WIDTH 26`、`TITLE_ROW_HEIGHT 40`；`TITLE_EQ_TITLE_GAP` 保持 16（改为自定义单行 Layout 后真机可见间距 21→19px）；
  - `PlayerScreen.kt`：歌名行改用 `PlayerTitleRow`；
  - 新增 `PlayerTitleRow.kt`：自定义 Layout 量出歌名自然宽度；整组 ≤540 时居中；>540 时贴封面左缘、单行排到封面右缘，`clipToBounds` + 离屏层 `DstIn` 26px 透明度渐隐后裁掉，不换行 / 不省略号；统一 40px 行高，纯拉丁歌名在行内垂直居中（+2px），避免歌手行因 Text 盒矮 4px 而上跳；
  - 新增 `TitleRowPlacementTest` 5 例。
- 单测：**122 例 = 120 通过 + 2 跳过 + 0 失败**（新增 `TitleRowPlacementTest` 5 例 + 对唱布局 2 例 + parser type 1 例）。
- 真机（SHA-256 `a55c1b6b6e6dac0bbdd27a4afbe8817b81de84ce2ec5c1180f0262620f62bf6d`；已安装 + AOT；`_work/tv-shots/v4-*.png`）：
  - 《Hong Kong》混排短歌名：H 765..786（Apple 765..786）；歌名降部底 792（Apple 793）；歌手 T 800..821（Apple 800..821）；波形→歌名 19px（Apple 19px）；右对齐歌词 / 译文右缘 1731–1732（Apple 1732 = 94dp）；左缘 815.2 不变；歌手底距 129dp；暂停在第二段副歌右对齐处（`v4-09-final-paused.png`）；
  - 《My Boy Only Breaks His Favorite Toys》纯拉丁超长歌名：波形 x=80..104、标题 x=123..617、渐隐 594..620；歌名 765..792（Apple 765..792）；歌手 800..827（Apple 799..827）；不换行 / 无省略号（`v4-02-long.png`）；
  - 按用户选择字号不动：标题宽 392（Apple 424）、歌手 161（Apple 174），约窄 8%；波形与标题的组中心一致；
  - 性能：播放页 12 秒 `gfxinfo` 723 帧、janky 0.28%、Missed Vsync 0（渐隐为透明度遮罩，不用高斯模糊）。
- 发版状态（2026-12-22 深夜）：ui52 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（`a55c1b6b…20f62bf6d`）；`dist/docs/` 与 `dist/fnmusictv-src.zip`（142 文件）已刷新；`main` 已包含 `87fd1e0` / `d4fcecf`；合并后未再动电视（用户已关电视）。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-69 | 播放页歌词右缘 / 歌名顶 / 歌手位置 / 波形间距；超长歌名渐隐；性能 | ✅ 短歌名与长歌名真机实测；单测 122 例；723 帧 / 0.28% janky |


### 44.37 2026-12-23 晚：播放页右下角控件对齐新版 Apple Music（XB-70）

用户对比电视上的新版 Apple Music 播放页，指出控件位置变化只在右下角（左下角「简介」忽略不做；**历史口径，44.71 起已实现**）；其中翻译控件正好对应之前讨论的翻译开关；图标素材放在 `am素材/图标素材`；p3 局部图要求一模一样。确认口径：三圆 = 翻译 / 收藏 / 音频增益（参考图三点按用户要求由音频增益替换）；胶囊 = 左歌词（当前选中）/ 右队列（打开现有全屏封面流）；进度条与时间左右边距 80；增益弹层保留 20 段、右对齐上浮；翻译默认开、全局持久化、无译文也显示。

- 改动（代码 `3e4aba1`）：
  - `PlayerStyle.kt`：`BAR_HEIGHT 248→300`、`BAR_PADDING_H 94→80`、`BUTTONS_TOP=17`、`PROGRESS_TOP=84`；`BUTTON_SIZE 84→70`、`BUTTON_GAP 28→24`；新增 `PILL_TOP=180 / PILL_WIDTH=172 / PILL_HEIGHT=70 / PILL_INSET=4 / PILL_TAB_WIDTH=72 / PILL_TAB_HEIGHT=62`、增益弹层 608×208 与 24px 间距。
  - `PlayerChrome.kt`：重写底栏；三圆改成翻译 / 收藏 / 增益；新增歌词/队列分段胶囊（外底白 8%、选中块白 31%、聚焦块纯白反色）；图标改用新素材 1:1 alpha 蒙版；增益弹层改为右缘对齐 80、贴三圆上方 24px。
  - `PlayerScreen.kt`：焦点链改为 根 → 翻译 → 进度条 → 胶囊；三圆 ←/→ 翻译 ↔ 收藏 ↔ 增益；胶囊 OK 打开队列；`PlayerUiState/Callbacks` 增加 `showTranslation` / `onToggleTranslation`。
  - `Prefs.kt` / `AppViewModel.kt` / `PlayerLyrics.kt`：`showTranslation` 默认开、全局持久化；只影响 `KaraokeLyricsView` 参数，不重新请求 / 解析歌词。
  - `AppRoot.kt` / `AppViewModel.kt`：删除重复的收藏乐观更新；收藏接口失败时把本地星星回滚到旧值，避免「本地与服务器相反 → 后续一直收藏失败」。
  - 图标：源图 352×352 不再运行时缩放，按 1080p 实际绘制尺寸烘焙 1:1 白色 alpha 蒙版（翻译 42 / 收藏 30 / 歌词 28 / 队列 32，增益 Canvas 34）；生成脚本 `_work/scale_player_icons.py`，源文件保留。
- 真机实测（1920×1080）：
  - 版式：进度条 x=80..1840 / 轨道 y=897..911；三圆 70px、右缘 1840、间距 24、y=797..867；胶囊 x=1668..1840 / y=960..1030；与参考图实测一致（`ui53-final-controls.png`、`ui53e-04-gain-panel.png`）。
  - 图标/胶囊对照：`_work/ref-layout/new-am/ui53-icons-pill-compare.png`（参考 vs 本页 3× 最近邻）；图标边缘平滑，翻译 41×30 / 收藏约 29×28 / 胶囊引用 27×25、列表 31×22，与参考基本一致；用户确认「图标真的清晰了很多」。
  - 翻译开关：默认开；关闭后译文消失、再开恢复；无重新请求/解析（`ui53e-02-translation-off.png` / `ui53e-03-translation-on.png`）。
  - 增益：弹层右对齐不越界；`+3 dB` 三格亮、`←` 回「关闭」；`↑/↓` 收起；`ui53e-04-gain-panel.png`、`ui53b-06-gain-3db.png`。
  - 收藏：选中态浅色圆底（像素实测 131,100,99 vs 默认 119,85,84），开/关接口成功；`ui53-final-fav-on.png` / `ui53-final-fav-off.png`。
  - 胶囊：右块聚焦变白，OK 打开现有队列封面流，返回播放页（`ui53d-03-queue.png`）；图标/胶囊静态与 p3 一致。
  - 焦点链：根 → 翻译 → 进度条 → 胶囊；三圆左右切换正常；5 秒自动收起与任意键呼出正常。
- 单测：**123 例 = 121 通过 + 2 跳过 + 0 失败**（新增 `TranslationPreferenceTest` 1 例）。
- 发版状态（2026-12-23 晚）：ui53 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（SHA-256 `5df55803fcc0c96d285046d3b7b70b83d0f0f0adc937b1684ef6058e9bb83a5c`）；`dist/docs/` 与 `dist/fnmusictv-src.zip`（148 文件）已刷新；代码 `3e4aba1` 已进 `main`，文档与交付物随后提交。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-70 | 三圆 / 胶囊 / 进度条边距与参考一致；翻译开关；增益弹层；收藏选中与回滚；胶囊开队列；图标无锯齿 | ✅ 用户确认图标清晰度；单测 123 例；电视 `192.168.1.50:5555` 已装同 SHA 并 AOT |

### 44.38 2026-12-23 晚：播放页控制条焦点入口（ui54；XB-71）

用户反馈：按 OK 呼出控制条后，三圆在上、胶囊在下，但根节点按「上」没有进翻译、要按「下」才行。确认口径：根 `↑` → 翻译、根 `↓` → 底部胶囊；控制条刚展开时焦点仍停在全屏根节点。

- 改动（`PlayerScreen.kt`）：根节点 `focusProperties` 的 `up = translationFocus`、`down = pillFocus`（原为 `down = translationFocus`、`up = Cancel`）；其余焦点链不变。
- 验证：单测 **123 例**；电视实测控制条展开后按 `↑` 三次分别落到翻译 / 收藏 / 增益，根节点 `↓` 落到胶囊（`ui54-08-up2-crop.png`、`ui54-10-player-down-crop.png`、`ui54-11-ok-then-up-crop.png`）；测试包 ui54（`1f78e828…e9919802be`）已装电视并 AOT。

### 44.39 2026-12-24：播放页翻译/收藏/歌词开关、左列平移与队列返回焦点（ui55～ui59；XB-72）

- 翻译（ui55）：开启 = 纯白圆底 + 深色图标；关闭 = 白 8% + 白图标；只切换 `showTranslation`，不重新请求 / 解析歌词；`Prefs.showTranslation` 默认开、全局持久化。
- 收藏：选中时星星变实心（未聚焦白 / 聚焦深色，不选中珊瑚色）；圆底保持白 16%；新增 `player_favorite_filled.png` 30×30 alpha 实心星。
- 歌词开关（ui57 / ui59）：新增 `Prefs.showLyrics`（默认开、全局持久化）；关闭时隐藏右侧歌词，左列**封面 + 歌名 / 歌手 / 波形**只水平平移到 x=690、y 不变，重开回 x=80；动画 **460ms `FastOutSlowIn`**，用 layout `offset{}`（ui56 的 `graphicsLayer.translationX` 在 Robolectric 中被裁切，未安装电视，ui57 已修）。动画期间始终只有 1 张封面（119 帧抽帧：封面 x 80→403→604→689→690、回程 690→653→483→166→86→80）。
- 胶囊：大胶囊只做常显背景，内部歌词 / 队列拆为两个独立焦点；歌词开启未聚焦块白 31%，关闭时该块隐藏只留图标；队列聚焦纯白 + 深色图标，OK 打开队列。
- 队列返回焦点（ui59）：返回键 / OK 关闭 / OK 选曲退出后，`returnFocusToQueue` 让焦点落回队列按钮；`PlayerQueueFlow` 在退场期间不再把焦点拉回封面行（`requestFocusOnBrowse = coverFlowVisible`）。
- 验证：单测 **127 例 = 125 通过 + 2 跳过 + 0 失败**（新增 `LyricsPreferenceTest` 2 例、`LyricsToggleViewModelTest` 1 例）；ui60 电视复验通过——歌词关 / 开（`ui60-38-lyrics-off-final.png`、`ui60-41-lyrics-on-v2.png`、`ui60-44-lyrics-toggle-sheet.png`）、队列返回焦点（`ui60-43-queue-return.png`）；测试包 ui59（`ac274959…ee8e22d0`）。

### 44.40 2026-12-24：全项目图标清晰度优化 P0+P1（ui60；XB-73）

- 依据 2026-12-23 图标优化交接，范围只做 P0+P1。专辑播放 / 随机 / 对号 / 省略号 4 图与曲目行 ▶ 改为 Canvas 矢量（`AlbumGlyph` / `AlbumVectorIcon`，按 352 源画布拟合几何），删除 4 张 `album_*.png`；导航搜索 43×43、设置 46×46 改为 1:1 alpha 蒙版；登录 logo 预乘 alpha 烘焙 89×85。布局 / 尺寸 / tint / 焦点链未动，源素材不删；P2 首页五角星 / 背景图未动。
- 独立验收：离线矢量形状 IoU play@26 0.9914 / check 0.9900 / more 0.9512 / shuffle 0.9195（1px 级偏差，不阻塞）；报告 `_work/icon-optimization/review/acceptance-report.md`。
- 单测 **127 例**；电视复验：首页搜索 / 设置图标、专辑页播放胶囊 1.04×、三圆 1.06×、曲目行 24dp ▶、登录 logo 均清晰（4×/6× 放大边缘干净）；测试包 ui60（`ef8d1d95…288bde8`）已装电视并 AOT。

### 44.41 2026-12-24：进入播放页全屏遮罩修复（ui61；XB-74）

用户反馈从任意界面进播放页先出现约半秒全屏遮罩。录屏定位：专辑页 → t=3.47–4.13s 连续 0.73s 纯 `#272727`（下层页面已卸载、播放页 `fadeIn` alpha 仍为 0）→ 4.20–4.73s 再淡入。修复：`AppRoot.kt` 去掉播放页 `AnimatedVisibility(fadeIn/fadeOut)`，改为 `if (playerOpen)` 直接渲染；进入 / 关闭均瞬时切换。

- 验证：录屏复测 t=0.87s 仍专辑页、t=0.93s 已是完整播放页，全片无 `#272727` 纯底色帧（`ui61-05-old-before-fix.png` / `ui61-06-new-after-fix.png`）；单测 127 例；测试包 ui61（`a06a4c39…feaa14c`）。

### 44.42 2026-12-24：翻译开关改「开关」样式（ui62；XB-75）

用户反馈翻译开启未聚焦时纯白圆底太亮、像一直聚焦。改为与歌词开关一致的样式：开启未聚焦白 **31%** 圆底 + 白图标；关闭未聚焦白 8% + 白图标；聚焦（开 / 关）纯白底 + 深色图标；收藏 / 增益不变。

- 改动 `PlayerChrome.kt`：`PlayerCircleIconButton` 去掉 `invertedWhenSelected`，新增 `selectedAlpha` / `unfocusedContentColor`；翻译传 `0.31f`。
- 验证：电视四态截图 `ui62-07` / `08` / `09` / `10`（4×）、`ui62-14-before-after.png`；单测 127 例；测试包 ui62（`6f1d4f56…4ff377`）已装电视并 AOT。

### 44.43 2026-12-24：队列选曲封面飞回卡顿优化（ui63；XB-76）

选曲后封面飞回卡顿的根因是 `onTrackStarted` 里服务端歌词的 JSON / TTML / YRC 解析仍在主线程：电视日志 `Choreographer: Skipped 31 frames!`，主线程阻塞约 0.5s，同期 19MB GC 352ms。另背景取色会单独下载 / 解码一张 1000px 封面（IO 214ms、多 4MB）。

- 改动：`AppViewModel` 把歌词拉取 + 解析包进 `Dispatchers.Default`；`PlayerBackdrop` 复用播放页 640 封面缓存（`PlayerMetrics.COVER_TARGET_PX=640`），封面流退场期间延后应用背景色；播放页 / 队列 / 背景取色共用缓存键。
- 验证：带临时 `FnPerf` 日志的诊断构建对齐 `gfxinfo framestats`：修复后选曲不再出现 0.5s 级主线程阻塞；背景色在飞回结束后才切换；单测 127 例；测试包 ui63（`c9ff98b4…9ee0e4b7`）。新歌歌词首次组合仍有几十毫秒主线程开销，留待后续。

### 44.44 2026-12-24：打开专辑过渡页延时与渐变（ui64；XB-77）

用户要求把展示专辑名的过渡页整体延长到约 1.5s，并让渐变过渡更优雅。确认口径：专辑名完整展示约 1s，淡入 / 淡出柔和。

- 改动 `AlbumSplash.kt`：标题淡入 260ms；完整展示满 1.0s；标题淡出 500ms；背景在标题淡到一半（延后 250ms）开始 350ms 淡出；全部 `FastOutSlowInEasing`（原线性、0.7s）；5s 兜底、返回 / 进播放立即清除、不消费按键不变。
- 计时：电视 `animator_duration_scale=0.5`，`tween` 实际为标称一半；诊断日志实测 `shownAt` → `dismiss` **1456ms**（标题完整展示 1000ms），达到约 1.5s 体感；诊断日志已删除。
- 验证：录屏抽帧（`ui64-final.mp4` / `ui64-final-frames/`、`ui64-fade-contact.png`）标题白→半透明→消失、背景再叠化露出详情，无闪黑；单测 127 例；最终测试包 ui64（`83c0c3e6…15baa`）已装电视并 AOT。

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| XB-71 | 根 ↑→翻译、根 ↓→歌词/队列胶囊，三圆与进度条焦点不退化 | ✅ 电视实测；单测 123 例（ui54） |
| XB-72 | 翻译/收藏/歌词开关、歌词关闭左列平移、队列返回焦点 | ✅ ui60 电视复验：119 帧单封面无重影、无重影/闪现、队列返回焦点；单测 127 例 |
| XB-73 | 专辑 4 图标 / 曲目 ▶ 矢量、导航与登录图标 1:1 蒙版；P2 未动 | ✅ 独立验收 + 电视 4×/6×；单测 127 例（ui60） |
| XB-74 | 进入播放页无 `#272727` 遮罩帧 | ✅ 录屏逐帧；单测 127 例（ui61） |
| XB-75 | 翻译开启 31% + 白图标、关闭 8% + 白图标、聚焦纯白 + 深色 | ✅ 电视四态截图；单测 127 例（ui62） |
| XB-76 | 选曲时无 0.5s 主线程阻塞、背景色延后；封面飞回 | ✅ 诊断日志 + framestats；单测 127 例（ui63） |
| XB-77 | 过渡页标称 1.6s / 电视实测 1.456s，渐变连续 | ✅ 诊断计时 + 录屏抽帧；单测 127 例（ui64） |

### 44.45 2026-12-26：ui75～ui79（喜爱歌曲默认歌单 / 歌单详情专辑化 / 队列聚焦放大与回弹修复 / 首页双击退出）

**用户反馈（本轮修 bug 的直接来源）**：播放页右下角「播放列表」封面流左右切歌时，按 → 切到下一首，封面到位后会回弹一下；按 ← 不明显；所有播放列表都有。要求修掉回弹，并把这一版上传 GitHub；修完关闭电视。

- **队列回弹根因（代码 + 真机抽帧）**：ui77 把聚焦封面放大 1.09× 后，槽宽跟着 `animateFloatAsState(spring(0.75, 700))` 一起变；`LazyListState.animateScrollToItem` 在动画开始时按「目标项当前 offset」算目标距离，结束时再 `snapToItem(target, 0)`。向右切歌时旧聚焦槽从 588 缩到 540，目标项 offset 从约 604 变到 556，于是先滚到旧位置（over-shoot）、末尾 snap 回约 40～48px；向左切歌时目标在前、offset 变化方向不同，所以不明显。修改前录屏 `_work/q-test.mp4` 逐帧：向右目标中心 977.5 → 920 → 960。
- **修法**（`ui/player/PlayerQueueFlow.kt`）：布局槽宽按最终焦点态立即定值（聚焦 588 / 非聚焦 540），封面视觉缩放仍走 spring；目标项 offset 不再边滚边变，`animateScrollToItem` 的目标距离与末尾 snap 一致；末尾按真实布局的差额补偿保留，正常路径为 0。另修正 `centerOnItemInstant` 的补偿符号（与 `animateScrollBy` 同号；正常路径 delta=0）。`centerOnItemInstant` / 首开 / 两段式返回 / 进场退场飞行路径未改。
- **回归测试**：新增 `PlayerQueueFlowTest`（Robolectric + Compose 测试时钟，向 `PlayerCoverFlow` 注入外部 `LazyListState`）逐帧断言：向右目标项 offset 只能从正侧单调到 0、向左只能从负侧单调到 0，最终精确 0；旧实现（槽宽跟 spring）会失败，修复后通过。全量单测 **163 例 = 161 通过 + 2 跳过 + 0 失败**（新增 `FavoritesPlaylistTest` 6、`HomeExitBackTest` 3、`PlaylistLayoutTest` 2、`PlayerQueueFlowTest` 1）。
- **其余本轮内容**：内置「喜爱歌曲」默认歌单 + 星图封面；所有歌单详情按专辑页对齐（固定 735 大封面、焦点切曲封面、纯色取色底、隐藏「…」/行内移除）；队列聚焦封面 1.09×、聚焦卡「歌手 — 专辑名」；首页返回二次确认退出；设置 → 关于改读 `BuildConfig.VERSION_NAME`；版本 `0.1.1` / `versionCode 2`。实现与数值见 `CHANGELOG.md`、`design-spec.md` §7.4 / §8.3。

**真机验证（ui79，1920×1080 小米电视，release + AOT）**

| 用例 | 检查点 | 结果 |
| --- | --- | --- |
| QB-01 | 「喜爱歌曲」队列按 → 两次、← 两次：目标只从一侧单调到中心，到位后无反向回弹 | ✅ 录屏 `_work/ui79-queue.mp4` 逐帧：向右目标中心 1516 → 1112 → 980 → 960；向左 562 → 778 → 958 → 960（另一轮 356 → … → 960） |
| QB-02 | 「为你精选」队列（另一队列）→ / ← 不回弹 | ✅ 录屏 `_work/ui79-featured.mp4` + 截图 `final-featured-queue.png`；与喜爱歌曲共用同一 `PlayerCoverFlow`，未见回弹 |
| QB-03 | 连续 5 次 → 的快按：最终项仍精确居中 | ✅ 截图 `_work/tv-shots/final-burst.png`（目标封面居中，左右间距正常） |
| QB-04 | 两段式返回：第一下瞬时归位当前曲、第二下退场；关闭后焦点回右下角队列按钮 | ✅ 真机按键 + 截图 `qfix-back1.png` / `qfix-back2.png`（同代码） |
| QB-05 | 队列聚焦封面 1.09×、标签下移、间距 16、顶部来源名 | ✅ 截图 `_work/tv-shots/final-queue.png`、`final-featured-queue.png` |
| HX-01 | 首页第一次返回弹系统 Toast「再按一下返回退出应用」 | ✅ 截图 `_work/tv-shots/final-home-toast.png` |
| HX-02 | 超过 2 秒后再按一次仍只弹 Toast、不退出 | ✅ 截图 `final-home-toast2.png`；焦点仍在 `cn.fnnas.fnmusictv/.MainActivity` |
| HX-03 | 2 秒内连按两次返回：退出应用并停在系统桌面 / 其他 App | ✅ `final-home-exited.png`；`mCurrentFocus=app.orchard.tv/.MainActivity`；代码同时 `player.stop()` + `finishAndRemoveTask()` |
| VER-01 | 版本 / 安装包一致：`versionName=0.1.1`、`versionCode=2`；设备内 base.apk SHA-256 与构建包一致；AOT `status=speed` | ✅ `e4150cf5…6e65d301`；24,452,499 bytes |

> 喜爱歌曲歌单、歌单详情对齐、队列放大等 ui75～ui78 的界面证据见 `_work/tv-shots/ui77-*` / `ui78-*` 与 [`handoff-session-playlist-album-style-2026-12-26.md`](../.dsh-handoff/handoff-session-playlist-album-style-2026-12-26.md)；ui79 只改队列槽宽逻辑、首页退出与版本号，未改动这些页面布局。

**产物与收尾**：`_work/apk/fnmusictv-0.1.1-release.apk`（24,452,499 bytes，SHA-256 `e4150cf5c750efb602cc1e69b9efcb72a7863a3a303e146c8197f4306e65d301`，签名 `CN=fnmusictv`）；已安装电视并 AOT。验证完成后电视已按用户要求 `input keyevent 223` 休眠（`mWakefulness=Asleep`、`mScreenOn=false`）并 `adb disconnect`。

### 44.46 2026-12-26：ui80（队列左切首帧 24px 反向回弹修复）

**用户反馈（本轮修 bug 的直接来源）**：0.1.1 之后仍看到回弹——「从右往左慢速滚动有轻微回弹，快速滚动就有明显回弹」。

**根因（与 0.1.1 的槽宽 spring 不同的一次回弹）**：
- 焦点槽宽 588 / 540（差 48px）；向左切时旧焦点在目标右侧、正是 LazyList 的滚动锚点，新目标槽变宽把旧焦点顶右，LazyList 为锚定旧焦点自动把 scroll +48，导致目标与旧焦点中心**先向左退 24px**（Robo：单步 5→4 目标 `dC -580 → -604`；旧包真机 s1：目标 190→178、旧焦点 480→468）再被动画拉回；快速连按每按一次插一次。
- 向右切原本就是目标/旧焦点朝行进方向移 24px（`+580 → +556`、旧焦点 `0 → -24`），外围不动，所以没有肉眼回弹。
- 已排除：`animateScrollToItem` 过冲（临界阻尼、两段式速度继承不越中）、视觉 spring（±1.4px）、focus bringIntoView、`enterProgress`、末尾 `animateScrollBy(delta)`。

**修法**：`PlayerCoverFlow` 在焦点变化的重组 apply 阶段（layout 前）用 `SideEffect` 调 `reanchorBeforeFocusChange`：**仅 `newFocus < oldFocus`** 时锚点改到新目标、物理 scroll 不变 → 目标/旧焦点中心各向行进方向 +24px、**外围可见封面 0 位移**；右切保持旧逻辑；`snapScroll` 归位不预锚定；`|Δ|>6` 不预锚定；保留 `animateScrollToItem`。预锚定遇到旧动画仍在跑时（`didReanchor && wasScrolling`）等取消协程约 1 帧，避免新动画被取消后停住；慢速单步与右切无额外等待。

**Robolectric 逐帧（`PlayerQueueReboundGuardTest` 6 例 + 诊断探针 31 例，16ms/帧）**

| 场景 | 旧（0.1.1） | 新（0.1.2） |
| --- | --- | --- |
| 慢速 ← 5→4 | `-580 → -604 → -531 → … → 0`（先反向 24px） | `-580 → -556 → -485 → … → 0`；旧焦点 `0 → +24`；外围 `3/6/7` 位移 0 |
| 慢速 → 4→5 | `+580 → +556 → +485 → … → 0` | 逐帧一致；外围位移 0 |
| key 连按 ← 80/150/256/280/300/320/340ms（20 项中段 / 队尾 9→4 / 到 0） | 左每按一次 -24 | 每步 pre→post 均前进（如 `-941→-804`、`-1114→-929`）；无反向、无停住、final 全 0 |
| key 连按 → 80/150/300/320/340ms | 无反向 | 与旧逐帧一致；final 全 0 |
| 返回归位 `snapScroll` | — | f0 目标不可见、f1 直接 raw=0 居中，无预锚定帧 |
| 直接改状态 48ms/60ms 极快连按 | — | 首步 48ms 内未起滚（f3 起滚），靠后续/末步追平，final 0；无停住 |

**真机验证（0.1.2，1920×1080 小米电视，release + AOT）**

> 录屏为 damage-based：静止段不产帧、运动段 41–55fps（旧包 47–52fps）；下表为运动段逐帧模板追踪（540p 坐标，居中=480，×2=1080p）。

| 场景 | 0.1.1 旧包（问题） | 0.1.2 新包（复验） |
| --- | --- | --- |
| s1 慢速 ← ×1 | 目标 `190 → 178`（反向 -12@540p）；旧焦点 `480 → 468` | 目标 `190 → 202 → 303.5 → 403.5 → 451 → 476.5 → 479 → 480`；旧焦点 `480 → ~488.5 → 592 → … → 770`；外围 `0..46 / 635..879` 首帧不动 |
| s2 慢速 → ×1 | `769.9 → 757.9 → 656.5 → 509.2 → 483.5 → 481 → 480` | 同旧包单调无越中（`769.9 → 757.9 → 656.5 → 509.2 → 483.5 → 481 → 480`） |
| s3 快速 ← ×5（5×input，200–290ms） | 每拍先 -12 | 每拍目标 `190 → 202 → 303.5 → 403.5 → 470.5 → 480.5`；旧焦点先 +12 再右移；外围不动；无反向/越中 |
| s4 快速 → ×5（5×input，200–250ms） | 全程单调 | 每拍 `556.5 → 508 → 489.5 → 483 → 480`（±0.5）；末拍 `563.5 → 510 → 490 → 483.5 → 481.5 → 480.5`；外围不动；无反向/越中 |
| s5 burst ← ×5（单次 `input keyevent` 5 键） | 先 -12 再过渡 4–5 帧 | `209.5 → 427.5 → 473.6 → 477.6 → 479 → 480`；无反向/越中 |
| s6 burst → ×5 | 全程单调 | `563.5 → 510 → 490 → 483.5 → 481.5 → 480.5`；无反向/越中 |

- 结论：左切按下瞬间 `190→178 / 480→468` 的 24px 反向消失；左右慢速/连按/burst 均只向行进方向移动，最终停在 480±0.5（1080p 960±1；s4/s6 的 480.5 为 1px 布局取整差）；burst 仍有约 4–5 帧中间停顿（旧包也有，非反向）。
- 证据：`_work/queue-rebound/device/after/`（`raw/s1..s6*.mp4`、`logs/`、`out/*.json`、`findings.md`）；旧包证据 `_work/queue-rebound/device/raw|out/`（`findings.md` 对照）。

**测试**：提交态 `:app:testDebugUnitTest` **169 例 = 167 通过 + 2 跳过（NetworkSmokeTest / PlaybackSmokeTest 真实 NAS 冒烟）+ 0 失败**；新增 `PlayerQueueReboundGuardTest` 6/6；`PlayerQueueFlowTest` 1/1 未改。诊断探针 `PlayerQueueReboundProbeTest` 31 例不入库（源码与 trace 留 `_work/queue-rebound/robo/`）。含探针一轮 200 = 198 通过 + 2 跳过。

**产物与收尾**：`_work/apk/fnmusictv-0.1.2-release.apk`（24,452,499 bytes，SHA-256 `e3bd0ba82a7c35010048e5d28f72e9e5baa9a9d7047fe0ed11530f7f51f41926`，签名 `CN=fnmusictv`）；已安装电视并 AOT；`versionName=0.1.2` / `versionCode=3`。GitHub Release `v0.1.2`。验证完成后电视已休眠并断开 adb。

---

### 44.47 2026-12-26：播放页 60fps 根因：快应用透明悬浮窗 / 位置与波形接 vsync

**用户需求**：播放页 / 歌词达到 60fps（可接受 50 多帧），只在意效果、不担心功耗；允许接入 vsync 帧驱动，**明确禁止改动歌词辉光模糊与逐字歌词效果**。本轮另将「默认多开子 agent」写入 `AGENTS.md`，实际并行开 3 个子 agent：`frame-probe`（真机帧率 / 悬浮窗诊断）、`vsync-review`（静态审查）、`lyric-perf-analysis`（保效果渲染分析）。

**根因与证据**（小米电视 S Mini LED 85"，release + AOT，1920×1080@60Hz，10s `dumpsys gfxinfo`；无输入、播放中、控制条隐藏）

| 条件 | 包 | 帧数 / 10s | fps | jank | HWC 全屏层 | 备注 |
| --- | --- | --- | --- | --- | --- | --- |
| 悬浮窗在 | vsync 测试包 | 521–524 | 52.1–52.4 | 11.4–15.6% | CLIENT | — |
| 悬浮窗停 | vsync 测试包 | 602–603 | 60.2–60.3 | 0.17–0.33% | DEVICE | `SurfaceFlinger --latency` 中位 16.67ms / p90 16.92ms / max 17.27ms |
| 悬浮窗停 | 官方 0.1.2（`delay(16)`） | 601 | 60.1 | 0.33% | — | CPU p50 14ms |
| 悬浮窗停 | vsync 测试包，同曲《珊瑚海》 | 602 | 60.2 | 0.17% | — | CPU p50 14ms |
| 悬浮窗停 | vsync 测试包，逐字 + 译文长句《今天你要嫁给我》 | 603 | 60.3 | 0.17% | — | CPU p50 26ms；歌词效果无需改动 |

- 悬浮窗在时帧调度高度确定：`6×16.7ms + 1×33.3ms`（约 6/7 vsync ≈ 51.4fps），首页 / 资料库顶栏动画同样受影响；停掉后 `IntendedVsync` 主要 16.7ms，该节奏消失。
- 根因：`com.miui.hybrid.tv`（快应用服务框架，SYSTEM + UPDATED_SYSTEM_APP，uid 10023，进程 `:Launcher0`，pid 4920）的**完全透明悬浮窗**（`APPLICATION_OVERLAY`，520×200 @ (1370,30)）。它在顶层使飞牛音乐全屏层在 SurfaceFlinger 中只能走 `CLIENT`（GPU 合成），无法走 HWC `DEVICE`；force-stop 后恢复 `DEVICE`，播放页从约 52fps 恢复到 60.2fps。
- 出现时间：usage stats 显示 2026-12-25 17:33:00 `com.miui.hybrid.loading.TranslucentLoadingActivity$Launcher0` 曾 RESUMED，随后停止但窗口残留；不是开机自启。

**排除项**：显示 60.000004Hz / VSYNC 16666666ns / 无 frame rate override；动画缩放 0.5 / 1.0 / 0.0 都约 52fps（测后恢复 0.5）；热状态 0、CPU 已 1.39GHz 上限；battery saver off；无 screenrecord / media_projection；KeepFrames `InfiniteTransition` 也不是原因；MEMC=3、HomeGuard 无障碍未改；不是 `delay(16)` 造成；ui52（2026-12-22）历史 60.25fps 记录早于该悬浮窗。

**代码与测试**（版本 0.1.2 / versionCode 3 / ui80；源码改动**未提交**）

- 新增 `fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/FramePacing.kt`：`awaitNextFrame()`，release 走 `withFrameNanos`，debug 保留 16ms 定时以兼容 Robolectric（并注明 52fps 真因是电视悬浮窗）。
- `ui/player/SmoothPosition.kt`：播放中每个 vsync 更新位置，`LaunchedEffect(identity, durationMs, isPlaying)`；暂停不跑帧循环、恢复重新起锚；内部仍用 `SystemClock.uptimeMillis()` 计算时间。
- `ui/components/PlayingWaveform.kt`：播放 / 收回都改用 `awaitNextFrame()`。
- 未改 `PlayerLyrics` / `KaraokeLineText` / 辉光 / 模糊 / 逐字 / 翻译 / 版式。
- vsync 不是达到 60fps 的必要条件：悬浮窗停后官方 0.1.2（`delay(16)`）601 帧 / 60.1fps / jank 0.33%，vsync 测试包同曲 602 帧 / 60.2fps / jank 0.17%（两者 CPU p50 均 14ms）；逐字 + 译文长句《今天你要嫁给我》603 帧 / 60.3fps / jank 0.17% / p50 26ms，无需改动歌词效果。
- `:app:testDebugUnitTest` **169 例 = 167 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；release 构建通过。
- 测试包 `_work/apk/fnmusictv-0.1.2-vsync-test-2026-12-26.apk`，SHA-256 `53d9946829211e27fe4081c75b266dc7140dfc76f3bae591d8358d826372670c`（release / 0.1.2 / versionCode 3，已安装 + AOT）。

**最终电视状态 / 恢复**

- 电视 `192.168.6.182:5555`：播放页播放中（周杰伦《珊瑚海 (feat. 梁心颐)》，之后可能自然切歌），歌词开、控制条隐藏；已装 vsync 测试包；`com.miui.hybrid.tv` 保持停止（窗口 / 进程 / service 均空）；`animator_duration_scale=0.5`、`SAVE_MEMC_VALUE=3`、HomeGuard 无障碍原样。
- force-stop 后 30+ 分钟无自动重启；`am startservice` 从后台拉起受 Android 14 限制（`app is in background uid null`）；「打开快应用」可能再次拉起残留，复发时重复 force-stop；重启电视预计可清残留（未实际重启验证）。
- 关闭 / 核对悬浮窗：

```bash
adb -s 192.168.6.182:5555 shell am force-stop com.miui.hybrid.tv
adb -s 192.168.6.182:5555 shell "pidof com.miui.hybrid.tv; dumpsys window windows | grep -c com.miui.hybrid.tv"   # 0 / 0
```

- 不要用 `pm disable-user` 永久禁用该包（它是快应用运行框架，禁用后快应用功能不可用）；当前只是停掉残留窗口。

**用户确认（2026-12-26）**：用户复测后反馈「我测试没什么问题了」。

**交接 / 索引**：[`handoff-session-lyric-vsync-2026-12-26.md`](../.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md)；`CHANGELOG.md` 已有未发布条目，`README.md` 已知问题已加 P0 一行（指向本节）。

---

### 44.48 2026-12-26：ui81 队列封面流固定槽 + 全局焦点进度（过渡重叠 / 首帧跳变 / 卡顿）

**用户反馈**：手机慢动作录像看播放页右下角播放列表左右滚动时「有一点重叠」，而且现在卡卡的。

**根因**

- **几何（重叠）**：ui79 后焦点槽宽按最终态 588 / 540 立即切换、视觉缩放仍走 spring。焦点切换过渡帧里旧聚焦封面仍按 1.09×（588.6px）绘制，却已落入 540 槽；在反行进方向，旧聚焦槽与邻 540 槽中心距 540+16 = **556**，半宽和 294.3+270 = **564.3** → 重叠约 **8.3px**（16.7ms 约 6.4px、33.3ms 约 2.3px，约 41.5ms 后消失）。快速连按 / 反向时多个旧焦点同时处于该状态，理论最多约 **32.6px**。与封面加载无关（MockData 占位色块同样复现）。
- **卡顿 / 跳变**：ui80 在 `SideEffect` 里调 `reanchorBeforeFocusChange`（`requestScrollToItem` 重锚）并等待旧动画取消，每次左切多约 1 帧、左右手感不一致；槽宽立即切换又保留了 **24px 首帧跳变**；滚动 spring（默认 1500）、视觉缩放 spring（700, 0.75）互不同步。
- **多余布局**：旧实现每按一次要改槽宽并重新测量；若把平移 / 标签下移放 `.offset {}` 或 `drawWithContent`，又会每帧重排或重录内容。

**修法**（`ui/player/PlayerQueueFlow.kt`）

- 所有槽宽固定 **540**、间距固定 **16**，`contentPadding` 690；`animateScrollToItem(target)` 的目标 offset 不再随焦点变化。
- 全局连续焦点位置 `focusPosition`（`Animatable`，初值 = 当前浏览项；spring damping 0.75 / stiffness 700）。对每个条目：平移 = `24 × clamp(i − f, −1, 1)`，缩放 = `1 + 0.09 × clamp(1 − |i − f|, 0, 1)`；相邻项间隙恒 ≈ **15.7px**（540×1.09 = 588.6 比 588 多 0.6），任意中断 / 快速反向都不会压住。
- 平移与标签下移改用 `graphicsLayer` 层属性（取代槽宽重排 / `.offset{}`），不每帧重排、不重录文字 / 封面。
- 删除 `reanchorBeforeFocusChange` / `waitForScrollCancelRef` 及 `SideEffect`；左右翻页统一走 `animateScrollToItem`，不再分左右策略。
- 返回归位 `snapScroll`：滚动仍瞬时居中，同时 `focusPosition.snapTo(target)`（缩放与平移同帧到位）；首次进场同理不产生跳变。
- 方向键事件里预取前进方向 2 张封面（URL `FnHttp.coverUrl(..., 1000)` + `COVER_TARGET_PX = 640`，与 `Cover` 同一缓存 key；事件回调不触发重组）。

**回归测试**

- 新增 `PlayerQueueOverlapTest`（Robolectric + Compose test clock，真实渲染到白底，y=260 扫描）：单段宽 ≤610 判重叠、停稳间隙 12–20、焦点段中心 960±2；覆盖初始、6 次左右切换（每步 50 帧）、3 帧反向、32ms 5→5 连按、`snapScroll` 归位。已验证旧实现失败（转到 5 第 1 帧出现 110..1230、1121px 合并段），新实现通过。
- `PlayerQueueReboundGuardTest` 6 例改为断言槽宽恒 540、首帧所有可见项不反向、目标单调 / 不越中 / 精确居中、连按中间步推进；`PlayerQueueFlowTest` 1 例保留。
- 全量 `:app:testDebugUnitTest`：**170 例 = 168 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。

**真机**（小米电视 S Mini LED 85"，1920×1080@60Hz，release + AOT，`com.miui.hybrid.tv` 保持停止、HWC DEVICE）

- 测试包 `_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk`（release、versionName 0.1.2、versionCode 3；24,452,499 bytes；SHA-256 `121b0f4ddcbbe49e6b7f872a06266428b7528ef6f354e67d94075fed9cfdcde4`）；已安装同一 SHA 并 AOT `status=speed`。
- 慢速序列 5→+5←（0.6s 间隔，队列「为你精选」）：`gfxinfo` total 585 帧、janky 1（0.17%）、Slow UI 0、Slow draw 1；停稳截图 `final2-after-5r5l.png` 焦点封面中心 960、相邻视觉间隙约 16px。
- 快速序列 5→+5←（连续 `input keyevent`，无间隔 sleep）：total 163 帧、janky 6（3.68%）、Slow UI 6、Slow draw 5；相对旧实现不再有 8.3–32.6px 重叠（像素单测覆盖）；快速连按仍有少量 33ms 帧。
- 按键走查：队列初开当前曲居中（`final-queue2.png`）；→×3 后第 4 首居中（`final-queue-right3.png`）；返回第一下瞬时回当前曲并居中（`final-queue-back1.png`）；第二下回播放页、焦点落队列按钮（`final-queue-back2.png`）。
- 设备侧未做 120/240fps 手机慢动作复录（只有 60fps screenrecord），请用户用手机慢动作复验过渡帧。
- **电视状态**：播放页队列封面流打开（「为你精选」、当前曲 Express 999，播放中）；测试包 SHA 同上。**未提交、未发版**；`dist/` 正式包仍为 0.1.2 / ui80（`e3bd0ba8…f41926`）；前一轮 vsync 改动仍未提交。本测试包同时包含前一轮未发布的 vsync 改动（`FramePacing.kt` 等）。
- 交接：[`handoff-session-queue-geometry-2026-12-26.md`](../.dsh-handoff/handoff-session-queue-geometry-2026-12-26.md)。

---

### 44.49 2026-12-26：在线歌词脚本校验（韩文 / 日文）与酷狗候选选择（防中文空耳）

**背景 / 问题**

- SISTAR《바빠》（《Give It To Me》第 4 首）在电视端显示中文「空耳」歌词；服务端 `LYRICS` 是正确 Apple TTML（韩文原文 + `zh-Hans` 译文），曲库 `lyric/list` 也只有这一条正确候选。问题在 TV 端在线歌词（酷狗 KRC）覆盖了服务端行级歌词。
- 日文歌存在同类路径：服务端只有行级日文、在线源命中中文空耳 / 无假名歌词时，旧的混合优先级也会用在线覆盖服务端。

**根因 / 数据**

- 酷狗歌词候选原选择顺序是「时长差最小 → score 降序」。独立查询 `SISTAR - 바빠 (Bad Boy)`（`duration=211504`，hash `57405D76…`）返回 20 个候选：
  - `22838694`：duration 211462（差 42ms），**score 60**，韩文原词；
  - `15920686`（排第 20）：duration 211513（差 9ms），**score 10**，中文空耳。
  旧逻辑选中空耳；新逻辑先筛 ±5s、再按 score 降序、时长差升序，选中 `22838694`。
- 日文不能只检查汉字（与中文重叠），必须检查假名：服务端有平/片假名而在线歌词无假名时视为错配。`hasKana` 覆盖 `U+3040..U+30FF`、`U+31F0..U+31FF`、`U+FF66..U+FF9D`。

**修法**（`data/OnlineLyrics.kt`）

- 新增 `chooseKugouLyricCandidate()`：先保留 duration 与目标差 ≤ 5s 的候选（无相近候选时退回全量），再按 score 降序、时长差升序；`KugouLyricCandidate` 由 `private` 改 `internal` 供单测。
- `chooseLyrics()` 增加 `isScriptMismatched()`：服务端有韩文而在线无韩文（`hasHangul`），或服务端有假名而在线无假名（`hasKana`）时，不使用在线逐字歌词，保留服务端；其余维持原有混合 C 优先级（服务端逐字 > 在线逐字（若脚本一致）> 服务端行级 > 在线）。

**单测**

- `LyricsSourcePriorityTest` 5 → **9 例**：新增 `serverKoreanLyricsStayOverOnlinePhoneticLyrics`、`kugouCandidatePrefersHigherScoreOverCloserDuration`、`serverJapaneseLyricsStayOverOnlinePhoneticLyrics`、`japaneseKanaOnlineStillUpgradesLineLevelServer`。
- 全量 `:app:testDebugUnitTest`：**174 例 = 172 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。

**测试歌曲：Vaundy《踊り子》**

- 本机曲库文件：`/vol2/1000/intel/music/Vaundy - 踊り子.flac`（230.1s；FLAC `LYRICS` 标签是日文原文 + 中文译文行级 LRC）。
- 独立查询：Kugou 歌曲搜索命中 `Vaundy - 踊り子`（230s），歌词候选 10 个；最高 score 候选 `312203000`（230000ms，score 60）含 534 个假名，其他候选也都有假名；未出现中文空耳候选。网易云搜索到 `1888864514`，无 YRC，只有行级 LRC + 正确 tlyric。
- 真机：搜索 Vaundy → 歌手页 → 播放《踊り子》；播放页显示日文原文 + 中文译文，无空耳（`_work/queue-opt/jp-player-3.png`）。该曲验证的是「正确的日文假名在线歌词仍可升级、没有被误拦」；「无假名中文空耳被拒绝」由同歌第一句的 `serverJapaneseLyricsStayOverOnlinePhoneticLyrics` 单测覆盖。
- 本轮未对 SISTAR《바빠》另做真机复测。

**产物 / 状态**

- 测试包 `_work/apk/fnmusictv-0.1.2-lyric-jp-fix-2026-12-26.apk`（release、versionCode 3 / versionName 0.1.2，24,452,499 bytes，SHA-256 `d3db90acb07a95122488c9779e9b24239f0da2dcdc564455db79f7c1ab2e4a3e`）；已装电视并 AOT。
- 该包同时包含前序未提交的 queue-flow（ui81）与 vsync 改动。
- **未提交、未发版**；`dist/` 正式包仍是 0.1.2 / ui80。
- 交接：[`handoff-session-lyric-script-2026-12-26.md`](../.dsh-handoff/handoff-session-lyric-script-2026-12-26.md)。原「下歌会话」的整理：[`_work/lyric-kugou-fix-2026-12-26.md`](../_work/lyric-kugou-fix-2026-12-26.md)（韩文部分）。

### 44.50 2026-12-26：打开专辑过渡页背景压暗（白 / 亮封面不再白底白字 / 晃眼）

> **状态注记（2026-12-28 补）**：本节记录的是 2026-12-26 当轮的 `backdropColor` 暗暖褐取色方案，**已被 2026-12-28 的 `a3f87f3`「色相簇并保留色相」方案取代**（见 44.52）；取色代码已于 `a3f87f3` 本地提交，**不再是「源码未提交」**。以下真机数字与 177 例口径均为当时实测，保留不改。

**用户反馈**

- 打开专辑时的全屏专辑名展示底色明度太高，晃眼睛；白色专辑封面有时会变成白色背景 + 白色文字，可读性差。

**根因**

- `AlbumSplash` 直接用 `ArtworkTone.themeColor` 的封面主色铺满整屏，未做任何压暗；封面为白色 / 浅色时主色接近白色，而居中专辑名是固定 72sp 白色，于是出现白底白字与整屏发亮。专辑详情页本来已有压暗逻辑，过渡页没有复用。

**修法**

- 把专辑详情页的 `albumBackdropColor` 抽到 `ui/components/ArtworkTone.kt` 的 `backdropColor`（向 `#6B5646` 混 55% → S 0.16–0.30 / V 0.28–0.36；兜底 `AlbumBackdropFallback = #574A3E`），专辑详情页 `AlbumScreen.kt` 与过渡页 `AlbumSplash.kt` 共用。
- `AlbumSplash` 背景改为 `splash.tint?.let(ArtworkTone::backdropColor) ?: ArtworkTone.AlbumBackdropFallback`；标题仍为 72sp Bold 白，时间轴、淡入淡出、5s 兜底、返回清除、不消费按键等行为不变。

**验证**

- 单测：新增 `AlbumBackdropColorTest` 3 例（白封面不发白且白字对比度 ≥ 7:1、浅黄 / 浅粉 / 浅蓝 / 亮红 / 亮绿均被压到暗色、兜底底色可读）；全量 `:app:testDebugUnitTest` **177 例 = 175 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。
- 真机（1920×1080 小米电视，release + AOT）：资料库 → 专辑：
  - 亮粉封面《讨好自己》：过渡页纯色 `#5C4047`、详情页 `#5B3F46`，白字清晰（`_work/tv-shots/album-splash/06-splash-pink.png` / `07-detail-pink.png`）；
  - 白 / 浅色封面《迷 (Remastered 2019)》：过渡页 `#5C524D`、详情页 `#5B514C`，不再白底白字（`12-splash-white.png` / `13-detail-white.png`）；
  - 过渡页与详情页背景色基本一致，淡出无跳色。
- 测试包：`_work/apk/fnmusictv-0.1.2-album-splash-tone-2026-12-26.apk`（release、versionCode 3 / versionName 0.1.2，24,452,499 bytes，SHA-256 `0c99902c66e889a95380ef8c9feddcba26bc35783291f5e70590923eab5662d3`）；包含前序未提交的 vsync / ui81 / ui82 改动；已装电视并 AOT。
- **未提交、未发版**（2026-12-26 当时状态；取色代码后于 2026-12-28 以 `a3f87f3` 提交并改为色相簇方案，见 44.52）；`dist/` 正式包仍是 0.1.2 / ui80。
- 交接：[`handoff-session-album-splash-tone-2026-12-26.md`](../.dsh-handoff/handoff-session-album-splash-tone-2026-12-26.md)。

### 44.51 2026-12-26：过渡页与专辑详情页统一取色（永远同色）

> **状态注记（2026-12-28 补）**：本节记录的是 2026-12-26 当轮的「`albumBackdropColor` 同源取色 + 同一个纵向渐变」方案；**取色算法已由 2026-12-28 的 `a3f87f3`「色相簇并保留色相」取代**（见 44.52）；取色代码已于 `a3f87f3` 本地提交，**不再是「源码未提交」**。同源封面尺寸 / 缓存键（1000px / 740）与同一纵向渐变仍沿用；以下真机状态（当时未做视觉复验）保留不改。

**用户要求**

- 「我希望过渡页和详情页永远同色。」44.50 后发现《完美世界》在电视上过渡页 `#473E35`、详情页 `#5B524C` 不同色；44.50 记录里「背景色基本一致」只对白封面 / 亮粉封面成立。

**根因**

- 过渡页请求 `size=96`、解码目标 96（1200→75×75）；详情页请求 `size=1000`、解码目标 740（1200→600×600）。同一张封面在 32×32 直方图里，不同尺寸会选中不同的色块（白边 vs 深色主体）。
- 另外过渡页是纯色，详情页是顶部原色 + 底部暗 10% 的纵向渐变。

**修法**

- `ArtworkTone` 新增 `albumBackdropColor(bitmap)`（主色 / 亮部平均色 → 压暗）和 `albumBackdropBrush(color)`（顶部原色、底部暗 10% 的纵向渐变）；过渡页与详情页共用。
- `AlbumMetrics.COVER_URL_SIZE = 1000`；过渡页取色与专辑详情页封面 / 背景统一用 `size=1000` + `COVER_TARGET_PX = 740`，共用 `CoverLoader` 缓存键。
- `AppViewModel.openAlbum` 的 `AlbumSplash.tint` 直接存最终整屏底色；若摘要与详情的封面 id 不一致，详情返回后用详情封面再取一次（请求序号防过期）。`AlbumSplash` 不再二次压暗，背景改为与详情页相同的纵向渐变。
- 过渡页 `tint` 语义从「封面主色」改为「最终整屏底色」；取不到时兜底 `#574A3E`。

**验证**

- 全量 `:app:testDebugUnitTest`：**177 例 = 175 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。
- 测试包：`_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk`（release、0.1.2，24,452,499 bytes，SHA-256 `aa773e6f818aae18862ec1081f1021fac0a67ee43bc3dd06d867c1551174a158`）；已装电视并 AOT。
- **真机视觉复验未做**：安装时电视正在播放别的 App，未再操作电视；需打开《完美世界》等封面确认两处底色一致。
- **未提交、未发版**（2026-12-26 当时状态；取色代码后于 2026-12-28 以 `a3f87f3` 提交并改为色相簇方案，见 44.52）；`dist/` 正式包仍是 0.1.2 / ui80。
- 交接：[`handoff-session-album-splash-same-color-2026-12-26.md`](../.dsh-handoff/handoff-session-album-splash-same-color-2026-12-26.md)。

### 44.52 2026-12-28：专辑过渡页 / 详情页取色改为「色相簇并保留色相」（`a3f87f3`；取代 44.50 / 44.51）

**状态**：已提交本地 main `a3f87f3`（2026-12-28 15:41，未 push），**不再是「源码未提交」**。本节取代 44.50 的 `backdropColor`（向暖褐混 55% 压暗）与 44.51 的「`albumBackdropColor` 同源取色 + 同色渐变」；44.50 / 44.51 的旧真机数字只作历史，不代表当前效果。正式包仍 0.1.2 / ui80，未发新版。

**当前实现**（`ui/components/ArtworkTone.kt`、`ui/screens/AlbumScreen.kt`、`ui/screens/AlbumSplash.kt`、`ui/AppViewModel.kt`、`ui/screens/PlaylistScreen.kt`）

- 32×32 采样，先剔除白 / 黑 / 灰（低彩）像素；按 **15° 色相 × 3 个明度档**聚合为色相簇，不再只看单个 RGB 桶。
- 彩色候选按「面积 × 平均饱和度^1.5 × 平均明度^0.25 × 色相偏好」加权；色相偏好红 / 黄 / 绿 / 粉较高，橙 / 棕 / 肤色明显降权。
- 选中主簇后**保留色相压暗**：与暖褐锚点混 10%（低饱和黄 / 橄榄色混 5%），再限制饱和度 / 明度区间并把 HSV 的 S、V 各 ×1.2。
- 灰阶封面或强彩像素不足 4% 时走中性兜底 `AlbumBackdropFallback = #5C5853`（旧方案兜底为暖褐 `#574A3E`）。
- 过渡页与详情页共用同一结果：都用 `AlbumMetrics.COVER_URL_SIZE = 1000` / `COVER_TARGET_PX = 740` 的同一张封面与 `CoverLoader` 缓存键、同一个 `ArtworkTone.albumBackdropColor`；背景仍为顶部原色 → 底部暗 10% 的纵向渐变（`albumBackdropBrush`）。
- `AlbumSplash.tint` 直接存最终整屏底色；若摘要与详情的封面 id 不一致，详情返回后用详情封面再取一次（请求序号防过期）；取不到时兜底 `#5C5853`。

**测试**

- `AlbumBackdropColorTest` **9 例**（较 44.50 的 3 例扩充）：白 / 灰封面走中性底（`whiteAndGrayCoversUseNeutralBackdrop`）、白底中的彩色不被白抢（`whiteBackgroundIsNotPickedWhenAColorIsPresent`）、高饱和天蓝胜过橄榄（`highSaturationSkyBlueBeatsOliveField`）、肤色让位青色（`skinToneIsDownweightedInFavorOfTeal`）、强彩不足保持中性（`strongColorThresholdKeepsMostlyNeutralCoverNeutral`）、透明像素不计数（`transparentPixelsAreNotCounted`）、低饱和黄保留更多黄（`lowSaturationYellowKeepsMoreYellow`）、亮封面可读不发亮（`brightCoversStayReadableAndNotTooLight`）、兜底底色够暗（`fallbackBackdropIsDarkEnoughForWhiteTitle`）。
- 全量当前 `:app:testDebugUnitTest`：**190 例 = 188 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败 / 0 错误**（2026-12-28 22:13，40 个测试类）；`a3f87f3` 提交时记为 183 例 = 181 通过 + 2 跳过。

**真机视觉复验**

- **未找到记录**。`a3f87f3` 之后（含 2026-12-29 的 44.55）没有针对色相簇取色的真机截图 / 录屏 / 报告；「过渡页与详情页同色、白封面不发白」当前只有源码、commit 与单测佐证，**未真机复验**。44.50 / 44.51 的旧取色真机值（`#5C524D` / `#5B514C` 等）不能当作当前效果。
- 另存在测试包 `_work/apk/fnmusictv-0.1.2-album-color-2026-12-28.apk`（2026-12-28 15:47 构建，SHA-256 `ef877dc3…31e6`），但同样未找到安装后的真机截图 / 报告 / 日志。
- 待办：打开白 / 亮封面与《完美世界》等彩封面，对比过渡页与详情页底色是否一致、文字是否可读。

**产物 / 状态**：最新测试包见 44.66 补充（`_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`，SHA-256 `5360cfe7…0f55`，含 `ac224fe` + `fa17a0e` + 全部已提交改动）；`dist/` 正式包仍 0.1.2 / ui80（`e3bd0ba8…f41926`）。

### 44.53 2026-12-28：播放页暂停时底部控制条常显（`b0fb185` / `b6bbbe5`）

**状态**：`b0fb185`（2026-12-28 16:12）实现、`b6bbbe5`（16:14）补离线回归；均已本地 main 提交，未 push。正式包仍 0.1.2 / ui80，未发新版。

**行为**

- 暂停时（包括进入播放页时尚未播放）底部控制条立即展开并常显，不再按 5s 无操作自动收起；播放结束 / 媒体键等外部暂停也走同一路径。
- 恢复播放后重新按 5s 自动收起；增益胶囊仍按 3s 自动收回（暂停时到点只收增益胶囊，控制条保留）。
- 暂停时按返回直接关闭播放页；播放中按返回仍先收起控制条（再按才关闭）。「增益胶囊 → 封面流 → 控制条 → 关闭」的既有返回分层不变。

**测试**：`PlayerPauseChromeTest` **2 例**：`pausedChromeShowsImmediatelyAndStaysVisible`（暂停后 500ms 控制条已显示；继续推进 10s 仍显示）、`resumeRestoresFiveSecondAutoHide`（播放中 5s 后自动收起；暂停再恢复后重新按 5s 计时）。全量当前 190 例 = 188 通过 + 2 跳过。

**真机**（`_work/apk/verify-pause/`，2026-12-28 17:53–17:56；仅截图，未找到独立文字报告）

- 关键证据链：`14-reopen-player.png` → `15-paused-plus10s.png`（暂停 10s 后底部控制条、进度条、右侧圆钮与歌词 / 队列胶囊仍在）→ `16-resumed.png`（恢复播放）→ `17-resumed-after8s.png`（恢复 8s 后控制条已收起；精确 5s 边界由单测覆盖）→ `18-back-while-paused.png`（暂停按返回回首页）。
- 播放中返回先收起控制条、增益胶囊 3s 两项目前只有源码 / 既有逻辑与单测覆盖，`verify-pause/` 未见对应截图。
- 目录中 `06` / `07` 为播放态过程截图（`06` 控制条可见、`07` 已隐藏），`12` / `13` 与 `18` 同为首页截图；不作为暂停常显证据。

### 44.54 2026-12-28：歌手页默认版式重做 + 边界 / 背景 / 回弹修复（`68a7d4f`、`f1d1484`、`2b11fda`、`cdf2854`）

**状态**：2026-12-28 本地 main 提交链 `68a7d4f`（20:44 版式重做）→ `f1d1484`（21:06 遮罩跟随）→ `2b11fda`（21:48 横排边距 + 预烘焙背景）→ `cdf2854`（22:13 当前 HEAD，上翻回弹 + 代表专辑起模糊压暗）；均未 push。正式包仍 0.1.2 / ui80，未发新版。

**提交链与取代关系**：**`f1d1484` 的「遮罩跟随内容滚动」已被 `cdf2854` 的「顶部固定清晰写真 + 进入代表专辑及以下切换为模糊压暗」取代，不是当前行为**；当前设计以 `cdf2854` 为准。

**当前最终行为**

- 标题行：`Spacer 572` + 横向 padding 80 的 Row（播放圆钮 68、艺人名 76 Bold、收藏 / 更多两个占位圆钮 68、两圆钮间距 22、右边距 80）+ `Spacer 18`；默认焦点在播放圆钮。
- 歌曲排行：最多 **14 首**，按列优先排成 **2 行**横向滚动（每列上下两首，↑↓ 在同列切换）；气泡槽 560×112，聚焦只缩放绘制到 610×122（1.089×），行列间距 40、左边距 80、LazyRow 上下内边距 5。
- 代表专辑：标题 x=80；两张大卡 1210×600、间距 20、左边距 60（padding 在 horizontalScroll 外层，焦点回到最左卡仍保持 60）；陶喆固定《黑色柳丁》《I'm O.K.》，其他歌手仍按 Apple Music 编辑手记逻辑。
- 专辑：标题 x=80；LazyRow 卡片 320×320、间距 40、左右 padding 80；聚焦缩放 1.06×；横向焦点滚动改为保左右 80 安全区的「刚好露出」。
- 背景：**固定整屏写真**（不随内容平移）。默认顶部（焦点在播放 / 歌曲排行、滚动位置 0）为清晰写真 + 静态竖向压暗渐变（顶部透明 → 底部 `0xD9`，按实际屏幕高度生成）；焦点进入「代表专辑」及以下（页面滚离顶部）时 220ms 交叉淡入到预模糊 + 整体压暗版本（低分辨率 320px、两遍盒式模糊半径 8、RGB 统一 ×0.30）；回到歌曲排行 / 顶部恢复清晰（**2026-12-29 44.56 已改为焦点区间触发 + 600ms，本机约 300ms**）。不使用 `RenderEffect` 实时模糊，预模糊位图按封面 URL 缓存。
- 纵向焦点：焦点进入代表专辑时直接动画到最终锚点（歌曲排行第二行顶 ≈15px，代表专辑标题 + 600 高卡片完整可见）；从专辑行上翻代表专辑不再先跳到排行顶部再滑 142px 的回弹；焦点回到歌曲排行时滚回顶部。
- 横向缺陷修复：歌曲列 / 代表专辑 / 专辑卡焦点回到最左时不再吃掉左内边距（回归 `horizontalRevealKeepsAlbumMargins`）。
- 区块移除：歌手页的「最新发行」「热门歌曲」「音乐视频」已移除；旧 `ArtistAlbumEntry.Latest` 快照无目标，按消费处理；返回还原机制仍保留（代表专辑 / 底部专辑横排）。

**测试**

- `ArtistPageLayoutTest` **5 例**：`defaultLayoutGeometryAndScrollAnchors`（默认几何与锚点）、`focusKeyInputSmoke`（焦点按键冒烟）、`taoZheFeaturedAlbumsArePinned`（陶喆固定代表专辑）、`artistRankedTracksUsesPlayCountSnapshotAndCapsAt14`（14 首上限与排序）、`horizontalRevealKeepsAlbumMargins`（横排左右边距回归）。
- 注：`focusKeyInputSmoke` 在 Robolectric 下受 clickable-only 焦点树限制（`_work/artist-page/new-artist-focus-smoke.txt`：默认焦点 / 同列上下 / 锚点滚动仍需真机验证）；本轮真机以 `verify-artist/`、`verify-artist-bug/` 截图核对。
- 离屏几何 `_work/artist-page/new-artist-metrics.txt`（2026-12-28 22:12）：`最新发行/热门歌曲/音乐视频=absent`；圆钮 68 / 间距 22 / 右 80；歌曲列 x=80 / 680 / 1280、14 首；锚点滚动后 row2 top=15、代表专辑左卡 x=60。
- 全量当前 190 例 = 188 通过 + 2 跳过。

**真机证据**

- `_work/apk/verify-artist/`（2026-12-28 20:57–21:02，重做初版）：`10-new-default.png`（清晰写真 + 2 行歌曲 + 68 圆钮）、`11-new-featured.png`、`12-new-backtop.png`（回顶恢复清晰）、`16-up-title.png` 等。
- `_work/apk/verify-artist-bug/`（21:11–22:15，边界 / 回弹 / 背景修复轮）：`final-taotao-default.png`（21:46 最终默认页）、`final-album-left.png` / `final-album-back-first.png`（21:46–21:47 专辑横排回最左仍保左边距 80）、`backdrop-default-sharp.png` / `backdrop-song-sharp.png`（22:15 清晰 + 静态渐变）、`backdrop-featured-blur.png`（代表专辑焦点：第二行歌曲、代表专辑标题与 600 高卡片在视口内，背景已切到模糊压暗）、`backdrop-album-blur.png`（专辑行、模糊压暗、第一张卡 x≈80）。
- 两目录只有截图 / `framestats.txt`，未找到独立文字报告或连续录屏；「上翻无回弹」由 `cdf2854` 代码、`ArtistPageLayoutTest` 锚点与 `backdrop-featured-blur.png` 最终锚点佐证，未找到逐帧录屏记录。
- 旧记录注记：44.32 中「最新发行」卡片的返回还原入口已随新布局移除（该节已加注）；代表专辑 / 底部专辑横排返回还原仍在，但 44.32 的四组真机（含最新发行）为 2026-12-22 旧布局记录，未在本轮重测。

### 44.55 2026-12-29：vsync / 队列 / 歌词真机复测（当时未提交；测试包 `2ebe976f…`）

**状态**：本轮复测的是含三组改动但当时仍未提交的测试包；**这三组源码已于 2026-12-29 本地补提交（vsync `9586709` / 队列 `bd5963e` / 歌词 `9588a70`，未 push）**；正式包仍 0.1.2 / ui80（`e3bd0ba8…f41926`），未发新版。

**环境 / 包**：小米电视 S Mini LED 85"（1920×1080@60Hz）；`_work/apk/fnmusictv-0.1.2-artist-blur-2026-12-28.apk`（release / 0.1.2 / versionCode 3，SHA-256 `2ebe976fd4a98ffc184baa09762fe4c4681220db896d43eac2c840d21a8159a4`），设备内 SHA 一致、AOT `status=speed`；全程媒体音量 0（每步前后 `STREAM_MUSIC streamVolume:0`）；`com.miui.hybrid.tv` 窗口数 0；app PID 6556 未重启；测试结束时停在播放页暂停、IU 曲进度 0:43，并用 POWER 关屏。未重装、未清数据、未改源码、未改系统设置。

- **队列（PASS）**：打开即当前曲居中（封面中心 x=960，相邻封面间隙 14–16px）；慢速 5→+5← 干净测量 461 帧 / 7.697s = **59.9fps**、janky 2（0.43%）、Missed Vsync 0；快速 RIGHT×5 101 帧 / 1.679s = **60.2fps**、janky 1，LEFT×5 102 帧 / 1.706s = **59.8fps**、janky 0；逐帧扫描 1773 个相邻间距样本全部 ≥10px@1080p（≥5px@540p），无合并 / 重叠 / 回弹；两段式返回 PASS（队列内 RIGHT×3 → BACK 归位当前曲且仍在队列 → BACK 回播放页、焦点落队列按钮）；从队列 OK 选第 7 首 IU《Voice Mail (Korean Ver) [Bonus Track]》切歌成功。
- **歌词（PASS）**：Vaundy《踊り子》显示日文假名原文 + 中文译文（`[Lyrics] 踊り子 - Vaundy: lines=52 worded=true translated=true`）；IU《Voice Mail (Korean Ver) [Bonus Track]》显示韩文原文、非中文空耳（`lines=35 worded=true translated=false`，该曲源无译文）；SISTAR《바빠》本轮未单独真机复测（防空耳逻辑由既有 `LyricsSourcePriorityTest` 覆盖）。
- **vsync / 帧节奏（PASS）**：预热后干净 10s **604 帧 / 60.1fps、janky 0**（`gfxinfo-player-10s-b.txt`）；首次刚进页 / 歌词加载窗口 586 帧 / 58.2fps、janky 19（3.24%）；`SurfaceFlinger --latency`（126 个帧间隔）中位 **16.648ms** / p90 16.905ms / max 17.317ms。
- **稳定性**：无 `FATAL EXCEPTION` / `ANR in` / `Skipped N frames`；app PID 未重启；`com.miui.hybrid.tv` 窗口数 0。
- **既有观察（不属未提交改动，本轮未修）**：IU 长曲名在播放页左列右侧被裁断（显示到 `[Bonus Track`，无省略号），第二行歌手贴近下边缘；`PlayerTitleRow.kt` 的既有长标题适配问题。
- **证据**：`_work/apk/verify-uncommitted-2026-12-29/REPORT.md`；录屏 `queue-flow.mp4`（960×540，10.03s）与 `player-playback-10s.mp4`；`contact-sheet-queue.png` / `contact-sheet-player-playback.png`；`gfxinfo-player-10s*.txt`、`gfxinfo-queue-*.txt`、`sf-latency-player.txt`、`queue-frame-analysis.txt`；截图 `08/09`（Vaundy 日文 + 中文）、`21`（队列当前曲居中）、`22–26`（慢速 / 快速切换）、`27–29`（两段式返回）、`35/36/38/39`（IU 韩文 + 最终暂停）。
- **结论**：vsync / 队列 / 歌词三组改动在当前测试包上真机通过、无回归；**代码已于 2026-12-29 补提交（见上），正式包仍 0.1.2 / ui80**。

### 44.56 2026-12-29：歌手页背景「模糊 → 清晰」过渡修复（焦点区间 + 600ms，`2e9821d`）

**问题**：真机从「代表专辑」按上离开时，作为整屏背景的歌手写真从预模糊压暗版切回清晰版很突兀、不够顺滑。

**根因**：
- `ArtistBackdrop` 的模糊开关以滚动位置判定（`firstVisibleItemIndex > 0 || offset > 0`）；按上回歌曲排行时页面先 `animateScrollToItem(0)` 滚回顶部，**滚到 0 才开始淡出**，滚动全程背景仍是模糊。旧录屏（`return-fade-before-540p.mp4`）帧分析：淡出 2.074→2.157s，可见变化仅约 **83ms**。
- `ARTIST_BACKDROP_FADE_MS = 220`，而本机 `settings get global animator_duration_scale = 0.5`，Compose 动画实际约 110ms。

**修法**（`ArtistScreen.kt`，提交 `2e9821d`）：
- 改用焦点区间状态 `backdropBlur: MutableState<Boolean>`：代表专辑卡（`focusFeaturedCard`）/ 专辑横排卡（`AlbumLazyRow.onFocused`）聚焦置 `true`；歌曲卡（`focusSongCard`）、播放 / 收藏 / 更多圆钮聚焦置 `false`；初始值按返回快照滚动位置取，避免从专辑页返回闪一帧清晰背景。
- `ArtistBackdrop(coverId, blurZone: State<Boolean>)` 不再读 `scroll`；焦点一离开代表专辑（落到歌曲卡）即开始淡出，与 `animateScrollToItem(0)` 回顶滚动**同时进行**。
- `ARTIST_BACKDROP_FADE_MS` 220→**600ms**（本机 0.5 缩放实际约 300ms）；反向进入代表专辑仍由 `focusFeaturedCard` 置 true，淡入与锚点滚动同时；专辑行保持模糊。
- 模糊底图 320px / 两遍盒式半径 8 / RGB×0.30 / 清晰层静态渐变 / 纵向锚点均未改。

**验证**：
- 单测 `:app:testDebugUnitTest` **190 例 = 188 通过 + 2 例真实 NAS 冒烟跳过，0 失败**（`ArtistPageLayoutTest` 5 例通过）。
- APK `_work/apk/fnmusictv-0.1.2-artist-fade-2026-12-29.apk`，24,468,883 bytes，SHA-256 `b472730f9de9ba1172e2f600eca92ae50e402de4af2631b899d535b2a7326b21`；已装电视 + AOT `status=speed`；全程媒体音量 0。
- 真机（陶喆页）：`01-featured-state.png`（代表专辑左卡聚焦，模糊压暗）→ 按上 → `02-after-up-song-focus.png`（默认顶部、二十二聚焦、背景清晰）；新录屏 `return-fade-540p.mp4` 帧分析淡出 2.044→2.260s（约 **216ms 可见变化 / 动画约 300ms**，旧版约 83ms）。临时插桩（与最终代码仅差日志）`fade-timing-log-diagnostic-build.txt`：`focusSongCard 22.215` → `blurActive=false 22.233` → `progress` 22.263→22.547（约 284ms），证明淡出在焦点离开代表专辑时即开始，不等滚到顶部。
- 反方向：从歌曲 二十二 按 ↓ 回代表专辑，`03-featured-state-again.png` 与 `01` sha256 相同（`265ca90f…`），`enter-blur-540p.mp4` 背景正常切回模糊压暗。
- 证据目录：`_work/apk/verify-artist-fade-2026-12-29/`（`REPORT.md` / 前后录屏 / 帧分析 / 截图）。**未改**顶部圆钮聚焦态、代表专辑未聚焦压暗、专辑行 1.15×、右余量等其余参考差异。若系统动画缩放恢复 1.0，淡入淡出为 600ms。


### 44.57 2026-12-29：歌手页 1→9 参考差异收口（`de5169b`，附演示视频）

**口径 / 范围**：按 `_work/screenshots/2026-12-28/jpg/` **文件名 1→9 顺序**（用户明确，不用截图时间戳）；参考是 Xbox Apple Music。按 `.dsh-handoff/handoff-session-artist-fade-and-gaps-2026-12-29.md` 的 1.1～1.8 顺序修复，并在同一轮按补充实测对齐圆钮不透明度 / 图标尺寸、气泡填充与描边、卡片圆角与字号。

**已完成（真机验证）**
- **1.1 顶部三圆钮**：聚焦 `#E0E0E0` 实心圆底 + 黑色图标；未聚焦播放白 23%（`0x3C`）、收藏/更多白 7%（`0x12`）+ `#E0E0E0` 图标；收藏改星形 `FnIcons.Star`；播放/星/更多图标 38/38/42dp；聚焦圆 `graphicsLayer` 1.088×（68→74，布局槽不变）。见 `frames/01-default.png`、`02-star.png`。
- **1.2 代表专辑**：未聚焦面板改白 13%（`0x21FFFFFF`）+ 浅色字（标题 `#A5A6A6` / 年份正文 `#8E8E8E`）；聚焦面板 `#E0E0E0` + 黑字；标题 32 / 年份 30 / 正文 28·38、左内边距 20、圆角 22。见 `frames/05-featured-left.png`、`06-featured-right.png`。
- **1.3 专辑横排**：封面 1.15×、标题/年份下移 24、未聚焦标题 `#A0A0A0` / 年份 `#7E7E80`、圆角 16；聚焦锚点 y=320（9 号）。见 `frames/09-down-album.png`。
- **1.4 代表专辑右余量**：横向容器外层左右各 60；右卡聚焦右缘 **1859**（≈61，参考 1865 / 55）。见 `frames/06`。
- **1.5 歌曲第二行滚动**：`focusSongCard(row)` 第一行→0、第二行→**64**；`frames/04` 卡顶 **1070**（参考 1072），背景下半部仍清晰。
- **1.6 焦点链**：2→3、4→5、6→7、7→8、8→9 全部真机按通；04/07 仅底部 10px（代表专辑行横向滚动位置）不同、05/08 逐像素一致，与参考 4/7、5/8 一致。2→3/4→5/8→9 的 requester 在当前可见时启用，避免 LazyRow 横向滚走后的 `FocusRequester is not initialized`。
- **1.7 真机竖向节奏**：标题行固定 112（此前真机 100）、分区标题固定 51 行盒 + 文字 top 4；真机 歌曲排行字形顶 **712**、首行气泡顶 **759**、聚焦播放圆 74。
- **1.8 细节**：歌曲气泡白 6% 填充 + 全周 1px 白 14% 描边、圆角 20、封面-文字间距 18、未聚焦字 `#E0E0E0` / `#A4A4A4`；聚焦浅底统一 `#E0E0E0`（歌曲胶囊 / 代表专辑 / 圆钮）；**`David Tao` 显示名已修**：`data/DisplayNames.kt` 在 `FnApi.parseAlbum` 映射为「陶喆同名专辑」（仅客户端显示，NAS 标签仍是 `David Tao`，未改歌库）；真机 `frames/01-default.png` 等显示「陶喆同名专辑 · 陶喆」；代码提交 `bb4ded2`。
- **额外**：`focusFeaturedCard` fallback 偏移 142→**194**；`backdropBlur` 初值改 `albumReturnSnap != null`（播放返回第二行 64px 不再闪一帧模糊）；`focusAlbumCard()` 锚 y=**320** + 380..560 范围屏蔽专辑卡默认纵向 bringIntoView；专辑行底部 **300px** 留白提供锚点滚动余量（不做音乐视频行）；专辑返回还原时 `focusAlbumCard` 受 `suppressAlbumRowScroll` 守卫。

**演示视频**：`_work/apk/verify-artist-gaps-2026-12-29/artist-page-1to9-demo-2026-12-29-30fps.mp4`
- 1920×1080 / H.264 / 30fps / **21.0s** / 4,214,292 bytes（4.1MB）；SHA-256 `a8e149aa547fb260d46d51e78d16de28e2555926fad0b16f90880ec983cf576f`；设备 `screenrecord` 1080p 20Mbps 录制后 ffmpeg 重编码（faststart，无音轨）；**显示名修正后已重录**（视频中歌曲副行为「陶喆同名专辑 · 陶喆」）。
- 内容：1→9 完整路径，随后 9 →↑代表专辑 →↑歌曲第二行 →→第二列第二行 →↑第一行 →↑播放，展示返回默认页与背景淡回清晰。

**单测 / 包 / 证据**
- 全量 **190 例 = 188 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误；`ArtistPageLayoutTest` 5 例通过。
- APK `_work/apk/fnmusictv-0.1.2-artist-gaps-2026-12-29.apk`，24,468,883 bytes，SHA-256 `7779b922b076b77105dca24bfce2efbedbeaa9836136d7b6b525ffa4764ef71e`；已装电视 + AOT `status=speed`；媒体音量全程 0。
- 证据目录 `_work/apk/verify-artist-gaps-2026-12-29/`：`REPORT.md`、`frames/01..09`、`final-1to9-contact-sheet.png`、视频与 contact sheet；参考实测 / 重点路径设计 / 代码调研在 `_work/artist-gaps-2026-12-29/`（`ref-metrics.md`、`focus-path-design.md`、`code-reuse.md`）。

**未改 / 已知偏差（详见 REPORT.md §3）**
- 代表专辑卡仍是交接文档口径 **1210×600 / 间距 20 / 左边距 60**；参考实测为未聚焦 1160×580、聚焦 1210×605（1.043×）、间距 40、左 80。
- 顶部右侧星/更多圆钮比播放圆钮高约 7px 的参考差异未改；三圆仍同一水平线（交接文档要求 / `ArtistPageLayoutTest` 锁 68 圆钮同 top）。
- 未聚焦圆直径参考 66、当前 68（聚焦 74 已对齐）。
- ~~歌曲副行 `David Tao` 未改~~ 已用客户端显示映射修复（见 1.8，`bb4ded2`）；参考为「陶喆同名专辑」。**NAS 标签仍是 `David Tao`**。
- 「音乐视频」行按用户要求不做；专辑卡聚焦锚点的滚动余量由 300px 底部留白提供，画面底部为空白。
- **电视状态**：本轮结束已回到陶喆页顶部、焦点播放，`STREAM_MUSIC` 音量 0；`mWakefulness=Asleep`（POWER 关屏）；设备准备轮临时开启的 `stay_on_while_plugged_in` 已恢复为 0。

---

### 44.58 2026-12-29：代表专辑聚焦放大 1.043×（`426f43d`，缩放录屏 + 全路径演示）

**口径 / 范围**：用户反馈「现在代表专辑没有放大效果」。按 `_work/screenshots/2026-12-28/jpg/` 5/6/9 号与 `_work/artist-gaps-2026-12-29/ref-metrics.md` §C 的参考实测：未聚焦 **1160×580**、聚焦 **1210×605**（**1.043×**，绕中心）、卡间距 **40**、行边距 **80**（聚焦左卡 55..1265、右卡 655..1865）。本轮只改歌手页代表专辑及 5/6/9 号页相关锚点 / 专辑行文字，不动其他页面。

**已完成（真机验证）**
- **卡片缩放**：base `1160×580`（左 580 封面 + 580 面板）；聚焦 `graphicsLayer` 绕中心 1.043×（`1210/1160`，220ms，布局槽不变）→ **1210×605**；左卡 **55..1265**、右卡 **655..1865**；未聚焦 **80..1240 / 680..1840**（y 250..830）。行高 **606**（13 + 580 + 13，给缩放上下各外扩 12.5 留裁切余量）；行边距 80 / 卡间距 40；**80 边距放进滚动内容**（滚动容器全屏 1920），修正旧版 padding 在外把容器裁在 60..1860（旧 06 左卡从 60 才开始、旧 05 右卡被裁）。
- **横向焦点**：`revealFeaturedCard(index)` 显式滚动（左卡 0 / 右卡 600；内容宽 2520、maxScroll 600）；`focusAlbumCard` 同时把代表行滚到右对齐（8→9 由 0 滑到 600）；实测 **04 左对齐、07 右对齐、09 右对齐**（09：左卡 −520..640、右卡 680..1840）。**（以上为 44.58 旧口径；44.60 已删除该强制滚动，默认路径 09 改为左对齐、6→↓ 仍保持右对齐。）**
- **左未聚焦卡信息不被裁（用户截图红框项）**：旧版 06（上一轮 21s 视频 00:09 处）左卡被 60 padding 裁在 60..630、标题墨迹 x0=60，前 18px 被切；本轮 06 左未聚焦卡可见 **0..640**（封面 0..59 + 面板 60..640），标题墨迹 **x0=79**（参考 `cap_2026_1228_223849.png` 为 78），三行正文完整可读；新演示视频 t≈5.9s 同帧实测 x0=79。对比图 `_work/artist-featured-scale-2026-12-29/verify/left-info-compare.png`（参考 / 新构建 06 / 旧构建 06 / 新演示 t≈5.9s）。
- **纵向锚点**：`rankAnchorY` 15→**26**、`RANK_LABEL_SPACER` 1→**2**、featured header Spacer 55→**43**、`focusFeaturedCard` fallback 194→**184**；行2 顶 26、代表专辑标题 **196..224**、卡顶 250 / 1072、专辑行锚 **320**（底部留白 340）；焦点在代表专辑时专辑区视觉下移 **18px**（5/6/8 专辑字形 895..923、封面顶 939；9 号页位移 0，仍 278..306 / 320）。
- **卡内文字**：top padding 206→**198**、start 20→**17**；标题 `lineHeight=42`（CJK fallback 42.2 / 拉丁 36.5 统一推进）、年份/正文整组上移 3px、正文行距 38→**36**、年份→正文间距 3；真机 05 聚焦标题/年份/正文 = **450 / 493 / 531,568,606**（参考 450 / 493 / 531,568,606）；06 拉丁 **451 / 493 / 531,568,606**（参考 453 / 493 / 531,568,606）。
- **专辑行**：`albums-header` 50+51+0 → **24+51+1**；`AlbumCoverCard` 标题/年份**居中**（此前左对齐）、`labelShift` 24→**26**、封面下间距 1→**5**；9 号页聚焦标题 **702..723** / 年份 **740..759**（参考 703..724 / 739..759），未聚焦卡2 标题 **675..701**（参考 676..701），聚焦封面 320..687（参考 320..690）。

**验证**
- 全量单测 **190 例 = 188 通过 + 2 跳过**（0 失败 / 0 错误；`ArtistPageLayoutTest` 5 例，断言更新为 1160×580 / 间距 40 / 边距 80 / 锚点 26）。
- 真机 1→9：`_work/artist-featured-scale-2026-12-29/verify/frames/01..09.png`；`measure.py` **硬门禁 109/109 + 参考项 20/20**（`verify/logs/measure.txt`）；`06` 代表专辑标题参考自身 202..230（5/8 为 196..224）按豁免项处理；04/07 标题 1018..1046（参考 1025..1052，参考自身不一致 ±8）。
- 缩放过渡：`verify/zoom-transition.mp4`（1920×1080 / 9.69s / 2,205,360 bytes，SHA-256 `9eda1d337935afdb2dc93353e0dfabf5883dcc25a3889e5e0721123de60d8ee1`）；`zoom-widths.txt`：04→05 左卡宽 **1164 → 1178 → 1196 → 1210**（外缘法；`2×面板宽` 旧法为 1162→1178→1196→1208→1210，结论一致；单调、有中间宽），末帧右卡 1210；05→06 右卡同时横向滚动（早期被右屏边裁切，末态 655..1865；外缘法右卡 1204→1208→1210）。
- 完整演示：`verify/artist-featured-demo-2026-12-29-30fps.mp4`（1920×1080 / 30fps / **13.97s** / 4,090,619 bytes，SHA-256 `0fedd812e61159fffed8b30681efb681f3a03f717c66c056047a6f0ef4ddc2c6`）；内容为 1→9，随后 9→↑代表专辑→↑歌曲第二行→→第二列第二行→↑第一行→↑播放，回到默认页（末帧焦点播放）。
- 顶部→底部录屏：`verify/artist-page-top-to-bottom-2026-12-29-30fps.mp4`（1920×1080 / 30fps / **10.33s** / 1,815,296 bytes，SHA-256 `2ff9a66385b0b7a7465803a8b035a0d5f31f30523c73060733cd1470138b62db`）；内容为默认顶部 → 歌曲行1 → 歌曲行2（滚 64）→ 代表专辑左卡（聚焦 1.043×）→ 专辑行（底部锚 320、代表行右对齐；44.58 旧口径，44.60 起默认路径左对齐），末尾在专辑行内 →/← 聚焦第 2 / 第 1 张以延长底部停留；联系表 `verify/top-bottom-contact-labeled.png`。
- 包：`_work/apk/fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk`（24,485,267 bytes，SHA-256 `2a40c82726d4625664426218f217ac4fe8a2e57b1e73c59c76acff6735100d7c`，0.1.2 / versionCode 3，release；已装电视 + AOT `status=speed`，设备内 `base.apk` SHA-256 与之一致）；媒体音量 0。
- 旧帧 / 旧测量归档：`verify/logs/frames-prev-20261229-143027/`、`measure-old-build-baseline.txt`、`measure-new-build-1413-prefix.txt`、`measure-new-build-1424.txt`（14:13 / 14:24 / 14:27 / 14:30 四批迭代）；参考复核 `_work/artist-featured-scale-2026-12-29/ref-analysis.md`。

**已知偏差 / 未改**
- 参考自身不一致：`代表专辑` 标题 ref5/8 **196..224**、ref6 **202..230**（+6）、ref4/7 内容 **1089..1116**（+7）；当前固定对齐 5/8 稳定态，4/6/7 允许 ≤8px。
- 5/6/8 专辑区比 9 号页内容坐标低 ≈18px，已用 `FEATURED_FOCUSED_SECTION_SHIFT=18` 绘制位移复现；`专辑` 字形 895..923（参考 895..921，字体高度差异）。
- 09 聚焦封面 320..687（参考 320..690，1.15×=368 vs 参考 369–370）；09 未聚焦卡2 标题 675..701（参考 676..701）、年份 717..736（参考 713..734，低 ≈3–4px）；标题/年份已居中（x 中心 599/600）。
- 顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、「音乐视频」行不做、NAS `David Tao` 标签：本轮仍未改。
- **电视状态**：本轮结束时已回到陶喆页顶部、焦点播放，`STREAM_MUSIC` 音量 0；`mWakefulness=Asleep`（POWER 关屏）；`stay_on_while_plugged_in` 已恢复为 0。

---

### 44.59 2026-12-29：从底部按 ↑ 回到顶部（`f4c75a1`，下到底部再上去录屏）

**触发**：用户要求录「艺人页从顶部到底部，再上去」。预演旧包（`2a40c827…0d7c`）时发现：从底部（9）按 ↑ 为 **9→8→7→8→7→8…**，在「代表专辑左卡 ↔ 歌曲排行第二行第一首」之间循环，回不到顶部（`verify/updown-test/contact-up.png`，第 1~6 次 ↑ 依次到 8/7/8/7/8/7）。

**根因**：参考 1→9 只定义了 7→8（第二行第一首 ↑ → 代表专辑左卡），未定义左卡 ↑；旧实现左右卡 ↑ 都落第二行第一首，而第二行第一列 ↑ 又回代表专辑第一张 → 7↔8 循环。

**修法**（`ArtistScreen.kt`）：新增 `featuredLeftUpFocus = if (featuredRowVisible) songFirstFocus ?: songSecondFocus else null`；代表专辑左卡（index 0）↑ → **第一行第一首**，右卡仍 ↑ → 第二行第一首（参考 6→7）。1→9 的 6→7 / 7→8 / 8→9 不变；底部 ↑ 路径变为 **9→8→第一行第一首→播放**。

**真机验证**（新包 `_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`，24,485,267 bytes，SHA-256 `6af9c83418abf3993f0f96c5fd7533245f446e69ed48ad65be873af8a196633e`；已装电视 + AOT `status=speed`，设备内 `base.apk` SHA 一致；音量 0）：
- 下到底部（9）→ ↑ = 8 代表专辑左卡（scroll 886、左卡 55..1265）→ ↑ = **第一行第一首**（scroll 0）→ ↑ = 播放（默认顶部）（`verify/updown-test2/00-bottom..03-up3.png`）。
- 1→9 回归：5→6→7（第二行第一首）→8（代表专辑左卡）→9（专辑行；44.59 时按 44.58 旧口径右对齐，44.60 起默认路径左对齐、6→↓ 仍保持右对齐）（`04..08-*.png`）全通。
- 旧包连续 ↑ 对照：8/7/8/7/8/7（循环）；修复后不再循环。

**录屏**：`verify/artist-page-down-up-2026-12-29-30fps.mp4`（1920×1080 / 30fps / **14.63s** / 2,492,446 bytes，SHA-256 `bc7a21ba36cee561b2e1682076f646c9c2d50a9526fa4fdcc08f8496689b0999`）：默认顶部 → 行1 → 行2（滚 64）→ 代表专辑左卡 → 专辑行（底部）→ ↑ 代表专辑左卡 → ↑ 第一行第一首（滚回顶部）→ ↑ 播放 → 收藏 → 播放（末尾短切延长顶部停留）；联系表 `verify/down-up-contact-labeled.png`；报告 `verify/REPORT-up-path.md`。
**单测**：全量 **190 例 = 188 通过 + 2 跳过**（0 失败 / 0 错误；`ArtistPageLayoutTest` 5 例通过）。

**影响 / 未改**：布局几何与 44.58 完全相同（44.58 的 9 帧 / `measure.py` 109/109 + 20/20 当时继续有效；44.60 已更新 09 帧与 `measure.py` 口径，默认路径 09 左对齐）；参考 7→8 保留（从第二行第一首直接按 ↑ 仍先到代表专辑、再按 ↑ 到第一行第一首）；顶部右侧圆钮 7px、未聚焦圆 66、音乐视频行、NAS `David Tao` 标签仍未改。
**电视状态**：已回陶喆页顶部、焦点播放，`STREAM_MUSIC` 音量 0；`mWakefulness=Asleep`；`stay_on_while_plugged_in=0`。

---

### 44.60 2026-12-29：默认 ↓ 到专辑行第一张时代表专辑不再左移（`9ee4158`，Option A，附修复录屏）

**用户反馈**：看完 44.59 的「下到底部再上去」录屏后反馈「进入艺人默认页一直按下到专辑的第一个专辑之后，代表专辑第一张错误左移了」——默认顶部连续 ↓×4 到专辑行第一张时，代表专辑行被从 scroll 0 滚到 600，第一张从 80..1240 移到 −520..640。

**根因**：`ArtistScreen.kt` 的 `focusAlbumCard()`（约 L393–399）无条件 `revealFeaturedCard(topAlbums.lastIndex)`，把代表行强制滚到行尾 600；该调用是 44.58（`426f43d`）为对齐参考图 9 右对齐而加的，不区分当前在左卡还是右卡，默认 ↓ 路径也会触发。用户已确认参考图 9 截图有误：09 应左对齐。

**修法（Option A）**：删除 `focusAlbumCard()` 中的 `revealFeaturedCard(topAlbums.lastIndex)`（及其注释），进入专辑行不改变代表行横向位置；`revealFeaturedCard` 的 0/600 目标、`focusFeaturedCard`、44.59 的 `featuredLeftUpFocus`、卡片几何与专辑行锚点均未改。本地提交 `9ee4158`（仅 `ArtistScreen.kt`，2 insertions / 3 deletions）；未 push、未发版。

**行为矩阵（修后）**：

| 路径 | 进入专辑行前代表行 | 修后代表行 | 位置 / 备注 |
| --- | --- | --- | --- |
| 默认 ↓×4（5→9） | 0 | 左对齐 | 左卡 80..1240、右卡可见 1280..1920 |
| 1→9 的 8→9 | 0 | 左对齐 | 左卡 80..1240 |
| 6→↓（右卡直接下到专辑行） | 600 | 保持右对齐 | 左卡 −520..640 / 右卡 680..1840（边缘 60/640/680/1260/1840） |
| 9→↑→8 | — | 左卡聚焦 | `revealFeaturedCard(0)` → 55..1265，44.59 返回路径不变 |
| 专辑详情返回 09 | 快照 | 保持快照 | `suppressAlbumRowScroll` 早退，不受影响 |

**真机验证**（新包 `_work/apk/fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`，24,485,267 bytes，SHA-256 `e0842ebab2cee45c2068f288db7344e1b1a5625833a7fb31bbc61465eba1f893`，release / 0.1.2 / versionCode 3；已装电视 + AOT `status=speed`，设备内 `base.apk` SHA 一致；音量 0）：
- **默认 ↓×4 的 09**：代表行保持左对齐，边缘 **80/660/1240/1280/1860**，卡底 **231**，专辑标题 **278..306**，聚焦封面 **56..424 × 320..687**，标题 **702**、年份 **740**；截图与 `verify/frames/09-down-album.png` 逐字节一致（md5 `b9b5c1ffe6d10c82067723c3197db91f`）；05 与 `verify/frames/05-featured-left.png` 一致。
- **1→9（8→9）**：新 9 帧 `measure.py` 硬门禁 **109/109 + 参考项 20/20**；09 左对齐。
- **6→↓**：`measure.py --expect-09-align right` **19/19**；保持右对齐，不额外滚动。
- **返回路径**：9→↑→8→第一行第一首→播放，三张截图与 `verify/frames/08`、`03`、`01` 逐字节一致；专辑详情打开再返回 09 与打开前逐字节一致；05/08 逐字节相同。
- **其他回归**：04 左对齐、07 右对齐不变；无崩溃 / 无 `FocusRequester is not initialized`。证据截图 `verify/updown-test3/`。

**measure.py 口径**：09 默认期望由 right 改为 **left**（左对齐边缘 80/660/1240/1280/1860）；新增 `--expect-09-align right` 用于参考图 9 / 旧帧的自洽复验。新 `verify/logs/measure.txt` **109/109 + 20/20**（默认 left）；参考图自洽验证 `verify/logs/measure-reference-jpg-validation-fix.txt` **109/109 + 20/20**（right）；旧帧备份 `verify/logs/frames-prev-20261229-163724/` 的 right 复测 `verify/logs/measure-prev-20261229-163724.txt` **109/109 + 20/20**。旧 `measure.txt` 已被新结果覆盖（旧帧与 right 复测日志保留）。

**单测**：全量 **190 例 = 188 通过 + 2 跳过**（0 失败 / 0 错误；`ArtistPageLayoutTest` 5 例）。

**证据 / 产物**（`_work/artist-featured-scale-2026-12-29/verify/`）：
- 新 `frames/01..09`（09 左对齐）；`final-contact-sheet.png`（SHA-256 `a17808deace06293fca63d445a4d47fcb3a8b75a6ce0a0575b4c5aceb5c97330`）、`down-up-fix-contact-labeled.png`（SHA-256 `d2516069bcf103d890dc7e0c86b79720c7e2044ce071b5039e909125eb3288c2`）、`fix-before-after.png`（SHA-256 `51d35dbc8812f9b96702ad0f38842c5836af28c4392be9ae6961d83977417caf`）、`fix-final-tv.png`。
- `zoom-transition.mp4`（9.705s，左卡宽 1164→1178→1196→1210）；`zoom-widths.txt`；`zoom-contact-sheet.png`（SHA-256 `edf59bbc8c0f0a22eecd30470316542e60198cfa5ad89fcddbf09d43b1b68211`）。
- 录屏 `artist-page-down-up-fix-2026-12-29-30fps.mp4`（1920×1080 / 30fps / **12.80s** / 384 帧 / 2,688,116 bytes，SHA-256 `a2c668160b9282983d8b02a9e77976a62a6dfc0aa7d975d7d9fb4e0755fa3700`）；旧 14.63s 录屏保留。
- 旧 contact sheet / `zoom-widths` / zoom 帧备份 `verify/logs/prev-20261229-163724/`；交接 `.dsh-handoff/handoff-session-artist-featured-shift-fix-2026-12-29.md`（docs-verify 创建）。

**未改**：顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、音乐视频行不做、NAS `David Tao` 标签、44.58 卡片几何、44.59 返回路径。
**电视状态**：收尾已回陶喆页默认顶部、焦点播放，`STREAM_MUSIC` 音量 0、`stay_on_while_plugged_in=0`、`mWakefulness=Asleep`。

---

### 44.61 2026-12-30：播放页暂停态整改（时间补零 / 28×28 暂停图标 / 拇指 3×16 / 已播放条左圆右直 / 时间亮度 0.92，`3e1de65`）

**用户口径**：用户对比当前暂停图与参考图，确认 5 项整改：① 时间补零（`0:10`→`00:10`、`-3:26`→`-03:26`）；② 暂停时在已播放时间右侧 **16px** 加 **28×28** 白色暂停图标（仅暂停显示、纯显示、不可聚焦 / 点击）；③ 拇指 **4×16→3×16**（上下各出轨道 1px）；④ 已播放条**左圆右直**、右端贴住拇指无缝；⑤ `TIME_ALPHA` **0.72→0.92**（已播放 / 剩余时间 / 图标统一，用户选 A）。目标采样 0:52（`00:52` / `-02:44`）。

**改动**：`PlayerMath.formatTime` `%d:%02d`→`%02d:%02d`（`remainingTime` 复用）；`PlayerStyle` `PROGRESS_THUMB_WIDTH 4→3`、`TIME_ALPHA 0.72→0.92`、新增 `PAUSE_BADGE_SIZE=28` / `PAUSE_BADGE_GAP=16`；`PlayerChrome` 已播放条改全宽圆角胶囊 + `clipRect(right = playedX)`（左端保留圆角、右端在 `playedX` 处直角裁断并由拇指盖住）、拇指改 `drawRoundRect` 3×16、时间行仅 `!isPlaying` 时显示 28×28 暂停图标（`ColorFilter.tint(Color.White)` + `.alpha(TIME_ALPHA)`、`contentDescription=null`、不可聚焦 / 点击、`testTag("playerPausedBadge")`、x=已播放时间右缘+16 并夹在轨道右端内、y=(32−28)/2、`offset` 放在 `size` / `alpha` 之外）；`PlayerScreen` 向 `PlayerControlBar` 传 `isPlaying = state.isPlaying`；新增 `res/drawable-nodpi/player_pause_badge.png`（源 `am素材/图标素材/暂停图标.png`，352×352 RGBA，未改原素材）。提交 `3e1de65`；未 push、未发版。

**真机验证**（2026-12-30 09:36–09:59；新包 `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`，24,493,515 bytes，SHA-256 `2053264a080d27b79e9f28be9e2c88a747b41f0eb1fcb17821ce383a7f0a6174`，release / 0.1.2 / versionCode 3；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；上一测试包 `fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（`e0842eba…f893`，44.60）已被本包取代；小米电视 1920×1080，`screencap` 原始截图，音量 0）：

- **暂停 0:52**（`verify/28-paused-0052-final.png`）：已播放 `00:52`、剩余 `-02:44`；轨道 y=897..910（高 14）；拇指 x=505..508（加权列 506..508，宽 3）、y=896..911（高 16，上下各出轨道 1px）；已播放条右端 x=505，逐行 gap=0（14 行）、右端列满高 14/14；已播放时间字形 x=472..541 / y=926..944，中心 x=507.0（相对拇指加权中心 +0.42px，仍以拇指为中心）；剩余时间 x=1758..1838；暂停图标 x=559..585 / y=922..949（抗锯齿 bbox 27×28，目标 28×28），中心 (572.5, 936.0)（相对时间中心 y +0.5px），距已播放时间右缘 17px（布局 16px，墨迹 bbox 口径），峰值 240.1；时间峰值 241.1、剩余峰值 241.1。
- **暂停 00:01**（`verify/27-paused-early-final.png`）：`00:01` / `-03:35`，暂停图标显示。
- **播放中**（`verify/29-playing-controls-final.png`）：播放 00:53、控制条仍可见，无暂停图标（图标仅 `!isPlaying` 显示）。
- **测量脚本**（`verify/measure_player_pause.py`）：`--check` 暂停 **11/11**、播放 **8/8**；日志 `verify/measure-28-paused-0052.txt`、`verify/measure-29-playing-controls.txt`。
- **已知边界（未修，仅记录）**：`verify/26-near-end.png`（暂停约 03:35）——接近结尾时已播放时间原本就会按既有 `trackWidth - elapsedWidth` 夹到右端、与右对齐的剩余时间重叠；暂停图标同样夹在轨道右端（x≈1812..1840）并与剩余时间重叠。该重叠属于既有时间夹取行为 + 本轮图标夹取，未在本轮改造；目标 0:52 不触发，**不能表述为“永不重叠”**。
- **未验证 / 未复测**：0:00 处无已播放条 / 拇指被左端裁切，本轮未测；进度条聚焦光晕在暂停态的显隐本轮未单独截图复测（代码未动）；其他页面与焦点链未回归（代码未动，按“未改、未复测”记录）。

**补充（图标预烘焙，`180e718`，2026-12-30 10:18–10:26）**：用户看对比图指出新包暂停图标发糊（原 `player_pause_badge.png` 为 352×352 源图直拷、运行时缩放到 28dp）。按 `_work/icon-optimization` / `/vol2/1000/intel/agent/tmp/fnmusictv-icon-optimization-2026-12-23.md` §4.3：不再运行时缩放 352px 源图；按目标像素 1:1 预烘焙 alpha 蒙版、RGB 纯白、LANCZOS。首次直 LANCZOS 后笔画比参考细，再按参考覆盖率补偿：源 alpha 用 `MaxFilter(5)` 外扩 2px 后降采样到 28（`_work/scale_player_icons.py` 加 `dilate=2`，仓库外）。`res/drawable-nodpi/player_pause_badge.png` 改为 **28×28 RGBA（RGB 纯白 + alpha）、889 bytes**；渲染仍为 `ColorFilter.tint(Color.White)` + `.alpha(0.92)`，28dp 与 28px 1:1、无父层缩放；时间 / 拇指 / 已播放条等几何逻辑未改。提交 `180e718`（仅该 PNG）；未 push、未发版。

- **新包**：`_work/apk/fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（24,485,323 bytes，SHA-256 `6928f50951d30637fdeab2778e8b67add34c7936cddd52d4405d4b0f68917507`，release / 0.1.2 / versionCode 3；含 `3e1de65` + `180e718`；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致）；上一测试包 `fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（`2053264a…a6174`，含 `3e1de65`）已被本包取代。
- **暂停 0:52**（`verify/44-paused-0052-bake2.png`）：`00:52` / `-02:44`；图标 bbox x=559..586、y=922..949（**28×28**，上轮抗锯齿 bbox 27×28）、中心 (573.0, 936.0)、距已播放时间右缘 17px（布局 16px）、峰值 240.1；拇指 x=506..508（宽 3）/ y=896..911（高 16）；轨道 y=897..910（高 14）；已播放条右端 x=505、逐行 gap=0、满高 14/14；已播放时间中心 x=507.0（相对拇指加权中心 +0.04px）；时间 / 剩余峰值 241.1；`measure_player_pause.py --check` 暂停 **11/11**。
- **暂停 00:01**（`verify/43-paused-early-bake2.png`）：`00:01` / `-03:35`，图标 28×28、脚本 **11/11**。
- **清晰度对照**（4 组 8× 放大，`verify/compare-icon-bake-8x.png`）：旧运行时缩放 vs 预烘焙直 LANCZOS vs 预烘焙 + 外扩 2px（本轮）vs 参考图；参考图 28×28 覆盖率（alpha 等价和）≈293、本轮 ≈278、直 LANCZOS ≈238、旧运行时 ≈252（旧为硬锯齿 / 发糊；本轮边缘平滑且笔画接近参考）；面板对比 `verify/compare-control-bar-bake.png`（旧运行时 / 本轮 / 参考）；日志 `verify/measure-44-paused-0052-bake2.txt`。

**单测**：全量 **192 例 = 190 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（40 个测试类）；`PlayerMathTest` 9 例（期望改为补零：`00:00` / `00:09` / `01:01` / `62:03` / `-02:27` 等）；`PlayerPauseChromeTest` **4 例**（新增 `pausedBadgeShowsOnlyWhilePaused`：暂停显示 / 播放隐藏；`timeLabelsAreZeroPadded`：`00:00` / `-04:05`，并校验暂停图标 28×28、在时间右侧、与时间行垂直居中）；`180e718` 资源变更后重跑全量仍为 **192 例 = 190 通过 + 2 跳过**（40 个测试类，0 失败 / 0 错误）。

**证据 / 产物**（`_work/player-paused-icon-2026-12-30/verify/`）：`28-paused-0052-final.png`（暂停 0:52 定格）、`27-paused-early-final.png`（暂停 00:01）、`29-playing-controls-final.png`（播放中控制条可见、无图标）、`26-near-end.png`（结尾边界）、`compare-control-bar.png` / `compare-full.png` / `compare-thumb-zoom.png`（含参考对比）、`measure_player_pause.py`、`measure-28-paused-0052.txt`、`measure-29-playing-controls.txt`、`reference-baseline.md`、`device-verify-2026-12-30.md`（最终验证报告：首轮 `3e1de65` 复跑、边界说明与证据核对 + §10 暂停图标预烘焙补充）；**补充（图标预烘焙）**：`43-paused-early-bake2.png`、`44-paused-0052-bake2.png`、`compare-icon-bake-8x.png`、`compare-control-bar-bake.png`、`measure-44-paused-0052-bake2.txt`、`icon-dilation-variants-8x.png`、`crop-44-time-icon-4x.png`；旧参考图保留在 `.../reference/`。

**未改**：轨道高度 / 未播放与已播放颜色 / 进度条左右边距 / 焦点光晕 18×28 / 控制条常显与返回分层 / 焦点链 / 歌词 / 队列 / 三圆 / 歌手页；时间 / 拇指 / 已播放条等几何逻辑未改、播放 / 暂停逻辑未改（`180e718` 仅替换暂停图标 PNG 为 28×28 预烘焙 alpha 蒙版）。
**电视状态**：收尾已回主页「主页」默认顶部（非播放页），`STREAM_MUSIC=0`、`stay_on_while_plugged_in=0`、`mWakefulness=Asleep`；设备内 `base.apk` SHA 与 `6928f509…7507` 一致、AOT `arm: [status=speed]`。

---

### 44.62 2026-12-30：播放页 / 队列页播放模式整改 + 队列页底部控制栏（随机 / 列表循环 / 单曲循环，`ffcb595`）

**用户口径**：见 `.dsh-handoff/impl-player-playback-modes-queue-bar-2026-12-30.md` §1（2026-12-30 17:2x 逐条确认）：播放模式三选一互斥、默认列表循环、每次冷启动重置；播放页圆钮行 6 个（翻译 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益）；队列页显示同一套底部控制栏（翻译渐隐、5 圆钮），播放中 5s 自动收起、暂停常显；队列页焦点只在控制栏（初始队列按钮；↑→随机；圆钮↓→队列按钮；歌词灰且不可聚焦、进度条不可聚焦）；封面层 ←/→ 只移焦点、OK 确认、↓ 唤出控制栏（焦点随机）、返回直接回播放页；随机 = 当前曲固定第 1 位 + 其余打乱、切回恢复原顺序、随机末首播完停止；点已亮模式无反应；专辑页随机按钮统一；不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ 与 "…"、不持久化模式。

> 返工手册（需求全量 / 实现地图与行号 / 关键代码 / 行为矩阵 / 验收步骤 / 返工场景 / 测试与环境坑）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`。


**改动**（提交 `ffcb595`，13 文件 +1592/−210；未 push、未发版）：
- `player/PlayerController.kt`：新增 `enum class PlayMode { ListLoop, SingleLoop, Shuffle }`（默认 `ListLoop`）；`setPlayMode` 同模式 no-op；随机把队列重排为 `[当前曲] + 其余打乱`，用 ExoPlayer `moveMediaItems` 原地重排（当前曲不中断、播放位置不变）、`repeatMode=OFF`；切回列表 / 单曲恢复 `originalQueue` 原顺序、当前曲回原位置，并设 `ALL` / `ONE`；`playQueue(..., mode=)` 支持指定 / 继承模式；`repeatMode` / `shuffle` / `toggleShuffle` / `cycleRepeat` / `RepeatMode` 已删除。
- `ui/player/PlayerChrome.kt`：6 圆钮（位置 1300/1394/1488/1582/1676/1770、y=797..867、70px、间距 24）；模式点亮 31% 白圆底 + 白图标、未点亮 8%；队列页翻译渐隐 220ms（右对齐，其余 5 圆钮位置不动）；队列页队列 tab 当前页 31% 泡泡、歌词 tab 灰（图标白 30%）且不可聚焦、进度条不可聚焦；`lastCircle` 记住最后一颗圆钮，队列按钮 ↑ 回到它，进入队列页重置为随机。
- `ui/screens/PlayerScreen.kt`：队列页也显示控制栏（`AnimatedVisibility(visible = controlsVisible)`）；5s 自动收起、暂停常显；返回分层：控制栏可见 → 收起并回当前曲封面、控制栏隐藏 → 直接回播放页（取消两段式）；封面层 ↓ → 唤出控制栏落随机；封面层 OK = 确认（别的歌切歌并退出 / 当前曲关列表）；队列 tab OK 退出、播放页队列 tab OK 打开；`LaunchedEffect(state.queue.map { it.guid })` 仅顺序变化时重定位。
- `ui/player/PlayerQueueFlow.kt`：封面行 ↑=Cancel、`testTag("playerCoverRow")`、顺序变化重定位。
- `ui/AppRoot.kt`：专辑页随机按钮统一（当前曲在专辑内固定第 1 位，否则专辑第一首，其余打乱，`mode=Shuffle`）。
- `debug/PreviewActivity.kt` 新增 5 个预览状态（`playershuffle` / `playersingle` / `playerqueuebar` / `playerqueuebarhidden` / `playerqueueshuffle`）；新增 `res/drawable-nodpi/player_shuffle.png` / `player_repeat_all.png` / `player_repeat_one.png`（34×34 预烘焙 alpha 蒙版，RGB 纯白、LANCZOS、`dilate=0`；加权覆盖 253.3 / 247.2 / 271.7；`_work/scale_player_icons.py` 已加 3 条）。
- 测试：新增 `PlayModeQueueTest.kt`（20 例）、`PlayerModesUiTest.kt`（9 例）；`HomeScreenshotTest.kt` 19→24；`PlayerPauseChromeTest.kt` 回调改 `onSelectPlayMode`（仍 4 例）。

**单测**：全量 **226 例 = 224 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（42 个测试类，基线 192 / 40 类）。`PlayModeQueueTest` 20 例：4 纯函数（`shuffleWithFirst` 保留当前曲第 1 位 / 越界夹取 / 空队列 / 单曲与两首边界）+ 16 Robolectric 控制器（默认 ListLoop + `REPEAT_MODE_ALL` + shuffle off；同模式 no-op；随机重排且当前曲不中断、位置不丢；重复点随机 no-op；切回列表恢复原顺序与位置；随机→单曲恢复顺序并 `REPEAT_MODE_ONE`；`playAt` 后切回按新当前曲回原位置；`playQueue(mode=Shuffle)` / 无 mode 继承当前模式 / 随机下新队列替换 `originalQueue`；空队列忽略；随机 `REPEAT_MODE_OFF` 末首不回头；列表循环回头 / 单曲 ONE；重复 guid 按位置映射恢复；收藏状态同步队列与 `originalQueue` 且不重建 media items）。`PlayerModesUiTest` 9 例：六圆钮几何、默认列表循环与互斥、队列页控制栏 / 翻译渐隐 / 队列 tab 当前页、控制栏隐藏 + ↓ 唤出 + 返回分层、封面行 ←/→ / OK 别的歌、封面行 OK 当前曲、队列 tab 退出、播放中 5s 自动收起并回封面、暂停常显。`HomeScreenshotTest` 24 例（新增 5 个预览）；`PlayerPauseChromeTest` 4 例不变。

**真机验证**（最终包 `_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`，24,489,587 bytes，SHA-256 `939daf19c2ddb9802c37d603bb2f2bab26393c5c4d93f61b2f9ae09b7115acab`，release / 0.1.2 / versionCode 3；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；1920×1080，音量 0；中途同名包 `ca9ebbb9…beb8` 已被最终包取代）：

- **圆钮行 / 几何**：播放页 6 圆钮图标中心 **1335 / 1429 / 1523 / 1617 / 1711 / 1805**、y=797..867；队列页 5 圆钮 **1429 / 1523 / 1617 / 1711 / 1805**（翻译渐隐、无 1334）——`verify/focus-measurements.txt`（`measure_player_modes.py`；图标中心按亮像素列分组，对应 x=1300/1394/1488/1582/1676/1770 的 70px 圆钮）。
- **默认 / 互斥 / 冷启动**：`08-player-chrome.png` 默认列表循环点亮（31%），随机 / 单曲 8%；`20-26`、`89-91`、`99` 三模式互斥切换；冷启动 `99-set-single.png`（单曲循环）→ force-stop → `101-coldstart-player.png` 回到列表循环。
- **播放页焦点链**：`20-up-translate.png` 根 ↑→翻译；`21` 右→随机；`23` 列表循环；`25` 单曲循环；`30` 收藏；`31` 增益；`34` 圆钮 ↓→进度条；`35` 进度条 ↑→翻译；`36` ↓→歌词；`37` →队列；`38` 队列 ↑→进度条；`39` 队列 tab。
- **队列页控制栏 / 焦点**：`40-queue-page.png` 焦点在队列按钮、5 圆钮、翻译渐隐、队列 tab 当前页泡泡、歌词灰；`41` 队列 ↑→随机；`42` 再 ↑ 仍随机（撞墙）；`43` 圆钮 ↓→队列；`44` →列表循环；`45` ↓ 回队列再 ↑ 回上次离开的列表循环；`52` / `56` 队列按钮 ← 不动（歌词不可达）；`43` 圆钮 ↓ 直接回队列（进度条不可达）；`70-queue-playing-controls.png` 播放中控制栏可见（收起前）；暂停常显见 `40-52`。
- **自动收起**：`71-queue-autohide.png` 播放中 6.5s 无操作后控制栏消失、焦点回当前曲封面；`40-52` 停放期间控制栏一直可见（暂停常显）。
- **返回分层**：`59-back-hide.png` / `73-queue-back-hide.png` 控制栏可见按返回 → 收起、焦点回当前曲封面；`60-back-exit.png` / `74-queue-back-exit.png` 控制栏隐藏再按返回 → 直接回播放页、焦点回队列按钮（不再两段式）。
- **封面层**：`61-down-reveal.png` / `72-queue-down-reveal.png` 封面层 ↓ 唤出控制栏、焦点随机；`77b-queue-browse-next.png` 封面层 ←/→ 只移焦点（焦点到 My Love，当前曲仍是少年）；`78b-queue-selected.png` OK 别的歌切歌并退出回播放页；`79b-queue-ok-current.png` OK 当前曲只关列表。
- **队列 tab / OK**：`53-queue-tab-ok-exit.png`、`57-q-tab-ok-exit.png` 队列页队列 tab OK 退出回播放页；`58-reenter-queue.png` 播放页队列 tab OK 重新打开。
- **随机重排 / 恢复**：`40`（原顺序下一首 My Love）→ `49`（随机：下一首 Prologue）→ `50`；`51` 切单曲循环恢复 My Love；`90`（专辑随机）→ `91`（列表循环恢复 My Boy… 第 2 位）；队列页即时显示新顺序。
- **专辑页随机按钮**：`84-album.png`（Taylor Swift 专辑）→ `86-album-after-shuffle.png` → `89` / `90`（队列 Fortnight 第 1 位、随机亮）→ `91` 列表循环恢复原顺序。
- **44.61 回归**：最终包 `104-final-paused.png` 暂停 **11/11**、`105-final-playing.png` 播放 **8/8**（`_work/player-paused-icon-2026-12-30/verify/measure_player_pause.py`）。
- **图标**：`compare-icons-8x.png`（3 个新模式图标与增益 / 翻译同列 8× 对照）；6 圆钮 1× 截图清晰。
- **离线截图**：`offline-player-listloop.png`、`offline-player-shuffle.png`、`offline-player-single.png`、`offline-queue-controls.png`、`offline-queue-hidden.png`、`offline-queue-shuffle.png`。
- **录屏**：`player-play-modes-demo-2026-12-30-30fps.mp4`（47.93s / 1080p30 / 2,180,942 B，最终包录制）、`player-play-modes-demo-controlbar-zoom-2026-12-30-30fps.mp4`（1360×600 / 47.93s / 661,506 B）、`player-play-modes-demo-contact-sheet.png`、`player-play-modes-demo-keys.txt`、`player-play-modes-demo-device.sh`。

**已知 / 未单独复测（如实）**：

1. 随机的「末首播完停止」与单曲循环「播完重播」由 ExoPlayer `repeatMode = OFF / ONE` 保证，`PlayModeQueueTest` 已断言 `repeatMode`；真机未等整首歌播完复测。
2. 队列页暂停时按返回仍收起控制栏（按确认口径「返回 = 收起控制栏」；暂停只保证不自动收起）；播放页暂停按返回仍是旧行为（直接退出播放页）。
3. 专辑页随机按钮沿用 `playQueue` 语义：当前曲在专辑内时从 `00:00` 重播当前曲（不续播原进度）；不自动打开播放页（旧行为保留）。
4. Robolectric 下 `clickable`-only 节点无法持有焦点（已知环境限制），焦点链以真机遥控器验收为准；离线单测只覆盖语义 / 几何 / 返回分层 / 自动收起。
5. 队列卡片 / 标签与圆钮行位置遮挡按用户确认不处理（保持现有位置）。
6. 不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ 和 "…"、不持久化模式。
7. 中途电视弹过一次小爱语音悬浮层（`客厅俩灯…`，一次快速连按期间），按返回关闭后回到应用；该期间 65-67 三张截图作废、未作验收证据，此后证据均为最终包重新采集（见 `device-verify-2026-12-30.md` §3）。

**证据 / 产物**（`_work/player-play-modes-2026-12-30/verify/`）：`README.md`（证据索引）、`device-verify-2026-12-30.md`（验收矩阵 / 方法 / 已知边界 / 收尾）、`player-play-modes-demo-notes.md`（录屏时间线）、`focus-measurements.txt`、`measure_player_modes.py`、`wrap-up.txt`；截图 `01`～`106`（关键：`08-player-chrome.png`、`20-up-translate.png`、`40-queue-page.png`、`59-back-hide.png`、`60-back-exit.png`、`71-queue-autohide.png`、`73-queue-back-hide.png`、`74-queue-back-exit.png`、`77b-queue-browse-next.png`、`78b-queue-selected.png`、`79b-queue-ok-current.png`、`90-queue-album-shuffle.png`、`91-queue-album-listloop.png`、`99-set-single.png`、`101-coldstart-player.png`、`104-final-paused.png`、`105-final-playing.png`）；`montage-modes-focus.png`、`montage-focus-2.png`、`crop-*.png`；`compare-icons-8x.png`；离屏 `offline-*.png` 6 张；录屏与 `demo-frames/`。

**未改**：播放 / 暂停逻辑、歌词 / 翻译 / 收藏 / 增益既有行为、进度条 / 时间 / 暂停图标 / 拇指 / 已播放条几何（44.61）、队列卡片与标签几何、其他页面；不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ / "…"、不持久化播放模式；正式包仍 `0.1.2 / ui80`，**未 push、未发版**。
**电视状态**：收尾返回主页「主页」默认顶部、`STREAM_MUSIC=0`、`stay_on_while_plugged_in=0`、关屏 Asleep；设备内 `base.apk` SHA 与 `939daf19…acab` 一致、AOT `arm: [status=speed]`。
**历史产物 / 取代关系**：44.62 的测试包 `_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`（`939daf19…acab`）已被 44.63 的 `_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（`416388ee…e3f9`，24,510,179 bytes）取代，44.63 包现亦已被 44.63 补充的 2s 包取代，2s 包、3s 包与 `fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（`8a1f13b1…35b9`，44.64）现均已被 `fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`（`789f19f5…c3e`，44.65）与 `fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（`05d637a6…f9323`，44.66）取代，后两者现亦已被最新 `fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（`5360cfe7…0f55`，44.66 补充 `ac224fe`）取代；44.62 的播放模式 / 队列页控制栏功能仍在最新包内（**队列页入口焦点已由 44.64 改为当前曲封面卡片、暂停唤醒同样回封面卡片；44.65 封面卡片 ←/→ 直接收起控制栏；44.66 圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏 / 焦点在控制栏按返回先收控制栏不归位当前曲；44.66 补充 OK 切歌缓冲瞬时暂停不再拉出控制栏；其余 44.62 行为不变**），本节保留为历史记录。

### 44.63 2026-12-30：播放页 / 队列页收藏右上角提示（只作用于收藏圆钮，`1647e7b`）

**用户口径**（2026-12-30）：播放页 / 队列页底部控制栏的圆形**收藏**钮按 OK 后，右上角弹双行提示卡；**底部圆形收藏钮本身（焦点白底、星标切换、焦点链）完全不动**；其他收藏入口（专辑整张收藏、「喜爱歌曲」移除等）仍走原底部 toast。收藏成功 = 实心星 +「已收藏」/「将为你推荐更多类似的内容。」；取消成功 = 划线星 +「已取消收藏」/「此内容已从你的个人收藏中移除。」；接口失败回滚星标 = 划线星 +「收藏失败」/「请稍后重试。」（取消失败也用「收藏失败」）。点击后立即弹（乐观更新），接口失败后把成功提示替换为失败提示；原位淡入淡出，**1700ms = 淡入 200 + 停留 1200 + 淡出 300**；显示期间再触发旧提示 **120ms** 加速淡出，完全消失后再淡入新提示；显示期间切歌 / 打开队列 / 队列返回播放页立即开始 300ms 淡出；离开 / 关闭播放页时随 `PlayerScreen` 卸载消失（不会在上一页继续画）。时长集中在 `FavoriteToastTiming`（改时间只改这里）。

> 返工手册（需求全量 / 实现地图 / 关键代码 / 行为矩阵 / 验收步骤 / 测试与环境坑）：`.dsh-handoff/rework-player-favorite-toast-2026-12-30.md`；方案单：`.dsh-handoff/impl-player-favorite-toast-2026-12-30.md`；证据索引：`_work/player-favorite-toast-2026-12-30/verify/README.md`。

**改动**（提交 `1647e7b`，11 文件 +973/−1；未 push、未发版）：
- 新增 `ui/player/FavoriteToast.kt`（`FavoriteToastKind` / `FavoriteToast` / `FavoriteToastTiming` / `FavoriteToastMetrics` / `PlayerFavoriteToastHost`）：几何 1920×1080、1dp=1px；卡右缘 **1840**、顶 **58**、高 **110**、圆角 **28**；宽 = 20 + 72 + 20 + 副标题 23×字数 + 39（已收藏 **450** / 已取消收藏 **496** / 收藏失败 **289**）；标题 **25sp Bold**、副标题 **23sp Normal**、行高 **30**；卡底纯黑 **α0.37**、标题 α1、副标题 α0.50、图标 α0.90；图标 **72×72** 预烘焙 alpha 蒙版（整体下移 2px 垂直居中）；自绘柔和投影（`BlurMaskFilter` blur 30 / alpha 0.20 / 下移 5 / 两侧内缩 8，挖掉卡外形避免压暗卡内）；标题 / 副标题带真机 MiSans 微调 offset（标题左 2 / 下 1，副标题上 2）；时间常量 `FADE_IN 200` / `HOLD 1200` / `FADE_OUT 300` / `REPLACE_FADE_OUT 120`。
- 新增 `res/drawable-nodpi/player_favorite_toast_add.png` / `player_favorite_toast_remove.png`（72×72 预烘焙 alpha 蒙版；源素材 `播放页右上角收藏.png` / `播放页右上角取消收藏.png`）。
- `ui/AppViewModel.kt`：新增 `favoriteToast` / `dismissFavoriteToast`；`toggleFavorite` 失败分支回滚星标并把成功提示替换为「收藏失败」提示。
- `ui/AppRoot.kt`：把收藏提示接到播放页根视图。
- `ui/screens/PlayerScreen.kt`：`PlayerUiState.favoriteToast`、`PlayerCallbacks.onDismissFavoriteToast`、`favoriteToastAutoHide` 预览参数；切歌 / 进出队列 / 离开播放页时清请求；离开播放页时提示随 `PlayerScreen` 卸载。
- `ui/PreviewActivity.kt`：新增 4 个预览 `playerfavoritetoast` / `playerfavoriteremoved` / `playerfavoritefailed` / `playerqueuetoast`；`HomeScreenshotTest.kt` 24→28。
- 测试：新增 `FavoriteToastUiTest.kt`（6 例）、`FavoriteToastTimingTest.kt`（2 例）、`FavoriteToastViewModelTest.kt`（3 例）。

**单测**：全量 **241 例 = 239 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（**45 个测试类**，基线 226 / 42 类）。`FavoriteToastUiTest` 6 例：文案 / 图标、位置 1840/58/110、快速替换时旧文案先保留再换新、切歌 / 打开队列时提示消失、队列页显示；`FavoriteToastTimingTest` 2 例：时长常量；`FavoriteToastViewModelTest` 3 例：VM 点击即弹 / 失败替换 / 离开播放页兜底 / 清空；`HomeScreenshotTest` 28 例。

**真机验证**（当时最终包（44.63 初版） `_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`，24,510,179 bytes，SHA-256 `416388eeaf2a5f1386ad69c65ecd0efec29e783a96876311bddd7f04a397e3f9`，release / 0.1.2 / versionCode 3；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；1920×1080）：

- 播放页已收藏 `45-added-toast-final.png`、已取消 `33-removed-toast-final.png`、失败 `50-player-fail-toast.png`（系统 HTTP 代理 `127.0.0.1:9` 注入失败后星标回滚）、队列页 `38-queue-toast.png`；0.5s 可见、2.2s 后消失（`34-removed-after-final.png` / `46-added-after-final.png` / `51-player-fail-after.png`）。
- 打开队列 `47-open-queue-dismiss.png`、从队列返回 `43-return-player.png` 时提示消失；`44-focus-star-again.png` / `48-restored-favorite.png` 为无提示 / 恢复星标基线；`60-home-wrap.png` 收尾。
- `measure_favorite_toast.py` 对 added / removed / failed 均 **17/17**（卡右缘 / 顶 / 高 = 1840 / 58 / 110；标题 / 副标题 / 图标墨迹 / 颜色 / 阴影见 `device-verify-2026-12-30.md` §2）；参考图自检 added / removed 亦 17/17。
- 录屏：暂停态 `player-favorite-toast-demo-2026-12-30-30fps.mp4`（8.37s / 30fps 规范化）、提示区放大 `...-toast-zoom...mp4`、联系表；暂停静止画面下 `screenrecord` 原始只录到 72 帧 / 8.31s（设备日志 11s），不能用于逐帧测量 1.7s。2026-12-30 补录**播放态**演示：`player-favorite-toast-demo-playing-2026-12-30-30fps.mp4`（15.93s / 30fps；原始 443 帧 / 15.93s ≈27.8fps）、提示区放大 `...-playing-toast-zoom...mp4`、4×8 联系表；画面连续，可看到淡入淡出与快速替换，但视频时间与按键时间有约 0.1–0.3s 偏移，仍不用作逐帧计时。
- 离线截图 `offline-player-favorite-added.png` / `offline-player-favorite-removed.png` / `offline-player-favorite-failed.png` / `offline-queue-favorite-added.png`（逐个单独运行生成）。
- 最终包相比初版微调：标题 24→25sp Bold，卡高 112→110，左边距 22→20，图标槽 70→72（预烘焙墨迹 71×67，下移 2px），顶边距 56→58，副标题 alpha 0.52→0.50，图标 alpha 0.95→0.90，并补柔和投影。

**已知 / 未单独复测（如实）**：

1. **1.7s 精确时序**仅由代码常量 + `FavoriteToastTimingTest` 锁定；真机用 0.5s / 2.2s 静帧证明「先显示、后消失」，未逐帧计时。暂停静止画面 `screenrecord` 只录到 72 帧 / 8.31s；2026-12-30 补录播放态演示（443 帧 / 15.93s）画面连续，但采样 / 丢帧导致视频与按键有约 0.1–0.3s 偏移，仍不用于逐帧计时。
2. **阴影**：自绘 `BlurMaskFilter` + 挖掉卡内；尾部（+20px 以后）比参考略浅约 1.5–2.3 个亮度级；未在低版本 Android 真机复测。
3. **字形 1px 差异**：真机 MiSans 与参考字形不同，图标墨迹 71×67（参考 70×68），副标题墨迹右缘 1787（参考 1785）、底缘 139（参考 138）；用微调 offset 对齐参考。
4. **离开播放页**：关闭时 `PlayerScreen` 整体卸载，提示随页面消失（不会在上一页再画 300ms 淡出）；页内切歌 / 进队列 / 出队列走 300ms 淡出。
5. **队列页暂停按返回**：第一次返回只收起控制栏（仍属队列页，提示按自己的计时继续），第二次返回才回播放页并触发淡出；这是 44.62 时的既有返回分层口径（**44.65 起封面卡片 ←/→ 可直接收起控制栏；44.66 起焦点在封面卡片按返回直接退出、焦点在控制栏按返回仍先收控制栏并回上次浏览卡片，再按返回退出；见 44.66**）。
6. **失败注入**用系统 HTTP 代理指向未监听端口，测试后已恢复 `:0`；失败提示无参考图，宽度 289 为源码自动宽度；失败回滚星标由既有逻辑和真机样本确认。
7. 其他收藏入口（专辑页「收藏整张专辑」、「喜爱歌曲」移除等）仍走原底部 toast，未改。
8. 离线截图 `HomeScreenshotTest` 的 4 个新增预览在批量跑时可能因 Robolectric 时钟竞争截不到提示（既有截图测试问题）；最终 `offline-*.png` 是逐个单独运行生成。
9. Robolectric 下 `clickable`-only 节点无法持有焦点（既有环境限制），焦点链以真机遥控器验收为准；提示卡不可聚焦、不参与焦点链。

**证据 / 产物**（`_work/player-favorite-toast-2026-12-30/verify/`）：`README.md`（证据索引）、`device-verify-2026-12-30.md`（验收矩阵 11 项 / 测量 / 已知边界 / 收尾）、`player-favorite-toast-demo-notes.md`、`reference-spec.md`、`verify-plan.md`、`measure_favorite_toast.py`、`checksums.txt`、`wrap-up.txt`；关键截图 `32-focus-fav-final.png`、`33-removed-toast-final.png`、`34-removed-after-final.png`、`38-queue-toast.png`、`39-queue-toast-after.png`、`43-return-player.png`、`44-focus-star-again.png`、`45-added-toast-final.png`、`46-added-after-final.png`、`47-open-queue-dismiss.png`、`48-restored-favorite.png`、`49-player-focus-before-fail.png`、`50-player-fail-toast.png`、`51-player-fail-after.png`、`60-home-wrap.png`、`61-home-wrap-after-video.png`；`shots/pre-final/` 为最终微调前迭代过程；对照 `compare-added-ref-vs-ours.png` / `compare-removed-ref-vs-ours.png`；离线 `offline-*.png` 4 张；录屏与 `player-favorite-toast-demo-keys.txt` / `player-favorite-toast-demo-device.sh` / `player-favorite-toast-demo-screenrecord.log`；播放态补录 `player-favorite-toast-demo-playing-2026-12-30-30fps.mp4` / `...-playing-toast-zoom...mp4` / `...-playing-contact-sheet.png` / `...-playing-keys.txt` / `...-playing-device.sh` / `...-playing-screenrecord.log`。

**未改**：底部收藏圆钮（焦点白底、星标切换、焦点链）、其他收藏入口；播放 / 暂停、歌词 / 翻译 / 增益、进度条 / 时间 / 暂停图标 / 拇指 / 已播放条、播放模式 / 队列页控制栏（44.62）、队列卡片几何、其他页面。正式包仍 `0.1.2 / ui80`，**未 push、未发版**。
**电视状态**：收尾返回主页「主页」默认顶部、`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、关屏 Asleep；原曲《Hong Kong (feat. 王菲季候風)》恢复为已收藏；设备内 `base.apk` SHA 与 `416388ee…e3f9` 一致、AOT `arm: [status=speed]`。

### 44.63 补充（2026-12-30 晚）

**需求**：用户要求把 44.63 收藏提示总时长从 1.7 秒调到 **2 秒**。**代码提交** `0c25267`（3 文件 +9/−9）：`FavoriteToastTiming` `TOTAL_MS` 1700→**2000**、`HOLD_MS` 1200→**1500**（淡入 200 + 淡出 300 不变，替换旧提示的 120ms 快速退场不变）；`FavoriteToastTimingTest` 断言 2000 / 1500，`FavoriteToastUiTest` 同步；生产代码只改 `FavoriteToast.kt`。其余（文案、几何、图标、阴影、焦点、底部收藏圆钮、切歌 / 进出队列 / 离开播放页收起）不变。

**单测**：全量 **241 例 = 239 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误，**45 个测试类**（数量不变）。

**2s 测试包**：`_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（release / 0.1.2 / versionCode 3，**24,510,179 bytes**，SHA-256 `91dae9b740bfd7c71169eeec96bacefcf2df156898e205c7e98fc0cd9f01adab`）；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；上一测试包 `fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（44.63，`416388ee…e3f9`）已被本包取代；正式包仍 0.1.2 / ui80。

**真机录屏**（2026-12-30 晚，1920×1080）：`player-favorite-toast-demo-playing-2s-raw.mp4`（15.91s / 445 帧 ≈27.9fps / 6,502,449 bytes）；30fps 规范化版 `player-favorite-toast-demo-playing-2s-2026-12-30-30fps.mp4`（15.90s / 30fps / 812,028 bytes）；提示区放大 `player-favorite-toast-demo-playing-2s-toast-zoom-2026-12-30-30fps.mp4`（136,383 bytes）；4×8 联系表 `player-favorite-toast-demo-playing-2s-contact-sheet.png`（1,031,991 bytes）。过程：聚焦收藏 → 取消收藏 → 重新收藏 → 未消失时再触发（旧提示快退、新提示淡入）→ 自动消失；起点 / 终点均为当前曲已收藏。

**时长对照**（`measure_toast_duration.py` 同一阈值，阈值约为背景 −8 灰度级，会漏掉淡入 / 淡出最淡的一段，测得区间比总时长短约 0.3s）：旧 1.7s 录屏三段完整提示 **1.400 / 1.410 / 1.395s**，新 2.0s 录屏 **1.699 / 1.750 / 1.678s**，同口径差约 **+0.29～+0.34s**，对应 1700→2000ms 的 +300ms；中间被替换的一条旧 0.684s / 新 0.700s。原始输出见 `measure-duration-results.txt`。阈值法、`screenrecord` 采样 / 丢帧与按键时间偏移意味着这是相对比较，不是秒表级 2.000s 证明；精确值由 `FavoriteToastTiming` + 单测锁定。全量旧版已有的几何 / 失败 / 队列 / 离开收起证据不重复展示（这些行为未改，仍见 `device-verify-2026-12-30.md`）。

**收尾**：`wrap-up-2s.txt`（`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Asleep`，base.apk SHA 与 2s 包一致、AOT speed）；原曲《Hong Kong (feat. 王菲季候風)》仍已收藏；截图 `shots/62-home-wrap-after-2s.png`；`收藏提示演示视频/` 已替换为 2 秒版。

**用户将自测 / 未再上机测试**：用户 21:52 左右说「改完不用测了，我到家了，我来测试」；**用户将自测**，此后未再上机测试，未写用户已验证通过（此前的本地安装、2 秒版录屏与时长对照已完成）。旧 1.7s 暂停态 / 播放态录屏、测试包、验证报告保留为历史（44.63 节）。

**后续补充（收藏提示 3 秒，`bb7a66d`）**：`bb7a66d` 将 `FavoriteToastTiming` `TOTAL_MS` 2000→**3000**、`HOLD_MS` 1500→**2500**（淡入 200 + 淡出 300 不变；`FavoriteToastTimingTest` 断言 3000 / 2500，`FavoriteToastUiTest` 同步注释 / 断言）；3s 包 `_work/apk/fnmusictv-0.1.2-favorite-toast-3s-2026-12-30.apk`（24,510,179 bytes，SHA-256 `31a3feaf89a2a8b8e8fa72ab65a63c586bfb35785cee51c8094c1972ede96bf8`，22:07 构建）**未做 agent 真机验证、无 3 秒版录屏 / 时长对照**；`fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk` 已包含它并取代之；3 秒时长未单独验证。**以上 44.63 补充的 2 秒记录保留为历史，不改写。**

---

### 44.64 2026-12-30：队列页默认焦点回到当前曲封面卡片（`001b5d2`，封面卡片 ↓ 控制栏可见 → 随机播放）

**用户口径**（2026-12-30 晚）：进入队列页后，默认焦点放在**当前播放歌曲的封面卡片**上（不再落队列按钮）；进入时底部控制栏**仍然显示**。封面卡片 ←/→ 仍只移动焦点、不切歌；OK 仍确认（别的歌切歌并退出回播放页 / 当前曲只关列表回播放页）。封面卡片 ↓：**控制栏可见 → 焦点到随机播放圆钮**（`shuffleFocus`；翻译在队列页仍渐隐隐藏）；控制栏隐藏 → 唤出控制栏并把焦点落随机播放（不变）。翻译圆钮在队列页仍渐隐隐藏；队列按钮仍可经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮。**暂停唤醒**（队列页控制栏因暂停出现）现在焦点回封面卡片（旧为队列按钮），属新口径的直接结果。其他行为（返回分层、5s 自动收起、暂停常显、队列 tab 当前页、歌词 tab / 进度条不可聚焦）不变。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.64 更新 §1.3 / §2.3 / §2.4 / §3.3 / §5.3 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-queue-cover-focus-2026-12-30.md`；证据索引：`_work/queue-cover-focus-2026-12-30/verify/README.md`。

**改动**（提交 `001b5d2`，3 文件 +63/−18；未 push、未发版）：
- `ui/screens/PlayerScreen.kt`：`LaunchedEffect(controlsVisible, coverFlowVisible)` 的 `coverFlowVisible && controlsVisible` 分支目标改为 `revealToShuffle ? shuffleFocus : coverRowFocus`（进入队列页 `revealToShuffle=false` → 封面卡片；封面行 ↓ 唤出时 `revealToShuffle=true` → 随机播放）；`coverFlowVisible`（隐藏）→ 封面行；新增 `focusCoverRowWhenReady()` 短重试（6 次 × 40ms，避免封面行挂载前一次 `requestFocus` 静默失败）；预览 / 直接以队列页打开分支只落封面行、空队列不重试，且 `runCatching { ... }.getOrDefault(false)`（原 `.isSuccess` 恒真导致提前 break）；5s 自动收起改用最新 `queueIndex/queueSize`（`latestQueueIndex` / `latestQueueSize`）；`PlayerCoverFlow` 传 `downFocus = if (coverFlowVisible) shuffleFocus else FocusRequester.Cancel`；封面层（控制栏隐藏）根节点 `↓` 仍先消费 → `revealQueueControls()`，控制栏可见时 `↓` 交给封面行 `focusProperties`。
- `ui/player/PlayerQueueFlow.kt`：`PlayerCoverFlow` 新增参数 `downFocus: FocusRequester = FocusRequester.Cancel`；封面行 `focusProperties { up = Cancel; down = downFocus }`（保持在 `focusable` 之前）；用 `rememberUpdatedState(requestFocusOnBrowse)`，滚动 / 定位完成时按最新值决定是否把焦点交回封面行（防止期间按 ↓ 进控制栏后旧 `requestFocusOnBrowse=true` 又把焦点抢回封面行）。
- `PlayerModesUiTest.kt`：新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`；`queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补 `playerCoverRow` 初始焦点断言（9→10）。

**单测**：全量 **242 例 = 240 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（**45 个测试类**，基线 241 = 239 + 2 / 45 类）。`PlayerModesUiTest` 10 例；新增用例覆盖：进入队列页后 `playerCoverRow` 获焦、控制栏可见（随机播放已显示）、翻译隐藏、`→` 后 `selectedIndex` 仍为 `null`（只移焦点不切歌）；既有 `queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补初始焦点断言。Robolectric 下 clickable-only 圆钮不能持焦，`↓` 落随机播放 / 队列按钮焦点链以真机为准。

**构建 / 安装 / AOT**（最终测试包 `_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`，24,510,179 bytes，SHA-256 `8a1f13b1200662d25ec09bb70805b0b8b1d78203170ce1d52349933c2ebd35b9`，release / 0.1.2 / versionCode 3；含 `001b5d2` + `bb7a66d` 3 秒 + 44.63 / 44.63 补充 + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内 `base.apk` 为 3s 包（`31a3feaf…96bf8`，见 `pre-install.txt`；安装前电视 `Awake`、媒体音量 33、停在播放页）；启动后停在首页（`10-final-installed-home.png`）。
- **agent 只做到安装 + AOT + 启动停在首页；未做音量 / 代理 / 关屏等收尾确认**。
- 中间包：`01-launch.png` 为最终包之前的中间构建启动后首页；被最终包取代。3s 包 `fnmusictv-0.1.2-favorite-toast-3s-2026-12-30.apk`（`31a3feaf…96bf8`）未单独做 agent 真机验证。

**真机验收：用户已自测通过（2026-12-30 晚，用户口述验收通过）**。用户已到家在电视上自测 44.64 新焦点行为并口述验收通过；**未提供具体截图 / 测量数据，真机细节以用户口述为准**；agent 未对新焦点行为做真机按键验证。对应用户自测口径（口述通过）：
1. 播放页点队列 tab 进入队列页：控制栏可见（随机 / 列表循环 / 单曲循环 / 收藏 / 增益 5 圆钮、翻译隐藏），焦点在当前曲封面卡片；封面对应当前播放曲。
2. 封面卡片 ←/→：焦点移到相邻封面，当前曲不切歌、播放进度不变；OK 别的歌 → 切歌并退出回播放页；OK 当前曲 → 只关列表回播放页。
3. 封面卡片 ↓（控制栏可见）：焦点到随机播放圆钮（纯白底深色图标）；再 ↓ → 队列按钮；↑ → 回随机；圆钮行 ←/→ 在 5 圆钮间；随机 ← 不动。
4. 封面卡片 ↓（控制栏隐藏，如 5s 自动收起 / 返回收起后）：唤出控制栏并落随机播放。
5. 队列按钮可达性：圆钮行 ↓ → 队列按钮；OK 退出队列页回播放页；↑ 回上次离开的圆钮（首次随机）。
6. 暂停唤醒：队列页暂停（或先暂停再进入 / 恢复再暂停）→ 控制栏出现时焦点回当前曲封面卡片；暂停常显仍成立。
7. 回归：返回分层（控制栏可见 → 收起并回当前曲封面；隐藏 → 直接回播放页）；队列页 5s 自动收起；翻译渐隐；歌词 tab / 进度条不可聚焦；44.62 / 44.63 既有行为不回归。

**已知事项 / 边界**：
1. 真机新焦点行为由用户 2026-12-30 晚在电视上自测并口述验收通过；**无 agent / 用户提供的具体截图、测量或录屏**，细节以用户口述为准；3 秒时长未单独验证；无 44.64 录屏 / 逐项截图 / 测量脚本结果。
2. Robolectric 下 clickable-only 圆钮不能持焦；`↓` 落随机播放、队列按钮 ↑ 回圆钮等真机焦点链以用户口述验收为准。
3. 暂停唤醒 → 封面卡片为 44.64 新口径直接结果；若队列页暂停时按返回仍先收起控制栏（44.62 既有），收起后焦点在封面行。
4. 预览 / 直接以队列页打开时若队列为空不重试封面焦点；预览初始焦点重试上限 60×50ms。
5. 3 秒收藏提示（`bb7a66d`）仅代码 + 包，未做 agent 真机验证、无 3 秒版录屏 / 时长对照；3 秒时长未单独验证；2 秒记录保留为历史。
6. 测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认。

**证据 / 产物**（`_work/queue-cover-focus-2026-12-30/verify/`）：`README.md`（索引）、`wrap-up.txt`、`pre-install.txt`、`00-before.png`（安装前播放页）、`01-launch.png`（中间包启动首页）、`10-final-installed-home.png`（最终包启动首页）；**无新焦点行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `001b5d2` + `bb7a66d`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：队列按钮 OK 退出 / 圆钮行 ↓→队列 / ↑ 回上次圆钮 / 翻译渐隐 / 返回分层 / 5s 自动收起 / 暂停常显 / 队列 tab 当前页 / 歌词 tab 与进度条不可聚焦 / 播放模式 / 收藏提示（除 3 秒时长）/ 其他页面。

---

### 44.65 2026-12-30：队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`）

> **后续**：44.65 未单独记录验收（其改动包含在后续 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题）；本包已被 44.66 首包（`fa17a0e`，`queue-nav`）与 44.66 补充包（`ac224fe`，`queue-nav-fix`）先后取代。本节保留 44.65 当时记录。

**用户口径**（2026-12-30 晚，用户验收通过 44.64 后追加）：队列页封面卡片上按 **←/→** 浏览 / 切歌时，**直接隐藏底部控制栏**；焦点仍在封面卡片、**浏览位置保留**（不回当前曲）；OK 确认切歌不变；控制栏隐藏时 ←/→ 行为不变；**圆钮行内 ←/→ 不受影响**。44.62 / 44.64 其余行为不变（进入 / 暂停唤醒焦点在当前曲封面卡片、控制栏仍显示；封面卡片 ↓ 控制栏可见 → 随机播放圆钮、隐藏 → 唤出控制栏并落随机；返回分层；5s 自动收起 / 暂停常显；队列 tab 当前页；歌词 tab / 进度条不可聚焦）。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.65 更新 §1.3 / §2.3 / §2.4 / §3.3 / §5.3 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-queue-arrow-hide-2026-12-30.md`；证据索引：`_work/queue-arrow-hide-2026-12-30/verify/README.md`。

**改动**（提交 `dc710c1` `fix: 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏`，2 文件 +11/−1；未 push、未发版）：
- `ui/screens/PlayerScreen.kt`：`PlayerCoverFlow(onMove = { delta -> ... })` 在移动 `browseIndex` 后新增 `if (controlsVisible) { controlsVisible = false; revealToShuffle = false }`；只隐藏控制栏，**不调用 `hideQueueControls()`**（后者会 `snapScroll=true; browseIndex=queueIndex` 把自己拉回当前曲），`snapScroll=false` 保持浏览位置；焦点路由 `coverFlowVisible && !controlsVisible → coverRowFocus` 把焦点留在封面行。
- `PlayerModesUiTest.kt`：`enterQueuePageFocusesCurrentCoverWithControlsVisible` 扩展断言——按 `→` 后 `selectedIndex` 仍为 `null`（不切歌）；`advance(600)` 后「随机播放」不存在（控制栏已收起）；`playerCoverRow` 仍获焦。

**单测**：全量 **242 例 = 240 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**；`PlayerModesUiTest` 10/10，`TEST-cn.fnnas.fnmusictv.PlayerModesUiTest.xml` tests=10 / skipped=0 / failures=0 / errors=0；数量不变，扩展断言）。

**构建 / 安装 / AOT**（最终测试包 `_work/apk/fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`，24,510,179 bytes，SHA-256 `789f19f596e37c8b7c41535ec1edd392e9b7a34c1a0ec628276c2b2f32f64c3e`，release / 0.1.2 / versionCode 3；含 `dc710c1` + `001b5d2` + `bb7a66d` 3 秒 + 44.63 / 44.63 补充 + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.64 包（`8a1f13b1…35b9`，见 `pre-install.txt`；安装前电视 `mWakefulness=Awake`）；冷启动 `MainActivity`（COLD，TotalTime 921 ms）后停在首页（`10-installed-home.png`）。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏等收尾未由 agent 确认。

**真机验收：未单独记录验收（44.65 当时用户自测进行中、尚无结果；其改动包含在 44.66 / 44.66 补充包中，44.66 已获用户口述确认无问题）**。本节不写 44.65 单独通过；agent 未对新行为做任何真机按键验证，无 44.65 行为截图 / 录屏 / 测量。历史自测项：
1. 播放页点队列 tab 进入队列页：控制栏可见、焦点在当前曲封面卡片。
2. 封面卡片 ←/→：浏览相邻封面（不切歌）；**控制栏立即收起**；焦点仍在封面卡片；浏览位置保留（不回当前曲）；继续 ←/→ 仍可浏览。
3. 控制栏已隐藏时 ←/→：行为不变；↓ 唤出控制栏并落随机播放；返回直接回播放页。
4. 封面卡片 OK：别的歌切歌并退出回播放页；当前曲只关列表回播放页（不变）。
5. 圆钮行内 ←/→：只在 5 圆钮间移动，控制栏不收起。
6. 暂停态：暂停时控制栏常显；按 ←/→ 收起后不会自动再出现，需 ↓ 唤回；暂停态按返回仍可收起控制栏——请确认是否符合预期。
7. 边界：队列首 / 末卡片按越界 ←/→ 会收起控制栏（位置不变）。
8. 回归：5s 自动收起、暂停常显、返回分层、队列 tab 当前页、歌词 tab / 进度条不可聚焦、44.64 封面焦点 / ↓ 落随机 / 暂停唤醒回封面、44.62 / 44.63 既有行为。

**已知事项 / 边界**：
1. **44.65 未单独记录验收**：其改动包含在 44.66 / 44.66 补充包中，44.66 已获用户口述确认无问题；agent 未做任何行为按键验证；无 44.65 真机截图 / 录屏 / 测量。
2. **暂停态与「暂停常显」字面**：暂停时控制栏不自动收起（常显），但 **←/→ / 返回仍可手动收起**；←/→ 收起后 `isPlaying=false` 不再触发常显 effect，控制栏**不会自动再出现**，需 ↓ 唤回（或返回直接退出队列页）。未宣称暂停态始终可见。
3. **边界卡片**：队列首 / 末卡片按越界 ←/→ 仍触发 `onMove` → `controlsVisible=false`（浏览位置不变，控制栏仍收起）。
4. **未加 `coverFlowVisible` 防护**：`onMove` 收起分支只判断 `controlsVisible`，未额外判断 `coverFlowVisible`（当前依赖封面行仅在队列页可见 / 可聚焦）；**退出动画窗口**内封面行是否仍可能收到 ←/→ 未真机验证。
5. **增益胶囊指针展开等极端路径**：增益展开时焦点在圆钮 / 胶囊、不在封面行，不触发 `onMove`；未真机复测。
6. **焦点 / 位置**：代码预期焦点留 `playerCoverRow`、浏览位置保留（`snapScroll=false`，不重置 `browseIndex`）；真机效果待用户确认。
7. Robolectric 下 clickable-only 圆钮不能持焦；真机焦点链细节以用户自测为准。
8. 测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认。
9. 44.64 包（`8a1f13b1…35b9`）已被本包取代；44.64 用户口述验收通过保留；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。

**证据 / 产物**（`_work/queue-arrow-hide-2026-12-30/verify/`）：`README.md`（索引）、`build-report.txt`、`unit-test.log`、`assemble-release.log`、`pre-install.txt`、`install.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`（冷启动首页）；**无 44.65 行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `dc710c1`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：播放 / 暂停、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、圆钮行 ←/→、队列按钮焦点链、返回分层、5s 自动收起 / 暂停常显、44.61 / 44.62 / 44.63 / 44.64 既有行为、其他页面。


### 44.66 2026-12-30：队列页圆钮 ↑ 回上次浏览卡片 / 封面卡片返回直退 / 退出隐藏控制栏（`fa17a0e`）

> **44.66 补充（`ac224fe`）见下节**：用户实测 44.66 首包后反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」；已由 44.66 补充修复（2s 缓冲瞬时暂停抑制窗口）。本节保留 44.66 首包（`fa17a0e`）事实：245 例 / `PlayerModesUiTest` 13 / `queue-nav` 包（`05d637a6…f9323`）；最终计数、包与修复行为以下节 44.66 补充为准；**44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）**。

**用户口径**（2026-12-30 晚，用户追加并逐条确认；在 44.64 / 44.65 基础上）：
- A. 队列页底部控制栏**圆钮行全部 5 颗**（随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益收起态）按 **↑** → 焦点回到**上次浏览的那张封面卡片**（`browseIndex` 对应卡；例：a 播放中、浏览到 c → ↓ 随机 → ↑ 回 c）；控制栏保持显示；音频增益展开时 ↑ 仍调档位。
- B. 队列页返回：焦点在**封面卡片**（控制栏可见或隐藏）→ **直接退出队列页回播放页**；封面飞回、控制栏同步淡出；落到播放页时控制栏隐藏、焦点播放页根节点。焦点在**控制栏**（圆钮 / 队列按钮）→ 返回先收起控制栏、焦点回上次浏览的卡片（不重置到当前曲），仍在队列页；再按返回才退出（隐藏控制栏 + 根节点）。
- C. 队列页播放中 5s 自动收起：保留最后浏览位置（不重置到当前曲），焦点回该卡。
- D. 封面卡片按 OK（别的歌切歌 / 当前曲只关列表）：确认逻辑不变；退出后播放页控制栏隐藏、焦点根节点。
- E. 队列按钮（胶囊右侧）OK 退出：保持 44.62：播放页控制栏显示 + 焦点队列按钮。
- F. 44.62 / 44.64 / 44.65 其它行为保持（进入队列页默认焦点当前曲封面 + 控制栏显示；封面卡片 ↓ → 随机；封面卡片 ←/→ 收起控制栏并保留位置；翻译渐隐；歌词 / 进度条不可聚焦；圆钮行 down → 队列按钮；队列按钮 ↑ → 上次圆钮）。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.66 更新 §0 / §1.3 / §2.3 / §2.4 / §3.1 / §3.3 / §5.3 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-queue-nav-2026-12-30.md`；证据索引：`_work/queue-nav-2026-12-30/verify/README.md`。

**改动**（提交 `fa17a0e` `fix: 队列页圆钮↑回卡片 / 卡片返回直退 / 退出隐藏控制栏`，4 文件 +147/−59；未 push、未发版）：
- `ui/screens/PlayerScreen.kt`：新增 `coverRowFocused` 状态与 `PlayerCoverFlow(onFocusChanged = { ... })`（焦点回到卡片时同时清 `revealToShuffle`）；新增 `exitQueueToPlayer()`（`returnFocusToQueue=false; revealToShuffle=false; coverFlowVisible=false; controlsVisible=false; coverRowFocused=false`）用于封面卡片返回 / OK（含当前曲只关列表）；`confirmSelection` 同口径（`browseIndex=index`）；`closeQueueFlow` 仅保留给队列按钮 OK（`returnFocusToQueue=true; controlsVisible=true`）；`hideQueueControls()` 只 `controlsVisible=false; revealToShuffle=false`（不再重置 `browseIndex` / `snapScroll`）；`handleDismissChrome` 队列分支改为 `if (controlsVisible && !coverRowFocused) hideQueueControls() else exitQueueToPlayer()`；自动收起 effect 去掉 `browseIndex` 重置与 `latestQueueIndex/latestQueueSize`；`onMove` 收起条件收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`；`onBack = ::exitQueueToPlayer`；`PlayerControlBar` 传 `queueCoverFocus = coverRowFocus`。
- `ui/player/PlayerChrome.kt`：`PlayerControlBar` 新增 `queueCoverFocus` 参数；`circleUpFocus = if (queuePage) queueCoverFocus else FocusRequester.Cancel`，随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态 5 颗的 `upFocus` 全部改用该值；队列按钮 ↑ 仍按 `lastCircle` 回上次圆钮；增益展开时 `GainCapsuleButton` 的 `onPreviewKeyEvent` 先吞 ↑ 调级。
- `ui/player/PlayerQueueFlow.kt`：`PlayerCoverFlow` 新增 `onFocusChanged: (Boolean) -> Unit = {}`，封面行 `onFocusChanged { onFocusChanged(it.isFocused) }`（在 `focusable()` 之前）；`snapScroll` 注释同步（不再用于「收起控制栏回当前曲」）。
- `PlayerModesUiTest.kt`：拆 `queuePageHiddenControlsAndDownRevealsThemThenBackLayers` → `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome`、`queuePageHiddenControlsBackExitsWithHiddenChrome`、`queuePageAutoHideKeepsLastBrowsedCard`；`coverRowLeftRightMovesFocusAndOkConfirmsOtherTrack` / `coverRowOkOnCurrentTrackClosesQueueWithoutSelecting` 退出断言改为「关闭译文」不存在 + `player-root` 获焦（10→13）。

**单测**：全量 **245 例 = 243 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**；`TEST-cn.fnnas.fnmusictv.PlayerModesUiTest.xml`：tests=13 / skipped=0 / failures=0 / errors=0）。新增 / 拆分的用例覆盖：隐藏态 ↓ 唤出控制栏（随机 / 列表循环 / 队列 tab 选中）；控制栏可见、焦点在封面卡片按返回 → 直接退出、控制栏隐藏、`player-root` 获焦；隐藏态封面卡片按返回 → 同样退出；隐藏态先浏览到第 2 张 → ↓ 唤出 → 6s 自动收起 → OK 选中第 2 张（验证保留浏览位置）；封面卡片 OK 退出后控制栏隐藏 + `player-root` 获焦。Robolectric 下 clickable-only 圆钮 / 队列按钮不能持焦，**圆钮 ↑ 回卡片**与**焦点在控制栏按返回先收控制栏**两条只能真机验证。

**构建 / 安装 / AOT**（44.66 首包（已被 44.66 补充 `queue-nav-fix` 包取代） `_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`，24,510,179 bytes，SHA-256 `05d637a6848de6681fea00c20e2252d50aab2b659d79d97c0d43a859663f9323`，release / 0.1.2 / versionCode 3；含 `fa17a0e` + 44.65 / 44.64 / 44.63 / 44.62 / 44.61 等既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.65 包（`789f19f5…c3e`，见 `pre-install.txt`；安装前电视 `mWakefulness=Awake`）；冷启动 `MainActivity`（COLD，TotalTime 796 ms）后停在首页（`10-installed-home.png`）。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏等收尾未由 agent 确认。
- 构建报告写于代码提交前（`build-report.txt` 记 HEAD `b7f261b` / 工作区 4 文件 +147/−59 未提交）；随后代码提交为 `fa17a0e`，涉及文件与增删行数一致。

**真机验收：首包未通过验收（用户实测反馈问题）；修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**。用户实测 44.66 首包并反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」；该问题由 44.66 补充 `ac224fe` 修复（见下节）；**修复后用户已确认无问题（2026-12-30 晚，用户口述验收通过）**；agent 未对新行为做任何真机按键验证，无 44.66 行为截图 / 录屏 / 测量。以下为 44.66 首包历史自测项（除第 7 项「封面卡片 OK」的退出表现以 44.66 补充为准外，其余仍适用于 44.66 补充；用户已口述确认无问题）：
1. 播放页点队列 tab 进入队列页：控制栏可见、焦点在当前曲封面卡片（44.64 不变）。
2. 封面卡片 ←/→ 浏览到别的歌（如 c；不切歌、控制栏收起）；按 ↓ 唤出控制栏并落随机播放；按 ↑ → **焦点回到 c 封面卡片**，控制栏保持显示（44.66 A）。再按返回 → 直接回播放页（控制栏隐藏、焦点根节点）。
3. 控制栏可见、焦点在封面卡片（刚进入 / ↑ 回卡片后）按返回：直接退出回播放页；封面飞回、控制栏同步淡出；落播放页控制栏隐藏、焦点在播放页根节点（按 OK 切播放 / 暂停、←/→ 快进快退）。
4. 控制栏隐藏、焦点在封面卡片按返回：同样直接退出（控制栏保持隐藏、焦点根节点）。
5. 焦点在控制栏（圆钮 / 队列按钮）按返回：先收起控制栏、焦点回上次浏览的卡片 c（不重置到当前曲 a），仍在队列页；再按返回才退出（隐藏控制栏 + 根节点）。
6. 队列页播放中 5s 自动收起：保留最后浏览位置（回 c，不重置到 a），焦点回 c；OK 选中的是 c。
7. 封面卡片 OK：别的歌切歌并退出 / 当前曲只关列表；退出后播放页控制栏隐藏、焦点根节点（44.66 D）。
8. 圆钮行 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）分别按 ↑ → 均回上次浏览的卡片 c、控制栏保持显示；增益展开时 ↑ 仍调档位（+1 dB），不跳回卡片。
9. 队列按钮（胶囊右侧）OK 退出：播放页控制栏显示 + 焦点队列按钮（44.62 / 44.66 E 不变）；队列按钮 ↑ 仍回上次圆钮。
10. 暂停态：确认退出队列页回播放页时控制栏同样隐藏（按用户「退出隐藏」口径）；暂停常显、←/→ 收起后不自动再出现等 44.65 边界仍成立。
11. 回归：进入 / 暂停唤醒焦点当前曲封面；封面卡片 ↓ → 随机；←/→ 收起控制栏并保留位置；翻译渐隐；歌词 / 进度条不可聚焦；圆钮行 ↓ → 队列按钮；模式切换重排队列回当前曲；44.62 / 44.63 既有行为。

**已知事项 / 边界**：
1. **44.66 首包用户实测反馈问题**（OK 切歌后控制栏未立刻隐藏；已由 `ac224fe` 修复，见下节）；修复后用户已确认无问题（2026-12-30 晚，口述验收通过）；agent 未做任何行为按键验证；无 44.66 真机截图 / 录屏 / 测量。
2. **暂停态退出**：暂停态退出队列页回到播放页时控制栏同样隐藏（按用户确认的「退出隐藏」口径；`LaunchedEffect(state.isPlaying)` 只在 `isPlaying` 变化时触发，不会在退出瞬间重新拉起控制栏）；退出后播放页暂停态需按任意键（OK / 方向键）唤出控制栏，未宣称暂停态退出后控制栏仍显示。
3. **Robolectric 限制**：clickable-only 圆钮 / 队列按钮不能持焦，**圆钮 ↑ 回卡片**与**焦点在控制栏按返回先收控制栏**只能真机验证；单测覆盖隐藏态 ↓ 唤出、卡片返回直退、自动收起保留位置、OK 退出断言。
4. **模式切换重排队列**：仍按 44.62 回到当前曲（`LaunchedEffect(state.queue.map { it.guid })` → `browseIndex=queueIndex; snapScroll=true`）；自动收起 / 返回收起不再重置，模式重排仍重置。
5. **队列按钮 ↑**：仍回上次圆钮（`lastCircle`），不改为封面卡片；只有圆钮行 5 颗 ↑ 回卡片。
6. **退出动画 / 新焦点口径**：`exitQueueToPlayer()` 同时置 `coverFlowVisible=false; controlsVisible=false`；封面退场 460ms（`FLOW_EXIT_MS`）、控制栏淡出 350ms（`CHROME_FADE_OUT_MS`）同步开始；焦点由 `LaunchedEffect(controlsVisible, coverFlowVisible)` → `playerFocus` 落根节点；逐帧观感 / 焦点落点真机待确认。
7. **队列按钮 OK 特例**：唯一回队列按钮 + 控制栏显示的退出路径（`closeQueueFlow`）；封面卡片返回 / OK 不再回队列按钮。
8. **`onMove` 收起条件**：44.66 收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`（增益展开时不会误收起）。
9. 44.65 包（`789f19f5…c3e`）、本包 `queue-nav`（`05d637a6…f9323`）均已被 44.66 补充包 `queue-nav-fix` 取代；**44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）**；44.65 未单独记录验收；44.64 用户口述验收通过保留；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。
10. 测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认。

**证据 / 产物**（`_work/queue-nav-2026-12-30/verify/`）：`README.md`（索引）、`build-report.txt`、`unit-test.log`、`unit-test-timing.txt`、`assemble-release.log`、`assemble-release-timing.txt`、`apk-verify.txt`、`apk-sha256.txt`、`apk-size.txt`、`sign.log`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`（冷启动首页）；**无 44.66 行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `fa17a0e`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**本包（`queue-nav`，`05d637a6…f9323`）已被 44.66 补充包 `queue-nav-fix`（`5360cfe7…0f55`）取代，最终证据见下节**。**未改**：播放 / 暂停、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列按钮 ↑ 回上次圆钮、封面卡片 ←/→ 收起控制栏、进入队列页默认焦点、翻译渐隐、歌词 / 进度条不可聚焦、44.61 / 44.62 / 44.63 / 44.64 / 44.65 已保留行为（除本节改写的返回 / 收起 / 退出 / 自动收起语义）、其他页面。



### 44.66 补充 2026-12-30：队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`）

**用户反馈 / 口径**（2026-12-30 晚，用户对 44.66 首包实测）：用户反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」。固化为要求：队列页封面卡片 OK 切歌（别的歌）退出后，播放页控制栏应保持隐藏，不能在封面落位时重新出现；真正暂停仍按既有「暂停常显」显示控制栏；其它 44.66 行为不变。

**根因**：OK 切歌会 `seekTo` 新曲并重新缓冲，ExoPlayer 在缓冲期间先报 `isPlaying=false`，随后恢复 `true`。旧实现里 `LaunchedEffect(state.isPlaying)` 只要 `!isPlaying` 就 `controlsVisible=true; interactionEpoch++`（暂停常显），于是切歌瞬间的缓冲暂停把 `confirmSelection` 刚隐藏的播放页控制栏重新拉出（封面飞回结束后看到控制栏仍在 / 重新出现）。

**改动**（提交 `ac224fe` `fix: 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（44.66 补充）`，2 文件 +64/−2：`PlayerScreen.kt` +25/−1 / `PlayerModesUiTest.kt` +39/−1；父提交 `fa17a0e`；未 push、未发版）：
- `ui/screens/PlayerScreen.kt`：新增 `QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L` 与 `suppressPauseReveal`；`confirmSelection(index)` 开头置 `suppressPauseReveal = true`（切歌缓冲窗口）；`LaunchedEffect(state.isPlaying)` 改为 `if (state.isPlaying) suppressPauseReveal = false else if (!suppressPauseReveal) { controlsVisible = true; interactionEpoch++ }`；新增 `LaunchedEffect(suppressPauseReveal)`：为 true 时 `delay(2000)` 后置 false 兜底（即使没走 false 分支，2s 后也恢复暂停常显）。
- `PlayerModesUiTest.kt`：`setPlayer` 新增 `afterSelect: ((Int) -> Unit)? = null` 钩子（`onSelectQueueIndex` 回调里触发）；新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`：隐藏态 → 浏览到第 2 张 → OK（回调里 `playing=false` 模拟缓冲瞬时暂停）→ 600ms 后「随机播放」「关闭译文」均不存在；恢复 `playing=true` 后 400ms 仍不存在；之后再真正 `playing=false` → 控制栏出现（「关闭译文」「播放队列」）。

**单测**：全量 **246 例 = 244 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**；`PlayerModesUiTest` 13→**14**，14/14；`PlayerPauseChromeTest` 当时 4/4）。**44.67 后全量 248 = 246 + 2、`PlayerPauseChromeTest` 6，见 44.67 节。**

**构建 / 安装 / AOT**（最终测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`，24,510,179 bytes，SHA-256 `5360cfe7371bab2c30c93e0b196d7d0ad21e57048d1a311aa11ac891b1c50f55`，release / 0.1.2 / versionCode 3；含 `ac224fe` + `fa17a0e` + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.66 首包（`05d637a6…f9323`，见 `pre-install.txt`；安装前 `mWakefulness=Awake`、`STREAM_MUSIC streamVolume:23`、`http_proxy=:0`、`stay_on_while_plugged_in=0`）；冷启动 `MainActivity`（COLD，TotalTime 930 ms）后停在首页（`10-installed-home.png`）。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏未改动（`STREAM_MUSIC streamVolume:23`、`http_proxy=:0`、`stay_on_while_plugged_in=0`）。
- DEX 对比：`classes2.dex` 变化（9,890,784 bytes / `d20a4524…b3c` vs 旧 9,888,872 / `2e66371a…3a2`），确认修复进入 release 包；`zipalign -c` / `apksigner verify` 通过（v2/v3）。

**真机验收：修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**。修复后真机由用户自测，用户反馈「ok 没什么问题了」；agent 未发送任何遥控按键，无 44.66 补充行为截图 / 录屏 / 测量（本报告不写 agent 真机通过）。历史自测项（用户已口述确认无问题）：
1. 队列页隐藏态浏览到别的歌 → OK 切歌并退出：封面飞回左列落位后，播放页控制栏保持隐藏（不出现 5 圆钮 / 关闭译文）；按 OK / 方向键可唤出控制栏。
2. 队列页控制栏可见时 OK 切歌（别的歌）：退出后播放页控制栏同样隐藏；封面落位瞬间不再闪出控制栏。
3. 切歌后等 2 秒以上，再按暂停（或外部暂停）：控制栏应正常常显（暂停常显未被破坏）。
4. 缓冲瞬时暂停恢复播放后：控制栏仍隐藏（不因 `isPlaying` 回 true 而出现）。
5. 真正暂停恰好发生在切歌后 2 秒内且随后一直暂停：按已知边界不会自动补显示控制栏，需按键唤出——请确认是否符合预期 / 是否可接受。
6. 回归：44.66 其余行为（圆钮 ↑ 回卡片、焦点在封面卡片返回直退、焦点在控制栏返回先收控制栏、5s 自动收起保留浏览位置、队列按钮 OK 保持控制栏显示 + 队列按钮、44.65 ←/→ 收起、44.64 默认焦点）与既有 44.62 / 44.63 行为；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题）。

**已知事项 / 边界**：
1. **修复后由用户口述确认无问题（2026-12-30 晚；无 agent / 用户具体截图或测量）**：agent 未做任何行为按键验证；无 44.66 补充真机截图 / 录屏 / 测量。**用户已实测 44.66 首包并反馈上述问题，首包未通过验收；修复后用户已确认无问题（口述验收通过）**。
2. **2s 抑制窗口**：`QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` 仅覆盖切歌瞬间；`isPlaying` 回 `true` 立即清抑制；`LaunchedEffect(suppressPauseReveal)` 2s 定时兜底（即使没走 false 分支也恢复暂停常显）。**已知边界**：若真正暂停恰发生在 2s 内且随后一直 `false`，控制栏不会自动补显示，需任意键唤出。
3. **只影响队列页 OK 切歌**：`confirmSelection` 才置抑制；封面卡片返回 / 当前曲关列表 / 队列按钮 OK 等其它退出路径不置抑制；其它页面 / 播放页暂停常显不变。
4. **窗口期间其它行为**：切歌后 `suppressPauseReveal=true` 时若用户真实暂停，不会自动展开控制栏（见边界 2）；按任意键仍可唤出。
5. 44.66 首包 `05d637a6…f9323` 已被本包取代；`fa17a0e` 行为与已知边界（暂停态退出隐藏控制栏、Robolectric 焦点限制、模式切换重排回当前曲、队列按钮 ↑ 仍回上次圆钮）保留；**44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）**；44.64 用户口述验收通过保留；44.65 未单独记录验收；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。
6. 测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认（安装前后一致）。

**证据 / 产物**（`_work/queue-nav-fix-2026-12-30/verify/`）：`README.md`（索引）、`build-report.txt`、`unit-test.log`、`unit-test-counts.txt`、`unit-test-timing.txt`、`assemble-release.log`、`assemble-release-timing.txt`、`apk-verify.txt`、`apk-sha256.txt`、`apk-size.txt`、`sign.log`、`zipalign.log`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`（冷启动首页）；**无 44.66 补充行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `ac224fe` + `fa17a0e`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、圆钮 ↑ / 返回 / 自动收起 / 退出语义（除切歌瞬时暂停抑制）、队列按钮 OK 特例、翻译渐隐、歌词 / 进度条不可聚焦、其他页面。


### 44.67 2026-12-30：从别页进入播放页默认隐藏底部控制栏（`31f0ab2`）

> **44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/player-entry-hidden-2026-12-30/verify/10-installed-home.png`），未发送任何遥控按键。**44.66 / 44.66 补充此前已获用户口述确认无问题（2026-12-30 晚，口述验收通过）**；44.65 未单独记录验收；44.64 用户口述验收通过保留。

**用户口径**（2026-12-30 晚，用户追加并逐条确认；在 44.53 / 44.66 基础上）：
- A. 从**别的页面进入播放页**（首页「为你精选」、喜爱歌曲、专辑页「播放」、顶栏「正在播放」等**所有进入方式**）**默认不显示底部控制栏**。
- B. **即使进入时已暂停**也默认隐藏（按任意键再唤出）。
- C. **第一下按键沿用旧隐身态规则**：任意键只唤出控制栏并**消费该键**（不切歌 / 不暂停 / 不快进快退）。
- D. **只影响「进入播放页」那一下**：队列页返回（队列按钮 OK：播放页控制栏显示 + 焦点队列按钮）等页内行为不受影响。
- E. **44.53 暂停常显保留**：进入播放页之后**播放过**再真正暂停（`isPlaying` true→false）仍展开控制栏；**进入瞬间的暂停不再自动展开**。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.67 更新 §0 / §1.2 / §1.3 / §2.3 / §2.5 / §3.1 / §3.5 / §5.3 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-player-entry-hidden-2026-12-30.md`；证据索引：`_work/player-entry-hidden-2026-12-30/verify/README.md`。

**改动**（提交 `31f0ab2` `feat: 从别页进入播放页默认隐藏底部控制栏`，3 文件 +92/−10：`AppRoot.kt` +2 / `PlayerScreen.kt` +14/−5 / `PlayerPauseChromeTest.kt` +76/−5；父提交 `1f17145`；未 push、未发版）：
- `ui/AppRoot.kt`：播放页调用点新增 `chromeInitiallyVisible = false`（正常应用入口默认隐藏控制栏）。
- `ui/screens/PlayerScreen.kt`：`chromeInitiallyVisible` **默认值仍为 true**（仅预览 / 截图 / 测试直接使用本组件时保留控制栏可见的旧画面）；新增 `pauseRevealArmed = remember { mutableStateOf(state.isPlaying) }`（初值取进入时 `isPlaying`）；`LaunchedEffect(state.isPlaying)`：`isPlaying` 时 `suppressPauseReveal = false; pauseRevealArmed = true`；`!isPlaying` 分支条件改为 `!suppressPauseReveal && pauseRevealArmed` 才 `controlsVisible = true; interactionEpoch++`（保留 44.66 补充的 `suppressPauseReveal` 2s 抑制窗口）。效果：进入时暂停 → 不展开；播放过再暂停 → 常显；进入时播放 → 默认隐藏，首键唤出后 5s 自动收起，播放过再暂停常显。
- `PlayerPauseChromeTest.kt`：改写 `pausedChromeShowsImmediatelyAndStaysVisible` → `pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible`；新增 `pausedEntryStaysHiddenUntilFirstDirectionDown`、`playingEntryStartsWithChromeHiddenUntilFirstKey`；`setPlayer` 增加 `toggleCount` 计数与 `press(key)` helper（`onRoot().performKeyInput`）；`resumeRestoresFiveSecondAutoHide`、`pausedBadgeShowsOnlyWhilePaused`、`timeLabelsAreZeroPadded` 保留（4→6）。

**单测**：全量 **248 例 = 246 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**；`PlayerPauseChromeTest` 4→**6**，6/6；`PlayerModesUiTest` 14/14）。新增 / 改写覆盖：进入时暂停 500ms / 6s 仍隐藏；第一下 OK 只唤出、不播放（`onToggle` 未调用）；第二下 OK 才播放；播放过再暂停常显 >10s；进入时暂停第一下 ↓ 也只唤出并消费；进入时播放默认隐藏、6s 仍隐藏；第一下 ↓ 只唤出不暂停；唤出后恢复 5s 自动收起。**边界**：Robolectric 仅测 `PlayerScreen` + `chromeInitiallyVisible=false` 的显式传参场景；`AppRoot` 真实入口传 false 由代码审查 + 用户真机确认（单测不启动完整 App 导航）。

**构建 / 安装 / AOT**（最新测试包 `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`，24,510,179 bytes，SHA-256 `82b0853067c9c5860d0af6d93332d2e0978dd9e676f4b32c3a5db44b381ba5d4`，release / 0.1.2 / versionCode 3；含 `31f0ab2` + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.66 补充包 `queue-nav-fix`（`5360cfe7…0f55`，见 `pre-install.txt`）；冷启动 `MainActivity`（COLD，TotalTime 1079 ms）后停在首页（`10-installed-home.png`，1920×1080，975,569 bytes）。
- 构建：release 构建成功（墙钟 19.85s）；`zipalign -c` 通过、`apksigner verify` 通过（v2/v3）；`classes2.dex` 变化（9,890,784 / `d20a4524…b3c` → 9,892,700 / `dbce19ea…4362`），确认改动进入 release 包。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏未改动（安装前后一致：`STREAM_MUSIC streamVolume:24`、`STREAM_SYSTEM 100`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Awake`、`mStayOn=false`）。

**真机验收：用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**。agent 未发送任何遥控按键，无 44.67 行为截图 / 录屏 / 测量（本报告不写 agent 真机通过）。历史自测项（用户已口述确认无问题）：
1. 首页「为你精选」点歌进入播放页 → 控制栏默认隐藏（不出现 5 圆钮 / 关闭译文）；第一下任意键只唤出控制栏、不切歌 / 不暂停；再从「喜爱歌曲」、专辑页「播放」、顶栏「正在播放」分别进入 → 同样默认隐藏。
2. 进入时已暂停 → 控制栏仍默认隐藏；按任意键唤出后不再 5s 收起（暂停态，需返回关闭）。
3. 进入后播放中：第一下 ↓ 只唤出、不暂停 / 不切歌；控制栏出现后不操作 5s → 自动收起；再按任意键重新唤出。
4. 播放过之后真正暂停（根节点 OK 或外部暂停）→ 控制栏常显、不自动收起；恢复播放后 5s 自动收起。
5. 进入后打开队列页，再按队列按钮 OK 返回播放页 → 控制栏显示 + 焦点队列按钮（不受 44.67 影响）；封面卡片返回 / 切歌退出 → 控制栏隐藏 + 焦点根节点（44.66 不变）。
6. 44.66 回归：进入队列页默认焦点当前曲封面、控制栏显示；圆钮 ↑ 回上次浏览卡片；5s 自动收起保留浏览位置；OK 切歌后控制栏不闪出；44.65 ←/→ 收起控制栏；44.64 默认焦点；44.62 / 44.63 既有行为。
7. 弱网 / 从顶栏「正在播放」进入时观察：若播放器瞬间缓冲 / 切歌出现 `isPlaying` true→false，控制栏是否会被拉出（见已知边界 1）。
8. 离线预览（PreviewActivity / 截图）画面是否保持与之前一致（`chromeInitiallyVisible` 默认 true）。

**已知事项 / 边界**：
1. **从顶栏「正在播放」进入时缓冲 / 切歌**：若播放器瞬间缓冲 / 切歌造成 `isPlaying` true→false，`pauseRevealArmed` 已为 true（进入时 `isPlaying` 为 true）仍可能触发暂停常显、拉出控制栏（弱网待观察）。
2. **进入时暂停 → 唤出后不再 5s 收起**：进入时暂停控制栏隐藏；首下按键唤出后因处于暂停态按「暂停常显」保留（`isPlaying` 未变化，不再触发收起），需返回关闭播放页。符合 44.53 暂停常显语义，但为新的组合边界。
3. **PreviewActivity / 离线预览不变**：`PlayerScreen` 的 `chromeInitiallyVisible` 默认仍 true；仅 `AppRoot` 真实入口传 false。预览 / 截图 / 测试直接使用时控制栏仍默认显示。
4. **44.66 补充抑制窗口保留**：`suppressPauseReveal`（队列页 OK 切歌 2s 抑制）与 `pauseRevealArmed` 同时生效；`confirmSelection` 路径仍不拉出控制栏。
5. **单测与真实入口**：Robolectric 只覆盖 `PlayerScreen(chromeInitiallyVisible=false)` 行为；`AppRoot` 传参、所有进入路径由代码审查 + 用户真机确认。
6. **历史**：44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；44.65 未单独记录验收；44.64 口述验收通过；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。上一包 `queue-nav-fix`（`5360cfe7…0f55`）已被本包取代。
7. **收尾**：测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认（安装前后一致；未关屏）。

**证据 / 产物**（`_work/player-entry-hidden-2026-12-30/verify/`）：`README.md`（索引）、`build-report.txt`、`unit-test.log`、`unit-test-counts.txt`、`unit-test-timing.txt`、`assemble-release.log`、`assemble-release-timing.txt`、`apk-verify.txt`、`apk-sha256.txt`、`apk-size.txt`、`sign.log`、`zipalign.log`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`head-commit.txt`、`dexdiff.txt`、`workspace-status.txt`、`10-installed-home.png`（冷启动首页）；**无 44.67 行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `31f0ab2`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列页焦点 / 返回 / 自动收起 / 退出语义、44.61 / 44.62 / 44.63 / 44.64 / 44.65 / 44.66 已保留行为（除播放页进入默认隐藏控制栏与暂停常显条件）、其他页面。

### 44.68 2026-12-31 凌晨：从首页点进卡片后返回首页焦点回到刚才点开的卡片（`102b0c4`）

> **用户实测 44.68 首包（`102b0c4`）后反馈「返回首页时顶栏『主页』先闪一下白色气泡（约 0.4s）再到卡片」（首包未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）**。补充修复见下方「44.68 补充」一节；首包 agent 只做到安装 + AOT + 冷启动停在首页（`_work/home-focus-return-2026-12-31/verify/10-installed-home.png`），未发送任何遥控按键。**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）保留；44.66 / 44.66 补充用户已确认无问题；44.65 未单独记录验收；44.64 用户口述验收通过保留。**

**用户反馈 / 需求**（2026-12-30 晚 / 31 凌晨）：
- 从首页点进任意卡片（歌单 / 为你精选 / 喜爱歌曲 / 专辑 / 最近播放等）再返回首页后，焦点没有回到刚才点进去的那张卡片，而是回到顶栏「主页」。
- 要求：返回首页时焦点回到刚才点开的卡片。

**行为口径**（已实现）：
- 首页卡片 key = `hero:<HeroCard.id>` / `recent:<album.guid>` / `new:<album.guid>` / `favorite:<track.guid>`。
- 点卡片时**先上报 key 再执行原动作**（起播进播放页 / 打开专辑、歌手 / 打开 `HeroAction.OpenRecent`、`OpenNew` 根页）。
- 返回首页（关闭播放页 / 关闭 overlay 回首页 / Back 返回）时，若该卡仍在首页数据，焦点请求到该卡（通过现有 `focusSection` / `revealCard` 把分区和横向行滚到该卡），**不再聚焦顶栏「主页」**。
- 若卡已不在首页数据 / 还原失败：消费 key 并回退顶栏「主页」。
- 首次冷启动首页仍聚焦顶栏「主页」。
- 顶栏换根（`selectNav`）、双击返回落顶栏（`jumpToTopNav`）、退出登录 / 重新登录清空待还原 key；关闭 overlay / 关闭播放页回首页**保留** key（那是还原路径）；`play` / `open` / `openAlbum` / `openArtist` 不清。
- 队列页 / 播放页 44.62～44.67 行为不变。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.68 更新 §1.6 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-home-focus-return-2026-12-31.md`；证据索引：`_work/home-focus-return-2026-12-31/verify/README.md`。

**改动**（提交 `102b0c4` `fix: 返回首页聚焦刚才点开的卡片（44.68）`，4 文件 +497/−61：`AppViewModel.kt` +14 / `HomeContent.kt` +263/−61 / `HomeScreen.kt` +3 / 新增 `HomeFocusReturnTest.kt` +278；父提交 `2100c60`；未 push、未发版）：
- `ui/AppViewModel.kt`：新增 `homeReturnFocus by mutableStateOf<String?>(null)`（KDoc 说明返回首页还原用途）；`loginSuccess` / `logout` / `selectNav` / `jumpToTopNav` 清空；`play` / `open` / `openAlbum` / `openArtist` / `closeOverlay` / `closePlayer` 不清。
- `ui/screens/HomeScreen.kt`：传 `restoreFocusKey = vm.homeReturnFocus`、`onRestoreFocusConsumed = { vm.homeReturnFocus = null }`；`HomeCallbacks` 构造加 `onHomeCardActivated = { key -> vm.homeReturnFocus = key }`。
- `ui/screens/HomeContent.kt`：`HomeCallbacks` 新增 `onHomeCardActivated: (String) -> Unit = {}`（带默认值，预览 / 截图调用无需改）；`HomeContent` 新增 `restoreFocusKey: String? = null`、`onRestoreFocusConsumed: () -> Unit = {}`；分区标题抽为 `SectionHero` / `SectionRecent` / `SectionNew` / `SectionFavorite` 常量，`sectionOfFocusKey` 映射 key → 分区；`heroFocus` / `recentFocus` / `newFocus` / `favoriteFocus`（喜爱歌曲只覆盖渲染前 20 首）`FocusRequester` 提升到页面级，`cardFocus` 按 key 建映射，`latestCardFocus = rememberUpdatedState(cardFocus)` 跟随刷新；`HeroRow` / `AlbumRow` / `TrackRow` 接收 requester 列表，卡片节点用 `key(card.id / album.guid / track.guid)` 绑定，点击时先 `onHomeCardActivated("hero:..." / "recent:..." / "new:..." / "favorite:...")` 再调原回调；`LaunchedEffect(Unit)` 首次组合优先还原：若有 key 且映射命中，等首帧挂载 + 分区 `sectionTops` 就绪后做 **6 次短重试**（先 80ms 后 60ms×5）`requestFocus()`，成功即 `onRestoreFocusConsumed()` 并跳过顶栏循环；重试期间 `navFocused` 为 true 则 `break` 放弃；`latestCardFocus[key]` 为空（刷新移除）则 break；失败 / 卡不存在 → 消费 key 并回退原顶栏「主页」焦点循环。
- 新增 `HomeFocusReturnTest.kt`（8 例）：点 hero / 最近播放 / 最新发行 / 喜爱歌曲卡时先上报对应 key 再调原回调；`existingCardRestoreKeyIsConsumedOnce`；`missingCardRestoreKeyIsConsumedAndFallsBack`；`coldStartWithoutRestoreKeyDoesNotConsume`；`appViewModelKeepsOrClearsHomeReturnFocusPerContract`（`open` / `closeOverlay` 不清，`selectNav` / `jumpToTopNav` 清）。
- **未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列页焦点 / 返回 / 自动收起 / 退出语义、44.61～44.67 已保留行为、其他页面；正式包仍 0.1.2 / ui80。

**单测**：全量 **256 例 = 254 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；新增 `HomeFocusReturnTest` **8/8**；`HomeExitBackTest` 3/3；`PlayerPauseChromeTest` 6/6；`PlayerModesUiTest` 14/14；`HomeScreenshotTest.renderHome` 通过）。**边界**：Robolectric 下首页卡片是 clickable-only、不能持焦，`requestFocus()` 返回 false；「焦点真的落在卡片上」以及回卡后触发的 `focusSection` / `revealCard` 滚动只能真机验收（测试注释已写明）。`HomeFocusReturnTest` 覆盖：4 类卡片点击先上报 key 再调原回调；待还原 key 只消费一次（卡存在 / 卡不存在）；冷启动不消费；`AppViewModel` 清理 / 保留契约（`open`、`closeOverlay` 保留；`selectNav`、`jumpToTopNav` 清除）。

**构建 / 安装 / AOT**（最新测试包 `_work/apk/fnmusictv-0.1.2-home-focus-return-2026-12-31.apk`，24,510,179 bytes，SHA-256 `0c47ee2276709755a75383d5ca90fa551880b2957b23a9b3665a0d305c85b19c`，release / 0.1.2 / versionCode 3；含 `102b0c4` + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.67 包 `player-entry-hidden`（`82b08530…ba5d4`，见 `pre-install.txt`）；冷启动 `MainActivity`（COLD，TotalTime 1035 ms / WaitTime 1087 ms）后停在首页（`10-installed-home.png`，1920×1080，1,098,432 bytes）；`topResumedActivity`、`mCurrentFocus` 均为 `cn.fnnas.fnmusictv/.MainActivity`。
- 构建：release 构建成功（墙钟 24s，`assemble-release-timing.txt`）；`zipalign -c` 通过、`apksigner verify` 通过（v2/v3）；`classes2.dex` 变化（9,892,700 / `dbce19ea…4362` → 9,902,224 / `f278ecc5…3be3`），`classes.dex` / `classes3.dex` 不变，确认改动进入 release 包（`dexdiff.txt`）。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏未由 agent 改动（`post-install.txt` 记录 `STREAM_MUSIC` 当前 15、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Awake`、`mStayOn=false`；`pre-install.txt` 的 volume 段为空，无安装前音量值可对照）。

**真机验收：首包用户实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）**。agent 未发送任何遥控按键，无 44.68 行为截图 / 录屏 / 测量（本报告不写 agent 真机通过）。历史自测项（用户已口述确认无问题；其中 5 已由补充改变口径）：
1. 从首页「为你精选」hero 卡点进播放页 / 详情 / 根页 → 返回首页，焦点回到刚才那张 hero 卡（页面在对应分区），不再回顶栏「主页」。
2. 从「最近播放」「最新发行」「喜爱歌曲」里非首张卡进入 → 返回首页，焦点回原卡，分区滚到对应标题锚点、横向行滚到该卡。
3. 顶栏切到资料库再切回主页 / 双击返回落顶栏 / 退出重登后，回首页焦点在顶栏「主页」，不还原卡片。
4. 首次冷启动（无待还原快照）仍聚焦顶栏「主页」。
5. 从 hero 卡进入 Library / NewReleases 根页后，**点顶栏「主页」→ 焦点落顶栏、不还原卡片**（首包会还原 hero 卡；44.68 补充 `goHomeByNav` 已改为落顶栏）；按返回键 → 焦点回 hero 卡。
6. 首页数据刷新后（>5s 刷新 / 刚播放专辑被挪到前面）返回，焦点仍落在同一张卡；卡被移除时回退顶栏。
7. 44.62～44.67 回归：播放页 / 队列页焦点、返回、自动收起、暂停显隐与 44.67 进入播放页默认隐藏控制栏行为不变。
8. 预览 / 截图画面正常（`HomeCallbacks.onHomeCardActivated`、`HomeContent` 新参数均有默认值）。

**已知事项 / 边界**（首包口径；① 已由 44.68 补充的 `goHomeByNav` 处理，其余由补充改写为首帧恢复 / 新边界，见「44.68 补充」）：
1. **`PageWithNav` 根页顶栏「主页」走 `closeOverlay` 而非 `selectNav`**：若从首页 hero 卡片（`OpenRecent` / `OpenNew`）进入 Library / NewReleases 再点顶栏「主页」，`homeReturnFocus` 会保留并还原到 hero 卡；从其他路径进入根页无此 key，不受影响（**44.68 补充已改为 `goHomeByNav()`，焦点落顶栏、不还原卡片**）。
2. **首页数据刷新 / 排序变化**：已用 `key(card.id / album.guid / track.guid)` 绑定与 `latestCardFocus` 缓解；卡移出横向可视区可能需再按一次方向键才 reveal。
3. **hero 卡被刷新移除**：`latestCardFocus[key]` 为空 / 重试失败 → 消费 key 并回退顶栏「主页」。
4. **卡片点击后原动作未跳转**（如喜爱歌曲为空）：key 可能残留，后续点击 / 导航覆盖；`selectNav` / `jumpToTopNav` 会清空。
5. **Robolectric 限制**：首页卡片 clickable-only 不能持焦，焦点真机验收；离线测试仅覆盖 key 上报 / 消费与 `AppViewModel` 契约。
6. **历史**：44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 口述验收通过；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。本首包已被 44.68 补充 `home-focus-return-fix` 包取代（安装前设备内即本包）；更早的 `player-entry-hidden`（`82b08530…ba5d4`，44.67）亦已被取代。
7. **收尾**：测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认（安装前后一致；未关屏）。

**证据 / 产物**（`_work/home-focus-return-2026-12-31/verify/`）：`README.md`（索引）、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`assemble-release-timing.txt`、`apk-verify.txt`、`apk-sha256.txt`、`apk-size.txt`、`sign.log`、`zipalign.log`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`head-commit.txt`、`dexdiff.txt`、`workspace-status.txt`、`10-installed-home.png`（冷启动首页）；`build-report.txt` 由构建 agent 写入；**无 44.68 行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `102b0c4`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列页焦点 / 返回 / 自动收起 / 退出语义、44.61～44.67 已保留行为、其他页面。

### 44.68 补充 2026-12-31 凌晨：返回首页首帧直达卡片（去顶栏气泡 / 恢复滚动，`7d09f40`）

> **44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）**；首包反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」→ `7d09f40` 修复的历史保留。agent 只做到安装 + AOT + 冷启动停在首页（`_work/home-focus-return-fix-2026-12-31/verify/10-installed-home.png`），未发送任何遥控按键。**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）保留；44.66 / 44.66 补充用户已确认无问题；44.65 未单独记录验收；44.64 用户口述验收通过保留。**

**用户反馈 / 需求**（2026-12-31 凌晨，用户实测 44.68 首包后）：
- 返回首页时顶栏「主页」先闪一下白色气泡（NavBar `entryPill` 约 400ms），约 0.4s 后才到卡片。
- 要求：返回首页**第一帧就直达卡片**（不闪顶栏、不从首页顶部滚过去）。
- 确认：**点顶栏「主页」回首页时焦点落顶栏、不还原卡片；只有返回键 / 关闭播放页 / 详情返回才还原**。

**行为口径**（最终）：
- 点首页卡片时上报 `HomeReturn(focusKey, pageScroll, heroScroll, recentScroll, newScroll, favoriteScroll)`（key + 离开时页面纵向 / 四条横向行滚动快照）。
- 返回键 / 关闭播放页 / 详情返回 → 回首页：卡仍在数据 → 首帧按快照恢复页面纵向与四行滚动（`rememberScrollState(initial = restoreHome?.… ?: 0)`），`NavBar(entryPillVisible = restoreHome == null)` 首帧不显示顶栏白气泡，焦点请求到该卡（16ms + 32ms×9 重试）；既有 `focusSection` / `revealCard` 仍生效。
- 卡不在首页数据 / 还原失败 → 消费快照并回退顶栏「主页」。
- 点顶栏「主页」（`goHomeByNav()`）→ 先清快照再 `closeOverlay()`，焦点落顶栏、不还原卡片。
- `selectNav` / `jumpToTopNav` / `goHomeByNav` / 退出 / 重登清空快照；返回键 / `closeOverlay`（非顶栏入口）/ `closePlayer` / 点卡片路径保留。
- 首次冷启动仍聚焦顶栏「主页」；队列页 / 播放页 44.62～44.67 行为不变。

> 返工手册（需求 / 实现地图 / 行为矩阵 / 验收）：`.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.68 + 补充更新 §1.6 / §8 / §9）；本轮交接：`.dsh-handoff/handoff-session-home-focus-return-2026-12-31.md`；证据索引：`_work/home-focus-return-fix-2026-12-31/verify/README.md`（首包证据 `_work/home-focus-return-2026-12-31/verify/` 保留为历史）。

**改动**（提交 `7d09f40` `fix: 返回首页首帧直达卡片（去顶栏气泡/恢复滚动，44.68 补充）`，5 文件 +267/−115：`AppViewModel.kt` / `PageWithNav.kt` / `HomeContent.kt` / `HomeScreen.kt` / `HomeFocusReturnTest.kt`；父提交 `102b0c4`；未 push、未发版）：
- `ui/AppViewModel.kt`：新增 `HomeReturn(focusKey, pageScroll, heroScroll, recentScroll, newScroll, favoriteScroll)`；`homeReturnFocus` 由 `homeReturn` 取代（`loginSuccess` / `logout` / `selectNav` / `jumpToTopNav` 清空；`play` / `open` / `openAlbum` / `openArtist` / `closeOverlay` / `closePlayer` 不清）；新增 `goHomeByNav()`（先 `homeReturn = null` 再 `closeOverlay()`）。
- `ui/PageWithNav.kt`：顶栏「主页」由 `vm.closeOverlay()` 改调 `vm.goHomeByNav()`（焦点落顶栏、不还原卡片）。
- `ui/screens/HomeContent.kt`：`HomeCallbacks.onHomeCardActivated` 改收 `HomeReturn`；`HomeContent(restoreHome, onRestoreHomeConsumed)`（默认参数）；页面纵向 + hero / recent / new / favorite 四条横向行 `ScrollState` 提升到页面级，`rememberScrollState(initial = restoreHome?.pageScroll / heroScroll / recentScroll / newScroll / favoriteScroll ?: 0)` 首帧恢复离开时位置（不先回顶部再滚）；点卡片时在点击瞬间组装 `HomeReturn` 上报；`NavBar(entryPillVisible = restoreHome == null)` 恢复卡片首帧不显示顶栏「主页」白气泡（消费后不补闪；回退顶栏时顶栏获焦后气泡照常出现）；`LaunchedEffect(Unit)` 去掉 `sectionTops` 就绪等待，焦点重试改为 **16ms + 32ms×9（10 次）**，成功 / 失败消费 `onRestoreHomeConsumed`，卡不存在 / 失败回退顶栏；`latestCardFocus` / `key(card.id / guid)` / `navFocused` 放弃等 44.68 机制保留。
- `ui/screens/HomeScreen.kt`：接线 `restoreHome = vm.homeReturn`、`onRestoreHomeConsumed = { vm.homeReturn = null }`、`onHomeCardActivated = { vm.homeReturn = it }`。
- `HomeFocusReturnTest.kt`（8→9 例）：新增 `restoreHomeScrollValuesAreAppliedAndCapturedOnCardClick`（滚动快照首帧应用 + 点击时捕获）；其余用例改为断言 `HomeReturn` 快照（4 类卡片点击先上报快照再调原回调、待还原快照只消费一次、冷启动不消费、`AppViewModel` 契约）。
- **未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列页焦点 / 返回 / 自动收起 / 退出语义、44.61～44.67 已保留行为、其他页面；正式包仍 0.1.2 / ui80。

**单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；`HomeFocusReturnTest` **9/9**、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14；`HomeScreenshotTest.renderHome` 通过）。**边界**：Robolectric 下首页卡片 clickable-only 不能持焦，首帧视觉 / 顶栏气泡 / 焦点只能真机验收；离线测试覆盖滚动快照首帧应用与点击时捕获、key 上报 / 消费、`AppViewModel` 清理 / 保留契约（`open`、`closeOverlay` 保留；`selectNav`、`jumpToTopNav` 清除）。

**构建 / 安装 / AOT**（最新测试包 `_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`，24,510,179 bytes，SHA-256 `2767ead09dac64de2f0033b90e4a2d7d8eca1f76a4568e48ccda6a01081235bc`，release / 0.1.2 / versionCode 3；含 `7d09f40` + `102b0c4` + 既有全部已提交改动）：
- 已装电视 + AOT `arm: [status=speed]`（`cmd package compile -m speed -f`，约 2 分 07 秒）；设备内 `base.apk` SHA 与最终包一致；安装前设备内为 44.68 首包 `home-focus-return`（`0c47ee22…b19c`，见 `pre-install.txt`）；冷启动 `MainActivity`（COLD，TotalTime 1417 ms / WaitTime 1470 ms）后停在首页（`10-installed-home.png`，1920×1080 RGBA，1,115,715 bytes，SHA-256 `dc06ed15…9fa9`）；`topResumedActivity`、`mCurrentFocus` 均为 `cn.fnnas.fnmusictv/.MainActivity`，进程存活 pid=27075，logcat 无 FATAL EXCEPTION / AndroidRuntime。
- 构建：release 构建成功（墙钟约 22s）；`zipalign -c` 通过、`apksigner verify` 通过（v2/v3；v1=false、v4=false，与既往包一致）；`classes2.dex` 变化（9,902,224 / `f278ecc5…3be3` → 9,907,716 / `94299e7c…9ae1`），`classes.dex` / `classes3.dex` 不变，确认改动进入 release 包（`dexdiff.txt`）。
- **agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证**；音量 / 代理 / 关屏未由 agent 改动（`settings-post.txt`：`volume_music=5`、`volume_ring=5`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Awake`、`mStayOn=false`；安装前后一致）。

**真机验收：44.68 首包用户已实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收）→ 已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过；无 agent / 用户具体截图或测量）**。agent 未发送任何遥控按键，无 44.68 行为截图 / 录屏 / 测量（本报告不写 agent 真机通过）。历史自测清单（用户已口述确认无问题）：
1. 从首页点进任意卡片（hero / 最近播放 / 最新发行 / 喜爱歌曲）→ 返回首页，**第一帧直接落在刚才那张卡**（无顶栏白气泡闪现、不从首页顶部滚过去）；分区与横向行停在离开时的位置。
2. 从非首张卡进入 → 返回后焦点回原卡，页面纵向 / 横向位置与离开时一致（或收拢到锚点）。
3. 点顶栏「主页」回到首页 → 焦点在顶栏「主页」，不还原卡片；顶栏切资料库再切回主页 / 双击返回落顶栏 / 退出重登同理。
4. 返回键 / 关闭播放页 / 详情返回 → 还原卡片；首次冷启动仍聚焦顶栏「主页」。
5. 卡不在首页数据（如刷新后移除）→ 回退顶栏「主页」。
6. 44.62～44.67 回归：播放页 / 队列页焦点、返回、自动收起、暂停显隐与 44.67 进入播放页默认隐藏控制栏行为不变。
7. 预览 / 截图画面正常（`HomeCallbacks.onHomeCardActivated`、`HomeContent` 新参数均有默认值）。

**已知事项 / 边界**：
1. **恢复首帧位置后焦点请求会触发既有 `focusSection` / `revealCard`**：正常遥控浏览快照≈锚点；若离开时滚动动画未结束或触摸滚动到非锚点，焦点落位后可能小幅回锚。
2. **数据刷新排序 / 卡片被移除**：还原成功后若卡片再被移除无自动回退（低概率）。
3. **卡片缺失时仍按快照恢复滚动再回退顶栏**：极端情况可能看到一次回顶。
4. **Robolectric 限制**：首页卡片 clickable-only 不能持焦，首帧视觉 / 气泡 / 焦点真机验收；离线测试仅覆盖快照 / 消费与 `AppViewModel` 契约。
5. **双击返回从单层详情回首页**不经过 `jumpToTopNav` 的既有路径（若需要可后续处理，不写入本轮通过）。
6. **历史**：44.68 首包用户反馈顶栏白气泡问题（未通过验收）→ 7d09f40 修复；44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）；44.66 / 44.66 补充用户已确认无问题；44.65 未单独记录验收；44.64 口述验收通过；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。首包 `home-focus-return`（`0c47ee22…b19c`，44.68）已被本包取代；更早的 `player-entry-hidden`（`82b08530…ba5d4`，44.67）亦已被取代。
7. **收尾**：测试包已装电视；音量 / 代理 / 关屏状态未由 agent 收尾确认（安装前后一致；未关屏）。

**证据 / 产物**（`_work/home-focus-return-fix-2026-12-31/verify/`）：`README.md`（索引）、`build-report.txt`（构建 agent 写入）、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`apk-verify.txt`、`apk-sha256.txt`、`sign.log`、`zipalign.log`、`zipalign-check.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`settings-post.txt`、`head-commit.txt`、`dexdiff.txt`、`workspace-status.txt`、`10-installed-home.png`（冷启动首页）；**无 44.68 行为真机截图 / 录屏 / 测量**。测试包路径 / SHA 见上；代码 `7d09f40` + `102b0c4`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。**未改**：播放 / 暂停逻辑本身、歌词 / 翻译 / 收藏 / 增益、播放模式与队列重排、队列页焦点 / 返回 / 自动收起 / 退出语义、44.61～44.67 已保留行为、其他页面。

### 44.69 2026-12-31：进入歌手页过渡页（`ac142b4`）

> **2026-12-31 真机验证（电视 `192.168.6.182:5555`，1920×1080）**：**首包**——首页 hero「更多陶喆的作品」→ 出现实心取色底 + 居中「陶喆」，约 1.6s 后进入歌手页；返回键在过渡期间按下可直接回首页并恢复卡片焦点；资料库「艺人」→ 王菲：出现「王菲」过渡页；专辑页歌手链接（THE TORTURED POETS… / Taylor Swift）→ 出现「Taylor Swift」过渡页。**最终包**——再次验证首页 hero「更多王菲的作品」出现取色底 + 居中「王菲」；搜索 "Taylor" → 歌手结果 Taylor Swift 出现取色底 + 居中「Taylor Swift」，随后进入歌手页。**未验证**：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口。**本轮无用户口述验收记录**。上一轮 44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）保留。

**需求**（2026-12-31）：进入歌手页增加与专辑页同款的过渡页——先铺一屏实心取色底 + 居中歌手名，标题 260ms 淡入、最短展示 1000ms、等详情就绪（最多 5s 兜底）、标题 1.00–1.50s 淡出、背景 1.25–1.60s 淡出；纯展示、不消费按键；过渡期间离开该歌手页立即清除。

**改动**（提交 `ac142b4` `feat: 进入歌手页增加与专辑页同款的过渡页`，5 文件 +353/−147；父提交 `6bc15a0`；本地 main，未 push、未发版）：
- 新增 `ui/screens/CoverSplash.kt`（+194）：把 `AlbumSplash` 的实心取色底、居中 72sp 白字标题（`StretchedText`，最多 2 行、带投影）、260ms 标题淡入、最短展示 1000ms、等详情就绪、5s 兜底、标题 1.00–1.50s 淡出、背景 1.25–1.60s 淡出的渲染与时间轴抽为公共 `CoverSplash(guid, title, tint, shownAtMs, detailReady, onDismiss)`；纯展示、不消费按键；`LaunchedEffect` / `Animatable` 的 key 只含 `guid` + `shownAtMs`（`detailReady` 不进 key，避免淡出途中重启）。
- `ui/screens/AlbumSplash.kt` 改为薄包装（行为不变）；新增 `ui/screens/ArtistSplash.kt` 薄包装（就绪条件 `artistDetail?.artist?.guid == guid`；离开该歌手页立即收）。
- `ui/AppViewModel.kt`：新增 `ArtistSplash(guid, title, tint, shownAtMs)` 数据类、`artistSplash`、`dismissArtistSplash(guid)`、`artistSummary(guid)`；`openArtist` 同步置位，标题只从现有歌手摘要取（资料库艺人 / 搜索艺人 / 首页 hero `OpenArtist` / 当前专辑详情 `artists` / 当前播放曲目 `artists` / `libraryRecentAlbums`、`libraryAlbums`、`searchAlbums` 的 `artists` 兜底）；取色后台走 `FnHttp.coverUrl(coverId, AlbumMetrics.COVER_URL_SIZE=1000)` + `CoverLoader.load(..., COVER_TARGET_PX=740)` + `ArtworkTone.albumBackdropColor`（与专辑同口径）；`tintSeq` + guid + `shownAtMs` 过期保护；摘要封面与详情不同则用详情重取；就绪条件 `artistDetail?.artist?.guid == guid`。
- `ui/AppRoot.kt`：在 `AlbumSplash(vm)` 后调用 `ArtistSplash(vm)`（同层、toast 之下）。
- 过期清理：过渡期间离开该歌手页（返回 / 双击回顶栏 / 打开别的详情 / 进播放页）立即清掉；`dismissArtistSplash(guid)` 只清当前 guid。
- 额外修了既有并发问题：`openArtist` 增加请求序号 `artistDetailRequest`，只采纳最新一次请求的歌手详情 / 错误 / `detailLoading`，避免 A 的慢详情覆盖 B；**未改 `openAlbum`**。
- **未改**：`ArtistScreen`；播放页「查看歌手」入口暂不处理（当前该入口本身不关闭播放页，过渡页会立即收起）；取色算法与专辑页相同，但**歌手页本身是整屏写真、不是取色底**，过渡页淡出后直接露出歌手页（不要写成「歌手页底色同色无缝衔接」）。

> 证据索引：`_work/artist-splash-2026-12-31/verify/README.md`；本轮交接：`.dsh-handoff/handoff-session-artist-splash-2026-12-31.md`。

**单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；`:app:testDebugUnitTest`）；**无新增测试**；相关保留 `HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14。

**构建 / 安装 / AOT**（最终测试包 `_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`，24,526,563 bytes，SHA-256 `b67f285367d61bf3ed628fada0373d95689aa908feb90e425ed629073e547b79`，release / 0.1.2 / versionCode 3；含 `ac142b4` + 既有全部已提交改动）：
- 构建：release 构建成功（`build2.log`，墙钟 2m 4s）；`zipalign -c 4` 通过、`apksigner verify` v2/v3 通过（v1=false、v3.1=false、v4=false，与既往包一致）。
- 安装：已装电视（`192.168.6.182:5555`，增量安装 `Success`，2413 ms）；AOT `arm: [status=speed]`；设备内 `base.apk` SHA-256 与最终包一致。
- 首包 `_work/apk/fnmusictv-0.1.2-artist-splash-2026-12-31.apk`（24,526,563 bytes，SHA-256 `f4468104066770f945d19c8ace9bdc9903cb1e4f44b74cfc0688d59cc0362655`）曾安装验证（无详情请求序号修复）；上一测试包为 44.68 + 44.68 补充 `_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`（`2767ead0…35bc`，`pre-install.txt` 显示安装前设备内为该包）。

**真机验收**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080）：

| 入口 / 场景 | 结果 | 证据 |
| --- | --- | --- |
| 首包：首页 hero「更多陶喆的作品」 | 实心取色底 + 居中「陶喆」，约 1.6s 后进入歌手页 | `09-splash-attempt.png`、`10-after-splash.png` |
| 首包：过渡中按返回 | 直接回首页，并恢复原卡片焦点 | `11-back-during-splash.png` |
| 首包：资料库 → 艺人 → 王菲 | 出现「王菲」过渡页，随后进入歌手页 | `16-library-artist-splash.png`、`17-library-artist-page.png` |
| 首包：专辑页歌手链接 → Taylor Swift | 出现「Taylor Swift」过渡页 | `22-album-to-artist-splash.png`、`23-album-to-artist-page.png` |
| 最终包：首页 hero「更多王菲的作品」 | 实心取色底 + 居中「王菲」 | `25-final-splash.png`、`26-final-artist-page.png` |
| 最终包：搜索 Taylor → 歌手结果 | 实心取色底 + 居中「Taylor Swift」，随后进入歌手页 | `31-search-artist-splash.png`、`32-search-artist-page.png` |

**已知事项 / 边界**：
1. **无新增单测**：本轮未加测试；过渡页时间轴、取色与 `openArtist` 请求序号由既有单测回归 + 真机行为覆盖。
2. **未验证**：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口。
3. **播放页「查看歌手」入口未改**：当前该入口本身不关闭播放页，过渡页会立即收起（本轮按约定不处理）。
4. **未改 `ArtistScreen`**；**未改 `openAlbum`** 的专辑详情请求竞态（仅修 `openArtist`）。
5. **取色算法与专辑页相同，但歌手页本身是整屏写真、不是取色底**；过渡页淡出后直接露出歌手页，不要写成「歌手页底色同色无缝衔接」。
6. **本轮无用户口述验收记录**；首包 `artist-splash`（`f4468104…2655`）已被 final 包取代；上一测试包 `home-focus-return-fix`（`2767ead0…35bc`，44.68 + 44.68 补充）已被取代。
7. **历史**：44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。

**证据 / 产物**（`_work/artist-splash-2026-12-31/verify/`）：`README.md`（索引）、`build2.log`、`apk-sha256-fix.txt`、`device-apk-sha256-fix.txt`、`aot-state-fix.txt`、`apk-verify-fix.txt`、`zipalign-check-fix.txt`、`install-fix.log`、`launch-fix.txt`、首包 `apk-sha256.txt` / `device-apk-sha256.txt` / `aot-state.txt` / `apk-verify.txt` / `install.log` / `pre-install.txt`、`09-splash-attempt.png`、`10-after-splash.png`、`11-back-during-splash.png`、`16-library-artist-splash.png`、`17-library-artist-page.png`、`22-album-to-artist-splash.png`、`23-album-to-artist-page.png`、`25-final-splash.png`、`26-final-artist-page.png`、`31-search-artist-splash.png`、`32-search-artist-page.png`、`artist-splash-1.mp4` / `artist-splash-1-contact.png` / `frames1/`（首包录屏抽帧）；**无详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口的真机证据**。测试包路径 / SHA 见上；代码 `ac142b4`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。

### 44.70 2026-12-31：歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（`20860cd`）

> **2026-12-31 真机验证（电视 `192.168.6.182:5555`，1920×1080）**：**TWICE（无代表专辑）**——从播放圆钮默认焦点：↓ 第一行第一首「Breakthrough」→ ↓ 第二行第一首「21:29」→ ↓ 专辑行第一张「BETWEEN 1&2」→ ↑ 回「21:29」→ **↑ 到「Breakthrough」**（修复前会回到专辑行第一张）→ ↑ 到播放圆钮，循环打破；其他列：第二行「Trick It」↑→同列「Love Foolish」、专辑行第四张「More & More - EP」↑→第二行第三列「Rainbow」，均与修复前帧逐字节一致；最终画面恢复到 TWICE 页「21:29」焦点，与测试前 `00-current.png` 逐字节一致。**陶喆（有代表专辑）回归**：播放 → ↓ 第一行第一首「月亮代表谁的心」→ ↓ 第二行第一首「今天晚间新闻」→ ↓ 代表专辑左卡《黑色柳丁》→ → 右卡《I'm O.K.》→ ↓ 专辑行第一张 → ↑ 代表专辑左卡 → ↑ 第一行第一首「月亮代表谁的心」→ ↑ 播放；另验 7→8 与 6→7 均正常。**未验证**：44.69 的未验证项 / 边界保持不变（详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口）。**本轮尚无用户口述验收记录**。

**用户反馈 / 需求**（2026-12-31）：没有「代表专辑」的歌手页（如 TWICE），焦点从「专辑」行第一张卡按 ↑ 回不到「歌曲排行」第一行第一首，而是在专辑行第一张卡与第二行第一首之间循环；按用户确认的方案 A 修复（无代表专辑时第二行第一首 ↑ 回同列第一行第一首；有代表专辑仍保持 7→8）。

**根因**：`ArtistScreen.kt` 旧实现 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus`（约 L314）同时用于「第二行 ↓ 进下一段」与「第二行第一首 ↑」；无代表专辑时该值退化为 `albumFirstFocus`，而专辑卡默认几何 ↑ 又取到正上方的第二行第一首，形成「专辑行第一张 ↔ 第二行第一首」两步循环，从底部按 ↑ 永远回不到第一行第一首（TWICE 真机实测）。

**改动**（提交 `20860cd` `fix: 歌手页无代表专辑时第二行第一首↑回第一行第一首（打破专辑首卡↔第二行第一首循环，44.70）`；仅 `fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/screens/ArtistScreen.kt` 1 文件 +20/−6；父提交 `25a6385`；本地 main，未 push、未发版）：
- 新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`（约 L320）：有代表专辑仍回代表专辑第一张（参考 7→8）；无代表专辑回同列第一行第一首。
- `RankGrid` 的 `secondRowFocus` 参数拆为 `secondRowUpFocus`（仅第二行第一首 ↑）与 `nextSectionFocus`（第二行 ↓ 用，值不变，仍为 `featuredFirstFocus ?: albumFirstFocus`）；调用点约 L500，参数约 L611–612，up / down 分支约 L674–688。
- 列 0 第二行 ↑ 仍带 `?: top` 同列兜底；专辑行 ↑ 仍走默认几何，不新增显式链接；未改几何 / 其他焦点链。

> 证据索引：`_work/artist-no-featured-nav-fix-2026-12-31/verify/README.md`；修复前复现：`_work/artist-no-featured-nav-2026-12-31/README.md`（13 张截图）；本轮交接：`.dsh-handoff/handoff-session-artist-no-featured-upfix-2026-12-31.md`。

**单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；`:app:testDebugUnitTest`）；**无新增单测**（Robolectric 下 clickable-only 焦点树不可驱动，项目既有口径如此；`ArtistPageLayoutTest` 5/5 通过）；日志 `unit-test.log`。

**构建 / 安装 / AOT**（测试包 `_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`，24,526,563 bytes，SHA-256 `657fe3c914beb7018d2b522eec116833550c5dcfc821131a45961f22773930e6`，release / 0.1.2 / versionCode 3；含 `20860cd` + `ac142b4` + 既有全部已提交改动）：
- 构建：release 构建成功；`zipalign -c -v 4` 通过、`apksigner verify` v2/v3 通过（证书 SHA-256 `e4ac308ce968461c38ece01ae49fc1aa2260cc100fd4b9cb6eb9418e4db92e12`）。
- 安装：已装电视（`192.168.6.182:5555`，`install -r` Success，1948 ms）；AOT `arm: [status=speed]`；设备内 `base.apk` SHA-256 与本包一致；冷启动 TotalTime 1214 ms（启动前设备内为 TWICE 页，冷启动后停在首页 `00-launched.png`，随后搜索 TWICE 进入）。
- 安装前设备内为 44.69 包 `_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`（`b67f2853…b79`，`pre-install.txt`），安装后为 44.70 包；正式包仍 0.1.2 / ui80。

**真机验收**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080；每步间隔约 0.7–1.0s）：

| 场景 | 结果 | 证据 |
| --- | --- | --- |
| TWICE 进入 | 搜索 TWICE → 歌手结果进入歌手页，默认焦点播放圆钮 | `05-twice-artist.png` |
| TWICE ↓×3 | 第一行第一首「Breakthrough」→ 第二行第一首「21:29」→ 专辑行第一张「BETWEEN 1&2」 | `06-down1-breakthrough.png`、`07-down2-2129.png`、`08-down3-album1.png` |
| TWICE ↑×3（修复点） | 「BETWEEN 1&2」↑ →「21:29」→ **↑「Breakthrough」**（修复前回专辑行第一张）→ ↑ 播放圆钮 | `09-up1-2129.png`、`10-up2-breakthrough.png`、`11-up3-play.png` |
| 其他列回归 | 第二行「Trick It」↑ → 同列「Love Foolish」；专辑行第一张 ↑ 不变；专辑行第四张「More & More - EP」↑ → 第二行第三列「Rainbow」；均与修复前逐字节一致 | `12-trickit-focused.png`、`13-lovefoolish.png`、`14-album1.png`、`15-album4.png`、`16-up-from-album4-rainbow.png` |
| 专辑详情返回回归 | 焦点在「21:29」→ ↓ 专辑第一张 → OK 进专辑页 → 返回，焦点精确回到专辑第一张 → ↑「21:29」→ ↑「Breakthrough」；均与修复前对应帧逐字节一致 | `33-album-focused.png`、`34-album-page.png`、`35-return-to-album-card.png`、`36-return-up-2129.png`、`37-return-up-breakthrough.png` |
| 陶喆回归 | 有代表专辑：4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首 / ↑→播放均正常 | `20-taozhe-top.png`…`30-tz-right-up-row2.png` |
| 最终画面 | 重新进入 TWICE 按 ↓×2 落「21:29」，与测试前 `00-current.png` 逐字节一致（sha256 `ac5757f8…be8e6`） | `32-final-twice-2129.png` / `38-final-twice-2129.png` |

**已知事项 / 边界**：
1. **无新增单测**：Robolectric 下 clickable-only 焦点树不可驱动 / 不可观测，焦点链以真机按键为准；`ArtistPageLayoutTest` 5/5 通过。
2. **7→8 仍依赖 featured row 已组合**（既有前提，与 4→5 相同，本次未改变）。
3. **专辑行 ↑ 仍走默认几何**（第一张 → 第二行第一首；第四张 → Rainbow），符合方案 A。
4. 未改几何 / 其他焦点链 / 有代表专辑路径（4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首保持）。
5. **44.69 的未验证项 / 边界保持不变**：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口。
6. **本轮尚无用户口述验收记录**；44.69 亦无用户验收记录；首包 `artist-splash`（`f4468104…2655`）已被 44.69 final 包取代；44.69 包 `artist-splash-fix`（`b67f2853…b79`）已被 44.70 包取代。
7. **历史**：44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史。
8. **收尾**：电视最终停在 TWICE 页「21:29」焦点（与测试前逐字节一致）；音量 / 代理 / 关屏等收尾未在本轮记录中确认。

**证据 / 产物**（`_work/artist-no-featured-nav-fix-2026-12-31/verify/`）：`README.md`（索引）、`00-launched.png`、`01-search-nav.png`、`02-search-screen.png`、`03-search-typed.png`、`04-search-down.png`、`05-twice-artist.png`、`06…11`（TWICE 上下序列）、`12…16`（其他列 / 专辑行回归）、`17-back-search.png`、`18-search-david.png`、`19-search-tao.png`、`20…30`（陶喆回归）、`31-back-to-search.png`、`32-final-twice-2129.png`、`33-album-focused.png`、`34-album-page.png`、`35-return-to-album-card.png`、`36-return-up-2129.png`、`37-return-up-breakthrough.png`、`38-final-twice-2129.png`、`unit-test.log`、`assemble-release.log`、`zipalign.log`、`zipalign-check.txt`、`sign.log`、`apk-verify.txt`、`apk-sha256.txt`、`pre-install.txt`、`install.log`、`aot.log`、`aot-state.txt`、`device-apk-sha256.txt`、`device-apk-path.txt`、`launch.txt`、`aligned.apk`（该目录不入库）；修复前复现 `_work/artist-no-featured-nav-2026-12-31/`（`README.md`、`00-current.png` 等 13 张截图；不入库）。测试包路径 / SHA 见上；代码 `20860cd`（仅本地 main，未 push、未发版）；正式包仍 0.1.2 / ui80。

---

### 44.71 2026-12-31：播放页左下角「简介」按钮与信息卡（`f93a396`）

> **本轮只做离线验收（电视离线）**：`192.168.6.182:5555` 端口探测超时不可达；**未安装电视、未发任何 adb 命令、未做真机按键验证、无用户验收记录**。验收范围为全量单测 + Robolectric 离屏截图 + 参考图逐像素比对（见 `_work/player-intro-2026-12-31/verify/`）。**44.71 本轮尚无用户口述验收记录**；44.70 / 44.69 亦无。

**用户确认口径**（2026-12-31，见 `_work/player-intro-2026-12-31/impl-plan.md` §0）：简介入口 + 信息卡只在播放页（**队列页隐藏**）；卡片 = 封面缩略图 + 歌名 + 歌手 + 中文时长（`4 分钟 48 秒钟`）+「前往专辑 / 前往艺人页面」，不加专辑名 / 年份 / 简介正文；多歌手只跳第一位；缺专辑 / 缺艺人对应按钮禁用、都缺仍弹；无封面占位；跳转播放继续、关闭播放页打开详情；返回路径 A；初始焦点专辑（不可用回退艺人）、↑↓ 不循环、Back 关卡片回控制栏且焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链：根 ↓ → 歌词不变、歌词 ← → 简介、简介 → → 歌词、简介 ↑ → 进度条、简介 ↓ / ← 无动作，队列页不变；图标用 `双音符图标.png` / `麦克风图标.png`；卡片淡入 + 轻微上移。

**改动**（44.71 主体提交 `f93a396` `feat: 播放页左下角「简介」按钮与信息卡（44.71）`；15 文件 +2228/−23；父提交 `ca7aa8a`；44.71 补充 `7ccb0b0` 6 文件 +119/−7、父提交 `f93a396`，见下节；本地 main，未 push、未发版）：
- 新增 `ui/player/PlayerInfoSheet.kt`（539 行）：`PlayerInfoMetrics`、`PlayerInfoSheet`（testTag `playerInfoCard` / `playerInfoAlbum` / `playerInfoArtist`，另有 `playerInfoTitle` / `playerInfoArtistText` / `playerInfoDuration`），缩略图 204@(101,787)、歌名 / 歌手 / 中文时长、两颗按钮（368×66 ↔ 376×74、聚焦底 `#CFCDCC` / 内容 `#0A0A0A`、聚焦投影、禁用白 4% / 白 30%、`canFocus = available`、`up/down` 显式链）。
- 新增 `ui/player/PlayerInfoTarget.kt`（`PlayerInfoTarget { Album, Artist }` + `infoAlbumAvailable` / `infoArtistAvailable`）；`ui/player/PlayerMath.kt` 新增 `formatChineseDuration`；`PlayerBackdrop.PlayerArtworkPlaceholder` 加 `fontSize`（信息卡 60sp）。
- `ui/player/PlayerChrome.kt`：`PlayerIntroPill`（118×66@(80,960)、仅播放页）、`PlayerChromeScrim`（从控制栏抽出；信息卡打开时保留底部渐变）、歌词←→简介 / 简介→→歌词 / 简介↑→进度条（队列页不变）。
- `ui/screens/PlayerScreen.kt`：`infoVisible / infoFocusTarget / focusIntroTick / startedWithInfoRestore`；`openInfo / closeInfo`；Back 分层（先判 `infoVisible`）；根键守卫（卡片期间只响应 ↑↓OKBack）；信息卡焦点 effect（专辑优先 / 回退 / 保持、15×40ms）、关卡片后焦点回简介 effect（180ms 退场 + 15×40ms）、自动收起条件加 `!infoVisible`；恢复参数 `infoInitiallyVisible / infoInitialFocus / onInfoRestoreConsumed`；scrim 独立渲染。
- `ui/AppViewModel.kt`：`PlayerInfoRestore(focus)`、`playerInfoRestore`、`InfoReturn(overlay, target, focus, depth)`；`openAlbumFromInfo / openArtistFromInfo`；`back()` 恢复分支（`overlay == target && detailBackStack.size == depth`）；清理点 `closeOverlay / goHomeByNav / jumpToTopNav / selectNav / open / play / finishLogin / logout / openLogin / closeLogin`。`AppRoot` 接线（`infoInitiallyVisible = vm.playerInfoRestore != null`、`onOpenInfoAlbum` / `onOpenInfoArtist` 取当前曲 album / 第一位 artist guid）。
- 图标 `res/drawable-nodpi/player_info_album.png`（30×30）/ `player_info_artist.png`（28×28）；`PreviewActivity` 新增 `playerinfo` / `playerinfoartist` / `playerinfodisabled`；`HomeScreenshotTest` 28→31；新增 `PlayerInfoMathTest` 5、`PlayerInfoUiTest` 18、`PlayerInfoViewModelTest` 15。

**单测**：全量 **49 个测试类 / 298 例 = 296 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（基线 46 类 / 257 = 255 + 2；**+3 类 / +41 例**：主体 `f93a396` 37 例 + 补充 `7ccb0b0` 4 例；`PlayerInfoUiTest` 16→18、`PlayerInfoViewModelTest` 13→15）；`PlayerInfoMathTest` 5/5、`PlayerInfoUiTest` 18/18、`PlayerInfoViewModelTest` 15/15、`HomeScreenshotTest` 31/31；覆盖点：简介仅播放页 / 队列页无、卡片打开控制栏退出组合树、按钮回调、文案与时长格式、缺时长隐藏、缺专辑 / 缺艺人 / 都缺（禁用、仍弹、Back 可关）、Back 关卡片回控制栏不退出、6.5s 不自动收起、卡片期间 ←→ / OK 不 seek / toggle、暂停可开、切歌刷新、`infoInitiallyVisible` 恢复态首帧 + 只消费一次、`formatChineseDuration` 边界、VM 跳转 / 返回 / 嵌套 / depth / 清理；**44.71 补充 `7ccb0b0` +4 例**：`lateClickDuringCardExitIsIgnored`、`immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar`、`doubleOpenAlbumFromInfoIsIdempotent`、`doubleOpenArtistFromInfoIsIdempotent`（恢复态按 AppRoot 实际传参 `chromeInitiallyVisible=false`；`PlayerInfoMathTest` 亚秒边界锁进单测）；日志 `unit-test.log`、`unit-test-counts.txt`。

**离线截图与参考对照**（1920×1080，1dp=1px；`HomeScreenshotTest` → `playerinfo.png`（专辑聚焦）、`playerinfoartist.png`（艺人聚焦）、`playerinfodisabled.png`（都禁用）、`playerchrome.png`、`playerqueuebar.png`；并排裁切 `compare-intro-button.png` / `compare-card-left.png` / `compare-card-buttons.png` / `compare-card-titles.png`；明细 `measurements.txt`）。说明：离线无网络，封面走占位（首字「原」）；参考图是真实张惠妹专辑封面，页面背景也不同，只比结构与几何，不比封面像素。
**离线模拟演示视频**（2026-12-31 追加；**不是真机录屏**）：`_work/player-intro-2026-12-31/demo/player-info-offline-demo-2026-12-31.mp4`（8.43s / 1920×1080 / 60fps / H.264，SHA-256 `c6dd57de80407e8d52d198ddcc9ce350f7312336e5d5d2f36373ede350a78d75`）——Robolectric 逐帧渲染 242 帧（60fps）+ ffmpeg 合成；标题 + 步骤字幕 + 点击波纹；内容：默认控制栏 → 点「简介」→ 卡片淡入/上移 → 专辑/艺人焦点切换（`infoPreviewFocus` 状态模拟，D/E 用 12 帧混合近似 180ms 动画）→ Back 收起；封面为占位、点击用 `performClick` 模拟；真实遥控焦点、跳转详情/返回恢复、真实封面**未演示**（需真机）。说明见 `_work/player-intro-2026-12-31/demo/README.md`、联系表 `contact-sheet.png`；帧捕获用的一次性测试 `PlayerInfoDemoCaptureTest.kt.txt` 未入库（测试仍 298 例）。

| 项 | 参考图 | 本机截图 | 偏差 |
| --- | --- | --- | --- |
| 简介文字 | x=111..166, y=980..1006 (56×27) | x=111..167, y=980..1007 (57×28) | ≤1px |
| 简介胶囊 | 80..197 × 960..1025 (118×66) | 80..197 × 960..1025 (118×66) | 0 |
| 信息卡 | 1760×247 @ (80,768) | 80..1839 × 768..1014 | 0–1px |
| 歌名 | x=346..591, y=841..869 (246×29) | x=347..582, y=841..868 (236×28) | 顶对齐；宽 −10px、高 −1px（字体 fallback） |
| 歌手 | 347..417, y=880..902 (71×23) | 348..421, y=879..902 (74×24) | +3px 宽 / 顶 −1px |
| 时长 | 346..512, y=935..956 (167×22) | 346..509, y=933..956 (164×24) | 顶 −2px；宽 −3px；高 +2px |
| 聚焦胶囊（前往专辑） | 1419..1793 × 797..870 (375×74) | 1418..1793 × 797..870 (376×74) | ≤1px |
| 专辑图标 | 1526..1555 × 819..848 (30×30) | 1525..1554 × 819..848 (30×30) | 1px |
| 非聚焦胶囊（前往艺人页面） | 1423..1789 × 896..960 (367×64/65) | 1422..1789 × 896..961 (368×66) | ≤1px |
| 非聚焦按钮内容 | 1499..1711 × 914..941 (213×28) | 1496..1714 × 915..943 (219×29) | 宽 +6px（文本 fallback）、下 +1–2px |
| 卡片底 rgb | (44,34,34) | (44,34,34) | 0 |
| 聚焦按钮底 rgb | (207,205,204) | (207,205,204) | 0 |
| 非聚焦按钮底 rgb | (60,52,53) | (61,52,52) | ≤1 |
| 队列页左下 | 参考队列图有简介 | `playerqueuebar.png` 无简介（用户确认隐藏） | 按确认 |

**已知差异 / 未验证**（如实记录，详见 `_work/player-intro-2026-12-31/verify/README.md` §5）：
1. **参考图上半部分版式与当前播放页不同（本轮未动）**：参考封面 y=168 / 歌名≈716 / 歌词加载态≈650；本机封面 y=212 / 歌名 765 / 歌词 436。参考图信息卡（顶 768）只盖住封面下「张惠妹」下半截、歌名仍露出；本机信息卡顶 768 会**把封面下的歌名 / 歌手整行盖住**（`playerinfo.png` 可见）。封面 / 歌名 / 歌词位置按用户「本轮只做简介，其余不动」保持现状；若后续要对齐新参考，需另开一轮把上半部分整体上移约 44px。
2. **字体 fallback 差异**：离线 Robolectric 的 CJK fallback 与本机电视 MiSans 不同；歌名 30sp 宽 236（参考 246）、按钮 6 字内容宽 219（参考 213）、时长高 24（参考 22）、字重观感略轻（参考为 PingFang Bold）；未改字号 / 描边，避免在真机 MiSans 上过冲；如需严格 1:1 可在真机可用后按真机截图微调 `PlayerInfoMetrics`。
3. **时间显示（既有实现，本轮未动）**：剩余时间右缘 1838 vs 参考 1832、字形高 19 vs 17（`TIME_SIZE=26`）。**圆钮行（既有实现，本轮未动）**：参考 3 颗、本机 6 颗（播放页）/ 5 颗（队列页）、y=797..867 vs 800..870、选中 31% vs ≈25%（44.62 已确认）。
4. **真机不可验证（电视离线）**：遥控器真实焦点（初始焦点专辑 / 回退艺人、↑↓ 两按钮间移动且不循环、Back 后焦点回「简介」、返回恢复后焦点落回刚才点的按钮）；完整导航链路（AppRoot BackHandler → VM `back()` → PlayerScreen 恢复信息卡；单测分别覆盖 VM 与 PlayerScreen 恢复态，未做整页集成）；真实封面加载、动画中间帧（卡片淡入上移、按钮聚焦放大）、`onFocusChanged` 视觉切换；播放连续性（跳详情后播放继续）与真实专辑 / 艺人页返回层级。
5. **Robolectric 限制**：卡片按钮 clickable-only，无法持焦；`PlayerInfoUiTest` 用 `performClick` 驱动按钮、普通路径用 root `pressKey(Back)`、恢复态用 `onBackPressedDispatcher` 走 BackHandler；焦点链 / 真实落点留给真机。类注释已写明。
6. **返回恢复不重载旧详情数据**（nav 记录的既有同类行为）：`back()` 恢复 `overlay / nav / 清过渡页`，不重放 `albumDetail / artistDetail`；若播放页下方旧 overlay 是与目标不同 guid 的详情，关闭播放页时可能沿用目标详情数据（既有嵌套详情返回亦如此，非本轮引入）。**m4 同 guid 快速返回旧详情空窗**（独立审查）：`openAlbum` 会先清空旧 `albumDetail`，若在目录加载完成前返回并关播放页，旧 overlay 那层可能短暂为空（请求回来后一般很快回填；失败则保持空并弹 toast）；既有「返回不重载详情」边角，本轮未改。
7. **同曲「前往专辑 / 前往艺人页面」连点两次**：`7ccb0b0` 起已做幂等（`openXxxFromInfo` 第二次直接忽略）；不再多压同 guid 栈，关播放页仍落回打开简介前那一层。
8. **`麦克风图标.png` 比参考的细线麦克风粗**（用户指定素材）；`双音符图标.png` 与参考基本一致；旧素材 `专辑图标.png` / `艺人图标.png` 未用。
9. **Back 层数口径（m5，需真机向用户确认）**：播放中从恢复的信息卡返回：Back 关卡片 → Back 收控制栏（既有播放页分层）→ Back 才退播放页（共 3 次）；暂停态：Back 关卡片 → Back 直接退播放页（2 次）。与既有播放页 / 暂停态返回口径一致；若用户期望「关卡片后的下一次 Back 直接退播放页」，需改分层。
10. **独立审查（`review.md`）**：离线验收通过，无 blocker / 无 major；m1/m2/m3/m7 已由 `7ccb0b0` 修复，m4/m5 记录未改；处理表见 `_work/player-intro-2026-12-31/verify/README.md` §8；D1（参考上半部分版式差异）见本条 1。

**测试包**（`_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`）：**24,543,059 bytes**，SHA-256 `8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` Verification successful、`apksigner verify` v2/v3 通过；**未安装电视**；本包为 `7ccb0b0` 后重构建（首包 `f93a396` 已被取代）；上一测试包 `_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（`657fe3c9…30e6`，44.70，已装电视）被本包取代；正式包仍 0.1.2 / ui80。安装后仍建议真机验收上列未验证项。

**证据**（`_work/player-intro-2026-12-31/verify/`）：`README.md`、`playerinfo.png` / `playerinfoartist.png` / `playerinfodisabled.png` / `playerchrome.png` / `playerqueuebar.png`、`ref-default.jpg` / `ref-clicked.jpg`、`compare-*.png`、`measurements.txt`、`unit-test.log`、`unit-test-counts.txt`、`apk-sha256.txt`、`apk-size.txt`、`apk-verify.txt`、`zipalign-check.txt`、`build-apk.log`；实现契约 `../impl-plan.md`、开工前比对 `../compare.md`、独立审查 `../review.md`、图标烘焙 `../icons/`；该目录不入库。

**本轮尚无用户口述验收记录**；44.70 / 44.69 亦无用户验收记录；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过；3 秒收藏提示 3 秒时长未单独验证。

---

### 44.71 补充 2026-12-31：独立审查后按键守卫 / 连点幂等 / 补充测试（`7ccb0b0`）

> **独立审查**（`_work/player-intro-2026-12-31/review.md`，2026-12-31 12:13–12:30）：**离线验收通过；无 blocker、无 major**；列 minor m1–m7 与 D1，处理表见 `_work/player-intro-2026-12-31/verify/README.md` §8。**电视离线，本轮仍未安装、未真机、无用户验收记录**。

**改动**（提交 `7ccb0b0` `fix: 简介卡片打开瞬间按键守卫 / 连点幂等 / 补充测试（44.71 补充）`；6 文件 +119/−7；父提交 `f93a396`；本地 main，未 push、未发版）：
- **m1**：信息卡打开时根 `focusProperties` 的 up/down/right 指向 Cancel（`PlayerScreen.kt` L778–780）；`PlayerControlBar` 加 `infoOpeningGuard`（`PlayerChrome.kt` L132 / L182；`PlayerScreen.kt` L1002 传 `infoVisible`），控制栏退场 120ms 窗口内命中控制栏节点的按键一律吞掉，方向键不会把焦点带进退场中的控制栏。
- **m3**：`openAlbumFromInfo` / `openArtistFromInfo` 幂等（`AppViewModel.kt` L1077 / L1300；连点不再多压一层同 guid 栈，关播放页仍落回打开简介前那层）；`back()` 用记录的 `InfoReturn.overlay` 还原（L1520–1521）。
- **m2**：恢复态 UI 用例改传 `chromeInitiallyVisible=false`（`AppRoot` 实际传参）；新增 `lateClickDuringCardExitIsIgnored`、`immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar`（`PlayerInfoUiTest`）。
- **m7**：`formatChineseDuration` 亚秒边界锁进单测（999ms→null、288_999ms→`4 分钟 48 秒钟`）；测试注释写明 Robolectric 根回退路径。
- **保持 / 记录**：**m4** 同 guid 快速返回旧详情空窗（既有「返回不重载详情」边角，未改，见 44.71 节已知差异第 6 条）；**m5** Back 层数（播放中 3 次：关卡片→收控制栏→退播放页；暂停态 2 次：关卡片→退播放页；与既有分层一致，待真机向用户演示确认，见第 9 条）；**D1** 参考上半部分版式差异（`playerinfo.png` 卡片盖住封面下歌名 / 歌手整行）仍按「本轮只做简介」未动。

**单测**：全量 **49 个测试类 / 298 例 = 296 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（基线 46 类 / 257 = 255 + 2；**+3 类 / +41 例**：主体 `f93a396` 37 例 + 补充 `7ccb0b0` 4 例）；`PlayerInfoMathTest` 5/5、`PlayerInfoUiTest` 18/18、`PlayerInfoViewModelTest` 15/15、`HomeScreenshotTest` 31/31；日志 `unit-test.log`、`unit-test-counts.txt`。

**测试包**（同路径重建）：`_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（**24,543,059 bytes**，SHA-256 `8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` Verification successful、`apksigner verify` v2/v3 通过；**未安装电视**）；首包（`f93a396`）已被本包取代；上一测试包 `artist-up-loop-fix`（`657fe3c9…30e6`，44.70）已被取代；正式包仍 0.1.2 / ui80。

**本轮尚无用户口述验收记录**；m5 Back 层数与 D1 需真机验收时向用户确认。

---

### 2027-01-01（第四轮）：资料库歌曲行高亮胶囊填缝 / 对齐 / 延长（`SongRow`）

**用户反馈（2027-01-01）**：选中行高亮胶囊与小封面连接处，封面右侧圆角（10dp）与胶囊上下有缝隙 → 是否把封面的左圆角、右直角？用户随后否决（未高亮行也跟着变形，太丑），要求「填高亮气泡左侧的缝隙」；几次迭代后最终口径：
1. 否决改封面圆角；
2. 原胶囊 82 高 / 封面 80 高有 1px 台阶 → 用户「还是没对齐」；
3. 「气泡包住封面（左缘=-24、高 80）」→ 用户「最右边包不上歌曲时长了！不行就把原来的高亮胶囊长度从左边延长出去半个专辑封面的长度」；
4. 把左缘对齐封面左缘 → 用户「也不对啊，你把高亮胶囊的左边和专辑卡片的左侧边对齐了」。

**最终实现（`ui/screens/LibraryScreen.kt` `SongRow`）**：
- 胶囊拆两段（同色 #E0E0E0、alpha=progress、高 80、上下 y 与封面一致）：
  - 左段 x=16..56（宽 40）：在封面右半后面，填封面右侧圆角缺口；左缘 = 原封面右缘 56 − 半个封面 40。
  - 右段 x=56..1425（宽 1369）：右端圆角 16，右缘固定 1425（屏幕 1864）。
- 封面 `RoundedCornerShape(10.dp)` 不变、仍压在胶囊上；未聚焦行无变化。
- 关键坑：单块宽 1449dp（封面左缘..1425）超过行父容器 1403dp → Compose `width()` 夹成 1403，右缘 1864→1818 切掉时长；`requiredWidth` 也无效（右缘 1840）。拆成两段后两块宽度 40/1369 均在约束内。

**真机验证**（agent adb 截图 + 像素扫描，release + AOT，1920×1080；**行为待用户验收**）：
- 聚焦行「只愿为你守着约」：中线 y=641 白像素 x=415..1863（右缘 1863，仍盖住 4:18）；封面列 x=430 与胶囊列 x=520 白色上缘都在 **y=601**（上下齐平）；未聚焦行不变。
- 证据：`/tmp/v5.png`、`/tmp/v5crop.png`（临时目录）。

**测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误；无新增单测（绘制几何）。

**测试包**：`_work/apk/fnmusictv-0.1.2-song-seam-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `77c961cd3b5ef0128a1e2a2e607fbd046a50019be8c19a519bc55bf8b456ac24`，release / 0.1.2 / vc3，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动）；已装电视 + AOT、设备内 base.apk SHA 一致、冷启动正常。同路径迭代包 `1e504f7a…` / `4e13d077…` / `39d64c4b…` 均已被取代。

**本轮尚无用户验收记录。**

### 2027-01-01（第三轮）：歌手页「底部专辑行 ↑ 回代表专辑」卡两下（LazyColumn cache window）

**用户报告（2027-01-01）**：「艺人页从最底部的专辑挪到上面的代表专辑，会卡顿两下排查一下」。

**复现**（陶喆页，adb gfxinfo framestats + uiautomator；agent 诊断，非用户验收）：
- 焦点在底部专辑行第一张 `[80,344][400,765]`，按 ↑ 后落代表专辑左卡 `[55,238][1265,843]`；
- gfxinfo 只渲染 6 帧：**一帧主线程 46.9ms / 帧总 74.0ms，下一帧 69.3ms**（丢 vsync）→ 两帧卡顿 = 用户说的「卡两下」；
- 对照：代表专辑 ↓ 专辑行 9 帧 / janky 1（31ms）/ 50th 15ms，页面绘制本身正常。

**根因**：上移时纵向滚动要跨过「歌曲排行」；排行 item 在视口外已被 `LazyColumn` 回收，滚回来那一帧要同步重新组合 `RankGrid`（8 张歌曲卡 + 内层 LazyRow 测量）→ 主线程 46.9ms。

**修法**（`ui/screens/ArtistScreen.kt`）：外层 `LazyColumn` 的 `rememberLazyListState` 加 `cacheWindow = LazyLayoutCacheWindow(ahead = 700.dp, behind = 1800.dp)`（常量 `ARTIST_CACHE_AHEAD` / `ARTIST_CACHE_BEHIND`），把视口上方的标题 / 歌曲排行 / 代表专辑 / 专辑头留在预组合缓存，上移直接复用；布局、焦点链、动画、背景都不改。

**验证（agent 测量，release + AOT，1920×1080）**：
- 修后连续 4 次「专辑行 ↑ 代表专辑」：9 帧、janky 1–2 帧（31–40ms）、50th 17–18ms、主线程最大 13.7ms（修前 46.9ms）；焦点仍落代表专辑左卡。
- 对照下移（代表专辑 → 专辑行）：10 帧、janky 1、50th 15ms、GPU≈12ms。
- 边界 1：测量中途电视屏保休眠一次（`mWakefulness=Asleep`），唤醒后重测；临时 `stay_on_while_plugged_in=7`，结束后已恢复 0。
- 边界 2（未改）：跨背景淡入的「歌曲第二行 ↑ 代表专辑」路径实测 20 帧 / 50th 34ms / janky 2（10%），是既有 600ms 背景交叉淡入开销，与本轮修复无关。

**测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误；未新增单测（Compose cache window / 帧时序无法在 Robolectric 验证）。

**测试包**：`_work/apk/fnmusictv-0.1.2-artist-jank-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `17a7e91af561b960e67fc52053ec39582a0afb994c7153e077f7457116f6dc1f`，release / 0.1.2 / vc3，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动）；已装电视（`192.168.6.182:5555`）+ `cmd package compile -m speed -f` 成功、设备内 `base.apk` SHA 一致、冷启动正常。**agent 只做诊断 / 改代码 / 编译 / 单测 / 安装 / AOT，行为由用户验收。**

**本轮尚无用户验收记录。**

### 2027-01-01（第二轮）：资料库五节统一第一列 ← 不动 + 艺人 / 播放列表 ↑/↓ 索引导航

**用户追加（2027-01-01）**：「艺人页的逻辑也改了吧，就把第一列按左不去左侧列表的艺人气泡实现了」。逐条确认：
- 艺人网格**同时**套用「快速连按 ↓ 不掉列」的索引修复（不只改 ←）；
- 「最近添加 / 播放列表 / 歌曲」也**一并统一**为第一列 ← 不动（返回键才回左栏）。

**实现**（`ui/screens/LibraryScreen.kt`）：
- 五节传 `leftFocus = FocusRequester.Cancel`（不再传左栏 requester）：网格第一列、歌曲列表每一行 ← 都留在卡片；返回键分层不变（内容 → 左栏该节项 → 顶栏 → 首页）。必须显式 Cancel，否则退回几何搜索落到最近左栏项。
- 抽出 `rememberLibraryGridVerticalNav(keys, gridState, cardRequesters, focusedKey)`：↑/↓ 按 `libraryGridVerticalTarget` 的索引 ± 4；目标未组合先 `animateScrollToItem` 滚进视口再 `requestFocus`；连续按键从已排队目标累加；离开网格 / 重排作废待处理目标。`AlbumCatalog`（专辑 / 最近添加）改用它，`ArtistCatalog` / `PlaylistCatalog` 新接入并各自记录 `focusedArtist` / `focusedPlaylist` 与每卡 `FocusRequester`；歌曲列表（单列）不接入索引上下导航。
- 移除上一轮的 `blockFirstColumnLeft` 参数；`albumGridVerticalTarget` → `libraryGridVerticalTarget`，单测 `AlbumGridVerticalNavTest` → `LibraryGridVerticalNavTest`（仍 7 例）。

**测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误。焦点行为（← 不动、连按不丢列、先滚再聚焦）依赖真实 LazyGrid 组合 / 焦点树，Robolectric 下不可驱动。

**测试包**：`_work/apk/fnmusictv-0.1.2-library-grid-focus-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `7788f8abfab16172b312f1ef23a8f8ba7a8fe132a42b65985fd714c6a02a2747`，release / 0.1.2 / vc3，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动）；已装电视（`192.168.6.182:5555`）+ `cmd package compile -m speed -f` 成功、设备内 `base.apk` SHA 一致、冷启动正常。**agent 只做编译 / 单测 / 安装 / AOT / 启动，未发按键、未做行为验证；行为由用户验收。** 上一包 `fnmusictv-0.1.2-album-grid-focus-fix-2027-01-01.apk`（`24fb0e38…81e81`）已被取代。

**本轮尚无用户验收记录。**

### 2027-01-01：资料库「专辑」页焦点两处修复（第一列 ← 不动 / 第四列快速连按 ↓ 不掉第一列）

**用户口述（2027-01-01）**：
1. 「全部专辑页里，在第一列的时候，按左不去到左侧列表里的专辑气泡，按返回才到左侧专辑气泡」→ 逐条确认口径为 **第一列按 ← 不动（焦点留在卡片），只有返回键才回左栏「专辑」**；
2. 「还有个 bug 就是全部专辑页第四列快速往下按会到第一列」。

**复现（agent 用 adb + uiautomator 看焦点节点，非用户验收）**：
- ① 旧包（`fnmusictv-0.1.2-update-2026-12-31.apk`，SHA `fe3b717e…3926`）第一列按 ← 焦点确实跳到左栏「专辑」（bounds `[36,421][370,487]`）；按返回同样落 `[36,421]`。即旧口径为「← 与返回都回左栏」。
- ② 第四列（首排 `[1522,313][1842,721]`）连续 6 次 ↓（`input keyevent 20 20 20 20 20 20`）后焦点落 **下一排第一列** `[439,606][759,1014]`（专辑「浮躁」）；2 / 3 / 4 / 5 次同样落在下一排第一列。

**根因**：
- ① 专辑网格第一列挂 `left = 左栏该节项`（2026-11-24 那轮加的），按 ← 会跳到左栏。
- ② ↑/↓ 走 Compose 几何焦点搜索；快速连按时下一排还没被 `LazyVerticalGrid` 组合出来，那一帧找不到落点，焦点掉回当前排第一张。

**修法**（`ui/screens/LibraryScreen.kt`）：
- `AlbumCatalog` 新增 `blockFirstColumnLeft`：为 true 时第一列 `leftFocus = FocusRequester.Cancel`；只有「专辑」节传 `true`（最近添加不变）。
- 新增 `libraryGridVerticalTarget(base, down, size)`（索引 ± 4；末排不满 4 张时 ↓ 落末排最后一张；首排 ↑ 返回 -1 交给 `upFocus`）。
- 网格 `onPreviewKeyEvent` 接管 ↑/↓ → `pendingNav`（连续按键从已排队目标累加）→ 目标未组合时先 `animateScrollToItem` 滚进视口、组合后 `requestFocus`（剩余对齐仍走 `LibraryFocusScrollSpec`）；每张卡挂自己的 `FocusRequester`；焦点离开网格 / 列表重排作废待处理目标。

**测试**：新增 `LibraryGridVerticalNavTest` 7 例；全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误。焦点行为（连按不丢列、目标未组合时先滚再聚焦）依赖真实 LazyGrid 组合 / 焦点树，Robolectric 下不可驱动（见 `ArtistPageLayoutTest` 记录）。

**测试包**：`_work/apk/fnmusictv-0.1.2-album-grid-focus-fix-2027-01-01.apk`（**24,592,267 bytes**，SHA-256 `24fb0e382dfb3bbcb9e1e6d2184f2b69fe38e2328e70c06f847eca3959681e81`，release / 0.1.2 / vc3，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动）；已装电视（`192.168.6.182:5555`）+ `cmd package compile -m speed -f` 成功、设备内 `base.apk` SHA 一致、冷启动正常。**agent 只做编译 / 单测 / 安装 / AOT / 启动，未发按键、未做行为验证；行为由用户验收。**

**用户验收（2027-01-01，口述）**：用户电视遥控器实测后确认「我这边测试没什么问题了」——两处修复均通过（agent 未发按键，只安装 + AOT + 启动）。

### 44.73 2026-12-31：音频增益去掉焦点态底部阴影（`c34471b`）

> **本轮只做离线验收（电视离线）**：`adb devices` 为空、`adb connect 192.168.6.182:5555` 无设备；**未安装电视、未发送 adb 按键、未做真机验证、无用户验收记录**。验收 = 全量单测（`09dfc0d` 后重跑）+ 8 张离屏截图（单测试方法隔离运行生成）+ 旧新逐像素对比 + 独立复核 `review.md`（通过、无 blocker / 无 major；m1 已修、m2–m6 记录）（`_work/gain-shadow-removal-2026-12-31/verify/`）。**44.73 尚无用户口述验收记录**；44.72 / 44.71 / 44.70 / 44.69 亦无。

**需求 / 口径**（2026-12-31，承接 44.72）：用户「把音频增益的阴影去掉了」——**只去掉音频增益**（播放页 / 队列页共用 `GainCapsuleButton`）聚焦时的底部阴影；**收起圆钮 / 展开竖胶囊两种形态都去掉**；其余 44.72 按钮阴影（译文、随机 / 列表循环 / 单曲循环 / 收藏圆钮、歌词 / 队列 tab、简介胶囊、专辑页播放胶囊 / 随机 / ✓ / 更多圆钮）**保持不变**；焦点视觉、几何、按键链、动画都不变；不涉及设计数值变化。

**实现**（`c34471b` `fix: 去掉音频增益的焦点底部阴影（44.73）`；4 文件 +99/−84；父 `fdf928b`；本地 main，未 push、未发版）：
- `ui/player/PlayerChrome.kt`：`GainCapsuleButton` 删除 `shadowProgress` / `rememberFocusShadow`（70×234）与可视胶囊上的 `.focusBottomShadowTall(...)`；删除 `focusBottomShadowTall` import；KDoc 写明音频增益不加焦点底部投影。
- `ui/components/FocusBottomShadow.kt`：删除仅增益使用的 `focusBottomShadowTall`（含 `clipRect` import）；KDoc 写明音频增益不接入本 Modifier，其余按钮仍用 `focusBottomShadow`；删除后全局无引用（已 grep）。
- `ui/screens/PlayerScreen.kt`：仅更新 `controlPreviewFocus` 注释（非增益按钮含底部阴影；音频增益无阴影）。
- `FocusBottomShadowTest.kt`：删除 `tallShadowAnchorsToBottomWhenCollapsed`；新增 `gainCollapsedFocusHasNoShadow`（先断言增益确为聚焦态（白底 `#F5F2EC`），再断言圆钮下方 y=868..895 与两侧 x=1845 无阴影）、`gainExpandedFocusHasNoShadow`（先断言展开填充可见（`#F5F2EC`），再断言展开 70×234 胶囊下方 y=868..895 无长尾、上方 y=629/630/632 无顶光晕（旧顶光晕实测在 y≈628..632、最大 α≈0.053；y=625 仅 0.010，抓不到）、右侧 x=1845 无侧光晕）、`translationFocusStillHasBottomShadow`（译文圆钮下方仍有底部阴影，峰值 >0.25、长尾 >0.02，防止误删其他按钮）3 例。

**单测**：全量 **50 个测试类 / 311 例 = 309 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误（基线 309 = 307 + 2；+2 例）；`FocusBottomShadowTest` **5/5**、`HomeScreenshotTest` **39/39**；日志 `unit-test.log`。`HomeScreenshotTest` 整类一起跑时队列页预览图（如 `playerqueuebar` / `playerqueuefocus`）可能截到过渡中间帧（既有截图时序问题，本轮代码未改；旧包也曾依赖单方法稳定出图）；本轮 8 张证据截图按 **单测试方法隔离运行** 生成（`shots-isolated.log`），不影响单测通过结论。Robolectric clickable-only 节点不能持焦；真机焦点切换 / 中间帧 / 落点未验证。

**测试补强 / 独立复核**：测试补强 **`09dfc0d`**（`test: 加强音频增益无阴影回归断言（顶光晕 y=629/630/632，44.73）`；父 `c34471b`；1 文件 +8/−2，仅测试；APK 不变，仍对应 `c34471b`）：`gainExpandedFocusHasNoShadow` 改为先断言展开填充可见，再断言下方 y=868..895、上方 y=629/630/632、右侧 x=1845 无阴影；全量在 `09dfc0d` 后重跑 **50 类 / 311 = 309 + 2**（0 失败 / 0 错误；`FocusBottomShadowTest` 5/5、`HomeScreenshotTest` 39/39）；`unit-test.log` / `unit-test-counts.txt` 已更新。独立复核（`_work/gain-shadow-removal-2026-12-31/verify/review.md`）：**通过，无 blocker / 无 major**；m1（顶光晕断言弱）已由 `09dfc0d` 修复；m2–m6 记录：m2 展开态聚焦无额外视觉（已加展开填充前置断言）、m3 队列页增益无独立截图（共用同一 `GainCapsuleButton`）、m4 `HomeScreenshotTest` 整类时序、m5 文档措辞、m6 展开态只能比增益区。

**像素结论**（`verify/` 8 张 1920×1080 单测隔离运行：`albumfocusplay.png`、`albumfocusshuffle.png`、`playerfocustranslation.png`、`playerfocuslyrics.png`、`playerfocusgain.png`、`playerfocusgaincollapsed.png`、`playerfocusintro.png`、`playerqueuefocus.png`；`compare-playerfocusgain-old-new.png` / `compare-playerfocusgaincollapsed-old-new.png` 左旧右新）：
- 增益**收起态**（`playerfocusgaincollapsed`，旧 44.72 → 新 44.73）：整图差异仅落在 **x=1746..1863 / y=797..903**（7,171 px，最大 33/255）= 原阴影区域，其余像素逐字节一致；底边下 1px（x=1805 / y=868，取同高度 x=1900 为背景，α=1−L/Lbg）旧 α≈**0.393** → 新 0（新 rgb `(68,61,57)` vs 背景 `(67,60,56)`，差 ≤1/255）；y=870 旧 0.361 → 新 0；y=880 旧 0.172 → 新 0；y=890 旧 0.034 → 新 0；y=895 旧 0.045 → 新 ≤0.011（背景横向渐变，非阴影）；收起右侧 x=1845 / y=800,830 旧 0.090 / 0.093 → 新 0。
- 增益**展开态**（`playerfocusgain`）：增益区域（x=1740..1880 / y=600..910）内 13,897 px 变化、最大 28/255；区域外仅歌词 + 波形动画帧差异（截图时机，非代码变更；与 `playerfocusintro` 同 mask）；上方 y≈628..632 旧最大 α≈0.053（y=625 仅 0.010）→ 新 0；右侧 x=1845 / y=750,800,830 旧 0.097 / 0.090 / 0.093 → 新 0；x=1852 / y=800 旧 0.030 → 新 0。
- **其他按钮**：`playerfocustranslation` / `playerfocuslyrics` / `playerfocusintro` / `albumfocusplay` / `albumfocusshuffle` 与 44.72 旧证据**逐像素一致**（或仅歌词 / 波形动画帧差异）；译文圆钮 x=1335 / y=870 仍有 α≈**0.361**；队列页 `playerqueuefocus` 仅波形小区域（889..913, 764..774）有动画帧差异，tab 阴影不变。**结论：只去掉音频增益阴影，其他按钮阴影仍在。** 展开态旧 / 新对比只能限定增益区（区外 83,500 px 为既有歌词 + 波形动画帧，与 `playerfocusintro` 同 mask，最大 174/255，非本轮代码）；收起态可整图比较。

**边界 / 未验证**：只去掉音频增益（收起 / 展开）阴影并删除 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；**电视离线，只做离线验收**（未安装、未真机、无用户验收）；真机焦点切换 / 实际落点 / 动画中间帧未验证；截图测试只落图、`FocusBottomShadowTest` 为像素回归；`HomeScreenshotTest` 整类一起跑时队列页预览图可能截到过渡中间帧（既有截图时序问题，本轮代码未改；证据截图按单测试方法隔离运行生成）。独立复核 m1–m6：m1 已由 `09dfc0d` 修复；m2 展开态聚焦无额外视觉（已加展开填充前置断言）；m3 队列页增益无独立截图（共用同一 `GainCapsuleButton`）；m4 `HomeScreenshotTest` 整类时序；m5 文档措辞；m6 展开态只能比增益区（区外为歌词 + 波形动画帧，最大 174/255，非本轮代码）。

**测试包**：`_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（**24,559,443 bytes**，SHA-256 `e9f754daa5758eeda3c7a806c5c33a656cd013d6c65da8f970ec2f7fc91a179d`，release / 0.1.2 / vc3；`zipalign -c -v 4` Verification successful、`apksigner verify` v2 / v3 通过；**未安装电视**）；上一测试包 `focus-bottom-shadow`（`55bb52ef…3cd8`，44.72）被取代；正式包仍 0.1.2 / ui80。

**证据**（`_work/gain-shadow-removal-2026-12-31/verify/`）：8 张最终截图（单测隔离运行）、`compare-playerfocusgain-old-new.png` / `compare-playerfocusgaincollapsed-old-new.png`（左旧右新）、`shots-isolated.log`、`unit-test.log`、`unit-test-counts.txt`、`build-apk.log`、`FACTS.md`、`review.md`（独立复核）；该目录不入库。

**本轮尚无用户口述验收记录**；44.72 / 44.71 / 44.70 / 44.69 亦无；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过。

---

### 44.72 2026-12-31：播放页 / 队列页控制栏按钮与专辑页按钮焦点态底部阴影（`a2da02b`）

> **本轮只做离线验收（电视离线）**：`adb devices` 为空、`adb connect 192.168.6.182:5555` 无设备；**未安装电视、未发送 adb 按键、未做真机验证、无用户验收记录**。验收 = 全量单测 + 8 张离屏截图 + `verify/README.md` + 独立复核 `report-css.md`「最终（预烘焙）复核」（**8/8 通过**）。**44.72 尚无用户口述验收记录**；44.71 / 44.70 / 44.69 亦无。

**需求 / 口径**：用户补发 `样式.txt` 的 **5 层 CSS**（`0 12px 16px -12px /0.32`、`0 4px 6px /0.053`、`0 8px 12px /0.053`、`0 16px 24px /0.053`、`0 0 9px -17px /0.035`），**与专辑曲目胶囊同一套**。范围：播放页 / 队列页译文、随机 / 列表循环 / 单曲循环 / 收藏圆钮、音频增益、歌词 / 队列 tab、简介胶囊；专辑页播放胶囊（210×70）、随机 / ✓ / 更多圆钮（Ø70）；歌单页复用 `AlbumPlayButton` / `AlbumCircleButton` 一并生效；信息卡保持 44.71 原样、`TextLink` 未加、`HeroCircleButton` 等未纳入。

**实现**（`a2da02b`；9 文件 +811/−134；父 `62ec008`；本地 main，未 push、未发版）：
- `ui/components/CssShadow.kt`：`CssShadowLayer` / `CssShadowImage` / `buildCssShadowImage` 从 `AlbumScreen` 抽到公共层（曲目胶囊、大封面、焦点按钮共用；大封面用自己的层表）；`FocusBottomShadow.kt`：`CSS_LAYERS` 5 层、`STEPS=8`、`FADE_MS=120`；`image(w,h,r)` 缓存预烘焙、`rememberFocusShadow`；`focusBottomShadow(progress, shadow)` = EvenOdd `clipOut` + `drawImage(alpha=progress)`；增益 `focusBottomShadowTall` 用 70×234 预烘焙阴影底边对齐、未展开裁顶部光晕。
- 接入 `PlayerChrome` 圆钮 / 增益 / 简介 / 歌词·队列 tab（各自 120ms progress、外胶囊去 `clip`）、`AlbumScreen` 播放胶囊 / 圆钮、`PlaylistScreen` 补导入、`PlayerScreen.controlPreviewFocus`；`PlayerInfoSheet` 保持 44.71 原样；`PreviewActivity` 8 预览、`HomeScreenshotTest` +8（31→39）、`FocusBottomShadowTest` 3 例。

**预烘焙 / P1**：早期 8 步叠低 alpha 累积不足；改为与曲目胶囊同一 `buildCssShadowImage` 预烘焙位图后峰值 0.40–0.41、长尾恢复，**P1 关闭**（每帧一次 `drawImage`）。

**单测**：全量 **50 个测试类 / 309 例 = 307 通过 + 2 跳过**（0 失败 / 0 错误；基线 298 = 296 + 2；+1 类 / +11 例）；`HomeScreenshotTest` **39/39**、`FocusBottomShadowTest` **3/3**；最终全量 15:02；日志 `unit-test.log`、`unit-test-counts.txt`。`FocusBottomShadowTest`：预烘焙峰值 >0.37 + 20px 长尾 >0.03；34% 白聚焦底 `clipOut` 无透入；70×70 节点用 70×234 阴影底边对齐、无顶部光晕。Robolectric clickable-only 节点不能持焦；真机焦点切换 / 中间帧 / 落点未验证。

**像素结论**（`verify/` 8 张 1920×1080；`report-css.md`「最终（预烘焙）复核」**8/8 通过**）：峰值专辑播放 0.410 / 随机 0.411、翻译 / 增益收起 0.413、歌词 tab 0.406、简介 0.403、增益展开 0.413、队列 tab ≈0.39–0.40；专辑可辨 +36 / +42 → 归零 ~+40–44、播放页 +30 → +38；参考曲目胶囊 ≈0.42–0.44 @+2、≈43px → 同款（峰值差 0.01–0.03 为 8 步近似 / AA；播放页短 3–5px 因专辑 1.04× / 1.06× 缩放）。半透明底无透入（播放胶囊 G=142；增益轨道 81–83 / 填充 241）；未聚焦控件 0 变化；队列页 tab 白底 1764..1835×964..1025、左歌词灰显、简介隐藏、其余圆钮无附带阴影。

**边界 / 未验证**：上方 / 两侧淡光晕为 5 层 CSS 固有；专辑阴影过 423 约 9–10px 进首行留白（≤3/255、无硬切、未触文字≈464）；进度轨 897–903 与 α≤0.02 尾部重叠 1–7px（≤2/255、不可辨、未硬切）；真机焦点切换 / 实际落点 / 动画中间帧未验证；截图测试只落图、无像素断言（`FocusBottomShadowTest` 为像素回归）；`TextLink` 不加、`HeroCircleButton` 等未纳入、歌单页复用生效；**未安装、未真机、无用户验收**。 独立审查 / 复核：旧 M1（tab 阴影共享 overlay 切换瞬移）已修；P1 已修并关闭（8/8）；无其他 blocker；遗留：上方 / 两侧光晕 CSS 固有、专辑软尾 ≤3/255、进度条尾 ≤2/255、`CssShadowLayer` / `CSS_LAYERS` 暂分放 components 两文件。

**测试包**：`_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（**24,559,443 bytes**，SHA-256 `55bb52ef76f429867b0e0dc495861cdb6bf1e7972ed9efdd34695eff49fd3cd8`，release / 0.1.2 / vc3；`zipalign` / `apksigner` v2/v3 通过；**未安装电视**）；**已被 44.73 `gain-shadow-removed` 取代**；上一包 `player-info`（`8b509dcf…f6cb4`，44.71）被取代；正式包仍 0.1.2 / ui80。

**证据**（`_work/focus-bottom-shadow-2026-12-31/verify/`）：8 张最终截图、`README.md`、`report-css.md`、`样式.txt`、`unit-test.log`、`unit-test-counts.txt`、`build-apk.log`；`shots/`、`ref/`；历史归档 `verify-direct-live/`（含 `report-css-full.md`）、`verify-old-10layer/` 不作当前口径。

**本轮尚无用户口述验收记录**；44.71 / 44.70 / 44.69 亦无；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过。

---

## 45. 未解决 / 已知偏差

### 45.1 ISSUE-01 已修复

原「二级页未独占焦点」问题（打开专辑/歌手/歌单/队列后按键仍作用在下层首页）已通过单屏路由修复：现在同一时刻只有一个页面在组合树里，BACK 逐层返回。播放页同样适用（E-08）。

### 45.2 数据驱动的空缺

- 歌手页「代表专辑」参考为两张卡；单专辑歌手只有一张，第二张位置留空；
- 专辑页「更多{歌手}的作品」在同歌手只有一张专辑时整段不渲染；数据层没有流派字段，专辑页用「专辑 · 年份」占位（用户确认）；
- 「其他版本」「音乐视频」按用户决定不做（2026-12-20）。

### 45.3 视觉近似

- 菜单面板为半透明纯色 + 蒙层，没有真实毛玻璃模糊；
- 播放页背景 2026-12-20 已改为**封面取色纯色**（1989 封面 `#706255`，Xbox `#706156`）；回声台版「横向渐变 + 底部压暗」与 E-02 的逐点结论只作历史；
- 全 App 字体 2026-12-20 晚起统一内嵌 SF Pro（`res/font/sf_pro.ttf`；播放页纯拉丁 700、其他页纯拉丁 500；中文 / CJK 由 Android 系统 fallback 渲染；已移除苹方）；中文歌词主行仍用 1.6px 同色描边加强，纯拉丁歌词不叠描边；
- 旧 1.06 水平拉伸已取消；`AlbumScreen` 简介（`AnnotatedString`）统一 SF Pro；
- 专辑页 / 打开专辑过渡页背景：2026-12-28 `a3f87f3` 起改为「色相簇并保留色相」的暗色底（32×32 采样、15° 色相 × 3 明度档、去白 / 黑 / 灰；灰阶兜底 `#5C5853`；顶部原色 → 底部暗 10% 纵向渐变；过渡页与详情页共用同一结果，见 44.52）。旧「封面主色混 55% 暖褐 `#6B5646`」及 44.50 / 44.51 的 `backdropColor` / 同源同色方案只作历史；色相簇取色的真机视觉复验未做；
- 导航删项后改为居中，横向坐标不再对标参考图。

### 45.4 ISSUE-02 聚焦卡片遮挡分区标题（已修复）

原问题：首页首行卡片放大 1.13 后向上盖住分区标题、且上下被横向滚动容器裁掉。已在**阶段十三**修复：每行在滚动容器内留 38（大卡）/ 26（方卡）的上下余量，行后间距相应收为 22 / 34，视觉间距仍是 60。真机复验见阶段十三 N-01～N-04。

### 45.5 遗留（2026-12-19 滚动模型五节统一，阶段四十一 / 四十二）

- **已解决（阶段四十一遗留，阶段四十二完成）**：最近添加 / 播放列表已按同款滚动模型 + 顶部渐隐改完（RE / PL）：两页表头进容器第 0 项、首排 313、焦点 606、封面 1.15×；最近添加行距 1 行 448 / 2 行 470；上下文菜单关闭回顶聚焦首卡。
- **已解决（阶段四十遗留，阶段四十一完成）**：专辑 / 歌曲页已按同款滚动模型 + 顶部渐隐改完（PA / SA）；专辑聚焦与艺人统一为 1.15× 封面 + 文字不缩放（标题 `#EDEDED` / 歌手 `#8E8E90`）；左栏深滚 → / OK 已推广到全部 5 节（`enterTick`，含播放列表焦点悬空修复）。
- **独立审查后的边界修复已复验（2026-12-19，最终包 APK SHA-256 `d45867c6…9cd59e`）**：S1/S2（`canEnterFocus = { railHasFocus 或 forceEnter }` + 焦点离开左栏清零；离开左栏 / 加载中发出的请求只消费不抢焦点）、S3（卡片失焦清 `focusedAlbum`，排序钮 MENU 不弹旧菜单）、S5（`scrollLibraryRowToAnchor` 取代负偏移 `libraryRowAnchorOffset`；Robolectric 探针 row0→313、row1/2/3/9→606）、N1（删 `SONG_ROW0_TOP`）；独立真机复验发现的 R12/R13（左栏 ← 取消请求）与 R9（根节点接管遥控器 OK、触屏路径校验目标节）一并修复；详见阶段四十一「审查修复复验」与「独立真机复验」。
- **播放列表多行 / 详情返回未真机实测（2026-12-19 晚续）**：当前曲库只有 1 个歌单，用户确认无需测多行滚动；行距 = 卡高约 372 + 40 ≈ 412 为公式推导，与最近添加 / 专辑共用同一套代码与 `scrollLibraryRowToAnchor` helper。
- **上下文菜单关闭回到顶部并聚焦首卡（2026-12-19 晚续）**：`forceEnter=true; enterTick++`；修复深滚时首卡不在组合树、`firstCardFocus.requestFocus()` 静默失败导致的焦点悬空；会丢失原滚动位置（有意，与「菜单关闭回到首卡」既有约定一致）。
- **歌曲页前 3 次 ↓ 不滚动**：606 锚点 + 行高 96 的自然结果（row0..3 行顶都在 606 之上）；第 4 次 ↓ 滚 83px、第 5 次滚 179px，之后保持 606。若要「第一次 ↓ 就滚」需改锚点（未做）。
- **专辑最后一行 ≈610**：受底部 `contentPadding 30` 夹住，离 606 差 4px、无裁切；↑ 回上一排仍 606（小偏差，未处理）。
- **歌曲页从播放页返回不还原滚动**：仍回列表顶部、焦点回顶栏「资料库」（改动前即如此，本轮未动；与详情返回 sha256 一致不是同一路径）。
- **名字字体宽度（已解决，2026-12-20 晚最终）**：全 App 主字体统一内嵌 SF Pro（播放页 700、其他页 500；中文 / CJK 系统 fallback）；已移除苹方与旧 1.06 拉伸。
- **艺人顺序偶变**：服务端 `artist/list` 同值排序不稳定（或曲库变化，283 位），截图只比版式与几何，不比具体艺人。
- **排序按钮只有滚到顶才可聚焦**：表头随内容上滚，排序菜单仍浮层固定 `top=278, end=81`（打开菜单前已滚回顶部）。
- **审查遗留（低优先，未改）**：排序菜单打开时 ←/→ 可让焦点逃出菜单（旧问题；表头进滚动容器后可能把排序钮滚出组合树 → 关闭时焦点落空）；60ms 单次进入请求无重试（已有 `canEnterFocus` 守卫，极慢帧仍可能失败）；`GridAlbumCard` 的 `cover` / `texts` 局部 composable lambda 每次重组新建（实测无退化，未优化）。
- **未复现的设备侧异常（待复测）**：verifier 在旧包上遇到一次「Recent 内容连按后焦点落到顶栏设置图标、↑/← 无效」；当时叠加屏保 `AerialGuard: bound after the screen lit` 与重装，无法归因；建议关屏保后复测。另有 1 次 `↑` 从歌曲落到顶栏（3 次复现未再出现），疑丢键。

---

### 45.6 遗留（2026-12-20 Xbox 1:1 轮：播放页 / 专辑页 / 过渡页 / 字体 / 拉伸 / 性能）

- **必读口径**：专辑表头高 **423（无介绍）/ 532（有介绍）**，聚焦锚点 **750 / 641**；终态 封面底 204 / 信息块顶 329（可见文字 329–409）/ 标题块顶 469 / 卡片顶 560（底部留白 32、卡片锚点 390）。这些值由 `headerHeight` 与「封面底 = 信息块底屏幕 y − 265；卡片顶 − 封面底 = 356」锁定。
- **流派数据缺失**：专辑「流派 · 年份」用「专辑 · 年份」占位（用户确认），未新增数据层字段。
- **简介字体**：`AlbumScreen` 的简介是 `AnnotatedString`，保持 `Text`；纯英文用 SF Pro 500，含中文由系统 CJK fallback（2026-12-20 晚 44.7 起已移除苹方）；`StretchedText` 的 RTL / `IntrinsicSize` 边界未处理（当前 App 无 RTL 文本）。
- **歌词 LRC 回落**：`SyncedLineText` 为模拟加粗叠了描边层 + 填充层两层文本（与逐字路径的描边 + 填充同理），离线 / 无 YRC 时同版式但不是逐字填充。非当前行 28% 由主行描边 + 填充外层 `graphicsLayer` alpha 统一压暗（44.25），不再把半透明颜色分别传给两层。
- **LRC 回落非当前行颜色 / 空心**：✅ **已解决（44.25，ui43）**。`SyncedLineText` 按 `isFocused` 区分：聚焦行不透明白、非聚焦行整层 alpha 0.28；真机中文 LRC（孙燕姿 / 莫文蔚）实心灰复验通过。此前 44.24 及更早的「非当前行全白 / 空心回归」记录作废。
- **逐字歌词 / 辉光消失（ui42 服务端优先 A 的回归）**：✅ **已解决（44.26，ui44）**。服务端只有行级 LRC 时仍请求在线逐字源（网易云 YRC → 酷狗 KRC），拿到逐字后升级替换；服务端本身是 YRC/KRC 时仍优先；两边都只有行级时保留服务端 LRC。`LyricsSourcePriorityTest` 5 例 + `LyricFillTest` / `WordedLyricFillTest` 覆盖；真机 Smooth Criminal 当前行按词填充、非当前行实心。
- **专辑详情页上下滚动 / 选曲卡顿**：✅ **已解决（44.27，ui45）**。封面与曲目胶囊的 CSS 5 层阴影从「每帧 32 / 40 次 `drawRoundRect`」改为 `buildCssShadowImage` 预烘焙 `ImageBitmap` + 每帧一次 `drawImage`；曲目换行 p50 101ms → 18ms（janky 100% → 1.05%），头部按钮移动 p50 69ms → 16ms；视觉 PSNR 46.57dB。
- **「更多」区块空数据**：同歌手没有其他专辑时按 `moreAlbums.isNotEmpty()` 整段不渲染（与重构前一致），收尾留白改回 60。
- **性能探索暂停（E15）**：已落地封面预解码 + 资料库换排 300ms + 专辑页 180ms（改动仍在工作区）；目标 janky ≤10% 物理不可达（电视每帧固定约 15ms）；180ms 时专辑页 legacy janky 5.07%（单次测量，复测 16.8%，波动待定）；A/B 系统字体 legacy 27–32%（更差）→ 苹方不是退化原因；预解码对帧数据无影响；拉伸改无图层后数字不变。建议后续按「legacy janky + 无重帧」验收，并继续查阶段③改造与帧节奏的关系。
- **发版状态（2026-12-22 深夜更新）**：ui52 已替换 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（`a55c1b6b…20f62bf6d`）；`dist/docs/` 与 `dist/fnmusictv-src.zip`（142 文件）已刷新；`dist/screenshots/device/` 仍 144 张；本轮修复已提交 git（`87fd1e0` / `d4fcecf`）。

---

### 45.7 环境陷阱（非 App 缺陷）：小米电视快应用透明悬浮窗

- **不是 App 未解决问题**：小米电视上的 `com.miui.hybrid.tv`（快应用服务框架）残留完全透明悬浮窗（`APPLICATION_OVERLAY`，520×200 @ (1370,30)）时，飞牛音乐全屏层在 SurfaceFlinger 只能走 `CLIENT`（GPU 合成），播放页被限制在约 52fps（521–524 帧 / 10s、jank 11.4–15.6%），首页 / 资料库顶栏动画同样受影响；停掉该窗口后恢复 `DEVICE`，播放页 602–603 帧 / 10s（60.2–60.3fps）、jank 0.17–0.33%。
- **处理**：`adb -s 192.168.6.182:5555 shell am force-stop com.miui.hybrid.tv`；force-stop 后 30+ 分钟未自动重启。
- **复发条件**：2026-12-25 17:33 一次快应用启动后窗口残留（不是开机自启）；再次「打开快应用」可能重新拉起残留，复发时重复 force-stop 即可；重启电视预计可清残留（未实际重启验证）。
- **不要永久禁用**：不要用 `pm disable-user` 禁用 `com.miui.hybrid.tv`（会禁用快应用功能）；只停掉残留窗口。详见 44.47。

### 45.8 当前待验证 / 提交与风险项（2026-12-29）

- **三组代码已本地提交（2026-12-29，未 push）**：vsync `9586709`（`ui/FramePacing.kt` 新文件、`ui/player/SmoothPosition.kt`、`ui/components/PlayingWaveform.kt`）、队列 `bd5963e`（`ui/player/PlayerQueueFlow.kt`；测试 `PlayerQueueFlowTest.kt`、`PlayerQueueReboundGuardTest.kt`、`PlayerQueueOverlapTest.kt` 新文件）、歌词 `9588a70`（`data/OnlineLyrics.kt`；测试 `LyricsSourcePriorityTest.kt`）。两个原未跟踪文件（`FramePacing.kt` / `PlayerQueueOverlapTest.kt`）已随对应 commit 入库。
- **非阻断后续项**（代码审查结论）：在线歌词只判断「在线是否出现任意假名 / 韩文」，混少量对应字的空耳仍可能漏判；酷狗候选全部超出 ±5s 时会回退 score 优先；`SmoothPosition` 小 seek（<700ms）不 reanchor；暂停后 seek 首帧风险（既有）。
- **真机未复验项**：44.52 的色相簇取色**无真机视觉复验记录**（44.50 / 44.51 的旧取色值只对旧方案有效）；44.54 的上翻无回弹只有代码 + 单测锚点 + 最终截图，无连续录屏逐帧记录；44.53 的播放中返回先收控制条 / 增益胶囊 3s 未见单独真机截图。
- **44.71 离线验收边界**：电视离线，**未安装、未真机**；只做全量单测（49 类 298 = 296 + 2）+ Robolectric 离屏截图 + 参考图逐像素比对；真机焦点 / 整页返回链路 / 真实封面 / 动画中间帧 / 播放连续性均未验证；**44.71 补充 `7ccb0b0`**：独立审查 `review.md` 无 blocker/major（m1/m2/m3/m7 修；m4/m5 记录）；新增 4 例；测试包同路径重构建（新 SHA）；仍未安装电视；已知差异见 44.71 节（参考上半部分版式、字体 fallback、时间 / 圆钮既有差异）。
- **44.72 离线验收边界**：电视离线，**未安装、未真机、无用户验收**；全量单测 50 类 309 = 307 + 2（`HomeScreenshotTest` 39/39、`FocusBottomShadowTest` 3/3）+ 8 张离屏截图 + 独立复核 8/8（P1 关闭）；真机焦点切换 / 中间帧未验证；边界：上方 / 两侧光晕 CSS 固有、专辑软尾进首行留白 ≤3/255、进度条尾 ≤2/255；测试包 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（24,559,443 bytes，`55bb52ef…3cd8`）未安装。
- **44.73 离线验收边界**：电视离线，**未安装、未真机、无用户验收**；全量单测 50 类 311 = 309 + 2（`FocusBottomShadowTest` 5/5、`HomeScreenshotTest` 39/39；测试补强 `09dfc0d` 后重跑）+ 8 张离屏截图（单测隔离运行）+ 独立复核 `review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；只去掉音频增益（收起 / 展开）阴影并删除 `focusBottomShadowTall`，其余 44.72 按钮阴影不变（像素：增益旧 α≈0.39 / 侧 0.09 / 顶 ≈0.05 → 新 0；译文等仍 α≈0.36 且像素不变；展开态只能比增益区，区外为歌词 + 波形动画帧）；真机焦点切换 / 中间帧未验证；`HomeScreenshotTest` 整类一起跑时队列页预览图可能截到过渡中间帧（既有截图时序问题，本轮代码未改）；测试包 `_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（24,559,443 bytes，`e9f754da…179d`）未安装。
- **既有观察**：44.55 中 IU 长曲名在 `PlayerTitleRow.kt` 右侧被裁断 / 无省略号（不属未提交改动，本轮未修）；SISTAR《바빠》本轮未真机复测（已有单测）。

---

## 46. 结论

- 主链路（首次启动 → 登录页 → 登录 → 首页 → 播放 → 播放页 → 返回；导航 → 资料库 / 设置 / 搜索；设置 → 账户 → 登录页）在真机上可用；
- 界面复刻轮后，8 个页面 + 菜单弹框的版式均按参考截图实测校准，主要元素误差 ≤ 3px；
- 播放页回声台对齐轮后，版式与参考截图逐项误差 ≤ 2px、背景取色逐点相同；焦点链、增益面板、队列封面流、返回分层、单屏路由均在真机按键下验证通过；
- 登录页回声台对齐后，版式与参考截图逐项误差 ≤ 1px，首次启动 / 设置入口 / 登录回首页 / token 恢复均在真机走通（阶段五）；
- 登录页改为飞牛官方版式后（阶段六），版式与参考逐项误差 ≤ 2px；「只填 IP 不写端口」登录成功（自动补 5666）、手填端口优先、保持登录默认勾选，均在真机走通；
- 「正在播放」空态页（阶段七）按参考图复刻后，占位板位置/尺寸 0 偏差、音符 ≤2px；无歌 → 空态页、有歌 → 全屏播放页两条入口均在真机按键下走通；顶栏搜索/设置图标墨迹 35 / 40 与参考一致，聚焦白胶囊宽度 ≤1px；
- 首页「专属推荐」卡背景图（阶段八①）换成素材位图后，离屏与真机均满幅铺图、文字排版不变，其余大卡行为不变；「喜爱歌曲」卡美术方块（阶段八②）换成五角星美术后，星形比例/位置/颜色与参考卡逐项一致，第三张卡不受影响；
- 首页第三卡（阶段九）改为随机专辑卡后，「更多<歌手>的作品 / 专辑 / 歌手」两行内容、410 方形封面 + 140 取色背板（渐变 + 16px 渐隐）与参考卡一致；随机性与「点按进歌手页」真机走通；
- 首页第四卡（阶段十）新增「<歌手>与类似艺人」后，三个圆形头像（⌀244/136/122）、位置、取色渐变与文字均按 mockup 实现，随机 3 位歌手与「点按进主歌手页」真机走通；「最新发行」顺延第五张；
- 首页横向行（阶段十一）改为「视口内不动、越界按最小位移一次露一张完整卡」后，大卡行 1→2→3→4 不整体滚动、4→5 一次露完整第 5 卡；下方三行同策略，向左回移正常；
- 顶栏（阶段十二）改为单一焦点滑块后，导航聚焦时只有**一处**白色滑块（宽度随文字 123 / 148 / 148 / 173 / 112 / 115）、换项为 240ms 平移且抓到中间帧；焦点离开导航栏时没有任何暗色胶囊，当前页只用白色文字 / 白色图标；顶部搜索 / 设置处的高亮压边问题消失；
- 资料库（阶段十五）按 ← 改回「该节那一项」后，艺人 / 歌曲 / 最近添加 / 专辑四节逐一验证：内容 ← 回所属左栏项、返回键按「内容 → 左栏 → 顶栏 → 首页」逐层退、卡片菜单打开时返回只关菜单；修复前「艺人 ← 落歌曲」「菜单打开后返回无反应」两个问题均消失；
- 播放页封面流（阶段三十二，E06）：列表里翻歌后「第一下回当前曲、第二下退出」、**OK 一次退出**、退场不提前露封面，真机按键走通（GA-01～GA-09）；**2026-12-30 / 44.62 已取消两段式**：队列页返回分层（控制栏可见 → 收起并回当前曲封面；控制栏隐藏 → 直接回播放页），见 44.62；
- 专辑页曲目行（阶段三十三）：按参考图校正字号/字体与胶囊几何，离屏实测序号/标题/时长/「…」位置与参考图一致；真机已静默安装 + AOT（**旧 p2 版式已于阶段四十三被 Xbox 版式取代**）。
- 顶栏字重（44.29，ui47）：加粗只跟随白色气泡，气泡移走 / 焦点进内容即恢复默认 500；当前页白字不再加粗；字重与中文补粗描边随滑块 240ms 同步过渡（真机截图 + 录屏抽帧 + 墨迹像素统计验证，单测 104 例）。
- 顶栏颜色 / 图标跟随（44.30，ui48）：气泡外（含当前页）一律默认暗灰，气泡内黑字 + 加粗 + 0.4px 描边，图标同样只跟气泡；焦点进内容、气泡淡出后全栏灰；真机截图验证「主页」当前页灰度 max 255 → 154（`#9A9A9C`）；单测 104 例。
- 短专辑「更多」区块遮挡（44.31，ui49）：无简介单曲初始页「更多{歌手}的作品」标题与卡片上沿不再被固定封面遮住（信息块补最小留白，标题顶 ≥ 封面底 + 45）；真机《半句再见》初始页与 ↓ 聚焦「更多」卡片验证通过；单测 104 例。
- 歌手页返回还原（44.32，ui50）：从最新发行 / 代表专辑 / 底部专辑横排进专辑，返回时纵向 / 两个横排位置与焦点均精确回到点开时（四组真机前后截图 sha256 一致，含经播放页逐级返回）；单测 104 例。**2026-12-28 后歌手页「最新发行」区块已移除，相关入口不再存在；代表专辑 / 底部专辑横排的返回还原机制仍保留（见 44.54）。**
- Apple Music TTML（44.33～44.34，ui51；44.35 修正计数）：内嵌 TTML 的 `<p>/<span>` 逐字、`x-bg`/`x-roman` 排除、`iTunesMetadata` `zh-Hans` 译文、对唱按 person agent 左右对齐均已真机验证（2 人 + 合唱 group 时 v1 左 / v2 右 / v3 通栏）；单测 122 例（120 通过 + 2 跳过）；MusicTag 保存会额外生成行级 `.lrc` 并覆盖标签，批量写标签前需处理。
- 播放页版式校准 + 超长歌名渐隐（44.36，ui52）：歌词右缘 1732（94dp）、歌名顶 765（7dp）、歌手顶 800 / 底距 129dp、波形→歌名 19px 均与 Apple 参考图对齐；超长歌名贴封面左缘单行、右缘 26px 渐隐裁掉（不换行 / 不省略号）；按用户选择不动字号，标题字宽仍窄约 8%；播放页 12s 723 帧 / 0.28% janky；见 qa-device 44.36。
- 新版播放页右下角控件（44.37，ui53）：三圆（翻译 / 收藏 / 音频增益）+ 歌词/队列胶囊 + 进度条时间 80px 边距；翻译开关默认开/持久化；增益弹层右对齐上浮；图标按 1080p 1:1 抗锯齿烘焙（用户确认清晰很多）；单测 123 例；详见 44.37。
- 播放页交互收口（44.38～44.39、44.42，ui54～ui59 / ui62）：控制条根 ↑→翻译、↓→歌词/队列胶囊；翻译开启 31% 白底 + 白图标 / 关闭 8% + 白图标 / 聚焦纯白 + 深色；收藏实心星；歌词关闭时左列只水平平移到 x=690（460ms ease-in-out）、重开回 x=80，119 帧单封面无重影；队列返回 / 选曲退出后焦点落回队列按钮；单测 127 例。
- 图标清晰度（44.40，ui60）：专辑 4 图标与曲目 ▶ 改 Canvas 矢量、删除 `album_*.png`；导航搜索 / 设置 43 / 46 1:1 alpha 蒙版；登录 logo 89×85；P2 首页美术未动；电视 4×/6× 复验通过。
- 入场与性能（44.41 / 44.43，ui61 / ui63）：进入播放页去掉淡入遮罩（录屏无 `#272727` 帧）；队列选曲歌词拉取 + 解析移到后台线程、背景取色复用 640 封面并延后，不再有 0.5s 级主线程阻塞。
- 打开专辑过渡页（44.44，ui64）：标称 1.6s（淡入 260ms → 展示 1.0s → 标题 500ms / 背景 350ms `FastOutSlowIn` 淡出），电视 0.5× 动画缩放实测约 1.456s；最终正式包 ui64（`83c0c3e6…15baa`），单测 127 例。
- **不能宣称完全完成**：播放出声、歌词字号设置、设置项多数仍是展示项；登录页的 FNID 未实现、安全码未在启用安全码的服务端验证；极快连按的丢键只在 adb 注入下出现；歌单 / 收藏 / 搜索结果滚动等仍需真机逐项复验；性能探索（janky 目标）已暂停；44.52 的色相簇取色尚无真机视觉复验记录；44.55 发现的 IU 长曲名在 `PlayerTitleRow.kt` 被裁断为既有问题、未修。
- 资料库艺人网格（阶段三十四）聚焦放大已真机按键验证（2026-12-19）；
- 资料库「全部歌曲」页（阶段三十六）按 p2 复刻：左栏新图标/颜色、封面 80/行高 96/白胶囊/黑字选中态、双排序圆钮与升降序切换均已真机验证（2026-12-19）。
- 资料库「艺人 / 专辑」页（阶段三十七）排序钮换新版：66px 圆钮 + 34px 新汉堡菜单，表头标题/计数与歌曲页同一套几何（标题顶 211、计数顶 247、圆钮 x=1773..1838 / y=209..274），真机像素核对与参考 ≤2px，焦点链与排序菜单正常（2026-12-19）。
- 资料库高亮唯一（阶段三十八）：焦点在顶栏时左栏不再显示当前节胶囊 / 亮字（回默认灰），只保留顶栏白色焦点气泡；焦点进左栏或右侧内容后恢复原规则；进入、↑ 回顶栏、返回分层、双击返回四条路径均真机验证；进入首帧不再闪胶囊（录屏逐帧核对，2026-12-19）。
- 应用图标（阶段三十九）：去掉自适应图标、改用自带圆角的高分辨率 mipmap；小米电视多任务里图标为 180×180 / 圆角约 43px，四角不再露黑边，聚焦描边贴合圆角（2026-12-19）。
- 资料库「艺人」页滚动模型（阶段四十，2026-12-19）：表头与网格一起上滚、内容在 y=132 裁切 + 36px 背景色渐隐；焦点行落视口中线 606；首排 313 / 行距 413；头像 1.15× 聚焦（名字不缩放、灰字 `#8E8E90`）；详情返回 sha256 一致；深滚左栏 → / OK 先回顶再聚焦首卡；gfxinfo 未退化（23.08% → 21.43% janky，50th 18ms 持平）。本阶段先落艺人页，专辑 / 歌曲页已在阶段四十一推广（见下）。
- 资料库「专辑」「歌曲」页滚动模型（阶段四十一，2026-12-19）：与艺人页同一套模型 + 顶部渐隐；专辑表头随网格上滚、表头内容顶 207 / 首排 313 / 行距 470（2 行卡高 430 + 40；1 行实测 448）、焦点行 606、封面聚焦 1.15×（文字不缩放、下移 24px，与艺人页统一）；歌曲表头随列表上滚、首行行顶 305 / 封面 313 / 行距 96、焦点行 606、白胶囊等 p2 几何不变；详情返回 sha256 一致；深滚左栏 → / OK 推广到全部 5 节；独立审查后的边界修复（S1/S2 防抢焦点、S3 排序钮 MENU、S5 锚点兜底）与独立真机复验发现的 R9/R12/R13 竞态修复已并入最终包（APK SHA-256 `d45867c6…9cd59e`）；最终包 gfxinfo 同量级无退化（专辑 22.35% → 20.42%、歌曲 14.81% → 16.53% janky，多次运行 ±3~5pt 波动）；单测 83 例：81 通过 + 2 跳过；当轮最近添加 / 播放列表版式未变，已由阶段四十二统一；审查遗留与设备侧未复现异常见 §45.5。
- 资料库「最近添加」「播放列表」页滚动模型（阶段四十二，2026-12-19 晚续）：两页接入同一套模型 + 顶部渐隐，资料库五节全部统一；最近添加标题 440..556 / 211..239、计数 439..531 / 248..268、首卡封面 289..656（1.15×）、第二排 761（行距 448）、向下一行焦点 582..949（行顶 606）、上一排 158..477、第 2 排详情返回 sha256 一致（`96a40e0f…`）、深滚 ← → 回顶聚焦首卡；播放列表标题 440..557 / 211..239、计数 440..563 / 248..268、首卡 289..656（1.15×）、↑ 回顶栏，仅 1 个歌单、多行未测（用户确认无需测）；上下文菜单关闭回到顶部并聚焦首卡（修复深滚时焦点悬空）；专辑页回归几何与上一轮一致；`gfxinfo` 132 帧 / 28.79% janky / p50 23 / p90 34 / p95 42 → 126 帧 / 21.43% / 18 / 27 / 30；APK SHA-256 `87289fa0…a059e1`（20,495,427 bytes）；单测 83 例 = 81 通过 + 2 跳过；证据截图新增 4 张，共 144 张。
- **1:1 复刻 Xbox 版 Apple Music（阶段四十三，2026-12-20）**：播放页（纯色取色背景 `#706255`、封面 540×540 @ (80,212)、歌名 30 + 均衡器、歌手底色 + 113、歌词 74 / 行距 92、译文 30 / 行高 60、未唱·下一行·译文统一 28% 白、取消距离变暗与 0.98 缩放、1.6px 同色描边加粗、封面底 28px / 右 18px 阴影、未唱行整层 28% 透明）；专辑详情页（单一 LazyColumn + 叠放封面 735×735 @ (80,80)、动态表头 423/532、两段式滚动与终态 204/329/469/560、白胶囊 862..1872×92 黑字 + ▶ + 42px 阴影、底部「更多{歌手}的作品」、暖褐背景、`PlayerReturn` 还原）；打开专辑过渡页（实心取色底 + 居中 72sp 专辑名，0.7s 时间轴、5s 兜底）；全 App 统一内嵌 PingFang Medium；英文 1.06 拉伸；均已真机逐项核对（XB-01～XB-13）。最终包 `d2f0bf2c…e2717d`（20,560,963 bytes）在 `_work/apk/`，**未替换 `dist/`、未提交 git、`dist/docs/` 未刷新**。
- **性能探索（阶段四十三，2026-12-20）暂停**：预解码 + 资料库 300ms / 专辑 180ms 过渡已落地但目标未达成——电视每帧固定开销约 15ms（App 自身 5–6ms），顶栏胶囊对照 janky 32.9% / legacy 0% → janky ≤10% 物理不可达；A/B 系统字体 legacy 27–32%（更差，苹方不是退化原因）；建议后续按「legacy janky + 无重帧」验收并继续查阶段③与帧节奏的关系。详见 §45.6。
- 歌单 / 队列 / 首页退出收口（44.45～44.46，ui75～ui80）：内置「喜爱歌曲」默认歌单 + 星图封面；歌单详情按专辑页对齐；队列聚焦封面 1.09×，槽宽按最终焦点态定值修复切换回弹，左切用 `reanchorBeforeFocusChange` 消除首帧 24px 反向回弹；首页二次返回确认退出；0.1.2 / versionCode 3 / ui80 已发 GitHub Release；单测 169 例 = 167 通过 + 2 跳过；用户后续复测反馈「我测试没什么问题了」（2026-12-26）。
- 播放页 60fps（44.47，2026-12-26）：根因是小米电视 `com.miui.hybrid.tv` 残留透明悬浮窗使全屏层走 `CLIENT`（约 52fps），不是 App 帧循环；force-stop 后恢复 `DEVICE`，播放页 602–603 帧 / 10s（60.2–60.3fps）、jank 0.17–0.33%，`SurfaceFlinger --latency` 中位 16.67ms / p90 16.92ms / max 17.27ms，首页 / 资料库顶栏动画同步恢复。vsync 测试包（`ui/FramePacing.kt` + `SmoothPosition` + `PlayingWaveform`，源码未提交）与官方 0.1.2（`delay(16)`）都能到 60fps，vsync 不是达到 60fps 的必要条件；未改歌词辉光 / 模糊 / 逐字 / 翻译，逐字 + 译文长句《今天你要嫁给我》603 帧 / 60.3fps / jank 0.17%。单测 169 例 = 167 通过 + 2 跳过 + 0 失败；测试包 `_work/apk/fnmusictv-0.1.2-vsync-test-2026-12-26.apk`（SHA-256 `53d9946829211e27fe4081c75b266dc7140dfc76f3bae591d8358d826372670c`）。
- **用户确认（2026-12-26）**：用户复测后反馈「我测试没什么问题了」；电视最终停在播放页播放中、歌词开、控制条隐藏，`com.miui.hybrid.tv` 保持停止。
- 在线歌词脚本校验（44.49，ui82 测试包）：服务端有韩文而在线无韩文、或服务端有假名而在线无假名时保留服务端，防中文空耳覆盖；酷狗歌词候选先筛目标时长 ±5s、再按 score 降序 / 时长差升序；`LyricsSourcePriorityTest` 9 例 + 全量 174 例 = 172 通过 + 2 跳过；Vaundy《踊り子》真机显示日文原文 + 中文译文、无空耳；测试包 `_work/apk/fnmusictv-0.1.2-lyric-jp-fix-2026-12-26.apk`（`d3db90ac…e4a3e`）；未提交、未发版。
- 打开专辑过渡页背景压暗（44.50，2026-12-26 过渡页背景压暗测试包；旧实现）：过渡页改用与专辑详情页相同的暗暖褐底（`ArtworkTone.backdropColor`；S 0.16–0.30 / V 0.28–0.36，兜底 `#574A3E`），白 / 亮封面不再白底白字或整屏发亮；真机白封面《迷 (Remastered 2019)》过渡页 `#5C524D` / 详情页 `#5B514C`，亮粉封面《讨好自己》`#5C4047` / `#5B3F46`；`AlbumBackdropColorTest` 3 例 + 全量 177 例 = 175 通过 + 2 跳过（当时口径）；测试包 `_work/apk/fnmusictv-0.1.2-album-splash-tone-2026-12-26.apk`（`0c99902c…662d3`）。**该轮取色实现已被 44.52 的 `a3f87f3` 色相簇方案取代；代码已本地提交，不再是「源码未提交」；正式包仍 0.1.2 / ui80、未发新版。**
- 过渡页与详情页同色（44.51，2026-12-26 过渡页同色测试包；旧实现）：两处统一用 1000px / 740 封面、`ArtworkTone.albumBackdropColor` 与 `albumBackdropBrush`（顶部原色、底部暗 10%），过渡页 `tint` 直接存最终底色；摘要与详情封面 id 不一致时用详情封面重算；单测 177 例 = 175 通过 + 2 跳过（当时口径）；测试包 `_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk`（`aa773e6f…4a158`）。**该轮取色实现已被 44.52 的 `a3f87f3` 色相簇方案取代；代码已本地提交，不再是「源码未提交」；正式包仍 0.1.2 / ui80、未发新版；当时真机视觉复验待做。**
- 队列封面流几何（44.48，ui81 测试包）：固定槽 540 / 间距 16 / 全局焦点进度（spring 0.75/700）；平移 = 24×clamp(i−f,−1,1)、缩放 = 1+0.09×clamp(1−|i−f|,0,1)，相邻间隙恒 ≈15.7px；删除 reanchor 与等待取消；`snapScroll` 同帧归位；方向键预取前方封面。新增 `PlayerQueueOverlapTest` 像素回归（旧实现合并段 1121px 失败）、按键 `PlayerQueueReboundGuardTest` 6 例；全量 170 例 = 168 通过 + 2 跳过；真机慢速 585 帧 / janky 1（0.17%），快速连按 163 帧 / janky 6（3.68%）；未提交、未发版，测试包 `_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk`（`121b0f4d…dcde4`）。
- 专辑过渡页 / 详情页取色改色相簇（44.52，`a3f87f3`，2026-12-28）：32×32 采样、15° 色相 × 3 明度档聚类、去白 / 黑 / 灰；按「面积 × 饱和度^1.5 × 明度^0.25 × 色相偏好」选色；保留色相压暗（与暖褐混 10%、S / V 各 ×1.2）；灰阶 / 强彩不足兜底 `#5C5853`；过渡页与详情页共用同一取色结果与 1000px / 740 源、同一纵向渐变。`AlbumBackdropColorTest` 9 例；当前全量 190 例 = 188 通过 + 2 跳过。**真机视觉复验未找到记录**；取代 44.50 / 44.51 的旧取色；代码已本地提交、未 push，正式包仍 0.1.2 / ui80。
- 播放页暂停时控制条常显（44.53，`b0fb185` / `b6bbbe5`，2026-12-28）：暂停时控制条常显，恢复播放后 5s 自动收起，增益胶囊仍 3s；暂停按返回直接关闭播放页，播放中返回先收起控制条；`PlayerPauseChromeTest` 2 例；真机 `_work/apk/verify-pause/`（暂停 10s 控制条仍在、恢复 8s 后已收起、暂停返回回首页）。已本地提交、未 push。
- 歌手页默认版式重做（44.54，`68a7d4f`～`cdf2854`，2026-12-28）：14 首 2 行横向歌曲排行、68px 圆钮、固定整屏写真 + 静态渐变压暗；焦点进入代表专辑及以下 220ms 交叉淡入预模糊（320px、两遍盒式模糊半径 8、RGB ×0.30）+ 压暗，回顶恢复清晰（背景过渡于 2026-12-29 44.56 改为焦点区间触发 + 600ms，本机约 300ms）；横向焦点滚动保持左右边距（80）；上翻代表专辑直接到最终锚点、无回弹；陶喆固定《黑色柳丁》《I'm O.K.》；`ArtistPageLayoutTest` 5 例；真机 `_work/apk/verify-artist/`、`_work/apk/verify-artist-bug/`；`f1d1484` 渐变跟随已被 `cdf2854` 取代；歌手页「最新发行」已移除。已本地提交、未 push。
- vsync / 队列 / 歌词真机复测（44.55，2026-12-29，当时未提交）：测试包 `fnmusictv-0.1.2-artist-blur-2026-12-28.apk`（`2ebe976f…a8159a4`，AOT speed，媒体音量 0）；队列 PASS（慢速 59.9fps / jank 2/461 帧、快速 60.2 / 59.8fps、逐帧无重叠、两段式返回、队列选 IU 曲）；歌词 PASS（Vaundy 日文 + 中文译文、IU 韩文原文；SISTAR《바빠》本轮未复测）；vsync PASS（预热 10s 604 帧 / 60.1fps、jank 0；SurfaceFlinger 中位 16.648ms）；无 FATAL / ANR / Skipped frames；证据 `_work/apk/verify-uncommitted-2026-12-29/REPORT.md` + `queue-flow.mp4` / `player-playback-10s.mp4`。**三组代码已于 2026-12-29 补提交（`9586709` / `bd5963e` / `9588a70`）、正式包仍 0.1.2 / ui80**；既有观察：IU 长曲名在 `PlayerTitleRow.kt` 右侧被裁断 / 无省略号（不属本轮改动、未修）。
- 歌手页按参考 1→9 收口（44.57，`de5169b`，2026-12-29 晚）：圆钮聚焦反白 / 星形 / 1.088×、气泡 6% + 14% 描边 / 圆角 20、代表专辑未聚焦 13% 面板 + 32/30/28·38 字号、专辑横排 1.15× + 文字下移 24 + 灰标题、右卡余量 60、第二行焦点滚 64、1→9 焦点链、标题行 112 / 分区标题 51 修复真机竖向 16px、专辑卡聚焦锚 y=320；单测 **190 例 = 188 通过 + 2 跳过**；测试包 `fnmusictv-0.1.2-artist-gaps-2026-12-29.apk`（`7779b922…4ef71e`）；演示视频 `artist-page-1to9-demo-2026-12-29-30fps.mp4`（21s，1080p30）。已含 `David Tao` → `陶喆同名专辑` 显示映射（`bb4ded2`）。已知未改：代表专辑卡尺寸/间距、顶部右侧圆钮 7px、未聚焦圆 66、音乐视频行。
- 代表专辑聚焦放大（44.58，`426f43d`，2026-12-29 晚）：基础卡 **1160×580** → 聚焦绕中心 **1.043× → 1210×605**（220ms 绘制缩放）；行边距 80、间距 40，80 边距进滚动内容（左卡 55..1265 / 右卡 655..1865）；横向显式滚动（左 0 / 右 600），9 号页代表行右对齐（44.58 旧口径；44.60 已改为默认路径左对齐、6→↓ 保持右对齐）；行2 锚 26、标题 196..224、卡顶 250/1072、专辑行锚 320；卡内文字 450/493/531,568,606；专辑行标题/年份居中、labelShift 26、封面上间距 5；5/6/8 专辑区下移 18px。单测 **190 例 = 188 通过 + 2 跳过**；`measure.py` 硬门禁 109/109 + 参考项 20/20；缩放录屏 `zoom-transition.mp4`（9.69s）显示左卡 1164→1178→1196→1210；演示视频 `artist-featured-demo-2026-12-29-30fps.mp4`（13.97s，1080p30）；测试包 `fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk`（`2a40c827…0d7c`）。仍未改：顶部右侧圆钮 7px、未聚焦圆 66、音乐视频行、NAS `David Tao` 标签。
- 代表专辑返回路径修复（44.59，`f4c75a1`，2026-12-29 晚）：旧包从底部按 ↑ 为 9→8→7→8→7→8…（代表专辑左卡 ↔ 第二行第一首循环）；修法：左卡 ↑→第一行第一首、右卡 ↑→第二行第一首不变（6→7 / 7→8 / 8→9 保持）；底部 ↑ 路径 9→8→第一行第一首→播放。全量单测 190=188+2 跳过；新包 `fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（`6af9c834…633e`，44.59 测试包，已被 44.60 shift-fix 包取代）；录屏 `artist-page-down-up-2026-12-29-30fps.mp4`（14.63s）；报告 `verify/REPORT-up-path.md`。
- 代表专辑默认路径左移修复（44.60，`9ee4158`，2026-12-29 晚）：默认顶部连续 ↓×4 到专辑行第一张时代表专辑第一张不再左移；根因是 `focusAlbumCard()` 无条件 `revealFeaturedCard(topAlbums.lastIndex)`（44.58 为对齐参考图 9 加入）；用户确认参考图 9 有误、09 应左对齐，采用 Option A 删除该调用：默认 ↓×4 与 1→9 的 8→9 均左对齐（左卡 80..1240、右卡可见 1280..1920）、6→↓ 保持右对齐（−520..640 / 680..1840）；04 左 / 07 右、44.59 返回路径、专辑详情返回不变。`measure.py` 09 默认期望 left，并新增 `--expect-09-align right` 供参考图 / 旧帧自洽验证；新 `measure.txt` 109/109 + 20/20，参考 right 与旧帧 right 复测各 109/109 + 20/20；全量单测 **190=188+2**；新包 `fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（`e0842eba…f893`）；新录屏 `artist-page-down-up-fix-2026-12-29-30fps.mp4`（12.80s）；交接 `.dsh-handoff/handoff-session-artist-featured-shift-fix-2026-12-29.md`。未改：顶部右侧圆钮 7px、未聚焦圆 66、音乐视频行、NAS `David Tao` 标签。
- 播放页暂停态整改（44.61，`3e1de65`，2026-12-30）：用户对比参考图确认 5 项；时间补零（`00:52` / `-02:44`）；暂停图标 28×28、距已播放时间 16px、仅暂停显示、纯显示（白色 tint + 0.92 alpha、不可聚焦 / 点击、`testTag("playerPausedBadge")`）；拇指 3×16；已播放条左圆右直贴拇指；`TIME_ALPHA` 0.72→0.92（已播放 / 剩余 / 图标统一，用户选 A）。`PlayerMathTest` 9、`PlayerPauseChromeTest` 4（新增 `pausedBadgeShowsOnlyWhilePaused` / `timeLabelsAreZeroPadded`）；全量单测 **192 例 = 190 通过 + 2 跳过**（0 失败 / 0 错误）；真机 0:52 实测：拇指宽 3 / 高 16（y=896..911）、已播放条右端逐行 gap=0、图标 x=559..585 / y=922..949（27×28 抗锯齿 bbox）、距时间右缘 17px（布局 16px）、时间中心 x=507.0、峰值 241.1 / 剩余 241.1 / 图标 240.1，脚本暂停 11/11 + 播放 8/8；新包 `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（`2053264a…a6174`，24,493,515 bytes）；证据 `_work/player-paused-icon-2026-12-30/verify/`；交接 `.dsh-handoff/handoff-session-player-paused-badge-2026-12-30.md`。已知边界：接近结尾（约 03:35）时间与图标夹到轨道右端、与剩余时间重叠，属既有夹取行为，未修。
- 44.61 补充 · 暂停图标预烘焙（`180e718`，2026-12-30）：用户看对比图指出新包暂停图标发糊；`player_pause_badge.png` 由 352×352 源图直拷 / 运行时缩放改为 **28×28 预烘焙 alpha 蒙版**（RGB 纯白 + alpha、889 bytes；源 alpha `MaxFilter(5)` 外扩 2px 补偿线宽后 LANCZOS 降采样；1:1 绘制，运行时仅 `ColorFilter.tint` + `.alpha(0.92)`）；真机 10:18–10:26 复测 `44-paused-0052-bake2.png` 图标 bbox 28×28（x=559..586 / y=922..949）、中心 (573.0, 936.0)、距时间右缘 17px（布局 16px）、峰值 240.1；拇指 x=506..508（宽 3）/ y=896..911（高 16）；已播放条右端 x=505 逐行 gap=0；时间中心 x=507.0（+0.04px）；脚本暂停 11/11；`43-paused-early-bake2.png` 28×28 / 11/11；覆盖率参考 ≈293 / 本轮 ≈278 / 直 LANCZOS ≈238 / 旧运行时 ≈252；对比图 `compare-icon-bake-8x.png`、`compare-control-bar-bake.png`；资源变更后重跑全量单测 **192 例 = 190 通过 + 2 跳过**（0 失败 / 0 错误）；新包 `_work/apk/fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（`6928f509…7507`，24,485,323 bytes，含 `3e1de65` + `180e718`）；上一测试包 `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（`2053264a…a6174`）已被取代；证据 `_work/player-paused-icon-2026-12-30/verify/`。
- 播放页 / 队列页播放模式整改 + 队列页底部控制栏（44.62，`ffcb595`，2026-12-30）：三模式互斥（`PlayMode { ListLoop, SingleLoop, Shuffle }`，默认列表循环、每次冷启动重置、不持久化）；播放页 6 圆钮（翻译 / 随机 / 列表循环 / 单曲循环 / 收藏 / 增益，x=1300/1394/1488/1582/1676/1770、y=797..867）；队列页同一套控制栏（翻译渐隐、5 圆钮 @1394..1770、队列 tab 当前页泡泡、歌词灰且不可聚焦、进度条不可聚焦），播放中 5s 自动收起（焦点回当前曲封面）、暂停常显；队列页焦点链（进入队列按钮；↑→随机；圆钮↓→队列；队列↑→上次离开的圆钮；再↑撞墙）；返回分层（控制栏可见→收起；隐藏→直接回播放页，取消两段式）；封面层 ←/→ 只移焦点、OK 确认、↓ 唤出控制栏（焦点随机）、↑ 无动作；随机 = 当前曲固定第 1 位 + 其余打乱（`moveMediaItems` 原地重排、不中断），切回恢复 `originalQueue` 原顺序；专辑页随机按钮统一；不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ / "…"。`PlayModeQueueTest` 20 + `PlayerModesUiTest` 9 + `HomeScreenshotTest` 24；全量单测 **226 = 224 + 2 跳过**；新包 `_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`（`939daf19…acab`，24,489,587 bytes，已装电视 + AOT speed、设备内 base.apk SHA 一致）；真机证据 `_work/player-play-modes-2026-12-30/verify/`（`device-verify-2026-12-30.md`、`focus-measurements.txt`、47.93s 演示录屏）；已知边界：随机末首停止 / 单曲循环播完重播仅由 `repeatMode` 断言（未等整首播完复测）、队列页暂停按返回仍收起控制栏、专辑页随机当前曲从 00:00 重播、Robolectric 焦点限制、队列标签与圆钮行遮挡不处理；见 qa-device 44.62 / design-spec v33。
- 播放页 / 队列页收藏右上角提示（44.63，`1647e7b`，2026-12-30）：只作用于播放页 / 队列页底部控制栏的收藏圆钮，底部圆钮（焦点白底 / 星标切换 / 焦点链）不动；成功 / 取消 / 失败（星标回滚）分别显示「已收藏」/「已取消收藏」/「收藏失败」（取消失败也写「收藏失败」）；1700ms = 淡入 200 + 停留 1200 + 淡出 300（`FavoriteToastTiming`）；显示期间再触发旧提示 120ms 加速淡出后再淡入新提示；显示期间切歌 / 打开队列 / 队列返回立即 300ms 淡出，离开播放页随 `PlayerScreen` 卸载；卡右缘 1840 / 顶 58 / 高 110 / 圆角 28，宽 450 / 496 / 289，标题 25sp Bold / 副标题 23sp Normal / 行高 30，α0.37 卡底 / α1 标题 / α0.50 副标题 / α0.90 图标，72×72 预烘焙图标，自绘 `BlurMaskFilter` 投影；其他收藏入口仍走原底部 toast。`FavoriteToastUiTest` 6 + `FavoriteToastTimingTest` 2 + `FavoriteToastViewModelTest` 3 + `HomeScreenshotTest` 28；全量单测 **241 = 239 + 2 跳过**（45 类）；当时新包（现为上一测试包） `_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（`416388ee…e3f9`，24,510,179 bytes，已装电视 + AOT speed、设备内 base.apk SHA 一致；电视收尾：主页默认顶部、`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、关屏 Asleep；原曲恢复已收藏）；真机证据 `_work/player-favorite-toast-2026-12-30/verify/`（`device-verify-2026-12-30.md` 11 项矩阵、`measure_favorite_toast.py` 17/17、关键截图 / 8.37s（暂停态）+ 15.93s（播放态）录屏）；已知边界：1.7s 仅常量 + 单测锁定（真机 0.5s / 2.2s 静帧）、阴影尾部略浅、MiSans 1px 级字形差异、离开播放页随页面卸载、队列页暂停第一次返回只收起控制栏、失败注入代理 `127.0.0.1:9`（已恢复 `:0`）、失败提示无参考（宽 289）、其他收藏入口未改、离线 4 预览需逐个单跑；见 qa-device 44.63 / design-spec v34。
- 44.63 补充 · 收藏提示时长 2 秒（`0c25267`，2026-12-30 晚）：用户要求 44.63 收藏提示总时长 1.7s → 2s；`FavoriteToastTiming` `TOTAL_MS` 1700→**2000**、`HOLD_MS` 1200→**1500**（淡入 200 + 淡出 300、替换 120ms 及文案 / 几何 / 图标 / 阴影 / 焦点 / 底部收藏圆钮 / 切歌·进出队列·离开收起逻辑均不变）；`FavoriteToastTimingTest` 断言 2000 / 1500；全量单测仍 **241 = 239 + 2 跳过**（45 类）；2s 包 `_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（`91dae9b7…adab`，24,510,179 bytes，release / 0.1.2 / vc3，已装电视 + AOT speed、设备内 base.apk SHA 一致）；2 秒版播放态录屏 `player-favorite-toast-demo-playing-2s-2026-12-30-30fps.mp4`（15.90s / 30fps；原始 15.91s / 445 帧）+ 提示区放大 + 联系表；`measure_toast_duration.py` 同口径旧 1.7s 三段 1.400 / 1.410 / 1.395s、新 2.0s 1.699 / 1.750 / 1.678s（+约 0.29–0.34s，与 +300ms 一致；阈值 / 采样 / 丢帧限制，精确值以常量 + 单测为准）；电视收尾 `wrap-up-2s.txt`（`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Asleep`；原曲仍已收藏）；**用户 21:52 左右表示将自测**（此后未再上机测试，未写用户已验证通过）；证据 `_work/player-favorite-toast-2026-12-30/verify/`（`device-verify-2s-2026-12-30.md`、`measure-duration-results.txt`、`wrap-up-2s.txt`、`shots/62-home-wrap-after-2s.png`）；见 qa-device 44.63 补充 / design-spec v34 补充。**后续 `bb7a66d` 改为 3 秒（`TOTAL_MS` 3000 = 200 + 2500 + 300、`HOLD_MS` 2500；仅代码 + 包，未做 agent 真机验证，3 秒时长未单独验证）；2 秒记录保留为历史；见 44.64 与最新测试包**。
- 队列页默认焦点回到当前曲封面卡片（44.64，`001b5d2`，2026-12-30 晚）：用户新口径——进入队列页后默认焦点在当前播放曲的封面卡片（控制栏仍显示），不再落队列按钮；封面卡片 ←/→ 只移焦点不切歌、OK 确认；封面卡片 ↓：控制栏可见 → 随机播放圆钮，控制栏隐藏 → 唤出控制栏并落随机；翻译仍渐隐；队列按钮仍经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮；暂停唤醒焦点回封面卡片（旧为队列按钮）；返回分层 / 5s 自动收起 / 暂停常显 / 队列 tab 当前页 / 歌词 tab 与进度条不可聚焦不变。健壮性：预览 / 直接以队列页打开的初始焦点重试改用 `.getOrDefault(false)`、空队列不重试；进入队列页封面焦点短重试（6×40ms）；`PlayerCoverFlow` 用 `rememberUpdatedState(requestFocusOnBrowse)` 防止滚动完成把焦点从控制栏抢回封面行；5s 自动收起用最新 `queueIndex/queueSize`；`downFocus` 仅在 `coverFlowVisible` 时指向 `shuffleFocus`。代码 `001b5d2`（3 文件 +63/−18）；`PlayerModesUiTest` 9→10（新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`；`queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补初始焦点断言）；全量单测 **242 = 240 通过 + 2 跳过**（45 类，0 失败 / 0 错误）。**最终测试包** `_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（`8a1f13b1…35b9`，24,510,179 bytes，release / 0.1.2 / vc3；含 `001b5d2` + `bb7a66d` 3 秒 + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 base.apk SHA 一致、启动停在首页）；**用户已自测通过 44.64 新焦点行为（2026-12-30 晚，用户口述验收通过；无 agent 截图 / 测量）；agent 只做到安装 + AOT + 启动停在首页；3 秒时长未单独验证；音量 / 代理 / 关屏未由 agent 收尾确认**；证据 `_work/queue-cover-focus-2026-12-30/verify/`（`pre-install.txt`、`00-before.png`、`01-launch.png` 中间包、`10-final-installed-home.png` 最终包首页）；见 qa-device 44.64 / design-spec v35 / 交接 `handoff-session-queue-cover-focus-2026-12-30.md`；**该包已被 44.65 的 queue-arrow-hide 包与 44.66 / 补充包取代（见下条）；44.64 用户口述验收通过保留**。
- 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（44.65，`dc710c1`，2026-12-30 晚）：用户 44.64 验收通过后追加——控制栏可见时在封面卡片按 ←/→ 浏览相邻封面（不切歌）**直接收起底部控制栏**，焦点仍在封面卡片、浏览位置保留（不回当前曲）；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响；OK 确认切歌不变。代码 `dc710c1`（2 文件 +11/−1：`PlayerScreen.kt` `onMove` 中 `controlsVisible=false; revealToShuffle=false`；`PlayerModesUiTest.kt` 扩展 `enterQueuePageFocusesCurrentCoverWithControlsVisible` 断言）；`PlayerModesUiTest` 仍 10 例（10/10）；全量单测 **242 = 240 通过 + 2 跳过**（45 类，0 失败 / 0 错误）。**最终测试包** `_work/apk/fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`（`789f19f5…c3e`，24,510,179 bytes，release / 0.1.2 / vc3；含 `dc710c1` + `001b5d2` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 base.apk SHA 一致、冷启动停在首页）；**未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题；agent 未做真机按键验证）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；已知边界：暂停时控制栏不自动收起但 ←/→ / 返回仍可手动收起、←/→ 收起后不会自动再出现（需 ↓ 唤回）、队列首 / 末卡片越界 ←/→ 同样收起、`onMove` 未加 `coverFlowVisible` 防护（退出动画窗口 / 增益胶囊展开等极端路径未真机验证）；证据 `_work/queue-arrow-hide-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`assemble-release.log`、`pre-install.txt`、`install.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；见 qa-device 44.65 / design-spec v36 / 交接 `handoff-session-queue-arrow-hide-2026-12-30.md`；**该包已被 44.66 首包（`fa17a0e`）与 44.66 补充包（`ac224fe`，`queue-nav-fix`）取代**。
- 队列页圆钮 ↑ 回上次浏览卡片 / 封面卡片返回直退 / 退出隐藏控制栏（44.66，`fa17a0e`，2026-12-30 晚）：用户追加并逐条确认——圆钮行 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）↑ → 回上次浏览的封面卡片（`browseIndex` 对应卡、控制栏保持显示；增益展开时 ↑ 仍调档位）；焦点在封面卡片（控制栏可见或隐藏）按返回 → 直接退出队列页回播放页（封面飞回、控制栏同步淡出、播放页控制栏隐藏 + 焦点根节点）；焦点在控制栏（圆钮 / 队列按钮）按返回 → 先收起控制栏、焦点回上次浏览卡片（不重置到当前曲），再按返回才退出；5s 自动收起保留最后浏览位置；封面卡片 OK 退出控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 焦点队列按钮。代码 `fa17a0e`（4 文件 +147/−59：`PlayerScreen.kt` / `PlayerChrome.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`）；`PlayerModesUiTest` 10→13（拆 1 + 新增 3 + 改 OK 退出断言）；全量单测 **245 = 243 通过 + 2 跳过**（45 类，0 失败 / 0 错误）。**44.66 首包（已被 44.66 补充 `queue-nav-fix` 包取代）** `_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（`05d637a6…f9323`，24,510,179 bytes，release / 0.1.2 / vc3；含 `fa17a0e` + 44.65 / 44.64 等既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 base.apk SHA 一致、冷启动停在首页）；**用户实测后反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没立刻隐藏」（首包未通过验收）；已由 44.66 补充 `ac224fe` 修复（见下条）；修复后用户已确认无问题（2026-12-30 晚，口述验收通过）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未由 agent 收尾确认；已知边界：暂停态退出队列页同样隐藏控制栏、Robolectric 下 clickable 圆钮 / 队列按钮不能持焦（圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证）、模式切换重排队列仍回当前曲、队列按钮 ↑ 仍回上次圆钮；证据 `_work/queue-nav-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`assemble-release.log`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；见 qa-device 44.66 / design-spec v37 / 交接 `handoff-session-queue-nav-2026-12-30.md`。
- 44.66 补充 · 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`，2026-12-30 晚）：用户实测 44.66 首包反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」；根因是 OK 切歌 `seekTo` 新曲重新缓冲，ExoPlayer 先报 `isPlaying=false` 后恢复 `true`，旧实现触发「暂停常显」把刚隐藏的播放页控制栏重新拉出。修复：`PlayerScreen.kt` 新增 `QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L` 与 `suppressPauseReveal`，`confirmSelection` 置抑制、`LaunchedEffect(state.isPlaying)` 窗口内不展开控制栏（`isPlaying` 回 true 立即清抑制）、`LaunchedEffect(suppressPauseReveal)` 2s 定时兜底；之后真正暂停仍常显。代码 `ac224fe`（2 文件 +64/−2：`PlayerScreen.kt` +25/−1 / `PlayerModesUiTest.kt` +39/−1；父提交 `fa17a0e`）；`PlayerModesUiTest` 13→14（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause` + `afterSelect` 钩子）；全量单测 **246 = 244 通过 + 2 跳过**（45 类，0 失败 / 0 错误）。**最终测试包** `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（`5360cfe7…0f55`，24,510,179 bytes，release / 0.1.2 / vc3；含 `ac224fe` + `fa17a0e` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 base.apk SHA 一致、冷启动停在首页）；**修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未收尾确认；**已知边界**：真正暂停恰发生在切歌后 2s 内且随后一直 `false` 时，控制栏不会自动补显示（需任意键唤出）；窗口后真正暂停仍常显；仅 `confirmSelection` 路径置抑制；44.66 首包 `queue-nav`（`05d637a6…f9323`）已被本包取代；证据 `_work/queue-nav-fix-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test-counts.txt`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；见 qa-device 44.66 补充 / design-spec v37 / 交接 `handoff-session-queue-nav-2026-12-30.md`。
- 从别页进入播放页默认隐藏底部控制栏（44.67，`31f0ab2`，2026-12-30 晚）：用户追加并逐条确认——从首页「为你精选」/ 喜爱歌曲 / 专辑页「播放」/ 顶栏「正在播放」等**所有进入方式**默认隐藏底部控制栏；进入时已暂停也隐藏；第一下按键沿用隐身态规则只唤出并消费（不切歌 / 不暂停 / 不快进快退）；只影响进入那一下（队列按钮 OK 返回仍显示控制栏 + 焦点队列按钮）；44.53 暂停常显保留但改为**播放过之后**再暂停才触发（进入瞬间的暂停不自动展开）。代码 `31f0ab2`（3 文件 +92/−10：`AppRoot.kt` +2 传 `chromeInitiallyVisible=false`；`PlayerScreen.kt` +14/−5 新增 `pauseRevealArmed`（初值取进入时 `isPlaying`），`LaunchedEffect(state.isPlaying)` 仅在 `!suppressPauseReveal && pauseRevealArmed` 时展开；保留 `suppressPauseReveal`；`PlayerPauseChromeTest.kt` +76/−5 改写 1 + 新增 2；父提交 `1f17145`）；`PlayerPauseChromeTest` 4→6；全量单测 **248 = 246 通过 + 2 跳过**（45 类，0 失败 / 0 错误；`PlayerModesUiTest` 14/14、`PlayerPauseChromeTest` 6/6）。**最终测试包** `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（`82b08530…ba5d4`，24,510,179 bytes，release / 0.1.2 / vc3；含 `31f0ab2` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 base.apk SHA 一致、冷启动停在首页）；**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；音量 / 代理 / 关屏未收尾确认；**已知边界**：从顶栏「正在播放」进入时若瞬时缓冲 / 切歌造成 `isPlaying` true→false 仍可能拉出控制栏（弱网待观察）；进入时暂停 → 首键唤出后不再 5s 收起（需返回关闭）；PreviewActivity / 离线预览不变；上一包 `queue-nav-fix`（`5360cfe7…0f55`）已被本包取代；证据 `_work/player-entry-hidden-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test-counts.txt`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；见 qa-device 44.67 / design-spec v38 / 交接 `handoff-session-player-entry-hidden-2026-12-30.md`。
- 播放页左下角「简介」按钮与信息卡（44.71，`f93a396` + 补充 `7ccb0b0`，2026-12-31）：仅播放页（队列页隐藏，用户确认）；简介 118×66@(80,960) 白 8% 底、聚焦同同栏控件；信息卡 1760×247@(80,768) 圆角 16 底 `#2C2222`、缩略图 204@(101,787)、歌名 30sp Bold `#D7D3D4` / 歌手 26sp / 时长 26sp `#A19696`（`4 分钟 48 秒钟`）、按钮 368×66↔376×74（聚焦底 `#CFCDCC`、禁用灰）；初始焦点专辑（不可用回退艺人）、↑↓ 不循环、Back 关卡片回控制栏 + 焦点回「简介」、卡片期间只响应 ↑↓OKBack、不 5s 自动收起、切歌刷新、暂停可开；焦点链 歌词←→简介 / 简介→→歌词 / 简介↑→进度条；返回路径 A 恢复信息卡并聚焦刚才点的按钮（`PlayerInfoRestore` + depth 防误触发）；**电视离线，只做离线验收**（未安装、未真机、无用户验收记录）；单测 49 类 **298 = 296 + 2**；测试包 `_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（24,543,059 bytes，`8b509dcf…f6cb4`，未安装电视）；离线对照 0–2px；**44.71 补充 `7ccb0b0`**：独立审查 `review.md` 无 blocker/major（m1/m2/m3/m7 修；m4/m5 记录）；打开瞬间焦点守卫（根 up/down/right=Cancel + 控制栏 120ms 退场窗口吞键）/ 连点幂等 / m5 Back 层数（播放中 3 次 / 暂停态 2 次）；新增 4 例；已知差异见 44.71 与 44.71 补充。
- 播放页 / 队列页与专辑页按钮焦点态底部阴影（44.72，`a2da02b`）：用户 5 层 CSS 预烘焙（`CssShadow.kt` + `FocusBottomShadow.kt`、`STEPS=8`、`FADE_MS=120`、`clipOut`、增益 tall）；峰值专辑 0.410–0.411 / 播放页 0.403–0.413；独立复核 8/8、P1 关闭；单测 50 类 309 = 307 + 2；测试包 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（24,559,443 bytes，`55bb52ef…3cd8`）；电视离线，未安装 / 未真机 / 无用户验收；见 qa-device 44.72 / design-spec v43。
- 音频增益去掉焦点态底部阴影（44.73，`c34471b`）：只去掉音频增益（播放页 / 队列页共用 `GainCapsuleButton`）收起 / 展开两种形态的焦点底部阴影，删除仅增益使用的 `focusBottomShadowTall`；其余 44.72 按钮阴影不变；`FocusBottomShadowTest` 3→5；测试补强 `09dfc0d`（1 文件 +8/−2，仅测试；APK 不变；全量 311 重跑）；独立复核 `review.md` 通过、无 blocker / 无 major（m1 已修，m2–m6 记录）；像素：增益旧峰值 α≈0.39 / 侧 0.09 / 顶 ≈0.05 → 新 0，其他按钮仍 α≈0.36 且像素不变；单测 50 类 311 = 309 + 2；测试包 `_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（24,559,443 bytes，`e9f754da…179d`）；电视离线，未安装 / 未真机 / 无用户验收；见 qa-device 44.73 / design-spec v44。
- 历史状态汇总（2026-12-31，44.70 后）：正式包 0.1.2 / ui80（`e3bd0ba8…f41926`）未发新版；最新测试包 `_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（`657fe3c9…30e6`，24,526,563 bytes）含 `20860cd` 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（44.70：`ArtistScreen.kt` +20/−6；根因 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus` 复用形成「专辑行第一张 ↔ 第二行第一首」循环；新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`，`RankGrid` 拆 `secondRowUpFocus` / `nextSectionFocus`，列 0 第二行 ↑ 仍带 `?: top` 兜底；专辑行 ↑ 仍走默认几何；未改几何 / 其他焦点链；无新增单测）+ `ac142b4` 进入歌手页过渡页（44.69：`CoverSplash` 公共实现 + `AlbumSplash` / `ArtistSplash` 薄包装；`AppViewModel` 新增 `artistSplash`、`artistSummary`、取色（1000px / 740 + `ArtworkTone.albumBackdropColor`）、`artistDetailRequest` 请求序号；`AppRoot` 在 `AlbumSplash` 后调用 `ArtistSplash`；过渡期间离开该歌手页立即清；未改 `ArtistScreen` 与播放页「查看歌手」入口；无新增单测）+ 44.68 + 44.68 补充（`7d09f40` + `102b0c4`）+ 44.67 `31f0ab2` + 44.66 补充 `ac224fe` + 44.66 `fa17a0e` + 44.65 `dc710c1` + 44.64 `001b5d2`（用户已自测通过，口述）+ `bb7a66d` 3 秒（仅代码 + 包，未做 agent 真机验证）+ 44.63 补充 2 秒 + 44.63 + 44.62 + 44.61 + 2026-12-29 及更早提交；全量单测 **257 例 = 255 通过 + 2 跳过**（46 个测试类，0 失败 / 0 错误；无 44.70 / 44.69 新增测试；`ArtistPageLayoutTest` 5/5、`HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerModesUiTest` 14/14、`PlayerPauseChromeTest` 6/6）；QA 记录到 44.70；真机 44.70：TWICE（无代表专辑）21:29→↑→Breakthrough→↑→播放、其他列 / 专辑行回归、陶喆有代表专辑回归已验证；真机 44.69：hero 陶喆 / 王菲、资料库艺人王菲、专辑页歌手链接 Taylor Swift、搜索歌手结果 Taylor Swift、过渡中返回已验证；未验证：44.69 的详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口；**本轮尚无用户验收记录**；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）；44.67 / 44.66 / 44.66 补充用户已确认无问题（口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过；44.63 补充 2 秒记录保留为历史；上一测试包 `artist-splash-fix`（`b67f2853…b79`，44.69）已被取代；首包 `artist-splash`（`f4468104…2655`）已被取代；更早的 `home-focus-return-fix`（`2767ead0…35bc`，44.68 + 44.68 补充）、`home-focus-return`（`0c47ee22…b19c`）、`player-entry-hidden`（`82b08530…ba5d4`）、`queue-nav-fix`（`5360cfe7…0f55`）等亦已被取代。
