package cn.fnnas.fnmusictv.ui

import android.graphics.Color as AndroidColor
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.data.Playlist
import cn.fnnas.fnmusictv.ui.components.FnButton
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily

data class MenuItem(val label: String, val danger: Boolean = false, val onClick: () -> Unit)

sealed interface DialogState {
    data class Menu(val title: String, val items: List<MenuItem>) : DialogState
    data class Input(
        val title: String,
        val initial: String,
        val hint: String,
        val confirmLabel: String = "确定",
        val onConfirm: (String) -> Unit,
    ) : DialogState

    data class PlaylistPicker(
        val trackGuids: List<String>,
        val playlists: List<Playlist>,
    ) : DialogState
}

@Composable
fun DialogHost(
    state: DialogState?,
    onDismiss: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onPickPlaylist: (Playlist) -> Unit,
) {
    if (state == null) return
    BackHandler { onDismiss() }
    val firstFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(state) {
        repeat(4) { attempt ->
            kotlinx.coroutines.delay(if (attempt == 0) 100 else 90)
            runCatching { firstFocus.requestFocus() }
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x40000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val panelModifier = Modifier
            .width(760.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF2E2E30))
            .padding(28.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
        when (state) {
            is DialogState.Menu -> Column(
                Modifier
                    .width(455.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xF21C1C1E))
                    .padding(vertical = 12.dp, horizontal = 12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
            ) {
                state.items.forEachIndexed { index, item ->
                    MenuRow(item.label, item.danger, if (index == 0) firstFocus else null) {
                        item.onClick()
                        onDismiss()
                    }
                    if (index == 1) {
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.padding(horizontal = 18.dp).fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            is DialogState.Input -> {
                var value by remember(state) { mutableStateOf(state.initial) }
                Column(panelModifier) {
                    StretchedText(
                        state.title,
                        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.SemiBold),
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3A3A3C))
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                EditText(ctx).apply {
                                    isSingleLine = true
                                    // 原生 EditText 不读 Compose 的 LocalTextStyle，不设 typeface 会回退系统字体；
                                    // 统一为 PingFang Medium（App.onCreate 已预解析，Resources 命中缓存，不新增主线程解析）。
                                    typeface = ResourcesCompat.getFont(ctx, R.font.sf_pro)
                                    setTextColor(AndroidColor.WHITE)
                                    setHintTextColor(AndroidColor.parseColor("#8A8A8C"))
                                    hint = state.hint
                                    textSize = 24f
                                    background = null
                                    gravity = Gravity.CENTER_VERTICAL
                                    setPadding(0, 0, 0, 0)
                                    inputType = InputType.TYPE_CLASS_TEXT
                                    setText(state.initial)
                                    setSelection(state.initial.length)
                                    post { runCatching { requestFocus() } }
                                    addTextChangedListener(object : android.text.TextWatcher {
                                        override fun afterTextChanged(s: android.text.Editable?) {
                                            value = s?.toString().orEmpty()
                                        }

                                        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                                        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                                    })
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FnButton(label = "取消", onClick = onDismiss)
                        FnButton(
                            label = state.confirmLabel,
                            primary = true,
                            onClick = {
                                if (value.isNotBlank()) {
                                    state.onConfirm(value.trim())
                                    onDismiss()
                                }
                            },
                        )
                    }
                }
            }

            is DialogState.PlaylistPicker -> Column(panelModifier) {
                StretchedText(
                    "添加到歌单",
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.SemiBold),
                )
                Spacer(Modifier.height(8.dp))
                StretchedText(
                    "已选择 ${state.trackGuids.size} 首歌曲",
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFFA0A0A2)),
                )
                Spacer(Modifier.height(16.dp))
                Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                    DialogRow("＋ 新建歌单", false, firstFocus) { onCreatePlaylist() }
                    Spacer(Modifier.height(10.dp))
                    state.playlists.forEach { playlist ->
                        DialogRow(playlist.name, false) { onPickPlaylist(playlist) }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (state.playlists.isEmpty()) {
                        StretchedText(
                            "还没有歌单，先新建一个吧",
                            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF9A9A9C)),
                        )
                    }
                }
            }
        }
    }
}

/** 参考图 01 的菜单行：高 66、圆角 33、聚焦时白底深字、左侧 26 图标。 */
@Composable
private fun MenuRow(
    label: String,
    danger: Boolean,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(33.dp))
            .background(if (focused) Color(0xFFEDEDED) else Color.Transparent)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = when {
            focused -> Color(0xFF161616)
            danger -> Color(0xFFFF8A80)
            else -> Color(0xFFEDEDED)
        }
        when {
            label.contains("收藏") -> cn.fnnas.fnmusictv.ui.components.FnIcons.Heart(22.dp, tint, filled = false)
            label.contains("歌单") -> cn.fnnas.fnmusictv.ui.components.FnIcons.Plus(22.dp, tint)
            label.contains("歌手") -> cn.fnnas.fnmusictv.ui.components.FnIcons.Person(22.dp, tint)
            label.contains("队列") -> cn.fnnas.fnmusictv.ui.components.FnIcons.ListLines(22.dp, tint)
            else -> cn.fnnas.fnmusictv.ui.components.FnIcons.More(22.dp, tint)
        }
        Spacer(Modifier.width(20.dp))
        StretchedText(
            label,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 26.sp,
                color = when {
                    focused -> Color(0xFF161616)
                    danger -> Color(0xFFFF8A80)
                    else -> Color(0xFFEDEDED)
                },
            ),
        )
    }
}

@Composable
private fun DialogRow(
    label: String,
    danger: Boolean,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (focused) Color(0xFFEDEDED) else Color(0xFF3A3A3C))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        StretchedText(
            label,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 26.sp,
                color = when {
                    focused -> Color(0xFF161616)
                    danger -> Color(0xFFFF8A80)
                    else -> Color(0xFFEDEDED)
                },
            ),
        )
    }
}
