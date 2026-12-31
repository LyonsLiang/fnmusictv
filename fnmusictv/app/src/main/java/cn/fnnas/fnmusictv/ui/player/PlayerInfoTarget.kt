package cn.fnnas.fnmusictv.ui.player

import cn.fnnas.fnmusictv.data.Track

/**
 * 播放页「简介」信息卡里的两个动作。
 *
 * 同时用作「从专辑 / 艺人页返回播放页」时恢复焦点的依据（返回后焦点回到刚才点的那颗按钮）。
 * 队列页不显示简介入口（按用户 2026-12-31 确认）。
 */
enum class PlayerInfoTarget { Album, Artist }

/** 「前往专辑」是否可用：当前曲必须有带 guid 的专辑。 */
fun infoAlbumAvailable(track: Track?): Boolean = track?.album?.guid?.isNotBlank() == true

/** 「前往艺人页面」是否可用：当前曲必须有带 guid 的第一位艺人（多歌手只跳第一位）。 */
fun infoArtistAvailable(track: Track?): Boolean = track?.artists?.firstOrNull()?.guid?.isNotBlank() == true
