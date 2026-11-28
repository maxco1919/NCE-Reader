package com.xiaobu.nce.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaobu.nce.NceApp
import com.xiaobu.nce.data.model.Lesson
import com.xiaobu.nce.data.model.Vocab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Quiz {
    val ref: String

    data class Choice(
        override val ref: String,
        val prompt: String,
        val hint: String,
        val options: List<String>,
        val answerIndex: Int,
        val explain: String
    ) : Quiz

    data class Build(
        override val ref: String,
        val tokens: List<String>,
        val answerWords: List<String>,
        val answer: String,
        val translation: String
    ) : Quiz
}

data class PracticeUiState(
    val loading: Boolean = true,
    val lessonTitle: String = "",
    val quizzes: List<Quiz> = emptyList(),
    val index: Int = 0,
    val chosen: Int = -1,
    val picked: List<Int> = emptyList(),
    val checked: Boolean = false,
    val correct: Boolean = false,
    val score: Int = 0,
    val wrong: List<String> = emptyList(),
    val finished: Boolean = false
) {
    val total: Int get() = quizzes.size
    val current: Quiz? get() = quizzes.getOrNull(index)
}

class PracticeViewModel(app: NceApp, private val lessonId: String) : ViewModel() {

    private val courseRepo = app.container.courseRepository

    private val _ui = MutableStateFlow(PracticeUiState())
    val ui: StateFlow<PracticeUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        courseRepo.ensureLoaded()
        val lesson = courseRepo.lesson(lessonId)
        if (lesson == null) {
            _ui.update { it.copy(loading = false) }
            return
        }
        val quizzes = buildQuizzes(lesson, courseRepo.vocabPool(lesson.bookId))
        _ui.update {
            it.copy(loading = false, lessonTitle = lesson.title, quizzes = quizzes)
        }
    }

    // ---------- 选择题 ----------

    fun choose(index: Int) {
        val state = _ui.value
        if (state.checked) return
        val quiz = state.current as? Quiz.Choice ?: return
        val right = index == quiz.answerIndex
        _ui.update {
            it.copy(
                chosen = index,
                checked = true,
                correct = right,
                score = if (right) it.score + 1 else it.score,
                wrong = if (right) it.wrong else it.wrong + quiz.explain
            )
        }
    }

    // ---------- 连词成句 ----------

    fun pickToken(position: Int) {
        val state = _ui.value
        if (state.checked) return
        if (state.picked.contains(position)) return
        _ui.update { it.copy(picked = it.picked + position) }
    }

    fun removePicked(order: Int) {
        val state = _ui.value
        if (state.checked) return
        if (order !in state.picked.indices) return
        _ui.update {
            val list = it.picked.toMutableList()
            list.removeAt(order)
            it.copy(picked = list)
        }
    }

    fun checkBuild() {
        val state = _ui.value
        if (state.checked) return
        val quiz = state.current as? Quiz.Build ?: return
        val built = state.picked.map { quiz.tokens[it] }
        val right = built == quiz.answerWords
        _ui.update {
            it.copy(
                checked = true,
                correct = right,
                score = if (right) it.score + 1 else it.score,
                wrong = if (right) it.wrong else it.wrong + quiz.answer
            )
        }
    }

    // ---------- 流程 ----------

    fun next() {
        val state = _ui.value
        if (!state.checked) return
        if (state.index + 1 >= state.quizzes.size) {
            _ui.update { it.copy(finished = true) }
        } else {
            _ui.update { it.copy(index = it.index + 1, chosen = -1, picked = emptyList(), checked = false, correct = false) }
        }
    }

    fun restart() {
        val original = _ui.value.quizzes
        if (original.isEmpty()) return
        _ui.update {
            it.copy(
                index = 0,
                chosen = -1,
                picked = emptyList(),
                checked = false,
                correct = false,
                score = 0,
                wrong = emptyList(),
                finished = false
            )
        }
    }

    private fun buildQuizzes(lesson: Lesson, pool: List<Vocab>): List<Quiz> {
        val result = mutableListOf<Quiz>()

        // 个别课生词很少，用同册其他课的词汇补足，保证 6~8 道词义题
        val questionsSource = if (lesson.vocab.size >= 6) {
            lesson.vocab
        } else {
            (lesson.vocab + pool).distinctBy { it.word }
        }

        questionsSource.take(8).forEachIndexed { index, vocab ->
            val distractors = pool
                .filter { it.word != vocab.word && it.meaning != vocab.meaning && it.meaning.isNotBlank() }
                .distinctBy { it.meaning }
                .shuffled()
                .take(3)
            if (distractors.size < 2) return@forEachIndexed
            val options = (distractors.map { it.meaning } + vocab.meaning).shuffled()
            result += Quiz.Choice(
                ref = "w-$index",
                prompt = vocab.word,
                hint = listOf(vocab.phonetic, vocab.pos).filter { it.isNotBlank() }.joinToString(" · "),
                options = options,
                answerIndex = options.indexOf(vocab.meaning),
                explain = "${vocab.word} · ${vocab.meaning}"
            )
        }

        lesson.sentences.take(3).forEachIndexed { index, sentence ->
            val answerWords = normalize(sentence.en)
            if (answerWords.size < 3) return@forEachIndexed
            var tokens = answerWords.shuffled()
            if (tokens == answerWords) tokens = tokens.reversed()
            result += Quiz.Build(
                ref = "s-$index",
                tokens = tokens,
                answerWords = answerWords,
                answer = sentence.en,
                translation = sentence.zh
            )
        }

        return result
    }

    private fun normalize(sentence: String): List<String> =
        sentence.replace(Regex("""[.,!?;:"“”]"""), "")
            .split(" ")
            .filter { it.isNotBlank() }
}
