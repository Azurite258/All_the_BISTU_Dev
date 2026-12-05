# All the BISTU · 愚人节版

> ⚠️ **这是愚人节整活版本，不是正式版，也不是 Dev/Lite 版的替代品。**
> 日常使用请去 [正式版](https://github.com/Azurite258/All_the_BISTU)；
> 想看精简主线请去 [Dev 开发版](https://github.com/Azurite258/All_the_BISTU_Dev)。

基于 **Dev 开发版**（`All_the_BISTU_Dev` @ `3246421`）单独拉的分支工程。
**独立于主程序和 Dev 仓库**：单独目录、单独 `applicationId`、单独 GitHub 仓库、单独版本号，
三者可以同时装在同一台手机上，互不覆盖、互不干扰。

| | 主程序 | Dev / Lite | **本仓库** |
|---|---|---|---|
| applicationId | `com.bistu.allthebistu` | `com.bistu.allthebistulite` | `com.bistu.allthebistu.aprilfools` |
| 版本 | `alpha-0.28` 等 | `lite-0.x` | `fool-0.x` |
| 用途 | 正式发布 | 精简版 + Ultra 试验田 | **纯整活，愚人节广告** |

## 加了什么广告

| 广告位 | 效果 |
|---|---|
| **摇一摇广告** | 晃一下手机 → 全屏广告弹出来；「关闭广告」按钮会躲你，点三次才真关；触发后 8 秒冷却 |
| **开屏广告** | 冷启动先让你看 3 秒，「跳过广告」按钮同样会跑偏，倒计时结束自动消失（每次启动只放一次） |
| **课表页横幅** | 周次卡片下方一条「本课由 XX 冠名播出」 |
| **学习页横幅 + 假日程** | 学业卡片下面一条横幅；今日日程时间线里混入两条根本不存在的安排 |
| **我的页假设置** | 「个性化广告推荐 · 不可关闭」，点了只会弹 Toast 嘲讽你 |
| **悬浮贴纸** | 右下角橘色小圆标，能拖着走，「×」也会躲 |

## 逃生舱口（很重要）

被烦到了：**「我的 → 关于与致谢」里连点版本号 7 次**，所有广告立刻消失并持久化，重启也不会回来。
毕竟愚人节只有一天，不能真把人逼疯。

## 广告图片还没到位

所有广告素材文案集中在
`app/src/main/java/com/bistu/allthebistu/data/ads/AdContent.kt`。

每个 `AdCreative` 有一个 `imageRes: Int?` 字段，现在是 `null`，界面会用 Compose 画一块渐变占位图（写着「广告位招租」）。
图片放到 `app/src/main/res/drawable/` 后，只需把对应广告位的 `imageRes` 改成 `R.drawable.图片名`，
**界面代码一行不用动**。

## 功能基线

除了广告，其余完全沿用 Dev/Lite `lite-0.2`：课表 / 学业 / 提醒 / 自定义日程 / 六套 UI 风格。
生活页、AI 学习计划、电子课本依旧没有。

## 构建

```bash
# JDK 17+、Android SDK 37，local.properties 里写 sdk.dir
export JAVA_HOME=/path/to/jdk
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 免责声明

非官方项目，与学校无关。仅用于愚人节整活与开发测试，别拿它当日常使用的 App。
通过学校公开的登录流程读取**本人账号**数据，不提供任何绕过认证的能力。
没有附加许可证，代码仅供学习交流。

Powered by Azurite & 待雪晴季　同时感谢所有为本项目做出贡献的同学们！！
