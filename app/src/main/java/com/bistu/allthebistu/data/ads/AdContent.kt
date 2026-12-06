package com.bistu.allthebistu.data.ads

import com.bistu.allthebistu.R

/**
 * 广告素材类型 —— 素材到位时只改这里，界面代码不用动。
 */
sealed interface AdMedia {
    data object Placeholder : AdMedia
    data class Image(val resId: Int) : AdMedia
    data class Video(val resId: Int) : AdMedia
}

/**
 * 一个广告位的内容。
 *
 * 素材接入点：`imageRes`（res/drawable）、`videoRes`（res/raw）、`linkUrl`（点击跳转的官网）。
 */
data class AdCreative(
    val id: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val badge: String = "广告",
    val placeholderColor: Long,
    val imageRes: Int? = null,
    val videoRes: Int? = null,
    /** 点击图片/按钮跳转的地址，null = 不跳转 */
    val linkUrl: String? = null
) {
    val media: AdMedia
        get() = videoRes?.let { AdMedia.Video(it) }
            ?: imageRes?.let { AdMedia.Image(it) }
            ?: AdMedia.Placeholder
}

object AdContent {

    // ══════ 真实游戏广告（用户提供的素材） ══════

    /** ATRI -My Dear Moments- */
    val atri = AdCreative(
        id = "atri",
        title = "欢迎购买高性能萝卜子",
        subtitle = "《ATRI -My Dear Moments-》现已发售",
        cta = "前往官网",
        badge = "新作发售",
        placeholderColor = 0xFF64B5F6,
        imageRes = R.drawable.ad_atri,
        linkUrl = "https://atri-mdm.com/"
    )

    /** 爱上火车 / まいてつ */
    val maitetsu = AdCreative(
        id = "maitetsu",
        title = "欢迎来御一夜铁路游玩",
        subtitle = "《爱上火车》御一夜观光指南",
        cta = "前往官网",
        badge = "圣地巡礼",
        placeholderColor = 0xFF8D6E63,
        imageRes = R.drawable.ad_maitetsu,
        linkUrl = "https://hikarifield.co.jp/maitetsu_lastrun/"
    )

    /** 开屏广告随机从这两条里选 */
    val realAds = listOf(atri, maitetsu)

    // ══════ 整活广告位 ══════

    val shake = AdCreative(
        id = "shake",
        title = "夏日祭限定企划",
        subtitle = "穿上浴衣的她，在烟火下等你",
        cta = "关闭广告",
        badge = "夏季特典",
        placeholderColor = 0xFF7E57C2
    )

    /** 屏幕中间跳脸广告的兜底（会被随机池替换） */
    val popUp = AdCreative(
        id = "popup",
        title = "夏日、海风、还有她",
        subtitle = "今夏最值得玩的恋爱冒险，现已发售",
        cta = "了解更多",
        badge = "新作推荐",
        placeholderColor = 0xFFEC407A
    )

    /** 切 tab 插屏的兜底 */
    val interstitial = AdCreative(
        id = "interstitial",
        title = "TRUE END 只差你的一次选择",
        subtitle = "多结局恋爱冒险，你的选择决定结局",
        cta = "开始游戏",
        badge = "剧情向",
        placeholderColor = 0xFF5C6BC0
    )

    /** 点贴纸后弹出的广告页（优先展示真实游戏广告） */
    val videoAd = AdCreative(
        id = "video_ad",
        title = "限定动画 PV",
        subtitle = "视频素材待接入，先看看图",
        cta = "关闭",
        badge = "视频广告",
        placeholderColor = 0xFF29B6F6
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

    /** 右下角悬浮贴纸（会晃动，点开播广告） */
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

    /** 学习页时间线里插进去的假日程（装饰，不进数据库） */
    val fakeAgenda = listOf(
        "19:00 收看愚人节特别节目" to "第 12 节 · 广告台",
        "22:00 洗漱并思考人生" to "第 13 节 · 人生台"
    )

    /**
     * 跳脸广告随机池：两条真实游戏广告 + 一组 galgame 风格宣传语。
     * 全部是「像广告」的推销口吻，不写「再看一次广告」这种自嘲文案。
     */
    val galAds = listOf(
        atri,
        maitetsu,
        AdCreative("gal_1", "Ciallo～(∠・ω< )⌒★", "《魔女的夜宴》—— 那个口头禅，你也会记住", "前往了解", badge = "人气作品", placeholderColor = 0xFFF06292),
        AdCreative("gal_2", "夏日、海风、还有她", "一场不会结束的夏天，一段说不出口的告白", "开始游戏", badge = "夏日限定", placeholderColor = 0xFF7986CB),
        AdCreative("gal_3", "把心动存进存档位", "SAVE / LOAD，这次别再选错了", "立即体验", badge = "多结局", placeholderColor = 0xFF4DB6AC),
        AdCreative("gal_4", "幼驯染线已开启", "青梅竹马的夏天，从一句「早上好」开始", "进入路线", badge = "幼驯染", placeholderColor = 0xFFBA68C8),
        AdCreative("gal_5", "这场雨停之后，我就告白", "雨天、教室、还有没说完的那句话", "继续剧情", badge = "名场面", placeholderColor = 0xFFFF8A65),
        AdCreative("gal_6", "TRUE END 只差你的一次选择", "多结局恋爱冒险，你的选择决定结局", "开始游戏", badge = "剧情向", placeholderColor = 0xFF4FC3F7),
        AdCreative("gal_7", "废萌警告", "本作含大量可爱成分，请谨慎游玩", "我还是要点", badge = "萌系", placeholderColor = 0xFFAED581),
        AdCreative("gal_8", "她的笑容，只在这个夏天", "限定特典进行中，错过再等一年", "查看特典", badge = "期间限定", placeholderColor = 0xFFFFD54F),
        AdCreative("gal_9", "你收到了一封来自她的信", "拆开看看？说不定是告白哦", "拆开信件", badge = "互动", placeholderColor = 0xFF9575CD),
        AdCreative("gal_10", "深夜两点，她还在等你", "睡前故事型恋爱冒险，助眠又上头", "继续阅读", badge = "深夜档", placeholderColor = 0xFFF48FB1)
    )

    /** 随机抽一条跳脸广告 */
    fun randomGal(): AdCreative = galAds.random()

    /** 随机一条真实游戏广告（开屏 / 贴纸用） */
    fun randomReal(): AdCreative = realAds.random()
}
