package com.bistu.allthebistu.data.ads

import android.content.Context

/**
 * 愚人节广告总开关。
 *
 * 逃生舱口：在「我的 → 关于与致谢」弹窗里连点版本号 7 次即可关闭所有广告，
 * 关掉后重启也不会再出现——毕竟愚人节只有一天，不能真把人逼疯。
 */
class AdPrefs(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var adsEnabled: Boolean
        get() = prefs.getBoolean(KEY_ADS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ADS_ENABLED, value).apply()

    /** 开屏广告是否看过（每次冷启动只放一次） */
    var splashShown: Boolean
        get() = prefs.getBoolean(KEY_SPLASH_SHOWN, false)
        set(value) = prefs.edit().putBoolean(KEY_SPLASH_SHOWN, value).apply()

    companion object {
        private const val PREFS_NAME = "aprilfools_ads"
        private const val KEY_ADS_ENABLED = "ads_enabled"
        private const val KEY_SPLASH_SHOWN = "splash_shown"
    }
}
