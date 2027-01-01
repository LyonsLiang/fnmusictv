# 变更记录

## [发布] — 2027-01-01 · 0.1.3

**版本**：0.1.3（versionCode 4）。自 0.1.2（2026-12-26 / ui80）以来累积。**发布包**：`fnmusictv-0.1.3-release.apk`（24,608,651 bytes，SHA-256 `d9feb6dcb5922933dfad018121a5d6d6082b500310bdd002b8406cc2964d4931`，签名 `CN=fnmusictv` v2 + v3）；GitHub Release v0.1.3；已装电视（小米电视 S Mini LED 85"）并 AOT、设备内 base.apk SHA 一致。全量单测 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**，0 失败。

**更新点（精简）**

- **设置页「检查更新」**：查 GitHub 最新 Release → 弹窗显示版本 / 说明 / 大小 → 下载（进度 / 取消 / 重试）→ 校验大小与 sha256 → 系统安装器（无权限引导去设置）；不后台自动检查。
- **歌手页**：默认版式重做（14 首两行歌曲排行、固定写真背景、68px 圆钮、底部专辑横排）；代表专辑 1.043× 聚焦放大；1→9 焦点链与返回路径、进入专辑行保持左对齐；进入代表专辑 / 专辑行背景 600ms 预模糊压暗；进入歌手页过渡页（封面取色底 + 歌手名）；无代表专辑时第二行第一首 ↑ 回第一行第一首；底部专辑行 ↑ 回代表专辑不再卡两下（LazyColumn `cacheWindow` 预组合歌曲排行）。
- **播放页 / 队列页**：暂停态整改（时间补零、28×28 暂停图标、拇指 3×16、已播放条左圆右直）；播放模式三选一（随机 / 列表循环 / 单曲循环）+ 队列页底部控制栏；队列页默认焦点回当前曲封面卡片、封面卡片 ←/→ 收起控制栏、圆钮 ↑ 回上次浏览卡片、返回分层与 OK 切歌瞬时暂停抑制；收藏右上角提示（3 秒）；左下角「简介」按钮与信息卡（前往专辑 / 艺人、返回恢复）；焦点态底部阴影（音频增益去掉）；从别页进播放页默认隐藏控制栏。
- **首页**：卡片点开返回后首帧直达原卡片（无顶栏白气泡、滚动与焦点还原）。
- **资料库**：专辑 / 艺人 / 最近添加 / 播放列表 / 歌曲统一第一列按 ← 不动（返回键才回左栏）；专辑 / 艺人 / 播放列表网格 ↑/↓ 按索引 ±4、快速连按 ↓ 不掉到第一列；歌曲行选中高亮胶囊左延 40dp 填缝、与封面上下齐平、右缘 1864 仍盖住时长。
- **视觉 / 性能**：专辑过渡页与详情页同源取色改色相簇；vsync 帧驱动；队列封面流固定槽 + 全局焦点进度；在线歌词日 / 韩脚本校验与酷狗候选 score 优先。

## [未发布] — 2027-01-01 · 设置页「检查更新」（GitHub Release → 下载校验 → 系统安装器）

- **功能**：设置页「通用」新增「检查更新」行（右侧显示当前版本 `v0.1.3`）；OK 查询 GitHub 最新 Release（`api.github.com/repos/LyonsLiang/fnmusictv/releases/latest`），有新版本时弹窗显示版本 / 更新说明 / 大小；下载带进度、可取消、失败可重试；下载完成后校验大小与 sha256（资产 `digest` 存在时），再经 `FileProvider` 交给系统安装器（`REQUEST_INSTALL_PACKAGES`，无权限时引导去设置）；弹窗期间返回键只关弹窗 / 取消下载，不被「双击返回回顶栏」抢走；不后台自动检查，只在用户点击后触发。
- **实现**：新增 `data/AppUpdate.kt`（Release 解析 / 资产选择 / sha256 / 下载与校验）、`data/UpdateModels.kt`、`ui/AppUpdateController.kt`（状态机）、`ui/UpdateUiState.kt`、`ui/UpdateDialog.kt`（遥控器焦点弹窗）；`AndroidManifest.xml` 加 `REQUEST_INSTALL_PACKAGES` + `FileProvider` + `res/xml/update_paths.xml`；`SettingsScreen.kt` 新增「检查更新」行（焦点链 5 行）；`AppRoot.kt` 渲染弹窗并处理返回键；`AppViewModel.kt` 持有 controller；`PreviewActivity.kt` 加 8 个预览；`HomeScreenshotTest` 39→47；新增 `AppUpdateControllerTest` 16、`AppUpdateCoreTest` 30。
- **测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误。更新功能此前为工作区未提交改动，本次随 0.1.3 一并提交。
- **状态**：已在 0.1.3 发布。

## [未发布] — 2027-01-01 · 资料库歌曲行：高亮胶囊左延 40dp 填封面圆角缝隙、与封面上下齐平、右缘仍盖住时长

- **需求（2027-01-01，用户口述，多轮确认）**：① 选中行高亮胶囊与小封面连接处，封面右侧边是圆角（10dp），与胶囊上下有缝隙；想改封面圆角 → 用户否决（「未高亮的也跟着变形了，太丑了」）；② 改为填缝隙；第一版在封面背后补 10×80 填充 + 胶囊 82 高 → 用户「还是没对齐」；③ 曾做「气泡包住封面、左右与封面齐平」（左缘 = 封面左缘 -24、高 80）→ 用户「最右边包不上歌曲时长了」，并给出方案「把原来的高亮胶囊长度从左边延长出去半个专辑封面的长度」；④ 指出「你把高亮胶囊的左边和专辑卡片的左侧边对齐了」——最终口径：**原胶囊左缘（56）向左延长半个封面（40dp）→ 左缘 16**，**高度 80 与封面上下齐平**，**右缘保持 1425（屏幕 1864）**；封面形状 / 大小不变，封面左侧圆角仍落在深色背景上。
- **实现（`ui/screens/LibraryScreen.kt` 的 `SongRow`）**：
  - 点 1：胶囊改为两段拼成（同色 `#E0E0E0`、同 alpha=`progress`、同高 80、上下 y 与封面一致）：左段 x=16..56（宽 40，封面右半后面，填充封面右侧圆角缺口），右段 x=56..1425（宽 1369，右端圆角 16）。封面仍压在胶囊上。
  - 关键坑：单块「封面左缘..1425」宽 1449dp 超过行父容器 1403dp → Compose `width()` 把宽度夹成 1403，右缘从 1864 缩到 1818，切掉时长（「最右边包不上时长了」）；`requiredWidth` 实测也无效（右缘 1840）。拆两段后两块宽度 40 / 1369 都在约束内，右缘解决。
  - 之前尝试 1 的「10×80 填充 + 82 高胶囊」与尝试 3 的「包住封面（左缘 -24、左侧圆角 10）」均已删除；未聚焦行无任何变化（胶囊 alpha=0，封面仍 `RoundedCornerShape(10.dp)`）。
- **真机验证**（agent adb 截图 + 像素扫描，release + AOT；行为仍待用户验收）：
  - 聚焦行「只愿为你守着约」：中线 y=641 白像素 x=415..1863（右缘 1863 = 原值，包住 4:18 时长）；封面列（x=430）与胶囊列（x=520）白色顶都在 **y=601**（上下齐平）；未聚焦行封面不变。
  - 截图证据：`/tmp/v5.png`（临时）；关键裁剪 `/tmp/v5crop.png`。
- **测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**，0 失败 / 0 错误（无新增单测，属于绘制几何）。
- **产物 / 安装**：`_work/apk/fnmusictv-0.1.2-song-seam-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `77c961cd3b5ef0128a1e2a2e607fbd046a50019be8c19a519bc55bf8b456ac24`，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动；已装电视、设备内 base.apk SHA 一致、AOT 成功、冷启动正常）。同路径前几个迭代包（`1e504f7a…` / `4e13d077…` / `39d64c4b…`）均已被取代。
- **状态**：本地 main 提交（未 push、未发版）；正式包仍 0.1.2 / ui80。

## [未发布] — 2027-01-01 · 歌手页「底部专辑行 ↑ 回代表专辑」卡两下：LazyColumn cache window 预组合

- **需求**（2027-01-01，用户口述）：「艺人页从最底部的专辑挪到上面的代表专辑，会卡顿两下排查一下」。
- **复现 / 根因**（agent 用 adb + gfxinfo framestats + uiautomator 在陶喆页复现）：
  - 焦点在底部专辑行第一张（[80,344][400,765]）按 ↑ → 代表专辑左卡（[55,238][1265,843]）；gfxinfo 只渲染 6 帧，其中**一帧主线程 46.9ms / 帧总 74ms，下一帧 69ms**（丢 vsync）——两帧卡顿即「卡两下」。
  - 上移时纵向滚动要跨过「歌曲排行」；排行 item 在视口外已被 `LazyColumn` 回收，滚回来那一帧要同步重新组合 `RankGrid`（8 张歌曲卡 + LazyRow 测量）→ 主线程 47ms。
  - 对照：代表专辑 ↓ 专辑行（9 帧 / janky 1 / 50th 15ms / GPU≈12ms）原本是顺的，说明慢的是重新组合而不是页面绘制。
- **修法**（`ui/screens/ArtistScreen.kt`，仅外层 LazyColumn 的 state + 两个常量）：`rememberLazyListState(cacheWindow = LazyLayoutCacheWindow(ahead = ARTIST_CACHE_AHEAD, behind = ARTIST_CACHE_BEHIND), …)`，`ARTIST_CACHE_BEHIND = 1800.dp`（覆盖视口上方标题 / 歌曲排行 / 代表专辑 / 专辑头）、`ARTIST_CACHE_AHEAD = 700.dp`。排行 / 标题离开视口后仍留在预组合缓存，上移时直接复用。不改布局、焦点链、动画与背景。
- **真机验证**（release + AOT，1920×1080；agent 复现 / 测量，**行为仍待用户验收**）：
  - 修后连续 4 次「专辑行 ↑ 代表专辑」：9 帧、janky 1–2 帧（31–40ms）、50th 17–18ms，主线程最大 13.7ms（修前 46.9ms）；焦点仍落代表专辑左卡。
  - 对照下移：10 帧、janky 1、50th 15ms。
  - 备注：测量中途电视屏保休眠一次（已唤醒；临时开 `stay_on_while_plugged_in` 后恢复 0）；跨背景淡入的「歌曲第二行 ↑ 代表专辑」路径实测 20 帧 / 50th 34ms / janky 2（10%），是既有 600ms 背景过渡开销，与本轮修复无关、未改。
- **测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**，0 失败 / 0 错误；未新增单测（Compose 预组合缓存与帧时序无法在 Robolectric 验证）。
- **产物 / 安装**：`_work/apk/fnmusictv-0.1.2-artist-jank-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `17a7e91af561b960e67fc52053ec39582a0afb994c7153e077f7457116f6dc1f`，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动；已装电视、设备内 base.apk SHA 一致、AOT 成功、冷启动正常）。上一包 `fnmusictv-0.1.2-library-grid-focus-fix-2027-01-01.apk`（`7788f8ab…2747`）被取代。
- **状态**：本地 main 提交（未 push、未发版）；正式包仍 0.1.2 / ui80。

## [未发布] — 2027-01-01 · 资料库五节统一：第一列 ← 不动；艺人 / 播放列表网格接入 ↑/↓ 索引导航

- **需求 / 口径**（2027-01-01，用户口述 + 逐条确认）：①「艺人页的逻辑也改了吧，就把第一列按左不去左侧列表的艺人气泡实现了」；②用户确认范围：**艺人网格同时套用「快速连按 ↓ 不掉列」的索引修复**；③用户确认 **「最近添加 / 播放列表 / 歌曲」也一并统一为第一列 ← 不动**（返回键才回左栏）。
- **实现**（`ui/screens/LibraryScreen.kt`）：
  - 五节（最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲）传入的 `leftFocus` 由 `railTargetOf(section)` 改为 `FocusRequester.Cancel`：网格第一列（歌曲列表为每一行）按 ← 焦点留在卡片；必须显式 Cancel，否则会退回几何搜索落到最近左栏项。返回键分层不变（内容 → 左栏该节项 → 顶栏「资料库」→ 首页）。
  - 抽出公共 `rememberLibraryGridVerticalNav(keys, gridState, cardRequesters, focusedKey)`：↑/↓ 按 `libraryGridVerticalTarget` 的索引 ± 4 算目标，目标未组合时先 `animateScrollToItem` 滚进视口再 `requestFocus`；连续按键从已排队目标累加；焦点离开网格 / 列表重排作废待处理目标。专辑 / 最近添加（`AlbumCatalog`）改用它，艺人（`ArtistCatalog`）与播放列表（`PlaylistCatalog`）新接入；每张卡挂自己的 `FocusRequester`，并记录当前聚焦卡片 guid（`focusedArtist` / `focusedPlaylist`）。歌曲列表（单列）不接入索引上下导航。
  - `AlbumCatalog` 上一轮新增的 `blockFirstColumnLeft` 参数移除（改由页面统一传 `FocusRequester.Cancel`）。
  - `albumGridVerticalTarget` 更名为 `libraryGridVerticalTarget`；单测 `AlbumGridVerticalNavTest` 更名为 `LibraryGridVerticalNavTest`（仍 7 例）。
- **测试**：全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误。焦点行为（连按不丢列、先滚再聚焦、第一列 ← 不动）依赖真实 LazyGrid 组合 / 焦点树，Robolectric 下不可驱动，**由用户在电视上验收**。
- **真机 / 安装**（1920×1080 小米电视，release + AOT）：`_work/apk/fnmusictv-0.1.2-library-grid-focus-fix-2027-01-01.apk`（**24,608,651 bytes**，SHA-256 `7788f8abfab16172b312f1ef23a8f8ba7a8fe132a42b65985fd714c6a02a2747`，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动；已装电视、设备内 base.apk SHA 一致、`cmd package compile -m speed -f` 成功、冷启动正常）。**agent 只做编译 / 单测 / 安装 / AOT / 启动，未发按键、未做行为验证；行为由用户验收。** 上一包 `fnmusictv-0.1.2-album-grid-focus-fix-2027-01-01.apk`（`24fb0e38…81e81`）已被取代。
- **状态**：本地 main 提交（未 push、未发版）；正式包仍 0.1.2 / ui80。

## [未发布] — 2027-01-01 · 资料库「专辑」页焦点两处修复（第一列 ← 不动 / 第四列快速连按 ↓ 不再掉第一列）

- **需求 / 口径**（2027-01-01，用户口述，逐条确认）：①「全部专辑页里，在第一列的时候，按左不去到左侧列表里的专辑气泡，按返回才到左侧专辑气泡」——确认口径为 **第一列按 ← 不动（焦点留在卡片），只有返回键才回左栏「专辑」**；②「第四列快速往下按会到第一列」——按 ↓ 时列不能变。
- **根因**：
  - ① 专辑网格第一列原来挂 `left = 左栏该节项`（`2026-11-24` 资料库 ← 回左栏那轮加的），按 ← 会跳到左栏「专辑」；用户要求改成不动。
  - ② ↑/↓ 走 Compose 的几何焦点搜索：快速连按时下一排还没被 `LazyVerticalGrid` 组合出来，那一帧的搜索找不到落点，焦点会掉回当前排第一张（真机复现：第四列连按 6 次 ↓ 后落在下一排第一列）。
- **实现**（`ui/screens/LibraryScreen.kt`，2 处 + 1 个纯函数）：
  - `AlbumCatalog` 新增 `blockFirstColumnLeft: Boolean = false`；为 true 时第一列卡片 `leftFocus = FocusRequester.Cancel`（焦点留在卡片），其余列仍是「← 到左边一张卡」；只有「专辑」节传 `true`，**最近添加不变**（第一列 ← 仍回左栏「最近添加」）。
  - 新增纯函数 `libraryGridVerticalTarget(base, down, size)`：↑/↓ 按「索引 ± 4」算目标（末排不满 4 张时 ↓ 落末排最后一张；首排 ↑ 返回 -1 交给卡片上的 `upFocus`）。
  - 网格 `onPreviewKeyEvent` 接管 ↑/↓：算出目标索引写入 `pendingNav`（连续按键从已排队目标累加，不丢键）；`LaunchedEffect(pendingNav)` 若目标还没组合就先 `animateScrollToItem` 滚进视口、进入组合后 `requestFocus()`，剩余对齐仍走原来的 `LibraryFocusScrollSpec`（300ms 锚点动画）。焦点离开网格 / 列表重排时作废待处理目标。
  - 每张卡都挂自己的 `FocusRequester`（`cardRequesters[guid]`），首次进入仍用页面传的 `firstFocus`。
- **测试**：新增 `LibraryGridVerticalNavTest` **7 例**（同列下移 / 上移、首排 ↑ 不处理、末排不满 4 张、末排 ↓ 不动、单排、越界、整末排）。全量 **53 个测试类 / 372 例 = 370 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误。焦点行为本身（连按不丢列、目标未组合时先滚再聚焦）依赖真实 LazyGrid 组合 / 焦点树，按项目既有结论 Robolectric 下不可驱动，**由用户在电视上验收**。
- **真机**（1920×1080 小米电视，release + AOT）：`_work/apk/fnmusictv-0.1.2-album-grid-focus-fix-2027-01-01.apk`（**24,592,267 bytes**，SHA-256 `24fb0e382dfb3bbcb9e1e6d2184f2b69fe38e2328e70c06f847eca3959681e81`，含本轮到目前全部改动 + 之前未提交的设置页「检查更新」改动；已装电视、设备内 base.apk SHA 一致、`cmd package compile -m speed -f` 成功、冷启动正常）。**agent 只做编译 / 单测 / 安装 / AOT / 启动，未发按键、未做行为验证；用户已在电视上用遥控器实测并确认「测试没什么问题了」（2027-01-01，口述验收通过）。**
- **状态**：本地 main 提交（未 push、未发版）；正式包仍 0.1.2 / ui80。

## [未发布] — 2026-12-31 · 音频增益去掉焦点态底部阴影（`c34471b`，44.73）

- **需求 / 口径**（2026-12-31，承接 44.72）：用户「把音频增益的阴影去掉了」——**只去掉音频增益**（播放页 / 队列页共用 `GainCapsuleButton`）聚焦时的底部阴影；**收起圆钮 / 展开竖胶囊两种形态都去掉**；其余 44.72 按钮阴影（译文、随机 / 列表循环 / 单曲循环 / 收藏圆钮、歌词 / 队列 tab、简介胶囊、专辑页播放胶囊 / 随机 / ✓ / 更多圆钮）**保持不变**；焦点视觉、几何、按键链、动画都不变；不涉及设计数值变化。
- **实现**（`c34471b` `fix: 去掉音频增益的焦点底部阴影（44.73）`，4 文件 +99/−84；父 `fdf928b`；本地 main，**未 push、未发版**）：
  - `ui/player/PlayerChrome.kt`：`GainCapsuleButton` 删除 `shadowProgress` / `rememberFocusShadow`（70×234）与可视胶囊上的 `.focusBottomShadowTall(...)`；删除 `focusBottomShadowTall` import；KDoc 写明音频增益不加焦点底部投影。
  - `ui/components/FocusBottomShadow.kt`：删除仅增益使用的 `focusBottomShadowTall`（含 `clipRect` import）；KDoc 写明音频增益不接入本 Modifier，其余按钮仍用 `focusBottomShadow`；删除后全局无引用（已 grep）。
  - `ui/screens/PlayerScreen.kt`：仅更新 `controlPreviewFocus` 注释（非增益按钮含底部阴影；音频增益无阴影）。
  - `app/src/test/java/cn/fnnas/fnmusictv/FocusBottomShadowTest.kt`：删除 `tallShadowAnchorsToBottomWhenCollapsed`；新增 `gainCollapsedFocusHasNoShadow` / `gainExpandedFocusHasNoShadow` / `translationFocusStillHasBottomShadow` 3 例（3→5）。
- **测试**：全量 **50 个测试类 / 311 例 = 309 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配），0 失败 / 0 错误（基线 309 = 307 + 2；**+2 例**：`FocusBottomShadowTest` 3→**5**（删旧 tall 1 + 新增 3）；`HomeScreenshotTest` 39/39）；日志 `_work/gain-shadow-removal-2026-12-31/verify/unit-test.log`。`HomeScreenshotTest` 整类一起跑时队列页预览图可能截到过渡中间帧（既有截图时序问题，本轮代码未改）；本轮 8 张证据截图按单测试方法隔离运行生成（`shots-isolated.log`），不影响单测通过结论。测试补强 **`09dfc0d`**（`test: 加强音频增益无阴影回归断言（顶光晕 y=629/630/632，44.73）`；父 `c34471b`；1 文件 +8/−2，仅测试；APK 不变，仍对应 `c34471b`）：`gainExpandedFocusHasNoShadow` 改为先断言展开填充可见、再断言下方 y=868..895、上方 y=629/630/632 无顶光晕（旧顶光晕实测 y≈628..632、最大 α≈0.053；y=625 仅 0.010 抓不到）、右侧 x=1845 无阴影；全量在 `09dfc0d` 后重跑 **50 类 / 311 = 309 + 2**（0 失败 / 0 错误），`FocusBottomShadowTest` 5/5、`HomeScreenshotTest` 39/39；`unit-test.log` / `unit-test-counts.txt` 已更新。独立复核（`_work/gain-shadow-removal-2026-12-31/verify/review.md`）：**通过，无 blocker / 无 major**；m1（顶光晕断言弱）已由 `09dfc0d` 修复；m2–m6 记录（m2 展开态聚焦无额外视觉、已加展开填充前置断言；m3 队列页增益无独立截图、共用同一 `GainCapsuleButton`；m4 `HomeScreenshotTest` 整类时序；m5 文档措辞；m6 展开态只能比增益区）。
- **离线验收**（电视离线，**未安装、未真机、无用户验收记录**；截图 1920×1080，`verify/`）：增益**收起 / 展开**两种形态旧峰值 α≈0.39 / 侧 0.09 / 顶 ≈0.05 → 新 0；收起态（底边下 1px，x=1805 / y=868）旧 α≈0.393 → 新 0（新 rgb `(68,61,57)` vs 背景 `(67,60,56)`，差 ≤1/255），y=870 0.361 → 0、y=880 0.172 → 0、y=890 0.034 → 0、y=895 0.045 → ≤0.011；收起右侧 x=1845 / y=800,830 旧 0.090 / 0.093 → 新 0；展开上方 y≈628..632 旧最大 α≈0.053（y=625 仅 0.010）→ 新 0、右侧 x=1845 / y=750,800,830 旧 0.097 / 0.090 / 0.093 → 新 0、x=1852 / y=800 旧 0.030 → 0；收起态整图差异仅落在原阴影区 x=1746..1863 / y=797..903（7,171 px，最大 33/255），其余像素逐字节一致；展开态增益区域外仅歌词 + 波形动画帧差异（与 `playerfocusintro` 同 mask）；**其他按钮**仍 α≈0.36（译文 x=1335 / y=870 仍有 α≈0.361），`playerfocustranslation` / `playerfocuslyrics` / `playerfocusintro` / `albumfocusplay` / `albumfocusshuffle` 与 44.72 旧证据逐像素一致（或仅歌词 / 波形动画帧差异）；队列页 `playerqueuefocus` 仅波形小区域（889..913, 764..774）有动画帧差异，tab 阴影不变。**结论：只去掉音频增益阴影，其他按钮阴影仍在。**
- **产物**：测试包 `_work/apk/fnmusictv-0.1.2-gain-shadow-removed-2026-12-31.apk`（**24,559,443 bytes**，SHA-256 `e9f754daa5758eeda3c7a806c5c33a656cd013d6c65da8f970ec2f7fc91a179d`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` Verification successful、`apksigner verify` v2 / v3 通过；**未安装电视**）；上一测试包 `_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（44.72，`55bb52ef…3cd8`）被取代；正式包仍 0.1.2 / ui80。
- **状态**：代码 `c34471b` + 测试补强 `09dfc0d`（仅测试；APK 不变）；文档同步（7 源 + 7 dist，本地 main 未 push）；`qa-device` 44.73、`design-spec` v44；交接 `handoff-session-gain-shadow-removed-2026-12-31.md`；证据 `_work/gain-shadow-removal-2026-12-31/verify/`。

## [未发布] — 2026-12-31 · 播放页/队列页与专辑页按钮加焦点态底部阴影（`a2da02b`，44.72）

- **需求 / 范围**（2026-12-31）：用户补发 `样式.txt` 的 **5 层 CSS**（`0 12px 16px -12px /0.32`、`0 4px 6px /0.053`、`0 8px 12px /0.053`、`0 16px 24px /0.053`、`0 0 9px -17px /0.035`），**与专辑曲目胶囊同一套**。范围：播放页 / 队列页控制栏（译文、随机 / 列表循环 / 单曲循环 / 收藏圆钮、音频增益、歌词 / 队列 tab、简介胶囊）+ 专辑页（播放胶囊 210×70、随机 / ✓ / 更多 Ø70）；歌单页复用 `AlbumPlayButton` / `AlbumCircleButton` 一并生效；信息卡保持 44.71 原样、歌手名 `TextLink` 未加、`HeroCircleButton` 未纳入。
- **实现**（`a2da02b`，9 文件 +811/−134；父 `62ec008`；本地 main，**未 push、未发版**）：新增 `ui/components/CssShadow.kt`（`CssShadowLayer` / `CssShadowImage` / `buildCssShadowImage`，曲目胶囊 / 大封面 / 焦点按钮共用）与 `FocusBottomShadow.kt`（5 层、`STEPS=8`、`FADE_MS=120`；预烘焙位图按尺寸缓存、`rememberFocusShadow`；`focusBottomShadow(progress, shadow)` = EvenOdd `clipOut` + `drawImage(alpha=progress)`；增益专用 `focusBottomShadowTall` 用 70×234 预烘焙阴影底边对齐、未展开裁顶部光晕）；接入 `PlayerChrome` / `AlbumScreen`、`PlaylistScreen` 补导入；`PlayerInfoSheet` 保持 44.71 原样。
- **预烘焙 / P1**：早期 8 步叠低 alpha 累积不足；改为与曲目胶囊同一 `buildCssShadowImage` 预烘焙后峰值 0.40–0.41、长尾恢复，P1 关闭（每帧一次 `drawImage`）。
- **测试**：全量 **50 个测试类 / 309 例 = 307 通过 + 2 跳过**；`HomeScreenshotTest` 31→**39/39**、新增 `FocusBottomShadowTest` **3/3**；最终全量（`a2da02b`）通过。
- **离线验收**：8 张 1920×1080 截图（`verify/`）；峰值专辑播放 0.410 / 随机 0.411、播放页 0.403–0.413、队列 tab ≈0.39–0.40；与曲目胶囊同款；独立复核 `report-css.md`「最终（预烘焙）复核」**8/8 通过、P1 关闭**；**电视离线：未安装、未真机、无用户验收记录**。
- **边界**：上方 / 两侧淡光晕为 5 层 CSS 固有；专辑阴影尾进首行留白约 9–10px（≤3/255）；进度轨 897–903 与 α≤0.02 尾部重叠 1–7px（≤2/255、不可辨）；`TextLink` 不加、`HeroCircleButton` 等未纳入、歌单页复用生效；旧临时实现证据归档 `verify-direct-live/` / `verify-old-10layer/`，不作当前口径。
- **产物**：`_work/apk/fnmusictv-0.1.2-focus-bottom-shadow-2026-12-31.apk`（24,559,443 bytes，SHA-256 `55bb52ef76f429867b0e0dc495861cdb6bf1e7972ed9efdd34695eff49fd3cd8`，release / 0.1.2 / vc3；zipalign / apksigner v2v3 通过；未安装电视）；上一包 `player-info`（44.71）被取代；正式包仍 0.1.2 / ui80。
- **后续**：音频增益（收起 / 展开）的焦点态底部阴影已于 44.73（`c34471b`）移除，`focusBottomShadowTall` 已删除；其余 44.72 按钮阴影不变。
- **状态**：文档同步（7 源 + 7 dist）；`qa-device` 44.72、`design-spec` v43；交接 `handoff-session-focus-bottom-shadow-2026-12-31.md`；证据 `_work/focus-bottom-shadow-2026-12-31/verify/`。

## [未发布] — 2026-12-31 · 播放页左下角「简介」按钮与信息卡（`f93a396` + `7ccb0b0`，44.71）

- **需求 / 口径**（2026-12-31，用户逐条确认，见 `_work/player-intro-2026-12-31/impl-plan.md` §0）：① 简介入口 + 信息卡**只在播放页**，**队列页隐藏**；② 卡片内容 = 封面缩略图 + 歌名 + 歌手 + 中文时长（`4 分钟 48 秒钟`，含「秒钟」）+ 两个按钮（前往专辑 / 前往艺人页面），不加专辑名 / 年份 / 简介正文；③ 时长：`4 分钟 48 秒钟`、`<1 分钟` → `48 秒钟`、`≥1 小时` → `1 小时 2 分钟 3 秒钟`、整分钟省略秒、零的中间单位省略、0 / 未知隐藏；④ 多歌手只跳第一位；⑤ 缺专辑 / 缺艺人对应按钮禁用、两者都缺仍弹卡片；⑥ 无封面用占位（首字）；⑦ 跳转时**播放继续**、关闭播放页后打开详情；⑧ 返回路径 A：从该详情返回 → 回播放页并**恢复信息卡（焦点回刚才点的按钮）** → Back 关卡片 → 再 Back 退播放页，深层按正常层级；⑨ 初始焦点专辑（不可用回退艺人）、↑↓ 不循环、Back 关卡片回控制栏且焦点回「简介」、卡片打开期间**只响应 ↑↓OKBack**、不 5s 自动收起、切歌跟随刷新、暂停态可开；⑩ 焦点链（播放页）：根 ↓ → 歌词不变、歌词 ← → 简介、简介 → → 歌词、简介 ↑ → 进度条、简介 ↓ / ← 无动作；队列页焦点链不变；⑪ 视觉按参考实测（简介与同栏控件聚焦一致；卡片 / 按钮 / 图标）；⑫ 图标用用户提供 `双音符图标.png` / `麦克风图标.png` 烘焙 1:1 alpha 蒙版；⑬ 卡片淡入 + 轻微上移。
- **实现**（提交 `f93a396` `feat: 播放页左下角「简介」按钮与信息卡（44.71）`，15 文件 +2228/−23；父提交 `ca7aa8a`；本地 main，**未 push、未发版**）：
  - 新增 `ui/player/PlayerInfoSheet.kt`（539 行）：`PlayerInfoMetrics`（卡片 1760×247@(80,768) / 圆角 16 / `#2C2222`；缩略图 204×204@(101,787) / 圆角 14；歌名 30sp Bold `#D7D3D4`、歌手 26sp、时长 26sp `#A19696`；按钮 368×66 ↔ 376×74、聚焦底 `#CFCDCC` / 内容 `#0A0A0A`、聚焦投影、禁用白 4% / 白 30%；图标 30 / 28）、`PlayerInfoSheet`（testTag `playerInfoCard` / `playerInfoAlbum` / `playerInfoArtist`，另有 `playerInfoTitle` / `playerInfoArtistText` / `playerInfoDuration`；`up/down` 显式链、`canFocus = available`、`previewFocused` 仅预览 / 截图用）。
  - 新增 `ui/player/PlayerInfoTarget.kt`：`PlayerInfoTarget { Album, Artist }` + `infoAlbumAvailable` / `infoArtistAvailable`。
  - `ui/player/PlayerMath.kt`：`formatChineseDuration(ms): String?`（0 / 负 / 取整 0 秒 → null；整分钟省略秒；零的中间单位省略；≥1 小时）。
  - `ui/player/PlayerBackdrop.kt`：`PlayerArtworkPlaceholder` 加可选 `fontSize`（默认 128sp；信息卡 60sp）。
  - `ui/player/PlayerChrome.kt`：新增 `PlayerIntroPill`（118×66@(80,960)、圆角 33、白 8% / 聚焦白底深字、`testTag("playerIntro")`、仅 `!queuePage` 显示）；`PlayerControlBar` 加 `introFocus` / `onOpenInfo`；歌词 tab 左 → 简介（队列页仍 Cancel）、简介右 → 歌词、上 → 进度条、下 / 左 = Cancel；抽出 `PlayerChromeScrim`（信息卡打开时保留底部渐变）。
  - `ui/screens/PlayerScreen.kt`：`infoVisible / infoFocusTarget / focusIntroTick / startedWithInfoRestore`；`openInfo()`（先收起增益面板）/ `closeInfo()`；`handleDismissChrome()` 先判 `infoVisible`；Back 分支加 `|| infoVisible`；根节点卡片期间不 seek / 不切换（`isCenter` 的 `playerRootFocused` 分支加 `&& !infoVisible`、方向 seek 分支遇到 `infoVisible` 返回 false，不吞 ↑↓OK）；信息卡焦点 effect（专辑优先 / 不可用回退 / 当前目标仍可用保持、15×40ms 重试、都不可用回根）；关卡片后焦点回简介 effect（等 180ms 退场 + 15×40ms，只以 `focusIntroTick` 为 key）；自动收起条件 `controlsVisible && !infoVisible`；信息卡 `AnimatedVisibility`（淡入 220ms + 48px 上移 260ms、退场 180ms）；scrim 独立渲染 `controlsVisible || infoVisible`；恢复参数 `infoInitiallyVisible / infoInitialFocus / infoPreviewFocus / onInfoRestoreConsumed`；卡片打开时控制栏 `visible = controlsVisible && !infoVisible`。
  - `ui/AppViewModel.kt`：`PlayerInfoRestore(focus)`、`playerInfoRestore`、私有 `InfoReturn(overlay, target, focus, depth)`；`openAlbumFromInfo` / `openArtistFromInfo`（记 `infoReturn`、`openPlayer = false`、复用 `openAlbum` / `openArtist`）；`back()` 最前分支（`overlay == target && detailBackStack.size == depth` → 恢复 overlay / nav、`playerInfoRestore = PlayerInfoRestore(focus)`、`openPlayer = true`）；清理点 `closeOverlay / goHomeByNav / jumpToTopNav / selectNav / open / play / finishLogin / logout / openLogin / closeLogin`。
  - `ui/AppRoot.kt`：接 `infoInitiallyVisible = vm.playerInfoRestore != null`、`infoInitialFocus`、`onInfoRestoreConsumed`、`onOpenInfoAlbum` / `onOpenInfoArtist`（取 `vm.player.current` 的 album / first artist guid）。
  - `res/drawable-nodpi/player_info_album.png`（30×30）/ `player_info_artist.png`（28×28）；`debug/.../PreviewActivity.kt` 新增 `playerinfo` / `playerinfoartist` / `playerinfodisabled`；`HomeScreenshotTest` 28→31；新增 `PlayerInfoMathTest` 5、`PlayerInfoUiTest` 16→18、`PlayerInfoViewModelTest` 13→15（含 44.71 补充 `7ccb0b0` +4 例）。
- **单测**：全量 **49 个测试类 / 298 例 = 296 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`），0 失败 / 0 错误（基线 46 类 / 257 = 255 + 2；**+3 类 / +41 例**：主体 `f93a396` 37 例 + 补充 `7ccb0b0` 4 例）；`PlayerInfoMathTest` 5/5、`PlayerInfoUiTest` 18/18（主体 16→18）、`PlayerInfoViewModelTest` 15/15（主体 13→15），`HomeScreenshotTest` 31/31；日志 `_work/player-intro-2026-12-31/verify/unit-test.log`、`unit-test-counts.txt`。
- **离线验收**（电视离线 `192.168.6.182:5555` 不可达，**未安装、未真机、无用户验收记录**）：1920×1080 离屏截图 `playerinfo.png` / `playerinfoartist.png` / `playerinfodisabled.png` / `playerchrome.png` / `playerqueuebar.png`；参考图并排裁切 `compare-intro-button.png` / `compare-card-left.png` / `compare-card-buttons.png` / `compare-card-titles.png`；`measurements.txt`：简介文字 / 胶囊、卡片、按钮、图标误差 0–2px（简介胶囊 0、卡片 0–1px、聚焦胶囊 ≤1px、图标 1px）；卡片底 `(44,34,34)`、聚焦按钮底 `(207,205,204)` 与参考一致；非聚焦按钮底 ≤1；歌名字宽 236 vs 246（30sp，字体 fallback）、按钮 2 内容 219 vs 213、时长高 24 vs 22；时间（既有 26sp）与圆钮（3 vs 6）为既有差异。队列页截图无简介（按用户确认隐藏）。
- **产物**：测试包 `_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（**24,543,059 bytes**，SHA-256 `8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` Verification successful、`apksigner verify` v2/v3 通过；**未安装电视**）；本包为 `7ccb0b0`（44.71 补充）后重构建；首包（`f93a396`）已被本包取代；上一测试包 `_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（`657fe3c9…30e6`，44.70）被本包取代；正式包仍 0.1.2 / ui80。
- **已知差异 / 未验证**（详见 `qa-device` 44.71 与 `_work/player-intro-2026-12-31/verify/README.md` §5）：
  1. **参考图上半部分版式与当前播放页不同（本轮未动）**：参考封面 y=168 / 歌名≈716 / 歌词加载态≈650；本机封面 y=212 / 歌名 765 / 歌词 436。参考图信息卡（顶 768）只盖住封面下歌手下半截、歌名仍露出；本机卡片顶 768 会把封面下歌名 / 歌手整行盖住（`playerinfo.png` 可见）。本轮按用户「只做简介，其余不动」保持现状；若后续要对齐需另开一轮上移上半部分约 44px。
  2. 字体 fallback：离线 Robolectric 的 CJK fallback 与本机 MiSans 不同（歌名 30sp 宽 236 vs 246、按钮 6 字内容宽 219 vs 213、时长高 24 vs 22；字重观感略轻）；未改字号 / 描边，待真机可用后再按真机截图微调 `PlayerInfoMetrics`。
  3. 时间显示（既有实现，本轮未动）：剩余时间右缘 1838 vs 1832、字形高 19 vs 17（`TIME_SIZE=26`）。圆钮行（既有实现，本轮未动）：参考 3 颗、本机 6 / 5 颗、y=797..867 vs 800..870、选中 31% vs ≈25%。
  4. **真机未验证**：真实焦点 / 遥控器（初始焦点专辑 / 回退艺人、↑↓ 不循环、Back 后焦点回「简介」、返回恢复后焦点落回刚才点的按钮）、整页返回链路（AppRoot BackHandler → VM `back()` → PlayerScreen 恢复信息卡；单测分别覆盖 VM 与恢复态，未做整页集成）、真实封面加载、动画中间帧、播放连续性 / 真实详情返回层级。
  5. Robolectric 限制：卡片按钮 clickable-only 不能持焦；`PlayerInfoUiTest` 用 `performClick` 驱动按钮、Back 用 root `pressKey(Back)`、恢复态用 `onBackPressedDispatcher`；焦点链 / 真实落点留给真机。
  6. 返回恢复不重载旧详情数据（nav 记录既有同类行为）；**m4 同 guid 快速返回旧详情空窗**（`openAlbum` 先清空旧 `albumDetail`，若在目录加载完成前返回并关播放页，旧 overlay 那层可能短暂为空；请求回来后一般很快回填，失败则保持空并弹 toast；既有「返回不重载详情」边角，本轮未改）；同曲「前往专辑 / 前往艺人页面」连点两次已在 `7ccb0b0` 做幂等（不再多压一层同 guid 栈，关播放页仍落回打开简介前那一层）；`麦克风图标.png` 比参考细线麦克风粗（用户指定素材），旧素材 `专辑图标.png` / `艺人图标.png` 未用。
  7. **Back 层数口径（m5）**：播放中从恢复的信息卡返回：Back 关卡片 → Back 收控制栏（既有播放页分层）→ Back 才退播放页（共 3 次）；暂停态：Back 关卡片 → Back 直接退播放页（2 次）。与既有播放页 / 暂停态返回口径一致；真机验收时向用户演示确认。
- **44.71 补充（`7ccb0b0`，2026-12-31，独立审查后修复；父提交 `f93a396`；6 文件 +119/−7；本地 main，未 push、未发版）**：独立审查（`_work/player-intro-2026-12-31/review.md`）结论 **离线验收通过、无 blocker / 无 major**，列出 minor m1–m7 与 D1；处理表见 `_work/player-intro-2026-12-31/verify/README.md` §8。
  - **m1**：信息卡打开时根 `focusProperties` 的 up/down/right 指向 Cancel（`PlayerScreen.kt` L778–780）；`PlayerControlBar` 加 `infoOpeningGuard`（`PlayerChrome.kt` L132 / L182；`PlayerScreen.kt` L1002 传 `infoVisible`），控制栏退场 120ms 窗口内命中控制栏节点的按键一律吞掉，方向键不会把焦点带进退场中的控制栏。
  - **m3**：`openAlbumFromInfo` / `openArtistFromInfo` 幂等（连点不再多压一层同 guid 栈，关播放页仍落回打开简介前那层；`AppViewModel.kt` L1077 / L1300）；`back()` 用记录的 `InfoReturn.overlay` 还原（L1520–1521）。
  - **m2**：恢复态 UI 用例改传 `chromeInitiallyVisible=false`（`AppRoot` 实际传参）；新增 `lateClickDuringCardExitIsIgnored`、`immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar`。
  - **m7**：`formatChineseDuration` 亚秒边界锁进单测（999ms→null、288_999ms→`4 分钟 48 秒钟`）；测试注释写明 Robolectric 根回退路径。
  - **保持 / 记录**：m4 同 guid 快速返回旧详情空窗（既有边角，未改，见上第 6 条）；m5 Back 层数（播放中 3 次 / 暂停态 2 次，见上第 7 条）；D1 参考上半部分版式差异（`playerinfo.png` 卡片盖住封面下歌名 / 歌手整行），仍按「本轮只做简介」未动。
  - **测试**：全量 **49 类 / 298 例 = 296 通过 + 2 跳过**（基线 257 → **+41 例**；主体 `f93a396` 37 例 + 补充 `7ccb0b0` 4 例）；`PlayerInfoMathTest` 5/5、`PlayerInfoUiTest` **18/18**、`PlayerInfoViewModelTest` **15/15**、`HomeScreenshotTest` 31/31；日志 `_work/player-intro-2026-12-31/verify/unit-test.log`、`unit-test-counts.txt`。
  - **测试包**：同路径重建 `_work/apk/fnmusictv-0.1.2-player-info-2026-12-31.apk`（**24,543,059 bytes**，新 SHA-256 `8b509dcf6dccc6ea9125179402654b4d4a5fe0ca4ed6a3a244f114818d8f6cb4`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` 通过、`apksigner verify` v2/v3 通过；**未安装电视**）；首包（`f93a396`）已被本包取代；正式包仍 0.1.2 / ui80。
- **状态**：代码 `f93a396` + `7ccb0b0`（44.71 主体 + 补充，本地 main，**未 push、未发版**）；文档本轮同步（7 源 + 7 dist，本地 main 未 push）；qa-device 44.71、design-spec v42；交接 `handoff-session-player-info-2026-12-31.md`；审查 `_work/player-intro-2026-12-31/review.md`；证据 `_work/player-intro-2026-12-31/verify/`。

## [未发布] — 2026-12-31 · 歌手页无代表专辑时第二行第一首 ↑ 回第一行第一首（`20860cd`，44.70）

- **用户反馈 / 需求**（2026-12-31）：没有「代表专辑」的歌手页（如 TWICE），焦点从「专辑」行第一张卡按 ↑ 回不到「歌曲排行」第一行第一首，而是在专辑行第一张卡与第二行第一首之间循环；按用户确认的方案 A 修复（无代表专辑时第二行第一首 ↑ 回同列第一行第一首；有代表专辑仍保持 7→8）。
- **根因**：`ArtistScreen.kt` 旧实现 `nextSectionFocus = featuredFirstFocus ?: albumFirstFocus`（约 L314）同时用于「第二行 ↓ 进下一段」与「第二行第一首 ↑」；无代表专辑时该值退化为 `albumFirstFocus`，而专辑卡默认几何 ↑ 又取到正上方的第二行第一首，形成「专辑行第一张 ↔ 第二行第一首」两步循环，从底部按 ↑ 永远回不到第一行第一首（TWICE 真机实测）。
- **修法**（提交 `20860cd` `fix: 歌手页无代表专辑时第二行第一首↑回第一行第一首（打破专辑首卡↔第二行第一首循环，44.70）`，1 文件 +20/−6：`fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/screens/ArtistScreen.kt`；父提交 `25a6385`）：
  - 新增 `secondRowUpFocus = featuredFirstFocus ?: songFirstFocus`（约 L320）：有代表专辑仍回代表专辑第一张（参考 7→8）；无代表专辑回同列第一行第一首。
  - `RankGrid` 的 `secondRowFocus` 参数拆为 `secondRowUpFocus`（仅第二行第一首 ↑）与 `nextSectionFocus`（第二行 ↓ 用，值不变，仍为 `featuredFirstFocus ?: albumFirstFocus`）；调用点约 L500，参数约 L611–612，up / down 分支约 L674–688。
  - 列 0 第二行 ↑ 仍带 `?: top` 同列兜底；专辑行 ↑ 仍走默认几何，不新增显式链接；未改几何 / 其他焦点链。
- **单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；`:app:testDebugUnitTest`）；**无新增单测**（Robolectric 下 clickable-only 焦点树不可驱动，项目既有口径如此；`ArtistPageLayoutTest` 5/5 通过）；日志 `_work/artist-no-featured-nav-fix-2026-12-31/verify/unit-test.log`。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-artist-up-loop-fix-2026-12-31.apk`（**24,526,563 bytes**，SHA-256 `657fe3c914beb7018d2b522eec116833550c5dcfc821131a45961f22773930e6`，release / 0.1.2 / versionCode 3；`zipalign -c -v 4` 通过、`apksigner verify` v2/v3 通过，证书 SHA-256 `e4ac308ce968461c38ece01ae49fc1aa2260cc100fd4b9cb6eb9418e4db92e12`；已装电视 `192.168.6.182:5555` 并 AOT `arm: [status=speed]`；安装前设备内为 44.69 包 `b67f2853…b79`，安装后设备内 `base.apk` SHA 与本包一致；冷启动 TotalTime 1214ms，启动前设备内为 TWICE 页、冷启动后停在首页 `00-launched.png`）；上一测试包 `_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`（`b67f2853…b79`，44.69）被本包取代；正式包仍 0.1.2 / ui80。
- **真机 / 证据**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080）：**TWICE（无代表专辑）**——从播放圆钮默认焦点：↓ 第一行第一首「Breakthrough」→ ↓ 第二行第一首「21:29」→ ↓ 专辑行第一张「BETWEEN 1&2」→ ↑ 回「21:29」→ **↑ 到「Breakthrough」**（修复前会回到专辑行第一张）→ ↑ 到播放圆钮，循环打破。其他列回归：第二行「Trick It」↑→同列「Love Foolish」；专辑行第四张「More & More - EP」↑→第二行第三列「Rainbow」，均与修复前帧逐字节一致。专辑详情返回路径回归：焦点在「21:29」→ ↓ 专辑第一张 → OK 进专辑页 → 返回，焦点精确回到专辑第一张 → ↑「21:29」→ ↑「Breakthrough」，均与修复前对应帧逐字节一致。最终画面已恢复到 TWICE 页「21:29」焦点（`32` / `38`），与测试前 `00-current.png` 逐字节一致。**陶喆（有代表专辑）回归**：播放 → ↓ 第一行第一首「月亮代表谁的心」→ ↓ 第二行第一首「今天晚间新闻」→ ↓ 代表专辑左卡《黑色柳丁》→ → 右卡《I'm O.K.》→ ↓ 专辑行第一张 → ↑ 代表专辑左卡 → ↑ 第一行第一首「月亮代表谁的心」→ ↑ 播放；另验 7→8（第二行第一首 ↑→代表专辑左卡，与下到左卡同帧）与 6→7（右卡 ↑→第二行第一首），均正常。证据 `_work/artist-no-featured-nav-fix-2026-12-31/verify/`（`README.md`、`00-launched.png`、`05-twice-artist.png`、`06…11` 上下序列、`12…16` 其他列 / 专辑行回归、`20…30` 陶喆回归、`33…37` 专辑详情返回回归、`32-final-twice-2129.png` / `38-final-twice-2129.png`、`unit-test.log`、`assemble-release.log`、`install.log`、`aot.log`、`apk-sha256.txt`、`apk-verify.txt`、`zipalign-check.txt`、`device-apk-sha256.txt`、`pre-install.txt` 等）；复现记录 `_work/artist-no-featured-nav-2026-12-31/README.md`（13 张截图）；两个目录均不入库。
- **已知边界**：**无新增单测**（Robolectric 下 clickable-only 焦点树不可驱动，项目既有口径如此；`ArtistPageLayoutTest` 5/5 通过）；未改几何 / 其他焦点链 / 有代表专辑路径（4→5 / 6→7 / 7→8 / 8→9 / 9→8 / 左卡 ↑→第一行第一首保持）；7→8 仍依赖 featured row 已组合（既有前提，与 4→5 相同，本次未改变）；本轮之前 44.69 的未验证项 / 边界保持不变（详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏 / 进播放页、播放页「查看歌手」入口）；**本轮尚无用户验收记录**。
- **状态**：代码 `20860cd`（父提交 `25a6385`；本地 main，**未 push、未发版**）；文档本轮同步（7 源 + 7 dist）；qa-device 44.70、design-spec v41；交接 `handoff-session-artist-no-featured-upfix-2026-12-31.md`；证据 `_work/artist-no-featured-nav-fix-2026-12-31/verify/`。

## [未发布] — 2026-12-31 · 进入歌手页过渡页（`ac142b4`，44.69）

- **需求 / 口径**（2026-12-31）：进入歌手页增加与专辑页同款的过渡页——先铺一屏**实心取色底** + 居中 **72sp 白字**歌手名，标题 260ms 淡入、最短展示 1000ms、等详情就绪（最多 5s 兜底）、标题 1.00–1.50s 淡出、背景 1.25–1.60s 淡出；纯展示、不消费按键；过渡期间离开该歌手页立即清除。
- **实现**（提交 `ac142b4` `feat: 进入歌手页增加与专辑页同款的过渡页`，5 文件 +353/−147；父提交 `6bc15a0`）：
  - 新增 `ui/screens/CoverSplash.kt`：把 `AlbumSplash` 的实心取色底、居中 72sp 白字标题（`StretchedText`，最多 2 行、带投影）、260ms 标题淡入、最短展示 1000ms、等详情就绪、5s 兜底、标题 1.00–1.50s 淡出、背景 1.25–1.60s 淡出的渲染与时间轴抽为公共 `CoverSplash(guid, title, tint, shownAtMs, detailReady, onDismiss)`；纯展示、不消费按键；`LaunchedEffect` / `Animatable` 的 key 只含 `guid` + `shownAtMs`（`detailReady` 不进 key，避免淡出途中重启）。
  - `ui/screens/AlbumSplash.kt` 改为薄包装（行为不变）；新增 `ui/screens/ArtistSplash.kt` 薄包装（就绪条件 `artistDetail?.artist?.guid == guid`；离开该歌手页立即收）。
  - `ui/AppViewModel.kt`：新增 `ArtistSplash(guid, title, tint, shownAtMs)` 数据类、`artistSplash` 状态、`dismissArtistSplash(guid)`、`artistSummary(guid)`；`openArtist` 同步置位，标题只从现有歌手摘要取（资料库艺人 / 搜索艺人 / 首页 hero `OpenArtist` / 当前专辑详情 `artists` / 当前播放曲目 `artists` / `libraryRecentAlbums`、`libraryAlbums`、`searchAlbums` 的 `artists` 兜底）；取色后台走 `FnHttp.coverUrl(coverId, AlbumMetrics.COVER_URL_SIZE=1000)` + `CoverLoader.load(..., COVER_TARGET_PX=740)` + `ArtworkTone.albumBackdropColor`（与专辑同口径）；`tintSeq` + guid + `shownAtMs` 过期保护；摘要封面与详情不同则用详情重取；就绪条件 `artistDetail?.artist?.guid == guid`。
  - `ui/AppRoot.kt`：在 `AlbumSplash(vm)` 后调用 `ArtistSplash(vm)`（同层、toast 之下）。
  - 过期清理：过渡期间离开该歌手页（返回 / 双击回顶栏 / 打开别的详情 / 进播放页）立即清掉；`dismissArtistSplash(guid)` 只清当前 guid。
  - 额外修了一个既有并发问题：`openArtist` 增加请求序号 `artistDetailRequest`，只采纳最新一次请求的歌手详情 / 错误 / `detailLoading`，避免 A 的慢详情覆盖 B；**未改 `openAlbum`**。
  - **未改** `ArtistScreen`；播放页「查看歌手」入口暂不处理（当前该入口本身不关闭播放页，过渡页会立即收起）；取色算法与专辑页相同，但**歌手页本身是整屏写真、不是取色底**，过渡页淡出后直接露出歌手页（不要写成「歌手页底色同色无缝衔接」）。
- **单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**；`:app:testDebugUnitTest`）；**无新增测试**。
- **产物**：最终 release 签名测试包 `_work/apk/fnmusictv-0.1.2-artist-splash-fix-2026-12-31.apk`（**24,526,563 bytes**，SHA-256 `b67f285367d61bf3ed628fada0373d95689aa908feb90e425ed629073e547b79`，release / 0.1.2 / versionCode 3；`zipalign -c 4` 通过、`apksigner verify` v2/v3 通过；已装电视 `192.168.6.182:5555` 并 AOT `arm: [status=speed]`；设备内 `base.apk` SHA-256 与包一致）；首包 `_work/apk/fnmusictv-0.1.2-artist-splash-2026-12-31.apk`（SHA-256 `f4468104066770f945d19c8ace9bdc9903cb1e4f44b74cfc0688d59cc0362655`）已被 final 包取代（首包无详情请求序号修复）；上一测试包 `_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`（`2767ead0…35bc`，44.68 + 44.68 补充）被本包取代；正式包仍 0.1.2 / ui80。
- **真机 / 证据**（2026-12-31，电视 `192.168.6.182:5555`，1920×1080）：**首包**——首页 hero「更多陶喆的作品」→ 出现实心取色底 + 居中「陶喆」，约 1.6s 后进入歌手页；返回键在过渡期间按下可直接回首页并恢复卡片焦点；资料库「艺人」→ 王菲：出现「王菲」过渡页；专辑页歌手链接（THE TORTURED POETS… / Taylor Swift）→ 出现「Taylor Swift」过渡页。**最终包**——再次验证首页 hero「更多王菲的作品」出现取色底 + 居中「王菲」；搜索 "Taylor" → 歌手结果 Taylor Swift 出现取色底 + 居中「Taylor Swift」，随后进入歌手页。证据 `_work/artist-splash-2026-12-31/verify/`（`09-splash-attempt.png`、`16-library-artist-splash.png`、`22-album-to-artist-splash.png`、`25-final-splash.png`、`31-search-artist-splash.png`、`11-back-during-splash.png`、`apk-sha256-fix.txt`、`device-apk-sha256-fix.txt`、`aot-state-fix.txt`、`apk-verify-fix.txt`、`zipalign-check-fix.txt`、`build2.log`、`README.md` 等；该目录不入库）。
- **已知边界**：**无新增单测**（本轮未加测试）；**未验证**：详情慢 / 失败 / 5s 兜底、过渡中双击回顶栏、过渡中进播放页、播放页「查看歌手」入口；播放页「查看歌手」入口未改（当前入口本身不关闭播放页，过渡页会立即收起）；未改 `openAlbum` 的专辑详情请求竞态；取色算法与专辑页相同，但歌手页本身是整屏写真、不是取色底——过渡页淡出后直接露出歌手页（不要写成「歌手页底色同色无缝衔接」）；**本轮无用户口述验收记录**。
- **状态**：代码 `ac142b4`（父提交 `6bc15a0`；本地 main，**未 push、未发版**）；文档本轮同步（7 源 + 7 dist）；qa-device 44.69、design-spec v40；交接 `handoff-session-artist-splash-2026-12-31.md`；证据 `_work/artist-splash-2026-12-31/verify/README.md`。

## [未发布] — 2026-12-31 · 返回首页首帧直达卡片（`7d09f40`，44.68 补充）

- **用户反馈 / 需求**（2026-12-31 凌晨，用户实测 44.68 首包后）：返回首页时顶栏「主页」先闪一下白色气泡（NavBar `entryPill` 约 400ms），约 0.4s 后才到卡片；要求返回首页**第一帧就直达卡片**（不闪顶栏、不从首页顶部滚过去），并确认「点顶栏『主页』回首页时焦点落顶栏、不还原卡片；只有返回键 / 关闭播放页 / 详情返回才还原」。口径来源：`.dsh-handoff/handoff-session-home-focus-return-2026-12-31.md` / `rework-player-play-modes-2026-12-30.md` §1.6。
- **实现**（提交 `7d09f40` `fix: 返回首页首帧直达卡片（去顶栏气泡/恢复滚动，44.68 补充）`，5 文件 +267/−115；父提交 `102b0c4`）：
  - `ui/AppViewModel.kt`：新增 `HomeReturn(focusKey, pageScroll, heroScroll, recentScroll, newScroll, favoriteScroll)`；`homeReturnFocus` 由 `homeReturn` 取代（登录成功 / `logout` / `selectNav` / `jumpToTopNav` 清空；`play` / `open` / `openAlbum` / `openArtist` / `closeOverlay` / `closePlayer` 不清）；新增 `goHomeByNav()`（先清 `homeReturn` 再 `closeOverlay()`），顶栏「主页」入口用。
  - `ui/PageWithNav.kt`：顶栏「主页」由 `vm.closeOverlay()` 改调 `vm.goHomeByNav()`（焦点落顶栏、不还原卡片）。
  - `ui/screens/HomeContent.kt`：`HomeCallbacks.onHomeCardActivated` 改收 `HomeReturn`；`HomeContent(restoreHome, onRestoreHomeConsumed)`（默认参数）；页面纵向 + hero / recent / new / favorite 四条横向行 `ScrollState` 提升到页面级，`rememberScrollState(initial = restoreHome?.… ?: 0)` 首帧恢复离开时位置（不先回顶部再滚）；点卡片时在点击瞬间组装 `HomeReturn` 上报；`NavBar(entryPillVisible = restoreHome == null)` 恢复卡片时首帧不显示顶栏「主页」白气泡（消费后不补闪；回退顶栏时顶栏获焦后气泡照常出现）；`LaunchedEffect(Unit)` 去掉 `sectionTops` 就绪等待，焦点重试改为 16ms + 32ms×9（10 次），成功 / 失败消费 `onRestoreHomeConsumed`，卡不存在 / 失败回退顶栏；`latestCardFocus` / `key(card.id / guid)` / `navFocused` 放弃等 44.68 机制保留。
  - `ui/screens/HomeScreen.kt`：接线 `restoreHome = vm.homeReturn`、`onRestoreHomeConsumed = { vm.homeReturn = null }`、`onHomeCardActivated = { vm.homeReturn = it }`。
  - `HomeFocusReturnTest.kt`（8→9 例）：新增 `restoreHomeScrollValuesAreAppliedAndCapturedOnCardClick`（滚动快照首帧应用 + 点击时捕获）；其余用例改为断言 `HomeReturn` 快照。
- **单测**：全量 **257 例 = 255 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**）；`HomeFocusReturnTest` 9/9、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-home-focus-return-fix-2026-12-31.apk`（**24,510,179 bytes**，SHA-256 `2767ead09dac64de2f0033b90e4a2d7d8eca1f76a4568e48ccda6a01081235bc`，release / 0.1.2 / versionCode 3；含 `7d09f40` + `102b0c4` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-home-focus-return-2026-12-31.apk`（`0c47ee22…b19c`，44.68 首包）已被本包取代（安装前设备内即该包）；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**44.68 首包用户已实测并反馈「顶栏『主页』先闪白气泡约 0.4s 再到卡片」（未通过验收），已由 44.68 补充 `7d09f40` 修复；44.68 + 44.68 补充用户已确认无问题（2026-12-31 凌晨，口述验收通过）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/home-focus-return-fix-2026-12-31/verify/10-installed-home.png`），未发送任何遥控按键；安装前后设置一致（`volume_music=5`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Awake`、`mStayOn=false`）。证据 `_work/home-focus-return-fix-2026-12-31/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`apk-verify.txt`、`apk-sha256.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`settings-post.txt`、`zipalign-check.txt`、`head-commit.txt`、`dexdiff.txt`、`10-installed-home.png`）；无 44.68 行为真机截图 / 录屏 / 测量。44.68 首包证据 `_work/home-focus-return-2026-12-31/verify/`（保留为历史，README 标注被取代）。
- **已知边界**：① 恢复首帧位置后焦点请求会触发既有 `focusSection` / `revealCard`；正常遥控浏览快照≈锚点，若离开时滚动动画未结束或触摸滚动到非锚点，焦点落位后可能小幅回锚；② 数据刷新排序 / 卡片被移除：还原成功后若卡片再被移除无自动回退（低概率）；③ 卡片缺失时仍按快照恢复滚动再回退顶栏，极端情况可能看到一次回顶；④ Robolectric 下 clickable 卡不能持焦，首帧视觉 / 气泡 / 焦点真机验收；⑤ 双击返回从单层详情回首页不经过 `jumpToTopNav` 的既有路径（若需要可后续处理，不写入本轮通过）。
- **状态**：代码 `7d09f40`（父提交 `102b0c4`；本地 main，未 push、未发版）；文档本轮同步（44.68 + 44.68 补充 / 7 源 + 7 dist）；qa-device 44.68 / 44.68 补充、design-spec v39（含 v39 补充）；交接 `handoff-session-home-focus-return-2026-12-31.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.68 + 补充更新）；证据 `_work/home-focus-return-fix-2026-12-31/verify/README.md`。

## [未发布] — 2026-12-31 · 返回首页聚焦刚才点开的卡片（`102b0c4`，44.68）

- **用户反馈 / 需求**（2026-12-30 晚 / 31 凌晨）：从首页点进任意卡片（歌单 / 为你精选 / 喜爱歌曲 / 专辑 / 最近播放等）再返回首页后，焦点没有回到刚才点进去的那张卡片，而是回到顶栏「主页」；要求返回首页时焦点回到刚才点开的卡片。口径来源：`.dsh-handoff/handoff-session-home-focus-return-2026-12-31.md` / `rework-player-play-modes-2026-12-30.md` §1.6。
- **口径**：首页卡片 key = `hero:<HeroCard.id>` / `recent:<album.guid>` / `new:<album.guid>` / `favorite:<track.guid>`；点卡片时先上报 key 再执行原动作；返回首页（关闭播放页 / 关闭 overlay 回首页 / Back 返回）若该卡仍在首页数据，焦点请求到该卡（由现有 `focusSection` / `revealCard` 把分区与横向行滚到该卡），不再聚焦顶栏「主页」；若卡已不在数据 / 还原失败则消费 key 并回退顶栏「主页」；首次冷启动仍聚焦顶栏「主页」；顶栏换根（`selectNav`）、双击返回落顶栏（`jumpToTopNav`）、退出登录 / 重新登录清空待还原 key；关闭 overlay / 关闭播放页回首页保留；队列页 / 播放页 44.62～44.67 行为不变。
- **实现**（提交 `102b0c4` `fix: 返回首页聚焦刚才点开的卡片（44.68）`，4 文件 +497/−61；父提交 `2100c60`）：
  - `ui/AppViewModel.kt`（+14）：新增 `homeReturnFocus: String?`（登录成功 / `logout` / `selectNav` / `jumpToTopNav` 清空；`play` / `open` / `openAlbum` / `openArtist` / `closeOverlay` / `closePlayer` 不清）。
  - `ui/screens/HomeScreen.kt`（+3）：传 `restoreFocusKey = vm.homeReturnFocus`、`onRestoreFocusConsumed = { vm.homeReturnFocus = null }`，`HomeCallbacks.onHomeCardActivated = { vm.homeReturnFocus = it }`。
  - `ui/screens/HomeContent.kt`（+263/−61）：`HomeCallbacks.onHomeCardActivated`（默认 `{}`）、`HomeContent(restoreFocusKey, onRestoreFocusConsumed)`（默认参数）；`HeroRow` / `AlbumRow` / `TrackRow` 的 `FocusRequester` 提升到页面级并按 `hero:` / `recent:` / `new:` / `favorite:` 建 `cardFocus` 映射（喜爱歌曲只覆盖渲染前 20 首）；节点按 `key(card.id / album.guid / track.guid)` 绑定；首次组合 `LaunchedEffect(Unit)` 优先 6 次短重试（先 80ms 后 60ms×5）`requestFocus()`，成功消费 key 并跳过顶栏「主页」循环；`navFocused` 时放弃；`latestCardFocus`（`rememberUpdatedState`）跟随刷新后的映射；失败 / 卡不存在消费 key 回退原顶栏循环。
  - 新增 `HomeFocusReturnTest.kt`（+278，8 例）：4 类卡片点击先上报 key 再调原回调；`recent` / `missing` 待还原 key 只消费一次；冷启动不消费；`AppViewModel` 契约（`open` / `closeOverlay` 不清、`selectNav` / `jumpToTopNav` 清）。
- **单测**：全量 **256 例 = 254 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**46 个测试类**）；`HomeFocusReturnTest` 8/8（新增）、`HomeExitBackTest` 3/3、`PlayerPauseChromeTest` 6/6、`PlayerModesUiTest` 14/14、`HomeScreenshotTest.renderHome` 通过。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-home-focus-return-2026-12-31.apk`（**24,510,179 bytes**，SHA-256 `0c47ee2276709755a75383d5ca90fa551880b2957b23a9b3665a0d305c85b19c`，release / 0.1.2 / versionCode 3；含 `102b0c4` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（`82b08530…ba5d4`，44.67）已被本包取代；**本包随后被 44.68 补充 `home-focus-return-fix` 包（`2767ead0…35bc`）取代**；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**用户实测 44.68 首包后反馈「返回首页时顶栏『主页』先闪一下白色气泡（约 0.4s）再到卡片」（首包未通过验收），已由 44.68 补充 `7d09f40` 修复**；首包 agent 只做到安装 + AOT + 冷启动停在首页（`_work/home-focus-return-2026-12-31/verify/10-installed-home.png`），未发送任何遥控按键；44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）保留；44.65 未单独记录验收；44.64 用户口述验收通过；3 秒收藏提示 3 秒时长未单独验证。证据 `_work/home-focus-return-2026-12-31/verify/`（`README.md`、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`apk-verify.txt`、`apk-sha256.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`dexdiff.txt`、`10-installed-home.png`；`build-report.txt` 由构建 agent 写入）；无 44.68 行为真机截图 / 录屏 / 测量。
- **已知边界**（首包口径；① 已由 44.68 补充的 `goHomeByNav` 处理；其余由补充改写为首帧恢复 / 新边界，见上条）：① `PageWithNav` 根页顶栏「主页」走 `closeOverlay` 而非 `selectNav`——若从首页 hero 卡片（`OpenRecent` / `OpenNew`）进 Library / NewReleases 再点顶栏「主页」，`homeReturnFocus` 会保留并还原到 hero 卡；从其他路径进根页无此 key，不受影响；② 首页数据刷新 / 排序变化已用 `key()` 绑定与 `latestCardFocus` 缓解，卡移出横向可视区可能需再按一次方向键才 reveal；③ hero 卡被刷新移除时回退顶栏；④ 卡片点击后原动作未跳转（如喜爱歌曲为空）时 key 可能残留，后续点击 / 导航覆盖；⑤ Robolectric 下 clickable 卡不能持焦，焦点真机验收。
- **状态**：代码 `102b0c4`（父提交 `2100c60`；本地 main，未 push、未发版）；**已被 44.68 补充 `7d09f40` 取代**；文档本轮同步（44.68 + 44.68 补充 / 7 源 + 7 dist）；qa-device 44.68 / 44.68 补充、design-spec v39（含 v39 补充）；交接 `handoff-session-home-focus-return-2026-12-31.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.68 + 补充更新）；证据 `_work/home-focus-return-2026-12-31/verify/README.md`（首包，已被取代）。

## [未发布] — 2026-12-30 · 从别页进入播放页默认隐藏底部控制栏（`31f0ab2`，44.67）

- **需求 / 口径**（2026-12-30 晚，用户追加并逐条确认）：① 从**别的页面进入播放页**（首页「为你精选」、喜爱歌曲、专辑页「播放」、顶栏「正在播放」等**所有进入方式**）默认不显示底部控制栏；② **进入时已暂停**也默认隐藏（按任意键再唤出）；③ **第一下按键沿用旧隐身态规则**：任意键只唤出控制栏并消费该键（不切歌 / 不暂停 / 不快进快退）；④ 只影响「进入播放页」那一下——队列页返回（队列按钮 OK：播放页控制栏显示 + 焦点队列按钮）等页内行为不受影响；⑤ 44.53 暂停常显保留：进入播放页之后**播放过**再真正暂停（`isPlaying` true→false）仍展开；**进入瞬间的暂停不再自动展开**。口径来源：`.dsh-handoff/handoff-session-player-entry-hidden-2026-12-30.md` / `rework-player-play-modes-2026-12-30.md` §1.2 / §1.3。
- **实现**（提交 `31f0ab2` `feat: 从别页进入播放页默认隐藏底部控制栏`，3 文件 +92/−10：`AppRoot.kt` +2 / `PlayerScreen.kt` +14/−5 / `PlayerPauseChromeTest.kt` +76/−5；父提交 `1f17145`）：
  - `ui/AppRoot.kt`：播放页调用点新增 `chromeInitiallyVisible = false`。
  - `ui/screens/PlayerScreen.kt`：`chromeInitiallyVisible` 默认仍为 true（仅预览 / 截图 / 测试直接使用本组件时保留旧画面）；新增 `pauseRevealArmed`（初值 `state.isPlaying`）；`LaunchedEffect(state.isPlaying)` 在 `isPlaying` 时清 `suppressPauseReveal` 并置 `pauseRevealArmed=true`，`!isPlaying` 分支仅在 `!suppressPauseReveal && pauseRevealArmed` 时展开控制栏；保留 44.66 补充的 2s 抑制窗口。
  - `PlayerPauseChromeTest.kt`：改写 `pausedChromeShowsImmediatelyAndStaysVisible` → `pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible`；新增 `pausedEntryStaysHiddenUntilFirstDirectionDown` / `playingEntryStartsWithChromeHiddenUntilFirstKey`；增 `toggleCount` 与 `press()` helper；保留 `resumeRestoresFiveSecondAutoHide` 与暂停图标 2 例（4→6）。
- **单测**：全量 **248 例 = 246 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**）；`PlayerPauseChromeTest` 4→**6**（6/6）；`PlayerModesUiTest` 14/14。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `82b0853067c9c5860d0af6d93332d2e0978dd9e676f4b32c3a5db44b381ba5d4`，release / 0.1.2 / versionCode 3；含 `31f0ab2` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（`5360cfe7…0f55`，44.66 + 44.66 补充）已被本包取代；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**44.67 行为用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/player-entry-hidden-2026-12-30/verify/10-installed-home.png`），未发送任何遥控按键，音量 / 代理 / 关屏未改动（安装前后一致：`STREAM_MUSIC streamVolume:24`、`http_proxy=:0`、`stay_on_while_plugged_in=0`）。证据 `_work/player-entry-hidden-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；无 44.67 行为真机截图 / 录屏 / 测量。
- **已知边界**：① 从顶栏「正在播放」进入时若播放器瞬间缓冲 / 切歌造成 `isPlaying` true→false，`pauseRevealArmed` 已为 true 仍可能拉出控制栏（弱网待观察）；② 进入时暂停 → 控制栏隐藏，首下按键唤出后因暂停态按暂停常显（不再 5s 收起，需返回关闭）；③ PreviewActivity / 离线预览画面不变（`PlayerScreen` 默认 `chromeInitiallyVisible=true`）；④ 44.66 补充 `suppressPauseReveal` 2s 抑制窗口保留。
- **状态**：代码 `31f0ab2`（父提交 `1f17145`；本地 main，未 push、未发版）；文档本轮同步（44.67 / 7 源 + 7 dist）；qa-device 44.67、design-spec v38；交接 `handoff-session-player-entry-hidden-2026-12-30.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.67 更新）。**44.67 / 44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过保留。**

## [未发布] — 2026-12-30 · 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（`ac224fe`，44.66 补充）

- **用户反馈 / 需求**（2026-12-30 晚，用户实测 44.66 首包）：用户反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」。要求：队列页封面卡片 OK 切歌（别的歌）退出后，播放页控制栏保持隐藏；真正暂停仍按既有「暂停常显」；其它 44.66 行为不变。口径来源：`.dsh-handoff/handoff-session-queue-nav-2026-12-30.md` / `rework-player-play-modes-2026-12-30.md` §1.3。
- **根因**：OK 切歌 `seekTo` 新曲并重新缓冲，ExoPlayer 先报 `isPlaying=false` 后恢复 `true`；旧实现 `LaunchedEffect(state.isPlaying)` 只要 `!isPlaying` 就触发暂停常显，把 `confirmSelection` 刚隐藏的播放页控制栏重新拉出。
- **实现**（提交 `ac224fe` `fix: 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（44.66 补充）`，2 文件 +64/−2：`PlayerScreen.kt` +25/−1 / `PlayerModesUiTest.kt` +39/−1；父提交 `fa17a0e`）：
  - `ui/screens/PlayerScreen.kt`：新增 `QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L` 与 `suppressPauseReveal`；`confirmSelection(index)` 置 `suppressPauseReveal=true`；`LaunchedEffect(state.isPlaying)` 改为 `isPlaying → suppressPauseReveal=false`、`!isPlaying && !suppressPauseReveal → 常显`；新增 `LaunchedEffect(suppressPauseReveal)` 2s 定时兜底。
  - `PlayerModesUiTest.kt`：`setPlayer` 新增 `afterSelect` 钩子；新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`（OK 切歌缓冲瞬时暂停 600ms 后控制栏仍隐藏；恢复播放 400ms 后仍隐藏；之后真正暂停控制栏出现）。
- **单测**：全量 **246 例 = 244 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**）；`PlayerModesUiTest` 13→**14**（14/14）；`PlayerPauseChromeTest` 4/4。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `5360cfe7371bab2c30c93e0b196d7d0ad21e57048d1a311aa11ac891b1c50f55`，release / 0.1.2 / versionCode 3；含 `ac224fe` + `fa17a0e` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（`05d637a6…f9323`，44.66 首包 `fa17a0e`）已被本包取代；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**修复后真机未经 agent 按键验证；用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/queue-nav-fix-2026-12-30/verify/10-installed-home.png`），未发送任何遥控按键，音量 / 代理 / 关屏未改动（安装前后一致：`STREAM_MUSIC streamVolume:23`、`http_proxy=:0`、`stay_on_while_plugged_in=0`）。证据 `_work/queue-nav-fix-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`unit-test-counts.txt`、`assemble-release.log`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；无 44.66 补充行为真机截图 / 录屏 / 测量。
- **已知边界**：2s 抑制窗口 `QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` 仅覆盖切歌瞬间，`isPlaying` 回 true 立即清抑制、2s 定时兜底；**若真正暂停恰发生在切歌后 2s 内且随后一直 `false`，控制栏不会自动补显示（需任意键唤出）**；窗口后真正暂停仍常显；仅 `confirmSelection` 路径置抑制；44.66 首包其余边界（暂停态退出隐藏控制栏、Robolectric 下 clickable 圆钮 / 队列按钮不能持焦、模式切换重排回当前曲、队列按钮 ↑ 仍回上次圆钮）保留。
- **状态**：代码 `ac224fe` + `fa17a0e`（父提交 `fa17a0e`；本地 main，未 push、未发版）；文档本轮同步（7 源 + 7 dist）；qa-device 44.66 补充、design-spec v37；交接 `handoff-session-queue-nav-2026-12-30.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.66 + 补充更新）。44.66 功能用户已实测并反馈「OK 切歌后控制栏没立刻隐藏」，已由 `ac224fe` 修复；修复后用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过保留。

## [未发布] — 2026-12-30 · 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（`fa17a0e`，44.66）

- **需求 / 口径**（2026-12-30 晚，用户追加并逐条确认）：① **圆钮 ↑**：队列页底部控制栏圆钮行全部 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）按 ↑ → 焦点回**上次浏览的那张封面卡片**（`browseIndex` 对应卡；例：a 播放中、浏览到 c → ↓ 随机 → ↑ 回 c）；控制栏保持显示；增益展开时 ↑ 仍调档位。② **返回键**：焦点在封面卡片（控制栏可见或隐藏）→ 直接退出队列页回播放页（封面飞回、控制栏同步淡出；落播放页时控制栏隐藏、焦点根节点）；焦点在控制栏（圆钮 / 队列按钮）→ 先收起控制栏、焦点回上次浏览的卡片（不重置到当前曲），仍在队列页，再按返回才退出（隐藏控制栏 + 根节点）。③ **5s 自动收起**：播放中保留最后浏览位置（不重置到当前曲），焦点回该卡。④ **封面卡片 OK**：确认逻辑不变（别的歌切歌 / 当前曲只关列表），退出后播放页控制栏隐藏、焦点根节点。⑤ **队列按钮 OK**：保持 44.62：播放页控制栏显示 + 焦点队列按钮。⑥ 44.62 / 44.64 / 44.65 其它行为保持。口径来源：`.dsh-handoff/handoff-session-queue-nav-2026-12-30.md` / `rework-player-play-modes-2026-12-30.md` §1.3。
- **实现**（提交 `fa17a0e` `fix: 队列页圆钮↑回卡片 / 卡片返回直退 / 退出隐藏控制栏`，4 文件 +147/−59：`PlayerScreen.kt` / `PlayerChrome.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`）：
  - `ui/player/PlayerChrome.kt`：`PlayerControlBar` 新增 `queueCoverFocus` 参数；`circleUpFocus = if (queuePage) queueCoverFocus else FocusRequester.Cancel`，5 颗圆钮 `upFocus` 全部改用该值；队列按钮 ↑ 仍按 `lastCircle` 回上次圆钮；增益展开时 `GainCapsuleButton` 先吞 ↑ 调档。
  - `ui/player/PlayerQueueFlow.kt`：`PlayerCoverFlow` 新增 `onFocusChanged: (Boolean) -> Unit = {}`，封面行 `onFocusChanged { onFocusChanged(it.isFocused) }`；`snapScroll` 注释同步（不再用于「收起控制栏回当前曲」）。
  - `ui/screens/PlayerScreen.kt`：新增 `coverRowFocused`；`exitQueueToPlayer()`（`returnFocusToQueue=false; revealToShuffle=false; coverFlowVisible=false; controlsVisible=false`）、`confirmSelection` 同口径；`closeQueueFlow` 仅保留给队列按钮 OK；`hideQueueControls()` 不再重置 `browseIndex`/`snapScroll`；`handleDismissChrome` 队列分支 `if (controlsVisible && !coverRowFocused) hideQueueControls() else exitQueueToPlayer()`；自动收起不再重置 `browseIndex`；`onMove` 收起条件收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`；`onBack = ::exitQueueToPlayer`；`PlayerControlBar` 传 `queueCoverFocus = coverRowFocus`。
  - `PlayerModesUiTest.kt`：拆 `queuePageHiddenControlsAndDownRevealsThemThenBackLayers` → `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome` / `queuePageHiddenControlsBackExitsWithHiddenChrome` / `queuePageAutoHideKeepsLastBrowsedCard`；OK 退出断言改为控制栏隐藏 + `player-root` 获焦（10→13）。
- **单测**：全量 **245 例 = 243 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**）；`PlayerModesUiTest` 10→**13**（13/13）。（**44.66 补充 `ac224fe` 后为 246 = 244 + 2、`PlayerModesUiTest` 14，见上条**。）
- **产物**：APK `_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `05d637a6848de6681fea00c20e2252d50aab2b659d79d97c0d43a859663f9323`，release / 0.1.2 / versionCode 3；含 `fa17a0e` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；**该 44.66 首包已被 44.66 补充包 `queue-nav-fix` 取代**；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**用户实测 44.66 首包后反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」——首包未通过验收，问题已由 44.66 补充 `ac224fe` 修复（见上条）；修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/queue-nav-2026-12-30/verify/10-installed-home.png`），未发送任何遥控按键，音量 / 代理 / 关屏未收尾确认。证据 `_work/queue-nav-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`assemble-release.log`、`apk-verify.txt`、`pre-install.txt`、`install.log`、`aot.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；无 44.66 行为真机截图 / 录屏 / 测量。
- **已知边界**：暂停态退出队列页回到播放页时控制栏同样隐藏（按用户确认的「退出隐藏」口径；`LaunchedEffect(state.isPlaying)` 不会在退出瞬间重新拉起控制栏）；Robolectric 下 clickable-only 圆钮 / 队列按钮不能持焦，圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证；模式切换重排队列仍按 44.62 回到当前曲；队列按钮 ↑ 仍回上次圆钮；增益展开时 ↑ 仍调档位；退出动画（封面 `FLOW_EXIT_MS=460ms` / 控制栏淡出 `CHROME_FADE_OUT_MS=350ms`）与新焦点口径见代码。
- **状态**：代码 `fa17a0e`（父提交 `b7f261b`；本地 main，未 push、未发版）；44.66 首包已被 44.66 补充包取代；44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过保留；3 秒收藏提示（`bb7a66d`）3 秒时长仍未单独验证；2 秒记录保留为历史；文档本轮同步（7 源 + 7 dist）；qa-device 44.66、design-spec v37；交接 `handoff-session-queue-nav-2026-12-30.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.66 + 补充更新）。

## [未发布] — 2026-12-30 · 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏（`dc710c1`，44.65）

- **需求 / 口径**（2026-12-30 晚，用户验收通过 44.64 后追加）：队列页封面卡片上按 **←/→** 浏览 / 切歌时，**直接隐藏底部控制栏**；焦点仍在封面卡片、浏览位置保留（不回当前曲）；OK 确认切歌不变；控制栏隐藏时 ←/→ 行为不变；圆钮行内 ←/→ 不受影响。口径来源：`.dsh-handoff/handoff-session-queue-arrow-hide-2026-12-30.md` / `rework-player-play-modes-2026-12-30.md` §1.3。
- **实现**（提交 `dc710c1` `fix: 队列页封面卡片 ←/→ 浏览时直接收起底部控制栏`，2 文件 +11/−1）：
  - `ui/screens/PlayerScreen.kt`：`PlayerCoverFlow(onMove = { delta -> ... })` 在移动 `browseIndex` 后新增 `if (controlsVisible) { controlsVisible = false; revealToShuffle = false }`；只隐藏控制栏，**不调用 `hideQueueControls()`**（后者会 `snapScroll=true; browseIndex=queueIndex` 归位到当前曲），`snapScroll=false` 保持浏览位置；焦点路由 `coverFlowVisible && !controlsVisible → coverRowFocus` 把焦点留在封面行。
  - `PlayerModesUiTest.kt`：`enterQueuePageFocusesCurrentCoverWithControlsVisible` 扩展断言——按 `→` 不切歌（`selectedIndex` 仍为 `null`）、`advance(600)` 后控制栏已收起（「随机播放」不存在）、`playerCoverRow` 仍获焦。
- **单测**：全量 **242 例 = 240 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**）；`PlayerModesUiTest` 10/10（数量不变）。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `789f19f596e37c8b7c41535ec1edd392e9b7a34c1a0ec628276c2b2f32f64c3e`，release / 0.1.2 / versionCode 3；含 `dc710c1` + `001b5d2` + `bb7a66d` 3 秒 + `0c25267` + `1647e7b` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、冷启动停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（`8a1f13b1…35b9`，44.64；44.64 新焦点行为用户已自测通过，口述）已被本包取代；正式包仍 0.1.2 / ui80。
- **真机 / 证据**：**新行为未经 agent 真机按键验证；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中；44.66 已获用户口述确认无问题）**；agent 只做到安装 + AOT + 冷启动停在首页（`_work/queue-arrow-hide-2026-12-30/verify/10-installed-home.png`），未发送任何遥控按键，音量 / 代理 / 关屏等收尾未由 agent 确认。证据 `_work/queue-arrow-hide-2026-12-30/verify/`（`README.md`、`build-report.txt`、`unit-test.log`、`assemble-release.log`、`pre-install.txt`、`install.log`、`post-install.txt`、`launch.txt`、`10-installed-home.png`）；无 44.65 行为真机截图 / 录屏 / 测量。
- **已知边界**：暂停时控制栏不自动收起（常显），但 **←/→ 或返回仍可手动收起**；←/→ 收起后控制栏不会自动再出现（`isPlaying=false` 不再触发常显 effect），需 ↓ 唤回（或返回直接退出队列页）；队列首 / 末卡片按越界 ←/→ 同样会收起控制栏（浏览位置不变）；`onMove` 收起分支未额外判断 `coverFlowVisible`（依赖封面行仅在队列页可见 / 可聚焦），退出动画窗口 / 增益胶囊指针展开等极端路径未真机验证。
- **状态**：代码 `dc710c1`，文档本轮同步（7 源 + 7 dist），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.65、design-spec v36 / §8，交接 `handoff-session-queue-arrow-hide-2026-12-30.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.65 更新）。

## [未发布] — 2026-12-30 · 队列页默认焦点回到当前曲封面卡片（`001b5d2`，44.64；同包含 `bb7a66d` 收藏提示 3 秒）

- **需求 / 口径**（2026-12-30 晚用户确认）：进入队列页后默认焦点放在**当前播放歌曲的封面卡片**（不再落队列按钮），进入时底部控制栏仍显示；封面卡片 ←/→ 只移焦点不切歌、OK 确认（别的歌切歌并退出回播放页 / 当前曲只关列表回播放页）；封面卡片 ↓：**控制栏可见 → 随机播放圆钮**（`shuffleFocus`；翻译在队列页仍渐隐隐藏），控制栏隐藏 → 唤出控制栏并落随机播放（不变）；队列按钮仍可经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮；**暂停唤醒**（队列页控制栏因暂停出现）焦点回封面卡片（旧为队列按钮），属新口径直接结果；返回分层 / 5s 自动收起 / 暂停常显 / 队列 tab 当前页 / 歌词 tab 与进度条不可聚焦不变。口径来源：`.dsh-handoff/handoff-session-queue-cover-focus-2026-12-30.md` / `rework-player-play-modes-2026-12-30.md` §1.3。
- **实现**（提交 `001b5d2` `fix: 队列页默认焦点回到当前曲封面卡片（↓ 到随机播放）`，3 文件 +63/−18）：
  - `ui/screens/PlayerScreen.kt`：`LaunchedEffect(controlsVisible, coverFlowVisible)` 的 `coverFlowVisible && controlsVisible` 目标改为 `revealToShuffle ? shuffleFocus : coverRowFocus`；`coverFlowVisible`（隐藏）→ 封面行；新增 `focusCoverRowWhenReady()`（6×40ms 短重试）；预览 / 直接以队列页打开只落封面行、空队列不重试、重试改 `getOrDefault(false)`；5s 自动收起用最新 `queueIndex/queueSize`；`downFocus = if (coverFlowVisible) shuffleFocus else Cancel`；根节点仅在控制栏隐藏时消费 `↓` → `revealQueueControls()`。
  - `ui/player/PlayerQueueFlow.kt`：`PlayerCoverFlow` 新增 `downFocus` 参数，封面行 `focusProperties { up = Cancel; down = downFocus }`；`rememberUpdatedState(requestFocusOnBrowse)` 防止滚动完成把焦点从控制栏抢回封面行。
  - `PlayerModesUiTest.kt`：新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`；`queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补 `playerCoverRow` 初始焦点断言。
- **单测**：全量 **242 例 = 240 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**；`PlayerModesUiTest` 9→**10**）；`FavoriteToastTimingTest` 断言 3000 / 2500（`bb7a66d`，数量不变）。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `8a1f13b1200662d25ec09bb70805b0b8b1d78203170ce1d52349933c2ebd35b9`，release / 0.1.2 / versionCode 3；含 `001b5d2` + `bb7a66d` 3 秒 + `0c25267` + `1647e7b` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致、启动后停在首页）；上一测试包 `_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（`91dae9b7…adab`，44.63 补充 2 秒）已被取代；中途 3s 包 `_work/apk/fnmusictv-0.1.2-favorite-toast-3s-2026-12-30.apk`（`31a3feaf…96bf8`）亦已被取代；正式包仍 0.1.2 / ui80。
- **同包附带 · 收藏提示 3 秒（`bb7a66d`）**：`FavoriteToastTiming` `TOTAL_MS` 2000→**3000**、`HOLD_MS` 1500→**2500**（淡入 200 + 淡出 300 不变；`FavoriteToastTimingTest` 断言 3000 / 2500，`FavoriteToastUiTest` 同步）；仅代码 + 包，**未做 agent 真机验证、无 3 秒版录屏 / 时长对照**，3 秒时长未单独验证；`0c25267` 的 2 秒记录与 44.63 初版 1.7 秒记录保留为历史。
- **真机 / 证据**：**新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent / 用户具体截图或测量，细节以用户口述为准）**；3 秒时长未单独验证；agent 只做到安装 + AOT + 启动停在首页（`_work/queue-cover-focus-2026-12-30/verify/10-final-installed-home.png`），音量 / 代理 / 关屏等收尾未由 agent 确认。证据 `_work/queue-cover-focus-2026-12-30/verify/`（`README.md`、`wrap-up.txt`、`pre-install.txt`、`00-before.png`、`01-launch.png` 中间包、`10-final-installed-home.png`）；无新焦点行为真机截图 / 录屏 / 测量。
- **状态**：代码 `001b5d2` + `bb7a66d`，文档本轮同步（7 源 + 7 dist），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.64、design-spec v35 / §8，交接 `handoff-session-queue-cover-focus-2026-12-30.md`；返工手册 `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（已按 44.64 更新）。

## [未发布] — 2026-12-30 · 收藏提示时长调到 2 秒（0c25267，44.63 补充）

- **需求**：用户 2026-12-30 晚要求把播放页 / 队列页收藏右上角提示（44.63）的总时长从 1.7 秒调到 **2 秒**；其余（文案、几何、图标、阴影、焦点、底部收藏圆钮、切歌 / 进出队列 / 离开播放页收起）不变。
- **改动**（提交 `0c25267`，3 文件 +9/−9）：`FavoriteToastTiming` `TOTAL_MS` 1700→**2000**、`HOLD_MS` 1200→**1500**（淡入 200 + 淡出 300 不变；替换旧提示 120ms 快速退场不变）；`FavoriteToastTimingTest` 改为断言 2000 / 1500，`FavoriteToastUiTest` 同步；生产代码只改 `FavoriteToast.kt`。
- **单测**：全量 **241 例 = 239 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）、0 失败 / 0 错误，**45 个测试类**（数量不变）。
- **真机录屏 / 时长对照**（2026-12-30 晚，2s 测试包；电视 1920×1080）：`player-favorite-toast-demo-playing-2s-raw.mp4`（15.91s / 445 帧 ≈27.9fps）、30fps 规范化 `player-favorite-toast-demo-playing-2s-2026-12-30-30fps.mp4`（15.90s / 812,028 bytes）、提示区放大 `player-favorite-toast-demo-playing-2s-toast-zoom-2026-12-30-30fps.mp4`（136,383 bytes）、4×8 联系表 `player-favorite-toast-demo-playing-2s-contact-sheet.png`（1,031,991 bytes）；`measure_toast_duration.py` 同一阈值：旧 1.7s 三段完整提示 1.400 / 1.410 / 1.395s，新 2.0s 为 1.699 / 1.750 / 1.678s（同口径 +约 0.29–0.34s，对应 +300ms；阈值会漏掉淡入淡出最淡部分，测得区间比总时长短约 0.3s）。精确值仍以 `FavoriteToastTiming` + 单测为准；旧 1.7s 暂停态 / 播放态录屏保留为历史。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `91dae9b740bfd7c71169eeec96bacefcf2df156898e205c7e98fc0cd9f01adab`，release / 0.1.2 / versionCode 3；含 `0c25267` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致）；上一测试包 `fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（44.63，`416388ee…e3f9`）已被取代；正式包仍 0.1.2 / ui80。
- **证据**：`_work/player-favorite-toast-2026-12-30/verify/`（`README.md` 顶部当前版本说明、`device-verify-2s-2026-12-30.md`、`measure-duration-results.txt`、`player-favorite-toast-demo-notes.md` 2 秒版段落、`wrap-up-2s.txt`、`shots/62-home-wrap-after-2s.png`）；`收藏提示演示视频/` 已替换为 2 秒版。
- **收尾 / 状态**：电视已收尾（主页默认顶部、`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、`mWakefulness=Asleep`，base.apk SHA 与 2s 包一致、AOT speed；原曲《Hong Kong (feat. 王菲季候風)》仍已收藏）。**用户 21:52 左右说「改完不用测了，我到家了，我来测试」**：用户将自测，此后未再上机测试、未写用户已验证通过；我们此前已完成本地安装、2 秒版录屏与时长对照。本地提交 `0c25267`（代码）+ 文档本轮同步，**未 push、未发版**；qa-device 44.63 补充、design-spec 仍 v34（v34 补充）、交接 `handoff-session-player-favorite-toast-2s-2026-12-30.md`。**后续 `bb7a66d` 已将时长改为 3 秒（`TOTAL_MS` 3000 / `HOLD_MS` 2500），见顶部 44.64 条目与最新测试包；本条 2 秒记录保留为历史。**

## [未发布] — 2026-12-30 · 播放页 / 队列页收藏右上角提示（`1647e7b`，44.63）

- **需求 / 口径**：见 `.dsh-handoff/impl-player-favorite-toast-2026-12-30.md` §1 与 `.dsh-handoff/rework-player-favorite-toast-2026-12-30.md` §1（2026-12-30 用户确认）：只作用于播放页 / 队列页底部控制栏的**收藏圆钮**；底部圆钮本身（焦点白底、星标切换、焦点链）不动；其他收藏入口仍走原底部 toast。收藏成功 = 实心星 +「已收藏」/「将为你推荐更多类似的内容。」；取消成功 = 划线星 +「已取消收藏」/「此内容已从你的个人收藏中移除。」；接口失败回滚星标 = 划线星 +「收藏失败」/「请稍后重试。」（取消失败也用「收藏失败」）；点击即弹（乐观更新），失败把成功提示替换为失败提示；原位淡入淡出 1700ms = 200 + 1200 + 300（`FavoriteToastTiming`）；显示期间再触发旧提示 120ms 加速淡出，完全消失后再淡入新提示；显示期间切歌 / 打开队列 / 队列返回立即 300ms 淡出，离开 / 关闭播放页随 `PlayerScreen` 卸载。
- **实现**（提交 `1647e7b`，11 文件 +973/−1）：
  - 新增 `fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/FavoriteToast.kt`（`FavoriteToastKind` / `FavoriteToast` / `FavoriteToastTiming` / `FavoriteToastMetrics` / `PlayerFavoriteToastHost`）：卡右缘 1840、顶 58、高 110、圆角 28；宽 20+72+20+副标题 23×字数+39（已收藏 450 / 已取消收藏 496 / 收藏失败 289）；标题 25sp Bold、副标题 23sp Normal、行高 30；卡底纯黑 α0.37、标题 α1、副标题 α0.50、图标 α0.90；图标 72×72 预烘焙 alpha 蒙版；自绘 `BlurMaskFilter` 投影（blur 30 / alpha 0.20 / 下移 5 / 两侧内缩 8，挖掉卡外形避免压暗卡内）；标题 / 副标题带真机 MiSans 微调 offset（标题左 2 / 下 1，副标题上 2）。
  - 新增两枚图标 `res/drawable-nodpi/player_favorite_toast_add.png` / `player_favorite_toast_remove.png`（源素材 `播放页右上角收藏.png` / `播放页右上角取消收藏.png`，整体下移 2px）。
  - `ui/AppViewModel.kt`（`favoriteToast` / `dismissFavoriteToast` / `toggleFavorite` 失败分支）、`ui/AppRoot.kt`、`ui/screens/PlayerScreen.kt`（`PlayerUiState.favoriteToast` / `PlayerCallbacks.onDismissFavoriteToast` / `favoriteToastAutoHide` 预览参数 / 切歌·进出队列·离开时清请求）、`debug/PreviewActivity.kt`（4 个新预览 `playerfavoritetoast` / `playerfavoriteremoved` / `playerfavoritefailed` / `playerqueuetoast`）与 `HomeScreenshotTest.kt`（+4）。
- **单测**：全量 **241 例 = 239 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`）+ 0 失败 / 0 错误（**45 个测试类**，基线 226 / 42 类）；新增 `FavoriteToastUiTest` 6、`FavoriteToastTimingTest` 2、`FavoriteToastViewModelTest` 3；`HomeScreenshotTest` 24→28。
- **真机验证**（2026-12-30，小米电视 1920×1080，当时最终包（44.63 初版） `_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致）：播放页已收藏 `45-added-toast-final.png`、已取消 `33-removed-toast-final.png`、失败 `50-player-fail-toast.png`（代理注入失败后星标回滚）、队列页 `38-queue-toast.png`；0.5s 可见 / 2.2s 后消失（`34` / `46` / `51`）；打开队列 `47-open-queue-dismiss.png`、从队列返回 `43-return-player.png` 时提示消失；`measure_favorite_toast.py` added / removed / failed 均 **17/17**；录屏：暂停态 `player-favorite-toast-demo-2026-12-30-30fps.mp4`（8.37s）+ 播放态补录 `player-favorite-toast-demo-playing-2026-12-30-30fps.mp4`（15.93s / 30fps，原始 443 帧）；离线 4 张；收尾 `60-home-wrap.png`（主页默认顶部、`STREAM_MUSIC=0`、`http_proxy=:0`、`stay_on_while_plugged_in=0`、关屏 Asleep；原曲《Hong Kong (feat. 王菲季候風)》恢复为已收藏）。
- **产物（上一测试包，44.63 初版；已被上方 2 秒补充包取代）**：APK `_work/apk/fnmusictv-0.1.2-favorite-toast-2026-12-30.apk`（**24,510,179 bytes**，SHA-256 `416388eeaf2a5f1386ad69c65ecd0efec29e783a96876311bddd7f04a397e3f9`，release / 0.1.2 / versionCode 3；含 `1647e7b` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致）；更早的测试包 `fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`（`939daf19…acab`，24,489,587 bytes）已被 44.63 包取代；正式包仍 0.1.2 / ui80。
- **证据**：`_work/player-favorite-toast-2026-12-30/verify/`（`README.md`、`device-verify-2026-12-30.md`、`player-favorite-toast-demo-notes.md`、`reference-spec.md`、`measure_favorite_toast.py`、`shots/`、`offline-*.png`、`compare-*.png`、录屏、`wrap-up.txt`）。
- **已知 / 未单独复测**：① 1.7s 精确时序仅由常量 + `FavoriteToastTimingTest` 锁定（真机用 0.5s / 2.2s 静帧，暂停静止画面 `screenrecord` 只录到 72 帧 / 8.31s；播放态补录为 443 帧 / 15.93s，画面连续，但因采样 / 丢帧仍不逐帧测 1.7s）；② 阴影尾部比参考略浅；③ 真机 MiSans 1px 级字形差异（图标墨迹 71×67 vs 参考 70×68）；④ 离开播放页随 `PlayerScreen` 卸载（页内切歌 / 进出队列为 300ms 淡出）；⑤ 队列页暂停第一次返回只收起控制栏（提示按计时继续），第二次返回才回播放页；⑥ 失败注入用系统 HTTP 代理 `127.0.0.1:9`（测完已恢复 `:0`）、失败提示无参考图（宽 289）；⑦ 其他收藏入口未改；⑧ 离线 4 个新增预览需逐个单跑（既有 Robolectric 时钟竞争问题）。
- **状态**：本地提交 `1647e7b`（代码）+ 文档已同步（`7c2a06e` / `4facd40`），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.63、design-spec v34 / §8、交接 `handoff-session-player-favorite-toast-2026-12-30.md`；证据索引 `_work/player-favorite-toast-2026-12-30/verify/README.md`；**返工手册** `.dsh-handoff/rework-player-favorite-toast-2026-12-30.md`、方案单 `.dsh-handoff/impl-player-favorite-toast-2026-12-30.md`。

## [未发布] — 2026-12-30 · 播放页 / 队列页播放模式 + 队列页底部控制栏（随机 / 列表循环 / 单曲循环，`ffcb595`，44.62）

- **需求 / 口径**：见 `.dsh-handoff/impl-player-playback-modes-queue-bar-2026-12-30.md` §1（2026-12-30 17:2x 与用户逐条确认）：播放模式三选一互斥（随机播放 / 列表循环 / 单曲循环），始终亮一个、默认列表循环、每次冷启动重置、不持久化；播放页圆钮行 6 个（翻译 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益）；队列页保留同一套底部控制栏（翻译渐隐、5 圆钮），播放中 5s 自动收起、暂停常显；队列页焦点只在控制栏（初始队列按钮；↑→随机；圆钮↓→队列按钮；歌词灰且不可聚焦、进度条不可聚焦）；封面层 ←/→ 只移焦点、OK 确认、↓ 唤出控制栏（焦点随机）、返回直接回播放页；随机 = 当前曲固定第 1 位 + 其余打乱、切回恢复原顺序、随机末首播完停止；点已亮模式无反应；专辑页随机按钮统一；不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ 与 "…"。
- **修法**（提交 `ffcb595`，13 文件 +1592/−210）：
  - `PlayerController.kt`：新增 `PlayMode { ListLoop, SingleLoop, Shuffle }`（默认 ListLoop）；`setPlayMode` 同模式 no-op；随机用 `moveMediaItems` 原地重排 `[当前曲] + 其余打乱`（不中断、位置不变）、`repeatMode=OFF`；切回列表 / 单曲恢复 `originalQueue` 原顺序、当前曲回原位置；`playQueue(..., mode=)`；删除 `repeatMode` / `shuffle` / `toggleShuffle` / `cycleRepeat` / `RepeatMode`。
  - `PlayerChrome.kt` / `PlayerScreen.kt`：6 圆钮（1300/1394/1488/1582/1676/1770、y=797..867、70px、间距 24；点亮 31% 白圆底、未点亮 8%）；队列页控制栏（翻译渐隐 220ms、5 圆钮、队列 tab 当前页 31% 泡泡、歌词 tab 灰且不可聚焦、进度条不可聚焦）；5s 自动收起 / 暂停常显（队列页同）；返回分层（控制栏可见→收起、隐藏→直接回播放页，取消两段式）；封面层 ↓ 唤出控制栏（焦点随机）；OK 别的歌切歌并退出 / 当前曲关列表；队列 tab OK 退出、播放页队列 tab OK 打开；`lastCircle` 记住上次离开的圆钮；`LaunchedEffect(state.queue.map { it.guid })` 仅顺序变化时重定位。
  - `PlayerQueueFlow.kt`：封面行 ↑=Cancel、`testTag("playerCoverRow")`、顺序变化重定位。
  - `AppRoot.kt`：专辑页随机按钮统一（当前曲在专辑内固定第 1 位、否则专辑第一首，其余打乱并 `mode=Shuffle`）。
  - 图标：新增 `player_shuffle.png` / `player_repeat_all.png` / `player_repeat_one.png`（34×34 预烘焙 alpha 蒙版，RGB 纯白、LANCZOS、`dilate=0`；加权覆盖 253.3 / 247.2 / 271.7；`_work/scale_player_icons.py` 已加 3 条）。
  - 预览 / 测试：`PreviewActivity.kt` 新增 5 个预览；`PlayModeQueueTest` 20 例、`PlayerModesUiTest` 9 例；`HomeScreenshotTest` 19→24；`PlayerPauseChromeTest` 4 例不变（回调改 `onSelectPlayMode`）。
- **单测**：全量 **226 例 = 224 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误（42 个测试类，基线 192 / 40 类）。
- **真机验证**（2026-12-30，最终包 `_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`；已装电视 + AOT `arm: [status=speed]`、设备内 `base.apk` SHA 一致；1920×1080，音量 0）：
  - 播放页 6 圆钮图标中心 1335/1429/1523/1617/1711/1805、y=797..867；队列页 5 圆钮 1429/1523/1617/1711/1805（翻译渐隐）——`focus-measurements.txt`。
  - 默认列表循环（`08` / `64` / `96` / `101`）；三模式互斥（`20-26`、`89-91`、`99`）；冷启动 `99` 设单曲循环 → force-stop → `101` 列表循环。
  - 队列页 5 圆钮、队列 tab 当前页、歌词灰（`40` / `70`）；焦点链（`41-45`、`52`、`56`）：队列↑→随机、再↑撞墙、圆钮↓→队列、队列↑→上次离开的圆钮、左端撞墙、歌词不可达。
  - 返回分层（`59` / `73` 收起→回当前曲封面；`60` / `74` 再按退出→回播放页）；封面层 ↓ 唤出（`61` / `72`）；队列 tab OK 退出（`53` / `57`）、播放页队列 tab OK 打开（`58`）。
  - 自动收起 5s（`71`）+ 暂停常显（`40-52` 期间一直可见）；封面层 ←/→ 只移焦点不切歌（`77b`）、OK 别的歌切歌并退出（`78b`）、OK 当前曲只关列表（`79b`）。
  - 随机重排队列页立即显示、切回恢复原顺序（`49`→`51`、`90`→`91`）；专辑页随机按钮（`85-91`）。
  - 44.61 回归：最终包暂停 11/11（`104-final-paused.png`）、播放 8/8（`105-final-playing.png`）。
  - 录屏 `player-play-modes-demo-2026-12-30-30fps.mp4`（47.93s / 1080p30 / 2,180,942 B）、`player-play-modes-demo-controlbar-zoom-2026-12-30-30fps.mp4`（1360×600 / 47.93s / 661,506 B）、`player-play-modes-demo-contact-sheet.png`；离线 `offline-player-*.png` / `offline-queue-*.png` 6 张。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-player-play-modes-2026-12-30.apk`（24,489,587 bytes，SHA-256 `939daf19c2ddb9802c37d603bb2f2bab26393c5c4d93f61b2f9ae09b7115acab`，release / 0.1.2 / versionCode 3；含 `ffcb595` + 既有全部已提交改动；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；电视已收尾（回主页默认顶部、音量 0、`stay_on_while_plugged_in=0`、关屏 Asleep））；中途同名包 `ca9ebbb9…beb8` 已被最终包取代；上一测试包 `fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（`6928f509…7507`）已被取代；正式包仍 0.1.2 / ui80。
- **已知 / 未单独复测**：① 随机的末首播完停止 / 单曲循环播完重播由 `repeatMode = OFF / ONE` 保证、单测断言，真机未等整首播完复测；② 队列页暂停时按返回仍收起控制栏（暂停只保证不自动收起）、播放页暂停按返回仍直接退出；③ 专辑页随机按钮沿用 `playQueue` 语义，当前曲在专辑内从 `00:00` 重播、不续播原进度；④ Robolectric 下 clickable-only 节点无法持有焦点，焦点链以真机为准；⑤ 队列卡片 / 标签与圆钮行遮挡不处理；⑥ 不补简介（历史口径；**44.71 起已补简介按钮 + 信息卡**）、不做 ∞ 和 "…"、不持久化模式。
- **证据**：`_work/player-play-modes-2026-12-30/verify/`（`device-verify-2026-12-30.md`、`focus-measurements.txt`、`measure_player_modes.py`、关键截图 `08/20/40/49/59/60/61/70/71/72/73/74/77b/78b/79b/90/91/99/101/104/105`、`compare-icons-8x.png`、`montage-*.png`、录屏与 `offline-*.png` 6 张）。
- **状态**：本地提交 `ffcb595`（代码，上一条文档提交 `9ff1a35`）+ `21a6cdb`（44.62 文档同步），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.62、design-spec v33 / §8、交接 `handoff-session-player-play-modes-2026-12-30.md`；证据索引 `_work/player-play-modes-2026-12-30/verify/README.md`、录屏说明 `player-play-modes-demo-notes.md`；**返工手册** `.dsh-handoff/rework-player-play-modes-2026-12-30.md`（需求 + 实现地图 + 行为矩阵 + 验收 + 返工场景）。

## [未发布] — 2026-12-30 · 暂停图标预烘焙（消除运行时缩放发糊，`180e718`，44.61 补充）

- **问题**：用户看对比图指出新包暂停图标发糊——`player_pause_badge.png` 原为 352×352 源图直拷，运行时缩放到 28dp，边缘发糊 / 硬锯齿。
- **修法**（`res/drawable-nodpi/player_pause_badge.png`，提交 `180e718`，889 bytes）：按 `_work/icon-optimization` / `/vol2/1000/intel/agent/tmp/fnmusictv-icon-optimization-2026-12-23.md` §4.3，不再运行时缩放 352px 源图，改为 **28×28 预烘焙 alpha 蒙版（RGBA、RGB 纯白 + alpha、LANCZOS）**。首次直 LANCZOS 后笔画比参考细，再按参考覆盖率补偿：源 alpha 用 `MaxFilter(5)` 外扩 2px 后降采样到 28（`_work/scale_player_icons.py` 加 `dilate=2`，仓库外）。渲染仍为 `ColorFilter.tint(Color.White)` + `.alpha(0.92)`，28dp 与 28px 1:1、无父层缩放；时间 / 拇指 / 已播放条等几何逻辑未改。
- **验证**（2026-12-30 10:18–10:26，真机 1920×1080，音量 0）：`44-paused-0052-bake2.png` 暂停 `00:52` / `-02:44`，图标 bbox x=559..586 / y=922..949（**28×28**，上轮抗锯齿 bbox 27×28）、中心 (573.0, 936.0)、距已播放时间右缘 17px（布局 16px）、峰值 240.1；拇指 x=506..508（宽 3）/ y=896..911（高 16）；轨道 y=897..910（高 14）；已播放条右端 x=505、逐行 gap=0、满高 14/14；已播放时间中心 x=507.0（相对拇指加权中心 +0.04px）；时间 / 剩余峰值 241.1；`measure_player_pause.py --check` 暂停 11/11；`43-paused-early-bake2.png`（`00:01` / `-03:35`）图标 28×28、脚本 11/11。清晰度对照（4 组 8× 放大）：`compare-icon-bake-8x.png`（旧运行时缩放 / 直 LANCZOS / 预烘焙 + 外扩 2px / 参考图）；覆盖率（alpha 等价和）参考 ≈293、本轮 ≈278、直 LANCZOS ≈238、旧运行时 ≈252；面板对比 `compare-control-bar-bake.png`。
- **测试**：资源变更后重跑全量仍 **192 例 = 190 通过 + 2 跳过**（40 个测试类，0 失败 / 0 错误）。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（24,485,323 bytes，SHA-256 `6928f50951d30637fdeab2778e8b67add34c7936cddd52d4405d4b0f68917507`，release / 0.1.2 / versionCode 3；含 `3e1de65` + `180e718`；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；电视已收尾（主页「主页」默认顶部、音量 0、`stay_on_while_plugged_in=0`、关屏 Asleep））；上一测试包 `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（`2053264a…a6174`）已被本包取代；正式包仍 0.1.2 / ui80。
- **证据**：`_work/player-paused-icon-2026-12-30/verify/`（`43-paused-early-bake2.png`、`44-paused-0052-bake2.png`、`compare-icon-bake-8x.png`、`compare-control-bar-bake.png`、`measure-44-paused-0052-bake2.txt`、`icon-dilation-variants-8x.png`、`crop-44-time-icon-4x.png`；首轮 `27/28/29` 与旧参考保留在 `reference/`）。
- **状态**：本地提交 `180e718`，**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.61 补充、design-spec v32 / §8、交接 `handoff-session-player-paused-badge-2026-12-30.md`。仍保留上一轮已知边界（结尾处 elapsed / remaining 重叠、图标夹到轨道右端）；时间 / 拇指 / 已播放条等几何逻辑未改。

## [未发布] — 2026-12-30 · 播放页暂停态整改（时间补零 / 28×28 暂停图标 / 拇指 3×16 / 已播放条左圆右直 / 时间亮度 0.92，`3e1de65`，44.61）

- **问题**：用户对比当前暂停画面与参考图，发现 5 处差异：时间未补零（`0:10` / `-3:26`）；暂停时已播放时间右侧缺 28×28 暂停图标；拇指 4×16 且 `drawLine + Round` 实际可见高 20px；已播放条右端圆头收口在拇指左侧留下暗楔形缺口；时间白 72% 明显暗于参考（约 90%+ 白）。
- **修法**（`PlayerMath.kt` / `PlayerStyle.kt` / `PlayerChrome.kt` / `PlayerScreen.kt` + 新增 `res/drawable-nodpi/player_pause_badge.png`，提交 `3e1de65`）：`formatTime` `%d:%02d`→`%02d:%02d`（`00:52` / `-02:44`）；`PROGRESS_THUMB_WIDTH 4→3`、`TIME_ALPHA 0.72→0.92`、新增 `PAUSE_BADGE_SIZE=28` / `PAUSE_BADGE_GAP=16`；已播放条改全宽圆角胶囊 + `clipRect(right = playedX)`（左圆右直、右端贴拇指无缝）；拇指改 `drawRoundRect` 3×16（上下各出轨道 1px）；时间行仅 `!isPlaying` 时显示 28×28 白色暂停图标（距已播放时间 16px、与时间行垂直居中、`contentDescription=null`、不可聚焦 / 点击、`testTag("playerPausedBadge")`、x 夹在轨道右端内；`offset` 放在 `size` / `alpha` 之外）；`PlayerScreen` 传入 `state.isPlaying`；图标源 `am素材/图标素材/暂停图标.png`（染白），未改原素材。时间 / 剩余时间 / 图标统一 0.92（用户选 A）。
- **验证**（2026-12-30 09:36–09:59，真机 1920×1080，音量 0）：暂停 0:52 → `00:52` / `-02:44`；拇指 x=505..508（宽 3）/ y=896..911（高 16）；已播放条右端 x=505，逐行 gap=0、右端列满高 14/14；图标 x=559..585 / y=922..949（抗锯齿 bbox 27×28）、距已播放时间右缘 17px（布局 16px）、中心 (572.5, 936.0)；时间中心 x=507.0（相对拇指加权中心 +0.42px）；峰值时间 241.1 / 剩余 241.1 / 图标 240.1；`measure_player_pause.py --check` 暂停 11/11、播放 8/8。暂停 00:01（`00:01` / `-03:35`）图标显示；播放 00:53、控制条可见时无图标。已知边界（未修）：接近结尾（约 03:35）已播放时间与图标夹到轨道右端、与剩余时间重叠（既有夹取 + 本轮图标夹取，目标 0:52 不触发）；0:00 左端裁切与暂停态聚焦光晕未单独复测。
- **测试**：`PlayerMathTest` 9 例（期望改补零）；`PlayerPauseChromeTest` 4 例（新增 `pausedBadgeShowsOnlyWhilePaused` / `timeLabelsAreZeroPadded`，后者并校验图标 28×28、在时间右侧、与时间行垂直居中）；全量单测 **192 例 = 190 通过 + 2 跳过**（0 失败 / 0 错误，40 个测试类）。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（24,493,515 bytes，SHA-256 `2053264a080d27b79e9f28be9e2c88a747b41f0eb1fcb17821ce383a7f0a6174`，release / 0.1.2 / versionCode 3；已装电视 + AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致）；电视已收尾（回主页默认顶部、音量 0、`stay_on_while_plugged_in=0`、关屏 Asleep）。
- **证据**：`_work/player-paused-icon-2026-12-30/verify/`（`28-paused-0052-final.png`、`27-paused-early-final.png`、`29-playing-controls-final.png`、`26-near-end.png`、`compare-control-bar.png` / `compare-full.png` / `compare-thumb-zoom.png`、`measure_player_pause.py`、`measure-28-paused-0052.txt`、`measure-29-playing-controls.txt`、`reference-baseline.md`；旧参考图保留在 `reference/`）。
- **状态**：本地提交 `3e1de65`（代码），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.61、design-spec v32 / §8、交接 `handoff-session-player-paused-badge-2026-12-30.md`。未改：轨道高度 / 轨道颜色 / 进度条边距 / 焦点光晕 / 控制条常显与返回分层 / 焦点链 / 歌词 / 队列 / 三圆 / 歌手页。

## [未发布] — 2026-12-29 · 歌手页进入专辑行不再强制代表行右对齐（`9ee4158`，44.60）

- **问题**：用户反馈默认顶部连续按 ↓ 到专辑行第一张（09）时，代表专辑第一张被错误左移；此前 05 代表行在左对齐，到 09 被整行从 scroll 0 滚到 600。
- **根因**：`ArtistScreen.kt` 的 `focusAlbumCard()` 无条件调用 `revealFeaturedCard(topAlbums.lastIndex)`（44.58 / `426f43d` 为对齐参考图 9 右对齐加入），不区分当前在左卡还是右卡，默认 ↓ 路径也会触发。
- **修法**（`ArtistScreen.kt`，提交 `9ee4158`，2 insertions / 3 deletions）：按用户确认的 Option A 删除该调用——**进入专辑行不改变代表行横向位置**。默认 ↓×4 的 09 左对齐（左卡 80..1240、右卡可见 1280..1920）；1→9 的 8→9 也左对齐；6→↓（右卡直接下到专辑行）保持右对齐（左卡 −520..640 / 右卡 680..1840，边缘 60/640/680/1260/1840）。**参考图 9 旧图为右对齐，用户已确认是截图错误**，09 本来就应左对齐；9→↑→8→第一行第一首→播放、专辑详情返回 09 均不回归。
- **测量口径**：`measure.py` 09 默认期望改为 `left`（边缘 80/660/1240/1280/1860）；新增 `--expect-09-align right` 专用于参考图自洽验证（参考图 9 仍是右对齐）。新日志 `verify/logs/measure-reference-jpg-validation-fix.txt` 为 109/109 + 20/20；旧帧（`verify/logs/frames-prev-20261229-163724/`）用 right 复测也 109/109 + 20/20，日志 `verify/logs/measure-prev-20261229-163724.txt`；新日志在 `verify/logs/measure.txt`（旧 `measure.txt` 已被新结果覆盖，旧帧与右对齐复测日志保留）。
- **验证**：新 9 帧硬门禁 109/109 + 参考项 20/20；默认 ↓×4 的 09 截图与 `verify/frames/09-down-album.png` 逐字节一致；6→↓ 用 `--expect-09-align right` 19/19；9→↑→8→row1→play 三张截图分别与 frames/08、03、01 逐字节一致；专辑详情打开再返回 09 逐字节一致；05/08 相同；04/07 不变；全量单测 **190 例 = 188 通过 + 2 跳过**。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（24,485,267 bytes，SHA-256 `e0842ebab2cee45c2068f288db7344e1b1a5625833a7fb31bbc61465eba1f893`，release / 0.1.2 / versionCode 3；已装电视 + AOT speed，设备内 `base.apk` SHA 一致）；电视已收尾（音量 0、`stay_on_while_plugged_in=0`、关屏 Asleep）。
- **证据 / 录屏**：`_work/artist-featured-scale-2026-12-29/verify/` 下新 `frames/01..09`（09 左对齐）、`final-contact-sheet.png`（SHA-256 `a17808deace06293fca63d445a4d47fcb3a8b75a6ce0a0575b4c5aceb5c97330`）、`zoom-transition.mp4`（9.705s，宽度 1164→1178→1196→1210）、`zoom-contact-sheet.png`（SHA-256 `edf59bbc8c0f0a22eecd30470316542e60198cfa5ad89fcddbf09d43b1b68211`）、`zoom-widths.txt`、`artist-page-down-up-fix-2026-12-29-30fps.mp4`（12.80s / 1080p30 / 384 帧 / 2,688,116 bytes，SHA-256 `a2c668160b9282983d8b02a9e77976a62a6dfc0aa7d975d7d9fb4e0755fa3700`）、`down-up-fix-contact-labeled.png`（SHA-256 `d2516069bcf103d890dc7e0c86b79720c7e2044ce071b5039e909125eb3288c2`）、`fix-final-tv.png`。旧 14.63s 上下录屏保留；旧证据备份在 `verify/logs/prev-20261229-163724/`、`verify/logs/frames-prev-20261229-163724/`。
- **状态**：本地提交 `9ee4158`，**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.60、design-spec v31 / §6、交接 `handoff-session-artist-featured-shift-fix-2026-12-29.md`。未改：顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、音乐视频行不做、NAS `David Tao` 标签（客户端显示名映射已有）。

## [未发布] — 2026-12-29 · 歌手页「下到底部再上去」返回路径修复（`f4c75a1`，44.59，附上下录屏）

- **问题**：用户要求录「艺人页从顶部到底部，再上去」；预演旧包发现从底部按 ↑ 为 **9→8→7→8→7→8…**（代表专辑左卡 ↔ 歌曲排行第二行第一首循环），回不到顶部。
- **根因**：参考 1→9 只定义了 7→8（第二行第一首 ↑ → 代表专辑左卡），未定义左卡 ↑；旧实现左右卡 ↑ 都落第二行第一首，而第二行第一列 ↑ 又回代表专辑第一张 → 7↔8 循环。
- **修法**（`ArtistScreen.kt`）：新增 `featuredLeftUpFocus`；代表专辑左卡 ↑ → **第一行第一首**，右卡仍 ↑ → 第二行第一首（参考 6→7）；1→9 的 6→7 / 7→8 / 8→9 不变；底部 ↑ 路径 = **9→8→第一行第一首→播放**。布局 / 几何未变，44.58 的 9 帧与 `measure.py`（109/109 + 20/20）继续有效（**44.60 已更新 09 口径与证据帧，见顶部条目**）。
- **验证**：全量单测 **190 例 = 188 通过 + 2 跳过**；新包 `_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（24,485,267 bytes，SHA-256 `6af9c83418abf3993f0f96c5fd7533245f446e69ed48ad65be873af8a196633e`，release / 0.1.2 / vc3；已装电视 + AOT speed，设备内 base.apk SHA 一致）；旧包连续 ↑ 对照 8/7/8/7/8/7 → 新包 9→8→row1→play；1→9 回归 5→6→7→8→9 全通。
- **录屏**：`_work/artist-featured-scale-2026-12-29/verify/artist-page-down-up-2026-12-29-30fps.mp4`（1920×1080 / 30fps / **14.63s** / 2,492,446 bytes，SHA-256 `bc7a21ba36cee561b2e1682076f646c9c2d50a9526fa4fdcc08f8496689b0999`）：顶部 → 行1 → 行2 → 代表专辑左卡 → 专辑行（底）→ 代表专辑左卡 → 第一行第一首 → 播放 → 收藏 → 播放；联系表 `down-up-contact-labeled.png`；报告 `verify/REPORT-up-path.md`。
- **状态**：本地提交 `f4c75a1`，**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.59、design-spec v30 / §6。仍未改：顶部右侧圆钮 7px、未聚焦圆 66、音乐视频行、NAS `David Tao` 标签。

## [未发布] — 2026-12-29 · 代表专辑聚焦放大 1.043×（`426f43d`，44.58，缩放录屏 + 全路径演示）

- **问题**：用户反馈「现在代表专辑没有放大效果」——旧实现聚焦/未聚焦都是 1210×600，仅面板颜色变化；参考 5/6 号实测未聚焦 **1160×580**、聚焦 **1210×605**（1.043×，绕中心），间距 40、行边距 80（聚焦左卡 55..1265、右卡 655..1865）。
- **修法**（`ArtistScreen.kt` / `ArtistPageLayoutTest.kt`）：
  - 代表专辑基础卡改 **1160×580**（封面 580 + 面板），聚焦 `graphicsLayer` 绕中心 **1.043×**（220ms，布局槽不变）→ 1210×605；行高 606（13+580+13）给缩放上下各外扩 12.5 留裁切余量；行边距 **80**、间距 **40**，80 边距放进 `horizontalScroll` 内容（滚动容器全屏 1920，修正旧版 padding 在外把容器裁在 60..1860）。
  - 横向显式滚动 `revealFeaturedCard(index)`（左卡 0 / 右卡 600）；`focusAlbumCard` 同时把代表行滚到右对齐（8→9 由 0 滑到 600）→ 04 左对齐、07 右对齐、09 右对齐（**44.60 已改为：进入专辑行不改变代表行横向位置，默认 ↓ / 8→9 保持左对齐，6→↓ 保持右对齐；参考图 9 为右对齐但用户已确认是截图错误**）。
  - 纵向：`rankAnchorY` 15→26、`RANK_LABEL_SPACER` 1→2、featured header Spacer 55→43、`focusFeaturedCard` fallback 194→184；行2 顶 26、代表专辑标题 196..224、卡顶 250/1072、专辑行锚 320（底部留白 300→340）；焦点在代表专辑时专辑区视觉下移 18px（5/6/8 专辑字形 895..923；9 号页位移 0）。
  - 卡内文字：top padding 206→198、start 20→17；标题 `lineHeight=42`（CJK/Latin 统一推进）、年份/正文整组上移 3px、正文行距 38→36、年份→正文间距 3；真机 05 聚焦 450 / 493 / 531,568,606。
  - 专辑行：`albums-header` 50+51+0 → 24+51+1；标题/年份**居中**、`labelShift` 24→26、封面下间距 1→5；9 号页聚焦标题 702..723 / 年份 740..759。
- **验证**：全量单测 **190 例 = 188 通过 + 2 跳过**（`ArtistPageLayoutTest` 5 例，断言 1160×580 / 间距 40 / 边距 80 / 锚点 26）；真机 1→9 九帧 + `measure.py` **硬门禁 109/109 + 参考项 20/20**；缩放录屏 `zoom-transition.mp4`（9.69s）左卡宽 1164→1178→1196→1210（单调渐变）、末帧右卡 1210；演示视频 `artist-featured-demo-2026-12-29-30fps.mp4`（13.97s / 1080p30，1→9 + 返回默认页）。
- **产物**：APK `_work/apk/fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk`（24,485,267 bytes，SHA-256 `2a40c82726d4625664426218f217ac4fe8a2e57b1e73c59c76acff6735100d7c`，0.1.2 / versionCode 3，release；已装电视 + AOT speed，设备内 `base.apk` SHA-256 一致）；证据 `_work/artist-featured-scale-2026-12-29/verify/`（`REPORT.md`、`frames/01..09`、`measure.txt`、`zoom-transition.mp4`、`zoom-widths.txt`、`final-contact-sheet.png`、`zoom-contact-sheet.png`、全路径演示视频）；参考复核 `_work/artist-featured-scale-2026-12-29/ref-analysis.md`。
- **状态**：本地提交 `426f43d`（代码 + 测试），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.58、design-spec v29 / §6。**参考自身不一致**：代表专辑标题 ref5/8 196..224、ref6 202..230、ref4/7 内容 1089..1116；当前对齐 5/8，4/6/7 允许 ≤8px。**仍未改**：顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、「音乐视频」行不做、NAS `David Tao` 标签。

## [未发布] — 2026-12-29 · 歌手页按参考 1→9 收口（`de5169b`，44.57，附演示视频）

- **范围**：按 `_work/screenshots/2026-12-28/jpg/` 文件名 1→9（用户口径）修复歌手页剩余差异：顶部三圆钮焦点反白 + 收藏星形 + 图标放大 + 聚焦 1.088×；歌曲气泡白 6% + 全周 1px 白 14% 描边 + 圆角 20；代表专辑未聚焦面板白 13% + 浅色字、标题 32/年份 30/正文 28·38、圆角 22；专辑横排 1.15× + 文字下移 24 + 未聚焦标题 `#A0A0A0`；代表专辑右缘 60；歌曲第二行聚焦滚 64；1→9 跨区块焦点链；标题行固定 112 / 分区标题 51 修复真机竖向节奏高 16px；专辑卡聚焦锚 y=320（底部 300 留白替代未做的音乐视频行滚动余量）。
- **焦点健壮性**：`focusFeaturedCard` fallback 142→194；`backdropBlur` 初值改 `albumReturnSnap != null`；跨区块 requester 仅在目标可见时启用；`focusAlbumCard()` 受 `suppressAlbumRowScroll` 守卫；`ArtistFocusScrollSpec` 以 380..560 范围屏蔽专辑卡默认纵向 bringIntoView。
- **验证**：全量单测 **190 例 = 188 通过 + 2 跳过**（`ArtistPageLayoutTest` 5 例）；真机 1→9 全部按通（04/07 仅底部 10px 不同、05/08 逐像素一致，与参考一致）；APK `_work/apk/fnmusictv-0.1.2-artist-gaps-2026-12-29.apk`（24,468,883 bytes，SHA-256 `7779b922b076b77105dca24bfce2efbedbeaa9836136d7b6b525ffa4764ef71e`）已装电视 + AOT speed；证据 `_work/apk/verify-artist-gaps-2026-12-29/`（`REPORT.md`、`frames/`、`final-1to9-contact-sheet.png`）。
- **专辑显示名**：新增 `data/DisplayNames.kt`，在 `FnApi.parseAlbum` 把 `David Tao` 显示为「陶喆同名专辑」（仅客户端显示，NAS 标签仍是 `David Tao`，未改歌库）；`ArtistPageLayoutTest` 补解析断言；真机确认歌曲副行「陶喆同名专辑 · 陶喆」；提交 `bb4ded2`。演示视频按显示名修正后已重录。
- **演示视频**：`_work/apk/verify-artist-gaps-2026-12-29/artist-page-1to9-demo-2026-12-29-30fps.mp4`（1080p / H.264 / 30fps / 21.0s / 4.1MB，SHA-256 `a8e149aa547fb260d46d51e78d16de28e2555926fad0b16f90880ec983cf576f`）；内容为 1→9 完整路径 + 返回默认页。
- **状态**：本地提交 `de5169b`（界面）+ `bb4ded2`（显示名），**未 push、未发版**；正式包仍 0.1.2 / ui80；qa-device 44.57。**未改**：代表专辑卡 1210×600 / 间距 20 / 左边距 60（参考未聚焦 1160×580、聚焦 1210×605、间距 40、左 80）；顶部右侧圆钮比播放高约 7px；未聚焦圆 68 vs 66；音乐视频行不做。**NAS 标签仍是 `David Tao`**（本轮仅客户端显示映射）。

## [未发布] — 2026-12-29 · vsync / 队列 / 歌词三组改动补提交（9586709 / bd5963e / 9588a70）

- **提交**：`9586709` vsync（`ui/FramePacing.kt` 新增、`ui/player/SmoothPosition.kt`、`ui/components/PlayingWaveform.kt`）；`bd5963e` 队列（`ui/player/PlayerQueueFlow.kt` + `PlayerQueueFlowTest.kt` / `PlayerQueueReboundGuardTest.kt` / `PlayerQueueOverlapTest.kt` 新增）；`9588a70` 歌词（`data/OnlineLyrics.kt` + `LyricsSourcePriorityTest.kt`）。这三组即 44.47 / 44.48 / 44.49 的源码，12-29 真机复测通过（44.55）。
- **状态**：本地 main 已提交，**未 push、未发版**；正式包仍 0.1.2 / ui80；文档状态已同步。此前 44.52～44.55 条目里「vsync / ui81 / ui82 仍未提交」为当时状态，现已补提交。

## [未发布] — 2026-12-29 · 歌手页背景「模糊 → 清晰」过渡修复（焦点区间 + 600ms，44.56）

- **问题**：真机从代表专辑按上离开时，整屏背景从预模糊压暗切回清晰很突兀、不够顺滑。
- **根因**：`ArtistBackdrop` 的模糊开关以 `scroll > 0` 判定，按上先 `animateScrollToItem(0)` 滚回顶部，滚到 0 才开始淡出；且 `tween` 220ms 在本机 `animator_duration_scale=0.5` 下实际约 110ms（旧录屏实测可见淡出仅约 83ms）。
- **修法**：`ArtistScreen.kt` 改为焦点区间状态 `backdropBlur`（代表专辑 / 专辑横排聚焦 true；歌曲排行 / 播放、收藏、更多圆钮 false），焦点离开代表专辑即与回顶滚动同时开始淡出；`ArtistBackdrop(coverId, blurZone)`；`ARTIST_BACKDROP_FADE_MS` 220→600ms（本机约 300ms）。初始值按返回快照滚动位置取，避免专辑返回闪清晰帧。
- **验证**：全量单测 **190 例 = 188 通过 + 2 跳过**；测试包 `_work/apk/fnmusictv-0.1.2-artist-fade-2026-12-29.apk`（24,468,883 bytes，SHA-256 `b472730f9de9ba1172e2f600eca92ae50e402de4af2631b899d535b2a7326b21`）已装 TV + AOT speed；陶喆页录屏 `return-fade-540p.mp4`（旧 `return-fade-before-540p.mp4`）帧分析可见淡出约 83ms → 约 216ms，插桩日志焦点后 48ms 动画首帧、总动画约 284ms；反方向进入代表专辑正常；证据 `_work/apk/verify-artist-fade-2026-12-29/`。
- **状态**：代码本地提交 `2e9821d`；vsync / 队列 / 歌词已于 2026-12-29 补提交（`9586709` / `bd5963e` / `9588a70`）；正式包仍 0.1.2 / ui80，未 push、未发版。

## [未发布] — 2026-12-29 · 未提交 vsync / 队列 / 歌词改动真机复测（44.55）

- **范围**：对 2026-12-26 遗留、截至 2026-12-29 仍未提交的三组改动（vsync / ui81 队列 / ui82 歌词）做真机复测；APK 为 `_work/apk/fnmusictv-0.1.2-artist-blur-2026-12-28.apk`（release、versionCode 3 / 0.1.2，24,468,883 bytes，SHA-256 `2ebe976fd4a98ffc184baa09762fe4c4681220db896d43eac2c840d21a8159a4`，含 12-28 已提交与上述未提交改动）；小米电视 1920×1080@60Hz，AOT `status=speed`，全程媒体音量 0。
- **队列**：打开当前曲居中；慢速 5→+5← 461 帧 / 7.697s = 59.9fps、janky 2（0.43%）、Missed Vsync 0；快速 RIGHT×5 101 帧 / 1.679s = 60.2fps、janky 1；LEFT×5 102 帧 / 1.706s = 59.8fps、janky 0；逐帧扫描 1773 个相邻间距样本全部 ≥10px@1080p，无重叠 / 回弹；两段式返回 PASS；从队列 OK 选第 7 首 IU 成功。
- **歌词**：Vaundy《踊り子》显示日文假名原文 + 中文译文（`lines=52 worded=true translated=true`）；IU《Voice Mail (Korean Ver) [Bonus Track]》显示韩文原文（`lines=35 worded=true translated=false`，该曲无译文）；均非中文空耳。SISTAR《바빠》本轮未真机复测（有既有单测）。
- **vsync**：预热后 10s 604 帧 / 60.1fps、janky 0；首次 10s 586 帧 / 58.2fps、janky 19（3.24%，刚进页 / 歌词加载）；SurfaceFlinger 126 个帧间隔中位 16.648ms / p90 16.905ms / max 17.317ms。
- **结果**：全 PASS，无 FATAL / ANR / Skipped frames；app PID 6556 未重启；`com.miui.hybrid.tv` 窗口数 0。观察：IU 长曲名在播放页左列右侧被裁断（无省略号）、第二行歌手贴近下边缘；`PlayerTitleRow.kt` 既有问题，本轮未修。
- **证据**：`_work/apk/verify-uncommitted-2026-12-29/`（主报告 `REPORT.md`，录屏 `queue-flow.mp4` / `player-playback-10s.mp4`，帧统计 `gfxinfo-*.txt` / `sf-latency-player.txt`）。
- **状态**：三组代码当时仍未提交，已于 2026-12-29 补提交（`9586709` / `bd5963e` / `9588a70`，见顶部条目）；正式包仍是 0.1.2 / ui80，未 push、未发版。

## [未发布] — 2026-12-28 · 专辑过渡页 / 详情页取色改为色相簇并保留色相（a3f87f3，44.52）

- **调整**：在 44.50 / 44.51 的取色工作基础上（44.51 起过渡页与详情页同源），把取色算法由「主色向暖褐混色（`backdropColor` / `albumBackdropColor`）」改为**色相簇**，并保留色相；过渡页与详情页共用同一取色结果，旧描述保留为历史。
- **修法**：`ArtworkTone` 改为 32×32 采样、15° 色相 × 3 明度档聚合；去白 / 黑 / 灰，彩色候选按面积、饱和度、明度、色相偏好加权；保留色相压暗（彩色分支 HSV 饱和度 / 明度各 ×1.2，暖褐锚点混 10% 等）；灰阶 / 强彩不足走中性兜底 `#5C5853`。涉及 `AppViewModel.kt` / `ArtworkTone.kt` / `AlbumScreen.kt` / `AlbumSplash.kt` / `PlaylistScreen.kt`。
- **测试**：`AlbumBackdropColorTest` 9 例。
- **真机**：本轮未找到真机视觉复验记录。
- **状态**：本地提交 `a3f87f3`；未 push、未发版；正式包仍 0.1.2 / ui80；vsync / ui81 / ui82 仍未提交。

## [未发布] — 2026-12-28 · 播放页暂停时底部控制条常显（b0fb185 / b6bbbe5，44.53）

- **行为**：暂停时底部控制条不自动收起；恢复播放后重新按 5 秒自动收起；增益胶囊仍按 3 秒自动收回；暂停时按返回直接关闭播放页，播放中返回仍先收起控制条。
- **测试**：新增 `PlayerPauseChromeTest` 2 例（暂停立即显示并保持、恢复播放后 5 秒自动收起）。
- **真机（2026-12-28）**：暂停 10s 仍显示、恢复 5s 后收起、暂停按返回回首页；证据 `_work/apk/verify-pause/`。
- **状态**：本地提交 `b0fb185`（实现）/ `b6bbbe5`（测试）；未 push、未发版；正式包仍 0.1.2 / ui80；vsync / ui81 / ui82 仍未提交。

## [未发布] — 2026-12-28 · 歌手页默认版式重做及边距 / 回弹 / 背景修复（68a7d4f → cdf2854，44.54）

- **版式**：标题行左右边距 80，播放圆钮 68（默认焦点）/ 艺人名 76 Bold / 收藏、更多两个占位圆钮 68（间距 22）；歌曲排行最多 14 首、列优先 2 行横向滚动（气泡槽 560×112，聚焦只缩放绘制到 610×122 = 1.089×，行列间距 40）；代表专辑两张大卡 1210×600（陶喆固定《黑色柳丁》《I'm O.K.》，其他按 Apple Music 编辑手记；左边距 60，焦点回到最左卡仍保持）；专辑横排 320×320、聚焦 1.06×、左右 80 安全区；已移除「最新发行」「热门歌曲」「音乐视频」。
- **背景**：固定整屏写真；默认顶部为清晰写真 + 静态 8 个色标的竖向压暗渐变（不随内容平移）；焦点进入「代表专辑」及以下时 220ms 交叉淡入到预模糊 + 整体压暗版（320px、两遍盒式模糊半径 8、RGB ×0.30），回到歌曲排行 / 顶部恢复清晰；不使用 RenderEffect（取代 `f1d1484` 的「遮罩跟随内容滚动」）。
- **焦点**：进入代表专辑直接动画到最终锚点（排行第二行顶 ≈15px、代表专辑标题与 600 高卡片完整可见）；从专辑行上翻代表专辑不再先跳排行顶部再滑 142px 回弹；横向焦点滚动保持左右 80 边距（`horizontalRevealKeepsAlbumMargins`）；横向缺陷修复覆盖歌曲列 / 代表专辑 / 专辑卡。
- **测试**：`ArtistPageLayoutTest` 5 例（默认几何与滚动锚点、按键冒烟、陶喆固定代表专辑、歌曲排行按播放次数且最多 14 首、横向保边距）。
- **真机**：`_work/apk/verify-artist/`（旧轮）、`_work/apk/verify-artist-bug/`（边距 / 回弹 / 背景，`backdrop-*.png` 等）；2026-12-29 最终包包含这些改动。
- **状态**：本地提交 `68a7d4f` → `f1d1484` → `2b11fda` → `cdf2854`（文档同步时 HEAD）；未 push、未发版；正式包仍 0.1.2 / ui80；vsync / ui81 / ui82 仍未提交。

## [未发布] — 2026-12-28 · 全量单测 190 例口径（188 通过 + 2 跳过）

- **当前口径**（2026-12-28 22:13，当前工作区，40 个测试类）：**190 例 = 188 通过 + 2 跳过（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）+ 0 失败 / 0 错误**。
- **构成**：既有 37 个测试类共 174 例（含 2026-12-26 新增的队列 / 歌词类），加上 12-28 新增 `AlbumBackdropColorTest` 9、`ArtistPageLayoutTest` 5、`PlayerPauseChromeTest` 2；历史口径 174 = 172 通过 + 2 跳过、过渡页测试包 177 = 175 通过 + 2 跳过仅作过程记录。
- **测试包**：`_work/apk/fnmusictv-0.1.2-artist-blur-2026-12-28.apk`（release、versionCode 3 / 0.1.2，24,468,883 bytes，SHA-256 `2ebe976f…159a4`）。
- **状态**：本次单测跑在当前工作区（含未提交 vsync / 队列 / 歌词改动）；12-28 各提交均为本地提交，未 push、未发版；正式包仍 0.1.2 / ui80；vsync / ui81 / ui82 仍未提交。

## [未发布] — 2026-12-26 · 过渡页与专辑详情页统一取色（永远同色）

- **用户要求**：「我希望过渡页和详情页永远同色。」
- **根因**：过渡页取色用 `size=96` / 解码 `96`（实际 1200→75×75），详情页用 `size=1000` / 解码 `740`（实际 1200→600×600）；同一个 `themeColor` 直方图在不同尺寸下会选中不同的色块（《完美世界》过渡页选中深色主体，详情页选中白边），而且过渡页是纯色、详情页是顶部原色 + 底部暗 10% 的纵向渐变。
- **修法**：
  - `ArtworkTone` 新增 `albumBackdropColor(bitmap)`（主色 / 亮部平均色 → 压暗）和 `albumBackdropBrush(color)`（顶部原色、底部压暗 10%）；过渡页与详情页共用。
  - `AlbumMetrics` 新增 `COVER_URL_SIZE = 1000`；过渡页取色与专辑详情页统一用 `size=1000` + `COVER_TARGET_PX = 740`，共用同一张解码后的封面和 `CoverLoader` 缓存键。
  - `AppViewModel.openAlbum` 的过渡页 `tint` 改为直接存最终整屏底色；若摘要与详情 `coverId` 不一致，详情回来后用详情封面再取一次（带请求序号防过期）。`AlbumSplash` 不再二次压暗，并与详情页使用同一纵向渐变。
- **测试**：全量 `:app:testDebugUnitTest` **177 例 = 175 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。
- **测试包**：`_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk`（release、versionCode 3 / versionName 0.1.2，24,452,499 bytes，SHA-256 `aa773e6f818aae18862ec1081f1021fac0a67ee43bc3dd06d867c1551174a158`）；包含前序未提交的 vsync / ui81 / ui82 / 过渡页压暗改动；已装电视并 AOT。
- **状态注记（2026-12-29）**：本条所述 1000px / 740 同源取色已在 2026-12-28 提交（`a3f87f3`），并进一步改为色相簇实现（见 2026-12-28 条目）；旧 `albumBackdropColor` / `albumBackdropBrush` 描述保留为历史。本轮真机视觉复验未做（安装时电视正在播放别的 App，未再操作电视）；12-28 提交仅本地，未 push、未发版，`dist/` 仍为 0.1.2 / ui80。

## [未发布] — 2026-12-26 · 打开专辑过渡页背景压暗（白 / 亮封面不再白底白字）

- **用户反馈**：打开专辑时的全屏专辑名展示底色明度太高、晃眼；白色专辑封面会出现白底白字，可读性差。
- **根因**：过渡页直接拿封面主色 `ArtworkTone.themeColor` 铺满整屏，未做任何压暗；白色 / 浅色封面会得到接近白色的背景，而居中的专辑名固定为白色 72sp。
- **修法**：把专辑详情页已有的「封面主色 → 暗暖褐」压暗逻辑抽到 `ArtworkTone.backdropColor`（向 `#6B5646` 混 55%，S 0.16..0.30、V 0.28..0.36；兜底 `#574A3E`），专辑详情页与打开专辑过渡页共用；`AlbumSplash` 背景改用 `ArtworkTone.backdropColor(tint) ?: ArtworkTone.AlbumBackdropFallback`，白色标题与 72sp 版式不变。
- **真机**（小米电视 1920×1080，release + AOT）：亮粉封面《讨好自己》过渡页 `#5C4047`（详情页 `#5B3F46`）；白 / 浅色封面《迷 (Remastered 2019)》过渡页 `#5C524D`（详情页 `#5B514C`）；均为暗暖褐底 + 白字，无白底白字。证据 `_work/tv-shots/album-splash/{06,12}-splash-*.png`、`{07,13}-detail-*.png`。
- **测试**：新增 `AlbumBackdropColorTest` 3 例（白封面不发白、亮色封面均压到暗色且白字对比度 ≥ 7:1、兜底底色可读）；全量 **177 例 = 175 通过 + 2 跳过 + 0 失败**。
- **测试包**：`_work/apk/fnmusictv-0.1.2-album-splash-tone-2026-12-26.apk`（24,452,499 bytes，SHA-256 `0c99902c66e889a95380ef8c9feddcba26bc35783291f5e70590923eab5662d3`）；包含前序未提交的 vsync / ui81 / ui82 改动；已装电视并 AOT。
- **状态注记（2026-12-29）**：本条 `backdropColor`（向暖褐混 55%）方案已在 2026-12-28 提交（`a3f87f3`）并被色相簇取色取代，旧描述保留为历史；未 push、未发版，`dist/` 正式包仍是 0.1.2 / ui80。

## [未发布] — 2026-12-26 · 在线歌词脚本校验（韩文 / 日文）与酷狗候选选择（防中文空耳）

- **问题**：SISTAR《바빠》服务端 TTML（韩文原词 + 中文译文）正确，TV 端却显示中文空耳；Vaundy《踊り子》等日文歌也需要同样的脚本保护。
- **根因**：服务端只有行级歌词时仍用在线逐字源升级；酷狗 `searchKugouLyrics` 候选先按时长差选——15920686（空耳，差 9ms，score 10）压过 22838694（韩文原词，差 42ms，score 60）。日文歌若在线命中无假名的中文空耳，同样会覆盖服务端日文。
- **修法**（`data/OnlineLyrics.kt`）：
  - `chooseKugouLyricCandidate`：先筛目标时长 ±5s，再按 score 降序、时长差升序。
  - `chooseLyrics` 增加脚本一致性：服务端原文有韩文而在线无韩文、或服务端有假名而在线无假名时，拒绝在线逐字，保留服务端；否则维持原混合优先级。
  - `hasKana` 覆盖平假名 / 片假名 / 片假名扩展 / 半角片假名；日文不能只看汉字（与中文重叠）。
- **测试**：`LyricsSourcePriorityTest` 5 → **9 例**（新增韩文空耳拒绝、日文空耳拒绝、日文假名在线仍可升级、酷狗候选 score 优先）；全量 **174 例 = 172 通过 + 2 跳过 + 0 失败**。
- **真机**：Vaundy《踊り子》在本机曲库为 `Vaundy - 踊り子.flac`（230.1s，服务端 LRC 日文 + 中文译文）；TV 播放显示日文原文 + 中文译文，无空耳（`_work/queue-opt/jp-player-3.png`）。本轮未对 SISTAR《바빠》另做真机复测。
- **测试包**：`_work/apk/fnmusictv-0.1.2-lyric-jp-fix-2026-12-26.apk`，24,452,499 bytes，SHA-256 `d3db90acb07a95122488c9779e9b24239f0da2dcdc564455db79f7c1ab2e4a3e`；包含前序未提交的 queue-flow / vsync 改动；已装电视并 AOT。
- **注意**：源码仍未提交 / 未发版；`dist/` 正式包仍是 0.1.2 / ui80。文档已同步：README、CHANGELOG、design-spec v23、qa-device 44.49、roadmap、dist/docs、handoff。

## [未发布] — 2026-12-26 · ui81 队列封面流固定槽 + 全局焦点进度（过渡重叠 / 首帧跳变 / 卡顿）

- **用户反馈**：手机慢动作录像看到播放页右下角播放列表左右滚动「有一点重叠」，而且现在卡卡的。
- **根因（几何）**：ui79 后焦点槽宽按最终态立即切换（聚焦 588 / 非聚焦 540）、视觉缩放仍走 spring。焦点切换过渡帧里旧聚焦封面仍按 1.09×（588.6px）绘制，却已落入 540 槽，与反行进方向的 540 邻封面中心距仅 556，半宽和 564.3 → 重叠约 **8.3px**；快速连按 / 反向时多个旧焦点同时处于该状态，最多约 32.6px。ui80 的 `SideEffect` 重锚 + 等取消协程还让每次按键多一帧布局并保留 24px 首帧跳变。
- **修法（`ui/player/PlayerQueueFlow.kt`）**：① 所有槽宽固定 540、间距 16，`contentPadding` 690；② 新增全局连续焦点 `focusPosition`（spring 0.75/700），每项平移 = 24×clamp(i−f,−1,1)、缩放 = 1+0.09×clamp(1−|i−f|,0,1)，相邻项间隙恒 ≈15.7px，任意中断 / 快速连按也不会重叠；③ 平移与标签下移改 `graphicsLayer` 层属性（不重排、不重录），删除 ui80 的 `reanchorBeforeFocusChange` / 等待取消协程；④ `snapScroll` 归位时滚动、缩放、平移同帧 `snapTo`；⑤ 方向键事件预取前进方向 2 张封面（URL / targetPx 与 `Cover` 一致）。
- **测试**：新增 `PlayerQueueOverlapTest`（真实渲染逐帧扫 y=260：旧实现出现 110..1230 合并段 1121px 失败，新实现通过；覆盖 6 次切换、3 帧反向、32ms 5→5 连按、snap 归位视觉中心）；`PlayerQueueReboundGuardTest` 改为断言槽宽恒 540 / 首帧不反向 / 目标单调 / 精确居中；全量单测 **170 例 = 168 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。
- **真机**（1920×1080 小米电视，release + AOT）：测试包 `_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk`，24,452,499 bytes，SHA-256 `121b0f4ddcbbe49e6b7f872a06266428b7528ef6f354e67d94075fed9cfdcde4`；5 次 → + 5 次 ←（0.6s 间隔）`gfxinfo` **585 帧 / janky 1（0.17%）/ Slow UI 0 / Slow draw 1**；快速 5→+5←（连续 input，无间隔 sleep）163 帧 / janky 6（3.68%）/ Slow UI 6；截图显示聚焦封面中心 960、相邻视觉间隙约 16px；两段式返回第一下瞬时回当前曲并居中、第二下回播放页焦点落队列按钮。
- **当前状态**：未提交、未发版；`dist/` 正式包仍为 0.1.2（ui80，`e3bd0ba8…f41926`）。前一轮 vsync 改动仍未提交。文档已同步：README、CHANGELOG、design-spec v22、qa-device 44.48、roadmap、dist/docs 快照、handoff。

## [未发布] — 2026-12-26 · 播放页 60fps 根因：电视快应用透明悬浮窗强制 GPU 合成；位置/波形接 vsync

- **背景**：用户要求播放页歌词达到 60fps（可接受 50 多帧），只在意效果；允许跟随 vsync，但明确禁止改动歌词辉光模糊与逐字歌词效果。
- **真机根因**：播放页只有约 52fps 的原因不是 `delay(16)` / KeepFrames / 动画缩放 / 温控，而是小米电视上 **`com.miui.hybrid.tv`（快应用服务框架）残留的完全透明悬浮窗**（`APPLICATION_OVERLAY`，520×200 @ (1370,30)，2026-12-25 17:33 一次快应用启动后残留）。它在顶层使飞牛音乐全屏层在 SurfaceFlinger 中从 HWC `DEVICE` 掉到 `CLIENT`（GPU 合成）；`am force-stop com.miui.hybrid.tv` 后恢复 `DEVICE`，10s gfxinfo 从 521 帧（52.1fps）变为 **602 帧（60.2fps）、jank 0.33%**，`SurfaceFlinger --latency` 中位 16.67ms / p90 16.92ms。
- **对照**：关闭悬浮窗后同一首《珊瑚海 feat. 梁心颐》官方 0.1.2（`delay(16)`）601 帧 / jank 0.33% / p50 14ms，vsync 测试包 602 帧 / jank 0.17% / p50 14ms——两者都到 60fps，vsync 改动不是 60fps 的必要条件。逐字+译文长句歌曲《今天你要嫁给我》603 帧（60.3fps）、jank 0.17%，歌词效果无需改动。
- **代码（保留，未提交）**：新增 `ui/FramePacing.kt`（release 走 `withFrameNanos`，debug 保留 16ms 定时以兼容 Robolectric）；`ui/player/SmoothPosition.kt` 与 `ui/components/PlayingWaveform.kt` 改用 `awaitNextFrame()` 跟 vsync；未改 `PlayerLyrics` / `KaraokeLineText` / 辉光 / 逐字 / 翻译。
- **测试**：`:app:testDebugUnitTest` 169 例 = 167 通过 + 2 跳过 + 0 失败；测试包 `_work/apk/fnmusictv-0.1.2-vsync-test-2026-12-26.apk`（SHA-256 `53d9946829211e27fe4081c75b266dc7140dfc76f3bae591d8358d826372670c`）。
- **用户复测**：2026-12-26 用户反馈「我测试没什么问题了」（屏幕效果/流畅度确认）。
- **文档整理**：`docs/qa-device.md` 新增 44.47（阶段范围更新到 44.47）；`docs/README.md`、`docs/roadmap.md`、`docs/device-migration.md` 同步当前版本与电视快应用悬浮窗陷阱；`docs/design-spec.md` 升 v21（非视觉：帧驱动/性能陷阱）；`README.md` 已知问题新增该项；`.dsh-handoff/` 索引与交接已更新；`dist/docs/` 快照同步整理。
- **用户侧提示**：快应用悬浮窗停用后 30+ 分钟未自动重启，重启电视预计可清掉残留（未实际重启验证）；若再次打开快应用后播放页掉到约 52fps，先执行 `adb shell am force-stop com.miui.hybrid.tv`。不要为性能永久禁用该包（会禁用快应用功能）。

## [发布] — 2026-12-26 · 0.1.2（ui80：队列左切首帧 24px 反向回弹修复）

- **用户反馈**：0.1.1 修掉「到位后回弹」后，实际看仍有回弹——「从右往左慢速滚动有轻微回弹，快速滚动就有明显回弹」。
- **根因（另一次回弹，与 0.1.1 的槽宽 spring 不同）**：
  - 队列封面流聚焦槽 588px、非聚焦槽 540px（差 48px）。向左切歌时，旧焦点在目标右侧，正好是 `LazyRow` 的滚动锚点；新目标槽 540→588 会把旧焦点顶右，LazyList 为保持锚点不动自动把 scroll 加 48（等效）。
  - 结果：目标与旧焦点中心在按下瞬间**先向左退 24px**（目标 `dC -580 → -604`），再被滚动动画拉回右侧中线——慢速单按是「轻微回弹」；快速连按/长按时每按一次都插入一次这种反向补偿，看起来就是「明显回弹」。向右切原本就是目标/旧焦点朝行进方向移 24px，所以没有肉眼回弹（真机旧包 s1：目标 190→178、旧焦点 480→468；s2：769.9→757.9→…→480 单调）。
  - 排查同时排除了：`animateScrollToItem` 过冲（临界阻尼、两段式速度继承也不会越中）、视觉缩放 spring（仅 ±1.4px）、focus bringIntoView、`enterProgress`、末尾 `animateScrollBy(delta)`（正常为 0）。
- **修法（`ui/player/PlayerQueueFlow.kt`）**：
  - `PlayerCoverFlow` 在焦点变化的重组 apply 阶段（layout 测量前）用 `SideEffect` 调 `reanchorBeforeFocusChange`：**仅 `newFocus < oldFocus`** 时把滚动锚点改到新目标、物理 scroll 保持不变。这样左切首帧目标与旧焦点中心各向行进方向前移 24px、**其余可见封面完全不动**；右切保持旧逻辑（原本只向行进方向移动）。
  - 返回键归位（`snapScroll`）不做预锚定；`|Δ| > 6` 的整段跳转仍走原定位路径；保留 `animateScrollToItem`。
  - 预锚定若发生在旧动画仍在跑时，`requestScrollToItem` 会触发 LazyList 的取消协程；仅在「确实重锚且当时在滚动」时于新动画前等它收尾（约 1 帧），避免新动画被取消后停住；慢速单步与右切无额外等待。
  - 关键逐帧对照（Robolectric 16ms）：左 5→4 由旧 `-580 → -604 → -531 → …` 变为 `-580 → -556 → -485 → …`，旧焦点 `0 → +24`，外围项 `3/6/7` 位移 0；右 4→5 与旧实现逐帧一致 `+580 → +556 → +485 → …`；key 驱动 80/150/256/280/300/320/340ms 连按、队尾 9→4、到 0 均无反向、无停住、final 0。
- **回归**：新增按键驱动 `PlayerQueueReboundGuardTest`（6 例：慢速左右单步、20 项中段左右 80ms 连按、队尾 9→4、到 0、320ms 尾键）；断言首帧目标/旧焦点只前进 ≤24px、外围 `|Δ|≤1`、不反向/不越中、连按中间步必须推进、final raw=0。另用 `_work` 逐帧探针 31 例（不入库）做诊断。
- **真机（0.1.2，1920×1080 小米电视，release + AOT）**：
  - s1 慢速 ←：目标 `190 → 202 → 303.5 → 403.5 → 451 → 476.5 → 479 → 480`（首帧 +12@540p = +24@1080p），旧焦点 `480 → ~488.5 → 592 → … → 770`，外围 `0..46 / 635..879` 不动；旧包的 `190→178 / 480→468` 反向消失。
  - s2 慢速 →：`769.9 → 757.9 → 656.5 → 509.2 → 483.5 → 481 → 480`（与旧包同向单调，无越中）。
  - s3 快速 ←×5（5×input，200–290ms）：每拍目标 `190 → 202 → 303.5 → 403.5 → 470.5 → 480.5`，旧焦点先 +12 再右移，外围不动；s4 快速 →×5：末拍 `563.5 → 510 → 490 → 483.5 → 481.5 → 480.5`，外围不动。
  - s5 burst ←×5：`209.5 → 427.5 → 473.6 → 477.6 → 479 → 480`；s6 burst →×5：`563.5 → 510 → 490 → 483.5 → 481.5 → 480.5`。
  - 所有场景均单调向中心、无越中，最终停在 480±0.5（1080p 960±1）；burst 仍有约 4–5 帧中间停顿（旧包同样存在，非反向）。录屏为 damage-based：静止段不产帧，当前曲在视口内（波形动画）时 41–55fps（旧包 47–52fps）。
- **测试**：提交态 `:app:testDebugUnitTest` **169 例 = 167 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；含 `PlayerQueueReboundGuardTest` 6/6、`PlayerQueueFlowTest` 1/1。含诊断探针时为 200 = 198 通过 + 2 跳过。
- **版本与产物**：`versionCode 2 → 3`、`versionName 0.1.1 → 0.1.2`；`_work/apk/fnmusictv-0.1.2-release.apk`，24,452,499 bytes，SHA-256 `e3bd0ba82a7c35010048e5d28f72e9e5baa9a9d7047fe0ed11530f7f51f41926`，签名 `CN=fnmusictv`。GitHub Release `v0.1.2`。

## [发布] — 2026-12-26 · 0.1.1（ui75～ui79：喜爱歌曲歌单、歌单详情对齐专辑页、队列聚焦放大与回弹修复、首页双击退出）

- **队列封面流回弹修复（ui79，用户反馈）**：
  - 现象：播放页右下角队列封面流里按 → 切到下一首，目标封面到位后会向回弹一下（约 40px），← 方向不明显；所有歌单 / 专辑 / 推荐队列都出现。
  - 根因：聚焦封面放大 1.09× 后，槽宽跟着 `animateFloatAsState(spring)` 一起变；Compose `animateScrollToItem` 在动画开始时按旧槽宽记下目标项 offset，动画结束后再 `snapToItem(target, 0)`。目标项 offset 从约 604 变到 556，所以先滚到旧位置、再 snap 回 40～48px，观感就是回弹。
  - 修法：布局槽宽按最终焦点态直接到位（聚焦 588 / 非聚焦 540），封面视觉缩放仍走 spring；目标项 offset 不再边滚边变，`animateScrollToItem` 直接居中，末尾 snap 变为空操作；末尾补偿在正常路径下为 0。顺手修正「返回键瞬时归位」补偿的滚动方向符号（与 `animateScrollBy` 同号）。
  - 回归：新增 `PlayerQueueFlowTest`（Robolectric + Compose 测试时钟），逐帧检查目标项 offset：向右只能从正 offset 单调到 0，向左只能从负 offset 单调到 0；旧代码会失败，修复后通过。真机抽帧：向右目标中心 1516→1112→980→960，向左 356→…→960，均无反向回弹；连续 5 次 → 的快按也能正确居中。
- **队列封面流聚焦放大（ui77）**：聚焦封面 1.09×（540→约 588），只放大封面；歌名 / 歌手 / 专辑文字不缩放、整体下移 24px 保持 8px 间距；首末留白按最大槽宽计算；进场 / 退场飞行期间视觉缩放随封面流进度收放，起止仍为 540×540。
- **资料库内置「喜爱歌曲」歌单（ui75～ui77）**：
  - 资料库 → 播放列表固定第一张，封面用首页同款星图（`home_star_art`），计数包含收藏数；不可重命名 / 删除，不出现在「添加到播放列表」选择器。
  - 收藏 / 取消收藏成功时同步「喜爱歌曲」列表与计数；在喜爱歌曲详情取消收藏的操作收敛到播放页星号（详情页不显示「移除」）；普通自建歌单仍可在行内移除。
- **歌单详情页对齐专辑详情页（ui77～ui78）**：
  - 大封面 735×735 @ (80,80)、圆角 28、与专辑页同款阴影，固定在左侧；标题 60sp / 元信息 30sp @ x=900；播放按钮 x=897；紧凑页头首曲顶 366；曲目行复用专辑页 `AlbumTrackRow`（109 高、无小封面、序号 865..925、歌名 950、时长右缘 1850）。
  - 焦点移到某首歌时左侧大封面切换为该曲封面；焦点回到「播放」/「…」时恢复歌单封面（喜爱歌曲 = 星图）；背景改为封面取色的纯色底（不再铺第一首歌封面）。
  - 喜爱歌曲详情不显示「…」与行内「移除」；普通歌单保留「…」和行内「移除」（行聚焦后 → 到移除，OK 移除）。
- **首页返回退出应用（ui75）**：首页第一次按返回弹系统 Toast「再按一下返回退出应用」，2 秒内再按一次停播并 `finishAndRemoveTask()`；离开首页 / 打开播放页或弹窗后计时清零；其他页面仍保留原来的双击返回顶栏行为；首页不再走右侧/顶栏双击回顶。
- **版本与关于页**：`versionCode 1 → 2`、`versionName 0.1.0 → 0.1.1`；设置 → 关于改为读取 `BuildConfig.VERSION_NAME`，不再写死 0.1.0。
- **测试**：`:app:testDebugUnitTest` **163 例 = 161 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；新增 `FavoritesPlaylistTest`（6）、`HomeExitBackTest`（3）、`PlaylistLayoutTest`（2）、`PlayerQueueFlowTest`（1）。
- **验证**：`:app:assembleRelease` + zipalign + apksigner（`CN=fnmusictv`）→ `_work/apk/fnmusictv-0.1.1-release.apk`
  - 24,452,499 bytes；SHA-256 `e4150cf5c750efb602cc1e69b9efcb72a7863a3a303e146c8197f4306e65d301`
  - 电视已安装同 SHA、AOT（`status=speed`）；真机复验：队列左右切换不回弹（喜爱歌曲 + 为你精选）、连按 5 次仍居中、两段式返回、首页第一次返回 Toast / 2 秒窗口 / 双击退出、版本 0.1.1；测试后已把电视休眠并断开 adb。

## [发布] — 2026-12-25 · 0.1.0 公开版（ui65～ui74：队列文字、译文渐隐、音频增益胶囊、波形对齐、冷启动清零）

- 队列封面流（ui65～ui69）：聚焦卡第二行显示 `歌手 — 专辑名`，未聚焦卡只显示歌手；正在播放卡在歌名前加波形；顶部改为队列来源名 / 当前曲专辑名；超长歌名沿用右缘渐隐。
- 译文渐隐（ui68）：翻译开关切换时，译文小歌词以淡入/淡出 + 纵向收展过渡（目标电视动画缩放 0.5× 下实测约 0.5s），主歌词行不跳动。
- 音频增益胶囊（ui70～ui72、ui74）：按 OK 后增益圆钮原位向上展开为 70×234 竖向胶囊；↑/↓ 在 20 档间调整并即时试听，整根胶囊自底向上连续填充 `#F5F2EC`；←/→ 被拦截；OK/Back 保存并收起；3 秒无操作自动回退到展开前档位、不写 Prefs 并隐藏控制条。0 档灰色喇叭，>0 档改用 `#FC3049` 红色素材；收起后 >0 档未聚焦保留 16% 白圆底。
- 增益启动清零（ui73）：每次进程冷启动或 force-stop 后重开时清零；同一进程内从 Home 回来保留档位。
- 波形（ui72）：专辑详情页当前播放行与播放页（歌名左侧 + 队列封面流）统一单条宽 4px、间隔 3px；播放页波形整体上移 3px，文字位置不变。
- 测试：`:app:testDebugUnitTest` **151 例 = 149 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**。
- 公开仓库：从清洗后的源码重新构建并签名 release APK，见 GitHub Releases；`dist/screenshots` / `dist/docs` 保留快照，APK 与源码 zip 不入 Git。

## [发布] — 2026-12-24 · 0.1.0 正式包 ui64（ui54～ui64 收口：播放页交互、图标优化、入场遮罩、队列性能、专辑过渡页）

- 需求：ui53 发版后按用户反馈连续完成——播放页控制条焦点方向、翻译/收藏/歌词开关与左列平移、队列返回焦点、全项目图标清晰度 P0+P1、进入播放页全屏遮罩、翻译开关样式、队列选曲封面飞回卡顿、打开专辑过渡页时间延长到约 1.5s 并让渐变更优雅。确认口径：图标只做 P0+P1（首页美术 P2 不动）；专辑 4 个图标改 Canvas 矢量；翻译开启未聚焦改白 31% + 白图标；歌词关闭时左列只做水平平移、纵向不动；过渡页电视体感约 1.5s。
- 播放页交互（ui54～ui59、ui62）：
  - 焦点链：根节点 `↑` → 翻译、`↓` → 歌词/队列胶囊；三圆 `←/→` 翻译 ↔ 收藏 ↔ 增益；进度条 `↓` → 歌词 tab；胶囊拆为歌词 / 队列两个独立焦点（ui54～ui59）。
  - 翻译开关：开启未聚焦 = 白 31% 圆底 + 白图标（不再纯白反色），关闭 = 白 8% + 白图标，聚焦（开/关）= 纯白底 + 深色图标；不再抢焦点（ui62）。
  - 歌词开关：`Prefs.showLyrics` 默认开、全局持久化；关闭时隐藏右侧歌词，左侧封面 + 歌名/歌手/波形整体只水平平移到 x=690（`layout offset`，460ms `FastOutSlowIn`），重新打开回 x=80；动画期间单封面、无重影（ui59）。
  - 收藏：选中态白 16% 圆底 + 实心星（未聚焦白 / 聚焦深色），不选中珊瑚色；新增 `player_favorite_filled.png` 实心星 alpha 蒙版。
  - 队列返回焦点：从封面流返回、OK 关闭或选曲退出后，焦点落回右下角队列按钮；封面流退场期间不抢焦点（ui59）。
- 图标清晰度（ui60）：按 2026-12-23 图标优化交接只做 P0+P1——专辑播放 / 随机 / 对号 / 省略号 4 图与曲目行 ▶ 改 Canvas 矢量并删除 4 张 `album_*.png`；导航搜索 43×43、设置 46×46 改为 1:1 alpha 蒙版；登录 logo 预乘 alpha 烘焙 89×85；布局 / 尺寸 / tint / 焦点链未动；首页五角星与背景图 P2 未动；TV 真机 4×/6× 放大边缘干净。
- 进入播放页遮罩（ui61）：`AppRoot.kt` 去掉播放页 `AnimatedVisibility(fadeIn/fadeOut)`，改为 `if (playerOpen)` 直接渲染；下层页面卸载的同一帧即画完整播放页，录屏逐帧确认不再出现 0.73s `#272727` 纯底色帧。
- 队列选曲性能（ui63）：`onTrackStarted` 把服务端歌词拉取 + JSON/TTML/YRC 解析包进 `Dispatchers.Default`，消除选曲时约 0.5s 主线程阻塞；背景取色复用播放页 640 封面缓存（不再单独下载原尺寸），封面流退场期间延后应用背景色；新增 `PlayerMetrics.COVER_TARGET_PX = 640`。
- 打开专辑过渡页（ui64）：标题淡入 260ms；完整展示满 1.0s；标题 500ms 淡出；标题淡到一半时背景 350ms 淡出；淡入 / 淡出统一 `FastOutSlowInEasing`；标称总时长 1.6s，电视 `animator_duration_scale=0.5` 下诊断实测从 `shownAt` 到移除约 1.456s（约 1.5s 体感）；5s 兜底、返回 / 进播放立即清除、不消费按键均未改。
- 测试：`:app:testDebugUnitTest` **127 例 = 125 通过 + 2 跳过 + 0 失败**（新增 `LyricsPreferenceTest` 2 例、`LyricsToggleViewModelTest` 1 例）。
- 验证：release 构建 + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui64-2026-12-24.apk`（24,419,675 bytes，SHA-256 `83c0c3e6d8fb28cf7c1bdb052659c963ea9a41c427acab67f663ee9549155baa`）；电视 `192.168.1.50:5555` 已装同 SHA 并 AOT。真机覆盖：播放页翻译 / 收藏 / 歌词开关与左列平移（119 帧单封面无重影）、队列返回焦点、登录 / 导航 / 专辑 / 曲目行图标 4×/6×、播放页入场录屏无遮罩、队列选曲 framestats / logcat 不再有 0.5s 级阻塞、打开专辑过渡页抽帧与时间日志；证据在 `_work/tv-shots/ui60-*` ～ `ui64-*`。
- 遗留（未在本轮修）：登录页 token 失效（401 + code 99999）仍提示「无法连接 NAS」；登录页冷启动首次 D-pad 无焦点响应；队列选曲新歌歌词首次组合仍有几十毫秒主线程开销（ui63 未重构）。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui64（同一 SHA-256）；`dist/fnmusictv-src.zip`（147 文件）与 `dist/docs/` 已同步刷新；代码 `c6f6346` 与文档 / 交付物已进 `main`；电视保持 ui64。

## [发布] — 2026-12-23 晚 · 0.1.0 正式包 ui53（播放页右下角控件对齐新版 Apple Music + 翻译开关 + 图标抗锯齿）

- 需求：用户对比新版 Apple Music 播放页，指出控件变化集中在右下角（左下角「简介」忽略不做；**历史口径，44.71 起已实现**）；翻译控件对应之前讨论的翻译开关；图标素材在 `am素材/图标素材`；p3 局部图要求一模一样。确认口径：三圆 = 翻译 / 收藏 / 音频增益（参考图三点由音频增益替换）；胶囊 = 左歌词（当前选中）/ 右队列（打开现有全屏封面流）；进度条与时间左右边距 80；增益弹层保留 20 段、右对齐上浮；翻译默认开、全局持久化、无译文也显示。
- 版式（`PlayerStyle.kt` / `PlayerChrome.kt`；参考新版 AM 1920×1080）：
  - 进度条 x=80..1840、轨道 y=897..911（中心 904）；时间 26sp，已播放随游标居中、剩余右对齐；
  - 三圆 70px、间距 24、右缘 1840、y=797..867；底默认白 8% / 选中白 16% / 聚焦纯白 + 深色图标，排列翻译 / 收藏 / 增益；
  - 胶囊 172×70 @ x=1668..1840 / y=960..1030，外底白 8%；左「歌词」当前态块 72×62 白 31%（4px 内缩）；右「队列」聚焦纯白、图标反色，OK 打开现有队列封面流；不新增右侧队列列表；
  - 增益弹层 608×208、底 `#F21B1715`、白 10% 描边；右缘对齐 80、贴三圆上方 24px（原居中会超出屏幕）。
- 翻译开关（`Prefs.kt` / `AppViewModel.kt` / `PlayerScreen.kt` / `PlayerLyrics.kt`）：`Prefs.showTranslation` 默认 true、全局持久化；翻译圆钮切换 `KaraokeLyricsView.showTranslation`，只影响渲染，不重新请求 / 解析歌词；无译文曲目也显示按钮。
- 图标抗锯齿（`res/drawable-nodpi/player_*.png`）：352×352 源图不再在运行时缩到 28–42px；改为按 1080p 实际绘制尺寸用 Lanczos 烘焙 1:1 白色 alpha 蒙版（翻译 42 / 收藏 30 / 歌词 28 / 队列 32，增益喇叭 Canvas 34），`Icon` 只做 tint；生成脚本 `_work/scale_player_icons.py`，源文件保留。3× 对照图 `_work/ref-layout/new-am/ui53-icons-pill-compare.png`，用户确认「图标真的清晰了很多」。
- 焦点链（`PlayerScreen.kt`）：根 → 翻译 → 进度条 → 胶囊；三圆 ←/→ 翻译 ↔ 收藏 ↔ 增益；进度条 ↑ 回翻译、↓ 到胶囊；胶囊 ↑ 回进度条、OK 开队列；增益弹层打开时 ←/→ 调级、↑/↓ 收起；5 秒自动收起沿用。
- 收藏回滚（`AppRoot.kt` / `AppViewModel.kt`）：删除重复的收藏乐观更新；收藏接口失败时把本地星星回滚到旧值，避免本地与服务器相反导致后续一直「收藏失败」。
- 诊断：保留 `FnApi` / `TtmlLyricsParser` / `OnlineLyrics` / `AppViewModel` 的歌词源诊断日志与收藏请求日志，均仅 `BuildConfig.DEBUG` 生效。
- 测试：`:app:testDebugUnitTest` **123 例 = 121 通过 + 2 跳过 + 0 失败**（新增 `TranslationPreferenceTest`）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui53-2026-12-23.apk`（24,411,651 bytes，SHA-256 `5df55803fcc0c96d285046d3b7b70b83d0f0f0adc937b1684ef6058e9bb83a5c`）；电视 `192.168.1.50:5555` 已安装同 SHA 并 AOT。真机：翻译关/开、增益 +3 dB / 回 0、收藏选中态与开/关、胶囊开队列、三圆/胶囊/进度条几何与参考对齐、5 秒自动收起均通过；截图 `_work/tv-shots/ui53-final-paused.png`、`ui53e-04-gain-panel.png`、`ui53e-02-translation-off.png`、`ui53e-03-translation-on.png`、`ui53d-03-queue.png`、`ui53-final-fav-on.png` / `ui53-final-fav-off.png`。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui53（同一 SHA-256）；`dist/fnmusictv-src.zip`（148 文件）与 `dist/docs/` 已同步刷新；代码 `3e4aba1` 与文档 / 交付物已进 `main`；电视保持 ui53。

## [发布] — 2026-12-22 深夜 · 0.1.0 正式包 ui52（播放页版式对齐 + 超长歌名渐隐 + 对唱 person 计数修复）

- 需求：用户提供带 dp 标注的 Apple Music 对唱播放页截图与项目当前截图叠图，指出封面大小、歌词框左缘已重合，需要调整「歌词右对齐位置、歌名与封面底边距离、歌手与歌名相遇距离」；并补充超长歌名参考图（《My Boy Only Breaks His Favorite Toys》）：波形 + 间隔 + 歌名总宽不超过封面宽度，超出封面右缘做渐隐或裁掉；对唱另反馈 2 人 + 合唱（v1/v2 + v3 group）被整首左对齐。
- 对唱 person 计数修复（`Models.kt`、`TtmlLyricsParser.kt`、`PlayerLyrics.kt`）：
  - 解析 `<ttm:agent type="person|group|other">`，`LyricLine` 增加 `agentType`；
  - `duetAgentAlignments` 只统计 `type=person`（未声明 type 的旧样本按 person）；group / other 不计入、保持通栏左对齐；0 / 1 / 3 个以上 person 仍回退通栏；
  - 2 人 + 合唱时 v1 左 / v2 右 / v3 合唱通栏；新增 2 例对唱布局测试 + 1 例 parser agent type 测试。
- 播放页版式（`PlayerStyle.kt`、`PlayerScreen.kt`、新增 `PlayerTitleRow.kt`；按 1921×1081 参考图与 1920×1080 真机截图，1dp=2px）：
  - 歌词右内边距 240→152：文字区右边界 1648→1736，右对齐歌词 / 译文右缘 x≈1643→1731–1732（Apple 1732 = 94dp）；歌词左缘 815.2 不变；
  - 歌名盒顶 765→756：真机字形顶 765（H 765..786），Apple 765..786；波形→歌名可见间距 21→19px（Apple 19px）；
  - 歌手相对歌名上拉 8→3：歌名降部底→歌手顶 8px（Apple 8px）；歌手 T 字形 800..821，与 Apple 完整重合；歌手底到屏幕底 129dp；
  - 超长歌名：短歌名整组居中；总宽超过封面（540）时贴封面左缘、单行排到封面右缘，右缘 26px 渐隐（离屏 `DstIn` 透明度遮罩，不用高斯模糊）后裁掉，不换行、不省略号；统一 40px 行高，纯拉丁歌名在行内垂直居中，避免歌手行上跳；
  - 按用户选择不动字号：歌名 / 歌手仍 30sp，标题字宽比 Apple 窄约 8%（392 vs 424），波形组中心一致。
- 测试：`:app:testDebugUnitTest` **122 例 = 120 通过 + 2 跳过 + 0 失败**（新增 `TitleRowPlacementTest` 5 例、对唱布局 2 例、TTML agent type 1 例）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui52-2026-12-22.apk`（24,390,947 bytes，SHA-256 `a55c1b6b6e6dac0bbdd27a4afbe8817b81de84ce2ec5c1180f0262620f62bf6d`）；电视已安装同一 SHA 并 AOT（`status=speed`）；用户确认后合并 main，未再动电视。
  - 《Hong Kong》（混排短歌名）：歌词右缘 1731–1732（Apple 1732）；H 765..786（Apple 765..786）；歌手 800..821（Apple 800..821）；波形→歌名 19px（Apple 19px）；暂停在第二段副歌右对齐处（`_work/tv-shots/v4-09-final-paused.png`）。
  - 《My Boy Only Breaks His Favorite Toys》（纯拉丁超长歌名）：波形 x=80..104、标题 x=123..617、渐隐 594..620；歌名 765..792（Apple 765..792）、歌手 800..827（Apple 799..827）；不换行 / 无省略号（`_work/tv-shots/v4-02-long.png`）。
  - 性能：播放页 12 秒 `gfxinfo` 723 帧、janky 0.28%、Missed Vsync 0。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui52（同一 SHA-256）；`dist/fnmusictv-src.zip`（142 文件）与 `dist/docs/` 已同步刷新；代码已进 `main`（`87fd1e0` 对唱修复、`d4fcecf` 版式）。

## [发布] — 2026-12-22 晚 · 0.1.0 正式包 ui51（Apple Music TTML 逐字歌词 + 对唱左右对齐）

- 需求：曲库提供 Apple Music 原始 TTML；播放端需要支持 TTML 逐字歌词、译文和双人对唱左右对齐。用户提供《Hong Kong (feat. 王菲季候風) - Single》TTML，并在 Apple Music 页面确认「按行左右对齐，不是切成两个半宽栏」。
- TTML 解析（`TtmlLyricsParser.kt`，`OnlineLyrics.parseAnyLyrics` 自动识别）：
  - 解析 `<p>` 行时间、`<span>` 词/字时间；支持 `15.531` / `1:09.454` / `00:01:09.454` / `ms` / `s` 时间写法；
  - 保留 span 间空格（逐词分组用）、`x-translation` 译文；`x-bg` / `x-roman` 不进入正文与逐字时间；
  - 新增 `<iTunesMetadata><translations>` 读取，优先 `zh-Hans`，按 `for` / `itunes:key` 对齐；与原文相同的译文不返回（英文行不重复，繁体中文行显示简体）；
  - 新增 `<p ttm:agent>` 保留演唱者 id，并支持外层 `<div>` 继承；
  - 保留 DOCTYPE 拒绝、2MB 输入 / 5000 行 / 每行 512 段上限；坏时间轴自动退回行级。
- 对唱布局（`Models.kt`、`PlayerLyrics.kt`）：
  - 按时间顺序收集 agent，**恰好两个**时第一个出现的行左对齐、第二个右对齐；0 个、1 个或 3 个以上保持通栏；无 agent 行不偏移；
  - 复用歌词组件每行 `KaraokeAlignment`：行宽不变、不切半栏；译文跟随所在行对齐；逐字填充、辉光和滚动不变；
  - 只有词级 TTML 行走左右分列；只有行级时间的 TTML 仍走 `SyncedLine`，暂不左右分列；`x-bg` 和声仍不显示在正文。
- 测试：`:app:testDebugUnitTest` **114 例 = 112 通过 + 2 跳过 + 0 失败**（新增 `DuetLyricsLayoutTest` 2 例与 TTML agent / 译文用例 2 例）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui51-2026-12-22.apk`（24,390,947 bytes，SHA-256 `b5671f612e47c097126a391c83a4a0efa1572c937abe5f062269a3e0f59dd556`）；电视 `192.168.1.50:5555` 已安装 + AOT。真机播放《Hong Kong》：
  - v1 英文行在左、逐字填充正常；v2 中文行在右、简体译文右对齐、行内逐词推进正常；v2 唱完切回 v1 左对齐；
  - 目录没有同名 `.lrc` 时，`/music/api/v1/lyric/list` 只有 `source=1` 的 TTML 标签候选，播放期间没有新生成 `.lrc`；
  - 排障发现：MusicTag 保存 FLAC 时会额外生成同目录行级 `.lrc`，服务端 `source=2` 外挂 `.lrc` 优先于 `source=1` 标签，会盖住 TTML；批量用 MusicTag 写标签前须关闭该行为或在保存后备份 / 清理 `.lrc`。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui51（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码已进 `main`（`2584d7e`，含 TTML 解析与对唱；`experiment/ttml-lyrics` 保留）。

## [未发布] — 2026-12-22 上午 · 文档整理（交接索引归一 / 当前口径复核）

- `.dsh-handoff/README.md`：「最新」索引表里旧行的「上一轮 / 前一轮 / 数字序号」统一改为「更早（日期）」；只保留真正的上一轮为「上一轮」。
- `docs/README.md`：顶部补「当前状态（2026-12-22 上午）」一行（ui50 / 单测 104 例 / qa-device 44.1～44.32 / APK `1ac6c61a…ab3962c7`）；根 [README.md] 已知问题表补「歌手页从专辑返回直接回顶部」已修复行，并把测试包入 `dist/` 行的发版日期改为 2026-12-22 上午。
- 复核当前口径：ui50 / APK SHA-256 `1ac6c61a…ab3962c7` / qa-device 44.1～44.32 / E02～E26 / 交接总索引最新 ui50；主文档相对链接检查通过。
- 本轮仅整理文档，不改代码、不重新构建 APK。

## [发布] — 2026-12-22 上午 · 0.1.0 正式包 ui50（歌手页从专辑返回精确还原滚动位置与专辑卡焦点）

- 需求：用户反馈在歌手详情页最下面的「专辑」横排点开专辑，返回时直接回到歌手页顶部，应原路返回列表；确认口径：覆盖艺人页所有专辑入口（最新发行 / 代表专辑 / 底部专辑横排）、精确还原纵向与底部横排位置和焦点、经播放页或其他专辑逐级返回也还原。
- 根因：`ArtistScreen` 只在从播放页返回时用 `PlayerReturn` 还原滚动与歌曲卡焦点；从专辑页返回时页面整体重建，`LazyColumn` 回顶、底部 `LazyRow` 回到开头，焦点落回默认项。
- 修复（`AppViewModel.kt` + `ArtistScreen.kt`）：
  - `AppViewModel` 新增 `ArtistAlbumEntry { Latest, Featured, Row }`、`ArtistReturn(index, offset, albumGuid, entry, featuredScroll, albumRowIndex, albumRowOffset)` 与 `artistReturns: Map<艺人 guid, ArtistReturn>`；登录 / 登出 / 换根 / 双击回顶栏 / 关闭整页清空，`openArtist(guid)` 移除该艺人旧快照；
  - `ArtistScreen` 三个专辑入口各自 FocusRequester（`latestFocus` / `featuredFocus` / `albumRowFocus`）；点专辑时 `recordAlbumReturn` 记下纵向 index/offset、`featuredScroll.value`、底部 LazyRow index/offset、专辑 guid 与区块；返回时三个滚动容器用快照初始化，`LaunchedEffect` 消费快照并请求焦点（15×80ms 重试），焦点落位后等 120ms 再用 `scrollToItem` / `scrollTo` 强制精确位置；底部横排 `onFocused` 自动滚动在恢复期间用 `suppressAlbumRowScroll` 抑制；
  - 直接播歌返回仍走原有 `PlayerReturn` 路径。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui50-2026-12-22.apk`（24,390,947 bytes，SHA-256 `1ac6c61a1423afca27f36d5770259968eaf679af318e0e2412079a72ab3962c7`）；电视 `192.168.1.50:5555` 已安装 + AOT。真机孙燕姿歌手页：底部「专辑」横排两种横向位置、代表专辑大卡、最新发行卡、以及底部专辑 → 专辑页 → 播放页 → 逐级 BACK 的前后截图均 **sha256 一致**（`ui50-30/31`、`ui50-32/33`、`ui50-34/35`、`ui50-38/39`、`ui50-36/37`）。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui50（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [未发布] — 2026-12-22 上午 · 文档整理（design-spec v16 / 当前口径统一）

- design-spec 升至 **v16**：把 12-21 晚 ui45～ui49 的五段「v15 补记」合并为一段 v16 口径（阴影预烘焙、专辑波形 -30%、顶栏气泡字重 / 颜色跟随、短专辑更多留白）；v15 恢复为当时的 12-21 全天收尾记录。
- 修正残留旧口径：README §0 / 交接索引「当前页最多用文字颜色轻量区分」→ 当前页不再单独高亮、白色气泡是唯一强提示；design-spec §1「导航胶囊（选中未聚焦）字 `#FFFFFF`」→ 无底色且无单独高亮（默认暗灰 / 素材原灰）；docs/README 的 design-spec 摘要「顶栏字重 500/650」改为当前口径。
- 当前版本口径统一为：ui49 / 单测 104 例 / qa-device 44.1～44.31 / APK `fbcd7a1e…c98c8633`；README、docs/README、roadmap、device-migration、qa-device、EXPERIMENTS、handoff 索引与 design-spec 同步；`dist/docs/` 快照刷新。
- 本轮只整理文档，不改代码、不重新构建 APK。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui49（修复短专辑「更多{歌手}的作品」被固定封面遮住）

- 现象：用户看单曲专辑《半句再见》详情页截图，要求检查该界面有没有 bug。发现底部「更多孙燕姿的作品」标题完全被 735×735 固定封面盖住，前两张卡片上沿也被切平（长专辑不受影响）。
- 复现（无简介、1 首）：表头 423 + 曲目 109 + 末尾信息 140 → 「更多」标题顶（内容 y=672）；封面固定在 y=80..815；标题 672..718 完全落在封面内；卡片可见封面顶 = 672+46+45+24 = 787，被封面盖住 28px。
- 根因：`infoBottom` 之后直接接「更多」区块，短专辑滚动量 0 时信息块底边还在封面下沿之上；代码注释假设「短专辑更多标题滚动 0 就可见」不成立（标题 x=80 正在封面正下方）。
- 修复（`AlbumScreen.kt`）：
  - `AlbumMetrics.MORE_MIN_TOP_GAP = 45`；有「更多」区块时 `infoExtraBottom = (封面底 815 + 45 − (infoTop + 140)).coerceAtLeast(0)`，`infoHeight = 140 + infoExtraBottom`，`infoBottom = infoTop + infoHeight`；
  - `AlbumInfo(extraBottom = infoExtraBottom)` 高度 = 140 + 额外留白；`albumItemStart` 增加 `infoHeight` 参数（`moreItemStart = infoStart + infoHeight`）；`scrollPx` 的 remember key 加入 `infoHeight`；
  - 长专辑 / 无「更多」区块 / 差值 ≤ 0 时行为不变；短专辑标题顶 = 860（封面底 815 + 45），卡片可见封面顶 = 975。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui49-2026-12-21.apk`（24,390,947 bytes，SHA-256 `fbcd7a1ecfe40bd4a9bc61d696c5fff55299a7aa5183bdec1187f927c98c8633`）；电视 `192.168.1.50:5555` 已安装 + AOT。真机路径资料库 → 艺人 → 孙燕姿 → 专辑行 → 半句再见：初始页「更多孙燕姿的作品」标题完整可见、卡片从 y≈975 开始（`_work_tv/ui49-11-album-banju-fixed.png`）；↓ 到「更多」卡片（日落 2025）聚焦放大 / 列表上滚正常（`_work_tv/ui49-12-more-card-focus.png`）。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui49（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui48（顶栏颜色 / 图标也只跟随白色气泡）

- 现象：用户看 ui47 真机截图反馈——气泡已从「主页」移到「资料库」，「主页」却仍是白色高亮，「新发现」又是灰色；用户要求气泡挪到哪项哪项加粗发亮，挪走时字必须回到暗灰，不能是白的亮色。
- 根因：ui47 只把**字重 / 中文描边**改为跟随气泡，`selected`（当前页）仍用白色文字 / 白色图标；气泡外的当前页看起来仍是「高亮」。
- 修改（`NavBar.kt`）：
  - 删除 `NavSelectedText`；`NavTextItem` / `NavIconItem` 去掉 `selected` 入参，颜色、图标 `on/off` 全部改看 `bubbleOn`（`pillVisible && sliderTarget == target`）；
  - 文字：气泡内 `#161616` 黑字，气泡外一律 `#9A9A9C` 默认灰（当前页不再白字）；图标：气泡内黑、气泡外素材原灰（搜索 `#8A8A8C` / 设置 `#888888`）；
  - 焦点进内容、气泡淡出后全栏回默认灰；字重 / 中文补粗描边 / 240ms 过渡与 ui47 一致，颜色仍 140ms 过渡。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui48-2026-12-21.apk`（24,390,947 bytes，SHA-256 `293710b1c32f79e593f52155af1960f9f19fba81229bedb896e6e6dc45c369a5`）；电视 `192.168.1.50:5555` 已安装 + AOT。
  - `_work_tv/ui48-00-launch.png`：气泡在「主页」且「主页」加粗；
  - `_work_tv/ui48-01-focus-library.png`：首页上气泡 → 移到「资料库」（当前页仍是主页）：只有「资料库」加粗黑字；「主页」不再白字，灰度最高值 255 → 154（`#9A9A9C`），与「新发现」一致；
  - `_work_tv/ui48-02-library-page.png`：OK 进入资料库页后气泡仍在「资料库」（焦点留在顶栏），其余项灰；
  - `_work_tv/ui48-03-focus-left-nav.png`：↓ 焦点进左栏「最近添加」、气泡淡出后，顶栏全灰（当前页「资料库」也不高亮）；
  - `_work_tv/ui48-04-nav-back.png`：↑ 回顶栏，气泡回到「资料库」。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui48（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui47（顶栏字重只跟随白色气泡并随滑块平滑过渡）

- 需求：用户反馈顶栏字重有问题——希望白色气泡移到哪一项，那一项文字字重就加重，气泡移走就恢复默认。确认后口径：**只有白色气泡所在项加粗**；当前页白字不再加粗（避免两处强调叠加）；加粗程度不变（650 + 中文 0.4px 同色补粗描边）；字重 / 描边与滑块同为 240ms `tween(FastOutSlowIn)` 平滑过渡。
- 修改（`NavBar.kt`）：
  - 新增 `NavBoldMs = 240`、`NavNormalWeight = 500`、`NavActiveWeight = 650`；`NavTextItem` 新增 `bubbleOn: Boolean`，不再用 `focused || selected` 判定加粗；
  - `bubbleOn = pillVisible && sliderTarget == target`，`pillVisible = focusedItems.isNotEmpty() || entryGrace`（跟随白色气泡是否可见，含进入页面的 400ms 展示期；焦点进内容、气泡淡出后全栏回默认）；
  - 每项内部 `boldProgress = animateFloatAsState(if (bubbleOn) 1f else 0f, tween(240, FastOutSlowInEasing))`；`fontWeight = FontWeight((500 + 150 * boldProgress).roundToInt())`；中文描边宽度 `0.4 * boldProgress`，进度 ≤ 0.01 时不叠描边层（避免 `Stroke(0)` 画成发丝线）；
  - 颜色规则不变（聚焦黑字、当前页白字、常态灰）；项宽测量仍按 500 / 650 取较大值，过渡中不跳宽。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui47-2026-12-21.apk`（24,390,947 bytes，SHA-256 `bbd6701d0fc47cb2147add94ce7bb60b32461e54ff76b956b04bc1d7dd8e6dc9`）；电视 `192.168.1.50:5555` 已安装 + AOT。
  - `_work_tv/ui47-00-launch.png`：气泡在「主页」，「主页」加粗；
  - `_work_tv/ui47-01-focus-new.png`：气泡移到「新发现」，「新发现」加粗；当前页「主页」白字恢复默认字重；
  - `_work_tv/ui47-02-focus-left-nav.png`：焦点进内容、气泡淡出后，全栏无加粗项；
  - `_work_tv/ui47-nav-right.mp4`、`_work_tv/ui47-transition-strip.png`：录屏抽帧可见气泡平移与字重同步过渡；
  - 墨迹像素统计（同字号字形区域，灰度阈值法）：气泡态「主页」1029/4800（21.4%）vs 当前页白字 453/4800（9.4%）；气泡态「新发现」1588/6600（24.1%）vs 常态灰 573/6600（8.7%）；
  - `gfxinfo`（顶栏内 8 次左右移动，450ms 间隔）：66 帧 / janky 15.15%（legacy 3.03%）/ p50 20ms / p95 22ms / Slow UI thread 0。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui47（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [未发布] — 2026-12-21 晚 · 文档整理（当前口径统一为 ui46 / 104 例 / 44.28）

- 当前状态统一：根 README、`docs/README.md`、`docs/design-spec.md`、`docs/qa-device.md`、`docs/roadmap.md`、`docs/device-migration.md`、`.dsh-handoff/README.md` 均指向 **ui46**（APK SHA-256 `b1b5c3de…98ef5305`）、单测 **104 例**、QA 范围 **44.1～44.28**；补入 ui45 阴影预烘焙性能修复与 ui46 专辑波形高度 -30% 到当前口径 / 交接索引。
- 旧值标注：`docs/roadmap.md` 与 `docs/qa-device.md` 里 2026-12-20 的专辑波形「4..28」标为当时口径并指向 44.28；更新 README 的交接索引摘要与 design-spec 标题。
- 同步 `dist/docs/` 快照；本轮只整理文档，不改代码。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui46（专辑当前播放行小动态图标高度 -30%）

- 需求：用户指着专辑详情页「当前播放曲目」序号位置的小动态波形（截图中「普通朋友 (Live)」左侧那个），要求「高度减少 30%」。
- 修改：`AlbumMetrics.TRACK_WAVE_MIN_HEIGHT 4 → 2.8`、`TRACK_WAVE_MAX_HEIGHT 28 → 19.6`（单位 dp，1dp=1px）；条数（3）、单条宽度（3）、间隔（2）与颜色（`#9A9A9C`）不变，仍由 `PlayingWaveform` 绘制；播放页歌名左侧的 4 条波形（4..20）不在本次改动内。
- 验证：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui46-2026-12-21.apk`（24,390,947 bytes，SHA-256 `b1b5c3de3e883bf7ce8f2f1e38ed87831933aebc663d2c796c7afc9c98ef5305`）；电视 `192.168.1.50:5555` 已安装 + AOT；真机播放 Fortnight 并移开焦点后，曲目 1 左侧动态波形最大高度实测约 18px（上限 19.6px，旧上限 28px）；截图 `_work_tv/ui46-album-waveform.png`（裁剪对照 `_work_tv/ui46-album-waveform-crop.png`）。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui46（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui45（修复专辑详情页上下滚动 / 选曲卡顿：CSS 阴影预烘焙成位图）

- 现象：用户反馈「专辑详情页上下滚动，选歌曲的时候非常卡」。
- 复现（电视 `192.168.1.50:5555`，release + AOT，按键间隔 300ms）：
  - 专辑详情页头部按钮左右移动：35 帧 / 100% janky（legacy 65.71%）/ p50 **69ms** / p90 81ms；
  - 曲目行聚焦上下换行（10↓ + 10↑）：128 帧 / 100% janky（legacy 85.16%）/ p50 **101ms** / p90 150ms；
  - 同期资料库专辑网格为 7.14% janky / p50 12ms，确认不是整机基线。
- 根因：这台电视关闭了 HWUI 局部重绘（`debug.hwui.render_dirty_regions=false`），任何绘制变化都会整窗重新录制。ui41/42 加上的专辑封面 CSS 5 层阴影（4 层 × 8 步 = 32 个大面积半透明圆角矩形）与曲目聚焦胶囊阴影（5 层 × 8 步 = 40 个圆角矩形）此前是在 `drawBehind` 里**每帧直接 `drawRoundRect`**，大面积半透明叠层把 GPU 打满；对照实验：去掉封面阴影后头部移动降到 20% / 17ms，但曲目换行仍 12.08% / 46ms；两处阴影都去掉后曲目换行降到 1.06% / 18ms。
- 修复：`AlbumScreen.kt` 新增 `buildCssShadowImage()`，把原有 `drawCssShadowLayers` 的同心圆角矩形叠层一次性烘焙成 `ImageBitmap`（含负 spread / blur 外扩边界与 2px 抗锯齿余量），`AlbumScreen` 用 `remember` 持有封面 / 曲目胶囊两套阴影位图，`drawBehind` 每帧改为一次 `drawImage`（保留原有 `graphicsLayer { alpha = focusProgress }` 淡入淡出与全部几何 / 颜色参数）。未改阴影 CSS 数值与版式。
- 结果（同一测量口径）：头部按钮移动 30 帧 / 30% janky（legacy 0%）/ p50 **16ms** / p90 20ms；曲目换行 382 帧 / **1.05% janky**（legacy 0%）/ p50 **18ms** / p90 21ms。视觉回归：封面+阴影区域与修改前截图 PSNR 46.57dB；胶囊阴影外侧条带平均通道差 2.2–2.9/255、最大 7–9，目视一致。
- 测试：`:app:testDebugUnitTest` **104 例 = 102 通过 + 2 跳过 + 0 失败**（Robolectric 截图用例覆盖专辑页渲染）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui45-2026-12-21.apk`（24,390,947 bytes，SHA-256 `42974b489308dc213c3e0893b869b9cdb46990b0cafdce84529318c33ef3569c`）；电视已安装 + AOT；验证截图 `_work_tv/ui45-album-cached-shadow.png`。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui45（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui44（恢复服务端 LRC 歌曲的在线逐字歌词与辉光）

- 现象：用户反馈「逐字歌词和歌词辉光效果又没有了」。
- 根因：2026-12-21 下午 ui42 的「服务端优先 A」在服务端有行级 LRC 时直接使用并跳过在线源；而服务端绝大多数歌曲只有普通 LRC，播放页因此走 `SyncedLineText` 整句显示，逐字填充 + 逐词辉光整体消失。
- 修复（**方案 C：混合**）：
  - `OnlineLyrics.hasWordTiming()` / `chooseLyrics()`：服务端候选本身带逐字时间轴（YRC/KRC）→ 用服务端；服务端只有行级 LRC、在线源拿到逐字（网易云 YRC / 酷狗 KRC）→ 用在线；两边都只有行级 LRC → 服务端优先。
  - `AppViewModel.player.onTrackStarted`：服务端歌词先立即显示，再异步请求在线逐字源，拿到逐字后升级替换（保留 `player.current?.guid == track.guid` 竞态校验）。
  - **不改** `SyncedLineText` / `KaraokeLineText` 的描边 + 填充逻辑，ui43 的空心回归修复保留；回归测试 `LyricFillTest` / `WordedLyricFillTest` 继续覆盖两条渲染路径。
- 测试：新增 `LyricsSourcePriorityTest` 5 例（服务端逐字优先 / 服务端 LRC 升级在线逐字 / 两边均行级时服务端优先 / 服务端无歌词时用在线 / `hasWordTiming`）；全套 **104 例 = 102 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui44-2026-12-21.apk`（24,390,947 bytes，SHA-256 `3eeb1f245838ece2d9fb434bcc132b3829e725a7f205a8fd1519fa58dd5a9151`）；电视 `192.168.1.50:5555` 已安装 + AOT；播放 Smooth Criminal（服务端 LRC，日志 `lines=93 worded=true translated=true`）：当前行按词填充（`So they` 白 / `came into the outway` 灰）、逐词辉光路径恢复，非当前行实心灰不空心；截图 `_work_tv/ui44-worded-fill-verify1.png`、`_work_tv/ui44-worded-fill-controls.png`。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui44（同一 SHA-256）；`dist/fnmusictv-src.zip` 与 `dist/docs/` 已同步刷新；代码与文档已提交 git。

## [发布] — 2026-12-21 晚 · 0.1.0 正式包 ui43（修复 LRC 回落歌词非当前行空心）

- 现象：播放页中非当前行歌词只剩 28% 白的描边轮廓（空心字）。用户反馈「之前修过又出现」。
- 根因（回归）：2026-12-21 凌晨「LRC 回落非当前行改 28% 白」把 `SyncedLineText` 主行改成半透明颜色；该路径用两个重叠 `Text` 分别画描边层和填充层。在 `KaraokeLyricsView` 的 `LazyColumn` 里，Compose 1.9.2 会把半透明填充层吞掉，只剩描边。此前 12-20 的修复只覆盖逐字路径 `KaraokeLineText` 的缓存 `TextPaint`（`drawStyle = Fill`），且 ui42 的「服务端歌词优先」让更多歌曲走 LRC 回落路径，问题因此再次出现在大范围歌曲上。
- 修复：`SyncedLineText` 主行描边 + 填充两层改用**不透明** `textColor`，非当前行的 28% 改加在整行外层 `graphicsLayer { alpha = 0.28f }`；纯拉丁无描边行仍直接用半透明颜色。填充层继续显式 `drawStyle = Fill`。
- 测试：新增 `LyricFillTest`（Robolectric，真实 `LazyColumn` + 三条 `SyncedLineText`，按像素统计实心填充；修复前失败、修复后通过）与 `WordedLyricFillTest`（逐字路径 `KaraokeLineText` 中文未唱行实心，排除同类问题）；全套 **99 例 = 97 通过 + 2 跳过 + 0 失败**。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui43-2026-12-21.apk`（24,390,947 bytes，SHA-256 `b38af97e4e3f8ee0e4d58ae7dccf4cee1609f0cc82932998fd6724525f748159`）；电视 `192.168.1.50:5555` 已安装 + AOT；播放孙燕姿《我要的幸福》、莫文蔚《爱我的请举手》等中文 LRC 歌曲，非当前行均为实心灰（`_work_tv/ui43-lyric-fill-verify5.png`）。
- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk` 已更新为 ui43（同一 SHA-256）；`dist/fnmusictv-src.zip` 已重新打包；`dist/docs/` 已刷新；已提交 git。

## [发布] — 2026-12-21 · 0.1.0 正式包 ui42（标签歌词 + 12-21 全天 UI 收尾）

- 交付物：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（APK SHA-256 `53753c82292db8807dd04bd1117eff296c1380c37092277631510a8a0d10af12`，24,390,947 bytes）；`dist/fnmusictv-src.zip`（146 个文件，2026-12-21 重新打包）；`dist/docs/` 文档快照（2026-12-21 刷新）。
- 内容：12-20～12-21 全部改动（Xbox 版式、全 App SF Pro、歌词制作信息 / YRC 译文 / 超长换行、专辑与胶囊 CSS 5 层阴影、封面圆角 28、播放 / 曲目三角素材、顶栏字重 500/650、资料库滚动缓动、服务端优先标签歌词）。
- 验证：`:app:testDebugUnitTest` **97 例 = 95 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner；电视已安装 ui42 + AOT 并正常启动；标签歌词播放真机验证待测试文件扫描后补。
- git：本轮改动已提交 `main`（`e88f6a6`，无远程，未打 tag）。以下 `[未发布]` 条目均为 12-21 及更早的增量记录，已随 0.1.0 正式包 ui42 一并发布。

## [未发布] — 2026-12-21 晚上 · 文档整理（当前口径统一为 ui42 / 97 例 / v15）

- **README**：专辑页 / 资料库 / 歌词来源等功能行同步当前实现（封面圆角 28、CSS 5 层阴影、`播放按钮.png` 三角 26/24dp、顶栏字重 500/650 + 补粗描边、滚动缓动 `cubic-bezier(0.4, 1, 0, 1)`、服务端优先 A 标签歌词）；文档索引 / 末尾阶段范围统一到 **44.1～44.24**、design-spec **v15**、最新交接更新；已知问题补标签歌词真机验证待办。
- **docs/README**：design-spec 升至 **v15**、qa-device 范围 **44.1～44.24**、最新测试包 ui42、最新交接 4 份与 `dist/docs` 状态（2026-12-21 未发版）同步。
- **docs/design-spec**：升至 **v15**，新增 12-21 全天口径汇总；§2 导航项字重、§3 当前页字重 / 补粗描边、§7 播放胶囊与曲目选中行三角素材、§7 胶囊阴影范围、§12 滚动缓动 / 锚点常量、§13 服务端优先歌词同步；修正 v13 段里残留的封面阴影 `-13px` → `-28px`。
- **docs/qa-device**：页头 / 时间线 / 概要扩展到 **44.24**，补 44.24 资料库滚动缓动定稿条目。
- **docs/roadmap**：更新到 12-21 晚上，补 12-21 全天收尾与标签歌词两行完成项、P1 补标签歌词真机验证待办、测试数与范围同步。
- **docs/device-migration / EXPERIMENTS / .dsh-handoff**：最新测试包 ui42、测试数 97、E18 台账、交接索引与 ui41 缓动追记同步。
- 本轮只整理文档，不动功能代码；随后同日完成发版（ui42），见上方 `[发布]` 条目。

## [未发布] — 2026-12-21 下午 · 标签歌词客户端接入（用户选 A：服务端优先）

按 `handoff-session-tag-lyrics-2026-12-21.md` 执行，用户选择 **A. 服务端优先**。

- `FnApi.lyrics()`：读取 `/lyric/list` 的 `data.preferred` 与候选 `list`；新增 `LyricCandidate` 与 `pickLyricCandidate`（preferred 优先且内容非空 → 否则 source 优先级 2 > 1 > 3/4 > 其他，同级 updatedAt 更新优先）；按内容自动识别 YRC / KRC / LRC（不再只看 `list[0]` 与 `isLRC`）。
- `OnlineLyrics.parseAnyLyrics()`：统一入口；YRC / KRC / 标准 LRC；LRC 复用 `FnApi.parseLrc`（含 `[offset:]` 与同时间戳「原文 + 译文」合并）。`parseYrc` 兼容服务端标签里「词时间相对行首」的写法（首词 start < 行 start → 加行 start）；在线标准绝对时间解析不受影响。
- `AppViewModel.player.onTrackStarted`：服务端有歌词 → 直接采用并跳过在线源（MusicTag 标签/外挂 lrc 真正生效）；只有服务端无歌词时才走在线 `OnlineLyrics.fetch` 兜底（网易云 YRC → 酷狗 KRC → 网易云 LRC）。
- 测试：`OnlineLyricsTest` +2（服务端相对词时间 YRC、`parseAnyLyrics` 自动识别 YRC/KRC/LRC+译文合并）、新增 `LyricCandidateTest` 4 例（preferred / source 优先级 / 同级更新时间 / 空内容）。
- 验证：`:app:testDebugUnitTest` **97 例 = 95 通过 + 2 跳过 + 0 失败**；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui42-2026-12-21.apk`（APK SHA-256 `53753c82292db8807dd04bd1117eff296c1380c37092277631510a8a0d10af12`）；电视 `192.168.1.50:5555` 已安装 + AOT + 启动（首页正常），标签歌词的真机播放验证待测试文件扫描后补；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 下午 · 资料库焦点换排滚动采用调试页调好的缓动曲线

用户用 `_work_tv/album-scroll-animation-lab.html` 调好全部专辑焦点动画，回传 JSON：
`durationMs 300 / anchorRatio 0.5 / easing cubic-bezier(0.4, 1, 0, 1) / columns 4 / focusScale 1.15`；其中 blockSize 192 / gap 24（列、行）/ 视口 568 / topFade 22 是 0.6× 缩略画布，对应本页 320 / 41（列）/ 40（行）/ 948 / 36，比例已一致，不改布局。

- `LibraryScreen.kt` `LibraryFocusScrollSpec` 常量：`LIB_SCROLL_CURVE_Y1 0 → 1`、`LIB_SCROLL_CURVE_X2 0.2 → 0`（`X1 = 0.4 / Y2 = 1`、`DURATION = 300`、`ANCHOR_RATIO = 0.5` 不变）→ 缓动 = `CubicBezierEasing(0.4f, 1f, 0f, 1f)`；资料库「专辑 / 艺人 / 歌曲」三页共用。
- 验证：`:app:testDebugUnitTest` 通过；`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui41-2026-12-21.apk`（APK SHA-256 `dc723240ef790da2a6a5cb9146fe39e55b306bcc5c9b6dacb9d68743b1a98101`），已安装 + AOT；真机当前停留在登录页（NAS 无法连接），本轮未做滚动录屏复验；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 下午 · 滚动动画调试页支持导出项目代码；资料库滚动参数常量集中

- `_work_tv/album-scroll-animation-lab.html`：新增实时「项目代码」导出区——滑块调整后即时生成 `LIB_FOCUS_ANCHOR_RATIO` / `LIB_SCROLL_DURATION_MS` / `LIB_SCROLL_CURVE_X1..Y2` 六个常量与 `CubicBezierEasing` 写法；提供「复制 Compose / 复制 CSS / 复制 JSON」三个按钮。
- `LibraryScreen.kt`：资料库三页共用的 `LibraryFocusScrollSpec` 参数抽为上述 6 个常量（默认仍为 0.5 / 300ms / 0.4,0,0.2,1，行为不变）；`LIB_FOCUS_ANCHOR` 由锚点比例算出（默认仍 606）。以后在调试页调好动画后，复制 Compose 常量贴回该文件即可，无需改结构。
- 验证：`:app:assembleRelease` 构建成功；HTML 内嵌 JS `node --check` 通过 + DOM stub 冒烟。

## [未发布] — 2026-12-21 上午 · 专辑曲目选中行「▶」缩小 20%（30dp → 24dp）

用户确认「就是这个，你刚做的这个」：专辑详情页选中歌曲行的三角尺寸缩小 20%。

- `AlbumScreen.kt`：`AlbumTrackRow` 聚焦分支 `Image(album_play)` 尺寸 `30dp → 24dp`；播放胶囊的 26dp 三角不动。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui40-2026-12-21.apk`（APK SHA-256 `2a35194ffbe66efee0420857159ad74e71d4394293b595d4b6aa76eadfb00aec`）；真机 1989 专辑页 Style 行聚焦截图，三角较 ui39 小 20%；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑曲目选中行「▶」也改用 `播放按钮.png`

用户指出专辑详情页选中歌曲行序号位置的三角（▶ 替换序号）也要换成同一素材。

- `AlbumScreen.kt`：`AlbumTrackRow` 聚焦分支 `FnIcons.Play(30.dp, indexColor)` → `Image(painterResource(R.drawable.album_play), size 30dp, ColorFilter.tint(indexColor))`（与播放胶囊同一个 drawable，颜色随焦点文字色 120ms 过渡）；未聚焦行序号 / 当前曲小波形不变。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui39-2026-12-21.apk`（APK SHA-256 `b5ab35a8694cae45a9ae21137d416b9eca7398dcc14d26edf3702069012f146d`）；真机 1989 专辑页下移 5 首到 Style：白胶囊内为圆角黑色三角；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑详情页播放胶囊三角改用 `播放按钮.png` 素材

用户要求把专辑详情页播放胶囊（210×70）里的三角替换为 `am素材/图标素材/播放按钮.png`。

- 素材入 `res/drawable-nodpi/album_play.png`（352×352，圆角三角，颜色 `#BBBBBB` 为 mask）；胶囊内按 26dp 绘制并 `ColorFilter.tint(Color.White)`（与「播放」白字一致，与参考截图三角形 23×27 尺寸一致）。
- `AlbumScreen.kt`：`AlbumPlayButton` 中 `FnIcons.Play(26.dp, Color.White)` → `Image(painterResource(R.drawable.album_play), Modifier.size(26.dp), tint White)`；曲目行内「▶ 替换序号」的 `FnIcons.Play(30.dp, indexColor)` 不动。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui38-2026-12-21.apk`（APK SHA-256 `b1ed8f1152a6c1d07c91a5e4b416d151daac97c5c74c304c709a19e70ed73804`）；真机 1989 专辑页截图确认胶囊内为圆角白色三角；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 顶栏气泡项字重 700 → 650（补粗描边 0.8 → 0.4px）

用户要求「再减少 50 字重」。

- `NavBar.kt`：气泡项 `fontWeight 700 → 650`（普通仍 500）；CJK 补粗描边 `0.8 → 0.4px`；项宽测量改按 500 / 650 取较大值。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui37-2026-12-21.apk`（APK SHA-256 `3630517031e90a8ac053ea065a6788a70d9f724211ac4c2bb9d084e8e9d7b0af`）；真机首页截图：气泡「主页」比 0.8px 版本略细、仍粗于 500 普通项；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 顶栏气泡项文字再加粗（700 + CJK 0.8px 补粗描边）

用户要求当前页 / 焦点项（气泡态）字重再加 100（600 → 700）。

- 复测发现：系统 CJK fallback 字体对 600 / 700 渲染逐像素相同（甚至 400 与 700 真机截图一致），只改 `FontWeight` 无可见变化。
- `NavBar.kt`：气泡项 `fontWeight = 700`（普通仍 500）；**另对气泡项中文叠一层同色 0.8px 描边 + 填充**（复刻歌词中文行的 fakeBold 思路，按 25sp 缩小；纯拉丁不叠，因为 SF Pro 700 本身生效）。层叠顺序：描边在下、填充在上。项宽仍按 500 / 700 取较大值（描边不改变 advance）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui36-2026-12-21.apk`（APK SHA-256 `09e7be90f80d6aa177034e4bad02232229eacac1c6ee26bce64bd264736cc6f1`）；真机首页截图：气泡「主页」比 500 普通项明显更粗，其余项不变；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 顶栏导航文字字重各 +100（400/500 → 500/600）

用户要求：顶栏「普通状态」与「当前页 / 焦点所在项」两态字重各加 100。

- `NavBar.kt`：`fontWeight` 普通 `FontWeight.Normal(400) → FontWeight(500)`，激活 `FontWeight.Medium(500) → FontWeight(600)`；项宽测量同步改为按 500 / 600 取较大值，防止聚焦换字重时行宽跳动。颜色 / 字号 25sp / 滑块逻辑不变。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui34-2026-12-21.apk`（APK SHA-256 `a4a4bf1deab469f48eb02f886c9858c103513717b5837b86a9589a6a6a1a22cf`）；真机首页截图复核顶栏「主页」白胶囊黑字 600、其余项 500；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑大封面阴影再调整（第 1 层 -28px 扩展、第 5 层 alpha 0）

用户新 CSS：

```css
box-shadow:
  0 14px 25px -28px rgb(0 0 0 / 0.105),
  0 4px 6px  rgb(0 0 0 / 0.053),
  0 8px 12px rgb(0 0 0 / 0.053),
  0 16px 24px rgb(0 0 0 / 0.053),
  0 32px 48px rgb(0 0 0 / 0);
```

- `AlbumMetrics.COVER_SHADOW_CSS_LAYERS`：第 1 层 `spread -13 → -28`、第 5 层 `alpha 0.053 → 0`；`drawCssShadowLayers` 对 `alpha <= 0` 的层直接跳过；其余不变。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui33-2026-12-21.apk`（APK SHA-256 `a1010c7dcce822a68bc91335047b53b2ac574c9d218e853aa74645ce4dd7c189`）；真机 1989 专辑页截图，封面阴影更贴近边缘、更淡；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑详情大封面圆角 10 → 28

用户叠图指出封面圆角偏小，要求调大。按叠图实测参考角 R≈27–28（白封面直边在 y≈127 结束、底边 y≈149，拟合圆角约 27.2），取 **28**。

- `AlbumScreen.kt`：`AlbumMetrics.COVER_RADIUS` 10 → **28**（占位底板与封面共用同一 clip，圆角同步）；阴影基体圆角随之 = max(0, 28 + spread)，第 1 层 -13 后为 15（此前被 clip 到 0）。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui32-2026-12-21.apk`（APK SHA-256 `a08eff036c36745ecd8657c13c1a2712ca649f723c5e116ec8c3296a62107765`）；真机 1989 专辑页截图，封面右下角与叠图参考形状一致；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑详情大封面阴影改 CSS 5 层风格

用户指定新 CSS（与曲目胶囊同一路数，方案 B 近似，1dp=1px 直接按 px→dp）：

```css
box-shadow:
  0 14px 25px -13px rgb(0 0 0 / 0.105),
  0 4px 6px  rgb(0 0 0 / 0.053),
  0 8px 12px rgb(0 0 0 / 0.053),
  0 16px 24px rgb(0 0 0 / 0.053),
  0 32px 48px rgb(0 0 0 / 0.053);
```

- `AlbumScreen.kt` / `AlbumMetrics`：删除旧顶栏气泡风格（`Modifier.shadow` elevation 2.4 + 12 层 0.88% 黑、只向右 / 上 / 下扩、外层 `clipToBounds` 裁左侧）；新增 `COVER_SHADOW_STEPS = 8` 与 `COVER_SHADOW_CSS_LAYERS`（5 层）。CSS 左右对称，因此左侧也画阴影（不再裁左侧），封面 Box 直接绘制阴影。
- 抽出共用 `drawCssShadowLayers`（曲目胶囊与封面共用）：每层按 spread 求阴影基体（`left=-spread`、`top=offsetY-spread`、`size=原尺寸+2×spread`、圆角 `max(0, radius+spread)`），再用 8 个同心圆角矩形从 blur 半径向基体递减叠加；第 1 层 `-13px` 扩展后主阴影收紧、集中在下沿，第 5 层 48px 模糊给出远距离柔光。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui31-2026-12-21.apk`（APK SHA-256 `c3ce7ef1b553b843715d4e7b3b200da2c847aa6787d929d6e5b888e5b715a614`）；真机 1989 专辑页截图复核封面四周柔和黑阴影；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑曲目胶囊阴影微调（第 1 层改为 -12px 扩展 + 16px 模糊）

用户微调 CSS：

```css
box-shadow:
  0 12px 16px -12px rgb(0 0 0 / 0.32),
  0 4px 6px  rgb(0 0 0 / 0.053),
  0 8px 12px rgb(0 0 0 / 0.053),
  0 16px 24px rgb(0 0 0 / 0.053),
  0 0 9px -17px rgb(0 0 0 / 0.035);
```

- `AlbumScreen.kt` / `AlbumMetrics`：`TrackShadowLayer` 增加 `spread`；5 层与 CSS 一一对应（第 5 层负扩展 -17 后藏在胶囊下面，实际不可见，保留只为对应）。
- 方案 B 的模糊展开改为从「按 spread 收缩 / 扩张后的阴影基体」向外扩 `blur`：基体 `left = -spread`、`top = offsetY - spread`、`size = 胶囊 + 2×spread`、圆角 `max(0, 16 + spread)`，再叠加 8 个同心圆角矩形。第 1 层 -12 扩展使主阴影更收紧、更集中在下沿，符合新 CSS。
- 验证：`:app:assembleRelease` + zipalign + apksigner → `_work/apk/fnmusictv-0.1.0-release-ui30-2026-12-21.apk`（APK SHA-256 `da4ec94ffa21548d95a2c7f9fd1534bb0a040395e7a8d4b9a4d00f521e1ca3ef`）；真机 1989 专辑页 I Know Places 聚焦截图复核；未入 `dist/`、未提交。

## [未发布] — 2026-12-21 上午 · 专辑详情曲目选中胶囊阴影改 5 层 CSS 风格

用户提供 shadow.design 的 CSS `box-shadow`，要求套到专辑详情页「选择歌曲」的选中胶囊（p2 截图），并确认：只改曲目胶囊、不动顶栏 `NavPill` 与专辑大封面；选**方案 B**（近似、优先电视性能）；第 5 层负扩展可去掉。

### CSS（项目 1dp = 1px，圆角 16 与网页预览一致，px 直接按 dp 用）

```css
box-shadow:
  0 12px 11px rgb(0 0 0 / 0.34),
  0 4px 6px rgb(0 0 0 / 0.053),
  0 8px 12px rgb(0 0 0 / 0.053),
  0 16px 24px rgb(0 0 0 / 0.053),
  0 0 9px -17px rgb(0 0 0 / 0.09);  /* 负扩展，去掉 */
```

### 改动

- `AlbumScreen.kt` / `AlbumMetrics`：删除原 `Modifier.shadow(elevation 6)` + 12 层 2.2% 黑柔光；改为 `TRACK_SHADOW_CSS_LAYERS`（4 层：offsetY / blur / alpha 同上）在 `drawBehind` 里逐层绘制。
- **方案 B 近似**：每层用 8 个同心圆角矩形从 blur 半径向胶囊本体递减叠加，单步 alpha = `1 − (1 − A)^(1/8)`，整层叠满后中心 alpha ≈ 该层 A，向外线性衰减到 blur 半径归零；每层按 offsetY 下移、左右 / 上下 / 圆角一并外扩，两侧与圆角都有阴影；不用真实模糊。
- 保持：只聚焦时出现（`focusProgress` 120ms 淡入淡出）、仅曲目选中胶囊、顶栏 / 专辑封面阴影不动、胶囊填充 `#E0E0E0` 与白色 / 黑色文字不变。
- 阴影为纯黑 + 固定 alpha，不引用专辑取色；不影响 `Ambience` / 封面主色取色逻辑。

### 验证

- `:app:testDebugUnitTest` 91 例不变（仅 UI 改动，全量重跑通过）；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui29-2026-12-21.apk`（APK SHA-256 `d76a060a63a048ad376be694948234f6b4da4d4254bcedb767b2e8cd1237d0fd`），已安装 + AOT 到电视；
- 真机（`192.168.1.50:5555`）1989 专辑页聚焦首曲：白胶囊四周（含左右两侧与四角圆角）出现柔和下偏阴影，与网页 CSS 风格一致；未聚焦行无阴影。

## [未发布] — 2026-12-21 上午 · 播放页歌词修复（制作信息行 / YRC 译文对齐 / 超长单音节换行）

用户反馈：播放歌曲的一瞬间，底部「待播放」的歌词渲染错误，约半秒后才恢复正常（附 Good Time 截图：0:00 时当前行是「作词 : Adam Young/Matthew Thiessen/Brian Lee」、底部下一行是「作曲 : Adam Young/Matthew Thiessen/Brian Lee」）。

### 根因

1. 在线歌词源（网易云 YRC / 酷狗 KRC / LRC）把「作词 / 作曲 / 编曲 / 制作人 …」这类版权制作信息当成普通歌词行返回，排在 0:00 附近。播放页把它们当歌词渲染：歌曲一开始就是当前行 + 底部「下一行」；这些行长得离谱，换行后叠到进度条 / 三个圆钮上。等真正要唱的第一句（Good Time 是 4.08s）开始前，看起来就是「底部待播放歌词渲染错误」，之后恢复正常。
2. 网易云对 YRC 返回的译文有两份：`tlyric` 按行级 LRC 时间轴对齐，`ytlrc` 按 YRC 逐字时间轴对齐。旧代码只取 `tlyric` 去配 YRC 行（±1.5s），实测 Good Time 的「（欢呼）」被配到「作曲」行、后续译文整体串位。
3. 在线 YRC 里整句只有一个时间标记的行（正是这两行制作信息）解析成「单音节」；重构前的换行算法遇到单个音节比整行还宽时仍整块塞进一行，文字从右侧被裁掉（真机录屏：YRC 到达后 1.7s 起「作词 / 作曲」单行显示到「Matth」被裁断）。

### 改动

- **新增 `data/LyricsSanitizer.kt`**：按「行首制作信息标签 + 冒号」识别并剔除版权制作信息行（作词 / 作曲 / 编曲 / 制作人 / 监制 / 出品 / 发行 / 录音 / 混音 / 母带 / 和声 / 乐器 / 企划 / 封面 / OP / SP / Lyricist / Composer / Producer … 及繁体写法）；`PlayerLyrics` 显示前调用 `filterLyricCredits`，挂在这些行上的译文随行丢弃。
- **`OnlineLyrics.kt`**：`LyricsPayload` 增加 `ytlrc`；YRC 分支优先用 `ytlrc` 译文，缺失才退回 `tlyric`；KRC / LRC 分支仍用 `tlyric`。
- **`LyricsLayoutCalculator.kt`**：`calculateGreedyWrappedLines` 先把宽度超过一整行的单音节按 `TextMeasurer` 的实际换行位置拆成多段（保留 wordId / 时间轴，拆行后关闭逐字弹跳动效缓存），后续按普通歌词换行，超长行不再被右侧裁断。
- 测试：新增 `LyricsSanitizerTest`（4 例）、`LyricWrapTest`（1 例，Robolectric 实测超长单音节拆成多行且每行不超宽）。

### 验证

- `:app:testDebugUnitTest` **91 例 = 89 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui28-2026-12-21.apk`（APK SHA-256 `f653d633d2816800f97d43b7de7e594d668ef30a59cb6ab037724a06553a10a3`，24,370,411 bytes），已安装 + AOT 到电视；
- 真机录屏复验 Good Time 起播：0:00 显示「Woah-oh-oh-oh」灰色待播 + 对齐的译文「（欢呼）」，下一行「It's always a good time / 一直都是美好时光」，不再出现「作词 / 作曲」制作信息行；4s 后当前行变白，无右侧裁断。

## [未发布] — 2026-12-21 上午 · 文档整理（当前口径统一为 ui27 / 86 例）

- **README**：新增当前工作区状态；版本行改为当前状态 + 指向 CHANGELOG；交付物表拆出「最新测试包 ui27（未入 dist）」，压缩历史包 / 截图描述；文档索引与已知问题中的旧包名（ui19 / ui25）统一到 ui27。
- **docs/README**：design-spec 升至 v14；压缩 QA 行；补最新测试包行；跨会话交接尾注压缩为最新 4 份 + 索引入口。
- **docs/design-spec**：升至 **v14**，补 44.8～44.10 的口径（专辑封面 / 胶囊阴影、动态波形、歌词 KRC 兜底），修正历史条目中的「仍然用苹方」残留。
- **docs/qa-device**：页头更新到 2026-12-21，概要改为「阶段一～四十三 + 44.1～44.10」，时间线补 44.10。
- **docs/roadmap / device-migration / EXPERIMENTS**：最新测试包与阶段口径同步到 ui27 / 86 例；实验台账补 E17（44.8～44.10）。
- **.dsh-handoff/README**：新窗口第一步从超长单行改为「最新 4 份 + 完整索引」。

## [未发布] — 2026-12-21 凌晨 · 修复 Taylor Swift 新专辑歌词（逐字 / 译文 / 辉光 / 错误高亮）

用户反馈：霉霉的《THE TORTURED POETS DEPARTMENT》与《The Life of a Showgirl: The Encore》播放时未播放歌词错误高亮、逐字歌词 / 译文 / 歌词辉光都消失。

### 根因

1. 网易云对 Taylor Swift 这两张新专辑只返回 `lrc` + `tlyric`、**没有 `yrc`**。旧 `OnlineLyrics.fetchInner` 只认 `yrc`，拿不到就返回 null → 退回服务端行级 LRC（无逐字、无译文、无辉光）。
2. 旧搜索词用完整标题 `Fortnight (feat. Post Malone) Taylor Swift`，网易云只返回卡拉 OK / 翻唱版，匹配失败；导致即使有 `tlyric` 也拿不到译文。
3. LRC 回落路径 `KaraokeLyricsView` 的 `inactiveAlpha = 1f`、`SyncedLineText` 主行直接画白色 → 非当前行也全白（错误高亮）。

### 改动

- `OnlineLyrics.kt`：
  - 网易云搜索按「完整标题 + 歌手 → 去 `(feat. …)` 标题 + 歌手 → 标题 → 去括号标题」依次尝试，命中原曲并拿到 `tlyric`；
  - 新增 **酷狗 KRC 兜底**（`song_search_v2` → `lyrics.kugou.com/search` → `download`，解密 KRC + 解压 + 解析 `<词开始,词时长,0>` 相对时间）提供逐字时间轴；
  - KRC 细断句按网易云行级 LRC 合并成整句（跨行补空格词），再用网易云 `tlyric` 对齐译文，使每句都有译文；
  - 酷狗也失败时用网易云 LRC + tlyric 兜底；仍失败才退回服务端 LRC。
- `KaraokeLyricsView.kt` / `SyncedLineText.kt`：`SyncedLineText` 新增 `isFocused`，非当前行主行 28% 白、译文始终 28%（修错误高亮）。
- 测试：`OnlineLyricsTest` 新增 `parsesKrcRelativeWordTiming` / `parsesNeteaseFallbackLrc`。

### 验证

- `:app:testDebugUnitTest` **86 例 = 84 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui27-2026-12-20.apk`（APK SHA-256 `427b1457536ba6aec806b45da874fc953a611e8fe313ecbc942915d225d67f71`，24,370,411 bytes），已安装并 AOT 到电视（`192.168.1.50:5555`）；
- 真机 `Fortnight (feat. Post Malone)` 日志 `lines=46 worded=true translated=true`；截图显示逐字填充、下一行 / 未唱尾部 28% 灰、中文译文行；`The Other Side of the Door` 同样 `lines=50 worded=true translated=true`；《The Life of a Showgirl: The Encore》首曲 `Cleveland!`：`lines=49 worded=true translated=true`，真机截图显示逐字填充、未唱 / 下一行 28% 灰、译文「她向来融不进女孩们的圈子…」；`The Fate of Ophelia` 也已用 KRC（79 行带词时间）+ 网易云 tlyric 验证可用。

## [未发布] — 2026-12-21 凌晨 · 专辑详情选中胶囊阴影 + 当前播放 3 条动态波形

用户要求：① 专辑详情页「选择专辑内歌曲」的白色胶囊阴影，也参考顶栏焦点气泡（`NavPill`）的实现方式和风格；② 专辑详情页正在播放歌曲名称左边的小图标也要动态矩形波形框风格，只是更小、高度与歌曲名称一致、竖条减少到三条。

### 改动

- **专辑曲目聚焦胶囊阴影**（`AlbumScreen.kt`）：删除原 42px 垂直渐变阴影（`TRACK_SHADOW_HEIGHT/INSET/EDGE_FADE/EDGE_STEPS/STOPS`、`albumTrackShadowBrush`、`drawTrackShadowStrip`），改为 `NavPill` 同款：`Modifier.shadow(elevation = 6dp, shape = 圆角 16, clip = false, 黑)` + 12 层向外扩张的 2.2% 黑柔光（上扩 0.2× / 下扩 1.4× / 左右各 1×，圆角半径 = 16 + 扩张量）；整层 `graphicsLayer { alpha = focusProgress }` 随焦点淡入淡出。
- **动态波形抽成共用组件** `ui/components/PlayingWaveform.kt`：播放页（4 条 / 宽 4 / 间隔 3 / 高 4..20，白）与专辑当前播放行（**3 条 / 宽 3 / 间隔 2 / 总宽 13 / 高 4..28**，`#9A9A9C`）共用；播放时随机上下伸缩、暂停停在最小高度；`delay(16)` 计时、绘制阶段读取状态。
- **专辑当前播放行**：序号位置由「圆点 + 3 根静态跳动条」改为 3 条动态波形（未聚焦时显示）；`AlbumScreen` 把 `vm.player.isPlaying` 以 lambda 传给当前行，仅该行读取。

### 验证

- `:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui25-2026-12-20.apk`（APK SHA-256 `bf906fa830703d7fcf918490366a7dae07d68598478ad66b2fff44fb786454a1`，24,370,411 bytes），已安装并 AOT 到电视（`192.168.1.50:5555`）；
- 真机：专辑当前行（未聚焦）播放中两帧逐条变化（第 1 条 17→21、第 2 条 26→20、第 3 条 7→25；x=912..914 / 917..919 / 922..924）；歌名字形 684..713，波形底 709 = 歌名基线、顶 684 = 字形顶；聚焦行胶囊阴影为 pill 同参数；未入 `dist/`、未提交。

## [未发布] — 2026-12-20 深夜 · 专辑详情封面圆角阴影 + 播放页动态波形框 + 歌名组下移 10px

用户先按播放页截图反馈：封面底角阴影是直角、没跟圆角；歌名前 `....` 其实是动态小提示（希望播放时随机上下伸缩、暂停保持截图里的 4 个小方块、不要拾音）；波形底对齐歌名底、歌名 + 歌手 + 波形框整体下移 10px；追加：阴影参考顶栏焦点气泡风格、左侧边缘不要阴影、整体削弱 60%。**随后用户更正：搞错了对象——播放页封面不要阴影，需要阴影的是专辑详情页的大封面**。

### 改动

- **封面阴影（更正后落在专辑详情页）**：播放页 `PlayerScreen` 删除封面阴影（恢复单纯 `offset + size + clip(圆角) + Cover`）；专辑详情页 `AlbumScreen` 大封面（735×735 / 圆角 10）新增 `Modifier.coverCardShadow(radius)` + `AlbumMetrics.COVER_SHADOW_*`，采用 `NavPill`（`NavBar.kt`）同款：`Modifier.shadow(elevation = 2.4dp, shape = 圆角 10, clip = false, 黑)` + 12 层向外扩张柔光（每层 0.88% 黑、2px/层；上扩 0.2× / 下扩 1.4× / 只向右扩，圆角半径 = 10 + 扩张量，四角跟随封面圆角）；相比 pill 原参数（elevation 6、每层 2.2%）**整体削弱 60%**；左侧边缘无阴影（层不外扩左 + 外层 `clipToBounds` 窗口左边界 = 封面左缘，裁掉 elevation 左侧投影）。历史：ui22 / ui23 曾误把同款阴影写在播放页，ui24 已移走。
- **动态波形框**（`PlayerScreen.kt` `EqualizerWave` / `PlayerStyle.kt` `TITLE_WAVE_*`）：4 根竖条（宽 4 / 间隔 3 / 总宽 25），高度 4..20 只向上长；播放时每条独立随机目标 180–360ms 平滑伸缩、错峰 45ms；暂停 / 未播放 160ms 收回并停在 4 个 4×4 小方块（截图状态）；不拾音；只在 25×20 Canvas 绘制阶段读动画值（不触发重组）；计时用 `delay(16)`（**不用 `withFrameNanos` / `Animatable`**，否则 Robolectric 单测会被零延迟帧回调灌满而卡死）。
- **位置**：`TITLE_TOP 755 → 765`（歌名 + 歌手 + 波形框随 Column 整体下移 10px）；波形框 Row 底对齐 + `TITLE_WAVE_BOTTOM_INSET = 7`，真机波形底 797 = 歌名字形底 797。
- 删除播放页 `TITLE_EQ_*` / `COVER_SHADOW_*` 旧常量，新增 `TITLE_WAVE_*`；专辑页新增 `COVER_SHADOW_*`。

### 验证

- `:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui24-2026-12-20.apk`（APK SHA-256 `05819097c265d1aeb3a0ed8717f83f6a47eab1f3e449ce076cb04e32ca7d0149`，24,370,411 bytes），已安装并 AOT 到电视（`192.168.1.50:5555`）；
- 真机：播放页封面边缘外灰阶差全 0（无阴影）；专辑详情封面左侧无阴影、右 / 上 / 下有淡圆角阴影；波形播放中逐条变化、暂停 0.8s 两帧停在 4px；未入 `dist/`、未提交。

## [未发布] — 2026-12-20 晚 · 所有文本统一使用 SF Pro，移除苹方

用户最终确认：「就是所有文本全部使用 SF-Pro.ttf」。

### 改动

- 全仓 `fontFamily = AppFontFamily` → `SfProFontFamily`；`AppRoot` 根级 `LocalTextStyle`、`PlayerLyrics`、`PlayerStyle.PlayerFontFamily`、`LoginScreen` BasicTextField、搜索 / 弹窗 `EditText` typeface、`NavBar` TextMeasurer、`AlbumScreen` 简介等全部改用 SF Pro；
- 删除 `AppFontFamily` 与 `res/font/pingfang_medium.ttf`；`App.onCreate` 只预解析 SF Pro（21.5MB）；
- **SF Pro 本身无 CJK 字形**：中文 / 日文 / 韩文由 Android 系统 fallback 字体渲染（不再内嵌苹方）；
- 保留既有字重与歌词规则：播放页纯拉丁 700、其他页 500；播放页歌手 500；英文歌词字号 ×1.05 + 字距 5%；中文歌词 1.6px 描边；取消 1.06 拉伸。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过 + 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui19-2026-12-20.apk`（APK SHA-256 `fe0b96ea…d760`，24,370,411 bytes）；
- **23:11 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 播放页歌手行改为 SF Pro 500

用户要求：播放页红框位置的歌手（artist）字重改成 500。

### 改动

- `ui/components/StretchedText.kt`：新增 `latinWeightOverride`（仅覆盖纯拉丁文本字重；null 时仍按页面 `LocalLatinFontWeight`）。
- `ui/screens/PlayerScreen.kt`：左列歌手行传 `FontWeight(500)`；标题 / 歌词 / 时间仍 700。
- `ui/player/PlayerQueueFlow.kt`：顶部歌手与标签歌手行同步传 `FontWeight(500)`，与主播放页一致。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui17-2026-12-20.apk`（APK SHA-256 `fff4f794…285d`，31,444,259 bytes）；
- **23:02 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 播放页英文歌词字号 / 字距放大 5%

用户要求：播放页歌词的英文单词需要调整——英文字号再大 5%，每个单词之间字母的间距也大 5%。

### 改动

- `ui/player/PlayerLyrics.kt`：新增 `LATIN_LYRIC_FONT_SCALE = 1.05f`、`LATIN_LYRIC_LETTER_SPACING_FACTOR = 0.05f`，传给 `KaraokeLyricsView`。
- `KaraokeLyricsView.kt`：新增 `asLatinLyricStyle`，纯拉丁行 fontSize ×1.05（74→77.7sp）、`letterSpacing = 缩放后字号 ×0.05`（约 3.885sp）；中文 / 混排行保持原样；预测量与绘制使用同一 style。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui16-2026-12-20.apk`（APK SHA-256 `cbbf590b…389e`，31,444,259 bytes）；
- **22:55 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（前台仍为 `app.orchard.tv/.MainActivity`）**；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 全局字体改用 SF Pro（中文保留苹方；播放页 700 / 其他页 500）

用户决定：全局字体换成 `SF-Pro.ttf`；播放页（纯拉丁）用 700 Bold，其他页面用 500。

### 改动

- 新增 `res/font/sf_pro.ttf`（用户提供 21.5MB 可变字体；`wght` 1–1000、默认 400）。
- `ui/theme/AppFont.kt`：新增 `SfProFontFamily`（400/500/600/700 变量字重实例）与 `LocalLatinFontWeight`（默认 500）；`fontFamilyForText` 按是否含 CJK 选字体。
- `ui/components/StretchedText.kt`：改为「全 App 文本入口」——纯拉丁路由到 SF Pro 并取 `LocalLatinFontWeight`，含 CJK 用苹方；**停用旧 1.06× 水平拉伸**（`LATIN_STRETCH` 标记 deprecated）。
- `ui/screens/PlayerScreen.kt`：根部 `CompositionLocalProvider(LocalLatinFontWeight provides FontWeight.Bold)`，播放页纯拉丁统一 700。
- 歌词：`KaraokeLyricsView` 按行判纯拉丁 → SF Pro 700（测量 + 绘制同 style）；`KaraokeLineText` / `SyncedLineText` 新增 `fakeBold`：纯拉丁不叠 1.6px 描边，中文行保留描边。`AlbumScreen` 的 `AnnotatedString` 简介纯英文也用 SF Pro 500。
- `App.kt`：后台预解析 PingFang 11MB + SF Pro 21.5MB；中文仍走内嵌苹方（SF Pro 无 CJK 字形）。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui15-2026-12-20.apk`（APK SHA-256 `40239b31…d4f2`，31,444,259 bytes，含歌词切行 / 圆钮 / 新图标 / 全局 SF Pro）；
- **22:47 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（前台为 `app.orchard.tv/.MainActivity`）**；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 专辑页三枚圆钮改用新图标素材

用户提供 `am素材/图标素材/` 下三个新 PNG（随机播放 / 对号 / 省略号），要求替换专辑详情页播放按钮右侧红框内三枚图标。

### 改动

- 新增 `res/drawable-nodpi/album_shuffle.png` / `album_check.png` / `album_more.png`：由 352×352 源图预缩放为 30×30（与项目其它位图图标同一做法，density=1 下 1:1 绘制、避免整图解码）。
- `ui/screens/AlbumScreen.kt`：新增 `AlbumActionIcon(res, tint)`（`Image + ColorFilter.tint`，常态化白 / 聚焦黑），替换 `FnIcons.Shuffle / Check / More` 三处调用；`FnIcons` 原矢量图标保留给其它页面。
- 文档：`design-spec` §7 / `README` / `qa-device` 44.3（XB-16） / 本文件。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui12-2026-12-20.apk`（APK SHA-256 `9f0385e8…2976`，20,565,227 bytes，含歌词切行滚动 + 圆钮放大 + 新图标）；
- **21:47 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（前台为 `app.orchard.tv/.MainActivity`）**；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 专辑页右侧三枚圆钮放大到 Ø70（与播放胶囊等高）

用户反馈（电视自带截图）：专辑页「播放」胶囊 210×70 右边的随机 / ✓ / 「…」三枚 Ø51 圆钮偏小，直径应与播放胶囊高度一致。

### 改动

- `ui/screens/AlbumScreen.kt`：`ACTIONS_CIRCLE_SIZE` 51 → **70**（= 播放胶囊高），`ACTIONS_CIRCLE_ICON` 22 → **30**；按钮间距 54 与「…」右缘 1850 不变。
- 文档：`design-spec` §7 / `README` / `qa-device` 44.2 / `EXPERIMENTS` E14 / 本文件。

### 验证

- `:app:testDebugUnitTest` 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner；
- 新包 `_work/apk/fnmusictv-0.1.0-release-ui11-2026-12-20.apk`（APK SHA-256 `155138f1…3a48`，20,544,579 bytes，含歌词切行滚动修复 + 圆钮放大）；
- **21:10 经 ADB 静默安装并 AOT 到电视（`192.168.1.50:5555`），未启动 App、未切换前台（仍为 `ExternalSourceActivity`）**；设备内 APK SHA-256 与本地一致；待用户目视复验；`dist/` 未替换、未提交 git。

## [未发布] — 2026-12-20 晚 · 播放页歌词切行滚动修复（下一行不提前显示 / 不重叠 / 卷轴式上滚）

用户反馈：播放界面歌词第一条播完后正在上飞时，下一条直接显示出来，有零点几秒重叠，视觉上不是卷轴式往上走。

### 改动

- `KaraokeLyricsView.kt`：滚动锚点由「当前行 / 否则下一行」改为「当前正在唱的行」——在线 YRC 的行末常比下一行 `start` 早几百毫秒，空档保持上一行，等下一行真正 `start` 才滚（长间奏 >5s 仍滚到下一行显示呼吸点）；切行滚动由「瞬间 `scrollBy` + 每行独立 `springPlacement`（刚度随距离变化）」改为整列 `animateScrollBy` 320ms `tween(FastOutSlowIn)`；首次定位（进播放页 / 拖动后重建）仍瞬时到位；
- `PlayerLyrics.kt`：`hidePlayedLines=false`——已唱行不再在切行瞬间被移除，而是随列表上滑出视口、由顶部淡出收边；否则旧行会直接消失而不是卷轴式上滚；
- `LyricScrollTest.kt`（新）：Robolectric + Compose test clock 回归用例，覆盖 YRC 行末空档不提前滚、切行后 320ms 滚动中途/结束锚点。

### 验证

- `:app:testDebugUnitTest` **84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**；
- `:app:assembleRelease` + zipalign + apksigner 生成 `_work/apk/fnmusictv-0.1.0-release-lyric-scroll-2026-12-20.apk`（APK SHA-256 `bcb60c29…22cdd`，20,544,579 bytes）；
- 电视 `192.168.1.50:5555` 未开机（adb 连接拒绝），**待真机复验**；`dist/` 正式包与 `dist/docs/` 未刷新、改动未提交 git。

## [未发布] — 2026-12-20 · 1:1 复刻 Xbox 版 Apple Music：播放页 / 专辑详情页 / 打开专辑过渡页 + 全 App 苹方 + 英文拉伸 6% + 歌词加粗 / 封面阴影（性能探索暂停）

用户请求：用户决定按「**1:1 复刻 Xbox 版 Apple Music**」推进——播放页、专辑详情页、打开专辑的过渡页全面对齐 Xbox 截图；同时把全 App 字体统一为内嵌苹方、英文水平拉伸 6%、歌词主行加粗、播放页封面加阴影。本轮另做了性能探索（封面预解码 + 资料库换排过渡），目标（janky ≤10%）未达成，已暂停，改动保留在代码里。

### 范围

- 播放页对齐 Xbox（UI-1）：背景由「横向渐变 + 底部压暗」改为封面取色的**纯色**；封面 583 → 540；歌名下加静态均衡器小图标；歌名 44 → 30sp；歌词 88 → 74sp / 行距 103 → 92、译文 18 → 30sp / 行高 60；已唱 / 未唱 / 下一行 / 译文颜色统一；取消「按距离变暗」与非焦点行 0.98 缩放；LRC 回落同版式；
- 专辑详情页对齐 Xbox（UI-2 / UI-4 / UI-5 / UI-6）：从 `verticalScroll` 重写为**单一 `LazyColumn` + 叠放的封面 Box**；动态表头（无介绍 423 / 有介绍 532）；**两段式滚动**（前 3 首不动 / 第 4 首起逐行 109 / 阈值后封面与列表逐像素同步上移）；聚焦行保持白胶囊黑字 + ▶ 替换序号，胶囊下加 42px 阴影；底部恢复「更多{歌手}的作品」；背景改封面取色混暖褐；
- 打开专辑的过渡页（UI-3 / UI-9）：全屏**实心取色底** + 居中专辑名 72sp 粗体白，约 0.7s 淡出时间轴，5s 兜底；仅从列表 `openAlbum` 触发；
- 全 App 统一内嵌苹方（UI-7）：根级 `LocalTextStyle` + `TextStyle` 机械改写 + `AndroidView` 两个输入入口 + 启动后台预解析字体；
- 英文水平拉伸 6%（UI-8）：纯拉丁文本 `StretchedText` / `StretchLatinLayout`（1.06，不建图层），含中文不拉伸；歌词主行 / 译文行各自判定；
- 歌词主行加粗 + 播放页封面阴影（UI-9）：`LYRIC_STROKE_PX = 1.6f` 同色描边模拟 Bold；未唱行整层 28% 透明度；封面底 28px / 右 18px 淡阴影；
- 性能探索（暂停，改动保留）：`CoverLoader.prefetch` + 资料库四节下一排预取、资料库换排 300ms 过渡、专辑页 180ms 过渡；
- 用户确认的取舍：聚焦行保持白胶囊黑字；流派显示「专辑 · 年份」占位（无流派数据）；「其他版本」「音乐视频」不做；底部用「更多{歌手}的作品」；搜索结果 / 首页点播返回回顶为可接受行为；歌词主行加粗、封面阴影要克制。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/screens/PlayerScreen.kt` `ui/player/PlayerStyle.kt` `PlayerBackdrop.kt` `Ambience.kt` `PlayerLyrics.kt` `PlayerQueueFlow.kt` | **播放页（UI-1 / UI-9）**：新增 `Ambience.playerToneFromPixels`（只统计有彩度像素，HSV 色相保留、S 0.18–0.36、V 固定 0.439；1989 封面实测输出 `#706255`（Xbox `#706156`）；换曲 650ms 线性过渡；取不到退回 `#4C443F`），背景去掉横向渐变与底部压暗；封面 540×540 @ (80,212)（圆角沿用 16），封面流 `FLOW_TOP` 随 540 重算（177.12）；歌名下加静态均衡器小图标（4 个 4×4 方块，宽 25、底边贴歌名基线）；歌名 30sp（行高 36）、歌手 30sp 不变且颜色 = 底色 + 113；歌词主行 74sp / 行距 92（`LineHeightStyle(Trim.None)`），当前行字形顶 436、文字左缘 815.2 / 右界 1648；译文 30sp / 行高 60；行块上下内边距 42；已唱 `#F4F2EC`，未唱 / 下一行 / 译文统一 28% 白（底色 + 39）；取消按距离变暗与非焦点行 0.98 缩放；`SyncedLineText` LRC 回落同版式；`LYRIC_STROKE_PX = 1.6f` 同色描边 + 填充模拟 Bold（**修复**：`drawText` 复用缓存 TextPaint，填充未显式 `drawStyle = Fill` 会继承 STROKE → 未开始唱的行变空心；填充调用已显式指定）；未唱行改为整层 `UnsungLayerPaint` 28% 透明度（层内描边 + 填充不透明）；封面阴影底边 28px（峰值 0.16 黑）、右侧 18px（峰值 0.10），两端 / 上下 6px 内收 + 10px 淡出，常量 `COVER_SHADOW_*` |
| vendored `lyrics/ui/composable/lyrics/KaraokeLineText.kt` `KaraokeLyricsView.kt` `LyricsLineItem.kt` `SyncedLineText.kt` | 逐字路径与 LRC 回落路径接上 1.6px 描边 + 填充（`drawStyle = Fill` 修复）、28% 未唱层、74 / 92 与译文 30 / 60、统一 0.28 白、去掉非焦点 0.98 缩放与按距离变暗；`KaraokeLyricsView` 的 `inactiveAlpha = 1f`（靠 28% 颜色 / 未唱层而不是整行透明度）；主行 / 译文行各自做纯拉丁判定并套 `StretchLatinLayout` / `StretchedText` |
| `ui/screens/AlbumScreen.kt` | **专辑页重写（UI-2 / UI-4 / UI-5 / UI-6）**：`verticalScroll` → 单一 `LazyColumn`（表头 / 曲目 / 信息 / 更多 / 收尾留白）+ 叠放封面 Box；封面 735×735 @ (80,80)、圆角 10；表头 103 起：标题 60 Bold / 70、歌手 36、流派·年份 30（占位「专辑 · 年份」）、简介 33 / 47.5（最多 2 行 + 更多，`vm.introOf` 异步到达，没有不留空位）、按钮行 70（播放胶囊 210×70 @ x=897 + 随机 / ✓ Ø51 + 「…」Ø51 右缘 1850）；表头高动态 423（无介绍）/ 532（有介绍）；聚焦锚点 = 表头 + 2×109（750 / 641）；曲目行 109、序号槽 865..925 右对齐（30sp）、歌名 34 @ 950、时长 30 右缘 1850；聚焦白胶囊 862..1872×92（`#E0E0E0`，黑字 / ▶ 替换序号，用户明确保持）、胶囊下 42px 阴影（底边 0.40 → 42px 归零、左右内收 4、两端 10px 淡出）；两段式滚动：① 前 3 首被夹回 0 整页不动；② 第 4 首起每 ↓ 一行上移 109、封面钉 y=80（曲目行单独滚动在阈值 `infoBottom − 1080` 处截止，+1px 探出）；③ 进入「更多」卡片后封面偏移 = 滚动量 − 阈值、与列表同步上移；终态封面底边 204 / 信息块顶 329（文字 329–409）/ 标题块顶 469 / 卡片顶 560（底部留白 32、卡片锚点 390）；`AlbumFocusScrollSpec` 180ms；背景 = `ArtworkTone.themeColor` 混 55% `#6B5646` → S 0.16–0.30 / V 0.28–0.36 + 10% 纵向压暗（兜底 `#574A3E`）；恢复「更多{歌手}的作品」（标题 31 @ x=80、320 封面 + 名称 30 + 年份 28、打乱一次）；`PlayerReturn` 改记 `firstVisibleItemIndex/ScrollOffset`，还原窗口 `scrollEnabled=false` 防初始焦点拉回顶部；删除「其他版本」版本名匹配与 `vm.loadLibrary()` 调用 |
| `ui/screens/AlbumSplash.kt`（新）`ui/AppViewModel.kt` `ui/AppRoot.kt` | **打开专辑过渡页（UI-3 / UI-9）**：新增 `AlbumSplash` 状态 + `dismissAlbumSplash` + `albumSummary`；从列表 `openAlbum` 时置位，用 96px 小图取主色铺满实心底（取不到退回 `Palette.Bg`）、居中专辑名 72sp Bold 白（带淡投影，最多 2 行）；时间轴：0–0.5s 完整显示（标题 120ms 淡入）→ 0.5s 标题淡出 150ms → 0.575s（标题淡到一半）背景淡出 125ms → 0.7s 移除；详情未就绪保持，5s 兜底；返回 / 进播放页立即清除；不消费按键、无可聚焦节点；`back()` / `PlayerReturn` 不触发；`AppRoot` 在 toast 之下、页面 / 播放页 / 弹窗之上组合 |
| `ui/theme/AppFont.kt`（新）`ui/AppRoot.kt` `ui/App.kt` `ui/screens/SearchScreen.kt` `ui/Dialogs.kt` + 19 个含 `TextStyle` 的文件 | **全 App 苹方（UI-7）**：`AppFontFamily = FontFamily(Font(R.font.pingfang_medium, FontWeight.Medium))`，`PlayerFontFamily` 改为别名；`AppRoot` 根包 `CompositionLocalProvider(LocalTextStyle provides …copy(fontFamily = AppFontFamily))` 覆盖全部根页面；`TextStyle(` 机械改写 92 处（18 文件）+ 补跑 `AlbumScreen` 10 处（共 102 处、19 文件；收尾工作区 104 处 `fontFamily = AppFontFamily`），跳过已有 `fontFamily` 的 7 处；`SearchScreen` 搜索框与 `Dialogs` 对话框输入两个 `AndroidView` 的 `EditText` 设 `typeface`；`App.onCreate` 后台线程 `resources.getFont(R.font.pingfang_medium)` 预解析（避免首屏主线程解析 11MB 字体）；只内嵌 Medium：Normal 落 Medium，Bold 由系统合成 |
| `ui/components/StretchedText.kt`（新）+ 24 个含 `Text(` 的文件 + 歌词组件 | **英文拉伸 6%（UI-8）**：`LATIN_STRETCH = 1.06f`（叠图实测 Xbox SF Pro 223px vs PingFang 210px）；`isPureLatin`（按 code point 判 CJK）、`StretchedText`（与 `Text(String)` 同参）、`StretchLatinLayout`；纯拉丁时测量宽度按 1/1.06 收窄、布局宽 = 实测×1.06、绘制阶段 `drawWithContent + withTransform(scale)`（不建图层；先经 `placeWithLayer` 图层方案实测滚动变差后改为无图层），按 `textAlign` 选左 / 中 / 右锚点并补 `placeX`；`Text(` → `StretchedText(` 机械改写 121 处（24 文件，含 1 处全限定名），跳过 `AlbumScreen` 简介 `AnnotatedString` 1 处；歌词行级另加 5 处（`KaraokeLineText` 整块 Canvas 包 `StretchLatinLayout`、`SyncedLineText` 主行 / 译文行各自判定）；含中文的行不拉伸 |
| `data/CoverLoader.kt` `ui/screens/LibraryScreen.kt` `ui/screens/AlbumScreen.kt` | **性能探索（暂停）**：`CoverLoader.prefetch` + 资料库四节（艺人 / 专辑 / 歌曲 / 最近添加 / 播放列表）下一排预取 `prefetchCoverRows`（焦点回调触发，IO 后台解码，Key = (url, targetPx)）；`LibraryFocusScrollSpec.scrollAnimationSpec = tween(300)`（换排滚动加回过渡）；`AlbumFocusScrollSpec` / `MoreRowBringIntoViewSpec` 用 `tween(180)`；顶栏 / 资料库的 `graphicsLayer` 参数式经核实原本已是 lambda 式（无改动） |
| 文档 | `design-spec` 升 **v13**（§1 / §2 / §7 / §8 / §11.4 / §12 / §13）；`qa-device` 阶段四十三（XB-01～XB-13，并把未解决 / 结论顺延为 §45 / §46）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E14 / E15）；`device-migration` / `player-echo-parity` / `player-round-summary` 过时处各补一句；本文件。**`dist/` 正式包与 `dist/docs` 快照未更新**（本轮未发版；`fnmusictv-src.zip` 仍 121 个文件、真机截图仍 144 张） |

### 验证

- 真机（小米电视 `192.168.1.50:5555`，release + AOT；本轮最终包 `_work/apk/fnmusictv-0.1.0-release-ui10-2026-12-20.apk`，APK SHA-256 `d2f0bf2c…e2717d`，20,560,963 bytes；**未替换 `dist/` 正式包**，`dist/` 仍是 12-19 的 `87289fa0…a059e1`；**未提交 git**）：
  - 专辑页：阶段①②③逐项截图核对——封面钉住 / 右列 109 步进 / 「更多」冒头后封面与列表同步上移 / 终态（封面底边 ≈204、标题块顶 ≈469、卡片顶 ≈560）；对齐 / 间距 / 胶囊阴影 / 动态表头（有 / 无简介）；底部「更多{歌手}的作品」；两段式滚动与阈值由 `headerHeight`（423 / 532）推导，锚点 750 / 641；
  - 播放页：背景取色 `#706255`、封面 540 @ 212、歌词字号 / 行距 / 译文 30px、均衡器 4 方块、歌词加粗、封面阴影；未唱行实心灰 + 逐字填充；LRC 回落同版式；
  - 过渡页：实心取色底 + 居中专辑名 + 0.7s 淡出（代码 + 真机观察）；5s 兜底、返回 / 进播放立即清除；
  - 字体：全 App 苹方（含搜索框 / 输入框）；英文 1.06 拉伸；中文不拉伸；歌词主行加粗（描边 + 填充）、未唱行不再空心；
  - `:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败**（每次构建均复跑）；`:app:assembleRelease` + zipalign + apksigner + 真机安装 + AOT；
  - 过程截图：`_work/tv-shots/`（`U0-splash`、`U1`~`U9`、`W1`~`W3`、`X1`~`X2`、`Y1`~`Y2`、`Z1`、`P1`~`P6`、`Q1`~`Q2`）；未新增 `dist/screenshots/device/` 证据（共 144 张不变）。
- 性能探索（10↓ + 10↑、180ms、release + AOT）：基线 专辑 25.6% / 19 / 30ms、歌曲 19.6% / 15 / 20、艺人 24.9% / 18 / 26、最近添加 18.8% / 17 / 23、播放列表 20.5% / 17 / 25；歌词播放 10s 44 帧、单次重绘 p50 48ms、janky 34%；电视每帧固定开销约 15ms（vsync 唤醒 + 合成上屏），App 自身每帧仅 5–6ms；顶栏胶囊对照（UI 1.6ms/帧）janky 32.9% 但 legacy 0% → **janky ≤10% 物理不可达**；预解码对帧数据无影响；专辑页 180ms 动画 legacy janky 5.07%（单次测量，后续复测 16.8%，波动待定）；A/B 系统字体反而更差（legacy 27–32%）→ 苹方不是退化原因；拉伸改无图层后数字不变。

### 说明 / 遗留

- 用户确认的取舍：聚焦行保持**白胶囊黑字 + ▶ 替换序号**；流派显示「**专辑 · 年份**」占位（数据层无流派字段）；**「其他版本」「音乐视频」不做**；底部用「**更多{歌手}的作品**」；搜索结果 / 首页点播返回回顶为可接受行为；歌词主行加粗、封面阴影要克制。
- 专辑表头高度为动态值：**423（无介绍）/ 532（有介绍）**；锚点 = 表头 + 2×109 = **750 / 641**；简介异步到达时 `scrollPx` 与阈值同步 +109，封面不跳。
- 遗留：流派数据缺失（占位「专辑 · 年份」）；`bio`（`AnnotatedString`）未做 1.06 拉伸；`StretchedText` 的 RTL / `IntrinsicSize` 边界未处理；歌词 `SyncedLineText` 走双层文本（描边层 + 填充层）；同歌手没有其他专辑时「更多」区块整段不渲染；性能探索暂停（见下）与「音乐视频」不做；`dist/` 正式包、`dist/docs/` 快照未刷新。
- 性能：待续；建议后续按「**legacy janky + 无重帧**」验收，并继续查阶段③改造与帧节奏的关系；改动（预解码、300ms / 180ms 过渡）仍在工作区未提交。

## [未发布] — 2026-12-19 · 焦点修复四则：排序菜单 ←/→ 逃逸 / 搜索页 ↑ 落点 / 菜单关闭还原 / 播放返回还原

用户请求：以 PM 模式指派子智能体力工处理路线图遗留的焦点问题；用户随后真机复验并判定——「卡片菜单关闭回首卡」「播放返回回顶」为 bug；「歌曲页前 3 次 ↓ 不滚动、专辑末行 ≈610、搜索页多节 ↑ 几何落点、IME 吞方向键、搜索结果 / 首页点播返回回顶」为可接受行为（非缺陷）。

### 范围

- 资料库专辑 / 艺人 / 歌曲三页排序菜单打开时 ←/→ 不再逃出菜单；
- 搜索页输入框 ↑ 回顶栏「搜索」项（原几何搜索落「主页」）；顺带把 `LocalPageFocus` 挂到输入框（修掉顶栏「搜索」↓ 的死键与 logcat 告警）、首行结果卡 ↑ 回输入框；
- 资料库专辑页卡片菜单关闭（返回 / 点空白 / toast）后焦点回到打开菜单的那张卡、不回顶；菜单「前往艺人页面」再返回同样还原；
- 专辑 / 歌单 / 歌手详情页与资料库「歌曲」页点播后返回，还原滚动位置并聚焦点播行（新增 `PlayerReturn` 快照）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/screens/LibraryScreen.kt` | `SortMenuRow` 加 `left / right = FocusRequester.Cancel`；三条菜单关闭路径改为 `libraryFocusKey = menu.album.guid`（不再 `enterTick++` 回顶），还原 effect 无快照分支改为「目标不在视口才滚」；`onMenu` 时记滚动快照、清旧 key；`SongCatalog` 接入 `PlayerReturn`（按 guid 建 requester、用快照初始化 `LazyListState`、消费即清） |
| `ui/screens/SearchScreen.kt` | `setOnKeyListener` 截 `DPAD_UP` 转发到 `LocalNavUpFocus`；输入框挂 `LocalPageFocus`；首个非空节 `ResultRow` 加 `upFocus = 输入框` |
| `ui/AppViewModel.kt` | 新增 `PlayerReturn(overlay, index, offset, focusKey)` + `playerReturn`；`play()` 丢弃 overlay 不匹配的快照；`selectNav / open / jumpToTopNav / closeOverlay / finishLogin / logout` 清快照 |
| `ui/screens/AlbumScreen.kt` `PlaylistScreen.kt` `ArtistScreen.kt` | 点播前记快照；返回首次组合用快照初始化滚动容器、聚焦点播行（80ms 后重试 ≤6 次）、消费即清；歌手页 `RankGrid` 按 `key(track.guid)` + 每首歌独立 requester |
| `ui/PageWithNav.kt` | `skipNavFocusOnEnter` 增加「本页有待消费的播放返回快照」判断（NavTarget → Overlay 映射与 AppRoot 一致） |
| 文档 | `roadmap`：本轮修复项与用户判定同步；本文件 |

### 验证

- `:app:testDebugUnitTest` 83 例 = 81 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；`:app:assembleRelease` + zipalign + apksigner（测试 keystore）+ 真机安装 + AOT。
- 真机（小米电视 192.168.1.50:5555，release + AOT；本轮最终包 SHA-256 `bd484f94…`、20511811 bytes，**未替换 `dist/` 正式包**）：
  - 排序菜单：专辑页菜单打开后按 ←/→/←，三次截图 sha256 与打开时一致（`fe83b08d…`）；↑/↓ 环形导航与返回回排序钮不变；
  - 搜索页：输入框 ↑ → 顶栏「搜索」白胶囊（`8225b68d…`），↓ 回输入框与进入时逐像素一致；logcat 无 `FocusRequester is not initialized`；
  - 设置页（回归）：账户行 ↑ → 顶栏「设置」白胶囊（经核实 11-27 已修复，roadmap 原记录过期）；
  - 菜单关闭：专辑页第 2 排卡片 MENU → 返回，关闭后截图与打开前 sha256 一致（`6eedbef7…`）；
  - 播放返回：专辑页下滚至第 6 首点播 → 返回 ×2，滚动位置与聚焦行与点播前一致；歌单页、资料库「歌曲」页返回后截图与点播前 sha256 一致（`dc9a8796…` / `8b8429fb…`）；专辑详情返回资料库仍还原卡片焦点。
- 证据截图：工作区 `_work/tv-shots/`（`53-menu-open` / `82-after-close` / `25-search-up` / `94-after-back2` / `B2-songs-return` 等）。

### 说明 / 遗留

- 用户确认非缺陷（不改）：歌曲页前 3 次 ↓ 不滚动、专辑末行 ≈610、搜索页多节 ↑ 几何落点 / IME 吞方向键、搜索结果 / 首页点播返回回顶。
- 歌手页的播放返回还原仅代码审查、未单独上机（专辑 / 歌单 / 歌曲页同一机制已真机验证）。
- 观察备查：冷启动后头几秒按键无响应、adb 注入 600ms 间隔有丢键（1.2s 稳定）；本轮改动不涉及全局按键时序，倾向为设备 / adb 特性，待实体遥控器确认。

## [未发布] — 2026-12-19 · 资料库「最近添加」「播放列表」页滚动模型 + 顶部渐隐

用户请求：上一轮「专辑 / 歌曲」效果确认无误后，「给最近添加和播放列表也加上这个效果」，并补充「播放列表就不用测试了，就一个列表」。本轮把资料库剩余两节接入同一套滚动模型，五节全部统一。

### 范围

- 资料库 → 最近添加（`LibrarySection.Recent`）、播放列表（`LibrarySection.Playlists`）接入与艺人 / 专辑 / 歌曲相同的滚动模型 + 顶部渐隐；
- 最近添加去掉旧版无表头布局（首排 159、1.06× 整卡、无渐隐）：表头「最近添加」+ 计数进滚动容器、首排 313、行距 = 卡高 + 40、焦点 606、封面 1.15×（只放大封面、文字不缩放并下移 24px）、顶部 132..168 渐隐；无排序钮；
- 播放列表加表头「播放列表」+ 计数、首排 313、封面 1.15× 聚焦、焦点 606、顶部渐隐；无排序钮；
- 用户明确：播放列表当前只有 1 个歌单，**不需要专门测试多行滚动**；本轮只验顶态（表头 / 首卡聚焦 / ↑ 回顶栏）；
- 顺带修复：**卡片上下文菜单关闭后焦点悬空**——深滚后首卡不在组合树，原先 `requestFocus(firstCardFocus)` 静默失败；改为关菜单走 `forceEnter=true; enterTick++`（先回顶再聚焦首卡），覆盖返回键 / 点空白 / toast 三条关闭路径。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/screens/LibraryScreen.kt` `AlbumCatalog` | 不再区分「有 / 无排序表头」两套布局：表头恒为网格第 0 项（`key = if (sortable) "album-header" else "recent-header"`），标题 `if (sortable) "专辑" else "最近添加"`、计数 `${albums.size} 张专辑`，排序钮 / 菜单仅 `sortable` 时渲染；视口 `padding(start 40, end 50, top 132)`、`contentPadding(start 29, end 28, top 75, bottom 30)`、表头下留白 38、卡片项下留白 40、`LibraryFocusScrollSpec`、`focusScale=1.15f, coverOnlyFocus=true`、`LibraryTopFade`、`gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., ALBUM_ROW0_TOP)` 对两页一致；首行 ↑：专辑页 → 排序钮、最近添加 → 顶栏；卡片失焦清 `focusedAlbum`（MENU 锚点）保留 |
| `ui/screens/LibraryScreen.kt` `PlaylistCatalog` | 重写为 `LazyVerticalGrid`：第 0 项表头 `key="playlist-header"`（「播放列表」+ `${playlists.size} 个播放列表`，无排序钮）；视口 `padding(start 40, end 50, top 132)`、`contentPadding(start 29, end 28, top 75, bottom 30)`、表头下留白 38、卡片项下留白 40；卡片封面 `graphicsLayer` 1.15×、标题不缩放并随封面下移 24px（`offset` 按 `(scale-1)*160`）、焦点节点 bounds 仍 320×卡片高；焦点行 606；顶部渐隐；详情返回 `gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., PLAYLIST_ROW0_TOP=313)`；`enterTick` 沿用；首行 ↑ → 顶栏、首列 ← → 左栏 |
| `ui/screens/LibraryScreen.kt` 常量 / 页面根节点 | 新增 `PLAYLIST_ROW0_TOP = 313`；上下文菜单关闭（返回键 / 空白点击 / toast 动作）改为 `forceEnter = true; enterTick++` → 回顶并聚焦首卡，替代会静默失败的 `firstCardFocus.requestFocus()`（修复深滚时关闭菜单后焦点悬空） |
| 文档 | `design-spec` 升 **v12**（§5 / §5.1 / §12 / §13）；`qa-device` 阶段四十二（RE-01～RE-08 / PL-01～PL-04 + 回归 + 构建/单测，同时把未解决 / 结论顺延为 §44 / §45）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E13，并注明 E12 遗留已解决）；本文件；交接 `handoff-session-recent-playlists-scroll-2026-12-19.md`（由 lead 维护）；证据截图 4 张已入 `dist/screenshots/device/`（共 144 张）；`fnmusictv-src.zip` 仍 121 个文件；`dist/docs/` 快照由收尾刷新 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT；最终包 APK SHA-256 `87289fa0…a059e1`，20,495,427 bytes）：
  - 最近添加：标题「最近添加」440..556 / 211..239、计数「403 张专辑」439..531 / 248..268、无排序钮；聚焦首卡封面 **289..656**（368 = 1.15×320，x=415..782）、未聚焦首排 313..632；第二排封面顶 **761**（行距 448）；向下一行滚 155px、焦点封面 582..949（行顶 606）、上一排 158..477（顶 10px 落在渐隐带）；↑ 回首排（289..656、标题 211）→ 再 ↑ 顶栏「资料库」白胶囊（860..989 × 44..111）；深滚 7 次后焦点 582..949、上一排 134..447，← 回左栏再 → 回顶聚焦首卡；第 2 排详情返回前后截图 **sha256 一致**（`96a40e0f…`）；卡片 MENU 打开上下文菜单、返回关闭后回到顶部并聚焦首卡（标题 440..556、289..656）；
  - 播放列表：标题「播放列表」440..557 / 211..239、计数「1 个播放列表」440..563 / 248..268、聚焦首卡封面 **289..656**（1.15×、x=415..782）、无排序钮；↑ 直接到顶栏「资料库」白胶囊（860..989 × 44..111）；曲库只有 1 个歌单 → 无纵向滚动 / 详情返回可测（用户确认不用测；与最近添加 / 专辑共用同一套代码与几何）；
  - 回归：专辑页标题 440..497 / 211..239、计数 438..543 / 248..268、排序钮 1773..1838 / 209..274、聚焦首卡 289..656、第二排 783、向下一行 582..949、↑×2 排序钮聚焦（底 `#6A6A6C`）——与上一轮一致；艺人页几何与聚焦正常；歌曲页未改；
  - `gfxinfo`（10↓ + 10↑，180ms）：改前（旧包）**132 帧 / 28.79% janky / p50 23 / p90 34 / p95 42 → 改后 126 帧 / 21.43% / 18 / 27 / 30**（更好）；
  - `:app:assembleRelease` + zipalign + apksigner + 真机安装 + `cmd package compile -m speed -f`（AOT）；`:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（NetworkSmokeTest / PlaybackSmokeTest，真实 NAS 冒烟）+ 0 失败**；
  - 证据截图（本轮新增 4 张，共 144 张）：`dist/screenshots/device/recent-scroll-top-2026-12-19.png` / `recent-scroll-row1-2026-12-19.png` / `recent-scroll-deep-2026-12-19.png` / `playlist-scroll-top-2026-12-19.png`。

### 说明 / 遗留

- 资料库 5 节现在全部是「表头随内容上滚 + 顶部 132..168 渐隐 + 焦点行 606 + 首排 313 / 歌曲 305」；最近添加 / 播放列表不再保留旧版式（五节统一）。
- 最近添加行距按实际卡高：1 行 448、2 行 470；播放列表行距 = 卡高（约 372）+ 40 ≈ 412（未在真机多行验证）。
- 播放列表只有 1 个歌单，多行滚动 / 详情返回未在真机实测（用户确认无需测试）。
- 上下文菜单关闭改为回顶聚焦首卡（此前深滚时焦点会悬空）；与「菜单关闭回到首卡」既有约定一致，但会回顶。
- 旧遗留（歌曲页前 3 次 ↓ 不滚动、专辑末行 ≈610、播放页返回回顶、排序菜单 ←/→ 焦点逃逸）不变。
- 上一轮（E12 / 阶段四十一）的「最近添加 / 播放列表仍为旧版式」遗留已由本轮解决。

## [未发布] — 2026-12-19 · 资料库「专辑」「歌曲」页滚动模型 + 顶部渐隐

用户请求：艺人页效果不错，「把专辑页和歌曲页也照着艺人页的那个效果都做了」。本轮把上一轮艺人页的**滚动模型 + 顶部渐隐**推广到资料库「专辑」「歌曲」两页，艺人页行为不变。

### 范围

- 资料库 → 专辑（`LibrarySection.Albums`）、歌曲（`LibrarySection.Songs`）两页应用滚动模型 + 顶部渐隐；
- **最近添加 / 播放列表**不改版式（仍无表头、固定网格、1.06× 整卡放大、无顶部渐隐），但把「深滚左栏 → / OK 先回顶再聚焦首卡」顺带推广到全部 5 节（修旧问题）；
- 专辑页聚焦放大与艺人页统一：**封面 1.15×**（只放大封面；标题 / 歌手不缩放、随封面下移 24px），非聚焦标题 `#EDEDED`、歌手 `#8E8E90`，聚焦标题白；歌曲页焦点样式（白胶囊黑字、封面左移 24 等 p2 几何）不变，只改滚动模型。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/screens/LibraryScreen.kt` 共用常量 / 策略 | `ArtistFocusScrollSpec` → `LibraryFocusScrollSpec`；新增 `LIB_COLUMNS=4 / LIB_VIEWPORT_TOP=132 / LIB_CONTENT_TOP=207 / LIB_FOCUS_ANCHOR=606 / LIB_FADE_HEIGHT=36`、`ARTIST_ROW0_TOP=313 / ALBUM_ROW0_TOP=313 / ALBUM_ROW_BOTTOM=40 / SONG_HEADER_BOTTOM=31`（`SONG_ROW0_TOP` 已删；`LIB_CONTENT_TOP` 保留用于 `contentPadding.top = LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`）、`LibraryTopFade()`（`remember` 的 `Brush.verticalGradient(Palette.Bg → 透明)`，单矩形 `drawBehind`，y=132..168，不模糊 / 不离屏层）；详情返回锚点兜底由 `libraryRowAnchorOffset`（负偏移）改为 `scrollLibraryRowToAnchor(state, gridIndex, row, row0Top)`：`scrollToItem` 定位 → `withFrameNanos` 读真实 `layoutInfo` → `scrollBy` 一次性补偿（同 `PlayerQueueFlow.centerOnItemInstant`；艺人 / 专辑共用）；艺人页仅改用共用名与 `LibraryTopFade`，几何不变 |
| `ui/screens/LibraryScreen.kt` `AlbumCatalog` / `GridAlbumCard` | 有排序的专辑页：表头改成 `LazyVerticalGrid` 第 0 项（`GridItemSpan(maxLineSpan)`，`key="album-header"`）随内容上滚；视口 `padding(start 40, end 50, top 132)`、`contentPadding(start 29, end 28, top 75, bottom 30)` → 表头内容顶 207、卡片 x=439..1842；表头项下留白 38 → 首排封面顶 313；卡片项下留白 40 → 行距 = 卡片高 + 40（实测 2 行卡高 430 → 470）；`LibraryFocusScrollSpec`（焦点行顶 606）；详情返回 `gridIndex = index+1`、兜底 `scrollLibraryRowToAnchor(gridState, gridIndex, row, ALBUM_ROW0_TOP)`；卡片失焦时清空当前 `focusedAlbum`（排序钮上按 MENU 不再弹上一张专辑的上下文菜单）；`GridAlbumCard` 新增 `focusScale` / `coverOnlyFocus`（默认 1.06 / false 保留旧行为），专辑页 `1.15f / true`：封面 1.15×、文字块 `offset` 随封面下移 24px、焦点节点 bounds 仍 320×卡片高（`cover` / `texts` 局部 composable lambda 每重组新建，实测无退化，未优化）；无 `sortField`（最近添加）保留旧视口 / 内边距 / 16 行距 / 1.06× 整卡 |
| `ui/screens/LibraryScreen.kt` `SongCatalog` | 表头改成 `LazyColumn` 第 0 项（`key="song-header"`）随内容上滚；视口 `padding(start 40, end 50, top 132)`、`contentPadding(start 29, end 28, top 75, bottom 30)`；表头行下留白 31 → 首行行顶 305（封面顶 313）、行高 96 连续；`LibraryFocusScrollSpec`（焦点行顶 606）；排序菜单仍固定 `top=278, end=81`；`SONG_ROW0_TOP` 已删（首行 305 由表头内容顶 207 + 表头 67 + 下留白 31 得出） |
| `ui/screens/LibraryScreen.kt` 页面根节点 / `LibraryRail` / `PlaylistCatalog` | `enterTick`（原 `artistEnterTick`）推广到全部 5 节；`PlaylistCatalog` 增加 `enterTick/onEnterConsumed`（顺带修深滚后 → 焦点悬空）。**请求生命周期（审查 S1/S2 + 独立真机复验 R9/R12/R13 后定稿）**：根节点 `onPreviewKeyEvent` 在 `railHasFocus && DirectionRight` 时 `enterTick++`；`railHasFocus && (DirectionCenter 或 Enter)` 时 KeyDown 记 `enterTick++` 并吃掉 OK（遥控器 OK 不再走 clickable 的 40ms 延迟）；`railHasFocus && DirectionLeft` 时取消未消费请求；`LibraryRail.onFocusChange` 在焦点离开左栏时清零；`onEnterContent`（仅触屏点按）仅当仍停在目标节时 `forceEnter=true; enterTick++`；`LaunchedEffect(section)` 与 `selectSection` 清零；各 Catalog `canEnterFocus = { railHasFocus 或 forceEnter }`：`enterTick` 协程开始与 60ms 后都检查，焦点已离开左栏（↑ 回顶栏 / 返回）只消费计数、不 `requestFocus`；加载中发出的 tick 待 Catalog 挂载后同样按当前条件判断；`onEnterConsumed` 清 `enterTick/forceEnter` |
| `ui/screens/LibraryScreen.kt` 独立审查后的边界修复 | 审查报告 `_work_tv/analysis/review-album-song.md`（无 blocker）→ **S1/S2** `canEnterFocus` 守卫 + 焦点离开左栏清零（见上）；**S3** 专辑卡片失焦清当前 `focusedAlbum`，排序钮上按 MENU 不再弹旧专辑上下文菜单；**S5** 删 `libraryRowAnchorOffset` 与负偏移，改 `scrollLibraryRowToAnchor`（Robolectric 探针 row0→313、row1/2/3/9→606，未入库）；**N1** 删未使用的 `SONG_ROW0_TOP`、`contentPadding.top` 改用 `LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`；**独立真机复验（`_work_tv/verify/verify-report.md`）发现的 R9/R12/R13**：左栏 ← 取消请求、根节点接管遥控器 OK、触屏路径校验目标节（见上）；其余（几何、渐隐、606、1.15×、5 节 tick）不变 |
| 文档 | `design-spec` 升 **v11**（§5 / §5.1 / §12 / §13）；`qa-device` 阶段四十一（PA-01～PA-08 / SA-01～SA-08 + 审查修复复验 FIX-01～FIX-06 + 独立真机复验）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E12）；本文件；交接 `handoff-session-album-song-scroll-2026-12-19.md`（由 lead 维护）；`fnmusictv-src.zip` 已按最终 121 个文件重新打包，`dist/docs/` 快照由收尾刷新 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）：
  - 专辑页：标题「专辑」440..497 / 211..239、计数 438..543 / 248..268、排序钮 1773..1838 / 209..274；聚焦首卡封面 289..656（368 = 1.15×320，x=415..782）、未聚焦封面 313..632（x=800..1119 / 1161..1480 / 1522..1841）；第二排封面顶 783（2 行卡高 430 + 40 → 行距 470）；向下一行滚 177px、焦点封面 582..949（行顶 606）、上一排 136..455；渐隐拟合 a=0 @ 131.5、a=1 @ 167.5、band=36.0px；向下两行焦点行仍 606；↑ 链 606 → 首排 313 + 表头完整 → 排序钮（`#6A6A6C`）→ 顶栏（860..989 × 44..111）；深滚 8 / 10 次后 ← → / OK 先回顶再聚焦首卡；120 次快速 ↓ 到末尾，最后一行行顶 ≈610（差 4px，无裁切）；第 2 排（阿杜·天黑）详情返回前后截图 **sha256 完全一致**（`6f6c1e0b…`），排序后返回同样还原；排序菜单 x=1479..1838 / y=278..762，选「按发行年份」重排、菜单保持，返回还焦点到按钮；最近添加旧版式未变（首卡 1.06× x=429..768），深滚后 ← → 也能回顶；
  - 歌曲页：标题 440..494 / 211..238、计数 440..554 / 247..267、两排序钮 1683..1838 / 209..274；聚焦行封面 313..392（x=415..495）、白胶囊 495..1862 × 312..393（高 82）、其余封面 439..518、行距 96；↓×4 滚 83px、焦点第 5 行封面 614..693（行顶 606）；↓×5 滚 179px、首行封面 134..213 落在渐隐带（y=152 alpha≈0.13 → y=168 alpha=1.00）；再 12 次 ↓ 焦点行仍 606；↑ 回到 row3 时滚动回 0（表头标题 212..237 回来；从 ↓×5 的 row5 起 ↑×2 即回顶，从 row17 深滚需继续 ↑ 到 row3）；深滚 → ← → 回顶并聚焦首行；排序菜单打开聚焦当前字段（`#EDEDED`）、返回还焦点到第一枚排序钮（`#6A6A6C`；第二枚 `#4E4E4F`）；20 次快速 ↓ 后焦点行 606，OK 开播放页，返回回顶部、焦点顶栏「资料库」（旧行为）；80ms 快速 ↓ 落 606；
  - 焦点 / 竞态：顶栏 ↓ 进左栏后移到「专辑 / 歌曲」焦点留在左栏、不抢进内容；深滚 ← / → / OK 正常；菜单打开时返回只关菜单并还焦点；
  - 审查修复复验（最终包 APK SHA-256 `d45867c6…9cd59e`）：排序钮上按 MENU 不再弹上下文菜单（`_work_tv/fix-menu-sortbtn.png`）；左栏 `→` 后立刻 `↑`、`OK` 后立刻 `↑`：焦点留在顶栏「资料库」白胶囊（860..989 × 44..111），未被旧请求抢回内容（`_work_tv/fix-race-right-up.png` / `fix-race-right-up2.png` / `fix-race-ok-up.png`）；左栏 `→` 后立刻 `←`：焦点留在左栏「最近添加」（`_work_tv/fix2-race-right-left.png`），普通 `→` 仍进内容首卡（`fix2-basic-right.png`）；最终包专辑顶 / 向下一行、歌曲顶 / ↓×5 与修复前截图 **sha256 相同**（`_work_tv/fix-album-top.png` / `fix-album-row1.png` / `fix-song-top2.png` / `fix-song-row5b.png`）；锚点兜底临时 Robolectric 探针验证（row0→313、row1/2/3/9→606，未入库）；左栏 `OK` 后立刻 `↓`（0ms）由根节点直接消费 OK + `selectSection` 清零（未单独重跑）；
  - 独立真机复验（verifier，`_work_tv/verify/verify-report.md`，在修复前 17:15 包上）：专辑 / 歌曲 / 最近添加 / 播放列表几何、渐隐、详情返回（row2 / row5 / 排序后 row1 前后 sha256 一致）、排序菜单、深滚回顶、播放返回全部 PASS；同时测到 1 行专辑行距 448（卡高 408 + 40）；竞态在该旧包上 FAIL（R4/R5/R7/R8/R9/R12/R13），修复后已在最终包复验（见上）；
  - `gfxinfo`（10↓ + 10↑，180ms，release + AOT）：专辑 **基线旧包 179 帧 / 22.35% janky / p50 17 / p90 28 / p95 32 → 最终包 191 帧 / 20.42% / 18 / 28 / 31**；歌曲 **基线旧包 135 帧 / 14.81% janky / p50 13 / p90 20 / p95 24 → 最终包 121 帧 / 16.53% / 14 / 19 / 25**（同量级、无退化；本轮多次运行 janky 专辑 20.4~25.5%、歌曲 13.8~18.4% 波动，±3~5pt 属噪声）；
  - `:app:assembleRelease` + zipalign + apksigner（release keystore）+ 真机安装 + `cmd package compile -m speed -f`（AOT）；安装包 20,495,427 bytes、APK SHA-256 `d45867c6…9cd59e`（设备安装包与 `dist/` 一致）；`:app:testDebugUnitTest` **83 例 = 81 通过 + 2 跳过（NetworkSmokeTest / PlaybackSmokeTest，真实 NAS 冒烟）+ 0 失败**；
  - 证据截图（8 张，sha 与最终包一致）：`dist/screenshots/device/album-scroll-top-2026-12-19.png` / `album-scroll-row1-2026-12-19.png` / `album-scroll-row2-2026-12-19.png` / `album-scroll-deep-2026-12-19.png` / `album-scroll-sort-menu-2026-12-19.png` / `song-scroll-top-2026-12-19.png` / `song-scroll-row5-2026-12-19.png` / `song-scroll-deep-2026-12-19.png`。

### 说明 / 遗留

- 专辑页聚焦与艺人页统一为 1.15× 封面 + 文字不缩放（上一轮「是否统一待产品确认」按本轮用户「照着艺人页那个效果」执行）；最近添加 / 播放列表仍 1.06× 整卡放大。
- 专辑行距由旧版 446（2 行）变为 470（卡片 430 + 40）；1 行实测 448（卡高 408 + 40）；首排由 321 上移到 313（与艺人页 313 对齐）。
- 歌曲页 606 锚点的自然结果：前 3 次 ↓ 不滚动（行高 96，row0..3 都在 606 之上）；第 4 次 ↓ 滚 83px、第 5 次滚 179px，之后保持 606。若产品希望「第一次 ↓ 就滚」需改锚点（未做）。
- 专辑最后一行行顶 ≈610（底部 `contentPadding 30` 夹住，差 4px）；无裁切。
- 歌曲页从播放页返回仍回列表顶部（播放页返回不还原滚动，改动前即如此，本轮未动）。
- 最近添加 / 播放列表仍是旧版式（无顶部渐隐）；只把「深滚左栏 → / OK」的旧 bug 一并修了。
- 最终包（APK SHA-256 `d45867c6…9cd59e`）已含独立审查后的边界修复（S1/S2/S3/S5、N1）与独立真机复验发现的 R9/R12/R13 竞态修复；证据截图仍为 8 张（与最终包页面状态 sha 一致）。
- 独立真机复验未复现异常：旧包上一次从 Recent 内容连按后焦点落到顶栏「设置」图标（无可见指示），与屏保 `AerialGuard` / 重装时间重叠，无法归因；建议关屏保后复测。
- 审查遗留（低优先，未改）：排序菜单打开时 ←/→ 可让焦点逃出菜单（旧问题；表头进滚动容器后可能把排序钮滚出组合树 → 关闭时焦点落空）；60ms 单次进入请求无重试（已有 `canEnterFocus` 守卫，极慢帧仍可能失败）；`GridAlbumCard` 的 `cover` / `texts` 局部 composable lambda 每次重组新建（实测无退化，未优化）。

## [未发布] — 2026-12-19 · 资料库「艺人」页滚动模型 + 顶部渐隐（不再「半圆砍头」）

用户反馈：艺人页往下翻时，第一排圆形头像被网格上边界齐刷刷切掉，「都变成半圆了，好像砍头一样」；希望加过渡/遮罩，但不能拖慢滚动。参考 Xbox Apple Music（`am素材/资料库效果素材/` 三张 1920×1080 实拍）重做**艺人页**（本轮只改艺人页）。

### 参考实测

- 表头（艺人 / 计数 / 排序钮）和网格是**同一个滚动整体**，一起上滚；
- 内容在 y≈132 消失，下面接约 **36px 页面底色（`#252628`）竖向渐变**（不是整屏半透明、不是模糊）；
- 焦点行顶 y≈607（向下一行滚 119px、再下一行滚 413px），上一排完整停在 194；
- 头像聚焦 **1.15×**（320→368~370），名字不缩放（约 90×28，随头像下移 643→668）；非聚焦名字 ≈ `#8E8E90`；
- 首排顶 **313**、行距 **413**（旧实现 318 / 407）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/screens/LibraryScreen.kt` `ArtistCatalog` | 表头改成网格第 0 项（`GridItemSpan(maxLineSpan)`）随内容上滚；网格视口顶 132、`contentPadding(start 29, end 28, top 75, bottom 30)`，表头项下留白 38、卡片项下留白 49 → 首排 313 / 行距 413；左右各扩 24 给 1.15× 聚焦（视口 410..1870、卡片仍 439..1842）；顶部 `y=132..168` 36px 页面底色渐隐（`drawBehind` 单矩形、`remember` Brush）；`LocalBringIntoViewSpec` → `ArtistFocusScrollSpec`（焦点项顶对齐视口中线 606）；详情返回索引 +1（表头占第 0 项） |
| `ui/screens/LibraryScreen.kt` `ArtistCircleCard` | 聚焦 1.15× **只作用于头像**（`graphicsLayer`，焦点节点仍 320×364）；名字不缩放、`offset` 随头像下移 24px；非聚焦名字 `#8E8E90`、聚焦白 |
| `ui/screens/LibraryScreen.kt` 页面根节点 / `LibraryRail` | 左栏 → / OK 深滚进艺人页：`artistEnterTick` 通知 `ArtistCatalog` 先 `scrollToItem(0)` 再聚焦首卡（用后清零 + 切分区清零），修掉「深滚时首卡未组合、requestFocus 静默失败」与「焦点刚移到艺人就被吸进内容」 |
| 文档 | `design-spec` 升 **v10**（§5 / §5.1 / §12）；`qa-device` 阶段四十（OA-01～OA-08）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E11）；本文件；交接 `handoff-session-artist-scroll-fade-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）：
  - 默认态：标题 440..496 / 211..238、计数 439..542 / 248..267、排序钮 1773..1838 / 209..274；首排 313..632、第二排 726..1045（参考 313 / 726，≤1px）；聚焦头像 368、聚焦名字 668..694（参考 668..695）；
  - 向下一行：焦点行顶 606（头像 582..949）、上一排 193..512 完整、下一排 1019 露 61px；计数在 133..145 淡出（alpha 与参考一致：140→0.23、148→0.48），顶部无硬切线；向下两行同样落在 606，更上一排只剩名字底部淡影；
  - ↑ 链：焦点行逐排回 606 → 首排回 313 + 表头完整 → 排序钮（滚到顶）→ 顶栏「资料库」；排序菜单 278 对齐按钮、返回只关菜单并还焦点；
  - 深滚左栏 → / OK：先回顶部再聚焦首卡；从顶栏 ↓ 把焦点移到「艺人」时不会被吸进内容；快速连按 5 次 ↓ 连下 5 排、连按 60+ 次到列表尾无裁切；
  - 详情返回：第二排 / 第 4 排打开详情再返回，前后截图 **sha256 完全一致**；
  - `gfxinfo`（10↓ + 10↑，180ms 间隔）：改前 182 帧 / 23.08% janky / 50th 18ms / 90th 29ms → 改后 196 帧 / 21.43% / 18ms / 26ms（36px 渐隐带未带来掉帧）；
  - `:app:assembleRelease` + zipalign/apksigner + 真机 AOT；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过；
  - 证据截图：`dist/screenshots/device/artist-scroll-top-2026-12-19.png` / `artist-scroll-row1-2026-12-19.png` / `artist-scroll-row2-2026-12-19.png` / `artist-scroll-deep-2026-12-19.png`。
- 说明：只改艺人页；专辑 / 歌曲页仍是固定表头 + 网格顶 300 / 303 硬裁；艺人页 1.15× 与专辑网格 1.06× 暂不统一（按新素材只改艺人页）。

## [未发布] — 2026-12-19 · 应用图标适配小米电视圆角（多任务不再露黑角）

用户反馈：小米电视后台多任务界面里，飞牛音乐图标的四个角比圆角块多出来一点（黑色角露在白边圆角块外）。

### 根因

- 应用用的是 Android 自适应图标（`mipmap-anydpi-v26/ic_launcher.xml`）：背景 `#161213` 铺满 108dp 画布，前景 `ic_launcher_foreground.png` 里只有 300/432 的白边圆角图标（圆角约 21%）。
- 小米电视多任务界面对自适应图标按 **圆角半径约 12px（180px 图标）** 的圆角块裁切（实测 Bilibili 等图标同为 12px 圆角）；自适应背景在四个角露出 → 看起来比白边圆角块多出四个黑角。其它应用（相册约 35px、设置约 41px）是系统直接绘制的自带圆角位图，所以没有这个问题。
- 中间试过「自适应背景改透明 + 前景缩到视口内」：多任务仍会在裁切块里垫黑底（实测角上变成纯黑 `(0,0,0)`），无效。

### 改动

| 文件 | 改动 |
| --- | --- |
| `res/mipmap-anydpi-v26/ic_launcher.xml` / `ic_launcher_round.xml` | 删除：不再走自适应图标，系统直接使用自带圆角的位图图标 |
| `res/drawable-nodpi/ic_launcher_foreground.png` | 删除（自适应图标专用，已无引用） |
| `res/mipmap-*/ic_launcher.png` / `ic_launcher_round.png` | 用 `am素材/应用图标和启动画面/图标.png`（128×128 原素材）按 **2× 标准尺寸**重新生成：mdpi 96 / hdpi 144 / xhdpi 192 / xxhdpi 288 / xxxhdpi 384（原为 48~192；电视密度 320 会取 xhdpi，96px 放大会发虚，现在取 192px）；圆角沿用原图（约 21%~24%） |
| 文档 | `design-spec` §13（launcher 图标约定）；`qa-device` 阶段三十九（NA-01～NA-05）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E10）；本文件；交接 `handoff-session-launcher-icon-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（`192.168.1.50:5555`）长按 HOME 打开多任务：飞牛音乐图标为完整圆角块 **180×180（x=715..894、y=415..594）**、外轮廓圆角约 **43px**，白边圆角块外不再有黑角；与「设置 / 相册」圆角观感一致；
- 多任务里焦点移到飞牛音乐：白色描边沿图标自身圆角（不再出现方角黑边）；
- 首页桌面（`app.orchard.tv`）与启动画面不变；`:app:assembleRelease` + zipalign/apksigner + 真机 AOT 安装；`:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过；
- 证据截图：`dist/screenshots/device/recent-apps-icon-before-2026-12-19.png` / `recent-apps-icon-after-2026-12-19.png` / `recent-apps-icon-focus-after-2026-12-19.png` / `recent-apps-icon-before-after-2026-12-19.png`。

## [未发布] — 2026-12-19 · 资料库进入首帧不再闪左栏胶囊

用户反馈：进入资料库后，左侧「最近添加」的底部胶囊会闪一下。

### 根因

`PageWithNav` 的 `navHasFocus` 初值为 `false`：进入页面首帧、顶栏还没正式拿到焦点时，`LibraryRail` 先按「当前节」画出深灰胶囊；随后 `LaunchedEffect` 把焦点交给顶栏 → 胶囊消失。真机录屏抓到 1 帧「顶栏白色气泡 + 左栏当前节胶囊」同现（`_work_tv/entry-frames/f019.png`）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/PageWithNav.kt` | `navHasFocus` 初值按进入意图置位（`remember(selected) { mutableStateOf(!skipNavFocusOnEnter) }`）；`navFocusedOnce` 挡住节点初次挂载时可能回调的 `isFocused=false`，顶栏真正拿到过焦点后才跟随失焦；`LaunchedEffect` 里 `requestFocus()` 失败时回退 `false` |
| 文档 | `design-spec` §5.1；`qa-device` 阶段三十八补 MA-07（录屏逐帧）；`README`；`CHANGELOG`；交接 `handoff-session-library-rail-highlight-2026-12-19.md` §7；`docs/` 快照 |

### 验证

- 录屏逐帧（`_work_tv/entry-record.mp4` 修复前 / `entry2-record.mp4` 修复后）：修复前进入资料库第 1 帧（`f019`）左栏胶囊 `#3B3B3D` 且顶栏白气泡在；修复后 36 帧里从首页切到资料库（加载中 → 加载完）左栏胶囊**从未出现**，左栏底始终 `(39,39,39)`（页面底色）、文字 `#BBBBBB`，只有顶栏白气泡；
- 复测：内容聚焦（深灰胶囊 + `#E0E0E0`）、详情返回还原卡片（无顶栏白气泡、胶囊在）、↑ 回顶栏（胶囊消失）、↓ 进左栏（白字胶囊）、返回分层 / 双击返回正常；
- 单元测试 `:app:testDebugUnitTest`：83 例：81 通过 + 2 例真实 NAS 冒烟跳过。

## [未发布] — 2026-12-19 · 资料库左栏与顶栏「高亮唯一」

用户反馈：从顶栏「资料库」按 ↓ 进左栏「最近添加」、再按 ↑ 回顶栏时，左侧「最近添加」的深灰胶囊还亮着，和顶栏白色焦点气泡同时出现两个高亮——同一个界面不应该有两个气泡。口径确认：藏胶囊 + 文字/图标回默认灰；只要焦点在顶栏就隐藏；立即消失、不做过渡。

### 根因

`LibraryRail` 的 `bg = if (active || focused)`、`fg = if (active) #E0E0E0` 把「当前节」胶囊画成常驻；顶栏获得焦点后 `NavBar` 又画出白色焦点滑块 → 两个高亮叠加。

### 改动

| 文件 | 改动 |
| --- | --- |
| `ui/PageWithNav.kt` | 新增 `LocalNavHasFocus: State<Boolean>`（把已有的 `navHasFocus` 以 State 对象暴露，只有读 `.value` 的组件随焦点进出顶栏重组，整页内容不跟着重组） |
| `ui/screens/LibraryScreen.kt` `LibraryRail` | 读 `LocalNavHasFocus`：顶栏持焦时 `showActive = false`，5 项全部透明底 + 默认灰 `#BBBBBB`；焦点进左栏（深灰胶囊 + 白）或右侧内容（当前节深灰胶囊 + `#E0E0E0`）后恢复原规则；立即切换、无过渡 |
| 文档 | `design-spec` §5 / §5.1 / §12；`qa-device` 阶段三十八（MA-01～MA-06）；`README`；`docs/README`；`roadmap`；`EXPERIMENTS`（E09）；本文件；交接 `handoff-session-library-rail-highlight-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）三态像素实测：顶栏聚焦 → 左栏项底 `(40,40,41)`（透明）、文字/图标 max `#BBBBBB`；左栏聚焦 → 底 `#3B3B3D`、文字/图标 `#FFFFFF`；右侧内容聚焦 → 底 `#3B3B3D`、文字/图标 `#E0E0E0`；
- 按键回归：进入资料库（焦点留在顶栏）无胶囊；↓ 进左栏胶囊出现；↑ 回顶栏胶囊消失（与进入态 sha256 一致）；首卡 ↑ / 返回分层 / 双击返回三条路径回顶栏都隐藏；再按 ↓ 胶囊恢复；顶栏 BACK 回首页正常；歌曲页内容聚焦保留当前节胶囊；卡片 MENU 菜单打开时胶囊保持（仅顶栏聚焦才隐藏）；
- 单元测试 `:app:testDebugUnitTest`：83 例：81 通过 + 2 例真实 NAS 冒烟跳过；
- 证据截图：`dist/screenshots/device/library-rail-navfocus-2026-12-19.png`（进入 / 顶栏聚焦）、`library-rail-focused-2026-12-19.png`（左栏聚焦）、`library-rail-contentfocus-2026-12-19.png`（内容聚焦）。

## [未发布] — 2026-12-19 · 资料库艺人 / 专辑页排序钮换新版

用户要求：资料库「艺人」「专辑」两页右上角的倒三角汉堡菜单换成新版素材（`am素材/图标素材/汉堡菜单.png`）。核对参考 `am素材/所有歌手页/所有歌手页.png` 后发现旧实现是 **52px 圆钮 + 26px 旧图标**，参考实为 **66px 圆钮 + 34px 新汉堡菜单**（与歌曲页同一套），且表头计数偏低 10px（y=257，参考 247）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `LibraryScreen.kt` `ArtistCatalog` / `AlbumCatalog` | 表头改为与歌曲页同一套几何：标题 30 Bold 行高 36（字形 x=441 / 顶 211）、计数 22 `#8E8E90`（顶 247）；右上 **66px 排序圆钮**（新版汉堡菜单 `sort_menu_34.png`，34dp），右缘 1838、y=209..274；排序菜单右对齐 `end=81`、`top=278` |
| `res/drawable-nodpi/sort_menu.png` | 删除（26px 旧尺寸已无引用；艺人 / 专辑页统一改用 `sort_menu_34.png`） |
| 文档 | `design-spec` §5（艺人 / 专辑页标题）；`qa-device` 阶段三十七（LA-01～LA-05）；`README`；`docs/README`；`roadmap`；本文件；交接 `handoff-session-library-sort-icon-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）截图像素实测：艺人页标题 (441,211)-(495,234)、计数顶 248、排序钮 x=1773..1838 / y=209..274、图标 33×20（参考 34×19）；专辑页同几何；排序钮聚焦底 `#6A6A6C`、图标白，未聚焦 `#4E4E4F`；
- 按键回归：网格首项 ↑ → 排序钮；OK 打开菜单（面板 x=1479..1838、top=278）；返回只关菜单、焦点回按钮；艺人 / 专辑切换排序字段后列表刷新正常；排序钮 ↑ → 顶栏「资料库」、顶栏 ↓ → 左栏首项「最近添加」正常；
- 单元测试 `:app:testDebugUnitTest`：83 例：81 通过 + 2 例真实 NAS 冒烟跳过；
- 新证据截图：`dist/screenshots/device/artists-sort-2026-12-19.png` / `artists-sort-menu-2026-12-19.png` / `albums-sort-2026-12-19.png` / `albums-sort-menu-2026-12-19.png`。

## [未发布] — 2026-12-19 · 资料库「全部歌曲」页按 p2 复刻

按用户提供的 p2 标注图（@2x，dp×2 = 1920 坐标）与 p1 叠图复刻。**不改数据条数**（p2 为 92 首、当前数据 1361 首）。

### 改动

| 文件 | 改动 |
| --- | --- |
| 新资源 `res/drawable-nodpi/lib_recent.png` 等 5 个 | 今天新增的 5 个左栏图标按 26×26 预缩放（原图 352×352），运行时 `ColorFilter` 着色，避免整张大图解码/缩小发虚 |
| `res/drawable-nodpi/sort_menu.png` / `sort_menu_34.png` / `sort_arrows.png` | 新汉堡菜单（34px 给歌曲页；26px 版随后被下一条 E08 取代并删除）与新升降序图标（38px） |
| `LibraryScreen.kt` `LibraryRail` | 5 个图标换成 PNG；左内边距 22、图标 26、间距 20；文字改 **25sp PingFang Medium**；默认 `#BBBBBB`、焦点在右侧时当前节 `#E0E0E0`、焦点回左栏白色 |
| `LibraryScreen.kt` `SongCatalog` | 标题 **29 Bold 行高 36**；计数 22 `#8E8E90`；右上恢复两个 **66px** 排序圆钮（汉堡菜单 + 升降序、间距 24、右缘 1838）；第二钮 OK 直接翻转当前排序方向；排序菜单右对齐改 `end=81` |
| `LibraryScreen.kt` `SongRow` | 行高 **96**、封面 **80**（圆角 10）、标题/歌手/时长 **PingFang Medium 31sp**；常规色标题/歌手 `#E6E6E6`、时长 `#868687`；焦点行白色胶囊 `#E0E0E0` 只盖封面右侧文字区（x=495..1863、高 82、右端圆角 16）、整行左右各外扩 24、标题左移 21、时长右移 24、黑字/深灰时长、去掉封面播放三角；150ms 过渡 |
| `LibraryScreen.kt` `CatalogIconButton` | 尺寸参数化（默认 52，歌曲页 66）；底 `#4E4E4F`（聚焦 `#6A6A6C`）、图标 `#E0E0E0`/白；支持左右显式焦点链 |
| 文档 | `design-spec` §2 / §5 / §12 / §13；`qa-device` 阶段三十六（KA-01～KA-06）；本文件；交接 `handoff-session-songs-page-p2-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）截图像素实测：排序圆钮 x=1683..1748 / 1773..1838、y=209..274 与 p2 完全一致；标题字形 55×28（p2 54×27，≤1px）；行封面顶 313/409/505/601…（≤1px）；选中胶囊 x=495..1863、y 高 82、标题字形 x=520、时长右缘 1840；
- 按键回归：↑ 到排序按钮、→ 到升降序、OK 切换排序并刷新列表、菜单打开/返回焦点归还、↓/↑ 换行、← 回左栏均通过；
- 单元测试 `:app:testDebugUnitTest`：83 例：81 通过 + 2 例真实 NAS 冒烟跳过。

## [未发布] — 2026-12-19 · 资料库详情返回：还原滚动位置 + 顶栏胶囊不再闪

用户反馈：点开任意艺人详情页再返回，**画面上下窜一下**，同时顶部的「资料库」胶囊会先亮一下再消失。

### 根因

1. 资料库整页在打开详情时退出组合树，返回时 `LazyVerticalGrid/List` 从 **0** 开始；60ms 后 restore 协程才 `scrollToItem(index)`，
   于是先看到列表顶部，再跳到目标卡 → 肉眼「上下窜一下」；随后 `requestFocus` 的 bringIntoView 还会再微调。
2. `PageWithNav` 进入页面时立刻把焦点放到顶栏当前项，`NavBar` 又用 400ms `entryGrace` 先显示滑块；
   资料库返回时随后又被 `libraryFocusKey` 还原协程把焦点抢回卡片 → 顶部胶囊先亮后消失（闪一下）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `AppViewModel.kt` | 新增 `LibraryScroll(section,index,offset)` 与 `libraryScroll` 状态；资料库卡片打开详情前记下当前滚动位置，返回还原完成后清空 |
| `LibraryScreen.kt` | 专辑 / 最近添加 / 播放列表 / 艺人四个网格：用 `rememberLazyGridState(initialFirstVisibleItemIndex/Offset)` 直接按离开前位置初始化；还原时跳过 `scrollToItem`，仅在目标不在视口（如列表期间变化）时兜底补滚；点卡片前统一 `onScrollSnapshot` |
| `PageWithNav.kt` | 从详情返回资料库且 `libraryFocusKey != null` 时，进入页面**不抢顶栏焦点**，让 LibraryScreen 把焦点还给原卡 |
| `NavBar.kt` | 新增 `entryPillVisible`（默认 true）；返回资料库还原内容焦点时传 false，避免 400ms 进入胶囊先亮后灭 |
| 文档 | `design-spec` §5.1 / §12；`qa-device` 阶段三十五（JA-01～JA-04）；本文件；交接 `handoff-session-artist-return-jump-2026-12-19.md`；`docs/` 快照 |

### 验证

- 真机（release + AOT）录屏逐帧：艺人详情返回后第一帧就在离开前位置（Bruno Mars 行半截在顶、Silk Sonic 行完整），不再先回顶部再滚到目标；
- 返回全程顶栏不再出现白色「资料库」胶囊（与离开前一致，焦点在卡片）；随后方向键、↑ 排序按钮、← 左栏均正常；
- 返回后截图与离开前截图 **sha256 完全一致**（`_work_tv/artist-back2-01-pre.png` = `artist-back2-03-final.png`）；
- 专辑页（专辑网格滚到中段打开《依然范特西》再返回）同样：前后截图 sha256 一致、全程无顶栏胶囊；
  最近添加 / 播放列表走同一 `savedScroll` 机制（未单独复测）；
- `:app:testDebugUnitTest` 83 例：81 通过 + 2 例真实 NAS 冒烟跳过。

## [未发布] — 2026-12-19 · 资料库艺人网格聚焦放大

用户反馈：资料库「艺人」页选中艺人时只有高光，没有放大。专辑 / 最近添加 / 播放列表网格都有 1.06× 聚焦放大，艺人圆形卡漏了。

### 改动

| 文件 | 改动 |
| --- | --- |
| `LibraryScreen.kt` `ArtistCircleCard` | 聚焦时 **1.06×** 缩放（含名字），`spring(damping 0.75, stiffness 700)`；缩放只放在焦点节点内层，避免 bringIntoView 按放大包围盒滚动 |
| `LibraryScreen.kt` `ArtistCatalog` | 网格改 `contentPadding(start/end 10, top/bottom 18)` + 外框内缩（start 59 / end 68 / top 300），保住聚焦时第一排不被 LazyGrid 裁切；首行顶仍为 318、左缘仍为 439 |
| 文档 | `design-spec` §5 / §12；`qa-device` 阶段三十四（IA-01～IA-04）；本文件；交接 `handoff-session-artist-grid-focus-2026-12-19.md`；`docs/` 快照同步 |

### 验证

- 真机（`192.168.1.50:5555`，release + AOT）按键走查：← 进第一张卡、→ 换卡、↑ 到排序按钮再 ↑ 回顶栏、← 回左栏「艺人」均正常；
- 截图像素实测：聚焦卡直径 **339**（`320 × 1.06`），未聚焦 **320**；卡片左缘 439 / 首排位置不变，未被裁切；
- 单测全绿（见 `docs/qa-device.md` 阶段三十四）。

## [未发布] — 2026-12-18 · 专辑页曲目行对齐参考图（时长字号 / 选中胶囊间距）

按参考图 `am素材/专辑页/专辑页-标注.png`（@2x 标注）逐像素复核后校正。**只改了专辑页的曲目行**，其余页面未动。

### 现象

- 右侧时长文字明显比参考图小：参考图「4:54」约 65×22~23，实际只有 44×17；
- 选中行的底色胶囊右缘紧贴时长文字（仅 2px），而左侧还有 ~48px 留白，左右不对称；
- 副产物：整列内容只到 x=1826（参考图到 1869），右侧整体偏左 43px。

### 根因

1. **字号/字体给错了**：曲目行用的是系统字体 28sp（标题）/ 24sp（序号、时长）。参考图实测：
   标题 4 字 121×29、序号 14×22、时长 65×22~23，字间距/数字宽度都是 **PingFang/SF 的 0.6em 数字**；
   系统字体 31sp 渲染标题能到 121×29，但数字只有 0.55em 宽（57px），对不上。
   项目里本来就内嵌了 PingFang Medium（播放页在用），**用 PingFang Medium 31sp 实测渲染 121×29 / 62×23**，
   与参考一致。
2. **内容列宽度算错**：`Column(width(1016).padding(start = 43))` 把 43 的缩进算进了 1016 里，
   内容只到 1826；参考图内容列是 x=853..1869（宽 1016）。
3. **尾距写成了 24**：`TrackListRow` 把 24 的右内边距加在了外层（连高亮条一起缩），
   于是时长贴胶囊右缘 2px。参考图是：胶囊右缘 1869、时长字形右缘 1838、间距 31（16dp@2x）；
   另外参考图的高亮条是 866..1869（左缘比内容列缩进 13）、高 94（行高 110 − 上下各 8）。

### 改动

| 文件 | 改动 |
| --- | --- |
| `TrackList.kt` | 序号/标题/时长 → **PingFang Medium 31sp**；内边距 37 / 30（序号中心 915、标题 953、时长右缘 1838）；高亮条 866..1869、高 94；播放三角 14dp → 30dp |
| `AlbumScreen.kt` | 内容列宽 1016 → 1059（内容 x=853..1869）；表头右内边距 30（「…」右缘 1839） |
| 文档 | `design-spec` 升 **v9**（§2 / §7 / §13）；`qa-device` 阶段三十三（HA-01～HA-04）；`EXPERIMENTS` E07；交接 `handoff-session-album-row-2026-12-18.md`；`docs/` 快照同步 |

### 影响范围

`TrackListRow` 同时用于歌单页 / 队列页，曲目行样式会一并变化（同一套视觉）。
资料库「歌曲」列表用的是 `LibraryScreen.SongRow`，**未改**（它的参考图同样是 29/22 字号，当前 28/24，如需可一起对齐）。

### 验证状态

- 单测通过；PingFang Medium 31sp 离线渲染 121×29 / 62×23，对参考 121×29 / 65×22~23。
- **Robolectric 离屏渲染（`HomeScreenshotTest.renderAlbum`）实测**：序号 8×22 @909（参考 9×21 @910）、
  标题 29 高 @953（参考 29 高 @953）、时长 63×23 @1775..1837（参考 65×22 @1773..1837）、
  「…」右缘 1838（参考 1839）—— 与参考图一致。
- 聚焦行（胶囊 / 播放三角）在预览里没有焦点，未离屏覆盖；按布局计算胶囊 866..1869、高 94、
  三角 30dp（19×23 @905..925），与参考一致。**最终以实机目视为准**：12-18 16:26 已按用户要求静默装到电视（`adb install -r` + `cmd package compile -m speed -f`，电视未唤醒）；实机目视待用户确认。

## [未发布] — 2026-12-03 · 实验 E06：播放页封面流「两段式返回」+ 消除封面交接重影

### 需求

播放页展开封面流（横向列表）后，向右翻到别的歌，按返回回到「左封面右歌词」版式时
**不够优雅、不一镜到底**：封面是硬飞回去的，翻到第几首都不影响落点，整屏内容同时淡入抢戏。

### 改法

- **返回改两段式**（键位逻辑不变，仍是一次返回退一层）：
  - 第一下：翻到别的歌时，立刻滑回「正在播放那一首」并**停在列表**，焦点仍在该行，可继续左右翻；
  - 第二下：已在当前曲时，列表离场，当前封面**沿原路飞回**左列原位，回到播放页。
- **不切歌**：浏览不改变播放状态，切歌只能按 OK（产品口径）。
- **消灭重影**：飞行的封面未落位前，左列封面（`>98.5%` 退场进度）与整屏内容（`>95%`）保持全暗，
  落位后才渐显——之前会出现「还没飞到地方，目标位置就提前 0.2s 出现封面」。
- 退场时长独立为 `FLOW_EXIT_MS = 460ms`。

### 踩过的坑（都已修，记下来免得再踩）

1. **焦点在封面上时 BACK 不冒泡**：`LazyRow` 有 `.focusable()`，返回键被 Compose 焦点系统吃掉，
   播放页外层的 `BackHandler` 完全收不到（日志也干净）→ 真机表现为「第一下返回没反应、要按两下」。
   **必须在 `PlayerCoverFlow.onPreviewKeyEvent` 里显式处理 `Key.Back`。**
2. **归位不能用动画滚动**：`animateScrollToItem` 期间会吞方向键，看起来还是「按了没反应」。
   改用瞬时定位。
3. **居中别猜 `scrollOffset` 方向**：`contentPadding` 已算进 `viewportStartOffset`，
   正负两种猜测都试错过。可靠做法是「定位 → 读 `layoutInfo` → 按项中心与视口中心的差补偿一次」。

### 追加修复

- **列表里按 OK 要按两次返回才回播放页**：`onConfirm` 先切歌再调 `exitCoverFlow()`，
  而切歌是异步的，当帧 `state.queueIndex` 仍是旧值 → 误判成「翻到了别的歌」而只归位不退出。
  改为新增 `confirmSelection()`：切歌后直接关列表，不走两段式判断。选中的是当前曲时同样一次退出。

### 验证（真机 192.168.1.50，release + AOT）

| 步骤 | 结果 |
| --- | --- |
| 打开列表 → 右翻到第 3 首 | 焦点停在目标卡 |
| 第一下返回 | 立刻回到正在播放那首并停在列表，可继续左右翻 |
| 第二下返回 | 封面飞回左列，恢复左封面右歌词，无重影 |

### 文件

`ui/player/PlayerQueueFlow.kt`、`ui/player/PlayerStyle.kt`、`ui/screens/PlayerScreen.kt`

## [未发布] — 2026-12-02 · 修复专辑详情页滚动卡顿（E02）

> 同一天还修了歌手页掉帧（E04.3 / E04.4），见下一条。两处的共同前提是：
> 目标电视关闭了 HWUI 局部重绘，任何大范围绘制变化都会退化成整窗重绘。

### 现象

专辑详情页用遥控器上下滚动时 53.85% janky、50th 53ms（README 长期记为 46~52% 的老问题）。

### 根因

`AlbumScreen` 在 `BlurredBackdrop` 之上又叠了一层**全屏半透明纵向渐变**：

```kotlin
Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
    0f to Color(0x33000000), 0.45f to Color(0x55000000), 1f to Color(0xE8141415))))
```

这台电视出厂设了 `debug.hwui.render_dirty_regions=false`（关闭局部重绘），
这层 1920×1080 的半透明图层每帧都要重新合成，是滚动卡顿的主因。

### 排查否掉的方向

1. 去掉 `BlurredBackdrop` 的 `blur(70.dp)` → 只降到 15%，模糊不是唯一主因
2. 模糊层加 `graphicsLayer` 隔离 → 无效
3. 1/4 尺寸模糊再放大 → 无效（开销来自离屏合成机制，不是像素量）
4. 换成氛围色渐变替代模糊 → 只到 48ms

删掉那层半透明渐变覆盖 → **16.9% / 24ms**，才是真凶。

### 改动

- `BlurredBackdrop`：去掉实时 `blur()`，改为用封面**氛围色**（复用 `rememberArtworkAmbience`，
  与播放页同款取色）生成**不透明**纵向渐变，就地完成暗化，不再产生离屏图层
- `AlbumScreen`：删除那层全屏半透明渐变覆盖
- `AlbumScreen`：730 大封面补 `targetPx = 730`（原为取 1000 不降采样）

### 验证（真机）

| 场景 | 修复前 | 修复后 |
| --- | --- | --- |
| 专辑详情页上下滚动 | 53.85% / 53ms | **15.4% / 20ms** |

视觉与原来一致（原来的模糊层外面压了 0.62 黑，实际只是一个「暗色带色相的底」，换成不透明渐变看不出差别）。
单元测试全过。

### 新教训

这台电视上**任何铺满全屏的半透明覆盖层都是每帧重合成的大开销**。
做暗化/渐变时优先把颜色烘焙进底色（不透明），而不是叠一层半透明图层。

## [未发布] — 2026-12-02 · 修复歌手页掉帧（E04.3 / E04.4）

### 现象

歌手页用遥控器左右移动「代表专辑」时明显一顿一顿，`dumpsys gfxinfo` 实测 100% janky、50th 109ms；整页上下滚动也有 68.75% / 81ms。

### 根因

`ArtistScreen.AlbumCoverCard`（歌手页底部「专辑」横排的封面卡）调用 `Cover` 时**没有传 `targetPx`**：

```kotlin
Cover(FnHttp.coverUrl(album.coverId, 700), Modifier.fillMaxSize())
```

`targetPx = 0` 时 `decodeArtwork` 按**原图**解码。该横排每次一屏有十几张卡，全部解出 1400×1400 级位图；
而目标电视出厂设了 `debug.hwui.render_dirty_regions=false`（关闭 HWUI 局部重绘），
任何一次焦点变化都会让整窗重新录制并把大位图重新上传为纹理
（atrace 实测每帧新建 14 张纹理、约 104 MB、60–90 ms，主线程 73 ms 全花在 `postAndWait`）。

与 E04 是同一条教训（`Cover` 不传 `targetPx` = 全尺寸解码），但 E04 只修了艺人网格 / 专辑网格 / 播放列表网格，
漏了歌手页这张横排。

### 改动

```kotlin
- Cover(FnHttp.coverUrl(album.coverId, 700), Modifier.fillMaxSize())
+ Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
```

一行，无其他改动。

### 验证（真机 192.168.1.50，release + AOT）

| 场景 | 修复前 | 修复后 |
| --- | --- | --- |
| 代表专辑左右移动 | 100% / 109ms（90th 150ms） | **19.6% / 15ms**（90th 19ms） |
| 专辑行左右移动 | 10.5% / 15ms | 11.6% / 16ms |
| 歌手页上下滚动 | 68.75% / 81ms | 17.8% / 19ms |

单元测试全过。

### 排查过程值得记一笔

前后试了 20 多个方向（封面尺寸、clip、文字、卡片宽度、LazyRow、graphicsLayer、Vulkan 后端、
无障碍服务、hero 覆盖层、焦点底色…）全部无效——因为**它们都在改「代表专辑」那张卡**。
最后用「把歌手页换成极简结构，再逐块加回」的二分定位到：两张代表专辑卡基线只要 **14ms**，
而加回底部「专辑」横排后从 31ms 直接跳到 **121ms**。

### 补充：全项目封面 `targetPx` 补齐（E04.4）

按「只管性能的封面一律降采样」的口径扫了全项目 28 处 `Cover(`，补齐其余漏传 `targetPx` 的：

- 歌手页：最新发行卡 `500`→`320 + targetPx=320`；歌曲排行卡 `300`→`200 + targetPx=160`
- 首页 `Cards.kt`：大卡 `targetPx=480`、面板卡 `480`、三圆头像按显示尺寸、四宫格 `240`
- 歌单页：背景层 `640`、730 大封面 `730`
- 队列页：背景层 `640`
- 专辑详情页：730 大封面 `targetPx=730`（保留高清）

**保留全尺寸**：`BlurredBackdrop`（模糊需要原图细节）、歌手页 hero（1920×880 显示）。

产品口径（用户确认）：**只有专辑详情页、播放页、歌手页 hero、代表专辑需要高清图**，其余封面以性能优先。

真机验证：首页 9.26%/16ms、歌手页代表专辑 19.6%/15ms、整页滚动 13.5%/17ms。
专辑详情页 48.7%/53ms 为既有问题（README 记的 46~52%），本次未变差。

## [未发布] — 2026-12-01 · 实验 E05.2：专辑介绍匹配改为「艺人硬门槛」

### 根因

E05 的 97 条数据里有 5 条同名串台（V / Drive / Darling / 15 / 电台）。复现确认：不是 Apple 没有正确数据，而是早期按「纯专辑名」搜索时把别人的同名专辑带了进来；旧缓存一直复用，规则改进后也没有重抓。

### 服务端（`fn-music-server/tools`）

- 匹配改为分层：`guid` →（专辑名 + 艺人）→ 艺人优先（artist id → albums）→ 只搜名字但艺人仍是硬门槛。
- 有本地艺人时，艺人必须是硬门槛：完全相等 / 合作艺人 token 子集 / 群星对群星；名字全等但艺人冲突直接丢弃，不再用「扣 50 分」蒙混。
- 本地艺人缺失时，同名候选必须唯一对应一个艺人，否则整条不要。
- 名字只认：完全相等 / 剥掉括注后相等 / 只多版本后缀；`=` 这类符号型名字用 `norm_name` 兜底。
- 新增中英/艺名别名表（周杰伦/Jay Chou、陈奕迅/Eason Chan、(G)I-DLE/i-dle 等），可再用 `presets/artist-aliases.json` 追加。
- 输出新增 `byNameArtist`（名字+艺人，含本地/Apple 艺人、合作艺人拆分），以及 `an/aa/aid/mt/cf` 审计字段；`byName` 只保留给旧客户端。
- 缓存 `schema=2`，旧缓存自动作废；每 10 张落一次进度；写盘前再审计一遍（名字对不上 / 艺人冲突 → 删除）。
- 新增 `tools/test_intro_match.py` 23 例离线单测。

### 客户端（TV / Web）

- TV：`AlbumIntroStore` 匹配改为 `guid → byNameArtist[名字|主艺人]`，纯 `byName` 不再使用；新增 `Album.primaryArtist`。
- Web：`album-intro.js` 从「艺人 · 年份 · 曲目数」解析艺人，按 `byNameArtist` 兜底，不再按纯名字兜底。
- 测试：`AlbumIntroStoreTest` 18 例全过。

### 数据

- 用 Apple 公开 token 重新匹配 97 条：**97 → 77 条**。
- 剔除：5 条确认串台 + 15 条本地没写艺人且同名对应多个艺人（无法确认是哪张，宁可不显示）。
- `日落` 保留摘要（正文为空，客户端 60 字门槛不上大卡）；`=`（Ed Sheeran）与 `2`（(G)I-DLE，Apple 已改名 i-dle）恢复。
- 写盘审计 0 条冲突；73 条正文 ≥60 字，可上「代表专辑」大卡。

### 验证

- Python 离线单测 23/23；Kotlin 单测 18/18；`node --check album-intro.js` 通过；release APK 构建通过。
- 数据文件：`fn-music-server/tools/webdata/album-intros.json`（468 KB / gzip 214 KB）。

## [未发布] — 2026-12-01 · 实验 E04：艺人网格 / 歌手页滚动卡顿优化

### 根因

1. **封面尺寸用错**（主因）：艺人网格 `ArtistCircleCard` 用 `coverUrl(coverId, 700)` 取 700px 图，且调 `Cover(url)` 时没给 `targetPx`（默认 0 = **按原图解码**）。289 位艺人 = 289 张大图常驻内存；专辑网格（417 张）、播放列表网格同样问题。
2. **`MutableInteractionSource` 未 `remember`**：每次重组都新建，滚动时每帧为每张卡分配对象。
3. **歌手详情页整页 `verticalScroll` 全量组合**：hero + 所有分区 + 全部专辑卡一次性建好；专辑横排是普通 `Row`（周杰伦 15 张全建）。

### 修复

- 艺人 / 专辑 / 播放列表网格封面统一 `coverUrl(..., 320)` + `targetPx = 320`
- `ArtistCircleCard` 的 `MutableInteractionSource` 提到 `remember`
- `ArtistScreen`：`verticalScroll` → **`LazyColumn`**；专辑横排 → **`LazyRow`**（惰性），并补 `onFocused → animateScrollToItem` 保证横向焦点跟随

### 真机实测（192.168.1.50，release + AOT）

| 页面 | 优化前 | 优化后 |
| --- | --- | --- |
| 艺人网格 | janky **69.05%**，中位 125ms | janky **12.17%**，中位 **16ms** |
| 歌手详情页 | janky **67.12%**，中位 81ms | janky **10.64%**，中位 **16ms** |

> 教训：`Cover(url, modifier)` 不传 `targetPx` = 按原图解码。网格封面必须显式给取图尺寸与解码尺寸。

## [未发布] — 2026-11-27 · 实验 E05：歌手页「代表专辑」接入 Apple Music 专辑介绍

### 数据层（新增 `data/AlbumIntroStore.kt`）

- 拉取服务端 `GET {BASE}/music/static/album-intros.json`（无需鉴权，97 条 / 83 条 byName）。
- 本地落盘 `filesDir/album-intros.json` + `Last-Modified`；之后带 `If-Modified-Since` 条件请求，304 或失败都用旧缓存，**不影响任何页面加载**。
- 匹配顺序严格按服务端文档：`albums[guid]` → `byName[normKey(name)]` → 都没有返回 null。
- `normKey` = NFKC → 小写 → 去所有空白，与生成端一致。
- **踩坑**：不能手动加 `Accept-Encoding: gzip`——OkHttp 只有在它自己协商时才解压，手动加会让 body 保持压缩字节、`JSONObject` 解析失败（实测报 `Value ... of type java.lang.String cannot be converted to JSONObject`）。

### 界面（歌手页「代表专辑」）

- 卡片正文由**占位文案**换成真实编辑手记；**固定 3 行截断**，与 Apple Music 参考界面一致。
- 只挑带介绍的专辑；多于两张时按 **guid 哈希**稳定取两张（确定性，重启/重装都不变）。
- 一张介绍都没有的艺人：**整块「代表专辑」不渲染**（标题、间距一起省掉，下方「专辑」分区自然上移，不留空洞）。
- 启动/登录后后台预取一次，数据后到会自动重组，不阻塞任何页面。

### 测试

- 新增 `AlbumIntroStoreTest` **12 例**：JSON 解析、全角/空白归一化、guid 优先于 byName、byName 兜底、空正文回退摘要、空正文不算有介绍、长字段名兼容、哈希选取稳定性、只取带介绍的、全无则隐藏、只有一张时显示一张。
- 全量 **77 例：75 通过 + 2 个联网冒烟跳过 + 0 失败**。

### 数据核对：查出 6 条脏数据

用 Apple Music 公开 token 逐条比对 `editorialNotes`（`fn-music-server/tools/verify_intros.py`）：

- **5 条同名串台**（正文是别人的专辑，URL 也指向错的 id）：V/Maroon 5 → Unknown Mortal Orchestra、Drive/Oh Wonder → Tiësto、Darling/西野カナ → 范晓萱、15/方大同 → 欧阳娜娜、电台 → 火星电台 III。
- 1 条空正文：日落/孙燕姿。
- 2 条版本差异（Thriller / folklore）：Apple 后来改过文案，不影响使用。

处理：
- 服务端新增 `tools/clean_intros.py`（离线规则 + `--verify` 联网复核），剔除上述 6 条：**97 → 91 条**。
- 客户端新增 `AlbumIntroStore.MIN_CARD_BODY = 60`：Apple 给单曲的一句话简介是真实数据但撑不起大卡，**保留在数据里、不进「代表专辑」**。
- 新增 3 例测试（短正文不可上卡 / 长正文可上卡 / 阈值边界）。

### 真机验证（192.168.1.50，release + AOT）

- 日志：`AlbumIntro: 已更新：97 条介绍（generated=2026-11-27 15:38:58）`。
- Ed Sheeran 页：「代表专辑」两张卡显示真实编辑手记（如《X (Deluxe Edition)》「安静有时释放有时，记忆碎片与情绪收拢成歌，"黄老板"的音乐日记本。」）。

## [未发布] — 2026-11-27 · 设置页焦点逻辑 + 卡片左右换卡整页抖动

### 设置页遥控器逻辑

- **现象**：顶栏确认进设置页后焦点还在顶栏；行间 ↑ 会跑到顶栏「主页」；返回键从内容里按一下没反应（要先按 ↑ 再按返回）。
- **根因**：① 进页面时 `PageWithNav` 把焦点放到顶栏那一项，内容不抢焦点；② 行间只有第一行挂了 `up = 顶栏`，其余行靠几何搜索，结果落到导航第一项；③ `NavBar` 的**图标项（搜索 / 设置）没有挂 `selectedFocus`**，所以「设置页按 ↑ 回顶栏」指向一个未挂到节点的 requester，焦点原地不动。
- **修复**：进入设置页 `LaunchedEffect` 延时 60ms 把焦点放到第一行「账户」；四行（账户 / 关于 / 退出登录 / 实验室）改**显式 up/down 链**（首行 ↑ 回顶栏、其余行 ↑ 回上一行）；`NavBar` 图标项改用 `focusFor(target) ?: searchFocus/settingsFocus`，把 `selectedFocus` 真正挂到节点上；实验室面板关闭后焦点还回「实验室」行。
- **结果**：确认进设置 → 焦点在「账户」；↓↓↓ → 实验室；↑↑↑↑ → 顶栏「设置」；内容里按返回 → 顶栏「设置」→ 再按 → 首页。

### 卡片左右换卡时整页上下抖一次

- **现象**：资料库专辑页 / 新发现页 / 首页「最近播放」「最新发行」行里左右换卡，整个画面上下抖一下。
- **根因**：① 聚焦放大写在**焦点节点自身**（`MediaCard` / `HeroCardView` / `FocusableSurface` / `GridAlbumCard`），`LayoutCoordinates.boundsInRoot()` 带上了缩放 → 焦点系统的 bringIntoView 按放大后的包围盒滚动父容器（实测多滚 48~55px）；② 首页的分区锚点动画（`focusSection`）与这次系统滚动抢同一个 `pageScroll`，于是「先被系统推上去、再被锚点拉回来」= 一次抖动。
- **修复**：放大改用「外层焦点节点（bounds 不变）+ 内层缩放层」；首页用 `LocalBringIntoViewSpec` 把焦点自动滚动距离固定为 0（纵向只由分区锚点、横向只由 `revealCard` 控制）。
- **结果**：真机逐帧记录 `pageScroll`：首页换卡从「603 → 657 → 603」变为**恒为 603**；资料库/新发现网格换卡不再纵向滚动（未聚焦卡顶边恒定）。

### 真机验证（release + AOT，`192.168.1.50`）

用例见 `docs/qa-device.md` 阶段二十九（DA / DB）；规范见 `docs/design-spec.md` §5.1 / §10。

## [未发布] — 2026-11-26 晚 · 资料库默认「最近添加」+ 详情页返回上一级

### 顶栏进资料库默认「最近添加」

- **现象**：从顶栏选「资料库」默认落在「专辑」；且离开再回来会回到默认节，而不是离开前那一节。
- **修复**：资料库分区从页面 `remember` 提到 `AppViewModel.librarySection`（0 = 最近添加），`selectNav(Library)` / `open(Library)` 重置为「最近添加」，详情页返回时保留原分区。

### 专辑 / 歌手 / 歌单：返回键一次只退一级

- **现象**：从资料库下一级（专辑 / 歌手 / 歌单）按一次返回直接回首页；例如资料库 → 专辑 →（查看歌手）→ 歌手页，返回跳首页。
- **根因**：`AppRoot` 的 `BackHandler` 一律 `closeOverlay()`（`overlay = null` + 回首页），详情页没有「上一级」概念。
- **修复**：`AppViewModel` 新增 `detailBackStack`（`ArrayDeque<Overlay?>`，栈底可为 `null` = 首页）；`openAlbum/openArtist/openPlaylist` 走 `openDetail()` 压栈，新增 `back()`：详情页退一级、根级页才回首页。顶栏换页（`selectNav` / `open`）与登录/登出时清栈。
- **焦点**：从资料库打开详情页时记 `libraryFocusKey`；返回资料库后（`LaunchedEffect` 里滚到该卡再 `requestFocus`）焦点回到刚才那张卡，与「双击回顶栏」区分开。
- **双击返回**：`jumpToTopNav()` 先一路退到最近的带顶栏页面，再让该页把焦点放到顶栏；同时**无条件清空 `libraryFocusKey`**，避免还原协程在顶栏聚焦之后又把焦点抢回卡片（两次按键几乎同时到达时最明显）。

### 真机验证（release + AOT，`192.168.1.50`）

- 资料库默认「最近添加」；返回：专辑 → 资料库（原分区 + 原卡片聚焦）→ 左栏 → 顶栏 → 首页四层逐级退；歌单返回原「播放列表」节；歌手 → 专辑 → 资料库；新发现 → 专辑 → 新发现；首页 → 专辑 → 首页。
- 连按两下返回（`input keyevent 4 4`）：专辑页 → 顶栏「资料库」（白滑块在资料库，内容无卡片聚焦），再按一下回首页。
- 用例见 `docs/qa-device.md` 阶段二十八（CA / CB / CC），规范见 `docs/design-spec.md` §5.1。

## [未发布] — 2026-11-26 · 播放界面不重绘修复（切歌封面 / 歌词串行）+ 歌手页专辑放大与年份排序

### 播放中界面不重绘：切歌后封面与歌词不跟随

- **现象**：从首页「喜爱歌曲」开始播放，切到下一首时封面仍是上一首；约一分钟后歌词出现「串行」（两段歌词唱完上半段，下半段直接隐藏跳到下一句）。
- **根因**：**播放中应用不主动出帧**——`dumpsys gfxinfo` 实测播放中 8 秒帧数增长为 0，按一下遥控器才重绘。切歌时数据（`queue`/`index`/歌词）已经更新，但界面没有重绘，看起来像「封面 / 歌词没更新」；一旦按键，累积的进度一次性跳到最新状态，表现为歌词跳句。
- **修复**：把「封面加载期间保持出帧」的机制扩展到**播放中**——`KeepFramesWhileCoversLoading(alsoWhile = vm.player.isPlaying)`（`AppRoot` 传入播放状态）。实测：播放中 10 秒帧数 +514（修复前 +0）；自动切歌时封面 / 歌名 / 歌手 / 歌词同步更新；连续播放 3 分钟歌词正常推进、不串行。

### 歌词：行级 LRC 不再伪装成逐字行

- **现象**：歌词一句一句整行推进、长句不换行（如「刚才吻了你一下你也喜欢对吗」挤成一行）。
- **根因**：`PlayerLyrics.toSyncedLyrics()` 把**没有逐字时间轴的行级 LRC**也建造成「单 syllable 的 `KaraokeLine`」，组件按「整句是一个逐字单元」推进，长句不参与换行、整句到点才一起推进。
- **修复**：无逐字的行改用 `SyncedLine`（整句显示、按宽度自动换行、整句推进），有逐字（在线 YRC）仍用 `KaraokeLine`——与回声台 `LyricsSdk` 的数据规则一致（行级 → `SyncedLine`，逐字 → `KaraokeLine`）。实测：0:04 / 0:30 / 0:54 / 2:48 四个时间点歌词均正常换行、逐句推进。

### 封面组件：换 URL 后不重新加载（切歌后主播放页仍显示上一首封面）

- **现象**：切到下一首后，播放列表（队列封面流）里显示正确，但回到带歌词的主播放页仍是**上一首**的封面。
- **根因**：`Cover` 里 `produceState(initialValue, url, targetPx)` 在 URL 变化时会重启协程，但 `value` 仍保留**上一张图**（非 null），而代码用 `if (value == null)` 守卫加载 → 新 URL 永远不会去加载。队列里每一项是独立的 `Cover` 实例（各自首次组合），所以只有主播放页这类「同一实例换 URL」的地方出问题。
- **修复**：去掉该守卫，每次重启都按当前 URL 重新解析（先查内存缓存、没有再下载），并保留「拿到图后等一帧」的兜底；`rememberArtworkAmbience` 已确认无同类问题。

### 外语歌译文：原文为主、译文作小字辅助

- **现象**：播放外语歌（带翻译）时看起来「只滚动译文」——正文显示的是中文译文。
- **根因**：飞牛服务端对带翻译的歌词会把译文作为**同时间戳的第二行**返回（实测 `라일락`）：
  `[00:08.13]나리는 꽃가루에 눈이 따끔해 (아야)` + `[00:08.13]纷飞的花粉迷眼（啊呀）`。
  客户端把两行都当成正文行，播放到该时刻「当前行」立刻切到译文行，原文被挤掉。
- **修复**：`FnApi.parseLrc` 把**同时间戳的连续行**合并为「原文 + 译文」；译文样式改为 18sp
  （主歌词 88sp 的约 1/5）、字重 400，颜色沿用组件自带的 0.62 透明度（比正文发灰），
  **不参与逐字填充与高亮**，位置在原文正下方。
- **验证**：Robolectric 截图核对（英文原文大字 + 中文译文小字灰色）；新增单测
  `LrcParserTest.mergesSameTimestampTranslationLines`。

### 歌手页「专辑」横排

- 封面卡聚焦放大 **1.06×**（只改绘制不改布局槽，与资料库网格一致，横排留出余量避免裁切）。
- 按**发行年份从近到远**排列；无年份的放最后，同年按发行日期降序。

### 尚未完成

- **回声台播放页整体复用**（用户建议）：本轮只对齐了歌词的**数据规则**，播放页仍是本项目实现（回声台 `PlayerScreen` 约 2500 行，带资源连续性与平滑进度，建议单独立项评估）。
- 歌手页专辑放大的真机截图对比未做。

## [未发布] — 2026-11-25 · 歌手页改版 + 资料库歌手/专辑排序

### 歌手页（按标注示例图改版）

- hero 区保持（满幅人像先用圆形头像那张替代）；分区改为：**最新发行 | 歌曲排行（2×2）** → 热门歌曲横排 → **代表专辑（两张大卡）** → 专辑横排；**移除「音乐视频」**。
- 「最新发行」560×265 大卡（封面 255 + 半透明浅色面板：日期 / 专辑名 / 「N 首歌曲可供聆听」），取**发行日期最近**的专辑。
- 「歌曲排行」按**收听次数**排序（服务端 `track_play` 播放历史计数，无记录保持原序）；卡 580×124（封面 124 + 歌名 / 专辑 · 歌手）。
- 「代表专辑」两张 1210×600 大卡（左封面 + 浅色面板：名称 / 年份 / 简介），取**本机收听次数最多的两张专辑**（`PlayStats.albumCounts`，无记录退回最近发行）；**简介是占位文案**（3 段模板按专辑散列取用），待接入数据源。
- 数据：`AppViewModel.artistRankedTracks()`（播放历史计数排序）、`topListenedAlbums()`；修复服务端缺失发行日期返回字符串 `"null"` 被当最大值排序的 bug（排序与显示均按空处理）。

### 资料库排序（服务端原生 sort）

- **艺人页排序**：按歌手名 / 按歌曲数 / 按专辑数 × 升序 / 降序，走 `/artist/list` 的 `sort`（`name|trackCount|albumCount,asc|desc`，两个方向都原生生效）；艺人改为分页取全量（302 位，原只取 200）。
- **专辑页排序**：按更新日期 / 按发行年份 / 按专辑名 / 按歌手名 / 按歌曲数 × 升序 / 降序；`newTrackAddedAt|name|artistName|trackCount` 走服务端，**发行年份服务端无排序键**（`releaseDate`/`year` 回退默认）由客户端排（无年份排最后）；专辑分页取全量（439 张）。默认顺序改为「按更新日期 · 降序」。
- 两页均加标题 + 数量 + 右上角排序按钮（`sort_menu` 图标 + 灰圆底），菜单样式与歌曲页一致；「最近添加」不变。

## [未发布] — 2026-11-25 · 双击返回键回顶部导航栏 + 冷启动封面修复 + 首页喜爱歌曲直放

### 双击返回键 → 回顶部导航栏（播放页除外）

- 根节点检测：两次返回键按下间隔 ≤400ms 判定双击，第二次按下连同抬起被吃掉，焦点跳顶栏（长按连发按 downTime 排除）。单击返回**零延迟不变**。
- 有顶栏的页面（首页 / 资料库 / 新发现 / 搜索 / 设置 / 正在播放空态）：留在本页、焦点到顶栏项（首页顺带滚回顶部）；无顶栏整页（专辑 / 歌手 / 歌单 / 队列 / 登录）：关闭回上一层，落点是顶栏。
- **单击返回分层**（新发现 / 搜索 / 设置 / 正在播放空态）：内容里按返回先回顶栏、顶栏上才关闭——保证双击留在本页，也符合「返回键逐层退回上一级」；资料库三层返回不变。

### 冷启动封面不显示修复

- 现象：冷启动后第三/四张大卡与底部行封面灰块，按一下遥控器才全部出现。诊断：封面已下载解码但**应用不再出帧**（gfxinfo 总帧数停在 7；按一键才重绘）——小米电视无输入事件不主动重绘。
- 改法：`CoverLoader.pending` 计数 + `KeepFramesWhileCoversLoading()`：封面加载期间跑 16ms 无限动画保持出帧，加载完 400ms 后自动停（idle 实测 0 帧，无空转耗电）。

### 首页「喜爱歌曲」卡

- 点击从「跳资料库收藏页」改为**直接播放星标歌曲**（空列表时不动作）。

### 专辑页细节

- 进入专辑页焦点默认落在**「播放」按钮**（原为第一首歌）。
- 左侧大封面在曲目滚动时**固定原位**（偏移量抵消滚动），只有滚到「更多作品」才整体上移——单滚动容器 + 补偿偏移，无嵌套滚动。
- 底部「更多<歌手>的作品」改横跨全宽（左缘 80，间距 40），进入本页时随机打乱一次；聚焦封面放大 1.15×、文字下移 24dp。

## [未发布] — 2026-11-25 · 播放时屏幕常亮 + 帧率复测与构建流程要点

### 播放时保持屏幕常亮

- 只要歌曲在播放，窗口保持 `KEEP_SCREEN_ON`（歌词/进度一直可见）；暂停/停止即交还系统超时（本机 60 分钟）。真机循环验证：播放→标志在、暂停→消失、恢复→回来。

### 帧率复测（release + AOT，阶段二十六）

- **流程要点：`adb install -r` 会冲掉 AOT，装完必须 `cmd package compile -m speed -f cn.fnnas.fnmusictv`**——不执行时首页 janky 45~63%（解释执行），补编译后回到 13~18% / 帧间隔中位 16.7ms。
- 基线（与阶段二十四持平）：顶栏 13%、大卡 17.8%、换行 15.4% janky；idle 0 帧；播放页动画段 16.7ms/帧。
- 待优化（实验分支候选）：专辑页连续滚动 46~52% janky（整页重绘，建议改 Lazy 组合 + 封面固定层）；歌手页滚动 31%（两段过场 12fps）；资料库网格跨行时新封面解码卡 66~83ms（建议预取）。
- 补充测量脚本 `_work/tv/tv_perf_extra.py`（artist / album / libgrid / libmenu 场景）。

### 已知缺口

- 遥控器多媒体键（播放/暂停 keycode 85）不生效——未接 MediaSession。

## [未发布] — 2026-11-25 · 专辑页滚动抖动修复 + 在线逐字歌词 / 歌词辉光

### 专辑页：左侧大封面不再抖动

用户反馈「遥控器滚到专辑页底部时，左侧封面上下抖动」。根因是**两层嵌套纵向滚动**：外层页面 `verticalScroll`（为了露出底部「更多作品」）+ 右侧曲目列内层 `verticalScroll`；焦点在底部曲目上下移动时，两层滚动会同时响应 `bringIntoView`，封面被反复轻推。

改法（参考「回声台」专辑页 `TrackCollection` 的结构）：整页只留**一个**滚动容器——右侧 `LazyColumn`（表头 → 曲目 → 版权信息 → 更多作品），左列封面固定 (80,80) 不参与滚动。视觉数值不变；「更多作品」行移入右列（宽度 1016，可横向滚动）。顺带把曲目行改成 `itemsIndexed`，长专辑不再一次性组合全部行。

### 在线逐字歌词 + 辉光

- 新增 `data/OnlineLyrics.kt`：网易云 `api/search/get/web` 搜歌（标题/歌手/时长打分，阈值 5 分）+ `api/song/lyric?yv=1` 取 **YRC**（`[行开始,行时长](词开始,词时长,0)词…`），内存缓存 24 首；任何一步失败都返回 null，退回服务端行级 LRC。
- 模型：`LyricLine` 增加 `words: List<LyricWord>`（默认空，旧数据/服务端 LRC 不受影响）。
- 播放页 `PlayerLyrics`：有逐字时间轴时按**字**填充（`filledCharsForWords` 把词时间折算成文本偏移，再映射到行内 x，支持换行）；当前行已唱部分叠一层白色阴影作**辉光**（blur 10、只在「正在唱」时绘制，整行唱完即停，避免电视 GPU 掉帧）。
- 真机数据：逐字歌词加载成功（如「童话」「Right Here Waiting」worded=true）；播放页 594 帧/10s（59.4fps）、jank 2.4%（未加辉光时 600 帧 / 0.5%），GPU p50 23ms。
- 参考项目「回声台」已装到电视（`com.fnmusic.tv.debug`）并登录同 NAS，播放页/专辑页可直接对照。


### 同日追加：歌词渲染直接使用回声台同款组件（译文行 + 逐字弹跳辉光）

- **实现方式**：把回声台 vendored 的 `accompanist-lyrics-ui`（Apache-2.0，12 个文件、2489 行）原样引入本项目（`app/src/main/java/com/mocharealm/...`，许可证与来源见 `fnmusictv/third_party/accompanist-lyrics-ui/`），并加 `com.mocharealm.accompanist:lyrics-core:0.4.7` 依赖；`PlayerLyrics` 只做数据映射与参数配置。
- **参数按 960dp→1920px 换算**（回声台 density=2、本项目 1dp=1px）：主歌词 88sp/102sp Bold、和声 66sp/78sp、译文 30sp/35sp（字重 440）、行块上下 28dp、offset/keepAliveZone=0、隐藏已唱行、关模糊、SrcOver。
- **歌词字体改为系统字体**（回声台歌词不指定 fontFamily）：行距从 PingFang 的 120px 回到 107px，与回声台一致。
- **译文行**：网易云 `tlyric` LRC 按开始时间 ±1.5s 与 YRC 行一对一对齐，渲染在当前行下方（0.62 白）。
- **非当前行亮度对齐实测**：未唱/非当前行 0.4 白、按距离再乘 1.0/0.65/0.5；实测相邻行 123、再远 62（回声台 120/77），当前行译文 165（回声台 161）。
- **修复两段式歌词的列表错位**：歌词先到行级 LRC、后升级为在线 YRC 时，`LazyColumn` 会沿用旧滚动位置 → 歌词区空白/错位；`PlayerLyrics` 用 `key(synced)` 重建 + 新增 `lyricsLoading`（显示「歌词加载中」）。
- 真机对照：同一台电视上回声台（`com.fnmusic.tv.debug`）与本项目播放页，歌词起始 x≈820、当前行字形顶≈470~480、译文在其下 ~26px、行距 107，逐字填充与「弹一下」辉光一致。

### 文档

- `docs/qa-device.md` 阶段二十五；`docs/design-spec.md` 歌词与专辑页滚动说明；`README.md` 未实现项与交付表。


## [未发布] — 2026-11-25 · 真机帧率优化：改用 release 构建（AOT）+ 递归重组修复

在真机（小米电视 S Mini LED 85"，Android 14，1920×1080@60Hz，IP 192.168.1.50）上实测发现：**此前交付/测试的 APK 是 debug 构建**（`DEBUGGABLE` → ART 解释器 + JIT），遥控器操作只有 8~13fps、100% 掉帧；改成 release 构建并 AOT（`cmd package compile -m speed`）后回到 60fps。这是本轮最大的性能问题。

### 构建与安装

- 在 NAS（Linux）上搭起出包链路：JDK 21（Temurin 镜像）+ Gradle 8.14 + Android SDK platform 36 / build-tools 35+36 + platform-tools（`dl.google.com` 不可达，全部走腾讯/华为镜像；`-Pandroid.builder.sdkDownload=false` 阻止 AGP 联网检查）；
- release 用 `apksigner` 签名（keystore 放工作区 `tools/`，**不入库**）；升级安装后执行 `cmd package compile -m speed -f cn.fnnas.fnmusictv` → `status=speed`；
- 新 APK：`dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（release 签名，与旧 debug 包**签名不同**，覆盖安装前需 `adb uninstall`）。

### 代码（不改变任何版式数值）

- `ui/components/NavBar.kt`：新增 `NavPill`，滑块的宽度在 measure 阶段读、位置在 placement 阶段读、透明度在 draw 阶段读（`Layout` + `offset{}` + `graphicsLayer`）——240ms 平移动画不再每帧重组整个 NavBar（6 个文字项 + 2 个图标项）；
- `ui/screens/HomeContent.kt`：`navAlpha` 改为 `graphicsLayer` 内读取、`pageScroll.value < 40` 收敛为 `derivedStateOf`——页面滚动与顶栏淡入淡出不再每帧重组整页（首页 60+ 张卡片）；
- `data/CoverLoader.kt`（实现参考「回声台」的 `ArtworkBitmapCache`，只借鉴做法）：
  - 缓存键改成 `(url, targetPx)`，同一张封面按用途取不同分辨率；解码按目标长边 `inSampleSize` 降采样（卡片 480、列表缩略图 160、播放页 640），首页 47 张封面不再按 640×572 全尺寸解码；
  - 同一 key 的并发请求合并成一个 `Deferred`（首页两行会出现同一张封面）；
  - 下载/解码并发限 4；拿到图后 `withFrameNanos {}` 显式等一帧，修掉「封面已下载完却不重绘、随便按一下遥控器才全部出现」（本机 vsync 时间戳异常，logcat 有 `Frame time is ... in the future`）。

### 真机结果（SurfaceFlinger 实际出帧 + `dumpsys gfxinfo`）

| 场景 | debug 构建 | release + AOT（本轮） |
| --- | --- | --- |
| 冷启动 | 2109ms | 679~831ms |
| 顶栏左右切换 | 帧间隔 100~117ms、100% 卡顿 | 16.7ms/帧、jank 17.4% |
| 首页大卡左右 | 42~117ms/帧、87.5% | 16.7ms/帧、jank 20.5% |
| 首页按 ↓ 换行 | 108~133ms/帧、100% | 16.7ms/帧、jank 12.8% |
| 播放页（歌词/进度连续动画） | 45.9fps、26.6% | 60.0fps、0.5% |
| 首页静置 10s | — | 0 帧（无后台重绘） |

> 剩下的 12~20% jank 主要是 `adb shell input keyevent` 每次新起进程带来的系统侧抖动（播放页这类无输入的连续动画 jank 只有 0.5%）。

### 文档

- `docs/qa-device.md` 阶段二十四（帧率测试方法与数据）；`.dsh-handoff/handoff-session-tv-perf.md`（构建/签名/测量工具与踩坑）。


## [未发布] — 2026-11-25 · 新增上机调试准备文档

- 新增 `docs/device-migration.md`：迁内网 + 电视真机调试的准备工作（NAS 地址/端口/明文 HTTP、构建机与离线依赖、签名现状、小米电视开发者选项与 U 盘/adb 两种安装、遥控器按键对照、逐页走查顺序、logcat 抓取、内网安全、验收 Checklist、命令速查）；
- 文档里明确记录了当前「只有 debug 签名」「设置页实验室面板 Y-03 未验证」「按添加日期排序的 createdAt 依赖」等待办。


## [未发布] — 2026-11-24 · 设置页精简 + 新增实验室

- 设置页只留「账户 / 关于 / 退出登录」，并按分组标题排布：账户 → 通用（关于、退出登录）→ 实验室 → 行「实验室」；
- 新增 `LabPanel` 占位面板：两条实验开关（卡片聚焦动效 2.0 / 歌词平滑滚动），返回键关闭，打开时焦点落第一行；
- 修设置页焦点入口：`SettingsRow` 支持 `requester` / `upFocus`，账户行挂 `LocalPageFocus`（顶栏「设置」按 ↓ 现在能进列表）。
- 说明：测试过程中按到了「退出登录」，模拟器会话被清空且未保存密码，面板交互（Y-03）待登录后复测；59 例单测已跑（见下）。


## [未发布] — 2026-11-24 · 新发现第一排卡片聚焦被裁

- 根因：`AlbumGrid` 的 `LazyVerticalGrid` 按自身边界裁剪，第一排卡片聚焦放大（绘制缩放）后顶部被切；
- 修法：`AlbumGrid` 加 `topReserve = 24`，`contentPadding(top = topPadding + 24)`（网格不位移）——卡片比网格边界低 24px，放大那 13px/边 完全落在网格内部；首版「网格 offset 上移」在实机上仍被上层容器裁 1~2px，已弃用；
- 验证：真机 X-01～X-03（qa-device 阶段二十二），`new-discover-clip-01.png`；59 例单测全绿。


## [未发布] — 2026-11-24 · 新发现页 ↓ 进不了网格

用户报：顶栏「新发现」按 ↓ 选不了卡。

- 根因：`PageWithNav` 的顶栏 `downFocus = LocalPageFocus`，但「新发现」页的 `AlbumGrid` 只接了 `upFocus`，从未把 `LocalPageFocus` 挂到卡片上 → ↓ 没有落点；
- 修法：`ui/screens/Grids.kt` 的 `AlbumGrid` 增加 `firstFocus`（挂第 0 张卡），`ui/screens/LibraryScreen.kt` 的 `NewScreen` 传 `LocalPageFocus.current`；仍不自动抢焦点，进页面焦点留在顶栏。
- 验证：真机 W-01～W-03（qa-device 阶段二十一），`new-down-01.png` 为 ↓ 后首卡聚焦态；59 例单测全绿。


## [未发布] — 2026-11-24 · 播放页封面圆角 32 → 16

用户给了「目前 vs 参考图」的对照（第二次是把参考图半透明叠在我们截图上），指出封面圆角与参考图不一致。多轮收敛：32 → 40 → 36 → **16**（用户用参考图半透明叠图对比，最终按参考图 480 宽封面 / 圆角 13 ≈ 583 宽封面 16 折算）。

- `PlayerMetrics.COVER_RADIUS` 最终 **16f**（`ui/player/PlayerStyle.kt`，一个常量同时作用于播放页主封面与队列封面流）；
- 32 原本按回声台源码 `Rounded 16dp` 折算（回声台偏差为 0）；本轮按用户给的参考图比例重定。

### 测试

- 真机 1920×1080：同区域 3× 放大对照 `player-radius-32.png` / `player-radius-16.png`；队列封面流同步；59 例单测全绿（qa-device 阶段二十 V-01～V-03）。

### 文档

- `docs/design-spec.md` §8 封面 / 队列封面流行；`docs/player-echo-parity.md` 封面行加注；`docs/qa-device.md` 阶段二十；`README.md` 截图清单。


## [未发布] — 2026-11-24 · 资料库专辑网格：第一排聚焦不再被裁切

用户报：资料库 → 专辑，选中第一排专辑时卡片上方被裁掉一截。

**根因**：`GridAlbumCard` 聚焦放大 1.06× 是绘制缩放（`graphicsLayer`），布局槽不变；`LazyVerticalGrid` 按自身边界裁剪，而第一排正贴网格顶边（159），放大后向上外扩约 10px 被切掉（第一列/最后一列同样被左右切）。

### 变更

- `ui/screens/LibraryScreen.kt` `AlbumCatalog`：网格外框改成 `padding(start 59, end 68, top 141)`，网格内加 `contentPadding(start/end 10, top/bottom 18)`——卡片位置仍是 (439,159)，但网格边界比卡片早 18px / 10px，放大那一圈有地方画（与首页「行内预留」同一手法）；「最近添加」复用同一组件，一并修好。

### 测试

- 真机 1920×1080：专辑第一排第一张聚焦时封面顶边 159 → 147、完整可见（`album-clip-01-first-row.png`）；最近添加同样（`album-clip-02-recent.png`）；未聚焦布局不变；59 例单测全绿（qa-device 阶段十九 U-01～U-03）。

### 文档

- `docs/design-spec.md` §5 专辑网格行（聚焦余量说明）；`docs/qa-device.md` 新增阶段十九；`README.md` 截图清单更新。


## [未发布] — 2026-11-24 · 资料库「歌曲」：删除多余图标，右上角改成排序菜单（对齐时长列）

用户要求：歌曲页右上角两个图标里删掉右边那个（升/降序），把三横线按钮移到右侧、与下面歌曲时长右缘对齐，实现排序——排序项照飞牛音乐服务端已有的（图二：按添加日期 / 按歌曲名、升序 / 降序），图标换成 `am素材/图标素材/排序菜单-渐短.png`，灰圆底不变。

### 变更

- `ui/screens/LibraryScreen.kt` `SongCatalog`：表头只留**一个** 52 灰圆按钮，图标 `res/drawable-nodpi/sort_menu.png`（= `排序菜单-渐短.png`，26dp、按状态着色）；表头行右内边距 24，按钮右缘与 `SongRow` 的时长列右缘对齐；原 `SortArrows` 图标删除；
- 新增排序面板 `SortMenuPanel` / `SortMenuRow`：宽 360、深色 `#F21C1C1E` 圆角 18，**按添加日期 / 按歌曲名**（分隔线）**升序 / 降序**，左侧勾选列、聚焦行白胶囊；`OK` 立即生效且菜单保持打开、勾选实时更新；`返回` 关闭并还焦点给按钮（页面根节点 `onPreviewKeyEvent` 先判排序菜单，避免被当成「内容 → 左栏」）；
- 焦点：第一首 ↑ → 排序按钮 → 再 ↑ 才回顶栏；按钮 ↓ → 列表第一首；
- 数据：`MusicRepo.allTracks(sort)` 透传 `/track/list` 的 `sort`（服务端支持 `title,asc` / `createdAt,desc`，见 docs/api.md）并按 sort 分别缓存；`AppViewModel.setSongSort(field, asc)`：按添加日期用服务端 `createdAt,desc`（升序 = 反转）、按歌曲名用 `title,asc` 打底 + 中文 `Collator` 保证拼音序（降序 = 反转）；`loadLibrary` 走同一套排序。

### 测试

- 真机 1920×1080 T-01～T-05（qa-device 阶段十八）：按钮对齐/换图标、↑ 可达、菜单勾选、按歌曲名升降序、按添加日期升序、返回关菜单；59 例单测全绿。

### 文档

- `docs/design-spec.md` §5 歌曲页标题 / 新增「歌曲排序菜单」两行、§5.1 增加「歌曲页排序按钮」焦点规则；
- `docs/qa-device.md` 新增阶段十八（T-01～T-05）；`README.md` §3 资料库行；证据图 `sort-01～04`。


## [未发布] — 2026-11-24 · 首页大卡 3 / 4：文字色自适应（亮底深灰 / 暗底白，WCAG AA）

用户反馈：第 3 张「更多<歌手>的作品」和第 4 张「<歌手>与类似艺人」的文字可读性太差——背板/背景来自封面取色，浅粉、浅米、浅蓝这类高亮底上固定白字直接糊掉。

### 变更

- 新增 `ui/components/TextContrast.kt`：WCAG 相对亮度 / 对比度、`inkFor()`（深灰 `#222222` ↔ 白，取对比度更高者）、`fitStops()`（< 4.5:1 时把渐变两端一起朝远离墨色方向推，12%/档、最多 6 档，只动明度不动色相）、`inkShadow()`（同色 α0.16 极淡投影）；
- `Cards.kt` 的 `CoverPanelCard`（卡 3）与 `ArtistsCard`（卡 4）：取**文字所在区域**的背景色（渐变 75% / 85% 处）→ 选墨色 → 必要时微调背板明度 → 三段文字统一用该墨色并加极淡同色阴影；
- 卡 4 的「{歌手}参与的作品」不再固定 `#7FE0FA`，与标题同色；**头像取色渐变的设计保留**（只按需调整明度）。

### 测试

- 新增 `TextContrastTest` 6 例（亮度极值 / 浅底选深灰 / 深底选白 / 中灰被推到 AA / 渐变两端同时达标 / mix 插值），全套 **59 例全绿**；
- 真机 1920×1080：浅底例背板 `(196,197,162)` → 深灰字 **8.98:1**（旧白字 1.77:1）；深底例 `(2,0,0)` → 白字 **20.95:1**（qa-device 阶段十七 S-01～S-05）。

### 文档

- `docs/design-spec.md` §4 两行改写 + 新增「4.1 大卡 3 / 4 的文字色」；`docs/qa-device.md` 新增阶段十七；`README.md` §3 首页行与 §5 测试表（59 例）；证据图 `home-contrast-01～03`。


## [未发布] — 2026-11-24 · 搜索页：出结果后按 ↓ 进第一张结果卡

用户报：搜索出结果后，按 ↓ 不能移动到目标卡片。

### 根因

搜索框是 `AndroidView` 里的真实 `EditText`，不是 Compose 焦点节点：`DPAD_DOWN` 不被它消费 → 冒泡回 Compose → 由**几何搜索**从「最后一次 Compose 焦点」往下找最近元素。输入框宽 900、横跨前两张卡，落点算出来是正下方**中间那张**（实测落到第 2 张「Lover」、跳过第 1 张）；输入法显示时 ↓ 还会先被 IME 吃掉。

### 变更（`ui/screens/SearchScreen.kt`）

- `EditText.setOnKeyListener` 显式截 `KEYCODE_DPAD_DOWN`（有结果时）→ `requestFocus(结果首卡)` 并消费按键；
- 新增 `firstResultFocus`，挂到**第一个非空节的第一张卡**（歌手 → 专辑 → 歌曲，与渲染顺序一致）；
- 结果行上下留 24 / 10 的余量：卡片聚焦放大 1.12× 后不再压住上面的分区标题、也不与下一节标题贴在一起。

### 测试

- 真机（1920×1080，adb 按键）R-01～R-05：↓ 落到「专辑」第一张（`search-01-down-first-card.png`）；行内 → 后 ↓ 落到「歌曲」同一列（`search-02-down-tracks.png`）；53 例单测全绿。

### 文档

- `docs/qa-device.md` 新增「阶段十六」（第 17 节，R-01～R-05）；
- `README.md` §3 搜索行；`docs/design-spec.md` §12「搜索页焦点」一行。


## [未发布] — 2026-11-24 · 顶栏改为「镂空大胶囊」；投影只加在白色焦点滑块上（并按参考图加强）

按用户给的参考图：顶栏不再是实心条，而是**一枚大镂空胶囊把控件圈住**——胶囊描边 `#343436`，胶囊内侧的底色与页面底色一致（`#28282A`）。追加澄清：**阴影不加在大胶囊上，而是加在左右横移的白色小胶囊（焦点滑块）上**；再追加：滑块阴影要**像参考图那样明显**。

### 变更（`ui/components/NavBar.kt`）

- 大胶囊：去掉实心底 `#2A2A2C`，改为 **内填 `Palette.Bg`（`#282829` = 页面底色）+ 2px 描边 `#343436`**（`NavOutline`），内边距 12 → **15**（滑块距描边 ≈ 8，与滑块上下留 8 一致；项位置相对屏幕不变）；**大胶囊自身没有任何投影**；
- 白色滑块：从「`drawBehind` 画圆角矩形」改成**真实节点**（`offset` + 随焦点 240ms 动画的宽高），投影 = `shadow(elevation = 6, CircleShape, clip = false, 黑)` + **12 层手绘柔光**（每层向外 2px、上扩 0.2× / 下扩 1.4×、每层 2.2% 黑）；
  先做过一版满强度（elevation 16 + 4.5%×12，滑块下方深到 23），按用户要求**削到约 50%**——现在滑块下方 `230 → 26 → 28 → … → 40`（约 30px 衰减完），只留"浮起来一点"的立体感；
- 结构修正：胶囊底色/描边改为 `drawRoundRect` 手绘、**不再 `clip` 子项**（否则滑块阴影被胶囊边裁掉）；胶囊内部行**不能** `fillMaxWidth`（会把 wrap-content 的胶囊拉成整屏宽），改为固定高度 + 左右 15 内边距；
- 其余（单一焦点滑块、宽度随文字、当前页只用白字、滚动淡出）不变。

### 测试

- 53 个用例全绿；真机（1920×1080）逐条 Q-01～Q-03（qa-device §13.5）；放大图 `nav-capsule-pill-zoom.png`。

### 文档

- `docs/design-spec.md` §1 色彩表「导航栏底」、§3 导航栏表（容器 / 「立体感」= 只给滑块 + 12 层柔光）；
- `docs/qa-device.md` 阶段十二新增 §13.5（Q-01～Q-03）；
- `README.md` §3 首页行；证据图 `nav-capsule-home` / `nav-capsule-new` / `nav-capsule-library` / `nav-capsule-faded` / `nav-capsule-pill-zoom`。


## [未发布] — 2026-11-24 · 资料库：← 回「该节」左栏项 + 返回键三层退（内容 → 左栏 → 顶栏）

用户反馈：左栏停在「艺人」按 → 能进艺人网格，但**按 ← 却落到左栏「歌曲」**；期望「从哪个菜单入口进去，←/返回就回那一项；内容里按一次返回回左栏，再按回顶栏」。

### 变更（`ui/screens/LibraryScreen.kt`）

- **根因**：网格卡没有显式 `left`，← 靠几何搜索——从艺人卡往左找，坐标最近的是左栏下方的「歌曲」，不是「艺人」；
- **修法**：左栏 5 项的 `FocusRequester` 上提到 `LibraryScreen`（首项「最近添加」继续复用 `LocalPageFocus`，它是顶栏 ↓ 的落点），每节内容拿 `leftFocus = railTargetOf(section)`——网格**只给第一列**挂 `left`（二～四列仍「← 到左边一张卡」），歌曲列表**每行**都挂；
- **返回键分层**：内容 → 所属左栏项 → 顶栏「资料库」 → 关资料库回首页（最后一层仍由 `AppRoot` 处理）；卡片 MENU 菜单打开时返回**只关菜单**并把焦点还给该节首张卡；
- **实现方式**：页面根节点 `onPreviewKeyEvent` 消费 `Key.Back`（连同随后的 KeyUp）。先用 `BackHandler` 实现时，内容/左栏两层正常、**菜单那层永远不触发**（logcat 证明按键到了 Compose 根节点但 `OnBackPressed` 不回调），改用 preview 后三场景全部正常，与登录页「不依赖 BackHandler」的结论一致。

### 测试

- 53 个用例全绿。真机（1920×1080，adb 按键）逐条：P-01～P-09（qa-device 阶段十五）；
- 像素级旁证：`lib-back-04/05` 与进入前 `lib-back-02` **哈希一致**（说明 ← 与返回都精确回到「艺人」）；再按 ↓ 切到「专辑」节反证焦点在左栏。

### 文档

- `docs/design-spec.md` §5 新增「5.1 焦点与返回」、§12 新增「按 ← 回左栏」「返回键分层（资料库）」两行；
- `docs/qa-device.md` 新增「阶段十五」（第 16 节，P-01～P-09），结论补一条；
- `docs/roadmap.md`、`README.md` 同步；`dist/screenshots/device/` 新增 10 张 `lib-back-*` 证据图。

### 补充（同轮复验后）：左栏「歌曲」按 OK 没反应 / 歌曲列表看不出焦点

用户复验再报两条：①左栏停在「歌曲」按 →/OK「不能选择歌曲」；②歌曲列表里按 ↑ 直接回顶栏，「像还在左栏」。根因同一个：**歌曲行原来只有标题从 `#EDEDED` 变白色 Medium**，1255 行里几乎看不出选中；按 → 其实已进列表、按 ↑ 其实是「列表第一首 → 顶栏」。左栏 OK 也只是「再选一次同一节」，无任何反应。

- **歌曲行加明显焦点态**（`SongRow`）：整行 68 高、圆角 12 的高亮条 `#3E3E3E` + 封面上播放三角 + 标题白色 Medium + 歌手/时长提亮；与专辑页/歌单页曲目行 `TrackListRow` 同一套视觉；
- **左栏 OK = 确认进这一节**：焦点送进右侧内容首项（延 40ms 等 requester 挂上；触屏点左栏同样生效）；
- **左栏 ↑/↓ 改显式链**：首项 ↑ → 顶栏，其余 ↑/↓ = 栏内上一项/下一项，不再靠几何搜索——「歌曲 ↑ 到专辑」不会再漂；
- 真机复验 P-10～P-13（qa-device §16.4；证据 `lib-back-11…13`）；53 例单测全绿。


## [未发布] — 2026-11-24 · 焦点收尾：大卡 ↑ / 新发现 / 资料库右栏 / 回顶栏归位 / 滑块消失 / 左栏上下

按用户反馈连修 6 个焦点问题（同一轮内追加，均已真机复验，qa-device 阶段十四 O-01～O-10）：

### 变更

- **首页大卡按 ↑ 回不到导航栏**：导航项有显式 `down`，卡片侧没有 `up`，几何搜索在「横向滚动容器 → 覆盖层」这条边上不可靠。`HeroCardView` 新增 `upFocus`，`HeroRow` 给所有大卡显式 `up = navHomeFocus`（`Cards.kt` / `HomeContent.kt`）。
- **进入「新发现」按 ↑ 高亮落在「主页」**：从内容按 ↑ 的几何落点是导航第一项，而页面不会跟着切。新增 `LocalNavUpFocus`（`PageWithNav.kt`，值为当前页导航项的 requester），内容首个可聚焦元素把它当 `up` 目标：`AlbumGrid` 首行（`Grids.kt`）、资料库左栏与各节首行（`LibraryScreen.kt`）。
- **资料库右栏进不去**：`GridAlbumCard` 收了 `focusRequester` 但**从未挂到节点**（悬空 requester），且只有「专辑」一节传了它。现在 5 节全部传 `firstCardFocus` 并挂到首项；左栏改为**焦点即切换**右侧内容（`onFocusChanged` 里 `onSelect`），按 → 进的始终是当前节内容；左栏首项 / 右栏首行 ↑ 回导航栏「资料库」。
- **按 ↑ 回顶栏时页面不归位**（同轮追加）：页面滚到下方行后焦点回到顶栏，顶栏会直接浮在滚上去的卡片上。现在导航栏获得焦点时先 `pageScroll.animateScrollTo(0)` 把卡片送回初始位置，**归位过程中顶栏不淡入**（`returningToTop` 门控），归位完成再显示。
- **确认进入页面时滑块消失 / 换项时闪回主页**（同轮追加）：换页时 `NavBar` 是新建的，滑块初值原来写死 `Home` → 先闪到主页再滑过来；进入资料库时左栏 220ms 后抢焦点、进入新发现时网格 60ms 后抢焦点 → 滑块直接消失。现在：①滑块初值取**当前页那一项**（`remember { mutableStateOf(selected) }`），并加 400ms `entryGrace` 让首帧就按当前页显示；②`PageWithNav` 不再延时 120ms 才请求焦点；③**资料库与新发现进入时都不抢焦点**（焦点留在顶栏，按 ↓ 才进内容；资料库进左栏、新发现进网格第一张卡）。

- **资料库左栏 ↑ 直接跳顶栏**（同轮修正）：上一轮为了让「歌曲按 ↑ 回顶栏」生效，把 `up = 顶栏` 加到了左栏**每一项**上，覆盖了栏内上下移动。现在只有首项「最近添加」的 ↑ 连到顶栏，其余项 ↑/↓ 就是栏内上一项 / 下一项；同时补上「顶栏 ↓ 进左栏首项」（`LocalPageFocus`）——否则去掉自动聚焦后左栏会变成不可达。

### 测试

- 53 个用例全绿。真机（1920×1080，adb 按键）逐条复验：O-01～O-10。

### 文档

- `docs/design-spec.md` §12 新增「↑ 回导航栏」「资料库焦点模型」两条、`导航栏显隐`补「归位后才淡入」、`初始焦点`改为「资料库 / 新发现落在顶栏、按 ↓ 进内容」；§1 色彩表里「选中未聚焦」改为「无底色、白字」；
- `docs/qa-device.md` 新增「阶段十四（O-01～O-09）」；
- `docs/roadmap.md`、`README.md` 记录残留：设置 / 搜索页 ↑ 仍落「主页」。


## [未发布] — 2026-11-24 · 首页：聚焦卡片不再被裁切 / 不再压住分区标题

按用户反馈：①「专属精选推荐」大卡选中时，卡片上下各被切掉一小截、上面的分区标题被挡一半；②「最近播放」第一个方卡选中时同样挡住标题。

**根因**：聚焦放大（大卡 1.13、方卡 1.12）只改绘制（`graphicsLayer`），布局槽仍是原尺寸；横向行是 `horizontalScroll` 容器，会**裁剪超出自身边界的绘制内容**——放大后外扩的 36 / 24px 被切掉，向上扩的部分又压住了上面只隔 12 / 13px 的分区标题。

### 变更

- `HomeContent.kt`：三行（大卡行 / 最近播放 / 最新发行 / 喜爱歌曲）在 **`horizontalScroll` 容器内部**加上下预留——`HeroRowPad = 38dp`、`CardRowPad = 26dp`（≥ 放大外扩量）；
- 行后间距相应从 60 收到 **22**（大卡行）/ **34**（方卡行），视觉间距仍是 60；页尾 spacer 215 → 177；
- 真机实测（1920×1080）：大卡未聚焦图区 **288 / 837**（原 251 / 800）、聚焦后绘制顶 252（标题墨迹底 232 → 留 20）；方卡行封面顶 **974**（原 910）、聚焦后与标题留 21；大卡聚焦绘制 463×621 完整落在 626 高的行内。

### 补充（同轮）：行容器改为整屏宽 —— 「最近播放」第 5 张卡右侧被切

用户反馈：最近播放那栏第 5 张卡选中时右侧被切掉一点。

根因：`horizontalScroll` 容器的宽度 = **内容宽**（5 张 = 80 + 5×322 + 4×38 = 1842），小于屏幕 1920；卡片放大 1.12 后右缘到 1861，超出容器 19px 被裁。修复：三行先 `fillMaxWidth()` 再 `horizontalScroll`（容器 1920），最后一张卡右缘 1861、圆角完整。同样处理了歌手页两行与专辑页「更多作品」行（同类隐患）。

### 测试

- 53 个用例全绿；`HomeScreenshotTest` 的 `home.png` 随新布局更新。

### 文档

- `docs/design-spec.md` §4（行内预留 / 行节奏 / 大卡位置）、§12（焦点放大预留）；
- `docs/qa-device.md` 新增「阶段十三：聚焦卡片被裁切 / 压住分区标题（N-01～N-04）」，并把 ISSUE-02 标为已修复；
- `docs/roadmap.md`、`README.md` 的 ISSUE-02 行改为已修复。


## [未发布] — 2026-11-24 · 文档：根本需求补上目标电视型号（小米电视 S Mini LED 85" 2024 款）

按用户补充说明，把「运行在电视上、一切以遥控器操控为核心」这条根本需求写实到具体设备；同时明确**实现基准仍是 1920×1080（16:9）**，不做 4K 渲染。

### 变更

- 根 `README.md` **§0 标题与正文**补上运行设备：**小米电视 S Mini LED 85 英寸（2024 款，16:9）**，85 寸 / 约 3 米观看距离；写明「实现基准固定 1920×1080，面板 4K 交给系统缩放」以及**记型号是为了排查小米电视特有的 bug / 系统行为**（焦点与按键注入、输入法、省电策略、HDR/色彩、缩放与过扫描等）；§1「目标设备」行同步；
- `.dsh-handoff/README.md`「根本需求（最高优先级，每轮先读）」、`docs/README.md` 顶部提示块、`handoff-session-nav-slider.md` §3 同步同一口径；
- `docs/roadmap.md` 的「4K / 720p 适配」改为 **不做**：基准固定 1080p，只有在小米电视上实测到缩放 / 过扫描 / 清晰度问题时才处理。

### 说明

- 本次只改文档，无代码变更；53 例单测与 `dist/` 交付物不受影响（仍是顶栏滑块那一轮的包）。
- 未做网页上传歌手头像之类的额外功能（用户确认不需要）。


## [未发布] — 2026-11-24 · 顶栏改为单一焦点滑块；「遥控器为核心」写成根本需求

按用户反馈：顶栏搜索 / 设置那一段的高亮**压边重叠**。原因是每个导航项各自用 `drawBehind` 画自己的胶囊——聚焦白胶囊（`#E6E6E6`）与「当前页」暗胶囊（`#3B3B3D`）各向两侧外扩 7.25px，相邻两项就叠在一起。按「电视上只该有遥控器焦点这一个高亮」的要求，改成**全栏只有一个滑块**，并把这条上升为项目根本需求。

### 变更

- **`ui/components/NavBar.kt` 重写**
  - **删掉「当前页」暗胶囊**：`NavPillSelected` 移除；当前页只用**白色文字 / 白色图标**区分（常态 `#9A9A9C`），同一时刻只有一处高亮，不可能再压边；
  - **单一滑块**：导航栏在 `padding` 内层用一次 `drawBehind` 画唯一的白色圆角滑块，导航项不再自绘背景；
  - **平滑移动 + 动态宽度**：滑块 `left` / `width` 都用 `animateFloatAsState(tween(240, FastOutSlowIn))`，换项时平移 + 宽度过渡，不是原地淡入淡出；每项宽度由 `TextMeasurer` 实测文字宽度算出（文字项 = 文字宽 + 59.5、图标项 = 画布 + 55），滑块 = 项宽 + 14.5 → **主页 123 / 新发现 148 / 资料库 148 / 正在播放 173 / 搜索 112 / 设置 ≈115**（真机实测，两字 124 与参考一致）；
  - 焦点离开导航栏时滑块 140ms 淡出、停在最后一项位置；文字/图标颜色 140ms 过渡沿用原值。
- **根本需求入档**：根 `README.md` 新增 **§0「根本需求：这是一台电视，一切以遥控器操控为核心」**（每个会话先读）；`.dsh-handoff/README.md` 顶部新增同名条目 + 硬规矩第一条；`docs/README.md` 顶部加提示。

### 测试

- 53 个用例全部通过（`HomeScreenshotTest` 的 `home.png` 等含顶栏的离屏图随新滑块更新）。

### 文档

- `docs/design-spec.md` §3（导航栏：滑块 / 当前页 / 图标状态）与 §12（导航动效）；
- `docs/qa-device.md` 新增「阶段十二：顶栏焦点滑块」；
- `README.md` §0（根本需求）、§3 首页行（导航描述）；
- `docs/README.md`、`.dsh-handoff/README.md`（根本需求 + 索引）。

### 真机验证（MuMu，1920×1080）

- 焦点在导航栏时只有**一个**白滑块：`nav-focus-home` / `nav-focus-new` / `nav-focus-library` / `nav-focus-nowplaying` / `nav-focus-search`；
- 滑块宽度随目标项变化（实测 123 → 148 → 148 → 173 → 112，高度恒 58、顶 52）；
- 换项过程中抓到中间帧（`nav-slide-home-to-new.png`：滑块 613..714，介于两项之间），证明是平移而不是淡入淡出；
- 焦点不在导航栏时（搜索页 / 新发现页 / 设置页）**没有任何暗胶囊**，只有白色文字或白色图标（`nav-selected-search-page` / `nav-selected-new-page`）；
- **用户报的那个场景**（设置页为当前页 + 焦点移到搜索）复现验证：搜索白滑块独立存在，设置图标只是变白、背后**没有**暗胶囊（`nav-search-focus-settings-selected.png`），压边消失；
- 返回首页后焦点回「主页」，滑块恢复（`nav-back-home.png`）。


## [未发布] — 2026-11-24 · 首页横向行改为「视口内不动、越界一次露一张完整卡」

按用户要求：横向行不再每换一张卡就整体滚动。焦点卡片仍在视口内时保持不动；越界时才按「最小位移」滚动，等价于一次露出一张完整卡片（含右侧间距）。首页下方「最近播放 / 最新发行 / 喜爱歌曲」三行同一逻辑。

### 变更

- 新增 `HomeContent.kt` `ScrollState.revealCard(index, cardWidth, gap, viewport)`：卡片已完整可见 → 不动；右缘越界 → 滚到「右缘 + 间距」刚好放下；左缘越界 → 滚回该卡（回到首卡时恢复 80 行首留白）。
- 大卡行（步长 450 = 410 + 40）与两张 322 方卡行（步长 360 = 322 + 38）的 `onFocusChanged` 滚动全部改走该函数；视口取 `LocalConfiguration.screenWidthDp`（density=1，即 px）。
- 行为示例：大卡 1→2、2→3、3→4 行不动；**4→5 才滚一次**，第 5 张卡完整显示。

### 测试

- 共 **53** 个用例（无新增用例；滚动为交互行为，见 qa-device 阶段十一）。

### 文档

- `docs/design-spec.md` §4 新增「横向滚动」行；
- `docs/qa-device.md` 新增「阶段十一」。

## [未发布] — 2026-11-24 · 首页第四卡新增「<歌手>与类似艺人」（三圆头像 + 取色渐变）

按用户要求，首页「专属精选推荐」行新增第四张卡（「最新发行」顺延为第五张）：三个不同尺寸的圆形歌手头像 + 参考图同款渐变背景，渐变的主题色从随机展示的三位歌手中的一位取色。

### 变更

- **新卡样式 `HeroStyle.Artists`**（`ui/components/Cards.kt` `ArtistsCard`）：随机 3 位有头像的歌手，三个圆形头像 **⌀244 @ (30,20)**、**⌀136 @ (274,123)**、**⌀122 @ (128,268)**（按 mockup/标注图 1:1 换算）；背景竖直渐变，主题色 = 主歌手头像主色（`ArtworkTone.themeColor`：粗量化直方图取「饱和×占比×明度」最高色块）→ **top ×0.72 → bottom ×1.55**；文字「{歌手}参与的作品 / {歌手}与类似艺人」（标签 `#7FE0FA` 21、标题白色 24 Bold，左 24、距底 26）；点按 → 主歌手页。
- **数据**（`data/MusicRepo.kt`）：`home()` 从 `api.artists(1,120)` 随机取 3 位有头像歌手（不足 3 位不显示该卡）；`MockData` 同步一张同名 mock 卡（无网络头像，圆为占位灰）。
- **「最新发行」顺延**为第五张卡（内容不变）。

### 测试

- 共 **53** 个用例（`HomeScreenshotTest` 的 `home.png` 增加第四卡）。

### 文档

- `docs/design-spec.md` §4 新增「三位歌手卡」行；
- `docs/qa-device.md` 新增「阶段十：首页第四卡」。

## [未发布] — 2026-11-24 · 首页第三卡改为「更多<歌手>的作品」随机专辑卡

按用户要求，首页「专属精选推荐」行第三张卡（原「最近常听 / 最近播放」）改为随机展示曲库里的一张专辑：**更多xxx的作品 / yyy（该歌手的一张专辑）/ xxx（歌手名）**；因方形封面配长方形卡片，文字背板从专辑取色、并与专辑做渐变过渡（按参考图，`am素材/首页` 卡 3）。

### 变更

- **新卡样式 `HeroStyle.CoverPanel`**（`ui/components/Cards.kt` `CoverPanelCard`）：上 **410×410** 方形封面（满宽、`Crop`），下 **140** 高文字背板；背板色 = 封面亮部（亮度 >140 像素平均，暗封面退回整体平均）——新增 `ui/components/ArtworkTone.kt` 取色；背板纵向渐变 **top → ×0.88**，封面底 **16px** 渐隐入背板；文字 `#E5E5E5`（标签 21 / 标题 24 Bold / 副标题 24），聚焦淡白蒙层。
- **数据**（`data/MusicRepo.kt`）：`home()` 从曲库随机取一张专辑（有歌手的优先）→ `label = "更多${歌手}的作品"`、`title = 专辑名`、`subtitle = 歌手名`、`images = [封面]`、`style = CoverPanel`；`MockData` 同步为「更多王靖雯的作品 / 执迷不悔 / 王靖雯」。
- **点按**：新增 `HeroAction.OpenArtist`（`data/Models.kt`）+ `HomeScreen` 派发 → `vm.openArtist()` 进歌手页（参考卡语义 =「更多该歌手的作品」）。
- **参考对照**（`am素材/首页` 卡 3 实测）：背板 181→159、文字墨迹 229、标签/标题/副标题墨迹顶 444/470/501；本实现取色实测（该 b/w 封面）185，与参考 181 相差 4 级，见 design-spec §4。

### 测试

- 共 **53** 个用例（`HomeScreenshotTest` 的 `home.png` 第三卡随之更新）。

### 文档

- `docs/design-spec.md` §4 新增「更多作品卡」行；
- `docs/qa-device.md` 新增「阶段九：首页第三卡」。 

## [未发布] — 2026-11-24 · 首页「喜爱歌曲」卡美术换成五角星素材

按用户要求，首页「专属精选推荐」行第二张卡（「由你制作 / 喜爱歌曲」，Editorial）的 370×370 美术方块改为「浅灰底 + 红色五角星」固定美术（此前是封面拼图/封面/渐变）；星形取自用户素材 `am素材/图标素材/首页第二卡片五角星.png`（540×540）。

### 变更

- **美术方块位图** `res/drawable-nodpi/home_star_art.png`（740×740 @2x）：由素材星形重新着色合成——底 `#D6D6D8`、星 `#DB3D3C`（取自 mockup 与 `am素材/首页` 参考卡的 JPEG 中位数；素材原色 `#ECEEF0`/`#FB233C`），星宽 = 方块 53.0%（196/370）、中心 (0.50, 0.49)，与参考卡逐项一致（合成校验：星 bbox 392×375 @ 740）。版式不变（美术方块 370×370、圆角 10、边距 20；标签/标题/副标题排版不变）。
- **`HeroCard` 新增 `artRes: Int?`**（`data/Models.kt`）：Editorial 大卡内嵌美术方块的本地 drawable，非空时铺它、忽略 `images`；`MusicRepo` 的 `favorites` 卡与 `MockData` 的同名卡均设 `artRes = R.drawable.home_star_art`。其余大卡（含 Editorial 的「最近常听」）行为不变。

### 测试

- 共 **53** 个用例（`HomeScreenshotTest` 的 `home.png` 离屏截图随之更新，第二卡显示五角星美术）。

### 文档

- `docs/design-spec.md` §4 新增「喜爱歌曲卡美术」行；
- `docs/qa-device.md` 阶段八扩充为首页大卡素材两轮（I-01～I-04）。

## [未发布] — 2026-11-24 · 首页「专属推荐」卡背景换成素材位图

按用户要求，首页「专属精选推荐」行的「专属推荐」卡（大卡 1）背景改用 `am素材/图标素材/首页专属推荐背景图.png`（941×1254 真 PNG，粉/橙箭头图案）。

### 变更

- **`HeroCard` 新增 `bgRes: Int?`**（`data/Models.kt`）：非空时整卡满幅铺本地 drawable（`ContentScale.Crop`），忽略 `images`；`MusicRepo` 的 `picks` 卡与 `MockData` 的同名卡均设 `bgRes = R.drawable.home_hero_bg`。
- **素材**：`首页专属推荐背景图.png` 原样入 `res/drawable-nodpi/home_hero_bg.png`（该文件本身已是真 PNG，无需转换）。
- **渲染**（`ui/components/Cards.kt` `FullBleedCard`）：`bgRes` 优先于封面拼图/封面/渐变；底部渐变蒙层与标签/标题/副标题排版不变；其余大卡行为不变。

### 测试

- 共 **53** 个用例（`HomeScreenshotTest` 的 `home.png` 离屏截图随之更新，「专属推荐」卡显示新背景）。

### 文档

- `docs/design-spec.md` §4 新增「专属推荐卡背景」行；
- `docs/qa-device.md` 新增「阶段八」（I-01～I-02，真机截图 `dist/screenshots/device/home-hero-bg.png`）。

## [未发布] — 2026-11-24 · 「正在播放」空态页 + 顶栏搜索/设置图标换成素材

按用户要求实现 `am素材/没有歌曲播放时的“正在播放”页`：没有歌曲播放时点顶栏「正在播放」直接显示该页；同时把顶栏的搜索 / 设置图标换成 `am素材/图标素材` 的位图（未选中 / 被选中两态写在文件名里）。

### 新增

- **「正在播放」空态页**（`ui/screens/NowPlayingEmptyScreen.kt`）：页面底色 `#282829` + 水平居中的 **664×664** 圆角 14 占位板（`#1A1A1A`，x 628–1291 / y 213–876）+ 板内居中 **225×277** 音符（`#2F2F2F`，从参考图 1:1 抠成 `res/drawable-nodpi/nowplaying_note.png`）；整页无文字。真机与参考逐项：占位板位置/尺寸 **0 偏差**、音符 **≤2px**。
- **入口与路由**：顶栏「正在播放」在 `player.current == null` 时进空态页；有歌时仍直接进全屏播放页（进度接着放）。删掉旧的「暂无正在播放的歌曲」提示 + 回首页逻辑（`AppViewModel.selectNav`、`AppRoot`）。
- **顶栏图标换成素材位图**（`ui/components/NavBar.kt`）：`nav_search_off/on.png`、`nav_settings_off/on.png`（120×120 画布，墨迹 97 / 104）——按参考墨迹 **35 / 40** 反算画布 **43 / 46**，图标项内边距 27.5（文字项 29.75），聚焦胶囊宽 **113 / 118**（参考 112 / 117）。颜色按状态着色（常态素材原色 `#8A8A8C` / `#888888`、选中白、聚焦 `#161616`），与文字项的 140ms 换色同步。

### 修复

- 素材「设置被选中」是 `#E6E6E6`（与聚焦白胶囊同色），直接贴上去不可见 → 改为位图只提供轮廓、颜色按状态着色（`ColorFilter.tint`）。

### 测试

- 新增 `HomeScreenshotTest.renderNowPlayingEmpty`（离屏截图 `nowplaying.png`，对照参考图）；
- 共 **53** 个用例，全部通过。

### 文档

- `docs/design-spec.md` 升到 **v7**：新增 §9「正在播放 · 空态页（没有歌曲播放时）」（版式 / 真机实测 / 路由），§3 补搜索/设置图标位图规范，原 §9–§12 顺延为 §10–§13；
- `docs/qa-device.md` 增加「阶段七：正在播放空态页 + 顶栏图标」（H-01～H-06），并把原 §8 下错编成 7.x 的小节改为 9.x；
- `README.md`、`docs/README.md`、`docs/roadmap.md` 同步。

## [未发布] — 2026-11-24 · 登录页改为飞牛官方版式 + NAS 地址默认端口规则

按用户要求，把登录页换成 `am素材/登录页/登录页.png`（飞牛官方登录页，2047×1152 截图）的样式；同时定下 NAS 地址栏的协议/端口默认值。

### 变更

- **登录页整页重做**（`ui/screens/LoginScreen.kt`）：顶部 Logo（新增 `res/drawable-nodpi/login_logo.png`，从参考图抠出的透明 PNG）+「登录」56 Bold + 副标题「请使用你的 NAS 账号登录」；输入框改为 88 高、圆角 10、深灰竖向渐变底 + 2 描边、聚焦 6 描边（强调色 `#FC384C`）；账号/安全码、保持登录/HTTPS 改为双列（各 545、列距 23）；复选框 48 方框 + 白色圆头勾；登录钮改为 88 高粉红胶囊。真机逐项误差 ≤2px。
- **文字行盒改为固定槽位**：系统字体自然行盒约 1.47em，按字号设 `lineHeight` 在本机不生效，曾导致整页下坠 90px（登录钮被挤出屏幕）；现在每个文字块套固定高度槽位（标题 56 / 正文 32），版式高度不再受字体度量影响。
- **NAS 地址默认值**（新增 `data/ServerAddress.kt`）：默认 `http` + 端口 **5666**；手填端口优先（`192.168.1.100:8080` 就按 8080 连）；表单回填时默认端口不显示。登录提交与会话恢复共用同一套规则。
- **保持登录默认勾选**：首启、从设置进入、退出登录后都默认勾上。
- **登录钮不再置灰**：参考图里空表单也是满色红钮；缺项时点下在状态行提示（「请填写 NAS 地址 / 账号 / 密码」）。
- **返回键修复**：登录历史浮层改为在面板根部显式消费 BACK（原来只靠 `BackHandler`，真机上返回键关不掉）；字段编辑中按返回也由字段自己消费，先退出编辑。

### 测试

- 新增 `ServerAddressTest` 8 例（默认端口、手填端口优先、scheme 优先、容错、显示/回填往返）；
- 新增 `HomeScreenshotTest.renderLoginRef`（与参考同态：空表单 + 地址框聚焦）；
- 共 **52** 个用例，全部通过。

### 文档

- `docs/design-spec.md` 升到 **v6**：第 10 节整体重写（版式 / 逐项实测 / 交互 / 行盒槽位 / 地址默认值 / 与参考的差异）；
- `docs/qa-device.md` 增加「阶段六：登录页 v6 验证」（G-01～G-09）；
- `README.md`、`docs/README.md`、`docs/roadmap.md` 同步。

## [未发布] — 2026-11-23 · 登录页改为「回声台」版式

按用户要求，把登录页做成回声台当前显示的样子：以 `_ref_shots/02-login.png`（回声台 1.1.2 真机截图）为基准，真机逐项核对**误差 ≤ 1px**。入口按用户要求改为「**首次启动进登录页**；**顶栏设置 → 账户**进登录页」，**登录成功自动回首页**。

### 变更

- **登录页**（`ui/screens/LoginScreen.kt`）：整页重写——底色 `#101214`、内容列 1238 居中；品牌字 32 / 标题 68；字段 = 标签 36 + 输入框 104（圆角 12、描边 2、聚焦描边 6 `#FF7657`）；历史 / 显示密码两个 104 圆钮；保持登录 / HTTPS 复选行（108 高）；状态行 38；登录钮 108 高胶囊。真机字段节奏 168，与参考一致。
- **交互**：字段只读，OK/回车进入编辑并唤起输入法；编辑中方向键先结束编辑再移动焦点；返回键退出编辑；焦点链按参考图连线（历史钮在地址框右侧）。
- **入口与路由**：新装（无 token）启动直接进登录页；设置页「账户」→ 登录页（覆盖页，返回回设置页）；登录成功统一回首页；「退出登录」回登录页。
- **会话恢复**：启动改用 `user/me` 三态（有效 / token 失效 / 连不上）：token 失效才清 token，网络问题保留 token 并提示；只有勾「保持登录」才持久化 token 与密码。
- **登录历史**：地址框右侧时钟钮打开「登录历史」（本地最多 5 条，可清除、可一键填入）。
- **安全码**：接入 `x-access-code`（非空时随请求发送，与参考实现一致）；本环境服务端未启用，按未验证对待。
- **默认值**：去掉仓库里预填的默认服务器 / 账号 / 密码，新用户第一次打开看到空表单。

### 修复

- 编辑完字段后方向键离不开输入框：原先靠「输入法是否可见」判断，模拟器 / 电视上输入法不可见时按键仍被输入框消费 → 改为「编辑中按方向键即结束编辑并移动焦点」。

### 测试

- 新增 `HomeScreenshotTest.renderLogin`（登录页离屏截图）；`NavigationTest` 改为验证冷启动落在登录页、连按方向 / 确认 / 返回不崩溃。
- 共 43 个用例，全部通过。

### 文档

- `docs/design-spec.md` 升到 v5：新增 §10 登录页（版式 / 真机实测 / 交互），原 §10、§11 顺延为 §11、§12；
- `docs/qa-device.md` 增加「阶段五：登录页」（F-01～F-08）；
- `README.md`、`docs/README.md`、`docs/roadmap.md` 同步更新。

## [未发布] — 2026-11-23 · 播放页改为「回声台」版式

按用户要求，音乐播放界面与参考客户端「回声台」（`fn-music-tv` 1.1.2）完全一致；以 `_ref_shots/11-player.png` 等真机截图逐像素核对，版式误差 ≤ 2px。实现为按参考的界面事实与交互结论重写（未复制其源码），字体使用参考项目同款 PingFang Medium。

### 变更

- **版式**：播放页改为「左列封面 + 曲名/歌手，右列大字歌词，底部进度条 + 时间 + 三个圆钮」；删除均衡器条、音质行、7 键控制条、模糊封面背景与白蒙层。
- **背景**：封面中位切分取色（≤24 色）→ 加权平均 → 归一化 → 横向渐变（左端氛围色、52% 处混 58% 页面底色、右端混 65%）+ 底部 22% 压暗；换曲 650ms 线性过渡。同一封面下，背景采样点与回声台逐点相同。
- **歌词**：当前行固定在歌词框顶部，已播放行不渲染；当前行按「本行→下一行」的时间线性填充（未唱 20% 白、已唱纯白，逐行 `clipRect`），其余行 10% 白；上下边缘 40px / 200px 渐变淡出。
- **控制条**：进度条（可聚焦、点击跳转、←/→ 快进 10 秒）+ 已播放/剩余时间 + 音频增益/收藏/播放列表三个圆形按钮；增益面板 0–20 级（1 级 = 1 dB），面板内 ←/→ 调节。
- **封面流**：583px 等大封面、间距 16；当前曲封面从播放页原位平移到屏幕中央（520ms），其余封面 300ms、标签 220ms 分段渐显；←/→ 浏览、OK 切歌并退出。
- **路由**：播放页打开时下层页面退出组合树（单屏），解决播放页焦点可能落在被覆盖页面上的问题。
- **音频**：新增 `GainAudioProcessor`（软件 PCM 增益，0 dB 位精确直通）并注入 `DefaultAudioSink`；增益级别持久化。
- **字体**：内嵌 PingFang Medium（`res/font/pingfang_medium.ttf`），播放页全部文字使用该字族。

### 修复

- 歌词行块步进比回声台多 17px（字体上下留白）：设置 `PlatformTextStyle(includeFontPadding = false)` 并把行块内边距改为 24。
- 长标题换两行时会压到底部进度条：左列改为与回声台一致的垂直居中列。

### 测试

- 新增 `HomeScreenshotTest.renderPlayerRef`（与参考同曲同页的离屏截图）、`GainAudioProcessorTest` 4 例、`PlayerLyricsProgressTest` 4 例；`AmbienceTest` 重写为 6 例。
- 共 42 个用例，全部通过。

### 文档

- `docs/design-spec.md` 升到 v4：第 8 节整体改写为回声台版式，第 10/11 节同步更新；
- 新增 `docs/player-echo-parity.md`（本轮总结：对照表、实现、验证、剩余差异）；
- `docs/player-round-summary.md` 标注为历史文档；
- `README.md`、`docs/README.md`、`docs/roadmap.md`、`docs/qa-device.md`（阶段四 E-01～E-08）同步更新。

## [未发布] — 2026-11-23 · 界面复刻（首页/资料库/歌手/专辑/设置；旧播放页已废弃）

> 历史条目：本轮的播放页实现（540 封面、80sp 连续歌词、7 键控制条、模糊封面）已被上一条「播放页改为回声台版式」整体取代，仅保留过程记录；其余页面（首页 / 资料库 / 歌手 / 专辑 / 设置）的数值仍然有效。

按 `am素材/` 逐页参考截图做界面复刻与行为对齐；数值以实测为准，规范见 `docs/design-spec.md`（当时为 v2，现为 v6）。

### 变更

- **首页**：分区标题字形顶 204、大卡 251–799、第二行 863/910；聚焦某行时该行标题吸附到 y≈299 并变白。
- **导航**：删除「视频」「广播」，改为 主页 / 新发现 / 资料库 / 正在播放 + 搜索 / 设置，水平居中；选中（灰胶囊 `#3B3B3D`）与聚焦（白胶囊）分离。
- **资料库**：由「标题 + 五个 tab」改为「左侧导航（最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲）+ 单视图」；专辑 4 列网格（320 封面）、歌曲列表（行高 84、封面 56）、艺人圆形网格；删除「音乐视频」。
- **歌手页**：改为满幅人像 hero（随滚动位移）+ 最新发行 / 歌曲排行 / 热门歌曲 / 代表专辑 / 专辑 / 音乐视频 分区。
- **专辑页**：内容列 853/1016、表头缩进 42、标题 56 / 歌手 36 / 信息 30、曲目行 110 与 80 高亮条、当前曲跳动条、信息区三行、「更多<歌手>的作品」；右侧列表独立滚动、封面固定。
- **播放页**：封面 540@(80,205)、均衡条 + 歌名 30 / 歌手 26、歌词 80sp / 行距 185 / 左起 820、背景白色蒙层。
- **设置页**：头像描边环 540@(260,247)、列表 1080/760、行 66、行序与间距按参考图重排。
- **菜单**：新增遥控器 MENU 键的专辑菜单（贴卡弹出、455 宽、首项白胶囊、分组分隔线）。

### 新增 · 播放页

- **背景**：由封面主色生成氛围底色（OKLab 压到亮度 0.20、色度 ≤0.05，保留色相）+ 同色光晕 + 放大 1.25 / 模糊 70dp 的封面 + 白色蒙层；换曲时 700ms 渐变。
- **歌词**：整列连续上滚——每行按「到下一行的时间」线性上移 185px，切行无缝衔接；当前行上下各 4 行、80sp SemiBold。位置 = 250ms 快照 + 16ms 外推，只在行号变化时写状态。
- **控制条**：7 个按键（随机 / 上一首 / 播放暂停 / 下一首 / 循环 / 收藏 / 队列）+ 可聚焦进度条；进度条 ←/→ 快退快进 10 秒（按住时 2 秒），点击按位置跳转；页面根节点上的 ←/→ 同样快进 10 秒。
- **按键分层**：控制条收起时按任意键只唤出控制条并消费该键；OK 三态（唤出 / 播放暂停 / 交给控件）；返回键三层（封面流 → 控制条 → 关闭播放页）；5 秒无操作收起，焦点在控制条上不收起。
- **队列封面流**：全屏横向封面流（卡片 420、间距 36），←/→ 浏览、OK 跳播并关闭、返回关闭；当前曲带「正在播放」标记，浏览项放大、其余缩小淡出。
- **音质行**：封面下新增 `无损 · 16 位/44.1 kHz · FLAC` 之类的元信息行。
- **播放引擎**：`seekTo` / `seekBy` 按真实播放位置与时长钳制；新增 `playAt(index)` 保留队列跳播（封面流选曲用）。

### 修复

- 二级页未独占焦点（P0）：`AppRoot` 改为单屏切换，同一时刻只组合一个页面。
- 分区吸附与标题高亮失效：父容器焦点监听由 `isFocused` 改为 `hasFocus`，滚动延后 80ms 以避开 bringIntoView。
- 专辑页信息区显示 `null`：过滤接口返回的字符串 `"null"`。
- 歌手页滚动时人像压在卡片后：hero 改为随滚动位移。
- **播放页**：控制条焦点在满屏根节点下用几何搜索找不到进度条 → 改写为显式 `focusProperties`（与 BUG-02 同类）。
- **播放页**：自动隐藏定时器会在焦点刚移进控制条的瞬间把控制条收起 → 到点后再查一次焦点，并让任意按键重置计时。
- **播放页**：打开封面流时控制条收起会把焦点抢回根节点 → 封面流打开期间不归还焦点。
- **播放页**：从「正在播放」导航进入时焦点可能仍留在下层导航栏 → 进入后 1 秒内重试请求焦点。
- **测试**：离屏截图测试会被逐帧动画（`withFrameNanos` / 无限动画）卡死 → 改为 16ms 定时外推与 40ms 均衡器节拍。

### 文档

- `docs/design-spec.md` 重写为 v3：补播放页氛围取色、连续歌词、控制条焦点图、队列封面流（v2 的旧值仍作废）；
- `docs/qa-device.md` 增加「阶段二：界面复刻逐页核对」与「阶段三：播放页功能真机验证」（P-01～P-11）；
- `docs/roadmap.md`、`README.md`、`docs/README.md` 的功能描述、用例数与已知问题同步更新。

## [0.1.0] — 2026-11-19

首个可安装版本：完成 1080p 视觉骨架、飞牛音乐接口对接与主要播放链路，并在 Android 12 模拟器上完成第一轮真机验证。

### 新增

- **工程**：Kotlin 2.3 + Compose，包名 `cn.fnnas.fnmusictv`，`minSdk 26 / targetSdk 34`；应用内强制 `density = 1`，1dp = 1px（1920×1080 基准）。
- **品牌资产**：TV 图标、320×180 banner、启动画面（由 `am素材/图标.png`、`启动画面.png` 生成）。
- **接口层**：`authx` 签名拦截器、`music-token` Cookie、统一 OkHttp（API / 封面 / 音频流复用）；登录与 token 持久化。
- **首页**：导航栏（自动隐藏/聚焦重现）、专属精选推荐、最近播放（本机播放次数 Top10）、最新发行、喜爱歌曲。
- **专辑页**：封面、标题/歌手/年份、播放/随机/添加/更多、曲目列表、歌手可点击。
- **歌手页**：头像与统计、播放全部、热门歌曲横卡、代表专辑大卡、专辑行。
- **播放页**：模糊封面、行级滚动歌词、进度条、随机/上一首/播放暂停/下一首/循环/收藏/更多；控制条按键唤出、5 秒自动隐藏、聚焦时不隐藏。
- **播放队列页**：当前曲高亮、选中跳播。
- **资料库**：专辑/歌手/歌单/喜爱歌曲/最近播放 五 tab，新建歌单。
- **搜索**：歌曲/专辑/歌手三区块，320ms 防抖，系统输入法（支持语音），结果区可滚动。
- **设置页**：账户、服务器、关于、语言、访问限制、辅助功能、控制器提示、重设播放统计、歌词字号、退出登录。
- **收藏与歌单**：单曲红心、整张专辑收藏、歌单新建/重命名/删除/加歌/移除。
- **播放上报**：切歌写入 `track_play`，服务端「最近播放」同步。
- **测试**：16 个用例（8 张离屏截图、网络/播放冒烟、LRC 与播放统计单元测试、遥控器按键冒烟）。
- **文档**：设计规范、接口文档、真机验证报告、路线图、变更记录。

### 修复（真机验证中发现）

- 卡片/导航按 OK 无响应：移除与 `clickable` 重复的 `focusable`，焦点视觉改由 `onFocusChanged` 驱动。
- 导航按 DOWN 无法进入内容区：为导航项显式指定 `focusProperties.down`。
- 专辑页/歌单页空白：入口统一改为 `openAlbum()` / `openPlaylist()`，确保加载详情。
- 导航图标选中时无胶囊：改为 `focused || selected` 高亮。
- 搜索框获得焦点后键盘不弹出：按 OK 唤起系统输入法（`mShowRequested=true`）。

### 已知问题

- 二级页未独占焦点，按键可能作用在下层首页（P0，见 `docs/qa-device.md`）。
- 聚焦卡片放大时遮挡分区标题（P1，待确认期望）。
- 资料库/新发现/搜索/歌手页上半部分缺标注，未逐像素校准（P1，待素材）。
- 未支持逐字歌词；服务端未开放转码；投屏/睡眠定时/离线缓存未实现。

### 未验证

- 真机音频输出、队列页、歌手页、歌单与收藏操作、搜索结果滚动。
