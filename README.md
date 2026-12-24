# 小布新概念（NCE Reader）

一款**完全离线**的 Android 新概念英语学习 App，当前版本 **v1.4.3**（`versionCode 7`，包名 `com.xiaobu.nce`）。课程结构与学习流程参考 [新概念英语点读系统](https://nce.ichochy.com/)（逐句点读 + 中英对照）与 [夸克英语笔记](https://www.ncego.com/)（分册课程 → 单词表 → 课文 → 练习），四册 276 课的真人录音、全部单词读音及配套知识点均内置于 APK，**不申请网络权限、不打开外部链接**。

> 构建产物 `app-debug.apk` 约 **149.6 MiB**（156,912,404 字节），含全部离线音频；Android 7.0（API 24）及以上，允许「安装未知来源应用」后即可安装。

---

## 核心特性

- **逐句原声点读**：276 课真人录音按句建立时间轴，点任意一句即从该句原声开始播放，播到下一句自动停；支持 0.75x / 1.0x / 1.25x 变速。
- **单词离线真人读音**：3,505 个单词/词组读音全部内置，100% 覆盖 3,842 个词条；优先播放单词读音，缺失或异常时依次回退「课文原声片段 → 系统 TTS」。
- **原站知识点整合**：897 节知识点、772 道练习题，按「课文理解 / 语法知识 / 单词句型 / 扩展知识 / 词汇延展 / 额外补充」分模块展示；富文本、表格、列表、提示框与术语弹窗均与课文原声按句对应。
- **纯离线、零外链**：知识点中的原站视频/配图等联网入口已移除，`AndroidManifest.xml` 不含 `INTERNET` 权限。
- **一屏首页 + 词汇总库**：首页不滚动展示四册进度与继续学习入口；底部「词汇」聚合四册词条，支持搜索、按册与重点筛选。

## 功能一览

底部导航为 **首页 / 词汇 / 收藏 / 我的**；进入课文后按课程实际内容动态生成标签页（点读、重点词汇、各知识模块、重点句、练习）。

| 模块 | 能力 |
| --- | --- |
| 首页 | 一屏展示不滚动：深松绿总览卡（总课数 / 已完成 / 继续学习入口）+ 四册教材进度卡，按剩余高度均分 |
| 词汇 | 替换原「书架」：四册 3,842 个词条聚合列表，支持搜索（单词 / 释义 / 笔记）、按册筛选、★ 重点筛选；点喇叭播放内置单词读音 |
| 课程列表 | 从首页册卡进入：四册教材、按单元分组的课次列表（未学 / 学习百分比 / 已完成） |
| 点读 | 场景导入、复述本文（中英对照）、逐句中英对照；点任意一句播该句真人原声，当前句高亮；播放条支持进度、变速与上下句切换 |
| 重点词汇 | 本课全部词条：音标、词性、释义、★ 重点标记、词典释义；点喇叭优先播内置单词读音，可收藏 |
| 知识点模块 | 按模块展示原站笔记：标题、难度、段落、引用、列表、表格（逐行可播原声）、提示框；内容块旁喇叭播放对应原声句，点击 `<t>` 术语弹原站释义；联网视频/配图不展示 |
| 重点句 | 本课重点句型：中英对照 + 要点，点击播放原声对应句，可收藏 |
| 练习 | ① 原站练习题（单选 / 多选 / 判断 / 填空），即时判分、显示正确答案与解析、可重做；② 综合练习（单词选择 + 连词成句） |
| 收藏 / 笔记 / 进度 / 设置 | 课文 / 单词 / 句子三类收藏、课内笔记、学习位置与时长、每日目标、朗读语速、显示/隐藏译文、清空记录 |

### 内置内容规模

| 指标 | 数量 |
| --- | --- |
| 课程 | 276 课（第一册 72、第二册 96、第三册 60、第四册 48） |
| 课文真人录音 | 276 个 m4a，约 112.2 MB / 10.13 小时，按 MP4 头校验时长与时间轴 |
| 单词读音 | 3,505 个 m4a（AAC-LC 32 kbps / 24 kHz / 单声道），21,161,419 字节（约 21.2 MB），平均 6.0 KB/个 |
| 词条 | 3,842 条，全部含音标 / 词性 / 释义且全部有内置单词读音；3,313 条带原声出现位置（句序号 + 起止毫秒） |
| 知识点章节 | 897 节（课文理解 499、语法知识 138、单词句型 115、扩展知识 137、词汇延展 3、额外补充 5） |
| 原站练习题 | 772 题（单选 591、填空 156、多选 19、判断 6） |
| 原声对应 | 1,648 / 1,648 条重点句匹配到原声句；笔记内容块按文本归一化匹配到原声句 |

---

## 技术栈

- Kotlin 1.9.24 + Jetpack Compose（Material 3，Compose Compiler 1.5.14），AGP 8.5.2 / Gradle 8.7
- 架构：MVVM + Repository，手动依赖容器 `AppContainer`（不引入 Hilt）
- 本地存储：Room 2.6.1（进度 / 收藏 / 笔记 / 每日学习量）+ DataStore Preferences 1.1.1（设置）
- 音频：Media3 ExoPlayer 1.3.1 以 `asset:///` 直接播放内置 m4a（`androidResources.noCompress += "m4a"`），按句时间点 seek + 定时同步；Android TTS 兜底
- 数据：`kotlinx.serialization-json` 1.6.3 解析 `assets/courses.json`、`assets/notes/{lessonId}.json` 与 `assets/word-audio.json`
- 导航：Navigation Compose 2.7.7；图标：Material Icons Extended

## 目录结构

```
NCE-Reader/
├── app/src/main/
│   ├── assets/                          # 离线数据（约 135 MB，由数据构建流程生成，不纳入 Git）
│   │   ├── courses.json                 # 2.0 MB：分册→单元→课文/对话/单词/重点句
│   │   ├── notes/{lessonId}.json        # 276 份知识点笔记 + 练习题 + 原声对应
│   │   ├── audio/nce{1..4}/*.m4a        # 276 个课文真人录音
│   │   ├── word-audio/*.m4a             # 3,505 个单词读音（AAC-LC 32 kbps）
│   │   └── word-audio.json              # 单词读音索引（约 263 KB）
│   ├── java/com/xiaobu/nce/
│   │   ├── NceApp.kt / MainActivity.kt  # Application + 依赖容器；崩溃日志启动弹窗
│   │   ├── audio/AudioController.kt     # ExoPlayer + TTS 双通道播放
│   │   ├── data/
│   │   │   ├── model/                   # CourseModels / NoteModels / WordAudio
│   │   │   ├── local/                   # Room：Entities / Daos / AppDatabase
│   │   │   ├── prefs/UserPrefs.kt       # DataStore 设置
│   │   │   └── repo/                    # CourseRepository / StudyRepository
│   │   ├── ui/
│   │   │   ├── theme/                   # 深松绿 + 奶油绿配色（Pine / Sage / CardCream / PageBg…）
│   │   │   ├── components/Common.kt     # 通用组件
│   │   │   ├── nav/NceNavHost.kt        # 路由 + 底部 4 标签
│   │   │   ├── home/HomeScreen.kt       # 一屏首页
│   │   │   ├── vocab/                   # 四册词汇总库
│   │   │   ├── library/                 # 册与课程列表
│   │   │   ├── lesson/
│   │   │   │   ├── LessonScreen.kt      # 动态标签页 + 播放条 + 笔记面板
│   │   │   │   ├── LessonViewModel.kt   # 点读、按句/片段播放、单词读音、收藏、进度
│   │   │   │   ├── LessonModules.kt     # 知识点块渲染（段落/引用/列表/表格/提示）+ 练习题
│   │   │   │   └── RichText.kt          # 紧凑行内标记解析 + 术语弹窗
│   │   │   ├── practice/ collect/ profile/
│   │   └── util/                        # CrashLog（本地崩溃轨迹）/ Dates
│   └── res/                             # 主题、原始自适应图标、字符串
├── app/src/test/java/com/xiaobu/nce/    # 11 项数据校验单元测试
├── tools/fetch_course_data.py           # 课程数据抓取脚本
├── build.gradle.kts / settings.gradle.kts / gradle.properties
├── gradlew / gradle/wrapper             # Gradle 8.7 Wrapper
└── .gitignore                           # 忽略 build/、local.properties 与 *.apk
```

## 构建与测试

环境要求：**JDK 17**、**Android SDK Platform 34**、**Build-Tools 34.0.0**；`minSdk 24` / `targetSdk 34` / `compileSdk 34`。`local.properties` 中 `sdk.dir` 指向本机 Android SDK（Android Studio 会自动生成）。

```bash
./gradlew assembleDebug          # 产物：app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # 11 项数据校验单元测试
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

单元测试覆盖：课程结构与音频时间轴（4 项）、276 课笔记解析与列表项不拆行（4 项）、全量富文本解析（1 项）、单词读音索引与文件完整性（2 项）。

离线音频与笔记共约 135 MB，不纳入 Git 版本控制；从数据流水线生成并放入 `app/src/main/assets/` 后即可构建出完整离线安装包。

---

## 数据格式

### `assets/courses.json`

在 v1.0 结构上新增 `Lesson.audioAsset`、`Lesson.ncegoId` 与 `Vocab.key / note / occ[{s,startMs,endMs}]`：

```json
{
  "id": "nce1-001-002", "bookId": "nce1", "number": 1,
  "title": "Excuse me!", "titleZh": "对不起！",
  "dialogue": [{ "speaker": "", "en": "Excuse me!", "zh": "打扰一下！", "at": 2710 }],
  "vocab": [{
    "word": "excuse", "phonetic": "/ɪkˈskjuːs , ɪkˈskjuːz/", "pos": "v.", "meaning": "原谅",
    "key": true, "note": "n. 理由；借口",
    "occ": [{ "s": 0, "startMs": 2710, "endMs": 5610 }]
  }],
  "audioAsset": "audio/nce1/nce1-001-002.m4a", "ncegoId": 2
}
```

`occ` 记录该词在课文录音中的句序号与起止毫秒，`Line.at` 为每句起始毫秒，用于逐句点读与片段播放。

### `assets/notes/{lessonId}.json`（LessonNotes）

```
lessonId, bookId, ncegoId, ncegoTitle, updateAt, summary{zh,en},
sections[{ badge, module, title, level, blocks[] }],
quiz[{ type, question, tip, options[{key,text,correct}], answer, judgeAnswer, fillAnswer }]
```

- `module` ∈ 课文理解 / 语法知识 / 单词句型 / 扩展知识 / 词汇延展 / 额外补充。
- `blocks[].t` ∈ `h / p / q / note / ul / ol / table / media / hr`；`seg / itemSegs / rowSegs / headSeg` 记录块、列表项、表格行或表头对应的原声句序号（`-1` 表示无）。`media` 块保留在数据里，客户端为纯离线不展示。
- 行内紧凑标记：`<b> <i> <u> <sup> <sub> <br/> <c HEX>...</c> <m HEX>...</m> <t 提示>术语</t>`；点击 `<t>` 弹出原站释义。

### `assets/word-audio.json`（WordAudioIndex）

```json
{
  "version": 1,
  "format": "m4a (AAC-LC, 32 kbps, 24000 Hz, mono)",
  "count": 3505,
  "totalBytes": 21161419,
  "items": {
    "excuse": { "file": "word-audio/excuse.m4a", "durationMs": 1469, "bytes": 6242 }
  }
}
```

键为小写去首尾空格的单词/词组，与 `courses.json` 中 `vocab[].word.lowercase()` 一一对应；播放优先级为「内置单词读音 → 课文原声片段 → 系统 TTS」。

---

## 离线与隐私

- 应用不声明 `INTERNET` 权限，不启动浏览器或任何外部链接。
- 若发生未捕获异常，`CrashLog` 会把时间、设备型号 / Android 版本、应用版本、最近操作轨迹与堆栈**仅保存在本机**（SharedPreferences 与私有目录 `last_crash.txt`），下次启动弹窗可一键复制，**不收集也不上传**。

## 版本演进

| 版本 | 关键变化 |
| --- | --- |
| v1.0 | Kotlin + Compose 起始工程：逐句点读、收藏、笔记、进度、综合练习 |
| v1.2.0 | 真人录音离线内置（276 课）；界面重做；整合夸克英语笔记与原声时间轴对应 |
| v1.3.0 | 恢复原始应用图标；「书架」改为「词汇」；首页一屏显示；修复列表拆行与重点句重复 key 闪退 |
| v1.4.0 | 3,505 个单词读音压缩为 AAC m4a 并全部内置；发音优先内置单词读音 |
| v1.4.1 | 新增本地崩溃日志与启动弹窗，用于定位闪退 |
| v1.4.2 | 修复 `LessonViewModel` 构造期访问未初始化 `Lazy` 委托导致的空指针闪退 |
| v1.4.3 | 加载协程改为构造完成后排队执行；精简词汇页/重点词汇页/知识点页提示；移除全部联网媒体入口与 `INTERNET` 权限 |

## 数据来源与版权

《新概念英语》课文、译文与录音版权归原作者及出版方所有；单词与知识点、练习题整理自 `ncego.com` 等公开页面；单词读音来自有道公开词典发音接口。本项目仅作个人学习与技术演示，正式发布前请自行取得相应授权或替换为自有内容。
