# 飞牛音乐 API 对接说明

> 服务端：飞牛 NAS 自带「音乐」应用（本环境 fnOS 音乐 **1.1.19**，mediasrv **0.8.45**）
> 基础地址：`http://<NAS>:5666`，接口前缀 `/music/api/v1`
> 除「已知限制」中标明不可用的接口外，本文端点均在测试环境实测通过；/user/logout 已在客户端实现但未单独验证。

## 1. 认证与签名

### 1.1 登录

```http
POST /music/api/v1/user/password-login
Content-Type: application/json

{
  "username": "admin",
  "password": "<SHA-256(明文密码) 小写 hex>",
  "deviceId": "<32 位 hex，首次生成后持久化>"
}
```

响应：

```json
{ "code": 0, "data": { "userToken": "...", "user": { "guid": "...", "name": "admin", "role": "admin" } } }
```

后续请求带 Cookie：`music-token=<userToken>`。

### 1.2 authx 签名头

每个请求都要带：

```
authx: nonce=<6位随机数字>&timestamp=<毫秒时间戳>&sign=<md5>
```

```
sign = md5(secret + "_" + pathname + "_" + nonce + "_" + timestamp + "_" + bodyHash + "_" + apiKey)
```

| 变量 | 值 / 规则 |
| --- | --- |
| `secret` | `NDzZTVxnRKP8Z0jXg1VAMonaG8akvh` |
| `apiKey` | `6D5602D4-A342-4799-A0F0-BB795E7167D0` |
| `pathname` | 含前缀，如 `/music/api/v1/album/list` |
| GET `bodyHash` | `md5(按 key 升序拼接的 "k=v&k=v")`，值为**未 URL 编码**的原始值 |
| POST `bodyHash` | `md5(JSON.stringify(body))`，必须与实际发送字节完全一致 |

### 1.3 响应信封

```json
{ "code": 0, "msg": "", "data": { } }
```

`code` 为 `0` 或 `200` 视为成功。

## 2. 错误码

| code | 含义 |
| --- | --- |
| 0 / 200 | 成功 |
| 100001 | Unknown（未知错误） |
| 100002 | InvalidArgs（参数错误，通常是参数名或大小写不对） |
| 100003 | AdminRequired |
| 100004 | Forbidden |
| 100005 | NotFound（资源不存在） |
| 110001/110002 | 应用已初始化 / 未初始化 |
| 110003 | 需要 NAS 管理员 |
| 120001 | Unauthorized（token 无效或过期） |
| 120002 | UserDisabled |
| 120004 | UsernameExists |

## 3. 端点表

### 3.1 曲库

| 功能 | 方法/路径 | 参数 | 备注 |
| --- | --- | --- | --- |
| 专辑列表 | GET `/album/list` | `page,size,sort` | 默认按 `newTrackAddedAt desc`；`sort=name,asc` 生效，其它值回退默认 |
| 专辑详情 | GET `/album/detail` | `guid` | |
| 专辑曲目 | GET `/track/album-detail/list` | `albumGUID,page,size` | 参数名大写 GUID |
| 歌手列表 | GET `/artist/list` | `page,size,sort` | 默认 `trackCount desc` |
| 歌手详情 | GET `/artist/detail` | `guid` | |
| 歌手专辑 | GET `/album/artist-detail/list` | `artistGUID,page,size` | |
| 歌手曲目 | GET `/track/artist-detail/list` | `artistGUID,page,size` | |
| 曲目列表 | GET `/track/list` | `page,size,sort` | `sort=title,asc` / `createdAt,desc` 生效 |
| 曲目元数据 | GET `/track/metadata` | `guid` | 返回 `audioSpec` + `track` |

### 3.2 歌单

| 功能 | 方法/路径 | 参数/Body |
| --- | --- | --- |
| 列表 | GET `/playlist/list` | `page,size` |
| 详情 | GET `/playlist/detail` | `guid` |
| 曲目 | GET `/track/playlist-detail/list` | `playlistGUID,page,size,sort` |
| 新建 | POST `/playlist/create` | `{"name":"..."}` |
| 重命名 | POST `/playlist/edit` | `{"guid":"...","name":"..."}` |
| 删除 | POST `/playlist/delete` | `{"guid":"..."}` |
| 添加曲目 | POST `/playlist/add-track` | `{"guid":"...","trackGUIDs":["..."]}` |
| 移除曲目 | POST `/playlist/remove-track` | `{"guid":"...","trackGUIDs":["..."]}` |

### 3.3 收藏与历史

| 功能 | 方法/路径 | 参数/Body |
| --- | --- | --- |
| 收藏列表 | GET `/favorite-track/list` | `page,size` |
| 收藏 | POST `/favorite-track/create` | `{"trackGUID":"..."}` |
| 取消收藏 | POST `/favorite-track/delete` | `{"trackGUID":"..."}` |
| 播放历史 | GET `/play-history/list` | `page,size` |
| 上报播放 | POST `/event/report` | `{"events":[{"eventType":"track_play","occurredAt":<ms>,"payload":{"trackGUID":"..."}}]}` |

### 3.4 搜索 / 歌词 / 媒体

| 功能 | 方法/路径 | 参数 | 备注 |
| --- | --- | --- | --- |
| 搜索歌曲 | GET `/search/track` | `q,page,size` | 关键词参数是 **q** |
| 搜索专辑 | GET `/search/album` | `q,page,size` | |
| 搜索歌手 | GET `/search/artist` | `q,page,size` | |
| 搜索歌单 | GET `/search/playlist` | `q,page,size` | |
| 搜索建议 | GET `/search/suggest` | `q` | 返回四类 `{total,items}` |
| 歌词 | GET `/lyric/list` | `trackGUID` | `data.list[0].content` 为 LRC 文本 |
| 封面 | GET `/static/cover` | `coverId,size` | 返回 JPEG，需要 Cookie |
| 音频流 | GET `/track/stream` | `guid` | 原始音频，支持 `Range`，成功返回 206 |
| 服务器信息 | GET `/sys/config` | — | `serverName/serverVersion/serverGUID` |
| 当前用户 | GET `/user/me` | — | 用于 token 有效性校验 |
| 登出 | POST `/user/logout` | — | |

## 4. 数据模型（关键字段）

```jsonc
// Album
{ "guid":"...", "name":"你可以", "coverId":"album_...", "releaseDate":"1999-06-01",
  "barcode":"...", "createdAt":1794990896, "artists":[{"guid":"...","name":"莫文蔚","coverId":"artist_..."}],
  "trackCount":15 }

// Track
{ "guid":"...", "title":"阴天", "coverId":"album_...", "duration":242000, "discNo":1, "trackNo":5,
  "album":{...}, "artists":[...], "genres":[], "isFavorite":false,
  "audioSpec":{ "bitDepth":24, "sampleRate":48000, "channel":2, "bitrate":1804725,
                "codec":"flac", "format":"flac", "duration":242000,
                "path":"/path/to/music/...", "size":50564538 } }

// Playlist
{ "guid":"...", "name":"歌单名", "coverId":null, "trackCount":3, "createdAt":... }
```

分页接口统一返回 `{ "list": [...], "total": N, "sort": "..." }`。

## 5. 已知限制

| 限制 | 实测结论 |
| --- | --- |
| 转码 | `POST /track/transcode` 带 `guid/quality/format` 均返回 `100001 unknown error`；`GET /track/hls/{guid}/preset.m3u8` 返回 `100005 resource not found`；`/track/stream?quality=mp3` 仍返回原 FLAC。**该版本无可用转码接口。** |
| 逐字歌词 | `lyric/list` 只返回行级 LRC（含 `[offset:]` 与一行多时间戳），无逐字时间轴 |
| 播放计数 | 无累计播放次数字段，客户端以本机统计补齐「最近播放」排序 |
| 排序 | 仅 `name,asc`（专辑）/`title,asc`、`createdAt,desc`（曲目）实测生效，其余回退默认 |
| 认证 | 音频流与封面同样需要 `music-token` Cookie 与 authx 签名 |
| authx 可选性 | 同一台服务端上，参考第三方客户端只带 `Authorization: <userToken>`（仅中继模式才加 `music-token` Cookie），不带 `authx` 也能登录并完成全部列表/详情/歌词请求；本项目仍统一签名，两种方式均可 |

> 参考项目还使用了以下端点（本项目暂未接入，供扩展参考）：`GET /track/roam-start`、`/track/roam-next`、`/track/roam-previous`（随机漫游，需 `deviceId` 与 `relativeRoamId`）、`GET /shared-library/list`（共享媒体库）、`GET /track/metadata`（播放前刷新 `audioSpec`）。

## 6. 客户端实现要点

- **统一客户端**：所有请求（API、封面、ExoPlayer 音频流）共用一个 OkHttp 实例，由拦截器统一计算 `authx` 与 Cookie；音频流的 `Range` 头原样透传。
- **封面**：`/static/cover?coverId=&size=600`，内存 LRU 缓存 48MB，命中缓存时同步取用避免闪烁。
- **歌词**：解析 `[mm:ss.xx]`，支持 `[offset:]` 与一行多时间戳；`time = tagTime - offset`（offset 为负表示整体延后）。
- **播放上报**：切歌时调用 `/event/report`，使服务端「最近播放」同步。
- **登录态**：`userToken` 持久化；启动时先 `user/me` 校验，失效再走密码登录。

## 7. 调试

- Python 独立客户端：`_inspect/fnapi.py`（含签名实现，可直接用于抓接口/验证参数）。
- Android 侧冒烟测试：`NetworkSmokeTest`（登录、列表、歌词、封面、Range 流）、`PlaybackSmokeTest`（ExoPlayer 进入 READY 并取得时长）。
