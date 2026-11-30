package com.example.c001apk.compose.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 液态玻璃悬浮按钮。
 *
 * 采样 [LocalBarBackdrop] 记录的页面内容作为背景，经 miuix 的 AGSL 玻璃着色器完成模糊、边缘折射与高光。
 * 与官方 [GlassFloatingActionButton] 默认材质的区别：默认材质把主色以 0.92 alpha 覆盖上去，观感接近实心
 * 色块；这里换成“背景可见”的薄玻璃——保留一层低透明度的主色染色，其余交给背景模糊与折射。
 *
 * 当背景录制不可用（系统低于 Android 13）时回退为半透明表面，而不是实心主色。
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    content: @Composable () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val tint = scheme.primary
    val material =
        remember(dark, tint) {
            GlassMaterial(
                blurRadius = 32.dp,
                // 贴背景的一层：极轻的压暗，让玻璃边缘与背后内容拉开层次。
                first =
                    GlassColorLayer(
                        color = if (dark) Color(0x24000000) else Color(0x0F000000),
                        mode = GlassColorBlendMode.PlusDarker,
                    ),
                // 白色柔光层：给玻璃一点“厚度”，同时避免整块发灰。
                second =
                    GlassColorLayer(
                        color = if (dark) Color(0x54FFFFFF) else Color(0x8CFFFFFF),
                        mode = GlassColorBlendMode.SoftLight,
                    ),
                // 主色薄染：只做氛围染色，保证背后内容仍然可见。
                third =
                    GlassColorLayer(
                        color = tint.copy(alpha = if (dark) 0.30f else 0.20f),
                        mode = GlassColorBlendMode.SrcOver,
                    ),
            )
        }
    val shadow =
        remember(dark) {
            GlassShadow(
                color = Color.Black.copy(alpha = if (dark) 0.42f else 0.18f),
                offsetX = 0f,
                offsetY = 3f,
                radius = 48f,
                dispersion = 0.6f,
            )
        }
    GlassFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        backdrop = LocalBarBackdrop.current?.rawBackdrop,
        style = remember(dark) { GlassDefaults.style(dark) },
        material = material,
        size = size,
        fill =
            if (dark) Color(0xFF1B1B1B).copy(alpha = 0.55f)
            else Color.White.copy(alpha = 0.55f),
        shadow = shadow,
    ) {
        // 玻璃足够透明，图标改用主题前景色而不是 onPrimary，浅色玻璃上也能看清。
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            content()
        }
    }
}
