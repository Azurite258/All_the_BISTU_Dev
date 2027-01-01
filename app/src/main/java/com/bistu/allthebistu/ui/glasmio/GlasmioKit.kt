package com.bistu.allthebistu.ui.glasmio

import android.graphics.Shader
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bistu.allthebistu.ui.components.SmallLineLoadingIndicator
import com.bistu.allthebistu.ui.icons.MonoIcons
import com.bistu.allthebistu.ui.theme.LocalUiMetrics
import com.bistu.allthebistu.ui.theme.rememberContentBottomInset
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosCardGroupSpacing
import io.github.neoruaa.glasmio.core.IosPageHorizontalPadding
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.LocalGlassBackdrop
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import io.github.neoruaa.glasmio.glass.createAnimatedBlurComposeRenderEffect
import io.github.neoruaa.glasmio.glass.progressiveBlurBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioOverscrollHost
import io.github.neoruaa.glasmio.scaffold.GlasmioVerticalScrollBar
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioSegmentedControl
import io.github.neoruaa.glasmio.ui.GlasmioSheetToolbarButton
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding
import io.github.neoruaa.glasmio.ui.glasmioGroupedListBackground
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState
import kotlinx.coroutines.launch

/**
 * Glasmio 外观各页共用的页面骨架与玻璃控件包装。
 *
 * 只有 `UiStyle.GLASMIO` 分支才走到这里；其它三套外观仍走各自原来的 composable，
 * 这里统一用 [LocalGlassColors]/[GlasmioTheme.colors] 取色，保证深浅色跟随主题。
 */

val GlasmioCardShape: Shape
    @Composable get() = ContinuousRoundedRectangle(LocalUiMetrics.current.cardRadius)

/** 页面主体的滚动列：透明底（露出根部的 GlasmioBackdropHost），自动让出状态栏与底部导航栏。 */
@Composable
fun GlasmioPageColumn(
    modifier: Modifier = Modifier,
    horizontal: Dp = IosPageHorizontalPadding,
    spacing: Dp = IosCardGroupSpacing,
    top: Dp = 4.dp,
    bottomExtra: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val bottom = rememberContentBottomInset(extra = bottomExtra)
    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(start = horizontal, end = horizontal, top = top, bottom = bottom),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

/**
 * 大标题行：左侧标题 + 副标题，右侧圆形玻璃操作按钮。
 * 传入 [scrollState] 时启用示例同款阈值折叠动效（56dp 收起 / 24dp 展开，弹簧驱动 alpha/缩放/模糊/位移）。
 */
@Composable
fun GlasmioLargeTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollState: ScrollState? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val colors = GlasmioTheme.colors
    val density = androidx.compose.ui.platform.LocalDensity.current
    val collapseAnim = remember { Animatable(0f) }
    if (scrollState != null) {
        var collapsed by remember { mutableStateOf(false) }
        val enterPx = with(density) { 56.dp.toPx() }
        val exitPx = with(density) { 24.dp.toPx() }
        LaunchedEffect(scrollState) {
            snapshotFlow { scrollState.value }.collect { y ->
                if (!collapsed && y > enterPx) collapsed = true
                else if (collapsed && y < exitPx) collapsed = false
            }
        }
        LaunchedEffect(collapsed) {
            collapseAnim.animateTo(
                if (collapsed) 1f else 0f,
                spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (scrollState != null) {
                        Modifier.graphicsLayer {
                            val p = collapseAnim.value
                            alpha = 1f - p
                            scaleX = 1f - 0.06f * p
                            scaleY = scaleX
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            translationY = -with(density) { 12.dp.toPx() } * p
                            val blurPx = with(density) { 6.dp.toPx() } * p
                            renderEffect = if (blurPx >= 0.5f) {
                                createAnimatedBlurComposeRenderEffect(blurPx, Shader.TileMode.CLAMP, size)
                            } else null
                        }
                    } else Modifier
                )
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = title,
                style = IosTypography.largeTitle,
                fontWeight = FontWeight.Bold,
                color = colors.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = IosTypography.footnote,
                    color = colors.secondaryContent,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

/** 透镜分段选择：与底部药丸同源的 Glass/motion，供分段模式切换使用。 */
@Composable
fun <T> GlasmioSegmented(
    items: List<Pair<T, String>>,
    selected: T?,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    enabled: Boolean = true
) {
    GlasmioSegmentedControl(
        items = items,
        selected = selected,
        onSelected = onSelected,
        modifier = modifier,
        backdrop = LocalGlassBackdrop.current,
        height = height,
        enabled = enabled
    )
}

/**
 * 液态玻璃卡片（GlassSurface）：原生 Medium 折射曲线 + 边缘高光增强 + 内阴影 + 按压弹性形变。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = GlasmioCardShape,
    emphasis: GlassEmphasis = GlassEmphasis.Regular,
    material: NavigationGlassMaterial? = NavigationGlassMaterial.RegularMedium,
    opticalHighlightBoost: Float = 0.20f,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier,
        shape = shape,
        emphasis = emphasis,
        material = material,
        opticalHighlightBoost = if (emphasis == GlassEmphasis.Regular) opticalHighlightBoost else 0f,
        onClick = onClick,
        contentAlignment = contentAlignment
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(contentAlignment)
                .padding(contentPadding),
            content = content
        )
    }
}

/** 玻璃卡片（GlassSurface），RegularMedium 原生浮层材质，高光与边缘折光更立体。 */
@Composable
fun GlassSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = ContinuousRoundedRectangle(32.dp),
    material: NavigationGlassMaterial? = NavigationGlassMaterial.RegularMedium,
    opticalHighlightBoost: Float = 0.22f,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 20.dp,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier,
        shape = shape,
        onClick = onClick,
        contentAlignment = contentAlignment,
        material = material,
        opticalHighlightBoost = opticalHighlightBoost
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * 液态玻璃分组列表：外层用 [GlassSurface] 提供真实折射/高光，内层用原生 [GlasmioGroupedList]（framed = false）
 * 提供标准的 iOS 26 52dp 行高、图标对齐、内嵌发丝分隔线与列表语义，避免不透明白卡遮住壁纸。
 */
@Composable
fun GlassGroupedList(
    modifier: Modifier = Modifier,
    shape: Shape = ContinuousRoundedRectangle(26.dp),
    material: NavigationGlassMaterial = NavigationGlassMaterial.RegularMedium,
    opticalHighlightBoost: Float = 0.18f,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        material = material,
        opticalHighlightBoost = opticalHighlightBoost,
        contentAlignment = Alignment.TopStart
    ) {
        GlasmioGroupedList(framed = false, content = content)
    }
}

/**
 * Apple iOS 26 原生推入/返回视差转场（对齐 Glasmio `IosNavigationMotion` 参数）：
 * - 临界阻尼弹簧（dampingRatio = 1f, stiffness = (2π / 0.3)² ≈ 438.65f）
 * - 推入（depth 增大）：新页从右侧 +100% 滑入，旧页向左 30% 视差退让并轻微压暗
 * - 返回（depth 减小）：当前页向右侧 +100% 滑出，底层页从 -30% 视差归位
 */
@Composable
fun <T> GlasmioPushNav(
    targetState: T,
    depthOf: (T) -> Int,
    modifier: Modifier = Modifier,
    label: String = "GlasmioPushNav",
    content: @Composable (T) -> Unit
) {
    val slideSpring = remember {
        spring<IntOffset>(dampingRatio = 1f, stiffness = 438.65f)
    }
    val fadeSpring = remember {
        spring<Float>(dampingRatio = 1f, stiffness = 438.65f)
    }
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        label = label,
        transitionSpec = {
            val forward = depthOf(targetState) >= depthOf(initialState)
            if (forward) {
                ContentTransform(
                    targetContentEnter = slideInHorizontally(slideSpring) { it },
                    initialContentExit = slideOutHorizontally(slideSpring) { -(it * 0.30f).toInt() } +
                        fadeOut(fadeSpring, targetAlpha = 0.88f),
                    targetContentZIndex = 1f
                )
            } else {
                ContentTransform(
                    targetContentEnter = slideInHorizontally(slideSpring) { -(it * 0.30f).toInt() } +
                        fadeIn(fadeSpring, initialAlpha = 0.88f),
                    initialContentExit = slideOutHorizontally(slideSpring) { it },
                    targetContentZIndex = 0f
                )
            }
        }
    ) { state ->
        content(state)
    }
}

/** 统一触感按压弹簧：手指轻压微缩至 0.972×、松手弹性回弹，拖动超 touchSlop 立刻取消不抢滚动。 */
fun Modifier.glasmioPressMotion(enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val scope = rememberCoroutineScope()
    val press = remember { Animatable(0f) }
    this
        .graphicsLayer {
            val s = 1f - 0.028f * press.value.coerceIn(0f, 1f)
            scaleX = s
            scaleY = s
        }
        .pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val upJob = scope.launch {
                    press.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                }
                var active = true
                while (active) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    val ch = ev.changes.firstOrNull { it.id == down.id }
                    if (ch == null || !ch.pressed || (ch.position - down.position).getDistance() > touchSlop) {
                        active = false
                    }
                }
                upJob.cancel()
                scope.launch {
                    press.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow))
                }
            }
        }
}

/**
 * Apple 官方白底/深灰卡片（1:1 对齐 Glasmio 示例 APP 的 GlasmioCard）：
 * 纯净高可读、连续超椭圆 26dp 圆角、自带按压弹性反馈，滚过悬浮底栏时直接参与真实玻璃折射。
 */
@Composable
fun GlasmioWhiteCard(
    modifier: Modifier = Modifier,
    shape: Shape = ContinuousRoundedRectangle(26.dp),
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.glasmioPressMotion() else Modifier)
            .glasmioGroupedListBackground(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * 1:1 复刻 Glasmio 示例首页「Materials」壁纸玻璃 Hero 卡：
 * 外框铺正式 3D 水晶折光壁纸（cand_c_light / cand_a_dark），内部悬浮真实 RegularMedium 液态玻璃板，
 * 在干净的 Apple 白底页面里提供极高辨识度的液态玻璃焦点。
 */
@Composable
fun GlasmioWallpaperHeroCard(
    modifier: Modifier = Modifier,
    height: Dp = 188.dp,
    outerShape: Shape = ContinuousRoundedRectangle(28.dp),
    innerShape: Shape = ContinuousRoundedRectangle(22.dp),
    innerInset: Dp = 14.dp,
    innerPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = GlasmioTheme.colors.isDark
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
    GlasmioBackdropHost(
        modifier = modifier
            .fillMaxWidth()
            .height(height * fontScale)
            .clip(outerShape),
        sampledContent = { GlasmioBackdropLayer(isDark = isDark) },
        overlayContent = {
            GlassSurface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(innerInset),
                shape = innerShape,
                material = NavigationGlassMaterial.RegularMedium,
                opticalHighlightBoost = if (isDark) 0.16f else 0.24f,
                onClick = onClick,
                contentAlignment = Alignment.TopStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                    content = content
                )
            }
        }
    )
}

/**
 * 手机端 Glasmio 标准页面骨架（1:1 对齐官方示例 SamplePinnedPage）：
 * - 默认铺 Apple 原生 groupedBackground（#F2F2F7 浅 / #000000 深）
 * - 独立录制 pageBackdrop 供顶部渐进模糊与悬浮玻璃返回/操作圆钮实时折射页面内容（不产生反馈环）
 * - [GlasmioOverscrollHost] 原生橡皮筋回弹 + [GlasmioVerticalScrollBar] 可拖拽滚动条
 * - 滚动折叠 [GlasmioLargeTitle]（56dp 收起 / 24dp 展开阈值弹簧）
 */
@Composable
fun GlasmioScrollPage(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    bottomExtra: Dp = 12.dp,
    spacing: Dp = 12.dp,
    backgroundColor: Color? = null,
    scrollState: ScrollState = rememberScrollState(),
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = GlasmioTheme.colors
    val pageBackdrop = rememberLayerBackdrop()
    val resolvedBg = backgroundColor ?: colors.groupedBackground
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = rememberContentBottomInset(extra = bottomExtra)
    val headerBlurActive by remember(scrollState) { derivedStateOf { scrollState.value > 8 } }
    val hasTopNavRow = onBack != null

    GlasmioOverscrollHost(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(pageBackdrop)
                    .trackBackdropPosition(pageBackdrop)
                    .background(resolvedBg)
                    .verticalScroll(scrollState)
                    .padding(
                        start = IosPageHorizontalPadding,
                        end = IosPageHorizontalPadding,
                        top = statusTop + if (hasTopNavRow) 58.dp else 6.dp,
                        bottom = bottom
                    ),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                GlasmioLargeTitle(
                    title = title,
                    subtitle = subtitle,
                    scrollState = scrollState,
                    trailing = if (hasTopNavRow) ({}) else trailing
                )
                content()
            }

            // 顶部渐进模糊背景（实时采样 pageBackdrop，滚动离开顶部时平滑淡入）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusTop + 58.dp)
                    .progressiveBlurBackdrop(
                        backdrop = pageBackdrop,
                        active = headerBlurActive,
                        alpha = { (scrollState.value / 110f).coerceIn(0f, 1f) }
                    )
            )

            // 固定顶栏：玻璃按钮采样 pageBackdrop，滚过卡片时按钮透明折射下方文字与色块
            CompositionLocalProvider(LocalGlassBackdrop provides pageBackdrop) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(54.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    if (onBack != null) {
                        Box(modifier = Modifier.align(Alignment.CenterStart)) {
                            GlassIconButton(
                                symbol = SfSymbol.ChevronBack,
                                contentDescription = "返回",
                                onClick = onBack,
                                iconSize = 18.dp
                            )
                        }
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            content = trailing
                        )
                    }
                    Text(
                        text = title,
                        style = IosTypography.headline,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                alpha = ((scrollState.value - 80f) / 48f).coerceIn(0f, 1f)
                            }
                    )
                }
            }

            // 右侧原生可拖拽滚动条
            GlasmioVerticalScrollBar(
                state = scrollState,
                modifier = Modifier.align(Alignment.CenterEnd),
                trackPadding = PaddingValues(top = statusTop + 58.dp, bottom = bottom)
            )
        }
    }
}

/** 玻璃圆形图标按钮（44dp，与 Glasmio 控件尺度一致）。 */
@Composable
fun GlassIconButton(
    symbol: SfSymbol,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = GlasmioTheme.colors.content,
    iconSize: Dp = 20.dp
) {
    GlasmioIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        size = LocalUiMetrics.current.iconButtonSize
    ) {
        io.github.neoruaa.glasmio.icons.SfIcon(
            symbol = symbol,
            contentDescription = contentDescription,
            tint = tint,
            size = iconSize
        )
    }
}

/** [GlassIconButton] 的字符串重载：systemName 走 [AppGlasmioIconResolver]，映射到项目自带的 MonoIcons。 */
@Composable
fun GlassIconButton(
    systemName: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = GlasmioTheme.colors.content,
    iconSize: Dp = 20.dp
) {
    GlasmioIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        size = LocalUiMetrics.current.iconButtonSize
    ) {
        SfIcon(
            systemName = systemName,
            contentDescription = contentDescription,
            tint = tint,
            size = iconSize
        )
    }
}

/**
 * 通用 Glasmio 底部 Sheet：顶部工具栏（标题 + 关闭）+ 带安全内边距的可滚动内容列。
 *
 * [LocalGlasmioSheetContentPadding] 由 GlasmioBottomSheet 按顶部栏高度和底部 inset 算好，
 * 内容不套它就会画到标题栏底下。
 */
@Composable
fun GlasmioSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    skipPartiallyExpanded: Boolean = false,
    fitContent: Boolean = true,
    scrollable: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    GlasmioBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        visible = visible,
        skipPartiallyExpanded = skipPartiallyExpanded,
        fitContent = fitContent,
        title = title,
        topBar = {
            GlasmioSheetTopToolbar(
                title = title,
                actions = {
                    actions()
                    GlasmioSheetToolbarButton(onClick = onDismiss) {
                        SfIcon(SfSymbol.Close, "关闭", size = 18.dp)
                    }
                }
            )
        }
    ) {
        val sheetPadding = LocalGlasmioSheetContentPadding.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(sheetPadding)
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

/** 玻璃胶囊文字按钮。文字色默认跟随 GlasmioButton 提供的内容色（Prominent 为白，Regular 为正文色）。 */
@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emphasis: GlassEmphasis = GlassEmphasis.Regular,
    size: GlasmioButtonSize = GlasmioButtonSize.Medium,
    contentColor: Color = Color.Unspecified
) {
    GlasmioButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        emphasis = emphasis,
        size = size
    ) {
        Text(
            text = text,
            style = IosTypography.subheadline,
            fontWeight = FontWeight.Medium,
            color = if (contentColor == Color.Unspecified) LocalContentColor.current else contentColor,
            maxLines = 1
        )
    }
}

/** 小胶囊标签（「沙河馆」「查询」「今天」这类），浅色加轻白雾底衬托高对比度，跟随玻璃主题取色。 */
@Composable
fun GlassTag(
    text: String,
    modifier: Modifier = Modifier,
    tint: Color = GlasmioTheme.colors.accent
) {
    val isDark = GlasmioTheme.colors.isDark
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (isDark) tint.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.72f))
            .background(if (isDark) Color.Transparent else tint.copy(alpha = 0.12f))
            .padding(horizontal = 9.dp, vertical = 3.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = IosTypography.caption2,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1
        )
    }
}

/**
 * 纯占位加载态：沿用全 App 统一的 [SmallLineLoadingIndicator] 小横线，
 * 绝不把带文案的加载提示替换成小横线。
 */
@Composable
fun GlasmioLoadingLine(
    modifier: Modifier = Modifier,
    color: Color = GlasmioTheme.colors.accent,
    width: Dp = 24.dp,
    height: Dp = 3.dp
) {
    SmallLineLoadingIndicator(color = color, width = width, height = height, modifier = modifier)
}

/** 文字操作入口（弱化的纯文字按钮，用于卡片内「刷新」「去预约」这类次级动作）。 */
@Composable
fun GlasmioTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = GlasmioTheme.colors.accent
) {
    Text(
        text = text,
        style = IosTypography.subheadline,
        fontWeight = FontWeight.Medium,
        color = if (enabled) color else GlasmioTheme.colors.tertiaryContent,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    )
}

/** 保留 Material 的 [LinearProgressIndicator]，只把配色换成 GlassColors。 */
@Composable
fun GlasmioLinearProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = GlasmioTheme.colors.accent
) {
    LinearProgressIndicator(
        progress = { fraction.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp)),
        color = color,
        trackColor = GlasmioTheme.colors.secondaryContent.copy(alpha = 0.18f)
    )
}

/** 通用居中提示块（空态 / 错误文案）。 */
@Composable
fun GlasmioInlineNotice(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    color: Color = GlasmioTheme.colors.secondaryContent
) {
    Text(
        text = text,
        style = IosTypography.subheadline,
        color = color,
        textAlign = textAlign,
        modifier = modifier
    )
}

/** 玻璃卡片里的图标 + 文字行（用于校园卡、课本入口这类带图标的引导条）。 */
@Composable
fun GlasmioLeadingIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = GlasmioTheme.colors.accent,
    size: Dp = 22.dp
) {
    androidx.compose.material3.Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.padding(end = 10.dp).width(size).height(size)
    )
}

/** 一段可复用的间距。 */
@Composable
fun GlasmioVSpace(height: Dp) {
    Spacer(Modifier.height(height))
}

/** 可选中的小胶囊（楼栋 / 节次 / 星期这类单选 chip）：真玻璃胶囊，选中为强调色 Prominent 玻璃。 */
@Composable
fun GlasmioChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GlasmioTheme.colors
    GlassSurface(
        modifier = modifier.heightIn(min = 34.dp),
        shape = RoundedCornerShape(50),
        emphasis = if (selected) GlassEmphasis.Prominent else GlassEmphasis.Regular,
        material = NavigationGlassMaterial.RegularSmall,
        opticalHighlightBoost = if (selected) 0f else 0.18f,
        onClick = onClick
    ) {
        Text(
            text = label,
            style = IosTypography.subheadline,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else colors.content,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

/** 玻璃输入框：浅色半透明底 + BasicTextField，返回键完成输入。 */
@Composable
fun GlasmioInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    val colors = GlasmioTheme.colors
    Box(
        modifier = modifier
            .clip(ContinuousRoundedRectangle(12.dp))
            .background(if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = IosTypography.body,
                color = colors.tertiaryContent,
                maxLines = 1
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = TextStyle(
                fontSize = IosTypography.body.fontSize,
                color = colors.content
            ),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(imeAction = if (singleLine) ImeAction.Done else ImeAction.Default),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
