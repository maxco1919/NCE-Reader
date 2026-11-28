package com.xiaobu.nce.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 学习进度：一课一条 */
@Entity(tableName = "lesson_progress")
data class LessonProgress(
    @PrimaryKey val lessonId: String,
    val bookId: String,
    /** 0 未开始 / 1 学习中 / 2 已完成 */
    val status: Int = 0,
    val lineIndex: Int = 0,
    val percent: Int = 0,
    val studySeconds: Long = 0,
    val updatedAt: Long = 0L,
    val completedAt: Long? = null
)

/** 收藏：课文 / 单词 / 句子，三类共用一张表 */
@Entity(
    tableName = "favorite",
    indices = [Index(value = ["refType", "refId"], unique = true)]
)
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** "lesson" | "word" | "sentence" */
    val refType: String,
    val refId: String,
    val bookId: String,
    val lessonId: String,
    val title: String,
    val content: String,
    val extra: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/** 学习笔记 */
@Entity(tableName = "note")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: String,
    val bookId: String,
    val lessonTitle: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/** 每日学习量，用于连续打卡与今日目标 */
@Entity(tableName = "study_day")
data class StudyDay(
    @PrimaryKey val dayKey: String,
    val seconds: Long = 0,
    val lessons: Int = 0
)
