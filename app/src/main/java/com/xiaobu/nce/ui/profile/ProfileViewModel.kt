package com.xiaobu.nce.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.util.Dates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val completed: Int = 0,
    val totalLessons: Int = 0,
    val studySeconds: Long = 0,
    val streak: Int = 0,
    val favoriteCount: Int = 0,
    val noteCount: Int = 0,
    val dailyGoal: Int = 3,
    val speechRate: Float = 1.0f,
    val showTranslation: Boolean = true
)

class ProfileViewModel(app: NceApp) : ViewModel() {

    private val courseRepo = app.container.courseRepository
    private val studyRepo = app.container.studyRepository
    private val prefs = app.container.userPrefs

    private val _ui = MutableStateFlow(ProfileUiState())
    val ui: StateFlow<ProfileUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { courseRepo.ensureLoaded() }
        viewModelScope.launch {
            courseRepo.data.collect { data ->
                _ui.update { it.copy(totalLessons = data.books.sumOf { book -> book.lessonTotal }) }
            }
        }
        viewModelScope.launch {
            studyRepo.progress.collect { list ->
                _ui.update {
                    it.copy(
                        completed = list.count { p -> p.status == 2 },
                        studySeconds = list.sumOf { p -> p.studySeconds }
                    )
                }
            }
        }
        viewModelScope.launch {
            studyRepo.studyDays.collect { days ->
                _ui.update { it.copy(streak = Dates.streak(days.map { day -> day.dayKey })) }
            }
        }
        viewModelScope.launch {
            studyRepo.favorites.collect { list -> _ui.update { it.copy(favoriteCount = list.size) } }
        }
        viewModelScope.launch {
            studyRepo.notes.collect { list -> _ui.update { it.copy(noteCount = list.size) } }
        }
        viewModelScope.launch {
            prefs.settings.collect { settings ->
                _ui.update {
                    it.copy(
                        dailyGoal = settings.dailyGoal,
                        speechRate = settings.speechRate,
                        showTranslation = settings.showTranslation
                    )
                }
            }
        }
    }

    fun setDailyGoal(value: Int) {
        viewModelScope.launch { prefs.setDailyGoal(value) }
    }

    fun setSpeechRate(value: Float) {
        viewModelScope.launch { prefs.setSpeechRate(value) }
    }

    fun setShowTranslation(value: Boolean) {
        viewModelScope.launch { prefs.setShowTranslation(value) }
    }

    fun clearStudyRecord() {
        viewModelScope.launch { studyRepo.clearProgress() }
    }
}
