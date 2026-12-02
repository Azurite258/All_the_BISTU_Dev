# All the BISTU · Dev 开发版

**此版本仅做开发测试或特殊需求使用，若追求稳定完整请下载隔壁正式版**
**https://github.com/Azurite258/All_the_BISTU**

北京信息科技大学校园 App 的**精简分支**：只留「看课表 / 查学业」这条主线，
把校园生活服务、AI 功能、电子课本全部砍掉，代码量和要维护的东西都少一大截。

> 非官方项目，与学校无关。通过学校公开的登录流程读取**本人账号**的数据，不提供任何绕过认证的能力。

- **本仓库**：`All_the_BISTU_Dev` —— Lite 线的开发仓库，独立演进，不与主项目合并
- **主项目**：[All the BISTU](https://github.com/Azurite258/All_the_BISTU) —— 功能全、迭代快（含生活页、超星学习通、AI 学习计划、电子课本）
- **基线**：本仓库从主项目 `stable-0.22`（`d02ba3b`）裁剪而来

## 截图

> 全部用内置测试账号截的，课程、学号、学分都是本地随机生成的假数据。

| 课表 | 学习 |
| :---: | :---: |
| <img src="docs/screenshots/01-schedule.png" width="270" alt="课表"> | <img src="docs/screenshots/02-study.png" width="270" alt="学习"> |
| 周视图：节次 / 上下课时间 / 教室 / 教师，左右滑切周 | 学期进度、今日上课概况、今日日程时间线 |

| 我的 | 外观 |
| :---: | :---: |
| <img src="docs/screenshots/03-profile.png" width="270" alt="我的"> | <img src="docs/screenshots/04-appearance.png" width="270" alt="外观"> |
| 账号、外观入口、诊断日志、关于 | 六套界面风格、深浅主题、课程配色、字体档位、壁纸 |

## 功能

| 模块 | 说明 |
|---|---|
| **课表** | 周视图网格（节次 / 上课下课时间 / 教室 / 教师），左右滑动切周，支持非本周课程、单双周、连堂课合并 |
| **课程详情** | 点课程弹出详情：备注、仅本周 / 所有周、编辑（换星期/节次）、复制到别的时段、删除、恢复原样 |
| **自定义日程** | 课表右上角「+」新建：名称、开始/结束、重复规则、标签、备注；存本机，按天展开进「学习 → 今日日程」 |
| **本地改动层** | 所有手动改动只存**差异**（`CoursePatch`），不动服务器数据；下次同步后用「认课键」重新贴回去 |
| **学习** | 今日日程时间线、学期概览、学业完成查询（要求学分 / 已修 / 已选 / 分类明细） |
| **提醒** | 课前提醒（AlarmManager 精确闹钟 + WorkManager 每日兜底）覆盖课程和自定义日程；另可把整学期课表写进系统日历 |
| **外观** | 六套 UI 风格（原版 / 澎湃 / 线性 / 极简 / Material 3 / iOS 液态玻璃）、深浅主题、课程配色、字体档位、全局壁纸 |

## 和主项目的区别

| | 主项目 | 本仓库（Lite） |
|---|---|---|
| 底部导航 | 课表 / 学习 / 生活 / 我的 | **课表 / 学习 / 我的** |
| 生活页（一卡通、图书馆空座、空教室） | 有 | **移除** |
| AI 学习计划（含 API Key 设置） | 有 | **移除** |
| 电子课本（教材库 + PDF 阅读器） | 有 | **移除** |
| 超星学习通、作业与考试页 | 有 | **移除**（基线版本里本来就没有） |
| applicationId | `com.bistu.allthebistu` | `com.bistu.allthebistulite`（**可与主项目并存安装**） |
| 版本号 | `alpha/beta/stable-0.2x` | `lite-0.x` |

## 安装

到 [Releases](https://github.com/Azurite258/All_the_BISTU_Dev/releases) 下载最新的 `All-the-BISTU-Lite-vX.X.apk` 直接安装。

- 需要 **Android 13（API 33）及以上**
- Release 包用 Android Debug 证书签名（自用分发，不上架任何商店），因此可以覆盖安装同签名版本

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

## 已知问题

诚实记录，都还没修：

1. **同一节次有多门课时，课表上只显示一门**。课表格子按「一天一列、满宽」绘制，没有互斥排布，
   同格的第二门课直接叠在第一门上。学习页的今日日程会把它们全列出来，所以两页数量会不一致。
2. **「还没登录」浮条会压住学习页最后一条日程**（底部留白是固定值，没跟着浮条高度走）。
3. **「还没登录」浮条会出现在二级页上**（比如外观页），此时劝登录既挡内容又没意义。
4. 桌面图标还是模板默认的安卓机器人，没有做校徽 / 自定义图标。
5. 横屏未适配，竖屏是唯一认真调过的方向。

## 已知限制

- 学校接口没有公开文档，全部靠抓包与页面反推，随时可能失效。
- 课表 / 学业 / 考试走真实接口；生活类服务（一卡通、空教室、图书座）本分支已移除。

## 测试账号

App 里带一个**完全离线**的演示账号：学号、密码都是 `00000000`（见 `data/auth/TestAccount.kt` 的 `ID` / `PASSWORD`）。
登录后课表与学业数据全部本地随机生成，不发任何网络请求，只用于把界面点亮。

> 正式对外分发前应把 `TestAccount.ENABLED` 置为 `false`。

## 致谢

Powered by Azurite & 待雪晴季　同时感谢所有为本项目做出贡献的同学们！！

## License

没有附加许可证，代码仅供学习交流。学校数据归学校所有，请不要用于爬取或分发他人数据。
