package cn.fnnas.fnmusictv.data

/**
 * GitHub 最新 Release 中与更新流程有关的字段（解析见 `AppUpdate.kt` 的 `GitHubReleaseParser`）。
 *
 * [versionName] 已去掉 tag 前缀 `v`（例如 `v0.1.3` → `0.1.3`），用于和 BuildConfig.VERSION_NAME 比较；
 * [assetUrl] 是 GitHub API 返回的 `browser_download_url`，下载时会 302 到 GitHub 的资产 CDN。
 * [assetSha256] 来自 GitHub API 的 `assets[].digest`（`sha256:<64 hex>`），旧资产可能没有，此时为 null。
 */
data class UpdateRelease(
    val tagName: String,
    val versionName: String,
    val title: String,
    val notes: String,
    val releaseUrl: String,
    val assetName: String,
    val assetUrl: String,
    val assetSize: Long,
    val assetSha256: String?,
)
