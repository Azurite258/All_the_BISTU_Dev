package com.bistu.allthebistu.ui.glasmio

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bistu.allthebistu.BuildConfig
import com.bistu.allthebistu.data.auth.SessionStore
import com.bistu.allthebistu.data.auth.TestAccount
import com.bistu.allthebistu.data.log.DiagnosticsExport
import com.bistu.allthebistu.data.prefs.AccentColor
import com.bistu.allthebistu.data.prefs.AppIconManager
import com.bistu.allthebistu.data.prefs.AppSettings
import com.bistu.allthebistu.data.prefs.AvatarStore
import com.bistu.allthebistu.data.prefs.CourseColorScheme
import com.bistu.allthebistu.data.prefs.CustomIconStore
import com.bistu.allthebistu.data.prefs.FontLevel
import com.bistu.allthebistu.data.prefs.SettingsStore
import com.bistu.allthebistu.data.prefs.ThemeMode
import com.bistu.allthebistu.data.prefs.WallpaperTone
import com.bistu.allthebistu.ui.adaptive.currentWindowWidthClass
import com.bistu.allthebistu.ui.icons.MonoIcons
import com.bistu.allthebistu.ui.login.AuthHolder
import com.bistu.allthebistu.ui.profile.AccountSheet
import com.bistu.allthebistu.ui.profile.AppIconSection
import com.bistu.allthebistu.ui.profile.DeveloperInfoFormatter
import com.bistu.allthebistu.ui.profile.ProfileSubpage
import com.bistu.allthebistu.ui.profile.clearAppCacheDir
import com.bistu.allthebistu.ui.profile.copyTextToClipboard
import com.bistu.allthebistu.ui.profile.directoryBytes
import com.bistu.allthebistu.ui.profile.rescheduleAllReminders
import com.bistu.allthebistu.ui.profile.versionCodeOf
import com.bistu.allthebistu.ui.profile.versionName
import com.bistu.allthebistu.ui.theme.AppAccent
import com.bistu.allthebistu.ui.theme.AppWallpaper
import com.bistu.allthebistu.ui.theme.UiStyle
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonLayout
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.GlasmioSliderTrackConfiguration
import io.github.neoruaa.glasmio.ui.glasmioGroupedListSeparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 手机端「我的」页及所有二级页的 1:1 Glasmio 官方 `DemoSettings` 重构版本。
 *
 * 严格遵循 Apple iOS 26 / Glasmio 官方示例设计：
 * - 页面背景采用系统 groupedBackground（浅 #F2F2F7 / 深 #000000）
 * - 分组卡片采用原生 GlasmioGroupedList + GlasmioListRow（0.5dp 内嵌分隔线 + iOS 设置圆角图标徽标）
 * - 页面切换走原生 GlasmioPushNav（iOS 26 临界阻尼弹簧 30% 视差推入/返回）
 * - 顶栏返回键与折叠大标题走 GlasmioScrollPage（圆形玻璃按钮实时折射下方内容）
 * - 弹窗全部常驻 + visible 驱动 GlasmioAlertDialog 弹簧出入场
 */
@Composable
internal fun GlasmioProfileScreen(
    settings: AppSettings,
    isLoggedIn: Boolean,
    avatar: Bitmap?,
    onAvatarChanged: () -> Unit,
    isDark: Boolean,
    currentPage: ProfileSubpage,
    onPageChange: (ProfileSubpage) -> Unit,
    onUiStyleChange: (Int) -> Unit,
    onThemeModeChange: (Int) -> Unit,
    onColorSchemeChange: (Int) -> Unit,
    onAccentColorChange: (Int) -> Unit,
    onFontLevelChange: (Int) -> Unit,
    onNicknameChange: (String) -> Unit,
    onWallpaperScrimChange: (Int) -> Unit,
    currentAppIcon: AppIconManager.Icon,
    onAppIconChange: (AppIconManager.Icon) -> Unit,
    customIcons: List<CustomIconStore.Item>,
    currentCustomId: String?,
    onPickCustomIcon: (Uri) -> Unit,
    onUseCustomIcon: (String) -> Unit,
    onRemoveCustomIcon: (String) -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onOpenAiSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAccountSheet by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showExportConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    GlasmioPushNav(
        targetState = currentPage,
        depthOf = { it.depth },
        modifier = modifier.fillMaxSize(),
        label = "GlasmioProfileNav"
    ) { page ->
        when (page) {
            ProfileSubpage.HOME -> GlasmioProfileHome(
                settings = settings,
                isLoggedIn = isLoggedIn,
                avatar = avatar,
                isDark = isDark,
                onAccountClick = { if (isLoggedIn) showAccountSheet = true else onLogin() },
                onOpenAppearance = { onPageChange(ProfileSubpage.APPEARANCE) },
                onOpenUiStyle = { onPageChange(ProfileSubpage.UI_STYLE) },
                onOpenAiSettings = onOpenAiSettings,
                onOpenAbout = { showAbout = true },
                onOpenDevMode = { onPageChange(ProfileSubpage.DEV_MODE) },
                onRequestLogout = { showLogoutConfirm = true }
            )

            ProfileSubpage.APPEARANCE -> GlasmioAppearancePage(
                settings = settings,
                isDark = isDark,
                onThemeModeChange = onThemeModeChange,
                onAccentColorChange = onAccentColorChange,
                onColorSchemeChange = onColorSchemeChange,
                onFontLevelChange = onFontLevelChange,
                onWallpaperScrimChange = onWallpaperScrimChange,
                currentAppIcon = currentAppIcon,
                onAppIconChange = onAppIconChange,
                customIcons = customIcons,
                currentCustomId = currentCustomId,
                onPickCustomIcon = onPickCustomIcon,
                onUseCustomIcon = onUseCustomIcon,
                onRemoveCustomIcon = onRemoveCustomIcon,
                onBack = { onPageChange(ProfileSubpage.HOME) }
            )

            ProfileSubpage.UI_STYLE -> GlasmioUiStylePage(
                current = settings.uiStyle,
                isDark = isDark,
                onSelect = onUiStyleChange,
                onBack = { onPageChange(ProfileSubpage.HOME) }
            )

            ProfileSubpage.DEV_MODE -> GlasmioDeveloperModePage(
                settings = settings,
                onExportDiagnostics = { showExportConfirm = true },
                onLogout = onLogout,
                onBack = { onPageChange(ProfileSubpage.HOME) }
            )
        }
    }

    GlasmioAccountSheet(
        visible = showAccountSheet,
        nickname = settings.nickname,
        avatar = avatar,
        onPickAvatar = onAvatarChanged,
        onDismiss = { showAccountSheet = false },
        onSave = { newNickname ->
            onNicknameChange(newNickname)
            showAccountSheet = false
        }
    )

    GlasmioAlertDialog(
        onDismissRequest = { showAbout = false },
        title = "关于与致谢",
        message = "All the BISTU · v${versionName(context)}\n\n" +
            "北京信息科技大学学生自制的课程表 App。课表、成绩、一卡通数据都直接来自学校系统，不经过任何第三方服务器。\n\n" +
            "登录使用学校统一身份认证（CAS + 国密 SM2），密码只在登录那一瞬使用，不会被保存。\n\n" +
            "Powered by Azurite & 待雪晴季\n同时感谢所有为本项目做出贡献的同学们！",
        visible = showAbout,
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = "关闭",
                onClick = { showAbout = false },
                role = GlasmioAlertButtonRole.Cancel
            )
        )
    )

    GlasmioAlertDialog(
        onDismissRequest = { showExportConfirm = false },
        title = "导出诊断信息",
        message = "会打包最近的运行日志（调试版附带接口原始响应）。分享前会自动脱敏学号、姓名、手机号、Cookie 与令牌为 <已隐藏>；仍请只发给可信的人。",
        visible = showExportConfirm,
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = "导出并分享",
                onClick = {
                    showExportConfirm = false
                    DiagnosticsExport.share(context)
                }
            ),
            GlasmioAlertButtonSpec(
                label = "取消",
                onClick = { showExportConfirm = false },
                role = GlasmioAlertButtonRole.Cancel
            )
        )
    )

    GlasmioAlertDialog(
        onDismissRequest = { showLogoutConfirm = false },
        title = "退出登录",
        message = "退出会清除本机保存的全部个人信息（登录状态、学号、课表缓存、一卡通数据、头像与昵称），确定退出吗？",
        visible = showLogoutConfirm,
        buttonLayout = GlasmioAlertButtonLayout.Stacked,
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = "退出并清除",
                onClick = {
                    showLogoutConfirm = false
                    onLogout()
                },
                role = GlasmioAlertButtonRole.Destructive
            ),
            GlasmioAlertButtonSpec(
                label = "取消",
                onClick = { showLogoutConfirm = false },
                role = GlasmioAlertButtonRole.Cancel
            )
        )
    )
}

@Composable
private fun GlasmioAccountSheet(
    visible: Boolean,
    nickname: String,
    avatar: Bitmap?,
    onPickAvatar: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = GlasmioTheme.colors
    var input by remember(nickname, visible) { mutableStateOf(nickname) }
    var noNickname by remember(nickname, visible) { mutableStateOf(nickname.isBlank()) }
    var pickFailed by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (AvatarStore.save(context, uri)) {
            pickFailed = false
            onPickAvatar()
        } else {
            pickFailed = true
        }
    }

    GlasmioSheet(
        title = "账号设置",
        onDismiss = onDismiss,
        visible = visible,
        fitContent = true,
        scrollable = true
    ) {
        Text(
            text = "头像和昵称只存在本机，不会同步到学校系统",
            style = IosTypography.footnote,
            color = colors.secondaryContent
        )

        GlasmioWhiteCard(contentPadding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .glasmioPressMotion()
                        .clip(CircleShape)
                        .background(colors.accent)
                        .clickable {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatar != null) {
                        Image(
                            bitmap = avatar.asImageBitmap(),
                            contentDescription = "头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text("北", style = IosTypography.title3, color = Color.White)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    GlasmioTextAction(
                        text = "更换头像",
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Text(
                        text = if (pickFailed) "这张图读不出来，换一张试试" else "从相册选，自动裁成圆形",
                        style = IosTypography.caption1,
                        color = if (pickFailed) colors.destructive else colors.secondaryContent
                    )
                }
            }
        }

        GlasmioGroupedList {
            io.github.neoruaa.glasmio.ui.GlasmioTextField(
                value = input,
                onValueChange = {
                    noNickname = false
                    input = it.take(SettingsStore.NICKNAME_MAX_LENGTH)
                },
                placeholder = "输入昵称"
            )
            io.github.neoruaa.glasmio.preference.GlasmioSwitchPreference(
                title = { Text("不设置昵称") },
                description = "卡片上只显示「信息科大同学」",
                checked = noNickname,
                onCheckedChange = { checked ->
                    noNickname = checked
                    if (checked) input = ""
                },
                showTopSeparator = true,
                switchContentDescription = "不设置昵称"
            )
        }

        GlassPillButton(
            text = "保存",
            onClick = { onSave(if (noNickname) "" else input.trim()) },
            emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Prominent,
            size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Large,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun GlasmioProfileHome(
    settings: AppSettings,
    isLoggedIn: Boolean,
    avatar: Bitmap?,
    isDark: Boolean,
    onAccountClick: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenUiStyle: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDevMode: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val context = LocalContext.current
    val colors = GlasmioTheme.colors
    val studentNo = remember(isLoggedIn) {
        if (isLoggedIn) SessionStore(context).loadUsername() else ""
    }
    val maskedNo = remember(studentNo) {
        if (studentNo.length <= 6) studentNo else studentNo.take(4) + "****" + studentNo.takeLast(4)
    }

    GlasmioScrollPage(
        title = "我的",
        bottomExtra = 16.dp,
        spacing = 12.dp
    ) {
        // 账号卡（带圆形头像容器与按压弹簧）
        GlasmioWhiteCard(
            onClick = onAccountClick,
            contentPadding = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLoggedIn) colors.accent
                            else colors.accent.copy(alpha = if (isDark) 0.24f else 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatar != null) {
                        Image(
                            bitmap = avatar.asImageBitmap(),
                            contentDescription = "头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = "北",
                            style = IosTypography.title3,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLoggedIn) Color.White else colors.accent
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !isLoggedIn -> "未登录"
                            settings.nickname.isNotBlank() -> settings.nickname
                            else -> "信息科大同学"
                        },
                        style = IosTypography.headline,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.content
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when {
                            !isLoggedIn -> "点这里登录学校统一身份认证"
                            maskedNo.isNotBlank() -> "学号 $maskedNo · 点这里改头像和昵称"
                            else -> "点这里修改头像和昵称"
                        },
                        style = IosTypography.footnote,
                        color = colors.secondaryContent
                    )
                }
                SfIcon(
                    systemName = "chevron.right",
                    contentDescription = null,
                    size = 14.dp,
                    tint = colors.tertiaryContent
                )
            }
        }

        Column {
            GlasmioPreferenceGroupTitle("个性化")
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "外观",
                    detail = "壁纸 · 字体",
                    leading = { SettingsIconBadge(MonoIcons.Gallery, Color(0xFF5856D6)) },
                    showTopSeparator = false,
                    onClick = onOpenAppearance
                )
                GlasmioListRow(
                    title = "界面风格",
                    leading = { SettingsIconBadge(MonoIcons.AiChat, Color(0xFF007AFF)) },
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StyleSwatchMiniDots(style = settings.uiStyle, isDark = isDark)
                            Text(
                                text = UiStyle.displayLabel(settings.uiStyle, isTablet = false),
                                style = IosTypography.body,
                                color = colors.secondaryContent
                            )
                        }
                    },
                    showDisclosure = true,
                    onClick = onOpenUiStyle
                )
            }
        }

        Column {
            GlasmioPreferenceGroupTitle("功能与关于")
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "API Key 设置",
                    detail = if (settings.hasAiKey) "已配置" else "未配置",
                    leading = { SettingsIconBadge(MonoIcons.Settings, Color(0xFFAF52DE)) },
                    showTopSeparator = false,
                    onClick = onOpenAiSettings
                )
                GlasmioListRow(
                    title = "关于与致谢",
                    detail = "v${versionCodeOf(context)}",
                    leading = { SettingsIconBadge(MonoIcons.Info, Color(0xFF30B0C7)) },
                    onClick = onOpenAbout
                )
                GlasmioListRow(
                    title = "开发者模式",
                    detail = "诊断与调试",
                    leading = { SettingsIconBadge(MonoIcons.Notes, Color(0xFF636366)) },
                    onClick = onOpenDevMode
                )
            }
        }

        if (isLoggedIn) {
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "退出登录",
                    titleColor = colors.destructive,
                    titleAlignment = TextAlign.Center,
                    showTopSeparator = false,
                    showDisclosure = false,
                    onClick = onRequestLogout
                )
            }
        }
    }
}

@Composable
private fun GlasmioAppearancePage(
    settings: AppSettings,
    isDark: Boolean,
    onThemeModeChange: (Int) -> Unit,
    onAccentColorChange: (Int) -> Unit,
    onColorSchemeChange: (Int) -> Unit,
    onFontLevelChange: (Int) -> Unit,
    onWallpaperScrimChange: (Int) -> Unit,
    currentAppIcon: AppIconManager.Icon,
    onAppIconChange: (AppIconManager.Icon) -> Unit,
    customIcons: List<CustomIconStore.Item>,
    currentCustomId: String?,
    onPickCustomIcon: (Uri) -> Unit,
    onUseCustomIcon: (String) -> Unit,
    onRemoveCustomIcon: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val colors = GlasmioTheme.colors

    var localScrim by remember(settings.wallpaperScrim) {
        mutableIntStateOf(WallpaperTone.sanitize(settings.wallpaperScrim))
    }
    var wallpaperError by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        wallpaperError = if (AppWallpaper.set(context, uri)) null else "这张图读不出来，换一张试试"
    }

    GlasmioScrollPage(
        title = "外观",
        onBack = onBack,
        bottomExtra = 40.dp,
        spacing = 10.dp
    ) {
        Column {
            GlasmioPreferenceGroupTitle("壁纸与图标")
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "全局壁纸",
                    subtitle = if (AppWallpaper.enabled) "已开启，全页面生效" else "从相册选一张铺底",
                    leading = { SettingsIconBadge(MonoIcons.Gallery, Color(0xFF34C759)) },
                    showTopSeparator = false,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlasmioTextAction(
                                text = if (AppWallpaper.enabled) "更换" else "选择",
                                onClick = {
                                    picker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            if (AppWallpaper.enabled) {
                                GlasmioTextAction(
                                    text = "移除",
                                    color = colors.destructive,
                                    onClick = { AppWallpaper.clear(context) }
                                )
                            }
                        }
                    },
                    showDisclosure = false
                )
                if (AppWallpaper.enabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glasmioGroupedListSeparator(colors.separator, horizontalInset = 20.dp)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("蒙层强度", style = IosTypography.subheadline, color = colors.secondaryContent)
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "$localScrim%",
                                style = IosTypography.subheadline,
                                fontWeight = FontWeight.Medium,
                                color = colors.accent
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        GlasmioSlider(
                            value = localScrim.toFloat(),
                            onValueChange = { v ->
                                val snapped = ((v / 5f).roundToInt() * 5).coerceIn(0, 100)
                                if (snapped != localScrim) {
                                    localScrim = snapped
                                    onWallpaperScrimChange(snapped)
                                }
                            },
                            valueRange = 0f..100f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                wallpaperError?.let { err ->
                    Text(
                        text = err,
                        style = IosTypography.caption1,
                        color = colors.destructive,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glasmioGroupedListSeparator(colors.separator, horizontalInset = 20.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "应用图标",
                        style = IosTypography.subheadline,
                        color = colors.secondaryContent,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    AppIconSection(
                        current = currentAppIcon,
                        onSelect = onAppIconChange,
                        customIcons = customIcons,
                        currentCustomId = currentCustomId,
                        onPickCustom = onPickCustomIcon,
                        onUseCustom = onUseCustomIcon,
                        onRemoveCustom = onRemoveCustomIcon
                    )
                }
            }
        }

        Column {
            GlasmioPreferenceGroupTitle("主题与显示")
            GlasmioGroupedList {
                // 1. 主题模式
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("主题模式", style = IosTypography.body, color = colors.content)
                    GlasmioSegmented(
                        items = listOf(
                            ThemeMode.SYSTEM to "跟随系统",
                            ThemeMode.LIGHT to "浅色",
                            ThemeMode.DARK to "深色"
                        ),
                        selected = settings.themeMode,
                        onSelected = onThemeModeChange,
                        modifier = Modifier.fillMaxWidth(),
                        height = 36.dp
                    )
                }

                // 2. 强调色（精致双环玻璃光晕，去掉生硬黑圈）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glasmioGroupedListSeparator(colors.separator, horizontalInset = 20.dp)
                        .padding(horizontal = 20.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("强调色", style = IosTypography.body, color = colors.content)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(AccentColor.COUNT) { index ->
                            val selected = settings.accentColor == index
                            val swatch = AppAccent.baseColor(index)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .glasmioPressMotion()
                                    .clip(CircleShape)
                                    .then(
                                        if (selected) Modifier.border(2.dp, swatch.copy(alpha = 0.72f), CircleShape)
                                        else Modifier
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onAccentColorChange(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (selected) 24.dp else 26.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                            }
                        }
                    }
                }

                // 3. 课程配色
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glasmioGroupedListSeparator(colors.separator, horizontalInset = 20.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("课程配色", style = IosTypography.body, color = colors.content)
                    GlasmioSegmented(
                        items = listOf(
                            CourseColorScheme.FOLLOW_STYLE to "跟随",
                            CourseColorScheme.SCHOOL to "学校",
                            CourseColorScheme.MORANDI to "莫兰迪",
                            CourseColorScheme.DOPAMINE to "多巴胺"
                        ),
                        selected = settings.colorScheme,
                        onSelected = onColorSchemeChange,
                        modifier = Modifier.fillMaxWidth(),
                        height = 36.dp
                    )
                }

                // 4. 字体大小（磁吸 3 档透镜滑块）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glasmioGroupedListSeparator(colors.separator, horizontalInset = 20.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val level = FontLevel.sanitize(settings.fontLevel)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("字体大小", style = IosTypography.body, color = colors.content)
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = FontLevel.label(level),
                            style = IosTypography.subheadline,
                            fontWeight = FontWeight.Medium,
                            color = colors.accent
                        )
                    }
                    val trackConfig = remember {
                        GlasmioSliderTrackConfiguration(
                            numberOfTicks = 3,
                            allowsTickValuesOnly = true
                        )
                    }
                    GlasmioSlider(
                        value = level.toFloat(),
                        onValueChange = { v ->
                            val next = v.roundToInt().coerceIn(0, 2)
                            if (next != level) onFontLevelChange(next)
                        },
                        valueRange = 0f..2f,
                        trackConfiguration = trackConfig,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("小", style = IosTypography.caption1, color = colors.secondaryContent)
                        Spacer(Modifier.weight(1f))
                        Text("标准", style = IosTypography.caption1, color = colors.secondaryContent)
                        Spacer(Modifier.weight(1f))
                        Text("大", style = IosTypography.caption1, color = colors.secondaryContent)
                    }
                }
            }
        }

        Text(
            text = "所有改动立刻生效，无需保存，直接返回即可。",
            style = IosTypography.caption1,
            color = colors.secondaryContent,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun GlasmioUiStylePage(
    current: Int,
    isDark: Boolean,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = GlasmioTheme.colors

    GlasmioScrollPage(
        title = "界面风格",
        onBack = onBack,
        bottomExtra = 16.dp,
        spacing = 12.dp
    ) {
        Column {
            GlasmioPreferenceGroupTitle("选择外观")
            GlasmioGroupedList {
                UiStyle.all.forEachIndexed { index, style ->
                    val selected = current == style
                    GlasmioListRow(
                        title = UiStyle.displayLabel(style, isTablet = false),
                        subtitle = UiStyle.displayTagline(style, isTablet = false),
                        leading = { StyleSwatchMiniDots(style = style, isDark = isDark) },
                        showTopSeparator = index > 0,
                        showDisclosure = false,
                        trailing = {
                            if (selected) {
                                SfIcon(
                                    systemName = "checkmark",
                                    contentDescription = "已选中",
                                    size = 17.dp,
                                    tint = colors.accent
                                )
                            }
                        },
                        onClick = { onSelect(style) }
                    )
                }
            }
        }

        Text(
            text = "切换后立刻生效，课块颜色也跟着换成这套风格配好的那份；如果你在「外观 → 课程配色」里自己改过，会按风格独立记住。",
            style = IosTypography.caption1,
            color = colors.secondaryContent,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun GlasmioDeveloperModePage(
    settings: AppSettings,
    onExportDiagnostics: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = GlasmioTheme.colors
    val widthClass = currentWindowWidthClass()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val vName = remember { versionName(context) }
    val vCode = remember { versionCodeOf(context) }
    val deviceSummary = remember(vName, vCode, widthClass, screenWidthDp) {
        DeveloperInfoFormatter.formatDeviceInfo(
            versionName = vName,
            versionCode = vCode,
            packageName = context.packageName,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            widthClassLabel = widthClass.name,
            screenWidthDp = screenWidthDp
        )
    }
    var cacheBytes by remember { mutableLongStateOf(0L) }
    var filesBytes by remember { mutableLongStateOf(0L) }
    var refreshTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshTick) {
        val (c, f) = withContext(Dispatchers.IO) {
            directoryBytes(context.cacheDir) to directoryBytes(context.filesDir)
        }
        cacheBytes = c
        filesBytes = f
    }

    GlasmioScrollPage(
        title = "开发者模式",
        onBack = onBack,
        bottomExtra = 32.dp,
        spacing = 12.dp
    ) {
        Column {
            GlasmioPreferenceGroupTitle("版本与设备")
            GlasmioGroupedList {
                GlasmioListRow(title = "版本", detail = "$vName ($vCode)", showTopSeparator = false, showDisclosure = false)
                GlasmioListRow(title = "包名", detail = context.packageName, showDisclosure = false)
                GlasmioListRow(title = "设备", detail = "${Build.MANUFACTURER} ${Build.MODEL}", showDisclosure = false)
                GlasmioListRow(title = "系统", detail = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", showDisclosure = false)
                GlasmioListRow(title = "窗口", detail = "${widthClass.name} (${screenWidthDp}dp)", showDisclosure = false)
            }
        }

        Column {
            GlasmioPreferenceGroupTitle("存储统计")
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "应用缓存",
                    detail = DeveloperInfoFormatter.formatBytes(cacheBytes),
                    showTopSeparator = false,
                    showDisclosure = false
                )
                GlasmioListRow(
                    title = "本地数据",
                    detail = DeveloperInfoFormatter.formatBytes(filesBytes),
                    showDisclosure = false
                )
            }
        }

        Column {
            GlasmioPreferenceGroupTitle("本地工具")
            GlasmioGroupedList {
                GlasmioListRow(
                    title = "复制版本与设备信息",
                    showTopSeparator = false,
                    onClick = { copyTextToClipboard(context, "device_info", deviceSummary) }
                )
                GlasmioListRow(
                    title = "导出诊断信息",
                    onClick = onExportDiagnostics
                )
                GlasmioListRow(
                    title = "清理应用缓存",
                    onClick = {
                        scope.launch {
                            val freed = withContext(Dispatchers.IO) { clearAppCacheDir(context) }
                            refreshTick++
                            Toast.makeText(
                                context,
                                "已清理 ${DeveloperInfoFormatter.formatBytes(freed)} 缓存",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                GlasmioListRow(
                    title = "重建课程与作业提醒",
                    onClick = {
                        rescheduleAllReminders(context)
                        Toast.makeText(context, "已触发提醒重排", Toast.LENGTH_SHORT).show()
                    }
                )
                if (BuildConfig.DEBUG && TestAccount.ENABLED) {
                    val inDemo = AuthHolder.isTestSession
                    GlasmioListRow(
                        title = if (inDemo) "退出演示数据模式（Debug）" else "进入演示数据模式（Debug）",
                        titleColor = if (inDemo) colors.destructive else colors.accent,
                        onClick = {
                            if (inDemo) {
                                onLogout()
                                Toast.makeText(context, "已退出演示模式", Toast.LENGTH_SHORT).show()
                            } else {
                                AuthHolder.setTestSession(context, TestAccount.newProfile())
                                Toast.makeText(context, "已切换到演示数据", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(29.dp)
            .clip(ContinuousRoundedRectangle(8.dp))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun StyleSwatchMiniDots(style: Int, isDark: Boolean) {
    val dots = remember(style, isDark) { UiStyle.swatch(style, isDark) }
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        dots.forEach { c ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(0.5.dp, Color.Black.copy(alpha = 0.12f), CircleShape)
            )
        }
    }
}
