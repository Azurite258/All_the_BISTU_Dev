package com.bistu.allthebistu.ui.glasmio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bistu.allthebistu.data.ExamArrangement
import com.bistu.allthebistu.data.chaoxing.ChaoxingWork
import com.bistu.allthebistu.data.chaoxing.NoticeItem
import com.bistu.allthebistu.data.chaoxing.SyncReport
import com.bistu.allthebistu.data.chaoxing.WorkStatus
import com.bistu.allthebistu.data.examCountdownText
import com.bistu.allthebistu.data.examPlaceText
import com.bistu.allthebistu.data.examWhenText
import com.bistu.allthebistu.ui.chaoxing.DueBucket
import com.bistu.allthebistu.ui.chaoxing.WorkFilter
import com.bistu.allthebistu.ui.chaoxing.bucketOf
import com.bistu.allthebistu.ui.chaoxing.dueText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.glasmioGroupedListSeparator
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 手机端「作业与考试」清单页的 1:1 Glasmio 官方原生风格重构版本：
 * - 页面骨架：GlasmioScrollPage（Apple 分组底色 + 圆形玻璃返回/同步按钮 + 折叠大标题 + 渐进模糊 + 滚动条 + 橡皮筋回弹）
 * - 顶部分段：GlasmioSegmented 透镜滑动切换「作业 / 考试 / 通知」
 * - 列表分组：GlasmioPreferenceGroupTitle + GlasmioGroupedList（0.5dp 内嵌分隔线）+ GlasmioWhiteCard
 * - 弹窗：常驻 GlasmioAlertDialog（弹簧出入场）
 */
@Composable
internal fun GlasmioWorksScreen(
    tab: Int,
    onTabChange: (Int) -> Unit,
    workFilter: WorkFilter,
    onWorkFilterChange: (WorkFilter) -> Unit,
    now: Long,
    report: SyncReport?,
    loggedIn: Boolean,
    syncing: Boolean,
    syncProgress: String,
    jwxtExams: List<ExamArrangement>,
    jwxtExamsLoading: Boolean,
    jwxtExamsError: String?,
    jwxtExamsFetchedAt: Long,
    jwxtLoggedIn: Boolean,
    onBack: () -> Unit,
    onSync: () -> Unit,
    onRefreshJwxtExams: () -> Unit,
    onOpenWork: (ChaoxingWork) -> Unit,
    onOpenNotice: (NoticeItem) -> Unit,
    ignoredCount: Int,
    onIgnoreWork: (ChaoxingWork) -> Unit,
    onRestoreIgnored: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = GlasmioTheme.colors
    val busy = if (tab == 1) jwxtExamsLoading else syncing

    var confirmIgnore by remember { mutableStateOf<ChaoxingWork?>(null) }
    var lastIgnoreTarget by remember { mutableStateOf<ChaoxingWork?>(null) }
    if (confirmIgnore != null) lastIgnoreTarget = confirmIgnore

    val subtitle = when {
        jwxtExamsLoading && !syncing -> "正在拉考试安排…"
        syncing -> syncProgress.ifBlank { "正在同步…" }
        tab == 1 && jwxtExamsFetchedAt > 0L -> "教务考试 · 更新于 ${formatShortTime(jwxtExamsFetchedAt)}"
        else -> null
    }

    GlasmioScrollPage(
        title = "作业与考试",
        subtitle = subtitle,
        onBack = onBack,
        bottomExtra = 28.dp,
        spacing = 12.dp,
        trailing = {
            if (busy) {
                GlasmioLoadingLine(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    width = 22.dp
                )
            } else {
                GlassIconButton(
                    symbol = SfSymbol.ArrowClockwise,
                    contentDescription = "同步",
                    onClick = { if (tab == 1) onRefreshJwxtExams() else onSync() },
                    iconSize = 18.dp
                )
            }
        },
        modifier = modifier
    ) {
        GlasmioSegmented(
            items = listOf(
                0 to "作业 ${report?.pendingCount ?: 0}",
                1 to "考试 ${jwxtExams.size}",
                2 to "通知 ${report?.unreadNotices ?: 0}"
            ),
            selected = tab,
            onSelected = onTabChange,
            modifier = Modifier.fillMaxWidth(),
            height = 38.dp
        )

        when {
            tab == 0 && (report == null || report.fatal != null) -> {
                GlasmioWorksEmptyCard(
                    title = if (!loggedIn) "还没登录学习通" else "还没有数据",
                    body = report?.fatal ?: "点右上角刷新拉一次，之后每次打开都会先显示上次结果",
                    actionLabel = if (loggedIn) "立即同步" else null,
                    onAction = if (loggedIn) onSync else null
                )
            }

            tab == 0 -> GlasmioWorksTabContent(
                report = requireNotNull(report),
                now = now,
                filter = workFilter,
                onFilterChange = onWorkFilterChange,
                onOpenWork = onOpenWork,
                ignoredCount = ignoredCount,
                onRequestIgnore = { confirmIgnore = it },
                onRestoreIgnored = onRestoreIgnored
            )

            tab == 1 -> GlasmioExamsTabContent(
                now = now,
                exams = jwxtExams,
                loading = jwxtExamsLoading,
                error = jwxtExamsError,
                fetchedAt = jwxtExamsFetchedAt,
                jwxtLoggedIn = jwxtLoggedIn,
                onRefreshJwxt = onRefreshJwxtExams
            )

            else -> GlasmioNoticesTabContent(
                notices = report?.notices.orEmpty(),
                error = report?.noticeError,
                loggedIn = loggedIn,
                syncing = syncing,
                onSync = onSync,
                onOpenNotice = onOpenNotice
            )
        }
    }

    val ignoreWork = lastIgnoreTarget
    GlasmioAlertDialog(
        onDismissRequest = { confirmIgnore = null },
        title = "忽略这条作业？",
        message = if (ignoreWork != null) {
            "「${ignoreWork.title.ifBlank { ignoreWork.courseName }}」会从列表和待交数量里隐藏。\n" +
                "同步回来的数据本身不受影响，筛选栏右侧的「已忽略」可以随时恢复。"
        } else "",
        visible = confirmIgnore != null,
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = "忽略",
                onClick = {
                    confirmIgnore?.let(onIgnoreWork)
                    confirmIgnore = null
                },
                role = GlasmioAlertButtonRole.Destructive
            ),
            GlasmioAlertButtonSpec(
                label = "取消",
                onClick = { confirmIgnore = null },
                role = GlasmioAlertButtonRole.Cancel
            )
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlasmioWorksTabContent(
    report: SyncReport,
    now: Long,
    filter: WorkFilter,
    onFilterChange: (WorkFilter) -> Unit,
    onOpenWork: (ChaoxingWork) -> Unit,
    ignoredCount: Int,
    onRequestIgnore: (ChaoxingWork) -> Unit,
    onRestoreIgnored: () -> Unit
) {
    val colors = GlasmioTheme.colors
    val all = report.allWorks
    val done = remember(all) { all.filter { it.status == WorkStatus.DONE } }
    val pending = remember(all) { all.filter { it.status != WorkStatus.DONE } }
    val works = when (filter) {
        WorkFilter.PENDING -> pending
        WorkFilter.DONE -> done
        WorkFilter.ALL -> all
    }
    val grouped = remember(works, now) {
        works.groupBy { bucketOf(it.dueAt, now) }
            .toSortedMap(compareBy { it.ordinal })
    }

    // 筛选行
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlasmioChoicePill(
            label = "未完成 ${pending.size}",
            selected = filter == WorkFilter.PENDING,
            onClick = { onFilterChange(WorkFilter.PENDING) }
        )
        GlasmioChoicePill(
            label = "已完成 ${done.size}",
            selected = filter == WorkFilter.DONE,
            onClick = { onFilterChange(WorkFilter.DONE) }
        )
        GlasmioChoicePill(
            label = "全部 ${all.size}",
            selected = filter == WorkFilter.ALL,
            onClick = { onFilterChange(WorkFilter.ALL) }
        )
    }

    if (report.overdueCount > 0 || ignoredCount > 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (report.overdueCount > 0) {
                Text(
                    text = "${report.overdueCount} 条已逾期",
                    style = IosTypography.caption1,
                    fontWeight = FontWeight.Medium,
                    color = colors.destructive
                )
            }
            Spacer(Modifier.weight(1f))
            if (ignoredCount > 0) {
                GlasmioTextAction(
                    text = "已忽略 $ignoredCount · 恢复",
                    onClick = onRestoreIgnored,
                    color = colors.accent
                )
            }
        }
    }

    if (works.isEmpty()) {
        GlasmioWorksEmptyCard(
            title = when (filter) {
                WorkFilter.PENDING -> "没有未完成的作业"
                WorkFilter.DONE -> "还没有已完成的作业"
                WorkFilter.ALL -> "一条作业都没有"
            },
            body = when (filter) {
                WorkFilter.PENDING -> "都交完了，或者这门课本来就没作业"
                WorkFilter.DONE -> "交过之后会自动出现在这里"
                WorkFilter.ALL -> "点右上角刷新拉一次"
            }
        )
        return
    }

    grouped.forEach { (bucket, list) ->
        Column {
            GlasmioPreferenceGroupTitle("${bucket.label} · ${list.size}")
            GlasmioGroupedList {
                list.forEachIndexed { index, work ->
                    val isDone = work.status == WorkStatus.DONE
                    val overdue = !isDone && work.dueAt != null && work.dueAt < now
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (index > 0) Modifier.glasmioGroupedListSeparator(colors.separator, horizontalInset = 18.dp)
                                else Modifier
                            )
                            .glasmioPressMotion()
                            .combinedClickable(
                                onClick = { onOpenWork(work) },
                                onLongClick = { onRequestIgnore(work) }
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = work.courseName,
                                style = IosTypography.caption1,
                                color = colors.secondaryContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(8.dp))
                            GlasmioWorkStatusTag(work.status)
                            Spacer(Modifier.weight(1f))
                            SfIcon(
                                systemName = "chevron.right",
                                contentDescription = null,
                                size = 12.dp,
                                tint = colors.tertiaryContent
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = work.title.ifBlank { "（无标题作业）" },
                            style = IosTypography.body,
                            fontWeight = FontWeight.Medium,
                            color = if (isDone) colors.secondaryContent else colors.content,
                            textDecoration = if (isDone) TextDecoration.LineThrough else null,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dueText(work.dueAt, now, work.remainText),
                            style = IosTypography.caption1,
                            color = if (overdue) colors.destructive else colors.secondaryContent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlasmioWorkStatusTag(status: WorkStatus) {
    val colors = GlasmioTheme.colors
    val (label, tint) = when (status) {
        WorkStatus.PENDING -> "未交" to Color(0xFFE65100)
        WorkStatus.PEER_REVIEW -> "待互评" to colors.accent
        WorkStatus.GRADING -> "待批阅" to colors.accent
        WorkStatus.DONE -> "已完成" to Color(0xFF2E7D32)
        WorkStatus.UNKNOWN -> "未知" to colors.secondaryContent
    }
    GlassTag(text = label, tint = tint)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlasmioExamsTabContent(
    now: Long,
    exams: List<ExamArrangement>,
    loading: Boolean,
    error: String?,
    fetchedAt: Long,
    jwxtLoggedIn: Boolean,
    onRefreshJwxt: () -> Unit
) {
    val colors = GlasmioTheme.colors
    val upcoming = remember(exams, now) {
        exams.filterNot { it.isFinished(now) }.sortedWith(compareBy { it.startAt })
    }
    val finished = remember(exams, now) {
        exams.filter { it.isFinished(now) }.sortedByDescending { it.startAt }
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "教务考试安排 · ${exams.size}",
                style = IosTypography.footnote,
                fontWeight = FontWeight.Medium,
                color = colors.secondaryContent
            )
            Spacer(Modifier.weight(1f))
            val trailing = when {
                loading -> "拉取中…"
                fetchedAt > 0L -> "更新于 ${formatShortTime(fetchedAt)}"
                else -> null
            }
            if (trailing != null) {
                Text(
                    text = trailing,
                    style = IosTypography.caption1,
                    color = colors.tertiaryContent
                )
            }
        }
    }

    if (exams.isEmpty()) {
        GlasmioWorksEmptyCard(
            title = when {
                loading -> "正在拉考试安排…"
                !jwxtLoggedIn -> "还没登录教务"
                error != null -> "考试安排没拉下来"
                else -> "这学期没有排考试"
            },
            body = when {
                loading -> "一般一两秒"
                !jwxtLoggedIn -> "考试时间地点是教务系统的数据，登录后才有"
                error != null -> "教务接口这次没返回数据，点这里再查一次；详细原因在「我的 → 诊断日志」"
                else -> "等教务排考后会出现在这里；也可以点这里再查一次"
            },
            actionLabel = if (loading) null else "重新查询",
            onAction = if (loading) null else onRefreshJwxt
        )
        return
    }

    upcoming.forEach { exam ->
        GlasmioExamCard(exam = exam, now = now)
    }

    if (finished.isNotEmpty()) {
        Column {
            GlasmioPreferenceGroupTitle("已考完 · ${finished.size}")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                finished.forEach { exam ->
                    GlasmioExamCard(exam = exam, now = now)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlasmioExamCard(exam: ExamArrangement, now: Long) {
    val colors = GlasmioTheme.colors
    val context = LocalContext.current
    val countdown = examCountdownText(exam.startAt, exam.endAt, now)
    val finished = exam.isFinished(now)
    val soon = exam.hasTime && !finished && countdown.startsWith("今天")
    val place = examPlaceText(exam.room, exam.seatNo)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glasmioPressMotion()
            .combinedClickable(
                onClick = {
                    val text = listOfNotNull(
                        exam.courseName,
                        examWhenText(exam.startAt, exam.endAt, exam.timeText).takeIf { it.isNotBlank() },
                        place.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    copyExamText(context, text, "已复制考试信息")
                },
                onLongClick = {
                    val text = listOfNotNull(
                        exam.courseName,
                        exam.examType.takeIf { it.isNotBlank() },
                        examWhenText(exam.startAt, exam.endAt, exam.timeText).takeIf { it.isNotBlank() },
                        place.takeIf { it.isNotBlank() },
                        exam.note.takeIf { it.isNotBlank() }
                    ).joinToString("\n")
                    copyExamText(context, text, "已复制完整考试信息")
                }
            )
    ) {
        GlasmioWhiteCard(contentPadding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exam.courseName,
                    style = IosTypography.headline,
                    fontWeight = FontWeight.SemiBold,
                    color = if (finished) colors.secondaryContent else colors.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (exam.examType.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    GlassTag(
                        text = exam.examType,
                        tint = if (finished) colors.secondaryContent else colors.accent
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = countdown,
                    style = IosTypography.title3,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        finished -> colors.secondaryContent
                        soon -> colors.destructive
                        else -> colors.accent
                    }
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = examWhenText(exam.startAt, exam.endAt, exam.timeText),
                    style = IosTypography.caption1,
                    color = colors.secondaryContent
                )
            }
            if (place.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = place,
                    style = IosTypography.subheadline,
                    color = if (finished) colors.secondaryContent else colors.content
                )
            }
            if (exam.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = exam.note,
                    style = IosTypography.caption1,
                    color = colors.secondaryContent
                )
            }
        }
    }
}

@Composable
private fun GlasmioNoticesTabContent(
    notices: List<NoticeItem>,
    error: String?,
    loggedIn: Boolean,
    syncing: Boolean,
    onSync: () -> Unit,
    onOpenNotice: (NoticeItem) -> Unit
) {
    val colors = GlasmioTheme.colors
    val sorted = remember(notices) {
        notices.sortedWith(
            compareByDescending<NoticeItem> { it.unread }
                .thenByDescending { it.publishedAt }
        )
    }
    var expandedKey by rememberSaveable { mutableStateOf("") }

    if (sorted.isEmpty()) {
        GlasmioWorksEmptyCard(
            title = when {
                syncing -> "正在读通知…"
                !loggedIn -> "还没登录学习通"
                error != null -> "通知没拉下来"
                else -> "没有通知"
            },
            body = error ?: if (!loggedIn) "登录学习通后，同步时会一起把通知读进来" else "点右上角刷新拉一次",
            actionLabel = if (syncing || !loggedIn) null else "立即同步",
            onAction = if (syncing || !loggedIn) null else onSync
        )
        return
    }

    if (error != null) {
        GlasmioWhiteCard(contentPadding = 14.dp) {
            Text(
                text = error,
                style = IosTypography.caption1,
                color = colors.destructive
            )
        }
    }

    GlasmioGroupedList {
        sorted.forEachIndexed { index, notice ->
            val key = if (notice.id.isNotBlank()) "id:${notice.id}"
            else "c:${notice.title.hashCode()}:${notice.sender.hashCode()}:${notice.publishedAt}"
            val expanded = expandedKey.isNotEmpty() && expandedKey == key
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (index > 0) Modifier.glasmioGroupedListSeparator(colors.separator, horizontalInset = 18.dp)
                        else Modifier
                    )
                    .glasmioPressMotion()
                    .clickable {
                        if (notice.url != null) onOpenNotice(notice)
                        else expandedKey = if (expanded) "" else key
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notice.unread) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.accent)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = notice.title.ifBlank { "（无标题通知）" },
                        style = IosTypography.body,
                        fontWeight = if (notice.unread) FontWeight.SemiBold else FontWeight.Medium,
                        color = colors.content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                val meta = listOfNotNull(
                    notice.sender.takeIf { it.isNotBlank() },
                    notice.timeText.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = meta,
                        style = IosTypography.caption1,
                        color = colors.secondaryContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (notice.summary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = notice.summary,
                        style = IosTypography.footnote,
                        lineHeight = 18.sp,
                        color = colors.secondaryContent,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (notice.url != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "点开看原文 →",
                        style = IosTypography.caption1,
                        fontWeight = FontWeight.Medium,
                        color = colors.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun GlasmioWorksEmptyCard(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = GlasmioTheme.colors
    GlasmioWhiteCard(contentPadding = 18.dp) {
        Text(
            text = title,
            style = IosTypography.headline,
            fontWeight = FontWeight.SemiBold,
            color = colors.content
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = body,
            style = IosTypography.subheadline,
            color = colors.secondaryContent
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            GlassPillButton(
                text = actionLabel,
                onClick = onAction,
                emphasis = GlassEmphasis.Prominent,
                size = GlasmioButtonSize.Medium
            )
        }
    }
}

private val WORKS_CLOCK = DateTimeFormatter.ofPattern("HH:mm")
private val WORKS_DATE_CLOCK = DateTimeFormatter.ofPattern("MM-dd HH:mm")

private fun formatShortTime(at: Long): String {
    val zone = ZoneId.systemDefault()
    val t = Instant.ofEpochMilli(at).atZone(zone)
    val today = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone).toLocalDate()
    return if (t.toLocalDate() == today) t.format(WORKS_CLOCK) else t.format(WORKS_DATE_CLOCK)
}

private fun copyExamText(context: Context, text: String, message: String) {
    if (text.isBlank()) return
    runCatching {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("exam", text))
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
