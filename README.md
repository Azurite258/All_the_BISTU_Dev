# All the BISTU · 愚人节版（gal）

> ⚠️ **整活版本，不是正式版。** 日常请用 [正式版](https://github.com/Azurite258/All_the_BISTU)；
> 想看精简主线请去 [Dev 开发版](https://github.com/Azurite258/All_the_BISTU_Dev)。

**代码位置**：本目录的提交推到 Dev 仓库的 [`fool` 分支](https://github.com/Azurite258/All_the_BISTU_Dev/tree/fool)，
`main` 分支仍是 Lite 主线。本地工程目录独立（`Desktop\AndroidDevelop\aprilfools`），不和 Lite 的工作区混在一起。

**只改本地目录 + 单独 `applicationId`，不额外开仓库。** 版本 `fool-0.2-gal`，
和正式版、Lite 版可以同时装在同一台手机上，互不覆盖。

> **已发布**：[fool-0.2-gal](https://github.com/Azurite258/All_the_BISTU_Dev/releases/tag/fool-0.2-gal)
> （`All-the-BISTU-AprilFools-v0.2-gal.apk`，9.62 MB）。
> **以后所有版本固定发在 Dev 仓库（All_the_BISTU_Dev）的 Releases 里**，不再另开仓库。

| | 主程序 | Dev / Lite（`main`） | **愚人节版（`fool` 分支）** |
|---|---|---|---|
| applicationId | `com.bistu.allthebistu` | `com.bistu.allthebistulite` | `com.bistu.allthebistu.aprilfools` |
| 版本 | `alpha-0.28` 等 | `lite-0.x` | **`fool-0.2-gal`** |
| 用途 | 正式发布 | 精简版 + Ultra 试验田 | **愚人节整活 / galgame 广告** |

## 广告清单

| 广告位 | 效果 |
|---|---|
| **中间跳脸广告** | 用着用着屏幕中间突然弹一张（15~35 秒随机，9 秒后自动消失），带缩放动画和歪斜的关闭按钮 |
| **晃动贴纸** | 右下角橘色圆标持续晃动 + 旋转，**点一下弹出整屏游戏广告** |
| **摇一摇广告** | 晃手机弹全屏广告；「关闭广告」按钮会躲你，**点 5 次**才真关，每次还缩小一点 |
| **开屏广告** | 冷启动先看，倒计时会在「2」的时候诈尸跳回「4」再数一遍 |
| **切 tab 插屏** | 每次切 tab 有 35% 概率弹一张 |
| **课表 / 学习页横幅** | 常驻横幅；学习页时间线还混了两条假日程 |
| **我的页假设置** | 「个性化广告推荐 · 不可关闭」，点了只弹 Toast |

全屏广告期间**返回键被劫持**，只能点按钮关。广告层会吃掉所有触摸，不会误触下面的课表。

## 广告素材：21 条，全部带图

图片全部取自各作品在 **Steam 商店的官方竖版封面**（`library_600x900`），点击图片或按钮直接跳对应商店页。
用商店页而不是官网，是因为官网经常关站——《爱上火车》原官网就已经没了，那条走的是 HIKARI FIELD 中文站。

| 作品 | 广告语 |
|---|---|
| ATRI -My Dear Moments- | 欢迎购买高性能萝卜子 |
| 爱上火车 | 欢迎来御一夜铁路游玩 |
| 千恋＊万花 | 以恋结缘，与子偕老 |
| 魔女的夜宴 | Ciallo～(∠・ω< )⌒★ |
| CLANNAD | 团子、团子、团子大家族 |
| Summer Pockets | 夏天，还没有结束 |
| 苍之彼方的四重奏 | 在天空飞翔的少女 |
| 星空列车与白的旅行 | 夜行列车，开往星空 |
| 沙耶之歌 | 这个世界，看起来有点不一样 |
| 交响乐之雨 | 雨声、琴声、还有她 |
| STEINS;GATE | 这一切，都是命运石之门的选择 |
| 9-nine- | 异能、少女、还有这座城市 |
| 灰色的果实 | 只有五个学生的学园 |
| Little Busters! | 来打棒球吧 |
| 白色相簿 | 明明是我先来的 |
| AIR | Gao～ |
| 星之梦 | 存档位不足，请删除一段回忆 |
| CHAOS;CHILD | 选项已锁定，Flag 已立 |
| Kanon | 幼驯染线已开启 |
| 魔法使之夜 | 三咲町的夜晚，魔法与日常 |
| 千恋＊万花（复用） | 废萌警告 |

全部是正经宣传口吻，**没有 R18 内容**，也不写「恭喜获得多看一次广告机会」这种一眼假的东西。

页内横幅也换成了 galgame 冠名：课表页是「本课由《千恋＊万花》冠名 / 柚子社 · 穗织町观光协会 特别赞助」，
学习页是「《CLANNAD》学园篇 现已发售 / 光坂高校，等你入学」。

## 素材接口

新增素材只改 `app/src/main/java/com/bistu/allthebistu/data/ads/AdContent.kt`：

```kotlin
val imageRes: Int? = null   // 图片：res/drawable/xxx
val videoRes: Int? = null   // 视频：res/raw/xxx
val linkUrl: String? = null // 点击跳转地址
val media: AdMedia          // 自动选：视频 > 图片 > 占位
```

图片按原始宽高比自动选显示方式：竖版封面铺满裁切，横版宣传图完整显示（不裁人物）。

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
