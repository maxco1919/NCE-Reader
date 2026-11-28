package com.xiaobu.nce

import com.xiaobu.nce.data.model.CourseData
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 课程数据自检：确保 assets/courses.json 与模型始终一致，
 * 避免改数据后 App 打开就崩。
 */
class CourseDataTest {

    private val data: CourseData by lazy {
        val file = File("src/main/assets/courses.json")
        assertTrue("assets/courses.json 不存在", file.exists())
        Json { ignoreUnknownKeys = true }.decodeFromString<CourseData>(file.readText())
    }

    @Test
    fun booksAreParsed() {
        assertEquals(4, data.books.size)
        data.books.forEach { book ->
            assertTrue(book.title.isNotBlank())
            assertTrue("${book.id} 没有课程", book.lessonTotal > 0)
        }
    }

    @Test
    fun lessonsHaveContent() {
        val lessons = data.books.flatMap { it.allLessons }
        assertTrue("课程数量异常", lessons.size >= 200)
        lessons.forEach { lesson ->
            assertTrue("${lesson.id} 课文为空", lesson.dialogue.isNotEmpty())
            assertTrue("${lesson.id} 单词为空", lesson.vocab.isNotEmpty())
            assertTrue("${lesson.id} 缺少音频", !lesson.audioUrl.isNullOrBlank())
            lesson.dialogue.forEach { line ->
                assertTrue("${lesson.id} 有空行", line.en.isNotBlank())
                assertTrue("${lesson.id} 时间轴异常", line.at >= 0)
            }
        }
    }

    @Test
    fun lessonIdsAreUnique() {
        val ids = data.books.flatMap { it.allLessons }.map { it.id }
        assertEquals("课程 id 重复", ids.size, ids.toSet().size)
    }

    @Test
    fun practiceMaterialIsEnough() {
        // 允许个别课生词极少（教材原貌），练习时用同册词汇池补足
        val lessons = data.books.flatMap { it.allLessons }
        val bad = lessons.filter { it.vocab.isEmpty() || it.sentences.size < 2 }
        assertTrue("练习素材不足的课：${bad.take(3).map { it.id }}", bad.isEmpty())
    }
}
