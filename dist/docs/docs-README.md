# 文档索引

飞牛音乐 TV（`cn.fnnas.fnmusictv`）的配套文档。项目概览、交付物与快速开始见根目录 [README](../README.md)。

> **当前状态（2026-12-24）**：ui64 / 单测 127 例 / qa-device 44.1～44.44 / `dist/` APK SHA-256 `83c0c3e6…15baa`；完整交接与硬规矩见 [`.dsh-handoff/README.md`](../.dsh-handoff/README.md)。

> **根本需求（每次开窗先读）**：本项目是**电视应用（目标机：小米电视 S Mini LED 85" 2024 款，16:9；按 1920×1080 实现，不做 4K 渲染），一切以遥控器操控为核心**——方向键 + OK + 返回必须能走完所有功能；「当前位置」只允许存在**一个**焦点指示（不允许两处高亮叠加）；焦点在项间切换用平移动画、滑块宽度随内容宽度变化。完整条目见根 [README §0](../README.md)。

| 文档 | 适合谁 | 内容 |
| --- | --- | --- |
| [design-spec.md](./design-spec.md) | 设计 / 前端 | **v18**：按 `am素材/` 参考截图实测的 1080p 颜色、字号、间距、焦点与动效参数。含 Xbox 版播放页 / 专辑详情页 / 过渡页、全 App SF Pro、资料库五节滚动模型；2026-12-21 收尾：专辑封面圆角 28 / CSS 5 层阴影（预烘焙位图）、聚焦胶囊 5 层阴影（预烘焙位图）、滚动缓动 `cubic-bezier(0.4, 1, 0, 1)`、服务端优先 + 在线逐字补齐歌词（标签 / YRC / KRC / LRC，ui44 方案 C）、TTML 逐字 / 对唱左右对齐（ui51）、播放页版式校准与超长歌名渐隐（ui52）、**新版播放页右下角控件（ui53）**、**播放页翻译/歌词开关样式与焦点、歌词关闭左列平移、队列返回焦点、进入播放页去淡入、图标 P0+P1、专辑过渡页 1.6s 标称 / 约 1.5s 体感渐变（ui54～ui64）**、LRC 回落非当前行实心灰（整层 alpha）、专辑当前播放行波形高度 2.8..19.6（ui46）、顶栏气泡颜色 / 字重跟随与 240ms 过渡（ui47～ui48）、短专辑「更多」区块不被固定封面遮挡（ui49）、歌手页从专辑返回还原（ui50）与 §13 已知偏差 |
| [player-echo-parity.md](./player-echo-parity.md) | 项目 / 评审 | **历史**：播放页「回声台」对齐轮总结（逐像素对照、取色算法、控制条/封面流/增益）；**2026-12-20 起播放页已改为 Xbox 版式（design-spec §8），本文的 583 封面 / 横向渐变 / 88sp 歌词等只作历史** |
| [api.md](./api.md) | 后端 / 联调 | 飞牛音乐 API 签名算法、端点表、参数与错误码、已知限制（含 authx 可选性实测）、客户端要点 |
| [device-migration.md](./device-migration.md) | 上机 / 部署 | **上机调试准备**：迁内网 + 电视真机的环境清单（NAS 地址/端口/明文 HTTP、构建机与离线依赖、签名、小米电视开发者模式与 U 盘/adb 两种安装）、遥控器按键对照、逐页走查顺序、logcat 抓取、内网安全、验收 Checklist、命令速查 |
| [qa-device.md](./qa-device.md) | 测试 / 开发 | **阶段一～四十三 + 44.1～44.37** 真机 / 离屏验证记录：0.1.0 功能链路、逐页界面复刻、焦点 / 返回分层、资料库五节滚动模型、Xbox 1:1 复刻、全 App SF Pro、专辑封面 / 胶囊阴影 / 圆角、播放三角素材、顶栏字重、滚动缓动、Taylor Swift 新专辑歌词修复、标签歌词客户端接入、LRC 回落非当前行空心回归修复、恢复在线逐字与辉光、专辑阴影预烘焙性能修复、专辑当前播放行波形高度调整、顶栏气泡字重 / 颜色跟随、短专辑更多区块修复、歌手页返回还原、Apple Music TTML 逐字歌词、对唱左右对齐、对唱 person 计数修复、播放页版式校准与超长歌名渐隐、新版播放页右下角控件 / 翻译开关 / 增益弹层 / 图标抗锯齿等；含用例、结果、缺陷与修复、已知偏差 |
| [player-round-summary.md](./player-round-summary.md) | 项目 / 评审 | **历史**：播放页第一轮（Apple Music 版式）的交付记录，其版式已被「回声台」版式（2026-11-23~25）与 **Xbox 版式（2026-12-20 起，design-spec §8）** 先后取代，保留作为决策与修复过程的存档 |
| [roadmap.md](./roadmap.md) | 项目 | 已完成 / 待办与优先级（P0/P1/P2） |
| [ref-project-analysis.md](./ref-project-analysis.md) | 开发 | 参考第三方客户端（回声台，GPL-3.0）的实现分析：可借鉴的登录/播放/焦点方案与不可照搬项 |

## 相关产物

| 路径 | 内容 |
| --- | --- |
| [`../dist/飞牛音乐-fnmusictv-0.1.0-release.apk`](../dist/飞牛音乐-fnmusictv-0.1.0-release.apk) | **`dist/` 内最新正式包（2026-12-24，`83c0c3e6…15baa`，与 ui64 同一构建）** |
| `_work/apk/fnmusictv-0.1.0-release-ui64-2026-12-24.apk` | **最新测试包（与 `dist/` 正式包同一构建）**：`83c0c3e6…15baa`；单测 127 例；电视已装同 SHA 包并 AOT |
| [`../dist/飞牛音乐-fnmusictv-0.1.0.apk`](../dist/飞牛音乐-fnmusictv-0.1.0.apk) | debug 安装包（历史） |
| [`../dist/fnmusictv-src.zip`](../dist/fnmusictv-src.zip) | 源码快照（2026-12-24 重新打包，含 ui54～ui64 播放页交互 / 图标优化 / 入场与性能修复 / 专辑过渡页 / 测试，147 文件） |
| [`../dist/飞牛音乐-fnmusictv-0.1.0-preprod-*.zip`](../dist) | 历史预生产源码包（2026-11-25 / 11-26，不再更新） |
| [`../dist/screenshots/`](../dist/screenshots) | 离屏渲染截图（Robolectric，19 张） |
| [`../dist/screenshots/device/`](../dist/screenshots/device) | 真机运行截图（144 张） |
| [`../dist/docs/`](../dist/docs) | 文档快照（本目录 + 根 README / CHANGELOG；**2026-12-24 已随 ui64 发版刷新**） |
| [`../CHANGELOG.md`](../CHANGELOG.md) | 版本历史 |

## 阅读顺序建议

0. **新窗口/接手**：先看 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md)（交接索引 → 最新交接 → 环境速查 → 下一步）；
   要开实验分支先看 [`../EXPERIMENTS.md`](../EXPERIMENTS.md)（分支 / tag / 台账 / 实验纪律）；
1. 再看根目录 README，了解功能、交付物与安装方式；
2. 想核对像素/交互 → design-spec（v18；资料库见 §5 / §5.1、最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲页滚动模型见 §5 / §12、专辑页见 §7、Xbox 版播放页 / 歌词见 §8、打开专辑过渡页见 §12、正在播放空态页见 §9、登录页见 §11、已知偏差见 §13）；
3. 想了解播放页为什么长这样、怎么对齐的 → 当前实现看 design-spec §8（Xbox 版，2026-12-20）；回声台版历史看 player-echo-parity（含逐像素对照与剩余差异）；
4. 想接服务端 → api；
5. 想复现测试或了解已知问题 → qa-device（阶段一～四十三 + 44.1～44.44）+ roadmap。

> 跨会话交接：先看 [`../.dsh-handoff/README.md`](../.dsh-handoff/README.md)（含根本需求、硬规矩、环境速查与完整索引）。
> 最新交接：[`album-splash-timing-2026-12-24`](../.dsh-handoff/handoff-session-album-splash-timing-2026-12-24.md)（专辑过渡页延时与渐变；ui64）→ [`queue-flyback-perf-2026-12-24`](../.dsh-handoff/handoff-session-queue-flyback-perf-2026-12-24.md)（队列选曲封面飞回卡顿；ui63）→ [`player-translate-style-2026-12-24`](../.dsh-handoff/handoff-session-player-translate-style-2026-12-24.md)（翻译开关样式；ui62）→ [`player-entry-fade-2026-12-24`](../.dsh-handoff/handoff-session-player-entry-fade-2026-12-24.md)（进入播放页遮罩；ui61）→ [`icon-optimization-2026-12-24`](../.dsh-handoff/handoff-session-icon-optimization-2026-12-24.md)（图标 P0+P1；ui60）→ [`player-toggles-2026-12-24`](../.dsh-handoff/handoff-session-player-toggles-2026-12-24.md)（翻译/歌词开关、左列平移、队列返回焦点；ui59）→ [`player-focus-2026-12-23`](../.dsh-handoff/handoff-session-player-focus-2026-12-23.md)（控制条焦点入口；ui54）。更早交接与**这台电视的性能陷阱清单**见索引；**新做界面前先读** [`featured-jank-2026-12-01`](../.dsh-handoff/handoff-session-featured-jank-2026-12-01.md)。
> 事实以根 [CHANGELOG](../CHANGELOG.md)、[qa-device 阶段四十三 / 44.1～44.44](./qa-device.md) 与 `dist/飞牛音乐-fnmusictv-0.1.0-release.apk`（2026-12-24，`83c0c3e6…15baa`）为准。

> 播放页的旧版记录（Apple Music 式、回声台式）只保留在 player-round-summary / player-echo-parity 与 qa-device 阶段三 / 四 / 二十五，作为过程存档，不代表当前实现（当前为 2026-12-20 Xbox 版式）。
