package com.bistu.allthebistu.ads

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.bistu.allthebistu.data.ads.AdContent
import com.bistu.allthebistu.data.ads.AdCreative
import com.bistu.allthebistu.data.ads.AdMedia
import com.bistu.allthebistu.data.ads.AdPrefs
import com.bistu.allthebistu.data.ads.AdState
import kotlinx.coroutines.delay
import kotlin.random.Random

/** 打开广告落地页（游戏官网）。没有链接就什么都不做。 */
private fun openLink(context: Context, url: String?) {
    if (url.isNullOrBlank()) return
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        Toast.makeText(context, "打不开链接：$url", Toast.LENGTH_SHORT).show()
    }
}

/**
 * 广告素材渲染：视频 > 图片 > 彩色占位。
 */
@Composable
private fun AdArtwork(ad: AdCreative, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val m = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    when (val media = ad.media) {
        is AdMedia.Video -> {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse("android.resource://${ctx.packageName}/${media.resId}"))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = m.clip(RoundedCornerShape(12.dp))
            )
        }
        is AdMedia.Image -> {
            // 官方竖版封面（600x900）走 Crop 铺满；横版宣传图走 Fit，避免把人物裁掉。
            val painter = painterResource(id = media.resId)
            val intrinsic = painter.intrinsicSize
            val ratio = if (intrinsic.height > 0f) intrinsic.width / intrinsic.height else 1f
            Image(
                painter = painter,
                contentDescription = ad.title,
                modifier = m.clip(RoundedCornerShape(12.dp)),
                contentScale = if (ratio > 1.2f) ContentScale.Fit else ContentScale.Crop
            )
        }
        AdMedia.Placeholder -> Box(
            modifier = m.background(Color(ad.placeholderColor)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "AD",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun AdBadge(text: String) {
    Box(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(text = text, color = Color.White, fontSize = 9.sp)
    }
}

/**
 * 全屏广告（开屏 / 摇一摇 / 插屏共用）。
 *
 * - 有落地页的广告：点图片或「前往官网」跳转，下面有「关闭广告」。
 * - 没有落地页的整活广告：按钮会躲，点 5 次才关。
 */
@Composable
private fun FullScreenAd(
    ad: AdCreative,
    countdownSeconds: Int = 0,
    onCountdownEnd: () -> Unit = {},
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var seconds by remember { mutableIntStateOf(countdownSeconds) }
    var escapeX by remember { mutableFloatStateOf(0f) }
    var escapeY by remember { mutableFloatStateOf(0f) }
    var buttonScale by remember { mutableFloatStateOf(1f) }
    var clickCount by remember { mutableIntStateOf(0) }
    val hasLink = ad.linkUrl != null

    LaunchedEffect(Unit) {
        if (countdownSeconds > 0) {
            for (i in countdownSeconds downTo 1) {
                delay(1000)
                seconds = i - 1
                if (i == 3) {
                    delay(1200)
                    seconds = 4
                }
            }
            onCountdownEnd()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B12))
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdBadge(ad.badge)
                Spacer(Modifier.width(8.dp))
                if (countdownSeconds > 0) {
                    Text("广告剩余 ${seconds.coerceAtLeast(0)} 秒", color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            AdArtwork(
                ad = ad,
                modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(18.dp)),
                onClick = if (hasLink) ({ openLink(context, ad.linkUrl) }) else null
            )
            Spacer(Modifier.height(20.dp))
            Text(ad.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(ad.subtitle, color = Color.White.copy(0.75f), fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))

            if (hasLink) {
                Button(
                    onClick = { openLink(context, ad.linkUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF222233)
                    )
                ) { Text(ad.cta) }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { onDismiss?.invoke(); onCountdownEnd() }) {
                    Text("关闭广告", color = Color.White.copy(0.6f), fontSize = 13.sp)
                }
            } else {
                Button(
                    onClick = {
                        clickCount++
                        if (clickCount >= 5) {
                            onDismiss?.invoke()
                            onCountdownEnd()
                        } else {
                            escapeX += Random.nextFloat() * 200f - 100f
                            escapeY += Random.nextFloat() * 160f - 80f
                            buttonScale = (buttonScale - 0.1f).coerceAtLeast(0.6f)
                        }
                    },
                    modifier = Modifier.offset(x = escapeX.dp, y = escapeY.dp).scale(buttonScale),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF222233)
                    )
                ) {
                    Text(
                        when {
                            countdownSeconds > 0 && seconds > 0 -> "${ad.cta}（${seconds}）"
                            clickCount == 0 -> ad.cta
                            clickCount < 4 -> "再点一次（还差 ${5 - clickCount} 次）"
                            else -> "最后一次，真关"
                        }
                    )
                }
            }
        }
    }
}

/**
 * 屏幕中间跳脸广告。点图片/按钮跳落地页，右上角「×」点三次才关。
 */
@Composable
private fun PopUpAd(ad: AdCreative, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var appeared by remember { mutableStateOf(false) }
    var jitter by remember { mutableFloatStateOf(0f) }
    var taps by remember { mutableIntStateOf(0) }
    val hasLink = ad.linkUrl != null

    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.5f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 320f),
        label = "popup_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                .padding(16.dp)
                .scale(scale)
                .graphicsLayer { rotationZ = jitter },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                AdBadge(ad.badge)
                Text(
                    "×", fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable {
                        taps++
                        jitter = Random.nextFloat() * 12f - 6f
                        if (taps >= 3) onDismiss()
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            AdArtwork(
                ad = ad,
                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)),
                onClick = if (hasLink) ({ openLink(context, ad.linkUrl) }) else null
            )
            Spacer(Modifier.height(14.dp))
            Text(ad.title, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(ad.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (hasLink) openLink(context, ad.linkUrl)
                    else { taps++; if (taps >= 3) onDismiss() }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text(ad.cta) }
        }
    }
}

/**
 * 点贴纸后弹出的广告页：展示一条真实游戏广告，可跳官网。
 */
@Composable
private fun AdPageOverlay(ad: AdCreative, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08080E))
            .clickable(
                enabled = true,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
            AdBadge(ad.badge)
            Spacer(Modifier.height(16.dp))
            AdArtwork(
                ad = ad,
                modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(14.dp)),
                onClick = ({ openLink(context, ad.linkUrl) })
            )
            Spacer(Modifier.height(20.dp))
            Text(ad.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(ad.subtitle, color = Color.White.copy(0.7f), fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { openLink(context, ad.linkUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF222233)
                    )
                ) { Text(ad.cta) }
                TextButton(onClick = onDismiss) {
                    Text("关闭", color = Color.White.copy(0.6f))
                }
            }
        }
    }
}

/**
 * 右下角悬浮贴纸：晃动 + 旋转，点一下弹出广告页。
 *
 * 注意：这里**不要**用 detectDragGestures——它会把点击事件吃掉，
 * 导致贴纸点不开。贴纸本来就一直在动，拖动也没什么意义。
 */
@Composable
private fun StickerAd(onOpen: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "sticker_shake")
    val rotation by infinite.animateFloat(
        initialValue = -12f, targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sticker_rotation"
    )
    val bob by infinite.animateFloat(
        initialValue = 0f, targetValue = -12f,
        animationSpec = infiniteRepeatable(tween(360, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sticker_bob"
    )

    Box(
        modifier = Modifier
            // 位移放进 graphicsLayer：不参与布局，不会因为每帧移动而让点击落空
            .graphicsLayer {
                rotationZ = rotation
                translationY = bob
            }
            .size(78.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(AdContent.sticker.placeholderColor))
            .clickable(onClick = onOpen),
        contentAlignment = Alignment.Center
    ) {
        Text("点我", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * 广告宿主：开屏、摇一摇、中间跳脸、切 tab 插屏、晃动贴纸、广告页。
 */
@Composable
fun FoolAdsHost() {
    val context = LocalContext.current
    val prefs = remember { AdPrefs(context) }
    LaunchedEffect(Unit) { AdState.adsEnabled = prefs.adsEnabled }
    val enabled = AdState.adsEnabled

    val splashAd = remember { AdContent.randomReal() }
    var showSplash by remember { mutableStateOf(enabled && !prefs.splashShown) }
    var showShake by remember { mutableStateOf(false) }
    var showPopUp by remember { mutableStateOf(false) }
    var popUpAd by remember { mutableStateOf(AdContent.popUp) }
    var showAdPage by remember { mutableStateOf(false) }
    var adPageAd by remember { mutableStateOf(AdContent.atri) }
    var showInterstitial by remember { mutableStateOf(false) }
    var interstitialAd by remember { mutableStateOf(AdContent.interstitial) }

    DisposableEffect(enabled) {
        val detector = ShakeDetector { showShake = true }
        if (enabled) detector.register(context)
        onDispose { detector.unregister() }
    }

    // 每隔 15~35 秒，屏幕中间跳一张广告，9 秒后自动消失
    LaunchedEffect(enabled) {
        while (enabled) {
            delay(Random.nextLong(15_000, 35_000))
            if (enabled && !showSplash && !showShake && !showAdPage && !showInterstitial) {
                popUpAd = AdContent.randomGal()
                showPopUp = true
                delay(9_000)
                showPopUp = false
            }
        }
    }

    // 切 tab 35% 概率插屏
    val tick = AdState.tabSwitchTick
    LaunchedEffect(tick) {
        if (tick > 0 && enabled && Random.nextFloat() < 0.35f) {
            interstitialAd = AdContent.randomGal()
            showInterstitial = true
        }
    }

    val blocking = showSplash || showShake || showAdPage || showInterstitial || showPopUp
    BackHandler(enabled = blocking) {
        Toast.makeText(context, "返回键已被广告占用 :)", Toast.LENGTH_SHORT).show()
    }

    if (!enabled) return

    AnimatedVisibility(visible = showSplash, enter = fadeIn(), exit = fadeOut()) {
        FullScreenAd(
            ad = splashAd,
            countdownSeconds = 5,
            onCountdownEnd = {
                showSplash = false
                prefs.splashShown = true
            }
        )
    }
    AnimatedVisibility(visible = showShake, enter = fadeIn(), exit = fadeOut()) {
        FullScreenAd(ad = AdContent.shake, onDismiss = { showShake = false })
    }
    AnimatedVisibility(visible = showAdPage, enter = fadeIn(), exit = fadeOut()) {
        AdPageOverlay(ad = adPageAd, onDismiss = { showAdPage = false })
    }
    AnimatedVisibility(visible = showInterstitial, enter = fadeIn(), exit = fadeOut()) {
        FullScreenAd(ad = interstitialAd, onDismiss = { showInterstitial = false })
    }
    AnimatedVisibility(visible = showPopUp, enter = scaleIn(), exit = scaleOut()) {
        PopUpAd(ad = popUpAd, onDismiss = { showPopUp = false })
    }

    if (!blocking) {
        Box(
            modifier = Modifier.fillMaxSize().padding(end = 12.dp, bottom = 180.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            StickerAd(onOpen = {
                adPageAd = AdContent.randomReal()
                showAdPage = true
            })
        }
    }
}

/**
 * 页内横幅广告。
 */
@Composable
fun AdBanner(
    ad: AdCreative,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    if (!AdState.adsEnabled) return
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(ad.placeholderColor).copy(alpha = 0.15f))
            .clickable {
                onClick()
                openLink(context, ad.linkUrl)
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AdArtwork(ad = ad, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(ad.title, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
            Text(ad.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AdBadge(ad.badge)
    }
}
