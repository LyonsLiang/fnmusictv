# 设计规范 · 1080p（v38：Xbox 版式 / 全 App SF Pro / 阴影预烘焙 / 顶栏气泡跟随 / 短专辑更多留白 / 歌词源混合 C / TTML 对唱 / 播放页版式校准 / 新版右下角控件 / 开关与图标优化 / 过渡页延时 / 喜爱歌曲歌单 / 歌单详情 / 队列聚焦放大与回弹修复 / 左切首帧回弹修复 / 位置与波形跟 vsync / 电视透明悬浮窗性能陷阱 / 队列固定槽 + 全局焦点进度 / 在线歌词脚本校验 / 过渡页背景压暗 / 过渡页与详情页同色 / 专辑取色色相簇 / 播放页暂停控制条常显 / 歌手页版式重做 / 代表专辑聚焦放大 / 代表专辑返回路径修复 / 歌手页进入专辑行保持代表行横向位置 / 播放页暂停态时间补零与暂停图标 / 播放页与队列页播放模式 + 队列页底部控制栏 / 播放页与队列页收藏右上角提示 / 队列页默认焦点回到当前曲封面卡片 / 队列页封面卡片 ←/→ 收起底部控制栏 / 队列页圆钮 ↑ 回上次浏览卡片、卡片返回直退、退出隐藏控制栏 / 进入播放页默认隐藏底部控制栏）

> 基准画布 1920 × 1080 px。应用内 `density` 固定为 1（1dp = 1px），因此本文数值就是代码里的 dp/sp，也是截图上的像素距离。
>
> 状态说明：标 ✅ 的数值来自参考截图的逐像素实测，已用模拟器截图核对；标 ◻ 的为无参考图时自拟，尚未逐像素校准。
>
> 与 v3 的差异：**播放页整体改为「回声台」（fn-music-tv 1.1.2）版式**——封面氛围渐变、左列封面+曲名+歌手、右列大字歌词（当前行按行进度填充）、底部「进度条 + 时间 + 三个圆形按钮」；v3 的播放页数值（歌词 80sp/行距 185、7 键控制条、模糊封面背景）全部作废。资料库、专辑、歌手、设置、首页数值沿用 v3。
>
> v3：播放页功能补齐——封面氛围取色、歌词连续滚动、控制条焦点与按键分层、队列封面流。
> v4：按回声台源码 + `_ref_shots/11-player.png`、`12-controls.png`、`18-coverflow.png` 逐像素对齐播放页；取色算法照搬其结论（中位切分取色 + 归一化 + 常量覆盖）。当前实现以本版为准。
> **v5：新增登录页**（§11），按 `_ref_shots/02-login.png`（回声台 1.1.2 真机截图）1:1 复刻；首次启动进登录页，设置 → 账户可重新登录，登录成功回首页。播放页与其余页面数值不变。
> **v6：登录页改为飞牛官方版式**（§11 整体重写），参考 `am素材/登录页/登录页.png`；NAS 地址默认 http + 端口 5666（手填端口优先）、保持登录默认勾选；文字行盒改固定槽位。播放页与其余页面数值不变。
> **v7：新增「正在播放」空态页**（§9，没有歌曲播放时进入）；顶栏搜索 / 设置图标改为 `am素材/图标素材` 的位图（按状态取图 + 着色），播放页与其余页面数值不变。
> **v8（2026-11-25）**：专辑页改为**单滚动容器**（左封面固定、右列 LazyColumn 含表头/曲目/信息/更多作品，见 §7）；播放页歌词改用**回声台同款组件**（`accompanist-lyrics-ui`，逐字填充 + 逐字弹跳辉光 + 译文行；字体改系统字体、行距 107，见 §8.1）；滚动/歌词细节见 §7、§8.1。**（歌词字体 / 行距已在 v13 改为全 App SF Pro 74sp / 92（中文系统 fallback）；专辑页整页已在 v13 按 Xbox 版式重写，旧几何作废）**
> **v9（2026-12-03 / 12-18 / 12-19）**：§8.2/§8.3 补上播放页封面流**两段式返回**与 OK 一次退出（E06）；§2 / §7 **专辑页曲目行按参考图实测校正**：序号/标题/时长改 **PingFang Medium 31sp**、内容左右内边距 37/30、高亮条 866..1869·高 94、播放三角 30dp、内容列修正为 x=853..1869（**v13 已按 Xbox 版式重写：序号 / 时长 30、歌名 34、白胶囊 862..1872×92**）；§13 补记未改的颜色差异；**2026-12-19 按当前实现核对重写 §6 歌手页**（旧 Apple Music 参考数值作废）；**§5 补记艺人圆形卡聚焦放大 1.06×**（同专辑网格，含第一排聚焦余量；**同日后续 v10 已按新素材改为头像 1.15×，见上**）；**§5 资料库歌曲页按 p2 复刻**（左栏 5 个新图标与颜色、封面 80 / 行高 96 / 选中白胶囊 / 双 66px 排序圆钮 / 新汉堡与升降序图标）；**§5 艺人 / 专辑页表头与歌曲页同一套几何**（标题 30 Bold 行高 36、字形顶 211；计数顶 247；右上排序钮由 52px 旧钮改为 **66px 圆钮 + 新版汉堡菜单 `sort_menu_34.png` 34dp**，x=1773..1838、y=209..274；26px `sort_menu.png` 删除）；**资料库高亮唯一**：焦点在顶栏（进入未按 ↓ / ↑ 回顶栏 / 返回或双击回顶栏）时，左栏不画当前节深灰胶囊、文字/图标回默认灰 `#BBBBBB`，只保留顶栏白色焦点气泡；焦点进左栏或右侧内容后恢复原规则（立即切换、无过渡）；**资料库进入首帧** `navHasFocus` 初值按进入意图置位（不闪胶囊）；**launcher / 多任务图标**不用自适应图标，改用自带圆角的 2× 高分辨率 `mipmap-*/ic_launcher.png`（见 §13）。
> **v10（2026-12-19）**：**资料库「艺人」页按 `am素材/资料库效果素材` 三张参考图改滚动模型**（只改艺人页；专辑 / 歌曲页本轮不动）：表头（艺人 / 计数 / 排序钮）进入滚动容器与网格一起上滚；滚动视口顶 **y=132**，顶部叠 **y=132..168（36px）页面底色渐变**（`#282829 → 透明`），内容滚到这里淡出而不是被硬切；焦点行滚到滚动视口垂直中线（**焦点行顶 y=606**，滚到顶夹回 0）；首排顶 **313**、行距 **413**（原 318 / 407）；聚焦放大改为**头像 1.15×**（320→368，名字不缩放、随头像下移 24px、保持与头像间距）；非聚焦名字 `#8E8E90`、聚焦白；详情返回仍按离开前 index/offset 精确还原（实测前后截图 sha256 一致）；左栏深滚时 → / OK 先回顶部再聚焦首卡。见 §5、§5.1、§12、`qa-device` 阶段四十（OA-01～OA-08）
> **v11（2026-12-19 晚）**：**滚动模型 + 顶部渐隐推广到资料库「专辑」「歌曲」页**（艺人页行为不变；最近添加 / 播放列表当轮未动，已由 v12 统一）：专辑页表头（专辑 / 计数 / 排序钮）进 `LazyVerticalGrid` 第 0 项随内容上滚，视口顶 **y=132** + **y=132..168（36px）**页面底色渐隐，表头内容顶 **207**、首排封面顶 **313**、行距 = 卡片高 + 40（2 行卡高 430 → 实测 **470**，第二排封面顶 783）、焦点行顶 **606**；专辑聚焦与艺人统一为**封面 1.15×**（只放大封面；标题 / 歌手不缩放、随封面下移 24px），非聚焦标题 `#EDEDED`、歌手 `#8E8E90`、聚焦标题白；专辑卡 `gridIndex = index+1`（表头占第 0 项），详情返回前后截图 sha256 一致。歌曲页表头进 `LazyColumn` 第 0 项，表头内容顶 **207**、首行行顶 **305**（封面顶 313）、行距 **96**、焦点行顶 **606**，焦点白胶囊等 p2 几何不变。共用常量 / 策略由 Artist 专用改为 `LibraryFocusScrollSpec` / `LIB_*`（`LIB_COLUMNS=4 / LIB_VIEWPORT_TOP=132 / LIB_CONTENT_TOP=207 / LIB_FOCUS_ANCHOR=606 / LIB_FADE_HEIGHT=36`、`scrollLibraryRowToAnchor(state, gridIndex, row, row0Top)`（`scrollToItem` 定位 → `withFrameNanos` 读真实布局 → `scrollBy` 一次性补偿，不用负偏移）、`LibraryTopFade`；`LIB_CONTENT_TOP` 保留用于 `contentPadding.top = LIB_CONTENT_TOP - LIB_VIEWPORT_TOP`，`SONG_ROW0_TOP` 已删）；左栏深滚 → / OK 先回顶再聚焦首卡**推广到全部 5 节**（`enterTick`；`canEnterFocus = { railHasFocus 或 forceEnter }` 守卫 + 失焦 / 左栏 ← / 切分区清零：请求发出后焦点已离开左栏只消费、不抢焦点；遥控器 OK 由根节点直接消费）。见 §5、§5.1、§12、§13、`qa-device` 阶段四十一（PA-01～PA-08 / SA-01～SA-08）
> **v12（2026-12-19 晚续）**：**滚动模型 + 顶部渐隐推广到资料库「最近添加」「播放列表」**，五节全部统一（最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲）：两页表头（最近添加 / 播放列表 + 计数，无排序钮）进入 `LazyVerticalGrid` 第 0 项随内容上滚，视口顶 **y=132** + **y=132..168（36px）**页面底色渐隐，表头内容顶 **207**、首排封面顶 **313**、行距 = 卡片高 + 40（最近添加 1 行卡高 408 → 实测 **448**、2 行卡高 430 → **470**，第二排封面顶 761）、焦点行顶 **606**；聚焦统一 **封面 1.15×**（只放大封面，标题 / 歌手不缩放并随封面下移 24px），无排序钮；`AlbumCatalog` 合并有 / 无排序两套布局（表头 `key="album-header"` / `"recent-header"`，标题「专辑」/「最近添加」），`PlaylistCatalog` 重写为同款网格（表头 `key="playlist-header"`、新增 `PLAYLIST_ROW0_TOP=313`、详情返回 `gridIndex = index+1` + `scrollLibraryRowToAnchor`）。**卡片上下文菜单关闭**（返回键 / 点空白 / toast 动作）改为 `forceEnter=true; enterTick++` → 回顶并聚焦首卡（修复深滚时首卡不在组合树、`firstCardFocus.requestFocus()` 静默失败导致的焦点悬空）；首行 ↑：专辑 → 排序钮，最近添加 / 播放列表 → 顶栏「资料库」。播放列表当前只有 1 个歌单，多行滚动 / 详情返回未真机实测（用户确认无需测试）。见 §5、§5.1、§12、§13、`qa-device` 阶段四十二（RE-01～RE-08 / PL-01～PL-04）
> **v13（2026-12-20）**：**按用户决定「1:1 复刻 Xbox 版 Apple Music」重写播放页、专辑详情页，并新增打开专辑的过渡页；全 App 主字体统一内嵌 SF Pro（播放页 700 / 其他页 500；中文系统 fallback）、歌词主行加粗、专辑详情封面加阴影（播放页封面无阴影）；性能探索暂停（改动保留）**：
> - **§8 播放页**：背景改为封面取色的**纯色**（`Ambience.playerToneFromPixels` 只统计有彩度像素，S 0.18–0.36、V 0.439；1989 封面 `#706255` vs Xbox `#706156`；换曲 650ms；无封面 `#4C443F`）；封面 **540×540 @ (80,212)**（圆角沿用 16，封面流同尺寸、`FLOW_TOP` = 177.12）；歌名 **30sp** + 动态波形框（4 竖条，播放时随机上下伸缩、暂停回到 4 个 4×4 方块）、歌手 30sp 且颜色 = 底色 + 113（2026-12-20 深夜：歌名 + 歌手 + 波形框整体下移 10px，`TITLE_TOP = 765`，波形底对齐歌名底；**2026-12-22 ui52 已回调：`TITLE_TOP = 756`、文字右界 1736、超长歌名渐隐，见 v16 补记 ui52**）；歌词主行 **74sp / 行高 92**（`LineHeightStyle(Trim.None)`；当前行字形顶 436、文字左缘 815.2 / 右界 1648 → ui52 **1736**）；译文 **30sp / 行高 60**；行块上下内边距 42；已唱 `#F4F2EC`，未唱 / 下一行 / 译文统一 **28% 白**（底色 + 39），取消按距离变暗与非焦点行 0.98 缩放；`LYRIC_STROKE_PX = 1.6f` 同色描边模拟 Bold（填充显式 `drawStyle = Fill`，未唱行整层 28% 透明）；**播放页封面无阴影**（2026-12-20 深夜用户更正：需要阴影的是 §7 专辑详情页大封面）。
> - **§7 专辑详情页**：`verticalScroll` 重写为单一 `LazyColumn` + 叠放封面 Box；封面 **735×735 @ (80,80)**（圆角 **28**，2026-12-21 上午由 10 调大）+ **CSS 5 层风格阴影**（2026-12-21 上午起：`0 14px 25px -28px /0.105` 等 5 层，方案 B 近似，左右对称含左侧阴影，见 §7 封面行）；动态表头 **423（无介绍）/ 532（有介绍）**（标题 60 / 70、歌手 36、流派·年份 30 占位、简介 33 / 47.5 最多 2 行 + 更多）；聚焦锚点 = 表头 + 2×109 = **750 / 641**；**两段式滚动**（前 3 首不动 / 第 4 首起逐行 109 / 阈值 `infoBottom − 1080` 后封面与列表同步上移；终态封面底 204 / 信息块顶 329（文字 329–409）/ 标题块顶 469 / 卡片顶 560；底部留白 32、卡片锚点 390）；播放胶囊 **210×70 @ x=897** + 随机 / ✓ / 「…」三枚 **Ø70**（与播放胶囊等高）；曲目行 **109**（序号槽 865..925 右对齐、歌名 950、时长右缘 1850；序号 30 / 歌名 34 / 时长 30）；聚焦白胶囊 **862..1872×92**（`#E0E0E0`、黑字、▶ 替换序号）+ CSS 5 层风格黑阴影（方案 B 近似，见 §7 胶囊阴影）；当前播放行未聚焦时序号位置 3 条动态波形（高 2.8..19.6，ui46 高度 -30%）；底部恢复「**更多{歌手}的作品**」（标题 31 @ x=80、320 封面 + 名称 30 + 年份 28、打乱一次、聚焦 1.15×）；背景 = 封面主色混 55% `#6B5646`（S 0.16–0.30 / V 0.28–0.36，10% 纵向压暗；兜底 `#574A3E`）**（v13 当时口径；已被 v24 / v25 压暗与 v26 色相簇取色取代，现行见 §7.1）**；`PlayerReturn` 改记 `firstVisibleItemIndex/ScrollOffset`。
> - **打开专辑过渡页（§12）**：列表 `openAlbum` 置位，全屏**实心取色底**（96px 小图主色；取不到 `Palette.Bg`）+ 居中专辑名 **72sp Bold 白**；0–0.5s 完整显示（标题 120ms 淡入）→ 0.5s 标题淡出 150ms → 0.575s 背景淡出 125ms → 0.7s 移除；详情未就绪保持、5s 兜底；返回 / 进播放立即清除；不消费按键。**（v13 当时口径；现行取色与时间轴见 §12）**
> - **§2 / §11.4 字体（2026-12-20 晚最终）**：**所有文本统一使用内嵌 SF Pro 可变字体**（`res/font/sf_pro.ttf`，21.5MB；`wght` 轴按页面取 **播放页 700 / 其他页 500**，由 `LocalLatinFontWeight` 提供，播放页根部覆盖 700）；**移除内嵌 PingFang**（根级 `LocalTextStyle`、显式 `TextStyle`、搜索框 / 弹窗 `EditText` 全部改 SF Pro）。SF Pro 无 CJK 字形，中文 / 日文 / 韩文由 Android 系统 fallback 渲染（不再内嵌中文字体）。`StretchedText` 保留旧名但统一用 SF Pro。
> - **§2 / §13 英文拉伸（已取消）**：改用真实 SF Pro 后不再做旧的 1.06× 水平拉伸；中文 / CJK 由系统 fallback 渲染（SF Pro 无 CJK 字形）。
> - **§12 动效**：资料库换排加回 **300ms** `tween`；专辑页 / 更多卡片行 **180ms** `tween`；封面预解码（`CoverLoader.prefetch` + 四节下一排预取）为性能探索，**目标未达成、已暂停**（电视每帧固定约 15ms，janky ≤10% 物理不可达；验收建议改为 legacy janky + 无重帧）。见 §1、§2、§7、§8、§11.4、§12、§13、`qa-device` 阶段四十三（XB-01～XB-13）

> **v14（2026-12-21 上午）**：**播放页 / 专辑详情页收尾 + 歌词在线源加固**——专辑详情大封面阴影改 CSS 5 层风格（方案 B 近似、左右对称）；专辑聚焦白胶囊阴影改 CSS 5 层风格（方案 B 近似，支持 spread）；播放页歌名前动态波形框（4 条）与专辑当前播放行 3 条动态波形（共用 `PlayingWaveform`）；播放页封面无阴影；歌名 + 歌手 + 波形框整体下移 10px（`TITLE_TOP = 765`）；歌词源 = 网易云 YRC → 酷狗 KRC 兜底 → 网易云 LRC + tlyric，`(feat. …)` 去括号搜索，LRC 回落非当前行 28% 白；YRC 译文用 `ytlrc`、剔除「作词 / 作曲 / 制作人 …」制作信息行、超长单音节自动换行。详见 §7、§8、§13。

> **v15（2026-12-21 晚上）**：**12-21 全天收尾口径统一**——专辑大封面圆角 **28**、阴影第 1 层 `-28px` / 第 5 层 alpha 0（§7 封面行）；曲目聚焦胶囊阴影 5 层 CSS（第 1 层 `-12px`、第 5 层 `-17px`，§7 胶囊阴影）；专辑播放胶囊三角与曲目选中行「▶」改用 `播放按钮.png` 素材（26dp / 24dp，§7 按钮行、聚焦行）；顶栏导航普通 **500** / 气泡项 **650 + CJK 0.4px 补粗描边**（§3，系统 CJK fallback 不区分 600/700）；资料库焦点换排滚动 `300ms cubic-bezier(0.4, 1, 0, 1)`、锚点 0.5（§5 / §12）；歌词来源为**服务端优先 + 在线逐字补齐（ui44 方案 C）**：`preferred`/source 候选、YRC/KRC/LRC 自动识别、相对词时间兼容；服务端本身是 YRC/KRC 时用服务端，只有行级 LRC 时仍请求在线逐字源（网易云 YRC → 酷狗 KRC），两边都只有行级 LRC 时服务端优先（§13）。
>
> **v16（2026-12-21 深夜 / ui45～ui49）**：**12-21 晚收尾整理**——① 专辑封面 / 曲目聚焦胶囊的 CSS 5 层阴影改为预烘焙 `ImageBitmap`（`buildCssShadowImage`，几何 / alpha 不变；每帧一次 `drawImage`；ui45，§7 / §11.9）；② 专辑当前播放行 3 条动态波形高度 -30%（`TRACK_WAVE_MIN_HEIGHT 4 → 2.8`、`MAX 28 → 19.6`；播放页 4 条 4..20 不变；ui46，§7）；③ 顶栏字重 / 颜色 / 图标全部只跟随白色气泡：气泡内黑字 `#161616` + 650 + 中文 0.4px 描边 / 黑图标，气泡外（含当前页）一律默认暗灰 `#9A9A9C`（图标回素材原灰）/ 500；焦点进内容、气泡淡出后全栏回默认；字重 / 描边随滑块 240ms `tween(FastOutSlowIn)` 过渡，当前页不再单独高亮（ui47～ui48，§3）；④ 短专辑（信息块底边 < 封面底 815 + 45）信息块底部补留白，让「更多{歌手}的作品」标题顶 = max(infoBottom, 860)、卡片上沿 = 975，不再被固定封面遮住（ui49，§7）。详见 `qa-device` 44.29～44.31 与 `CHANGELOG`。
>
> **v16 补记（2026-12-22 上午 ui50）**：歌手页（§6）**从专辑返回精确还原**——「最新发行」卡（**该入口已于 2026-12-28 移除**）/ 「代表专辑」大卡 / 底部「专辑」横排任一处点开专辑，返回时纵向 LazyColumn、代表专辑横排 ScrollState、底部专辑 LazyRow 均回到离开前位置，焦点回到点开的那张专辑卡；逐级返回（经播放页 / 其他专辑）仍保留该快照；实现为 `ArtistReturn`（AppViewModel，按艺人 guid 存）+ 三个区块各自的 FocusRequester，焦点落位后再 `scrollToItem` / `scrollTo` 强制精确位置。§6 / qa-device 44.32。
> **v16 补记（2026-12-22 晚 ui51）**：播放页支持 Apple Music TTML 原文自动识别：`<p>` 行 / `<span>` 词字时间；`x-translation` 与 `iTunesMetadata/translations` 的 `zh-Hans` 译文（按 `itunes:key` 对应，与原文相同不显示）；`x-bg` / `x-roman` 不进正文与逐字时间。对唱：从 `<p ttm:agent>`（可继承外层 `<div>`）取 agent，按时间顺序恰好两个时第一个出现的行左对齐、第二个右对齐；0 / 1 / 3 个以上保持通栏；行宽不变、译文跟随对齐、逐字填充与滚动不变；只有行级时间的 TTML 仍走 `SyncedLine`，不左右分列。见 §8.1 / qa-device 44.33～44.34。
> **v16 补记（2026-12-22 深夜 ui52）**：① 播放页按用户新参考图（`_work/ref-layout/`）微调：歌词右内边距 240→152（文字右界 1736，右对齐歌词 / 译文右缘 x≈1732 = 94dp；左缘 815.2 不变）；歌名盒顶 765→756（字形顶 765、7dp）；波形→歌名可见间距 21→19px（常量仍 16，因歌名改为自定义单行 Layout 后量法变化）；歌手相对歌名上拉 8→3（歌名降部底→歌手顶 8px、歌手 T 字形 800..821、底距 129dp）；歌名 / 歌手字号仍 30sp（用户选 A，字宽比 Apple 窄约 8%）。② 新增 `PlayerTitleRow`：短歌名整组居中；总宽超过封面 540 时贴封面左缘、单行排到右缘，右缘 26px 渐隐（离屏 `DstIn` 透明度遮罩）后裁掉，不换行 / 不省略号；统一 40px 行高，纯拉丁歌名在行内垂直居中，避免歌手行上跳。③ 对唱计数修正：只统计 `type=person` 的 agent（未声明 type 的旧样本按 person）；`group` / `other` 不计入、保持通栏，2 人 + 合唱时仍 v1 左 / v2 右。见 §8.1 / qa-device 44.35～44.36。
>
> **v17（2026-12-23 晚 ui53）**：**播放页右下角控件对齐新版 Apple Music**（只改右下角，左下角「简介」不做）——① 进度条上方三圆：**翻译 / 收藏 / 音频增益**（参考图「三点」按用户要求由音频增益替换）；视觉直径 70、间距 24、右缘 1840、y=797..867；默认底白 8%、选中白 16%、聚焦纯白 + 深色图标，选中态不再用珊瑚色。② 进度条下方新增 **歌词 / 队列胶囊**：172×70 @ x=1668..1840 / y=960..1030，外底白 8%，左「歌词」当前态块 72×62 白 31%（4px 内缩），右「队列」聚焦变白、OK 打开现有全屏封面流队列；不新增右侧队列列表。③ 进度条与时间左右边距 94→80（轨道 x=80..1840、中心 y=904），右缘与三圆 / 胶囊对齐。④ 增益弹层保留 20 段，右对齐到 80 右缘并浮在三圆上方 24px（608×208，底 `#F21B1715`）。⑤ 翻译开关默认开、全局持久化；只切换渲染，不重新请求 / 解析歌词；无译文曲目也显示按钮。⑥ 图标改为按 1080p 实际绘制尺寸烘焙的 **1:1 alpha 蒙版**（翻译 42 / 收藏 30 / 歌词 28 / 队列 32，增益 Canvas 34），解决高分辨率源图运行时缩放锯齿。见 §8.1 / §8.2 / §13 / qa-device 44.37。
> **v18（2026-12-24 ui54～ui64）**：**播放页交互收口 + 图标优化 + 进入播放页去遮罩 + 队列性能 + 专辑过渡页延时**——① 控制条焦点链改为根 `↑` → 翻译、根 `↓` → 歌词/队列胶囊；三圆 `←/→` 翻译 ↔ 收藏 ↔ 增益；进度条 `↓` → 歌词；歌词 / 队列拆为两个独立焦点（ui54～ui59）。② 翻译开启未聚焦 = 白 31% + 白图标、关闭 = 白 8% + 白图标、聚焦（开/关）= 纯白 + 深色图标（ui62）；收藏选中改实心星（未聚焦白 / 聚焦深色）；歌词开关（`Prefs.showLyrics`）关闭时右侧歌词隐藏，左列整体只水平平移到 x=690、y 不变（460ms `FastOutSlowIn`），重开回 x=80（ui59）。③ 队列封面流返回 / OK 关闭 / 选曲退出后焦点落回队列按钮；退场不抢焦点。④ 图标 P0+P1：专辑 4 图标与曲目行 ▶ 改 Canvas 矢量（删除 `album_*.png`），导航搜索 43×43 / 设置 46×46 改 1:1 alpha 蒙版，登录 logo 89×85（ui60）；首页美术 P2 不动。⑤ 进入播放页去掉 `AnimatedVisibility(fadeIn)`，下层页面卸载同帧即画完整播放页（ui61）。⑥ 队列选曲歌词解析移到后台线程；背景取色复用 640 封面并在封面流退场期间延后切换（ui63）。⑦ 打开专辑过渡页：标题淡入 260ms → 展示满 1.0s → 标题 500ms 淡出 → 背景 350ms 淡出（`FastOutSlowIn`）；标称 1.6s，电视动画缩放 0.5× 实测约 1.46s（ui64）。见 §7 / §8.1～§8.3 / §12 / §13 / qa-device 44.38～44.44。

> **v19（2026-12-26 ui75～ui79）**：**喜爱歌曲默认歌单 + 歌单详情对齐专辑页 + 队列聚焦放大 / 回弹修复 + 首页双击退出**——① 资料库 → 播放列表固定第一位内置「喜爱歌曲」歌单：封面用首页星图（`home_star_art`）、计数包含收藏、不可重命名 / 删除、不在「添加到播放列表」选择器；收藏状态同步该歌单与计数。② 所有歌单详情页按专辑详情页对齐：左 735 封面固定 @ (80,80)、圆角 28 + 阴影；标题 60 / 元信息 30 @ x=900、播放 x=897、首曲顶 366、曲目行 109（无小封面、序号 865..925、歌名 950、时长右缘 1850）；焦点移到曲目时左侧大封面切到该曲封面、回「播放」/「…」恢复歌单封面（喜爱歌曲 = 星图）；背景为封面取色纯色底；喜爱歌曲隐藏「…」与行内「移除」，普通歌单保留。③ 队列封面流聚焦封面 1.09×（540→588；文字不缩放并下移 24px、间距仍 16px）；聚焦卡第二行「歌手 — 专辑名」、未聚焦只显示歌手、当前播放卡歌名前波形、顶部来源 / 专辑名。④ **修复队列左右切换回弹（ui79）**：槽宽按最终焦点态直接到位（视觉缩放仍走 spring），目标项 offset 不再边滚边变；`animateScrollToItem` 直接居中、末尾 snap 成为空操作；新增 `PlayerQueueFlowTest` 回归。⑤ 首页第一次返回弹 Toast「再按一下返回退出应用」，2 秒内再按退出并停播；离开首页 / 进播放 / 弹窗后计时清零；其他页面仍双击回顶栏。见 §4 / §5 / §7.4 / §8.3 / §12 / §13 / qa-device 阶段四十七。
> **v20（2026-12-26 ui80）**：**队列左切首帧回弹修复**——用户反馈「从右往左慢速有轻微回弹、快速滚动明显回弹」。根因：LazyRow 焦点槽宽 588↔540（差 48px）；向左切歌时旧焦点在目标右侧、正是 LazyList 的滚动锚点，新聚焦槽变宽会把旧焦点顶右，列表为保持锚点不动自动把 scroll +48，导致目标与旧焦点中心先向左退 24px（1080p），再被滚动动画拉回；快速连按时每按一次都插一次 -24。修法：`PlayerCoverFlow` 在每个焦点变化的重组 apply 阶段（布局测量前）用 `SideEffect` 调 `reanchorBeforeFocusChange`——**仅 `newFocus < oldFocus`** 时把滚动锚点改到新目标并保持物理 scroll 不变：目标与旧焦点中心各向行进方向前移 24px，**外围可见封面完全不动**；右切保持旧逻辑（原本就只向行进方向移动）；`snapScroll` 归位不做预锚定。保留 `animateScrollToItem`（临界阻尼、不会过冲）；仅在「确实左切重锚且旧动画仍在跑」时等取消协程收尾 1 帧，避免新动画被取消后停住。新增按键驱动的 `PlayerQueueReboundGuardTest`（6 例）做逐帧回归；`_work` 逐帧探针 31 例零反向。见 §7.4 / §8.3 / qa-device 44.46。
> **v21（2026-12-26）**：**非视觉 / 帧驱动与真机性能陷阱**——① 新增 `ui/FramePacing.kt` 的 `awaitNextFrame()`：**release 包位置插值与动态波形跟随 vsync（`withFrameNanos`）逐帧推进**，**debug / Robolectric 保留 16ms 定时兜底**（零延迟帧回调会灌满单测主循环）；位置暂停时不跑帧循环、恢复重新起锚。② 本轮**未改任何歌词视觉效果**：辉光 / 模糊 / 逐字填充 / 翻译仍为原样（用户明确要求，不要为性能改）。③ 真机播放页约 52fps 的真因不是 16ms 定时器，而是电视 `com.miui.hybrid.tv`（快应用服务框架）残留的**完全透明悬浮窗**（520×200）让飞牛音乐全屏层在 SurfaceFlinger 中从 HWC `DEVICE` 降为 `CLIENT`（GPU）合成；`am force-stop com.miui.hybrid.tv` 后恢复到 **60.2fps / jank 0.17–0.33%**（官方 0.1.2 的 delay 版本同样 60.1fps），所以 **vsync 不是达到 60fps 的必要条件**。用户复测「没什么问题了」。**（2026-12-29 已本地提交 `9586709`。）** 见 §8.1 / §11.9 / §12 / [`qa-device` 44.47](./qa-device.md) / [`.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md`](../.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md)。
> **v22（2026-12-26，ui81 测试包）**：**队列封面流改为固定槽 + 全局焦点进度，消除过渡重叠与卡顿**——用户用手机慢动作录像发现左右滚动有轻微重叠、手感卡。根因：ui79 后焦点槽宽立即 588/540 切换、视觉缩放仍 spring，旧聚焦封面在 1.09× 时已落入 540 槽，会与反行进方向的邻封面重叠约 **8.3px**（快速连按 / 反向时最多约 32.6px）；同时 ui80 的 `SideEffect` 重锚 + 等待取消协程会每按多一帧、首帧仍有 24px 跳变。修法：**所有槽宽固定 540、间距 16，首末留白 690**；新增全局连续焦点位置 `focusPosition`（spring 0.75/700），每项：平移 = 24×clamp(i−f,−1,1)、缩放 = 1+0.09×clamp(1−|i−f|,0,1)，相邻项间隙恒 ≈15.7px；平移 / 标签下移走 `graphicsLayer` 层属性，不触发重排、不重录内容；删除 `reanchorBeforeFocusChange` 与等待取消协程；返回归位 `snapScroll` 时缩放与平移同帧 `snapTo`；按键事件预取前进方向 2 张封面。测试 `PlayerQueueReboundGuardTest` 改为固定槽断言、新增 `PlayerQueueOverlapTest`（真实渲染逐帧扫描 y=260，旧实现合并段 110..1230 失败、新实现通过）；单测 170 例 = 168 通过 + 2 跳过；测试包 `_work/apk/fnmusictv-0.1.2-queue-flow-test-2026-12-26.apk`（SHA-256 `121b0f4d…dcde4`）。真机 5 次 → + 5 次 ←（0.6s）：585 帧 / janky 1 (0.17%) / Slow UI 0；快速 5→+5←（连续 input）163 帧 / janky 6 (3.68%)。**（2026-12-29 已本地提交 `bd5963e`。）** 见 §8.3 / §12 / qa-device 44.48。
> **v23（2026-12-26，ui82 测试包）**：**在线歌词脚本校验（韩文 / 日文）与酷狗候选选择**——SISTAR《바빠》服务端 TTML 正确却显示中文空耳：酷狗歌词候选 15920686（空耳，时长差 9ms，score 10）被旧「时长差优先」选中，压过 22838694（韩文原词，差 42ms，score 60）；现先筛目标时长 ±5s，再按 score 降序、时长差升序。另在 `chooseLyrics` 增加文字脚本一致性：服务端有韩文而在线无韩文、或服务端有假名而在线无假名时，保留服务端；否则维持混合优先级。日文不能只检查汉字（与中文重叠），`hasKana` 覆盖平/片假名、片假名扩展、半角片假名。`LyricsSourcePriorityTest` 5→9 例；全量 174 例 = 172 通过 + 2 跳过；测试歌曲 Vaundy《踊り子》真机显示日文原文 + 中文译文、无空耳；测试包 `_work/apk/fnmusictv-0.1.2-lyric-jp-fix-2026-12-26.apk`（SHA-256 `d3db90ac…e4a3e`）。**（2026-12-29 已本地提交 `9588a70`。）** 见 §13 / qa-device 44.49。
> **v24（2026-12-26，过渡页背景压暗测试包）**：**打开专辑过渡页背景由原色主题色改为与专辑详情页相同的暗暖褐**——过渡页原先直接用 `ArtworkTone.themeColor` 铺满整屏，白色 / 浅色封面会得到近白底 + 白色 72sp 专辑名，既晃眼又读不清；现将压暗逻辑抽为 `ArtworkTone.backdropColor`（向 `#6B5646` 混 55%，S 0.16–0.30 / V 0.28–0.36；兜底 `#574A3E`），过渡页与专辑详情页共用。真机白封面《迷 (Remastered 2019)》过渡页 `#5C524D` / 详情页 `#5B514C`，亮粉封面《讨好自己》`#5C4047` / `#5B3F46`；白字对比度 ≥ 7:1。新增 `AlbumBackdropColorTest` 3 例；全量 177 例 = 175 通过 + 2 跳过；测试包 `_work/apk/fnmusictv-0.1.2-album-splash-tone-2026-12-26.apk`（SHA-256 `0c99902c…662d3`）。**（v26 已改为色相簇取色；本段旧 `backdropColor` 算法与其真机色值仅作历史，旧实现已随 `a3f87f3` 提交并被取代，不要当作现行结果。）** 见 §12 / qa-device 44.50。
> **v25（2026-12-26，过渡页同色测试包）**：**过渡页与专辑详情页改为同源同色**——v24 两处虽然都压暗，但过渡页用 96px 请求（解码 75×75）、详情页用 1000px 请求（解码 600×600），同一个 `themeColor` 直方图在不同尺寸下会选中不同色块（《完美世界》过渡页 `#473E35`、详情页 `#5B524C`）。现统一用 `AlbumMetrics.COVER_URL_SIZE = 1000` + `COVER_TARGET_PX = 740`，共用 `ArtworkTone.albumBackdropColor(bitmap)`（主色 / 亮部平均色 → 暗暖褐）和 `albumBackdropBrush(color)`（顶部原色、底部暗 10%）；过渡页 `tint` 直接存最终底色，摘要与详情封面 id 不一致时用详情封面重算。全量单测 177 例 = 175 通过 + 2 跳过；测试包 `_work/apk/fnmusictv-0.1.2-album-splash-same-color-2026-12-26.apk`（SHA-256 `aa773e6f…4a158`）。真机视觉复验未做（安装时电视在播其他 App）。**（v26 已改为色相簇取色；本段仅作历史，「过渡页 / 详情页共用同一张 1000px / 740 封面与同一函数」的思路保留，算法已被取代。）** 见 §12 / qa-device 44.51。
> **v26（2026-12-28）**：**歌手页默认版式重做 + 专辑取色改色相簇 + 播放页暂停控制条常显**——① **专辑过渡页 / 详情页取色改为色相簇并保留色相**（`a3f87f3`）：32×32 采样、15° 色相 × 3 明度档聚合、去白 / 黑 / 灰、彩色候选按面积 × 饱和度 × 明度 × 色相偏好加权、保留选中色相压暗、灰阶 / 强彩像素不足 4% 用中性兜底 `#5C5853`；过渡页与详情页共用同一结果（同一张 1000px 取图 / 740 解码封面）。现行 `albumBackdropColor` 先做色相簇选色，再由 `backdropColor` 保留色相压暗；**v24 / v25 的旧选色（主色 / 亮部平均 → 混 55% 暖褐、兜底 `#574A3E`）已被取代**，两段仅作历史。**真机视觉复验未找到记录**（见 §7.1 / §12 / §13）。② **播放页暂停时底部控制条常显**（`b0fb185` / `b6bbbe5`）：不自动收起；恢复播放后重新按 5 秒计时；增益胶囊仍 3 秒自动收回；暂停时返回直接关闭播放页，播放中返回仍先收起控制条（见 §8.1 / §8.2；**44.67 修订：进入播放页默认隐藏控制栏，仅播放过之后暂停才常显，进入瞬间的暂停不展开**）。③ **歌手页默认版式重做**（`68a7d4f` → `cdf2854`）：标题行 + 14 首歌曲排行（列优先 2 行横向滚动）+ 代表专辑（1210×600；陶喆固定《黑色柳丁》《I'm O.K.》）+ 专辑横排；固定整屏写真背景，滚离顶部 220ms 交叉淡入预模糊压暗底图（320px、两遍盒式模糊半径 8、RGB ×0.30，纯 CPU 预烘焙，不用 `RenderEffect`）；横向焦点保左右边距、上翻代表专辑无回弹；旧「最新发行」「热门歌曲」「2×2」版式与 `f1d1484` 的「遮罩随内容滚动」均已废弃（见 §6）。
> **v27（2026-12-29）**：**歌手页背景淡入淡出改焦点触发 + 拉长**——旧 `blurActive` 以滚动位置判定：从代表专辑按上回歌曲排行时滚动全程保持模糊、滚到 0 才开始淡出；且 220ms tween 在本机 0.5 系统动画缩放下实际约 110ms，整屏背景切换突兀。重做为焦点区间状态 `backdropBlur`（代表专辑 / 专辑横排聚焦置 true；歌曲排行 / 顶部圆钮聚焦置 false），焦点离开代表专辑即与回顶滚动同时开始淡出；tween 220→**600ms**（本机约 300ms）。`ArtistBackdrop(coverId, blurZone)`；真机证据 `_work/apk/verify-artist-fade-2026-12-29/`；见 §6 / qa-device 44.56。

> **v28（2026-12-29，歌手页参考差异收口）**：按 `_work/screenshots/2026-12-28/jpg/` 1→9 文件名顺序完成剩余差异：顶部三圆钮焦点反白 + 收藏星形 + 图标放大 + 聚焦 1.088×；歌曲气泡白 6% + 14% 描边 + 圆角 20；代表专辑未聚焦面板白 13% + 浅色字、标题 32/年份 30/正文 38、圆角 22；专辑横排封面 1.15× + 文字下移 24 + 未聚焦标题 `#A0A0A0`、圆角 16；代表专辑右缘 60；歌曲第二行聚焦滚 64；**1→9 焦点链**（2→3、4→5、6→7、7→8、8→9）；标题行固定 112 / 分区标题 51 修复真机竖向高 16px；专辑卡聚焦锚到 y=320（底部 300 留白替代音乐视频行余量）。证据 `_work/apk/verify-artist-gaps-2026-12-29/`（9 帧、拼图、21s 演示视频）、`_work/artist-gaps-2026-12-29/{ref-metrics,focus-path-design,code-reuse}.md`；单测 190 = 188 + 2 跳过；测试包 `fnmusictv-0.1.2-artist-gaps-2026-12-29.apk`（SHA-256 `7779b922…4ef71e`）。`David Tao` →「陶喆同名专辑」已做**客户端显示映射**（`DisplayNames.kt` / `FnApi.parseAlbum`，`bb4ded2`；NAS 标签仍是 `David Tao`）。已知未改：代表专辑卡 1210×600/间距 20/左边距 60（参考未聚焦 1160×580、聚焦 1210×605、间距 40、左 80）；顶部右侧圆钮比播放高约 7px；未聚焦圆 68 vs 66；「音乐视频」行不做。见 §6 / `qa-device` 44.57。
> **v29（2026-12-29，代表专辑聚焦放大 1.043×）**：用户反馈「代表专辑没有放大效果」。按参考 5/6/9 号把代表专辑改为**未聚焦 1160×580 → 聚焦 1210×605（1.043×，绕中心，220ms 绘制缩放，布局槽不变）**；行边距 **80**、卡间距 **40**、横向 80 边距放进滚动内容（滚动容器全屏 1920，不裁掉外扩 25px）；聚焦左卡 **55..1265**、右卡 **655..1865**，未聚焦 80..1240 / 680..1840；横向显式滚动 `revealFeaturedCard`（左卡 0 / 右卡 600），**9 号页代表行停在右对齐**（8→9 由 0 滑到 600；**44.60 已改为：进入专辑行不改变代表行横向位置，默认 ↓ / 8→9 保持左对齐，6→↓ 保持右对齐**）；纵向锚点改为行2 顶 **26**（原 15）、代表专辑标题 196..224、卡顶 250 / 1072、专辑行锚 320（底部留白 340）；卡内 top padding 198、左 17、标题行高 42（CJK/Latin 统一推进）、正文行距 36、年份/正文上移 3；焦点在代表专辑时专辑区视觉下移 18px；专辑横排标题/年份**居中**、labelShift 26、封面上间距 5。真机 `measure.py` 硬门禁 109/109 + 参考项 20/20；缩放录屏 1164→1178→1196→1210。证据 `_work/artist-featured-scale-2026-12-29/verify/`（9 帧、zoom-transition.mp4、zoom-widths.txt、measure.txt、final-contact-sheet.png）；测试包 `fnmusictv-0.1.2-artist-featured-scale-2026-12-29.apk`（SHA-256 `2a40c827…0d7c`）；提交 `426f43d`；见 §6 / qa-device 44.58。**仍未改**：顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、音乐视频行不做、NAS `David Tao` 标签。
> **v30（2026-12-29，返回路径修复）**：用户要求录「下到底部再上去」时发现：旧包从底部按 ↑ 为 9→8→7→8→7→8…（代表专辑左卡 ↔ 歌曲第二行第一首循环），回不到顶部。参考 1→9 只定义了 7→8（第二行第一首 ↑ → 代表专辑左卡），未定义左卡 ↑；修法：左卡 ↑ → 第一行第一首（`featuredLeftUpFocus`），右卡仍 ↑ → 第二行第一首（6→7）。1→9 的 6→7 / 7→8 / 8→9 不变（**44.60 已改为：8→9 不再强制代表行右对齐，保持当前位置，默认路径为左对齐**）；底部 ↑ 路径 = 9→8→第一行第一首→播放。新包 `fnmusictv-0.1.2-artist-up-path-2026-12-29.apk`（24,485,267 bytes，SHA-256 `6af9c834…633e`）；录屏 `artist-page-down-up-2026-12-29-30fps.mp4`（14.63s / 1080p30）；提交 `f4c75a1`；见 §6 / qa-device 44.59。
> **v31（2026-12-29，进入专辑行不再强制代表行右对齐）**：用户反馈默认顶部连续 ↓ 到专辑行第一张时，代表专辑第一张错误左移。根因：`focusAlbumCard()` 无条件 `revealFeaturedCard(topAlbums.lastIndex)`，进入专辑行把代表行从 scroll 0 滚到 600（左对齐 → 右对齐）。用户已确认参考图 9 截错了；最终按 Option A 删除该调用（`ArtistScreen.kt`，提交 `9ee4158`，2 insertions / 3 deletions）：**进入专辑行不改变代表行横向位置**；默认 ↓×4 的 09 保持左对齐（左卡 80..1240、右卡可见 1280..1920），1→9 的 8→9 也左对齐；6→↓（右卡直接下到专辑行）保持右对齐（左卡 −520..640 / 右卡 680..1840，边缘 60/640/680/1260/1840）。新包 `fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（24,485,267 bytes，SHA-256 `e0842eba…f893`）；`measure.py` 09 默认期望 `left`，`--expect-09-align right` 仅用于参考图 9 自洽验证（参考图 9 仍右对齐）；真机硬门禁 109/109 + 参考项 20/20；旧 14.63s 上下录屏保留，新录屏 `artist-page-down-up-fix-2026-12-29-30fps.mp4`（12.80s）；见 §6 / qa-device 44.60。
> **v32（2026-12-30，播放页暂停态整改）**：用户对比当前暂停图与参考图确认 5 项：① 时间补零（`0:10`→`00:10`、`-3:26`→`-03:26`；`PlayerMath.formatTime` `%d:%02d`→`%02d:%02d`）；② 暂停时在已播放时间右侧 **16px** 加 **28×28** 白色暂停图标（仅暂停显示、纯显示、不可聚焦 / 点击、不改变时间居中）；③ 拇指 **4×16→3×16**（`drawRoundRect`，轨道 14 + 上下各出 1px）；④ 已播放条**左圆右直**、右端贴住拇指无缝（`clipRect(right = playedX)` 包全宽圆角轨道）；⑤ `TIME_ALPHA` **0.72→0.92**（已播放 / 剩余时间 / 图标统一，用户确认 A）。代码提交 `3e1de65`；新包 `_work/apk/fnmusictv-0.1.2-player-paused-badge-2026-12-30.apk`（24,493,515 bytes，SHA-256 `2053264a…a6174`）；全量单测 **192 例 = 190 通过 + 2 跳过**；真机 0:52 实测：`00:52` / `-02:44`、拇指 x=505..508（宽 3）/ y=896..911（高 16）、已播放条右端贴拇指逐行 gap=0、图标 x=559..585 / y=922..949（抗锯齿 bbox 27×28）、距时间右缘 17px（布局 16px）、时间中心 x=507.0、峰值 241.1 / 剩余 241.1 / 图标 240.1，脚本暂停 11/11 + 播放 8/8。**44.61 补充（图标预烘焙，`180e718`）**：用户反馈新包暂停图标发糊；`player_pause_badge.png` 由 352×352 源图直拷 / 运行时缩放改为 **28×28 预烘焙 alpha 蒙版**（RGB 纯白 + alpha、889 bytes；源 alpha `MaxFilter(5)` 外扩 2px 补偿线宽后 LANCZOS 降采样；1:1 绘制、运行时仅 `ColorFilter.tint` + `.alpha(0.92)`，无父层缩放）；新包 `_work/apk/fnmusictv-0.1.2-paused-badge-icon-2026-12-30.apk`（24,485,323 bytes，SHA-256 `6928f509…7507`）；真机 0:52 图标 bbox 28×28、脚本暂停 11/11；仍保留结尾边界（未修）；见 §8 / `qa-device` 44.61。
> **v33（2026-12-30，播放页 / 队列页播放模式 + 队列页底部控制栏，44.62）**：① 播放模式三选一互斥（`PlayMode { ListLoop, SingleLoop, Shuffle }`，默认 **ListLoop**、每次冷启动重置；点已亮 = 无操作；旧 `shuffle` / `repeatMode` / `toggleShuffle` / `cycleRepeat` / `RepeatMode` 已删除）：列表循环 = 原顺序 + `REPEAT_MODE_ALL`；单曲循环 = 原顺序 + `REPEAT_MODE_ONE`；随机 = 当前曲固定第 1 位 + 其余打乱 + `REPEAT_MODE_OFF`（末首播完停止）。随机用 `moveMediaItems` 原地重排（当前曲不中断、播放位置不变）；切回列表 / 单曲恢复 `originalQueue` 原顺序、当前曲回原位置；`playQueue(..., mode=)` 新队列也遵守；专辑页随机按钮统一为「当前曲在专辑内固定第 1 位、否则专辑第一首，其余打乱 + `mode=Shuffle`」。② 播放页圆钮行 **6 个**：翻译 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益（x=1300/1394/1488/1582/1676/1770、y=797..867、70px、间距 24、右缘 1840）；新图标 `player_shuffle.png` / `player_repeat_all.png` / `player_repeat_one.png`（34×34 预烘焙 alpha 蒙版，RGB 纯白、LANCZOS、`dilate=0`）。模式按钮点亮 = 31% 白圆底 + 白图标、未点亮 8%。③ **队列页也显示同一套底部控制栏**：翻译按钮渐隐 220ms（右对齐，其余 5 圆钮位置不动 1394/1488/1582/1676/1770）；播放中 5s 自动收起（焦点回当前曲封面）、暂停常显；队列 tab 为当前页（31% 泡泡，焦点离开仍亮）、歌词 tab 灰且不可聚焦、进度条不可聚焦。④ 队列页焦点：进入时焦点在队列按钮；队列按钮 ↑ → 随机（再 ↑ 撞墙）；圆钮 ←/→ 在 5 个间；圆钮 ↓ → 队列按钮；队列按钮 ↑ → 刚才离开的圆钮（首次随机，`lastCircle`）；封面层 ↓ 唤出控制栏并落随机；队列 tab OK 退出、播放页队列 tab OK 打开。⑤ 队列页返回分层：控制栏可见 → 收起并回当前曲封面；控制栏隐藏 → **直接回播放页**（取消两段式）；封面层 ←/→ 只移焦点不切歌、OK 别的歌切歌并退出 / 当前曲关列表；队列页暂停按返回仍收起控制栏（暂停只保证不自动收起），播放页暂停按返回仍直接退出。⑥ 播放模式切换用 `LaunchedEffect(state.queue.map { it.guid })` 仅在顺序变化时重定位队列页；`PlayerQueueFlow` 封面行 ↑=Cancel；`testTag("playerCoverRow")`。见 §8.1 / §8.2 / §8.3 / `qa-device` 44.62。
> **v34（2026-12-30，播放页 / 队列页收藏右上角提示，44.63）**：① 只作用于播放页 / 队列页底部控制栏的**收藏圆钮**；底部圆钮本身（焦点白底、实心 / 空心星切换、焦点链）不动，其他收藏入口（专辑整张收藏、「喜爱歌曲」移除等）仍走原底部 toast。② 点击后**立即**在右上角弹双行提示卡（乐观更新）；收藏成功 = 实心星 + 「已收藏」/「将为你推荐更多类似的内容。」；取消成功 = 划线星 + 「已取消收藏」/「此内容已从你的个人收藏中移除。」；接口失败回滚星标 = 划线星 + 「收藏失败」/「请稍后重试。」（取消失败也用「收藏失败」）；失败后把已显示的成功提示原位替换为失败提示。③ 原位淡入淡出：**1700ms = 淡入 200 + 停留 1200 + 淡出 300**（44.63 初版；2026-12-30 晚 v34 补充改为 **2000ms = 200 + 1500 + 300**，`0c25267`），集中在 `FavoriteToastTiming`（改时间只改这里）；显示期间再次触发：旧提示 **120ms 加速淡出**，完全消失后再淡入新提示。④ 显示期间**切歌 / 打开队列 / 队列返回播放页**：立即开始 300ms 淡出；**离开 / 关闭播放页**时随 `PlayerScreen` 卸载消失（不会在上一页继续画）。⑤ 几何（1920×1080，1dp=1px，参考图实测 + 真机校准）：卡**右缘 1840**、顶 **58**、高 **110**、圆角 **28**；宽随文案自适应（20 + 72 + 20 + 副标题 23×字数 + 39；已收藏 **450** / 已取消收藏 **496** / 收藏失败 **289**）；标题 **25sp Bold**、副标题 **23sp Normal**、行高 **30**；卡底纯黑 **α0.37**、标题 α1、副标题 α0.50、图标 α0.90；图标 **72×72 预烘焙 alpha 蒙版**（`player_favorite_toast_add.png` / `player_favorite_toast_remove.png`，源素材 `播放页右上角收藏.png` / `播放页右上角取消收藏.png`，整体下移 2px 垂直居中）；自绘柔和投影（`BlurMaskFilter` blur 30 / alpha 0.20 / 下移 5 / 两侧内缩 8，并挖掉卡外形避免压暗卡内）；标题 / 副标题带真机 MiSans 微调 offset（标题左 2 / 下 1，副标题上 2）。⑥ 实现：新增 `ui/player/FavoriteToast.kt`（`FavoriteToastKind` / `FavoriteToast` / `FavoriteToastTiming` / `FavoriteToastMetrics` / `PlayerFavoriteToastHost`）、两枚新图标；改 `AppViewModel.kt`（`favoriteToast` / `dismissFavoriteToast` / `toggleFavorite` 失败分支）、`AppRoot.kt`、`PlayerScreen.kt`（`PlayerUiState.favoriteToast` / `PlayerCallbacks.onDismissFavoriteToast` / `favoriteToastAutoHide` 预览参数 / 切歌 / 进出队列 / 离开时清请求）、`PreviewActivity.kt`（4 个新预览 `playerfavoritetoast` / `playerfavoriteremoved` / `playerfavoritefailed` / `playerqueuetoast`）、`HomeScreenshotTest.kt`（+4）。⑦ 真机（小米电视 1920×1080，2026-12-30）：`45-added-toast-final.png` / `33-removed-toast-final.png` / `50-player-fail-toast.png` / `38-queue-toast.png`；0.5s 可见、2.2s 后消失（`34` / `46` / `51`）；打开队列 `47-open-queue-dismiss.png`、从队列返回 `43-return-player.png` 时提示消失；`measure_favorite_toast.py` added / removed / failed 均 17/17；证据 `_work/player-favorite-toast-2026-12-30/verify/`。边界：1.7s 精确时序仅由常量 + 单测锁定（真机用 0.5s / 2.2s 静帧），阴影尾部比参考略浅，MiSans 1px 级字形差异（图标墨迹 71×67 vs 参考 70×68），离开播放页随页面卸载，队列页暂停第一次返回只收起控制栏（提示按计时继续），失败提示无参考图（宽 289），离线 4 个新增预览需逐个单跑（批量可能因 Robolectric 时钟竞争截不到提示，既有问题）。见 §8.1 / §8.2 / §12 / §13 / `qa-device` 44.63。
> **v34 补充（2026-12-30 晚，收藏提示时长 1.7s → 2s，`0c25267`）**：用户要求把 44.63 收藏提示总时长从 1.7 秒调到 **2 秒**：`FavoriteToastTiming.TOTAL_MS` **2000** = 淡入 200 + 停留 **1500** + 淡出 300（`HOLD_MS` 1200→1500；替换旧提示的 120ms 快速退场不变）；文案、几何、图标、阴影、焦点、底部收藏圆钮与切歌 / 进出队列 / 离开播放页收起逻辑均不变；v34 初版的 1700ms = 200 + 1200 + 300 保留为初版记录。测试包 `_work/apk/fnmusictv-0.1.2-favorite-toast-2s-2026-12-30.apk`（24,510,179 bytes，SHA-256 `91dae9b7…adab`）；全量单测 241 例 = 239 通过 + 2 跳过（45 类）。2 秒版录屏 `player-favorite-toast-demo-playing-2s-2026-12-30-30fps.mp4`（15.90s / 30fps；原始 15.91s / 445 帧），时长对照见 `measure-duration-results.txt`（同口径旧约 1.40s / 新约 1.70s，+约 0.3s）；**用户将自测**，未写用户已验证通过。见 §8.1 / §8.2 / §12 / §13 / `qa-device` 44.63 补充。**后续 `bb7a66d`（2026-12-30 晚）已将收藏提示总时长从 2 秒再调到 3 秒**（`TOTAL_MS` 3000 = 淡入 200 + 停留 2500 + 淡出 300，`HOLD_MS` 2500；`FavoriteToastTimingTest` 断言 3000 / 2500）；最新测试包已包含该改动，2 秒记录保留为历史；3 秒版仅代码 + 包，**未做 agent 真机验证**（3 秒时长未单独验证）。
> **v35（2026-12-30 晚，队列页默认焦点回到当前曲封面卡片，44.64）**：① 用户新口径：进入队列页后默认焦点落在**当前播放歌曲的封面卡片**（`PlayerCoverFlow` 封面行 `coverRowFocus` / `testTag("playerCoverRow")`），不再落队列按钮；进入时底部控制栏仍显示（`controlsVisible=true`）。② 封面卡片 ←/→ 仍只移动焦点到相邻卡片、不切歌；OK 仍确认（别的歌切歌并退出回播放页 / 当前曲只关列表回播放页）。③ 封面卡片 ↓：**控制栏可见 → 焦点到随机播放圆钮**（`shuffleFocus`，第一行第一个可见圆钮；翻译在队列页仍渐隐隐藏）；控制栏隐藏 → 唤出控制栏并落随机播放（不变）。④ 队列按钮仍可经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮；歌词 tab / 进度条仍不可聚焦；返回分层 / 5s 自动收起 / 暂停常显 / 翻译渐隐均不变。⑤ **暂停唤醒**（队列页控制栏因暂停出现）焦点回封面卡片（旧为队列按钮），属新口径直接结果。⑥ 健壮性：预览 / 直接以队列页打开的初始焦点重试改用 `.getOrDefault(false)`（原 `.isSuccess` 恒真、提前 break）；进入队列页封面焦点短重试（6×40ms）；`PlayerCoverFlow` 用 `rememberUpdatedState(requestFocusOnBrowse)` 防止滚动完成把焦点从控制栏抢回封面行；5s 自动收起用最新 `queueIndex/queueSize`；`downFocus` 仅在 `coverFlowVisible` 时指向 `shuffleFocus`；空队列不重试封面行。⑦ 提交 `001b5d2`（3 文件 +63/−18；`PlayerScreen.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`），**取代 v33 的「进入队列页焦点在队列按钮」与「暂停唤醒落队列按钮」口径**（v33 历史文字保留）；`PlayerModesUiTest` 9→**10**，全量单测 **242 例 = 240 通过 + 2 跳过**（45 类）；测试包 `_work/apk/fnmusictv-0.1.2-queue-cover-focus-2026-12-30.apk`（24,510,179 bytes，SHA-256 `8a1f13b1…35b9`，含 `001b5d2` + `bb7a66d` 3 秒 + 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、启动停在首页）；**新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent 截图 / 测量）；3 秒时长未单独验证**。见 §8.1 / §8.2 / §8.3 / §12 / §13 / `qa-device` 44.64。
> **v36（2026-12-30 晚，队列页封面卡片 ←/→ 直接收起底部控制栏，44.65）**：① 用户验收通过 44.64 后追加口径：队列页**封面卡片**上按 **←/→** 浏览 / 切歌时，**直接隐藏底部控制栏**；焦点仍在封面卡片、**浏览位置保留**（不回当前曲）；OK 确认切歌不变；控制栏隐藏时 ←/→ 行为不变；**圆钮行内 ←/→ 不受影响**。② 实现（提交 `dc710c1`，2 文件 +11/−1）：`PlayerCoverFlow(onMove)` 移动 `browseIndex` 后若 `controlsVisible` 则 `controlsVisible=false; revealToShuffle=false`；**不调用 `hideQueueControls()`**（后者会 `snapScroll=true; browseIndex=queueIndex` 归位到当前曲），`snapScroll=false` 保持浏览位置；焦点路由 `coverFlowVisible && !controlsVisible → coverRowFocus` 留焦点。③ **暂停态**：暂停时控制栏不自动收起（常显），但 **←/→ / 返回仍可手动收起**；←/→ 收起后 `isPlaying=false` 不再触发常显 effect，控制栏**不会自动再出现**，需 ↓ 唤回（或返回直接退出队列页）。④ **边界**：队列首 / 末卡片按越界 ←/→ 仍会收起控制栏（浏览位置不变）。⑤ 未加 `coverFlowVisible` 防护（依赖封面行仅在队列页可见 / 可聚焦）；退出动画窗口 / 增益胶囊指针展开等极端路径未真机验证。⑥ `PlayerModesUiTest` 仍 10 例（`enterQueuePageFocusesCurrentCoverWithControlsVisible` 扩展：→ 不切歌、`advance(600)` 后控制栏收起、`playerCoverRow` 仍获焦）；全量 **242 = 240 + 2 跳过**（45 类）；测试包 `_work/apk/fnmusictv-0.1.2-queue-arrow-hide-2026-12-30.apk`（24,510,179 bytes，SHA-256 `789f19f5…c3e`；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页）；**新行为未经 agent 真机按键验证；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中，44.66 已获用户口述确认无问题）**。见 §8.1 / §8.2 / §8.3 / §12 / §13 / `qa-device` 44.65。
> **v37（2026-12-30 晚，队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏，44.66；含 44.66 补充 `ac224fe`：OK 切歌缓冲瞬时暂停不再拉出控制栏）**：① 用户追加并逐条确认：**圆钮 ↑**——队列页底部控制栏圆钮行全部 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）按 ↑ → 焦点回到**上次浏览的那张封面卡片**（`browseIndex` 对应卡；例：a 播放中、浏览到 c → ↓ 随机 → ↑ 回 c），控制栏保持显示；增益展开时 ↑ 仍调档位（`GainCapsuleButton` 的 `onPreviewKeyEvent` 先吞方向键，优先调级）。**返回键**——焦点在封面卡片（控制栏可见或隐藏）→ **直接退出队列页回播放页**（封面沿原路飞回、控制栏同步淡出；落到播放页时控制栏隐藏、焦点播放页根节点 `player-root`）；焦点在控制栏（圆钮 / 队列按钮）→ **先收起控制栏、焦点回上次浏览的卡片**（`browseIndex` 保留，不重置到当前曲），仍在队列页，再按返回才退出（隐藏控制栏 + 根节点）。**5s 自动收起**——播放中保留最后浏览位置（不重置到当前曲），焦点回该卡。**封面卡片 OK**——确认逻辑不变（别的歌切歌 / 当前曲只关列表），退出后播放页控制栏隐藏、焦点根节点。**44.66 补充**（用户实测反馈「列表按完 OK 切歌后，封面飞到目标位置后控制栏没有立刻隐藏」）：OK 切歌会 `seekTo` 新曲并重新缓冲，ExoPlayer 先报 `isPlaying=false` 后恢复 `true`，旧实现会在这段瞬时暂停触发「暂停常显」，把刚随封面落位隐藏的播放页控制栏重新拉出；现 `confirmSelection` 起 **2 秒抑制窗口**（`QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L`、`suppressPauseReveal`）内忽略该瞬时暂停（`isPlaying` 回 `true` 立即清抑制，2s 定时兜底），窗口后真正暂停仍常显。**队列按钮 OK**——保持 44.62：播放页控制栏显示、焦点队列按钮。② 实现（提交 `fa17a0e`，4 文件 +147/−59：`PlayerScreen.kt` / `PlayerChrome.kt` / `PlayerQueueFlow.kt` / `PlayerModesUiTest.kt`）：`PlayerCoverFlow` 新增 `onFocusChanged` → `coverRowFocused`；`PlayerControlBar` 新增 `queueCoverFocus`，5 颗圆钮 `upFocus = if (queuePage) queueCoverFocus else Cancel`；`exitQueueToPlayer()`（`returnFocusToQueue=false; revealToShuffle=false; coverFlowVisible=false; controlsVisible=false`）、`confirmSelection` 同口径；`closeQueueFlow` 仅保留给队列按钮 OK；`hideQueueControls()` 不再重置 `browseIndex`/`snapScroll`；`handleDismissChrome` 队列分支 `if (controlsVisible && !coverRowFocused) hideQueueControls() else exitQueueToPlayer()`；自动收起不再重置 `browseIndex`；`onMove` 收起条件收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`；`onBack = ::exitQueueToPlayer`。**44.66 补充（`ac224fe`，2 文件 +64/−2：`PlayerScreen.kt` +25/−1 / `PlayerModesUiTest.kt` +39/−1）**：`PlayerScreen.kt` 新增 `QUEUE_EXIT_PAUSE_SUPPRESS_MS = 2000L` 与 `suppressPauseReveal`；`confirmSelection` 置 `suppressPauseReveal=true`；`LaunchedEffect(state.isPlaying)` 改为 `isPlaying → suppressPauseReveal=false`、`!isPlaying && !suppressPauseReveal → 常显`；新增 `LaunchedEffect(suppressPauseReveal)` 2s 定时兜底；`PlayerModesUiTest.kt` 新增 `afterSelect` 钩子与 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`。③ 队列按钮 ↑ 仍回上次圆钮（`lastCircle`），不改为封面卡片；圆钮行 ↓ 仍到队列按钮。④ **暂停边界**：暂停态退出队列页回到播放页时控制栏同样隐藏（按用户确认的「退出隐藏」口径；`LaunchedEffect(state.isPlaying)` 只在 `isPlaying` 变化时触发，不会在退出瞬间重新拉起控制栏）；`←/→` 收起后的边界同 44.65。**44.66 补充边界**：若真正暂停恰发生在这 2 秒窗口内且随后一直 `false`，控制栏不会自动补显示（需按键唤出）；窗口结束后真正暂停仍常显。⑤ **未改**：进入 / 暂停唤醒 → 当前曲封面卡片 + 控制栏显示（44.64）；封面卡片 ↓ 控制栏可见 → 随机播放圆钮、隐藏 → 唤出并落随机；封面卡片 ←/→ 收起控制栏且保留浏览位置（44.65）；翻译渐隐、歌词 / 进度条不可聚焦、队列 tab 当前页、暂停常显（**44.66 补充：OK 切歌后 2s 抑制窗口内除外**）、播放模式与重排；模式切换重排队列时仍按 44.62 回到当前曲。⑥ `PlayerModesUiTest` 10→**13**（拆 `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome` / `queuePageHiddenControlsBackExitsWithHiddenChrome` / `queuePageAutoHideKeepsLastBrowsedCard`；OK 退出断言改为控制栏隐藏 + `player-root` 获焦）；**44.66 补充** `PlayerModesUiTest` 13→**14**（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`；`setPlayer` 增 `afterSelect` 钩子供模拟 `isPlaying` 瞬时 false）；全量 **246 = 244 + 2 跳过**（45 类）；最新测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（24,510,179 bytes，SHA-256 `5360cfe7371bab2c30c93e0b196d7d0ad21e57048d1a311aa11ac891b1c50f55`；含 `ac224fe`（44.66 补充）+ `fa17a0e`（44.66）+ 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页，`_work/queue-nav-fix-2026-12-30/verify/10-installed-home.png`）；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-2026-12-30.apk`（`05d637a6…f9323`，44.66 `fa17a0e`）已被取代；**44.66 功能用户已实测并反馈「OK 切歌后控制栏没立刻隐藏」（已由 `ac224fe` 修复）；44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 用户口述验收通过**；agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键；Robolectric 下 clickable-only 圆钮 / 队列按钮不能持焦，圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证。见 §8.1 / §8.2 / §8.3 / §12 / §13 / `qa-device` 44.66。
> **v38（2026-12-30 晚，进入播放页默认隐藏底部控制栏，44.67）**：① 用户追加并逐条确认：从**别的页面进入播放页**（首页「为你精选」、喜爱歌曲、专辑页「播放」、顶栏「正在播放」等所有进入方式）**默认不显示底部控制栏**；即使**进入时已暂停**也默认隐藏（按任意键再唤出）；**第一下按键沿用旧隐身态规则**——任意键只唤出控制栏并**消费该键**（不切歌 / 不暂停 / 不快进快退）；只影响「进入播放页」那一下，**队列页返回（队列按钮 OK：播放页控制栏显示 + 焦点队列按钮）等页内行为不受影响**；**44.53 暂停常显保留**——进入播放页之后**播放过**再真正暂停（`isPlaying` true→false）仍展开控制栏，**进入瞬间的暂停不再自动展开**。② 实现（提交 `31f0ab2` `feat: 从别页进入播放页默认隐藏底部控制栏`，3 文件 +92/−10：`AppRoot.kt` +2 / `PlayerScreen.kt` +14/−5 / `PlayerPauseChromeTest.kt` +76/−5；父提交 `1f17145`）：`ui/AppRoot.kt` 播放页调用点新增 `chromeInitiallyVisible = false`；`PlayerScreen` 的 `chromeInitiallyVisible` **默认仍为 true**（仅预览 / 截图 / 测试直接使用本组件时保留控制栏可见的旧画面）；`PlayerScreen.kt` 新增 `pauseRevealArmed`（`remember { mutableStateOf(state.isPlaying) }`，初值取进入时 `isPlaying`）：`LaunchedEffect(state.isPlaying)` 中 `isPlaying` 时清 `suppressPauseReveal` 并置 `pauseRevealArmed = true`；`!isPlaying` 分支仅在 `!suppressPauseReveal && pauseRevealArmed` 时才展开控制栏（保留 44.66 补充的 `suppressPauseReveal` 2s 抑制窗口）；`pauseRevealArmed` 置 true 后播放过再暂停仍常显。③ 测试：`PlayerPauseChromeTest` 4→**6**（`pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible`：进入时暂停 → 500ms / 6s 仍隐藏 → 第一下 OK 只唤出且不播放 → 第二下 OK 才播放 → 播放过再暂停常显 >10s；`pausedEntryStaysHiddenUntilFirstDirectionDown`：进入时暂停 → 第一下 ↓ 只唤出并消费；`playingEntryStartsWithChromeHiddenUntilFirstKey`：进入时播放 → 默认隐藏、6s 仍隐藏 → 第一下 ↓ 只唤出不暂停 → 唤出后恢复 5s 自动收起；原 `pausedChromeShowsImmediatelyAndStaysVisible` 改写为第一例，`resumeRestoresFiveSecondAutoHide` 等保留）；全量 **248 = 246 通过 + 2 跳过**（45 类）；`PlayerModesUiTest` 14/14。④ 最新测试包 `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（24,510,179 bytes，SHA-256 `82b0853067c9c5860d0af6d93332d2e0978dd9e676f4b32c3a5db44b381ba5d4`，release / 0.1.2 / versionCode 3；含 `31f0ab2` + 既有全部已提交改动；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页；`_work/player-entry-hidden-2026-12-30/verify/10-installed-home.png`）；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（`5360cfe7…0f55`，44.66 + 44.66 补充）已被取代。⑤ **验收**：**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**（agent 只做到安装 + AOT + 冷启动停在首页，未发送任何遥控按键）；44.66 / 44.66 补充：**用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；44.65 未单独记录验收；44.64 用户口述验收通过保留；3 秒收藏提示 3 秒时长未单独验证。⑥ 已知边界：从顶栏「正在播放」进入时若播放器瞬间缓冲 / 切歌造成 `isPlaying` true→false，`pauseRevealArmed` 已为 true 仍可能拉出控制栏（弱网待观察）；进入时暂停 → 控制栏隐藏，首下按键唤出后因暂停态按暂停常显（不再 5s 收起，需返回关闭）；PreviewActivity / 离线预览画面不变。见 §8.1 / §8.2 / §12 / §13 / `qa-device` 44.67。
> **状态（截至 2026-12-30 晚，44.67 后）**：全量单测 **248 例 = 246 通过 + 2 跳过**（`NetworkSmokeTest` / `PlaybackSmokeTest`，真实 NAS 凭据未配）、0 失败 / 0 错误（**45 个测试类**）；本轮新增 `FavoriteToastUiTest` **6 例**（文案 / 图标 / 位置 1840/58/110 / 快速替换时旧文案先保留再换新 / 切歌 / 打开队列时提示消失 / 队列页显示）、`FavoriteToastTimingTest` **2 例**（时长常量）、`FavoriteToastViewModelTest` **3 例**（点击即弹 / 失败替换 / 离开播放页兜底 / 清空），`HomeScreenshotTest` 24→**28**（新增 `playerfavoritetoast` / `playerfavoriteremoved` / `playerfavoritefailed` / `playerqueuetoast` 4 个预览）；44.63 补充只改 `FavoriteToastTiming` 常量与断言，测试数量不变；`bb7a66d` 只改时长常量与断言（`FavoriteToastTimingTest` 改为断言 3000 / 2500），数量不变；**44.64 新增 `PlayerModesUiTest` 9→10**（新增 `enterQueuePageFocusesCurrentCoverWithControlsVisible`；`queuePageShowsControlBarWithTranslationHiddenAndQueueTabCurrent` 补 `playerCoverRow` 初始焦点断言）；**44.65 扩展 `PlayerModesUiTest` 的 `enterQueuePageFocusesCurrentCoverWithControlsVisible` 断言**（按 → 不切歌、`advance(600)` 后控制栏已收起（「随机播放」不存在）、`playerCoverRow` 仍获焦；数量仍 10，10/10）；**44.66 调整 `PlayerModesUiTest` 10→13**（拆 `queuePageHiddenControlsRevealedByDown`；新增 `queuePageBackOnCoverCardExitsWithHiddenChrome` / `queuePageHiddenControlsBackExitsWithHiddenChrome` / `queuePageAutoHideKeepsLastBrowsedCard`；`coverRowLeftRightMovesFocusAndOkConfirmsOtherTrack` / `coverRowOkOnCurrentTrackClosesQueueWithoutSelecting` 退出断言改为控制栏隐藏 + `player-root` 获焦，13/13）；**44.66 补充 `PlayerModesUiTest` 13→14**（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`，覆盖 OK 切歌缓冲瞬时暂停不拉出控制栏、恢复后仍隐藏、之后真正暂停仍常显，14/14）；**44.67 `PlayerPauseChromeTest` 4→**6**（进入时暂停 / 播放均默认隐藏、首键只唤出并消费、播放过再暂停常显；6/6）**；相关测试类：`FavoriteToastUiTest` 6、`FavoriteToastTimingTest` 2、`FavoriteToastViewModelTest` 3、`HomeScreenshotTest` 28、`PlayModeQueueTest` 20、`PlayerModesUiTest` 14、`PlayerPauseChromeTest` 6、`PlayerMathTest` 9、`ArtistPageLayoutTest` 5、`AlbumBackdropColorTest` 9。最新测试包 `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（0.1.2 / versionCode 3，release；**24,510,179 bytes**，SHA-256 `82b0853067c9c5860d0af6d93332d2e0978dd9e676f4b32c3a5db44b381ba5d4`），含 `31f0ab2` 从别页进入播放页默认隐藏底部控制栏（44.67：`AppRoot` 传 `chromeInitiallyVisible=false`；`PlayerScreen` 新增 `pauseRevealArmed`，进入瞬间暂停不展开、播放过再暂停仍常显；`PlayerPauseChromeTest` 6）+ `ac224fe` 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（44.66 补充）+ `fa17a0e` 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（44.66）+ `dc710c1` 队列页封面卡片 ←/→ 直接收起底部控制栏（44.65）+ `001b5d2` 队列页默认焦点回当前曲封面卡片（44.64，用户已自测通过，口述）+ `bb7a66d` 收藏提示时长 2 秒→3 秒（`TOTAL_MS` 3000 / `HOLD_MS` 2500，仅代码 + 包，未做 agent 真机验证）+ 44.63 补充 2 秒 `0c25267` + 收藏右上角提示 `1647e7b`（44.63）与既有全部已提交改动；上一测试包 `_work/apk/fnmusictv-0.1.2-queue-nav-fix-2026-12-30.apk`（`5360cfe7…0f55`，24,510,179 bytes，44.66 + 44.66 补充）已被本包取代；更早的 queue-nav `05d637a6…f9323`（44.66 首包）、queue-arrow-hide `789f19f5…c3e`（44.65）、queue-cover-focus `8a1f13b1…35b9`（44.64）、2s 包 `91dae9b7…adab`、3s 包 `31a3feaf…96bf8`、favorite-toast `416388ee…e3f9` 与 player-play-modes `939daf19…acab` 同样被取代；已装电视且 AOT `arm: [status=speed]`，设备内 `base.apk` SHA 一致；冷启动停在首页（`_work/player-entry-hidden-2026-12-30/verify/10-installed-home.png`）；**agent 只做到安装 + AOT + 冷启动停在首页；未发送任何遥控按键、未做行为验证；音量 / 代理 / 关屏等收尾未由 agent 确认；44.67 用户已确认无问题（2026-12-30 晚，口述验收通过）；44.66 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）；44.65 未单独记录验收；44.64 新焦点行为用户已自测通过（2026-12-30 晚，用户口述验收通过）；3 秒时长未单独验证**。提交状态：44.52～44.54 已提交（`a3f87f3` / `b0fb185`+`b6bbbe5` / `68a7d4f`..`cdf2854`），44.56 背景过渡 `2e9821d`，44.57 歌手页 1→9 `de5169b` + 显示名 `bb4ded2`，44.58 代表专辑缩放 `426f43d`，44.59 返回路径 `f4c75a1`，44.60 进入专辑行保持代表行横向位置 `9ee4158`，44.61 播放页暂停态整改 `3e1de65` + 暂停图标预烘焙 `180e718`，44.62 播放页 / 队列页播放模式整改 `ffcb595`，44.63 收藏右上角提示 `1647e7b`，44.63 补充收藏提示时长 2 秒 `0c25267`，`001b5d2` 队列页默认焦点回当前曲封面（44.64），`bb7a66d` 收藏提示时长 2 秒→3 秒，`dc710c1` 队列页封面卡片 ←/→ 收起底部控制栏（44.65），`fa17a0e` 队列页圆钮 ↑ 回上次浏览卡片 / 卡片返回直退 / 退出隐藏控制栏（44.66），`ac224fe` 队列页 OK 切歌缓冲瞬时暂停不再拉出控制栏（44.66 补充），`31f0ab2` 从别页进入播放页默认隐藏底部控制栏（44.67）；全部本地 main，**未 push、未发版**；正式发布包仍 0.1.2 / ui80；文档本轮同步（44.67 / 7 源 + 7 dist）。见 §6 / §7 / §8 / §12 / §13 / `qa-device` 44.52～44.67。

## 1. 色彩

| 用途 | 值 | 来源 |
| --- | --- | --- |
| 页面背景 | `#282829` | ✅ |
| 启动底色 | `#161213` | ✅ |
| 播放页底色（无封面 / 取色失败兜底） | `#101214`；播放页实际背景为封面取色的**纯色** `#706255`（1989 封面；Xbox 实测 `#706156`），取色失败回退 `#4C443F` | ✅（2026-12-20 Xbox） |
| 播放页主文字 / 次文字 | `#F4F2EC` / `#A9ADB4` | ✅（2026-12-20 Xbox） |
| 播放页已唱 / 未唱·下一行·译文 | `#F4F2EC`（白）/ 白 28%（在 `#706255` 上 ≈ `(151,136,125)` = 底色 + 39） | ✅（2026-12-20 Xbox） |
| 播放页歌手行 | 底色每通道 + 113（`artistOn(backdrop)`；`#706156` 上 ≈ `#E1D2C7`） | ✅（2026-12-20 Xbox） |
| 播放页圆钮（默认 / 选中 / 聚焦） | 底 白 8% / 选中白 16%（播放模式三选一、翻译开启、歌词开启为白 31%，见 §8.1）/ 聚焦 `#F5F2EC`；图标 `#F4F2EC` 92% / 聚焦 `#1D1A18` | ✅（2026-12-23 新版 AM；2026-12-24 ui62 翻译/歌词开关；2026-12-30 44.62 播放模式） |
| 播放页圆钮强调色（增益面板数值 / 档位） | `#FF7657` | —（仅增益弹层保留） |
| 播放页面板 / 封面占位底 | `#171A1E` | ✅（2026-12-20 Xbox） |
| 播放页控制条渐变 | `0 → #2B090D0C@38% → #A3090D0C` | ✅（2026-12-20 Xbox） |
| 播放页增益面板底 | `#F21B1715`（白 10% 描边） | —（2026-12-23 随新控件调整） |
| 专辑页 / 过渡页背景（色相簇取色，保留色相压暗；2026-12-28 v26） | 32×32 采样 → 按 **15° 色相 × 3 明度档**聚合；透明像素（alpha < 200）不参与，去白 / 黑 / 灰；彩色候选按 `面积 × 平均饱和度^1.5 × 平均明度^0.25 × 色相偏好` 打分选簇；选中色混暖褐 `#6B5646` **10%**（低饱和黄 5%），保留色相压暗（S 夹 0.16–0.40、V 夹 0.27–0.35 后各 ×1.20；黄色分支 S 上限 0.55、V 再 ×1.12）；灰阶 / 强彩像素不足 4% 用中性兜底 **`#5C5853`**（全透明 / 取不到时调用方回退同一兜底）。过渡页与详情页共用 `ArtworkTone.albumBackdropColor`（色相簇选色 → `backdropColor` 保留色相压暗）+ `albumBackdropBrush`（顶部原色 → 底部暗 10%），同用 1000px 取图 / 740 解码。**真机视觉复验未找到记录**，仅 `AlbumBackdropColorTest` 9 例离线验证。**v24 / v25 的「主色 / 亮部平均 → 混 55% 暖褐、S 0.16–0.30 / V 0.28–0.36、兜底 `#574A3E`」已作废** | —（2026-12-28 色相簇取色；单测 9 例） |
| 专辑页聚焦胶囊 / 文字 | 胶囊 `#E0E0E0`、黑字 `#161616`（时长聚焦 `#5B5B5B`）；未聚焦标题 `#EDEDED`、序号 / 时长 `#8E8E90` | ✅（2026-12-20 Xbox） |
| 导航栏底 | **镂空大胶囊**：内填页面底色 `#282829`（参考图 JPEG 量到 `#28282A`，差 1 级）、外圈 2px 描边 `#343436`（**大胶囊自身不带投影**）；投影只在**左右横移的白色焦点滑块**上（2026-11-24 改） | ✅ |
| 导航胶囊（聚焦） | 底 `#E6E6E6`，字 `#161616` | ✅ |
| 导航胶囊（选中未聚焦） | **无底色、无单独高亮**：文字 / 图标与常态同为默认灰 `#9A9A9C` / 素材原灰（2026-12-21 ui48 起；白色气泡是唯一强提示） | —（2026-12-21 ui48） |
| 导航普通文字 | `#9A9A9C` | ✅ |
| 分区标题（常态 / 当前分区） | `#A3A3A5` / `#F2F2F2` | ✅ |
| 主文字 | `#F2F2F2` | ✅ |
| 次文字 | `#A6A6A8` | ✅ |
| 大卡（Editorial）底 / 聚焦 | `#3A3A3C` / `#454547` | ✅ |
| 方卡标题（常态 / 聚焦） | `#8F8F90` / `#EEEEEE` | ✅ |
| 方卡副标题（常态 / 聚焦） | `#6D6D6D` / `#909091` | ✅ |
| 列表行底色 / 聚焦条 | `#3B3B3D` / `#3E3E3E` | ✅ |
| 浅色面板（代表专辑 / 歌曲卡聚焦；旧「最新发行」已移除） | 代表专辑 `#E4E4E6`（聚焦 `#F2F2F2`）；歌曲卡聚焦 `#F5F5F5`（普通槽白 20%） | —（2026-12-28 歌手页改版；取实现值） |
| 浅色面板文字 | 代表专辑主 `#1A1A1A`，次 `#6B6B6D`；歌曲卡聚焦主 `#111111`、副行 `#5A5A5C` | —（2026-12-28 歌手页改版；取实现值） |
| 强调红 | `#E23B3B` | ✅ |

## 2. 排版

> **全 App 字体（2026-12-20 晚最终）**：**所有文本 = 内嵌 SF Pro 可变字体**（`res/font/sf_pro.ttf`，`SfProFontFamily`，`wght` 轴按页面取 **播放页 700 / 其他页 500**，`LocalLatinFontWeight` 控制，播放页根部覆盖 700）；**不再内嵌 PingFang**（`AppFontFamily` / 11MB 字体已移除；根级 `LocalTextStyle`、显式 `TextStyle`、搜索框 / 弹窗 `EditText` 全部设 SF Pro）。**SF Pro 无 CJK 字形：中文 / 日文 / 韩文由 Android 系统 fallback 字体渲染**。纯拉丁歌词 direct SF Pro Bold 不叠描边；中文歌词仍用 1.6px 同色描边模拟 Bold；不再做 1.06× 水平拉伸；`App.onCreate` 后台预解析 SF Pro 21.5MB。
>
> **取消英文 1.06× 水平拉伸（2026-12-20 晚）**：此前为补偿 PingFang 拉丁字形比 SF Pro 窄 6% 而做的拉伸已移除；改用真实 SF Pro 后按原宽度绘制。

| 场景 | 字号 | 字重 | 行高 |
| --- | --- | --- | --- |
| 导航项 | 25 | 普通 500 / 仅白色气泡所在项 650 + 中文 0.4px 同色补粗描边（ui47 字重、ui48 颜色 / 图标也仅跟气泡；气泡移走恢复默认暗灰 500；字重与描边随滑块 240ms 过渡；系统 CJK fallback 不区分 600/700，故补描边） | 25 |
| 资料库左栏项 | 25 | SF Pro（中文系统 fallback；选中项提亮） | — |
| 分区标题 / 页面小标题 | 31 | Medium | 31 |
| 页面大标题（新发现 / 艺人） | 30 | Bold | 36 |
| 歌手页分区标题（歌曲排行 / 代表专辑 / 专辑） | 32 | Bold | — |
| 资料库·歌曲页标题 | 29 | Bold | 36 |
| 大卡标签 | 21 | Medium | — |
| 大卡标题 | 24 | Bold | — |
| 大卡副标题 | 24 | Normal | 30 |
| 方卡标题 | 25 | Medium（聚焦 Medium） | 30 |
| 方卡副标题 | 24 | Normal | 29 |
| 专辑页标题 | **60** | Bold | 70（单行） |
| 专辑页歌手 | **36** | Normal | 44（TextLink；无 guid 兜底 44） |
| 专辑页流派·年份 | **30**（占位「专辑 · 年份」） | Normal | 38 |
| 专辑页简介（最多 2 行 + 更多） | **33** | Normal | 47.5 |
| 曲目行标题（专辑页） | **34** | Normal（聚焦 Medium） | 40 |
| 曲目行序号 / 时长 | **30** | Normal | — |
| 歌曲列表标题 / 歌手 / 时长（资料库） | **31** | Normal | — |
| 歌手页艺人名 | 76 | Bold | — |
| 歌手页歌曲卡标题 / 副行 | 32 / 28 | Medium / Normal | — |
| 歌手页代表专辑面板标题 / 年份 / 正文 | 40 / 32 / 28 | Medium / Normal / Normal | 正文 40 |
| 歌手页专辑卡名称 / 年份 | 30 / 28 | Normal | — |
| 播放页曲名 | **30** | Bold | 36 |
| 播放页歌手 | 30 | Normal | 34（颜色 = 底色 + 113） |
| 播放页歌词 | **74** | Bold（1.6px 同色描边加强） | **92**（`Trim.None`；行块上下内边距 42） |
| 播放页译文 | **30** | Normal | **60** |
| 播放页时间 | 26 | Normal | 32 |
| 播放页图标 | 翻译 42 / 收藏 30 / 增益 34 / 胶囊 28、32；随机播放 / 列表循环 / 单曲循环 **34**（均 1:1 预烘焙 alpha 蒙版） | — | — |
| 增益面板标题 / 档位 / 提示 | 26 / 28 / 22 | Normal | 32 / 34 / 28 |
| 封面流标签（曲名 / 歌手） | 30 / 30 | Bold / Normal | 36 / 34 |
| 设置页行标签 / 值 | 28 / 25 | Medium / Normal | — |
| 设置页分组标题 | 26 | Normal | — |

## 3. 导航栏（✅）

| 元素 | 数值 |
| --- | --- |
| 容器 | 高 74、圆角 37、**内填 `#282829`（= 页面底色）+ 2px 描边 `#343436`**、顶部 44、水平居中、内边距 15（滑块距描边 ≈ 8，与上下留 8 一致） |
| 立体感 | **只给白色滑块**：滑块是真实节点（`offset` + 宽高随焦点动画），投影 = `shadow(elevation = 6, CircleShape, clip = false, 黑)` + **12 层手绘柔光**（每层向外 2px、上扩 0.2× / 下扩 1.4×、`2.2%` 黑）——总计约满强度的 50%，观感是「浮起来一点点」。胶囊底色/描边改 `drawRoundRect` 手绘、**不再 clip 子项**，滑块投影不会被胶囊边裁掉（会在描边与胶囊下方继续虚化） |
| 项目 | 主页 / 新发现 / 资料库 / 正在播放 + 搜索 / 设置（视频、广播已移除） |
| 相邻文字块间距 | 61（每项左右各 30.5 透明内边距） |
| 胶囊（焦点滑块） | **全栏唯一的一个滑块**：宽 = 项宽 + 14.5 = **文字宽 + 74**（两字即 124、四字 174；图标项 = 画布 + 69 = 112 / 115）、高 58、圆角 29；焦点在项间切换时 **240ms `tween(FastOutSlowIn)` 同时平移 left 与 width**；焦点离开导航栏时 140ms 淡出（停在最后一项的位置，不跳回） |
| 当前页 | **不画暗色胶囊**（原 `#3B3B3D` 选中底已移除）；**2026-12-21 晚 ui48 起当前页不再单独高亮**：文字 / 图标颜色、字重、中文补粗描边全部只跟随白色气泡——气泡内黑字 `#161616` + 650 + 0.4px 描边 / 黑图标，气泡外（含当前页）一律默认暗灰 `#9A9A9C`（图标回素材原灰）/ 500；焦点进内容、气泡淡出后全栏回默认，全栏只有气泡一个强提示（用户反馈：气泡挪走后旧项不能还是白色高亮）。项宽测量按 500 / 650 取较大值 |
| 图标 · 搜索 | 位图 `res/drawable-nodpi/nav_search_off.png` / `nav_search_on.png`，**43×43 alpha 蒙版**（2026-12-24 ui60 由 120px 源图 Lanczos 重烘焙，RGB 纯白；按墨迹 **35** 反算画布 **43**，内边距 27.5） |
| 图标 · 设置 | 位图 `nav_settings_off.png` / `nav_settings_on.png`，**46×46 alpha 蒙版**（ui60 同上重烘焙；按墨迹 **40** 反算画布 **46**，内边距 27.5） |
| 图标 · 状态 | 未选中用 `*_off`、选中/聚焦用 `*_on`；**颜色仍按状态着色**：常态 `#8A8A8C`（搜索）/ `#888888`（设置，素材原色）、选中白、聚焦 `#161616`（白滑块上黑图标，与参考一致）。**图标项不再自绘背景**，背景由导航栏统一绘制的滑块提供 |
| 显隐 | 页面滚动 > 40px 淡出；导航聚焦时淡入 |

> 参考图是 6 项版本（含视频/广播），删项后导航改为居中，横向起点不再对应参考图的 472。
> 图标项内边距比文字项（29.75）窄 2.25，使滑块 ≈ 墨迹 + 77：按新几何算得搜索 112.5（参考 112）、设置 115.5（参考 117）。
> 滑块几何由 `NavBar.kt` 用 `TextMeasurer` 实测文字宽度算出（项宽 = 文字宽 + 59.5 / 图标画布 + 55），不再是固定宽度——四个文字项 124 / 149 / 149 / 174 宽各不相同。

## 4. 首页（✅）

| 元素 | 数值 |
| --- | --- |
| 首屏留白 | 201（分区标题字形顶落在 204） |
| 分区标题 → 卡片 | 12 + 行内上预留（大卡行 38 / 方卡行 26）= 视觉 50 / 39 |
| 大卡片 | 410 × 550、圆角 18、间距 40；图区顶 **288**、底 **837**（含行内上预留 38；聚焦放大 1.13 后绘制区 463×621，上下各外扩 36 仍落在行内，不再被横向滚动容器裁掉） |
| 大卡文字 | 距底 24；标签 21 → 间距 1/3 → 标题 24 → 间距 0/3 → 副标题 24；左右 20 |
| 专属推荐卡背景 | 「专属推荐」卡（大卡 1）满幅铺素材位图 `res/drawable-nodpi/home_hero_bg.png`（=`am素材/图标素材/首页专属推荐背景图.png`，941×1254 真 PNG，`ContentScale.Crop` 居中裁切）；底部渐变蒙层与文字排版不变，其余大卡仍用封面拼图/封面/渐变 |
| 喜爱歌曲卡美术 | 「由你制作 / 喜爱歌曲」卡（大卡 2，Editorial）的 **370×370 美术方块**（圆角 10、边距 20）铺 `res/drawable-nodpi/home_star_art.png`（740×740 @2x）：底 **`#D6D6D8`**、五角星 **`#DB3D3C`**、星宽 = 方块 **53.0%**（196/370）、中心 (0.50, 0.49)——与 `am素材/首页` 参考卡逐项一致（实测星 196×188 @ (87,89)，底/星色为 JPEG 中位数）；星形取自用户素材 `am素材/图标素材/首页第二卡片五角星.png`（原色 `#ECEEF0`/`#FB233C`，按参考重新着色），其余 Editorial 卡仍用封面拼图/封面/渐变 |
| 更多作品卡（大卡 3） | 「更多<歌手>的作品」（`HeroStyle.CoverPanel`）= 曲库**随机取一张专辑**：上 **410×410 方形封面**（满宽、`Crop`），下 **140 高文字背板**；背板色取自封面**亮部**（亮度 > 140 像素平均；暗封面亮部 <3% 时退回整体平均），纵向渐变 **top → ×0.88**；封面底 **16px** 渐隐入背板（方形封面 → 长方形卡片的过渡）；**文字色自适应**（见 §4.1）：标签 21 / 标题 24 Bold / 副标题 24，左 20、距底 20；点按 → 歌手页。参考实测（`am素材/首页` 卡 3）：背板 181→159、文字墨迹 229、标签/标题/副标题墨迹顶 444/470/501 |
| 三位歌手卡（大卡 4） | 「<歌手>与类似艺人」（`HeroStyle.Artists`）= 随机 3 位有头像的歌手：三个圆形头像 **⌀244 @ (30,20)**、**⌀136 @ (274,123)**、**⌀122 @ (128,268)**；背景竖直渐变（主题色 = 主歌手头像主色，粗量化直方图取「饱和×占比×明度」最高色块，**top ×0.72 → bottom ×1.55**）；**文字色自适应**（见 §4.1）：标签 21 / 标题 24 Bold（=「{歌手}参与的作品 / {歌手}与类似艺人」），左 24、距底 26；点按 → 主歌手页。参考实测（mockup + 标注图，1:1 换算）：圆 A 15dp/10dp/122dp=30/20/244、圆 B 68dp=136 且左缘 274（左缘到卡右 68dp）、圆 C 64dp/78dp=128/268/122、文字墨迹顶 468/493、渐变 `#17466D`→`#1EA5E4`（参考卡主题色实测 (16,96,144)） |

### 4.1 大卡 3 / 4 的文字色（自适应，2026-11-24）

背板来自封面取色，可能是浅粉 / 浅米 / 浅蓝这类高亮底——固定白字会糊掉。规则（`ui/components/TextContrast.kt`）：

| 步骤 | 规则 |
| --- | --- |
| 1 | 取**文字所在区域**的背景色：卡 3 = 背板渐变 75% 处（文字在下半部）、卡 4 = 渐变 85% 处（文字在底部） |
| 2 | 按 WCAG 相对亮度选墨色：**亮底 → `#222222`、暗底 → `#FFFFFF`**（取对比度更高的那个，两色天然分界） |
| 3 | 若对比度 < **4.5:1（WCAG AA）**，把背板渐变**两端一起**朝「远离墨色」的方向推（深灰字→提亮、白字→压暗），每档 12%、最多 6 档；只动明度、不动色相，两端关系不变 |
| 4 | 文字带极淡**同色**阴影（α 0.16、offset 0/1、blur 3）——不加描边，保持简约 |
| 5 | 封面取色本身**保留**（卡 4 的「{歌手}参与的作品」仍用头像主色渐变，只是文字色与必要时明度跟着走） |

实测（真机 1920×1080）：浅底例 面板 `(196,197,162)` → 深灰字 **8.98:1**（旧白字只有 1.77:1）；深底例 面板 `(2,0,0)` → 白字 **20.95:1**。
| 方卡 | 封面 322（圆角 10）→ 间距 12 → 标题 25 → 间距 9 → 副标题 24 |
| 方卡间距 | 38（相邻卡起始间距 360） |
| 行内预留（聚焦余量） | **每行在 `horizontalScroll` 容器内部**上下各留 **38**（大卡行）/ **26**（方卡行）：容纳聚焦放大 1.13 / 1.12 后超出布局槽的绘制范围，避免卡片被滚动容器裁掉、以及放大后压住上面的分区标题 |
| 行容器宽度 | 三行都先 **`fillMaxWidth()`** 再 `horizontalScroll`：内容比屏幕窄时（如「最近播放」只有 5 张 = 1842），若容器只有内容宽，最后一张放大后右侧会超出容器 19px 被裁；铺满 1920 后第 5 张右缘落在 1861，完整可见 |
| 行节奏 | 卡片底 837 → 行内下预留 38 + 间距 22 = 视觉间距 60 → 下一标题顶 897（墨迹 ≈901）→ 间距 13 + 行内上预留 26 → 方卡顶 974 |
| 分区吸附 | 聚焦某行时把该行标题滚到 y≈299，标题变 `#F2F2F2` |
| 横向滚动 | 焦点在视口内**不动**（大卡 1→2→3→4、方卡同理）；越界才按「最小位移」滚到能放下这张卡——大卡步长 450、方卡 360，等价于**一次露出一张完整卡片**（含右侧间距）；向左回移仅在卡片左缘越界时滚回（回到首卡时恢复 80 行首留白） |
| 聚焦 | 大卡 1.13×、方卡 1.12×，`spring(damping 0.72, stiffness MediumLow)` |

## 5. 资料库（✅ 最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲）

| 元素 | 数值 |
| --- | --- |
| 左栏 | x=36、宽 334、首项顶 193、行高 66、行距 10、圆角 33 |
| 左栏项 | 图标 26（新 PNG 素材 `lib_recent/playlist/artist/album/song.png`，26×26 预缩放、`ColorFilter` 着色）+ 间距 20 + 文字 25 SF Pro（中文系统 fallback）；默认 `#BBBBBB`，当前节（焦点在右侧内容）`#E0E0E0`，焦点回左栏时 `#FFFFFF`；选中/聚焦底 `#3B3B3D`、左内边距 22；**焦点在顶栏时当前节也不画胶囊、回默认灰 `#BBBBBB`**（与顶栏白色焦点气泡不叠加，见 §5.1） |
| 左栏项目 | 最近添加 / 播放列表 / 艺人 / 专辑 / 歌曲（音乐视频已移除） |
| 内容列 | x=439、右边界 1841（右留白 78） |
| 专辑 / 最近添加网格（2026-12-19 改） | 4 列、封面 320（圆角 8）、列距 41、**首排封面顶 313**（旧值 159 / 321 作废，与艺人页对齐）、**行距 = 卡片高 + 40**（卡片项下留白 40；实测 2 行卡高 430 → **行距 470**、1 行卡高 408 → **448**，第二排封面顶 783）；**聚焦余量**：网格视口 x=410..1870、y=132..1080，`contentPadding(start 29, end 28, top 75, bottom 30)` → 卡片 x=439..1842（列 x=439..758 / 800..1119 / 1161..1480 / 1522..1841），左右各留 24 给 1.15× 聚焦；表头（专辑 / 计数 / 排序钮）是网格第 0 项，随内容上滚（见「专辑页滚动 / 顶部渐隐」）；**最近添加**（2026-12-19 晚续）复用同一网格几何（表头「最近添加」+ 计数、无排序钮，见下「最近添加页滚动 / 顶部渐隐」） |
| 专辑卡文字 | 封面 → 间距 19 → 名称 25（居中，最多 2 行；非聚焦 `#EDEDED`、聚焦白）→ 间距 4 → 歌手 24 `#8E8E90`（不随聚焦变色）；专辑 / 最近添加 / 播放列表聚焦时文字不缩放、随封面下移 24px（见「专辑卡聚焦」） |
| 歌曲页标题 | 顶 207；标题 **29 Bold 行高 36**（字形实测 55×28，p2 目标 54×27）；计数 22 `#8E8E90`（y=247）；右上**两个 66px 排序圆钮**：x=1683..1748、1773..1838，y=209..274，间距 24，右缘 1838；底 `#4E4E4F`（聚焦 `#6A6A6C`），图标 `#E0E0E0`/白；左钮 = 新汉堡菜单（`sort_menu_34.png`，34dp），右钮 = 新升降序图标（`sort_arrows.png`，38dp）；菜单右对齐 `end=81`、`top=278` |
| 歌曲排序菜单 | 点按钮弹出（右对齐按钮下方，宽 360、深色 `#F21C1C1E` 圆角 18、内边距竖 10）：**按添加日期 / 按歌曲名**（分隔线）**升序 / 降序**，左侧勾选列 30 + 标签 26；聚焦行白胶囊 `#EDEDED` + 深字 `#161616`；`OK` 立即生效（菜单保持打开，勾选实时更新），`返回` 关闭并把焦点还给按钮 |
| 歌曲行 | 按 p2 @2x 复刻：**行高 96、封面 80（圆角 10，上下各留 8）**，行距 96 连续排列（封面顶 313 / 409 / 505 / …）；首行封面顶 313（行顶 305）；标题/歌手/时长 **SF Pro（中文系统 fallback）31sp**，常规行字形 x=541 / 1116 / 时长右缘 1816；常规色标题 `#E6E6E6`、歌手 `#E6E6E6`、时长 `#868687`。**焦点行**：白色胶囊 `#E0E0E0` 只盖封面右侧文字区（x=495..1863、高 82、左缘=封面右缘、右端圆角 16），整行左右外扩 24（封面左移 24 到 x=415、时长右移 24 到 1840、标题左移 21），选中文字黑、时长 `#5B5B5B`；**无封面上播放三角**；150ms `FastOutSlowIn` 过渡（焦点样式本轮不变；滚动模型见「歌曲页滚动 / 顶部渐隐」） |
| 专辑页标题 | 与歌曲 / 艺人页同一套表头：顶 207；标题 30 Bold 行高 36（字形 x=441、顶 211）；计数 22 `#8E8E90`（顶 247）；右上 **66px 排序圆钮**（新版汉堡菜单 `sort_menu_34.png`，34dp）：x=1773..1838、y=209..274；底 `#4E4E4F`（聚焦 `#6A6A6C`）、图标 `#E0E0E0`/白；菜单右对齐 `end=81`、`top=278`（右缘 1838） |
| 艺人页标题（2026-12-19） | 与专辑页同几何（滚动到顶时）：标题字形 x=441 / 顶 211（30 Bold 行高 36）、计数 22 `#8E8E90`（顶 247）；右上 **66px 排序圆钮**（`sort_menu_34.png`，34dp）：x=1773..1838、y=209..274；底 / 图标颜色与菜单对齐同专辑页（菜单 `end=81`、`top=278`）。**表头是滚动容器第 0 项（跨 4 列），不再固定**：和网格一起上滚；滚出后焦点回到表头（首排 ↑ → 排序钮）会自动滚回顶部 |
| 艺人网格（2026-12-19，按 `am素材/资料库效果素材` 实测） | 4 列、圆形头像 320、列距 41、**行距 413**（卡片高 364 + 行下留白 49）、**首排顶 313**、名字 29 居中；**聚焦：头像 1.15×**（320→368，聚焦头像顶 289、左右各外扩 24），**名字不缩放**（仍 29sp、宽约 83）并随头像底边下移 24px（`offset` 布局相读取），聚焦名字转白、非聚焦 **`#8E8E90`**，并叠 `#1FFFFFFF` 高光；`spring(damping 0.75, stiffness 700)`；放大预留：网格视口 x=410..1870、y=132..1080，`contentPadding(start 29, end 28, top 75, bottom 30)`，卡片仍落在 x=439..1842 / 首排 313 |
| 艺人页滚动 / 顶部渐隐（2026-12-19） | 滚动视口顶 **y=132**（内容到这里被裁掉，上方是顶栏 + 空白）；顶部叠 **y=132..168、36px 高的页面底色竖向渐变**（`#282829` 不透明 → 透明），内容上滚时淡出、不再出现「半圆砍头」；渐变常驻（默认态表头最低到 274，不碰渐变带）；滚动容器只显示 x≥370 的右侧内容列，不盖左栏。**焦点滚动**：`LocalBringIntoViewSpec` 换成 `LibraryFocusScrollSpec`（五节共用），焦点项滚到滚动视口垂直中线（**焦点行顶 606** = 132 + 948/2）；首排被顶夹回 scroll 0（313）；排序钮聚焦滚回 0。左右换卡不滚动。参考实测：向下一行焦点行 606（上一排 194 完整）、向下两行焦点行 606；首排 313 / 第二排 726。2026-12-19 晚起 `ArtistCatalog` 仅改用共用名与 `LibraryTopFade`，几何不变 |
| 专辑页滚动 / 顶部渐隐（2026-12-19） | 表头（专辑 / 计数 / 排序钮）改成 `LazyVerticalGrid` 第 0 项（`GridItemSpan(maxLineSpan)`，`key="album-header"`），随内容一起上滚；滚动视口顶 **y=132**（视口 x=410..1870、y=132..1080）；顶部叠 **y=132..168、36px** 页面底色竖向渐变（`LibraryTopFade`：`remember` 的 `Brush.verticalGradient(Palette.Bg → 透明)`，`drawBehind` 单矩形，不模糊、不建离屏层、常驻；只盖右侧内容列、不盖左栏）；表头内容顶 **207**、表头项下留白 38 → 首排封面顶 **313**；**焦点滚动** `LocalBringIntoViewSpec = LibraryFocusScrollSpec`（焦点行顶 **606**，滚到顶夹回 0）；排序钮只有滚到顶才可聚焦，排序菜单仍固定浮层 `top=278, end=81`（右缘 1838）；**详情返回**：网格第 0 项是表头 → 专辑卡 `gridIndex = index+1`，兜底 `scrollLibraryRowToAnchor(gridState, gridIndex, row, ALBUM_ROW0_TOP=313)`（`scrollToItem` 定位 → `withFrameNanos` 读真实 `layoutInfo` → `scrollBy` 一次性补偿，同 `PlayerQueueFlow.centerOnItemInstant`；不再用负偏移；临时 Robolectric 探针验证 row0→313、row1/2/3/9→606，未入库）；**列表尾**：最后一行行顶 ≈610（底部 `contentPadding 30` 夹住，差 4px、无裁切）。实测：向下一行滚动 177px、焦点封面 582..949、上一排封面 136..455 顶部落在渐隐带；渐隐拟合 **a=0 @ y=131.5、a=1 @ y=167.5、band=36.0px**（与艺人参考 131.4..168.7 / 36px 一致） |
| 最近添加页滚动 / 顶部渐隐（2026-12-19 晚续） | 与专辑页同一套（`AlbumCatalog` 无 `sortField` 分支已合并）：表头（最近添加 / 计数，无排序钮，`key="recent-header"`）为 `LazyVerticalGrid` 第 0 项随内容上滚；视口 x=410..1870 / y=132..1080，`contentPadding(start 29, end 28, top 75, bottom 30)`；表头内容顶 **207**、表头下留白 38 → 首排封面顶 **313**；卡片项下留白 40 → 行距 = 卡片高 + 40（1 行卡高 408 → **448**、2 行卡高 430 → **470**；实测第二排封面顶 **761**）；`LibraryFocusScrollSpec`（焦点行顶 **606**）、`LibraryTopFade`（132..168）；封面聚焦 `focusScale=1.15f, coverOnlyFocus=true`（首卡封面 289..656、x=415..782）；首行 ↑ → 顶栏「资料库」；详情返回 `gridIndex = index+1` + `scrollLibraryRowToAnchor`。实测：标题「最近添加」440..556 / 211..239、计数 439..531 / 248..268；向下一行滚 155px、焦点封面 582..949、上一排 158..477；第 2 排详情返回前后截图 sha256 一致（`96a40e0f…`） |
| 播放列表页滚动 / 顶部渐隐（2026-12-19 晚续） | `PlaylistCatalog` 重写为 `LazyVerticalGrid`：表头（播放列表 / 计数，无排序钮，`key="playlist-header"`）为第 0 项随内容上滚；视口 x=410..1870 / y=132..1080，`contentPadding(start 29, end 28, top 75, bottom 30)`、表头下留白 38、卡片项下留白 40 → 首排 **313**（`PLAYLIST_ROW0_TOP=313`）；`LibraryFocusScrollSpec`（焦点行 606）、`LibraryTopFade`；封面 1.15×（`graphicsLayer`，标题不缩放、随封面下移 24px），焦点节点 bounds 仍 320×卡片高；首行 ↑ → 顶栏、首列 ← → 左栏；详情返回 `gridIndex = index+1` + `scrollLibraryRowToAnchor(PLAYLIST_ROW0_TOP)`。实测顶态：标题「播放列表」440..557 / 211..239、计数 440..563 / 248..268、首卡封面 289..656（1.15×、x=415..782）；**当前曲库只有 1 个歌单** → 仅 1 行，多行滚动 / 渐隐 / 详情返回未真机实测（用户确认无需测试；与最近添加 / 专辑共用同一套代码，行距 = 卡高约 372 + 40 ≈ 412，未真机多行验证） |
| 播放列表 · 内置「喜爱歌曲」（2026-12-26 ui75～ui77） | `playlistsForDisplay` 永远把内置歌单放第一位（`FAVORITES_PLAYLIST_GUID="__favorites__"`），后面才是 NAS 用户歌单；计数 `libraryPlaylistsForDisplay.size` 自然包含它；封面用 `home_star_art`（圆角 10 的 320 方块内 `ContentScale.Crop`）；不可重命名 / 删除（详情页无「…」、`showPlaylistMenu` 守卫）；「添加到播放列表」选择器读 `playlistsForPicker`（过滤内置）；收藏 / 取消收藏成功时同步 `libraryFavorites` 与内置歌单计数；详情页用收藏列表作曲目、隐藏行内「移除」 |
| 专辑卡聚焦（2026-12-19 与艺人页统一） | 专辑页 `focusScale=1.15f, coverOnlyFocus=true`：**封面 1.15×**（320→368，上下左右各外扩 24；首卡封面 289..656、焦点行 582..949），**标题 / 歌手不缩放**、随封面下移 `(scale-1)*160 = 24px`；焦点节点 bounds 仍 320×卡片高（放大只画在内层，避免 bringIntoView 按放大包围盒滚动）；`spring(damping 0.75, stiffness 700)`；**最近添加 / 播放列表**（2026-12-19 晚续）同样 `1.15f / true`（首卡封面 289..656）；`GridAlbumCard` 默认参数 `1.06f / false` 仅保留给未显式传参的调用方 |
| 歌曲页滚动 / 顶部渐隐（2026-12-19） | 表头（歌曲 / 计数 / 两个排序钮）改成 `LazyColumn` 第 0 项（`key="song-header"`），随内容一起上滚；列表视口 `padding(start 40, end 50, top 132)`（y=132..1080）、`contentPadding(start 29, end 28, top 75, bottom 30)` → 表头内容顶 **207**、行内容 x=439..1842；表头行下留白 31 → **首行行顶 305（封面顶 313）**；行高 96 连续排列；**焦点滚动** `LibraryFocusScrollSpec`（焦点行顶 **606**）；顶部 `y=132..168` 36px 渐隐（`LibraryTopFade`）；排序菜单仍固定 `top=278, end=81`；深滚 → / OK 走 `enterTick`（先 `scrollToItem(0)` 再聚焦首行）。实测：↓×4 滚 83px（焦点第 5 行封面 614..693）、↓×5 滚 179px（首行封面 134..213 落在渐隐带：y=152 alpha≈0.13 → y=168 alpha=1.00，表头完全滚出）；再 12 次 ↓ 焦点行仍 606（封面 614..693、上一排 518..597）；**前 3 次 ↓ 不滚动**（行高 96，row0..3 都在 606 之上——606 锚点的自然结果）；从播放页返回仍回到列表顶部（旧行为，未改） |

### 5.1 焦点与返回（2026-11-24 定稿）

| 交互 | 规则 |
| --- | --- |
| 顶栏 ↓ | 进左栏首项「最近添加」（`LocalPageFocus`）；进入资料库时内容不抢焦点 |
| 顶栏 ↓（新发现） | 进第一张专辑卡：`AlbumGrid(firstFocus = LocalPageFocus.current)` **必须**把页面级首个焦点目标挂到第 0 张卡，否则 ↓ 没有落点（2026-11-24 修）；进页面时焦点仍留在「新发现」，滑块不消失 |
| 新发现网格 | 5 列、列距 38、行距 46、内边距 80/40；**聚焦余量**：`AlbumGrid` 用 `contentPadding(top = topPadding + 24)` 让卡片比网格边界低 24px（聚焦放大只改绘制、约 13px/边），放大那一圈落在网格内部，第一排不再被裁；网格整体位置不动（2026-11-24 修，首版用 offset 上移仍有 1~2px 被上层容器裁掉，改为「卡片下移」） |
| 左栏 ↑ / ↓ | **显式链**：首项 ↑ → 顶栏「资料库」，其余项 ↑/↓ = 栏内上一项 / 下一项（不靠几何搜索，保证「歌曲 ↑ 一定到专辑」） |
| 左栏 OK（确定） | **确认进这一节**：焦点送进右侧内容首项（`firstCardFocus`，延 40ms 等这一节内容挂上 requester）；触屏点左栏同样生效。**全部 5 节（深滚回顶，2026-12-19）**：走 `enterTick` 计数 → 该节 Catalog 先 `scrollToItem(0)` 再聚焦首卡（深滚时首卡不在组合树里，直接 requestFocus 会失败）；用后即清零，避免切分区重新组合时抢焦点。本轮由艺人页推广到专辑 / 歌曲 / 最近添加 / 播放列表（播放列表同时修掉深滚后 → 焦点悬空）；`selectSection` 同步把 `enterTick` 清零。**防抢焦点（2026-12-19 审查 S1/S2）**：各 Catalog 带 `canEnterFocus = { railHasFocus 或 forceEnter }`，协程开始与 60ms 后都检查；请求发出后焦点已离开左栏（↑ 回顶栏 / 返回）只消费计数、不 `requestFocus`；加载中发出的 tick 待 Catalog 挂载后同样按当前条件判断。**取消/补充（独立真机复验 R9/R12/R13）**：左栏焦点离开即清零；左栏按 `←` 取消未消费请求；遥控器 `OK` 由根节点 `onPreviewKeyEvent` 直接 `enterTick++` 并吃掉按键（不再走 clickable 的 40ms 延迟）；触屏点按路径只在其仍停在目标节时 `forceEnter=true; enterTick++` |
| 左栏 → | 进**当前那一节**的内容首项（`firstCardFocus`；左栏「焦点即切换」保证 → 的目标永远对得上）。**全部 5 节（深滚回顶，2026-12-19）**：由页面根节点 `onPreviewKeyEvent` 接管 `→`（`railHasFocus && DirectionRight` 时 `enterTick++`）与 `←`（取消未消费请求）；遥控器 `OK` 也由根节点直接 `enterTick++` 并吃掉按键（避免 40ms 延迟期间切栏造成迟到请求）；触屏点按走 `LibraryRail.onEnterContent`（校验目标节 → `forceEnter=true; enterTick++`）；同样走 `enterTick` → 先回顶部再聚焦首卡（`canEnterFocus` 守卫同上：`→` 后立刻 `↑` 回顶栏，焦点留在顶栏白胶囊，不被 60ms 后的旧请求抢回内容；`→` 后立刻 `←` 留在左栏）；`LaunchedEffect(section)` / `selectSection` / 左栏失焦都会清零。阶段四十先落艺人页，阶段四十一推广到 5 节 |
| 内容 ← | **回左栏「该节那一项」**，不是几何搜索：网格**只有第一列**挂 `left = 左栏该节项`，同一行二～四列仍走「← 到左边一张卡」；歌曲列表只有一列，任何一行 ← 都回「歌曲」 |
| 内容返回键 | ① 内容 → 左栏该节项 ② 再按 → 顶栏「资料库」 ③ 再按 → 关资料库回首页（③ 由 `AppRoot` 处理，页面自己只吃到第 ② 层） |
| 进资料库的默认分区 | **最近添加**（`librarySection = 0`）：顶栏选「资料库」/ 首页卡片跳资料库时由 `selectNav` / `open` 重置；分区状态放在 `AppViewModel`，从详情页返回时保留原分区 |
| 焦点在顶栏时的高亮（2026-12-19） | **同一界面只允许一个高亮**：焦点在顶栏（进入资料库未按 ↓、按 ↑ 回顶栏、返回键退到顶栏、双击返回跳顶栏）时，左栏不显示当前节深灰胶囊、当前节文字/图标回默认灰 `#BBBBBB`；焦点进左栏（聚焦项白色）或右侧内容（当前节 `#E0E0E0`）后恢复原规则。判定来源：`PageWithNav` 暴露的 `LocalNavHasFocus`（`State<Boolean>`）；立即切换、无过渡。顶栏的白色焦点气泡始终保留。**进入首帧**：`navHasFocus` 初值按进入意图置位（`!skipNavFocusOnEnter`，`navFocusedOnce` 过滤初次挂载可能回调的 `isFocused=false`），避免首帧先按当前节闪一帧胶囊（`NavBar` 的 `entryGrace` 首帧即显示当前页白气泡） |
| 详情页（专辑 / 歌手 / 歌单）返回 | **一次只退一级**：`AppViewModel` 维护 `detailBackStack`，返回回到打开它的那一页（资料库 → 专辑 / 歌手 / 歌单，专辑 → 歌手，歌手 → 专辑，新发现 → 专辑…）；栈底是首页。不再一律跳首页 |
| 详情页返回后的焦点 | 从资料库打开详情页时记下卡片 guid（`libraryFocusKey`）**和离开前滚动位置**（`libraryScroll`：section / firstVisibleItemIndex / offset）；返回时直接用该位置初始化 Lazy 容器、再聚焦那张卡（不再先画顶部再 `scrollToItem`）；与「双击回顶栏」区分开。返回资料库且要还原卡片焦点时，`PageWithNav` 不抢顶栏焦点、`NavBar` 不显示进入胶囊（`entryPillVisible=false`），避免顶部胶囊先亮后灭。**专辑 / 最近添加 / 播放列表（2026-12-19）**：网格第 0 项是表头 → 卡片 `gridIndex = index+1`，兜底 `scrollLibraryRowToAnchor(gridState, gridIndex, row, row0Top)`（专辑 / 最近添加 `ALBUM_ROW0_TOP=313`、播放列表 `PLAYLIST_ROW0_TOP=313`；`scrollToItem` 定位 → `withFrameNanos` 读真实 `layoutInfo` → `scrollBy` 一次性补偿；不再用负偏移；临时 Robolectric 探针验证 row0→313、row1/2/3/9→606，未入库）；实测专辑第 2 排（阿杜·天黑）、最近添加第 2 排打开详情再返回前后截图 sha256 一致（`6f6c1e0b…` / `96a40e0f…`），专辑排序后同样还原 |
| 双击返回键（≤400ms） | 回**顶栏当前页那一项**：详情页一路退到最近的带顶栏页面（资料库链路 → 顶栏「资料库」），并清掉 `libraryFocusKey`（避免还原协程把焦点抢回卡片）；播放页不参与。**首页例外（ui75）**：首页返回走「再按一次退出」——第一次按返回弹系统 Toast「再按一下返回退出应用」并记时，2 秒内再按一次停播 + `finishAndRemoveTask()`；离开首页 / 打开播放页 / 弹窗 / 登录切换后计时清零；首页不再走双击回顶栏 |
| 卡片菜单（MENU 键）打开时 | 返回键只关菜单，并把焦点放回该节首张卡（不退出资料库）。**2026-12-19**：表头进网格后排序钮的 MENU 事件也会经过网格的 `onPreviewKeyEvent`，因此卡片失焦时清空当前 `focusedAlbum`（仅清当前那张）；排序钮上按 MENU 不再弹上一张专辑的上下文菜单（审查修复 S3）。**2026-12-19 晚续**：菜单关闭（返回键 / 点空白 / toast 动作）改为 `forceEnter = true; enterTick++` → 先回顶再聚焦首卡，修复深滚时首卡不在组合树、`firstCardFocus.requestFocus()` 静默失败造成的焦点悬空 |
| 歌曲页排序按钮 | **第一首 ↑ → 排序按钮**（再按 ↑ 才回顶栏「资料库」），按钮 ↓ → 列表第一首；否则 TV 上无法只用遥控器走到这个按钮。排序菜单打开时，返回键在页面根节点先关菜单（否则会被当成「内容 → 左栏」） |
| 专辑 / 最近添加 / 播放列表首行 ↑ | 专辑页：第一排 ↑ → 排序按钮（再按 ↑ 才回顶栏「资料库」）；**最近添加 / 播放列表**无排序钮：第一排 ↑ 直接回顶栏「资料库」（实测最近添加焦点回首排、标题 211 后再 ↑ → 顶栏白胶囊 860..989 × 44..111） |
| 实现 | 返回键在**页面根节点**用 `onPreviewKeyEvent` 显式消费（`Key.Back`，并吞掉后续 KeyUp）；不用 `BackHandler`——实测菜单浮层获得焦点后 BACK 不会走 `OnBackPressed`，与登录页同一教训 |
| 卡片放大与焦点滚动（2026-11-27 修） | 聚焦放大（`graphicsLayer`/`scale`）**只能放在焦点节点的内层**：放大写在焦点节点自己身上时，`boundsInRoot()` 会带上缩放，焦点系统的 bringIntoView 按放大后的包围盒去滚动父容器 → 左右换卡时整页上下抖一次（实测 +48~55px）。`MediaCard / HeroCardView / FocusableSurface / GridAlbumCard` 已改为「外层焦点节点 + 内层缩放」；2026-12-19 专辑页 `coverOnlyFocus` 同样只把 `graphicsLayer` 包在封面、焦点节点 bounds 保持 320×卡片高 |
| 首页行内换卡 | 首页纵向滚动完全由分区锚点（`focusSection`）控制、横向由 `revealCard` 控制，所以首页在 `LocalBringIntoViewSpec` 上把自动滚动距离固定为 **0**（`NoAutoScrollSpec`）；否则系统把整页滚到「卡片+留白」刚好可见的位置（比锚点多 54px），与锚点动画互相拉扯 → 左右换卡整页上下抖 |

## 6. 歌手页（✅ 2026-12-28 默认版式重做）

> 2026-12-28 按用户确认的 p1/p2 重做默认版式：标题行下方直接是「歌曲排行」（14 首、列优先 2 行横向滚动），再往下是「代表专辑」与「专辑」横排；背景改为固定整屏写真 + 按是否滚离顶部切换清晰 / 预模糊压暗。**2026-12-29（v28）** 按参考 1→9 补齐焦点态 / 1.15× / 焦点链 / 固定行高 / 9 号专辑锚点，详见下表与 `qa-device` 44.57。**2026-12-29 晚（v29）** 代表专辑改为未聚焦 1160×580、聚焦 1.043× 放大到 1210×605，行边距 80 / 间距 40 / 9 号页右对齐（**44.60 已改为进入专辑行不改变代表行横向位置**），详见下表与 `qa-device` 44.58。**2026-12-29 深夜（v31，44.60）** 用户确认参考图 9 截错，进入专辑行不再滚动代表行；默认 ↓ / 8→9 保持左对齐、6→↓ 保持右对齐，详见下表与 `qa-device` 44.60。
> 历史：2026-11-27 的「最新发行大卡 560×265 / 歌曲排行 580×124 的 2×2 网格 / 热门歌曲 565×124」版式与 2026-12-19 的 Apple Music 参考数值均已作废，**「最新发行」「热门歌曲」「音乐视频」入口已移除**；下表只描述现行实现。`f1d1484` 曾让遮罩跟随内容滚动，已被 `cdf2854` 的「固定整屏 + 代表专辑起预模糊压暗」取代，不要同时写成当前行为。
> 实现：`ui/screens/ArtistScreen.kt`（`ArtistBackdrop` / `ArtistBackdropCache` / `ArtistSharpGradientCache` / `ArtistFocusScrollSpec` / `artistRevealDelta`）；返回快照 `ArtistReturn`（`ui/AppViewModel.kt`）。离线测试 `ArtistPageLayoutTest` 5 例；真机证据 `_work/apk/verify-artist-bug/`（边距 / 回弹 / 背景，最终 `backdrop-*.png` 等）与旧轮 `_work/apk/verify-artist/`；2026-12-29 背景淡入淡出证据 `_work/apk/verify-artist-fade-2026-12-29/`；代表专辑缩放证据 `_work/artist-featured-scale-2026-12-29/verify/`（`REPORT.md`、`frames/01..09`、`measure.txt`、`zoom-transition.mp4`、`zoom-widths.txt`、`final-contact-sheet.png`）。

| 元素 | 数值 / 行为 |
| --- | --- |
| 标题行 | LazyColumn 第 0 项：顶部 **Spacer 572**，`Row` 固定高 **112**（2026-12-29；真机此前依赖 76sp 艺人名行盒为 100）→ 播放圆钮 **68**（x=80..148）→ 间距 **34** → 艺人名 **76 Bold** 单行省略 → 弹性占位 → 收藏圆钮 **68**（1682..1750）→ 间距 **22** → 更多圆钮 **68**（1772..1840），行尾右边距 80，行下 **Spacer 18**。三圆钮同水平线。**焦点态（2026-12-29）**：聚焦 **`#E0E0E0` 实心圆底 + 黑色图标**（`#000`），`graphicsLayer` 仅放大 **1.088×**（68→74，布局槽不变，180ms）；未聚焦：播放白 23%（`0x3CFFFFFF`）、收藏/更多白 7%（`0x12FFFFFF`）+ `#E0E0E0` 图标。播放三角 38dp（可见约 24×29，聚焦放大后约 27×31）、星 38dp 空心（约 36×34）、更多 42dp（3 点 31×7）。**收藏换星形** `FnIcons.Star`（2026-12-29）；收藏/更多仍是可聚焦无动作占位。默认焦点落**播放圆钮**（打开页 3 次重试）；从播放页返回由 `PlayerReturn` 落回所点歌曲卡 / 播放钮；播放圆钮点击 `onPlayAll(0)` |
| 歌曲排行 | 分区标题「歌曲排行」**32 Bold**、x=80，**固定 51 行盒**（`SectionLabel`，文字 top 4 补真机字形位置；修复真机比参考高 16px），下 **Spacer 2**（`RANK_LABEL_SPACER`，2026-12-29 v29；此前 1 → 真机行1 顶 759 / 行2 911，改 2 后 760 / 912 与参考一致）。最多 **14 首**（`tracks.take(14)`），按播放计数快照稳定降序；**列优先** `chunked(2)` 排成 2 行横向 `LazyRow`。**焦点链（2026-12-29，参考 1→9）**：第一行 ↑ → 播放圆钮、↓ → 同列第二行；第二行 ↓ → 下一段（代表专辑第一张；无代表专辑则专辑横排第一张）；**第二行第一首 ↑ → 代表专辑第一张**（参考 7→8），其余列 ↑ → 同列第一行；所有跨区块目标只在目标卡可见 / 已组合时启用。横向 `contentPadding(80, 80, 5, 5)`、列/行间距 **40**。气泡槽 **560×112**、**圆角 20**（2026-12-29）；聚焦用 `graphicsLayer` 只把绘制放大到 **610×122**（`610/560 ≈ 1.089`，200ms），布局槽不变。**未聚焦：白 6% 填充（`0x0FFFFFFF`）+ 全周 1px 白 14% 描边（`0x24FFFFFF`）**；聚焦底 `#E0E0E0`、无描边。封面 112×112 + 间距 **18**；曲名 **32 Medium**（未聚焦 `#E0E0E0` / 聚焦 `#000`）；副行「专辑 · 歌手」**28**（未聚焦 `#A4A4A4` / 聚焦 `#5A5A5C`）。**聚焦滚动**：`focusSongCard(row)` 第一行 → 页顶 **0**，第二行 → 上滚 **64**（背景仍按焦点区间，不随滚动变模糊）；点击播放该曲并记 `PlayerReturn` |
| 代表专辑 | 标题「代表专辑」**32 Bold**、x=80（**上方 Spacer 43**、下方 **Spacer 0**；SectionLabel 固定 51；v29 由 55→43 把卡顶压到参考 250/1072）；两张 **1160×580** 大卡（左 **580** 封面 + 右侧面板：padding start **17** / top **198** / end 20；名称 **32 Medium** 最多 2 行、**行高 42**（CJK fallback 42.2 / 拉丁 36.5 统一推进）、年份 **30**、正文 **28 / 行高 36** 固定 3 行截断；年份/正文整组上移 3px），圆角 **22**。**聚焦 `graphicsLayer` 绕中心放大 1.043× → 1210×605**（220ms；布局槽仍 1160×580）；行 **左右边距 80、卡间距 40**，80 边距放在 `horizontalScroll` 内容里（滚动容器全屏 1920；内容宽 80+1160+40+1160+80=2520，maxScroll 600）。**未聚焦卡 80..1240 / 1280..2440（y 250..830）；聚焦左卡 55..1265、右卡 655..1865（y 237.5..842.5）**；行高 **606**（13 + 580 + 13，给缩放上下各外扩 12.5 留裁切余量）。**聚焦面板 `#E0E0E0` + 黑字（标题 `#000`、年份/正文 `#848484`）；未聚焦面板白 13% 半透明（`0x21FFFFFF`）+ 标题 `#A5A6A6`、年份/正文 `#8E8E8E`**（2026-12-29）。**横向焦点 `revealFeaturedCard(index)`** 显式动画：左卡 → scroll 0、右卡 → scroll 600（让布局槽卡片落在 80..1840，放大后自然外扩 55/1865）；默认 bringIntoView 被 `ArtistFocusScrollSpec` 屏蔽。**进入专辑行不改变代表行横向位置（v31 / 44.60）**：默认 ↓×4 与 8→9 保持左对齐（左卡 80..1240、右卡可见 1280..1920）；6→↓ 保持右对齐（左卡 −520..640 / 右卡 680..1840，边缘 60/640/680/1260/1840）；参考图 9 旧图为右对齐，用户已确认是截图错误。**焦点**：↑ → 歌曲排行第二行第一首（6→7）、↓ → 专辑横排第一张（8→9）、←/→ 相邻卡；点击卡记 `ArtistReturn`（`Featured` 区块）并打开专辑过渡页 |
| 代表专辑 · 内容（E05；2026-12-28 调整入口） | **陶喆页固定《黑色柳丁》《I'm O.K.》两张且按此顺序**（按专辑名归一化匹配：NFKC / 忽略大小写、空白、直弯撇号、全角句点；只找到一张就只返回那张；不要求这两张有编辑手记）。其它歌手（以及陶喆两张都没找到时）走 `introAlbums`：只挑有 **Apple Music 编辑手记且正文 ≥ 60 字**（`AlbumIntroStore.MIN_CARD_BODY`）的专辑，按 `guid` 稳定哈希排序取前 **2** 张；介绍异步到达后自动重组。选中的卡没有介绍时显示 `albumBlurb` 占位文案；一张都选不出时整块**不渲染**（标题、间距一起省掉，下方「专辑」上移） |
| 专辑 | 标题「专辑」**32 Bold**、x=80（**上方 Spacer 24、下方 Spacer 1**；v29 由 50/0 调整为 24/1，总高 76，让 9 号页代表专辑未聚焦卡底 231 / 专辑字形 278..306 / 聚焦封面顶 320）；`LazyRow` 卡片 **320×320**（圆角 **16**、封面 `targetPx=320`）+ 名称 30 + 年份 28，封面下 **Spacer 5**（v29；此前 1）。**未聚焦上内边距 2 / 聚焦上内边距 24、下内边距 12**（Row 聚焦状态切换），卡间距 **40**。**封面聚焦 1.15×**（220ms，只缩放封面绘制，上下各外扩 24）；**标题 / 年份随封面下移 26**（`labelShift` 24→26）、**标题/年份居中于封面**（`fillMaxWidth + TextAlign.Center`，v29 修正此前左对齐）；未聚焦标题 `#A0A0A0` / 年份 `#7E7E80`，聚焦标题 `#E0E0E0` / 年份 `#A0A0A0`；卡内底部补 24 给文字下移留空间。**专辑行获得焦点**由外层 `Box.onFocusChanged { hasFocus }` 驱动上内边距 2→24。**焦点锚点**：`focusAlbumCard()` 把 `albums-row` item 顶锚到 **320**（`专辑` 字形 278..306、聚焦封面顶 320、聚焦标题 702 / 年份 740）；`ArtistFocusScrollSpec` 以 380..560 范围屏蔽专辑卡默认纵向 bringIntoView；行尾 **Spacer 340** 提供锚点滚动余量（不做「音乐视频」行；v29 因上方内容少 30px 由 300→340，保证 320 锚点可滚到）。**代表专辑行聚焦时整段专辑区绘制下移 18px**（`FEATURED_FOCUSED_SECTION_SHIFT`；参考 5/6/8 专辑字形 895..923、封面顶 939；9 号页位移 0 保持 278..306/320）。按发行年份从近到远（无年份置后、同年按发行日期降序）；横向焦点由 `artistRevealDelta` 做「刚好露出」；点击记 `ArtistReturn`（`Row` 区块）并打开专辑 |
| 横向焦点 / 边距 | 歌曲排行与专辑横排共用同一规则：左右边距 **80** 为不可侵占安全区（`artistRevealDelta(itemOffset, itemSize, viewportStart, viewportSize, edgeInset=80)`）；目标列 / 卡已完整落在 80..1840 内时不滚动，左缘 < 80 时补滚到 80、右缘 > 1840 时补滚到 1840；目标列尚未组合时按可见列 + 固定列距推算位置再补滚。**代表专辑（v29）**：行左右边距 **80**（放进滚动内容，滚动容器全屏 1920）、卡间距 **40**；聚焦左卡 scroll 0（base 80..1240 → 视觉 55..1265），右卡 scroll 600（base 680..1840 → 视觉 655..1865）；未聚焦右卡在左卡聚焦时 1280..2440 可见到 1920（不在 1840/1860 被裁）；**06 右卡聚焦时左未聚焦卡可见 0..640（封面 0..59 + 面板 60..640），标题墨迹 x0=79（参考 78），左卡信息完整可读**——旧实现把 60 padding 放滚动外层，左卡被裁在 60..630、文字 x0=60（前 18px 被切），已废弃（对比图 `verify/left-info-compare.png`）。**进入专辑行（v31 / 44.60）**：不再调用 `revealFeaturedCard(lastIndex)`，代表行保持进入前的 scroll 位置：默认 ↓ / 8→9 左对齐（scroll 0；未聚焦 80..1240 / 1280..2440，可见到 1920），6→↓ 右对齐（scroll 600；−520..640 / 680..1840）；参考图 9 仍是右对齐，用户已确认其截图有误。歌曲 / 专辑左边距 **80** 常驻。旧的 `animateScrollToItem` 焦点对齐会吃掉边距，已从两处焦点跟随逻辑中移除（`horizontalRevealKeepsAlbumMargins` 锁 80 安全区） |
| 背景（最终，2026-12-29） | **固定整屏歌手写真**，不随 `LazyColumn` 滚动；清晰层上叠一张**静态压暗遮罩位图**（预生成、每帧一次 `drawImage`，不随内容平移）。① **默认顶部**（滚动位置 0，焦点在播放 / 收藏 / 更多 / 歌曲排行）：清晰写真（`FnHttp.coverUrl(coverId, 1920)`、`Crop`、`targetPx=1920`）+ **静态竖向压暗遮罩**（`ARTIST_SHARP_GRADIENT_STOPS` 8 个色标：0.00 `0x00000000`、0.22 `0x1A`、0.42 `0x4D`、0.55 `0x80`、0.68 `0xB3`、0.76 `0xC0`、0.90 `0xCC`、1.00 `0xD9`；按实际屏幕高度生成一张 4px 宽位图，缓存于 `ArtistSharpGradientCache`，不随内容平移）。② **焦点进入代表专辑及以下**：**600ms** `tween` 交叉淡入到**预模糊 + 整体压暗**版本（同一张写真的低分辨率底图）；**焦点离开（回到歌曲排行 / 顶部圆钮）立即开始** 600ms 交叉淡回清晰版，不再等回顶滚动到 0。本机系统动画缩放 0.5，实际约 300ms。判定条件 = 焦点区间状态 `backdropBlur`（代表专辑卡 / 专辑横排卡聚焦置 true；歌曲卡、播放 / 收藏 / 更多圆钮聚焦置 false；**初值 = `albumReturnSnap != null`**（从专辑返回模糊，从播放返回歌曲第二行 64px / 新进入清晰），滚动每帧不重组整页） |
| 背景 · 实现说明 | `ArtistBackdrop(coverId, blurZone: State<Boolean>)`：`CoverLoader.load(coverUrl(coverId, 320), 320)` 取源图 → 后台 `Dispatchers.Default` 调 `buildArtistBackdrop`：长边缩到 **320px** → 对 R/G/B 各做**两遍**可分离盒式模糊（水平 + 垂直，**半径 8**、窗口 17、边缘 clamp）→ RGB 统一 **×0.30** → 写 `0xFF` alpha 成不透明位图；**纯 CPU 预烘焙，不使用 `RenderEffect` / 实时模糊**（电视关闭 HWUI 局部重绘，实时模糊会每帧生成离屏层）。结果按封面 URL 缓存于 `ArtistBackdropCache`（`LruCache(8)`），返回歌手页直接命中、不闪黑底；预模糊图未就绪时继续显示清晰写真。清晰遮罩由 `ArtistSharpGradient` 在 `drawWithCache` 里取 `ArtistSharpGradientCache`（`LruCache(4)`，按高度）一次画成位图、每帧只 `drawImage` |
| 纵向焦点 | 焦点进「代表专辑」→ `focusFeaturedCard()`：歌曲排行可见时按 `delta = rankRowTop + (5 + 112 + 40) − 26` 一次 `animateScrollBy`；歌曲排行不在视口时 `animateScrollToItem(RANK_ITEM_INDEX=1, scrollOffset = 51+2+5+112+40−26 = 184)`。结果：**第二行歌曲顶 ≈26**（v29；参考 5/6/8）、代表专辑标题 196..224、未聚焦卡 250..830 / 聚焦视觉 237.5..842.5；页面滚动 ≈886（内容坐标：行1 760 / 行2 912 / 标题 1082..1110 / base 卡 1136..1716 / 专辑字形 1762..1790 / 专辑行顶 1805）。焦点在歌曲：`focusSongCard(row)` 第一行→**0**、第二行→**64**（4/7 行2 顶 848、未聚焦卡顶 1072）。焦点进专辑卡：`focusAlbumCard()` 把专辑行 item 锚到 **320**，**不再改变代表专辑行横向位置**（2026-12-29 v31 / 44.60 删除了 `revealFeaturedCard(lastIndex)` 调用；默认路径 / 8→9 保持左对齐 80..1240 & 1280..1920，6→↓ 保持右对齐 −520..640 / 680..1840）；专辑详情返回时 `suppressAlbumRowScroll` 跳过。`ArtistFocusScrollSpec` 按聚焦节点尺寸屏蔽圆钮 68、气泡 112/560、代表专辑 580/1160、专辑卡宽 320 与高度 380..560 的默认 bringIntoView；纵向锚点与两个横向容器均由页面显式控制。 |
| 焦点路径（2026-12-29，v31 进入专辑行不改变代表行位置；v30 返回路径修复） | 真机按文件名 1→9：1 播放 → 2 收藏 → 3 ↓ 第一行第一首 → 4 ↓ 第二行第一首（滚 64，代表行左对齐）→ 5 ↓ 代表专辑左卡（行2 顶 26、聚焦卡 237.5..842.5）→ 6 → 右卡（右卡 655..1865、左卡可见 0..640）→ 7 ↑ 第二行第一首（滚 64、代表行保持右对齐）→ 8 ↑ 代表专辑第一张（回到左对齐 55..1265）→ 9 ↓ 专辑第一张（**代表行保持左对齐 80..1240 / 1280..1920**、专辑行锚 320；v31 / 44.60 起进入专辑行不改变代表行横向位置，6→↓ 直接进入仍保持右对齐 −520..640 / 680..1840）。**从底部向上（v30）**：9 ↑ → 8 代表专辑左卡（scroll 886）→ ↑ **第一行第一首**（scroll 0）→ ↑ 播放；旧实现左卡 ↑ 回第二行第一首，与 7 ↑→8 形成 **7↔8 循环**（9→8→7→8→… 回不到顶部），已改为左卡 ↑→第一行第一首；6→7 / 7→8（第二行第一首 ↑→左卡）/ 8→9 保持参考不变。截图 04/07 仅底部（代表专辑行横向位置）不同、05/08 逐像素一致；09 左对齐（默认路径；6→↓ 右对齐；参考图 9 为右对齐但用户已确认是截图错误）。 |
| 返回还原（ui50；2026-12-28 更新入口；2026-12-29 焦点守卫） | 从「代表专辑」卡 / 底部「专辑」横排点开专辑：`AppViewModel.artistReturns[艺人 guid]` 记下纵向 index/offset、`featuredScroll`、`albumRowIndex/Offset`、`albumGuid`、入口区块（`ArtistAlbumEntry.Featured` / `Row`）；BACK 回本页（含经播放页 / 其他专辑逐级返回）先按快照初始化三个滚动容器，聚焦落回原专辑卡，落位后延时再用 `scrollToItem` / `scrollTo` 强制精确位置；专辑横排恢复期间抑制 `onFocused` 的自动滚动（`focusAlbumCard` 也受此守卫）。**旧「最新发行」入口已不存在**：`ArtistAlbumEntry.Latest` 仅用于兼容旧快照，无目标、直接消费。从播放页直接返回仍由 `PlayerReturn` 还原所点歌曲卡（或播放钮），必要时先滚回对应列；跨区块 requester 仅在目标可见时启用，横向滚走后退回几何搜索。 |
| 已知限制 / 测试 | `ArtistPageLayoutTest` **5 例**：`defaultLayoutGeometryAndScrollAnchors`（区块 / 三圆 68 与 22、80 边距 / 560×112 与列优先 / 14 首上限 / 锚点第二行 ≈26 与两张 1160×580 完整可见、边距 80 / 间距 40 / 卡顶 250 / 回顶 / 320 专辑卡；另记录专辑卡尺寸 320×417~426）、`focusKeyInputSmoke`、`taoZheFeaturedAlbumsArePinned`、`artistRankedTracksUsesPlayCountSnapshotAndCapsAt14`、`horizontalRevealKeepsAlbumMargins`。Robolectric 下 Compose 焦点不可用，**默认焦点、焦点链、焦点触发的锚点滚动 / 背景切换 / 聚焦缩放以真机为准**；2026-12-29 真机证据：44.57 `_work/apk/verify-artist-gaps-2026-12-29/`；44.58 `_work/artist-featured-scale-2026-12-29/verify/`（`REPORT.md`、`zoom-transition.mp4` 9.69s、`zoom-widths.txt` 04→05 左卡 1164→1178→1196→1210、`final-contact-sheet.png`、`zoom-contact-sheet.png`；该轮 09 右对齐口径已被 44.60 取代）；**44.60** 同一 `verify/` 目录（`frames/01..09` 09 左对齐、`logs/measure.txt` 硬门禁 109/109 + 参考项 20/20、`logs/measure-reference-jpg-validation-fix.txt`、`logs/measure-prev-20261229-163724.txt`、`zoom-transition.mp4` 9.705s、`artist-page-down-up-fix-2026-12-29-30fps.mp4` 12.80s、`down-up-fix-contact-labeled.png`、`fix-final-tv.png`）；`ArtistPageLayoutTest` + 全量 190 例（188 通过 + 2 跳过）通过。最新测试包 `fnmusictv-0.1.2-artist-featured-shift-fix-2026-12-29.apk`（SHA-256 `e0842eba…f893`，已装电视 + AOT speed，设备内 base.apk SHA 一致）；`qa-device` 44.60；measure 09 默认期望 `left`，`--expect-09-align right` 仅用于参考图自洽（参考图 9 仍是右对齐）。**参考自身不一致（豁免）**：`代表专辑` 标题 ref5/8 196..224、ref6 202..230、ref4/7 内容 1089..1116；当前固定对齐 5/8，4/6/7 允许 ≤8px 偏差。另参考图 9 为右对齐、本轮默认 09 左对齐（用户已确认参考图 9 是截图错误；用 `--expect-09-align right` 自洽验证 109/109 + 20/20）。**仍未改**：顶部右侧圆钮高约 7px、未聚焦圆 68 vs 66、音乐视频行不做、NAS `David Tao` 标签。 |
| 专辑显示名（2026-12-29） | 客户端解析 `Album` 时把服务端名 `David Tao` 显示为「陶喆同名专辑」（`data/DisplayNames.kt` + `FnApi.parseAlbum`）；仅显示映射，NAS 标签仍为 `David Tao`；真机歌曲副行「陶喆同名专辑 · 陶喆」；其它专辑原名返回。提交 `bb4ded2`。 |
| 音乐视频 | 已移除（2026-11-27 改版；2026-12-28 重做后仍无入口）。2026-12-29：为让 9 号专辑行焦点锚点达到参考的 y=320，专辑行底部保留 **340px** 滚动余量（v29；此前 300，因代表专辑卡降为 580 上方少 30px 而加 40；代替参考中「音乐视频」行提供的空间），底部无内容。 |

## 7. 专辑页（✅ Xbox 版式，2026-12-20 重写）

> 来源：`am素材/专辑页/专辑页.png`（含 `专辑页-标注.png`）、`专辑页下半部分/`、`专辑页-底部推荐/` 与 `am素材/对比图/apple music专辑界面.jpg`（Xbox 版 Apple Music）。实现：`ui/screens/AlbumScreen.kt`（单一 `LazyColumn` + 叠放封面 Box）。

### 7.1 版式

| 元素 | 数值 |
| --- | --- |
| 背景 | 走 `ArtworkTone.albumBackdropColor`（**2026-12-28 v26 色相簇取色**，规则见 §1 / §12）：去白 / 黑 / 灰后按 **15° 色相 × 3 明度档**选簇，彩色候选按面积 × 饱和度 × 明度 × 色相偏好加权、保留选中色相压暗，灰阶 / 强彩像素不足 4% 用中性兜底 **`#5C5853`**；`albumBackdropBrush` = 顶部原色 → 底部暗 10%。与打开专辑过渡页**同源**（同 1000px 取图 / 740 解码、同一函数），不产生半透明整屏叠层。旧「封面主色（`ArtworkTone.themeColor`）或主色 / 亮部平均色 → 向 `#6B5646` 混 55% → S 0.16–0.30 / V 0.28–0.36，再叠 10% 纵向压暗；兜底 `#574A3E`」是 v13 / v24 / v25 历史，已作废。**真机视觉复验未找到记录**（仅 `AlbumBackdropColorTest` 9 例离线验证）；见 `qa-device` 44.52 |
| 封面 | **735×735 @ (80,80)**、圆角 **28**（2026-12-21 上午由 10 调大，匹配用户叠图参考 R≈28）；独立 Box 叠在列表之上（不随列表滚动，纵向偏移见 §7.2）；与背景取色共用 `(url, targetPx=740)` 缓存键；**自带 CSS 5 层风格阴影**（2026-12-21 上午，最新口径）：`0 14px 25px -28px /0.105`、`0 4px 6px /0.053`、`0 8px 12px /0.053`、`0 16px 24px /0.053`、`0 32px 48px /0`；与曲目胶囊共用 `buildCssShadowImage`：按方案 B（每层 8 个同心圆角矩形，按 spread 得阴影基体后向外扩 blur；`alpha<=0` 跳过；1dp=1px）**一次性烘焙成 `ImageBitmap`**（含负 spread / blur 外扩边界与 2px 抗锯齿余量），每帧只 `drawImage` 一次（ui45，修复专辑页滚动 / 选曲卡顿）；CSS 左右对称 → 左侧也画阴影，不再 `clipToBounds` 裁左侧；整体为纯黑固定 alpha，不引用专辑取色 |
| 右列对齐线 | 文字左缘 **x=900**、右缘 **x=1850**（宽 950）；播放按钮行左缘 **x=897**（与文字线同一条，差 3px）；聚焦胶囊左缘 **x=862**；曲目行内容另起一条线：序号槽 **865..925**、歌名 **950**、时长右缘 **1850** |
| 表头纵向节奏 | 块顶 103 → 标题块 70 → 间距 14 → 歌手块 57 → 间距 0 → 流派·年份块 38 →（有简介：间距 14 + 简介块 95）→ 间距 37 → 按钮行 70 → 间距 34 → 首行；**表头高动态：无介绍 423 / 有介绍 532**（见 §7.3） |
| 标题 | **60sp Bold**、行高 70、单行截断、白；字形顶 116 |
| 歌手 | **36sp**、颜色 `#C9C9CB`（有艺人 guid 时为 `TextLink`，可聚焦进歌手页）；字形顶 195 |
| 流派·年份 | **30sp**、颜色 `#A6A6A8`、行高 38；数据层无流派字段，用「**专辑 · 年份**」占位（用户确认）；字形顶 251 |
| 简介 | **33sp / 行高 47.5**、颜色 `#C4C4C6`、最多 2 行 + 末尾「更多」（同字号略亮）；来自 Apple Music 编辑手记（`vm.introOf`），异步到达；没有简介时整块（含上方 14 间距）为 0，不留空位 |
| 按钮行 | 高 70；y=319..389（无介绍）/ 428..498（有介绍）。播放胶囊 **210×70 @ x=897**（圆角 35、半透明白底 20% / 聚焦 34% + 1.04×、白字 30、▶ 26dp **Canvas 矢量 `AlbumGlyph.Play`** + 间距 12；2026-12-24 ui60 起不再使用位图）；随机 / ✓ 两枚 **Ø70**（间隔 54）；「…」Ø70 靠右（右缘 1850）；圆钮常态白 18% 底 + 白图标（图标 34.5dp），聚焦 `#F2F2F2` 底 + 黑图标 + 1.06×；圆钮直径 ≈ 播放胶囊高 70（2026-12-20 晚按用户要求放大）；三枚图标 2026-12-24 ui60 起改为 **Canvas 矢量** `AlbumGlyph.Shuffle/Check/More`（`AlbumVectorIcon`，按白 / 黑焦点态着色），`album_shuffle.png` / `album_check.png` / `album_more.png` 已删除；源素材仍在 `am素材/图标素材/` |
| 曲目行 | 高 **109**；序号槽 **865..925** 右对齐（30sp、`#8E8E90`）；歌名 **34sp** @ x=950（行高 40、未聚焦 `#EDEDED`）；时长 **30sp** 右对齐 1850（`#8E8E90`）；整行焦点节点 1920×109 |
| 聚焦行 | **白胶囊 `862..1872` × 高 92**、圆角 16、底 `#E0E0E0`；文字 / 序号转黑（`#161616`）、时长 `#5B5B5B`；序号位置换成 **▶ 24dp 矢量 `AlbumGlyph.Play`**（30dp 后按用户要求缩 20%，tint 当前文字色；用户明确保持「白胶囊黑字 + ▶ 替换序号」）；焦点过渡 120ms；胶囊阴影见下一行 |
| 胶囊阴影 | 2026-12-21 上午按用户提供的 shadow.design CSS `box-shadow` 改为 5 层风格（方案 B 近似），同日微调为：`0 12px 16px -12px /0.32`、`0 4px 6px /0.053`、`0 8px 12px /0.053`、`0 16px 24px /0.053`、`0 0 9px -17px /0.035`（第 5 层负扩展 -17 后藏在胶囊下面，实际不可见、保留只为对应）；1dp=1px 直接按 px→dp；与专辑大封面共用 `buildCssShadowImage`（每层先按 spread 得基体，再用 8 个同心圆角矩形从 blur 半径向基体递减叠加；单步 alpha = `1−(1−A)^(1/8)`，整层中心 alpha≈A、向外线性衰减到 blur 半径归零；左右 / 上下 / 圆角一并外扩；不用真实模糊；**ui45 一次性烘焙成 `ImageBitmap`，每帧只 `drawImage` 一次**）。整层用 `graphicsLayer { alpha = focusProgress }` 随焦点淡入淡出；阴影为纯黑固定 alpha，不引用专辑取色。仅曲目胶囊与专辑大封面使用；顶栏 `NavPill` 阴影未改 |
| 当前播放行 | 未聚焦时序号位置换成**动态波形**（`PlayingWaveform`）：3 根竖条、宽 3、间隔 2、总宽 13，`#9A9A9C`；高 **2.8..19.6**（2026-12-21 晚 ui46 用户要求高度减少 30%，原 4..28；宽度 / 间隔不变）；播放时随机上下伸缩（与播放页同一个组件）、暂停停在 3 个 2.8×2.8 小方块 |
| 末尾信息 | 两行 30sp / 行高 40、`#A6A6A8`、x=900（发行日期 / N 首歌曲，M 分钟）+ 60px 留白 = **140**；这 60px 同时是「信息块底 → 更多标题顶」的间距（「更多」标题顶 = 信息块底边）。**短专辑**：有「更多」区块时信息块底部补 `infoExtraBottom`，使「更多」标题顶至少到封面底 815 + 45 = **860**，避免固定封面遮住标题 / 卡片上沿（ui49）；长专辑不补 |
| 底部区块 | 「**更多{歌手}的作品**」（同歌手其他专辑；用户否决「其他版本」「音乐视频」后恢复，与重构前一致）：标题 **31 Medium** @ x=80、行盒 46；标题底 → 卡片焦点节点顶 **45**；卡片行左起 80、间距 40、320 封面（圆角 8）+ 名称 30 + 年份 28；聚焦封面 1.15×、名称 / 年份下移 24；卡内上留白 24 / 下留白 48 → 焦点节点高 **488**；进入本页时打乱一次，页内顺序稳定；同歌手没有其他专辑时整段不渲染（收尾留白 60，否则 32）。短专辑时标题顶至少到封面底 + 45（由信息块底部留白实现，ui49） |
| 菜单（MENU 键） | 面板宽 455、圆角 24、底 `#F21C1C1E`、行高 66、首项白胶囊 `#EDEDED` + 黑字、第 2 项后分割线；专辑菜单条目：收藏整张专辑 / 添加到歌单 / 查看歌手 |

### 7.2 两段式滚动（用户确认的 Xbox 规则）

整页只有一个纵向 `LazyColumn`（表头 → 曲目 → 信息 → 更多 → 收尾留白）；封面是叠在列表上的独立 Box。

| 阶段 | 行为 |
| --- | --- |
| ① 焦点在曲目 1–3 | 锚点 = 表头高 + 2×109（有介绍 **750** / 无介绍 **641**）；前 3 首的自然行顶 ≤ 锚点，滚动量被夹回 0，**整页不动** |
| ② 第 4 首起 | 焦点行顶锚到锚点：每按一次 ↓ 右列整体上移 **109**，**封面钉在 y=80**；焦点胶囊中心 804.5（有介绍；约 74%，实测取整约 800）/ 695.5（无介绍；约 64%）；曲目行的单独滚动在**阈值**处截止：`阈值 = 信息块底边（内容坐标 infoBottom）− 1080 = headerHeight + N×109 + 140 − 1080`；有「更多」区块时上限 = 阈值 + **1px 探出**（让「更多」项被 Lazy 放置、卡片可 ↓ 聚焦；行盒顶 1px 是字形空白），无「更多」时上限 = 阈值；倒数第二 / 最后一首停在阈值，封面仍钉 y≈80。阈值 = 0 的短专辑（信息块底边已高于视口底边）不设截止，曲目照常落锚点、封面从第一像素起同步上移 |
| ③ 「更多」冒头后 | 信息块底边贴住视口底边（年份 / 歌曲数贴底）、「更多」标题顶刚到视口底边时，**封面开始与列表逐像素同步上移**：`封面偏移 = max(0, 滚动量 − 阈值)`；焦点进入「更多」卡片（焦点节点高 488）后改用卡片锚点 **390**、不受阈值截止；底部留白 **32** 让列表先到最大滚动，卡片停不到 390 → **终态**：卡片焦点节点顶 **560**、标题块顶 **469**（标题底 515 + 45）、信息块顶 **329**（可见文字 329–409，文字底到信息块底 60）、封面底边 **204** |
| 短专辑补充（ui49） | 阈值 = 0 且信息块底边 < 封面底 815 + 45 时，信息块底部补留白（`infoExtraBottom`），「更多」标题顶 = 860；切换 / 滚动时 `infoHeight` 参与 `albumItemStart` 换算，封面仍按 `max(0, 滚动量 − 阈值)` 与列表同步上移 |

封面偏移在 layout 阶段读取由 `firstVisibleItemIndex/Offset` + 固定项高换算出的滚动量，滚动时不触发整页重组；简介到达时表头 +109，`scrollPx` 与阈值同步 +109，封面位置不跳。焦点滚动动画 `AlbumFocusScrollSpec` 用 **`tween(180, FastOutSlowIn)`**（原 300ms）；「更多」横向行 `MoreRowBringIntoViewSpec` 同为 180ms、仅在聚焦卡超出左右 80px 安全边距时最小滚动。

### 7.3 动态表头与返回

- 表头高 = `103 + 70 + 14 + 57 + 0 + 38 + (有简介 ? 14 + 95 : 0) + 37 + 70 + 34` = **423 / 532**；首行顶 = 表头高（有介绍 532、首行文字顶 ≈573；无介绍 423、≈464；按钮行下沿到首行文字顶 75）；锚点、阈值、`albumItemStart`、按钮行 y 全部由它推导，不写死；
- 简介异步到达前按无介绍布局，到达后表头长高、列表自然下移，不预留占位；
- **返回播放页**（`PlayerReturn`）：快照记 `firstVisibleItemIndex / firstVisibleItemScrollOffset` + 点播行 guid；返回时用快照初始化 `LazyListState`，还原窗口内 `scrollEnabled = false`（防 Lazy 首次自动聚焦把位置拉回顶部），聚焦原点播行后再放开；消费即清；
- 进入本页焦点默认落「播放」；返回键 / 双击回顶栏 / 回调（onPlay / onShuffle / onArtistClick / onMore / onOpenAlbum）行为不变。

### 7.4 歌单详情页（2026-12-26 ui77～ui78，对齐 §7 专辑版式）

> 实现：`ui/screens/PlaylistScreen.kt`（复用 `AlbumMetrics` / `AlbumBackdrop` / `AlbumTrackRow` / `AlbumPlayButton` / `AlbumMoreButton` / `AlbumCircleButton` 等 `internal` 共享件）。

| 元素 | 数值 / 行为 |
| --- | --- |
| 左大封面 | **735×735 @ (80,80)**、圆角 28、与专辑详情页同款 CSS 5 层烘焙阴影；**固定在左侧不随曲目滚动** |
| 右列页头 | 标题 **60sp**、元信息 **30sp**（`N 首歌曲`）均从 **x=900** 起；播放按钮 x=897；无歌手 / 简介，紧凑页头：**首曲顶 366**（比专辑无介绍态短 57px） |
| 曲目行 | 直接复用 `AlbumTrackRow`：行高 **109**、**无小封面**、序号 **865..925**、歌名 **950**、时长右缘 **1850**；当前播放行波形、聚焦白胶囊等与专辑页一致 |
| 焦点切封面 | 焦点移到某首曲目 → 左侧大封面固定位置切换为该曲封面；焦点回到「播放」/「…」→ 恢复歌单封面；内置「喜爱歌曲」默认封面 = `home_star_art` 星图 |
| 背景 | 与专辑详情页同款 `AlbumBackdrop`：`ArtworkTone.albumBackdropColor` 色相簇取色 + 保留色相压暗（见 §7.1），`albumBackdropBrush` 顶部原色 → 底部暗 10%；不再铺第一首歌封面；喜爱歌曲用星图本地位图取色（同样走色相簇 / 中性兜底） |
| 按钮 / 菜单 | 普通歌单：播放 + 最右「…」（重命名 / 删除）；内置「喜爱歌曲」：只播放，**不显示「…」**（不可重命名 / 删除） |
| 移除 | 普通歌单保留行内「移除」：行聚焦后按 → 到移除、OK 移除，移除后焦点回原位置 / 播放按钮；**喜爱歌曲不显示行内「移除」**，取消收藏只在播放页按星号 |
| 返回 | 从播放页返回按 `PlayerReturn` 还原滚动位置与点播行；从播放页以外进入时焦点默认落「播放」；`AppRoot` 直接按参数渲染，`PlaylistScreen` 从当前 Activity 取同一 `AppViewModel` |

## 8. 播放页（✅ Xbox 版式，2026-12-20 重写）

> 来源：`am素材/播放页/播放页.png`、`am素材/对比图/apple music播放界面.jpg`（Xbox 版 Apple Music 截图叠图 / 逐项实测）。旧「回声台」版式的 583 封面 / 横向渐变背景 / 88sp 歌词已作废（历史见 `docs/player-echo-parity.md`）。
> 实现文件：`ui/screens/PlayerScreen.kt`、`ui/player/{PlayerBackdrop,PlayerLyrics,PlayerChrome,PlayerQueueFlow,Ambience,PlayerStyle}.kt`、vendored `KaraokeLineText.kt` / `SyncedLineText.kt` 等。

### 8.1 版式

| 元素 | 数值 |
| --- | --- |
| 页面底色（兜底） | `#101214` |
| 背景 | 封面取色的**纯色**铺满（Xbox 实测整屏同色、无渐变、无底部压暗）；换曲 **650ms** 线性过渡；取不到封面 / 取色失败回退 `#4C443F`。2026-12-24 ui63 起取色复用播放页已解码的 **640px** 封面缓存（对应 `PlayerMetrics.COVER_TARGET_PX`），不再单独下载原尺寸；封面流退场期间取色延后应用，避免与飞回争 GPU |
| 取色（`Ambience.playerToneFromPixels`） | 只统计**有彩度**像素（S ≥ 0.14、V ≥ 0.12），白框 / 高光 / 纯黑不参与；权重 = `(0.2 + 2×S) × (1 − 0.5×高分)`，高光 = `clamp((peak−0.78)/0.22)`；保留加权平均色相，S = 原 S × 1.10 夹在 **0.18–0.36**，V 固定 **0.439**；整张灰阶封面退回「平均亮度 → 暗灰」（S 0.04–0.18、V 0.32）。1989 封面实测输出 **`#706255`**（Xbox `#706156`，每通道差 ≤ 1） |
| 左列 | 权重 0.36（把右列推到 x=691.2）；内容绝对定位、**不再整列垂直居中**。**2026-12-24 ui59：歌词关闭时**（`Prefs.showLyrics=false`）右侧歌词整块隐藏，封面 + 歌名 / 歌手 / 波形整组只水平平移到 **x=690、y 不变**（460ms `FastOutSlowIn`，layout `offset{}`），重新打开回到 x=80；动画期间始终单封面、无重影 |
| 封面 | **540×540 @ (80,212)**、圆角沿用 **16**（Xbox 实测圆角约 12–13，本轮未改；封面流共用）；无封面时用氛围色压暗底板 + 曲名首字 128px；**无阴影**（2026-12-20 深夜用户更正） |
| 曲名 | **30sp Bold**、行高 36、`#F4F2EC`；**ui52 起单行**（`maxLines = 1`、`softWrap = false`）：短歌名与波形整组在封面宽度内居中；总宽超过封面（540）时整组贴封面左缘（x=80）、排到封面右缘（x=620）后 **26px 渐隐并裁掉**，不换行、不显示省略号（Apple《My Boy Only Breaks His Favorite Toys》同款）；Text 盒顶 y=**756**（真机字形顶 **765**、H 765..786；Apple 765..786），统一行高 **40**（纯拉丁歌名 Text 盒仅 36，行内垂直居中 +2px，避免歌手行上跳）；歌名左侧有**动态波形框** |
| 波形框 | 共用 `ui/components/PlayingWaveform`（专辑当前播放行用 3 条 / 宽 3 / 间隔 2 / 高 2.8..19.6，ui46 高度 -30%）；本页 4 根竖条、宽 4、间隔 3、总宽 25；底边对齐歌名行底（`TITLE_WAVE_BOTTOM_INSET = 7`；ui52 真机波形底 788、歌名基线 786，比 Apple 的 786 低 2px，未改）；与歌名间距常量 16，**ui52 真机可见间距 19px（波形右缘 155 → 歌名左缘 174；Apple 19px）**；高度 **4 → 20**、只向上伸；**播放时**每根独立随机目标、180–360ms 平滑伸缩、启动错峰 45ms；**暂停 / 不播放** 160ms 收回并停在 4 个 **4×4** 小方块（截图定格态）；不做拾音；只在 25×20 Canvas 的绘制阶段读取动画值；时间推进用 `FramePacing.awaitNextFrame()`：**release 走 `withFrameNanos` 跟随 vsync（Choreographer 帧时钟）**，**debug / Robolectric 保留 16ms 定时兜底**（零延迟帧回调会灌满单测主循环导致卡死，不用 `Animatable` 逐帧驱动）；v21 只改帧节拍、不动波形视觉 |
| 歌手 | 30sp、行高 34、居中，颜色 = **底色每通道 + 113**（`PlayerColors.artistOn`；`#706156` 上 ≈ `#E1D2C7`）；空值显示「未知演唱者」；相对歌名行底上拉 **3px**（ui52；真机歌名降部底 → 歌手顶 8px，歌手 T 字形 800..821 与 Apple 完全重合，底距 129dp）。**纯拉丁歌手行 SF Pro 字重 500**（`latinWeightOverride = FontWeight(500)`，2026-12-20 晚用户指定；播放页标题 / 歌词仍 700） |
| 右列 | 权重 0.64；padding 左 92 / 右 **152**（ui52；旧 240）/ 上 376；歌词视口 x=783.2..1768、y=376..1080 |
| 歌词框 / 文字区 | 组件横向内边距 32 → 文字左缘 **815.2**、右边界 **1736**（ui52；旧 1648）；当前行 item 顶对齐视口顶 376；当前行字形顶 **436**、基线约 489；右对齐歌词 / 译文右缘真机 **1731–1732**（Apple 1732 = 94dp） |
| 歌词 | 基础 **74sp**、行高 **92**（必须 `LineHeightStyle(Trim.None)`，否则单行退回自然行高 87）、行块上下内边距 42；常规左对齐（对唱第二个 person agent 右对齐，见下一行）；颜色：已唱 / 当前填充 `#F4F2EC`。**纯拉丁行（英文）字号 ×1.05 = 77.7sp，字距 = 字号 ×0.05（约 3.885px）**（2026-12-20 晚按用户要求）；中文 / 混排仍 74sp、字距默认 |
| TTML / 对唱（ui51；ui52 修正计数） | 服务端候选里的 TTML 原文自动识别（`<p>` 行 / `<span>` 词字时间）；解析 `<ttm:agent>` 的 type 属性（person / group / other），对唱只统计 `type=person`（未声明 type 的旧样本按 person）：按时间顺序第一个出现的 person 左对齐、第二个右对齐，0 / 1 / 3 个以上 person 通栏；`group` / `other` 不计入、保持通栏（2 人 + 合唱时仍 v1 左 / v2 右）；译文取 `iTunesMetadata` 的 `zh-Hans`（与原文相同不显示），跟随行对齐；`x-bg` / `x-roman` 不进正文；只有行级时间的 TTML 走 `SyncedLine`，不左右分列 |
| 歌词填充 | 当前行已唱 `#F4F2EC`、未唱部分 **白 28%**；**有逐字时间轴时按字推进**（服务端 YRC/KRC 或在线源：网易云 YRC → 酷狗 KRC 兜底，见 §13；服务端只有行级 LRC 时 ui44 仍请求在线逐字源补齐）；只有行级 LRC 时退回 `SyncedLineText` 整句显示，且**非当前行主行也压到 28% 白**（2026-12-21 修「未播放行全白」错误高亮）；`SyncedLineText` 非当前行用**整行外层 `graphicsLayer` alpha = 0.28**（描边 + 填充颜色保持不透明），不能把半透明颜色分别传给两层 Text——否则在 `KaraokeLyricsView` 的 `LazyColumn` 里填充会被吞掉、只剩描边（2026-12-21 晚 ui43 修空心回归）；`SyncedLineText` 与逐字路径同版式 |
| 歌词加粗 | 只内嵌 Medium 一个字重 → 主行用**同色描边 + 填充**模拟 Bold：`LYRIC_STROKE_PX = 1.6f`（`StrokeJoin.Round`）；填充调用显式 `drawStyle = Fill`（否则复用缓存 TextPaint 会继承 STROKE，未开始唱的行变空心）；逐字 YRC 与 LRC 回落都加粗；译文 / 音译不加粗；LRC 回落两层文本同样遵守「不透明颜色 + 外层整层 alpha」规则（44.25） |
| 未唱行 | 整行（含描边 + 填充）画进一个 **28% 透明度离屏层**（`UnsungLayerPaint`），层内不透明；不再用「创建渐变里那条从未真机验证的常量遮罩分支」（真机曾出现整行全白）；**下一行、当前行未唱尾部、译文三者是同一个灰**（白 28%，在 `#706156` 上 ≈ `(151,136,125)` = 底色 + 39） |
| 非当前行 | 不再按「离当前行距离」逐级变暗（Xbox 下一行和未唱尾部一样亮），也不再把非当前行缩到 0.98；靠歌词区上下淡出收边 |
| 歌词辉光 | 逐字「弹一下」：每个字唱到时叠一层白色阴影（blur 10×进度、α 0.4，实时长 700ms），由同款组件绘制；`useBlurEffect=false`、`BlendMode.SrcOver` |
| 译文行 | 有译文时显示在当前行下方：**30sp / 行高 60**、白 28%、与主歌词间距 4px；必须 `Trim.None`；数据来自在线源 tlyric（按开始时间 ±1.5s 对齐）或 TTML `iTunesMetadata` 的 `zh-Hans`（按 `itunes:key` 对齐；与原文相同不显示） |
| 边缘遮罩 | 顶部 40px、底部 200px 渐变淡出，滚到底不硬切；**不隐藏已唱行**（`hidePlayedLines=false`）：已唱行随列表上滑出视口，由顶部淡出收边 |
| 切行滚动（2026-12-20 晚） | 滚动锚点 = **当前正在唱的行**（最后一条 `start ≤ 当前时间` 的行）：在线 YRC 的行末（`end`）常比下一行 `start` 早几百毫秒，这段空档保持上一行，等下一行真正 `start` 再滚（原实现在空档就跳到下一行，真机表现为上一行刚唱完就滚、下一行提前出现并重叠）；切行时整列 `animateScrollBy` **320ms `tween(FastOutSlowIn)`** 上卷一行，旧行仍可见、随列表一起滑出视口；**不再用**「瞬间 `scrollBy` + 每行独立 `springPlacement`」（各行刚度不同会互相追尾）；首次进入 / 拖动进度后重建为瞬时定位；长间奏（>5s）仍滚到下一行显示呼吸点 |
| 无歌词 | 左对齐垂直居中「纯音乐或暂无歌词」52sp、白 40%（加载中显示「歌词加载中」） |
| 封面阴影 | **无**（2026-12-20 深夜用户更正：播放页封面不要阴影；阴影需求在 §7 专辑详情页大封面，见 §7 封面行） |
| 控制条（ui53；2026-12-28 暂停常显；2026-12-30 44.62 队列页共用；44.67 进入播放页默认隐藏） | 默认展开（**仅预览 / 截图 / 测试直接使用 `PlayerScreen` 时 `chromeInitiallyVisible` 默认 true；44.67 真实应用入口 `AppRoot` 传 false → 从别的页面进入播放页默认隐藏控制栏，即使进入时已暂停也隐藏**）；**播放中** 5 秒无操作自动收起；**播放过之后暂停时底部控制条常显、不自动收起**（**进入播放页瞬间的暂停不自动展开**；恢复播放后重新按 5 秒计时，见 §8.2）；**播放页与队列页共用同一套**（队列页：播放中 5 秒自动收起、**收起后保留最后浏览位置、焦点回该卡（44.66，不再重置到当前曲）**；暂停常显；**进入队列页 / 暂停唤醒默认焦点在当前曲封面卡片（44.64）**；**44.65：封面卡片 ←/→ 直接收起控制栏（焦点留封面、浏览位置保留；圆钮行 ←/→ 不受影响）**；**44.66：圆钮行 5 颗 ↑ 回上次浏览的封面卡片（控制栏保持显示）；焦点在控制栏按返回先收控制栏并落该卡；焦点在封面卡片按返回直接退出（控制栏隐藏 + 根节点）**；翻译按钮渐隐、5 个圆钮位置不变）；播放过之后暂停时控制栏不自动收起，但 **←/→ / 返回仍可收起**（44.65；**44.67 起进入播放页瞬间的暂停不展开控制栏**）；**暂停态退出队列页时控制栏同样隐藏（44.66）**；**44.66 补充：队列页 OK 切歌缓冲瞬时暂停 2s 内不再拉出控制栏（`QUEUE_EXIT_PAUSE_SUPPRESS_MS`；44.67 保留）**整宽、高 300（栏顶 780）；左右内边距 80；渐变 `0 → #2B090D0C@38% → #A3090D0C`；圆钮行在上、进度条居中、胶囊在下；**暂停态在已播放时间右侧 16px 显示 28×28 暂停图标（纯显示、不参与焦点链，见「时间」行）** |
| 进度条（ui53；2026-12-30 暂停态整改） | 轨道高 14、圆角；未播放白 20%、已播放白 45%；**已播放条左端圆角、右端在 `playedX` 处直角裁断并紧贴拇指**（全宽圆角胶囊 + `clipRect(right = playedX)`，无圆头暗楔缝；进度 100% 时右端仍为轨道圆角）；**游标 3×16、白 80%**（`drawRoundRect` 圆角矩形，可见高度严格 16 = 轨道 14 + 上下各出 1px，中心仍在 `playedX`）；聚焦光晕 18×28、白 20%；x 80–1840、轨道 y=897..910（高 14）、中心 y=904 |
| 时间（ui53；2026-12-30 暂停态整改） | 26px、**白 92%**（已播放时间 / 剩余时间 / 暂停图标统一 `TIME_ALPHA=0.92`，用户确认 A）；**时间补零**：已播放 `00:52`、剩余 `-02:44`（`PlayerMath.formatTime` 为 `%02d:%02d`，`remainingTime` 复用）；已播放时间跟随游标居中并限制在轨道内；剩余时间右对齐；**暂停时在已播放时间右侧 16px 显示 28×28 白色暂停图标**（**28×28 预烘焙 alpha 蒙版**，1:1 绘制、运行时只 tint / alpha，见「图标」行；与 32px 时间行垂直居中；时间仍以拇指为中心、不为图标右移；x 夹在轨道右端内不出画；仅暂停显示，播放中即使控制条未收起也不显示；纯显示、不可聚焦 / 不可点击、`contentDescription=null`、`testTag("playerPausedBadge")`）；相对进度条行顶 56px（真机字形顶 927） |
| 圆钮行（ui53；ui62 更新；2026-12-30 44.62 六圆钮 + 播放模式） | 视觉 / 热区直径 70、间距 24；底色默认白 8%、收藏选中白 16%、播放模式 / 翻译 / 歌词选中白 31%、聚焦纯白；图标白 92% / 聚焦深色。**播放页 6 个**（x=1300..1370 / 1394..1464 / 1488..1558 / 1582..1652 / 1676..1746 / 1770..1840，y=797..867，右对齐 1840）：**翻译 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 音频增益**；**队列页翻译渐隐 220ms（不可聚焦；右对齐，其余 5 个仍在 1394..1770）**。**播放模式三选一互斥、始终亮一个**（默认列表循环，见「播放模式」行）：点亮 = 白 31% 圆底 + 白图标、未点亮 = 白 8% + 白图标、聚焦 = 纯白 + 深色图标；模式图标 34×34 预烘焙 alpha 蒙版。**翻译**开启未聚焦白 31% + 白图标、关闭白 8% + 白图标，聚焦（开 / 关）纯白 + 深色；**收藏**选中态白 16% + 实心星（未聚焦白 / 聚焦深色），不选中珊瑚色；增益不变 |
| 队列页默认焦点（44.64）；封面卡片 ←/→ 收起控制栏（44.65）；圆钮 ↑ / 返回 / 自动收起 / 退出（44.66） | 进入队列页后默认焦点在**当前播放歌曲的封面卡片**（`playerCoverRow`），底部控制栏仍显示；**暂停唤醒**（队列页控制栏因暂停出现）焦点同样回封面卡片；封面卡片 ←/→ 只移焦点不切歌、OK 确认（别的歌切歌并退出 / 当前曲只关列表）；**44.65：封面卡片 ←/→ 浏览时直接收起底部控制栏，焦点仍在封面卡片、浏览位置保留（不回当前曲）；控制栏隐藏时 ←/→ 行为不变；圆钮行 ←/→ 不受影响**；封面卡片 ↓：**控制栏可见 → 随机播放圆钮**（`shuffleFocus`），控制栏隐藏 → 唤出控制栏并落随机；**44.66：圆钮行 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）↑ → 回上次浏览的封面卡片（`browseIndex` 对应卡、控制栏保持显示；增益展开时 ↑ 仍调档位）；焦点在封面卡片按返回直接退出（控制栏隐藏 + 根节点）；焦点在控制栏按返回先收起控制栏并落上次浏览的卡片（不重置到当前曲），再按返回才退出；5s 自动收起保留最后浏览位置、焦点回该卡；封面卡片 OK 退出 / 队列按钮 OK 退出口径见 §8.2**；圆钮行 ↓ → 队列按钮、队列按钮 OK 退出（**控制栏显示 + 焦点队列按钮**）/ ↑ 回上次圆钮（不改为封面卡片）；翻译在队列页仍渐隐、歌词 tab / 进度条仍不可聚焦。暂停时控制栏不自动收起，但 ←/→ / 返回仍可收起；←/→ 收起后不会自动再出现（需 ↓ 唤回）；队列首 / 末卡片越界 ←/→ 同样收起；**暂停态退出队列页后播放页控制栏同样隐藏（44.66 已知边界）**；**44.66 补充：封面卡片 OK 切歌会先缓冲（`isPlaying` 瞬时 false），`confirmSelection` 后 2s 抑制窗口内不触发暂停常显、控制栏保持隐藏（`isPlaying` 回 true 立即清抑制；2s 定时兜底；窗口后真正暂停仍常显；若真正暂停恰在 2s 内且一直 false，不会自动补显示，需按键唤出）**。取代 44.62「进入队列页焦点在队列按钮」 |
| 收藏提示（44.63） | 播放页 / 队列页底部控制栏**收藏圆钮**触发；卡**右缘 1840**、顶 **58**、高 **110**、圆角 **28**；宽随文案自适应（20 + 72 + 20 + 副标题 23×字数 + 39；已收藏 **450** / 已取消收藏 **496** / 收藏失败 **289**）；标题 **25sp Bold**、副标题 **23sp Normal**、行高 **30**；卡底纯黑 **α0.37**、标题 α1、副标题 α0.50、图标 α0.90；图标 **72×72** 预烘焙 alpha 蒙版（`player_favorite_toast_add.png` / `player_favorite_toast_remove.png`，源素材 `播放页右上角收藏.png` / `播放页右上角取消收藏.png`，整体下移 2px 垂直居中）；自绘柔和投影（`BlurMaskFilter` blur 30 / alpha 0.20 / 下移 5 / 两侧内缩 8，挖掉卡外形避免压暗卡内）；标题 / 副标题带真机 MiSans 微调 offset（标题左 2 / 下 1，副标题上 2）；文案：收藏成功 实心星「已收藏」/「将为你推荐更多类似的内容。」、取消成功 划线星「已取消收藏」/「此内容已从你的个人收藏中移除。」、接口失败（星标回滚）划线星「收藏失败」/「请稍后重试。」（取消失败也写「收藏失败」）；点击后立即弹（乐观更新），失败把成功提示原位替换为失败提示；淡入 200 + 停留 1500 + 淡出 300 = **2000ms**（集中在 `FavoriteToastTiming`；44.63 初版 1700ms，`0c25267` 44.63 补充改为 2000ms；**后续 `bb7a66d` 改为 3000ms = 淡入 200 + 停留 2500 + 淡出 300（`HOLD_MS` 2500），最新测试包已含；3 秒版未做 agent 真机验证、3 秒时长未单独验证**），显示期间再触发旧提示 **120ms** 加速淡出后再淡入新提示；显示期间切歌 / 打开队列 / 队列返回 → 立即 300ms 淡出，离开播放页随 `PlayerScreen` 卸载；**只作用于播放页 / 队列页收藏圆钮**，底部圆钮（焦点白底 / 星标切换 / 焦点链）与其他收藏入口不变；实现 `ui/player/FavoriteToast.kt`（`FavoriteToastKind` / `FavoriteToast` / `FavoriteToastTiming` / `FavoriteToastMetrics` / `PlayerFavoriteToastHost`） |
| 播放模式（44.62） | `PlayMode { ListLoop, SingleLoop, Shuffle }`，**三选一互斥、默认 ListLoop、每次冷启动重置、不持久化**；点已点亮模式无反应（同模式 no-op）。**列表循环**：原顺序、`REPEAT_MODE_ALL`，末首回第一首；**单曲循环**：原顺序、`REPEAT_MODE_ONE`，播完重播当前曲；**随机**：`REPEAT_MODE_OFF`（末首播完停止），队列重排为「当前曲固定第 1 位 + 其余打乱」，队列页立即按新顺序显示。随机用 ExoPlayer `moveMediaItems` 原地重排（当前曲不中断、播放位置不变）；切回列表 / 单曲恢复 `originalQueue` 原顺序、当前曲回原位置。从随机再次点随机不重新打乱（同模式 no-op），从别的模式点随机才重新打乱。`playQueue(..., mode=)` 新队列同样应用模式并记录原顺序。**专辑页随机按钮统一**：当前曲在专辑内固定第 1 位、否则专辑第一首，其余打乱并 `mode=Shuffle`；切回列表循环恢复专辑原顺序。旧 `shuffle` / `repeatMode` / `toggleShuffle` / `cycleRepeat` / `RepeatMode` 已删除 |
| 歌词 / 队列胶囊（ui53；ui59 更新；44.62 队列页当前页） | 172×70 @ x=1668..1840 / y=960..1030，外底白 8%；大胶囊只是背景，内部**歌词 / 队列为两个独立焦点**。左「歌词」：播放页开启未聚焦块 72×62 白 31%（4px 内缩，含 28px 引用图标）、关闭时该块隐藏、仅保留白图标、聚焦白底 + 深色图标、OK 切换 `showLyrics`（持久化）；**队列页灰显（图标白 30%）、不可聚焦、不可点击**。右「队列」：播放页聚焦纯白 + 深色图标（32px），OK 打开队列封面流；**队列页为当前页——未聚焦也保持白 31% 泡泡（焦点离开到圆钮行仍亮），聚焦纯白 + 深色图标；队列页按 OK 退出队列页回播放页**；**44.66：封面卡片返回 / 选曲（或当前曲关列表）退出后焦点落播放页根节点、控制栏隐藏；队列 tab（队列按钮）OK 退出保持播放页控制栏显示 + 焦点队列按钮**（44.62～44.65 旧：关闭封面流 / 选曲退出 / 队列 tab OK 后焦点落回播放页队列按钮）。外底到屏幕底 50 |
| 图标（ui53；ui60 收藏实心星） | 翻译 A/文、收藏五角星、歌词引用气泡、队列列表：均从 352px 源图按 1080p 实际尺寸预烘焙 1:1 alpha 蒙版（42 / 30 / 28 / 32）；收藏另有 `player_favorite_filled.png` 30×30 实心星蒙版；增益为 Canvas 喇叭 34；**播放模式（44.62）**：`player_shuffle.png` / `player_repeat_all.png` / `player_repeat_one.png` 为 **34×34 预烘焙 alpha 蒙版**（RGB 纯白 + alpha、LANCZOS、`dilate=0`；加权覆盖 253.3 / 247.2 / 271.7；`_work/scale_player_icons.py` 已加 3 条，源素材未改；1:1 绘制、运行时仅 tint）；不再运行时缩放；**暂停图标（44.61；`180e718`）**：`player_pause_badge.png` 为 **28×28 预烘焙 alpha 蒙版**（RGBA、RGB 纯白 + alpha、889 bytes；源 alpha `MaxFilter(5)` 外扩 2px 补偿线宽后 LANCZOS 降采样；28dp 与 28px 1:1 绘制，运行时仅 `ColorFilter.tint(Color.White)` + `.alpha(0.92)`，不运行时缩放 352px 源图） |
| 增益面板（ui53） | 608 × 208、圆角 32、底 `#F21B1715`、白 10% 描边；右缘对齐 80（x=1232..1840），贴在增益按钮上方 24px（y≈565..773）；标题 26、档位值 28、20 段小格（高 18、间距 6、圆角 9）、提示 22 |
| 译文开关（ui53；ui62 样式） | 由翻译圆钮切换 `Prefs.showTranslation`（默认开、全局持久化）；只影响 `KaraokeLyricsView` 的 `showTranslation`，不重新请求 / 解析歌词；无译文曲目也显示按钮；开启未聚焦白 31% 圆底 + 白图标，关闭白 8% + 白图标，聚焦纯白 + 深色 |
| 歌词开关（ui59） | 由胶囊左侧歌词按钮切换 `Prefs.showLyrics`（默认开、全局持久化）；关闭时隐藏右侧歌词，左列水平平移到 x=690（见「左列」），不再有第二张封面 / 重影；歌词拉取与解析在 `Dispatchers.Default`（ui63） |
| 字体 | **全 App SF Pro**（`PlayerFontFamily` = `SfProFontFamily`；`wght` 轴：播放页 700、其他页 500）；中文 / CJK 走系统 fallback；中文歌词加 1.6px 描边，纯拉丁 SF Pro Bold 不叠描边；旧 PingFang + 1.06 拉伸已作废 |

### 8.2 交互与动效（遥控器）

| 场景 | 行为 |
| --- | --- |
| 任意键（控制条隐藏：播放中收起 / 44.67 进入播放页默认隐藏） | 只唤出控制条，**消费这次按键**（不切歌、不暂停）；**44.67：进入播放页时若已暂停，控制栏同样隐藏；第一下任意键仍只唤出并消费；唤出后因暂停态按暂停常显（不再 5s 收起，需返回关闭）**；播放过之后暂停时控制条常显，不经过此态 |
| OK（控制条可见、焦点在页面根节点） | 播放 / 暂停；消费随后的 KeyUp，避免「点」到刚获得焦点的按钮 |
| OK（焦点在某个控件上） | 交给控件自己处理 |
| ← / →（焦点在根节点） | 快退 / 快进 10 秒 |
| ← / →（焦点在进度条上） | 快退 / 快进 10 秒；按住连发 |
| ↑ / ↓（根节点） | **2026-12-24 ui54 起**：根 `↑` → 翻译、根 `↓` → 歌词 / 队列胶囊；**圆钮行（44.62）←/→：翻译 ↔ 随机播放 ↔ 列表循环 ↔ 单曲循环 ↔ 收藏 ↔ 增益**；圆钮 ↓ 到进度条；进度条 ↑ 回翻译、↓ 到歌词 tab；歌词 / 队列两个独立焦点，胶囊内 ←/→ 在二者间切换，↑ 回进度条；全部显式 `focusProperties`。**队列页（44.62；44.64 入口 / 封面卡片 ↓；44.65 ←/→；44.66 ↑ / 返回）**：**进入队列页 / 暂停唤醒默认焦点在当前曲封面卡片（控制栏可见）**；圆钮行 ←/→ 在随机 / 列表循环 / 单曲循环 / 收藏 / 增益间；**44.66：圆钮行 5 颗 ↑ → 上次浏览的封面卡片（`browseIndex` 对应卡；控制栏保持显示；增益展开时 ↑ 仍调档位）**；圆钮行 ↓ → 队列按钮；队列按钮 ↑ → 刚才离开的那颗圆钮（首次随机，`lastCircle`；**不改为封面卡片**）；**封面卡片 ↓：控制栏可见 → 随机播放圆钮；控制栏隐藏 → 唤出控制栏并落随机**；**44.65：封面卡片 ←/→ 浏览时直接收起控制栏（不归位、焦点留封面；控制栏隐藏时行为不变）；圆钮行 ←/→ 不收起控制栏**；进度条与歌词 tab 不可聚焦；**返回键见「返回键」行与 §8.3** |
| OK（歌词 tab 聚焦） | 切换 `showLyrics`（默认开、持久化）；关闭时右侧歌词隐藏、左列水平移到 x=690，重开回 x=80 |
| OK（队列 tab 聚焦） | **播放页**：打开全屏队列封面流；**队列页**：退出队列页回播放页（`closeQueueFlow`）；**44.66：队列 tab OK 退出保持播放页控制栏显示 + 焦点队列按钮；封面卡片返回 / OK 选曲（含当前曲关列表）则控制栏隐藏 + 焦点播放页根节点** |
| 播放模式圆钮（44.62） | OK 切换随机播放 / 列表循环 / 单曲循环；三选一互斥、点已点亮无反应；随机 = 当前曲第 1 位 + 其余打乱，切回列表 / 单曲恢复原顺序；播放页与队列页都生效；专辑页随机按钮共用同一模式入口 |
| 队列页控制栏（44.62；44.64；44.65） | 与播放页同一套控制栏；翻译渐隐、5 圆钮在 1394..1770；**进入队列页 / 暂停唤醒时控制栏保持显示、焦点在当前曲封面卡片（44.64）**；**44.65：封面卡片 ←/→ 浏览时直接收起控制栏（焦点留封面、浏览位置保留；圆钮行 ←/→ 不收起）**；**44.66：圆钮 ↑ 回上次浏览卡片、焦点在控制栏按返回先收控制栏落该卡、焦点在封面卡片按返回直接退出（隐藏控制栏 + 根节点）**；播放中 5 秒自动收起（**保留最后浏览位置、焦点回该卡（44.66）**；不再重置到当前曲 / 不再瞬时归位）、暂停不自动收起（但 ←/→ / 返回仍可收起；收起后不会自动再出现）；队列 tab 当前页泡泡；歌词 tab 灰且不可聚焦；进度条不可聚焦 |
| 队列页焦点链（44.62；44.64 入口 / 暂停唤醒；44.65 ←/→ 收起控制栏） | **进入队列页 / 暂停唤醒**：控制栏保持显示，默认焦点在**当前播放曲的封面卡片**（44.64 取代 44.62 的「焦点在队列按钮」）；队列按钮 ↑ → 随机播放（再 ↑ 撞墙）；圆钮行 ←/→ 在 5 个圆钮间；圆钮行 ↓ → 队列按钮；队列按钮 ↑ → 刚才离开的圆钮（`lastCircle`，首次为随机；进入队列页重置为随机）；**封面卡片 ↓：控制栏可见 → 随机播放圆钮；控制栏隐藏 → 唤出控制栏并落随机**；**44.65：封面卡片 ←/→ 浏览时直接收起控制栏，焦点仍在封面卡片、浏览位置保留（不归位到当前曲）；圆钮行 ←/→ 不受影响**；**44.66：圆钮行 5 颗 ↑ 回上次浏览的封面卡片（`browseIndex` 对应卡、控制栏保持显示；增益展开时 ↑ 仍调档位）；焦点在控制栏按返回先收控制栏、焦点落该卡；焦点在封面卡片按返回直接退出** |
| 队列页封面层（44.62；44.64 焦点时机扩展；44.65 ←/→ 收起控制栏） | **进入队列页 / 暂停唤醒 / 控制栏隐藏**时焦点都在封面行：←/→ 只移焦点不切歌；**44.65：控制栏可见时按 ←/→ 同时直接收起底部控制栏（焦点留封面、浏览位置保留；控制栏隐藏时行为不变；首末卡片越界也收起）**；OK 别的歌切歌并退出回播放页 / 当前曲只关列表回播放页（**44.66：退出后播放页控制栏隐藏、焦点根节点**）；**↓：控制栏可见 → 随机播放圆钮；控制栏隐藏 → 显示控制栏、焦点落随机**；↑ 无动作；**44.66：返回直接回播放页（控制栏可见或隐藏都一样；封面飞回、控制栏同步淡出、焦点根节点）** |
| 进度条点击 | 按点击位置跳转（模拟器鼠标/触摸调试用） |
| 增益面板打开时 | ←/→ 逐级调节 0–20 dB（1 级 = 1 dB），↑ / ↓ 或返回收起面板；焦点始终留在增益按钮上 |
| 翻译圆钮 | OK 切换译文显示；开启未聚焦白 31% + 白图标、关闭白 8% + 白图标，聚焦纯白 + 深色；不重新请求或解析歌词 |
| 收藏圆钮 | 选中态白 16% 底 + 实心星（未聚焦白 / 聚焦深色）；失败时本地星标回滚；**2026-12-30 44.63 起播放页 / 队列页按下时同时触发右上角收藏提示（见「收藏提示（44.63）」行）；底部圆形收藏钮本身（焦点白底、星标切换、焦点链）不变** |
| 收藏提示（44.63） | 点击后**立即**弹（乐观更新）；成功 / 取消成功 / 接口失败分别显示「已收藏」「已取消收藏」「收藏失败」（副标题见 §8.1）；失败时把已显示的成功提示替换为失败提示（取消失败也写「收藏失败」）；显示期间再触发 → 旧提示 120ms 加速淡出，完全消失后再淡入新提示；显示期间**切歌 / 打开队列 / 从队列返回播放页** → 立即开始 300ms 淡出；**离开 / 关闭播放页** → 随 `PlayerScreen` 卸载消失（不在上一页继续画）；**只作用于播放页 / 队列页收藏圆钮**，专辑整张收藏、「喜爱歌曲」移除等其他入口仍走原底部 toast；提示卡不可聚焦、不参与焦点链 |
| 自动收起 | **播放中**最后交互后 5 秒自动收起（**播放页与队列页相同**；**队列页收起后保留最后浏览位置、焦点回该卡（44.66；不再重置到当前曲 / 不再瞬时归位）**）；任意按键 / 焦点移动重置计时；**播放过之后暂停时控制条常显、不自动收起**（进入播放页瞬间的暂停不展开；恢复播放后重新按 5 秒计时；**44.67**）；增益胶囊仍 3 秒自动收回（暂停时也只收回胶囊，不隐藏底部控制条） |
| 返回键 | 分层：增益面板 → **队列页（44.66）**：焦点在封面卡片（控制栏可见或隐藏）→ **直接退出队列页回播放页**（封面飞回、控制栏同步淡出、播放页控制栏隐藏 + 焦点根节点）；焦点在控制栏（圆钮 / 队列按钮）→ **先收起控制栏、焦点回上次浏览的卡片**（不重置到当前曲），仍在队列页，再按返回才退出 → **播放页**（播放中收起控制条；**44.67 进入播放页默认隐藏控制栏，首下返回同样直接关闭播放页**；播放过之后暂停时控制条常显、按返回直接关闭播放页；**进入瞬间的暂停控制栏隐藏，按返回直接关闭播放页**）→ 关闭播放页；**队列页暂停时**：焦点在控制栏按返回仍先收起控制栏（暂停只保证不自动收起）；焦点在封面卡片则直接退出（退出后控制栏隐藏）；播放页暂停按返回仍直接退出。见 §8.3 |
| 歌词填充 | 行号只在变化时写状态；填充比例在绘制相读取，逐帧推进不重组 |
| 位置曲线 | 250ms 快照锚点 + 逐帧外推（`SmoothPosition` 走 `FramePacing.awaitNextFrame()`：**release 每 vsync 用 `withFrameNanos`**；**debug / Robolectric 走 16ms 定时兜底**；暂停不跑帧循环、恢复重新起锚），歌词与进度游标共用同一条位置曲线 |
| 路由 | **单屏**：播放页打开时下层页面退出组合树，同一时刻只有播放页持有焦点节点；**2026-12-24 ui61 起进入 / 关闭均为瞬时切换**（去掉 `AnimatedVisibility(fadeIn/fadeOut)`），下层页面卸载的同一帧即画完整播放页，不再露出整屏 `#272727` |

> **2026-12-28 暂停控制条最终语义**（`b0fb185` / `b6bbbe5`）：暂停（含进入播放页时尚未播放）时底部控制条常显、不自动收起；恢复播放后重新按 5 秒自动收起；增益胶囊仍 3 秒自动收回（暂停时也只收回胶囊、不隐藏控制条）；暂停时按返回**直接关闭播放页**，播放中按返回仍先收起控制条。离线回归 `PlayerPauseChromeTest` 当时 2 例（`pausedChromeShowsImmediatelyAndStaysVisible` / `resumeRestoresFiveSecondAutoHide`，后者保留；前者 44.67 改写为 `pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible`）；真机 2026-12-28 验证（暂停 10s 仍显示、恢复 5s 后收起、暂停按返回回首页），证据 `_work/apk/verify-pause/`；见 `qa-device` 44.53。
> **2026-12-30 44.67 修订（`31f0ab2`）**：暂停常显改为「**播放过之后**再暂停」才触发（`pauseRevealArmed` 初值取进入时 `isPlaying`；进入瞬间的暂停不再自动展开，进入时已暂停则控制栏默认隐藏）；同时真实应用入口 `AppRoot` 传 `chromeInitiallyVisible = false`，从别的页面进入播放页默认隐藏控制栏、第一下任意键只唤出并消费（`PlayerScreen` 默认值仍 true 供预览 / 截图 / 测试）。离线回归 `PlayerPauseChromeTest` 4→**6**（`pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible` / `pausedEntryStaysHiddenUntilFirstDirectionDown` / `playingEntryStartsWithChromeHiddenUntilFirstKey` / `resumeRestoresFiveSecondAutoHide` / 暂停图标 2 例）；**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；见 `qa-device` 44.67。
> **2026-12-30 暂停图标语义**：仅 `!isPlaying` 时在已播放时间右侧 16px 显示 28×28 暂停图标（纯显示、不进入焦点链、`contentDescription=null`）；播放中即使控制条未收起也不显示；时间补零与 92% 亮度见 §8.1「时间」行；暂停图标为 28×28 预烘焙 alpha 蒙版（`180e718`，见 §8.1「图标」行）。离线回归 `PlayerPauseChromeTest`（44.61 时 4 例；44.67 起共 6 例；暂停图标 2 例 `pausedBadgeShowsOnlyWhilePaused` / `timeLabelsAreZeroPadded` + 控制条 4 例）；真机 0:52 与播放态证据见 `qa-device` 44.61。
> **2026-12-30 播放模式 / 队列页控制栏语义（44.62）**：`PlayMode { ListLoop, SingleLoop, Shuffle }` 三选一互斥、默认列表循环、每次冷启动重置；随机 = 当前曲第 1 位 + 其余打乱、`repeatMode=OFF`（末首播完停止），切回恢复 `originalQueue` 原顺序；队列页显示同一套控制栏（翻译渐隐、5 圆钮、队列 tab 当前页、歌词 / 进度条不可聚焦、5s 自动收起 / 暂停常显、封面层 ↓ 唤出 / OK 确认；**队列页返回 / 收起 / 圆钮 ↑ / 退出等随后由 44.64 / 44.65 / 44.66 补丁改写，见下**）；专辑页随机按钮统一。离线回归 `PlayModeQueueTest` 20 例 + `PlayerModesUiTest` 9 例（44.64 起 10 例、44.66 起 13 例）；真机证据见 `qa-device` 44.62 / `_work/player-play-modes-2026-12-30/verify/`。

> **2026-12-30 队列页默认焦点语义（44.64，`001b5d2`）**：进入队列页后默认焦点在当前播放歌曲的封面卡片（控制栏仍显示）；暂停唤醒（队列页控制栏因暂停出现）焦点同样回封面卡片；封面卡片 ←/→ 只移焦点不切歌、OK 确认；封面卡片 ↓：控制栏可见 → 随机播放圆钮，控制栏隐藏 → 唤出控制栏并落随机播放；队列按钮仍可经圆钮行 ↓ 到达、OK 退出、↑ 回上次圆钮；翻译仍渐隐、歌词 tab / 进度条不可聚焦、返回分层 / 5s 自动收起 / 暂停常显不变（**44.65 / 44.66 已改写其中队列页 ←/→、圆钮 ↑、返回、自动收起与退出语义，见下**）。离线回归 `PlayerModesUiTest` 10 例（44.66 起 13 例；+`enterQueuePageFocusesCurrentCoverWithControlsVisible`）；**用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent 截图 / 测量）**；agent 证据仅安装 + AOT + 启动停在首页。
>
> **2026-12-30 队列页封面卡片 ←/→ 收起控制栏语义（44.65，`dc710c1`）**：控制栏可见时在封面卡片按 ←/→ → 浏览相邻封面（不切歌）并**直接收起底部控制栏**；焦点仍在封面卡片、浏览位置保留（`snapScroll=false`，不重置 `browseIndex`）；控制栏隐藏时 ←/→ 行为不变；圆钮行 ←/→ 不受影响；OK 确认切歌不变。`PlayerCoverFlow(onMove)` 收起分支只判断 `controlsVisible`、未额外判断 `coverFlowVisible`。暂停时控制栏不自动收起，但 ←/→ / 返回仍可手动收起；←/→ 收起后不会自动再出现（需 ↓ 唤回）；队列首 / 末卡片越界 ←/→ 同样收起。`PlayerModesUiTest` 10 例（扩展断言）；**新行为未经 agent 真机按键验证；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中，44.66 已获用户口述确认无问题）**；agent 证据仅安装 + AOT + 冷启动停在首页（`_work/queue-arrow-hide-2026-12-30/verify/10-installed-home.png`）。**44.66 起 `onMove` 收起条件收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`；返回收起 / 自动收起不再归位当前曲，圆钮 ↑ 回卡片、卡片返回直退（见下）**。

> **2026-12-30 队列页圆钮 ↑ / 返回 / 自动收起 / 退出语义（44.66，`fa17a0e`）**：圆钮行 5 颗（随机 / 列表循环 / 单曲循环 / 收藏 / 增益收起态）↑ → 回上次浏览的封面卡片（`browseIndex` 对应卡；控制栏保持显示；增益展开时 ↑ 仍调档位）；队列按钮 ↑ 仍回上次圆钮。返回：焦点在封面卡片（控制栏可见或隐藏）→ 直接退出回播放页（封面沿原路飞回 `FLOW_EXIT_MS=460ms`、控制栏同步淡出 `CHROME_FADE_OUT_MS=350ms`；落播放页控制栏隐藏、焦点 `player-root`）；焦点在控制栏（圆钮 / 队列按钮）→ 先收起控制栏、焦点回上次浏览卡片（不重置到当前曲），仍在队列页，再按返回才退出。5s 自动收起保留最后浏览位置、焦点回该卡；封面卡片 OK（切歌 / 当前曲关列表）退出后控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 焦点队列按钮。暂停态退出同样隐藏控制栏（`LaunchedEffect(state.isPlaying)` 不会在退出瞬间重新拉起）。模式切换重排队列仍回当前曲。离线回归 `PlayerModesUiTest` 14 例（44.66 13 例 + 补充 1 例）；**44.66 功能用户已实测并反馈「OK 切歌后控制栏没立刻隐藏」（已由 `ac224fe` 修复）；用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；Robolectric 下 clickable-only 圆钮 / 队列按钮不能持焦，圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证；agent 证据仅安装 + AOT + 冷启动停在首页（`_work/queue-nav-2026-12-30/verify/10-installed-home.png`）。
>
> **2026-12-30 队列页 OK 切歌缓冲瞬时暂停抑制（44.66 补充，`ac224fe`）**：队列页封面卡片 OK 切歌（`confirmSelection`）→ `seekTo` 新曲并重新缓冲，ExoPlayer 先报 `isPlaying=false` 后恢复 `true`；旧实现在这段瞬时暂停触发「暂停常显」，把刚随封面落位隐藏的播放页控制栏重新拉出（用户 2026-12-30 实测反馈）。现 `confirmSelection` 置 `suppressPauseReveal=true`，`QUEUE_EXIT_PAUSE_SUPPRESS_MS=2000L` 窗口内 `LaunchedEffect(state.isPlaying)` 的 `!isPlaying` 分支不展开控制栏；`isPlaying` 回 `true` 立即清抑制，另 `LaunchedEffect(suppressPauseReveal)` 2s 定时兜底；窗口后真正暂停仍常显。**已知边界**：若真正暂停恰发生在这 2s 内且随后一直 `false`，控制栏不会自动补显示（需任意键唤出）。离线回归 `PlayerModesUiTest` 14 例（新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`）；**修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 证据仅安装 + AOT + 冷启动停在首页（`_work/queue-nav-fix-2026-12-30/verify/10-installed-home.png`）。**44.67 保留该 `suppressPauseReveal` 逻辑，并与新增的 `pauseRevealArmed` 共同决定暂停是否展开控制栏**。
>
> **2026-12-30 收藏提示语义（44.63）**：点击收藏圆钮即弹（乐观更新），接口失败把成功提示替换为失败提示；2000ms = 淡入 200 + 停留 1500 + 淡出 300（44.63 初版 1700ms，`0c25267` 44.63 补充；**后续 `bb7a66d` 改为 3000ms = 200 + 2500 + 300，`HOLD_MS` 2500，最新测试包已含；3 秒版未做 agent 真机验证、3 秒时长未单独验证**），重复触发旧提示 120ms 加速淡出，时间常量集中在 `FavoriteToastTiming`；提示期间切歌 / 打开队列 / 队列返回 → 立即 300ms 淡出，离开播放页随 `PlayerScreen` 卸载；只作用于播放页 / 队列页收藏圆钮，底部圆钮与其他收藏入口不变。离线回归 `FavoriteToastUiTest` 6 + `FavoriteToastTimingTest` 2 + `FavoriteToastViewModelTest` 3；真机证据见 `qa-device` 44.63 / `_work/player-favorite-toast-2026-12-30/verify/`。

### 8.3 队列封面流（✅）

| 元素 | 数值 |
| --- | --- |
| 封面 | 基准 **540 × 540**、**圆角 16**（与主封面同一常量 `PlayerMetrics.COVER_SIZE` / `COVER_RADIUS`）；**聚焦封面 1.09×**（`FLOW_FOCUS_SCALE`，540→588.6；只放大封面，文字不缩放）；**所有槽宽固定 540、间距固定 16**（不再随焦点变宽；`animateScrollToItem` 的目标 offset 稳定）；视觉展开由全局焦点进度派生：左侧项平移 -24 / 聚焦项 0 / 右侧项 +24，相邻视觉间隙恒约 **15.7px**；首/末留白 = (1920 − 540) / 2 = **690** |
| 封面顶 | **177.12**（= 0.414 × 1080 − 540 / 2；旧 583 时为 155）；聚焦放大后顶边约 **153**（上探 24px，`clipExtra` 预留裁剪余量） |
| 顶部标题 | 队列来源名（首页卡片 / 歌单名 / 专辑名）；来源没有固定名（资料库歌曲 / 搜索结果 / 歌手页）时显示当前曲专辑名，随切歌变；再回退当前歌手。30px / 行高 34、颜色 = 底色 + 113、居中、距顶 58（= 0.0725 × 1080 − 20） |
| 标签 | 曲名 **30 Bold / 行高 36**、居中、最多 2 行；聚焦卡第二行 `歌手  —  专辑名`，未聚焦卡只显示歌手（专辑缺失回退只显示歌手）；第二行 **30 / 行高 34**、颜色 = 底色 + 113；封面 → 标签 8、曲名 → 第二行 2；聚焦卡文字整体下移 `(scale − 1) × 540 / 2 ≈ 24px`；与播放页左列逐项一致（退场交叉淡化） |
| 入场 | ① 0–520ms：只有当前曲封面从播放页原位平移到屏幕中央；② 520–820ms：其余封面渐显；③ 820–1040ms：其余歌曲标签渐显 |
| 退场 | 其余封面 / 标签 160–200ms 淡出，当前封面 460ms（`FLOW_EXIT_MS`）沿原路飞回原位 |
| 退场内容交接 | **飞行的封面未落位前，左列封面与整屏内容保持全暗**：内容 `>95%`、封面 `>98.5%` 退场进度才渐显，避免「还没飞到、目标位置就提前出现封面」的重影 |
| 交互 | ←/→ 浏览（列表滚动居中）；**44.65：控制栏可见时 ←/→ 浏览同时直接收起底部控制栏（焦点留封面、浏览位置保留；控制栏隐藏时行为不变；圆钮行 ←/→ 不受影响）**；OK 切歌并退出（**44.66：退出后播放页控制栏隐藏、焦点根节点**）；**返回（44.66）**：焦点在封面卡片 → 直接回播放页；焦点在控制栏 → 先收起控制栏、焦点回上次浏览的卡片，再按返回才退出；见下 |
| 返回 · 控制栏可见（44.62～44.65 旧；44.66 已改） | 旧口径：**只收起控制栏**，不退出队列页、不切歌；焦点落当前播放曲封面，封面流瞬时定位回当前曲（`snapScroll`）；暂停时也按此收起（暂停只保证不自动收起）。**44.66 起**：焦点在控制栏（圆钮 / 队列按钮）→ 收起控制栏、焦点回**上次浏览的卡片**（`browseIndex` 保留，不再归位当前曲），仍在队列页；再按返回才退出 |
| 返回 · 焦点在封面卡片（44.66） | **直接退出队列页回播放页**（控制栏可见或隐藏都一样）：封面沿原路飞回左列（460ms）、控制栏同步淡出（350ms）；落到播放页时控制栏隐藏、焦点播放页根节点（`player-root`）；翻到别的歌也一样直接退出、不切歌 |
| 返回 · 控制栏隐藏（44.62～44.65 旧；44.66 已改） | 旧口径：**直接回播放页**（封面沿原路飞回左列，焦点回播放页队列按钮）。**44.66 起焦点回播放页根节点、控制栏隐藏**；队列按钮 OK 退出才回队列按钮 |
| 队列按钮 OK 退出（44.62；44.66 保持） | 播放页控制栏显示 + 焦点回队列按钮（`returnFocusToQueue`）；44.66 起这是唯一回队列按钮的退出路径 |
| OK 选曲 | **一次即退出**并切到该曲（封面从中央飞回左列）；**44.66：退出后播放页控制栏隐藏、焦点根节点**；**44.66 补充：切歌后 2s 抑制缓冲瞬时暂停，控制栏不会在封面落位时被「暂停常显」重新拉出**。注意：切歌是异步的，不能让 OK 复用返回的归位判断，否则会误判成「翻到了别的歌」而只归位不退出；44.62 起队列页返回也已改为直接退出（不再两段式），OK 仍保持一次退出 |
| 归位定位 | 用**瞬时定位**（不是动画滚动）：动画期间会吞掉方向键，用户会以为「第一下没反应」。定位后再读真实布局补偿一次，保证目标项居中；补偿方向与 `animateScrollBy` 同号（delta>0 表示项偏右，正 `scrollBy` 把内容左移拉回中心）。ui81 起同一帧还会把 `focusPosition`（缩放 + 平移）`snapTo` 到目标，避免槽位已居中、视觉仍偏 24px 再滑回 |
| 左右翻页 / 回弹修复（2026-12-26 ui79，历史；ui81 起槽宽固定） | 用户左右翻用 `animateScrollToItem(target)` 单段滚到居中。**槽宽若跟着焦点 spring 动画**，目标项 offset 会从约 604 变到 556，`animateScrollToItem` 先按旧 offset 动画、末尾再 `snapToItem(target, 0)`，观感就是到位后回弹 40～48px；现把槽宽改为按最终焦点态立即到位（视觉封面缩放仍走 spring），目标项 offset 稳定，动画终点与 snap 一致；末尾按真实布局的差额补偿正常为 0。`PlayerQueueFlowTest` 逐帧检查向右只能从正 offset 单调到 0、向左只能从负 offset 单调到 0 |
| 左切首帧回弹修复（2026-12-26 ui80，历史；ui81 已删除 reanchor） | 槽宽固定后仍有一个 24px 反向：向左切歌时新目标在左、旧焦点在右且为 LazyList 滚动锚点，目标槽 540→588 使旧焦点被顶右，列表为保持锚点自动 scroll +48，目标/旧焦点先向左退 24px 再回来（快速连按每按一次都插一次）。`PlayerCoverFlow` 在重组 apply 阶段用 `SideEffect` 在 layout 前重锚：**仅 `newFocus < oldFocus`** 时锚点设到新目标、物理 scroll 保持不变（目标与旧焦点中心各向行进方向 +24px，外围可见项 0 位移）；右切、返回键归位（`snapScroll`）与 \|Δ\|>6 的整段跳转不走预锚定。`PlayerQueueReboundGuardTest` 按键驱动逐帧断言：首帧目标/旧焦点只前进≤24px、外围 \|Δ\|≤1、全程不反向/不越中、连按中间步必须推进、final raw=0 |
| 队列几何 / 重叠与卡顿修复（2026-12-26，ui81 测试包） | 固定槽 540 + 间距 16 + `focusPosition` 单一 spring：旧实现「槽宽先到位、缩放走 spring」使旧聚焦封面在缩回前就压到反方向邻封面约 8.3px（快速连按最多 ~32.6px）；ui80 的重锚 / 等取消协程还让每按多一帧并保留 24px 首帧跳变。现由同一焦点进度派生平移与缩放，任意 i 的间隙恒 ≈15.7px；平移与标签下移用 `graphicsLayer`（不重排、不重录），删除 `reanchorBeforeFocusChange` / `waitForScrollCancelRef`；`snapScroll` 时滚动、缩放、平移同帧到位；方向键事件预取前进方向 2 张封面。`PlayerQueueReboundGuardTest` 断言槽宽恒 540、首帧不反向、目标单调 / 精确居中；`PlayerQueueOverlapTest` 真实渲染扫 y=260，断言段宽 ≤610、停稳间隙 12–20；单测 170 例 = 168 通过 + 2 跳过 |
| 当前项 / 标签 | 标签立即显示；其余项标签随第三段渐显。正在播放卡（无论是否聚焦）歌名前有波形；聚焦卡标题白、其余卡标题与歌手行同灰（120ms 过渡）；当前曲与聚焦曲可不同 |
| 焦点（44.62；44.64 入口 / 暂停唤醒；44.65 ←/→ 收起控制栏；44.66 圆钮 ↑ / 返回 / 退出） | **进入队列页 / 暂停唤醒（控制栏已显示）焦点在当前播放曲的封面卡片**（44.64 取代 44.62 的「焦点在队列按钮」）；控制栏隐藏（自动收起 / 返回收起）后焦点在封面行**上次浏览的卡片**（44.66 起不归位当前曲）；**44.65：控制栏可见时按 ←/→ 直接收起控制栏，焦点仍在封面卡片、浏览位置保留（不归位到当前曲；圆钮行 ←/→ 不受影响）**；**44.66：圆钮行 5 颗 ↑ → 回上次浏览的封面卡片（控制栏保持显示；增益展开时 ↑ 仍调档位）**；**封面卡片 ↓：控制栏可见 → 随机播放圆钮；控制栏隐藏 → 唤出控制栏并落随机**；关闭队列页后**：封面卡片返回 / OK 选曲（含当前曲关列表）→ 控制栏隐藏、焦点播放页根节点（44.66）；队列按钮 OK → 控制栏显示、焦点播放页队列按钮（44.62）**；封面层 ↑ 不进入控制栏 / 根节点；退场动画期间不把焦点抢回封面行 |
| **返回键接收（历史 + 现状）** | 该行是 `focusable()` 的：焦点在它上面时 BACK **不会冒泡**到播放页外层 `BackHandler`（旧实现：外层完全收不到事件、日志也干净），因此 `PlayerCoverFlow` 的 `onPreviewKeyEvent` 显式处理 `Key.Back`（`onBack`）与方向 / OK。2026-12-30 起队列页返回由 `PlayerScreen` 根节点 `onPreviewKeyEvent` 统一分层；**44.66：焦点在封面卡片（控制栏可见或隐藏）→ 直接退出（`exitQueueToPlayer`）；焦点在控制栏（圆钮 / 队列按钮）→ 先收起控制栏、焦点回上次浏览的卡片（`hideQueueControls`），再按返回才退出**；封面行 `onBack` = `exitQueueToPlayer`（兜底）；两条路径都不再出现「第一下返回没反应、要按两下」。**44.64 起进入队列页时控制栏可见但焦点在封面卡片，44.66 起按返回直接退出（不再先收控制栏）** |

## 9. 正在播放 · 空态页（没有歌曲播放时，v7 ✅，真机逐项 ≤2px）

> 来源：`am素材/没有歌曲播放时的“正在播放”页/…png`（1920×1080 截图；文件是 JPEG 扩名，比对前先转成真 PNG 放 `_work/refs_empty/`）。
> 实现：`ui/screens/NowPlayingEmptyScreen.kt`；音符资源 `res/drawable-nodpi/nowplaying_note.png`（从参考图 1:1 抠出的透明 PNG，225×277）。
> 入口：顶栏「正在播放」——**有歌**时进全屏播放页（§8）；**没有歌**时显示本页（覆盖页，返回键回首页）。

### 9.1 版式

| 元素 | 数值 |
| --- | --- |
| 页面底色 | `#282829`（`Palette.Bg`，与首页一致） |
| 占位板 | **664 × 664**、圆角 14、填充 `#1A1A1A`；x 628–1291（水平居中，中心 x = 960）、y 213–876 |
| 音符 | 225 × 277，在板内居中（板内偏移 219 / 193），色 `#2F2F2F`；按 1:1 像素摆放、不缩放 |
| 文字 | 无（整页没有任何文字） |
| 顶栏 | 与其它页面同一套（§3）；进入后焦点落在「正在播放」（白色胶囊，与参考同态） |

### 9.2 真机实测（1920×1080，与参考逐项对比）

| 元素 | 参考 | 本项目真机 | 偏差 |
| --- | --- | --- | --- |
| 占位板 | x 628–1291 / y 213–876（664×664） | x 628–1291 / y 213–876（664×664） | 0 |
| 音符 | x 847–1071 / y 406–682（225×277） | x 848–1072 / y 408–683（225×276） | ≤2 |
| 板填充 | `#1A1A1A` | `#1A1A1A` | 0 |
| 音符颜色 | `#2F2F2F` | `#2F2F2F` | 0 |
| 页面底色 | `#28282A`（JPEG） | `#282829`（`Palette.Bg`） | 1 级 |

> 离屏截图（Robolectric）与真机的位置差 ≤1px；参考图检测到的板底边 881 是 JPEG 振铃，实际是 876。

### 9.3 路由与按键

- 顶栏「正在播放」：`player.current == null` → 本页；否则直接打开全屏播放页（旧行为，不变）。
- 旧行为（弹「暂无正在播放的歌曲」并回首页）已删除。
- 页面本身没有可聚焦控件，焦点停在顶栏；返回键由 `AppRoot` 的 `BackHandler` 关闭覆盖页。

## 10. 设置页（✅）

| 元素 | 数值 |
| --- | --- |
| 头像 | 540×540 @ (260,247)：描边圆环（线宽 30）+ 头/肩剪影，色 `#3A3A3C` |
| 列表 | x=1080、宽 760、首行顶 190 |
| 行 | 高 66、圆角 33、行距 14、底色 `#2E2E30`、聚焦 `#4A4A4C` |
| 行文字 | 标签 28 Medium、值 25 `#B8B8BA`、右侧箭头 20 |
| 分组标题 | 26 `#8E8E90`，与上一行间距 48 |
| 行序 | **账户**（分组标题「账户」+ 行「账户」）/ **通用**（关于 / 退出登录）/ **实验室**（分组标题「实验室」+ 行「实验室」→ 弹出实验室面板）。2026-11-24 精简：删掉语言 / 访问限制 / 辅助功能 / 控制器提示 / 重设播放统计 / 帮助 / 歌词分组 |
| 实验室面板 | 遮罩 `#B3000000`；面板宽 820、圆角 28、底 `#F21C1C1E`、内边距 40/36；标题 40 Bold + 说明 22 `#8E8E90`；开关行宽 740、高 88、圆角 18、底 `#2A2A2C`（聚焦 `#3A3A3C`），右侧 74×38 胶囊开关（开 `#34C759`）；**返回键关闭**；两条占位开关（卡片聚焦动效 2.0 / 歌词平滑滚动），仅内存状态、暂无实际作用 |
| 焦点（2026-11-27 改） | **进设置页即把焦点放到第一行「账户」**（`LaunchedEffect` 延时 60ms 请求，压过 `PageWithNav` 的顶栏聚焦）；顶栏「设置」按 ↓ 同样进「账户」；四行（账户 / 关于 / 退出登录 / 实验室）用**显式 up/down 链**：账户 ↑ 回顶栏「设置」、其余行 ↑ 回上一行，↓ 依次向下（不再依赖几何搜索，修掉「关于 ↑ 跑到顶栏主页」与「从内容按返回不生效」）；**返回 = 内容 → 顶栏「设置」→ 首页**（第 ②/③ 层由 `PageWithNav` / `AppRoot` 处理）；实验室面板关闭后焦点回到「实验室」行 |

## 11. 登录页（v6 ✅，飞牛官方版式，真机逐项 ≤2px）

> 来源：`am素材/登录页/登录页.png`（2047×1152 截图，按 ×0.938 换算到 1920×1080 基准）。
> 实现：`ui/screens/LoginScreen.kt`；Logo 资源 `res/drawable-nodpi/login_logo.png`（从参考图抠出的透明 PNG）。
> 入口：**首次启动**（无 token）直接进登录页；**顶栏设置按钮 → 设置页「账户」** 打开同一页（覆盖页，返回键回设置页）；
> 登录成功统一回首页；退出登录也回到这里。

### 11.1 版式

| 元素 | 数值 |
| --- | --- |
| 页面底色 | `#050505`（参考图实测接近纯黑） |
| 内容列 | 宽 **1114**，水平居中；顶部到 Logo 74；整列竖向可滚动（1080 高下正好放下，底部余 52） |
| Logo | `login_logo.png` 89×85 居中（红底音符，透明背景） |
| 标题 | 「登录」56 Bold `#FFFFFF` |
| 副标题 | 「请使用你的 NAS 账号登录」32 `#D5D2D0` |
| 字段标签 | 32 `#E6E2E2`（行高槽 32）；标签槽 → 输入框 12 |
| 输入框 | 高 88、圆角 10、填充 `#191919 → #202020` 竖向渐变、描边 2 `#4A4748`、聚焦描边 6 `#FC384C`；文字 40 `#F2F0EE`；左右内边距 32 |
| 全宽字段 | 宽 1004（NAS 地址 / 密码），右侧 22 间距 + 88 圆钮 |
| 双列字段 | 各 545、列距 23（账号 / 安全码；保持登录 / HTTPS） |
| 圆形动作钮 | 88×88、底 `#262425`、描边 2 / 6 同上；图标 44（时钟 / 眼睛） |
| 复选方框 | 48×48、圆角 10；选中底 `#FC384C` + 白色圆头勾；未选描边 2 `#454344`；方框 → 文字 24；行左内边距 28 |
| 复选框文字 | 32 SemiBold `#FFFFFF` |
| 状态行 | 32 `#C9C7C6`；出错 `#FC384C`；HTTPS 勾选时为空 |
| 登录钮 | 高 88 胶囊、底 `#FC384C`、文字 36 Bold 白；聚焦加 4 白描边；「正在登录」时置灰 `#2A2829` |
| 历史浮层 | 宽 1200、圆角 16、底 `#191919`；行高 96；焦点描边同上 |
| 字体 | 全 App **SF Pro 500**（登录页非播放页；中文系统 fallback）；文字行盒用固定槽位（见 11.4），不依赖字体自然行高 |

### 11.2 真机实测（1920×1080，与参考逐项对比）

墨迹行（文字实际着墨范围）：

| 元素 | 参考（换算后） | 本项目真机 | 偏差 |
| --- | --- | --- | --- |
| Logo | x 922–1009 / y 74–158 | x 917–1003 / y 76–158 | 水平居中（参考自带 5px 右偏） |
| 标题「登录」 | x 906–1013 / y 197–249 | x 905–1012 / y 195–247 | ≤2 |
| 副标题 | x 772–1148 / y 277–307 | x 777–1140 / y 276–305 | ≤2 |
| 「NAS 地址」标签 | x 406–535 / y 372–400 | x 405–536 / y 370–399 | ≤2 |
| 「账号 / 安全码」标签 | y 514–544 | y 511–540 | ≤3 |
| 「密码」标签 | y 654–683 | y 653–681 | ≤2 |
| 状态行 | y 895–925 | y 892–921 | ≤3 |

面板（输入框 / 复选框行 / 登录钮的可见范围）：

| 元素 | 参考 | 本项目 | 偏差 |
| --- | --- | --- | --- |
| 地址框（聚焦态） | y 420–495 | y 420–495 | 0 |
| 账号 / 安全码 框 | y 558–639 | y 557–640 | ≤1 |
| 密码框 | y 698–779 | y 698–781 | ≤2 |
| 保持登录 / HTTPS 行 | y 795–879 | y 795–878 | ≤1 |
| 登录钮 | x 403–1517 / y 939–1027 | x 403–1516 / y 938–1025 | ≤2 |

### 11.3 交互（遥控器）

| 场景 | 行为 |
| --- | --- |
| 初始焦点 | 没有上次服务器 → 地址框；有 → 账号框（进页后重试 4 次，兼容焦点晚一帧就绪） |
| 字段（未编辑） | 只读；OK/回车进入编辑并唤起输入法 |
| 编辑中 | 方向键先结束编辑，再把焦点交给目标控件；返回键退出编辑（字段自己消费 BACK） |
| 焦点链 | 地址 → ↓ 账号 → → 安全码 → ↓ 密码 → → 显示密码 → ↓ 保持登录 → → HTTPS → ↓ 登录；历史钮 ← 地址；↑ 反向 |
| 登录钮 | **始终满色可点**（参考图空表单也是红钮）；缺项时点下在状态行提示「请填写 …」；请求中显示「正在登录」 |
| 失败 | 状态行转强调色并显示错误（如「账号或密码错误」「无法连接服务器：…」） |
| 历史钮 | 打开登录历史浮层；选中一条填入服务器/账号；「清除所有历史记录」清空（最多存 5 条）；返回键关闭浮层 |
| HTTPS 开关 | 勾选后按 https 拼接、隐去「未加密」提示；同时作废「已保存密码」 |
| 返回 | 从设置进来的：回到设置页；首次启动的：交给系统（退出应用） |

### 11.4 行盒：固定槽位（避免字体度量把整页撑高）

登录页每个文字块都套一个**固定高度的槽位**（标题 56 / 正文 32），文字用
`wrapContentHeight(Alignment.CenterVertically, unbounded = true)` 在槽内居中排版——
版式高度只由槽位决定，不依赖字体自然行高；2026-12-20 晚起全 App 主字体用 SF Pro（中文系统 fallback），槽位策略不变，换字体只会让墨迹在槽内上下浮动 ≤1px。
（背景：早期系统 Noto Sans CJK 的自然行盒约 **1.47em**（32sp → 47px），比参考图行距高；上一版用 `lineHeight = 字号` 想压紧，但在本机被字体度量覆盖，整页曾下坠 90px、登录钮被挤出屏幕。Robolectric 离屏截图与真机截图的行位置差 ≤3px，说明槽位做法在不同字体下都成立。）

### 11.5 NAS 地址与默认值

| 规则 | 说明 |
| --- | --- |
| 默认协议 | `http`（勾 HTTPS 或输入里自带 `https://` 时用 https；输入里写明的 scheme 优先） |
| 默认端口 | **5666**（飞牛音乐服务默认端口）：只填 `192.168.1.100` 即按 `http://192.168.1.100:5666` 连接 |
| 手填端口 | 以手填为准：`192.168.1.100:8080` → `http://192.168.1.100:8080`（不会被 5666 覆盖） |
| 表单显示 | 默认端口不显示（`http://h:5666` → `h`，`http://h:8080` → `h:8080`） |
| 容错 | 前后空格、结尾 `/`、误贴的 `/music` 或 `/music/api/v1` 尾巴都会被去掉 |
| 保持登录 | 复选框**默认勾选**（首启、从设置进入、退出登录后都默认勾选） |
| 实现 | `data/ServerAddress.kt`（提交与会话恢复共用同一套规则；单测 `ServerAddressTest` 8 例） |

### 11.6 与参考的差异

| 项 | 说明 |
| --- | --- |
| FNID | 参考的「NAS 地址或 FNID」在本项目只支持 NAS 地址（FNID 解析未实现，见 roadmap），标签为「NAS 地址」 |
| 安全码 | 已接入 `x-access-code`，但本环境服务端未启用，按「未验证」对待 |
| Logo 位置 | 按槽位水平居中；参考图 Logo 墨迹中心比屏幕中心右偏约 5px（参考资源自带内边距） |
| 未聚焦输入框高度 | 参考实测约 86，本项目统一 88（与聚焦态同高，避免聚焦瞬间跳动） |

## 11.9 性能约定（2026-12-02 更新，E02 / E04 后的硬规矩）

> **前提**：目标电视（小米 S Mini LED 85" 2024）出厂设了 `debug.hwui.render_dirty_regions=false`，
> 即**关闭 HWUI 局部重绘**。因此任何大范围的绘制变化都会退化成「整窗重新录制 + 重传纹理」。
> 下面每一条都是在这台机器上实测踩出来的。

| 规则 | 说明 |
| --- | --- |
| **封面必须显式给两级尺寸** | `Cover(FnHttp.coverUrl(id, N), ..., targetPx = N)`：`N` 是**取图**尺寸，`targetPx` 是**解码**尺寸。只给 URL 不给 `targetPx` 等于按原图解码——艺人网格 289 张、专辑网格 417 张时直接把帧率打到 8fps |
| 网格 / 列表封面按格子尺寸取图 | 320 格 → 320；56 行封面 → 200 取图 + 160 解码；播放页大图才用 900/原图 |
| `MutableInteractionSource` 必须 `remember` | 卡片在网格里会被反复重组，组合里直接 new 会成为滚动时的隐藏开销 |
| 长页面用 `LazyColumn` / `LazyRow` | 整页 `verticalScroll` 会把所有分区一次性组合；横向列表超过约 6 项改用 `LazyRow` |
| `LazyRow` 需自己处理焦点跟随 | 它不像 `Row+horizontalScroll` 会自动滚入视野，要在 `onFocusChanged` 里 `animateScrollToItem(index)` |
| **不要叠满屏半透明覆盖层** | 铺满 1920×1080 的半透明渐变/蒙层，在这台机器上每帧都要重新合成，单层 20~30ms。暗化/氛围色请**烘焙进不透明底色**（参考 `BlurredBackdrop`） |
| **避免实时 `blur()` / `RenderEffect`** | 会生成离屏图层并每帧重算；`graphicsLayer` 隔离、降低模糊分辨率都无效。用预生成的氛围色/渐变代替 |
| **大面积多层阴影先烘焙成位图** | `drawBehind` 里每帧重放几十个半透明圆角矩形 / 渐变，会整窗重新录制并把 GPU 打满。专辑封面 CSS 5 层阴影（4×8 步 = 32 个）与曲目胶囊（5×8 步 = 40 个）在 ui45 前每帧 `drawRoundRect`，曲目换行 p50 46ms（叠上封面阴影 101ms）；改为 `buildCssShadowImage` 一次性烘成 `ImageBitmap` + 每帧 `drawImage` 后回到 16–18ms。新增复杂阴影 / 装饰时照此办理（`AlbumScreen.kt` 的 `CssShadowImage`） |
| **封面 `targetPx` 一个都不能漏** | 改完 `Cover` 相关代码后全文搜 `coverUrl(`，逐个确认都带 `targetPx`（E04 只修了两处网格，漏了歌手页横排，代价是 90ms/帧） |

实测基线（1920×1080，release + AOT）：

| 页面 | 修复前 | 修复后 |
| --- | --- | --- |
| 艺人网格 | 69.05% / 125ms | **12.17% / 16ms** |
| 歌手详情页（上下滚动） | 67.12% / 81ms | **17.8% / 19ms** |
| 歌手页「代表专辑」左右移动 | 100% / 109ms | **19.6% / 15ms** |
| 专辑详情页（上下滚动） | 53.85% / 53ms | **15.4% / 20ms** |
| 专辑详情页（头部按钮移动，ui45 阴影预烘焙后） | 100% / 69ms | **30% / 16ms（legacy 0%）** |
| 专辑详情页（曲目聚焦换行，ui45 阴影预烘焙后） | 100% / 101ms（含封面阴影；仅剩胶囊阴影时 46ms） | **1.05% / 18ms（legacy 0%）** |
| 首页横向移动 | 0% / 10ms | 9.26% / 16ms |

> **真机掉帧先排除电视系统侧（2026-12-26 补记）**：若播放页实测约 **52fps**（帧间隔呈 `6×16.7ms + 1×33.3ms` 的固定节奏）且 App 侧没有明显重负载，**先查电视 `com.miui.hybrid.tv`（快应用服务框架）是否残留完全透明悬浮窗**（实测 520×200）。该悬浮窗在顶层会让飞牛音乐全屏层在 SurfaceFlinger 中从 HWC `DEVICE` 降为 `CLIENT`（GPU）合成；这是**电视系统侧陷阱，不是 App 绘制问题**。`adb shell am force-stop com.miui.hybrid.tv` 后全屏层恢复 `DEVICE`、播放页回到 **60.2fps / jank 0.17–0.33%**（官方 0.1.2 的 `delay(16)` 版本同样 60.1fps）——**vsync 不是达到 60fps 的必要条件**；不要为了帧率用 `pm disable-user` 永久禁用该包（快应用功能会失效）。另：**不要为了性能改歌词辉光 / 模糊 / 逐字效果**（用户明确要求，属核心美观）。上表性能基线为当时环境 / 代码下的历史实测，保留不动；本轮详情见 [`qa-device` 44.47](./qa-device.md) 与 [`handoff-session-lyric-vsync-2026-12-26.md`](../.dsh-handoff/handoff-session-lyric-vsync-2026-12-26.md)。

## 12. 焦点与动效

| 场景 | 参数 |
| --- | --- |
| 卡片聚焦 | 大卡 1.13、方卡 1.12、其余网格卡 1.06（`GridAlbumCard` 默认参数）；**资料库网格（艺人圆形卡 / 专辑 / 最近添加 / 播放列表）1.15：只放大头像 / 封面；名字 / 标题 / 歌手不缩放并随图下移 24px（`spring(damping 0.75, stiffness 700)`；艺人 2026-12-19 按参考素材实测，专辑 / 最近添加 / 播放列表 2026-12-19 与艺人页统一）** |
| 资料库焦点滚动 / 顶部渐隐（五节，2026-12-19；2026-12-21 缓动定稿） | `LocalBringIntoViewSpec` = `LibraryFocusScrollSpec`：锚点比例 `LIB_FOCUS_ANCHOR_RATIO = 0.5`（焦点项顶对齐滚动视口中线，**y=606**，视口 132..1080）；首排 / 排序钮被顶夹回 0（艺人 / 专辑 / 最近添加 / 播放列表首排 313、歌曲首行 305）；详情返回还原位置时不再滚动（原位置首卡完整可见）。**换排动画 = `tween(300ms, CubicBezierEasing(0.4, 1, 0, 1))`（2026-12-21 经 `_work_tv/album-scroll-animation-lab.html` 调参定稿；连按时 Compose 用新目标取消旧动画、不吞键）**；`prefetchCoverRows` 在焦点回调里提前预取下一排封面（IO 后台，不进组合）。滚动视口顶 132 硬裁 + 132..168 36px 背景色竖向渐变（`LibraryTopFade`：`Brush.verticalGradient(Palette.Bg → 透明)`，`drawBehind` 单矩形，不建离屏层、不做模糊；只盖右侧内容列 x≥370）；不随滚动改透明度。**专辑 / 最近添加 / 播放列表**（表头 `album-header` / `recent-header` / `playlist-header`）与歌曲页表头均为容器第 0 项、随内容上滚；五节共用常量 `LIB_COLUMNS=4 / LIB_VIEWPORT_TOP=132 / LIB_CONTENT_TOP=207 / LIB_FOCUS_ANCHOR_RATIO=0.5 / LIB_FOCUS_ANCHOR=606 / LIB_FADE_HEIGHT=36`、`ALBUM_ROW0_TOP=313 / PLAYLIST_ROW0_TOP=313`、`scrollLibraryRowToAnchor(state, gridIndex, row, row0Top)`（详情返回兜底：`scrollToItem` → `withFrameNanos` → `scrollBy`，不用负偏移）；左栏深滚 → / OK 统一走 `enterTick` 先回顶再聚焦首卡（全部 5 节；`canEnterFocus = { railHasFocus 或 forceEnter }` 守卫 + 失焦/←/切分区清零，离开左栏只消费不抢焦点） |
| 专辑页两段式滚动（2026-12-20） | `LocalBringIntoViewSpec` = `AlbumFocusScrollSpec`：曲目行（109）/ 顶部按钮 / 歌手链接 → 锚点 = `headerHeight + 2×109`（**750 / 641**）；前 3 首被夹回 0，第 4 首起每 ↓ 一行滚 109；曲目行单独滚动上限 = 阈值（`infoBottom − 1080`）+ 1px 探出（有「更多」时；无「更多」= 阈值；阈值 0 的短专辑不设上限）；「更多」卡片（焦点节点 488 > 200）走卡片锚点 **390**、不受上限；封面独立 Box 在 layout 阶段读 `scrollPx`，偏移 = `max(0, scrollPx − 阈值)`；终态 封面底 204 / 信息块顶 329 / 标题块顶 469 / 卡片顶 560（底部留白 32）；动画 `tween(180, FastOutSlowIn)`（原 300ms）；「更多」横排 `MoreRowBringIntoViewSpec` 同为 180ms、仅超出左右 80px 安全边距时最小滚动；从播放页返回的还原窗口 `scrollEnabled=false` |
| 打开专辑过渡页（2026-12-20；2026-12-24 ui64 延时；2026-12-26 v24 压暗、v25 与详情页同色；2026-12-28 v26 改色相簇取色） | 仅 `AppViewModel.openAlbum`（从列表点开）置位 `albumSplash`；背景与专辑详情页**完全同源**：都取 `FnHttp.coverUrl(coverId, COVER_URL_SIZE=1000)`、都用 `CoverLoader` 的 `COVER_TARGET_PX=740` 解码、都走 `ArtworkTone.albumBackdropColor(bitmap)`（**2026-12-28 v26 色相簇取色**：32×32 采样、15° 色相 × 3 明度档聚合、去白 / 黑 / 灰、彩色候选加权、保留选中色相压暗，灰阶 / 强彩像素不足 4% 用中性兜底 `#5C5853`；**v24 / v25 的「主色 / 亮部平均 → 混 55% `#6B5646`、S 0.16–0.30 / V 0.28–0.36、兜底 `#574A3E`」已作废**），并用同一个 `albumBackdropBrush`（顶部原色、底部暗 10% 的纵向渐变）；过渡页 `tint` 直接存最终底色，不再二次压暗；摘要封面 id 与详情不一致时用详情封面重算；居中专辑名 72sp Bold 白（最多 2 行、带淡投影）；时间轴（`FastOutSlowIn` ease-in-out）：标题 260ms 淡入 → 完整展示满 1.0s → 标题 500ms 淡出（1.0–1.5s）→ 标题淡到一半（1.25s）背景 350ms 淡出（1.25–1.6s）→ 1.6s 移除；标称 1.6s，电视 `animator_duration_scale=0.5` 实测 `shownAt` → 移除约 1.456s；详情未就绪则保持，**5s 兜底**强制走同一淡出；返回 / 进入播放页立即清除；纯展示层，无可聚焦节点、不消费按键；`back()` / `PlayerReturn` 不触发；盖在页面 / 播放页 / 弹窗之上、toast 之下；**真机视觉复验未找到记录**（仅 `AlbumBackdropColorTest` 9 例，见 §13 / `qa-device` 44.52） |
| 歌手页焦点 / 滚动 / 背景（2026-12-28） | 纵向：焦点进入代表专辑时直接动画到最终锚点（第二行歌曲顶 ≈15，代表专辑标题 + 600 高卡完整可见），上翻无回弹；焦点回歌曲排行滚回顶部。横向：歌曲列 / 专辑卡用 `artistRevealDelta`「刚好露出」保左右 80；代表专辑 60 左边距放在 `horizontalScroll` 外层；不再用 `animateScrollToItem` 对齐（会吃边距）。背景：固定整屏写真；焦点进入代表专辑及以下 600ms 交叉淡入预模糊压暗底图（320px、两遍盒式模糊半径 8、RGB ×0.30，纯 CPU 预烘焙、不用 `RenderEffect`）；焦点离开（回歌曲排行 / 顶部圆钮）立即开始 600ms 淡回清晰、与回顶滚动同时进行（本机 0.5 缩放实际约 300ms）；`ArtistFocusScrollSpec` 屏蔽默认 bringIntoView。详见 §6 |
| 资料库歌曲行聚焦 | 白色胶囊只盖封面右侧文字区、整行左右各外扩 24、标题左移 21、时长右移 24；150ms `FastOutSlowIn`；无封面播放三角 |
| 焦点放大预留 | 大卡行上下各 38、方卡行上下各 26（`horizontalScroll` 容器内部），行后间距相应收为 22 / 34（视觉间距仍 60）；这样放大后的卡片不会被行容器裁掉、也不压住上面的分区标题 |
| 圆形/胶囊按钮 | 1.05–1.08 |
| 导航胶囊 | 颜色 140ms；**焦点滑块**：240ms `tween(FastOutSlowIn)` 平移 left + 宽度过渡（宽度随目标项内容宽度动态变），离开导航栏时 140ms 淡出 |
| ↑ 回导航栏 | **上一行元素要能按 ↑ 回到导航栏**，且落点应是「当前页那一项」：首页大卡行所有卡片的 `up` 显式指向「主页」；二级页内容首个可聚焦元素的 `up` 指向 `LocalNavUpFocus`（= 当前页的导航项 requester）。不要依赖几何搜索——从横向滚动容器里往覆盖层上找焦点不可靠 |
| 资料库焦点模型 | 左栏 5 项**焦点即切换**右侧内容（`onFocusChanged` 里 `onSelect`）；右栏首项显式挂 `firstCardFocus`、左栏 `right` 指向它，→ 一定进当前节内容；**左栏内 ↑/↓ 就是上一项 / 下一项**（只有首项「最近添加」按 ↑ 回导航栏「资料库」）；顶栏按 ↓ 进左栏首项（`LocalPageFocus`）；**焦点在顶栏时左栏不显示当前节胶囊**（`LocalNavHasFocus`，立即切换），避免与顶栏白色焦点气泡形成两个高亮；**深滚后 → / OK 先回顶再聚焦首卡**（`enterTick`，见 §5.1）；**卡片上下文菜单关闭**（返回键 / 点空白 / toast）回顶并聚焦首卡（`forceEnter=true; enterTick++`） |
| 按 ← 回左栏 | 内容首列（歌曲列表为每一行）`left` **显式指向该节左栏项**，不靠几何搜索——否则艺人页的 ← 会按坐标落到「歌曲」；网格二～四列保持「← 到左边一张卡」 |
| 返回键分层（资料库） | 内容 → 所属左栏项 → 顶栏「资料库」 → 关资料库回首页（最后一层归 `AppRoot`）。页面根节点用 `onPreviewKeyEvent` 消费 `Key.Back`（连同之后的 KeyUp）；菜单打开时返回只关菜单，并回顶把焦点还给该节首张卡（2026-12-19 晚续：`forceEnter=true; enterTick++`，深滚时首卡不在组合树也不丢焦点）。**不要用 `BackHandler`**：菜单浮层拿到焦点后 BACK 不走 `OnBackPressed`（实测） |
| 导航栏显隐 | 滚动 > 40px 淡出；聚焦时淡入。**焦点回到顶栏时页面先 `animateScrollTo(0)` 归位（卡片回初始位置），归位过程中顶栏不淡入**（`returningToTop`），归位完成才显示——顶栏不会浮在已经滚上去的卡片上 |
| 播放页控制条 | 播放中 500ms 淡入 / 350ms 淡出；收起时焦点归还页面根节点；**播放过之后暂停时底部控制条常显、不自动收起**（2026-12-28；**44.67 起进入播放页瞬间的暂停不展开**），暂停按返回直接关闭播放页，恢复播放后重新按 5 秒计时；**44.67 从别的页面进入播放页默认隐藏控制栏**（`AppRoot` 传 `chromeInitiallyVisible=false`；首下任意键只唤出并消费；队列按钮 OK 返回播放页仍显示控制栏 + 焦点队列按钮）；增益胶囊仍 3 秒自动收回 |
| 收藏提示（44.63） | 播放页 / 队列页右上角提示卡**不可聚焦、不参与焦点链**；点击收藏圆钮后立即淡入 200ms + 停留 1500ms + 淡出 300ms（总 2000ms，`FavoriteToastTiming`；**后续 `bb7a66d` 改为 200 + 2500 + 300 = 3000ms，最新测试包已含；3 秒版未做 agent 真机验证、3 秒时长未单独验证**）；显示期间再触发 → 旧提示 120ms 加速淡出后再淡入新提示；切歌 / 打开队列 / 队列返回 → 立即 300ms 淡出；离开播放页随 `PlayerScreen` 卸载；只作用于播放页 / 队列页收藏圆钮 |
| 播放页焦点图（44.62；队列页 44.64 / 44.65） | 根节点 ↑→ 翻译、↓→ 歌词/队列胶囊；圆钮行 ←/→ 翻译 ↔ 随机 ↔ 列表循环 ↔ 单曲循环 ↔ 收藏 ↔ 增益；圆钮 ↓ 到进度条；进度条 ↑ 回翻译、↓ 到歌词；歌词 / 队列胶囊内 ←/→ 互切、↑ 回进度条；**队列页（44.64；44.65 ←/→ 收起控制栏；44.66 圆钮 ↑ / 返回）**：进入 / 暂停唤醒焦点在当前曲封面卡片（控制栏可见）；**封面卡片 ←/→ → 浏览相邻封面并直接收起控制栏（焦点留封面、浏览位置保留）**；封面卡片 ↓（控制栏可见）→ 随机播放圆钮，↓（控制栏隐藏）→ 控制栏（焦点随机）、↑ = Cancel；**44.66：圆钮行 5 颗 ↑ → 上次浏览的封面卡片（控制栏保持显示；增益展开时 ↑ 仍调档位）**；圆钮行 ←/→ 在随机 / 列表循环 / 单曲循环 / 收藏 / 增益间；圆钮 ↓ → 队列按钮；队列按钮 ↑ → 上次离开的圆钮（首次随机）；**返回：封面卡片焦点 → 直接退出；控制栏焦点 → 先收起控制栏并落上次浏览卡片**；歌词 tab、进度条不可聚焦；全部用显式 `focusProperties`（满屏根节点下几何搜索不可靠，与首页 BUG-02 同类） |
| 封面流 | 基准封面 540、间距 16、**所有槽宽固定 540**、首末留白 690、封面顶 177.12（聚焦顶 ≈153）；全局焦点位置 `focusPosition` 走 `spring(damping 0.75, stiffness 700)`，由它统一派生视觉缩放（1→1.09）与整项平移（左 -24 / 聚焦 0 / 右 +24），相邻间隙恒 ≈15.7px；平移 / 标签下移走 `graphicsLayer`；520ms 当前封面平移 + 300ms 其余封面渐显 + 220ms 标签渐显；退场 160–200ms 淡出、当前封面 460ms（`FLOW_EXIT_MS`）飞回；左右翻页单段滚动居中、不回弹；`snapScroll` 时滚动与焦点几何同帧瞬时归位；方向键预取前进方向 2 张封面（ui81） |
| 初始焦点 | 首页落在「主页」胶囊；**资料库 / 新发现都落在顶栏对应项**（滑块留在当前页，按 ↓ 才进内容——进入页面时内容不自动抢焦点）；专辑页落在「播放」钮（从播放页返回时由 `PlayerReturn` 还原点播行）；歌手页落在播放钮；播放页落在整页根节点（←/→ 直接可快进；**44.67 起控制栏默认隐藏，任意键先唤出并消费**）；正在播放空态页落在顶栏「正在播放」；登录页落在地址框（没有上次服务器时）或账号框；搜索页落在输入框 |
| 搜索页焦点 | 输入框是 `AndroidView` 里的 `EditText`（非 Compose 焦点节点）：**↓ 必须由 `EditText.setOnKeyListener` 显式截键**送到结果首卡，否则按键冒泡回 Compose、按几何搜索落到输入框正下方**中间那张卡**；结果行上下留 24 / 10 余量，聚焦放大 1.12× 不压分区标题 |
| 登录页焦点链 | 地址 ↓ 账号 → 安全码 ↓ 密码 → 显示密码 ↓ 保持登录 → HTTPS ↓ 登录；历史钮 ← 地址（与参考一致，全部用显式 `focusProperties`） |
| 焦点实现 | 统一用 `Modifier.onFocusChanged` 驱动视觉；容器监听子项焦点要用 `hasFocus`（`isFocused` 在父节点恒为 false） |
| 分区吸附 | 焦点进入某行后延迟 80ms 再滚到 `标题y − 299`，避开 Compose 自带 bringIntoView |
| 播放页位置 | 250ms 快照锚点 + 逐帧外推：**release 每 vsync 用 `withFrameNanos`**（`FramePacing.awaitNextFrame()`，暂停不跑帧循环、恢复重新起锚）；**debug / Robolectric 走 16ms 定时兜底**；消费方在绘制 / 摆放相读取，避免逐帧重组 |

## 13. 与参考图的已知偏差

| 项 | 说明 |
| --- | --- |
| Launcher / 多任务图标（2026-12-19） | **不使用自适应图标**：小米电视多任务界面会按约 12px 圆角块裁切自适应图标，背景铺满画布时白边圆角块外会露出四个黑角（改透明背景也会被垫黑底）。改用自带圆角的 `mipmap-*/ic_launcher.png`（原素材 `图标.png` 128→2× 尺寸 96/144/192/288/384，圆角约 21%~24%）；多任务实测 180×180 / 圆角约 43px，与「设置 / 相册」观感一致。详见 `qa-device` 阶段三十九 |
| 导航宽度 | 参考为 6 项（含视频/广播），本项目按要求删为 4 项并改为居中，横向坐标不再对标 |
| 导航图标着色 | 素材给了「未选中 / 被选中」两张同形状位图（搜索 `#8A8A8C→#000000`、设置 `#888888→#E6E6E6`）。参考图里聚焦态（`#E6E6E6` 白胶囊）的图标是黑色、选中态（`#3B3B3D` 深灰胶囊）是白色，而「设置被选中」是 `#E6E6E6`（落在白胶囊上会看不见）——因此位图只提供轮廓，颜色按状态用 `ColorFilter` 着色（常态用素材原色，选中白 `#FFFFFF`，聚焦 `#161616`），与文字项的 140ms 换色同步 |
| 图标墨迹位置 | 素材画布 120、墨迹居中（搜索 12–108 / 设置 8–112），按墨迹 35 / 40 反算画布 43 / 46；参考图同一枚图标的实测墨迹也是 35 / 40 |
| 资料库「最近添加 / 播放列表」（2026-12-19 晚续已统一） | 旧偏差（旧版式：固定网格、无表头、无顶部渐隐、1.06× 整卡放大）已由阶段四十二消除：两页改为与专辑页同款滚动模型 + 顶部渐隐（首排 313 / 焦点行 606 / 封面 1.15×），无排序钮；行距 = 卡片高 + 40 |
| 播放列表多行未真机实测（2026-12-19 晚续） | 当前曲库只有 1 个歌单，多行滚动 / 渐隐 / 详情返回未在真机实测（用户确认不需要测）；行距 = 卡高约 372 + 40 ≈ 412 为公式推导，与最近添加 / 专辑共用同一套代码与 `scrollLibraryRowToAnchor` helper |
| 最近添加行距 448 / 470（2026-12-19 晚续） | 行距 = 卡片高 + 40 的自然结果：1 行标题卡高 408 → 448，2 行卡高 430 → 470（实测第二排封面顶 761）；与专辑页同一公式 |
| 上下文菜单关闭回到顶部并聚焦首卡（2026-12-19 晚续） | 此前深滚后首卡不在组合树，`firstCardFocus.requestFocus()` 静默失败 → 关闭菜单后焦点悬空；现统一回顶并聚焦首卡（与「菜单关闭回到首卡」既有约定一致，但会丢失滚动位置，有意） |
| 菜单背景 | 菜单仍是半透明纯色 + 蒙层，没有真实毛玻璃模糊（播放页背景 2026-12-20 已改为封面取色纯色，不再有渐变 / 模糊封面层） |
| 歌手页「代表专辑」 | 参考有两张卡；当前最多两张（陶喆固定《黑色柳丁》《I'm O.K.》，其它歌手按编辑手记哈希取 0–2 张）；只有一张时第二张位置留空；0 张时整块不渲染（标题、间距一起省掉） |
| 歌手页版式（2026-12-28 重做） | 旧版「最新发行 560×265 / 歌曲排行 580×124 的 2×2 / 热门歌曲 565×124」与参考已不对应，已整体移除；现行 = 标题行（三圆 68）→ 歌曲排行（14 首、列优先 2 行横向滚动、槽 560×112、聚焦绘制 610×122）→ 代表专辑（1210×600）→ 专辑（320 横排），见 §6。旧「最新发行 / 热门歌曲 / 2×2 / 遮罩随内容滚动（f1d1484）」均不再适用 |
| 音乐视频 / 其他版本 | 资料库与歌手页入口均已删（资料库 2026-11-27 改版；歌手页 2026-12-28 改版移除「最新发行」「热门歌曲」「音乐视频」），无视频功能；专辑页的「其他版本」「音乐视频」按用户确认不做（2026-12-20），底部恢复「更多{歌手}的作品」 |
| 字体（2026-12-20 晚最终） | **所有文本 = SF Pro**（`res/font/sf_pro.ttf` 可变字体，`wght` 轴：播放页 700、其他页 500；根级 `LocalTextStyle` + 显式 `TextStyle` + 搜索框 / 弹窗 `EditText`）；已移除内嵌 PingFang；**SF Pro 无 CJK，中文由系统 fallback 渲染**；中文歌词 1.6px 描边、纯拉丁不叠描边；不再做 1.06 拉伸 |
| 英文拉伸（已取消，2026-12-20 晚） | 旧版 1.06× 水平拉伸（`StretchedText` / `StretchLatinLayout`）已停用，改用真实 SF Pro 后按原宽度绘制；中文 / CJK 由系统 fallback 渲染，不拉伸 |
| 歌词逐字填充 | **2026-12-21 晚 ui44 起：混合方案 C（服务端逐字优先 + 行级 LRC 由在线逐字补齐）**——`/lyric/list` 的 `data.preferred` 优先（否则 source 优先级 2 外挂 lrc > 1 内嵌标签/云端 > 3/4）；按内容自动识别 YRC / KRC / LRC（`OnlineLyrics.parseAnyLyrics`），标签里的 LRC 合并同时间戳「原词 + 译文」，YRC 兼容「词时间相对行首」（首词 start < 行 start 时加行 start）。**服务端候选本身带逐字时间轴（YRC/KRC）→ 直接使用服务端且不再请求在线源**；**服务端只有行级 LRC → 仍请求在线逐字源**（网易云 YRC → 酷狗 KRC 兜底），拿到逐字就升级替换以保留逐字填充 + 逐词辉光；两边都只有行级 LRC 时保留服务端 LRC。服务端完全没有歌词时用在线源：网易云 YRC 优先；**网易云没有 YRC 时用酷狗 KRC 兜底**（2026-12-21，针对 Taylor Swift 的 TTPD / The Life of a Showgirl 等新专辑）；两者都没有时用网易云行级 LRC + tlyric。在线源匹配依赖标题/歌手/时长（阈值 5 分），同名翻唱可能匹配到别的版本；**带 `(feat. …)` 的曲名会先去掉括号再搜**（否则网易云只搜到卡拉 OK 版、丢译文）。译文来自在线源：**YRC 路径优先用 `ytlrc`（与 YRC 行时间对齐），缺失才退回 `tlyric`；KRC / LRC 路径用 `tlyric`**（30sp、28% 白）；KRC 的细断句会按网易云行级 LRC 合并成整句，使每句都能配上译文；个别行仍可能缺译文。**已修（2026-12-21 上午）**：在线源把「作词 / 作曲 / 编曲 / 制作人 …」版权制作信息当歌词行返回，会在 0:00 成为当前行 / 底部「待播放」行；`LyricsSanitizer.filterLyricCredits` 在显示前按「行首标签 + 冒号」剔除（译文随行丢弃）。**超长单音节**（YRC 整句只有一个时间标记）在 `calculateGreedyWrappedLines` 中按实际换行拆成多段，不再被右侧裁断。**已修（2026-12-21 凌晨）**：LRC 回落路径非当前行主行此前为全白（`inactiveAlpha = 1f`），现在 `SyncedLineText` 传入 `isFocused`，非当前行主行 28% 白、译文始终 28%。**2026-12-26（ui82 测试包）**：`chooseLyrics` 增加脚本不一致保护——服务端原文有韩文而在线歌词无韩文，或服务端有日文假名而在线歌词无假名时，不升级在线，保留服务端（防中文空耳 / 音译覆盖；日文不能只看汉字，因为汉字与中文重叠，检查平/片假名、片假名扩展、半角假名）；酷狗歌词候选先筛目标时长 ±5s，再按 score 降序、时长差升序。`LyricsSourcePriorityTest` 9 例；见 qa-device 44.49。 |
| 歌词换行断点 | 回声台的歌词源是逐字 K 歌数据，换行位置由数据决定；本项目按 **920.8px** 可排宽（ui52 文字区 815.2..1736）自动换行，长句的断行点可能不同；对唱右对齐行不再额外限宽（用户确认只要求右缘对齐、折行不必和 Apple 一致） |
| 歌名 / 歌手字宽（ui52） | 按用户选择「只调位置、不动字号」（方案 A）：歌名 / 歌手仍 30sp，真机歌名宽 392（Apple 424）、歌手 161（Apple 174），约窄 8%；组中心、字形顶、歌手顶 / 底与所有标注距离均已对齐。若要完全等宽需把字号调到约 32.5sp（未做） |
| 播放页 1–2px 偏差（ui52） | 歌名降部底 792（Apple 793，短歌名）；波形底 788（Apple 786，低 2px）；右对齐右缘 1731–1732（Apple 1732）。均在 1–2px 内，未继续微调 |
| 封面像素 | 同一张封面在两侧客户端的解码/缩放方式不同，封面区域的平均亮度可能差 5–10 级；版式与取色不受影响 |
| 专辑过渡页 / 详情页取色（2026-12-28 v26） | 当前为色相簇取色（`ArtworkTone.albumBackdropColor`：32×32、15° × 3 明度档、去白 / 黑 / 灰、彩色候选加权、保留色相压暗、中性兜底 `#5C5853`）；v24 / v25 的「主色 / 亮部平均 → 暖褐混 55% → 兜底 `#574A3E`」选色已作废（现行 `backdropColor` 只做选簇后的保留色相压暗）。**真机视觉复验未找到记录**（仅 `AlbumBackdropColorTest` 9 例离线验证）；**不要引用 v24 的真机取色数值（`#5C524D` 等）作为 v26 结果** |
| 收藏提示（44.63；44.63 补充 2 秒 `0c25267`；后续 3 秒 `bb7a66d`） | 2.0s 精确时序仅由 `FavoriteToastTiming` 常量 + `FavoriteToastTimingTest` 锁定，真机 2 秒版用播放态录屏做同口径时长对照（旧约 1.40s / 新约 1.70s，+约 0.3s；阈值法漏淡入淡出最淡段、`screenrecord` 采样 / 丢帧，属相对比较，不是秒表级 2.000s 证明），**用户将自测**（未写用户已验证通过）；44.63 初版 1.7s 时曾用 0.5s / 2.2s 静帧、暂停静止画面只录到 72 帧 / 8.31s；阴影尾部比参考略浅；真机 MiSans 与参考字形有 1px 级差异（图标墨迹 71×67 vs 参考 70×68）；离开播放页随页面卸载（页内切歌 / 进出队列为 300ms 淡出）；队列页暂停第一次返回只收起控制栏（提示按计时继续），第二次返回才回播放页并淡出；失败注入用系统 HTTP 代理 `127.0.0.1:9`（测完已恢复 `:0`）；失败提示无参考图、宽度 289；其他收藏入口未改；离线 4 个新增预览需逐个单跑（批量可能因 Robolectric 时钟竞争截不到提示，既有问题）；**3 秒版（`bb7a66d`：`TOTAL_MS` 3000 = 200 + 2500 + 300、`HOLD_MS` 2500）仅代码 + 包，未做 agent 真机验证、无 3 秒版录屏 / 时长对照，3 秒时长未单独验证；2 秒记录保留为历史** |
| 队列页默认焦点（44.64，`001b5d2`） | 新口径（进入队列页 / 暂停唤醒 → 当前曲封面卡片；封面卡片 ↓：控制栏可见 → 随机播放；封面卡片 ←/→ 只移焦点、OK 确认）由 `PlayerModesUiTest` 10 例（Robolectric）覆盖；**用户已自测通过（2026-12-30 晚，用户口述验收通过；无 agent 截图 / 测量）**；agent 仅完成安装 + AOT + 启动停在首页（`_work/queue-cover-focus-2026-12-30/verify/10-final-installed-home.png`）；Robolectric 下 clickable-only 圆钮无法持焦，真机焦点链细节以用户口述为准；音量 / 代理 / 关屏等收尾未由 agent 确认。**44.65 起封面卡片 ←/→ 会直接收起控制栏；44.66 起圆钮 ↑ 回卡片、卡片返回直退、退出隐藏控制栏；44.67 起进入播放页默认隐藏控制栏（见下）** |
| 队列页封面卡片 ←/→ 收起控制栏（44.65，`dc710c1`） | 新口径（控制栏可见时封面卡片 ←/→ 浏览并直接收起底部控制栏；焦点留封面、浏览位置保留；圆钮行 ←/→ 不受影响）由 `PlayerModesUiTest` 10 例（扩展 `enterQueuePageFocusesCurrentCoverWithControlsVisible` 断言）覆盖；**新行为未经 agent 真机按键验证；44.65 未单独记录验收（其改动包含在 44.66 / 44.66 补充包中，44.66 已获用户口述确认无问题）**；agent 仅完成安装 + AOT + 冷启动停在首页（`_work/queue-arrow-hide-2026-12-30/verify/10-installed-home.png`）；**已知边界**：暂停时控制栏不自动收起但 ←/→ / 返回仍可手动收起，←/→ 收起后不会自动再出现（需 ↓ 唤回）；首末卡片越界 ←/→ 同样收起；`onMove` 未加 `coverFlowVisible` 防护；退出动画窗口 / 增益胶囊展开等极端路径未真机验证；Robolectric 下 clickable-only 圆钮无法持焦；音量 / 代理 / 关屏等收尾未由 agent 确认；**44.66 起 `onMove` 收起条件收紧为 `coverFlowVisible && controlsVisible && !gainExpanded`，返回 / 自动收起 / 退出语义已由 44.66 改写（见下）** |
| 队列页圆钮 ↑ / 返回 / 退出（44.66，`fa17a0e`；补充 `ac224fe`） | 新口径（圆钮行 5 颗 ↑ 回上次浏览的封面卡片；焦点在封面卡片按返回直接退出、控制栏隐藏 + 根节点；焦点在控制栏按返回先收控制栏落该卡；5s 自动收起保留最后浏览位置；封面卡片 OK 退出控制栏隐藏 + 根节点；队列按钮 OK 保持控制栏显示 + 队列按钮）由 `PlayerModesUiTest` 14 例覆盖（拆 1 + 新增 4 + 改 OK 退出断言；**44.66 补充新增 `queuePageOkSwitchDoesNotRevealChromeOnTransientPause`**）；**44.66 功能用户已实测并反馈「列表按完 OK 切歌后封面飞到目标位置时控制栏未立刻隐藏」；该问题已由 `ac224fe`（2s 缓冲瞬时暂停抑制窗口）修复；修复后用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 仅完成安装 + AOT + 冷启动停在首页（`_work/queue-nav-fix-2026-12-30/verify/10-installed-home.png`）；**已知边界**：暂停态退出队列页回到播放页时控制栏同样隐藏（按用户确认的「退出隐藏」口径；`LaunchedEffect(state.isPlaying)` 不会在退出瞬间重新拉起控制栏）；OK 切歌后 2s 抑制窗口内若发生真正暂停且随后一直 `false`，控制栏不会自动补显示（需任意键唤出）；窗口结束后真正暂停仍常显；Robolectric 下 clickable-only 圆钮 / 队列按钮不能持焦，圆钮 ↑ 回卡片与焦点在控制栏按返回先收控制栏只能真机验证；模式切换重排队列仍按 44.62 回到当前曲；队列按钮 ↑ 仍回上次圆钮；增益展开时 ↑ 仍调档位；退出动画（封面 460ms / 控制栏淡出 350ms）与新焦点口径见代码；音量 / 代理 / 关屏等收尾未由 agent 确认 |
| 进入播放页默认隐藏控制栏（44.67，`31f0ab2`） | 从首页「为你精选」/ 喜爱歌曲 / 专辑页「播放」/ 顶栏「正在播放」等**所有进入方式**默认不显示底部控制栏；进入时已暂停也隐藏；第一下任意键沿用隐身态规则只唤出并消费（不切歌 / 不暂停 / 不快进快退）；只影响进入那一下（队列按钮 OK 返回仍显示控制栏 + 焦点队列按钮；页内 5s / 暂停常显不变）；播放过之后真正暂停仍常显。离线回归 `PlayerPauseChromeTest` 6 例（4→6，改写 1 + 新增 2：`pausedEntryStaysHiddenUntilFirstOkThenPauseStaysVisible` / `pausedEntryStaysHiddenUntilFirstDirectionDown` / `playingEntryStartsWithChromeHiddenUntilFirstKey`）；全量 **248 = 246 + 2 跳过**（45 类）；测试包 `_work/apk/fnmusictv-0.1.2-player-entry-hidden-2026-12-30.apk`（`82b08530…ba5d4`，24,510,179 bytes；已装电视 + AOT speed、设备内 base.apk SHA 一致、冷启动停在首页）；**44.67 用户已确认无问题（2026-12-30 晚，口述验收通过；无 agent / 用户具体截图或测量）**；agent 仅完成安装 + AOT + 冷启动首页，未发送任何遥控按键；音量 / 代理 / 关屏未收尾。**已知边界**：① 从顶栏「正在播放」进入时若播放器瞬间缓冲 / 切歌造成 `isPlaying` true→false，`pauseRevealArmed` 已为 true 仍可能拉出控制栏（弱网待观察）；② 进入时暂停 → 控制栏隐藏，首下按键唤出后因暂停态按暂停常显（不再 5s 收起，需返回关闭）；③ PreviewActivity / 离线预览画面不变。历史：44.66 首包 / 44.66 补充用户已确认无问题（2026-12-30 晚，口述验收通过）；44.65 未单独记录验收；44.64 口述验收通过 |
| 播放页控制条（ui53；ui54～ui63 更新；44.62 播放模式 + 队列页） | 已对齐新版 Apple Music 右下角：圆钮行（播放页 6 个：翻译 / 随机播放 / 列表循环 / 单曲循环 / 收藏 / 增益；队列页翻译渐隐后 5 个；参考图三点按用户要求由随机 / 列表循环 / 单曲循环 / 增益替换）+ 歌词 / 队列胶囊 + 80px 边距；左下角「简介」按用户要求未实现；胶囊右「队列」打开现有全屏封面流，不新增右侧队列列表；增益弹层无参考、保留 20 段并右对齐上浮；图标为 1080p 1:1 蒙版（非矢量），分辨率变化需重新烘焙。ui62 起翻译开启不再与聚焦同形（开启 31% 白底 + 白图标、聚焦纯白 + 深色）；ui54～ui63 的焦点链、歌词开关、左列平移、队列返回焦点、入场瞬时切换、歌词后台解析 / 背景取色见 §8 / qa-device 44.38～44.43；2026-12-28 起暂停时控制条常显不自动收起、暂停按返回直接关闭播放页、恢复播放重新按 5 秒计时（增益胶囊仍 3 秒），见 §8.2 / qa-device 44.53；2026-12-30 44.62 起播放模式三选一互斥（默认列表循环）、队列页共用底部控制栏（翻译渐隐、5 圆钮、队列 tab 当前页、歌词 / 进度条不可聚焦、5s 自动收起 / 暂停常显、返回分层）、封面层 ↓ 唤出控制栏；**44.64 起进入队列页 / 暂停唤醒默认焦点在当前曲封面卡片，封面卡片 ↓ 控制栏可见 → 随机播放**；**44.65 起封面卡片 ←/→ 浏览时直接收起底部控制栏（焦点留封面、浏览位置保留；圆钮行 ←/→ 不受影响）**；**44.66 起圆钮行 5 颗 ↑ 回上次浏览卡片、焦点在封面卡片返回直退（控制栏隐藏 + 根节点）、焦点在控制栏返回先收控制栏落该卡、5s 自动收起保留最后浏览位置、封面卡片 OK 退出控制栏隐藏 + 根节点、队列按钮 OK 保持控制栏显示 + 队列按钮**；**44.66 补充：队列页 OK 切歌后 2s 抑制窗口忽略缓冲瞬时暂停，控制栏保持隐藏（窗口后真正暂停仍常显）**；**44.67 起从别的页面进入播放页默认隐藏底部控制栏（进入时已暂停也隐藏；首下任意键只唤出并消费）；播放页暂停常显改为「播放过之后」再暂停才触发，进入瞬间的暂停不再自动展开；`PlayerScreen` 的 `chromeInitiallyVisible` 默认仍 true（预览 / 截图 / 测试旧画面），仅 `AppRoot` 传 false；队列按钮 OK 返回播放页仍显示控制栏 + 焦点队列按钮**；不补简介、不做 ∞ 与 "…"、模式不持久化 |
| 登录页地址字段 | 参考为「NAS 地址或 FNID」，本项目只支持 NAS 地址（FNID 解析未实现），标签改为「NAS 地址」 |
| 登录页安全码 | 已接入（非空时随请求发送 `x-access-code`），但本环境没有启用安全码的服务端可验证，按「未验证」对待 |
| 登录页 Logo | 按槽位水平居中；参考图 Logo 墨迹中心比屏幕中心右偏约 5px（参考资源自带内边距），本项目不复制这个偏移 |
| 登录页未聚焦输入框高度 | 参考实测约 86，本项目统一 88（与聚焦态同高，避免聚焦瞬间跳动） |
| 曲目行文字颜色（2026-12-20 已按 Xbox 版式重写，旧记录作废） | 旧 p2 复核（未选中标题 `#A6A6A8` / 序号 `#707072`、选中行时长白色）已被 2026-12-20 Xbox 版式取代：未聚焦标题 `#EDEDED`、序号 / 时长 `#8E8E90`；**聚焦行白胶囊黑字**（文字 / 序号 `#161616`、时长 `#5B5B5B`） |
| 播放胶囊颜色（2026-12-20 专辑页已改） | 专辑页播放胶囊改为 Xbox 参考的**半透明白底 + 白字**（未聚焦白 20%、聚焦 34% + 1.04×）；其余页面 `PlayPill` 仍恒白（聚焦更白），未随本轮改动 |
| 流派数据缺失（2026-12-20） | 数据层（`Album` / `FnApi.parseAlbum`）没有流派字段；专辑页信息行用「专辑 · 年份」占位（用户确认），未新增数据改动 |
| 「更多{歌手}的作品」空数据（2026-12-20） | 同歌手没有其他专辑时按 `moreAlbums.isNotEmpty()` **整段不渲染**（与重构前一致）；收尾留白 60（有区块时 32） |
| 歌词 LRC 回落走双层文本（2026-12-20；2026-12-21 晚 ui43 修复空心） | `SyncedLineText` 为模拟加粗叠了「描边层 + 填充层」两层文本（与逐字路径的描边 + 填充同理）；离线 / 无 YRC 时同版式但不是逐字填充；非当前行 28% 白（修错误高亮），且 28% 加在整行外层 `graphicsLayer` alpha、描边 + 填充颜色保持不透明（修复 `KaraokeLyricsView` 的 `LazyColumn` 里半透明填充被吞、只剩描边的空心回归，见 qa-device 44.25） |
| 资料库「歌曲」行字号（2026-12-19 已改；2026-12-20 晚字体更新） | 旧偏差（28/24sp 系统字体）已按 p2 改为 31sp（标题/歌手/时长）；当前字体为全 App SF Pro（中文系统 fallback），旧 PingFang 31sp 记录作废；封面 80、行高 96、白色焦点胶囊与双排序圆钮不变 |
| 歌曲页前 3 次 ↓ 不滚动（2026-12-19） | 焦点锚点 606 的自然结果：行高 96，row0..3 行顶都在 606 之上，第 4 次 ↓ 才滚 83px、第 5 次滚 179px，之后焦点行保持 606。若产品希望「第一次 ↓ 就滚」需改锚点（未做） |
| 专辑最后一行落在 ≈610（2026-12-19） | 受底部 `contentPadding 30` 夹住，距 606 差 4px；无裁切；↑ 回上一排仍落 606（小偏差，未处理） |
| 歌曲页从播放页返回回到列表顶部（2026-12-19 复核） | 播放页返回不还原列表滚动（改动前即如此，本轮未动）；与「详情页返回 sha256 一致」不是同一路径 |
| 排序菜单打开时 ←/→ 焦点逃逸（2026-12-19 审查遗留，低优先未改） | 排序菜单行只定义 ↑/↓，←/→ 走默认焦点搜索，可让焦点逃出菜单（旧问题）；表头进滚动容器后，列表可能把排序钮滚出组合树 → 关闭菜单时 `sortButtonFocus.requestFocus()` 落空。远程正常流程不受影响，暂未加守卫 |
| 60ms 单次进入请求无重试（2026-12-19 审查遗留，低优先未改） | `enterTick` 先 `scrollToItem(0)` 再 `delay(60)` 请求首卡焦点；已有 `canEnterFocus` 守卫防抢焦点，但极慢帧下单次请求仍可能静默失败（需再按一次 →） |
| `GridAlbumCard` 局部 composable lambda（2026-12-19 审查遗留，低优先未改） | `cover` / `texts` 两个局部 composable lambda 每次重组新建（多两个 composition group）；实测 `gfxinfo` 无退化，暂未抽成独立 composable / `remember` |
