package com.xiaobu.nce.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.data.local.LessonProgress
import com.xiaobu.nce.data.model.Book
import com.xiaobu.nce.data.model.CourseData
import com.xiaobu.nce.data.model.Lesson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class BookCardUi(
    val book: Book,
    val completed: Int,
    val learning: Int,
    val percent: Int
)

data class BookListUiState(
    val loading: Boolean = true,
    val items: List<BookCardUi> = emptyList()
)

class BookListViewModel(app: NceApp) : ViewModel() {

    private val courseRepo = app.container.courseRepository
    private val studyRepo = app.container.studyRepository

    private val _ui = MutableStateFlow(BookListUiState())
    val ui: StateFlow<BookListUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { courseRepo.ensureLoaded() }
        viewModelScope.launch {
            combine(courseRepo.data, studyRepo.progress) { data, progress ->
                build(data, progress)
            }.collect { _ui.value = it }
        }
    }

    private fun build(data: CourseData, progress: List<LessonProgress>): BookListUiState {
        val map = progress.associateBy { it.lessonId }
        val items = data.books.map { book ->
            val lessons = book.allLessons
            val completed = lessons.count { map[it.id]?.status == 2 }
            val learning = lessons.count { map[it.id]?.status == 1 }
            val percent = if (lessons.isEmpty()) 0 else completed * 100 / lessons.size
            BookCardUi(book = book, completed = completed, learning = learning, percent = percent)
        }
        return BookListUiState(loading = data.books.isEmpty(), items = items)
    }
}

data class LessonRowUi(
    val lesson: Lesson,
    val status: Int,
    val percent: Int
)

data class UnitGroupUi(
    val id: String,
    val title: String,
    val rows: List<LessonRowUi>
)

data class LessonListUiState(
    val loading: Boolean = true,
    val book: Book? = null,
    val groups: List<UnitGroupUi> = emptyList(),
    val completed: Int = 0,
    val total: Int = 0,
    val percent: Int = 0
)

class LessonListViewModel(app: NceApp, private val bookId: String) : ViewModel() {

    private val courseRepo = app.container.courseRepository
    private val studyRepo = app.container.studyRepository

    private val _ui = MutableStateFlow(LessonListUiState())
    val ui: StateFlow<LessonListUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { courseRepo.ensureLoaded() }
        viewModelScope.launch {
            combine(courseRepo.data, studyRepo.progress) { data, progress ->
                build(data, progress)
            }.collect { _ui.value = it }
        }
    }

    private fun build(data: CourseData, progress: List<LessonProgress>): LessonListUiState {
        val book = data.books.firstOrNull { it.id == bookId }
            ?: return LessonListUiState(loading = false)
        val map = progress.associateBy { it.lessonId }
        val groups = book.units.map { unit ->
            UnitGroupUi(
                id = unit.id,
                title = unit.title,
                rows = unit.lessons.map { lesson ->
                    val p = map[lesson.id]
                    LessonRowUi(
                        lesson = lesson,
                        status = p?.status ?: 0,
                        percent = p?.percent ?: 0
                    )
                }
            )
        }
        val allLessons = book.allLessons
        val completed = allLessons.count { map[it.id]?.status == 2 }
        return LessonListUiState(
            loading = false,
            book = book,
            groups = groups,
            completed = completed,
            total = allLessons.size,
            percent = if (allLessons.isEmpty()) 0 else completed * 100 / allLessons.size
        )
    }
}
