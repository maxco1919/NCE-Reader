package com.xiaobu.nce.data.model

import kotlinx.serialization.Serializable

/**
 * 课程数据根节点。对应 assets/courses.json。
 * 教材内容与业务逻辑解耦：替换 JSON 即可换成任意教材。
 */
@Serializable
data class CourseData(
    val version: Int = 1,
    val books: List<Book> = emptyList()
)

@Serializable
data class Book(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val level: String = "",
    val description: String = "",
    /** 主题色，形如 "#3A6DF0" */
    val accent: String = "#3A6DF0",
    val units: List<Unit> = emptyList()
) {
    val lessonTotal: Int get() = units.sumOf { it.lessons.size }
    val allLessons: List<Lesson> get() = units.flatMap { it.lessons }
}

@Serializable
data class Unit(
    val id: String,
    val title: String,
    val lessons: List<Lesson> = emptyList()
)

@Serializable
data class Lesson(
    val id: String,
    val bookId: String,
    val number: Int,
    val title: String,
    val titleZh: String = "",
    /** 场景导入，帮助理解语境 */
    val scene: String = "",
    /** 本课语法/功能点 */
    val grammar: String = "",
    val dialogue: List<Line> = emptyList(),
    val vocab: List<Vocab> = emptyList(),
    val sentences: List<Sentence> = emptyList(),
    /** 整段音频地址（网络或 assets 路径），为空则使用系统 TTS 逐句朗读 */
    val audioUrl: String? = null
)

@Serializable
data class Line(
    /** 角色名；教材原文没有标注说话人时为空 */
    val speaker: String = "",
    val en: String,
    val zh: String = "",
    /** 该句在全篇录音中的起始时间（毫秒），用于点读定位 */
    val at: Long = 0L
)

@Serializable
data class Vocab(
    val word: String,
    val phonetic: String = "",
    val pos: String = "",
    val meaning: String,
    val example: String = ""
)

@Serializable
data class Sentence(
    val en: String,
    val zh: String = "",
    /** 句型要点 */
    val tip: String = ""
)
