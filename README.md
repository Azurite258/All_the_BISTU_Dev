# All the BISTU · Dev 开发版

> **此仓库仅用于开发测试或特殊需求使用。追求稳定完整请下载正式版：**
> **[→ All the BISTU](https://github.com/Azurite258/All_the_BISTU)**

非官方项目，与学校无关。通过学校公开的登录流程读取**本人账号**的数据，不提供任何绕过认证的能力。

## 这个仓库是什么

正式版的**试验场**。两条产品线并行，都在这里：

| 产品线 | 定位 | 状态 |
|---|---|---|
| **Lite 精简版** | 砍到只剩「课表 / 学业 / 提醒」，要的是轻、稳、一眼看懂 | ✅ `lite-0.2` 已发布 |
| **Ultra 扩充测试版** | 在 Lite 基础上加实验性功能，验证还没定型的想法 | 🚧 规划中，尚未开工 |

**为什么要单独开一个仓库**：正式版得保证「装上就能用」，试验性的东西放这里折腾——
新交互、激进的取舍、没验证过的接口——坏了不影响正式用户。

两个仓库**独立演进**：不合并、也不互相 cherry-pick。Lite 从正式版的 `stable-0.22` 裁出来之后就走自己的路了。

## Lite 版

底部只留三个 tab（课表 / 学习 / 我的），把正式版里的生活服务、AI、电子课本整块拿掉。
`applicationId` 是 `com.bistu.allthebistulite`，**可以和正式版同时装在手机上**，互不覆盖。

### 功能

| 模块 | 说明 |
|---|---|
| **课表** | 周视图网格（节次 / 上课下课时间 / 教室 / 教师），左右滑动切周，支持非本周课程、单双周、连堂课合并 |
| **课程详情** | 点课程弹出详情：备注、仅本周 / 所有周、编辑（换星期/节次）、复制到别的时段、删除、恢复原样 |
| **自定义日程** | 课表右上角「+」新建：名称、开始/结束、重复规则、标签、备注；存本机，按天展开进「学习 → 今日日程」 |
| **本地改动层** | 所有手动改动只存**差异**（`CoursePatch`），不动服务器数据；下次同步后用「认课键」重新贴回去 |
| **学习** | 今日日程时间线、学期概览、学业完成查询（要求学分 / 已修 / 已选 / 分类明细） |
| **提醒** | 课前提醒（AlarmManager 精确闹钟 + WorkManager 每日兜底）覆盖课程和自定义日程；另可把整学期课表写进系统日历 |
| **外观** | 六套 UI 风格（原版 / 澎湃 / 线性 / 极简 / Material 3 / iOS 液态玻璃）、深浅主题、课程配色、字体档位、全局壁纸 |

### 与正式版的区别

| | 正式版 | Lite |
|---|---|---|
| 底部导航 | 课表 / 学习 / 生活 / 我的 | **课表 / 学习 / 我的** |
| 生活页（一卡通、图书馆空座、空教室） | 有 | **移除** |
| AI 学习计划（含 API Key 设置） | 有 | **移除** |
| 电子课本（教材库 + PDF 阅读器） | 有 | **移除** |
| 超星学习通、作业与考试页 | 有 | **移除**（基线版本里本来就没有） |
| 桌面图标切换 / 自定义图标 | 有 | 无（模板默认图标） |
| applicationId | `com.bistu.allthebistu` | `com.bistu.allthebistulite`（**可与正式版并存**） |
| 版本号 | `alpha/beta/stable-0.2x` | `lite-0.x` |

## 下载与安装

- **只想日常用** → 去 [正式版](https://github.com/Azurite258/All_the_BISTU/releases)
- **想试 Lite** → 本仓库 [Releases](https://github.com/Azurite258/All_the_BISTU_Dev/releases)，下载 `All-the-BISTU-Lite-vX.X.apk`
- **Ultra** → 还没开工，别等

安装要求：**Android 13（API 33）及以上**。
包用 Android Debug 证书签名（自用分发，不上架任何商店），所以能覆盖安装同签名的版本。

## 构建

```bash
# 需要 JDK 17+、Android SDK（compileSdk 37），并在 local.properties 里写 sdk.dir
export JAVA_HOME=/path/to/jdk
./gradlew assembleDebug        # 调试包
./gradlew testDebugUnitTest    # 单元测试（212 例）
./gradlew assembleRelease      # 未签名 release 包
```

`app/build.gradle.kts` 没有配 `signingConfig`，release 包要自己对齐 + 签名：

```bash
zipalign -p -f 4 app-release-unsigned.apk app-release.apk
apksigner sign --ks ~/.android/debug.keystore --ks-pass pass:android \
               --key-pass pass:android --ks-key-alias androiddebugkey app-release.apk
```

## 目录结构

```
app/src/main/java/com/bistu/allthebistu/
├── MainActivity.kt          三个 tab 的壳：主题/字体缩放、登录引导条、日程编辑、提醒设置
├── data/
│   ├── auth/                CAS 登录（SM2 国密）、教务接口 JwxtApi、会话存储、测试账号
│   ├── db/                  Room：课表缓存
│   ├── patch/               课程本地改动层（只存差异，不动服务器数据）
│   ├── prefs/               DataStore 设置（主题/风格/配色/字体/壁纸/提醒）
│   ├── reminder/            课前提醒、系统日历同步
│   ├── event/               自定义日程
│   ├── log/                 诊断日志与导出
│   └── privacy/             一键清除本地数据
└── ui/
    ├── schedule/            课表网格、课程详情、日期工具
    ├── study/               学习页
    ├── profile/             我的页
    ├── login/               登录页
    ├── theme/               六套风格令牌 + 字体 + 壁纸
    └── navigation/          MainTab（3 个）+ FloatingBottomBar
```

## 技术栈

- Kotlin 2.2.10 + Jetpack Compose（BOM 2026.02.01）、Material 3
- Android Gradle Plugin 9.4 / Gradle Wrapper、`minSdk 33`、`targetSdk 37`
- 网络：OkHttp，复用 SSO 的 CookieJar；登录用 SM2 国密加密（腾讯 Kona）
- 本地存储：Room（课表缓存）、DataStore（设置）、`filesDir` 下的 JSON（课程改动快照）
- 后台：WorkManager

## 已知问题（Lite）

诚实记录，都还没修：

1. **同一节次有多门课时，课表上只显示一门**。课表格子按「一天一列、满宽」绘制，没有互斥排布，
   同格的第二门课直接叠在第一门上。学习页的今日日程会把它们全列出来，所以两页数量会不一致。
2. **「还没登录」浮条会压住学习页最后一条日程**（底部留白是固定值，没跟着浮条高度走）。
3. **「还没登录」浮条会出现在二级页上**（比如外观页），此时劝登录既挡内容又没意义。
4. 桌面图标还是模板默认的安卓机器人，没有做校徽 / 自定义图标。
5. 横屏未适配，竖屏是唯一认真调过的方向。

## 路线图

- **Lite `lite-0.x`**：先修上面 1–3 那三个交互问题，其余按需。
- **Ultra**：方向未定，可能是把正式版里砍掉的模块以「实验形态」搬回来验证，也可能只做交互实验。
  不承诺时间，也不承诺一定做。
- **两边都不做**：自动签到、自动看视频、自动答题这类刷课功能；不引入服务器，数据只在本地。

## 测试账号

App 里带一个**完全离线**的演示账号：学号、密码都是 `00000000`（见 `data/auth/TestAccount.kt` 的 `ID` / `PASSWORD`）。
登录后课表与学业数据全部本地随机生成，不发任何网络请求，只用于把界面点亮。

> 正式对外分发前应把 `TestAccount.ENABLED` 置为 `false`。

## 致谢

Powered by Azurite & 待雪晴季　同时感谢所有为本项目做出贡献的同学们！！

## License

没有附加许可证，代码仅供学习交流。学校数据归学校所有，请不要用于爬取或分发他人数据。
