package com.xiaobu.nce.ui.lesson

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.data.local.Favorite
import com.xiaobu.nce.data.local.Note
import com.xiaobu.nce.data.model.Book
import com.xiaobu.nce.data.model.Lesson
import com.xiaobu.nce.data.model.Sentence
import com.xiaobu.nce.data.model.Vocab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LessonUiState(
    val loading: Boolean = true,
    val lesson: Lesson? = null,
    val book: Book? = null,
    val activeLine: Int = 0,
    val isPlaying: Boolean = false,
    val hasAudio: Boolean = false,
    val isFavorite: Boolean = false,
    val favoriteKeys: Set<String> = emptySet(),
    val notes: List<Note> = emptyList(),
    val percent: Int = 0,
    val status: Int = 0,
    val showTranslation: Boolean = true,
    val rate: Float = 1.0f
)

class LessonViewModel(
    private val app: NceApp,
    private val lessonId: String
) : ViewModel() {

    private val courseRepo = app.container.courseRepository
    private val studyRepo = app.container.studyRepository
    private val prefs = app.container.userPrefs
    val audio = app.container.audioController

    private val _ui = MutableStateFlow(LessonUiState())
    val ui: StateFlow<LessonUiState> = _ui.asStateFlow()

    private var autoPlay = false
    private var restored = false
    private var syncJob: Job? = null
    private val startedAt = SystemClock.elapsedRealtime()

    init {
        audio.initTts()
        viewModelScope.launch { load() }

        viewModelScope.launch {
            prefs.settings.collect { settings ->
                audio.applySpeechRate(settings.speechRate)
                _ui.update { it.copy(showTranslation = settings.showTranslation, rate = settings.speechRate) }
            }
        }

        viewModelScope.launch {
            studyRepo.progressOf(lessonId).collect { progress ->
                val state = _ui.value
                val active = if (!restored && progress != null) progress.lineIndex else state.activeLine
                if (progress != null) restored = true
                _ui.value = state.copy(
                    percent = progress?.percent ?: 0,
                    status = progress?.status ?: 0,
                    activeLine = active.coerceAtLeast(0)
                )
            }
        }

        viewModelScope.launch {
            studyRepo.favorites.collect { list ->
                val keys = list.map { "${it.refType}:${it.refId}" }.toHashSet()
                _ui.update {
                    it.copy(favoriteKeys = keys, isFavorite = keys.contains("lesson:$lessonId"))
                }
            }
        }

        viewModelScope.launch {
            studyRepo.notes.collect { list ->
                _ui.update { it.copy(notes = list.filter { note -> note.lessonId == lessonId }) }
            }
        }
    }

    private suspend fun load() {
        courseRepo.ensureLoaded()
        val lesson = courseRepo.lesson(lessonId)
        val book = lesson?.let { courseRepo.book(it.bookId) }
        _ui.update {
            it.copy(
                loading = false,
                lesson = lesson,
                book = book,
                hasAudio = lesson?.audioUrl?.isNotBlank() == true
            )
        }
        if (lesson != null) {
            studyRepo.openLesson(lesson.id, lesson.bookId)
        }
    }

    // ---------- 点读 ----------

    /** 点击某一句：定位到该句并朗读/播放该句 */
    fun tapLine(index: Int) {
        val lesson = _ui.value.lesson ?: return
        if (index !in lesson.dialogue.indices) return
        autoPlay = false
        stopSync()
        audio.stopSpeaking()
        moveTo(index)
        if (hasAudio()) {
            playAudioFrom(index, stopAtNext = true)
            _ui.update { it.copy(isPlaying = true) }
        } else {
            audio.speak(lesson.dialogue[index].en)
            _ui.update { it.copy(isPlaying = false) }
        }
    }

    fun togglePlay() {
        val state = _ui.value
        val lesson = state.lesson ?: return
        if (lesson.dialogue.isEmpty()) return

        if (state.isPlaying || audio.isSpeaking) {
            pauseAll()
            return
        }

        if (hasAudio()) {
            playAudioFrom(state.activeLine, stopAtNext = false)
            _ui.update { it.copy(isPlaying = true) }
        } else {
            autoPlay = true
            _ui.update { it.copy(isPlaying = true) }
            speakChain(state.activeLine)
        }
    }

    fun nextLine() {
        val lesson = _ui.value.lesson ?: return
        val next = (_ui.value.activeLine + 1).coerceAtMost(lesson.dialogue.size - 1)
        if (next == _ui.value.activeLine) return
        val keepPlaying = _ui.value.isPlaying
        if (keepPlaying) {
            autoPlay = !hasAudio()
            stopSync()
            moveTo(next)
            if (hasAudio()) playAudioFrom(next, stopAtNext = false) else speakChain(next)
        } else {
            tapLine(next)
        }
    }

    fun previousLine() {
        val lesson = _ui.value.lesson ?: return
        val prev = (_ui.value.activeLine - 1).coerceAtLeast(0)
        if (prev == _ui.value.activeLine) return
        val keepPlaying = _ui.value.isPlaying
        if (keepPlaying) {
            autoPlay = !hasAudio()
            stopSync()
            moveTo(prev)
            if (hasAudio()) playAudioFrom(prev, stopAtNext = false) else speakChain(prev)
        } else {
            tapLine(prev)
        }
    }

    fun stopPlayback() {
        autoPlay = false
        stopSync()
        audio.stopSpeaking()
        audio.pauseAudio()
        _ui.update { it.copy(isPlaying = false) }
    }

    private fun pauseAll() {
        autoPlay = false
        stopSync()
        audio.stopSpeaking()
        audio.pauseAudio()
        _ui.update { it.copy(isPlaying = false) }
    }

    private fun hasAudio(): Boolean = _ui.value.lesson?.audioUrl?.isNotBlank() == true

    /** 从某句时间点开始播放录音；stopAtNext 只播这一句 */
    private fun playAudioFrom(index: Int, stopAtNext: Boolean) {
        val lesson = _ui.value.lesson ?: return
        val line = lesson.dialogue.getOrNull(index) ?: return
        val url = lesson.audioUrl ?: return
        audio.playAudio(url, line.at)
        startSync(lesson, index, stopAtNext)
    }

    /** 跟随播放进度自动高亮当前句 */
    private fun startSync(lesson: Lesson, startIndex: Int, stopAtNext: Boolean) {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            val endAt = if (stopAtNext) lesson.dialogue.getOrNull(startIndex + 1)?.at else null
            var guard = 0
            while (isActive) {
                delay(180)
                guard++
                if (audio.hasError()) {
                    // 录音加载失败（比如断网）：退回系统语音朗读
                    audio.stopAudio()
                    audio.speak(lesson.dialogue.getOrNull(startIndex)?.en.orEmpty())
                    _ui.update { it.copy(isPlaying = false) }
                    break
                }
                val pos = audio.positionMs()
                if (pos <= 0L) {
                    if (guard > 60) break
                    continue
                }
                if (endAt != null && pos >= endAt - 80) {
                    audio.pauseAudio()
                    _ui.update { it.copy(isPlaying = false) }
                    break
                }
                val current = lesson.dialogue.indexOfLast { it.at <= pos }
                if (current >= 0 && current != _ui.value.activeLine) {
                    moveTo(current)
                }
                if (audio.isPlaybackEnded()) {
                    _ui.update { it.copy(isPlaying = false) }
                    break
                }
            }
        }
    }

    private fun stopSync() {
        syncJob?.cancel()
        syncJob = null
    }

    /** 无音频时的 TTS 连读 */
    private fun speakChain(index: Int) {
        val lesson = _ui.value.lesson ?: return
        if (index !in lesson.dialogue.indices) {
            autoPlay = false
            _ui.update { it.copy(isPlaying = false) }
            return
        }
        moveTo(index)
        audio.speak(lesson.dialogue[index].en) {
            if (autoPlay) {
                if (index + 1 < lesson.dialogue.size) {
                    speakChain(index + 1)
                } else {
                    autoPlay = false
                    _ui.update { it.copy(isPlaying = false) }
                }
            }
        }
    }

    private fun moveTo(index: Int) {
        val lesson = _ui.value.lesson ?: return
        _ui.update { it.copy(activeLine = index) }
        viewModelScope.launch {
            studyRepo.saveLine(
                lessonId = lesson.id,
                bookId = lesson.bookId,
                lineIndex = index,
                totalLines = lesson.dialogue.size.coerceAtLeast(1)
            )
        }
    }

    fun speakWord(text: String) {
        autoPlay = false
        audio.speak(text)
    }

    fun cycleRate() {
        val next = when (_ui.value.rate) {
            0.75f -> 1.0f
            1.0f -> 1.25f
            else -> 0.75f
        }
        audio.applySpeechRate(next)
        _ui.update { it.copy(rate = next) }
        viewModelScope.launch { prefs.setSpeechRate(next) }
    }

    fun toggleTranslation() {
        val next = !_ui.value.showTranslation
        _ui.update { it.copy(showTranslation = next) }
        viewModelScope.launch { prefs.setShowTranslation(next) }
    }

    // ---------- 收藏 ----------

    fun toggleLessonFavorite() {
        val lesson = _ui.value.lesson ?: return
        viewModelScope.launch {
            studyRepo.toggleFavorite(
                Favorite(
                    refType = "lesson",
                    refId = lesson.id,
                    bookId = lesson.bookId,
                    lessonId = lesson.id,
                    title = lesson.title,
                    content = lesson.titleZh,
                    extra = "第 ${lesson.number} 课"
                )
            )
        }
    }

    fun wordRefId(word: String) = wordRefIdOf(lessonId, word)

    fun sentenceRefId(en: String) = sentenceRefIdOf(lessonId, en)

    fun toggleWordFavorite(vocab: Vocab) {
        val lesson = _ui.value.lesson ?: return
        viewModelScope.launch {
            studyRepo.toggleFavorite(
                Favorite(
                    refType = "word",
                    refId = wordRefIdOf(lesson.id, vocab.word),
                    bookId = lesson.bookId,
                    lessonId = lesson.id,
                    title = vocab.word,
                    content = vocab.meaning,
                    extra = listOf(vocab.phonetic, vocab.pos).filter { it.isNotBlank() }.joinToString(" · ")
                )
            )
        }
    }

    fun toggleSentenceFavorite(sentence: Sentence) {
        val lesson = _ui.value.lesson ?: return
        viewModelScope.launch {
            studyRepo.toggleFavorite(
                Favorite(
                    refType = "sentence",
                    refId = sentenceRefIdOf(lesson.id, sentence.en),
                    bookId = lesson.bookId,
                    lessonId = lesson.id,
                    title = sentence.en,
                    content = sentence.zh,
                    extra = sentence.tip
                )
            )
        }
    }

    // ---------- 笔记 ----------

    fun saveNote(content: String) {
        val lesson = _ui.value.lesson ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            studyRepo.saveNote(0, lesson.id, lesson.bookId, lesson.title, content.trim())
        }
    }

    fun updateNote(noteId: Long, content: String) {
        val lesson = _ui.value.lesson ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            studyRepo.saveNote(noteId, lesson.id, lesson.bookId, lesson.title, content.trim())
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch { studyRepo.deleteNote(noteId) }
    }

    // ---------- 完成 ----------

    fun markComplete() {
        val lesson = _ui.value.lesson ?: return
        viewModelScope.launch {
            studyRepo.completeLesson(lesson.id, lesson.bookId)
            _ui.update { it.copy(status = 2, percent = 100) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoPlay = false
        stopSync()
        audio.stopSpeaking()
        audio.pauseAudio()
        val lesson = _ui.value.lesson
        if (lesson != null) {
            val seconds = (SystemClock.elapsedRealtime() - startedAt) / 1000
            if (seconds in 3..3600) {
                studyRepo.recordStudyTime(lesson.id, lesson.bookId, seconds)
            }
        }
    }

    companion object {
        fun wordRefIdOf(lessonId: String, word: String) = "$lessonId#w:$word"
        fun sentenceRefIdOf(lessonId: String, en: String) = "$lessonId#s:${en.take(48)}"
    }
}
