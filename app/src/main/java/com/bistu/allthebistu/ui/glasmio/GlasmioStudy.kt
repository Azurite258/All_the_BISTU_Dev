package com.bistu.allthebistu.ui.glasmio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bistu.allthebistu.data.Course
import com.bistu.allthebistu.data.Source
import com.bistu.allthebistu.data.chaoxing.SyncReport
import com.bistu.allthebistu.data.event.UserEvent
import com.bistu.allthebistu.ui.icons.MonoIcons
import com.bistu.allthebistu.ui.schedule.DateUtils
import com.bistu.allthebistu.ui.schedule.ScheduleUiState
import com.bistu.allthebistu.ui.study.AgendaSlot
import com.bistu.allthebistu.ui.study.EventTimelineRow
import com.bistu.allthebistu.ui.study.TimelineRow
import com.bistu.allthebistu.ui.study.stateOf
import com.bistu.allthebistu.ui.study.weekdayLabel
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow

/**
 * 手机端「学习」页 1:1 Glasmio 官方混合设计版本：
 * - 页面骨架：GlasmioScrollPage（Apple #F2F2F7/#000000 groupedBackground + 折叠大标题 + 渐进模糊顶栏 + 滚动条 + 橡皮筋回弹）
 * - 顶卡 Hero：1:1 复刻示例首页「Materials」壁纸玻璃卡（3D 水晶壁纸底 + 悬浮 RegularMedium 液态玻璃板），
 *   严格保留 219fa1c 交互契约（作业未写 → 学习通，考试 → 教务考试页签，学期进度与空白不跳转，无底部小字）
 * - 今日日程：收进纯净 Apple 白底/深灰超椭圆卡片（消除裸贴底部的割裂感）
 * - 学习工具：超星学习通 + 电子课本合并为一张原生 GlasmioGroupedList（0.5dp 分隔线 + 圆角图标徽标 + 长按换号）
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GlasmioStudyScreen(
    uiState: ScheduleUiState,
    week: Int,
    totalWeeks: Int,
    todayDow: Int,
    agenda: List<AgendaSlot>,
    todayCourses: List<Course>,
    nowMinutes: Int,
    paletteIndex: Map<String, Int>,
    colorScheme: Int,
    isDark: Boolean,
    textbookCount: Int,
    chaoxingLoggedIn: Boolean,
    chaoxingSyncing: Boolean,
    chaoxingProgress: String,
    chaoxingReport: SyncReport?,
    onEventClick: (UserEvent) -> Unit,
    onAddEvent: () -> Unit,
    onOpenTextbooks: () -> Unit,
    onOpenChaoxing: () -> Unit,
    onReloginChaoxing: () -> Unit,
    onOpenExams: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GlasmioTheme.colors
    val data = uiState.loadResult?.data
    val source = uiState.loadResult?.source
    val todayShort = remember { DateUtils.todayIso().takeLast(5) }
    val examCount = remember(uiState.exams) {
        val now = System.currentTimeMillis()
        uiState.exams.count { it.hasTime && it.startAt > now }
    }

    GlasmioScrollPage(
        title = "学习",
        subtitle = "第 $week 周 · ${weekdayLabel(todayDow)} $todayShort",
        bottomExtra = 16.dp,
        spacing = 12.dp,
        trailing = {
            GlassIconButton(
                systemName = "plus",
                contentDescription = "添加日程",
                onClick = onAddEvent
            )
        },
        modifier = modifier
    ) {
        if (data == null) {
            GlasmioWhiteCard {
                Text(
                    text = "课表还没加载出来",
                    style = IosTypography.headline,
                    color = colors.content
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "去「课表」下拉刷新一下，今日日程会跟着出现",
                    style = IosTypography.footnote,
                    color = colors.secondaryContent
                )
            }
        } else {
            // 1. 顶部 Materials 同款壁纸玻璃 Hero 卡（保留 219fa1c 考试入口与仅作业未写跳学习通）
            GlasmioWallpaperHeroCard(
                innerInset = 12.dp,
                innerPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "学期进度",
                        style = IosTypography.headline,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.content
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "第 $week / $totalWeeks 周",
                        style = IosTypography.footnote,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondaryContent
                    )
                }
                Spacer(Modifier.height(10.dp))
                GlasmioLinearProgress(
                    fraction = if (totalWeeks > 0) week.toFloat() / totalWeeks.toFloat() else 0f
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左格：作业未写（唯一跳学习通入口）
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glasmioPressMotion(enabled = !chaoxingSyncing)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !chaoxingSyncing, onClick = onOpenChaoxing)
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            if (chaoxingSyncing) {
                                Box(
                                    modifier = Modifier.height(28.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    GlasmioLoadingLine(width = 28.dp, height = 3.5.dp)
                                }
                            } else {
                                val pendingValue = when {
                                    !chaoxingLoggedIn -> "—"
                                    chaoxingReport == null || chaoxingReport.fatal != null -> "—"
                                    else -> chaoxingReport.pendingCount.toString()
                                }
                                Text(
                                    text = pendingValue,
                                    style = IosTypography.title2,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.content
                                )
                            }
                            if (chaoxingLoggedIn && !chaoxingSyncing && chaoxingReport != null && chaoxingReport.fatal == null) {
                                Text(
                                    text = " 项",
                                    style = IosTypography.caption1,
                                    color = colors.secondaryContent,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "作业未写",
                                style = IosTypography.caption1,
                                color = colors.secondaryContent
                            )
                            Spacer(Modifier.width(3.dp))
                            SfIcon(
                                systemName = "chevron.right",
                                contentDescription = null,
                                size = 10.dp,
                                tint = colors.tertiaryContent
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .width(0.8.dp)
                            .height(34.dp)
                            .background(colors.separator)
                    )

                    // 右格：考试（直达教务考试页签）
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .glasmioPressMotion()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenExams)
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = examCount.toString(),
                                style = IosTypography.title2,
                                fontWeight = FontWeight.Bold,
                                color = colors.content
                            )
                            Text(
                                text = " 场",
                                style = IosTypography.caption1,
                                color = colors.secondaryContent,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "考试",
                                style = IosTypography.caption1,
                                color = colors.secondaryContent
                            )
                            Spacer(Modifier.width(3.dp))
                            SfIcon(
                                systemName = "chevron.right",
                                contentDescription = null,
                                size = 10.dp,
                                tint = colors.tertiaryContent
                            )
                        }
                    }
                }
            }

            // 2. 今日日程（收进纯净 Apple 白底/深灰卡片，彻底消除裸贴底色的割裂感）
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "今日日程",
                        style = IosTypography.subheadline,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.secondaryContent
                    )
                    if (source == Source.ASSETS) {
                        Spacer(Modifier.width(8.dp))
                        GlassTag(text = "示例数据", tint = Color(0xFFE65100))
                    }
                }
                GlasmioWhiteCard(contentPadding = 16.dp) {
                    if (agenda.isEmpty()) {
                        Text(
                            text = "今天没有课",
                            style = IosTypography.headline,
                            color = colors.content
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "第 $week 周今天是空的，可以安排点自己的事",
                            style = IosTypography.footnote,
                            color = colors.secondaryContent
                        )
                    } else {
                        agenda.forEachIndexed { i, slot ->
                            val isLast = i == agenda.lastIndex
                            when (slot) {
                                is AgendaSlot.CourseSlot -> TimelineRow(
                                    course = slot.course,
                                    state = stateOf(slot.course, todayCourses, nowMinutes),
                                    colorHex = slot.course.colorHex,
                                    paletteIndex = paletteIndex[slot.course.name],
                                    colorScheme = colorScheme,
                                    isDark = isDark,
                                    isLast = isLast,
                                    nowMinutes = nowMinutes
                                )
                                is AgendaSlot.EventSlot -> EventTimelineRow(
                                    event = slot.event,
                                    isLast = isLast,
                                    onClick = { onEventClick(slot.event) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. 学习工具：超星学习通 + 电子课本合并为 1 张原生 GlasmioGroupedList
            Column {
                GlasmioPreferenceGroupTitle("学习工具")
                GlasmioGroupedList {
                    val chaoxingSubtitle = when {
                        !chaoxingLoggedIn -> "登录后同步课程作业与通知"
                        chaoxingSyncing -> chaoxingProgress.ifBlank { "正在同步作业与通知…" }
                        chaoxingReport?.fatal != null -> "同步失败：${chaoxingReport.fatal}（点一下重登）"
                        chaoxingReport != null -> buildString {
                            if (chaoxingReport.pendingCount > 0) append("待交 ${chaoxingReport.pendingCount} 项")
                            else append("暂无待交作业")
                            val unread = chaoxingReport.unreadNotices ?: 0
                            if (unread > 0) append(" · 未读通知 $unread")
                        }
                        else -> "已登录 · 点一下查看作业（长按换号）"
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                enabled = !chaoxingSyncing,
                                onClick = onOpenChaoxing,
                                onLongClick = onReloginChaoxing
                            )
                    ) {
                        GlasmioListRow(
                            title = "超星学习通",
                            subtitle = chaoxingSubtitle,
                            leading = { StudyBadgeIcon(MonoIcons.Study, Color(0xFF007AFF)) },
                            showTopSeparator = false,
                            showDisclosure = true,
                            trailing = if (chaoxingSyncing) {
                                { GlasmioLoadingLine(width = 20.dp) }
                            } else {
                                {
                                    GlasmioTextAction(
                                        text = "考试",
                                        onClick = onOpenExams
                                    )
                                }
                            }
                        )
                    }
                    GlasmioListRow(
                        title = "电子课本",
                        subtitle = if (textbookCount > 0) "已导入 $textbookCount 本 PDF 教材" else "导入自己的 PDF 教材，内置阅读器",
                        detail = if (textbookCount > 0) "${textbookCount} 本" else null,
                        leading = { StudyBadgeIcon(MonoIcons.Textbook, Color(0xFFFF9500)) },
                        showTopSeparator = true,
                        onClick = onOpenTextbooks
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyBadgeIcon(icon: ImageVector, tint: Color) {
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
