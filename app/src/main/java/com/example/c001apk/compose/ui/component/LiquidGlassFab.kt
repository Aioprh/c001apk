package com.example.c001apk.compose.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton

/**
 * 液态玻璃悬浮按钮。
 *
 * 采样 [LocalBarBackdrop] 记录的页面内容作为背景，由 miuix 的玻璃材质完成模糊、折射与边缘高光；
 * 当背景录制不可用（关闭模糊栏、系统低于 Android 13 或未提供 backdrop）时自动回退为主色实心圆。
 *
 * 必须放在 [MiuixScaffold] 的 `floatingContent` 中：该位置不在 backdrop 录制子树内，
 * 否则按钮会把自己的绘制结果也录进去，采样到自身而不是背后的页面。
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    content: @Composable () -> Unit,
) {
    GlassFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        backdrop = LocalBarBackdrop.current?.rawBackdrop,
        size = size,
        content = content,
    )
}
