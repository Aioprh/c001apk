package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.model.TopBarStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** One backdrop per page, shared by its bars. Nested main/page backdrops are independent. */
@Composable
fun MiuixScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: @Composable () -> Unit = {},
    blurBars: Boolean = LocalUserPreferences.current.blurBars,
    floatingBottomBar: Boolean = false,
    containerColor: Color = MiuixTheme.colorScheme.surface,
    topBarColor: Color = containerColor,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    topBarScrollRequests: MutableSharedFlow<Unit>? = null,
    /**
     * Overlay content drawn after [content] and outside the backdrop recording pass, so glass
     * surfaces placed here can sample the page behind them instead of themselves.
     */
    floatingContent: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    // WebView's hardware compositor must draw once, outside the backdrop recording pass.
    // Pages with a floating glass surface always record the backdrop, even when the user turned
    // the blurred bars off, so that surface can still refract the page; the bars themselves stay
    // opaque unless blurBars is enabled.
    val backdrop = rememberBarBackdrop(blurBars || floatingContent != null)
    val barBackdrop = if (blurBars) backdrop else null
    val topBarStyle = LocalUserPreferences.current.topBarStyle
    val collapseTabs = LocalUserPreferences.current.collapseTabsOnScroll
    val tabScrollThreshold = with(LocalDensity.current) { 12.dp.toPx() }
    val tabState =
        remember(collapseTabs, tabScrollThreshold) {
            if (collapseTabs) CollapsingTabsState(tabScrollThreshold) else null
        }
    val scrollRequests = topBarScrollRequests ?: remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    CompositionLocalProvider(
        LocalCollapsingTabs provides tabState,
        LocalTopBarScroll provides scrollRequests,
    ) {
        TopBarScrollEffect { tabState?.expand() }
        Scaffold(
            modifier =
                modifier
                    .then(if (tabState != null) Modifier.nestedScroll(tabState) else Modifier)
                    .windowInsetsPadding(
                        WindowInsets.displayCutout
                            .union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Horizontal),
                    ),
            topBar = {
                if (topBar != null) {
                    Box(Modifier.topBarTap()) {
                        val background = when {
                            topBarColor != containerColor || barBackdrop == null -> Modifier.background(topBarColor)
                            topBarStyle == TopBarStyle.OS4 -> Modifier.progressiveBarBlur(barBackdrop)
                            else -> Modifier.barBlur(barBackdrop)
                        }
                        Box(Modifier.matchParentSize().then(background))
                        CompositionLocalProvider(
                            LocalBarColor provides if (barBackdrop != null && topBarColor == containerColor) Color.Transparent else topBarColor,
                            LocalBarBackdrop provides barBackdrop,
                        ) {
                            CompactBar { topBar() }
                        }
                    }
                }
            },
            bottomBar = {
                if (bottomBar != null) {
                    Box {
                        val background = when {
                            floatingBottomBar -> Modifier
                            barBackdrop != null -> Modifier.barBlur(barBackdrop)
                            else -> Modifier.background(containerColor)
                        }
                        Box(Modifier.matchParentSize().then(background))
                        CompositionLocalProvider(
                            LocalBarColor provides if (barBackdrop != null && !floatingBottomBar)
                                Color.Transparent else containerColor,
                            LocalBarBackdrop provides barBackdrop,
                        ) {
                            CompactBar { bottomBar() }
                        }
                    }
                }
            },
            snackbarHost = snackbarHost,
            containerColor = containerColor,
            contentWindowInsets = contentWindowInsets,
        ) { padding ->
            val overlay = floatingContent
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize()
                        .then(
                            backdrop?.recordModifier() ?: Modifier,
                        ),
                ) {
                    content(padding)
                }
                if (overlay != null) {
                    CompositionLocalProvider(LocalBarBackdrop provides backdrop) {
                        overlay()
                    }
                }
            }
        }
    }
}
