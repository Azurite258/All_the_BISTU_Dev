package com.bistu.allthebistu.data.ads

/**
 * 广告素材类型 —— 等素材到位时只改这里，界面代码不用动。
 *
 * - [Placeholder]：现在所有广告位的状态，画一块彩色占位
 * - [Image]：放一张图到 res/drawable，填 R.drawable.xxx
 * - [Video]：放一段视频到 res/raw，填 R.raw.xxx，贴纸点开就会循环播放
 */
sealed interface AdMedia {
    data object Placeholder : AdMedia
    data class Image(val resId: Int) : AdMedia
    data class Video(val resId: Int) : AdMedia
}

/**
 * 一个广告位的内容。
 *
 * ⚠️ 素材接入点：
 * `imageRes` / `videoRes` 现在都是 null。把图片丢进 `res/drawable/`、视频丢进 `res/raw/`，
 * 然后给对应广告位填上 `R.drawable.xxx` / `R.raw.xxx` 即可。
 * [media] 会自动选优先级：视频 > 图片 > 占位。
 */
data class AdCreative(
    val id: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val badge: String = "广告",
    val placeholderColor: Long,
    val imageRes: Int? = null,
    val videoRes: Int? = null
) {
    val media: AdMedia
        get() = videoRes?.let { AdMedia.Video(it) }
            ?: imageRes?.let { AdMedia.Image(it) }
            ?: AdMedia.Placeholder
}

object AdContent {

    val splash = AdCreative(
        id = "splash",
        title = "Ciallo～(∠・ω< )⌒★",
        subtitle = "你的好感度 +1，但要先看完这条广告",
        cta = "跳过广告",
        badge = "赞助商",
        placeholderColor = 0xFFEF5350
    )

    val shake = AdCreative(
        id = "shake",
        title = "恭喜触发特殊 CG！",
        subtitle = "好感度达到 5 级，解锁广告剧情",
        cta = "关闭广告",
        badge = "CG 解锁",
        placeholderColor = 0xFF7E57C2
    )

    /** 屏幕中间跳脸广告（不占满全屏，随机弹） */
    val popUp = AdCreative(
        id = "popup",
        title = "选项出现了",
        subtitle = "① 看一条广告　② 再看一条广告",
        cta = "选择 ①",
        badge = "剧情选项",
        placeholderColor = 0xFFEC407A
    )

    /** 切 tab 时随机弹的插屏广告 */
    val interstitial = AdCreative(
        id = "interstitial",
        title = "你为什么直接看课表啊？",
        subtitle = "galgame 里不是这样的！要先提升好感度、送礼物、触发特殊事件……",
        cta = "我知道了",
        badge = "插屏广告",
        placeholderColor = 0xFF5C6BC0
    )

    /** 点贴纸后播放的视频广告（视频素材待接入） */
    val videoAd = AdCreative(
        id = "video_ad",
        title = "限定动画 PV",
        subtitle = "视频素材待接入，先听个响",
        cta = "关闭",
        badge = "视频广告",
        placeholderColor = 0xFF29B6F6
    )

    val winner = AdCreative(
        id = "winner",
        title = "恭喜获得「免广告一天」券！",
        subtitle = "点领取后生效（其实不会生效）",
        cta = "立即领取",
        badge = "幸运抽奖",
        placeholderColor = 0xFF66BB6A
    )

    val scheduleBanner = AdCreative(
        id = "schedule_banner",
        title = "这节课由「差不多助学」冠名播出",
        subtitle = "点击领取 0 元优惠券（听完课再说）",
        cta = "立即领取",
        placeholderColor = 0xFFFFB300
    )

    val studyBanner = AdCreative(
        id = "study_banner",
        title = "学业进度 31.3 / 160 学分",
        subtitle = "距离 True End 还差 128.7 学分，先看条广告压压惊",
        cta = "压压惊",
        placeholderColor = 0xFF26A69A
    )

    /** 右下角悬浮贴纸（会晃动，点开播视频） */
    val sticker = AdCreative(
        id = "sticker",
        title = "点我",
        subtitle = "真的点我",
        cta = "×",
        placeholderColor = 0xFFFF7043
    )

    val fakeSetting = AdCreative(
        id = "fake_setting",
        title = "个性化广告推荐",
        subtitle = "已为你推荐 128 条",
        cta = "不可关闭",
        placeholderColor = 0xFF42A5F5
    )

    /** galgame 风格的跳脸广告池，随机抽一条 */
    val galAds = listOf(
        AdCreative("gal_1", "Ciallo～(∠・ω< )⌒★", "今天也要开心哦～（好感度 +1）", "收下", badge = "幼驯染", placeholderColor = 0xFFF06292),
        AdCreative("gal_2", "你为什么直接点课表啊？", "galgame 里不是这样的！要先聊天、送礼物、升好感度……", "重新来过", badge = "告白事件", placeholderColor = 0xFF7986CB),
        AdCreative("gal_3", "保存进度？", "当前分歧：① 看广告　② 看更多广告", "存档", badge = "SAVE", placeholderColor = 0xFF4DB6AC),
        AdCreative("gal_4", "线路锁定", "恭喜进入【赞助商线】，本线共有 3 条广告等待解锁", "继续", badge = "路线开启", placeholderColor = 0xFFBA68C8),
        AdCreative("gal_5", "奏了奏了", "广告一闪而过，你没看清，但它真的播完了", "再看一次", badge = "星奏", placeholderColor = 0xFFFF8A65),
        AdCreative("gal_6", "好感度不足", "需要观看完整广告才能进入下一句对话", "乖乖看完", badge = "好感度", placeholderColor = 0xFF4FC3F7),
        AdCreative("gal_7", "这是 True End 吗？", "不是，True End 需要先看完这条广告", "获取 TE", badge = "TE 解锁", placeholderColor = 0xFFAED581),
        AdCreative("gal_8", "幼驯染线已开启", "她笑着递给你一张优惠券：请用看完广告来回应她的心意", "收下", badge = "幼驯染", placeholderColor = 0xFFFFD54F),
        AdCreative("gal_9", "选项耐久度不足", "系统提示：再看一条广告可恢复 1 点选项耐久", "恢复", badge = "系统", placeholderColor = 0xFF9575CD),
        AdCreative("gal_10", "废萌警告", "本广告剧情含量极低，但卖萌浓度超标", "接受", badge = "警告", placeholderColor = 0xFFF48FB1)
    )

    /** 学习页时间线里插进去的假日程（装饰，不进数据库） */
    val fakeAgenda = listOf(
        "19:00 收看愚人节特别节目" to "第 12 节 · 广告台",
        "22:00 洗漱并思考人生" to "第 13 节 · 人生台"
    )

    /** 随机抽一条 galgame 广告 */
    fun randomGal(): AdCreative = galAds.random()
}
