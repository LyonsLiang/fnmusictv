# 文档索引

飞牛音乐 TV（`cn.fnnas.fnmusictv`）的配套文档。项目概览、交付物与快速开始见根目录 [README](../README.md)。

> **当前状态（2026-12-29 晚）**：正式包仍是 **0.1.2 / ui80**（`dist/飞牛音乐-fnmusictv-0.1.2-release.apk`，SHA-256 `e3bd0ba8…f41926`，未发新版）。2026-12-28 本地提交专辑取色色相簇（`a3f87f3`）、播放页暂停控制条常显（`b0fb185` / `b6bbbe5`）、歌手页默认版式重做及两轮修复（`68a7d4f` / `f1d1484` / `2b11fda` / `cdf2854`）及背景过渡修复（`2e9821d`）；vsync / ui81 / ui82 已于 2026-12-29 本地提交（`9586709` / `bd5963e` / `9588a70`）；2026-12-29 晚提交歌手页参考 1→9 收口（`de5169b`）、`David Tao` →「陶喆同名专辑」显示映射（`bb4ded2`）、代表专辑聚焦放大 1.043×（`426f43d`）与代表专辑返回路径修复（`f4c75a1`）。全量单测 **190 例 = 188 通过 + 2 跳过**；最新测试包 `_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（24,485,267 bytes，SHA-256 `6af9c834…633e`，含全部已提交改动）；最新真机记录 qa-device 44.59；最新交接 [`artist-up-path-2026-12-29`](../.dsh-handoff/handoff-session-artist-up-path-2026-12-29.md)。所有 2026-12-28/29 提交仅在本地 `main`，**未 push、未发版**。

> **根本需求（每次开窗先读）**：本项目是**电视应用（目标机：小米电视 S Mini LED 85" 2024 款，16:9；按 1920×1080 实现，不做 4K 渲染），一切以遥控器操控为核心**——方向键 + OK + 返回必须能走完所有功能；「当前位置」只允许存在**一个**焦点指示（不允许两处高亮叠加）；焦点在项间切换用平移动画、滑块宽度随内容宽度变化。完整条目见根 [README §0](../README.md)。

| 文档 | 适合谁 | 内容 |
| --- | --- | --- |
| [design-spec.md](./design-spec.md) | 设计 / 前端 | **v30**（2026-12-29：返回路径修复；v29 代表专辑聚焦放大 1.043×；v28 歌手页参考 1→9 收口 + 显示名映射；v27 背景过渡焦点触发）：按 `am素材/` 参考截图实测的 1080p 颜色、字号、间距、焦点与动效参数。含 Xbox 版播放页 / 专辑详情页 / 过渡页、全 App SF Pro、资料库五节滚动模型；2026-12-21 收尾：专辑封面圆角 28 / CSS 5 层阴影（预烘焙位图）、聚焦胶囊 5 层阴影（预烘焙位图）、滚动缓动 `cubic-bezier(0.4, 1, 0, 1)`、服务端优先 + 在线逐字补齐歌词（标签 / YRC / KRC / LRC，ui44 方案 C）、TTML 逐字 / 对唱左右对齐（ui51）、播放页版式校准与超长歌名渐隐（ui52）、**新版播放页右下角控件（ui53）**、**播放页翻译/歌词开关样式与焦点、歌词关闭左列平移、队列返回焦点、进入播放页去淡入、图标 P0+P1、专辑过渡页 1.6s 标称 / 约 1.5s 体感渐变（ui54～ui64）**、LRC 回落非当前行实心灰（整层 alpha）、专辑当前播放行波形高度 2.8..19.6（ui46）、顶栏气泡颜色 / 字重跟随与 240ms 过渡（ui47～ui48）、短专辑「更多」区块不被固定封面遮挡（ui49）、歌手页从专辑返回还原（ui50）与 §13 已知偏差；v20 已含 ui75～ui80 喜爱歌曲歌单 / 歌单详情专辑化 / 队列聚焦放大与回弹修复 / 首页双击退出 / 左切首帧回弹修复；**v21 非视觉变更：播放位置 / 动态波形改 vsync 帧驱动（`FramePacing.kt`，release 走 `withFrameNanos`，debug 保留 16ms 定时兼容 Robolectric），并记录小米电视 `com.miui.hybrid.tv` 快应用透明悬浮窗使全屏层 HWC `CLIENT`、播放页约 52fps 的性能陷阱（qa-device 44.47）；未改歌词辉光 / 模糊 / 逐字 / 翻译**；**v22（ui81 测试包）：队列封面流固定槽 540 / 间距 16 + 全局焦点进度（平移 ±24 与缩放 1.09 同源），相邻间隙恒 ≈15.7px、过渡帧不再重叠 / 不再有 24px 首帧跳变；删除 reanchor；`snapScroll` 同帧到位；方向键预取前方封面（qa-device 44.48）**；**v23（ui82 测试包）：在线歌词韩文 / 日文脚本校验与酷狗候选 score 优先，防中文空耳；`LyricsSourcePriorityTest` 9 例，全量 174 例；Vaundy《踊り子》真机日文原文 + 中文译文（qa-device 44.49）**；**v24（过渡页背景压暗测试包）：打开专辑过渡页与专辑详情页共用 `ArtworkTone.backdropColor`（暗暖褐，S 0.16–0.30 / V 0.28–0.36，兜底 `#574A3E`），白 / 亮封面不再白底白字或整屏发亮；`AlbumBackdropColorTest` 3 例，全量 177 例（qa-device 44.50）**；**v25（过渡页同色测试包）：过渡页与详情页统一 `COVER_URL_SIZE=1000` + `COVER_TARGET_PX=740` 同源取色，共用 `ArtworkTone.albumBackdropColor` / `albumBackdropBrush`（顶部原色、底部暗 10%）；过渡页 `tint` 直接存最终底色，摘要与详情封面 id 不一致时用详情封面重算；全量 177 例（qa-device 44.51）**；**v26（2026-12-28/29）：专辑过渡页 / 详情页取色改色相簇并保留色相（32×32 采样、15° 色相 × 3 明度档，取代 v25 的 `albumBackdropColor` 旧方案）、播放页暂停时底部控制条常显（恢复播放后 5 秒收起、增益胶囊仍 3 秒收回）、歌手页默认版式重做（14 首两行歌曲排行 / 68 圆钮 / 代表专辑起预模糊压暗 / 横向保边距 / 上翻无回弹）；qa-device 44.52～44.57（44.55 vsync / 队列 / 歌词复测、44.56 背景过渡焦点触发 + 600ms、44.57 歌手页 1→9 收口与显示名映射）**；**v27/v28（2026-12-29）：歌手页背景过渡改焦点区间 600ms；1→9 收口（圆钮 / 气泡 / 代表专辑 / 专辑行 / 焦点链 / 锚点）与显示名映射；v29：代表专辑 1160×580→1210×605 聚焦放大 1.043×、行边距 80 / 间距 40 / 9 号页右对齐、卡内文字与专辑行居中；v30：代表专辑左卡 ↑→第一行第一首（底部 ↑ 可回顶部）；qa-device 44.56～44.59** |
| [player-echo-parity.md](./player-echo-parity.md) | 项目 / 评审 | **历史**：播放页「回声台」对齐轮总结（逐像素对照、取色算法、控制条/封面流/增益）；**2026-12-20 起播放页已改为 Xbox 版式（design-spec §8），本文的 583 封面 / 横向渐变 / 88sp 歌词等只作历史** |
| [api.md](./api.md) | 后端 / 联调 | 飞牛音乐 API 签名算法、端点表、参数与错误码、已知限制（含 authx 可选性实测）、客户端要点 |
| [device-migration.md](./device-migration.md) | 上机 / 部署 | **上机调试准备**：迁内网 + 电视真机的环境清单（NAS 地址/端口/明文 HTTP、构建机与离线依赖、签名、小米电视开发者模式与 U 盘/adb 两种安装）、遥控器按键对照、逐页走查顺序、logcat 抓取、内网安全、验收 Checklist、命令速查，以及 **2026-12-26 电视性能陷阱：快应用透明悬浮窗**（播放页约 52fps 根因，§6.1） |
| [qa-device.md](./qa-device.md) | 测试 / 开发 | **阶段一～四十三 + 44.1～44.59** 真机 / 离屏验证记录：0.1.0 功能链路、逐页界面复刻、焦点 / 返回分层、资料库五节滚动模型、Xbox 1:1 复刻、全 App SF Pro、专辑封面 / 胶囊阴影 / 圆角、播放三角素材、顶栏字重、滚动缓动、Taylor Swift 新专辑歌词修复、标签歌词客户端接入、LRC 回落非当前行空心回归修复、恢复在线逐字与辉光、专辑阴影预烘焙性能修复、专辑当前播放行波形高度调整、顶栏气泡字重 / 颜色跟随、短专辑更多区块修复、歌手页返回还原、Apple Music TTML 逐字歌词、对唱左右对齐、对唱 person 计数修复、播放页版式校准与超长歌名渐隐、新版播放页右下角控件 / 翻译开关 / 增益弹层 / 图标抗锯齿、0.1.1 喜爱歌曲歌单 / 歌单详情专辑化 / 队列聚焦放大与回弹修复 / 首页双击退出（ui75～ui79）、0.1.2 队列左切首帧 24px 反向回弹修复（ui80）、播放页 60fps 根因（`com.miui.hybrid.tv` 快应用透明悬浮窗）与 vsync 帧驱动（未发布，44.47）、ui81 队列封面流固定槽 + 全局焦点进度（44.48）、ui82 在线歌词韩日文脚本校验与酷狗候选 score 优先（44.49）、过渡页背景压暗（44.50）、过渡页与详情页同色（44.51，后由 44.52 色相簇取代）、44.52 专辑过渡页 / 详情页色相簇取色（本地提交 `a3f87f3`）、44.53 播放页暂停控制条常显（本地提交 `b0fb185` / `b6bbbe5`）、44.54 歌手页默认版式重做与边距 / 回弹 / 背景修复（本地提交 `68a7d4f`～`cdf2854`）、44.55 2026-12-29 vsync / 队列 / 歌词真机复测、44.56 歌手页背景过渡、44.57 歌手页 1→9 收口（含演示视频）、44.58 代表专辑聚焦放大 1.043×（1160×580→1210×605、边距 80 / 间距 40 / 9 号页右对齐，含缩放录屏与全路径演示）、44.59 从底部按 ↑ 回顶部（打破 7↔8 循环，含「下到底部再上去」录屏）；含用例、结果、缺陷与修复、已知偏差 |
| [player-round-summary.md](./player-round-summary.md) | 项目 / 评审 | **历史**：播放页第一轮（Apple Music 版式）的交付记录，其版式已被「回声台」版式（2026-11-23~25）与 **Xbox 版式（2026-12-20 起，design-spec §8）** 先后取代，保留作为决策与修复过程的存档 |
| [roadmap.md](./roadmap.md) | 项目 | 已完成 / 待办与优先级（P0/P1/P2）；含 0.1.2、12-28/29 本地提交改动（色相簇 / 暂停控制条 / 歌手页重做 + 1→9 收口 + 显示名映射 + 代表专辑聚焦放大 / 背景过渡）、已提交 vsync / ui81 / ui82 与播放页 60fps 根因 |
| [ref-project-analysis.md](./ref-project-analysis.md) | 开发 | 参考第三方客户端（回声台，GPL-3.0）的实现分析：可借鉴的登录/播放/焦点方案与不可照搬项 |

## 相关产物

| 路径 | 内容 |
| --- | --- |
| [`../dist/飞牛音乐-fnmusictv-0.1.2-release.apk`](../dist/飞牛音乐-fnmusictv-0.1.2-release.apk) | **`dist/` 内最新正式包（2026-12-26，0.1.2 / ui80，`e3bd0ba8…f41926`；2026-12-29 仍为最新正式包，未发新版）** |
| `_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk` | **最新测试包**：2026-12-29 代表专辑返回路径修复（`f4c75a1`）+ 代表专辑聚焦放大（`426f43d`）+ 歌手页 1→9 收口（`de5169b`）+ `David Tao` →「陶喆同名专辑」显示映射（`bb4ded2`）+ 背景过渡 + vsync / ui81 / ui82（release、versionCode 3 / 0.1.2，24,485,267 bytes，SHA-256 `6af9c834…633e`）；全量单测 190 例 = 188 通过 + 2 跳过；电视已装同 SHA 包并 AOT；2026-12-29 底部 ↑ 回顶部实测 + 上下录屏，见 qa-device 44.59 / `_work/artist-featured-scale-2026-12-29/verify/REPORT-up-path.md` |
| `_work/apk/fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk` | 上一测试包：2026-12-29 代表专辑聚焦放大（`426f43d`）+ 歌手页 1→9 收口（`de5169b`）+ `David Tao` →「陶喆同名专辑」显示映射（`bb4ded2`）+ 背景过渡 + vsync / ui81 / ui82（`2a40c827…0d7c`）；已被 artist-up-path 取代；2026-12-29 1→9 真机通过 + 缩放录屏 + 全路径演示，见 qa-device 44.58 / `_work/artist-featured-scale-2026-12-29/verify/REPORT.md` |
| `_work/apk/fnmusictv-0.1.2-artist-gaps-2026-12-29.apk` | 上一测试包：2026-12-29 歌手页 1→9 收口（`de5169b`）+ `David Tao` →「陶喆同名专辑」显示映射（`bb4ded2`）+ 背景过渡 + vsync / ui81 / ui82（`7779b922…4ef71e`）；已被 artist-featured-scale 取代；2026-12-29 1→9 真机通过，见 qa-device 44.57 |
| `_work/apk/fnmusictv-0.1.2-artist-blur-2026-12-28.apk` | 上一测试包：2026-12-28 本地提交的色相簇 / 暂停控制条 / 歌手页重做 + vsync / ui81 / ui82（`2ebe976f…159a4`）；2026-12-29 44.55 真机复测通过；已被 artist-gaps 取代 |
| `_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk` | 上一测试包：过渡页与详情页同色（44.51；SHA-256 `aa773e6f…4a158`）；单测 177 例；已被 12-28 artist-blur 测试包取代 |
| `_work/apk/fnmusictv-0.1.2-lyric-jp-fix-2026-12-26.apk` | 更早测试包：ui82 歌词脚本校验 + ui81 队列几何 + vsync（SHA-256 `d3db90ac…e4a3e`）；单测 174 例；已被后续测试包取代 |
| `_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk` | 更早测试包：ui81 队列几何 + vsync（SHA-256 `121b0f4d…dcde4`）；单测 170 例；已被后续测试包取代 |
| `_work/apk/fnmusictv-0.1.2-vsync-test-2026-12-26.apk` | 更早测试包：vsync 改动（SHA-256 `53d99468…2670c`）；单测 169 例；已被后续测试包取代 |
| [`../dist/飞牛音乐-fnmusictv-0.1.1-release.apk`](../dist/飞牛音乐-fnmusictv-0.1.1-release.apk) / [`../dist/飞牛音乐-fnmusictv-0.1.0-release.apk`](../dist/飞牛音乐-fnmusictv-0.1.0-release.apk) | 历史正式包（0.1.1 `e4150cf5…6e65d301`；0.1.0 ui64 `83c0c3e6…15baa`，2026-12-24） |
| [`../dist/飞牛音乐-fnmusictv-0.1.0.apk`](../dist/飞牛音乐-fnmusictv-0.1.0.apk) | debug 安装包（历史） |
| [`../dist/fnmusictv-src.zip`](../dist/fnmusictv-src.zip) | 源码快照（**仍为 2026-12-24 ui64 快照，147 文件**；含 ui54～ui64 播放页交互 / 图标优化 / 入场与性能修复 / 专辑过渡页 / 测试，**未含 0.1.1 / 0.1.2 与 2026-12-26 之后改动（2026-12-28 本地提交的色相簇 / 暂停控制条 / 歌手页重做、2026-12-29 提交的 vsync / 队列 / 歌词与歌手页 1→9 收口 / 显示名映射）**，待下次发版刷新） |
| [`../dist/飞牛音乐-fnmusictv-0.1.0-preprod-*.zip`](../dist) | 历史预生产源码包（2026-11-25 / 11-26，不再更新） |
| [`../dist/screenshots/`](../dist/screenshots) | 离屏渲染截图（Robolectric，19 张） |
| [`../dist/screenshots/device/`](../dist/screenshots/device) | 真机运行截图（144 张） |
| [`../dist/docs/`](../dist/docs) | 文档快照（本目录 + 根 README / CHANGELOG；**2026-12-29 同步**，由主 agent 随本轮文档更新统一刷新） |
| [`../CHANGELOG.md`](../CHANGELOG.md) | 版本历史 |

## 阅读顺序建议

0. **新窗口/接手**：先看 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md)（交接索引 → 最新交接 → 环境速查 → 下一步）；
   要开实验分支先看 [`../EXPERIMENTS.md`](../EXPERIMENTS.md)（分支 / tag / 台账 / 实验纪律）；
1. 再看根目录 README，了解功能、交付物与安装方式；
2. 想核对像素/交互 → design-spec（v30；资料库见 §5 / §5.1、最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲页滚动模型见 §5 / §12、专辑页见 §7、Xbox 版播放页 / 歌词见 §8、打开专辑过渡页见 §12、正在播放空态页见 §9、登录页见 §11、已知偏差见 §13；电视侧 52fps 性能陷阱见 §8.1 / §11.9）；
3. 想了解播放页为什么长这样、怎么对齐的 → 当前实现看 design-spec §8（Xbox 版，2026-12-20）；回声台版历史看 player-echo-parity（含逐像素对照与剩余差异）；
4. 想接服务端 → api；
5. 想复现测试或了解已知问题 → qa-device（阶段一～四十三 + 44.1～44.59）+ roadmap。

> 跨会话交接：先看 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md)（含根本需求、硬规矩、环境速查与完整索引）。
> 最新交接：[`artist-up-path-2026-12-29`](../.dsh-handoff/handoff-session-artist-up-path-2026-12-29.md)（底部 ↑ 回顶部：代表专辑左卡 ↑→第一行第一首 + 上下录屏）→ [`artist-featured-scale-2026-12-29`](../.dsh-handoff/handoff-session-artist-featured-scale-2026-12-29.md)（代表专辑聚焦放大 1.043× + 9 号页右对齐 + 缩放录屏 / 全路径演示）→ [`artist-gaps-2026-12-29`](../.dsh-handoff/handoff-session-artist-gaps-2026-12-29.md)（歌手页 1→9 收口 + 显示名映射 + 21s 演示视频）→ [`artist-fade-and-gaps-2026-12-29`](../.dsh-handoff/handoff-session-artist-fade-and-gaps-2026-12-29.md)（背景过渡修复）→ [`lyric-script-2026-12-26`](../.dsh-handoff/handoff-session-lyric-script-2026-12-26.md)（ui82 在线歌词韩日文脚本校验）→ [`queue-geometry-2026-12-26`](../.dsh-handoff/handoff-session-queue-geometry-2026-12-26.md)（ui81 队列固定槽 / 全局焦点进度）→ [`lyric-vsync-2026-12-26`](../.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md)（播放页 60fps 根因快应用悬浮窗 + vsync 帧驱动）→ [`queue-rebound-fix-2026-12-26`](../.dsh-handoff/handoff-session-queue-rebound-fix-2026-12-26.md)（队列到位回弹修复；0.1.1）→ [`playlist-album-style-2026-12-26`](../.dsh-handoff/handoff-session-playlist-album-style-2026-12-26.md)（喜爱歌曲 / 歌单详情 / 队列聚焦放大；ui75～ui79）→ [`release-ui64-2026-12-24`](../.dsh-handoff/handoff-session-release-ui64-2026-12-24.md)（0.1.0 ui64 发版）。更早交接与这台电视的性能陷阱清单见索引；2026-12-28/29 变更见上述 handoff、CHANGELOG 与 qa-device 44.52～44.58。
> 事实以根 [CHANGELOG](../CHANGELOG.md)、[qa-device 阶段四十三 / 44.1～44.59](./qa-device.md)、`dist/飞牛音乐-fnmusictv-0.1.2-release.apk`（2026-12-26，0.1.2 / ui80，`e3bd0ba8…f41926`）与最新测试包 `_work/apk/fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（`6af9c834…633e`，2026-12-29 返回路径修复 + 代表专辑聚焦放大 + 歌手页 1→9 收口 + 显示名映射；见 qa-device 44.59）为准。

> 播放页的旧版记录（Apple Music 式、回声台式）只保留在 player-round-summary / player-echo-parity 与 qa-device 阶段三 / 四 / 二十五，作为过程存档，不代表当前实现（当前为 2026-12-20 Xbox 版式）。
