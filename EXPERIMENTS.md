# 实验管理台账（EXPERIMENTS）

> 项目进入实验阶段后的**唯一登记处**。每个实验：开分支 → 记一行 → 验证 → 要么合并进 `main`，要么留着不合并。
> 稳定基线是 tag **`baseline-v0.1.0`**（2026-11-27）。`main` 永远保持「真机可交付」状态。

---

## 1. 工作流（每个实验照抄）

```bash
cd /path/to/am_tv          # 仓库根 = am_tv/（不是 fnmusictv/）

# ① 从 main 开实验分支
git checkout main && git pull --ff-only 2>/dev/null; git checkout -b experiment/<名字>

# ② 改代码 → 构建 → 装电视 → 按键回归（见下节命令）
# ③ 台账登记：在 §3 表格加一行，填动机 / 状态 / 分支 / 结论
# ④ 收口
#    合并进主线：git checkout main && git merge --no-ff experiment/<名字> && git tag exp-<名字>-ok
#    放弃：      git checkout main && git branch -D experiment/<名字>   （台账标 ❌ 并写原因）
# ⑤ 同步文档（硬规矩）：design-spec / qa-device / CHANGELOG / README，改完一起提交
```

**分支命名**：`experiment/<kebab-名字>`，例如 `experiment/lyric-smooth-scroll`。
**tag 约定**：`baseline-v0.1.0`（稳定基线）、`exp-<名字>-ok`（实验验证通过）、`release-<版本>`（发版）。

### 构建 / 部署 / 回归（本项目固定命令）

```bash
cd /path/to/am_tv/fnmusictv
JAVA_HOME=/path/to/am_tv/tools/jdk-21 \
/path/to/am_tv/tools/gradle-8.14/bin/gradle \
  -g /path/to/am_tv/tools/gradle-home --console=plain \
  -Pandroid.builder.sdkDownload=false :app:assembleRelease
# 签名：build-tools 36.0.0 的 zipalign + apksigner，keystore 在 tools/fnmusictv-release.keystore
bash /path/to/am_tv/_work/tv/deploy.sh     # 装 + AOT 编译 + 启动
```

**验收以按键为准**：`adb shell input keyevent 19/20/21/22/23/4`（间隔 300–800ms），
触屏能点不算完成；单测 `:app:testDebugUnitTest`（104 例，其中 2 个真实 NAS 冒烟需配环境变量，见 §5）。

---

## 2. 截图怎么管

`dist/screenshots/` 已不再逐轮入库（144 张真机截图约 140 MB，会把仓库撑爆）；基线那一份由 `baseline-v0.1.0` 保留。

- 实验中的截图放 `_work_tv/` 或 `_work/`（都不入库）。
- 只有**要长期作为证据**的那几张，才 `git add -f dist/screenshots/device/<文件>.png` 单独提交。
- 文档里引用截图时，说明它的来源（真机 / Robolectric），并附量测数字（像素、帧数、scroll 值）——**数字比图片更能说明问题**。

---

## 3. 台账

| # | 实验 | 分支 | 状态 | 动机 / 假设 | 结论 |
| --- | --- | --- | --- | --- | --- |
| E00 | 稳定基线 v0.1.0 | `main` @ `baseline-v0.1.0` | ✅ 已发布 | 功能完整：资料库默认最近添加、详情页返回上一级、设置页焦点、换卡抖动修复 | 功能完整，可交付；后续实验均基于它 |
| E01 | 资料库 / 新发现首张卡偶发空白 | `experiment/first-card-blank` | ⏸ 挂起 | 首张卡封面不出的已知问题；疑与封面缓存首帧 / 并发限流有关 | 当轮未能稳定复现（冷启动进资料库首帧正常），暂缓，等有稳定复现路径再做 |
| E02 | **专辑详情页连续滚动帧率** | `experiment/artist-scroll` | ✅ 真机验证通过 | 用户反馈专辑页滚动卡；原以为要改「Lazy 组合 + 封面固定层」 | ✅ 2026-12-02 完成，janky 53.85% → 15.4%，见下 |
| E03 | 遥控器多媒体键（播放 / 暂停） | *未开* | 📋 候选 | 未接 MediaSession，只能用页内按钮 | — |
| E04 | **艺人网格 / 歌手详情页 / 代表专辑卡顿** | `experiment/artist-scroll` | ✅ 真机验证通过 | 用户反馈艺人网格与歌手页滚动卡；后追加「代表专辑横移掉帧」 | ✅ 2026-12-01（E04，69%→12%）+ 2026-12-02（E04.3/E04.4，100%→19.6%），见下 |
| E05 | **歌手页「代表专辑」接入 Apple Music 专辑介绍** | `experiment/album-intro` | ✅ 真机验证通过 | 用服务端 `/music/static/album-intros.json` 替换占位文案；匹配 `guid` →「名字+艺人」；卡片固定 3 行截断；多于两张按 guid 哈希固定取两张；一张都没有则整块隐藏 | ✅ 2026-11-27 完成，见下 |
| E06 | **播放页封面流「两段式返回」+ 消除封面交接重影** | `experiment/coverflow-exit-anim` | ✅ 真机验证通过 | 用户反馈：列表里翻到别的歌后按返回回播放页「不够优雅、不一镜到底」；且封面还没飞到位目标位置就提前出现约 0.2s | ✅ 2026-12-03 完成，见下 |
| E07 | **专辑页曲目行对齐参考图（时长字号 / 选中胶囊）** | `main`（直接提交 `87dc1a4`） | ✅ 已改（待实机目视） | 用户叠图对比参考图：时长字号偏小、选中胶囊右缘贴时长（2px） | ✅ 2026-12-18，见下 |
| E08 | **资料库艺人 / 专辑页排序钮换新版** | `main`（UI 校尺寸，直接提交） | ✅ 真机验证通过 | 用户要求两页右上角倒三角汉堡菜单换成新版素材（`汉堡菜单.png`）；参考 `所有歌手页.png` 实为 **66px 圆钮 + 34px 新汉堡**（旧实现 52px + 26px，计数还低 10px） | ✅ 2026-12-19，见下 |
| E09 | **资料库左栏与顶栏「高亮唯一」** | `main`（交互修复，直接提交） | ✅ 真机验证通过 | 用户反馈：顶栏 ↓ 进左栏、↑ 回顶栏后左栏当前节深灰胶囊还在，与顶栏白色焦点气泡形成两个高亮 | ✅ 2026-12-19，见下 |
| E10 | **应用图标适配小米电视多任务圆角** | `main`（资源适配，直接提交） | ✅ 真机验证通过 | 用户反馈：多任务界面里图标四角比圆角块多出来一点（自适应背景黑角露在白边圆角块外） | ✅ 2026-12-19，见下 |
| E11 | **资料库「艺人」页滚动模型 + 顶部渐隐** | `main`（UI/交互改版，直接提交） | ✅ 真机验证通过 | 用户反馈：艺人页上滑后首排头像被网格上边界切成「半圆 / 砍头」；参考 Xbox Apple Music（`am素材/资料库效果素材/`）：表头与网格一起上滚、内容在 y≈130 裁切 + 约 36px 页面底色渐隐、焦点行 606、首排 313 / 行距 413、头像聚焦 1.15× | ✅ 2026-12-19，见下（当轮只改艺人页，专辑 / 歌曲页见 E12） |
| E12 | **资料库「专辑」「歌曲」页滚动模型 + 顶部渐隐** | `main`（UI/交互改版，直接提交） | ✅ 真机验证通过 | 用户：「把专辑页和歌曲页也照着艺人页的那个效果都做了」；复用 E11 的滚动模型（表头随内容上滚、y=132 裁切 + 36px 渐隐、焦点行 606），专辑聚焦统一 1.15×；深滚 → / OK 推广到 5 节 | ✅ 2026-12-19，见下 |
| E13 | **资料库「最近添加」「播放列表」页滚动模型 + 顶部渐隐** | `main`（UI/交互改版，直接提交） | ✅ 真机验证通过 | 用户：「给最近添加和播放列表也加上这个效果」，并补充「播放列表就不用测试了，就一个列表」；把 E12 剩余两节接入同一套滚动模型（表头随内容上滚、y=132 裁切 + 36px 渐隐、焦点行 606、首排 313、封面 1.15×）；顺带修上下文菜单关闭焦点悬空 | ✅ 2026-12-19 晚续，见下（E12 遗留的「最近添加 / 播放列表旧版式」已解决） |
| E14 | **1:1 复刻 Xbox 版 Apple Music（播放页 / 专辑详情页 / 打开专辑过渡页 + 歌词加粗 / 封面阴影）** | `main` 工作区（**未提交**） | ✅ 真机验证通过（未发版；字体 / 图标 / 歌词后续迭代见 E16） | 用户决定全面对齐 Xbox 截图：播放页（纯色取色背景、540 封面、74/92 歌词、30 译文、均衡器、加粗、阴影）；专辑页（单一 LazyColumn + 叠放封面、动态表头、两段式滚动、白胶囊黑字 + 42px 阴影、底部「更多{歌手}的作品」）；列表点开专辑的实心取色底 + 居中专辑名过渡页 | ✅ 2026-12-20，见下；最终测试包 ui19 见 E16 |
| E15 | **性能探索：封面预解码 + 换排过渡（janky ≤10% / p90 ≤20ms）** | `main` 工作区（**未提交**） | ⏸ **暂停**（目标未达成，改动保留） | 用户反馈「为了性能没有过渡动画」「滚动卡」；假设：预解码下一排封面 + 把瞬跳改成 180–300ms 过渡可改善 janky / 观感 | ⏸ 2026-12-20：janky ≤10% 物理不可达（电视每帧固定约 15ms，App 自身 5–6ms；顶栏胶囊对照 janky 32.9% / legacy 0%）；已落地预解码 + 资料库 300ms / 专辑 180ms；建议按「legacy janky + 无重帧」验收；见下 |
| E16 | **2026-12-20 晚续：歌词切行滚动 / 专辑圆钮 Ø70 + 新图标 34.5dp / 全 App SF Pro（播放页 700、歌手 500、其他页 500；中文系统 fallback，移除苹方）/ 英文歌词字号字距 +5%** | `main` 工作区（**未提交**） | ✅ 已安装真机（过程包 ui19；后续见 E17） | 用户连续反馈：歌词切行重叠/非卷轴、圆钮太小、换成新图标、图标再大 15%、全局字体 SF Pro（播放页 700 / 其他页 500）、中文也 SF Pro、歌手 500、英文歌词字号和字距 +5% | ✅ 见 qa-device 44.1～44.7 / XB-14～XB-20；最新测试包 `_work/apk/fnmusictv-0.1.0-release-ui19-2026-12-20.apk`（`fe0b96ea…d760`，24,370,411 bytes）；单测 84 例；见 `.dsh-handoff/handoff-session-xbox-font-ui-2026-12-20.md` |
| E17 | **2026-12-20 深夜～12-21 凌晨：专辑详情封面 / 焦点胶囊阴影、播放页与专辑行动态波形框、歌名组下移；Taylor Swift 新专辑歌词修复** | `main` 工作区（**未提交**） | ✅ 已安装真机并验证（当时包 ui27，后续见 E18） | 用户连续反馈：封面 / 胶囊阴影参考顶栏焦点气泡、专辑封面左侧无阴影 + 削弱 60%；歌名前静态方块改动态波形；歌词对 TTPD / Showgirl 错误高亮且无逐字 / 译文 / 辉光 | ✅ 见 qa-device 44.8～44.10；最新测试包 `_work/apk/fnmusictv-0.1.0-release-ui27-2026-12-20.apk`（`427b1457…5d67f71`，24,370,411 bytes）；单测 86 例；未入 `dist/`、未提交 |
| E18 | **2026-12-21 全天：歌词制作信息行 / YRC 译文 / 超长换行、专辑胶囊与封面 CSS 5 层阴影与圆角 28、顶栏字重 500/650、播放 / 曲目三角素材、资料库滚动缓动、标签歌词接入（服务端优先 A）** | `main`（已提交 `e88f6a6`） | ✅ 已发版 ui42（单测 97 例；标签歌词播放真机验证待补） | 用户连续反馈：开唱瞬间歌词渲染错误；专辑封面 / 胶囊阴影换成 shadow.design CSS；封面圆角偏小；顶栏字重加减；播放三角换素材并缩小；资料库滚动动画调参；MusicTag 标签歌词需在电视生效（选 A 服务端优先） | ✅ 见 qa-device 44.11～44.24；ui42 已入 `dist/`；交接见 `.dsh-handoff/handoff-session-tag-lyrics-2026-12-21.md` 与 `handoff-session-album-track-shadow-2026-12-21.md` |
| E19 | **2026-12-21 晚：修复 LRC 回落歌词非当前行空心回归**（`SyncedLineText`：描边 + 填充保持不透明、非当前行改整行外层 `graphicsLayer` alpha；新增 `LyricFillTest` + `WordedLyricFillTest` 覆盖两条歌词路径） | `main`（直接修复） | ✅ 已安装真机并复验（ui43，单测 99 例） | 用户反馈空心字「又出现」；复现定位到 `KaraokeLyricsView` 的 `LazyColumn` 中半透明填充被吞，12-20 的 `drawStyle=Fill` 修复只覆盖逐字路径 `KaraokeLineText`；ui42 服务端歌词优先后更多歌曲走 LRC 回落 | ✅ 见 qa-device 44.25；测试包 `_work/apk/fnmusictv-0.1.0-release-ui43-2026-12-21.apk`（`b38af97e…5f748159`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-lyric-fill-2026-12-21.md` |
| E20 | **2026-12-21 晚：恢复服务端 LRC 歌曲的在线逐字歌词与歌词辉光（混合方案 C）**（`OnlineLyrics.hasWordTiming` / `chooseLyrics` + `AppViewModel.onTrackStarted`：服务端逐字 YRC/KRC 优先；只有行级 LRC 时仍请求在线逐字源并升级替换；两边行级时服务端优先；保留 ui43 空心修复） | `main`（直接修复） | ✅ 已安装真机并复验（ui44，单测 104 例） | 用户反馈「逐字歌词和歌词辉光效果又没有了」；调研定位到 ui42 服务端优先 A 在服务端有行级 LRC 时直接跳过在线源，`SyncedLineText` 整句显示导致逐字填充 + 逐词辉光消失 | ✅ 见 qa-device 44.26；新增 `LyricsSourcePriorityTest` 5 例；测试包 `_work/apk/fnmusictv-0.1.0-release-ui44-2026-12-21.apk`（`3eeb1f24…5a9151`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-worded-hybrid-2026-12-21.md` |
| E21 | **2026-12-21 晚：专辑详情页上下滚动 / 选曲卡顿修复（CSS 阴影预烘焙位图）**（`AlbumScreen.kt`：`buildCssShadowImage` 把封面 / 曲目胶囊的 5 层 CSS 阴影一次性烘焙成 `ImageBitmap`，每帧 `drawImage`；保留原几何与 alpha，`graphicsLayer { alpha = focusProgress }` 淡入淡出） | `main`（直接修复） | ✅ 已安装真机并复验（ui45，单测 104 例） | 用户反馈「专辑详情页上下滚动，选歌曲的时候非常卡」；电视关闭 HWUI 局部重绘，封面阴影（32 个）与胶囊阴影（40 个）每帧直接 `drawRoundRect` 把 GPU 打满；对照实验：去封面阴影 46ms、去两处阴影 18ms | ✅ 见 qa-device 44.27；曲目换行 p50 101ms → 18ms（janky 100% → 1.05%）、头部移动 69ms → 16ms；视觉 PSNR 46.57dB；测试包 `_work/apk/fnmusictv-0.1.0-release-ui45-2026-12-21.apk`（`42974b48…f3569c`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-album-shadow-perf-2026-12-21.md` |
| E22 | **2026-12-21 晚：专辑当前播放行小动态波形高度 -30%**（`AlbumMetrics.TRACK_WAVE_MIN_HEIGHT 4 → 2.8`、`TRACK_WAVE_MAX_HEIGHT 28 → 19.6`；条数 3 / 宽 3 / 间隔 2 / 颜色不变；播放页 4 条波形不动） | `main`（直接调整） | ✅ 已安装真机并复验（ui46，单测 104 例） | 用户指着专辑页「普通朋友 (Live)」左侧小动态图标，要求「高度减少 30%」 | ✅ 见 qa-device 44.28；真机 16 帧实测最高 18px（上限 19.6，旧 28）；测试包 `_work/apk/fnmusictv-0.1.0-release-ui46-2026-12-21.apk`（`b1b5c3de…98ef5305`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-album-wave-height-2026-12-21.md` |
| E23 | **2026-12-21 晚：顶栏字重只跟随白色气泡并随滑块平滑过渡**（`NavBar.kt`：加粗条件由 `focused || selected` 改为 `bubbleOn = pillVisible && sliderTarget == target`；`boldProgress` 500↔650 + 中文描边 0→0.4px 随滑块 240ms `tween(FastOutSlowIn)`；当前页白字不再加粗；焦点离开顶栏全栏回默认） | `main`（直接调整） | ✅ 已安装真机并复验（ui47，单测 104 例） | 用户反馈顶栏字重有问题，希望气泡移到哪项哪项加重、移走恢复默认；确认只跟气泡 / 程度不变 / 与滑块同步平滑 | ✅ 见 qa-device 44.29；真机截图 + 录屏抽帧 + 墨迹像素统计；测试包 `_work/apk/fnmusictv-0.1.0-release-ui47-2026-12-21.apk`（`bbd6701d…8e6dc9`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-nav-weight-2026-12-21.md` |
| E24 | **2026-12-21 晚：顶栏颜色 / 图标也只跟随白色气泡**（`NavBar.kt`：删除 `NavSelectedText`；`NavTextItem` / `NavIconItem` 去掉 `selected`，颜色、图标 `on/off` 全部只看 `bubbleOn`；气泡外含当前页一律默认暗灰 `#9A9A9C` / 素材原灰，气泡内黑字黑图标 + 650 + 0.4px 描边） | `main`（直接调整） | ✅ 已安装真机并复验（ui48，单测 104 例） | 用户看 ui47 截图反馈：气泡挪走后「主页」仍白字高亮、「新发现」颜色不同；要求气泡挪走字必须回暗灰，不能是白的亮色 | ✅ 见 qa-device 44.30；真机截图「主页」灰度 max 255 → 154；测试包 `_work/apk/fnmusictv-0.1.0-release-ui48-2026-12-21.apk`（`293710b1…c369a5`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-nav-color-2026-12-21.md` |
| E25 | **2026-12-21 晚：短专辑「更多{歌手}的作品」不被固定封面遮住**（`AlbumScreen.kt`：`MORE_MIN_TOP_GAP = 45`；有「更多」且有空间不足时 `infoExtraBottom = 860 − infoBottom`，信息块高度 / `albumItemStart` / `scrollPx` key 随 `infoHeight` 更新；长专辑不变） | `main`（直接修复） | ✅ 已安装真机并复验（ui49，单测 104 例） | 用户看单曲《半句再见》详情页截图问有没有 bug：更多标题完全被大封面盖住、前两张卡上沿被切平 | ✅ 见 qa-device 44.31；真机初始页标题可见（860）/ 卡片 975；测试包 `_work/apk/fnmusictv-0.1.0-release-ui49-2026-12-21.apk`（`fbcd7a1e…c98c8633`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-album-more-2026-12-21.md` |
| E26 | **2026-12-22 上午：歌手页从专辑返回还原滚动位置与专辑卡焦点**（`AppViewModel.kt` 新增 `ArtistReturn` + `artistReturns` 快照；`ArtistScreen.kt` 三个专辑入口 FocusRequester、纵向 / 两个横排 state 用快照初始化、恢复后 `scrollToItem` / `scrollTo` 强制精确位置并抑制行 onFocused 自动滚动；逐级返回保留快照） | `main`（新交互修复） | ✅ 已安装真机并复验（ui50，单测 104 例） | 用户反馈歌手页底部专辑行点开专辑后返回直接回页顶，应回到列表原位置与焦点；确认覆盖所有专辑入口、精确还原、经播放页逐级返回也还原 | ✅ 见 qa-device 44.32；三入口 + 播放页链路前后截图 sha256 一致；测试包 `_work/apk/fnmusictv-0.1.0-release-ui50-2026-12-22.apk`（`1ac6c61a…ab3962c7`）；已入 `dist/` 并提交 git；交接 `.dsh-handoff/handoff-session-artist-return-2026-12-22.md` |
| E27 | **2026-12-22 下午：Apple Music TTML 逐字歌词解析（实验）**（新增 `TtmlLyricsParser.kt`，支持 `<p>/<span>` 时间、`x-translation`、`x-bg`/`x-roman`、DOMParser 安全限制；`OnlineLyrics.parseAnyLyrics` 自动识别 TTML；新增 6 例解析测试） | `main`（2026-12-22 合并 `2584d7e`；已随 ui51 发版） | ✅ 电视验证通过（测试包 `_work/apk/...`；临时替换该曲 `.lrc`；当时单测 110 例 = 108 通过 + 2 跳过） | 用户提供 Apple Music TTML，《Hong Kong (feat. 王菲季候風) - Single》EP；验证 TTML 词级填充、英文长词 Bounce 辉光、中文短语填充 | ✅ 英文逐词填充 + `met` 辉光；中文短语填充（中文默认无辉光，需另开 CJK 门槛）；10s gfxinfo 604 帧 / 0 现代 janky / p50 15ms；TTML 经临时替换该曲 `.lrc` 让服务端返回（服务端不读外挂 `.ttml`）；详细报告 `_work/ab_test/ttml-test.md`；测试包 `_work/apk/fnmusictv-0.1.0-release-ttml-2026-12-22.apk`（`7c5a41db…37f85`） |
| E28 | **2026-12-22 晚：Apple Music TTML 对唱左右对齐 + iTunesMetadata zh-Hans 译文**（`Models.kt` 增加 agent；`TtmlLyricsParser.kt` 解析 `<p ttm:agent>` / div 继承与 `iTunesMetadata/translations`，按 `itunes:key` 对齐、相同原文不显示；`PlayerLyrics.kt` 按时间顺序两个 agent → 左 / 右，1 个或 3 个以上回退；新增 `DuetLyricsLayoutTest`） | `main`（`2584d7e`；已随 ui51 发版） | ✅ 2026-12-22 晚电视验证：v1 左 / v2 右 / 译文右对齐 / 逐字填充；单测 114 例 = 112 通过 + 2 跳过 | 用户提供 Apple Music 对唱网页截图确认按行左右对齐（不切半宽栏）；需求文档 `tmp/ttml-duet-layout-request.md`；用户确认库里应只有两人对唱 | ✅ 报告 `_work/ab_test/ttml-duet-test.md`；截图 `_work/tv-shots/duet-*.png`；测试包 `_work/apk/fnmusictv-0.1.0-release-ui51-2026-12-22.apk`（`b5671f61…59dd556`）；备注：MusicTag 保存会额外生成行级 `.lrc` 并压过标签，本次标签路径验证前已移除 |
| E29 | **2026-12-22 晚：对唱只按 person agent 计数**（解析 `<ttm:agent type="person|group|other">`；`LyricLine.agentType`；`duetAgentAlignments` 只统计 person / 无 type 旧样本，group / other 不计入、保持通栏；修复《今天你要嫁给我》2 人 + 合唱被当成 3 个 agent 整首左对齐；新增 3 例测试） | `main`（`87fd1e0`；已随 ui52 发版） | ✅ 真机《今天你要嫁给我》：v1 左 / v2 右 / v3 合唱通栏；单测 122 例 = 120 通过 + 2 跳过 | 用户反馈该曲 TTML 有 v1 / v2 但歌词未分开；排查发现 v3 是 group | ✅ 截图 `_work/tv-shots/tz2-04-v1.png` / `tz2-05-v2a.png` / `tz2-07-v3.png`；单测 `DuetLyricsLayoutTest` +2、`TtmlLyricsParserTest` +1；见 qa-device 44.35 |
| E30 | **2026-12-22 深夜：播放页版式对齐 Apple 参考图 + 超长歌名渐隐**（`PlayerStyle.kt`：`LYRIC_END_PADDING 240→152`、`TITLE_TOP 765→756`、`ARTIST_PULL_UP 8→3`、`TITLE_FADE_WIDTH 26`、`TITLE_ROW_HEIGHT 40`；`PlayerScreen.kt` 改用 `PlayerTitleRow`；新增 `PlayerTitleRow.kt`：短歌名整组居中、超长贴封面左缘单行 + 封面右缘 26px 渐隐裁掉、统一 40px 行高；新增 `TitleRowPlacementTest` 5 例） | `main`（`d4fcecf`；已随 ui52 发版） | ✅ 真机短 / 长歌名实测：歌词右缘 1732（94dp）、歌名顶 765、歌手 800..821 / 底距 129dp、波形→歌名 19px；长歌名 765..792 / 歌手 800..827；播放页 12s 723 帧 / 0.28% janky；单测 122 例 | 用户叠加两张 1921×1081 截图（Apple 参考 + 当前）并标注 dp，要求调歌词右对齐位置、歌名到封面底、歌手与歌名距离；另给超长歌名参考图（《My Boy Only Breaks His Favorite Toys》）；用户选 A（不动字号）、折行不要求与 Apple 一致、长歌名优先渐隐 | ✅ 截图 `_work/tv-shots/v4-09-final-paused.png`（短）/ `v4-02-long.png`（长）；测量见 qa-device 44.36；测试包 `_work/apk/fnmusictv-0.1.0-release-ui52-2026-12-22.apk`（`a55c1b6b…20f62bf6d`） |


> 状态图例：📋 候选（登记但未动手）/ 🧪 进行中 / ✅ 已合并或已验证通过 / ❌ 已放弃（写清原因）/ ⏸ 挂起
>
> 当前未完成：**E01**（挂起）、**E03**（候选）、**E15**（暂停）。E00/E02/E04/E05/E06/E08/E09/E10/E11/E12/E13/E14/E16/E17/E18/E19/E20/E21/E22 均已完成；E27/E28 已合并 main 并随 ui51 发版；E29/E30 已合并 main 并随 ui52 发版；E07 已改（旧 p2 版式已由 E14 取代）。
>
> **2026-12-01~02 这一轮（E02 / E04.1~E04.4）的完整结论、这台电视的性能陷阱清单、
> 以及可复用的排查方法，统一写在
> [`handoff-session-featured-jank-2026-12-01.md`](./.dsh-handoff/handoff-session-featured-jank-2026-12-01.md)**。
> 下面各节只保留实验本身的记录，不重复结论。

---

### E05 专辑介绍 · 结论（2026-11-27）

- **数据源**：`GET {BASE}/music/static/album-intros.json`（无需鉴权，本地落盘 `filesDir/album-intros.json`，`If-Modified-Since` 条件请求）。实测拉取成功：**97 条介绍 / 83 条 byName**。
- **匹配**：`albums[guid]` → `byName[normKey(name)]` → 都没有则不渲染。真实仓库里二者常对不上（例：《黑色柳丁》Web 端 albumId `e22d6f66…` 与介绍库 guid `dc331033…` 不同），**必须实现 byName 兜底**。
- **踩坑**：OkHttp 只有自己协商 gzip 时才自动解压；手动加 `Accept-Encoding: gzip` 会让 body 保持压缩字节，`JSONObject` 解析直接失败。**别手动设这个头**。
- **选取**：有介绍优先，按 guid 哈希稳定排序取前 2（确定性，重启/重装不变）；一张都没有 → 整块不渲染（标题与间距一起省掉，下方「专辑」分区自然上移）。
- **渲染**：正文 28sp / 行高 40 / **固定 3 行截断**，与 Apple Music 卡片一致。
- **测试**：新增 `AlbumIntroStoreTest` 12 例（解析 / 归一化 / guid 与 byName 优先级 / 空正文 / 哈希选取 / 隐藏 / 单卡）。全量 77 例：75 通过 + 2 个联网冒烟跳过。
- **⚠ 已知局限**：`byName` 只在「专辑名唯一」时收录，同名专辑会被剔除（有意为之，宁可空着不显示错的）。所以部分艺人的代表专辑可能少于实际有介绍的张数。

#### E05.1 数据核对：97 条里查出 6 条脏数据（2026-11-27）

写 `tools/verify_intros.py`（拿 Apple 公开 token 逐条比对 `editorialNotes`）核对全量：

| 判定 | 条数 | 说明 |
| --- | --- | --- |
| 与 Apple 一致 | 85 | 正常 |
| 正文有出入 | 2 | Thriller / folklore，是 Apple 改过文案的版本差异，不影响 |
| **匹配到别的专辑** | **5** | 同名串台，正文讲的是别人 |
| 搜不到 | 7 | 单曲等 |

**5 条串台**（URL 本身就指向别的专辑，不是编造，是抓错）：

| 本地专辑 | 实际抓到的 | Apple 专辑 id |
| --- | --- | --- |
| V / Maroon 5 | Unknown Mortal Orchestra《V》 | 1658649715 |
| Drive / Oh Wonder | Tiësto《DRIVE》 | 1652508659 |
| Darling / 西野カナ | 范晓萱《Darling》 | 538302306 |
| 15 / 方大同 | 欧阳娜娜《15》 | 1452587883 |
| 电台 / 电台 | 火星电台 III（专辑名不同） | 1688979227 |

另有一条「日落 / 孙燕姿」正文为空、只剩摘要。

**处理**：
- 服务端 `tools/clean_intros.py`：剔除上述 5 条 + 1 条空正文 → **97 → 91 条**（byName 83 → 77）。支持 `--verify` 联网复核。
- 客户端 `AlbumIntroStore.MIN_CARD_BODY = 60`：Apple 对单曲只给一句简介（X (Deluxe) 33 字、世界终结前一天 28 字等），这些是**真实数据**但撑不起 1210×600 大卡 —— 保留在数据里（专辑页仍可展示），**不进代表专辑**。
- 测试：+3 例（短正文有效但不可上卡 / 长正文可上卡 / 阈值边界），全量 80 例 78 通过 + 2 跳过。

#### E05.2 匹配改为「艺人硬门槛」（2026-12-01）

E05.1 只是事后清洗，没有改抓取规则；旧缓存继续复用，换库/重配也会再串。本轮把规则前移：

- **服务端**：`guid →（专辑名+艺人）→ 艺人优先（artist id → albums）→ 只搜名字但艺人仍是硬门槛`；名字全等但艺人冲突直接丢弃；本地没写艺人时，同名候选必须唯一对应一个艺人才接受。新增中英/艺名别名表、`byNameArtist` 索引、`an/aa/aid/mt/cf` 审计字段、`schema=2` 缓存失效与写盘前审计。
- **客户端**：`AlbumIntroStore.pick` 改为 `guid → byNameArtist[名字|主艺人]`，纯 `byName` 不再兜底；`Album.primaryArtist` 取 album_artist 第一位。
- **Web**：`album-intro.js` 从「艺人 · 年份 · 曲目数」解析艺人，按 `byNameArtist` 兜底。
- **数据**：97 → **77 条**。剔除 5 条确认串台 + 15 条本地无艺人且同名对应多个艺人；恢复 `=`（Ed Sheeran）与 `2`（(G)I-DLE 已改名 i-dle）。73 条正文 ≥60 字可上大卡。
- **测试**：服务端 23 例离线单测；客户端 18 例；release APK 构建通过。

### E04 滚动卡顿 · 结论（2026-12-01）

用户反馈的是**艺人网格**（289 位艺人，4 列 73 行），不是单个歌手详情页。两处都测了。

**根因（三处叠在一起）**

1. **封面尺寸用错**：`ArtistCircleCard` 用 `coverUrl(coverId, 700)` 取 700px 图，而且调 `Cover(url)` 时**没传 `targetPx`（默认 0 = 不降采样）**。
   289 张 700px 位图整张解码留在 LRU 里 → 内存压力和绘制开销双高。专辑网格（417 张）、播放列表网格同样问题。
2. **`MutableInteractionSource` 每次重组新建**：`remember` 缺失，滚动时每帧为每张卡 new 一个对象。
3. **歌手详情页整页 `verticalScroll` 全量组合**：hero、所有分区、全部专辑卡一次性建出来；专辑横排用普通 `Row`（周杰伦 15 张全建）。

**改法**

| 位置 | 改动 |
| --- | --- |
| `ArtistCircleCard` | `coverUrl(..., 320)` + `targetPx = 320`；`MutableInteractionSource` 提到 `remember` |
| `GridAlbumCard` / `PlaylistCatalog` | 同样降到 320 + `targetPx = 320` |
| `ArtistScreen` | `verticalScroll` → **`LazyColumn`**（hero/分区按需组合）；专辑横排 → **`LazyRow`**（只建视口内几张），并补 `onFocused → animateScrollToItem` 保住横向焦点跟随 |

**真机实测（192.168.1.50，release + AOT，`dumpsys gfxinfo` 连续方向键滚动）**

| 页面 | 优化前 | 优化后 |
| --- | --- | --- |
| 艺人网格（289 张头像） | janky **69.05%**（145/210），中位 **125ms**，90th 200ms | janky **12.17%**（41/337），中位 **16ms**，90th 25ms |
| 歌手详情页 | janky **67.12%**（49/73），中位 **81ms** | janky **10.64%**（5/47），中位 **16ms**，90th 17ms |

> 教训：`Cover(url, modifier)` 不传 `targetPx` 等于「按原图解码」。凡是网格里的封面，**取图尺寸和解码尺寸都要显式给**。

#### E04.1 / E04.2 排查过程摘要（2026-12-01，当时未修复）

**现象**：莫文蔚「代表专辑」左右移动 100% janky（50th 105ms / 90th 150ms）。

**atrace 实测**（`_work_tv/jank/jank.atrace`）：

| 阶段 | 实测 |
| --- | --- |
| 主线程 `Choreographer#doFrame` | ≈74ms，其中 **`postAndWait` 73ms**（在等，不在干活） |
| 主线程自身合成工作 | `animation` + `traversal` 仅 **3.2ms** |
| RenderThread `Drawing 1920×1080` | **75–98ms** |
| 其中 `Texture upload` ×14 | **60–90ms**（占整帧 80–95%） |
| 真正的 draw op | 合计 **< 2ms** |

**每帧上传的 14 个纹理 ID 全换新、尺寸序列完全一致**（约 104 MB/帧）：
整屏内容每帧被重新压成一批新纹理，画完就丢。

**当时被否定的方向（共 20 多个，全部无效，不要再试）**：

| 类别 | 具体尝试 |
| --- | --- |
| 封面 | 尺寸 900→640→320、去 `targetPx`、**把封面整个删掉** |
| 布局 | 去 `clip`、去文字、去整卡、1210→900 宽、`Row+horizontalScroll`→`LazyRow`、单焦点轮播 |
| 图层 | `Cover` 内层 / 整卡 / hero 加 `graphicsLayer`、per-card layer |
| 系统 | `debug.hwui.renderer skiavk`（Vulkan）、关无障碍服务、`show_dirty_regions` 可视化 |
| 其他 | 焦点背景色改常量、面板单独隔离、禁止横向滚动 |

**当时的关键误判**：以为差异一定出在「代表专辑」这一块（它比同页专辑行慢 13 倍）。
实际上**代表专辑本身只要 14ms**，真正拖慢整页的是**同页底部那张平时不操作的小卡横排**（见 E04.3）。

> 教训：报障位置不等于根因位置。看到「A 比 B 慢」，不要只优化 A，要验证 A 单独存在时是否还慢。

#### E04.3 ✅ 已修复（2026-12-02）：歌手页「专辑」横排封面漏传 targetPx

**根因（一行代码）**

```kotlin
// ArtistScreen.AlbumCoverCard（歌手页底部「专辑」横排）
- Cover(FnHttp.coverUrl(album.coverId, 700), Modifier.fillMaxSize())            // 没传 targetPx = 按原图解码
+ Cover(FnHttp.coverUrl(album.coverId, 320), Modifier.fillMaxSize(), targetPx = 320)
```

`Cover(url, modifier)` 不传 `targetPx` 时走「按原图解码」。歌手页底部专辑横排有十几张卡，
每张都解出 1400×1400 级别的位图并常驻 LRU；配上这台电视 `debug.hwui.render_dirty_regions=false`
（关闭 HWUI 局部重绘），**任何一次焦点变化都要把整窗内容重新压成纹理**，于是每帧都要重传这些大位图
（atrace 实测 14 张 / 约 104 MB / 60–90 ms）。

**为什么之前 20 多次实验全失败**：都在改「代表专辑」那张卡。实测证明**代表专辑本身是健康的**（14ms），
真正拖慢整页的是**下方看不到焦点变化的「专辑」横排**——它只是恰好在同一页、且被整窗重绘连累。

**二分定位过程（可复用）**：把歌手页替换成极简结构，逐块加回，每步真机测 `dumpsys gfxinfo`：

| 加回的内容 | 50th |
| --- | --- |
| 两张代表专辑卡（基准） | 14ms |
| + LazyColumn 外壳 | 14ms |
| + hero 覆盖层 | 25ms |
| + 最新发行 / 歌曲排行 / 热门歌曲 | 31ms |
| **+ 专辑 LazyRow** | **121ms** ← 暴增 |
| 反向：完整页去掉专辑 LazyRow | 27ms |

**真机验证（192.168.1.50，release + AOT）**

| 场景 | 修复前 | 修复后 |
| --- | --- | --- |
| 代表专辑左右移动 | 100% / 109ms（90th 150ms） | **19.6% / 15ms**（90th 19ms） |
| 专辑行左右移动 | 10.5% / 15ms | **11.6% / 16ms** |
| 歌手页上下滚动 | 68.75% / 81ms | **17.8% / 19ms** |

**教训**：E04 的「凡网格/横排封面，取图尺寸与解码尺寸都要显式给」这条**没有覆盖到歌手页底部的专辑横排**。
修 E04 时应全文搜 `coverUrl(` 逐个补 `targetPx`，而不是只改报障那两处。

---


#### E04.4 全项目封面 `targetPx` 补齐（2026-12-02）

E04.3 修复后按「只管性能的封面一律降采样」的标准扫了全项目 **28 处 `Cover(` 调用**，补齐其余漏传的：

| 文件 | 位置 | 改动 |
| --- | --- | --- |
| `ArtistScreen.kt` | 最新发行卡（255×265） | `500` → `320 + targetPx=320` |
| `ArtistScreen.kt` | 歌曲排行卡（124×124，同屏 7 张） | `300` → `200 + targetPx=160` |
| `Cards.kt` | 首页大卡铺满（410×550） | `targetPx=480` |
| `Cards.kt` | 首页面板卡封面（410 高） | `targetPx=480` |
| `Cards.kt` | 三圆头像（122~244） | `targetPx = size.value.toInt()` |
| `Cards.kt` | 四宫格 Collage（每格约 205） | `targetPx=240` |
| `PlaylistScreen.kt` | 背景铺满层 | `targetPx=640` |
| `PlaylistScreen.kt` | 730 歌单大封面 | `targetPx=730` |
| `QueueScreen.kt` | 背景铺满层 | `targetPx=640` |
| `AlbumScreen.kt` | 专辑详情页大封面（730） | `targetPx=730`（保留高清） |

**保留全尺寸的两个**：
- `BlurredBackdrop`（模糊背景）：模糊算法需要原图细节，降采样会糊成一片；
- `ArtistScreen` hero（1920×880 显示，取 1600）：本来就要高清。

**产品口径（用户 2026-12-02 确认）**：只有**专辑详情页、播放页、歌手页 hero、代表专辑**需要高清图，其余封面一律以性能优先。

**真机验证**：
- 首页横向移动 9.26% / 16ms（改前 0% / 10ms，属正常波动）；
- 歌手页代表专辑左右 19.6% / 15ms；上下滚动 13.5% / 17ms；歌曲排行左右 29.4% / 21ms；
- 专辑详情页上下滚动 48.7~49.0% / 53ms —— **这是既有问题**（README 记的 46~52%），本次未变差，属 E02 待办。

**踩坑**：用 Python 的 `open(p,'w')` 改 `.kt` 会把 **CRLF 行尾改成 LF**，导致整个文件显示为改动。
这台机器的 Kotlin 文件是 CRLF，改文件必须用 `open(p,'rb')/('wb')` 二进制模式替换。


#### E02 ✅ 已修复（2026-12-02）：专辑详情页连续滚动卡顿

**现象**：专辑详情页上下滚动 janky 53.85% / 50th 53ms（README 早就记为 46~52% 的老问题）。

**根因**：`AlbumScreen` 在 `BlurredBackdrop` 之上又盖了一层**全屏半透明纵向渐变**：

```kotlin
Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
    0f to Color(0x33000000), 0.45f to Color(0x55000000), 1f to Color(0xE8141415))))
```

这台电视关闭了 HWUI 局部重绘，这层 1920×1080 的半透明图层**每帧都要重新合成**。

**排查过程**（试过但无效的，别再试）：
1. 把 `BlurredBackdrop` 的 `blur(70.dp)` 整块去掉 → 只到 15%，说明模糊不是唯一主因；
2. 给模糊层加 `graphicsLayer` 隔离 → 无效（51%）；
3. 1/4 尺寸模糊（缩小后放大）→ 无效（49%）；
4. 换成氛围色渐变替代模糊 → 只到 48ms，改善有限；
5. **删掉那层半透明渐变覆盖 → 16.9% / 24ms** ← 真正的主因。

**改法**：
- `BlurredBackdrop` 内部就地合成渐变（改为**不透明**的最终色值），不再对封面做实时 `blur()`；
- `AlbumScreen` 删除那层全屏半透明覆盖。

**真机实测**：

| 场景 | 修复前 | 修复后 |
| --- | --- | --- |
| 专辑详情页上下滚动 | 53.85% / **53ms** | **15.4% / 20ms** |

**教训（新）**：在这台电视上，**任何铺满全屏的半透明覆盖层都是每帧重合成的大开销**。
做暗化/渐变时优先把颜色「烘焙」进底色（不透明），而不是叠一层半透明图层。
这条同样适用于 `BlurredBackdrop` 原来的 0.62 黑压暗层。


### E06 封面流两段式返回 · 结论（2026-12-03）

**需求**：列表里翻到别的歌，按返回回播放页时不够「一镜到底」。用户给定口径：
飞回的是**正在播放那一首**（Q1=B）、**不切歌**（Q2）、**键位分层不动**（Q3）、内容先暗后亮（Q5）。

**最终行为**

| 操作 | 结果 |
| --- | --- |
| ←/→ | 平滑滚动 + 居中 |
| 第一下返回 | 立刻回到正在播放那首并**停在列表**，焦点仍在行上，可继续翻 |
| 第二下返回 | 当前封面沿原路飞回左列，恢复「左封面右歌词」 |

**三个坑（排查花了很久，务必记住）**

1. **焦点在 `LazyRow` 上时 BACK 不冒泡**（根因）。
   该行是 `focusable()` 的，焦点在它上面时返回键被 Compose 焦点系统消费，
   播放页外层的 `BackHandler` **完全收不到事件**，`Log.i` 也一行不输出——
   真机表现就是「第一下返回没反应、要按两下」。
   **定位方法**：与其猜日志，不如把「收到返回」映射成一个显眼视觉状态（临时把根节点底色改洋红），
   截图一看便知有没有进来。
   **修法**：在 `PlayerCoverFlow.onPreviewKeyEvent` 里显式处理 `Key.Back`。
2. **归位不能用 `animateScrollToItem`**：动画滚动期间方向键被吞，用户还是觉得「按了没反应」。改瞬时定位。
3. **居中别猜 `scrollOffset` 正负**：`contentPadding` 已算进 `viewportStartOffset`，两种猜测都试错过。
   可靠做法：先定位 → 读 `layoutInfo` → 按「项中心 − 视口中心」补偿一次。

**重影**：飞行的封面没落位前，左列封面（`>98.5%`）与整屏内容（`>95%`）保持全暗，落位后才渐显。

4. **OK 切歌不能复用返回的两段式判断**：切歌是异步的，`state.queueIndex` 当帧还是旧值，
   「翻到了别的歌」的判断会误成立，导致按 OK 只归位不退出（要再按一次返回）。
   选曲走独立的 `confirmSelection()`，直接关列表。

**教训**：改按键行为时，**先确认事件到底有没有到达你的代码**，再改逻辑。
这次先后改了居中算法、滚动方式、防抖，全都没有效果，因为事件根本没进来。

### E07 专辑页曲目行对齐参考图 · 结论（2026-12-18）

**不是实验，是 UI 校尺寸**：用户把 `am素材/专辑页/专辑页-标注.png`（**@2x 标注**）与 release 截图叠图对比，
指出「右侧歌曲时长文字尺寸对不上」「选中行胶囊与右边时长太近、跟左边不对称」。

**参考图实测（换算到 1920 坐标）**：序号 14×22（中心 915）、标题 4 字 121×29（起 953）、时长 65×22~23（右缘 1838）、
胶囊 866..1869（高 94）、「…」右缘 1839；**数字 0.6em 宽**（PingFang/SF 口径）。

**根因（3 条，都是量错/写错）**
1. **字号/字体**：系统字体 28/24sp → 标题 26 高、时长 44×17（数字 0.55em）。项目已内嵌 PingFang Medium，
   实测 **31sp → 标题 121×29、时长 62×23、序号 8×22**，与参考一致。
2. **内容列宽**：`Column(width(1016).padding(start=43))` 把 43 缩进算进 1016，内容只到 1826（参考 1869）。
3. **胶囊/右内边距**：24 加在外层（连胶囊一起缩）→ 时长贴胶囊 2px；参考为胶囊 866..1869、时长字形距 31（16dp@2x）。
   高亮条高度应为 94（= 行高 110 − 上下各 8，与资料库歌曲行 84→68 一致），原来 80。

**改法**：`TrackList.kt` PingFang Medium 31sp（序号/标题/时长）+ 内边距 37/30 + 胶囊 866..1869·高 94 + 三角 30dp；
`AlbumScreen.kt` 内容列 1059（内容 853..1869）+ 表头右内边距 30。

**验证**：离屏（`HomeScreenshotTest.renderAlbum`）序号 8×22@909 / 标题 29 高@953 / 时长 63×23@1775..1837 / 「…」右缘 1838；
真机 12-18 16:26 静默安装 + AOT；**实机目视待确认**（聚焦行在离屏预览里没有焦点）。

**未改**：颜色（选中行时长白 / 未选中标题 `#A6A6A8` / 播放胶囊未选中深色）、资料库 `SongRow`、歌单「移除」字号——
见 design-spec §13 与 roadmap「2026-12-18 复核发现」。

**教训**：参考图是 **@2x 标注**（标注 dp × 2 = 实现 px）；数字宽度由字体决定（PingFang 0.6em vs 系统 0.55em），
只调字号会「高度对了、宽度仍窄」。

### E08 资料库艺人 / 专辑页排序钮换新版 · 结论（2026-12-19）

**用户需求**：资料库「艺人」「专辑」两页右上角的倒三角汉堡菜单换成新版（今天新上传的 `am素材/图标素材/汉堡菜单.png`）。

**核对参考**：`am素材/所有歌手页/所有歌手页.png` 的右上排序钮实为 **66px 圆钮 + 34px 新汉堡菜单**
（x=1773..1838、y=209..274；图标 34×19，三横线 34 / 26 / 20），与歌曲页同一套；
旧实现是 **52px 圆钮 + 26px 旧图标**（虽然上轮已把 `sort_menu.png` 换成新素材，但尺寸仍是旧版），
且艺人 / 专辑表头的标题与计数间距偏大（计数顶 257，参考 247）。

**改法**：`ArtistCatalog` / `AlbumCatalog` 表头改为与 `SongCatalog` 同一套几何——
标题 30 Bold 行高 36 + `offset(y=-1)`（字形 x=441、顶 211）、计数 22 顶 247；
右上 `CatalogIconButton(size=66.dp)` + `sort_menu_34.png`（34dp），右缘 1838、y=209..274；
菜单 `end=81`、`top=278`；删除无引用的 26px `sort_menu.png`。

**验证**：release + AOT 真机安装；艺人页标题 (441,211)-(495,234)、计数顶 248、排序钮 x=1773..1838 / y=209..274、
图标 33×20（参考 34×19）；专辑页同几何；聚焦底 `#6A6A6C` / 图标白；按键（↑ 到按钮、OK 开菜单、返回回按钮、
排序切换刷新、按钮 ↑ 回顶栏）通过；单测 83 例：81 通过 + 2 例真实 NAS 冒烟跳过。详见 `qa-device` 阶段三十七（LA-01～LA-05）。

**教训**：换图标素材时别只换「图」，要连**控件尺寸与表头几何**一起对照参考图量；
同一应用里同一种控件的尺寸口径要一致（歌曲页 66px 时，艺人 / 专辑页不该停在上上轮的 52px）。

### E09 资料库左栏与顶栏「高亮唯一」· 结论（2026-12-19）

**用户反馈**：在资料库从顶栏「资料库」按 ↓ 进左栏「最近添加」、再按 ↑ 回顶栏时，左侧「最近添加」的深灰胶囊还在，与顶栏白色焦点气泡同时出现两个高亮。

**口径（用户确认）**：藏胶囊 + 文字/图标回默认灰；只要焦点在顶栏就隐藏（进入未按 ↓ / ↑ 回顶栏 / 返回退到顶栏 / 双击返回跳顶栏）；立即消失、不做过渡。

**根因**：`LibraryRail` 的 `bg = if (active || focused)`、`fg = if (active) #E0E0E0` 把当前节胶囊画成常驻；顶栏获得焦点后 `NavBar` 又画出白色滑块。

**改法**：`PageWithNav` 以 `LocalNavHasFocus: State<Boolean>` 暴露已有的 `navHasFocus`（State 对象不变，只有读 `.value` 的 `LibraryRail` 重组）；`LibraryRail` 顶栏持焦时 `showActive=false` → 5 项透明底 + `#BBBBBB`；焦点进左栏（深灰胶囊 + 白）或右侧内容（当前节深灰胶囊 + `#E0E0E0`）后恢复。

**验证**：release + AOT 真机；三态像素实测（顶栏聚焦 底 `(40,40,41)` / 文字 `#BBBBBB`；左栏聚焦 底 `#3B3B3D` / 白；内容聚焦 底 `#3B3B3D` / `#E0E0E0`）；进入、↓/↑、首卡 ↑、返回分层、双击返回五条路径正常；顶栏 BACK 回首页正常；上下文菜单打开时胶囊保持。详见 `qa-device` 阶段三十八（MA-01～MA-06）。

**复测追加（同日）**：进入资料库时「最近添加」胶囊会**闪一下**——`navHasFocus` 初值 `false`，首帧先画胶囊、下一帧才随顶栏聚焦消失（录屏抓到 1 帧双高亮）。`PageWithNav` 改为 `navHasFocus` 初值按进入意图置位（`!skipNavFocusOnEnter`）+ `navFocusedOnce` 过滤初次挂载的 `isFocused=false`，`requestFocus()` 失败才回退 `false`。修复后录屏 36 帧进入全程左栏胶囊从未出现（底恒 `(39,39,39)`、文字 `#BBBBBB`）；详情返回还原卡片仍正常。详见 `qa-device` 阶段三十八 MA-07。

**教训**：判断「是否真的有第二个高亮」要同时看**焦点指示**（顶栏白滑块）和**状态指示**（左栏当前节胶囊）；两者在「焦点不在页面内容上」时会叠。用 `PageWithNav` 已有的 `navHasFocus` 做精确判定，不要用「内容 / 左栏都没焦点」反推（会在 40ms 焦点交接和上下文菜单上误伤）。

**补充教训**：派生指示的首帧要按**进入意图**给初值，否则「先画默认态、下一帧再纠正」就是一次可见的闪。

### E10 应用图标适配小米电视多任务圆角 · 结论（2026-12-19）

**用户反馈**：小米电视后台多任务界面里，飞牛音乐图标的四个角比圆角块多出来一点（黑色角露在白边圆角块外）。

**根因**：应用用 Android 自适应图标（背景 `#161213` 铺满 108dp，前景里只有 300/432 的白边圆角图标）；小米电视多任务界面按 **约 12px 圆角块（180px 图标）** 裁切自适应图标 → 自适应背景在四角露出。其它应用（相册约 35px、设置约 41px 圆角）是系统直接绘制的自带圆角位图。**中间试过「背景改透明 + 前景缩进视口」：多任务仍在裁切块里垫黑底（角上变纯黑 `(0,0,0)`），无效**——自适应图标在这台电视的多任务里走的是「黑底 + 约 12px 圆角裁切」。

**改法**：删除 `mipmap-anydpi-v26/` 与无引用的 `ic_launcher_foreground.png`，改用自带圆角的位图 `mipmap-*/ic_launcher.png`（原素材 `图标.png` 128×128 → 2× 尺寸：96/144/192/288/384；电视密度 320 取 xhdpi，原 96px 放大会虚）。圆角沿用原图约 21%~24%。

**验证**：真机多任务：图标 180×180（x=715..894、y=415..594）、外轮廓圆角约 43px，白边圆角块外无黑角；聚焦描边沿圆角；首页 dock / 启动画面不变；单测 83 例：81 通过 + 2 例真实 NAS 冒烟跳过。详见 `qa-device` 阶段三十九（NA-01～NA-05）。

**教训**：TV 上 launcher / 多任务图标不要只按手机自适应图标规范做——先看目标设备 launcher 怎么裁切（这台是按 12px 圆角块裁自适应图标、对自带圆角的位图不额外处理）。同理，换图标素材时同时核对显示尺寸与密度桶（320dpi 取 xhdpi）。

### E11 资料库「艺人」页滚动模型 + 顶部渐隐 · 结论（2026-12-19）

**问题**：艺人页焦点下移时网格只把焦点行滚到视口中部，固定表头下方的网格上边界（y=300）把上一排圆形头像齐刷刷切掉 →「半圆 / 砍头」。

**参考**（`am素材/资料库效果素材/` 三张 1920×1080：默认 / 向下一行 / 向下两行，Xbox Apple Music 逐像素实测）：
- 表头（艺人 / 计数 / 排序钮）是滚动内容的一部分，和网格一起上滚；
- 内容在 y≈132 消失，下面接约 36px 的**页面底色**竖向渐变（132 处 alpha≈0、168 处≈1；不是整屏半透明、不是模糊）；
- 焦点行顶 y≈607（向下一行 = 滚 119px；再下一行 = 413px），上一排完整停在 194；
- 头像聚焦 1.15×（320→368~370），**名字不缩放**（约 90×28，随头像下移 643→668）；非聚焦名字 ≈ `#8E8E90`；
- 首排顶 313、行距 413（旧实现 318 / 407）。

**改法**（`ui/screens/LibraryScreen.kt`，只改艺人页）：
- 表头 → 网格第 0 项（`GridItemSpan(maxLineSpan)`），随内容上滚；网格视口顶 132、`contentPadding(start 29, end 28, top 75, bottom 30)`，表头项下留白 38（内容高 68）、卡片项下留白 49（卡片高 364）→ 首排 313 / 行距 413；左右各扩 24 给 1.15× 聚焦（视口 410..1870、卡片 439..1842）。
- 顶部 `y=132..168` 36px 页面底色渐变（`drawBehind` 单矩形 + `remember` 的 Brush；不建离屏层、不模糊、不随滚动改 alpha）；只覆盖内容列（x≥370）。
- `LocalBringIntoViewSpec` → `ArtistFocusScrollSpec`（焦点项顶对齐视口中线 606）；首排 / 排序钮被顶夹回 0。详情返回仍用 `savedScroll` 直接初始化（目标完整可见 → 不二次滚动）。
- 聚焦：`graphicsLayer` 只包头像（1.15×，焦点节点保持 320×364）；名字 `offset` 随头像下移 24px、不缩放；非聚焦 `#8E8E90`。
- 左栏 → / OK：`artistEnterTick` 计数 + 根节点 `onPreviewKeyEvent` 接管 →；`ArtistCatalog` 先 `scrollToItem(0)` 再聚焦首卡；用后清零 + 切分区清零（修掉「左栏焦点移到艺人 → 焦点被吸进内容」）。

**验证**：真机 release + AOT，OA-01～OA-08 全部通过（详见 `qa-device` 阶段四十）：默认态几何 ≤1px（首排 313、第二排 726、名字 668..694）；向下一行焦点行 606 / 上一排 193 / 下一排 1019；渐隐 alpha 曲线与参考一致（140→0.23、148→0.48）；↑ 链、排序钮、顶栏、左栏深滚 → / OK、快速连按、列表尾、返回分层均通过；详情返回前后截图 **sha256 完全一致**；单测 83 例：81 通过 + 2 跳；`gfxinfo`：改前 182 帧 / 23.08% janky / 50th 18ms / 90th 29ms → 改后 196 帧 / 21.43% / 18ms / 26ms（未掉帧）。

**教训**：
- 电视上「内容上滚的遮罩」不一定非要做离屏蒙版 / 模糊：**视口硬裁 + 一条与底色相同的短渐变**（36px、单矩形）就能得到参考的观感，且几乎不花性能；
- 焦点滚动的「落点」由 `LocalBringIntoViewSpec.calculateScrollDistance` 决定（Leanback 默认把焦点项顶放到容器 30%）；要 50% 中线就用自定义 spec，不要另起动画跟系统抢；
- 表头进滚动容器后，**深滚时首卡不在组合树里**：`FocusRequester.requestFocus()` 会静默失败 → 左栏 → / OK 必须先回顶再聚焦；计数类一次性请求要「用后清零 + 切分区清零」，否则切分区重新组合会抢焦点。

**遗留**：只改艺人页；专辑 / 歌曲页仍是固定表头 + 网格顶 300 / 303 硬裁；艺人页 1.15× 与专辑网格 1.06× 暂不统一；其他节「深滚时左栏 → 首卡」的旧问题未动。

### E12 资料库「专辑」「歌曲」页滚动模型 + 顶部渐隐 · 结论（2026-12-19）

**用户请求**：「OK呀，效果很不错呀。把专辑页和歌曲页也照着艺人页的那个效果都做了。」

**做法**（`ui/screens/LibraryScreen.kt`）：把 E11 的滚动模型推广到资料库「专辑」「歌曲」两页，并统一 / 推广相关策略：
- **共用**：`ArtistFocusScrollSpec` → `LibraryFocusScrollSpec`、新增 `LibraryTopFade`（`Brush.verticalGradient(Palette.Bg → 透明)`，y=132..168 单矩形 `drawBehind`）；常量 `LIB_COLUMNS=4`、`LIB_VIEWPORT_TOP=132`、`LIB_CONTENT_TOP=207`、`LIB_FOCUS_ANCHOR=606`、`LIB_FADE_HEIGHT=36`、`ARTIST_ROW0_TOP=313`、`ALBUM_ROW0_TOP=313`、`ALBUM_ROW_BOTTOM=40`、`SONG_HEADER_BOTTOM=31`（`SONG_ROW0_TOP` 已删；`LIB_CONTENT_TOP` 保留用于 `contentPadding.top = LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`）；详情返回锚点兜底由 `libraryRowAnchorOffset`（负偏移）改为 `scrollLibraryRowToAnchor(state, gridIndex, row, row0Top)`（`scrollToItem` 定位 → `withFrameNanos` 读真实 `layoutInfo` → `scrollBy` 一次性补偿，同 `PlayerQueueFlow.centerOnItemInstant`；艺人 / 专辑共用）；艺人页仅改用共用名与 `LibraryTopFade`，几何不变。
- **专辑页**：有排序时表头进 `LazyVerticalGrid` 第 0 项（跨 4 列，`key="album-header"`）随内容上滚；视口 x=410..1870 / y=132..1080、`contentPadding(start 29, end 28, top 75, bottom 30)` → 表头内容顶 207、卡片 x=439..1842；表头下留白 38 → 首排封面 313；卡片项下留白 40 → 行距 = 卡片高 + 40（2 行卡高 430 → 470）；`GridAlbumCard` 新增 `focusScale` / `coverOnlyFocus`，专辑页 `1.15f / true`（封面 1.15×、文字块下移 24px、不缩放；焦点节点 bounds 仍 320×卡片高；`cover` / `texts` 局部 composable lambda 每重组新建，实测无退化，未优化）；详情返回 `gridIndex = index+1`、兜底用 `scrollLibraryRowToAnchor`；卡片失焦时清当前 `focusedAlbum`（排序钮上按 MENU 不再弹旧专辑菜单）；排序菜单仍固定 `top=278, end=81`。
- **歌曲页**：表头进 `LazyColumn` 第 0 项（`key="song-header"`）随内容上滚；表头下留白 31 → 首行行顶 305（封面 313）；行高 96 连续；焦点行 606；p2 焦点样式不变。
- **深滚 → / OK**：`enterTick`（原 `artistEnterTick`）推广到全部 5 节；`PlaylistCatalog` 一并补上，顺带修深滚后 → 焦点悬空。**请求生命周期（审查 S1/S2 + 独立真机复验 R9/R12/R13 后定稿）**：根节点 `onPreviewKeyEvent` 接管 `→`（`enterTick++`）、`←`（取消未消费请求）、遥控器 `OK`（`enterTick++` 并吃掉按键，不走 clickable 40ms 延迟）；`LibraryRail.onFocusChange` 焦点离开左栏即清零；触屏 `onEnterContent` 校验目标节后 `forceEnter=true; enterTick++`；`LaunchedEffect(section)` / `selectSection` 清零；各 Catalog `canEnterFocus = { railHasFocus 或 forceEnter }`，`enterTick` 协程开始与 60ms 后都检查，焦点已离开左栏只消费不聚焦（加载中发出的 tick 待 Catalog 挂载后同样判断）。
- **独立审查后的边界修复**（`_work_tv/analysis/review-album-song.md`，无 blocker）：**S1/S2** `canEnterFocus` 守卫；**S3** 卡片失焦清 `focusedAlbum`（排序钮 MENU）；**S5** `scrollLibraryRowToAnchor` 取代负偏移（Robolectric 探针 row0→313、row1/2/3/9→606，未入库）；**N1** 删 `SONG_ROW0_TOP`、`contentPadding.top` 改用 `LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`；**独立真机复验发现的 R9/R12/R13** 一并修复（见上）。其余（几何、渐隐、606、1.15×、5 节 tick）不变。
- **未改**：最近添加 / 播放列表版式（无表头 / 固定网格 / 1.06× 整卡 / 无渐隐）；歌曲页焦点样式与排序菜单几何。

**验证**：真机 release + AOT，PA-01～PA-08 / SA-01～SA-08 全部通过（详见 `qa-device` 阶段四十一）：专辑默认态 标题 440..497 / 211..239、计数 438..543 / 248..268、排序钮 1773..1838 / 209..274、首卡聚焦 289..656（1.15×）、第二排 783（行距 470）；向下一行滚 177px、焦点 582..949、上一排 136..455；渐隐拟合 a=0@131.5 / a=1@167.5 / band=36.0px；120 次快速 ↓ 到末尾行顶 ≈610（差 4px、无裁切）；第 2 排详情返回前后截图 sha256 一致（`6f6c1e0b…`）；排序菜单 1479..1838 × 278..762、选「按发行年份」重排并保持菜单、返回还焦点到排序钮。歌曲页：标题 440..494 / 211..238、计数 440..554 / 247..267、两排序钮 1683..1838 / 209..274；首行封面 313..392 / 胶囊 495..1862 × 312..393 / 行距 96；↓×4 滚 83px（焦点封面 614..693）、↓×5 滚 179px（首行 134..213 淡出，y=152 α≈0.13 → y=168 α=1.00）；再 12 次 ↓ 焦点 606；深滚 ← → / OK 回顶并聚焦首行；↑ 回到 row3 时滚动回 0（从 row5 ↑×2 即回顶）；20 次快速 ↓ 后 OK 开播放页、返回回顶部（旧行为）。焦点/竞态：顶栏 ↓ 移到「专辑 / 歌曲」不抢焦点；审查修复复验（最终包 APK SHA-256 `d45867c6…9cd59e`）：排序钮按 MENU 无上下文菜单（`_work_tv/fix-menu-sortbtn.png`）；左栏 `→` 后立刻 `↑`、`OK` 后立刻 `↑` 焦点留在顶栏「资料库」白胶囊（860..989 × 44..111），未被旧请求抢回内容（`_work_tv/fix-race-right-up*.png` / `fix-race-ok-up.png`）；左栏 `→` 后立刻 `←` 焦点留在左栏（`fix2-race-right-left.png`），普通 `→` 仍进内容首卡（`fix2-basic-right.png`）；最终包专辑顶 / 向下一行、歌曲顶 / ↓×5 与修复前截图 sha256 相同；锚点兜底临时 Robolectric 探针验证（row0→313、row1/2/3/9→606，未入库）；独立真机复验（`_work_tv/verify/verify-report.md`，在修复前 17:15 包上）几何/返回/排序全部 PASS，竞态 R4/R5/R7/R8/R9/R12/R13 在旧包 FAIL、修复后已并入最终包（R9 未单独重跑）；1 行专辑行距实测 448（卡高 408 + 40）。`gfxinfo`：专辑基线旧包 179 帧 / 22.35% / p50 17 / p90 28 / p95 32 → **最终包 191 帧 / 20.42% / 18 / 28 / 31**，歌曲 135 帧 / 14.81% / 13 / 20 / 24 → **最终包 121 帧 / 16.53% / 14 / 19 / 25**（同量级、无退化；本轮多次运行 janky 专辑 20.4~25.5%、歌曲 13.8~18.4% 波动，±3~5pt 属噪声）；单测 83 例 = 81 通过 + 2 跳过；APK 20,495,427 bytes、APK SHA-256 `d45867c6…9cd59e`（设备安装包与 dist 一致）。

**教训**：
- 一套滚动模型复用到多页时，先把「视口 / 内容顶 / 首排 / 行距 / 焦点锚点 / 渐隐」抽成共用常量与 `LibraryFocusScrollSpec`，各页只保留自己的行高与表头高度；艺人页只换名不改行为，回归风险最小。
- 表头进滚动容器后，**列表项索引整体 +1**：详情返回的 `savedScroll`、`index+1`、锚点兜底三处必须用同一套坐标；兜底不要用 `scrollToItem(index, 负偏移)`（偏移语义反直觉、受 contentPadding 影响），改为 `scrollToItem` 定位 → `withFrameNanos` 读真实布局 → `scrollBy` 补偿（`scrollLibraryRowToAnchor`，同 `PlayerQueueFlow.centerOnItemInstant`），并用临时 Robolectric 探针覆盖 row0 / 中间行 / 深行（row0→313、row1/2/3/9→606）。
- 焦点锚点 606 在不同行高下表现不同：歌曲行高 96 时前 3 次 ↓ 不滚动（row0..3 行顶都在 606 之上）——这是几何的自然结果，不是 bug；若产品要求「第一次 ↓ 就滚」需改锚点。
- `enterTick` 这类一次性焦点请求必须「消费后清零 + 切分区清零 + `selectSection` 清零 + 焦点离开左栏清零 + 左栏 ← 取消」，并且**协程开始与 60ms 后都检查焦点是否仍在左栏**（`canEnterFocus = { railHasFocus 或 forceEnter }`）；遥控器 OK 直接在根节点消费（不走带 40ms 延迟的 clickable，否则延迟期间切栏会迟到抢焦点）；触屏点按路径要校验仍停在目标节。否则 `→` 后立刻 `↑`/`←`、`OK` 后立刻 `↑`/`↓` 都会被旧请求抢回内容（审查 S1/S2 + 独立真机复验 R9/R12/R13）。
- 表头进网格后，排序钮的按键会经过网格的 `onPreviewKeyEvent`：卡片失焦必须清掉菜单锚点（`focusedAlbum`），否则排序钮上按 MENU 会弹出上一张专辑的上下文菜单（审查 S3）。
- 专辑最后一行受底部 `contentPadding` 夹住会差几 px（606 → ≈610），在可接受范围；1 行 / 2 行行距按渲染卡高（408 / 430）+ 40 实测 448 / 470。

**遗留**：最近添加 / 播放列表仍为旧版式（无表头 / 无顶部渐隐 / 1.06× 整卡，仅修深滚 → / OK；**已由 E13 解决**）；歌曲页前 3 次 ↓ 不滚动；专辑最后一行 ≈610；歌曲页从播放页返回仍回列表顶部（旧行为）。审查遗留（低优先，未改）：排序菜单打开时 ←/→ 可让焦点逃出菜单（旧问题；表头进滚动容器后可能把排序钮滚出组合树 → 关闭时焦点落空）；60ms 单次进入请求无重试（已有 `canEnterFocus` 守卫，极慢帧仍可能失败）；`GridAlbumCard` 的 `cover` / `texts` 局部 composable lambda 每次重组新建（实测无退化，未优化）。

### E13 资料库「最近添加」「播放列表」页滚动模型 + 顶部渐隐 · 结论（2026-12-19）

**用户请求**：「给最近添加和播放列表也加上这个效果」，并补充「播放列表就不用测试了，就一个列表」。

**做法**（`ui/screens/LibraryScreen.kt`）：把 E12 的滚动模型推广到资料库剩余两节，五节全部统一：
- **AlbumCatalog 简化**：不再区分「有 / 无排序表头」两套布局；表头恒为网格第 0 项（`key = if (sortable) "album-header" else "recent-header"`），标题 `if (sortable) "专辑" else "最近添加"`、计数 `${albums.size} 张专辑`，排序钮 / 菜单仅 `sortable` 时渲染；视口 `padding(40/50/132)`、`contentPadding(29/28/75/30)`、表头下留白 38、卡片项下留白 40、`LibraryFocusScrollSpec`、`focusScale=1.15f, coverOnlyFocus=true`、`LibraryTopFade`、`gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., ALBUM_ROW0_TOP)` 对两页一致；首行 ↑：专辑 → 排序钮、最近添加 → 顶栏；卡片失焦清 `focusedAlbum`（MENU 锚点）保留。
- **PlaylistCatalog 重写**：`LazyVerticalGrid` 第 0 项表头 `key="playlist-header"`（「播放列表」+ `${playlists.size} 个播放列表`，无排序钮）；视口、内边距、表头下留白 38、项下留白 40 同专辑 / 最近添加；卡片封面 `graphicsLayer` 1.15×、标题不缩放并随封面下移 24px（`offset` 按 `(scale-1)*160`）、焦点节点 bounds 仍 320×卡片高；详情返回 `gridIndex = index + 1` + `scrollLibraryRowToAnchor(..., PLAYLIST_ROW0_TOP=313)`；`enterTick` 沿用；首行 ↑ → 顶栏、首列 ← → 左栏。
- **新增常量** `PLAYLIST_ROW0_TOP = 313`。
- **上下文菜单关闭修复**：真机发现深滚后关闭卡片上下文菜单焦点悬空——首卡不在组合树，原 `firstCardFocus.requestFocus()` 静默失败；改为 `forceEnter = true; enterTick++`（先回顶再聚焦首卡），覆盖返回键 / 点空白 / toast 三条路径。

**验证**：真机 release + AOT，RE-01～RE-08 / PL-01～PL-04 + 回归 + 构建全部通过（详见 `qa-device` 阶段四十二）：最近添加标题 440..556 / 211..239、计数 439..531 / 248..268、无排序钮；首卡聚焦 289..656（1.15×）、首排 313 / 第二排 761（行距 448）、向下一行滚 155px 焦点 582..949（行顶 606）、上一排 158..477；↑ 回首排再 ↑ 顶栏；深滚 ← → 回顶聚焦首卡；第 2 排详情返回前后截图 sha256 一致（`96a40e0f…`）；MENU 打开上下文菜单、返回关闭后回到顶部并聚焦首卡（标题 440..556、289..656）。播放列表：标题 440..557 / 211..239、计数 440..563 / 248..268、首卡 289..656（1.15×）、↑ 回顶栏；仅 1 个歌单，无纵向滚动 / 详情返回可测（用户确认不用测）。回归：专辑页标题 440..497 / 211..239、计数 438..543 / 248..268、排序钮 1773..1838 / 209..274、聚焦首卡 289..656、第二排 783、向下一行 582..949、↑×2 排序钮聚焦——与上一轮一致；艺人页正常，歌曲页未改。`gfxinfo`（10↓ + 10↑，180ms）：改前 132 帧 / 28.79% / p50 23 / p90 34 / p95 42 → **改后 126 帧 / 21.43% / 18 / 27 / 30**（更好）。单测 83 例 = 81 通过 + 2 跳过；APK 20,495,427 bytes、APK SHA-256 `87289fa0…a059e1`；`fnmusictv-src.zip` 仍 121 个文件；证据截图新增 4 张、共 144 张。

**教训**：
- 同构页面别再留「特殊分支」：`AlbumCatalog` 原先有 / 无排序两套布局，统一成「表头恒为第 0 项、只按 `sortable` 切换标题与排序钮」后，最近添加直接复用专辑页的几何 / 滚动 / 返回逻辑，改动量与回归面都最小。
- 上下文菜单关闭这类「回焦」逻辑不能只 `requestFocus`：表头进滚动容器后深滚时首卡不在组合树，焦点静默丢失；复用既有的「回顶 + enterTick」路径（`forceEnter=true`）即可，且与左栏进入路径同一套守卫。
- 单歌单的播放列表没有多行数据，不能靠真机验证多行滚动；把几何 / helper 与已验证的最近添加 / 专辑共用，并在文档里明确「未真机多行实测」比假装验证更可靠。
- 行距继续按「卡片高 + 40」：最近添加 1 行 448 / 2 行 470 是渲染卡高的自然结果，不要写死单一数值。

**遗留**：播放列表仅 1 个歌单，多行滚动 / 详情返回未真机实测（用户确认无需测；行距 ≈ 412 为公式推导）；上下文菜单关闭会回顶（丢失原滚动位置，有意）；最近添加行距随标题行数 448 / 470；旧遗留（歌曲页前 3 次 ↓ 不滚动、专辑末行 ≈610、播放页返回回顶、排序菜单 ←/→ 焦点逃逸）不变。

---

### E14 1:1 复刻 Xbox 版 Apple Music（播放页 / 专辑详情页 / 打开专辑过渡页 + 歌词加粗 / 封面阴影；后续见 E16）· 结论（2026-12-20）

**用户决定**：按「**1:1 复刻 Xbox 版 Apple Music**」推进——播放页、专辑详情页、打开专辑的过渡页全面对齐 Xbox 截图；全 App 统一内嵌苹方、英文水平拉伸 6%、歌词主行加粗、播放页封面加阴影。参考：`am素材/播放页/播放页.png`、`am素材/专辑页/专辑页.png`（含标注）、`am素材/专辑页下半部分/`、`am素材/专辑页-底部推荐/`、`am素材/对比图/apple music播放界面.jpg` / `apple music专辑界面.jpg`。

**做法**（`main` 工作区，未提交）：
- **播放页**（`PlayerScreen.kt` / `PlayerStyle.kt` / `PlayerBackdrop.kt` / `Ambience.kt` / `PlayerLyrics.kt` / `PlayerQueueFlow.kt` + vendored 歌词组件）：
  - 背景从「横向渐变 + 底部压暗」改为**封面取色纯色**：新增 `Ambience.playerToneFromPixels`（只统计有彩度像素，S 0.18–0.36、V 0.439；1989 封面输出 `#706255` vs Xbox `#706156`；换曲 650ms；无封面 `#4C443F`）；
  - 封面 583 → **540×540 @ (80,212)**（圆角沿用 16；封面流同尺寸、`FLOW_TOP` = 177.12）；歌名下加静态 **4 方块均衡器**（4×4、宽 25、底边贴基线）；歌名 44 → **30sp**；歌手 30sp 不变、颜色 = 底色 + 113；
  - 歌词主行 88 → **74sp**、行距 103 → **92**（必须 `LineHeightStyle(Trim.None)`）；当前行字形顶 436、文字左缘 815.2 / 右界 1648；译文 18 → **30sp / 行高 60**；已唱 `#F4F2EC`，未唱 / 下一行 / 译文统一 **28% 白**（底色 + 39）；取消按距离变暗与非焦点行 0.98 缩放；LRC 回落（`SyncedLineText`）同版式；
  - 歌词主行 **1.6px 同色描边**模拟 Bold（只内嵌 Medium）；**修复**：`drawText` 复用缓存 TextPaint，填充未显式 `drawStyle = Fill` 会继承 STROKE → 未开始唱的行变空心，填充调用已显式指定；未唱行改为整层 `UnsungLayerPaint` 28% 透明（替代从未真机验证的常量遮罩分支）；
  - 封面阴影：底边 28px（峰值 0.16 黑）、右侧 18px（峰值 0.10），两端 / 上下 6px 内收 + 10px 淡出，常量 `COVER_SHADOW_*`。
- **专辑详情页**（`AlbumScreen.kt`，重写为单一 `LazyColumn` + 叠放封面 Box）：
  - 版式：封面 735×735 @ (80,80)、圆角 10；标题 60 Bold / 70、歌手 36、流派·年份 30（占位「专辑 · 年份」）、简介 33 / 47.5（最多 2 行 + 更多，异步到达不占位）；按钮行 70（播放胶囊 210×70 @ x=897 + 随机 / ✓ / 「…」三枚 Ø70（与播放胶囊等高），间隔 54）；曲目行 109（序号槽 865..925 右对齐 / 歌名 950 / 时长右缘 1850；序号 30 / 歌名 34 / 时长 30）；聚焦白胶囊 862..1872×92（`#E0E0E0`、黑字、▶ 替换序号，用户明确保持）+ 42px 阴影；
  - 动态表头 `headerHeight` = **423（无介绍）/ 532（有介绍）**（`103 + 70 + 14 + 57 + 0 + 38 + (14 + 95) + 37 + 70 + 34`）；锚点 = 表头 + 2×109 = **750 / 641**；阈值 = `infoBottom − 1080`；
  - **两段式滚动**（用户确认的 Xbox 规则）：① 焦点在曲目 1–3 整页不动；② 第 4 首起每 ↓ 一行上移 109，封面钉 y=80，曲目行单独滚动在阈值处截止（有「更多」时 +1px 探出）；③ 「更多」标题冒头后封面与列表逐像素同步上移（封面偏移 = 滚动量 − 阈值）；终态：封面底边 204 / 信息块顶 329（文字 329–409）/ 标题块顶 469 / 卡片顶 560（底部留白 32、卡片锚点 390）；
  - 底部恢复「**更多{歌手}的作品**」（同歌手其他专辑、320 封面 + 名称 30 + 年份 28、打乱一次、聚焦 1.15×）；用户否决「其他版本」「音乐视频」；背景 = `ArtworkTone.themeColor` 混 55% `#6B5646` → S 0.16–0.30 / V 0.28–0.36（10% 纵向压暗，兜底 `#574A3E`）；`PlayerReturn` 改记 `firstVisibleItemIndex/ScrollOffset`，还原窗口 `scrollEnabled=false`；删除「其他版本」版本名匹配与 `vm.loadLibrary()` 调用；
  - `AlbumFocusScrollSpec` / `MoreRowBringIntoViewSpec` 180ms。
- **打开专辑过渡页**（`AlbumSplash.kt` 新 / `AppViewModel.kt` / `AppRoot.kt`）：`AlbumSplash` 状态 + `dismissAlbumSplash` + `albumSummary`；仅 `openAlbum` 置位（`back()` / `PlayerReturn` 不触发）；96px 小图取主色铺实心底（取不到 `Palette.Bg`）+ 居中 72sp Bold 白专辑名（最多 2 行、淡投影）；时间轴 0–0.5s 完整显示（标题 120ms 淡入）→ 0.50s 标题淡出 150ms → 0.575s 背景淡出 125ms → 0.70s 移除；详情未就绪保持、5s 兜底；返回 / 进播放立即清除；不消费按键、无可聚焦节点。
- **全 App 苹方**（`ui/theme/AppFont.kt` 新 / `AppRoot.kt` / `App.kt` / `SearchScreen.kt` / `Dialogs.kt` + 19 个 `TextStyle` 文件）：`AppFontFamily = FontFamily(Font(R.font.pingfang_medium, FontWeight.Medium))`；`PlayerFontFamily` 别名；根级 `LocalTextStyle`；`TextStyle(` 机械改写 92 处（18 文件）+ 补跑 `AlbumScreen` 10 处 = 102 处、19 文件（收尾工作区 104 处 `fontFamily = AppFontFamily`），跳过已有 `fontFamily` 的 7 处；两个 `AndroidView` 输入框设 `typeface`；`App.onCreate` 后台预解析 11MB 字体；只有 Medium（Normal 落 Medium、Bold 系统合成）。
- **英文水平拉伸 6%**（`ui/components/StretchedText.kt` 新 + 24 个含 `Text(` 的文件 + 歌词组件）：`LATIN_STRETCH = 1.06f`（叠图 223 vs 210px）；`isPureLatin`（按 code point 判 CJK）、`StretchedText`、`StretchLatinLayout`；纯拉丁测量宽 ÷1.06、布局宽 = 实测 ×1.06、绘制 `drawWithContent + withTransform`（**不建图层**；先经 `placeWithLayer` 图层方案实测滚动变差后改回）；按 `textAlign` 取左 / 中 / 右锚点并补 `placeX`；`Text(` → `StretchedText(` 121 处（24 文件），跳过 `AlbumScreen` 简介 `AnnotatedString` 1 处；歌词行级另加 5 处（`KaraokeLineText` 整块 Canvas 包 `StretchLatinLayout`；`SyncedLineText` 主行 / 译文行各自判定）；含中文不拉伸。

**验证**：真机 release + AOT，XB-01～XB-13 记录见 `qa-device` 阶段四十三：
- 专辑页：阶段①②③逐项截图核对（封面钉住 / 右列 109 步进 / 「更多」冒头后封面同步上移 / 终态封面底 ≈204、标题块顶 ≈469、卡片顶 ≈560）；对齐 / 间距 / 胶囊阴影 / 动态表头（有 / 无简介）/ 底部「更多{歌手}的作品」；
- 播放页：背景取色 `#706255`、封面 540 @ 212、歌词字号 / 行距 / 译文 30px、均衡器 4 方块、歌词加粗、封面阴影；未唱行实心灰 + 逐字填充；
- 过渡页：实心取色底 + 居中专辑名 + 0.7s 淡出（代码 + 真机观察）；
- 字体：后续 E16 改为全 App SF Pro（播放页 700、歌手 500、其他页 500；中文系统 fallback；移除苹方）；取消旧 1.06 拉伸；
- 单测 84 例 = 82 通过 + 2 跳过（真实 NAS 冒烟）+ 0 失败；最终测试包见 E16（ui19，`fe0b96ea…d760`，24,370,411 bytes）；**未替换 `dist/`（仍 `87289fa0…a059e1`）、未提交 git**；过程截图在 `_work/tv-shots/`。

**教训**：
- 用「同色描边 + 填充」合成 Bold 时，**填充必须显式 `drawStyle = Fill`**：`drawText` 复用同一份缓存的 `TextPaint`，描边后不指定样式会继承 STROKE，未开始唱的行整行变空心（真机才发现）。
- 「未唱行 28% 白」不要靠绘制时条分缕析的遮罩分支（那条旧分支从未真机验证，一上真机整行全白）；**把整行不透明画进 28% 透明度的层**最稳，描边 + 填充也不会叠亮。
- 字体统一后「字号对不上」会变成「字宽对不上」：PingFang 的拉丁字形比 Xbox 的 SF Pro 窄约 6%（223 vs 210px）；只缩放绘制不收窄测量会让换行 / 省略号算错 → 拉伸要同时改测量、布局与绘制（`StretchedText` 的收窄 + `placeX` + `withTransform`）。
- 横向拉伸**别建离屏图层**：`placeWithLayer` 方案实测滚动变差，改为 `drawWithContent + withTransform` 后数字回落。
- 电视上「先有性能再谈动画」的直觉要拿数据校正：App 自身每帧只有 5–6ms，janky 的大头是每帧约 15ms 的固定开销；对照实验（顶栏胶囊 UI 1.6ms/帧却 janky 32.9% / legacy 0%）说明「帧节奏均匀」比「janky 百分比」更接近观感。
- 过渡页只从 `openAlbum` 置位、纯展示不消费按键：否则返回 / 进播放页后不透明页会继续盖住下层；详情 5s 兜底必须保留，失败时露出详情页自己的加载态。

**遗留**：流派数据缺失（占位「专辑 · 年份」）；`bio`（`AnnotatedString`）未拉伸；`StretchedText` 的 RTL / `IntrinsicSize` 边界；歌词 `SyncedLineText` 走双层文本；同歌手无其他专辑时「更多」整段不渲染；性能探索（E15）暂停；「其他版本」「音乐视频」不做；`dist/` 正式包与 `dist/docs/` 快照未刷新。

### E15 性能探索：封面预解码 + 换排过渡 · 结论（2026-12-20，**暂停**）

**问题**：用户反馈「为了性能没有过渡动画」「滚动卡」；目标 janky ≤10%、p90 ≤20ms。

**基线**（10↓ + 10↑、180ms、release + AOT）：专辑 25.6% janky / p50 19ms / p90 30ms、歌曲 19.6% / 15 / 20、艺人 24.9% / 18 / 26、最近添加 18.8% / 17 / 23、播放列表 20.5% / 17 / 25；歌词播放 10s 44 帧、单次重绘 p50 48ms、janky 34%。

**关键发现**：
- 电视每帧有约 **15ms 固定开销**（vsync 唤醒 + 合成上屏），App 自身每帧只 5–6ms；
- 对照实验：顶栏胶囊滚动 UI 仅 1.6ms/帧，janky 32.9%，但 **legacy 0%** → **janky ≤10% 在这台电视上物理不可达**；感知指标应改为「帧节奏均匀（legacy janky）+ 无 33ms 以上重帧」。

**已落地（代码里，未提交）**：
- `CoverLoader.prefetch` + 资料库四节（艺人 / 专辑 / 歌曲 / 最近添加 / 播放列表）下一排预取 `prefetchCoverRows`（焦点回调触发、IO 后台解码，Key = (url, targetPx)）；
- `LibraryFocusScrollSpec.scrollAnimationSpec = tween(300)`（换排滚动加回过渡；连按时 Compose 用新目标取消旧动画、不吞键）；
- `AlbumFocusScrollSpec` / `MoreRowBringIntoViewSpec` 用 `tween(180)`；
- 顶栏 / 资料库的「graphicsLayer 参数式」经核实原本已是 lambda 式（无改动）。

**效果**：预解码对帧数据无影响；180ms 动画时专辑页 legacy janky 5.07%（单次测量，后续复测 16.8%，波动待定）；A/B 系统字体反而更差（legacy 27–32%）→ **苹方不是退化原因**；拉伸改无图层后数字不变。

**结论**：待续；建议后续按「**legacy janky + 无重帧**」验收，并继续查阶段③改造与帧节奏的关系。E14 已完成（真机验证通过、未发版）；E15 暂停，改动保留在 `main` 工作区未提交。

---

## 4. 实验纪律（这条项目踩过的坑都在里面）

1. **一次只动一个变量**：实验分支里别顺手改版式或重构，否则回滚时说不清是哪个改动生效。
2. **放大不能写在焦点节点自己身上**：`boundsInRoot()` 会带缩放，`bringIntoView` 会按放大包围盒滚父容器（换卡抖动就是这么来的）。放大放内层，焦点节点在外层。
3. **别让系统自动滚动和页面自己的滚动抢方向**：首页已用 `LocalBringIntoViewSpec` 把自动滚动置 0，实验里新增滚动容器时沿用同一原则。
4. **动画/时序类问题只用截图看不出来**：挂 `snapshotFlow` 打日志、`dumpsys gfxinfo` 量帧数，用**数字**定论。
5. **电视上的问题模拟器未必能复现**（出帧策略、release+AOT、遥控器按键时序、系统焦点抢占）。真机验证是唯一验收标准。
6. **改 UI 数值 → 同步 `docs/design-spec.md`；跑真机 → 同步 `docs/qa-device.md`；交付物变化 → 刷新 `dist/`**（硬规矩，每轮都要做）。
7. **密钥不进库**：`tools/fnmusictv-release.keystore`、`local.properties`、`local-smoke.properties` 都在 `.gitignore` 里，别用 `-f` 强加。

---

## 5. 冒烟测试的环境变量

`NetworkSmokeTest` / `PlaybackSmokeTest` 连真实 NAS，账号口令**不入库**：

```bash
export FNMUSIC_SMOKE_BASE=http://192.168.1.100:5666
export FNMUSIC_SMOKE_USER=admin
export FNMUSIC_SMOKE_PASS=****
```

未设置时这两个用例**自动跳过**（`Assume`），其余 102 例照常跑（全套 104 例）。
也可以在 `fnmusictv/local-smoke.properties` 写 `base= / user= / pass=`（同样不入库）。
