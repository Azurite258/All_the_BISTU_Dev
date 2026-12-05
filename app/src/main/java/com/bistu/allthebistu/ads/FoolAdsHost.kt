package com.bistu.allthebistu.ads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bistu.allthebistu.data.ads.AdContent
import com.bistu.allthebistu.data.ads.AdPrefs
import com.bistu.allthebistu.data.ads.AdState
import com.bistu.allthebistu.data.ads.AdCreative
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 广告素材渲染：有图用图，没图就用 Compose 画一块彩色渐变占位。
 *
 * 等用户的图到位后，只要在 AdContent 里给对应广告位填 imageRes，
 * 这里会自动切成真图，不用改任何界面代码。
 */
@Composable
private fun AdArtwork(ad: AdCreative, modifier: Modifier = Modifier) {
    val res = ad.imageRes
    if (res != null) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = res),
            contentDescription = ad.title,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(Color(ad.placeholderColor)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "广告位招租\n（图还没到）",
                color = Color.White,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** 统一的小角标 */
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
 * 摇一摇 / 开屏共用的全屏广告。
 *
 * [onDismiss] 只对摇一摇广告有意义；开屏广告靠倒计时自动关。
 * 那个「跳过」按钮会躲：前两次点击它自己跑掉，第三次才真的关。
 */
@Composable
private fun FullScreenAd(
    ad: AdCreative,
    countdownSeconds: Int = 0,
    onCountdownEnd: () -> Unit = {},
    onDismiss: (() -> Unit)? = null
) {
    var seconds by remember { mutableIntStateOf(countdownSeconds) }
    var escapeX by remember { mutableFloatStateOf(0f) }
    var escapeY by remember { mutableFloatStateOf(0f) }
    var clickCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (countdownSeconds > 0) {
            for (i in countdownSeconds downTo 1) {
                delay(1000)
                seconds = i - 1
            }
            onCountdownEnd()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B12))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 角标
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = ad.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = ad.subtitle,
                color = Color.White.copy(0.75f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(36.dp))
            Button(
                onClick = {
                    clickCount++
                    if (clickCount >= 3) {
                        onDismiss?.invoke()
                        onCountdownEnd()
                    } else {
                        // 按钮每次点都会跑偏一点，第三次才让你关
                        escapeX += Random.nextFloat() * 160f - 80f
                        escapeY += Random.nextFloat() * 120f - 60f
                    }
                },
                modifier = Modifier.offset(x = escapeX.dp, y = escapeY.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF222233)
                )
            ) {
                Text(
                    when {
                        countdownSeconds > 0 && seconds > 0 -> "${ad.cta}（${seconds}）"
                        clickCount == 1 -> "再点一次"
                        clickCount == 2 -> "真的最后一次"
                        else -> ad.cta
                    }
                )
            }
        }
    }
}

/**
 * 右下角悬浮贴纸广告：能拖着走，但「×」很小而且会躲。
 */
@Composable
private fun StickerAd(onOpen: () -> Unit) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var closeJitter by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .offset(x = offsetX.dp, y = offsetY.dp)
            .size(78.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(AdContent.sticker.placeholderColor))
            .pointerInput(Unit) {
                detectDragGestures { _, dragAmount ->
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .clickable(onClick = onOpen),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("点我", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .offset(x = closeJitter.dp)
                    .size(20.dp)
                    .clickable { closeJitter += 12f },
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = Color.White.copy(0.8f), fontSize = 14.sp)
            }
        }
    }
}

/**
 * 广告宿主：挂在 AppRoot 根层，负责开屏广告、摇一摇检测、悬浮贴纸。
 *
 * 所有广告都受 [AdState.adsEnabled] 控制，逃生开关一关就全消失。
 */
@Composable
fun FoolAdsHost() {
    val context = LocalContext.current
    val prefs = remember { AdPrefs(context) }
    // 直接观察全局状态，不要在这里再存一份本地副本：
    // 「关于」页连点版本号会把 AdState 置 false，本地副本不跟着变的话贴纸会赖着不走
    LaunchedEffect(Unit) { AdState.adsEnabled = prefs.adsEnabled }
    val enabled = AdState.adsEnabled
    var showSplash by remember {
        mutableStateOf(enabled && !prefs.splashShown)
    }
    var showShake by remember { mutableStateOf(false) }

    DisposableEffect(enabled) {
        val detector = ShakeDetector { showShake = true }
        if (enabled) detector.register(context)
        onDispose { detector.unregister() }
    }

    if (!enabled) return

    AnimatedVisibility(visible = showSplash, enter = fadeIn(), exit = fadeOut()) {
        FullScreenAd(
            ad = AdContent.splash,
            countdownSeconds = 3,
            onCountdownEnd = {
                showSplash = false
                prefs.splashShown = true
            }
        )
    }

    AnimatedVisibility(visible = showShake, enter = fadeIn(), exit = fadeOut()) {
        FullScreenAd(
            ad = AdContent.shake,
            onDismiss = { showShake = false }
        )
    }

    if (!showSplash && !showShake) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 12.dp, bottom = 180.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            StickerAd(onOpen = { showShake = true })
        }
    }
}

/**
 * 页内横幅广告。放在课表页、学习页等地方。
 */
@Composable
fun AdBanner(
    ad: AdCreative,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    if (!AdState.adsEnabled) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(ad.placeholderColor).copy(alpha = 0.15f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AdArtwork(
            ad = ad,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(ad.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(ad.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AdBadge(ad.badge)
    }
}
