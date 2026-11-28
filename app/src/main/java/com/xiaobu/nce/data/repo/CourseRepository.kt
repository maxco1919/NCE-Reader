package com.xiaobu.nce.data.repo

import android.content.Context
import com.xiaobu.nce.data.model.Book
import com.xiaobu.nce.data.model.CourseData
import com.xiaobu.nce.data.model.Lesson
import com.xiaobu.nce.data.model.Vocab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * 课程内容仓库：一次性从 assets/courses.json 载入并缓存。
 * 内容为只读数据，因此不需要数据库。
 */
class CourseRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val _data = MutableStateFlow(CourseData())
    val data: StateFlow<CourseData> = _data

    private val mutex = Mutex()
    private var loaded = false

    private var lessonIndex: Map<String, Lesson> = emptyMap()
    private var bookIndex: Map<String, Book> = emptyMap()

    suspend fun ensureLoaded() {
        if (loaded) return
        mutex.withLock {
            if (loaded) return
            val text = withContext(Dispatchers.IO) {
                context.assets.open("courses.json").bufferedReader().use { it.readText() }
            }
            val parsed = withContext(Dispatchers.Default) {
                json.decodeFromString<CourseData>(text)
            }
            bookIndex = parsed.books.associateBy { it.id }
            lessonIndex = parsed.books
                .flatMap { it.allLessons }
                .associateBy { it.id }
            _data.value = parsed
            loaded = true
        }
    }

    fun books(): List<Book> = _data.value.books

    fun book(id: String): Book? = bookIndex[id] ?: _data.value.books.firstOrNull { it.id == id }

    fun lesson(id: String): Lesson? = lessonIndex[id]

    fun lessonsOf(bookId: String): List<Lesson> = book(bookId)?.allLessons.orEmpty()

    /** 同一册内的词汇池，用于生成练习干扰项 */
    fun vocabPool(bookId: String): List<Vocab> =
        lessonsOf(bookId).flatMap { it.vocab }.distinctBy { it.word }

    /** 全部课程按顺序排列，用于"下一课" */
    fun nextLesson(lessonId: String): Lesson? {
        val all = _data.value.books.flatMap { it.allLessons }
        val index = all.indexOfFirst { it.id == lessonId }
        return if (index >= 0 && index + 1 < all.size) all[index + 1] else null
    }
}
