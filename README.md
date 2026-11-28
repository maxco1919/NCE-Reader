# 小布新概念（NCE Reader）

一个可运行的 Android 新概念英语学习 App 起始工程。课程结构、学习流程参考
[新概念英语点读系统](https://nce.ichochy.com/)（逐句点读 + 中英对照）与
[夸克英语笔记](https://www.ncego.com/)（分册课程 → 单词表 → 课文 → 练习），
并用 Kotlin + Jetpack Compose 重做成手机端的完整学习闭环。

> **直接安装**：到 [Releases](https://github.com/maxco1919/NCE-Reader/releases) 下载
> `nce-reader-v1.0.0-debug.apk`，手机允许「安装未知来源应用」后即可安装（Android 7.0+）。

---

## 一、功能清单

| 模块 | 能力 |
| --- | --- |
| 首页 | 问候与连续打卡、继续学习卡片、四个快捷入口、教材横向列表、最近学习 |
| 书架 | 四册教材卡片，展示等级 / 课数 / 完成进度 |
| 课程列表 | 按单元分组，每课显示序号、中英标题、未学 / 学习中（百分比）/ 已完成 |
| 课文学习 | 逐句中英对照、点击任意一句从该句开始播放、当前句自动高亮、显示 / 隐藏译文 |
| 音频播放 | 课文录音（Media3 ExoPlayer）+ 按句时间轴 seek；无网络自动退回系统 TTS 朗读；0.75x / 1.0x / 1.25x 变速 |
| 单词 | 每课单词表：音标、词性、释义，可朗读、可收藏 |
| 句子 | 本课重点句：中英对照 + 要点，可朗读、可收藏 |
| 练习 | 单词选择（英→中，四选一）+ 连词成句（点击排序），即时判分、错误清单、再练一次 |
| 收藏 | 课文 / 单词 / 句子三类收藏，可按类型筛选、取消收藏、跳回原课 |
| 笔记 | 课文页内记笔记（编辑 / 删除），「我的 → 学习笔记」汇总管理 |
| 进度 | 学习位置、阅读百分比、完成状态、单课学习时长、每日学习量、连续天数 |
| 设置 | 每日目标、朗读语速、是否显示中文、清空学习记录 |

## 二、技术栈

- Kotlin 1.9.24 + Jetpack Compose（Material 3），AGP 8.5.2 / Gradle 8.7
- 架构：MVVM + Repository，手动依赖容器（`AppContainer`，不引 Hilt）
- 本地存储：Room（进度 / 收藏 / 笔记 / 每日学习量）+ DataStore（设置）
- 音频：Media3 ExoPlayer（课文录音）+ Android TTS（无音频时朗读）
- 数据：`assets/courses.json`（kotlinx.serialization 解析），课程内容与代码完全解耦

## 三、目录结构

```
NceEnglishApp/
├── app/src/main/
│   ├── assets/courses.json              # 课程数据（分册 → 单元 → 课文 / 单词 / 句子 / 音频地址）
│   ├── java/com/xiaobu/nce/
│   │   ├── NceApp.kt                    # Application + 依赖容器
│   │   ├── MainActivity.kt
│   │   ├── audio/AudioController.kt      # ExoPlayer + TTS 双通道播放
│   │   ├── data/
│   │   │   ├── model/CourseModels.kt     # Book / Unit / Lesson / Line / Vocab / Sentence
│   │   │   ├── local/                    # Room：Entities / Daos / AppDatabase
│   │   │   ├── prefs/UserPrefs.kt        # DataStore 设置
│   │   │   └── repo/                     # CourseRepository / StudyRepository
│   │   ├── ui/
│   │   │   ├── theme/                    # 配色、字体、Hex 解析
│   │   │   ├── components/Common.kt      # 顶栏、进度条、Pill、空状态等
│   │   │   ├── nav/NceNavHost.kt         # 路由 + 底部导航
│   │   │   ├── home/                     # 首页
│   │   │   ├── library/                  # 书架 + 课程列表
│   │   │   ├── lesson/                   # 课文页（点读 / 单词 / 句子 / 笔记）
│   │   │   ├── practice/                 # 练习与结果页
│   │   │   ├── collect/                  # 收藏 + 笔记
│   │   │   └── profile/                  # 统计与设置
│   │   └── util/Dates.kt                 # 日期、时长、连续天数
│   └── res/                              # 主题、图标、字符串
├── tools/fetch_course_data.py           # 课程数据抓取脚本（可重跑更新内容）
├── build.gradle.kts / settings.gradle.kts
├── gradlew / gradle/wrapper              # Gradle 8.7 Wrapper
└── local.properties                      # sdk.dir（Android Studio 会自动生成）
```

## 四、运行

用 Android Studio 直接打开 `NceEnglishApp` 目录（Gradle 同步后运行 `app`）。
命令行：

```bash
cd NceEnglishApp
./gradlew assembleDebug        # 产物：app/build/outputs/apk/debug/app-debug.apk
```

环境要求：JDK 17、Android SDK Platform 34、Build-Tools 34.0.0；minSdk 24。

## 五、课程数据说明

当前内置 **四册共 276 课、3842 个词条**（约 1.5 MB）：

| 册 | 课数 | 词条 | 说明 |
| --- | --- | --- | --- |
| 第一册 | 72 | 1108 | 每课为一组「Lesson N & N+1」 |
| 第二册 | 96 | 约 900 | 单课为一篇短文 |
| 第三册 | 60 | 约 1000 | 单课为一篇长文 |
| 第四册 | 48 | 约 800 | 单课为一篇长文 |

重新抓取 / 更新数据（在工程根目录）：

```bash
python tools/fetch_course_data.py     # 输出到 app/src/main/assets/courses.json
```

`assets/courses.json` 结构：

```json
{
  "version": 2,
  "books": [{
    "id": "nce1", "title": "新概念英语 第一册", "subtitle": "…", "level": "A1 入门",
    "description": "…", "accent": "#3A6DF0",
    "units": [{ "id": "nce1-u1", "title": "第 1–12 课", "lessons": [{
      "id": "nce1-001-002", "bookId": "nce1", "number": 1,
      "title": "Excuse me!", "titleZh": "对不起！", "scene": "…", "grammar": "",
      "dialogue": [{ "speaker": "", "en": "Excuse me!", "zh": "请问！", "at": 15110 }],
      "vocab": [{ "word": "excuse", "phonetic": "/ɪkˈskjuːs/", "pos": "v.", "meaning": "原谅" }],
      "sentences": [{ "en": "Is this your handbag?", "zh": "这是你的手提包吗？", "tip": "" }],
      "audioUrl": "https://…/001&002.Excuse Me.mp3"
    }]}]
  }]
}
```

- `Line.at` 是该句在全篇录音里的起始毫秒数，用于「点哪句播哪句」。
- `audioUrl` 为空或加载失败时，自动退回系统 TTS 逐句朗读（离线可用的兜底）。
- 换教材只需替换这个 JSON，UI 与逻辑无需改动。

**数据来源与版权**：课文逐句中英对照与录音来自点读站的公开数据（`nce.mleo.site` 各册
`book.json` + `.lrc` + `.mp3`），单词表来自 `ncego.com` 的公开单词页；
《新概念英语》文字与录音版权归原作者及出版方所有，本项目仅作学习与技术演示，
正式发布前请自行取得授权或替换为自有内容。

## 六、后续可扩展

- 跟读打分（接入语音评测 SDK）、听写模式、影子跟读
- 学习计划与提醒（WorkManager + 通知）、错题本与间隔重复（SRS）
- 全文搜索、生词本导出、多设备同步（接入云服务）
- 数据层换成远程接口（Retrofit + Paging），课程按需下载
