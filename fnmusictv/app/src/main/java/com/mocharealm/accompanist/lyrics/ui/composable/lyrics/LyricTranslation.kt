package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment

/**
 * 译文小歌词的显隐动画：渐显 / 渐隐 + 纵向舒展 / 收拢，时长一致。
 *
 * 目标电视（小米电视 S Mini LED）的「动画程序时长缩放」为 0.5×，所以标称 1000ms
 * 在电视上实测约 500ms（2026-12-25 用户要求单次 0.5s 左右）。
 * 纵向收展是为了避免译文消失 / 出现后主歌词行瞬间跳动；收展与淡入淡出同时开始、同时结束。
 */
internal const val LYRIC_TRANSLATION_ANIM_MS = 1000

@Composable
internal fun AnimatedLyricTranslation(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(LYRIC_TRANSLATION_ANIM_MS, easing = FastOutSlowInEasing)) +
            expandVertically(
                animationSpec = tween(LYRIC_TRANSLATION_ANIM_MS, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ),
        exit = fadeOut(tween(LYRIC_TRANSLATION_ANIM_MS, easing = FastOutSlowInEasing)) +
            shrinkVertically(
                animationSpec = tween(LYRIC_TRANSLATION_ANIM_MS, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            ),
    ) {
        content()
    }
}
