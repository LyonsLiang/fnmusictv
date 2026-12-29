package cn.fnnas.fnmusictv.data

/**
 * 华语专辑的显示名修正（仅影响客户端显示，不改 NAS 标签）。
 *
 * 2026-12-29：专辑行仍显示 `David Tao`，参考 Xbox Apple Music / 官方中文名是
 * 「陶喆同名专辑」（David Tao = 陶喆）。按项目「华语专辑优先中文正式名」约定，
 * 在解析服务端 Album 时做一次显示映射；不硬翻其它专辑，未命中时原样返回。
 */
internal fun displayAlbumName(raw: String): String =
    when (raw.trim().lowercase()) {
        "david tao" -> "陶喆同名专辑"
        else -> raw
    }
