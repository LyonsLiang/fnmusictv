# 参考项目分析 · 回声台 `fn-music-tv` 1.1.2

> **时效说明**：本文写于 2026-11-23 播放页改造**之前**。文中对「本项目」现状的描述（7 键控制条、模糊封面、Apple Music 版播放页等）反映的是改造前的实现；播放页现已按回声台版式重写，见 [design-spec v6](./design-spec.md) 与 [player-echo-parity](./player-echo-parity.md)。本文对回声台源码/交互的分析仍然有效。

> 分析对象：`参考代码/参考项目包括登录飞牛音乐实现，播放页的实现/fn-music-tv-main`
> 分析日期：2026-11-23 · 方式：读源码 + 装 APK 到 MuMu 模拟器实测（真实登录 `192.168.1.100:5666`）
> 用途：判断哪些已实现的能力可以迁移到本项目 `cn.fnnas.fnmusictv`，哪些不能。

---

## 0. 一句话结论

这是一个**成熟度远高于本项目**的第三方飞牛音乐 TV 客户端（GPL-3.0，约 1.5 万行 Kotlin，7 个 Gradle 模块，`minSdk 23 / targetSdk 36`）。
它解决得最好的三件事恰好是本项目最薄的三块：**登录/会话**、**播放引擎与播放页**、**TV 焦点与路由**。
但它的 UI 是自主品牌风格（珊瑚/青，「回声台」），不是 Apple Music 复刻；而且**它没有 A–Z 导航栏**——只有「按标题（A-Z）」排序菜单（本项目也决定不做，见 §5）。所以它是「工程答案库」，不是「视觉答案库」。

---

## 1. 实测记录

| 项 | 结果 |
| --- | --- |
| 设备 | MuMu 模拟器（`127.0.0.1:7555`，aurora / 1080×1920 横屏 320dpi） |
| 安装包 | `fn-music-tv-1.1.2-perf.apk`（12 MB，R8 perf 构建，debug 签名，包名 `com.fnmusic.tv.debug`） |
| 安装 | 成功（`adb install -r`），冷启动到「正在重新连接」页 |
| 首次现象 | APK 里**已带作者环境的历史会话**：服务器 `100.x.x.x`、账号 `admin`，本机不可达 → 停在「第 5 次重试」。这说明它把登录历史做进了安装包之外的加密存储，且**恢复失败有独立恢复页**（不弹登录框） |
| 登录 | 「切换登录」→ 改地址为 `192.168.1.100:5666`、密码 `********` → 成功，首页、歌手、音乐库、歌手详情、播放页、封面流全部可用 |
| 服务端 | 与本项目同一台：音乐 1.1.19 / mediasrv 0.8.45，4 张专辑 46 首 |

截图（`_ref_shots/`）：

| 文件 | 页面 | 看点 |
| --- | --- | --- |
| `01-launch.png` | 会话恢复失败 | 独立恢复页 + 立即重试/切换登录 + 重试计数 |
| `02-login.png` | 登录 | 地址/账号/安全码/密码/保持登录/HTTPS/未加密警告 |
| `08-after-login.png` | 首页「听点什么」 | 随机漫游、收藏两张功能大卡 |
| `09-my.png` | 我的 | 资料条、左侧纵向导航（歌手/专辑/音乐库）、排序按钮 |
| `10-library.png` | 音乐库 | 平铺曲目列表 + 播放全部/随机播放/排序 |
| `11-player.png` | 播放页 | 左大封面 + 右歌词 + 进度条 + 三个圆形按钮 |
| `15-artist-detail.png` | 歌手页 | 圆形头像、统计、歌曲/专辑 tab、播放全部 |
| `16-artist-albums.png` | 歌手页-专辑 | 横卡（封面+标题+日期） |
| `18-coverflow.png` | 封面流 | 播放列表以「封面横向流」呈现，选中即跳播 |

### 实测得出的两个硬事实

1. **这个服务端版本不要求 `authx` 签名。** 参考项目对所有 `/music/api/v1/*` 请求只带 `Authorization: <userToken>`（中继模式才加 `Cookie: music-token=...; mode=relay`），`authx` 只用于 5ddd.com 的 FNID 查询。它在本机连同一个 NAS 全程可用 → 本项目现在「每个请求都算 authx」是**多余的**（但没坏处）。
2. **`track/list` 的排序只有 `title,asc` 真正生效**，参考项目因此把排序菜单砍到只剩「标题（A-Z）」「最近添加」两项，并在注释里写明专辑/歌手/修改时间/播放次数服务端会忽略。

---

## 2. 两个项目对照

| 维度 | 参考项目（回声台） | 本项目（飞牛音乐 TV 0.1.0） |
| --- | --- | --- |
| 包名 / 版本 | `com.fnmusic.tv` 1.1.2（versionCode 27） | `cn.fnnas.fnmusictv` 0.1.0 |
| SDK | minSdk 23 / target 36 | minSdk 26 / target 34 |
| 栈 | Kotlin 2.3.10 / Compose BOM 2026.06 / **TV Material 1.1.0** / Media3 1.10.1 / Room / DataStore / Palette / 自带 libflac AAR | Kotlin 2.3 / Compose（**Material3 手机版**，自研焦点）/ Media3 / OkHttp |
| 代码量 | 约 15,000 行，`app` + 5 个 `core:*` 模块 | 约 4,300 行，单模块 |
| 尺寸基准 | 960dp 基准 + 4K 点对点（density 2.0@1080p） | 强制 `density=1`（1dp=1px，1920dp 基准） |
| 导航 | **路由栈 + 单屏组合**（`listOf<LibraryRoute>` + `SaveableStateProvider`） | `HomeScreen` 常驻 + overlay 叠加（→ ISSUE-01 的根因） |
| 播放 | `MediaSessionService` + `DefaultHttpDataSource` 统一注入鉴权头 + 软件增益 + 队列快照持久化 | 进程内 ExoPlayer + OkHttp + Range |
| 登录 | FNID 自动选路 / 中继 / 访问码 / 多账号加密历史 / 断网自动重试 | 服务器 + 账号 + 密码 + token 单账号 |
| 歌词 | 在线多源匹配（LDDC 思路）+ 逐字高亮（Accompanist）+ 服务端 LRC 兜底 | 仅服务端行级 LRC |
| 视觉 | 自主品牌（珊瑚/青），非 Apple Music | Apple Music Xbox 复刻，1080p 像素级 |
| 许可 | **GPL-3.0** | 未声明（私有） |

---

## 3. 值得迁移的东西（按价值排序）

### 3.1 路由与焦点：直接解掉本项目的 P0

**问题对照**：`fnmusictv/ui/AppRoot.kt:57` 把 `HomeScreen` 与 overlay 同时放进组合树，overlay 只是画在上面，首页焦点节点仍然存活 → 本项目的 ISSUE-01（专辑页按 → ↑ OK 打开「新发现」）。

**参考做法**（`app/.../ui/AuthenticatedApp.kt:178-232`）：

```
var stack by remember { mutableStateOf(listOf(LibraryRoute.Home)) }
route = stack.last()
stateHolder.SaveableStateProvider(route.storageKey()) { when (route) { ... } }
```

- 同一时刻**只有一个页面在组合树里**，其余页面的滚动位置/焦点/已加载页由 `SaveableStateHolder` + 自建 `LibraryRetainedStateStore` 保留（`ui/LibraryState.kt`）。
- 返回时恢复「上次焦点 key + 滚动位置 + 已加载分页」，不回第一项、不重拉第 1 页。
- 每个异步页面在**首次加载完成**后请求首个可操作元素的焦点（而不是在 `LaunchedEffect(Unit)` 里抢焦点）。
- 二级页返回按钮/Back 分层：队列 → 控制栏 → 播放页 → 详情页 → 首页。

对本项目的落地方式（不必照搬 4,500 行单文件）：

1. `AppRoot` 改成 `when (route)` 单屏，`HomeScreen` 只在 `route == Home` 时组合；
2. `Overlay` 升级成 `Route`（Album/Artist/Playlist/Queue/Library/Search/Settings/Player），`stack: List<Route>`；
3. 用 `rememberSaveableStateHolder()` 按 route key 包一层，滚动位置自动保留；
4. 每个页面内部：数据 ready 后 `LaunchedEffect(loaded) { firstFocus.requestFocus() }`；返回时用 `rememberSaveable { focusedKey }` 恢复。

### 3.2 登录与会话（参考项目最强的一块）

| 能力 | 实现要点 | 本项目价值 |
| --- | --- | --- |
| 密码 | 客户端 `SHA-256(明文)` 小写 hex，`CharArray` 用完清零，**绝不持久化明文** | 已有（但可加清零） |
| deviceId | `UUID.randomUUID()` 首次生成后持久化 | 已有（写死了一个常量，建议改随机+持久化） |
| token 存储 | Android Keystore AES-GCM 加密一段 JSON（多账号：server/relay/username/passwordSha256/accessCode/token/lastUsedAt） | **高**：现在 token 明文存 Prefs |
| 恢复会话 | 先 `user/me` 验 token；网络类失败进「恢复页」指数退避重试（1s→30s），认证类失败才回登录页 | **高**：现在是启动失败就直接回登录 |
| 多账号历史 | 最多 5 条，按服务器+账号去重，选中直接登录，支持单条删除/清空 | 中 |
| FNID | 输入 6 位以上字母数字 ID → 调 `https://5ddd.com/api/v1/fn/con`（带 authx）拿内网/公网 IPv4/IPv6/中继地址 → 并发探测 1s 超时选第一个可达 | 低（除非要外网） |
| 访问码 | `x-access-code: base64(码)` + `x-access-source: app`，401/403/429 判定 | 低 |
| 中继模式 | `Cookie: music-token=...; mode=relay`，跟随最多 5 次 302 | 低 |

其中「**恢复页 + 重试计数 + 切换登录**」是这个 App 体验上最像成品的地方，也是本项目 `bootError` 直接甩错误文案的差距所在。

### 3.3 播放页：四个可单独拿走的点

1. **封面流（queue as cover flow）** —— `PlayerScreen.kt:1826-2011`。
   焦点落到右下「播放列表」按钮 → 中央键 → 当前曲封面从原位平移到屏幕中央，其余封面随后淡入（520ms → 300ms → 220ms 三段），标签最后出现；反向退场时中央封面独自飞回。
   它用「动画进度 provider + `graphicsLayer`/`offset` 里读」避免整页逐帧重组——这一点比动画本身更值得学。本项目的队列页是列表式，可选做成 Apple Music 的「正在播放 → 队列」平移动画。

2. **歌词逐帧插值滚动** —— `SmoothLyricProgress`（`PlayerScreen.kt:1381-1440`）。
   全局进度只有 250ms 一跳；歌词位置用「最新快照 + 当前帧时间」外推，再夹到时长内，暂停/seek 时重新锚定。本项目的歌词是「按 positionMs 直接算」，快速滚动会一顿一顿。

3. **控制栏隐藏策略** —— `revealPlayerChromeOnKey` / `dismissPlayerChromeOnBack`（`731-816`）。
   - 隐藏时按任意方向键：先**消费这次按键**（只唤出控制栏 + 聚焦播放键），不执行方向动作；
   - 中央键：`keyDown` 切换播放/暂停并唤出控制栏，同时必须消费随后的重复 down 与 keyUp，否则 keyUp 会点到刚聚焦的播放键、把状态又翻回去；
   - Back 分层：增益面板 → 封面流 → 控制栏 → 离开播放页。
   这套「消费 keyUp」的坑本项目现在没有，属于隐藏 bug。

4. **背景取色** —— `artworkAmbienceColor` / `artworkPosterSurfaceColor`（`2235-2510`）。
   用 Palette 取色 → OKLab 感知距离/加权 → 限 chroma ≤0.09、保证文字对比 ≥4.8:1 → 得到「暗而有色调」的面板色；封面不存在时用固定品牌中性色，不用标题哈希色。
   本项目播放页是「模糊封面 + 半透明黑」，两者不冲突；若想让播放页更像 Apple Music 的深色玻璃质感，这套算法可以直接照思路重写。

### 3.4 播放引擎

| 点 | 参考实现 | 说明 |
| --- | --- | --- |
| 鉴权注入 | `DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)` | 音频流不能走 `authx` 拦截器时，这是标准做法；本项目用 OkHttp 数据源也算等价 |
| 服务化 | `MediaSessionService` + `MediaController` | 后台播放、通知栏、蓝牙/遥控器媒体键；本项目是进程内 ExoPlayer，切后台会停 |
| 队列快照 | 队列 JSON 持久化（`PlaybackSnapshotCodec`），启动恢复队列与进度 | 本项目「队列持久化」在 roadmap P2 |
| 队列上限 | 活动队列 250 首 + 50 首/页预取（`MAX_ACTIVE_QUEUE_ITEMS`） | 防止 5,000 首歌的专辑把内存打爆 |
| FLAC | 自带 `media3-decoder-flac-1.10.1-libflac-1.5.0.aar`（四 ABI） | Media3 内置 FLAC 解 24bit 有兼容问题；本项目 24bit FLAC 尚未真机验证 |
| 增益 | `SoftwareGainAudioProcessor`（PCM 乘系数，0–20 dB，只影响本应用） | 电视音量不可控时的补丁，属于「有更好、没有也行」 |

### 3.5 歌手页与详情页骨架

参考项目的歌手页（`AuthenticatedApp.kt:2991-3070`）结构：

```
[返回圆钮]  [圆形头像 480]     歌手
                                张震岳
                                9 首歌曲 · 1 张专辑
                                [歌曲][专辑]  [▶ 播放全部]
                                ─────────────────────
                                1  跟着感觉走   跟着感觉走   张震岳   3:44
                                2  答案         跟着感觉走   张震岳   4:09
```

对本项目（`ui/screens/ArtistScreen.kt`，203 行）的差距：

- 参考项目把「歌手页 → 专辑 tab」做成横向大卡（封面 + 标题 + 年份），本项目是行内小卡；
- 曲目行有「序号 / 标题 / 专辑名(次行) / 歌手 / 时长」五列，且序号列固定宽、标题过长省略、专辑名作为第二行小字；
- 播放全部是白色实心胶囊，tab 选中态是「暗红底 + 珊瑚字」——本项目已经是白胶囊 + 下划线，视觉上更接近 Apple Music，**不要跟着改**；
- 歌手统计（`N 首歌曲 · M 张专辑`）本项目已实现。

结论：歌手页**只抄布局细节（五列曲目行、专辑横卡）**，不要抄配色。

### 3.6 显示适配：960dp 基准 + 4K 点对点

参考项目 `TvDisplay.kt`：设计基准 960×540dp，`density = 渲染像素宽 / 960`；1080p 下 density=2.0（与系统一致），4K 下 4.0，并通过 `preferredDisplayModeId` 请求面板最大模式。
好处：同一套 dp 在 1080p / 4K / 720p 上比例一致且 4K 真点对点。
代价：**所有以 px 标注的设计稿数字要除以 2 才能写进代码**。

本项目现在是 `density = 1`（1dp = 1px，1920×1080 基准），在 1080p 电视上等价，但：
- 遇到 720p 设备会整体溢出/裁切；
- 4K 电视上仍按 1080p 渲染再被系统放大，画面糊。

建议：不急着重构，但可以先把 `1920×1080` 的设定改成 `Density(2f)` + `960dp` 基准（数值全部 ÷2），一次改完就能兼顾 720p/4K。这是**结构性改动，风险中等**，可以放在 ISSUE-01 之后做。

### 3.7 工程质量

- 5 个 `core:*` 模块（model / data / lyrics / playback）+ `baselineprofile`，UI 只依赖接口；
- 70+ 单元测试 + `androidTest` 仪器测试（登录、焦点、播放、歌词布局）；
- `build-perf` 的**消融开关** `PERF_ABLATE_MASK`：构建期把某个渲染层关掉来定位掉帧，编译常量而非 `settings put`（避免设置残留导致「歌词莫名不显示」的假 bug）——这个思路很值得记；
- `.trellis/spec/frontend/android-tv-interaction.md`：一份 700+ 行的 TV 交互契约（焦点、返回、资源换代、队列、分页、歌词、错误态），几乎是「TV Compose 踩坑总集」。**这是整个参考项目里最值得读的一份文档**，建议直接读原文。

### 3.8 API 增量（本项目还没用到的端点）

| 端点 | 用途 | 备注 |
| --- | --- | --- |
| `GET /track/roam-start?deviceId` | 随机漫游起点（返回 current + next） | 参考项目首页「随机漫游」卡；服务端逐首下发，比客户端随机更「懂曲库」 |
| `GET /track/roam-next` / `roam-previous` | 漫游前后一首 | 需要 `relativeRoamId` |
| `GET /shared-library/list` | 共享媒体库列表 | 本项目未做 |
| `GET /track/metadata?guid` | 播放前刷新 `audioSpec` | 播放前必调，拿真实 codec/位数 |
| `GET /favorite-track/list?sort=favoriteAt,desc` | 收藏按收藏时间排序 | 本项目可能用的是默认序 |
| `sort=trackNo,asc` / `createdAt,desc` / `trackCount,desc` / `newTrackAddedAt,desc` | 各列表排序 | 参考项目注释：只有部分生效，实测为准 |

---

## 4. 不要照搬的部分

| 项 | 原因 |
| --- | --- |
| **许可证** | 参考项目是 **GPL-3.0**。整段复制代码 → 本项目必须 GPL 开源。只能「读思路、自己重写」，或明确接受 GPL。**这是最需要注意的一条** |
| 单文件 4,500 行 UI | `AuthenticatedApp.kt` 一个文件塞了首页/我的/详情/网格/分页/卡片/图标，改一处要重编译全部；本项目应保持按 screen 拆分 |
| 控制栏只有 3 个按钮 | 播放页没有上一首/下一首按钮（`next()`/`previous()` 在控制器里存在但 UI 从未调用），换歌只能进封面流——对遥控器用户不友好；本项目已有 ←/→ 切歌，保留 |
| 「我的」三段式左侧导航 | 与本项目 Apple Music 的顶部导航胶囊不一致，别改 |
| 图标全 Canvas 手绘 | 30+ 个 canvas 路径（星、喇叭、列表、CD…），维护成本高；本项目用 `Icons.kt` 集中管理已够 |
| 45 个 `perf-report-*.txt` / 证据截图散落根目录 | 工程卫生问题，不值得学 |
| 硬编码 `secret`/`apiKey`（加密混淆后仍可解） | 只是提高逆向门槛，不是安全边界；本项目明文常量同理，知道即可 |

---

## 5. 已放弃：A–Z 导航栏（2026-11-23 决定）

**不做。** 原因：

- 服务端不返回拼音/首字母（`track/list` 只有 title/album/artist），要做只能客户端算拼音——内置 6,700 字表或引第三方库，维护成本高于收益；
- TV 上「字母 rail + 列表」是两套焦点系统，rail 抢焦点会让上下键行为不确定，需要重画整张焦点图；
- 参考项目里也没有可对照的实现（只有「标题（A-Z）」排序菜单），没有现成交互答案可抄；
- 本项目资料库已有左栏（最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲）与排序按钮，定位需求已覆盖。

结论：不实现，也不引入拼音表 / `tinypinyin` 等依赖；后续需求若再提，按新需求重新评估。

---

## 6. 风险清单

| 风险 | 说明 | 处置 |
| --- | --- | --- |
| GPL 传染 | 参考项目 GPL-3.0；复制代码/大段改写都可能被认定衍生 | 只抄「算法/结构/交互结论」，代码自己写；文档里注明参考来源 |
| 服务端版本 | 参考项目面向 1.1.19 / 0.8.45，与本项目相同；但它的 `authx` 省略、`roam-*` 端点都是在这版验证的 | 换 NAS 版本要重测 |
| authx 是否真可选 | 实测参考 App 不带 authx 全通；但本项目已带，不必改。若要去掉，需在真机验证 `static/cover` 与 `track/stream` | 保持现状，低优先 |
| 4K 改造 | density 2 + 960dp 会推翻现有 1dp=1px 的所有标注 | 单独立项，改完用截图 diff 回归 |
| 封面流性能 | 参考项目为此写了 500 行注释解释「为什么不能在组合期读动画值」 | 若做，照它的 provider 写法，别自己发挥 |

---

## 7. 建议的下一步（按性价比）

1. **修 ISSUE-01（必做）**：`AppRoot` 改单屏路由 + `SaveableStateHolder`。这是「能不能用遥控器」的分水岭。**（已完成）**
2. **会话健壮性（1–2 天）**：token 进 Keystore 加密存储；启动失败分「网络类 → 重试页」与「认证类 → 登录页」；补 `user/me` 校验。
3. **播放页两个小修（半天）**：控制栏 keyUp 消费；歌词位置外推插值。**（已完成，见 qa-device 阶段三）**
4. **可选增强**：队列持久化（参考 `PlaybackSnapshotCodec` 思路）、随机漫游端点、4K/960dp 基准。

---

## 8. 关键文件索引（想深入时直接看这些）

| 主题 | 文件 |
| --- | --- |
| TV 交互契约（最值得读） | `.trellis/spec/frontend/android-tv-interaction.md` |
| 路由与页面骨架 | `app/src/main/java/com/fnmusic/tv/ui/AuthenticatedApp.kt` |
| 播放页 | `app/src/main/java/com/fnmusic/tv/ui/PlayerScreen.kt` |
| 播放控制器 | `core/playback/src/main/kotlin/com/fnmusic/tv/core/playback/PlaybackController.kt` |
| 播放服务/数据源 | `core/playback/src/main/kotlin/com/fnmusic/tv/core/playback/PlaybackService.kt` |
| 登录/会话 | `core/data/.../repository/SessionRepository.kt`、`security/SecureTokenStore.kt` |
| 连接解析（FNID/中继） | `core/data/.../server/ConnectionResolver.kt` |
| API 客户端 | `core/data/.../api/TrimMusicApi.kt`、`Dto.kt` |
| 仓库/缓存 | `core/data/.../repository/MusicRepository.kt` |
| 显示适配 | `app/src/main/java/com/fnmusic/tv/ui/TvDisplay.kt` |
| 保留态/分页 | `app/src/main/java/com/fnmusic/tv/ui/LibraryState.kt` |
