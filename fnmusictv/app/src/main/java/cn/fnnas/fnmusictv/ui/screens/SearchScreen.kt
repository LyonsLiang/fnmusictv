package cn.fnnas.fnmusictv.ui.screens

import android.graphics.Color as AndroidColor
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.LocalNavUpFocus
import cn.fnnas.fnmusictv.ui.LocalPageFocus
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette

@Composable
fun SearchScreen(vm: AppViewModel) {
    val focus = remember { FocusRequester() }
    // 结果区第一张卡的 requester：输入框按 ↓ 时把焦点送到这里（否则会按几何搜索落到中间那张卡）。
    val firstResultFocus = remember { FocusRequester() }
    // 顶栏「搜索」项（当前页那一项）的 requester：输入框是 AndroidView 里的 EditText，按键不参与
    // Compose 焦点链的排序；↑ 若不在 View 上截住，会冒泡回 Compose 由几何搜索决定落点——搜索框在
    // 左侧（x=80..980），离顶栏最左边的「主页」最近，于是永远落「主页」。所以和 ↓ 一样显式截键。
    val navUp = LocalNavUpFocus.current
    // 顶栏「搜索」按 ↓ 的落点（PageWithNav 的 downFocus）：挂到输入框上，与上面的 ↑ 形成
    // 「输入框 ↔ 顶栏」双向链；此前搜索页没挂 LocalPageFocus，顶栏 ↓ 会命中一个没挂到节点的
    // requester（死键 + logcat 告警）。
    val pageFocus = LocalPageFocus.current
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    // 哪一节是第一个非空节：↓ 要落到**最上面那一行的第一张卡**；↑ 回输入框也按它定位首行。
    val firstSection = when {
        vm.searchArtists.isNotEmpty() -> "artists"
        vm.searchAlbums.isNotEmpty() -> "albums"
        vm.searchTracks.isNotEmpty() -> "tracks"
        else -> null
    }

    Column(Modifier.fillMaxSize().background(Palette.Bg)) {
        PageTitle("搜索")
        Box(
            Modifier
                .padding(start = 80.dp)
                .width(900.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(38.dp))
                .background(Color(0xFF2F2F31))
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                FnIcons.Search(26.dp, Color(0xFF9C9C9E))
                Spacer(Modifier.width(18.dp))
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus)
                        .then(if (pageFocus != null) Modifier.focusRequester(pageFocus) else Modifier),
                    factory = { ctx ->
                        EditText(ctx).apply {
                            isSingleLine = true
                            // 原生 EditText 不读 Compose 的 LocalTextStyle，不设 typeface 会回退系统字体；
                            // 统一为 PingFang Medium（App.onCreate 已预解析，Resources 命中缓存，不新增主线程解析）。
                            typeface = ResourcesCompat.getFont(ctx, R.font.sf_pro)
                            setTextColor(AndroidColor.WHITE)
                            setHintTextColor(AndroidColor.parseColor("#8A8A8C"))
                            hint = "搜索歌曲、专辑、歌手（可语音输入）"
                            textSize = 26f
                            background = null
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(0, 0, 0, 0)
                            inputType = InputType.TYPE_CLASS_TEXT
                            imeOptions = EditorInfo.IME_ACTION_SEARCH
                            setOnEditorActionListener { _, actionId, _ ->
                                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                                    vm.performSearch(text.toString())
                                    true
                                } else false
                            }
                            // 遥控器 ↑/↓：EditText 自己不会消费方向键（会把按键冒泡给 Compose，
                            // 由几何搜索落到顶栏第一项 / 输入框正下方中间那张卡），这里显式截住：
                            // ↑ 交给顶栏当前页「搜索」项，↓ 交给结果首卡。
                            setOnKeyListener { _, keyCode, event ->
                                val actionDown = event.action == KeyEvent.ACTION_DOWN
                                val hasResults = vm.searchTracks.isNotEmpty() ||
                                    vm.searchAlbums.isNotEmpty() || vm.searchArtists.isNotEmpty()
                                when {
                                    actionDown && keyCode == KeyEvent.KEYCODE_DPAD_UP -> {
                                        val target = navUp
                                        if (target == null) {
                                            false
                                        } else {
                                            runCatching { target.requestFocus() }
                                            true
                                        }
                                    }
                                    actionDown && keyCode == KeyEvent.KEYCODE_DPAD_DOWN && hasResults -> {
                                        runCatching { firstResultFocus.requestFocus() }
                                        true
                                    }
                                    else -> false
                                }
                            }
                            addTextChangedListener(object : android.text.TextWatcher {
                                override fun afterTextChanged(s: android.text.Editable?) {
                                    val q = s?.toString().orEmpty()
                                    if (q.length >= 1) vm.performSearch(q)
                                }

                                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                            })
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(30.dp))
        if (firstSection == null) {
            EmptyState(if (vm.searchQuery.isBlank()) "输入关键词开始搜索" else "没有找到相关内容")
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                if (vm.searchArtists.isNotEmpty()) {
                    SectionTitle("歌手")
                    ResultRow(
                        items = vm.searchArtists.take(6).map {
                            Triple(it.name, "${it.albumCount} 张专辑", cn.fnnas.fnmusictv.data.FnHttp.coverUrl(it.coverId, 600))
                        },
                        firstFocus = if (firstSection == "artists") firstResultFocus else null,
                        upFocus = if (firstSection == "artists") focus else null,
                        onClick = { index -> vm.openArtist(vm.searchArtists[index].guid) },
                    )
                }
                if (vm.searchAlbums.isNotEmpty()) {
                    SectionTitle("专辑")
                    ResultRow(
                        items = vm.searchAlbums.take(6).map {
                            Triple(it.name, it.artistLine, cn.fnnas.fnmusictv.data.FnHttp.coverUrl(it.coverId, 600))
                        },
                        firstFocus = if (firstSection == "albums") firstResultFocus else null,
                        upFocus = if (firstSection == "albums") focus else null,
                        onClick = { index -> vm.openAlbum(vm.searchAlbums[index].guid) },
                    )
                }
                if (vm.searchTracks.isNotEmpty()) {
                    SectionTitle("歌曲")
                    ResultRow(
                        items = vm.searchTracks.take(6).map {
                            Triple(it.title, it.artistLine, cn.fnnas.fnmusictv.data.FnHttp.coverUrl(it.coverId, 600))
                        },
                        firstFocus = if (firstSection == "tracks") firstResultFocus else null,
                        upFocus = if (firstSection == "tracks") focus else null,
                        onClick = { index ->
                            vm.play(vm.searchTracks, index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRow(
    items: List<Triple<String, String, String?>>,
    firstFocus: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    onClick: (Int) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        // 上下留出聚焦放大的余量（卡 1.12×、约向外 18px），否则放大的卡会压住上面的分区标题、
        // 或与下一节标题贴在一起——与首页「行内预留」同一套做法。
        Modifier.padding(start = 80.dp, top = 24.dp, bottom = 10.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(38.dp),
    ) {
        items.forEachIndexed { index, item ->
            cn.fnnas.fnmusictv.ui.components.MediaCard(
                title = item.first,
                subtitle = item.second,
                imageUrl = item.third,
                focusRequester = if (index == 0) firstFocus else null,
                // 首个非空节的整行结果按 ↑ 都回输入框：几何搜索只对输入框正下方的 1~3 张卡命中，
                // 第 4~6 张卡在输入框右侧，↑ 会落到顶栏；显式指回输入框，保证「结果卡 ↑ 回输入框」。
                upFocus = upFocus,
                onClick = { onClick(index) },
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    StretchedText(
        text,
        modifier = Modifier.padding(start = 80.dp, top = 10.dp, bottom = 16.dp),
        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 30.sp, color = Color(0xFFA6A6A8), fontWeight = FontWeight.Medium),
    )
}
