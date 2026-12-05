package com.bistu.allthebistu.data.ads

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 广告开关的运行时状态。
 *
 * 持久化在 [AdPrefs] 里，这里是 Compose 能观察到的那份。
 * 逃生开关在「关于」弹窗里连点版本号 7 次触发，直接把这里置 false，
 * 全屏广告、横幅、贴纸会同时消失。
 */
object AdState {
    var adsEnabled by mutableStateOf(true)

    /**
     * Tab 切换计数器。MainActivity 每次切 tab 都会 +1，
     * FoolAdsHost 观察它，有概率弹插屏广告——不用把广告代码塞进 MainActivity。
     */
    var tabSwitchTick by mutableIntStateOf(0)
}
