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
 * 素材接入点：`imageRes`（res/drawable）、`videoRes`（res/raw）、`linkUrl`（点击跳转的商店页）。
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

/**
 * 广告内容库。
 *
 * 图片全部是各作品在 Steam 商店的官方竖版封面（library_600x900），
 * 点击跳对应的 Steam 商店页 —— 比官网稳，官网经常关站。
 */
object AdContent {

    private const val STEAM = "https://store.steampowered.com/app/"

    // ══════════════════════════════════════════
    // 真实 galgame 广告（官方封面 + Steam 商店页）
    // ══════════════════════════════════════════

    /** ATRI -My Dear Moments- */
    val atri = AdCreative(
        id = "atri",
        title = "欢迎购买高性能萝卜子",
        subtitle = "《ATRI -My Dear Moments-》现已发售",
        cta = "前往商店",
        badge = "新作发售",
        placeholderColor = 0xFF64B5F6,
        imageRes = R.drawable.ad_atri,
        linkUrl = "${STEAM}1230140/"
    )

    /** 爱上火车 / まいてつ */
    val maitetsu = AdCreative(
        id = "maitetsu",
        title = "欢迎来御一夜铁路游玩",
        subtitle = "《爱上火车》御一夜观光指南",
        cta = "前往商店",
        badge = "圣地巡礼",
        placeholderColor = 0xFF8D6E63,
        imageRes = R.drawable.ad_maitetsu,
        linkUrl = "https://hikarifield.co.jp/maitetsu_lastrun/"
    )

    /** 千恋＊万花（柚子社） */
    val senren = AdCreative(
        id = "senren",
        title = "以恋结缘，与子偕老",
        subtitle = "《千恋＊万花》—— 柚子社人气和风恋爱冒险",
        cta = "前往商店",
        badge = "和风",
        placeholderColor = 0xFFF48FB1,
        imageRes = R.drawable.ad_senren,
        linkUrl = "${STEAM}1144400/"
    )

    /** 魔女的夜宴（Ciallo 出处） */
    val witch = AdCreative(
        id = "witch",
        title = "Ciallo～(∠・ω< )⌒★",
        subtitle = "《魔女的夜宴》—— 那句口头禅，你也会记住",
        cta = "前往商店",
        badge = "柚子社",
        placeholderColor = 0xFFBA68C8,
        imageRes = R.drawable.ad_witch,
        linkUrl = "${STEAM}2458530/"
    )

    /** CLANNAD */
    val clannad = AdCreative(
        id = "clannad",
        title = "团子、团子、团子大家族",
        subtitle = "《CLANNAD》—— 一个关于小镇与家人的故事",
        cta = "前往商店",
        badge = "催泪神作",
        placeholderColor = 0xFF81C784,
        imageRes = R.drawable.ad_clannad,
        linkUrl = "${STEAM}324160/"
    )

    /** Summer Pockets */
    val summerp = AdCreative(
        id = "summerp",
        title = "夏天，还没有结束",
        subtitle = "《Summer Pockets》—— 这座岛上藏着一个秘密",
        cta = "前往商店",
        badge = "夏日限定",
        placeholderColor = 0xFF4FC3F7,
        imageRes = R.drawable.ad_summerp,
        linkUrl = "${STEAM}897220/"
    )

    /** 苍之彼方的四重奏 */
    val aokana = AdCreative(
        id = "aokana",
        title = "在天空飞翔的少女",
        subtitle = "《苍之彼方的四重奏》—— 反重力鞋与蓝天",
        cta = "前往商店",
        badge = "青春竞技",
        placeholderColor = 0xFF4DD0E1,
        imageRes = R.drawable.ad_aokana,
        linkUrl = "${STEAM}1044620/"
    )

    /** 星空列车与白的旅行 */
    val hoshizora = AdCreative(
        id = "hoshizora",
        title = "夜行列车，开往星空",
        subtitle = "《星空列车与白的旅行》—— 一场说走就走的旅行",
        cta = "前往商店",
        badge = "治愈",
        placeholderColor = 0xFF5C6BC0,
        imageRes = R.drawable.ad_hoshizora,
        linkUrl = "${STEAM}1567800/"
    )

    /** 沙耶之歌 */
    val saya = AdCreative(
        id = "saya",
        title = "这个世界，看起来有点不一样",
        subtitle = "《沙耶之歌》—— 虚渊玄的异色名作",
        cta = "前往商店",
        badge = "名作复刻",
        placeholderColor = 0xFF26A69A,
        imageRes = R.drawable.ad_saya,
        linkUrl = "${STEAM}702050/"
    )

    /** 交响乐之雨 */
    val symphonic = AdCreative(
        id = "symphonic",
        title = "雨声、琴声、还有她",
        subtitle = "《交响乐之雨》—— 音乐与恋爱的协奏曲",
        cta = "前往商店",
        badge = "音乐",
        placeholderColor = 0xFF7986CB,
        imageRes = R.drawable.ad_symphonic,
        linkUrl = "${STEAM}629650/"
    )

    /** STEINS;GATE */
    val steinsgate = AdCreative(
        id = "steinsgate",
        title = "这一切，都是命运石之门的选择",
        subtitle = "《STEINS;GATE》—— 那通改变过去的电话",
        cta = "前往商店",
        badge = "科幻神作",
        placeholderColor = 0xFF90A4AE,
        imageRes = R.drawable.ad_sg,
        linkUrl = "${STEAM}412830/"
    )

    /** 9-nine- */
    val ninenine = AdCreative(
        id = "ninenine",
        title = "异能、少女、还有这座城市",
        subtitle = "《9-nine-》系列第一章，现在开篇",
        cta = "前往商店",
        badge = "系列作",
        placeholderColor = 0xFFB39DDB,
        imageRes = R.drawable.ad_ninenine,
        linkUrl = "${STEAM}976390/"
    )

    /** 灰色的果实 */
    val grisaia = AdCreative(
        id = "grisaia",
        title = "只有五个学生的学园",
        subtitle = "《灰色的果实》—— 她们的过去，你想知道吗",
        cta = "前往商店",
        badge = "剧情向",
        placeholderColor = 0xFF8D6E63,
        imageRes = R.drawable.ad_grisaia,
        linkUrl = "${STEAM}345610/"
    )

    /** Little Busters! ——「来打棒球吧」 */
    val littlebusters = AdCreative(
        id = "littlebusters",
        title = "来打棒球吧",
        subtitle = "《Little Busters!》—— 青春、友情、还有一场比赛",
        cta = "前往商店",
        badge = "青春",
        placeholderColor = 0xFF81D4FA,
        imageRes = R.drawable.ad_littlebusters,
        linkUrl = "${STEAM}635940/"
    )

    /** 白色相簿 ——「明明是我先来的」 */
    val whitealbum = AdCreative(
        id = "whitealbum",
        title = "明明是我先来的",
        subtitle = "《白色相簿》—— 那个冬天，谁先来的还重要吗",
        cta = "前往商店",
        badge = "白学现场",
        placeholderColor = 0xFFEF9A9A,
        imageRes = R.drawable.ad_whitealbum,
        linkUrl = "${STEAM}2432110/"
    )

    /** AIR ——「Gao～」 */
    val air = AdCreative(
        id = "air",
        title = "Gao～",
        subtitle = "《AIR》—— 那个夏天，那个约定",
        cta = "前往商店",
        badge = "Key社",
        placeholderColor = 0xFF80CBC4,
        imageRes = R.drawable.ad_air,
        linkUrl = "${STEAM}2983250/"
    )

    /** 星之梦 ——「存档位不足」 */
    val planetarian = AdCreative(
        id = "planetarian",
        title = "存档位不足，请删除一段回忆",
        subtitle = "《星之梦》—— 有些回忆，删了就真的没了",
        cta = "前往商店",
        badge = "系统提示",
        placeholderColor = 0xFF9FA8DA,
        imageRes = R.drawable.ad_planetarian,
        linkUrl = "${STEAM}623080/"
    )

    /** CHAOS;CHILD ——「选项已锁定」 */
    val chaoschild = AdCreative(
        id = "chaoschild",
        title = "选项已锁定，Flag 已立",
        subtitle = "《CHAOS;CHILD》—— 你的选择，真的自由吗",
        cta = "前往商店",
        badge = "剧情分支",
        placeholderColor = 0xFFCE93D8,
        imageRes = R.drawable.ad_chaoschild,
        linkUrl = "${STEAM}970570/"
    )

    /** Kanon ——「幼驯染线已开启」 */
    val kanon = AdCreative(
        id = "kanon",
        title = "幼驯染线已开启",
        subtitle = "《Kanon》—— 七年后的重逢，从一句「好久不见」开始",
        cta = "前往商店",
        badge = "幼驯染",
        placeholderColor = 0xFFF8BBD0,
        imageRes = R.drawable.ad_kanon,
        linkUrl = "${STEAM}2850310/"
    )

    /** 魔法使之夜 */
    val mahoyo = AdCreative(
        id = "mahoyo",
        title = "三咲町的夜晚，魔法与日常",
        subtitle = "《魔法使之夜》—— TYPE-MOON 的静谧名作",
        cta = "前往商店",
        badge = "TYPE-MOON",
        placeholderColor = 0xFF90A4AE,
        imageRes = R.drawable.ad_mahoyo,
        linkUrl = "${STEAM}2052410/"
    )

    /** 废萌警告（复用千恋＊万花的封面，柚子社就是废萌本萌） */
    val moe = AdCreative(
        id = "moe",
        title = "废萌警告",
        subtitle = "本作含大量可爱成分，请谨慎游玩",
        cta = "前往商店",
        badge = "萌系",
        placeholderColor = 0xFFAED581,
        imageRes = R.drawable.ad_senren,
        linkUrl = "${STEAM}1144400/"
    )

    /** 全部带图广告：开屏、贴纸广告页、跳脸池都会从这里抽 */
    val realAds = listOf(
        atri, maitetsu, senren, witch, clannad, summerp,
        aokana, hoshizora, saya, symphonic, steinsgate, ninenine, grisaia,
        littlebusters, whitealbum, air, planetarian, chaoschild, kanon, mahoyo, moe
    )

    // ══════════════════════════════════════════
    // 固定广告位
    // ══════════════════════════════════════════

    /** 摇一摇触发的全屏广告 */
    val shake = AdCreative(
        id = "shake",
        title = "夏日祭限定企划",
        subtitle = "穿上浴衣的她，在烟火下等你",
        cta = "关闭广告",
        badge = "夏季特典",
        placeholderColor = 0xFF7E57C2,
        imageRes = R.drawable.ad_senren
    )

    /** 屏幕中间跳脸广告的兜底（实际会被随机池替换） */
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

    /** 点贴纸后弹出的广告页兜底 */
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
        title = "本课由《千恋＊万花》冠名",
        subtitle = "柚子社 · 穗织町观光协会 特别赞助",
        cta = "查看详情",
        badge = "特约",
        placeholderColor = 0xFFF48FB1,
        imageRes = R.drawable.ad_senren,
        linkUrl = "${STEAM}1144400/"
    )

    val studyBanner = AdCreative(
        id = "study_banner",
        title = "《CLANNAD》学园篇 现已发售",
        subtitle = "光坂高校，等你入学",
        cta = "前往商店",
        badge = "校园",
        placeholderColor = 0xFF81C784,
        imageRes = R.drawable.ad_clannad,
        linkUrl = "${STEAM}324160/"
    )

    /** 右下角悬浮贴纸（会晃动，点开广告页） */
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
        "19:00 攻略《千恋＊万花》穗织线" to "第 12 节 · 剧情台",
        "22:00 存档并思考人生" to "第 13 节 · 存档台"
    )

    /**
     * 跳脸广告随机池：全部带图，不会再出现空白占位。
     * 全部是「像广告」的推销口吻，不写「再看一次广告」这种自嘲文案。
     */
    val galAds = realAds

    /** 随机抽一条跳脸广告 */
    fun randomGal(): AdCreative = galAds.random()

    /** 随机一条带图的游戏广告（开屏 / 贴纸广告页用） */
    fun randomReal(): AdCreative = realAds.random()
}
