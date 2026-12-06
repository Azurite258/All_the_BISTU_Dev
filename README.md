# All the BISTU · 愚人节版（gal）

> ⚠️ **整活版本，不是正式版。** 日常请用 [正式版](https://github.com/Azurite258/All_the_BISTU)；
> 想看精简主线请去 [Dev 开发版](https://github.com/Azurite258/All_the_BISTU_Dev)。

**代码位置**：本目录的提交推到 Dev 仓库的 [`fool` 分支](https://github.com/Azurite258/All_the_BISTU_Dev/tree/fool)，
`main` 分支仍是 Lite 主线。本地工程目录独立（`Desktop\AndroidDevelop\aprilfools`），不和 Lite 的工作区混在一起。

**只改本地目录 + 单独 `applicationId`，不额外开仓库。** 版本 `fool-0.1-gal`，
和正式版、Lite 版可以同时装在同一台手机上，互不覆盖。

| | 主程序 | Dev / Lite（`main`） | **愚人节版（`fool` 分支）** |
|---|---|---|---|
| applicationId | `com.bistu.allthebistu` | `com.bistu.allthebistulite` | `com.bistu.allthebistu.aprilfools` |
| 版本 | `alpha-0.28` 等 | `lite-0.x` | **`fool-0.1-gal`** |
| 用途 | 正式发布 | 精简版 + Ultra 试验田 | **愚人节整活 / galgame 广告** |

> 当前状态：**开发中**。已在 Dev 仓库挂了预发布
> [fool-0.1-gal](https://github.com/Azurite258/All_the_BISTU_Dev/releases/tag/fool-0.1-gal)，
> 但广告图片/视频素材还没齐，暂不提供安装包，等素材到位后转正式发布。

## 广告清单

| 广告位 | 效果 |
|---|---|
| **中间跳脸广告** | 用着用着屏幕中间突然弹一张 galgame 风格广告（15~35 秒随机触发，9 秒后自动消失），带缩放动画和歪斜的关闭按钮 |
| **晃动贴纸** | 右下角橘色圆标不停晃动 + 旋转，能拖着走；**点一下弹出视频广告页**（视频素材待接入） |
| **摇一摇广告** | 晃手机弹全屏广告；「关闭广告」按钮会躲你，**点 5 次**才真关，每次还缩小一点 |
| **开屏广告** | 冷启动先看，倒计时会在「2」的时候诈尸跳回「4」再数一遍 |
| **切 tab 插屏** | 每次切 tab 有 35% 概率弹一张随机 galgame 广告 |
| **假中奖弹窗** | 冷启动 20 秒后 70% 概率弹「免广告一天券」，领取无效 |
| **课表 / 学习页横幅** | 常驻横幅；学习页时间线还混了两条假日程 |
| **我的页假设置** | 「个性化广告推荐 · 不可关闭」，点了只弹 Toast |

全屏广告期间**返回键被劫持**，只能点按钮关。广告层会吃掉所有触摸，不会误触下面的课表。

## galgame 广告文案

内置 10 条随机跳脸文案，玩的是圈内常见梗：Ciallo～(∠・ω< )⌒★、好感度 +1、
「你为什么直接跟我告白啊？galgame 里不是这样的！」、特殊 CG 解锁、幼驯染线、
True End 解锁条件、Save/Load 分支、星奏「奏了奏了」、废萌警告等。
全部是文字梗，**没有 R18 内容**。

## 素材接口（重点：等你发素材）

所有广告位和素材入口集中在
`app/src/main/java/com/bistu/allthebistu/data/ads/AdContent.kt`。

`AdCreative` 有三个素材字段：

```kotlin
val imageRes: Int? = null   // 图片：res/drawable/xxx
val videoRes: Int? = null   // 视频：res/raw/xxx
val media: AdMedia          // 自动选：视频 > 图片 > 占位
```

**接入方式**：

1. 图片丢进 `app/src/main/res/drawable/`，给对应广告位填 `imageRes = R.drawable.xxx`
2. 视频丢进 `app/src/main/res/raw/`，给 `videoAd` 填 `videoRes = R.raw.xxx`
   （贴纸点开后会用 `VideoView` 循环播放）
3. 编译即可，**界面代码一行不用动**

现在所有广告位都是 `null`，显示彩色占位块「广告位招租（素材还没到）」。

## 逃生舱口

被烦到了：**「我的 → 关于与致谢」连点版本号 7 次**，所有广告立刻消失并持久化，重启也不会回来。

## 功能基线

除了广告，其余沿用 Dev/Lite `lite-0.2`：课表 / 学业 / 提醒 / 自定义日程 / 六套 UI 风格。
生活页、AI 学习计划、电子课本依旧没有。

## 构建

```bash
# JDK 17+、Android SDK 37
export JAVA_HOME=/path/to/jdk
./gradlew assembleDebug
./gradlew testDebugUnitTest      # 212 例
```

## 免责声明

非官方项目，与学校无关。仅用于愚人节整活与开发测试。
通过学校公开的登录流程读取**本人账号**数据，不提供任何绕过认证的能力。
没有附加许可证，代码仅供学习交流。

Powered by Azurite & 待雪晴季　同时感谢所有为本项目做出贡献的同学们！！
