# 播放页功能轮 · 工作总结

> **历史文档**：本页记录的是播放页第一轮（Apple Music 版式：模糊封面背景、80sp 连续滚动歌词、7 键控制条）。
> 2026-11-23 起，播放页已按用户要求整体改为「回声台」版式，v3 的播放页数值与实现均已被取代；2026-12-20 起播放页又按用户决定改为 **Xbox 版 Apple Music 1:1**（design-spec §8 / qa-device 阶段四十三），回声台版数值同样已被取代；
> 当前规范见 [design-spec.md](./design-spec.md)（v6），本轮总结见 [player-echo-parity.md](./player-echo-parity.md)。
> 本页保留作为第一轮的决策与修复过程存档。

> 日期：2026-11-23 · 版本：0.1.0（未发布）· 范围：播放页（`cn.fnnas.fnmusictv`）
> 决策：UI 与交互参考 Xbox 版 Apple Music；实现思路借鉴第三方项目「回声台」（GPL-3.0），**未复制其代码**。

---

## 1. 目标

把播放页从「能看」补到「能用」：氛围背景、连续歌词、可聚焦控制条、队列封面流，全部要能在遥控器上走通，并与 design-spec v3 的数值一致。

---

## 2. 交付内容

| 功能 | 说明 | 主要文件 |
| --- | --- | --- |
| 氛围背景 | 封面主色 → OKLab 压暗（L=0.20、chroma ≤0.05，保留色相）→ 暗底 + 同色光晕 + 模糊封面 + 白蒙层；换曲 700ms 渐变 | [`Ambience.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/Ambience.kt)、[`PlayerBackdrop.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerBackdrop.kt) |
| 连续歌词 | 行内进度 0..1 × 行距 185px，切行无缝；当前行 ±4 行、80sp SemiBold | [`PlayerLyrics.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerLyrics.kt) |
| 逐帧位置 | 250ms 快照 + 16ms 外推，歌词与进度游标共用一条位置曲线 | [`SmoothPosition.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/SmoothPosition.kt) |
| 控制条 | 可聚焦进度条（点击跳转、←/→ 10s、按住 2s）+ 7 键：随机 / 上一首 / 播放暂停 / 下一首 / 循环 / 收藏 / 队列 | [`PlayerChrome.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerChrome.kt) |
| 按键分层 | 收起时任意键只唤出并消费；OK 三态；返回三层；5 秒自动隐藏（聚焦不收起，任意键重置） | [`PlayerScreen.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/screens/PlayerScreen.kt) |
| 队列封面流 | 全屏横向封面流（卡片 420、间距 36），←/→ 浏览、OK 跳播、返回关闭；当前曲标记「正在播放」 | [`PlayerQueueFlow.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerQueueFlow.kt) |
| 音质行 | `无损 · 16 位/44.1 kHz · FLAC` / `320 kbps · MP3` | `PlayerScreen.kt` |
| 播放引擎 | `seekTo`/`seekBy` 以真实位置为准并钳制；新增 `playAt(index)` 保留队列跳播 | [`PlayerController.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/player/PlayerController.kt) |
| 纯函数层 | 插值、进度、歌词行定位、封面流边界、时间格式 | [`PlayerMath.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerMath.kt) |

---

## 3. 关键实现

### 3.1 播放位置：快照 + 外推

- Media3 的进度回调约 250ms 一次，直接画会让歌词/游标「一秒一跳」；
- 以最新快照为锚点，每 16ms 写一次外推值；快照与预期差 >700ms 时重建锚点（seek / 卡顿 / 切曲）；
- 消费方只在绘制相（`Canvas`）与摆放相（`Modifier.offset { }`）读这个取值函数，**不触发重组**。

> 用 16ms 定时而非 `withFrameNanos`：Robolectric 的帧回调是零延迟任务，逐帧循环会把离屏截图测试灌满（实测直接卡死）。

### 3.2 按键三态与返回分层

| 状态 | OK | 方向键 | 返回 |
| --- | --- | --- | --- |
| 控制条收起 | 唤出控制条（消费按键） | 同上 | 关闭播放页 |
| 控制条可见 · 焦点在根节点 | 播放/暂停（消费 KeyUp） | ←/→ 快进 10s；↓ 进进度条 | 收起控制条 |
| 控制条可见 · 焦点在控件 | 交给控件 | 焦点导航 | 先收控制条 |
| 封面流打开 | 播放浏览项并关闭 | ←/→ 浏览 | 关闭封面流 |

### 3.3 焦点图

满屏根节点下几何搜索找不到控制条（与首页 BUG-02 同类），因此全部用显式 `focusProperties`：

```
根节点 ──↓──> 进度条 ──↓──> 播放键
  ↑            ↑              ↑
  └── 进度条 ──┘   按钮行 ←/→ 首尾相接
```

### 3.4 封面取色

1. 封面缩到 64px 内 → 4bit/通道直方图（4096 桶）；
2. 按 `像素数 × (0.18 + 饱和度) × (0.25 + 亮度)` 选主色；
3. 主色转 OKLab → 亮度定值、色度限幅（灰色封面不会凭空上色）；
4. `base L=0.20 / glow L=0.34 / surface L=0.27`，白字对比度 >4.5。

---

## 4. 过程中发现并修复的问题

| 编号 | 现象 | 根因 | 处理 |
| --- | --- | --- | --- |
| PR-01 | 焦点从根节点按 ↓ 不进进度条 | 满屏节点下几何搜索不命中 | 显式 `focusProperties { down = progressFocus }` |
| PR-02 | 5 秒定时器在焦点刚移进控制条时把控制条收起 | 定时器到点未复查焦点 | 到点再查一次 + 任意按键重置计时 |
| PR-03 | 打开封面流时焦点被抢回根节点 | 控制条收起的「归还焦点」逻辑与封面流冲突 | 封面流打开期间不归还焦点 |
| PR-04 | 从「正在播放」进入后按键落到下层导航栏 | 首帧焦点目标未挂载，单次 `requestFocus` 被丢弃 | 1 秒内重试，拿到焦点即停 |
| PR-05 | 离屏截图测试卡死 | 逐帧循环 / 无限动画产生零延迟帧任务 | 16ms 定时外推、40ms 均衡器节拍 |
| PR-06 | 封面流离屏截图偶发全黑 | 整层 alpha 入场动画未推进 | 去掉内层入场动画，淡入交给外层 `AnimatedVisibility` |

---

## 5. 验证

### 5.1 单元测试

`gradle :app:testDebugUnitTest` → **34 个用例全部通过**（新增 16 个）：

| 用例 | 数量 | 覆盖 |
| --- | --- | --- |
| `PlayerMathTest` | 9 | 时间格式、进度、插值与钳制、歌词行/行内进度、封面流边界、比例→毫秒 |
| `AmbienceTest` | 7 | sRGB↔线性、OKLab 往返、限幅、纯色/灰色/半透明/空输入 |
| `HomeScreenshotTest` | 10 | 新增 `playerchrome`、`playerqueue` 两张离屏截图 |

### 5.2 真机（MuMu / Android 12，只用遥控器按键）

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| P-01 | 4 张不同封面 → 背景主色跟随 | 通过 | `dist/screenshots/device/device-09/10` |
| P-02 | 歌词 0:14→0:15 连续上滚、切行不跳 | 通过 | `device-09-player.png` |
| P-03 | 音质行（FLAC / MP3） | 通过 | 同上 |
| P-04 | 收起态按 ↓ 只唤出、不切歌 | 通过 | 设备截图 |
| P-05 | 焦点链 根 → 进度条 → 播放键 → 按钮行 | 通过 | `device-09-player.png` |
| P-06 | 进度条快进 0:07 → 0:29 | 通过 | `device-12-player-seek.png` |
| P-07 | 根节点 OK 与播放键 OK 切换 | 通过 | 设备截图 |
| P-08 | 返回分层：收控制条 → 关闭播放页 | 通过 | 设备截图 |
| P-09 | 封面流打开 / 浏览 / 跳播 / 关闭 | 通过 | `device-11-queue-flow.png` |
| P-10 | 5 秒自动隐藏；聚焦 6 秒不收起 | 通过 | 设备截图 |
| P-11 | 「正在播放」入口进入后按键生效 | 通过 | — |

---

## 6. 交付物

| 文件 | 说明 |
| --- | --- |
| [`dist/飞牛音乐-fnmusictv-0.1.0.apk`](../dist/飞牛音乐-fnmusictv-0.1.0.apk) | 可安装 APK（已装到模拟器验证启动） |
| [`dist/fnmusictv-src.zip`](../dist/fnmusictv-src.zip) | 源码快照 |
| [`dist/screenshots/`](../dist/screenshots) | 11 张离屏截图（新增 `player-chrome`、`player-queue`） |
| [`dist/screenshots/device/`](../dist/screenshots/device) | 12 张真机截图（新增 `device-09`～`device-12`） |
| [`docs/design-spec.md`](./design-spec.md) | v3：播放页 8.1 版式 / 8.2 交互 / 8.3 封面流 |
| [`docs/qa-device.md`](./qa-device.md) | 阶段三：播放页功能验证（P-01～P-11） |
| [`CHANGELOG.md`](../CHANGELOG.md) | 「新增 · 播放页」与修复条目 |
| [`docs/roadmap.md`](./roadmap.md) | P0 补播放页四项；P1 更新为真机验证与设置项 |

构建/验证命令：

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.12.1"
gradle :app:assembleDebug :app:testDebugUnitTest
adb connect 127.0.0.1:7555
adb install -r dist\飞牛音乐-fnmusictv-0.1.0.apk
```

---

## 7. 决策记录

- **A–Z 导航栏：不做**（2026-11-23）。服务端无拼音/首字母数据、TV 上双焦点系统成本高、参考项目也没有现成实现；本项目资料库左栏 + 排序按钮已覆盖定位需求。原设计方案已从 [`docs/ref-project-analysis.md`](./ref-project-analysis.md) 移除，只保留决策记录。
- **参考项目代码不复制**（GPL-3.0）：只借鉴交互结论（按键三态、消费 KeyUp、逐帧外推、封面流），实现全部重写。
- **控制条默认收起**：沿用 Xbox 版 Apple Music 的行为，已真机验证。

---

## 8. 未完成 / 下一步

| 项 | 说明 |
| --- | --- |
| 播放出声 / FLAC 24bit 直通 | 模拟器无法确认，需电视实测 |
| 播放失败重试入口 | 当前仅 toast，播放页内没有重试/跳过按钮 |
| 软件增益面板 | 参考项目有 0–20dB（需自定义 `AudioProcessor`），本轮未做 |
| 队列持久化 | 重启后恢复队列与进度；封面流选曲后进度从 0 开始 |
| 设置项接逻辑 | 语言 / 访问限制 / 辅助功能 / 控制器提示 / 更大字体；歌词字号尚未接到播放页 |
| 4K / 720p 适配 | 仍为 `density=1`（1080p 基准），改 960dp 基准需重算全部标注 |
