package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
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
 * 底下是 miuix 的 AGSL 玻璃（真背景采样 + 模糊/折射），上面叠一层自绘的液滴高光：
 * 顶部椭圆反光、环形边缘折射（顶部最亮、两侧渐隐、底部反光）、内圈细弧。
 *
 * 材质刻意做得很薄：白色柔光层只有 ~20%，主色只染 12~22%，否则会把背后内容洗成一块
 * 不透明的奶白色，看起来就是个彩色圆而不是玻璃。
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
    content: @Composable () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val tint = scheme.primary
    val material =
        remember(dark, tint) {
            GlassMaterial(
                blurRadius = 26.dp,
                // 贴背景的一层：轻压暗，让玻璃和背后内容分出层次。
                first =
                    GlassColorLayer(
                        color = if (dark) Color(0x2E000000) else Color(0x12000000),
                        mode = GlassColorBlendMode.PlusDarker,
                    ),
                // 柔光层只负责一点“厚度”，过强会把背景糊成白板。
                second =
                    GlassColorLayer(
                        color = if (dark) Color(0x2EFFFFFF) else Color(0x33FFFFFF),
                        mode = GlassColorBlendMode.SoftLight,
                    ),
                // 主色薄染：仅保留氛围，不遮挡背后内容。
                third =
                    GlassColorLayer(
                        color = tint.copy(alpha = if (dark) 0.22f else 0.12f),
                        mode = GlassColorBlendMode.SrcOver,
                    ),
            )
        }
    val shadow =
        remember(dark) {
            GlassShadow(
                color = Color.Black.copy(alpha = if (dark) 0.44f else 0.20f),
                offsetX = 0f,
                offsetY = 4f,
                radius = 44f,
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
            if (dark) Color(0xFF1B1B1B).copy(alpha = 0.5f)
            else Color.White.copy(alpha = 0.5f),
        shadow = shadow,
    ) {
        // content 与玻璃一起参与按压缩放，高光不会和按钮脱节。
        val diameterPx = with(LocalDensity.current) { size.toPx() }
        Canvas(Modifier.size(size)) {
            drawLiquidGlassHighlight(diameter = diameterPx, dark = dark)
        }
        // 玻璃足够透明，图标用主题前景色而不是 onPrimary。
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            content()
        }
    }
}

/** 液滴质感：顶部反光椭圆 + 环形折射高光 + 底部内侧反光弧。 */
private fun DrawScope.drawLiquidGlassHighlight(diameter: Float, dark: Boolean) {
    val radius = diameter / 2f
    val centerPoint = center
    val edgeWidth = 1.6.dp.toPx()
    val topAlpha = if (dark) 0.34f else 0.5f

    // 顶部液滴反光
    drawOval(
        brush =
            Brush.radialGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = topAlpha),
                        Color.White.copy(alpha = topAlpha * 0.18f),
                        Color.Transparent,
                    ),
                center = Offset(centerPoint.x, centerPoint.y - radius * 0.52f),
                radius = radius * 0.92f,
            ),
        topLeft = Offset(centerPoint.x - radius * 0.76f, centerPoint.y - radius * 0.9f),
        size = Size(radius * 1.52f, radius * 0.88f),
    )

    // 边缘折射环：0° 从正上方开始，顶部最亮、两侧渐隐、底部留一圈反光
    rotate(degrees = -90f, pivot = centerPoint) {
        drawCircle(
            brush =
                Brush.sweepGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.95f),
                        ),
                    center = centerPoint,
                ),
            radius = radius - edgeWidth / 2f,
            style = Stroke(width = edgeWidth),
        )
    }

    // 底部内侧反光弧
    val inset = 3.5.dp.toPx()
    drawArc(
        color = Color.White.copy(alpha = if (dark) 0.2f else 0.34f),
        startAngle = 34f,
        sweepAngle = 112f,
        useCenter = false,
        topLeft = Offset(centerPoint.x - radius + inset, centerPoint.y - radius + inset),
        size = Size((radius - inset) * 2f, (radius - inset) * 2f),
        style = Stroke(width = 1.2.dp.toPx()),
    )
}
