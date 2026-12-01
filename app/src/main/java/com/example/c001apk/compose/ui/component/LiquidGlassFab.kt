package com.example.c001apk.compose.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 悬浮液态玻璃按钮。
 *
 * 直接用项目 OS4 顶栏按钮那一套：miuix 的 [GlassIconButton] + `puredThinGlass` 材质
 * （20dp 模糊，2% 黑 PlusDarker、60% 白 SoftLight、40% 白 HardLight）+ 同款 bloom 描边。
 * 白色柔光和硬光都是混合模式，提亮的同时保留背后内容的明暗结构，所以背景能真正透上来；
 * 换成 SrcOver 实色只要超过 10% 就会把背景盖死，这是前几版看着不像玻璃的原因。
 *
 * 圆形轮廓由 [GlassShape] 半径取直径一半得到，AGSL 着色器会沿这个轮廓折射背景。
 * 没有背景图层（未录制）或设备不支持运行时着色器时，退化为半透明表面 + 描边。
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalBarBackdrop.current?.rawBackdrop
    GlassIconButton(
        onClick = onClick,
        modifier = modifier,
        inheritTopBarMaterial = false,
        backdrop = backdrop,
        size = size,
        shape = remember(size) { GlassShape(size / 2) },
        material = GlassTopAppBarDefaults.buttonMaterial(),
        fill = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
        stroke = if (backdrop != null) GlassTopAppBarDefaults.buttonStroke() else null,
        shadow = GlassShadows.Float,
        content = content,
    )
}
