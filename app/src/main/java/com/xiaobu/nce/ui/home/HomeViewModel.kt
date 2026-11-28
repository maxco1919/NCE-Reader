package com.xiaobu.nce.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.data.local.LessonProgress
import com.xiaobu.nce.data.local.StudyDay
import com.xiaobu.nce.data.model.Book
import com.xiaobu.nce.data.model.CourseData
import com.xiaobu.nce.data.model.Lesson
import com.xiaobu.nce.data.prefs.UserSettings
import com.xiaobu.nce.util.Dates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class RecentItem(
    val lessonId: String,
    val title: String,
    val titleZh: String,
    val bookTitle: String,
    val percent: Int,
    val status: Int
)

data class HomeUiState(
    val loading: Boolean = true,
    val books: List<Book> = emptyList(),
    val completedByBook: Map<String, Int> = emptyMap(),
    val continueLesson: Lesson? = null,
    val continueBook: Book? = null,
    val continuePercent: Int = 0,
    val recent: List<RecentItem> = emptyList(),
    val streak: Int = 0,
    val todayLessons: Int = 0,
    val todaySeconds: Long = 0,
    val dailyGoal: Int = 3,
    val totalCompleted: Int = 0,
    val totalLessons: Int = 0
)

class HomeViewModel(app: NceApp) : ViewModel() {

    private val courseRepo = app.container.courseRepository
    private val studyRepo = app.container.studyRepository
    private val prefs = app.container.userPrefs

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { courseRepo.ensureLoaded() }
        viewModelScope.launch {
            combine(
                courseRepo.data,
                studyRepo.progress,
                studyRepo.studyDays,
                prefs.settings
            ) { data, progress, days, settings ->
                build(data, progress, days, settings)
            }.collect { _ui.value = it }
        }
    }

    private fun build(
        data: CourseData,
        progress: List<LessonProgress>,
        days: List<StudyDay>,
        settings: UserSettings
    ): HomeUiState {
        val progressMap = progress.associateBy { it.lessonId }
        val books = data.books

        val completedByBook = books.associate { book ->
            book.id to book.allLessons.count { progressMap[it.id]?.status == 2 }
        }
        val totalCompleted = completedByBook.values.sum()
        val totalLessons = books.sumOf { it.lessonTotal }

        val learning = progress.filter { it.status == 1 }.sortedByDescending { it.updatedAt }
        val continueLesson: Lesson? = learning.firstOrNull()?.let { courseRepo.lesson(it.lessonId) }
            ?: books.firstOrNull()?.allLessons?.firstOrNull { progressMap[it.id] == null }

        val continueBook = continueLesson?.let { lesson ->
            books.firstOrNull { it.id == lesson.bookId }
        }

        val recent = progress
            .sortedByDescending { it.updatedAt }
            .take(3)
            .mapNotNull { item ->
                val lesson = courseRepo.lesson(item.lessonId) ?: return@mapNotNull null
                RecentItem(
                    lessonId = lesson.id,
                    title = lesson.title,
                    titleZh = lesson.titleZh,
                    bookTitle = books.firstOrNull { it.id == item.bookId }?.title.orEmpty(),
                    percent = item.percent,
                    status = item.status
                )
            }

        val today = days.firstOrNull { it.dayKey == Dates.todayKey() }

        return HomeUiState(
            loading = books.isEmpty(),
            books = books,
            completedByBook = completedByBook,
            continueLesson = continueLesson,
            continueBook = continueBook,
            continuePercent = continueLesson?.let { progressMap[it.id]?.percent ?: 0 } ?: 0,
            recent = recent,
            streak = Dates.streak(days.map { it.dayKey }),
            todayLessons = today?.lessons ?: 0,
            todaySeconds = today?.seconds ?: 0,
            dailyGoal = settings.dailyGoal,
            totalCompleted = totalCompleted,
            totalLessons = totalLessons
        )
    }
}
