package com.bistu.allthebistu.data.ads

/**
 * 愚人节版所有广告位的内容都集中在这里。
 *
 * ⚠️ 图片位说明（等图）：
 * 每个 [AdCreative] 都有 `imageRes` 字段，现在是 null，界面会用 Compose 画一块渐变占位。
 * 把图片放进 `app/src/main/res/drawable/` 后，只需要把这里的 `imageRes` 改成
 * `R.drawable.你的图片名`，并把 import 补上，其它代码一行都不用动。
 */
data class AdCreative(
    val id: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    /** 角标文字，默认「广告」——愚人节也要讲基本法 */
    val badge: String = "广告",
    /** 占位背景色（ARGB 长整型），有图之后就不会再显示 */
    val placeholderColor: Long,
    /** 图片资源 id，null = 用占位 */
    val imageRes: Int? = null
)

object AdContent {

    /** 开屏广告：启动后强制看 3 秒，跳过按钮会「跳走」 */
    val splash = AdCreative(
        id = "splash",
        title = "愚人节快乐！",
        subtitle = "本 App 已被广告接管 3 秒钟，请保持微笑",
        cta = "跳过广告",
        placeholderColor = 0xFFEF5350
    )

    /** 摇一摇广告：晃手机触发，全屏，关闭按钮会躲你 */
    val shake = AdCreative(
        id = "shake",
        title = "摇到了！",
        subtitle = "恭喜你获得一次免费观看广告的机会",
        cta = "关闭广告",
        placeholderColor = 0xFF7E57C2
    )

    /** 课表页顶部横幅 */
    val scheduleBanner = AdCreative(
        id = "schedule_banner",
        title = "这节课由「差不多助学」冠名播出",
        subtitle = "点击领取 0 元优惠券（听完课再说）",
        cta = "立即领取",
        placeholderColor = 0xFFFFB300
    )

    /** 学习页横幅 */
    val studyBanner = AdCreative(
        id = "study_banner",
        title = "学业进度 31.3 / 160 学分",
        subtitle = "差距有点大，先放松一下看条广告吧",
        cta = "放松一下",
        placeholderColor = 0xFF26A69A
    )

    /** 右下角悬浮贴纸 */
    val sticker = AdCreative(
        id = "sticker",
        title = "点我",
        subtitle = "真的点我",
        cta = "×",
        placeholderColor = 0xFFFF7043
    )

    /** 学习页时间线里插进去的假日程（装饰，不进数据库） */
    val fakeAgenda = listOf(
        "19:00 收看愚人节特别节目" to "第 12 节 · 广告台",
        "22:00 洗漱并思考人生" to "第 13 节 · 人生台"
    )

    /** 我的页假设置行 */
    val fakeSetting = AdCreative(
        id = "fake_setting",
        title = "个性化广告推荐",
        subtitle = "已为你推荐 128 条",
        cta = "不可关闭",
        placeholderColor = 0xFF42A5F5
    )
}
