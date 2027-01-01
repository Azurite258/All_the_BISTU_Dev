package com.bistu.allthebistu.ui.glasmio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.bistu.allthebistu.R
import com.bistu.allthebistu.ui.adaptive.currentWindowWidthClass
import io.github.neoruaa.glasmio.core.GlasmioTheme

/**
 * 旧版「仅壁纸页」标记保留兼容；手机端 Glasmio 已统一铺默认柔光背景，不再逐页切换背景。
 */
class GlasmioWallpaperPageState {
    var wallpaper by mutableStateOf(false)
}

val LocalGlasmioPageWallpaper = staticCompositionLocalOf { GlasmioWallpaperPageState() }

@Composable
fun RememberGlasmioWallpaperPage(enabled: Boolean = true) {
    val state = LocalGlasmioPageWallpaper.current
    DisposableEffect(enabled) {
        if (enabled) state.wallpaper = true
        onDispose { if (enabled) state.wallpaper = false }
    }
}

/**
 * Glasmio 玻璃下方的采样源：手机端铺 App 一直用的默认背景——
 * 浅色是与 StyleGlow 同款的浅蓝/浅粉/浅绿三团柔光渐变，深色沿用流光壁纸；
 * 非手机宽度保持 groupedBackground 平底（平板布局已回退，不随手机改动）。
 */
@Composable
fun GlasmioBackdropLayer(isDark: Boolean, modifier: Modifier = Modifier) {
    if (!currentWindowWidthClass().usesNavRail) {
        if (isDark) {
            Image(
                painter = painterResource(R.drawable.glasmio_bg_dark),
                contentDescription = null,
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            StyleGlowLightBackdrop(modifier)
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(GlasmioTheme.colors.groupedBackground)
        )
    }
}

/** 与 [com.bistu.allthebistu.ui.theme.StyleGlow] 手机浅色同款：底色 + 三团柔光。 */
@Composable
private fun StyleGlowLightBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(color = Color(0xFFEDEFF5))
        fun glow(cx: Float, cy: Float, radius: Float, color: Color) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                    center = Offset(cx, cy),
                    radius = radius
                )
            )
        }
        glow(w * 0.12f, h * 0.02f, w * 1.18f, Color(0xFFD3E4FF))
        glow(w * 0.96f, h * 0.26f, w * 1.10f, Color(0xFFFFDAEE))
        glow(w * 0.44f, h * 1.06f, w * 1.28f, Color(0xFFD9F2E2))
    }
}
