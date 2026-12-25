# 播放页「回声台」对齐轮 · 工作总结

> **历史文档（2026-11-25 注）**：本文的歌词部分（行级线性填充）已被「回声台同款歌词组件」取代（逐字填充 + 逐字弹跳辉光 + 译文行，见 `docs/design-spec.md` §8.1 与 `docs/qa-device.md` 阶段二十五 AC 用例）；其余版式/取色/控制条/封面流/增益结论仍有效。
>
> **2026-12-20 再注**：播放页已按用户决定改为 **Xbox 版 Apple Music 1:1**（封面 540×540 @ (80,212)、封面取色纯色背景 `#706255`、歌词 74/92 + 译文 30/60、30sp 曲名 + 动态波形框、封面无阴影；见 `docs/design-spec.md` §8 与 `docs/qa-device.md` 阶段四十三）。本文的 583 封面 / 横向渐变背景 / 44sp 曲名 / 88sp 歌词等**版式与取色结论全部作废**；控制条结构、封面流两段式返回、增益面板与软件增益的实现结论仍可参考。

> 日期：2026-11-23 · 版本：0.1.0（未发布）· 范围：播放页（`cn.fnnas.fnmusictv`）
> 目标：按用户要求，把音乐播放界面改成与参考第三方客户端「回声台」（`fn-music-tv` 1.1.2）**完全一致**。
> 参考素材：`参考代码/.../fn-music-tv-main`（GPL-3.0，只读参考）、`_ref_shots/11-player.png`、`12-controls.png`、`18-coverflow.png`。
>
> 许可说明：本轮的实现为**按参考项目的界面事实与交互结论重写**，没有复制其 Kotlin 源码；字体 `pingfang_medium.ttf` 取自参考项目资源目录，随本项目一起打包（如需对外发布请注意该字体的授权）。

---

## 1. 结论

- 1920×1080 下逐像素核对通过：封面 `80,175,583×583`、曲名/歌手字形带 `776–818 / 839–865`、歌词行 `485 / 657`、进度条 `94–1825 @ y≈888`、时间 `913–932`、三圆钮列 `1489–1818` —— **与参考截图误差 ≤ 2px**。
- 背景取色结果**逐点相同**：同一张封面，两侧在 `(10,10)` 都是 `59,59,59`，`(960,10)` 都是 `36,37,37`，`(1900,500)` 都是 `32–34`。
- 交互真机走通：任意键唤出控制条、↓ 焦点链、←/→ 快进 10 秒、增益面板 0–20 dB、队列封面流、返回分层。
- 剩余差异只剩「歌词逐字时间轴」这类**数据源差异**，见第 6 节。

---

## 2. 与回声台的对照

### 2.1 版式（实测）

| 元素 | 回声台（实测 / 源码 ×2） | 本项目（真机截图实测） | 偏差 |
| --- | --- | --- | --- |
| 封面 | x=80、y=175、583×583、圆角 32（**2026-11-24 按用户叠图对照收敛到 16**） | 同 | 0 |
| 曲名 | 44px Bold、字形顶 776 | 776–818 | 0 |
| 歌手 | 30px、字形顶 839 | 839–865 | 0 |
| 歌词框 | x=787、y=430、893×554 | 同 | 0 |
| 当前歌词行 | 88px Bold、字形顶 485 | 485–570 | 0–1 |
| 下一行 | 行块步进 173 | 657–740 | 0–1 |
| 进度条 | 14px 高、x 94–1826、中心 y 888 | 同 | 0 |
| 时间行 | 26px、字形顶 913 | 913–932 | 0 |
| 三圆钮 | 84px、列 1489–1818、中心 y≈1008 | 同 | 0 |
| 背景渐变 | 左端 = 氛围色 ×0.73125+0.025 | 同（见 §2.2） | 0 |

### 2.2 背景取色（同一张封面的实测采样）

| 采样点 | 回声台 | 本项目 |
| --- | --- | --- |
| (10,10) | 59,59,59 | 59,59,59 |
| (960,10) | 36,37,37 | 36,37,37 |
| (1900,500) | 32,33,34 | 32,33,34 |
| (960,1060) | 17,19,18 | 17,19,18 |

### 2.3 源码事实（转成 1dp=1px 后）

| 项 | 回声台（960dp 基准） | 本项目（1920px 基准） |
| --- | --- | --- |
| 左列宽度 | `weight 0.36`，padding 40/14/24/40 dp | padding 80/28/48/80 px |
| 封面 | `0.36×W − 54dp`、Rounded 16dp | 583px、圆角 32 |
| 歌词 | 44sp Bold / lineHeight 1.2em / 上下 padding 12dp | 88px / 106 / 24 |
| 控制条 | 高 124dp、左右 47dp、上下 8dp | 248 / 94 / 16 |
| 进度条 | 高 7dp、曲目白 20% / 已播白 45%、游标 2dp×8dp | 14 / 20% / 45% / 4×16 |
| 时间 | 13sp、白 72% | 26、0.72 |
| 圆钮 | 视觉 42dp / 热区 48dp / 间距 14dp | 84 / 96 / 28 |
| 封面流 | 封面 583、间距 8dp、三段入场 520/300/220ms | 16、同 |

---

## 3. 实现清单

| 文件 | 内容 |
| --- | --- |
| [`PlayerScreen.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/screens/PlayerScreen.kt) | 单屏播放页：左列/右列版式、根节点按键三态、5 秒收起、返回分层、封面流三段动画编排 |
| [`PlayerStyle.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerStyle.kt) | 播放页色板、PingFang 字族、全部几何常量（px） |
| [`PlayerBackdrop.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerBackdrop.kt) | 横向渐变 + 底部压暗；封面取色桥接；无封面占位 |
| [`Ambience.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/Ambience.kt) | 中位切分量化（≤24 色）+ 加权平均 + 归一化 + `tint` 常量覆盖 |
| [`PlayerLyrics.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerLyrics.kt) | 当前行置顶、隐藏已播、K 歌式逐行填充（按行跨度线性）、底部/顶部渐隐 |
| [`PlayerChrome.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerChrome.kt) | 进度条（可聚焦 + 点击跳转）、时间、三圆钮、增益面板、线性图标 |
| [`PlayerQueueFlow.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/player/PlayerQueueFlow.kt) | 等大封面流、当前曲平移入场、其余封面/标签分段渐显、浏览与确认 |
| [`GainAudioProcessor.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/player/GainAudioProcessor.kt) | 软件 PCM 增益（0–20 dB），无前瞻峰值限制器，0 dB 位精确直通 |
| [`PlayerController.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/player/PlayerController.kt) | 通过 `DefaultRenderersFactory.buildAudioSink` 注入处理器 |
| [`AppRoot.kt`](../fnmusictv/app/src/main/java/cn/fnnas/fnmusictv/ui/AppRoot.kt) | 播放页打开时下层页面退出组合树（单屏路由，焦点不再串层） |
| `res/font/pingfang_medium.ttf` | 与回声台相同的 PingFang Medium |

---

## 4. 关键实现

### 4.1 背景取色与渐变

1. 封面缩到 96px 内 → 中位切分量化到 24 个色块；
2. 按 `面积 × (0.12 + 饱和度×0.88) × (0.35 + 中间调×0.65) × 极值降权` 加权平均；
3. 低饱和 → 中性灰 `0.27 + avg×0.06`；高饱和 → HSV `明度 0.34 / 饱和度 0.10–0.32`；
4. 背景横向渐变混入页面底色 `#101214`（52% 处 58%、右端 65%），并叠加 `in×0.73125+0.025` 常量覆盖；
5. 换曲 650ms 线性过渡。

### 4.2 歌词

- 当前行在顶部，只组合「当前行 + 之后 12 行」，已播放的行不组合；
- 当前行用 `TextMeasurer` 预排版后由 `Canvas` 自绘：先画 20% 白底，再按「本行进度」逐行 `clipRect` 叠加纯白 —— 换行后的每一行依次填满，和回声台的逐字歌词观感一致；
- 填充进度 = `(position − 本行开始) / (下一行开始 − 本行开始)`，最后一行按 4 秒兜底；
- 进度只在绘制相读取，逐帧推进不触发重组；
- 歌词框上 40px / 下 200px 用 `DstIn` 渐变遮罩擦除。

### 4.3 控制条与按键

- 根节点 `focusProperties`：↓/→ 进度条；进度条 ↓ 收藏；收藏 ←/→ 增益/播放列表；↑ 回进度条；
- 任意键在收起态只唤出并消费；OK 在根节点切换播放/暂停并消费 KeyUp；
- 5 秒无操作收起，任何交互重置；
- 返回分层：增益面板 → 封面流 → 控制条 → 关闭播放页。

### 4.4 封面流

- 进度 `Animatable(0→1, 520ms)` 驱动「当前封面从原位平移到屏幕中央」，位移在 `offset {}` 里读；
- 其余封面 300ms、标签 220ms 分段渐显；退场 160/200ms + 中心封面 520ms 飞回；
- 所有封面等大、不做缩放；焦点在 `LazyRow` 上，←/→ 浏览、OK 切歌、返回关闭。

### 4.5 音频增益

- 0–20 级（1 级 = 1 dB），持久化到 `Prefs.gainLevel`；
- `GainAudioProcessor` 挂在 `DefaultAudioSink` 的处理器链上；0 dB 逐字节直通，其余按位深解码 → 乘增益 → 峰值限制 → 回写；
- 与回声台的差异：用无前瞻限制器（少 5ms 延迟、不需要 EOS 吐尾巴），极端增益下的瞬态失真略高。

---

## 5. 验证

### 5.1 离屏截图（Robolectric）

`gradle :app:testDebugUnitTest` → **42 个用例全部通过**（本轮结束时；现为 43）：

| 用例 | 覆盖 |
| --- | --- |
| `HomeScreenshotTest.renderPlayerRef` | 与 `_ref_shots/11-player.png` 同曲同页（真实 NAS 封面 + 参考歌词）的版式截图 |
| `HomeScreenshotTest.renderPlayer / PlayerChrome / PlayerQueue` | 常规播放页、控制条（增益 6 dB）、封面流 |
| `AmbienceTest` | 中位切分取色、灰/彩/暗封面、transparent、tint |
| `GainAudioProcessorTest` | 0 dB 直通、+6 dB、满幅限幅、float 编码 |
| `PlayerLyricsProgressTest` | 填充进度、越界钳制、最后一行兜底 |

### 5.2 真机（MuMu / Android 12，1920×1080，只用按键）

| 编号 | 用例 | 结果 | 证据 |
| --- | --- | --- | --- |
| E-01 | 同曲同页版式：封面 / 曲名 / 歌手 / 歌词 / 进度条 / 时间 / 三圆钮 | 通过（≤2px） | `dist/screenshots/device/echo-player.png` |
| E-02 | 背景取色与参考逐点一致 | 通过 | 同上 |
| E-03 | 任意键唤出控制条（消费按键，不暂停） | 通过 | — |
| E-04 | ↓ 焦点链：根 → 进度条（光晕）→ 收藏（白圆）→ ← 增益 / → 播放列表 | 通过 | 设备截图 |
| E-05 | 增益面板：OK 开合、←/→ 逐级、+3 dB | 通过 | `dist/screenshots/device/echo-gain.png` |
| E-06 | 队列封面流：开、←/→ 浏览、OK 切歌并退出 | 通过 | `dist/screenshots/device/echo-flow.png` |
| E-07 | 返回分层：收起控制条 → 关闭播放页 → 下层页面焦点正常 | 通过 | — |
| E-08 | 单屏路由：播放页打开时下层页面不参与焦点 | 通过 | — |

### 5.3 构建

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.12.1"
gradle :app:assembleDebug :app:testDebugUnitTest
adb connect 127.0.0.1:7555
adb install -r dist\飞牛音乐-fnmusictv-0.1.0.apk
```

---

## 6. 已知差异 / 未完成

| 项 | 说明 |
| --- | --- |
| 逐字歌词 | 服务端仅行级 LRC；当前行填充按行跨度线性估算，长间奏/拖长音时会与真实演唱有出入；回声台的在线逐字歌词源不可用 |
| 换行断点 | 回声台按逐字数据断行；本项目按 829px 宽自动换行，长句断点可能不同 |
| 封面解码 | 同图两侧解码/缩放不同，封面区域平均亮度差 5–10 级；版式与取色不受影响 |
| 增益限制器 | 无前瞻版本，+20 dB 的极端瞬态失真略高于回声台的前瞻限制器 |
| 播放出声 / FLAC 24bit | 模拟器仍无法确认，需电视实测（与上一轮相同） |
| 参考截图里的珊瑚色喇叭 | 截图时回声台的增益档位 > 0；本项目 0 dB 时图标为白色，调过增益后同样变珊瑚色 |
